/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.Random;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.modules.impl.world.Weather;
import net.millida.core.hud.visual.fx.FxScene;

public final class WorldLook {
    static final long TICKS_PER_HOUR = 1000L;
    static final int FIRST_HOUR_OF_DAY = 6;
    static final int MIN_STRIKE_TICKS = 200;
    static final int MAX_STRIKE_TICKS = 600;
    static final float STORM_LEVEL = 0.5f;
    private static final Random STRIKES = new Random();
    private static int untilStrike = -1;
    private static double strikeSide;
    private static volatile float storm;

    private WorldLook() {
    }

    public static long dayTime() {
        ModuleState state = WorldLook.part("time_changer");
        if (state == null || !Weather.is(state, Weather.Time.OWN)) {
            return -1L;
        }
        int hour = state.integer("hour");
        return (long)((hour - 6 + 24) % 24) * 1000L;
    }

    public static float rain() {
        Weather.Sky sky = WorldLook.sky();
        if (sky == null) {
            return -1.0f;
        }
        return sky.falls() ? 1.0f : 0.0f;
    }

    public static float thunder() {
        return WorldLook.sky() == Weather.Sky.THUNDER ? 1.0f : 0.0f;
    }

    public static synchronized boolean strikeDue() {
        boolean millida = WorldLook.millidaLook();
        if (!(!(WorldLook.thunder() <= 0.0f) || millida && storm >= 0.5f)) {
            untilStrike = -1;
            return false;
        }
        if (untilStrike < 0) {
            untilStrike = WorldLook.nextStrike();
            return false;
        }
        if (--untilStrike > 0) {
            return false;
        }
        untilStrike = WorldLook.nextStrike();
        strikeSide = STRIKES.nextDouble() * Math.PI * 2.0;
        if (millida) {
            FxScene.client().strike(strikeSide);
        }
        return true;
    }

    public static synchronized double strikeSide() {
        return strikeSide;
    }

    public static void storm(float thunderLevel) {
        storm = thunderLevel;
    }

    public static boolean millidaLook() {
        ModuleState state = WorldLook.part("clear_weather");
        Hud hud = HudHooks.hud();
        return state != null && hud != null && hud.provided("visual.weather_look") && (Weather.is(state, Weather.Look.MILLIDA) || WorldLook.season() != 0);
    }

    public static int season() {
        Weather.Sky sky = WorldLook.sky();
        if (sky == Weather.Sky.BLIZZARD) {
            return 1;
        }
        if (sky == Weather.Sky.HALLOWEEN) {
            return 2;
        }
        return sky == Weather.Sky.AUTUMN ? 3 : 0;
    }

    public static int falls(int biome) {
        Weather.Sky sky = WorldLook.sky();
        if (sky == null || sky == Weather.Sky.CLEAR) {
            return biome;
        }
        if (!sky.falls()) {
            return 0;
        }
        return sky.snows() ? 2 : 1;
    }

    private static int nextStrike() {
        return 200 + STRIKES.nextInt(401);
    }

    public static Weather.Sky sky() {
        ModuleState state = WorldLook.part("clear_weather");
        if (state == null) {
            return null;
        }
        for (Weather.Sky each : Weather.Sky.values()) {
            if (each == Weather.Sky.SERVER || !Weather.is(state, each)) continue;
            return each;
        }
        return null;
    }

    private static ModuleState part(String part) {
        return HudHooks.partActive("weather", part) ? HudHooks.state("weather") : null;
    }
}

