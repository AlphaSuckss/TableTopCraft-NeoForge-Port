package andrews.table_top_craft.network.client;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;

import andrews.table_top_craft.network.client.util.ClientPacketHandlerClass;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;


public class MessageClientOpenChessPromotionScreen implements CustomPacketPayload
{
    public static final Type<MessageClientOpenChessPromotionScreen> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "client_open_chess_promotion_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageClientOpenChessPromotionScreen> STREAM_CODEC = StreamCodec.ofMember(MessageClientOpenChessPromotionScreen::serialize, MessageClientOpenChessPromotionScreen::deserialize);

    @Override
    public Type<MessageClientOpenChessPromotionScreen> type()
    {
        return TYPE;
    }

    public BlockPos pos;
    public boolean isWhite;

    public MessageClientOpenChessPromotionScreen(BlockPos pos, boolean isWhite)
    {
        this.pos = pos;
        this.isWhite = isWhite;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(this.pos);
        buf.writeBoolean(this.isWhite);
    }

    public static MessageClientOpenChessPromotionScreen deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        boolean isWhite = buf.readBoolean();
        return new MessageClientOpenChessPromotionScreen(pos, isWhite);
    }

    public static void handle(MessageClientOpenChessPromotionScreen message, IPayloadContext ctx)
    {
        if (true)
        {
            ctx.enqueueWork(() ->
            {
                ClientPacketHandlerClass.handleOpenChessPromotionPacket(message, ctx);
            });
        }
    }
}