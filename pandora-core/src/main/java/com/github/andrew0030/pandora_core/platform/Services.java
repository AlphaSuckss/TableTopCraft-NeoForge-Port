package com.github.andrew0030.pandora_core.platform;

/**
 * NeoForge port: upstream loads one platform helper per loader through ServiceLoader. This port only runs on NeoForge,
 * so the helpers are plain classes.
 */
public final class Services {
    public static final NeoForgePlatformHelper PLATFORM = new NeoForgePlatformHelper();
    public static final NeoForgeReloadListenerHelper RELOAD_LISTENER = new NeoForgeReloadListenerHelper();

    private Services() {}
}
