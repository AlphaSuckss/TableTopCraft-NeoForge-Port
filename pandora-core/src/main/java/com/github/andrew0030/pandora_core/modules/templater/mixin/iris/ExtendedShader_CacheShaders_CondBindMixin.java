package com.github.andrew0030.pandora_core.modules.templater.mixin.iris;

import com.github.andrew0030.pandora_core.mixin_interfaces.shader.core.IPaCoConditionallyBindable;
import com.github.andrew0030.pandora_core.modules.templater.loader.impl.iris.IrisTemplateLoader;
import com.github.andrew0030.pandora_core.modules.templater.wrapper.impl.IrisTemplatedShader;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.irisshaders.iris.gl.blending.AlphaTest;
import net.irisshaders.iris.gl.blending.BlendModeOverride;
import net.irisshaders.iris.gl.framebuffer.GlFramebuffer;
import net.irisshaders.iris.pipeline.IrisRenderingPipeline;
import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import net.irisshaders.iris.uniforms.custom.CustomUniforms;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceProvider;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

@Mixin(ExtendedShader.class)
public class ExtendedShader_CacheShaders_CondBindMixin {
    // Iris 1.8 has no ExtendedShader.lastApplied and binds its own program on every apply(). A templated program borrows
    // this shader's uniforms, samplers and framebuffer by calling apply() with binding disabled, so the bind is skipped here.
    @WrapOperation(at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/shaders/ProgramManager;glUseProgram(I)V"), method = "apply")
    public void pandoraCore$skipBind(int program, Operation<Void> original) {
        if (!((IPaCoConditionallyBindable) this).pandoraCore$isDisableBind()) {
            original.call(program);
        }
    }


    @Inject(at = @At("TAIL"), method = "<init>")
    public void postInit(ResourceProvider resourceFactory, String string, VertexFormat vertexFormat, boolean usesTessellation, GlFramebuffer writingToBeforeTranslucent, GlFramebuffer writingToAfterTranslucent, BlendModeOverride blendModeOverride, AlphaTest alphaTest, Consumer uniformCreator, BiConsumer samplerCreator, boolean isIntensity, IrisRenderingPipeline parent, List bufferBlendOverrides, CustomUniforms customUniforms, CallbackInfo ci) {
        IrisTemplateLoader.bindShader(string, (ShaderInstance) (Object) this);
	}

    @Inject(at = @At("RETURN"), method = "apply")
    public void postApply(CallbackInfo ci) {
        if (((IPaCoConditionallyBindable) this).pandoraCore$isDisableBind()) {
            if (IrisTemplatedShader.isFirstBind()) {
                IrisTemplatedShader.setBound();
            }
        }
    }

    @Inject(at = @At("HEAD"), method = "clear", cancellable = true)
    public void preClear(CallbackInfo ci) {
        if (((IPaCoConditionallyBindable) this).pandoraCore$isDisableBind()) {
            ci.cancel();
        }
    }
}