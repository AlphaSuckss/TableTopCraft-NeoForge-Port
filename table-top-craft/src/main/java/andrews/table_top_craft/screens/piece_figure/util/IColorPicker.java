package andrews.table_top_craft.screens.piece_figure.util;

import net.neoforged.neoforge.client.gui.widget.ExtendedSlider;

public interface IColorPicker
{
    TTCColorPicker getColorPicker();
    ExtendedSlider getRedSlider();
    ExtendedSlider getGreenSlider();
    ExtendedSlider getBlueSlider();
    ExtendedSlider getSaturationSlider();
    boolean isColorPickerActive();
}