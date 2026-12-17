/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

import java.util.Calendar;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.menu.MenuLogo;

public final class MenuSnow {
    private static final int MIN_FLAKES = 14;
    private static final int MAX_FLAKES = 48;

    private MenuSnow() {
    }

    public static boolean season(int calendarMonth) {
        return calendarMonth == 11;
    }

    public static boolean season(Calendar now) {
        return MenuSnow.season(now.get(2));
    }

    public static int count(int width, int height) {
        long area = (long)Math.max(0, width) * (long)Math.max(0, height);
        return (int)Math.max(14L, Math.min(48L, area / 7000L));
    }

    public static void flake(int index, int width, int height, long millis, int[] out) {
        int seed = MenuLogo.hash(index, 7919);
        float unitX = (float)(seed & 0xFFFF) / 65536.0f;
        float unitY = (float)(seed >>> 16 & 0xFFFF) / 65536.0f;
        float speed = 7.0f + (float)(MenuLogo.hash(index, 31) >>> 3 & 0xF);
        float phase = (float)(MenuLogo.hash(index, 97) >>> 5 & 0xFF) / 40.0f;
        float t = (float)millis / 1000.0f;
        float fall = unitY * (float)height + speed * t;
        int y = (int)(fall % (float)Math.max(1, height));
        int x = (int)((double)(unitX * (float)width) + Math.sin(t * 0.45f + phase) * 5.0);
        out[0] = x = (x % Math.max(1, width) + Math.max(1, width)) % Math.max(1, width);
        out[1] = y;
        out[2] = (MenuLogo.hash(index, 5) & 7) == 0 ? 2 : 1;
    }

    public static float alpha(int index) {
        return 0.35f + (float)(MenuLogo.hash(index, 11) >>> 2 & 7) * 0.06f;
    }

    public static void paint(HudCanvas canvas, int width, int height, long millis, float fade) {
        if (width <= 0 || height <= 0 || fade <= 0.0f) {
            return;
        }
        int[] at = new int[3];
        int total = MenuSnow.count(width, height);
        for (int i = 0; i < total; ++i) {
            MenuSnow.flake(i, width, height, millis, at);
            canvas.fill(at[0], at[1], at[0] + at[2], at[1] + at[2], MenuLogo.withAlpha(-1, MenuSnow.alpha(i) * fade));
        }
    }
}

