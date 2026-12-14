package com.github.andrew0030.pandora_core.modules.templater.mixin.iris;

import com.github.andrew0030.pandora_core.modules.templater.loader.impl.iris.IrisTemplateLoader;
import com.mojang.blaze3d.shaders.Program;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShaderInstance.class)
public class ShaderInstance_CacheSrcMixin {
    // while this is tracked by vanilla
    // I'm making a copy of it as a safety, just in case another mod messes with it
    @Unique String pandoraCore$cacheName;

    // NeoForge: the String constructor delegates to this one, so every shader passes through here once.
    @Inject(at = @At("TAIL"), method = "<init>(Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/VertexFormat;)V")
    public void postInit(ResourceProvider resourceProvider, net.minecraft.resources.ResourceLocation location, VertexFormat vertexFormat, CallbackInfo ci) {
        pandoraCore$cacheName = ((ShaderInstance) (Object) this).getName();
    }

    @Inject(at = @At("HEAD"), method = "getOrCreate")
    private static void preGetOrCreate(ResourceProvider pResourceProvider, Program.Type pProgramType, String pName, CallbackInfoReturnable<Program> cir) {
        try {
            ResourceLocation loc = ResourceLocation.parse(pName);
            IrisTemplateLoader.activeFile(loc.getNamespace(), loc.getPath() + pProgramType.getExtension());
        } catch (Throwable err) {
            IrisTemplateLoader.activeFile("unknown", pName);
        }
    }

    @Inject(at = @At("TAIL"), method = "close")
    public void preClose(CallbackInfo ci) {
        IrisTemplateLoader.unbindShader(pandoraCore$cacheName, (ShaderInstance) (Object) this);
    }
}