package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.sodium;

import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.InstancingResults;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionFlags;
import net.caffeinemc.mods.sodium.client.render.chunk.data.BuiltSectionInfo;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Mixin(value = BuiltSectionInfo.class, remap = false)
public class BuiltSectionMixin implements InstancingResults {
    @Shadow @Final @Mutable public int flags;
    @Unique public List<BlockEntity> pandoraCore$instancableBlockEntities = List.of();

    @Override
    public void pandoraCore$addInstancer(BlockEntity be) {
        throw new UnsupportedOperationException();
    }

    @Override
    public List<BlockEntity> pandoraCore$getAll() {
        return pandoraCore$instancableBlockEntities;
    }

    /**
     * NeoForge port: also marks the section as having block entities, so Sodium puts it in each frame's
     * "sections with entities" list even when the instanced block entities have no vanilla renderer.
     */
    @Override
    public void pandoraCore$addAll(List<BlockEntity> all) {
        this.pandoraCore$instancableBlockEntities = all;
        if (!all.isEmpty()) this.flags |= RenderSectionFlags.MASK_HAS_BLOCK_ENTITIES;
    }
}
