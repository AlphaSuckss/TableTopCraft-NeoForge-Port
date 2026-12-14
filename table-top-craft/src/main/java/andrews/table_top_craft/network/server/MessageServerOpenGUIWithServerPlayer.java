package andrews.table_top_craft.network.server;

import andrews.table_top_craft.util.PacketChecks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;

import andrews.table_top_craft.block_entities.ChessBlockEntity;
import andrews.table_top_craft.util.NetworkUtil;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.ServerAdvancementManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerOpenGUIWithServerPlayer implements CustomPacketPayload
{
    public static final Type<MessageServerOpenGUIWithServerPlayer> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_open_g_u_i_with_server_player"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerOpenGUIWithServerPlayer> STREAM_CODEC = StreamCodec.ofMember(MessageServerOpenGUIWithServerPlayer::serialize, MessageServerOpenGUIWithServerPlayer::deserialize);

    @Override
    public Type<MessageServerOpenGUIWithServerPlayer> type()
    {
        return TYPE;
    }

    private final BlockPos pos;

    public MessageServerOpenGUIWithServerPlayer(BlockPos pos)
    {
        this.pos = pos;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
    }

    public static MessageServerOpenGUIWithServerPlayer deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        return new MessageServerOpenGUIWithServerPlayer(pos);
    }

    public static void handle(MessageServerOpenGUIWithServerPlayer message, IPayloadContext ctx)
    {
        ServerPlayer player = ((ServerPlayer) ctx.player());
        BlockPos pos = message.pos;

        if (true)
        {
            ctx.enqueueWork(() ->
            {
                if(player != null)
                {
                    Level level = player.level();
                    if (!PacketChecks.canUse(player, pos)) return;
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    // We make sure the TileEntity is a ChessBlockEntity
                    if(blockEntity instanceof ChessBlockEntity chessBlockEntity)
                    {
                        ServerAdvancementManager serveradvancementmanager = player.getServer().getAdvancements();
                        // We get the piece set advancements
                        AdvancementHolder standardAdvancement = serveradvancementmanager.get(ResourceLocation.parse("table_top_craft:standard_piece_collector"));
                        AdvancementHolder classicAdvancement = serveradvancementmanager.get(ResourceLocation.parse("table_top_craft:classic_piece_collector"));
                        AdvancementHolder pandorasCreaturesAdvancement = serveradvancementmanager.get(ResourceLocation.parse("table_top_craft:pandoras_creatures_piece_collector"));
                        // We check if the player has completed the advancements
                        boolean isStandardSetUnlocked = standardAdvancement == null || player.getAdvancements().getOrStartProgress(standardAdvancement).isDone();
                        boolean isClassicSetUnlocked = classicAdvancement == null || player.getAdvancements().getOrStartProgress(classicAdvancement).isDone();
                        boolean isPandorasCreaturesSetUnlocked = pandorasCreaturesAdvancement == null || player.getAdvancements().getOrStartProgress(pandorasCreaturesAdvancement).isDone();
                        // We send a message to the client, to open the menu while taking into consideration which piece sets have been unlocked
                        NetworkUtil.openChessPieceSelectionFromServer(pos, isStandardSetUnlocked, isClassicSetUnlocked, isPandorasCreaturesSetUnlocked, player);
                    }
                }
            });
        }
    }
}