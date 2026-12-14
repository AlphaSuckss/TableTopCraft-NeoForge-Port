package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.sodium;

import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.sodium.SodiumRendererAccessor;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * NeoForge port: the block entity pass itself now runs from the vanilla LevelRenderer hook, which asks
 * {@code SodiumSections} for the visible sections when Sodium is loaded.
 */
@Mixin(value = SodiumWorldRenderer.class, remap = false)
public class SodiumRendererMixin implements SodiumRendererAccessor {
    @Shadow private RenderSectionManager renderSectionManager;

    @Override
    public RenderSectionManager pandoraCore$sectionManager() {
        return renderSectionManager;
    }
}
