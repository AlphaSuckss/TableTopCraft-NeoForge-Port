package com.github.andrew0030.pandora_core.modules.instancer.mixin.render.vanilla;

import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.InstancingResults;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.List;

/** NeoForge port: 1.20's ChunkRenderDispatcher.CompiledChunk became {@link SectionRenderDispatcher.CompiledSection}. */
@Mixin(SectionRenderDispatcher.CompiledSection.class)
public class CompiledChunkMixin implements InstancingResults {
    @Unique List<BlockEntity> pandoraCore$instancableBEs = new ArrayList<>();

    @Override
    public void pandoraCore$addInstancer(BlockEntity be) {
        pandoraCore$instancableBEs.add(be);
    }

    @Override
    public List<BlockEntity> pandoraCore$getAll() {
        return pandoraCore$instancableBEs;
    }

    @Override
    public void pandoraCore$addAll(List<BlockEntity> all) {
        pandoraCore$instancableBEs.addAll(all);
    }
}
