/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.hud.theme.Theme;

public final class HudContext {
    public final HudCanvas canvas;
    public final Theme theme;
    public final HudSnapshot game;
    public final ModuleState state;
    public final ModuleStyle style;
    public final Hud hud;
    public final long now;
    public final boolean preview;
    public final int pointerX;
    public final int pointerY;
    public static final int NO_POINTER = Integer.MIN_VALUE;
    private Object keptFor;
    private Object kept;

    HudContext(HudCanvas canvas, Theme theme, HudSnapshot game, ModuleState state, Hud hud, long now, boolean preview) {
        this(canvas, theme, game, state, hud, now, preview, Integer.MIN_VALUE, Integer.MIN_VALUE);
    }

    HudContext(HudCanvas canvas, Theme theme, HudSnapshot game, ModuleState state, Hud hud, long now, boolean preview, int pointerX, int pointerY) {
        this.pointerX = pointerX;
        this.pointerY = pointerY;
        this.canvas = canvas;
        this.theme = theme;
        this.game = game;
        this.state = state;
        this.style = state.style();
        this.hud = hud;
        this.now = now;
        this.preview = preview;
    }

    HudContext(HudContext from, ModuleStyle style) {
        this.pointerX = from.pointerX;
        this.pointerY = from.pointerY;
        this.canvas = from.canvas;
        this.theme = from.theme;
        this.game = from.game;
        this.state = from.state;
        this.style = style == null ? from.style : style;
        this.hud = from.hud;
        this.now = from.now;
        this.preview = from.preview;
        this.keptFor = from.keptFor;
        this.kept = from.kept;
    }

    Object kept(Object owner) {
        return this.keptFor == owner ? this.kept : null;
    }

    void keep(Object owner, Object value) {
        this.keptFor = owner;
        this.kept = value;
    }

    public boolean pointed() {
        return this.pointerX != Integer.MIN_VALUE;
    }

    public void text(String text, int x, int y) {
        this.theme.text(this.canvas, text, x, y, this.style.textColor, this.style.textShadow, this.style.chroma, this.now);
    }

    public void text(String text, int x, int y, int color) {
        this.theme.text(this.canvas, text, x, y, color, this.style.textShadow, this.style.chroma && color == this.style.textColor, this.now);
    }

    public void plainText(String text, int x, int y, int color) {
        this.theme.text(this.canvas, text, x, y, color, false, false, this.now);
    }

    public int width(String text) {
        return this.theme.textWidth(this.canvas, text);
    }
}

