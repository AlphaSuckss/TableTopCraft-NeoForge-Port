package com.github.andrew0030.pandora_core.modules.instancer.instancing.engine;

import com.github.andrew0030.pandora_core.modules.fastlib.render.CullBox;
import com.github.andrew0030.pandora_core.modules.fastlib.render.CullSphere;
import com.github.andrew0030.pandora_core.modules.fastlib.render.PaCoFrustum;
import com.github.andrew0030.pandora_core.modules.instancer.compat.InstancerHooks;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.BlockEntityTypeAttachments;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.backend.EntityTypeAttachments;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.instancing.InstancedBlockEntityRenderer;
import com.github.andrew0030.pandora_core.modules.instancer.renderers.instancing.InstancedEntityRenderer;
import com.github.andrew0030.pandora_core.modules.instancer.state.PaCoRenderState;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * The per-frame instancing passes, shared by the vanilla and Sodium hooks.
 * <p>NeoForge port: upstream inlines these in its 1.20.1 LevelRenderer mixin. In 1.21 the camera rotation is
 * multiplied onto the model-view stack by {@code LevelRenderer.renderLevel} just before entities render, and level
 * lighting is in world space ({@link Lighting#setupLevel()} takes no matrix).</p>
 */
public final class InstancedPasses {
    private static final CullBox BOX = new CullBox(0, 0, 0, 0, 0, 0);
    private static final CullSphere SPHERE = new CullSphere(0, 0, 0, 0);

    private InstancedPasses() {}

    private static void setupLighting(ClientLevel level) {
        if (level.effects().constantAmbientLight()) Lighting.setupNetherLevel();
        else Lighting.setupLevel();
        if (GameRenderer.getRendertypeEntitySolidShader() != null)
            RenderSystem.setupShaderLights(GameRenderer.getRendertypeEntitySolidShader());
    }

    /**
     * Instanced entities. Runs before vanilla entity rendering, so the camera rotation ({@code view}) is not on the
     * model-view stack yet and is pushed here (for Iris' shadow pass, {@code view} is the shadow model-view). Afterwards, the level becomes the active environment so that
     * instanced items drawn during entity rendering batch up until {@link #endEntityPass}.
     */
    public static void entityPass(ClientLevel level, Matrix4f view, float partialTick, Vec3 camera) {
        PaCoRenderState.setupWorld();
        setupLighting(level);

        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        modelView.pushMatrix();
        modelView.mul(view);
        RenderSystem.applyModelViewMatrix();

        InstancerHooks.preStartInstancing();
        PacoInstancingLevel instLvl = (PacoInstancingLevel) level;
        InstanceManager manager = instLvl.pandoraCore$getManager();
        manager.markFrame();
        for (Entity entity : level.entitiesForRendering()) {
            InstancedEntityRenderer renderer = ((EntityTypeAttachments) entity.getType()).pandoraCore$getInstancedRenderer();
            if (renderer != null && renderer.shouldRender(entity, camera))
                renderer.render(instLvl, entity, entity.getPosition(partialTick), partialTick, camera);
        }
        manager.drawFrame(instLvl);
        InstancerHooks.postEndInstancing();

        modelView.popMatrix();
        RenderSystem.applyModelViewMatrix();

        PaCoRenderState.ACTIVE_ENVIRONMENT = instLvl;
        InstancerHooks.preStartInstancing();
        manager.markFrame();
    }

    /** Draws what was batched while vanilla rendered entities (instanced items in item frames, on the ground...). */
    public static void endEntityPass(ClientLevel level) {
        PacoInstancingLevel instLvl = (PacoInstancingLevel) level;
        instLvl.pandoraCore$getManager().drawFrame(instLvl);
        InstancerHooks.postEndInstancing();
        PaCoRenderState.resetInstancerState();
        PaCoRenderState.ACTIVE_ENVIRONMENT = null;
    }

    /**
     * Instanced block entities of the visible sections.
     *
     * @param view     multiplied onto the model-view stack for the pass, or {@code null} when the camera rotation is
     *                 already on it (vanilla, from its entity pass onward)
     * @param frustum  a plain vanilla frustum uses the fast corner checks; anything else (Iris' shadow frustums) is
     *                 asked through {@link Frustum#isVisible}
     * @param sections calls the given consumer with each visible section's bounding box and instanced block entities
     */
    public static void blockEntityPass(ClientLevel level, @Nullable Matrix4f view, Frustum frustum, float partialTick, Vec3 camera,
                                       Consumer<BiConsumer<AABB, List<BlockEntity>>> sections) {
        PaCoRenderState.setupWorld();
        setupLighting(level);
        Matrix4fStack modelView = RenderSystem.getModelViewStack();
        if (view != null) {
            modelView.pushMatrix();
            modelView.mul(view);
            RenderSystem.applyModelViewMatrix();
        }
        InstancerHooks.preStartInstancing();

        PacoInstancingLevel instLvl = (PacoInstancingLevel) level;
        InstanceManager manager = instLvl.pandoraCore$getManager();
        manager.markFrame();
        boolean vanillaFrustum = frustum.getClass() == Frustum.class;
        PaCoFrustum pcFrustum = (PaCoFrustum) frustum;

        sections.accept((sectionBox, bes) -> {
            if (bes.isEmpty()) return;
            // Few block entities, or the whole section is in view: skip the per-block-entity frustum checks.
            // Port: only for the vanilla frustum. Iris' shadow frustums also cull block entities by its entity shadow
            // distance, which the section box does not cover, so a section with 1-3 boards cast shadows past that
            // distance while one with 4+ did not.
            boolean whole = vanillaFrustum && (bes.size() < 4 || pcFrustum.pandoraCore$containsAllCorners(BOX.set(sectionBox)));
            for (BlockEntity be : bes) {
                if (be.isRemoved()) continue;
                InstancedBlockEntityRenderer renderer = ((BlockEntityTypeAttachments) be.getType()).pandoraCore$getInstancedRenderer();
                if (renderer == null || !renderer.shouldRender(be, camera)) continue;
                BlockPos pos = be.getBlockPos();
                if (!whole) {
                    renderer.getCullBox(BOX, instLvl, be, pos);
                    if (vanillaFrustum) {
                        SPHERE.contain(BOX);
                        if (!pcFrustum.pandoraCore$isInFrustum(SPHERE) || !pcFrustum.pandoraCore$isInFrustum(BOX)) continue;
                    } else if (!frustum.isVisible(new AABB(BOX.minX, BOX.minY, BOX.minZ, BOX.maxX, BOX.maxY, BOX.maxZ))) {
                        continue;
                    }
                }
                renderer.render(instLvl, be, pos, partialTick, camera);
            }
        });
        manager.drawFrame(instLvl);

        InstancerHooks.postEndInstancing();
        if (view != null) {
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
        }
        PaCoRenderState.resetInstancerState();
    }
}
