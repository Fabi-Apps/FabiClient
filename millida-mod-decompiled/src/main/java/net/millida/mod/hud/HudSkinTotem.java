/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.TotemSkin;

public final class HudSkinTotem {
    private static final long RETRY_NANOS = 2000000000L;
    private static final int[] SIZE = new int[2];
    private static boolean seen;
    private static String missed;
    private static long missedAt;

    private HudSkinTotem() {
    }

    public static void seen() {
        if (!seen && HudHooks.started()) {
            seen = true;
            HudHooks.provide("visual.skin_totem");
        }
    }

    public static boolean wanted() {
        return TotemSkin.on();
    }

    public static boolean solid() {
        return TotemSkin.solid();
    }

    public static TotemSkin.Look look(String skin, boolean slim, boolean repainted, Pixels pixels) {
        TotemSkin.Look learnt;
        TotemSkin.Look known;
        if (repainted) {
            TotemSkin.forget();
            missed = null;
        }
        if ((known = TotemSkin.known(skin, slim)) != null) {
            return known;
        }
        String name = (slim ? "s:" : "w:") + skin;
        long now = System.nanoTime();
        if (name.equals(missed) && now - missedAt < 2000000000L) {
            return null;
        }
        int[] argb = pixels.read(SIZE);
        TotemSkin.Look look = learnt = argb == null ? null : TotemSkin.learn(skin, slim, SIZE[0], SIZE[1], argb);
        if (learnt == null) {
            missed = name;
            missedAt = now;
        } else {
            missed = null;
        }
        return learnt;
    }

    public static interface Pixels {
        public int[] read(int[] var1);
    }
}

