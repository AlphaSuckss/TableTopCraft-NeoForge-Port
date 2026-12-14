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


public class MessageServerSetColors implements CustomPacketPayload
{
    public static final Type<MessageServerSetColors> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_set_colors"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerSetColors> STREAM_CODEC = StreamCodec.ofMember(MessageServerSetColors::serialize, MessageServerSetColors::deserialize);

    @Override
    public Type<MessageServerSetColors> type()
    {
        return TYPE;
    }

	private final int colorType;
	private final BlockPos pos;
	private final String color;
	private final String color2;
	
	public MessageServerSetColors(int colorType, BlockPos pos, String color, String color2)
	{
		this.colorType = colorType;
        this.pos = pos;
        this.color = color;
        this.color2 = color2;
    }
	
	public void serialize(FriendlyByteBuf buf)
	{
		buf.writeInt(colorType);
		buf.writeBlockPos(pos);
		buf.writeUtf(color);
		buf.writeUtf(color2);
	}
	
	public static MessageServerSetColors deserialize(FriendlyByteBuf buf)
	{
		int colorType = buf.readInt();
		BlockPos pos = buf.readBlockPos();
		String color = buf.readUtf(32767);
		String color2 = buf.readUtf(32767);
		return new MessageServerSetColors(colorType, pos, color, color2);
	}
	
	public static void handle(MessageServerSetColors message, IPayloadContext ctx)
	{
		Player player = ((ServerPlayer) ctx.player());
		BlockPos chessPos = message.pos;
		String color = message.color;
		String color2 = message.color2;
		
		if (true)
		{
			ctx.enqueueWork(() ->
			{
				if(player != null)
				{
					Level level = player.level();
					if (!PacketChecks.canUse(player, chessPos)) return;
					BlockEntity blockEntity = level.getBlockEntity(chessPos);
					// We make sure the TileEntity is a ChessBlockEntity
					if(blockEntity instanceof ChessBlockEntity chessBlockEntity)
			        {
						switch (message.colorType)
						{
							case 0 ->
							{
								chessBlockEntity.setWhiteTilesColor(color);
								chessBlockEntity.setBlackTilesColor(color2);
							}
							case 1 ->
							{
								chessBlockEntity.setWhitePiecesColor(color);
								chessBlockEntity.setBlackPiecesColor(color2);
							}
						}
						level.sendBlockUpdated(message.pos, level.getBlockState(chessPos), level.getBlockState(chessPos), 2);
						chessBlockEntity.setChanged();
			        }
				}
			});
		}
	}
}