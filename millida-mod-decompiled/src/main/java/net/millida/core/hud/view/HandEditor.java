/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;

final class HandEditor {
    static final float UNITS = 100.0f;
    static final String[] AXES = new String[]{"X", "Y", "Z", "Scale"};
    private static final int EDGE = 0x66FFFFFF;
    private final Hud hud;
    private boolean on;
    private String side;
    private boolean depth;
    private float startX;
    private float startY;
    private float startZ;
    private int pressX;
    private int pressY;
    private boolean changed;

    HandEditor(Hud hud) {
        this.hud = hud;
    }

    boolean offered() {
        HudModule module = this.hud.registry().get("custom_hand");
        return module != null && this.hud.listed(module) && this.hud.available(module) && !this.hud.blockedByServer(module) && this.hud.game().inWorld;
    }

    boolean on() {
        return this.on && this.offered();
    }

    void toggle() {
        this.on = !this.on;
        this.side = null;
        ModuleState state = this.hud.state("custom_hand");
        if (this.on && state != null && !state.enabled()) {
            state.enabled(true);
            this.hud.save();
        }
    }

    static int snap(ModuleState state, String option, float value) {
        HudOption.Range range = (HudOption.Range)state.module().option(option);
        int snapped = range.min + Math.round((value - (float)range.min) / (float)range.step) * range.step;
        return Math.max(range.min, Math.min(range.max, snapped));
    }

    void press(int x, int y, int width, int button) {
        ModuleState state = this.hud.state("custom_hand");
        this.side = x >= width / 2 ? "right" : "left";
        this.depth = button == 1;
        this.pressX = x;
        this.pressY = y;
        this.startX = state.integer(this.side + "X");
        this.startY = state.integer(this.side + "Y");
        this.startZ = state.integer(this.side + "Z");
        this.changed = false;
    }

    boolean drag(int x, int y, int height) {
        float outwards;
        ModuleState state = this.hud.state("custom_hand");
        if (this.side == null || state == null) {
            return false;
        }
        float units = 100.0f / (float)Math.max(1, height);
        float f = outwards = "right".equals(this.side) ? 1.0f : -1.0f;
        if (this.depth) {
            this.set(state, "Z", this.startZ + (float)(y - this.pressY) * units);
        } else {
            this.set(state, "X", this.startX + (float)(x - this.pressX) * units * outwards);
            this.set(state, "Y", this.startY - (float)(y - this.pressY) * units);
        }
        return true;
    }

    private void set(ModuleState state, String axis, float value) {
        String option = this.side + axis;
        int next = HandEditor.snap(state, option, value);
        if (next != state.integer(option)) {
            state.set(option, next);
            this.changed = true;
        }
    }

    boolean release() {
        boolean held = this.side != null;
        this.side = null;
        if (this.changed) {
            this.changed = false;
            this.hud.save();
        }
        return held;
    }

    void scroll(int x, int width, double amount) {
        ModuleState state = this.hud.state("custom_hand");
        String option = (x >= width / 2 ? "right" : "left") + "Scale";
        HudOption.Range range = (HudOption.Range)state.module().option(option);
        int next = HandEditor.snap(state, option, state.integer(option) + (amount > 0.0 ? range.step : -range.step));
        if (next != state.integer(option)) {
            state.set(option, next);
            this.hud.save();
        }
    }

    void reset() {
        ModuleState state = this.hud.state("custom_hand");
        for (String each : new String[]{"right", "left"}) {
            for (String axis : AXES) {
                HudOption option = state.module().option(each + axis);
                state.set(option.id, option.defaultValue());
            }
        }
        this.hud.save();
    }

    void render(HudCanvas canvas, MenuLook look, int width, int height, int mouseX) {
        ModuleState state = this.hud.state("custom_hand");
        String active = this.side != null ? this.side : (mouseX >= width / 2 ? "right" : "left");
        this.half(canvas, look, state, "left", 0, width / 2, height, "left".equals(active));
        this.half(canvas, look, state, "right", width / 2, width, height, "right".equals(active));
        String hint = Lang.tr("menu.hand.hint");
        float size = look.u(14.0f);
        float w = Type.width(canvas, hint, Type.Face.REGULAR, size) + look.u(24.0f);
        Gfx.roundRect(canvas, ((float)width - w) / 2.0f, look.u(10.0f), w, look.u(30.0f), look.u(6.0f), -1290792426);
        Type.draw(canvas, hint, ((float)width - w) / 2.0f + look.u(12.0f), look.u(10.0f) + (look.u(30.0f) - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, -1183762);
    }

    private void half(HudCanvas canvas, MenuLook look, ModuleState state, String which, int left, int right, int height, boolean lit) {
        int top = height / 4;
        int bottom = height - look.ui(96.0f);
        int pad = look.ui(16.0f);
        int edge = lit ? MenuLook.ACCENT : 0x66FFFFFF;
        int arm = look.ui(26.0f);
        int line = Math.max(1, look.ui(2.0f));
        for (int corner = 0; corner < 4; ++corner) {
            boolean r = (corner & 1) != 0;
            boolean b = (corner & 2) != 0;
            int x = r ? right - pad : left + pad;
            int y = b ? bottom : top;
            canvas.fill(r ? x - arm : x, b ? y - line : y, r ? x : x + arm, b ? y : y + line, edge);
            canvas.fill(r ? x - line : x, b ? y - arm : y, r ? x : x + line, b ? y : y + arm, edge);
        }
        String text = Lang.tr("menu.hand." + which) + "   " + state.integer(which + "X") + " \u00b7 " + state.integer(which + "Y") + " \u00b7 " + state.integer(which + "Z") + "   " + state.integer(which + "Scale") + "%";
        Type.draw(canvas, text, (float)(left + pad) + look.u(8.0f), (float)top + look.u(8.0f), Type.Face.BOLD, look.u(13.0f), lit ? -1183762 : -1460801554);
    }
}

