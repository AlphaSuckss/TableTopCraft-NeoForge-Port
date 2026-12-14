package andrews.table_top_craft.util;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * Port: checks every serverbound packet makes before it touches a block. Upstream trusted the position a client sent,
 * so a modified client could change any board in the dimension (also inside spawn protection) and make the server load
 * chunks for far away positions.
 */
public final class PacketChecks
{
	/** Screens stay open while the player steps back a little, so allow a few blocks past the normal reach. */
	private static final double REACH_SLACK = 4.0D;

	private PacketChecks() {}

	public static boolean canUse(Player player, BlockPos pos)
	{
		if (player == null || pos == null || player.isSpectator() || !player.isAlive())
			return false;
		Level level = player.level();
		// isLoaded never loads a chunk, unlike getBlockEntity/getBlockState.
		if (!level.isLoaded(pos) || !level.getWorldBorder().isWithinBounds(pos))
			return false;
		return player.canInteractWithBlock(pos, REACH_SLACK) && level.mayInteract(player, pos);
	}
}
