package andrews.table_top_craft.block_entities.render;

import andrews.table_top_craft.util.instancing.PieceLod;

import andrews.table_top_craft.block_entities.ChessPieceFigureBlockEntity;
import andrews.table_top_craft.game_logic.chess.pieces.BasePiece;
import andrews.table_top_craft.objects.blocks.ChessPieceFigureBlock;
import andrews.table_top_craft.util.*;
import com.github.andrew0030.pandora_core.modules.fastlib.render.CullBox;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveBufferBuilder;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveDrawData;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveVBO;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.InstanceFormat;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.BatchData;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.BatchKey;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.PacoInstancingLevel;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.instancing.InstancedBlockEntityRenderer;
import com.github.andrew0030.pandora_core.modules.instancer.state.PaCoShaderStateShard;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.github.andrew0030.pandora_core.client.render.obj.ObjModel;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class ChessFigureInstancer extends InstancedBlockEntityRenderer<ChessPieceFigureBlockEntity> {
    private final Matrix4f matrix = new Matrix4f();
    private final Quaternionf quat = new Quaternionf();
	CollectiveVBO vbo;
	
    public ChessFigureInstancer(InstanceFormat format, CollectiveVBO vbo) {
        super(format);
		this.vbo = vbo;
    }

    protected static CollectiveVBO vbo() {
        return DrawScreenHelper.CHESS_PIECE_MODEL.getCollectiveVBO();
    }

    public static final BatchKey STANDARD_KEY = new BatchKey() {
        public void flush(CollectiveDrawData data) {
            vbo().setupData(data, TTCShaders.CHESS_INSTANCED);
            data.upload();
            vbo().drawWithShader(
                    RenderSystem.getModelViewMatrix(),
                    RenderSystem.getProjectionMatrix(),
                    RenderSystem.getShader()
            );
        }
    };

	@Override
	public boolean shouldRender(ChessPieceFigureBlockEntity object, Vec3 cameraPos) {
		// Port: figures on a Sable sub-level (a Create Aeronautics ship) are drawn by FigureSubLevelRenderer instead.
		return !SubLevels.isOnSubLevel(object) && super.shouldRender(object, cameraPos);
	}

	private PoseStack directStack;
	private VertexConsumer directBuffer;
	private int directLight, directOverlay;

	/** Port: draws the figure without instancing into a block entity renderer's buffer; the pose stack is at the block corner. */
	public void renderDirect(ChessPieceFigureBlockEntity figure, float pct, PoseStack stack, MultiBufferSource buffers, int light, int overlay) {
		if (figure.getLevel() == null || DrawScreenHelper.CHESS_PIECE_MODEL.getCollectiveVBO() == null) return;
		directStack = stack;
		directBuffer = buffers.getBuffer(RenderType.entitySolid(ShaderCompatTexture.SHADER_COMPAT_WHITE));
		directLight = light;
		directOverlay = overlay;
		try {
			BlockPos pos = figure.getBlockPos();
			Matrix4f at = stack.last().pose();
			draw(figure.getLevel(), figure, pos, null, pct, new Vec3(pos.getX() - at.m30(), pos.getY() - at.m31(), pos.getZ() - at.m32()));
		} finally {
			directStack = null;
			directBuffer = null;
		}
	}

    @Override
    public void render(PacoInstancingLevel ilevel, ChessPieceFigureBlockEntity blockEntity, BlockPos pos, BatchData batchData, float pct, Vec3 camera) {
		draw((Level) ilevel, blockEntity, pos, batchData, pct, camera);
	}

	private void draw(Level level, ChessPieceFigureBlockEntity blockEntity, BlockPos pos, BatchData batchData, float pct, Vec3 camera) {
	    BasePiece.PieceModelSet set = BasePiece.PieceModelSet.get(blockEntity.getPieceSet());
	    if (set == null) return;
	    BasePiece.PieceType piece = BasePiece.PieceType.get(blockEntity.getPieceType());
	    if (piece == null) return; // 0 until the server has picked a type
	    int lod;
	    // Port: detail level from on-screen size. A figure is ~1.6 model units tall at 5/16 block per unit, times its scale.
	    double dx = pos.getX() + 0.5 - camera.x, dy = pos.getY() + 0.5 - camera.y, dz = pos.getZ() + 0.5 - camera.z;
	    double height = 1.6 * 0.3125 * (blockEntity.hasLevel() ? blockEntity.getPieceScale() : 1);
	    CollectiveBufferBuilder.MeshRange pawnBuffer = DrawScreenHelper.getBuffer(
			    set,
			    piece,
			    lod = PieceLod.select(dx * dx + dy * dy + dz * dz, height)
	    );
	    // prevent the world from catching on fire
	    if (pawnBuffer == null)
		    return;
	    
	    if (directStack != null) camera = new Vec3(pos.getX(), pos.getY(), pos.getZ());
		

        int rotation = 0;
        if (blockEntity.hasLevel()) {
            BlockState blockstate = blockEntity.getBlockState();
            if (blockstate.getBlock() instanceof ChessPieceFigureBlock) {
                rotation = blockstate.getValue(ChessPieceFigureBlock.ROTATION);
            }
        }

        Matrix4f matrix3f = this.matrix.identity(); // Port: reused, not allocated per figure per frame
		// Port: worked out in doubles; two float steps lose precision far from the origin (Sable sub-levels).
        matrix3f.translate((float) (pos.getX() - camera.x + 0.5), (float) (pos.getY() - camera.y + 0.125), (float) (pos.getZ() - camera.z + 0.5));

        Quaternionf rotationQuat = this.quat.rotationY((float) Math.toRadians(-rotation * 22.5F));
        if (blockEntity.getRotateChessPieceFigure())
            rotationQuat.rotateY((float) Math.toRadians(-(Minecraft.getInstance().player.tickCount + pct)));

        float scale = 0.0625F * 5;
        if (blockEntity.hasLevel())
            scale *= (float) blockEntity.getPieceScale();

        matrix3f.scale(scale, scale, scale);
        if (blockEntity.getPieceName() != null && blockEntity.getPieceName().equals("Lyzantra")) {
            rotationQuat.rotateZ((float) Math.toRadians(-180));
//            matrix3f.translate((float) 0.0D, (float) (-0.4D), (float) 0.0D);
            matrix3f.translate((float) 0.0D, (float) (1.75D), (float) 0.0D);
        }
		matrix3f.rotate(rotationQuat);
	    
	    float red = NBTColorSaving.getRed(blockEntity.getPieceColor()) / 255F;
	    float green = NBTColorSaving.getGreen(blockEntity.getPieceColor()) / 255F;
	    float blue = NBTColorSaving.getBlue(blockEntity.getPieceColor()) / 255F;
		if (blockEntity.getPieceName() != null && blockEntity.getPieceName().equals("andrew_")) {
			int tickCount = Minecraft.getInstance().player.tickCount;
			float value = ((tickCount % 180) + pct) * 2;
			Color color = new Color(0, 0, 0).fromHSV(value, 1.0F, 1.0F);
			red = color.getRed() / 255f;
			green = color.getGreen() / 255f;
			blue = color.getBlue() / 255f;
		}

        if (directStack != null) {
            ObjModel model = DrawScreenHelper.CHESS_PIECE_MODEL.getModel(set, piece, lod);
            if (model == null) return;
            directStack.pushPose();
            directStack.mulPose(matrix3f);
            model.renderAsQuads(directStack, directBuffer, red, green, blue, directLight, directOverlay);
            directStack.popPose();
            return;
        }

        CollectiveDrawData data = batchData.buildBatch(STANDARD_KEY);
        data.writeMesh(pawnBuffer);
        data.ensureInstance();
        data.activateData();
        data.writeMatrix(matrix3f);
        int $$0 = LightTexture.pack(
                level.getBrightness(LightLayer.BLOCK, pos),
                level.getBrightness(LightLayer.SKY, pos)
        );
		
        data.writeFloat(red, green, blue, 1);

        data.writeInt($$0);

        data.finishInstance();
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
	public void getCullBox(CullBox box, PacoInstancingLevel level, ChessPieceFigureBlockEntity object, BlockPos pos) {
		box.set(object.getRenderBoundingBox());
	}
}
