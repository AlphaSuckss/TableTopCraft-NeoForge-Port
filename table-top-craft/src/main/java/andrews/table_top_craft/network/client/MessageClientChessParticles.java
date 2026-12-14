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


public class MessageClientChessParticles implements CustomPacketPayload
{
    public static final Type<MessageClientChessParticles> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "client_chess_particles"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageClientChessParticles> STREAM_CODEC = StreamCodec.ofMember(MessageClientChessParticles::serialize, MessageClientChessParticles::deserialize);

    @Override
    public Type<MessageClientChessParticles> type()
    {
        return TYPE;
    }

    public BlockPos pos;
    public byte destCord;
    public boolean isWhite;
    public float xSpeed;
    public float ySpeed;
    public float zSpeed;

    public MessageClientChessParticles(BlockPos pos, byte destCord, boolean isWhite, float xSpeed, float ySpeed, float zSpeed)
    {
        this.pos = pos;
        this.destCord = destCord;
        this.isWhite = isWhite;
        this.xSpeed = xSpeed;
        this.ySpeed = ySpeed;
        this.zSpeed = zSpeed;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(this.pos);
        buf.writeByte(this.destCord);
        buf.writeBoolean(this.isWhite);
        buf.writeFloat(this.xSpeed);
        buf.writeFloat(this.ySpeed);
        buf.writeFloat(this.zSpeed);
    }

    public static MessageClientChessParticles deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte destCord = buf.readByte();
        boolean isWhite = buf.readBoolean();
        float xSpeed = buf.readFloat();
        float ySpeed = buf.readFloat();
        float zSpeed = buf.readFloat();
        return new MessageClientChessParticles(pos, destCord, isWhite, xSpeed, ySpeed, zSpeed);
    }

    public static void handle(MessageClientChessParticles message, IPayloadContext ctx)
    {
        if (true)
        {
            ctx.enqueueWork(() ->
            {
                ClientPacketHandlerClass.handlePlayChessParticlesPacket(message, ctx);
            });
        }
    }
}