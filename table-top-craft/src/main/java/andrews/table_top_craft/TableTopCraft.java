package andrews.table_top_craft;
import andrews.table_top_craft.criteria.TTCCriteriaTriggers;

import andrews.table_top_craft.block_entities.render.ChessBoardInstancer;
import andrews.table_top_craft.block_entities.render.ChessFigureInstancer;
import andrews.table_top_craft.block_entities.render.item.PieceFigureInstancer;
import andrews.table_top_craft.network.TTCNetwork;
import andrews.table_top_craft.registry.*;
import andrews.table_top_craft.block_entities.model.chess.ChessBoardPlateModel;
import andrews.table_top_craft.block_entities.model.chess.ChessHighlightModel;
import andrews.table_top_craft.block_entities.model.chess.ChessTilesInfoModel;
import andrews.table_top_craft.block_entities.model.chess.GhostModel;
import andrews.table_top_craft.block_entities.model.connect_four.ConnectFourFallingPieceModel;
import andrews.table_top_craft.block_entities.model.connect_four.ConnectFourMeshModel;
import andrews.table_top_craft.block_entities.model.connect_four.ConnectFourPieceModel;
import andrews.table_top_craft.block_entities.model.piece_figure.ChessPieceFigureStandModel;
import andrews.table_top_craft.block_entities.model.tic_tac_toe.TicTacToeModel;
import andrews.table_top_craft.util.DrawScreenHelper;
import andrews.table_top_craft.util.Reference;
import andrews.table_top_craft.util.instancing.InstanceFormats;
import andrews.table_top_craft.util.shader_compat.ShaderCompatHandler;
import com.github.andrew0030.pandora_core.modules.instancer.registry.InstancedRendererRegistry;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import andrews.table_top_craft.config.TTCClientConfig;
import andrews.table_top_craft.config.TTCConfigScreen;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import javax.annotation.Nullable;
import java.io.IOException;
import java.util.Objects;

@Mod(value = Reference.MODID)
public class TableTopCraft
{
	@Nullable
	public static ShaderInstance rendertypeSolidBlockEntityShader;

	/**
	 * @return The Table Top Craft chess piece Shader.
	 */
	public static ShaderInstance getSolidBlockEntityShader()
	{
		return Objects.requireNonNull(rendertypeSolidBlockEntityShader, "Attempted to call getSolidBlockEntityShader before shaders have finished loading.");
	}

	public TableTopCraft(IEventBus modEventBus, ModContainer container)
	{
		container.registerConfig(ModConfig.Type.CLIENT, TTCClientConfig.SPEC);

		TTCItems.ITEMS.register(modEventBus);
		TTCBlocks.BLOCKS.register(modEventBus);
		TTCBlockEntities.BLOCK_ENTITY_TYPES.register(modEventBus);
		TTCLootItemFunctions.ITEM_FUNCTION_TYPES.register(modEventBus);
		TTCParticles.PARTICLES.register(modEventBus);
		TTCCreativeTab.TABS.register(modEventBus);
		TTCCriteriaTriggers.TRIGGERS.register(modEventBus);
		TTCCriteriaTriggers.ITEM_PREDICATES.register(modEventBus);
		
		modEventBus.addListener(TTCNetwork::register);

		if (FMLEnvironment.dist == Dist.CLIENT)
		{
			DrawScreenHelper.setup();
			TTCConfigScreen.register(container);
			modEventBus.addListener(EventPriority.LOWEST, this::setupClient);
			modEventBus.addListener(this::setupLayers);
			modEventBus.addListener(this::registerShaders);
			modEventBus.addListener(this::registerParticles);

			if(ModList.get().isLoaded("iris"))
				ShaderCompatHandler.initIrisCompat();
		}
	}

	void setupClient(final FMLClientSetupEvent event)
	{
		event.enqueueWork(TTCBlockEntities::registerTileRenders);

		InstancedRendererRegistry.register(TTCBlockEntities.CHESS_PIECE_FIGURE.get(), new ChessFigureInstancer(
				InstanceFormats.TRANSFORM_COLOR_LIGHTMAP,
				DrawScreenHelper.CHESS_PIECE_MODEL.getCollectiveVBO()
		));
		InstancedRendererRegistry.register(TTCBlockEntities.CHESS.get(), new ChessBoardInstancer(
				InstanceFormats.TRANSFORM_COLOR_LIGHTMAP,
				DrawScreenHelper.CHESS_PIECE_MODEL.getCollectiveVBO()
		));
		
		InstancedRendererRegistry.register(TTCBlocks.CHESS_PIECE_FIGURE.get(), PieceFigureInstancer.INSTANCE);
	}

	void setupLayers(final EntityRenderersEvent.RegisterLayerDefinitions event)
	{
		event.registerLayerDefinition(ChessBoardPlateModel.CHESS_BOARD_PLATE_LAYER, ChessBoardPlateModel::createBodyLayer);
		event.registerLayerDefinition(ChessHighlightModel.CHESS_HIGHLIGHT_LAYER, ChessHighlightModel::createBodyLayer);
		event.registerLayerDefinition(ChessTilesInfoModel.CHESS_TILES_INFO_LAYER, ChessTilesInfoModel::createBodyLayer);
		event.registerLayerDefinition(ChessPieceFigureStandModel.CHESS_PIECE_FIGURE_LAYER, ChessPieceFigureStandModel::createBodyLayer);
		event.registerLayerDefinition(TicTacToeModel.TIC_TAC_TOE_LAYER, TicTacToeModel::createBodyLayer);
		event.registerLayerDefinition(GhostModel.LAYER, GhostModel::createBodyLayer);
		event.registerLayerDefinition(ConnectFourMeshModel.LAYER, ConnectFourMeshModel::createBodyLayer);
		event.registerLayerDefinition(ConnectFourPieceModel.LAYER, ConnectFourPieceModel::createBodyLayer);
		event.registerLayerDefinition(ConnectFourFallingPieceModel.LAYER, ConnectFourFallingPieceModel::createBodyLayer);
	}

	void registerShaders(final RegisterShadersEvent event)
	{
		try
		{
			event.registerShader(new ShaderInstance(event.getResourceProvider(), ResourceLocation.fromNamespaceAndPath(Reference.MODID, "rendertype_solid"), DefaultVertexFormat.BLOCK), (shader) -> {
				rendertypeSolidBlockEntityShader = shader;
			});
		}
		catch (IOException e)
		{
			e.printStackTrace();
		}
	}

	void registerParticles(final RegisterParticleProvidersEvent event)
	{
		TTCParticles.registerParticles(event);
	}
}