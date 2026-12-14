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
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerChessVisuals implements CustomPacketPayload
{
    public static final Type<MessageServerChessVisuals> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_chess_visuals"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerChessVisuals> STREAM_CODEC = StreamCodec.ofMember(MessageServerChessVisuals::serialize, MessageServerChessVisuals::deserialize);

    @Override
    public Type<MessageServerChessVisuals> type()
    {
        return TYPE;
    }

    private final BlockPos pos;
    private final byte type;

    public MessageServerChessVisuals(BlockPos pos, byte type)
    {
        this.pos = pos;
        this.type = type;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
        buf.writeByte(type);
    }

    public static MessageServerChessVisuals deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte type = buf.readByte();
        return new MessageServerChessVisuals(pos, type);
    }

    public static void handle(MessageServerChessVisuals message, IPayloadContext ctx)
    {
        Player player = ((ServerPlayer) ctx.player());
        BlockPos pos = message.pos;
        byte type = message.type;

        if (true)
        {
            ctx.enqueueWork(() ->
            {
                if (player != null)
                {
                    Level level = player.level();
                    if (!PacketChecks.canUse(player, pos)) return;
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if (blockEntity instanceof ChessBlockEntity chessBlockEntity)
                    {
                        switch (type) {
                            default -> chessBlockEntity.setPlayPieceAnimations(!chessBlockEntity.getPlayPieceAnimations());
                            case 1 -> chessBlockEntity.setDisplayParticles(!chessBlockEntity.getDisplayParticles());
                        }
                        level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 2);
                        chessBlockEntity.setChanged();
                    }
                }
            });
        }
    }
}