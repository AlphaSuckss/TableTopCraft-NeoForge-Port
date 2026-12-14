package andrews.table_top_craft.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Port addition: the Config button in the mod list. Client only. */
public final class TTCConfigScreen
{
	private TTCConfigScreen() {}

	public static void register(ModContainer container)
	{
		container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
	}
}
