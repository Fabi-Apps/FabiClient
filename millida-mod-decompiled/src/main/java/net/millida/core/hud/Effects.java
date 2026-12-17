/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class Effects {
    public static final int UNKNOWN_COLOR = -7697767;
    private static final Map<String, Integer> COLORS;
    private static final Map<String, String> LEGACY;
    private static final Set<String> HARMFUL;

    private Effects() {
    }

    private static void color(String id, int rgb) {
        COLORS.put(id, 0xFF000000 | rgb);
    }

    static String canonical(String id) {
        String lower = id.toLowerCase(Locale.ROOT);
        String legacy = LEGACY.get(lower.replace("_", ""));
        return legacy != null ? legacy : lower;
    }

    public static int color(String id) {
        Integer known = id == null ? null : COLORS.get(id);
        return known == null ? -7697767 : known;
    }

    public static boolean harmful(String id) {
        return id != null && HARMFUL.contains(id);
    }

    static {
        String[][] legacy;
        COLORS = new HashMap<String, Integer>();
        LEGACY = new HashMap<String, String>();
        HARMFUL = new HashSet<String>();
        Effects.color("speed", 3402751);
        Effects.color("slowness", 9154528);
        Effects.color("haste", 14270531);
        Effects.color("mining_fatigue", 4866583);
        Effects.color("strength", 16762624);
        Effects.color("instant_health", 16262179);
        Effects.color("instant_damage", 11101546);
        Effects.color("jump_boost", 16646020);
        Effects.color("nausea", 5578058);
        Effects.color("regeneration", 13458603);
        Effects.color("resistance", 9520880);
        Effects.color("fire_resistance", 0xFF9900);
        Effects.color("water_breathing", 10017472);
        Effects.color("invisibility", 0xF6F6F6);
        Effects.color("blindness", 2039587);
        Effects.color("night_vision", 12779366);
        Effects.color("hunger", 5797459);
        Effects.color("weakness", 0x484D48);
        Effects.color("poison", 8889187);
        Effects.color("wither", 7561558);
        Effects.color("health_boost", 16284963);
        Effects.color("absorption", 0x2552A5);
        Effects.color("saturation", 16262179);
        Effects.color("glowing", 9740385);
        Effects.color("levitation", 0xCEFFFF);
        Effects.color("luck", 5882118);
        Effects.color("unluck", 12624973);
        Effects.color("slow_falling", 15978425);
        Effects.color("conduit_power", 1950417);
        Effects.color("dolphins_grace", 8954814);
        Effects.color("bad_omen", 745784);
        Effects.color("hero_of_the_village", 0x44FF44);
        Effects.color("darkness", 2696993);
        for (String id : new String[]{"slowness", "mining_fatigue", "instant_damage", "nausea", "blindness", "hunger", "weakness", "poison", "wither", "levitation", "unluck", "bad_omen", "darkness"}) {
            HARMFUL.add(id);
        }
        for (String[] pair : legacy = new String[][]{{"movespeed", "speed"}, {"moveslowdown", "slowness"}, {"digspeed", "haste"}, {"digslowdown", "mining_fatigue"}, {"damageboost", "strength"}, {"heal", "instant_health"}, {"harm", "instant_damage"}, {"jump", "jump_boost"}, {"confusion", "nausea"}, {"fireresistance", "fire_resistance"}, {"waterbreathing", "water_breathing"}, {"nightvision", "night_vision"}, {"healthboost", "health_boost"}, {"levitation", "levitation"}}) {
            LEGACY.put(pair[0], pair[1]);
        }
    }
}

