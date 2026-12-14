package andrews.table_top_craft.network.server;

import andrews.table_top_craft.util.PacketChecks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;
import net.minecraft.server.level.ServerPlayer;

import andrews.table_top_craft.objects.blocks.ChessTimerBlock;
import andrews.table_top_craft.util.NetworkUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;


public class MessageServerPauseChessTimer implements CustomPacketPayload
{
    public static final Type<MessageServerPauseChessTimer> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_pause_chess_timer"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerPauseChessTimer> STREAM_CODEC = StreamCodec.ofMember(MessageServerPauseChessTimer::serialize, MessageServerPauseChessTimer::deserialize);

    @Override
    public Type<MessageServerPauseChessTimer> type()
    {
        return TYPE;
    }

    private final BlockPos pos;

    public MessageServerPauseChessTimer(BlockPos pos)
    {
        this.pos = pos;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
    }

    public static MessageServerPauseChessTimer deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        return new MessageServerPauseChessTimer(pos);
    }

    public static void handle(MessageServerPauseChessTimer message, IPayloadContext ctx)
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
                    if (!(level.getBlockState(pos).getBlock() instanceof ChessTimerBlock)) return;
                    level.setBlock(pos, level.getBlockState(pos).setValue(ChessTimerBlock.PRESSED_BUTTON, ChessTimerBlock.PressedButton.NONE), 2);
                    NetworkUtil.playChesTimerSoundFromServer(level, pos, (byte) 0);
                }
            });
        }
    }
}