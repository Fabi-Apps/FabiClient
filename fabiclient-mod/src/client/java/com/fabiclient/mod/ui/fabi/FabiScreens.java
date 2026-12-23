/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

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

/**
 * Preferencias de pantallas de FabiClient frente a las estándar de Minecraft.
 * Se persisten en {@code config/fabiclient/fabiclient-screens.json} y se mantienen
 * sincronizadas con {@link FabiConfig#customMainMenu()} y {@link FabiConfig#customPauseMenu()}.
 */
public final class FabiScreens {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static boolean loaded;
    private static long lastStamp = Long.MIN_VALUE;
    private static long checkedAt;

    private static boolean title = true;
    private static boolean pause = true;
    private static boolean advancements = true;
    private static boolean controls = true;
    private static boolean statistics = true;
    private static boolean resourcePacks = true;
    private static boolean servers = true;
    private static boolean worlds = true;
    private static boolean dialogs = true;

    private FabiScreens() {
    }

    private static Path file() {
        return FabiPaths.config().resolve("fabiclient-screens.json");
    }

    private static long stamp(Path path) {
        try {
            return Files.exists(path) ? Files.getLastModifiedTime(path).toMillis() ^ Files.size(path) : 0L;
        } catch (Exception ignored) {
            return 0L;
        }
    }

    private static synchronized void load() {
        long now = System.currentTimeMillis();
        if (loaded && now - checkedAt < 500L) {
            return;
        }
        checkedAt = now;
        Path path = file();
        long current = stamp(path);
        if (loaded && current == lastStamp) {
            return;
        }
        loaded = true;
        lastStamp = current;

        FabiConfig cfg = FabiClientMod.config();
        if (current == 0L) {
            if (cfg != null) {
                title = cfg.customMainMenu();
                pause = cfg.customPauseMenu();
            }
            return;
        }
        try {
            JsonObject o = JsonParser.parseString(Files.readString(path, StandardCharsets.UTF_8)).getAsJsonObject();
            title = bool(o, "title", cfg != null ? cfg.customMainMenu() : true);
            pause = bool(o, "pause", cfg != null ? cfg.customPauseMenu() : true);
            advancements = bool(o, "advancements", true);
            controls = bool(o, "controls", true);
            statistics = bool(o, "statistics", true);
            resourcePacks = bool(o, "resourcePacks", true);
            servers = bool(o, "servers", true);
            worlds = bool(o, "worlds", true);
            dialogs = bool(o, "dialogs", true);
        } catch (Exception ignored) {
            lastStamp = Long.MIN_VALUE + 1L;
        }
    }

    private static boolean bool(JsonObject o, String key, boolean fallback) {
        try {
            return o.has(key) && o.get(key).isJsonPrimitive() ? o.get(key).getAsBoolean() : fallback;
        } catch (Exception ignored) {
            return fallback;
        }
    }

    private static synchronized void save() {
        Path path = file();
        JsonObject o = new JsonObject();
        o.addProperty("title", title);
        o.addProperty("pause", pause);
        o.addProperty("advancements", advancements);
        o.addProperty("controls", controls);
        o.addProperty("statistics", statistics);
        o.addProperty("resourcePacks", resourcePacks);
        o.addProperty("servers", servers);
        o.addProperty("worlds", worlds);
        o.addProperty("dialogs", dialogs);
        try {
            Files.createDirectories(path.getParent());
            Path tmp = path.resolveSibling("fabiclient-screens.json.tmp");
            Files.writeString(tmp, GSON.toJson(o), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING);
            }
            lastStamp = stamp(path);
            checkedAt = System.currentTimeMillis();
            loaded = true;
        } catch (Exception e) {
            FabiClientMod.LOGGER.warn("No se pudo guardar fabiclient-screens.json", e);
        }
    }

    /** Pantalla principal de FabiClient (desactivada: pantalla estándar de Minecraft). */
    public static boolean title() {
        load();
        FabiConfig cfg = FabiClientMod.config();
        return FabiClientMod.menuStyleEnabled() && (cfg == null ? title : cfg.customMainMenu()) && title;
    }

    /** Preferencia guardada de la pantalla principal sin depender del módulo menu_style. */
    public static boolean titleEnabled() {
        load();
        FabiConfig cfg = FabiClientMod.config();
        return cfg != null ? cfg.customMainMenu() : title;
    }

    public static void setTitle(boolean on) {
        load();
        title = on;
        FabiConfig cfg = FabiClientMod.config();
        if (cfg != null) {
            cfg.customMainMenu(on);
            FabiClientMod.saveConfig();
        }
        save();
    }

    /** Menú de pausa de FabiClient (desactivado: menú estándar de Minecraft). */
    public static boolean pause() {
        load();
        FabiConfig cfg = FabiClientMod.config();
        return FabiClientMod.menuStyleEnabled() && (cfg == null ? pause : cfg.customPauseMenu()) && pause;
    }

    /** Preferencia guardada del menú de pausa sin depender del módulo menu_style. */
    public static boolean pauseEnabled() {
        load();
        FabiConfig cfg = FabiClientMod.config();
        return cfg != null ? cfg.customPauseMenu() : pause;
    }

    public static void setPause(boolean on) {
        load();
        pause = on;
        FabiConfig cfg = FabiClientMod.config();
        if (cfg != null) {
            cfg.customPauseMenu(on);
            FabiClientMod.saveConfig();
        }
        save();
    }

    public static boolean advancements() {
        load();
        return advancements;
    }

    public static void setAdvancements(boolean on) {
        load();
        advancements = on;
        save();
    }

    public static boolean controls() {
        load();
        return controls;
    }

    public static void setControls(boolean on) {
        load();
        controls = on;
        save();
    }

    public static boolean statistics() {
        load();
        return statistics;
    }

    public static void setStatistics(boolean on) {
        load();
        statistics = on;
        save();
    }

    public static boolean resourcePacks() {
        load();
        return resourcePacks;
    }

    public static void setResourcePacks(boolean on) {
        load();
        resourcePacks = on;
        save();
    }

    public static boolean servers() {
        load();
        return servers;
    }

    public static void setServers(boolean on) {
        load();
        servers = on;
        save();
    }

    public static boolean worlds() {
        load();
        return worlds;
    }

    public static void setWorlds(boolean on) {
        load();
        worlds = on;
        save();
    }

    public static boolean levels() {
        return worlds();
    }

    public static void setLevels(boolean on) {
        setWorlds(on);
    }

    public static boolean dialogs() {
        load();
        return dialogs;
    }

    public static void setDialogs(boolean on) {
        load();
        dialogs = on;
        save();
    }

    public static void setAll(boolean fabiclient) {
        load();
        advancements = fabiclient;
        controls = fabiclient;
        statistics = fabiclient;
        resourcePacks = fabiclient;
        title = fabiclient;
        pause = fabiclient;
        servers = fabiclient;
        worlds = fabiclient;
        dialogs = fabiclient;
        FabiConfig cfg = FabiClientMod.config();
        if (cfg != null) {
            cfg.customMainMenu(fabiclient);
            cfg.customPauseMenu(fabiclient);
            FabiClientMod.saveConfig();
        }
        save();
    }
}
