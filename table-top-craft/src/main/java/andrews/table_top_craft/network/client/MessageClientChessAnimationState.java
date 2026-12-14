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


public class MessageClientChessAnimationState implements CustomPacketPayload
{
    public static final Type<MessageClientChessAnimationState> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "client_chess_animation_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageClientChessAnimationState> STREAM_CODEC = StreamCodec.ofMember(MessageClientChessAnimationState::serialize, MessageClientChessAnimationState::deserialize);

    @Override
    public Type<MessageClientChessAnimationState> type()
    {
        return TYPE;
    }

    public BlockPos pos;
    public byte actionType;
    public byte currentCord;
    public byte destCord;


    public MessageClientChessAnimationState(BlockPos pos, byte actionType, byte currentCord, byte destCord)
    {
        this.pos = pos;
        this.actionType = actionType;
        this.currentCord = currentCord;
        this.destCord = destCord;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(this.pos);
        buf.writeByte(this.actionType);
        buf.writeByte(this.currentCord);
        buf.writeByte(this.destCord);
    }

    public static MessageClientChessAnimationState deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte actionType = buf.readByte();
        byte currentCord = buf.readByte();
        byte destCord = buf.readByte();
        return new MessageClientChessAnimationState(pos, actionType, currentCord, destCord);
    }

    public static void handle(MessageClientChessAnimationState message, IPayloadContext ctx)
    {
        if (true)
        {
            ctx.enqueueWork(() ->
            {
                // We have to use this to avoid calling Screen on the server
                ClientPacketHandlerClass.handleChessAnimationPacket(message, ctx);
            });
        }
    }
}