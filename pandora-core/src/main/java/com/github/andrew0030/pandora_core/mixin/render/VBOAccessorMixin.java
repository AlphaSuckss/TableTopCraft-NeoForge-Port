package com.github.andrew0030.pandora_core.mixin.render;

import com.github.andrew0030.pandora_core.mixin_interfaces.render.IPaCoAccessibleVBO;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(VertexBuffer.class)
public class VBOAccessorMixin implements IPaCoAccessibleVBO {
    @Shadow private VertexFormat.IndexType indexType;
    @Shadow private int indexCount;
    @Shadow private VertexFormat.Mode mode;
    @Shadow @Final private VertexBuffer.Usage usage;
    @Shadow private int vertexBufferId;
    @Shadow private VertexFormat.IndexType getIndexType() { throw new AssertionError(); }

    @Override
    public VertexFormat.Mode pandoraCore$mode() {
        return mode;
    }

    @Override
    public int pandoraCore$indexCount() {
        return indexCount;
    }

    @Override
    public VertexFormat.IndexType pandoraCore$indexType() {
        // Port fix: meshes without their own index buffer use the game's shared sequential one, which switches from
        // 16 to 32 bit indices once anything needs enough of them. The field below only records the size at upload, so
        // draws would read the shared buffer at the wrong width (pieces drawn as shards). Vanilla asks the shared buffer.
        return getIndexType();
    }

    @Override
    public VertexBuffer.Usage pandoraCore$usage() {
        return usage;
    }

    @Override
    public int pandoraCore$vertexId() {
        return vertexBufferId;
    }
}