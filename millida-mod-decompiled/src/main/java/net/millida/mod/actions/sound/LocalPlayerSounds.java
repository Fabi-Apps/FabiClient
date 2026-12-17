/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  net.minecraft.class_742
 *  net.minecraft.class_746
 */
package net.millida.mod.actions.sound;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.mob.player.PlayerRendering;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_742;
import net.minecraft.class_746;

public final class LocalPlayerSounds {
    private static final long STALE_MS = 100L;
    private static final Map<Integer, Long> LAST_TICK = new ConcurrentHashMap<Integer, Long>();
    private static boolean failed;

    private LocalPlayerSounds() {
    }

    public static void init() {
    }

    public static void ran(int entityId) {
        LAST_TICK.put(entityId, System.nanoTime());
    }

    public static void tick(class_310 mc) {
        class_746 player = mc.field_1724;
        if (ActionsSwitch.live() && player != null && mc.field_1687 != null && !failed && PlayerRendering.replaces((class_742)player)) {
            Long last;
            if (LAST_TICK.size() > 4096) {
                LAST_TICK.clear();
            }
            if ((last = LAST_TICK.get(player.method_5628())) == null || System.nanoTime() - last >= 100000000L) {
                try {
                    mc.method_1561().method_72977((class_1297)player, mc.method_61966().method_60637(true));
                }
                catch (RuntimeException var4) {
                    failed = true;
                    ActionsCommon.LOGGER.error("[ans] could not run the local player's animations for its sounds (disabled)", (Throwable)var4);
                }
            }
        } else {
            LAST_TICK.clear();
        }
    }
}

