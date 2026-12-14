package com.github.andrew0030.pandora_core.platform;

import com.github.andrew0030.pandora_core.utils.LogicalSide;
import com.github.andrew0030.pandora_core.utils.resource.PacoResourceManager;
import com.github.andrew0030.pandora_core.utils.resource.ResourceDispatcher;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;

/** Registers Pandora Core's resource loaders with NeoForge (client side only; the server side has none). */
public final class NeoForgeReloadListenerHelper {
    private final List<Function<LogicalSide, List<PacoResourceManager>>> clientLoaders = new ArrayList<>();

    public void registerResourceLoader(Function<LogicalSide, List<PacoResourceManager>> function) {
        clientLoaders.add(function);
    }

    /** Called from the client entry point with the mod event bus. */
    public void attachClient(IEventBus modBus) {
        modBus.addListener(RegisterClientReloadListenersEvent.class, event -> {
            for (Function<LogicalSide, List<PacoResourceManager>> function : clientLoaders) {
                List<PacoResourceManager> managers = function.apply(LogicalSide.CLIENT);
                if (managers == null) continue;
                for (PacoResourceManager manager : managers) event.registerReloadListener(wrap(manager));
            }
        });
    }

    private static PreparableReloadListener wrap(PacoResourceManager manager) {
        return new PreparableReloadListener() {
            @Override
            public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager resourceManager,
                                                  ProfilerFiller prepProfiler, ProfilerFiller reloadProfiler,
                                                  Executor backgroundExecutor, Executor gameExecutor) {
                ResourceDispatcher dispatcher = new ResourceDispatcher(barrier, prepProfiler, reloadProfiler, backgroundExecutor, gameExecutor);
                manager.run(resourceManager, dispatcher);
                return dispatcher.future();
            }

            @Override
            public String getName() {
                return "pandora_core:" + manager.getClass().getSimpleName();
            }
        };
    }
}
