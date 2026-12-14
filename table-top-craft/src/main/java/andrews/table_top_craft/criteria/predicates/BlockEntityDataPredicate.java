package andrews.table_top_craft.criteria.predicates;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.advancements.critereon.NbtPredicate;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * Item predicate on the stored block entity data, matching like 1.20's item {@code "nbt"} did for
 * {@code BlockEntityTag}: every given key must be present with an equal value.
 * <p>NeoForge port: 1.20.5 moved BlockEntityTag into the {@code minecraft:block_entity_data} component, which has no
 * partial-match predicate of its own. Used in JSON as {@code "predicates": {"table_top_craft:block_entity_data": "{PieceSet: 2}"}}.</p>
 */
public record BlockEntityDataPredicate(NbtPredicate value) implements ItemSubPredicate
{
    public static final Codec<BlockEntityDataPredicate> CODEC = NbtPredicate.CODEC.xmap(BlockEntityDataPredicate::new, BlockEntityDataPredicate::value);

    @Override
    public boolean matches(ItemStack stack)
    {
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data != null && NbtUtils.compareNbt(this.value.tag(), data.getUnsafe(), true);
    }
}
