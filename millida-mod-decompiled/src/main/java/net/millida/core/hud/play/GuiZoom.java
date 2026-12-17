/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;

public final class GuiZoom {
    static final int CTRL_LEFT = 341;
    static final int CTRL_RIGHT = 345;
    static final int EQUAL = 61;
    static final int MINUS = 45;
    static final int KEYPAD_ADD = 334;
    static final int KEYPAD_SUBTRACT = 333;
    private static final GuiZoom CLIENT = new GuiZoom();
    private boolean plusHeld;
    private boolean minusHeld;

    GuiZoom() {
    }

    public static GuiZoom client() {
        return CLIENT;
    }

    public int poll() {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.active("gui_zoom")) {
            this.plusHeld = false;
            this.minusHeld = false;
            return 0;
        }
        boolean ctrl = hud.glfwDown(341) || hud.glfwDown(345);
        return this.step(ctrl, hud.glfwDown(61) || hud.glfwDown(334), hud.glfwDown(45) || hud.glfwDown(333));
    }

    int step(boolean ctrl, boolean plus, boolean minus) {
        boolean plusPressed = ctrl && plus && !this.plusHeld;
        boolean minusPressed = ctrl && minus && !this.minusHeld;
        this.plusHeld = plus;
        this.minusHeld = minus;
        if (plusPressed == minusPressed) {
            return 0;
        }
        return plusPressed ? 1 : -1;
    }

    public static int next(int setting, int inUse, int largest, int step) {
        int from = setting <= 0 ? inUse : setting;
        return Math.max(1, Math.min(Math.max(1, largest), from + step));
    }
}

