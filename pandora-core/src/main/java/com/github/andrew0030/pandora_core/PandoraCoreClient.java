package com.github.andrew0030.pandora_core;

import com.github.andrew0030.pandora_core.client.PaCoClientTicker;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.InstanceManager;
import com.github.andrew0030.pandora_core.modules.instancer.instancing.engine.PacoInstancingLevel;
import com.github.andrew0030.pandora_core.modules.templater.TemplateShaderResourceLoader;
import com.github.andrew0030.pandora_core.platform.Services;
import com.github.andrew0030.pandora_core.utils.LogicalSide;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;

import java.util.List;

public class PandoraCoreClient {
    public static final TemplateShaderResourceLoader templateShaderLoader = new TemplateShaderResourceLoader();

    static void init(IEventBus modBus) {
        Services.RELOAD_LISTENER.registerResourceLoader(side -> side == LogicalSide.CLIENT ? List.of(templateShaderLoader) : null);
        Services.RELOAD_LISTENER.attachClient(modBus);

        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level != null && !mc.isPaused())
                PaCoClientTicker.tickGame();
            PaCoClientTicker.tickGlobal();
        });

        // Frees a level's instancing buffers as soon as the level unloads, instead of waiting for the
        // garbage collector (upstream notes: "should also tie some closure logic to level close event").
        NeoForge.EVENT_BUS.addListener(LevelEvent.Unload.class, event -> {
            if (event.getLevel().isClientSide() && event.getLevel() instanceof PacoInstancingLevel level) {
                InstanceManager manager = level.pandoraCore$getManager();
                if (manager != null)
                    manager.close();
            }
        });
    }
}
