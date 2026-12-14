package com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.sodium;

import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.InstancingResults;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSection;
import net.caffeinemc.mods.sodium.client.render.chunk.lists.ChunkRenderList;
import net.caffeinemc.mods.sodium.client.render.chunk.region.RenderRegion;
import net.caffeinemc.mods.sodium.client.util.iterator.ByteIterator;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;

import java.util.Iterator;
import java.util.List;
import java.util.function.BiConsumer;

/** Visible sections with instanced block entities, from Sodium's render lists. Only loaded when Sodium is. */
public final class SodiumSections {
    private SodiumSections() {}

    public static boolean active() {
        return SodiumWorldRenderer.instanceNullable() != null;
    }

    public static void forEach(BiConsumer<AABB, List<BlockEntity>> sink) {
        SodiumWorldRenderer renderer = SodiumWorldRenderer.instanceNullable();
        if (renderer == null) return;
        Iterator<ChunkRenderList> lists = ((SodiumRendererAccessor) renderer).pandoraCore$sectionManager().getRenderLists().iterator();
        while (lists.hasNext()) {
            ChunkRenderList list = lists.next();
            ByteIterator it = list.sectionsWithEntitiesIterator();
            if (it == null) continue;
            RenderRegion region = list.getRegion();
            while (it.hasNext()) {
                RenderSection section = region.getSection(it.nextByteAsInt());
                if (section == null) continue;
                List<BlockEntity> bes = ((InstancingResults) section).pandoraCore$getAll();
                if (bes.isEmpty()) continue;
                int x = section.getOriginX(), y = section.getOriginY(), z = section.getOriginZ();
                sink.accept(new AABB(x, y, z, x + 16, y + 16, z + 16), bes);
            }
        }
    }
}
