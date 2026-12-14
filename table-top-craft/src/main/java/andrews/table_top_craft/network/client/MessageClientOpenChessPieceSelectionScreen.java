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


public class MessageClientOpenChessPieceSelectionScreen implements CustomPacketPayload
{
    public static final Type<MessageClientOpenChessPieceSelectionScreen> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "client_open_chess_piece_selection_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageClientOpenChessPieceSelectionScreen> STREAM_CODEC = StreamCodec.ofMember(MessageClientOpenChessPieceSelectionScreen::serialize, MessageClientOpenChessPieceSelectionScreen::deserialize);

    @Override
    public Type<MessageClientOpenChessPieceSelectionScreen> type()
    {
        return TYPE;
    }

    public BlockPos pos;
    public boolean isStandardSetUnlocked;
    public boolean isClassicSetUnlocked;
    public boolean isPandorasCreaturesSetUnlocked;

    public MessageClientOpenChessPieceSelectionScreen(BlockPos pos, boolean isStandardSetUnlocked, boolean isClassicSetUnlocked, boolean isPandorasCreaturesSetUnlocked)
    {
        this.pos = pos;
        this.isStandardSetUnlocked = isStandardSetUnlocked;
        this.isClassicSetUnlocked = isClassicSetUnlocked;
        this.isPandorasCreaturesSetUnlocked = isPandorasCreaturesSetUnlocked;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(this.pos);
        buf.writeBoolean(this.isStandardSetUnlocked);
        buf.writeBoolean(this.isClassicSetUnlocked);
        buf.writeBoolean(this.isPandorasCreaturesSetUnlocked);
    }

    public static MessageClientOpenChessPieceSelectionScreen deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        boolean isStandardSetUnlocked = buf.readBoolean();
        boolean isClassicSetUnlocked = buf.readBoolean();
        boolean isPandorasCreaturesSetUnlocked = buf.readBoolean();
        return new MessageClientOpenChessPieceSelectionScreen(pos, isStandardSetUnlocked, isClassicSetUnlocked, isPandorasCreaturesSetUnlocked);
    }

    public static void handle(MessageClientOpenChessPieceSelectionScreen message, IPayloadContext ctx)
    {
        if (true)
        {
            ctx.enqueueWork(() ->
            {
                // We have to use this to avoid calling Screen on the server
                ClientPacketHandlerClass.handleOpenChessPieceSelectionPacket(message, ctx);
            });
        }
    }
}