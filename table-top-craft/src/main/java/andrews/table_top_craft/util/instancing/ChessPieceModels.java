package andrews.table_top_craft.util.instancing;

import andrews.table_top_craft.game_logic.chess.pieces.BasePiece.PieceModelSet;
import andrews.table_top_craft.game_logic.chess.pieces.BasePiece.PieceType;
import andrews.table_top_craft.util.Triple;
import com.github.andrew0030.pandora_core.client.render.AcceleratedVBO;
import com.github.andrew0030.pandora_core.client.render.BufferBuilderUtils;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveBufferBuilder;
import com.github.andrew0030.pandora_core.modules.instancer.collective.CollectiveVBO;
import com.github.andrew0030.pandora_core.client.render.obj.MeshSimplifier;
import com.github.andrew0030.pandora_core.client.render.obj.ObjModel;
import com.github.andrew0030.pandora_core.utils.shader_checker.ShaderChecker;
import com.mojang.blaze3d.vertex.*;
import com.mojang.datafixers.util.Pair;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.HashMap;

@OnlyIn(Dist.CLIENT)
public class ChessPieceModels {
	private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
	private static CollectiveVBO collectiveVBO;
	//    private static final HashMap<Pair<PieceType, PieceModelSet>, CollectiveBufferBuilder.MeshRange> RANGES = new HashMap<>();
	/** Port: [lod][set][type]. Level 0 is the model as made; 1 and 2 are simplified copies made at load, see PieceLod. */
	private static final CollectiveBufferBuilder.MeshRange[][][] RANGES = new CollectiveBufferBuilder.MeshRange[PieceLod.LEVELS][PieceModelSet.values().length][PieceType.values().length];
	/** Port: the same meshes kept as models, for block entities drawn without instancing (see SubLevels). */
	private static final ObjModel[][][] MODELS = new ObjModel[PieceLod.LEVELS][PieceModelSet.values().length][PieceType.values().length];
	private static final float[] LOD_RATIOS = {1F, 0.35F, 0.2F};
	private static final int[] LOD_MIN_TRIANGLES = {0, 24, 16};
	
	public void uploadVBO(Triple<PieceModelSet, PieceType, ObjModel>[] all) {
		if (collectiveVBO == null) {
			collectiveVBO = new CollectiveVBO(
					AcceleratedVBO.AccelerationUsage.STATIC_LOCKED,
					InstanceFormats.TRANSFORM_COLOR_LIGHTMAP
			);
		}
		
		BufferBuilderUtils.beginExtendedRendering();
		
		// NeoForge port: 1.21 BufferBuilders start on construction; this one owns its memory and frees it on upload.
		CollectiveBufferBuilder multidrawBuffer = new CollectiveBufferBuilder(ShaderChecker.mapFormat(DefaultVertexFormat.NEW_ENTITY));
		
		for (Triple<PieceModelSet, PieceType, ObjModel> toLoad : all) {
			if (toLoad.getThird() != null) {
				int set = toLoad.getFirst().ordinal(), type = toLoad.getSecond().ordinal();
				String path = toLoad.getFirst().pathFor(toLoad.getSecond());
				toLoad.getThird().render(new PoseStack(), multidrawBuffer, 15728640);
				RANGES[0][set][type] = multidrawBuffer.endMesh(path);
				MODELS[0][set][type] = toLoad.getThird();
				for (int lod = 1; lod < PieceLod.LEVELS; lod++) {
					ObjModel simple = toLoad.getFirst() == PieceModelSet.THEORETICAL_MIN_LOD ? toLoad.getThird()
							: MeshSimplifier.simplify(toLoad.getThird(), LOD_RATIOS[lod], LOD_MIN_TRIANGLES[lod]);
					if (simple == toLoad.getThird() && lod > 0) {
						RANGES[lod][set][type] = RANGES[lod - 1][set][type];
						MODELS[lod][set][type] = MODELS[lod - 1][set][type];
						continue;
					}
					simple.render(new PoseStack(), multidrawBuffer, 15728640);
					RANGES[lod][set][type] = multidrawBuffer.endMesh(path + "#lod" + lod);
					MODELS[lod][set][type] = simple;
				}
			}
		}
		
		long[] vertices = new long[PieceLod.LEVELS];
		for (int lod = 0; lod < PieceLod.LEVELS; lod++)
			for (CollectiveBufferBuilder.MeshRange[] set : RANGES[lod])
				for (CollectiveBufferBuilder.MeshRange range : set)
					if (range != null) vertices[lod] += range.end() - range.start();
		LOGGER.info("Chess piece meshes, triangles per detail level: {} / {} / {}", vertices[0] / 3, vertices[1] / 3, vertices[2] / 3);

		collectiveVBO.bind();
		collectiveVBO.upload(multidrawBuffer);
		VertexBuffer.unbind();
		
		BufferBuilderUtils.endExtendedRendering();
	}
	
	public CollectiveBufferBuilder.MeshRange get(PieceModelSet set, PieceType type) {
		return RANGES[0][set.ordinal()][type.ordinal()];
	}

	public CollectiveBufferBuilder.MeshRange get(PieceModelSet set, PieceType type, int lod) {
		return RANGES[lod][set.ordinal()][type.ordinal()];
	}
	
	public ObjModel getModel(PieceModelSet set, PieceType type, int lod) {
		return MODELS[lod][set.ordinal()][type.ordinal()];
	}

	public CollectiveVBO getCollectiveVBO() {
		return collectiveVBO;
	}
}