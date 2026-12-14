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


public class MessageServerChangePieceSet implements CustomPacketPayload
{
    public static final Type<MessageServerChangePieceSet> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_change_piece_set"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerChangePieceSet> STREAM_CODEC = StreamCodec.ofMember(MessageServerChangePieceSet::serialize, MessageServerChangePieceSet::deserialize);

    @Override
    public Type<MessageServerChangePieceSet> type()
    {
        return TYPE;
    }

    private final BlockPos pos;
    private final byte value;

    public MessageServerChangePieceSet(BlockPos pos, byte value)
    {
        this.pos = pos;
        this.value = value;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
        buf.writeByte(value);
    }

    public static MessageServerChangePieceSet deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte value = buf.readByte();
        return new MessageServerChangePieceSet(pos, value);
    }

    public static void handle(MessageServerChangePieceSet message, IPayloadContext ctx)
    {
        Player player = ((ServerPlayer) ctx.player());
        BlockPos blockPos = message.pos;
        byte value = message.value;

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
                        int currentSet = chessPieceFigureBlockEntity.getPieceSet();
                        if(value > 0)
                        {
                            if (currentSet < 3)
                                chessPieceFigureBlockEntity.setPieceSet(++currentSet);
                            else
                                chessPieceFigureBlockEntity.setPieceSet(1);
                        }
                        else if(value < 0)
                        {
                            if (currentSet > 1)
                                chessPieceFigureBlockEntity.setPieceSet(--currentSet);
                            else
                                chessPieceFigureBlockEntity.setPieceSet(3);
                        }
                        level.sendBlockUpdated(message.pos, level.getBlockState(blockPos), level.getBlockState(blockPos), 2);
                        chessPieceFigureBlockEntity.setChanged();
                    }
                }
            });
        }
    }
}