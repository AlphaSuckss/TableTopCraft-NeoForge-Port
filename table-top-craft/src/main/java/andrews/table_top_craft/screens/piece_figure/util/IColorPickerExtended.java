package andrews.table_top_craft.screens.piece_figure.util;

import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;

public interface IColorPickerExtended
{
    ExtendedSlider getOptionalRedSlider();
    ExtendedSlider getOptionalGreenSlider();
    ExtendedSlider getOptionalBlueSlider();
    boolean isOptionalColorPickerActive();
}
