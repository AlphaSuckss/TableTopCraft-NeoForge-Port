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


public class MessageServerShowPreviousMove implements CustomPacketPayload
{
    public static final Type<MessageServerShowPreviousMove> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_show_previous_move"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerShowPreviousMove> STREAM_CODEC = StreamCodec.ofMember(MessageServerShowPreviousMove::serialize, MessageServerShowPreviousMove::deserialize);

    @Override
    public Type<MessageServerShowPreviousMove> type()
    {
        return TYPE;
    }

	private final BlockPos pos;
	
	public MessageServerShowPreviousMove(BlockPos pos)
	{
        this.pos = pos;
    }
	
	public void serialize(FriendlyByteBuf buf)
	{
		buf.writeBlockPos(pos);
	}
	
	public static MessageServerShowPreviousMove deserialize(FriendlyByteBuf buf)
	{
		BlockPos pos = buf.readBlockPos();
		return new MessageServerShowPreviousMove(pos);
	}
	
	public static void handle(MessageServerShowPreviousMove message, IPayloadContext ctx)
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
						chessBlockEntity.setShowPreviousMove(!chessBlockEntity.getShowPreviousMove());
						level.sendBlockUpdated(message.pos, level.getBlockState(chessPos), level.getBlockState(chessPos), 2);
			        }
				}
			});
		}
	}
}