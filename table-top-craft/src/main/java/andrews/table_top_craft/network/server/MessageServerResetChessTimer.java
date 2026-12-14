package andrews.table_top_craft.network.server;

import andrews.table_top_craft.util.PacketChecks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;
import net.minecraft.server.level.ServerPlayer;

import andrews.table_top_craft.block_entities.ChessTimerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerResetChessTimer implements CustomPacketPayload
{
    public static final Type<MessageServerResetChessTimer> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_reset_chess_timer"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerResetChessTimer> STREAM_CODEC = StreamCodec.ofMember(MessageServerResetChessTimer::serialize, MessageServerResetChessTimer::deserialize);

    @Override
    public Type<MessageServerResetChessTimer> type()
    {
        return TYPE;
    }

    private final BlockPos pos;

    public MessageServerResetChessTimer(BlockPos pos)
    {
        this.pos = pos;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
    }

    public static MessageServerResetChessTimer deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        return new MessageServerResetChessTimer(pos);
    }

    public static void handle(MessageServerResetChessTimer message, IPayloadContext ctx)
    {
        Player player = ((ServerPlayer) ctx.player());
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
                    if(blockEntity instanceof ChessTimerBlockEntity chessTimerBlockEntity)
                    {
                        chessTimerBlockEntity.resetTimers();
                        chessTimerBlockEntity.lastSwitchTime = 0;
                        level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 2);
                        level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
                        chessTimerBlockEntity.setChanged();
                    }
                }
            });
        }
    }
}