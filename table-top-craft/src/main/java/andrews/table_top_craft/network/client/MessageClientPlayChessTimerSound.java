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


public class MessageClientPlayChessTimerSound implements CustomPacketPayload
{
    public static final Type<MessageClientPlayChessTimerSound> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "client_play_chess_timer_sound"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageClientPlayChessTimerSound> STREAM_CODEC = StreamCodec.ofMember(MessageClientPlayChessTimerSound::serialize, MessageClientPlayChessTimerSound::deserialize);

    @Override
    public Type<MessageClientPlayChessTimerSound> type()
    {
        return TYPE;
    }

    public BlockPos pos;
    public byte id;

    public MessageClientPlayChessTimerSound(BlockPos pos, byte id)
    {
        this.pos = pos;
        this.id = id;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(this.pos);
        buf.writeByte(this.id);
    }

    public static MessageClientPlayChessTimerSound deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte id = buf.readByte();
        return new MessageClientPlayChessTimerSound(pos, id);
    }

    public static void handle(MessageClientPlayChessTimerSound message, IPayloadContext ctx)
    {
        if (true)
        {
            ctx.enqueueWork(() ->
            {
                ClientPacketHandlerClass.handlePlayChessTimerSoundPacket(message, ctx);
            });
        }
    }
}