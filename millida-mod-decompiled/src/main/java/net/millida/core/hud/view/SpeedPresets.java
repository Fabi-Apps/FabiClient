/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.prefs.Preferences;
import net.millida.core.hud.GameVideo;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.modules.impl.world.Weather;
import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.i18n.Lang;
import net.millida.core.rewind.ClipRecorder;

final class SpeedPresets {
    static final String POTATO = "potato";
    static final String MAX = "max";
    static final String BALANCE = "balance";
    static final String PRETTY = "pretty";
    static final String CUSTOM = "custom";
    static final String[] BUILT_IN = new String[]{"potato", "max", "balance", "pretty", "custom"};
    static final int MAX_OWN = 8;
    static final String CLEAR_SKY = "fx.clear_weather";
    static final String WEATHER_LOOK = "fx.weather_look";
    static final String FRAME_GENERATION = "fg.on";
    static final String FRAME_LOCK = "fg.lock";
    static final String[] HEAVY = new String[]{"motion_blur", "menu_blur", "atmosphere", "dynamic_light", "world_particles", "fireflies", "falling_leaves", "cave_dust", "water_splashes", "sky", "trails", "aura", "jump_circles", "body_glow", "item_physics", "skin_layers_3d", "wavey_cape", "cinematic_transitions", "elytra_effects", "explosions", "block_animations", "footprints", "clouds_fog", "sun_rays", "end_crystals", "effect_particles"};
    static final String[] TUNED = new String[]{"optimization", "unfocused_fps", "culling", "light_entities"};
    private static final Preferences PREFS = SpeedPresets.preferences();

    private SpeedPresets() {
    }

