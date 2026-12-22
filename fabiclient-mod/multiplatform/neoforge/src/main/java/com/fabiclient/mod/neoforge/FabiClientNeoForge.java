package com.fabiclient.mod.neoforge;

import com.fabiclient.mod.platform.PlatformBridge;
import java.nio.file.Path;
import java.util.List;

/**
 * NeoForge entrypoint scaffold for Minecraft 1.20.4 - 26.4.1.
 * Registers a NeoForge PlatformBridge so the shared FabiClient core runs identically.
 */
public final class FabiClientNeoForge {
    public static final String MOD_ID = "fabiclient";

    public FabiClientNeoForge() {
        PlatformBridge.set(new NeoForgePlatformBridge());
    }

    private static final class NeoForgePlatformBridge implements PlatformBridge {
        @Override public String loaderName() { return "neoforge"; }
        @Override public String minecraftVersion() { return System.getProperty("fabiclient.mcVersion", "26.4.1"); }
        @Override public Path gameDir() { return Path.of(".").toAbsolutePath().normalize(); }
        @Override public Path configDir() { return gameDir().resolve("config").resolve("fabiclient"); }
        @Override public boolean isModLoaded(String modId) { return MOD_ID.equals(modId); }
        @Override public List<ModInfo> installedMods() { return List.of(); }
        @Override public void copyToClipboard(String text) {}
    }
}
