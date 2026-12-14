package andrews.table_top_craft.network;

import andrews.table_top_craft.network.client.MessageClientChessAnimationState;
import andrews.table_top_craft.network.client.MessageClientChessParticles;
import andrews.table_top_craft.network.client.MessageClientConnectFourAnimationState;
import andrews.table_top_craft.network.client.MessageClientOpenChessPieceSelectionScreen;
import andrews.table_top_craft.network.client.MessageClientOpenChessPromotionScreen;
import andrews.table_top_craft.network.client.MessageClientPlayChessTimerSound;
import andrews.table_top_craft.network.server.MessageServerAdjustChessTimerTime;
import andrews.table_top_craft.network.server.MessageServerChangePieceScale;
import andrews.table_top_craft.network.server.MessageServerChangePieceSet;
import andrews.table_top_craft.network.server.MessageServerChangePieceType;
import andrews.table_top_craft.network.server.MessageServerChessVisuals;
import andrews.table_top_craft.network.server.MessageServerDoChessBoardInteraction;
import andrews.table_top_craft.network.server.MessageServerDoConnectFourInteraction;
import andrews.table_top_craft.network.server.MessageServerDoPawnPromotion;
import andrews.table_top_craft.network.server.MessageServerLoadFEN;
import andrews.table_top_craft.network.server.MessageServerNewChessGame;
import andrews.table_top_craft.network.server.MessageServerOpenGUIWithServerPlayer;
import andrews.table_top_craft.network.server.MessageServerPauseChessTimer;
import andrews.table_top_craft.network.server.MessageServerResetChessTimer;
import andrews.table_top_craft.network.server.MessageServerRotateChessPieceFigure;
import andrews.table_top_craft.network.server.MessageServerSetColor;
import andrews.table_top_craft.network.server.MessageServerSetColors;
import andrews.table_top_craft.network.server.MessageServerSetPieceSet;
import andrews.table_top_craft.network.server.MessageServerShowAvailableMoves;
import andrews.table_top_craft.network.server.MessageServerShowPreviousMove;
import andrews.table_top_craft.network.server.MessageServerShowTileInfo;
import andrews.table_top_craft.network.server.MessageServerUseCustomPlate;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class TTCNetwork
{
    public static final String NETWORK_PROTOCOL = "1";

    /** NeoForge port: SimpleChannel became one payload type per message, registered here on the mod bus. */
    public static void register(RegisterPayloadHandlersEvent event)
    {
        PayloadRegistrar registrar = event.registrar(NETWORK_PROTOCOL);
        registrar.playToClient(MessageClientChessAnimationState.TYPE, MessageClientChessAnimationState.STREAM_CODEC, MessageClientChessAnimationState::handle);
        registrar.playToClient(MessageClientChessParticles.TYPE, MessageClientChessParticles.STREAM_CODEC, MessageClientChessParticles::handle);
        registrar.playToClient(MessageClientConnectFourAnimationState.TYPE, MessageClientConnectFourAnimationState.STREAM_CODEC, MessageClientConnectFourAnimationState::handle);
        registrar.playToClient(MessageClientOpenChessPieceSelectionScreen.TYPE, MessageClientOpenChessPieceSelectionScreen.STREAM_CODEC, MessageClientOpenChessPieceSelectionScreen::handle);
        registrar.playToClient(MessageClientOpenChessPromotionScreen.TYPE, MessageClientOpenChessPromotionScreen.STREAM_CODEC, MessageClientOpenChessPromotionScreen::handle);
        registrar.playToClient(MessageClientPlayChessTimerSound.TYPE, MessageClientPlayChessTimerSound.STREAM_CODEC, MessageClientPlayChessTimerSound::handle);
        registrar.playToServer(MessageServerAdjustChessTimerTime.TYPE, MessageServerAdjustChessTimerTime.STREAM_CODEC, MessageServerAdjustChessTimerTime::handle);
        registrar.playToServer(MessageServerChangePieceScale.TYPE, MessageServerChangePieceScale.STREAM_CODEC, MessageServerChangePieceScale::handle);
        registrar.playToServer(MessageServerChangePieceSet.TYPE, MessageServerChangePieceSet.STREAM_CODEC, MessageServerChangePieceSet::handle);
        registrar.playToServer(MessageServerChangePieceType.TYPE, MessageServerChangePieceType.STREAM_CODEC, MessageServerChangePieceType::handle);
        registrar.playToServer(MessageServerChessVisuals.TYPE, MessageServerChessVisuals.STREAM_CODEC, MessageServerChessVisuals::handle);
        registrar.playToServer(MessageServerDoChessBoardInteraction.TYPE, MessageServerDoChessBoardInteraction.STREAM_CODEC, MessageServerDoChessBoardInteraction::handle);
        registrar.playToServer(MessageServerDoConnectFourInteraction.TYPE, MessageServerDoConnectFourInteraction.STREAM_CODEC, MessageServerDoConnectFourInteraction::handle);
        registrar.playToServer(MessageServerDoPawnPromotion.TYPE, MessageServerDoPawnPromotion.STREAM_CODEC, MessageServerDoPawnPromotion::handle);
        registrar.playToServer(MessageServerLoadFEN.TYPE, MessageServerLoadFEN.STREAM_CODEC, MessageServerLoadFEN::handle);
        registrar.playToServer(MessageServerNewChessGame.TYPE, MessageServerNewChessGame.STREAM_CODEC, MessageServerNewChessGame::handle);
        registrar.playToServer(MessageServerOpenGUIWithServerPlayer.TYPE, MessageServerOpenGUIWithServerPlayer.STREAM_CODEC, MessageServerOpenGUIWithServerPlayer::handle);
        registrar.playToServer(MessageServerPauseChessTimer.TYPE, MessageServerPauseChessTimer.STREAM_CODEC, MessageServerPauseChessTimer::handle);
        registrar.playToServer(MessageServerResetChessTimer.TYPE, MessageServerResetChessTimer.STREAM_CODEC, MessageServerResetChessTimer::handle);
        registrar.playToServer(MessageServerRotateChessPieceFigure.TYPE, MessageServerRotateChessPieceFigure.STREAM_CODEC, MessageServerRotateChessPieceFigure::handle);
        registrar.playToServer(MessageServerSetColor.TYPE, MessageServerSetColor.STREAM_CODEC, MessageServerSetColor::handle);
        registrar.playToServer(MessageServerSetColors.TYPE, MessageServerSetColors.STREAM_CODEC, MessageServerSetColors::handle);
        registrar.playToServer(MessageServerSetPieceSet.TYPE, MessageServerSetPieceSet.STREAM_CODEC, MessageServerSetPieceSet::handle);
        registrar.playToServer(MessageServerShowAvailableMoves.TYPE, MessageServerShowAvailableMoves.STREAM_CODEC, MessageServerShowAvailableMoves::handle);
        registrar.playToServer(MessageServerShowPreviousMove.TYPE, MessageServerShowPreviousMove.STREAM_CODEC, MessageServerShowPreviousMove::handle);
        registrar.playToServer(MessageServerShowTileInfo.TYPE, MessageServerShowTileInfo.STREAM_CODEC, MessageServerShowTileInfo::handle);
        registrar.playToServer(MessageServerUseCustomPlate.TYPE, MessageServerUseCustomPlate.STREAM_CODEC, MessageServerUseCustomPlate::handle);
    }
}
