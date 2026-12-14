package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.vanilla;

import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.InstancedPasses;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.InstancingResults;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.sodium.SodiumSections;
import com.github.andrew0030.pandora_core.platform.Services;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Instancing hooks in the level renderer. With Sodium, visible sections come from Sodium's render lists instead. */
@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
	@Unique private static final boolean SODIUM = Services.PLATFORM.isModLoaded("sodium");

	@Shadow @Nullable private ClientLevel level;
	@Shadow @Final private ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;
	@Shadow private Frustum cullingFrustum;
	@Shadow @Nullable private Frustum capturedFrustum;

	@Inject(method = "renderLevel", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/LevelRenderer;renderedEntities:I", opcode = Opcodes.PUTFIELD, ordinal = 0))
	private void pandoraCore$preRenderEntities(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
		InstancedPasses.entityPass(level, frustumMatrix, deltaTracker.getGameTimeDeltaPartialTick(false), camera.getPosition());
	}

	@Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endLastBatch()V", ordinal = 0, shift = At.Shift.AFTER))
	private void pandoraCore$postRenderEntities(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
		InstancedPasses.endEntityPass(level);
	}

	// The first read of visibleSections in renderLevel is the block entity loop.
	@Inject(method = "renderLevel", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/LevelRenderer;visibleSections:Lit/unimi/dsi/fastutil/objects/ObjectArrayList;", opcode = Opcodes.GETFIELD, ordinal = 0))
	private void pandoraCore$preRenderBlockEntities(DeltaTracker deltaTracker, boolean renderBlockOutline, Camera camera, GameRenderer gameRenderer, LightTexture lightTexture, Matrix4f frustumMatrix, Matrix4f projectionMatrix, CallbackInfo ci) {
		Frustum frustum = capturedFrustum == null ? cullingFrustum : capturedFrustum;
		InstancedPasses.blockEntityPass(level, null, frustum, deltaTracker.getGameTimeDeltaPartialTick(false), camera.getPosition(), sink -> {
			if (SODIUM && SodiumSections.active()) {
				SodiumSections.forEach(sink);
				return;
			}
			for (SectionRenderDispatcher.RenderSection section : visibleSections)
				sink.accept(section.getBoundingBox(), ((InstancingResults) section.getCompiled()).pandoraCore$getAll());
		});
	}
}
