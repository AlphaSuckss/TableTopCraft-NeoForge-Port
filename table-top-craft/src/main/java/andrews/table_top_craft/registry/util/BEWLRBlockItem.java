package andrews.table_top_craft.registry.util;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/** NeoForge port: upstream's custom item renderer hook here was already commented out, so this is a plain BlockItem. */
public class BEWLRBlockItem extends BlockItem
{
    public BEWLRBlockItem(Block pBlock, Properties pProperties)
    {
        super(pBlock, pProperties);
    }
}
