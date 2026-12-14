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
import andrews.table_top_craft.objects.blocks.ChessBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;


public class MessageServerUseCustomPlate implements CustomPacketPayload
{
    public static final Type<MessageServerUseCustomPlate> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_use_custom_plate"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerUseCustomPlate> STREAM_CODEC = StreamCodec.ofMember(MessageServerUseCustomPlate::serialize, MessageServerUseCustomPlate::deserialize);

    @Override
    public Type<MessageServerUseCustomPlate> type()
    {
        return TYPE;
    }

	private final BlockPos pos;
	
	public MessageServerUseCustomPlate(BlockPos pos)
	{
        this.pos = pos;
    }
	
	public void serialize(FriendlyByteBuf buf)
	{
		buf.writeBlockPos(pos);
	}
	
	public static MessageServerUseCustomPlate deserialize(FriendlyByteBuf buf)
	{
		BlockPos pos = buf.readBlockPos();
		return new MessageServerUseCustomPlate(pos);
	}
	
	public static void handle(MessageServerUseCustomPlate message, IPayloadContext ctx)
	{
		Player player = ((ServerPlayer) ctx.player());
		BlockPos chessPos = message.pos;
		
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
						if(chessBlockEntity.getUseCustomPlate())
						{
							chessBlockEntity.setUseCustomPlate(false);
							level.setBlockAndUpdate(message.pos, level.getBlockState(message.pos).setValue(ChessBlock.SHOW_PLATE, true));
						}
						else
						{
							chessBlockEntity.setUseCustomPlate(true);
							level.setBlockAndUpdate(message.pos, level.getBlockState(message.pos).setValue(ChessBlock.SHOW_PLATE, false));
						}
						level.sendBlockUpdated(message.pos, level.getBlockState(chessPos), level.getBlockState(chessPos), 2);
			        }
				}
			});
		}
	}
}