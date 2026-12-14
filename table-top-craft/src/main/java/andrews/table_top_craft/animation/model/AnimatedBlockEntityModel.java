package andrews.table_top_craft.animation.model;

import andrews.table_top_craft.animation.system.base.AnimatedBlockEntity;
import andrews.table_top_craft.animation.system.core.AdvancedAnimationState;
import andrews.table_top_craft.animation.system.core.AnimationHandler;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.Optional;
import java.util.function.Function;

public abstract class AnimatedBlockEntityModel extends Model implements IAnimatedModel
{
    public static final Vector3f ANIMATION_VECTOR_CACHE = new Vector3f();

    public AnimatedBlockEntityModel(Function<ResourceLocation, RenderType> renderType)
    {
        super(renderType);
    }

    @Override
    public void animate(AdvancedAnimationState state, float ageInTicks, float speed)
    {
        state.updateTime(ageInTicks, speed);
        if(state.isStarted())
            AnimationHandler.animate(this, state, ANIMATION_VECTOR_CACHE);
    }

    @Override
    public Optional<ModelPart> getAnyDescendantWithName(String name)
    {
        // Port: the part tree is fixed once the model is baked, so each name is searched once. This used to stream over
        // every part on every lookup, every frame, which made most of the renderer's garbage with many boards loaded.
        return this.descendantCache.computeIfAbsent(name, key -> {
            if(key.equals(this.root().getName()))
                return Optional.of(this.root());
            return this.root().getAllParts().filter((part) -> part.hasChild(key)).findFirst().map((part1) -> part1.getChild(key));
        });
    }

    private final java.util.Map<String, Optional<ModelPart>> descendantCache = new java.util.HashMap<>();

    /**
     * Call this inside the render() method inside the Renderer class
     * @param blockEntity The AnimatedBlockEntity
     * @param partialTick The partial ticks
     */
    public abstract void updateAnimations(AnimatedBlockEntity blockEntity, float partialTick);
}