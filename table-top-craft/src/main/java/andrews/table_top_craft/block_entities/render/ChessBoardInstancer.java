package andrews.table_top_craft.block_entities.render;

import andrews.table_top_craft.animation.system.core.AnimationHandler;
import andrews.table_top_craft.block_entities.ChessBlockEntity;
import andrews.table_top_craft.block_entities.model.chess.GhostModel;
import andrews.table_top_craft.game_logic.chess.PieceColor;
import andrews.table_top_craft.game_logic.chess.board.Board;
import andrews.table_top_craft.game_logic.chess.board.BoardUtils;
import andrews.table_top_craft.game_logic.chess.board.ChessMoveLog;
import andrews.table_top_craft.game_logic.chess.board.moves.BaseMove;
import andrews.table_top_craft.game_logic.chess.board.tiles.BaseChessTile;
import andrews.table_top_craft.game_logic.chess.pieces.BasePiece;
import andrews.table_top_craft.objects.blocks.ChessBlock;
import andrews.table_top_craft.util.*;
import andrews.table_top_craft.util.instancing.PieceLod;
import com.github.andrew0030.pandora_core.modules.fastlib.render.CullBox;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.InstanceData;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.PacoInstancingLevel;
import com.github.andrew0030.pandora_core.modules.instancer.state.PaCoShaderStateShard;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveBufferBuilder;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveDrawData;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveVBO;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.InstanceFormat;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.BatchData;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.BatchKey;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.instancing.InstancedBlockEntityRenderer;
import com.google.common.primitives.Ints;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4x3f;
import org.joml.Quaternionf;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

import static andrews.table_top_craft.block_entities.render.ChessTileEntityRenderer.*;

public class ChessBoardInstancer extends InstancedBlockEntityRenderer<ChessBlockEntity> {
    private final PoseStack poseStack = new PoseStack();
    private final Matrix4f cpyPose = new Matrix4f();
    private final Matrix3f cpyNorm = new Matrix3f();
    // Port: reused per piece instead of allocating one per piece per frame.
    private final Quaternionf quat = new Quaternionf();
    private boolean rootAtRest;
    private int lod;
    private static final double PIECE_HEIGHT = 0.17;
	
	CollectiveVBO vbo;
	
    public ChessBoardInstancer(InstanceFormat format, CollectiveVBO vbo) {
        super(format);
		this.vbo = vbo;
    }

