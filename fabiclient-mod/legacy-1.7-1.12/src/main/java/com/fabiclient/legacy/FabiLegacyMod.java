package com.fabiclient.legacy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * Núcleo esencial Java 8 de FabiClient para Minecraft Legacy (1.7.10, 1.8.9 y 1.12.2).
 * Comparte IDs de módulos, perfiles de HUD, waypoints, utilidades de sesión y puente
 * del launcher sin depender de LWJGL 3 ni APIs modernas de GuiGraphics.
 */
public final class FabiLegacyMod {

    public static final String MOD_ID = "fabiclient";
    public static final String VERSION = resolveVersion();

    private static String resolveVersion() {
        try {
            return net.fabricmc.loader.api.FabricLoader.getInstance()
                .getModContainer(MOD_ID)
                .map(c -> c.getMetadata().getVersion().getFriendlyString())
                .orElse("0.0.0");
        } catch (Throwable ignored) {
            return "0.0.0";
        }
    }

    /** Mismas variables de entorno que AccountBridgeClient en moderno. */
    public static final String ENV_LAUNCHER_API = "FABICLIENT_LAUNCHER_API";
    public static final String ENV_LAUNCHER_KEY = "FABICLIENT_LAUNCHER_KEY";
    public static final String ENV_ACCOUNT_KIND = "FABICLIENT_ACCOUNT_KIND";
    public static final String HEADER_LAUNCHER_KEY = "X-FabiClient-Key";

    public static final List<String> ESSENTIAL_MODULES = Collections.unmodifiableList(Arrays.asList(
        "fps",
        "cps",
        "ping",
        "coordinates",
        "direction",
        "portal_coords",
        "keystrokes",
        "memory_hud",
        "speed_hud",
        "clock",
        "session_timer",
        "server_address",
        "toggle_sprint",
        "zoom",
        "waypoints",
        "fullbright",
        "custom_crosshair",
        "mouse_buttons",
        "chunk_coords",
        "frametime_hud",
        "session_stats",
        "streamer_mode"
    ));

    private static final Properties STATE = new Properties();
    private static File configDir;
    private static File configFile;
    private static FabiLegacyConfig legacyConfig;
    private static FabiLegacyWaypoints waypoints;
    private static FabiLegacyCpsTracker cpsTracker;

    private FabiLegacyMod() {}

    public static void init(File gameDir) {
        configDir = new File(new File(gameDir, "config"), "fabiclient");
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
        configFile = new File(configDir, "legacy-modules.properties");
        load();

        legacyConfig = new FabiLegacyConfig(new File(configDir, "legacy-settings.properties"));
        legacyConfig.load();

        waypoints = new FabiLegacyWaypoints(new File(configDir, "legacy-waypoints.properties"));
        waypoints.load();

        cpsTracker = new FabiLegacyCpsTracker();
    }

    public static File configDir() {
        return configDir;
    }

    public static FabiLegacyConfig config() {
        return legacyConfig;
    }

    public static FabiLegacyWaypoints waypoints() {
        return waypoints;
    }

    public static FabiLegacyCpsTracker cpsTracker() {
        return cpsTracker;
    }

    public static boolean isModuleEnabled(String id) {
        String val = STATE.getProperty(id);
        if (val != null) {
            return Boolean.parseBoolean(val);
        }
        return "fps".equals(id) || "coordinates".equals(id) || "zoom".equals(id) || "waypoints".equals(id);
    }

    public static void setModuleEnabled(String id, boolean enabled) {
        STATE.setProperty(id, Boolean.toString(enabled));
        save();
    }

    public static String launcherApiUrl() {
        return System.getenv(ENV_LAUNCHER_API);
    }

    public static String launcherKey() {
        return System.getenv(ENV_LAUNCHER_KEY);
    }

    public static void load() {
        if (configFile == null || !configFile.isFile()) {
            return;
        }
        FileInputStream in = null;
        try {
            in = new FileInputStream(configFile);
            STATE.load(in);
        } catch (IOException ignored) {
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) {}
            }
        }
    }

    public static void save() {
        if (configFile == null) {
            return;
        }
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(configFile);
            STATE.store(out, "FabiClient Legacy essential module toggles");
        } catch (IOException ignored) {
        } finally {
            if (out != null) {
                try { out.close(); } catch (IOException ignored) {}
            }
        }
    }
}
