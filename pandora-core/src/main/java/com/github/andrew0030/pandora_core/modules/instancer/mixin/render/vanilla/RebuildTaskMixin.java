package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.vanilla;

import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.InstancingResults;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.SectionBufferBuilderPack;
import net.minecraft.client.renderer.chunk.SectionCompiler;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


/** Copies the instanced block entities found while compiling a section onto its compiled result. */
@Mixin(targets = "net.minecraft.client.renderer.chunk.SectionRenderDispatcher$RenderSection$RebuildTask")
public class RebuildTaskMixin {
    @Inject(
            method = "doTask",
            at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/chunk/SectionRenderDispatcher$CompiledSection;renderableBlockEntities:Ljava/util/List;", opcode = Opcodes.GETFIELD)
    )
    private void pandoraCore$copyInstanced(SectionBufferBuilderPack pack, CallbackInfoReturnable<?> cir,
                                           @Local SectionCompiler.Results results, @Local SectionRenderDispatcher.CompiledSection compiled) {
        ((InstancingResults) compiled).pandoraCore$addAll(((InstancingResults) (Object) results).pandoraCore$getAll());
    }
}
