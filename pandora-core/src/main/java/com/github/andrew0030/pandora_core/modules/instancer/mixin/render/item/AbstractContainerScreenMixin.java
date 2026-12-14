package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.item;

import com.github.andrew0030.pandora_core.modules.instancer.instancing.builtin.ItemInstancingEnv;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.InstanceManager;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.InstancingEnvironment;
import com.github.andrew0030.pandora_core.modules.instancer.state.PaCoRenderState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public class AbstractContainerScreenMixin {
	@Unique InstanceManager pandoraCore$manager;
	@Unique InstancingEnvironment pandoraCore$env;
	// Port: one manager shared by all container screens and reused every frame. Upstream made one per frame and its
	// close() missed the buffers markFrame had parked, so open screens leaked native and GL buffers each frame.
	@Unique private static InstanceManager pandoraCore$shared;
	@Unique private static InstancingEnvironment pandoraCore$sharedEnv;
	
	@Inject(at = @At(value = "FIELD", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;hoveredSlot:Lnet/minecraft/world/inventory/Slot;", shift = At.Shift.AFTER, ordinal = 0), method = "render")
	public void postHoveredSlot(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		if (pandoraCore$shared == null) {
			pandoraCore$shared = new InstanceManager();
			pandoraCore$sharedEnv = new ItemInstancingEnv(pandoraCore$shared);
		}
		pandoraCore$manager = pandoraCore$shared;
		pandoraCore$env = pandoraCore$sharedEnv;
		PaCoRenderState.ACTIVE_ENVIRONMENT = pandoraCore$env;
		pandoraCore$manager.markFrame();
	}
	
	// NeoForge 1.21.1: render() highlights the hovered slot through the instance method renderSlotHighlight(GuiGraphics, Slot, int, int, float).
	@Inject(at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;IIF)V",
			shift = At.Shift.BEFORE
	), method = "render")
	public void preRenderHighlight(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		pandoraCore$manager.drawFrame(pandoraCore$env);
		pandoraCore$manager.markFrame();
	}
	
	@Inject(at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V", shift = At.Shift.BEFORE), method = "render")
	public void preRenderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
		pandoraCore$manager.drawFrame(pandoraCore$env);
		pandoraCore$manager.markFrame();
		pandoraCore$manager = null;
		pandoraCore$env = null;
		PaCoRenderState.ACTIVE_ENVIRONMENT = null;
	}
}