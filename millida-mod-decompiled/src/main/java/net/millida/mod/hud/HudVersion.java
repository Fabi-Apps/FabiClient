/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_1132
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 *  net.minecraft.class_3675
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.mod.compat.Compat;
import net.minecraft.class_1041;
import net.minecraft.class_1132;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_746;

public final class HudVersion {
    private HudVersion() {
    }

    public static int fps(class_310 client) {
        return client.method_47599();
    }

    public static boolean screenOpen(class_310 client) {
        return client.field_1755 != null;
    }

    public static long dayTime(class_310 client) {
        return client.field_1687 == null ? -1L : client.field_1687.method_8532();
    }

    public static boolean debugScreen(class_310 client) {
        return Compat.debugOverlayShown(client);
    }

    public static boolean thirdPerson(class_310 client) {
        return !client.field_1690.method_31044().method_31034();
    }

    public static boolean hideGui(class_310 client) {
        return client.field_1690.field_1842;
    }

    public static String[] capabilities() {
        return new String[]{"toggle_sprint", "reach_display", "crosshair", "effect_bars", "scoreboard", "boss_bar", "titles", "action_bar", "animations", "better_f1", "better_f1.parts", "live_inventory"};
    }

    public static boolean keyDown(class_310 client, int code) {
        return class_3675.method_15987((class_1041)client.method_22683(), (int)code);
    }

    public static String levelName(class_1132 server) {
        return server == null ? null : server.method_27728().method_150();
    }

    public static void message(class_310 client, class_2561 text, boolean overlay) {
        if (client.field_1724 != null) {
            client.field_1724.method_7353(text, overlay);
        }
    }

    public static void dropStack(class_310 client, class_746 player) {
        player.method_7290(true);
    }
}

