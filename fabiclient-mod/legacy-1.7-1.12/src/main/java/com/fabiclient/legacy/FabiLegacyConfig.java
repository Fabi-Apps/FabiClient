package com.fabiclient.legacy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Configuración persistente en Java 8 para el núcleo Legacy (1.7.10 / 1.8.9 / 1.12.2):
 * posiciones HUD, escala, color de acento, zoom, streamer mode y teclas configurables.
 */
public final class FabiLegacyConfig {
    private final File file;
    private final Properties props = new Properties();

    public FabiLegacyConfig(File file) {
        this.file = file;
    }

    public synchronized void load() {
        if (file == null || !file.isFile()) {
            return;
        }
        FileInputStream in = null;
        try {
            in = new FileInputStream(file);
            props.load(in);
        } catch (IOException ignored) {
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) {}
            }
        }
    }

    public synchronized void save() {
        if (file == null) {
            return;
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(file);
            props.store(out, "FabiClient Legacy settings");
        } catch (IOException ignored) {
        } finally {
            if (out != null) {
                try { out.close(); } catch (IOException ignored) {}
            }
        }
    }

    public synchronized String getString(String key, String fallback) {
        String v = props.getProperty(key);
        return v == null ? fallback : v;
    }

    public synchronized void setString(String key, String value) {
        props.setProperty(key, value == null ? "" : value);
        save();
    }

    public synchronized boolean getBool(String key, boolean fallback) {
        String v = props.getProperty(key);
        return v == null ? fallback : Boolean.parseBoolean(v);
    }

    public synchronized void setBool(String key, boolean value) {
        props.setProperty(key, Boolean.toString(value));
        save();
    }

    public synchronized int getInt(String key, int fallback) {
        String v = props.getProperty(key);
        if (v == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public synchronized void setInt(String key, int value) {
        props.setProperty(key, Integer.toString(value));
        save();
    }

    public synchronized float getFloat(String key, float fallback) {
        String v = props.getProperty(key);
        if (v == null) {
            return fallback;
        }
        try {
            return Float.parseFloat(v.trim());
        } catch (NumberFormatException ignored) {
            return fallback;
        }
    }

    public synchronized void setFloat(String key, float value) {
        props.setProperty(key, Float.toString(value));
        save();
    }

    public float hudScale(String moduleId) {
        return Math.max(0.5f, Math.min(2.5f, getFloat("hud." + moduleId + ".scale", 1.0f)));
    }

    public void setHudScale(String moduleId, float scale) {
        setFloat("hud." + moduleId + ".scale", Math.max(0.5f, Math.min(2.5f, scale)));
    }

    public float hudX(String moduleId, float defaultX) {
        return Math.max(0.0f, Math.min(0.98f, getFloat("hud." + moduleId + ".x", defaultX)));
    }

    public float hudY(String moduleId, float defaultY) {
        return Math.max(0.0f, Math.min(0.98f, getFloat("hud." + moduleId + ".y", defaultY)));
    }

    public void setHudPos(String moduleId, float x, float y) {
        props.setProperty("hud." + moduleId + ".x", Float.toString(Math.max(0.0f, Math.min(0.98f, x))));
        props.setProperty("hud." + moduleId + ".y", Float.toString(Math.max(0.0f, Math.min(0.98f, y))));
        save();
    }

    public int accentRgb() {
        return getInt("theme.accent", 0x5EC46D);
    }

    public void setAccentRgb(int rgb) {
        setInt("theme.accent", rgb & 0xFFFFFF);
    }

    public float zoomFactor() {
        return Math.max(1.5f, Math.min(12.0f, getFloat("zoom.factor", 4.0f)));
    }

    public void setZoomFactor(float factor) {
        setFloat("zoom.factor", Math.max(1.5f, Math.min(12.0f, factor)));
    }

    public boolean hideCoordsInStreamerMode() {
        return getBool("streamer.hideCoords", true);
    }

    public boolean hideNickInStreamerMode() {
        return getBool("streamer.hideNick", true);
    }

    public String maskCoordinates(int x, int y, int z) {
        if (FabiLegacyMod.isModuleEnabled("streamer_mode") && hideCoordsInStreamerMode()) {
            return "XYZ: ***, ***, ***";
        }
        return "XYZ: " + x + ", " + y + ", " + z;
    }

    public String maskName(String playerName) {
        if (playerName == null) {
            return "";
        }
        if (FabiLegacyMod.isModuleEnabled("streamer_mode") && hideNickInStreamerMode()) {
            return "FabiPlayer";
        }
        return playerName;
    }
}
