package com.fabiclient.mod.forge;

import com.fabiclient.mod.platform.PlatformBridge;
import java.nio.file.Path;
import java.util.List;

/**
 * Forge entrypoint scaffold for Minecraft 1.16.5 - 1.20.1.
 * Registers a Forge PlatformBridge so the shared FabiClient core runs identically.
 */
public final class FabiClientForge {
    public static final String MOD_ID = "fabiclient";

    public FabiClientForge() {
        PlatformBridge.set(new ForgePlatformBridge());
    }

    private static final class ForgePlatformBridge implements PlatformBridge {
        @Override public String loaderName() { return "forge"; }
        @Override public String minecraftVersion() { return System.getProperty("fabiclient.mcVersion", "1.20.1"); }
        @Override public Path gameDir() { return Path.of(".").toAbsolutePath().normalize(); }
        @Override public Path configDir() { return gameDir().resolve("config").resolve("fabiclient"); }
        @Override public boolean isModLoaded(String modId) { return MOD_ID.equals(modId); }
        @Override public List<ModInfo> installedMods() { return List.of(); }
        @Override public void copyToClipboard(String text) {}
    }
}
