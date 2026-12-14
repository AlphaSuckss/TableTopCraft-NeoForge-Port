package com.github.andrew0030.pandora_core;

import com.github.andrew0030.pandora_core.utils.logger.PaCoLogger;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

/**
 * NeoForge port entry point. Upstream's common init also registers test content, the config/update-checker
 * systems and world modifiers; this port only carries the renderer (instancer, templater, fastlib), so the
 * common side has nothing to set up.
 */
@Mod(PandoraCore.MOD_ID)
public class PandoraCore {
    public static final String MOD_ID = "pandora_core";
    public static final String MOD_NAME = "Pandora Core";
    private static final Logger LOGGER = PaCoLogger.create(MOD_NAME);

    public PandoraCore(IEventBus modBus) {
        if (FMLEnvironment.dist == Dist.CLIENT)
            PandoraCoreClient.init(modBus);
    }
}
