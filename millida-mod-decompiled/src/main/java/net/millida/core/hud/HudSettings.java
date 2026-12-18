/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.FormerModules;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudRegistry;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Themes;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudSettings {
    public static final int VERSION = 1;
    public static final String DEFAULT_PROFILE = "\u041e\u0441\u043d\u043e\u0432\u043d\u043e\u0439";
    public static final int MAX_PROFILES = 16;
    public static final int MAX_PROFILE_NAME = 24;
    private final HudRegistry registry;
    private boolean enabled = true;
    private String theme = Themes.known("modern") ? "modern" : Themes.fallbackId();
    static final String MODERN = "modern";
    private boolean themePicked;
    private String font;
    private boolean lowQuality;
    private boolean hideInDebug;
    private boolean grid;
    private boolean glue;
    private int magnet;
    private boolean jelly;
    private boolean colourIcons;
    private boolean roundCorners;
    private boolean inertia;
    private int inertiaStrength;
    private String language;
    private int menuScale;
    private int accent;
    private int corners;
    private boolean guided;
    private boolean marksOff;
    private boolean milliHidden;
    private boolean milliQuiet;
    private float milliAt;
    private int milliPeeks;
    public static final float MILLI_AT_DEFAULT = 0.2f;
    private String active;
    private final Map<String, Profile> profiles;
    private final Map<String, String> icons;
    public static final String[] PROFILE_ICONS = new String[]{"sec-world", "sec-fight", "mode-bedwars", "mode-skywars", "mode-anarchy", "pf-apple", "pf-diamond", "pf-heart", "pf-crown", "pf-fire", "pf-star", "pf-pearl", "pf-potion", "pf-bow", "pf-totem", "sec-game", "sec-player", "sec-speed"};
    private final Map<String, String> menu;
    public static final int MENU_ENTRIES = 32;
    public static final int MENU_VALUE = 200;
    public static final int MENU_SCALE_MIN = 80;
    public static final int MENU_SCALE_MAX = 120;
    public static final int MENU_SCALE_STEP = 5;
    public static final int MENU_SCALE_DEFAULT = 100;
    public static final int INERTIA_MIN = 10;
    public static final int INERTIA_MAX = 100;
    public static final int INERTIA_STEP = 10;
    public static final int INERTIA_DEFAULT = 50;

    public HudSettings(HudRegistry registry) {
        this.font = Type.Family.GEIST.id;
        this.hideInDebug = true;
        this.grid = true;
        this.glue = true;
        this.magnet = 6;
        this.jelly = true;
        this.inertiaStrength = 50;
        this.language = "";
        this.menuScale = 100;
        this.accent = 0;
        this.corners = 100;
        this.marksOff = true;
        this.milliAt = 0.2f;
        this.active = DEFAULT_PROFILE;
        this.profiles = new LinkedHashMap<String, Profile>();
        this.icons = new LinkedHashMap<String, String>();
        this.menu = new LinkedHashMap<String, String>();
        this.registry = registry;
        this.profiles.put(DEFAULT_PROFILE, new Profile(registry));
    }

    public HudRegistry registry() {
        return this.registry;
    }

    public boolean enabled() {
        return this.enabled;
    }

    public void enabled(boolean value) {
        this.enabled = value;
    }

    public String theme() {
        return this.theme;
    }

    public boolean lowQuality() {
        return this.lowQuality;
    }

    public void lowQuality(boolean value) {
        this.lowQuality = value;
        FxScene.lowQuality(value);
    }

    public String font() {
        return this.font;
    }

    public void font(String value) {
        this.font = Type.Family.of((String)value).id;
    }

    public void theme(String value) {
        this.theme = Themes.known(value) ? value : Themes.fallbackId();
    }

    public void pickTheme(String value) {
        this.theme(value);
        this.themePicked = true;
    }

    public boolean hideInDebug() {
        return this.hideInDebug;
    }

    public void hideInDebug(boolean value) {
        this.hideInDebug = value;
    }

    public boolean grid() {
        return this.grid;
    }

    public void grid(boolean value) {
        this.grid = value;
    }

    public boolean glue() {
        return this.glue;
    }

    public void glue(boolean value) {
        this.glue = value;
    }

    public int magnet() {
        return this.magnet;
    }

    public void magnet(int value) {
        this.magnet = Math.max(2, Math.min(16, value));
    }

    public boolean colourIcons() {
        return this.colourIcons;
    }

    public void colourIcons(boolean value) {
        this.colourIcons = value;
    }

    public boolean roundCorners() {
        return this.roundCorners;
    }

    public void roundCorners(boolean value) {
        this.roundCorners = value;
    }

    public boolean jelly() {
        return this.jelly;
    }

    public void jelly(boolean value) {
        this.jelly = value;
    }

    public boolean inertia() {
        return this.inertia;
    }

    public void inertia(boolean value) {
        this.inertia = value;
    }

    public int inertiaStrength() {
        return this.inertiaStrength;
    }

    public void inertiaStrength(int percent) {
        int stepped = Math.round((float)percent / 10.0f) * 10;
        this.inertiaStrength = Math.max(10, Math.min(100, stepped));
    }

    public String language() {
        return this.language;
    }

    public void language(String value) {
        this.language = value != null && ("ru_ru".equals(value) || "en_us".equals(value) || !Lang.table(value).isEmpty()) ? value : "";
        Lang.override(this.language);
    }

    public int menuScale() {
        return this.menuScale;
    }

    public void menuScale(int percent) {
        int stepped = Math.round((float)percent / 5.0f) * 5;
        this.menuScale = Math.max(80, Math.min(120, stepped));
    }

    public int accent() {
        return this.accent;
    }

    public void accent(int argb) {
        this.accent = Themes.accent(argb);
    }

    public int corners() {
        return this.corners;
    }

    public void corners(int percent) {
        this.corners = Themes.corners(percent);
    }

    public boolean guided() {
        return this.guided;
    }

    public void guided(boolean value) {
        this.guided = value;
    }

    public boolean milliHidden() {
        return this.milliHidden;
    }

    public void milliHidden(boolean value) {
        this.milliHidden = value;
    }

    public boolean milliQuiet() {
        return this.milliQuiet;
    }

    public void milliQuiet(boolean value) {
        this.milliQuiet = value;
    }

    public float milliAt() {
        return this.milliAt;
    }

    public void milliAt(float value) {
        this.milliAt = Float.isNaN(value) ? 0.2f : Math.max(0.0f, Math.min(1.0f, value));
    }

    public int milliPeeks() {
        return this.milliPeeks;
    }

    public void milliPeeks(int value) {
        this.milliPeeks = Math.max(0, Math.min(99, value));
    }

    public String activeProfile() {
        return this.active;
    }

    public List<String> profileNames() {
        return Collections.unmodifiableList(new ArrayList<String>(this.profiles.keySet()));
    }

    public Profile profile() {
        return this.profiles.get(this.active);
    }

    public ModuleState state(String moduleId) {
        return this.profile().state(moduleId);
    }

    public boolean selectProfile(String name) {
        if (!this.profiles.containsKey(name)) {
            return false;
        }
        this.active = name;
        return true;
    }

    public static String shown(String profile) {
        return DEFAULT_PROFILE.equals(profile) ? Lang.tr("profile.default") : profile;
    }

    public String profileIcon(String name) {
        String chosen = this.icons.get(name);
        if (chosen != null) {
            return chosen;
        }
        int at = new ArrayList<String>(this.profiles.keySet()).indexOf(name);
        return PROFILE_ICONS[Math.max(0, at) % PROFILE_ICONS.length];
    }

    public void profileIcon(String name, String icon) {
        if (this.profiles.containsKey(name) && icon != null && icon.matches("[a-z0-9-]{1,32}")) {
            this.icons.put(name, icon);
        }
    }

    public boolean renameProfile(String from, String to) {
        String clean = HudSettings.profileName(to);
        if (clean == null || from == null || !this.profiles.containsKey(from) || clean.equals(from) || this.profiles.containsKey(clean)) {
            return false;
        }
        LinkedHashMap<String, Profile> renamed = new LinkedHashMap<String, Profile>();
        for (Map.Entry<String, Profile> entry : this.profiles.entrySet()) {
            renamed.put(entry.getKey().equals(from) ? clean : entry.getKey(), entry.getValue());
        }
        this.profiles.clear();
        this.profiles.putAll(renamed);
        String icon = this.icons.remove(from);
        if (icon != null) {
            this.icons.put(clean, icon);
        }
        if (from.equals(this.active)) {
            this.active = clean;
        }
        return true;
    }

    public String addProfile() {
        if (this.profiles.size() >= 16) {
            return null;
        }
        int number = this.profiles.size() + 1;
        String name = Lang.tr("profile.numbered", number);
        while (this.profiles.containsKey(name)) {
            name = Lang.tr("profile.numbered", ++number);
        }
        this.profiles.put(name, this.profile().copy(this.registry));
        this.active = name;
        return name;
    }

    public int enabledCount(String name) {
        Profile profile;
        Profile profile2 = profile = name == null ? null : this.profiles.get(name);
        if (profile == null) {
            return 0;
        }
        int count = 0;
        for (ModuleState state : profile.states.values()) {
            if (!state.enabled()) continue;
            ++count;
        }
        return count;
    }

    public boolean removeProfile(String name) {
        if (this.profiles.size() <= 1 || name == null || !this.profiles.containsKey(name)) {
            return false;
        }
        this.profiles.remove(name);
        if (name.equals(this.active)) {
            this.active = this.profiles.keySet().iterator().next();
        }
        return true;
    }

    public boolean removeActiveProfile() {
        if (this.profiles.size() <= 1) {
            return false;
        }
        this.profiles.remove(this.active);
        this.active = this.profiles.keySet().iterator().next();
        return true;
    }

    public Map<String, String> menuMemory() {
        return Collections.unmodifiableMap(this.menu);
    }

    public void menuMemory(Map<String, String> values) {
        this.menu.clear();
        if (values == null) {
            return;
        }
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (this.menu.size() >= 32) break;
            String key = entry.getKey();
            String value = entry.getValue();
            if (key == null || value == null || key.length() > 64 || value.length() > 200) continue;
            this.menu.put(key, value);
        }
    }

    public String toJson() {
        StringBuilder out = new StringBuilder("{");
        out.append("\"version\":").append(1);
        out.append(",\"enabled\":").append(this.enabled);
        out.append(",\"theme\":\"").append(Json.escape(this.theme)).append('\"');
        out.append(",\"themePicked\":").append(this.themePicked);
        out.append(",\"font\":\"").append(Json.escape(this.font)).append('\"');
        out.append(",\"lowQuality\":").append(this.lowQuality);
        out.append(",\"hideInDebug\":").append(this.hideInDebug);
        out.append(",\"grid\":").append(this.grid);
        out.append(",\"glue\":").append(this.glue);
        out.append(",\"magnet\":").append(this.magnet);
        out.append(",\"jelly\":").append(this.jelly);
        out.append(",\"colourIcons\":").append(this.colourIcons);
        out.append(",\"inertia\":").append(this.inertia);
        out.append(",\"inertiaStrength\":").append(this.inertiaStrength);
        if (!this.language.isEmpty()) {
            out.append(",\"language\":\"").append(Json.escape(this.language)).append('\"');
        }
        out.append(",\"menuScale\":").append(this.menuScale);
        out.append(",\"accent\":").append(this.accent);
        out.append(",\"corners\":").append(this.corners);
        out.append(",\"roundCorners\":").append(this.roundCorners);
        out.append(",\"guided\":").append(this.guided);
        out.append(",\"marksOff\":").append(this.marksOff);
        out.append(",\"milli\":{\"hidden\":").append(this.milliHidden).append(",\"quiet\":").append(this.milliQuiet).append(",\"at\":").append(this.milliAt).append(",\"peeks\":").append(this.milliPeeks).append('}');
        out.append(",\"profile\":\"").append(Json.escape(this.active)).append('\"');
        if (!this.menu.isEmpty()) {
            out.append(",\"menu\":{");
            boolean firstEntry = true;
            for (Map.Entry<String, String> entry : this.menu.entrySet()) {
                if (!firstEntry) {
                    out.append(',');
                }
                firstEntry = false;
                out.append('\"').append(Json.escape(entry.getKey())).append("\":\"").append(Json.escape(entry.getValue())).append('\"');
            }
            out.append('}');
        }
        if (!this.icons.isEmpty()) {
            out.append(",\"profileIcons\":{");
            boolean firstIcon = true;
            for (Map.Entry<String, String> entry : this.icons.entrySet()) {
                if (!this.profiles.containsKey(entry.getKey())) continue;
                if (!firstIcon) {
                    out.append(',');
                }
                firstIcon = false;
                out.append('\"').append(Json.escape(entry.getKey())).append("\":\"").append(Json.escape((String)entry.getValue())).append('\"');
            }
            out.append('}');
        }
        out.append(",\"profiles\":{");
        boolean firstProfile = true;
        for (Map.Entry<String, Profile> entry : this.profiles.entrySet()) {
            if (!firstProfile) {
                out.append(',');
            }
            firstProfile = false;
            out.append('\"').append(Json.escape(entry.getKey())).append("\":");
            HudSettings.appendProfile(out, (Profile)entry.getValue());
        }
        return out.append("}}").toString();
    }

    public String profileJson(String name) {
        Profile profile;
        Profile profile2 = profile = name == null ? null : this.profiles.get(name);
        if (profile == null) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        HudSettings.appendProfile(out, profile);
        return out.toString();
    }

    public String importProfile(String name, JsonValue modules) {
        String clean = HudSettings.profileName(name);
        if (clean == null || modules == null || !modules.isObject()) {
            return null;
        }
        if (!this.profiles.containsKey(clean) && this.profiles.size() >= 16) {
            return null;
        }
        this.profiles.put(clean, HudSettings.readProfile(modules, this.registry));
        return clean;
    }

    private static void appendProfile(StringBuilder out, Profile profile) {
        out.append('{');
        boolean first = true;
        for (Map.Entry module : profile.states.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(Json.escape((String)module.getKey())).append("\":").append(((ModuleState)module.getValue()).toJson());
        }
        for (Map.Entry kept : profile.unknown.entrySet()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(Json.escape((String)kept.getKey())).append("\":").append((String)kept.getValue());
        }
        out.append('}');
    }

    public static HudSettings fromJson(JsonValue root, HudRegistry registry) {
        String string;
        JsonValue profiles;
        HudSettings settings = new HudSettings(registry);
        if (root == null || !root.isObject()) {
            return settings;
        }
        settings.enabled = root.get("enabled").asBoolean(true);
        settings.themePicked = root.get("themePicked").asBoolean(false);
        settings.theme(settings.themePicked ? root.get("theme").asString(null) : (Themes.known(MODERN) ? MODERN : root.get("theme").asString(null)));
        settings.font(root.get("font").asString(null));
        settings.lowQuality(root.get("lowQuality").asBoolean(false));
        settings.hideInDebug = root.get("hideInDebug").asBoolean(true);
        settings.grid = root.get("grid").asBoolean(true);
        settings.glue = root.get("glue").asBoolean(true);
        settings.magnet(root.get("magnet").asInt(6));
        settings.jelly = root.get("jelly").asBoolean(true);
        settings.colourIcons = root.get("colourIcons").asBoolean(false);
        settings.inertia = root.get("inertia").asBoolean(false);
        settings.inertiaStrength(root.get("inertiaStrength").asInt(50));
        settings.language(root.get("language").asString(""));
        settings.menuScale(root.get("menuScale").asInt(100));
        settings.accent(root.get("accent").asInt(0));
        settings.corners(root.get("corners").asInt(100));
        settings.roundCorners = root.get("roundCorners").asBoolean(false);
        settings.guided = root.get("guided").asBoolean(true);
        JsonValue milli = root.get("milli");
        settings.milliHidden(milli.get("hidden").asBoolean(false));
        settings.milliQuiet(milli.get("quiet").asBoolean(false));
        settings.milliAt(milli.get("at").asFloat(0.2f));
        settings.milliPeeks(milli.get("peeks").asInt(0));
        JsonValue menu = root.get("menu");
        if (menu.isObject()) {
            LinkedHashMap<String, String> remembered = new LinkedHashMap<String, String>();
            for (String string2 : menu.keys()) {
                String value = menu.get(string2).asString(null);
                if (value == null) continue;
                remembered.put(string2, value);
            }
            settings.menuMemory(remembered);
        }
        if ((profiles = root.get("profiles")).isObject() && profiles.size() > 0) {
            settings.profiles.clear();
            for (String string3 : profiles.keys()) {
                String clean = HudSettings.profileName(string3);
                if (clean == null || settings.profiles.containsKey(clean) || settings.profiles.size() >= 16) continue;
                settings.profiles.put(clean, HudSettings.readProfile(profiles.get(string3), registry));
            }
            if (settings.profiles.isEmpty()) {
                settings.profiles.put(DEFAULT_PROFILE, new Profile(registry));
            }
        } else if (root.get("modules").isObject()) {
            settings.profiles.put(DEFAULT_PROFILE, HudSettings.readProfile(root.get("modules"), registry));
        }
        if (!root.get("marksOff").asBoolean(false)) {
            for (Profile profile : settings.profiles.values()) {
                ModuleState marks = profile.state("waypoints");
                if (marks == null) continue;
                marks.enabled(false);
                marks.set("deaths", Boolean.FALSE);
                marks.set("entry", Boolean.FALSE);
            }
        }
        settings.marksOff = true;
        JsonValue pictures = root.get("profileIcons");
        if (pictures.isObject()) {
            for (String name : pictures.keys()) {
                settings.profileIcon(name, pictures.get(name).asString(null));
            }
        }
        settings.active = (string = HudSettings.profileName(root.get("profile").asString(null))) != null && settings.profiles.containsKey(string) ? string : settings.profiles.keySet().iterator().next();
        return settings;
    }

    public static String profileName(String raw) {
        if (raw == null) {
            return null;
        }
        String name = raw.trim();
        if (name.isEmpty()) {
            return null;
        }
        return name.length() > 24 ? name.substring(0, 24) : name;
    }

    private static Profile readProfile(JsonValue raw, HudRegistry registry) {
        Profile profile = new Profile(registry);
        if (!raw.isObject()) {
            return profile;
        }
        for (String id : raw.keys()) {
            ModuleState state = (ModuleState)profile.states.get(id);
            if (state != null) {
                state.read(raw.get(id));
                continue;
            }
            if (!raw.get(id).isObject()) continue;
            profile.unknown.put(id, raw.get(id).toJson());
        }
        FormerModules.carry(raw, profile);
        return profile;
    }

    public static final class Profile {
        private final Map<String, ModuleState> states = new LinkedHashMap<String, ModuleState>();
        private final Map<String, String> unknown = new LinkedHashMap<String, String>();

        Profile(HudRegistry registry) {
            for (HudModule module : registry.modules()) {
                this.states.put(module.id(), new ModuleState(module));
            }
        }

        public ModuleState state(String id) {
            return this.states.get(id);
        }

        Profile copy(HudRegistry registry) {
            Profile copy = new Profile(registry);
            for (Map.Entry<String, ModuleState> entry : this.states.entrySet()) {
                copy.states.put(entry.getKey(), entry.getValue().copy());
            }
            copy.unknown.putAll(this.unknown);
            return copy;
        }
    }
}

