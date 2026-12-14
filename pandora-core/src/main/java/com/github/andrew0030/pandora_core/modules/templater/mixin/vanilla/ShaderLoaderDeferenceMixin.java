package com.github.andrew0030.pandora_core.modules.templater.mixin.vanilla;

import com.github.andrew0030.pandora_core.modules.templater.loader.impl.VanillaTemplateLoader;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.concurrent.CompletableFuture;

@Mixin(Minecraft.class)
public class ShaderLoaderDeferenceMixin {
    @Inject(at = @At("HEAD"), method = "onGameLoadFinished")
    public void postReload(CallbackInfo ci) {
        VanillaTemplateLoader.getInstance().performReload();
    }

    @Inject(at = @At("RETURN"), method = "reloadResourcePacks(ZLnet/minecraft/client/Minecraft$GameLoadCookie;)Ljava/util/concurrent/CompletableFuture;")
    public void postReload(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
        cir.getReturnValue().thenRun(() -> {
            VanillaTemplateLoader.getInstance().performReload();
        });
    }
}