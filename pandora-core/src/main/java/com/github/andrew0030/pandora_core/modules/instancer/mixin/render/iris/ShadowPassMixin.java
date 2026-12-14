package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.iris;

import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.InstancedPasses;
import com.github.andrew0030.pandora_core.modules.instancer.state.PaCoRenderState;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.sodium.SodiumSections;
import com.github.andrew0030.pandora_core.mixin_interfaces.shader.iris.IPaCoShadowRendererAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.irisshaders.iris.shadows.ShadowRenderer;
import net.irisshaders.iris.shadows.ShadowRenderingState;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

/**
 * Instanced block entities in Iris' shadow pass. Iris swaps Sodium's culling state for the shadow view before this
 * runs, so Sodium's render lists hold the sections visible to the shadow camera.
 */
@Mixin(value = ShadowRenderingState.class, remap = false)
public abstract class ShadowPassMixin {
	@Inject(at = @At("HEAD"), method = "renderBlockEntities")
	private static void pandoraCore$preRenderBEs(ShadowRenderer shadowRenderer, RenderBuffers bufferSource, PoseStack modelView, Camera camera, double cameraX, double cameraY, double cameraZ, float tickDelta, boolean hasEntityFrustum, boolean lightsOnly, CallbackInfoReturnable<Integer> cir) {
		IPaCoShadowRendererAccessor accessor = (IPaCoShadowRendererAccessor) shadowRenderer;
		ClientLevel level = accessor.pandoraCore$getActiveLevel();
		Frustum frustum = accessor.pandoraCore$getEntityFrustum();
		if (level == null || frustum == null || !SodiumSections.active()) return;

		PaCoRenderState.setShadowPass(true);
		try {
			InstancedPasses.blockEntityPass(level, modelView.last().pose(), frustum, tickDelta, new Vec3(cameraX, cameraY, cameraZ), sink ->
					SodiumSections.forEach(lightsOnly ? (box, bes) -> {
						List<BlockEntity> lit = new ArrayList<>();
						for (BlockEntity be : bes) if (be.getBlockState().getLightEmission() != 0) lit.add(be);
						sink.accept(box, lit);
					} : sink));
		} finally {
			PaCoRenderState.setShadowPass(false);
		}
	}
}
