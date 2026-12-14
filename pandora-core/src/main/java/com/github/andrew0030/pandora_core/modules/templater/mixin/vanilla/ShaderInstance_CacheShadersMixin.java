package com.github.andrew0030.pandora_core.modules.templater.mixin.vanilla;

import com.github.andrew0030.pandora_core.modules.templater.itf.INamedShader;
import com.github.andrew0030.pandora_core.modules.templater.loader.impl.VanillaTemplateLoader;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceProvider;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderInstance.class)
public abstract class ShaderInstance_CacheShadersMixin implements INamedShader {
	@Shadow public abstract String getName();
	// while this is tracked by vanilla
    // I'm making a copy of it as a safety, just in case another mod messes with it
    @Unique String pandoraCore$cacheName;

    // NeoForge: the String constructor delegates to this one, so every shader passes through here once.
    @Inject(at = @At("TAIL"), method = "<init>(Lnet/minecraft/server/packs/resources/ResourceProvider;Lnet/minecraft/resources/ResourceLocation;Lcom/mojang/blaze3d/vertex/VertexFormat;)V")
    public void postInit(ResourceProvider resourceProvider, net.minecraft.resources.ResourceLocation location, VertexFormat vertexFormat, CallbackInfo ci) {
        String name = getName();
        VanillaTemplateLoader.bindShader(name, (ShaderInstance) (Object) this);
        pandoraCore$cacheName = name;
    }

    @Inject(at = @At("TAIL"), method = "close")
    public void preClose(CallbackInfo ci) {
        VanillaTemplateLoader.unbindShader(pandoraCore$cacheName, (ShaderInstance) (Object) this);
    }
	
	@Override
	public String pandoraCore$getName() {
		return getName();
	}
}