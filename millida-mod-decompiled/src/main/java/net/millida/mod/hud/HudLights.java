/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_239$class_240
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 *  net.minecraft.class_3959
 *  net.minecraft.class_3959$class_242
 *  net.minecraft.class_3959$class_3960
 *  net.minecraft.class_3965
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.light.DynamicLights;
import net.millida.core.hud.visual.light.LightSources;
import net.millida.mod.hud.HudBlockEvents;
import net.millida.mod.hud.HudLightSections;
import net.minecraft.class_1297;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_3959;
import net.minecraft.class_3965;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudLights {
    private static final int MAX_RAYS = 64;
    private static final long[] SECTIONS = new long[32];
    private static class_638 shown;
    private static long ticks;

    private HudLights() {
    }

    static void tick(class_310 client) {
        HudBlockEvents.tick(client);
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level != shown || player == null) {
            DynamicLights.reset();
            class_638 class_6382 = shown = player == null ? null : level;
        }
        if (level == null || player == null) {
            return;
        }
        if (DynamicLights.begin(ticks++)) {
            HudLights.collect(level, player);
            DynamicLights.commit();
        }
        int count = DynamicLights.drain(SECTIONS);
        for (int i = 0; i < count; ++i) {
            HudLightSections.dirty(client, level, LightSources.sectionX(SECTIONS[i]), LightSources.sectionY(SECTIONS[i]), LightSources.sectionZ(SECTIONS[i]));
        }
    }

    private static void collect(class_638 level, class_746 player) {
        boolean held = DynamicLights.wants(0);
        boolean dropped = DynamicLights.wants(1);
        boolean mobs = DynamicLights.wants(2);
        class_243 eyes = player.method_5836(1.0f);
        boolean tinted = DynamicLights.tinting();
        double range = 2304.0;
        int rays = 0;
        for (class_1297 entity : level.method_18112()) {
            int light;
            double distance = entity.method_5649(eyes.field_1352, eyes.field_1351, eyes.field_1350);
            if (distance > range || !entity.method_5805() || entity.method_7325() || (light = HudLights.light(entity, held, dropped, mobs)) <= 0 || entity != player && (entity.method_5756((class_1657)player) || rays++ >= 64 || !HudLights.sight(level, player, eyes, entity))) continue;
            DynamicLights.offer(entity.method_5628(), light, entity.method_23317(), entity.method_23320(), entity.method_23321(), distance);
            if (!tinted) continue;
            DynamicLights.tint(HudLights.source(entity, held, dropped, mobs), entity.method_23317(), entity.method_23318(), entity.method_23320(), entity.method_23321(), light);
        }
    }

    private static String source(class_1297 entity, boolean held, boolean dropped, boolean mobs) {
        boolean wet = entity.method_5869();
        if (entity instanceof class_1542) {
            return dropped ? ((class_1542)entity).method_6983().method_7909().method_7876() : "";
        }
        if (held && entity instanceof class_1657) {
            class_1657 bearer = (class_1657)entity;
            class_1799 main = bearer.method_6047();
            class_1799 off = bearer.method_6079();
            if (HudLights.item(main, wet) >= HudLights.item(off, wet) && HudLights.item(main, wet) > 0) {
                return main.method_7909().method_7876();
            }
            if (HudLights.item(off, wet) > 0) {
                return off.method_7909().method_7876();
            }
        }
        if (mobs && entity.method_5809()) {
            return "fire";
        }
        return entity.method_5864().method_5882();
    }

    private static int light(class_1297 entity, boolean held, boolean dropped, boolean mobs) {
        boolean wet = entity.method_5869();
        if (entity instanceof class_1542) {
            return dropped ? HudLights.item(((class_1542)entity).method_6983(), wet) : 0;
        }
        int light = 0;
        if (held && entity instanceof class_1657) {
            class_1657 bearer = (class_1657)entity;
            light = Math.max(HudLights.item(bearer.method_6047(), wet), HudLights.item(bearer.method_6079(), wet));
        }
        if (mobs) {
            light = Math.max(light, DynamicLights.mob(entity.method_5864().method_5882(), entity.method_5809()));
        }
        return light;
    }

    private static int item(class_1799 stack, boolean wet) {
        return stack.method_7960() ? 0 : DynamicLights.item(stack.method_7909().method_7876(), wet);
    }

    private static boolean sight(class_638 level, class_746 player, class_243 eyes, class_1297 entity) {
        class_243 middle = new class_243(entity.method_23317(), entity.method_23318() + (double)entity.method_17682() * 0.5, entity.method_23321());
        class_3965 result = level.method_17742(new class_3959(eyes, middle, class_3959.class_3960.field_17558, class_3959.class_242.field_1348, (class_1297)player));
        return result.method_17783() == class_239.class_240.field_1333;
    }
}

