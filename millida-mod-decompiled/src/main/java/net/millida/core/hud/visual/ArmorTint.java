/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.Palette;

public final class ArmorTint {
    public static final String NONE = "none";
    public static final String SELF = "self";
    public static final String OTHERS = "others";
    public static final String ALL = "all";
    public static final String FLOW = "flow";
    public static final String DURABILITY = "durability";
    public static final float UNBREAKABLE = -1.0f;
    static final int WORN = -1750963;
    static final int HALF = -868018;
    static final int WHOLE = -10566067;
    public static final int SLOTS = 4;
    static final long FLOW_PERIOD_MS = 3000L;

    private ArmorTint() {
    }

    public static String[] who() {
        return new String[]{SELF, "\u0421\u0435\u0431\u0435", OTHERS, "\u0414\u0440\u0443\u0433\u0438\u043c", ALL, "\u0412\u0441\u0435\u043c"};
    }

    public static String[] styles() {
        return new String[]{"solid", "\u041e\u0434\u0438\u043d \u0446\u0432\u0435\u0442", "gradient", "\u0413\u0440\u0430\u0434\u0438\u0435\u043d\u0442", FLOW, "\u041f\u0435\u0440\u0435\u043b\u0438\u0432\u0430\u043d\u0438\u0435", "chroma", "\u0420\u0430\u0434\u0443\u0433\u0430", DURABILITY, "\u041f\u043e \u043f\u0440\u043e\u0447\u043d\u043e\u0441\u0442\u0438"};
    }

    public static float left(int maxDamage, int damage) {
        return maxDamage <= 0 ? -1.0f : Math.max(0.0f, Math.min(1.0f, 1.0f - (float)damage / (float)maxDamage));
    }

    static int worn(float left) {
        float share = Math.max(0.0f, Math.min(1.0f, left));
        return share < 0.5f ? Palette.lerp(-1750963, -868018, share * 2.0f) : Palette.lerp(-868018, -10566067, share * 2.0f - 1.0f);
    }

    public static int color(boolean self, int slot, float left, long now) {
        if (!HudHooks.active("armor_color")) {
            return 0;
        }
        ModuleState state = HudHooks.state("armor_color");
        if (state == null || !ArmorTint.applies(state.text("who"), self)) {
            return 0;
        }
        if (DURABILITY.equals(state.text("style"))) {
            return left < 0.0f ? 0 : 0xFF000000 | ArmorTint.worn(left);
        }
        float place = (float)Math.max(0, Math.min(3, slot)) / 3.0f;
        return 0xFF000000 | ArmorTint.pick(state.text("style"), state.integer("color"), state.integer("color2"), place, now);
    }

    static boolean applies(String who, boolean self) {
        if (ALL.equals(who)) {
            return true;
        }
        return OTHERS.equals(who) ? !self : self;
    }

    static int pick(String style, int first, int second, float place, long now) {
        if (FLOW.equals(style)) {
            float phase = (float)Math.floorMod(now, 3000L) / 3000.0f;
            float wave = Palette.fraction(place * 0.5f + phase);
            return Palette.lerp(first, second, wave < 0.5f ? wave * 2.0f : 2.0f - wave * 2.0f);
        }
        return Palette.pick(style, first, second, place, now);
    }
}