    private static Preferences preferences() {
        try {
            String node = System.getProperty("millida.shots") == null ? "net/millida/speed" : "net/millida/shots/speed";
            return Preferences.userRoot().node(node);
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    private static String get(String key) {
        return PREFS == null ? null : PREFS.get(key, null);
    }

    private static void put(String key, String value) {
        if (PREFS == null) {
            return;
        }
        try {
            if (value == null) {
                PREFS.remove(key);
            } else {
                PREFS.put(key, value);
            }
            PREFS.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    static String active() {
        String known = SpeedPresets.get("active");
        return known == null ? "" : known;
    }

    static Map<String, String> video(String preset) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        if (POTATO.equals(preset)) {
            out.put("graphics", "FAST");
            out.put("renderDistance", "8");
            out.put("simulationDistance", "5");
            out.put("clouds", "OFF");
            out.put("smoothLighting", "false");
            out.put("entityShadows", "false");
            out.put("biomeBlend", "0");
            out.put("mipmaps", "0");
            out.put("particles", "MINIMAL");
            out.put("vsync", "false");
            out.put("maxFps", "260");
            out.put("entityDistance", "0.5");
            out.put("chunkFade", "0");
            out.put("weatherRadius", "3");
            out.put("cutoutLeaves", "false");
            out.put("vignette", "false");
            out.put("improvedTransparency", "false");
            out.put("chunkUpdates", "NONE");
            out.put("menuBlur", "0");
            out.put("textureFiltering", "NONE");
            out.put("anisotropy", "1");
            out.put("inactivityFps", "AFK");
        } else if (MAX.equals(preset)) {
            out.put("graphics", "FAST");
            out.put("renderDistance", "10");
            out.put("simulationDistance", "6");
            out.put("clouds", "OFF");
            out.put("smoothLighting", "false");
            out.put("entityShadows", "false");
            out.put("biomeBlend", "1");
            out.put("mipmaps", "2");
            out.put("particles", "DECREASED");
            out.put("vsync", "false");
            out.put("maxFps", "260");
            out.put("entityDistance", "0.75");
            out.put("chunkFade", "0");
            out.put("cutoutLeaves", "false");
            out.put("vignette", "false");
            out.put("improvedTransparency", "false");
            out.put("chunkUpdates", "NONE");
            out.put("menuBlur", "0");
            out.put("textureFiltering", "NONE");
            out.put("inactivityFps", "AFK");
        } else if (BALANCE.equals(preset)) {
            out.put("graphics", "FANCY");
            out.put("renderDistance", "10");
            out.put("simulationDistance", "8");
            out.put("clouds", "FAST");
            out.put("smoothLighting", "true");
            out.put("entityShadows", "false");
            out.put("biomeBlend", "1");
            out.put("mipmaps", "4");
            out.put("particles", "DECREASED");
            out.put("vsync", "false");
            out.put("entityDistance", "1.0");
            out.put("chunkUpdates", "NONE");
        }
        return out;
    }

    static Map<String, String> millida(String preset) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        boolean potato = POTATO.equals(preset);
        boolean max = MAX.equals(preset);
        out.put("o.on", "true");
        out.put("o.particles", potato ? "0" : (max ? "10" : "50"));
        out.put("o.limit", "true");
        out.put("o.distance", potato ? "32" : (max ? "48" : "64"));
        out.put("o.players", "true");
        out.put("o.fog", "false");
        out.put("o.blocks", String.valueOf(potato || max));
        out.put("o.blockDistance", potato ? "24" : "48");
        out.put("o.still", String.valueOf(potato));
        out.put("o.single", String.valueOf(potato || max));
        out.put("low", String.valueOf(!BALANCE.equals(preset)));
        String idle = "m.unfocused_fps.";
        out.put(idle + "on", "true");
        out.put(idle + "menus", String.valueOf(potato || max));
        out.put(idle + "menuLimit", "60");
        String cull = "m.culling.";
        out.put(cull + "on", "true");
        out.put(cull + "entities", "true");
        out.put(cull + "blockEntities", "true");
        String light = "m.light_entities.";
        out.put(light + "on", String.valueOf(potato || max));
        out.put(light + "frames", "true");
        out.put(light + "framesDistance", potato ? "16" : "32");
        out.put(light + "items", "true");
        out.put(light + "itemsDistance", potato ? "16" : "32");
        out.put(light + "armorStands", String.valueOf(potato));
        out.put(light + "orbs", String.valueOf(potato));
        out.put(light + "falling", String.valueOf(potato));
        out.put(light + "arrows", "true");
        out.put(light + "bodyArrows", String.valueOf(potato || max));
        out.put(light + "mobNames", String.valueOf(potato || max));
        out.put(light + "mobNamesDistance", potato ? "24" : "32");
        String speed = "m.optimization.";
        out.put(speed + "hideFoliage", String.valueOf(potato));
        out.put(speed + "smoothChunks", "true");
        out.put(speed + "hideSkulls", String.valueOf(potato));
        out.put(speed + "hidePortals", String.valueOf(potato || max));
        out.put(speed + "noBreakParticles", String.valueOf(potato || max));
        out.put(speed + "simpleParticles", String.valueOf(potato || max));
        out.put(speed + "simplifyFarMobs", String.valueOf(potato || max));
        out.put(speed + "farMobDistance", potato ? "24" : "32");
        out.put(speed + "simplifyFarPlayers", String.valueOf(potato));
        out.put(speed + "farPlayerDistance", "48");
        out.put(speed + "restingItems", "true");
        out.put(speed + "thinFarParticles", String.valueOf(potato || max));
        out.put(speed + "cullHolograms", "true");
        out.put(speed + "hideSpawnerMobs", String.valueOf(potato || max));
        out.put(speed + "spawnerDistance", "16");
        if (potato) {
            out.put(FRAME_GENERATION, "true");
            out.put(FRAME_LOCK, "false");
            out.put("rw.light", "true");
            out.put(CLEAR_SKY, "true");
            out.put(WEATHER_LOOK, Weather.Look.NORMAL.stored());
            for (String id : HEAVY) {
                out.put("fx." + id, "false");
            }
        }
        return out;
    }

    static void apply(Hud hud, String preset) {
        if (CUSTOM.equals(preset)) {
            SpeedPresets.applyCustom(hud);
            return;
        }
        if (PRETTY.equals(preset)) {
            String backup = SpeedPresets.get("backup");
            if (backup != null) {
                SpeedPresets.restore(hud, GameVideo.parse(backup));
                SpeedPresets.put("backup", null);
            } else {
                SpeedPresets.optimizationOff(hud);
                SpeedPresets.low(hud, false);
            }
        } else {
            Map<String, String> before = SpeedPresets.keepOwn(hud);
            LinkedHashMap<String, String> all = new LinkedHashMap<String, String>();
            for (Map.Entry<String, String> entry : SpeedPresets.video(preset).entrySet()) {
                all.put("v." + entry.getKey(), entry.getValue());
            }
            for (Map.Entry<String, String> entry : before.entrySet()) {
                String key = entry.getKey();
                if (!key.startsWith("up.") && !key.startsWith("rw.") && (POTATO.equals(preset) || !key.startsWith("fx.") && !key.startsWith("fg."))) continue;
                all.put(key, entry.getValue());
            }
            all.putAll(SpeedPresets.millida(preset));
            SpeedPresets.restore(hud, all);
        }
        hud.save();
        PlayTweaks.speedChanged();
        SpeedPresets.put("active", preset);
    }

    private static Map<String, String> keepOwn(Hud hud) {
        String kept = SpeedPresets.get("backup");
        if (kept != null) {
            return GameVideo.parse(kept);
        }
        Map<String, String> now = SpeedPresets.snapshot(hud);
        if (GameVideo.available()) {
            SpeedPresets.put("backup", GameVideo.write(now));
        }
        return now;
    }

    static Map<String, String> snapshot(Hud hud) {
        ModuleState upscale;
        HudSettings settings;
        LinkedHashMap<String, String> data = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> entry : GameVideo.read().entrySet()) {
            data.put("v." + entry.getKey(), entry.getValue());
        }
        ModuleState speed = hud.state("optimization");
        if (speed != null) {
            data.put("o.on", String.valueOf(speed.enabled()));
            data.put("o.particles", String.valueOf(speed.integer("particles")));
            data.put("o.limit", String.valueOf(speed.bool("limitEntities")));
            data.put("o.distance", String.valueOf(speed.integer("entityDistance")));
            data.put("o.players", String.valueOf(speed.bool("keepPlayers")));
            data.put("o.fog", String.valueOf(speed.bool("noFog")));
            data.put("o.blocks", String.valueOf(speed.bool("limitBlockEntities")));
            data.put("o.blockDistance", String.valueOf(speed.integer("blockEntityDistance")));
            data.put("o.still", String.valueOf(speed.bool("staticTextures")));
            data.put("o.single", String.valueOf(speed.bool("singleItems")));
        }
        data.put("low", String.valueOf((settings = hud.settings()) != null && settings.lowQuality()));
        for (String id : HEAVY) {
            ModuleState state = hud.state(id);
            if (state == null) continue;
            data.put("fx." + id, String.valueOf(state.enabled()));
        }
        ModuleState weather = hud.state("weather");
        if (weather != null) {
            data.put(CLEAR_SKY, String.valueOf(Weather.clearSky(weather)));
            data.put(WEATHER_LOOK, weather.text("look"));
        }
        for (String id : TUNED) {
            HudModule module = hud.registry().get(id);
            ModuleState state = hud.state(id);
            if (module == null || state == null) continue;
            data.put("m." + id + ".on", String.valueOf(state.enabled()));
            for (HudOption option : module.allOptions()) {
                Object value = state.get(option.id);
                if (value == null) continue;
                data.put("m." + id + "." + option.id, String.valueOf(value));
            }
        }
        data.put("rw.light", String.valueOf(ClipRecorder.get().light()));
        ModuleState frames = hud.state("frame_generation");
        if (frames != null) {
            data.put(FRAME_GENERATION, String.valueOf(frames.enabled()));
            Object lock = frames.get("lockToMonitor");
            data.put(FRAME_LOCK, String.valueOf(lock instanceof Boolean && (Boolean)lock != false));
        }
        if ((upscale = hud.state("upscaling")) != null) {
            data.put("up.on", String.valueOf(upscale.enabled()));
            data.put("up.auto", String.valueOf(upscale.bool("auto")));
            data.put("up.preset", upscale.text("preset"));
            data.put("up.method", upscale.text("method"));
        }
        return data;
    }

    static void restore(Hud hud, Map<String, String> data) {
        boolean clear;
        LinkedHashMap<String, String> video = new LinkedHashMap<String, String>();
        for (Map.Entry<String, String> entry : data.entrySet()) {
            String string = entry.getKey();
            if (string.startsWith("v.")) {
                video.put(string.substring(2), (String)entry.getValue());
                continue;
            }
            if (string.indexOf(46) >= 0 || "low".equals(string)) continue;
            video.put(string, (String)entry.getValue());
        }
        GameVideo.apply(video);
        ModuleState speed = hud.state("optimization");
        if (speed != null) {
            SpeedPresets.flag(data, "o.on", speed, null);
            SpeedPresets.whole(data, "o.particles", speed, "particles");
            SpeedPresets.flag(data, "o.limit", speed, "limitEntities");
            SpeedPresets.whole(data, "o.distance", speed, "entityDistance");
            SpeedPresets.flag(data, "o.players", speed, "keepPlayers");
            SpeedPresets.flag(data, "o.fog", speed, "noFog");
            SpeedPresets.flag(data, "o.blocks", speed, "limitBlockEntities");
            SpeedPresets.whole(data, "o.blockDistance", speed, "blockEntityDistance");
            SpeedPresets.flag(data, "o.still", speed, "staticTextures");
            SpeedPresets.flag(data, "o.single", speed, "singleItems");
        }
        if (data.containsKey("low")) {
            SpeedPresets.low(hud, Boolean.parseBoolean(data.get("low")));
        }
        for (Map.Entry entry : data.entrySet()) {
            if (!((String)entry.getKey()).startsWith("fx.")) continue;
            String id = ((String)entry.getKey()).substring(3);
            HudModule module = hud.registry().get(id);
            ModuleState state = hud.state(id);
            boolean on = Boolean.parseBoolean((String)entry.getValue());
            if (module == null || state == null || on && !hud.available(module)) continue;
            state.enabled(on);
        }
        HudModule weatherModule = hud.registry().get("weather");
        ModuleState moduleState = hud.state("weather");
        if (data.containsKey(CLEAR_SKY) && weatherModule != null && moduleState != null && (!(clear = Boolean.parseBoolean(data.get(CLEAR_SKY))) || hud.available(weatherModule))) {
            Weather.clearSky(moduleState, clear);
        }
        if (moduleState != null) {
            Weather.look(moduleState, data.get(WEATHER_LOOK));
        }
        for (Map.Entry<String, String> entry : data.entrySet()) {
            int dot;
            String key = entry.getKey();
            if (!key.startsWith("m.") || (dot = key.indexOf(46, 2)) < 0) continue;
            String id = key.substring(2, dot);
            String option = key.substring(dot + 1);
            HudModule module = hud.registry().get(id);
            ModuleState state = hud.state(id);
            if (module == null || state == null) continue;
            if ("on".equals(option)) {
                boolean on = Boolean.parseBoolean(entry.getValue());
                state.enabled(on && hud.available(module));
                continue;
            }
            state.set(option, SpeedPresets.typed(entry.getValue(), state.get(option)));
        }
        if (data.containsKey("rw.light")) {
            ClipRecorder.get().light(Boolean.parseBoolean(data.get("rw.light")));
        }
        HudModule framesModule = hud.registry().get("frame_generation");
        ModuleState frames = hud.state("frame_generation");
        if (framesModule != null && frames != null && data.containsKey(FRAME_GENERATION)) {
            boolean on = Boolean.parseBoolean(data.get(FRAME_GENERATION));
            frames.enabled(on && hud.available(framesModule));
        }
        if (frames != null) {
            SpeedPresets.flag(data, FRAME_LOCK, frames, "lockToMonitor");
        }
        HudModule upModule = hud.registry().get("upscaling");
        ModuleState upscale = hud.state("upscaling");
        if (upModule != null && upscale != null && data.containsKey("up.on")) {
            boolean on = Boolean.parseBoolean(data.get("up.on"));
            upscale.enabled(on && hud.available(upModule));
            SpeedPresets.flag(data, "up.auto", upscale, "auto");
            SpeedPresets.text(data, "up.preset", upscale, "preset");
            SpeedPresets.text(data, "up.method", upscale, "method");
        }
    }

    private static Object typed(String value, Object now) {
        if (now instanceof Boolean) {
            return Boolean.valueOf(value);
        }
        if (now instanceof Integer) {
            try {
                return Integer.valueOf(value.trim());
            }
            catch (NumberFormatException wrong) {
                return now;
            }
        }
        return value;
    }

    private static void flag(Map<String, String> data, String key, ModuleState state, String option) {
        String value = data.get(key);
        if (value == null) {
            return;
        }
        if (option == null) {
            state.enabled(Boolean.parseBoolean(value));
        } else {
            state.set(option, Boolean.valueOf(value));
        }
    }

    private static void whole(Map<String, String> data, String key, ModuleState state, String option) {
        String value = data.get(key);
        if (value != null) {
            try {
                state.set(option, Integer.valueOf(value.trim()));
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
    }

    private static void text(Map<String, String> data, String key, ModuleState state, String option) {
        String value = data.get(key);
        if (value != null && !value.isEmpty()) {
            state.set(option, value);
        }
    }

    private static void optimizationOff(Hud hud) {
        ModuleState speed = hud.state("optimization");
        if (speed != null) {
            speed.enabled(false);
        }
    }

    private static void low(Hud hud, boolean value) {
        HudSettings settings = hud.settings();
        if (settings != null) {
            settings.lowQuality(value);
        }
    }

    static void markCustom(Hud hud) {
        SpeedPresets.keepOwn(hud);
        SpeedPresets.put(CUSTOM, GameVideo.write(SpeedPresets.snapshot(hud)));
        SpeedPresets.put("active", CUSTOM);
        hud.save();
        PlayTweaks.speedChanged();
    }

    static void applyCustom(Hud hud) {
        String kept = SpeedPresets.get(CUSTOM);
        if (kept != null) {
            SpeedPresets.keepOwn(hud);
            SpeedPresets.restore(hud, GameVideo.parse(kept));
            hud.save();
            PlayTweaks.speedChanged();
        }
        SpeedPresets.put("active", CUSTOM);
    }

    static boolean hasCustom() {
        return SpeedPresets.get(CUSTOM) != null;
    }

    static List<Own> own() {
        ArrayList<Own> out = new ArrayList<Own>();
        for (int i = 1; i <= 8; ++i) {
            String name = SpeedPresets.get("own." + i + ".name");
            String data = SpeedPresets.get("own." + i + ".data");
            if (name == null || data == null) continue;
            out.add(new Own(i, name, GameVideo.parse(data)));
        }
        return out;
    }

    static Own saveCurrent(Hud hud) {
        int free = -1;
        int count = 0;
        for (int i = 1; i <= 8; ++i) {
            if (SpeedPresets.get("own." + i + ".name") == null) {
                if (free >= 0) continue;
                free = i;
                continue;
            }
            ++count;
        }
        if (free < 0) {
            return null;
        }
        Map<String, String> data = SpeedPresets.snapshot(hud);
        String name = Lang.tr("menu.speed.own_name", count + 1);
        SpeedPresets.put("own." + free + ".name", name);
        SpeedPresets.put("own." + free + ".data", GameVideo.write(data));
        SpeedPresets.put("active", "own:" + free);
        return new Own(free, name, data);
    }

    static void apply(Hud hud, Own own) {
        SpeedPresets.keepOwn(hud);
        SpeedPresets.restore(hud, own.data);
        hud.save();
        PlayTweaks.speedChanged();
        SpeedPresets.put("active", own.key());
    }

    static void remove(Own own) {
        SpeedPresets.put("own." + own.number + ".name", null);
        SpeedPresets.put("own." + own.number + ".data", null);
        if (own.key().equals(SpeedPresets.active())) {
            SpeedPresets.put("active", null);
        }
    }

    static final class Own {
        final int number;
        final String name;
        final Map<String, String> data;

        Own(int number, String name, Map<String, String> data) {
            this.number = number;
            this.name = name;
            this.data = data;
        }

        String key() {
            return "own:" + this.number;
        }
    }
}

