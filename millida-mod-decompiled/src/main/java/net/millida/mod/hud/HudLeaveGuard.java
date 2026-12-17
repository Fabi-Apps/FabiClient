/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_339
 *  net.minecraft.class_364
 *  net.minecraft.class_4185
 *  net.minecraft.class_4185$class_4241
 *  net.minecraft.class_433
 *  net.minecraft.class_437
 */
package net.millida.mod.hud;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudHooks;
import net.millida.core.i18n.Lang;
import net.millida.mod.hud.HudClientTweaks;
import net.minecraft.class_1074;
import net.minecraft.class_339;
import net.minecraft.class_364;
import net.minecraft.class_4185;
import net.minecraft.class_433;
import net.minecraft.class_437;

final class HudLeaveGuard {
    private static final Field ACTION = HudLeaveGuard.actionField();
    private static final List<Guarded> ARMED = new ArrayList<Guarded>();

    private HudLeaveGuard() {
    }

    static boolean works() {
        return ACTION != null;
    }

    private static Field actionField() {
        for (Field field : class_4185.class.getDeclaredFields()) {
            if (field.getType() != class_4185.class_4241.class || Modifier.isStatic(field.getModifiers())) continue;
            try {
                field.setAccessible(true);
                return field;
            }
            catch (RuntimeException closed) {
                return null;
            }
        }
        return null;
    }

    static void tick(class_437 screen) {
        long now = System.currentTimeMillis();
        for (Guarded each : ARMED) {
            each.expire(now);
        }
        if (!(screen instanceof class_433) || ACTION == null || !HudHooks.active("leave_guard")) {
            ARMED.clear();
            return;
        }
        String disconnect = class_1074.method_4662((String)"menu.disconnect", (Object[])new Object[0]);
        String quit = class_1074.method_4662((String)"menu.returnToMenu", (Object[])new Object[0]);
        for (class_364 child : screen.method_25396()) {
            class_4185 button;
            String label;
            if (!(child instanceof class_4185) || !(label = HudClientTweaks.label((class_339)(button = (class_4185)child))).equals(disconnect) && !label.equals(quit)) continue;
            HudLeaveGuard.guard(button, label);
        }
    }

    private static void guard(class_4185 button, String label) {
        try {
            Object action = ACTION.get(button);
            if (action instanceof Guarded || !(action instanceof class_4185.class_4241)) {
                return;
            }
            Guarded guarded = new Guarded((class_4185.class_4241)action, label);
            ACTION.set(button, guarded);
            ARMED.add(guarded);
        }
        catch (IllegalAccessException | RuntimeException refused) {
            return;
        }
    }

    private static final class Guarded
    implements class_4185.class_4241 {
        private final class_4185.class_4241 original;
        private final String label;
        private class_4185 armed;
        private long armedAt;

        Guarded(class_4185.class_4241 original, String label) {
            this.original = original;
            this.label = label;
        }

        public void onPress(class_4185 button) {
            long now = System.currentTimeMillis();
            if (this.armed == button && now - this.armedAt <= 3000L) {
                this.disarm();
                this.original.onPress(button);
                return;
            }
            this.armed = button;
            this.armedAt = now;
            HudClientTweaks.label((class_339)button, Lang.tr("leave_guard.confirm"));
        }

        void expire(long now) {
            if (this.armed != null && now - this.armedAt > 3000L) {
                this.disarm();
            }
        }

        private void disarm() {
            if (this.armed != null) {
                HudClientTweaks.label((class_339)this.armed, this.label);
            }
            this.armed = null;
        }
    }
}

