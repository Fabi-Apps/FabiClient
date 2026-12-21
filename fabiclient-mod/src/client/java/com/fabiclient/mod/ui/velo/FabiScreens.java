/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.fabiclient.mod.core.FabiPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Which of vanilla's screens Velo replaces with its own (Settings > Velo screens). Each one can be switched back to the
 * vanilla screen on its own; stored in {@code config/velo-screens.json}, which the launcher writes too (first-setup
 * choice "Velo or vanilla screens") - so it is re-read when it changes.
 *
 * <p>Until 1.6.0 these switches lived in {@code config/screens.json}, which is also the Velo+ Customize look: its
 * {@code "title": {...}} object made the switches unreadable (so Title / Pause never stayed on Vanilla) and saving a
 * switch wiped the Customize look. The old values are taken over once.
 */
public final class FabiScreens {

        private static final java.util.prefs.Preferences PREFS =
                java.util.prefs.Preferences.userNodeForPackage(FabiScreens.class);

        private FabiScreens() {
        }

        /** The Velo-style title screen - off: Minecraft's own. */
        public static boolean title() {
                return com.fabiclient.mod.FabiClientMod.menuStyleEnabled() && PREFS.getBoolean("title", true);
        }

        public static void setTitle(boolean on) {
                PREFS.putBoolean("title", on);
        }

        /** The Velo-style pause menu - off: Minecraft's own. */
        public static boolean pause() {
                return com.fabiclient.mod.FabiClientMod.menuStyleEnabled() && PREFS.getBoolean("pause", true);
        }

        public static void setPause(boolean on) {
                PREFS.putBoolean("pause", on);
        }

        public static boolean advancements() {
                return PREFS.getBoolean("advancements", true);
        }

        public static void setAdvancements(boolean on) {
                PREFS.putBoolean("advancements", on);
        }

        public static boolean controls() {
                return PREFS.getBoolean("controls", true);
        }

        public static void setControls(boolean on) {
                PREFS.putBoolean("controls", on);
        }

        public static boolean statistics() {
                return PREFS.getBoolean("statistics", true);
        }

        public static void setStatistics(boolean on) {
                PREFS.putBoolean("statistics", on);
        }

        public static boolean resourcePacks() {
                return PREFS.getBoolean("resourcePacks", true);
        }

        public static void setResourcePacks(boolean on) {
                PREFS.putBoolean("resourcePacks", on);
        }

        public static boolean servers() {
                return PREFS.getBoolean("servers", true);
        }

        public static void setServers(boolean on) {
                PREFS.putBoolean("servers", on);
        }

        public static boolean worlds() {
                return PREFS.getBoolean("worlds", true);
        }

        public static void setWorlds(boolean on) {
                PREFS.putBoolean("worlds", on);
        }

        public static boolean levels() {
                return PREFS.getBoolean("worlds", true);
        }

        public static void setLevels(boolean on) {
                PREFS.putBoolean("worlds", on);
        }

        public static boolean dialogs() {
                return PREFS.getBoolean("dialogs", true);
        }

        public static void setDialogs(boolean on) {
                PREFS.putBoolean("dialogs", on);
        }

        public static void setAll(boolean velo) {
                PREFS.putBoolean("advancements", velo);
                PREFS.putBoolean("controls", velo);
                PREFS.putBoolean("statistics", velo);
                PREFS.putBoolean("resourcePacks", velo);
                PREFS.putBoolean("title", velo);
                PREFS.putBoolean("pause", velo);
                PREFS.putBoolean("servers", velo);
                PREFS.putBoolean("worlds", velo);
                PREFS.putBoolean("dialogs", velo);
        }
}
