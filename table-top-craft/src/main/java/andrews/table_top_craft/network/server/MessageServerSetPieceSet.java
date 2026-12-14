package andrews.table_top_craft.network.server;

import andrews.table_top_craft.util.PacketChecks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;
import net.minecraft.server.level.ServerPlayer;

import andrews.table_top_craft.block_entities.ChessBlockEntity;
import andrews.table_top_craft.util.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerSetPieceSet implements CustomPacketPayload
{
    public static final Type<MessageServerSetPieceSet> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_set_piece_set"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerSetPieceSet> STREAM_CODEC = StreamCodec.ofMember(MessageServerSetPieceSet::serialize, MessageServerSetPieceSet::deserialize);

    @Override
    public Type<MessageServerSetPieceSet> type()
    {
        return TYPE;
    }

    private final BlockPos pos;
    private final int pieceSet;

    public MessageServerSetPieceSet(BlockPos pos, int pieceSet)
    {
        this.pos = pos;
        this.pieceSet = pieceSet;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
        buf.writeInt(pieceSet);
    }

    public static MessageServerSetPieceSet deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        int pieceSet = buf.readInt();
        return new MessageServerSetPieceSet(pos, pieceSet);
    }

    public static void handle(MessageServerSetPieceSet message, IPayloadContext ctx)
    {
        Player player = ((ServerPlayer) ctx.player());
        BlockPos chessPos = message.pos;
        int pieceSet = message.pieceSet;

        if (true)
        {
            ctx.enqueueWork(() ->
            {
                if(player != null)
                {
                    Level level = player.level();
                    if (!PacketChecks.canUse(player, chessPos)) return;
                    BlockEntity blockEntity = level.getBlockEntity(chessPos);
                    // We make sure the TileEntity is a ChessBlockEntity
                    if(blockEntity instanceof ChessBlockEntity chessBlockEntity)
                    {
                        // Port: the screen only offers unlocked sets; the server now checks too.
                        String advancement = switch(pieceSet) {
                            case 0 -> "standard_piece_collector";
                            case 1 -> "classic_piece_collector";
                            case 2 -> "pandoras_creatures_piece_collector";
                            default -> null;
                        };
                        if(advancement == null)
                            return;
                        net.minecraft.advancements.AdvancementHolder holder = player.getServer().getAdvancements().get(ResourceLocation.fromNamespaceAndPath(Reference.MODID, advancement));
                        if(holder != null && !((ServerPlayer) player).getAdvancements().getOrStartProgress(holder).isDone())
                            return;
                        switch(pieceSet)
                        {
                            case 0 -> chessBlockEntity.setPieceSet(0);
                            case 1 -> chessBlockEntity.setPieceSet(1);
                            case 2 -> chessBlockEntity.setPieceSet(2);
                        }
                        level.sendBlockUpdated(message.pos, level.getBlockState(chessPos), level.getBlockState(chessPos), 2);
                        chessBlockEntity.setChanged();
                        NetworkUtil.setChessAnimationForAllTracking(level, chessPos, (byte) 1);
                    }
                }
            });
        }
    }
}