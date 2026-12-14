package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.iris;

import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.InstancedPasses;
import com.github.andrew0030.pandora_core.mixin_interfaces.shader.iris.IPaCoShadowRendererAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import net.irisshaders.iris.mixin.LevelRendererAccessor;
import net.irisshaders.iris.shadows.ShadowRenderer;
import net.irisshaders.iris.shadows.frustum.FrustumHolder;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Instanced entities in Iris' shadow pass, and the state {@link ShadowPassMixin} needs. */
@Mixin(value = ShadowRenderer.class, remap = false)
public abstract class ShadowRendererMixin implements IPaCoShadowRendererAccessor {
	@Shadow private FrustumHolder entityFrustumHolder;
	@Unique LevelRendererAccessor pandoraCore$renderer;

	@Override
	public ClientLevel pandoraCore$getActiveLevel() {
		return pandoraCore$renderer == null ? null : pandoraCore$renderer.getLevel();
	}

	@Override
	public LevelRendererAccessor pandoraCore$getRenderer() {
		return pandoraCore$renderer;
	}

	@Override
	public Frustum pandoraCore$getEntityFrustum() {
		return entityFrustumHolder == null ? null : entityFrustumHolder.getFrustum();
	}

	@Inject(at = @At("HEAD"), method = "renderShadows")
	private void pandoraCore$preRender(LevelRendererAccessor levelRenderer, Camera playerCamera, CallbackInfo ci) {
		this.pandoraCore$renderer = levelRenderer;
	}

	@Inject(at = @At("HEAD"), method = "renderEntities")
	private void pandoraCore$preRenderEntities(LevelRendererAccessor levelRenderer, EntityRenderDispatcher dispatcher, MultiBufferSource.BufferSource bufferSource, PoseStack modelView, float tickDelta, Frustum frustum, double cameraX, double cameraY, double cameraZ, CallbackInfoReturnable<Integer> cir) {
		ClientLevel level = levelRenderer.getLevel();
		if (level != null) InstancedPasses.entityPass(level, modelView.last().pose(), tickDelta, new Vec3(cameraX, cameraY, cameraZ));
	}

	@Inject(at = @At("RETURN"), method = "renderEntities")
	private void pandoraCore$postRenderEntities(LevelRendererAccessor levelRenderer, EntityRenderDispatcher dispatcher, MultiBufferSource.BufferSource bufferSource, PoseStack modelView, float tickDelta, Frustum frustum, double cameraX, double cameraY, double cameraZ, CallbackInfoReturnable<Integer> cir) {
		ClientLevel level = levelRenderer.getLevel();
		if (level != null) InstancedPasses.endEntityPass(level);
	}
}
