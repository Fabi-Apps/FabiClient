/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.core.FabiPaths;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/** Preferencias persistentes de interfaz (sonidos de menú y música de pantalla principal). */
public final class UiPrefs {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static boolean loaded;
    private static boolean titleMusic;

    private UiPrefs() {
    }

    private static Path file() {
        return FabiPaths.config().resolve("ui-prefs.json");
    }

    private static synchronized void load() {
        if (loaded) {
            return;
        }
        loaded = true;
        Path path = file();
        if (!Files.exists(path)) {
            return;
        }
        try {
            JsonObject o = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
            if (o != null && o.has("titleMusic") && o.get("titleMusic").isJsonPrimitive()) {
                titleMusic = o.get("titleMusic").getAsBoolean();
            }
        } catch (Exception ignored) {
            titleMusic = false;
        }
    }

    private static synchronized void save() {
        Path path = file();
        JsonObject o = new JsonObject();
        o.addProperty("titleMusic", titleMusic);
        try {
            Files.createDirectories(path.getParent());
            Path tmp = path.resolveSibling("ui-prefs.json.tmp");
            Files.writeString(tmp, GSON.toJson(o), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (Exception e) {
            FabiClientMod.LOGGER.warn("No se pudo guardar ui-prefs.json", e);
        }
    }

    public static boolean sounds() {
        return FabiClientMod.isSoundsEnabled();
    }

    public static void setSounds(boolean on) {
        FabiConfig cfg = FabiClientMod.config();
        if (cfg != null) {
            cfg.soundsEnabled(on);
            FabiClientMod.saveConfig();
        }
    }

    public static boolean titleMusic() {
        load();
        return titleMusic;
    }

    public static void setTitleMusic(boolean on) {
        load();
        if (titleMusic != on) {
            titleMusic = on;
            save();
        }
    }
}
