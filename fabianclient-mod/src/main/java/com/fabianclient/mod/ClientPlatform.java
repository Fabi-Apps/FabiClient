package com.fabianclient.mod;

import java.nio.file.Files;
import java.nio.file.Path;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Plataforma abstracta del mod (port de net.millida.mod.ClientPlatform). */
public abstract class ClientPlatform {
    public static final Logger LOGGER = LoggerFactory.getLogger("fabianclient");

    public abstract String loaderName();

    public abstract String modVersion();

    public abstract Path dataDir();

    public abstract Path configFile();

    public abstract boolean development();

    public Logger logger() {
        return LOGGER;
    }

    public Path cacheDir() {
        Path dir = dataDir().resolve("cache");
        try {
            Files.createDirectories(dir);
        } catch (Exception ignored) {
            // el cache es opcional: si no se puede crear, se descarga cada vez
        }
        return dir;
    }
}
