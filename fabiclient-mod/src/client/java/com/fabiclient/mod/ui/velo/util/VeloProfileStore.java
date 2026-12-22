/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.FabiModule;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.LinkedHashMap;
import java.util.Map;

/** Saves and applies real module state snapshots for FabiClient profiles. */
public final class VeloProfileStore {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Type MODULES_MAP_TYPE = new TypeToken<Map<String, FabiConfig.ModuleConfig>>() {}.getType();

    private VeloProfileStore() {
    }

    public static void saveActive() {
        FabiClientMod.saveConfig();
        saveSnapshotAs(VeloProfileManager.activeName());
    }

    public static void saveSnapshotAs(String name) {
        String json = GSON.toJson(FabiClientMod.config().modules());
        VeloProfileManager.saveSnapshot(name, json);
    }

    public static void applyToLive(String profileJson) {
        if (profileJson == null || profileJson.isBlank()) {
            return;
        }
        try {
            Map<String, FabiConfig.ModuleConfig> loaded = GSON.fromJson(profileJson, MODULES_MAP_TYPE);
            if (loaded == null) {
                return;
            }
            Map<String, FabiConfig.ModuleConfig> target = FabiClientMod.config().modules();
            target.clear();
            target.putAll(loaded);
            for (FabiModule mod : FabiClientMod.modules().all()) {
                mod.bind(FabiClientMod.config());
                mod.onToggle(mod.isEnabled());
            }
            FabiClientMod.saveConfig();
        } catch (Exception e) {
            FabiClientMod.LOGGER.warn("No se pudo aplicar el perfil seleccionado", e);
        }
    }
}
