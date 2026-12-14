package andrews.table_top_craft.network.server;

import andrews.table_top_craft.util.PacketChecks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;

import andrews.table_top_craft.block_entities.ConnectFourBlockEntity;
import andrews.table_top_craft.criteria.TTCCriteriaTriggers;
import andrews.table_top_craft.util.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerDoConnectFourInteraction implements CustomPacketPayload
{
    public static final Type<MessageServerDoConnectFourInteraction> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_do_connect_four_interaction"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerDoConnectFourInteraction> STREAM_CODEC = StreamCodec.ofMember(MessageServerDoConnectFourInteraction::serialize, MessageServerDoConnectFourInteraction::deserialize);

    @Override
    public Type<MessageServerDoConnectFourInteraction> type()
    {
        return TYPE;
    }

    private final BlockPos pos;
    private final byte column;

    public MessageServerDoConnectFourInteraction(BlockPos pos, byte column)
    {
        this.pos = pos;
        this.column = column;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
        buf.writeByte(column);
    }

    public static MessageServerDoConnectFourInteraction deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte column = buf.readByte();
        return new MessageServerDoConnectFourInteraction(pos, column);
    }

    public static void handle(MessageServerDoConnectFourInteraction message, IPayloadContext ctx)
    {
        ServerPlayer player = ((ServerPlayer) ctx.player());
        BlockPos pos = message.pos;
        byte column = message.column;

        if (true)
        {
            ctx.enqueueWork(() ->
            {
                if(player != null)
                {
                    Level level = player.level();
                    if (!PacketChecks.canUse(player, pos)) return;
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if(blockEntity instanceof ConnectFourBlockEntity connectFourBlockEntity)
                    {
                        // Port: no moves once the game is won, and only real columns.
                        if(column < 0 || column >= connectFourBlockEntity.getColumns().length || connectFourBlockEntity.hasFourInARow())
                            return;
                        connectFourBlockEntity.addPieceToColumn(column);
                        level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 2);
                        connectFourBlockEntity.setChanged();

                        if(!level.isClientSide() && connectFourBlockEntity.hasFourInARow())
                            TTCCriteriaTriggers.MAKE_CONNECT_FOUR_VICTORY_MOVE.get().trigger(player);

                        NetworkUtil.setConnectFourAnimationForAllTracking(level, pos, (byte) (connectFourBlockEntity.getTopPieceInColumn(column) + 6 * column));
                    }
                }
            });
        }
    }
}