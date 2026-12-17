/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11631
 *  net.minecraft.class_11633
 *  net.minecraft.class_11635
 *  net.minecraft.class_310
 *  net.minecraft.class_3288
 *  net.minecraft.class_437
 *  net.minecraft.class_5498
 */
package net.millida.mod.hud;

import java.util.List;
import net.millida.mod.hud.HudAssist;
import net.minecraft.class_11631;
import net.minecraft.class_11633;
import net.minecraft.class_11635;
import net.minecraft.class_310;
import net.minecraft.class_3288;
import net.minecraft.class_437;
import net.minecraft.class_5498;

public final class HudScreens {
    private static boolean ours;
    private static class_11635 before;

    private HudScreens() {
    }

    public static class_437 current(class_310 client) {
        return client.field_1755;
    }

    public static void open(class_310 client, class_437 screen) {
        client.method_1507(screen);
    }

    public static Object camera(class_310 client) {
        return client.field_1690.method_31044();
    }

    public static void camera(class_310 client, Object mode) {
        if (mode instanceof class_5498) {
            client.field_1690.method_31043((class_5498)mode);
        }
    }

    public static Object behind() {
        return class_5498.field_26665;
    }

    public static void chunkBorders(class_310 client, boolean wanted) {
        if (wanted == ours) {
            return;
        }
        class_11633 entries = client.field_61504;
        if (wanted) {
            before = entries.method_72766(class_11631.field_61582);
            entries.method_72767(class_11631.field_61582, class_11635.field_61593);
        } else {
            entries.method_72767(class_11631.field_61582, before == null ? class_11635.field_61595 : before);
        }
        ours = wanted;
    }

    public static void packs(class_310 client, List<String> out) {
        for (class_3288 pack : client.method_1520().method_14444()) {
            if (!HudAssist.playerPack(pack.method_14463())) continue;
            out.add(pack.method_14457().getString());
        }
    }
}

