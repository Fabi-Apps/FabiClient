package com.fabianclient.mod.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

import com.fabianclient.mod.ClientPlatform;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Ajustes del mod, persistidos en config/fabianclient.json (gson, como Millida con SettingsFile).
 * Incluye el equipamiento del vestidor para que sobreviva al cierre del juego.
 */
public final class FabianSettings {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public boolean cosmeticsEnabled = true;
    public boolean showOwn = true;
    public boolean httpCatalog = false; // refresco HTTP del catálogo vía api_base (apagado por defecto)
    public Map<String, String> equipped = new LinkedHashMap<>();

    private transient boolean dirty;

    public static FabianSettings load(Path file) {
        FabianSettings settings = new FabianSettings();
        if (file != null && Files.isRegularFile(file)) {
            try (Reader reader = Files.newBufferedReader(file)) {
                FabianSettings read = GSON.fromJson(reader, FabianSettings.class);
                if (read != null) {
                    settings.cosmeticsEnabled = read.cosmeticsEnabled;
                    settings.showOwn = read.showOwn;
                    settings.httpCatalog = read.httpCatalog;
                    settings.equipped = read.equipped == null ? settings.equipped : read.equipped;
                }
            } catch (IOException | RuntimeException ignored) {
                // config corrupta: se regenera con valores por defecto
            }
        }
        return settings;
    }

    public void save(Path file) {
        if (file == null) {
            return;
        }
        try {
            if (file.getParent() != null) {
                Files.createDirectories(file.getParent());
            }
            try (Writer writer = Files.newBufferedWriter(file)) {
                GSON.toJson(this, writer);
            }
            dirty = false;
        } catch (IOException | RuntimeException ignored) {
            // no se pudo guardar: se reintentará en el próximo guardado con cambios
        }
    }

    public void markDirty() {
        dirty = true;
    }

    public void saveIfDirty(Path file) {
        if (dirty) {
            save(file);
        }
    }

    /** Equipa un cosmético en su slot (CAPE/HAT/BACK); null lo desequipa. */
    public void equip(String type, String itemId) {
        if (itemId == null) {
            equipped.remove(type);
        } else {
            equipped.put(type, itemId);
        }
        markDirty();
    }

    public String equippedIn(String type) {
        return equipped.get(type);
    }
}
