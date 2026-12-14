package andrews.table_top_craft.block_entities.render;

import andrews.table_top_craft.block_entities.ChessPieceFigureBlockEntity;
import andrews.table_top_craft.util.SubLevels;
import andrews.table_top_craft.util.instancing.InstanceFormats;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Port addition: figures are drawn by the instanced renderer (ChessFigureInstancer). Only figures on a Sable
 * sub-level (a Create Aeronautics ship) are drawn here, because Sable moves block entity renderers with the ship.
 */
public class FigureSubLevelRenderer implements BlockEntityRenderer<ChessPieceFigureBlockEntity>
{
	private final ChessFigureInstancer direct = new ChessFigureInstancer(InstanceFormats.TRANSFORM_COLOR_LIGHTMAP, null);

	public FigureSubLevelRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public void render(ChessPieceFigureBlockEntity figure, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay)
	{
		if (SubLevels.isOnSubLevel(figure))
			direct.renderDirect(figure, partialTick, poseStack, buffers, light, overlay);
	}

	@Override
	public int getViewDistance()
	{
		return 96;
	}
}
