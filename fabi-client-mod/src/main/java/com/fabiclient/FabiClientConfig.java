package com.fabiclient;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class FabiClientConfig {
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("fabiclient.properties");

    public boolean hudEnabled = true;
    public boolean toggleSprint = true;
    public boolean fullbright = false;
    public double zoomFactor = 0.25;

    public static FabiClientConfig load() {
        FabiClientConfig cfg = new FabiClientConfig();
        if (!Files.exists(CONFIG_PATH)) {
            cfg.save();
            return cfg;
        }
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(CONFIG_PATH)) {
            props.load(in);
            cfg.hudEnabled = Boolean.parseBoolean(props.getProperty("hudEnabled", "true"));
            cfg.toggleSprint = Boolean.parseBoolean(props.getProperty("toggleSprint", "true"));
            cfg.fullbright = Boolean.parseBoolean(props.getProperty("fullbright", "false"));
            cfg.zoomFactor = clamp(Double.parseDouble(props.getProperty("zoomFactor", "0.25")), 0.1, 0.6);
        } catch (Exception ignored) {
        }
        return cfg;
    }

    public void save() {
        Properties props = new Properties();
        props.setProperty("hudEnabled", Boolean.toString(hudEnabled));
        props.setProperty("toggleSprint", Boolean.toString(toggleSprint));
        props.setProperty("fullbright", Boolean.toString(fullbright));
        props.setProperty("zoomFactor", Double.toString(zoomFactor));
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) {
                props.store(out, "FabiClient Client Mod Configuration");
            }
        } catch (IOException ignored) {
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }
}
