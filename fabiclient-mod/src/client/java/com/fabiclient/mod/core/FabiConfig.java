package com.fabiclient.mod.core;

import com.fabiclient.mod.FabiClientMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class FabiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    public static final String DEFAULT_API_ROOT = "https://api.fabiapps.us.ci/v2";
    public static final int DEFAULT_ACCENT = 0xFF5EC46D;
    public static final int EMOTE_WHEEL_SIZE = 8;

    private String apiRoot = DEFAULT_API_ROOT;
    private String themeId = "modern"; // "modern" | "pixel"
    private int accentColor = DEFAULT_ACCENT;
    private int cornerScale = 100; // 0 .. 200
    private String language = "auto";
    private boolean soundsEnabled = true;
    private boolean lowPcMode = false;
    private boolean hideInF3 = true;
    private boolean customMainMenu = true;
    private boolean customPauseMenu = true;
    private boolean customLoadingScreen = true;
    private boolean menuBlur = true;
    private boolean menuAnimations = true;
    private String menuSnow = "DECEMBER"; // DECEMBER | ALWAYS | NEVER
    private boolean menuCardShown = true;
    private String menuTheme = "fabiclient_dark"; // fabiclient_dark | midnight | nord | monochrome | emerald | sunset | fabiclient
    private String menuStyle = "glass"; // glass | solid

    private boolean skinsEnabled = true;
    private boolean capesEnabled = true;
    private boolean cosmeticsEnabled = true;
    private boolean ownCosmeticsVisible = true;
    private boolean hideCosmeticsInCombat = false;

    private int menuKey = 344; // Right Shift
    private int quickPanelKey = 82; // R
    private int zoomKey = 67; // C
    private int freelookKey = 342; // Left Alt
    private int waypointKey = 66; // B
    private int emoteWheelKey = 71; // G

    private String activeProfile = "Principal";
    private List<String> quickPanelFavourites = new ArrayList<>(List.of(
        "fps", "cps", "keystrokes", "zoom", "fullbright", "waypoints"
    ));
    private List<String> emoteWheel = new ArrayList<>();
    private Map<String, ModuleConfig> modules = new LinkedHashMap<>();

    public static final class ModuleConfig {
        public boolean enabled = false;
        public float x = 0.02f; // Normalizado 0..1 en pantalla
        public float y = 0.02f;
        public float scale = 1.0f;
        public int keybind = -1;
        public Map<String, Object> options = new LinkedHashMap<>();

        public boolean boolOpt(String key, boolean def) {
            Object val = options.get(key);
            if (val instanceof Boolean b) return b;
            if (val instanceof Number n) return n.intValue() != 0;
            if (val instanceof String s) return Boolean.parseBoolean(s);
            return def;
        }

        public double numOpt(String key, double def) {
            Object val = options.get(key);
            if (val instanceof Number n) return n.doubleValue();
            if (val instanceof String s) {
                try {
                    return Double.parseDouble(s);
                } catch (NumberFormatException ignored) {
                    return def;
                }
            }
            return def;
        }

        public int intOpt(String key, int def) {
            Object val = options.get(key);
            if (val instanceof Number n) return n.intValue();
            if (val instanceof String s) {
                try {
                    if (s.startsWith("#")) return (int) Long.parseLong(s.substring(1), 16);
                    return Integer.parseInt(s);
                } catch (NumberFormatException ignored) {
                    return def;
                }
            }
            return def;
        }

        public String strOpt(String key, String def) {
            Object val = options.get(key);
            return val == null ? def : String.valueOf(val);
        }

        public void setOpt(String key, Object val) {
            if (val == null) options.remove(key);
            else options.put(key, val);
        }
    }

    public static FabiConfig load(Path gameDir) {
        Path file = configFile(gameDir);
        FabiConfig cfg = null;
        if (Files.isRegularFile(file)) {
            try {
                String raw = Files.readString(file, StandardCharsets.UTF_8);
                cfg = GSON.fromJson(raw, FabiConfig.class);
            } catch (Exception e) {
                FabiClientMod.LOGGER.warn("No se pudo leer settings.json, creando configuración limpia.", e);
            }
        }
        if (cfg == null) {
            cfg = new FabiConfig();
        }
        if (cfg.apiRoot == null || cfg.apiRoot.isBlank() || cfg.apiRoot.toLowerCase().contains("millida")) {
            cfg.apiRoot = DEFAULT_API_ROOT;
        }
        if (cfg.modules == null) cfg.modules = new LinkedHashMap<>();
        if (cfg.quickPanelFavourites == null) cfg.quickPanelFavourites = new ArrayList<>();
        if (cfg.emoteWheel == null) cfg.emoteWheel = new ArrayList<>();
        while (cfg.emoteWheel.size() < EMOTE_WHEEL_SIZE) cfg.emoteWheel.add("");
        if (cfg.emoteWheel.size() > EMOTE_WHEEL_SIZE) {
            cfg.emoteWheel = new ArrayList<>(cfg.emoteWheel.subList(0, EMOTE_WHEEL_SIZE));
        }
        cfg.cornerScale = Math.max(0, Math.min(200, cfg.cornerScale));
        return cfg;
    }

    public synchronized void save(Path gameDir) {
        Path file = configFile(gameDir);
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling("settings.json.tmp");
            Files.writeString(tmp, GSON.toJson(this), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ignored) {
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            FabiClientMod.LOGGER.warn("No se pudo guardar settings.json", e);
        }
    }

    public static Path configFile(Path gameDir) {
        return gameDir.resolve("config").resolve("fabiclient").resolve("settings.json");
    }

    public ModuleConfig moduleState(String id, boolean defaultEnabled, float defX, float defY) {
        return modules.computeIfAbsent(id, ignored -> {
            ModuleConfig mc = new ModuleConfig();
            mc.enabled = defaultEnabled;
            mc.x = defX;
            mc.y = defY;
            return mc;
        });
    }

    public String apiRoot() { return apiRoot; }
    public void apiRoot(String apiRoot) {
        if (apiRoot != null && !apiRoot.isBlank() && !apiRoot.toLowerCase().contains("millida")) {
            this.apiRoot = apiRoot.trim().replaceAll("/+$", "");
        }
    }
    public String themeId() { return themeId; }
    public void themeId(String themeId) { this.themeId = "pixel".equals(themeId) ? "pixel" : "modern"; }
    public int accentColor() { return accentColor | 0xFF000000; }
    public void accentColor(int accentColor) { this.accentColor = accentColor | 0xFF000000; }
    public int cornerScale() { return cornerScale; }
    public void cornerScale(int cornerScale) { this.cornerScale = Math.max(0, Math.min(200, cornerScale)); }
    public String language() { return language; }
    public void language(String language) { this.language = language == null || language.isBlank() ? "auto" : language; }
    public boolean soundsEnabled() { return soundsEnabled; }
    public void soundsEnabled(boolean soundsEnabled) { this.soundsEnabled = soundsEnabled; }
    public boolean lowPcMode() { return lowPcMode; }
    public void lowPcMode(boolean lowPcMode) { this.lowPcMode = lowPcMode; }
    public boolean hideInF3() { return hideInF3; }
    public void hideInF3(boolean hideInF3) { this.hideInF3 = hideInF3; }
    public boolean customMainMenu() { return customMainMenu; }
    public void customMainMenu(boolean customMainMenu) { this.customMainMenu = customMainMenu; }
    public boolean customPauseMenu() { return customPauseMenu; }
    public void customPauseMenu(boolean customPauseMenu) { this.customPauseMenu = customPauseMenu; }
    public boolean customLoadingScreen() { return customLoadingScreen; }
    public void customLoadingScreen(boolean customLoadingScreen) { this.customLoadingScreen = customLoadingScreen; }
    public boolean menuBlur() { return menuBlur; }
    public void menuBlur(boolean menuBlur) { this.menuBlur = menuBlur; }
    public boolean menuAnimations() { return menuAnimations; }
    public void menuAnimations(boolean menuAnimations) { this.menuAnimations = menuAnimations; }
    public String menuSnow() { return menuSnow; }
    public void menuSnow(String menuSnow) { this.menuSnow = menuSnow; }
    public boolean menuCardShown() { return menuCardShown; }
    public void menuCardShown(boolean menuCardShown) { this.menuCardShown = menuCardShown; }
    public String menuTheme() { return menuTheme; }
    public void menuTheme(String menuTheme) { this.menuTheme = (menuTheme == null || menuTheme.isBlank()) ? "fabiclient_dark" : menuTheme; }
    public String menuStyle() { return menuStyle; }
    public void menuStyle(String menuStyle) { this.menuStyle = "solid".equalsIgnoreCase(menuStyle) ? "solid" : "glass"; }

    public boolean skinsEnabled() { return skinsEnabled; }
    public void skinsEnabled(boolean v) { this.skinsEnabled = v; }
    public boolean capesEnabled() { return capesEnabled; }
    public void capesEnabled(boolean v) { this.capesEnabled = v; }
    public boolean cosmeticsEnabled() { return cosmeticsEnabled; }
    public void cosmeticsEnabled(boolean v) { this.cosmeticsEnabled = v; }
    public boolean ownCosmeticsVisible() { return ownCosmeticsVisible; }
    public void ownCosmeticsVisible(boolean v) { this.ownCosmeticsVisible = v; }
    public boolean hideCosmeticsInCombat() { return hideCosmeticsInCombat; }
    public void hideCosmeticsInCombat(boolean v) { this.hideCosmeticsInCombat = v; }

    public int menuKey() { return menuKey; }
    public void menuKey(int k) { this.menuKey = k; }
    public int quickPanelKey() { return quickPanelKey; }
    public void quickPanelKey(int k) { this.quickPanelKey = k; }
    public int zoomKey() { return zoomKey; }
    public void zoomKey(int k) { this.zoomKey = k; }
    public int freelookKey() { return freelookKey; }
    public void freelookKey(int k) { this.freelookKey = k; }
    public int waypointKey() { return waypointKey; }
    public void waypointKey(int k) { this.waypointKey = k; }
    public int emoteWheelKey() { return emoteWheelKey; }
    public void emoteWheelKey(int k) { this.emoteWheelKey = k; }

    public String activeProfile() { return activeProfile; }
    public void activeProfile(String p) { if (p != null && !p.isBlank()) this.activeProfile = p; }
    public List<String> quickPanelFavourites() { return quickPanelFavourites; }
    public List<String> emoteWheel() { return emoteWheel; }
    public Map<String, ModuleConfig> modules() { return modules; }
}
