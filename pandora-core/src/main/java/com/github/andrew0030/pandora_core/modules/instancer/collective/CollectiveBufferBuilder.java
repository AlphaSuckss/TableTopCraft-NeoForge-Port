package com.github.andrew0030.pandora_core.modules.instancer.collective;

import com.github.andrew0030.pandora_core.client.render.BufferBuilderUtils;
import com.github.andrew0030.pandora_core.utils.collection.ReadOnlyList;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Objects;

/**
 * Builds several meshes into one vertex buffer, remembering the vertex range each mesh occupies.
 * <p>NeoForge port: 1.21's {@link VertexConsumer} has no {@code endVertex()}; a vertex now starts at
 * {@code addVertex}, so that is where vertices are counted. The builder can own its native memory
 * ({@link #CollectiveBufferBuilder(VertexFormat)}); call {@link #close()} (done by {@link CollectiveVBO#upload})
 * to free it.</p>
 */
public class CollectiveBufferBuilder implements VertexConsumer, AutoCloseable {
    BufferBuilder direct;
    @Nullable ByteBufferBuilder ownedMemory;
    int startRange = 0;
    int vertex = 0;
    ArrayList<MeshRange> ranges = new ArrayList<>();
    ReadOnlyList<MeshRange> readOnlyList = new ReadOnlyList<>(ranges);

    public BufferBuilder getDirect() {
        return direct;
    }

    public ReadOnlyList<MeshRange> getRanges() {
        return readOnlyList;
    }

    public CollectiveBufferBuilder(BufferBuilder direct) {
        this.direct = direct;
    }

    /** Starts a triangle builder in {@code format} (extended by Iris when a pack is in use), owning its memory. */
    public CollectiveBufferBuilder(VertexFormat format) {
        this.ownedMemory = new ByteBufferBuilder(format.getVertexSize() * 4096);
        this.direct = BufferBuilderUtils.beginExtended(this.ownedMemory, format);
    }

    @Nullable
    MeshData build() {
        return direct.build();
    }

    @Override
    public void close() {
        if (ownedMemory != null) {
            ownedMemory.close();
            ownedMemory = null;
        }
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        direct.addVertex(x, y, z);
        vertex++;
        return this;
    }

    @Override
    public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light, float nx, float ny, float nz) {
        direct.addVertex(x, y, z, color, u, v, overlay, light, nx, ny, nz);
        vertex++;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        direct.setColor(r, g, b, a);
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        direct.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        direct.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        direct.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        direct.setNormal(x, y, z);
        return this;
    }

    public MeshRange endMesh(String meshName) {
        MeshRange range;
        ranges.add(range = new MeshRange(
                meshName,
                startRange, vertex
        ));
        startRange = vertex;
        return range;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CollectiveBufferBuilder that = (CollectiveBufferBuilder) o;
        return vertex == that.vertex && Objects.equals(direct, that.direct);
    }

    @Override
    public int hashCode() {
        return Objects.hash(direct, vertex);
    }

    public record MeshRange(String name, int start, int end) {
        // Port: one range is made per mesh, and ranges key the per-frame instance maps. Identity keeps those lookups from
        // comparing the name strings for every instance written.
        @Override
        public boolean equals(Object o) {
            return this == o;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(this);
        }
    }
}
