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


public class MessageClientConnectFourAnimationState implements CustomPacketPayload
{
    public static final Type<MessageClientConnectFourAnimationState> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "client_connect_four_animation_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageClientConnectFourAnimationState> STREAM_CODEC = StreamCodec.ofMember(MessageClientConnectFourAnimationState::serialize, MessageClientConnectFourAnimationState::deserialize);

    @Override
    public Type<MessageClientConnectFourAnimationState> type()
    {
        return TYPE;
    }

    public BlockPos pos;
    public byte destCord;


    public MessageClientConnectFourAnimationState(BlockPos pos, byte destCord)
    {
        this.pos = pos;
        this.destCord = destCord;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(this.pos);
        buf.writeByte(this.destCord);
    }

    public static MessageClientConnectFourAnimationState deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte destCord = buf.readByte();
        return new MessageClientConnectFourAnimationState(pos, destCord);
    }

    public static void handle(MessageClientConnectFourAnimationState message, IPayloadContext ctx)
    {
        if (true)
        {
            ctx.enqueueWork(() -> {
                ClientPacketHandlerClass.handleConnectFourAnimationPacket(message, ctx);
            });
        }
    }
}
