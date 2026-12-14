package com.github.andrew0030.pandora_core.client.render;

import com.github.andrew0030.pandora_core.platform.Services;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

public class BufferBuilderUtils {
    private static final boolean IRIS = Services.PLATFORM.isModLoaded("iris");

    /**
     * Starts a triangle {@link BufferBuilder}, in the entity format when Iris is installed so a shader pack can extend
     * it (Iris 1.8 swaps NEW_ENTITY for its extended entity format while a pack is in use).
     * <p>NeoForge port: 1.21 BufferBuilders are created already started, so this replaces upstream's
     * {@code enforceExtended(builder, mode, format)}.</p>
     */
    public static BufferBuilder beginExtended(ByteBufferBuilder memory, VertexFormat format) {
        return new BufferBuilder(memory, VertexFormat.Mode.TRIANGLES, IRIS ? DefaultVertexFormat.NEW_ENTITY : format);
    }

    /** Upstream toggles OptiFine's item rendering flag here; there is no OptiFine on NeoForge 1.21.1. */
    public static void beginExtendedRendering() {
    }

    public static void endExtendedRendering() {
    }
}
