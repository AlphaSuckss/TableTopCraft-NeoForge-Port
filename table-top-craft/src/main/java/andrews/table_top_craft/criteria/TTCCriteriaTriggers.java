package andrews.table_top_craft.criteria;

import andrews.table_top_craft.criteria.criteria_triggers.BaseTrigger;
import andrews.table_top_craft.criteria.predicates.BlockEntityDataPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import andrews.table_top_craft.util.Reference;
import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class TTCCriteriaTriggers
{
    public static final DeferredRegister<CriterionTrigger<?>> TRIGGERS = DeferredRegister.create(Registries.TRIGGER_TYPE, Reference.MODID);

    public static final DeferredHolder<CriterionTrigger<?>, BaseTrigger> MAKE_CHESS_MOVE = TRIGGERS.register("made_chess_move", BaseTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BaseTrigger> MAKE_CHECK_MATE_MOVE = TRIGGERS.register("made_check_mate_move", BaseTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BaseTrigger> MAKE_EN_PASSANT_MOVE = TRIGGERS.register("made_en_passant_move", BaseTrigger::new);
    public static final DeferredHolder<CriterionTrigger<?>, BaseTrigger> MAKE_CONNECT_FOUR_VICTORY_MOVE = TRIGGERS.register("made_connect_four_victory_move", BaseTrigger::new);

    public static final DeferredRegister<ItemSubPredicate.Type<?>> ITEM_PREDICATES = DeferredRegister.create(Registries.ITEM_SUB_PREDICATE_TYPE, Reference.MODID);

    public static final DeferredHolder<ItemSubPredicate.Type<?>, ItemSubPredicate.Type<BlockEntityDataPredicate>> BLOCK_ENTITY_DATA = ITEM_PREDICATES.register("block_entity_data", () -> new ItemSubPredicate.Type<>(BlockEntityDataPredicate.CODEC));
}
