package com.github.andrew0030.pandora_core.modules.templater.mixin.iris;

import com.github.andrew0030.pandora_core.modules.templater.loader.impl.iris.IrisTemplateLoader;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.preprocessor.GlslPreprocessor;
import com.mojang.blaze3d.shaders.Program;
import net.irisshaders.iris.Iris;
import net.irisshaders.iris.pipeline.programs.ExtendedShader;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.InputStream;

@Mixin(value = ExtendedShader.class, remap = false)
public class ExtendedShader_CacheSrcMixin {
	// Iris 1.8 compiles geometry and tessellation stages in one lambda inside createShader(...).
	@WrapOperation(
			at = @At(
					value = "INVOKE",
					target = "Lcom/mojang/blaze3d/shaders/Program;compileShader(Lcom/mojang/blaze3d/shaders/Program$Type;Ljava/lang/String;Ljava/io/InputStream;Ljava/lang/String;Lcom/mojang/blaze3d/preprocessor/GlslPreprocessor;)Lcom/mojang/blaze3d/shaders/Program;"
			),
			method = "lambda$createShader$3"
	)
	protected Program wrapCreateShader(Program.Type type, String name, InputStream shaderData, String sourceName, GlslPreprocessor preprocessor, Operation<Program> original) {
		try {
			ResourceLocation loc = ResourceLocation.parse(name);
			IrisTemplateLoader.activeFile(loc.getNamespace(), loc.getPath() + type.getExtension());
			
			return original.call(
					type, name,
					shaderData, sourceName,
					preprocessor
			);
		} catch (Throwable err) {
			Iris.logger.error("Failed to create shader program", err);
			throw new RuntimeException("failed to load program");
		}
	}
}
