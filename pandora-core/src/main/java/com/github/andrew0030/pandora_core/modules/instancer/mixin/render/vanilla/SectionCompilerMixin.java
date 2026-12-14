package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.vanilla;

import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.BlockEntityTypeAttachments;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.InstancingResults;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** NeoForge port: 1.20's RebuildTask.handleBlockEntity moved to {@link SectionCompiler}. */
@Mixin(SectionCompiler.class)
public class SectionCompilerMixin {
    @Inject(at = @At("HEAD"), method = "handleBlockEntity")
    private <E extends BlockEntity> void pandoraCore$collectInstanced(SectionCompiler.Results results, E blockEntity, CallbackInfo ci) {
        if (((BlockEntityTypeAttachments) blockEntity.getType()).pandoraCore$getInstancedRenderer() != null)
            ((InstancingResults) (Object) results).pandoraCore$addInstancer(blockEntity);
    }
}
