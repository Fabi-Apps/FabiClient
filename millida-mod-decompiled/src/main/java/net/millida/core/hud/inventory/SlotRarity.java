/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import java.util.Locale;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class SlotRarity {
    public static final String INVENTORY_OPTION = "inventory";
    public static final String HOTBAR_OPTION = "hotbar";
    public static final String STRENGTH_OPTION = "strength";
    public static final String COMMON = "common";
    public static final String UNCOMMON = "uncommon";
    public static final String RARE = "rare";
    public static final String EPIC = "epic";
    static final int UNCOMMON_RGB = 0xFFFF55;
    static final int RARE_RGB = 0x55FFFF;
    static final int EPIC_RGB = 0xFF55FF;

    private SlotRarity() {
    }

    public static String of(String rarityName, boolean enchanted) {
        if (rarityName == null || rarityName.isEmpty()) {
            return enchanted ? RARE : COMMON;
        }
        return rarityName.toLowerCase(Locale.ROOT);
    }

    public static int tint(String rarity, int strengthPercent) {
        int rgb = SlotRarity.rgb(rarity);
        int strength = Math.max(0, Math.min(100, strengthPercent));
        if (rgb < 0 || strength == 0) {
            return 0;
        }
        int alpha = Math.round((float)strength * 255.0f / 100.0f);
        return alpha << 24 | rgb;
    }

    static int rgb(String rarity) {
        if (UNCOMMON.equals(rarity)) {
            return 0xFFFF55;
        }
        if (RARE.equals(rarity)) {
            return 0x55FFFF;
        }
        if (EPIC.equals(rarity)) {
            return 0xFF55FF;
        }
        return -1;
    }

    public static boolean wanted(boolean hotbar) {
        ModuleState state = SlotRarity.on();
        return state != null && state.bool(hotbar ? HOTBAR_OPTION : INVENTORY_OPTION);
    }

    public static int strength() {
        ModuleState state = SlotRarity.on();
        return state == null ? 0 : state.integer(STRENGTH_OPTION);
    }

    private static ModuleState on() {
        return HudHooks.active("rarity_slots") ? HudHooks.state("rarity_slots") : null;
    }

    public static void paint(HudCanvas canvas, int left, int top, int right, int bottom, String rarity) {
        int argb = SlotRarity.tint(rarity, SlotRarity.strength());
        if (argb != 0) {
            canvas.fill(left, top, right, bottom, argb);
        }
    }
}

