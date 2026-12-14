package andrews.table_top_craft.util;

import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;

/** NeoForge port: 1.21 dropped DyeColor#getTextureDiffuseColors (float[]) for an ARGB int. */
public final class TTCDyeColors
{
    private TTCDyeColors() {}

    /** @return the dye's texture diffuse color as {red, green, blue}, each 0-1, like 1.20's float array */
    public static float[] diffuse(DyeColor color)
    {
        int argb = color.getTextureDiffuseColor();
        return new float[] {FastColor.ARGB32.red(argb) / 255F, FastColor.ARGB32.green(argb) / 255F, FastColor.ARGB32.blue(argb) / 255F};
    }
}
