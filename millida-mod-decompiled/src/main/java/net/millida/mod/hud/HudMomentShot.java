/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_318
 */
package net.millida.mod.hud;

import java.lang.reflect.Method;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.moments.Moments;
import net.minecraft.class_1011;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_318;

public final class HudMomentShot {
    static final int FIRST_WAIT_TICKS = 40;
    private static boolean offered;
    private static boolean broken;
    private static boolean waiting;
    private static int ticks;

    private HudMomentShot() {
    }

    public static void tick() {
        if (broken || !HudHooks.started()) {
            return;
        }
        if (ticks < 40) {
            ++ticks;
            return;
        }
        if (Moments.hasOwnReader()) {
            return;
        }
        try {
            if (!offered) {
                offered = true;
                HudHooks.provide("visual.moments");
            }
            long now = System.currentTimeMillis();
            if (waiting || !Moments.claim(now)) {
                return;
            }
            class_276 target = HudMomentShot.mainTarget(class_310.method_1551());
            if (target == null) {
                return;
            }
            waiting = true;
            class_318.method_1663((class_276)target, image -> {
                try {
                    HudMomentShot.shrink(image, now);
                }
                finally {
                    waiting = false;
                    image.close();
                }
            });
        }
        catch (Throwable failed) {
            broken = true;
            waiting = false;
            System.err.println("FabiClient moments: the game did not give a frame, moments are off: " + String.valueOf(failed));
        }
    }

    static void shrink(class_1011 image, long at) {
        int sourceWidth = image.method_4307();
        int sourceHeight = image.method_4323();
        int th = Moments.height(sourceHeight);
        int tw = Moments.width(sourceWidth, sourceHeight);
        if (tw <= 0 || th <= 0) {
            return;
        }
        int[] argb = new int[tw * th];
        for (int y = 0; y < th; ++y) {
            int sy0 = y * sourceHeight / th;
            int sy1 = Math.min(sourceHeight - 1, sy0 + Math.max(0, sourceHeight / th / 2));
            for (int x = 0; x < tw; ++x) {
                int sx0 = x * sourceWidth / tw;
                int sx1 = Math.min(sourceWidth - 1, sx0 + Math.max(0, sourceWidth / tw / 2));
                argb[y * tw + x] = HudMomentShot.average(image.method_61940(sx0, sy0), image.method_61940(sx1, sy0), image.method_61940(sx0, sy1), image.method_61940(sx1, sy1));
            }
        }
        Moments.offerArgb(argb, tw, th, at);
    }

    static int average(int a, int b, int c, int d) {
        int r = (a >> 16 & 0xFF) + (b >> 16 & 0xFF) + (c >> 16 & 0xFF) + (d >> 16 & 0xFF) >> 2;
        int g = (a >> 8 & 0xFF) + (b >> 8 & 0xFF) + (c >> 8 & 0xFF) + (d >> 8 & 0xFF) >> 2;
        int bl = (a & 0xFF) + (b & 0xFF) + (c & 0xFF) + (d & 0xFF) >> 2;
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    static class_276 mainTarget(class_310 client) {
        Object found = HudMomentShot.call(client, "getMainRenderTarget");
        if (found == null) {
            found = HudMomentShot.call(client.field_1773, "mainRenderTarget");
        }
        return found instanceof class_276 ? (class_276)found : null;
    }

    private static Object call(Object owner, String name) {
        if (owner == null) {
            return null;
        }
        try {
            Method method = owner.getClass().getMethod(name, new Class[0]);
            return method.invoke(owner, new Object[0]);
        }
        catch (ReflectiveOperationException | RuntimeException missing) {
            return null;
        }
    }
}

