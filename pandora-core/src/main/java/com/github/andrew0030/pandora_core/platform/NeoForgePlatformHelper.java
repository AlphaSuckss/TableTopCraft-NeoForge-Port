package com.github.andrew0030.pandora_core.platform;

import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLLoader;
import net.neoforged.fml.loading.FMLPaths;

import java.nio.file.Path;

public final class NeoForgePlatformHelper {
    public String getPlatformName() {
        return "NeoForge";
    }

    public boolean isModLoaded(String modId) {
        ModList list = ModList.get();
        if (list != null) return list.isLoaded(modId);
        // Before the mod list exists (mixin plugins), ask the loading mod list instead.
        return FMLLoader.getLoadingModList().getModFileById(modId) != null;
    }

    public boolean isDevelopmentEnvironment() {
        return !FMLLoader.isProduction();
    }

    public String getEnvironmentName() {
        return isDevelopmentEnvironment() ? "development" : "production";
    }

    public Path getGameDirectory() {
        return FMLPaths.GAMEDIR.get();
    }

    public Path getConfigDirectory() {
        return FMLPaths.CONFIGDIR.get();
    }
}