    private final BatchKey LINE_KEY = new BatchKey() {
        public void flush(CollectiveDrawData data) {
            RenderSystem.polygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_LINE);
            vbo().setupData(data, TTCShaders.CHESS_INSTANCED);
            data.upload();
            vbo().drawWithShader(
                    RenderSystem.getModelViewMatrix(),
                    RenderSystem.getProjectionMatrix(),
                    RenderSystem.getShader()
            );
            RenderSystem.polygonMode(GL11.GL_FRONT_AND_BACK, GL11.GL_FILL);
        }
    };

    private void animate(
            PoseStack poseStack, ChessBlockEntity tileEntityIn, PieceColor pieceColor,
            boolean isWhiteInCheckmate, boolean isBlackInCheckmate, float pct,
            GhostModel ghostModel, int currentCoordinate, Board board
    ) {
        // The dance the Pieces do when you check mate the enemy
        if (isWhiteInCheckmate && pieceColor.isBlack()) {
	        poseStack.translate(0.0F, (float) Math.abs(Math.sin((Minecraft.getInstance().player.tickCount + pct) / 2.5)) * -0.05F, 0F);
	        poseStack.mulPose(Axis.ZN.rotationDegrees((float) Math.cos((Minecraft.getInstance().player.tickCount + pct) / 2.5) * 10));
        } else if (isBlackInCheckmate && pieceColor.isWhite()) {
            poseStack.translate(0.0F, (float) Math.abs(Math.sin((Minecraft.getInstance().player.tickCount + pct) / 2.5)) * -0.05F, 0F);
            poseStack.mulPose(Axis.ZN.rotationDegrees((float) Math.cos((Minecraft.getInstance().player.tickCount + pct) / 2.5) * 10));
        }

        // Port: the root part only moves while the board's place animation plays; skip it when it is at rest.
        if (!rootAtRest) {
            poseStack.translate(CHESS_SCALE * ghostModel.root.x * 0.5F, CHESS_SCALE * ghostModel.root.y * 0.5F, CHESS_SCALE * ghostModel.root.z * 0.5F);
            if (AnimationHandler.getElapsedSeconds(tileEntityIn.placedState) > tileEntityIn.placedState.getInTime())
                poseStack.mulPose(quat.rotationZYX(ghostModel.root.zRot, ghostModel.root.yRot, ghostModel.root.xRot));
            poseStack.scale(ghostModel.root.xScale, ghostModel.root.yScale, ghostModel.root.zScale);
        }

        if (currentCoordinate == tileEntityIn.selectedPiecePos) {
            poseStack.translate(CHESS_SCALE * ghostModel.selected.x * 0.5F, CHESS_SCALE * ghostModel.selected.y * 0.5F, CHESS_SCALE * ghostModel.selected.z * 0.5F);
            poseStack.mulPose(quat.rotationZYX(ghostModel.selected.zRot, ghostModel.selected.yRot, ghostModel.selected.xRot));
        }

        if (tileEntityIn.moveState != null) {
            // Moved chess piece
            if (tileEntityIn.currentCord == currentCoordinate) {
                poseStack.translate(CHESS_SCALE * ghostModel.moved.x * 0.5F, CHESS_SCALE * ghostModel.moved.y * 0.5F, CHESS_SCALE * ghostModel.moved.z * 0.5F);
                poseStack.mulPose(quat.rotationZYX(ghostModel.moved.zRot, ghostModel.moved.yRot, ghostModel.moved.xRot));
            }
            // Affected chess piece
            if (tileEntityIn.destCord == currentCoordinate) {
                poseStack.translate(CHESS_SCALE * ghostModel.affected.x * 0.5F, CHESS_SCALE * ghostModel.affected.y * 0.5F, CHESS_SCALE * ghostModel.affected.z * 0.5F);
                poseStack.mulPose(quat.rotationZYX(ghostModel.affected.zRot, ghostModel.affected.yRot, ghostModel.affected.xRot));
                poseStack.scale(ghostModel.affected.xScale, ghostModel.affected.yScale, ghostModel.affected.zScale);
            }
            // White Castle Moves
            if (tileEntityIn.currentCord == 60)
                if (board.getTile(60).getPiece().getPieceType().isKing())
                    if ((tileEntityIn.destCord == 62 && currentCoordinate == 63) || (tileEntityIn.destCord == 58 && currentCoordinate == 56)) {
                        poseStack.translate(CHESS_SCALE * ghostModel.affected.x * 0.5F, CHESS_SCALE * ghostModel.affected.y * 0.5F, CHESS_SCALE * ghostModel.affected.z * 0.5F);
                        poseStack.mulPose(quat.rotationZYX(ghostModel.affected.zRot, ghostModel.affected.yRot, ghostModel.affected.xRot));
                    }
            // Black Castle Moves
            if (tileEntityIn.currentCord == 4)
                if (board.getTile(4).getPiece().getPieceType().isKing())
                    if ((tileEntityIn.destCord == 6 && currentCoordinate == 7) || (tileEntityIn.destCord == 2 && currentCoordinate == 0)) {
                        poseStack.translate(CHESS_SCALE * ghostModel.affected.x * 0.5F, CHESS_SCALE * ghostModel.affected.y * 0.5F, CHESS_SCALE * ghostModel.affected.z * 0.5F);
                        poseStack.mulPose(quat.rotationZYX(ghostModel.affected.zRot, ghostModel.affected.yRot, ghostModel.affected.xRot));
                    }

            // White En Passant Move
            if (board.getTile(tileEntityIn.currentCord).getPiece().getPieceColor().isWhite() && tileEntityIn.currentCord / 8 == 3)
                if ((tileEntityIn.currentCord % 8) - (tileEntityIn.destCord % 8) == -1 || (tileEntityIn.currentCord % 8) - (tileEntityIn.destCord % 8) == 1)
                    if (board.getTile(tileEntityIn.destCord).getPiece() == null)
                        if (currentCoordinate == tileEntityIn.destCord + 8) {
                            poseStack.translate(CHESS_SCALE * ghostModel.affected.x * 0.5F, CHESS_SCALE * ghostModel.affected.y * 0.5F, CHESS_SCALE * ghostModel.affected.z * 0.5F);
                            poseStack.mulPose(quat.rotationZYX(ghostModel.affected.zRot, ghostModel.affected.yRot, ghostModel.affected.xRot));
                            poseStack.scale(ghostModel.affected.xScale, ghostModel.affected.yScale, ghostModel.affected.zScale);
                        }
            // Black En Passant Move
            if (board.getTile(tileEntityIn.currentCord).getPiece().getPieceColor().isBlack() && tileEntityIn.currentCord / 8 == 4)
                if ((tileEntityIn.currentCord % 8) - (tileEntityIn.destCord % 8) == -1 || (tileEntityIn.currentCord % 8) - (tileEntityIn.destCord % 8) == 1)
                    if (board.getTile(tileEntityIn.destCord).getPiece() == null)
                        if (currentCoordinate == tileEntityIn.destCord - 8) {
                            poseStack.translate(CHESS_SCALE * ghostModel.affected.x * 0.5F, CHESS_SCALE * ghostModel.affected.y * 0.5F, CHESS_SCALE * ghostModel.affected.z * 0.5F);
                            poseStack.mulPose(quat.rotationZYX(ghostModel.affected.zRot, ghostModel.affected.yRot, ghostModel.affected.xRot));
                            poseStack.scale(ghostModel.affected.xScale, ghostModel.affected.yScale, ghostModel.affected.zScale);
                        }
        }
    }
	
	private static final int numTypes = BasePiece.PieceType.values().length;
	private final InstanceData[] dCache = new InstanceData[numTypes];
	
	/** Port: set while drawing straight into a vertex buffer, for boards on a ship (see SubLevels). */
	private PoseStack directStack;
	private com.mojang.blaze3d.vertex.VertexConsumer directBuffer;
	private int directLight, directOverlay;

	/**
	 * Port: draws the pieces of a board without instancing, into the buffer of a block entity renderer whose pose stack
	 * is at the board's block corner. Used for boards on a Sable sub-level, whose renderer moves them with the ship.
	 */
	public void renderDirect(ChessBlockEntity board, float pct, PoseStack stack, net.minecraft.client.renderer.MultiBufferSource buffers, int light, int overlay) {
		if (board.getLevel() == null || DrawScreenHelper.CHESS_PIECE_MODEL.getCollectiveVBO() == null) return;
		directStack = stack;
		directBuffer = buffers.getBuffer(RenderType.entitySolid(ShaderCompatTexture.SHADER_COMPAT_WHITE));
		directLight = light;
		directOverlay = overlay;
		try {
			BlockPos pos = board.getBlockPos();
			// The detail level comes from how far the board is on screen, which the pose stack already knows.
			Matrix4f at = stack.last().pose();
			Vec3 camera = new Vec3(pos.getX() - at.m30(), pos.getY() - at.m31(), pos.getZ() - at.m32());
			draw(board.getLevel(), board, pos, null, pct, camera);
		} finally {
			directStack = null;
			directBuffer = null;
		}
	}

	@Override
    public void render(PacoInstancingLevel ilevel, ChessBlockEntity tileEntityIn, BlockPos pos, BatchData batchData, float pct, Vec3 vec3) {
		draw((Level) ilevel, tileEntityIn, pos, batchData, pct, vec3);
	}

	private void draw(Level level, ChessBlockEntity tileEntityIn, BlockPos pos, BatchData batchData, float pct, Vec3 vec3) {
        Board board = tileEntityIn.getBoard();
        if (board == null) return;
		boolean direct = directStack != null;
		
		InstanceData[] dCache = this.dCache;
		java.util.Arrays.fill(dCache, null);

        BasePiece.PieceModelSet boardSet = BasePiece.PieceModelSet.get(tileEntityIn.getPieceSet() + 1);
	    if (boardSet == null) return;
	    // Port: one detail level for the whole board, from the distance to its centre. Pieces are ~0.17 blocks tall.
	    double dx = pos.getX() + 0.5 - vec3.x, dy = pos.getY() + 0.9 - vec3.y, dz = pos.getZ() + 0.5 - vec3.z;
	    lod = PieceLod.select(dx * dx + dy * dy + dz * dz, PIECE_HEIGHT);

		recording = null; // in case an earlier call threw while recording
	    
	    GhostModel ghostModel = getInstance().ghostModel;
	    ghostModel.updateAnimations(tileEntityIn, pct);
	    var root = ghostModel.root;
	    rootAtRest = root.x == 0 && root.y == 0 && root.z == 0 && root.xRot == 0 && root.yRot == 0 && root.zRot == 0
			    && root.xScale == 1 && root.yScale == 1 && root.zScale == 1;
		
        CollectiveDrawData batchDataStandard = direct ? null : batchData.buildBatch(ChessFigureInstancer.STANDARD_KEY);
        CollectiveDrawData batchDataLine = direct ? null : batchData.buildBatch(LINE_KEY);

        boolean isWhiteInCheckmate = tileEntityIn.isWhiteCheckMate();
        boolean isBlackInCheckmate = tileEntityIn.isBlackCheckMate();

        Direction facing = Direction.NORTH;
        if (tileEntityIn.hasLevel()) {
            BlockState blockstate = tileEntityIn.getBlockState();
            if (blockstate.getBlock() instanceof ChessBlock)
                facing = blockstate.getValue(ChessBlock.FACING);
        }
		
		// Port: while nothing on the board moves, the piece poses relative to the board block stay the same. They are
		// recorded once (by running the code below with the block corner as the camera) and replayed every frame and
		// pass with only the camera offset added, instead of rebuilding 32+ matrices per board twice a frame.
		Vec3 camera = vec3;
		boolean still = rootAtRest && atRest(ghostModel.selected) && atRest(ghostModel.moved) && atRest(ghostModel.affected)
				&& tileEntityIn.moveState == null && !isWhiteInCheckmate && !isBlackInCheckmate
				&& !(tileEntityIn.getSourceTile() != null && tileEntityIn.getHumanMovedPiece() != null);
		if (still && !direct) {
			int taken = tileEntityIn.getMoveLog().size();
			if (tileEntityIn.pieceRenderCache instanceof PieceCache cache && cache.matches(board, facing, taken)) {
				// Light changes on game ticks, so a still board looks it up once per tick, not twice per frame.
				if (cache.lightTime != level.getGameTime()) {
					cache.lightTime = level.getGameTime();
					cache.light = packLight(level, pos);
				}
				replay(cache, tileEntityIn, pos, camera, boardSet, batchDataStandard, cache.light, dCache);
				return;
			}
			recording = new PieceCache(board, facing, taken);
			vec3 = new Vec3(pos.getX(), pos.getY(), pos.getZ());
		}

		int lightmapCoord = direct ? directLight : packLight(level, pos);
		if (direct) vec3 = new Vec3(pos.getX(), pos.getY(), pos.getZ());
		// Port: one translation worked out in doubles. Two float steps (camera, then block) lose up to a few blocks
		// far from the origin, such as on a Sable sub-level about 20 million blocks out.
        poseStack.translate(
				pos.getX() - vec3.x + 0.5D,
		        pos.getY() - vec3.y + 0.9D,
		        pos.getZ() - vec3.z + 0.5D
        );
        poseStack.scale(1.0F, -1.0F, -1.0F);
        switch (facing) {
            default:
            case NORTH:
                poseStack.mulPose(YN_180);
                break;
            case SOUTH:
                break;
            case WEST:
                poseStack.mulPose(YN_270);
                break;
            case EAST:
                poseStack.mulPose(YN_90);
        }

		// move piece to center of the first tile and to the surface of the board
	    {
		    double tx = (CHESS_SCALE / 2D) + (CHESS_SCALE * 3);
		    double ty = (1 / 16D) * 2.4D;
		    double tz = (CHESS_SCALE / 2D) + (CHESS_SCALE * -4);
		    poseStack.translate(tx, ty, tz);
	    }

        /* get board colors */
        int white = tileEntityIn.getWhitePiecesColor();
        int black = tileEntityIn.getBlackPiecesColor();
        float wR = NBTColorSaving.getRed(white) / 255F;
        float wG = NBTColorSaving.getGreen(white) / 255F;
        float wB = NBTColorSaving.getBlue(white) / 255F;
        float bR = NBTColorSaving.getRed(black) / 255F;
        float bG = NBTColorSaving.getGreen(black) / 255F;
        float bB = NBTColorSaving.getBlue(black) / 255F;


        // mem efficient push pose
        cpyPose.set(poseStack.last().pose());
        cpyNorm.set(poseStack.last().normal());

		Matrix4f pose = poseStack.last().pose();
		Matrix3f norm = poseStack.last().normal();
		
        int currentCoordinate = -1;
        /* loop */
        for (int rank = 0; rank < BoardUtils.NUM_TILES_PER_ROW; rank++) {
            for (int column = 0; column < BoardUtils.NUM_TILES_PER_ROW; column++) {
                currentCoordinate++;

                // Sets the piece to selected if it is indeed selected
                BaseChessTile tile = board.getTile(currentCoordinate);

                // Render all the Pieces
                if (tile.isTileOccupied()) {
                    BasePiece piece = tile.getPiece();
                    PieceColor pieceColor = piece.getPieceColor();
                    BasePiece.PieceType pieceType = piece.getPieceType();

                    // Offsets the Piece that is about to be rendered to the current Tile
	                pose.translate(CHESS_SCALE * -column, 0.0f, CHESS_SCALE * rank);

                    // We rotate the Piece 180 Degrees if its White and supposed to face the other way
                    if (pieceColor.isWhite())
//                        poseStack.mulPose(YN_180);
	                    pose.scale(-1, 1, -1);

                    animate(
                            poseStack, tileEntityIn, pieceColor,
                            isWhiteInCheckmate, isBlackInCheckmate, pct,
                            ghostModel, currentCoordinate, board
                    );
	                
	                pose.scale(CHESS_PIECE_SCALE, -CHESS_PIECE_SCALE, -CHESS_PIECE_SCALE);
	                
	                boolean isSelectedPiece = tile == tileEntityIn.getSourceTile() && tileEntityIn.getHumanMovedPiece() != null;
                    // Renders The Chess Piece
                    if (isSelectedPiece) {
                        // this happens so infrequently that there's no real purpose to precomputation
                        Color colorW = new Color(Math.round(255 * wR), Math.round(255 * wG), Math.round(255 * wB));
                        float brightnessW = (0.2126F * colorW.getRed()) + (0.7152F * colorW.getGreen()) + (0.0722F * colorW.getBlue());
                        Color colorB = new Color(Math.round(255 * bR), Math.round(255 * bG), Math.round(255 * bB));
                        float brightnessB = (0.2126F * colorB.getRed()) + (0.7152F * colorB.getGreen()) + (0.0722F * colorB.getBlue());

                        Color colorAW = brightnessW > 128 ? colorW.darker(0.8F, 0.0F) : colorW.brighter(0.8F, 0.0F);
                        Color colorAB = brightnessB > 128 ? colorB.darker(0.8F, 0.0F) : colorB.brighter(0.8F, 0.0F);
                        // Depending on the render mode we call the corresponding renderer
                        renderPiece(
		                        pose, boardSet, pieceType, pieceColor,
                                colorAW.getRed() / 255F, colorAW.getGreen() / 255F, colorAW.getBlue() / 255F,
                                colorAB.getRed() / 255F, colorAB.getGreen() / 255F, colorAB.getBlue() / 255F,
                                batchDataStandard, lightmapCoord, dCache
                        );

                        if (direct) {
                            pose.set(cpyPose);
                            norm.set(cpyNorm);
                            continue; // no wireframe outline without instancing; the changed colour still shows it
                        }
                        pose.scale(1.001F, 1.001F, 1.001F);
                        float whiteLines = brightnessW * 0.5F / 255F;
                        float blackLines = brightnessB * 0.5F / 255F;
                        renderPiece(
		                        pose, boardSet, pieceType, pieceColor,
                                whiteLines, whiteLines, whiteLines,
                                blackLines, blackLines, blackLines,
                                batchDataLine, lightmapCoord, null
                        );
                    } else {
                        // Depending on the render mode we call the corresponding renderer
                        renderPiece(
		                        pose, boardSet, pieceType, pieceColor,
                                wR, wG, wB,
                                bR, bG, bB,
                                batchDataStandard, lightmapCoord, dCache
                        );
                    }

                    // mem efficient pop pose
                    pose.set(cpyPose);
	                norm.set(cpyNorm);
                }
            }
        }

        // Renders the taken pieces in the piece storage bellow the chess plate
        // Moves the pieces down into the taken Pieces area
        poseStack.translate(0D, -(1 / 16D) * 2.4D, 0D);
        poseStack.translate(CHESS_SCALE * -6.5D, 0.58725D, 0.0625D);
        renderTakenPieces(
                boardSet, poseStack, tileEntityIn, lightmapCoord, batchDataStandard,
                wR, wG, wB, bR, bG, bB, dCache
        );

        poseStack.setIdentity();

        if (recording != null) {
            PieceCache cache = recording;
            recording = null;
            tileEntityIn.pieceRenderCache = cache;
            replay(cache, tileEntityIn, pos, camera, boardSet, batchDataStandard, lightmapCoord, dCache);
        }
    }

    private static int packLight(Level level, BlockPos pos) {
        return LightTexture.pack(level.getBrightness(LightLayer.BLOCK, pos), level.getBrightness(LightLayer.SKY, pos));
    }

    private static boolean atRest(net.minecraft.client.model.geom.ModelPart part) {
        return part.x == 0 && part.y == 0 && part.z == 0 && part.xRot == 0 && part.yRot == 0 && part.zRot == 0
                && part.xScale == 1 && part.yScale == 1 && part.zScale == 1;
    }

    private static final BasePiece.PieceType[] TYPES = BasePiece.PieceType.values();
    private final Matrix4f replayPose = new Matrix4f();

    private void replay(PieceCache cache, ChessBlockEntity be, BlockPos pos, Vec3 camera, BasePiece.PieceModelSet boardSet,
                        CollectiveDrawData data, int light, InstanceData[] dCache) {
        int white = be.getWhitePiecesColor();
        int black = be.getBlackPiecesColor();
        float wR = NBTColorSaving.getRed(white) / 255F, wG = NBTColorSaving.getGreen(white) / 255F, wB = NBTColorSaving.getBlue(white) / 255F;
        float bR = NBTColorSaving.getRed(black) / 255F, bG = NBTColorSaving.getGreen(black) / 255F, bB = NBTColorSaving.getBlue(black) / 255F;
        // The recorded poses are relative to the block corner; this moves them to the camera (pre-multiplied translation).
        float ox = (float) (pos.getX() - camera.x), oy = (float) (pos.getY() - camera.y), oz = (float) (pos.getZ() - camera.z);
        for (int i = 0; i < cache.count; i++) {
            Matrix4f m = cache.poses[i];
            replayPose.set(m).m30(m.m30() + ox).m31(m.m31() + oy).m32(m.m32() + oz);
            renderPiece(replayPose, boardSet, TYPES[cache.types[i]], cache.whites[i] ? PieceColor.WHITE : PieceColor.BLACK,
                    wR, wG, wB, bR, bG, bB, data, light, dCache);
        }
    }

    /** The piece poses of a still board, relative to its block corner. */
    private static final class PieceCache {
        final Board board;
        final Direction facing;
        final int moveLogSize;
        long lightTime = Long.MIN_VALUE;
        int light;
        int count;
        byte[] types = new byte[48];
        boolean[] whites = new boolean[48];
        Matrix4f[] poses = new Matrix4f[48];

        PieceCache(Board board, Direction facing, int moveLogSize) {
            this.board = board;
            this.facing = facing;
            this.moveLogSize = moveLogSize;
        }

        boolean matches(Board board, Direction facing, int moveLogSize) {
            return this.board == board && this.facing == facing && this.moveLogSize == moveLogSize;
        }

        void add(BasePiece.PieceType type, boolean white, Matrix4f pose) {
            if (count == types.length) {
                types = java.util.Arrays.copyOf(types, count * 2);
                whites = java.util.Arrays.copyOf(whites, count * 2);
                poses = java.util.Arrays.copyOf(poses, count * 2);
            }
            types[count] = (byte) type.ordinal();
            whites[count] = white;
            poses[count++] = new Matrix4f(pose);
        }
    }

    private PieceCache recording;

    private final List<BasePiece> whiteTakenPieces = new ArrayList<>();
    private final List<BasePiece> blackTakenPieces = new ArrayList<>();

    private void renderTakenPieces(
            BasePiece.PieceModelSet boardSet, PoseStack stack, ChessBlockEntity chessBlockEntity, int packedLight, CollectiveDrawData data,
            float wR, float wG, float wB, float bR, float bG, float bB, InstanceData[] dCache
    ) {
        ChessMoveLog moveLog = chessBlockEntity.getMoveLog();

        for (final BaseMove move : moveLog.getMoves()) {
            if (move.isAttack()) {
                final BasePiece takenPiece = move.getAttackedPiece();

                if (takenPiece.getPieceColor().isWhite()) {
                    whiteTakenPieces.add(takenPiece);
                } else if (takenPiece.getPieceColor().isBlack()) {
                    blackTakenPieces.add(takenPiece);
                } else {
                    throw new RuntimeException("Attempted to get a Piece that had no PieceColor");
                }
            }
        }

        /* GiantLuigi4: hey just so you know, you probably will want to move this sorting out of render code */
        // Sorts all White Taken Pieces depending on their Value
        whiteTakenPieces.sort((piece1, piece2) -> Ints.compare(piece2.getPieceValue(), piece1.getPieceValue()));
        // Sorts all Black Taken Pieces depending on their Value
        blackTakenPieces.sort((piece1, piece2) -> Ints.compare(piece2.getPieceValue(), piece1.getPieceValue()));

        // mem efficient push pose
        cpyPose.set(poseStack.last().pose());
        cpyNorm.set(poseStack.last().normal());
        // draw
        renderTakenPiecesFigures(boardSet, stack, chessBlockEntity, whiteTakenPieces, true, packedLight, data, wR, wG, wB, bR, bG, bB, dCache);
        renderTakenPiecesFigures(boardSet, stack, chessBlockEntity, blackTakenPieces, false, packedLight, data, wR, wG, wB, bR, bG, bB, dCache);

        // We have to clear the lists, otherwise we end up with the endless army of endlessness
        /* GiantLuigi4: lol */
        whiteTakenPieces.clear();
        blackTakenPieces.clear();
    }

    private void renderTakenPiecesFigures(
            BasePiece.PieceModelSet boardSet, PoseStack stack, ChessBlockEntity chessBlockEntity, final List<BasePiece> pieceList, final boolean isWhite, int packedLight, CollectiveDrawData data,
            float wR, float wG, float wB, float bR, float bG, float bB, InstanceData[] dCache
    ) {
        int currentCoordinate = -1;
        int currentRank = 0;

        for (final BasePiece piece : pieceList) {
            if (currentCoordinate < 7) {
                currentCoordinate++;
            } else {
                currentCoordinate = 0;
                currentRank += 1;
            }

            // Rotates the Pieces if they are white so they face the player
            if (isWhite)
                stack.mulPose(YN_180);

            if (!isWhite)
                stack.translate((CHESS_SCALE * 0.855D) * 7D, 0.0D, 0.0625D * 12);
            stack.translate((CHESS_SCALE * 0.855D) * -currentCoordinate, 0.0D, CHESS_SCALE * -currentRank);
            stack.scale(CHESS_PIECE_SCALE, -CHESS_PIECE_SCALE, -CHESS_PIECE_SCALE);

            // Depending on the render mode we call the corresponding renderer
            renderPiece(
		            poseStack.last().pose(), boardSet, piece.getPieceType(), piece.getPieceColor(),
                    wR, wG, wB, bR, bG, bB,
                    data, packedLight, dCache
            );
            // mem efficient pop pose
            poseStack.last().pose().set(cpyPose);
            poseStack.last().normal().set(cpyNorm);
        }
    }
	
	protected CollectiveVBO vbo() {
		return DrawScreenHelper.CHESS_PIECE_MODEL.getCollectiveVBO();
	}

    private void renderPiece(
            Matrix4f pose, BasePiece.PieceModelSet pieceSet,
            BasePiece.PieceType pieceType, PieceColor pieceColor,
            float wR, float wG, float wB, float bR, float bG, float bB,
            CollectiveDrawData data, int lightmapCoord,
            InstanceData[] dCache
    ) {
        if (recording != null) {
            recording.add(pieceType, pieceColor.isWhite(), pose);
            return;
        }
        if (directStack != null) {
            com.github.andrew0030.pandora_core.client.render.obj.ObjModel model = DrawScreenHelper.CHESS_PIECE_MODEL.getModel(pieceSet, pieceType, lod);
            if (model == null) return;
            directStack.pushPose();
            directStack.mulPose(pose);
            if (pieceColor.isWhite()) model.renderAsQuads(directStack, directBuffer, wR, wG, wB, directLight, directOverlay);
            else model.renderAsQuads(directStack, directBuffer, bR, bG, bB, directLight, directOverlay);
            directStack.popPose();
            return;
        }
        CollectiveBufferBuilder.MeshRange range = DrawScreenHelper.getBuffer(
                pieceSet, pieceType, lod
        );

        if (range == null) return;
		
		InstanceData dat = null;
		if (dCache != null)
			dat = dCache[pieceType.ordinal()];
		if (dat == null) {
			data.writeMesh(range);
			data.activateData();
			
			dat = data.getWriting();
			if (dCache != null)
				dCache[pieceType.ordinal()] = dat;
		}

        dat.ensureInstance();
        dat.writeMatrix(pose);
        if (pieceColor.isWhite()) {
            dat.writeFloat(wR, wG, wB, 1);
        } else {
            dat.writeFloat(bR, bG, bB, 1);
        }
        dat.writeInt(lightmapCoord);

        dat.finishInstance();
    }

    @Override
    public void flush(PacoInstancingLevel level, BatchData batchData) {
	    RenderSystem.setShaderFogShape(FogShape.SPHERE);
	    RenderType type = TTCRenderTypes.getChessPieceSolid(
			    ShaderCompatTexture.SHADER_COMPAT_WHITE
	    );
	    type.setupRenderState();
	    PaCoShaderStateShard shaderShard = TTCShaders.CHESS_INSTANCED_SHARD;
	    if (shaderShard.shouldRender()) {
		    RenderSystem.getShader().apply();
		    vbo().bind();
		    batchData.flush();
		    vbo().unbindVBO();
	    }
	    type.clearRenderState();
	    RenderSystem.setShaderFogShape(FogShape.CYLINDER);
    }
	
	@Override
	public boolean shouldRender(ChessBlockEntity object, Vec3 pCameraPos) {
		if (object.getBoard() == null)
			return false;
		// Port: boards on a Sable sub-level (a Create Aeronautics ship) are drawn by ChessTileEntityRenderer instead.
		if (SubLevels.isOnSubLevel(object))
			return false;
		return super.shouldRender(object, pCameraPos);
	}
	
	@Override
	public void getCullBox(CullBox box, PacoInstancingLevel level, ChessBlockEntity chessBlockEntity, BlockPos pos) {
		float bottom = chessBlockEntity.getMoveLog().size() == 0 ? (12 / 16f) : (5 / 16f);
		box.set(
				pos.getX(),
				pos.getY() + bottom,
				pos.getZ(),
				pos.getX() + 1,
				pos.getY() + (17 / 16f),
				pos.getZ() + 1
		);
	}
}
