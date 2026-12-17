/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_155
 */
package net.millida.mod.hud;

import java.util.Arrays;
import net.minecraft.class_155;

public final class HudLayerCaps {
    private HudLayerCaps() {
    }

    public static String[] capabilities() {
        String[] base = HudLayerCaps.layer();
        if (HudLayerCaps.from(HudLayerCaps.version(), 26, 2)) {
            return base;
        }
        String[] grown = Arrays.copyOf(base, base.length + 1);
        grown[base.length] = "colored_hearts";
        return grown;
    }

    private static String[] layer() {
        if (HudLayerCaps.handsInRenderState()) {
            return new String[]{"container_preview", "tooltip_info", "no_hurt_cam", "no_bobbing", "own_nametag", "chat", "clear_weather", "freelook", "streamer_mode", "sound_controller", "optimization", "lock_slot", "chat_heads", "new_item_mark", "hotbar_keys", "rarity_slots", "xp_color", "inventory_search", "visual.inventory_tools", "optimization.far", "visual.weather_look"};
        }
        return new String[]{"container_preview", "tooltip_info", "no_hurt_cam", "no_bobbing", "own_nametag", "chat", "clear_weather", "freelook", "time_changer", "streamer_mode", "sound_controller", "optimization", "lock_slot", "chat_heads", "new_item_mark", "hotbar_keys", "rarity_slots", "xp_color", "inventory_search", "visual.inventory_tools", "optimization.far", "visual.weather_look"};
    }

    static boolean handsInRenderState() {
        return HudLayerCaps.from(HudLayerCaps.version(), 26, 3);
    }

    static String version() {
        try {
            return class_155.method_16673().comp_4025();
        }
        catch (RuntimeException unknown) {
            return "";
        }
    }

    static boolean from(String version, int major, int minor) {
        String[] parts = version == null ? new String[]{} : version.split("[^0-9]+");
        try {
            int first = parts.length > 0 ? Integer.parseInt(parts[0]) : 0;
            int second = parts.length > 1 ? Integer.parseInt(parts[1]) : 0;
            return first > major || first == major && second >= minor;
        }
        catch (NumberFormatException unreadable) {
            return false;
        }
    }
}

