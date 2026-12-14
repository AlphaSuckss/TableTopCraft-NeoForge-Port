package andrews.table_top_craft.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.jetbrains.annotations.Nullable;

/** NeoForge port: 1.20.5 moved item NBT into data components. */
public final class TTCItemData
{
    private TTCItemData() {}

    /** Replaces 1.20's BlockItem.getBlockEntityData: a copy of the stored block entity data, or null. */
    @Nullable
    public static CompoundTag getBlockEntityData(ItemStack stack)
    {
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? null : data.copyTag();
    }

    /** The stored block entity data without copying it, for per-frame reads. Never modify the result. */
    @Nullable
    @SuppressWarnings("deprecation")
    public static CompoundTag readBlockEntityData(ItemStack stack)
    {
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? null : data.getUnsafe();
    }
}
