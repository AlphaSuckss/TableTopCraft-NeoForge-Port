package andrews.table_top_craft.network.server;

import andrews.table_top_craft.util.PacketChecks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;
import net.minecraft.server.level.ServerPlayer;

import andrews.table_top_craft.block_entities.ChessPieceFigureBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerRotateChessPieceFigure implements CustomPacketPayload
{
    public static final Type<MessageServerRotateChessPieceFigure> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_rotate_chess_piece_figure"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerRotateChessPieceFigure> STREAM_CODEC = StreamCodec.ofMember(MessageServerRotateChessPieceFigure::serialize, MessageServerRotateChessPieceFigure::deserialize);

    @Override
    public Type<MessageServerRotateChessPieceFigure> type()
    {
        return TYPE;
    }

    private final BlockPos pos;

    public MessageServerRotateChessPieceFigure(BlockPos pos)
    {
        this.pos = pos;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
    }

    public static MessageServerRotateChessPieceFigure deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        return new MessageServerRotateChessPieceFigure(pos);
    }

    public static void handle(MessageServerRotateChessPieceFigure message, IPayloadContext ctx)
    {
        Player player = ((ServerPlayer) ctx.player());
        BlockPos chessPieceFigurePos = message.pos;

        if (true)
        {
            ctx.enqueueWork(() ->
            {
                if(player != null)
                {
                    Level level = player.level();
                    if (!PacketChecks.canUse(player, chessPieceFigurePos)) return;
                    BlockEntity blockEntity = level.getBlockEntity(chessPieceFigurePos);
                    // We make sure the TileEntity is a ChessBlockEntity
                    if(blockEntity instanceof ChessPieceFigureBlockEntity chessPieceFigureBlockEntity)
                    {
                        chessPieceFigureBlockEntity.setRotateChessPieceFigure(!chessPieceFigureBlockEntity.getRotateChessPieceFigure());
                        level.sendBlockUpdated(message.pos, level.getBlockState(chessPieceFigurePos), level.getBlockState(chessPieceFigurePos), 2);
                    }
                }
            });
        }
    }
}