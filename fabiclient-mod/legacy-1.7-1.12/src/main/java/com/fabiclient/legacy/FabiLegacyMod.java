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
 * Legacy (Java 8) essential core for Minecraft 1.7.10, 1.8.9, and 1.12.2.
 * Shares the same launcher bridge environment variables and essential module IDs
 * as modern FabiClient without requiring LWJGL 3 or modern GuiGraphics APIs.
 */
public final class FabiLegacyMod {

    public static final String MOD_ID = "fabiclient";
    public static final String VERSION = "1.5.0";

    /** Same environment variables as modern AccountBridgeClient. */
    public static final String ENV_LAUNCHER_API = "FABICLIENT_LAUNCHER_API";
    public static final String ENV_LAUNCHER_KEY = "FABICLIENT_LAUNCHER_KEY";
    public static final String ENV_ACCOUNT_KIND = "FABICLIENT_ACCOUNT_KIND";
    public static final String HEADER_LAUNCHER_KEY = "X-FabiClient-Key";

    public static final List<String> ESSENTIAL_MODULES = Collections.unmodifiableList(Arrays.asList(
        "fps",
        "cps",
        "ping",
        "coordinates",
        "keystrokes",
        "armor_status",
        "potions",
        "toggle_sprint",
        "zoom",
        "waypoints",
        "fullbright",
        "streamer_mode"
    ));

    private static final Properties STATE = new Properties();
    private static File configFile;

    private FabiLegacyMod() {}

    public static void init(File gameDir) {
        File dir = new File(new File(gameDir, "config"), "fabiclient");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        configFile = new File(dir, "legacy-modules.properties");
        load();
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
