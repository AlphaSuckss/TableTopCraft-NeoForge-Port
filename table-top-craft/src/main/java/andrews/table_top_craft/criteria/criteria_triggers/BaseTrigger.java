package andrews.table_top_craft.criteria.criteria_triggers;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.server.level.ServerPlayer;

import java.util.Optional;

/**
 * An essentially empty CriteriaTrigger class, that allows us to easily add
 * a bunch of Criteria quickly. These Criteria are then triggered through code,
 * as there aren't any conditions to trigger them from within a Json.
 * <p>NeoForge port: 1.20.2+ triggers are registry entries (see TTCCriteriaTriggers) and decode their instances with a codec.</p>
 */
public class BaseTrigger extends SimpleCriterionTrigger<BaseTrigger.TriggerInstance>
{
    @Override
    public Codec<TriggerInstance> codec()
    {
        return TriggerInstance.CODEC;
    }

    /**
     * Called to trigger the Criteria.
     * @param serverPlayer The ServerPlayer that gets the advancement
     */
    public void trigger(ServerPlayer serverPlayer)
    {
        this.trigger(serverPlayer, triggerInstance -> true);
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player) implements SimpleCriterionTrigger.SimpleInstance
    {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player)
        ).apply(instance, TriggerInstance::new));
    }
}
