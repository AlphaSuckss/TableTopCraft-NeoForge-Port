package andrews.table_top_craft.util;

import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.fml.ModList;

/**
 * Port addition: Sable (the physics library behind Create Aeronautics) keeps the blocks of a ship in a "sub-level"
 * far away and draws them moved to where the ship is, through the normal block entity renderers. The instanced
 * renderer draws block entities where they are stored, so on a ship the pieces would be drawn far away instead.
 * Block entities on a sub-level are therefore left out of instancing and drawn by their block entity renderer.
 */
public final class SubLevels
{
	/** Sable always brings Sable Companion with it. */
	private static final boolean SABLE = ModList.get().isLoaded("sablecompanion");

	private SubLevels() {}

	/** Whether this block entity is part of a Sable sub-level (a ship). */
	public static boolean isOnSubLevel(BlockEntity blockEntity)
	{
		if (!SABLE || !blockEntity.hasLevel())
			return false;
		// A block entity never moves between the world and a sub-level (assembling one makes new block entities).
		if (blockEntity instanceof Cached cached)
		{
			byte state = cached.tableTopCraft$subLevelState();
			if (state == 0)
			{
				state = Sable.check(blockEntity) ? (byte) 2 : (byte) 1;
				cached.tableTopCraft$setSubLevelState(state);
			}
			return state == 2;
		}
		return Sable.check(blockEntity);
	}

	/** Lets a block entity remember the answer. */
	public interface Cached
	{
		byte tableTopCraft$subLevelState();

		void tableTopCraft$setSubLevelState(byte state);
	}

	/** Only loaded when Sable is installed. */
	private static final class Sable
	{
		static boolean check(BlockEntity blockEntity)
		{
			return SableCompanion.INSTANCE.isInPlotGrid(blockEntity);
		}
	}
}
