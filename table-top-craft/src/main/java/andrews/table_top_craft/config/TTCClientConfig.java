package andrews.table_top_craft.config;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Port addition: client settings (config/table_top_craft-client.toml, or Mods > Table Top Craft > Config). */
public final class TTCClientConfig
{
	public enum PieceDetail
	{
		/** Far pieces use simpler meshes, which keeps many boards fast under shader packs. */
		BALANCED,
		/** Every piece always uses the model as made. */
		FULL
	}

	public static final ModConfigSpec SPEC;
	public static final ModConfigSpec.EnumValue<PieceDetail> PIECE_DETAIL;

	static
	{
		ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
		PIECE_DETAIL = builder
				.comment("How detailed chess pieces and figures in the world are drawn.",
						"BALANCED: pieces far away (about 10 blocks at 1080p) use simpler meshes. Faster with many boards, mostly with shader packs.",
						"FULL: always the full model.")
				.translation("table_top_craft.configuration.pieceDetail")
				.defineEnum("pieceDetail", PieceDetail.BALANCED);
		SPEC = builder.build();
	}

	private TTCClientConfig() {}

	/** Safe before the config file has loaded. */
	public static boolean fullDetail()
	{
		return SPEC.isLoaded() && PIECE_DETAIL.get() == PieceDetail.FULL;
	}
}
