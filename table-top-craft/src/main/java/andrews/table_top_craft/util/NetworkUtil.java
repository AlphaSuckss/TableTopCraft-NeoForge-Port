package andrews.table_top_craft.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;

import andrews.table_top_craft.network.client.*;
import andrews.table_top_craft.network.server.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;

public class NetworkUtil
{
	public static void openChessPieceSelectionFromServer(BlockPos pos, boolean isStandardSetUnlocked, boolean isClassicSetUnlocked, boolean isPandorasCreaturesSetUnlocked, ServerPlayer serverPlayer)
	{
		PacketDistributor.sendToPlayer(serverPlayer, new MessageClientOpenChessPieceSelectionScreen(pos, isStandardSetUnlocked, isClassicSetUnlocked, isPandorasCreaturesSetUnlocked));
	}

	public static void setChessAnimationForAllTracking(Level level, BlockPos pos, byte actionType, byte currentCord, byte destCord)
	{
		PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, new ChunkPos(pos), new MessageClientChessAnimationState(pos, actionType, currentCord, destCord));
	}

	public static void setChessAnimationForAllTracking(Level level, BlockPos pos, byte actionType)
	{
		NetworkUtil.setChessAnimationForAllTracking(level, pos, actionType, (byte) 0, (byte) 0);
	}

	public static void setConnectFourAnimationForAllTracking(Level level, BlockPos pos, byte destCord)
	{
		PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, new ChunkPos(pos), new MessageClientConnectFourAnimationState(pos, destCord));
	}

	public static void openChessPromotionFromServer(BlockPos pos, boolean isWhite, ServerPlayer serverPlayer)
	{
		PacketDistributor.sendToPlayer(serverPlayer, new MessageClientOpenChessPromotionScreen(pos, isWhite));
	}

	public static void playChesTimerSoundFromServer(Level level, BlockPos pos, byte id)
	{
		PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, new ChunkPos(pos), new MessageClientPlayChessTimerSound(pos, id));
	}

	public static void playChesParticlesFromServer(Level level, BlockPos pos, byte destCord, boolean isWhite, float xSpeed, float ySpeed, float zSpeed)
	{
		PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, new ChunkPos(pos), new MessageClientChessParticles(pos, destCord, isWhite, xSpeed, ySpeed, zSpeed));
	}

	@OnlyIn(Dist.CLIENT)
	public static void newChessGameMessage(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerNewChessGame(pos));
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void showTileInfoMessage(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerShowTileInfo(pos));
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void loadFENMessage(BlockPos pos, String FEN)
	{
		PacketDistributor.sendToServer(new MessageServerLoadFEN(pos, FEN));
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void showAvailableMovesMessage(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerShowAvailableMoves(pos));
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void showPreviousMoveMessage(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerShowPreviousMove(pos));
	}
	
	/**
	 * Sends a message to the server that the player pressed the set color button
	 * @param colorType The color that will be set, 0 for tile info, 1 for legal move
	 * @param pos The BlockPos of the ChessBlockEntity
	 * @param color The Color
	 */
	@OnlyIn(Dist.CLIENT)
	public static void setColorMessage(int colorType, BlockPos pos, String color)
	{
		PacketDistributor.sendToServer(new MessageServerSetColor(colorType, pos, color));
	}
	
	@OnlyIn(Dist.CLIENT)
	public static void useCustomPlateMessage(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerUseCustomPlate(pos));
	}
	
	/**
	 * Sends a message to the server that the player pressed the set colors button
	 * @param colorType The colors that will be set, 0 for board tiles, 1 for pieces
	 * @param pos The BlockPos of the ChessBlockEntity
	 * @param color The first Color for the White side
	 * @param color2 The second Color for the Black side
	 */
	@OnlyIn(Dist.CLIENT)
	public static void setColorsMessage(int colorType, BlockPos pos, String color, String color2)
	{
		PacketDistributor.sendToServer(new MessageServerSetColors(colorType, pos, color, color2));
	}

	@OnlyIn(Dist.CLIENT)
	public static void rotateChessPieceFigure(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerRotateChessPieceFigure(pos));
	}

	@OnlyIn(Dist.CLIENT)
	public static void doChessBoardInteraction(BlockPos pos, byte tileCoordinate)
	{
		PacketDistributor.sendToServer(new MessageServerDoChessBoardInteraction(pos, tileCoordinate));
	}

	@OnlyIn(Dist.CLIENT)
	public static void setChessPieceSet(BlockPos pos, int pieceSet)
	{
		PacketDistributor.sendToServer(new MessageServerSetPieceSet(pos, pieceSet));
	}

	@OnlyIn(Dist.CLIENT)
	public static void changePieceSet(BlockPos pos, byte value)
	{
		PacketDistributor.sendToServer(new MessageServerChangePieceSet(pos, value));
	}

	@OnlyIn(Dist.CLIENT)
	public static void changePieceType(BlockPos pos, byte value)
	{
		PacketDistributor.sendToServer(new MessageServerChangePieceType(pos, value));
	}

	@OnlyIn(Dist.CLIENT)
	public static void setPieceScale(BlockPos pos, double value)
	{
		PacketDistributor.sendToServer(new MessageServerChangePieceScale(pos, value));
	}

	@OnlyIn(Dist.CLIENT)
	public static void openGuiWithServerPlayer(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerOpenGUIWithServerPlayer(pos));
	}

	@OnlyIn(Dist.CLIENT)
	public static void adjustChessTimerTime(BlockPos pos, byte type, byte category)
	{
		PacketDistributor.sendToServer(new MessageServerAdjustChessTimerTime(pos, type, category));
	}

	/**
	 * Used to toggle the Piece Animations and Particle options for Chess tables
	 * @param pos Chess BlockPos
	 * @param type Which one to switch. 0 = Animations and 1 = Particles
	 */
	@OnlyIn(Dist.CLIENT)
	public static void toggleChessVisuals(BlockPos pos, byte type)
	{
		PacketDistributor.sendToServer(new MessageServerChessVisuals(pos, type));
	}

	@OnlyIn(Dist.CLIENT)
	public static void doPawnPromotion(BlockPos pos, byte type)
	{
		PacketDistributor.sendToServer(new MessageServerDoPawnPromotion(pos, type));
	}

	@OnlyIn(Dist.CLIENT)
	public static void resetChessTimerTime(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerResetChessTimer(pos));
	}

	@OnlyIn(Dist.CLIENT)
	public static void pauseChessTimerTime(BlockPos pos)
	{
		PacketDistributor.sendToServer(new MessageServerPauseChessTimer(pos));
	}

	@OnlyIn(Dist.CLIENT)
	public static void doConnectFourInteraction(BlockPos pos, byte column)
	{
		PacketDistributor.sendToServer(new MessageServerDoConnectFourInteraction(pos, column));
	}
}