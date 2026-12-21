package com.fabiclient.mod.core;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * FabiClient data locations (equivalent of Velo's VeloPaths):
 * everything the ported Velo menus persist lives under
 * {@code <game>/config/fabiclient/}.
 */
public final class FabiPaths {
    private static Path gameDir;
    private static Path configDir;

    private FabiPaths() {
    }

    public static void init(Path gameDirectory) {
        gameDir = gameDirectory;
        configDir = gameDirectory.resolve("config").resolve("fabiclient");
        try {
            Files.createDirectories(configDir);
        } catch (Exception ignored) {
        }
    }

    /** {@code <game>/config/fabiclient} - where the menu look/screens JSON files live. */
    public static Path config() {
        if (configDir == null) {
            init(Path.of("config").getParent() == null ? Path.of(".") : Path.of("."));
        }
        return configDir;
    }

    /** The fabiclient root ({@code <game>/config/fabiclient}); pictures live under {@code backgrounds/}. */
    public static Path root() {
        return config();
    }

    public static void ensureDirectories() {
        try {
            Files.createDirectories(config());
        } catch (Exception ignored) {
        }
    }

    /** The module manifest file (Velo's module registry writes it; FabiClient keeps a local copy). */
    public static Path manifestFile() {
        return config().resolve("modules-manifest.json");
    }

    /** Per-account subdirectory (FabiClient keeps everything in one folder). */
    public static Path accountConfig(String name) {
        return config().resolve(name);
    }

    public static Path backgrounds() {
        Path p = root().resolve("backgrounds");
        try {
            Files.createDirectories(p);
        } catch (Exception ignored) {
        }
        return p;
    }
}
