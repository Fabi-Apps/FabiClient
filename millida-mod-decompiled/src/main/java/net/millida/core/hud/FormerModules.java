/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.modules.impl.world.Weather;
import net.millida.core.json.JsonValue;

final class FormerModules {
    private FormerModules() {
    }

    static void carry(JsonValue raw, HudSettings.Profile profile) {
        FormerModules.weather(raw, profile.state("weather"));
        FormerModules.loading(raw, profile.state("loading_screen"));
        FormerModules.liveMenu(raw, profile.state("menu_scene"));
    }

    private static void loading(JsonValue raw, ModuleState loading) {
        JsonValue saved = raw.get("loading_screen");
        if (loading == null || !saved.isObject() || saved.get("options").has("branded")) {
            return;
        }
        loading.enabled(true);
        loading.set("style", "logo");
    }

    private static void liveMenu(JsonValue raw, ModuleState scene) {
        JsonValue saved = raw.get("menu_scene");
        if (scene == null || !saved.isObject() || saved.get("options").has("defaulted")) {
            return;
        }
        scene.enabled(true);
    }

    private static void weather(JsonValue raw, ModuleState weather) {
        JsonValue keyed;
        JsonValue time = raw.get("time_changer");
        JsonValue sky = raw.get("clear_weather");
        if (weather == null || raw.has("weather") || !time.isObject() && !sky.isObject()) {
            return;
        }
        boolean ownTime = time.get("enabled").asBoolean(false);
        boolean clearSky = sky.get("enabled").asBoolean(false);
        weather.set("hour", time.get("options").get("hour").asInt(12));
        weather.set("time", (ownTime ? Weather.Time.OWN : Weather.Time.SERVER).stored());
        if (ownTime || clearSky) {
            weather.set("weather", (clearSky ? Weather.Sky.CLEAR : Weather.Sky.SERVER).stored());
        }
        weather.enabled(ownTime || clearSky);
        JsonValue jsonValue = FormerModules.keyed(time, ownTime) ? time : (FormerModules.keyed(sky, clearSky) ? sky : (keyed = FormerModules.keyed(time, true) ? time : sky));
        if (FormerModules.keyed(keyed, true)) {
            weather.toggleKey(keyed.get("key").asString(""));
            weather.holdKey("hold".equals(keyed.get("keyMode").asString("")));
        }
    }

    private static boolean keyed(JsonValue module, boolean wanted) {
        return wanted && !module.get("key").asString("").isEmpty();
    }
}

