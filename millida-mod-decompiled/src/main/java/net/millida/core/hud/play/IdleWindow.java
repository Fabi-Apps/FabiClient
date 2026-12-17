/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.play.PowerState;

public final class IdleWindow {
    public static final String LIMIT = "limit";
    public static final String MUTE = "mute";
    public static final String MENUS = "menus";
    public static final String MENU_LIMIT = "menuLimit";
    public static final String VOLUME = "volume";
    public static final String BATTERY = "battery";
    public static final String BATTERY_LIMIT = "batteryLimit";
    public static final float KEEP = -1.0f;
    static final float SAME_GAIN = 1.0E-4f;
    private static final IdleWindow CLIENT = new IdleWindow();
    private static volatile boolean throttled;
    private static volatile boolean background;
    private static volatile boolean menuHeld;
    private boolean muted;
    private float restore = 1.0f;
    private float applied;

    IdleWindow() {
    }

    private static ModuleState on() {
        Hud hud = HudHooks.hud();
        return hud != null && hud.active("unfocused_fps") ? hud.state("unfocused_fps") : null;
    }

    public static int frameLimit(int vanilla, boolean focused) {
        ModuleState state = IdleWindow.on();
        boolean battery = state != null && state.bool(BATTERY) && PowerState.client().onBattery(System.currentTimeMillis());
        int limit = IdleWindow.frameLimit(state, vanilla, focused, battery);
        throttled = limit < vanilla;
        background = !focused;
        return limit;
    }

    public static boolean held() {
        return throttled || background || menuHeld;
    }

    public static boolean throttled() {
        return throttled;
    }

    public static int menuFrameLimit(int vanilla, boolean screenOpen) {
        int limit = IdleWindow.menuFrameLimit(IdleWindow.on(), vanilla, screenOpen);
        menuHeld = limit < vanilla;
        return limit;
    }

    static int menuFrameLimit(ModuleState state, int vanilla, boolean screenOpen) {
        if (state == null || !screenOpen || !state.bool(MENUS)) {
            return vanilla;
        }
        return Math.max(1, Math.min(vanilla, state.integer(MENU_LIMIT)));
    }

    public static boolean soundBusy(boolean focused) {
        return IdleWindow.CLIENT.muted || IdleWindow.mutes(IdleWindow.on(), focused);
    }

    public static float gain(boolean focused, float current) {
        ModuleState state = IdleWindow.on();
        return CLIENT.next(IdleWindow.mutes(state, focused) ? IdleWindow.volume(state) : 1.0f, current);
    }

    static int frameLimit(ModuleState state, int vanilla, boolean focused) {
        return IdleWindow.frameLimit(state, vanilla, focused, false);
    }

    static int frameLimit(ModuleState state, int vanilla, boolean focused, boolean onBattery) {
        boolean battery;
        if (state == null) {
            return vanilla;
        }
        boolean bl = battery = onBattery && state.bool(BATTERY);
        if (focused && !battery) {
            return vanilla;
        }
        int limit = vanilla;
        if (!focused) {
            limit = Math.min(limit, state.integer(LIMIT));
        }
        if (battery) {
            limit = Math.min(limit, state.integer(BATTERY_LIMIT));
        }
        return Math.max(1, limit);
    }

    static float volume(ModuleState state) {
        return state == null ? 1.0f : (float)Math.max(0, Math.min(100, state.integer(VOLUME))) / 100.0f;
    }

    static boolean mutes(ModuleState state, boolean focused) {
        return state != null && !focused && state.bool(MUTE);
    }

    float next(boolean mute, float current) {
        return this.next(mute ? 0.0f : 1.0f, current);
    }

    float next(float share, float current) {
        if (share < 1.0f) {
            float wanted;
            float f = wanted = this.muted && IdleWindow.same(current, this.applied) ? this.restore * share : current * share;
            if (!this.muted || !IdleWindow.same(current, this.applied)) {
                this.restore = current;
                this.muted = true;
            }
            if (IdleWindow.same(wanted, current)) {
                this.applied = current;
                return -1.0f;
            }
            this.applied = wanted;
            return wanted;
        }
        if (!this.muted) {
            return -1.0f;
        }
        this.muted = false;
        return this.restore;
    }

    private static boolean same(float one, float other) {
        return Math.abs(one - other) < 1.0E-4f;
    }
}

