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
import andrews.table_top_craft.block_entities.ChessPieceFigureBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerSetColor implements CustomPacketPayload
{
    public static final Type<MessageServerSetColor> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_set_color"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerSetColor> STREAM_CODEC = StreamCodec.ofMember(MessageServerSetColor::serialize, MessageServerSetColor::deserialize);

    @Override
    public Type<MessageServerSetColor> type()
    {
        return TYPE;
    }

	private final int colorType;
	private final BlockPos pos;
	private final String color;
	
	public MessageServerSetColor(int colorType, BlockPos pos, String color)
	{
		this.colorType = colorType;
        this.pos = pos;
        this.color = color;
    }
	
	public void serialize(FriendlyByteBuf buf)
	{
		buf.writeInt(colorType);
		buf.writeBlockPos(pos);
		buf.writeUtf(color);
	}
	
	public static MessageServerSetColor deserialize(FriendlyByteBuf buf)
	{
		int colorType = buf.readInt();
		BlockPos pos = buf.readBlockPos();
		String color = buf.readUtf(32767);
		return new MessageServerSetColor(colorType, pos, color);
	}
	
	public static void handle(MessageServerSetColor message, IPayloadContext ctx)
	{
		Player player = ((ServerPlayer) ctx.player());
		BlockPos chessPos = message.pos;
		String color = message.color;
		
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
						switch(message.colorType)
						{
							case 0 -> chessBlockEntity.setTileInfoColor(color);
							case 1 -> chessBlockEntity.setLegalMoveColor(color);
							case 2 -> chessBlockEntity.setInvalidMoveColor(color);
							case 3 -> chessBlockEntity.setAttackMoveColor(color);
							case 4 -> chessBlockEntity.setPreviousMoveColor(color);
							case 5 -> chessBlockEntity.setCastleMoveColor(color);
						}
						level.sendBlockUpdated(message.pos, level.getBlockState(chessPos), level.getBlockState(chessPos), 2);
						chessBlockEntity.setChanged();
			        }
					else if(blockEntity instanceof ChessPieceFigureBlockEntity chessPieceFigureBlockEntity)
					{
//						switch(message.colorType)
//						{
//							case 6 -> chessPieceFigureBlockEntity.setPieceColor(color);
//						}
						chessPieceFigureBlockEntity.setPieceColor(color);
						level.sendBlockUpdated(message.pos, level.getBlockState(chessPos), level.getBlockState(chessPos), 2);
						chessPieceFigureBlockEntity.setChanged();
					}
				}
			});
		}
	}
}