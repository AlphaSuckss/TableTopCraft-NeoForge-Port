package andrews.table_top_craft.network.server;

import andrews.table_top_craft.util.PacketChecks;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import andrews.table_top_craft.util.Reference;
import net.minecraft.server.level.ServerPlayer;

import andrews.table_top_craft.block_entities.ChessTimerBlockEntity;
import andrews.table_top_craft.screens.chess_timer.buttons.ChessTimerTimeAlteringButton.TimeCategory;
import andrews.table_top_craft.screens.chess_timer.buttons.ChessTimerTimeAlteringButton.TimeModifierType;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Arrays;

public class MessageServerAdjustChessTimerTime implements CustomPacketPayload
{
    public static final Type<MessageServerAdjustChessTimerTime> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Reference.MODID, "server_adjust_chess_timer_time"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageServerAdjustChessTimerTime> STREAM_CODEC = StreamCodec.ofMember(MessageServerAdjustChessTimerTime::serialize, MessageServerAdjustChessTimerTime::deserialize);

    @Override
    public Type<MessageServerAdjustChessTimerTime> type()
    {
        return TYPE;
    }

    private final BlockPos pos;
    private final byte type;
    private final byte category;

    public MessageServerAdjustChessTimerTime(BlockPos pos, byte type, byte category)
    {
        this.pos = pos;
        this.type = type;
        this.category = category;
    }

    public void serialize(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(pos);
        buf.writeByte(type);
        buf.writeByte(category);
    }

    public static MessageServerAdjustChessTimerTime deserialize(FriendlyByteBuf buf)
    {
        BlockPos pos = buf.readBlockPos();
        byte type = buf.readByte();
        byte category = buf.readByte();
        return new MessageServerAdjustChessTimerTime(pos, type, category);
    }

    public static void handle(MessageServerAdjustChessTimerTime message, IPayloadContext ctx)
    {
        Player player = ((ServerPlayer) ctx.player());
        BlockPos pos = message.pos;
        TimeModifierType type = Arrays.stream(TimeModifierType.values()).filter(e -> e.getIdx() == message.type).findFirst().orElse(null);
        TimeCategory category = Arrays.stream(TimeCategory.values()).filter(e -> e.getIdx() == message.category).findFirst().orElse(null);

        if (true)
        {
            ctx.enqueueWork(() ->
            {
                if(player != null && type != null && category != null)
                {
                    Level level = player.level();
                    if (!PacketChecks.canUse(player, pos)) return;
                    BlockEntity blockEntity = level.getBlockEntity(pos);
                    if(blockEntity instanceof ChessTimerBlockEntity chessTimerBlockEntity)
                    {
                        if(category.getIdx() < 3) {
                            chessTimerBlockEntity.modifyLeftTimer(type.getModifier() * category.getMillis());
                        } else {
                            chessTimerBlockEntity.modifyRightTimer(type.getModifier() * category.getMillis());
                        }
                        chessTimerBlockEntity.lastSwitchTime = 0;
                        level.sendBlockUpdated(pos, level.getBlockState(pos), level.getBlockState(pos), 2);
                        level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
                        chessTimerBlockEntity.setChanged();
                    }
                }
            });
        }
    }
}