package com.fabiclient.mod.platform;

import java.nio.file.Path;
import java.util.List;

/**
 * Loader-agnostic platform abstraction shared across Fabric, Quilt, NeoForge, Forge, and Legacy Fabric.
 */
public interface PlatformBridge {

    record ModInfo(String id, String name, String version, String description, List<String> authors) {}

    String loaderName();

    String minecraftVersion();

    Path gameDir();

    Path configDir();

    boolean isModLoaded(String modId);

    List<ModInfo> installedMods();

    void copyToClipboard(String text);

    static PlatformBridge get() {
        return PlatformHolder.INSTANCE;
    }

    static void set(PlatformBridge bridge) {
        if (bridge != null) {
            PlatformHolder.INSTANCE = bridge;
        }
    }

    final class PlatformHolder {
        private static PlatformBridge INSTANCE = new FabricPlatformBridge();
        private PlatformHolder() {}
    }
}
