/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import java.util.Arrays;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.fight.KillLog;
import net.millida.mod.hud.HudDeathText;
import net.minecraft.class_2561;
import net.minecraft.class_310;

public final class HudKillChat {
    private HudKillChat() {
    }

    public static void arrive(class_2561 message) {
        if (message == null || !HudHooks.active("kill_feed")) {
            return;
        }
        class_310 client = class_310.method_1551();
        if (client.field_1724 == null) {
            return;
        }
        String[] parts = HudDeathText.parts(message);
        String key = parts == null ? null : parts[0];
        String[] args = parts == null ? null : Arrays.copyOfRange(parts, 1, parts.length);
        KillLog.client().chat(key, args, message.getString(), client.field_1724.method_5477().getString(), System.currentTimeMillis());
    }
}

