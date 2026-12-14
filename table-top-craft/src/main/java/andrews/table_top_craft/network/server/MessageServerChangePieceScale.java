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


public class MessageServerChangePieceScale implements CustomPacketPayload
{
    public static final Type<MessageServerChangePieceScale> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_change_piece_scale"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerChangePieceScale> STREAM_CODEC = StreamCodec.ofMember(MessageServerChangePieceScale::serialize, MessageServerChangePieceScale::deserialize);

    @Override
    public Type<MessageServerChangePieceScale> type()
    {
        return TYPE;
    }

    private final BlockPos pos;
    private final double value;

    public MessageServerChangePieceScale(BlockPos pos, double value)
    {
        this.pos = pos;
        this.value = value;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
        buf.writeDouble(value);
    }

    public static MessageServerChangePieceScale deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        double value = buf.readDouble();
        return new MessageServerChangePieceScale(pos, value);
    }

    public static void handle(MessageServerChangePieceScale message, IPayloadContext ctx)
    {
        Player player = ((ServerPlayer) ctx.player());
        BlockPos blockPos = message.pos;
        double value = message.value;

        if (true)
        {
            ctx.enqueueWork(() ->
            {
                if(player != null)
                {
                    Level level = player.level();
                    if (!PacketChecks.canUse(player, blockPos)) return;
                    BlockEntity blockEntity = level.getBlockEntity(blockPos);
                    // We make sure the TileEntity is a ChessPieceFigureBlockEntity
                    if(blockEntity instanceof ChessPieceFigureBlockEntity chessPieceFigureBlockEntity)
                    {
                        chessPieceFigureBlockEntity.setPieceScale(value);
                        level.sendBlockUpdated(message.pos, level.getBlockState(blockPos), level.getBlockState(blockPos), 2);
                        chessPieceFigureBlockEntity.setChanged();
                    }
                }
            });
        }
    }
}