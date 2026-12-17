/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.view.HudEditor;

public final class HudInline {
    public static final int INPUT_HEIGHT = 14;
    private static HudInline instance;
    private final Hud hud;
    private final HudEditor editor;

    private HudInline(Hud hud) {
        this.hud = hud;
        this.editor = new HudEditor(hud, null);
        hud.decor(this.editor);
    }

    public static synchronized HudInline get() {
        Hud current = HudHooks.hud();
        if (current == null) {
            return null;
        }
        if (instance == null || HudInline.instance.hud != current) {
            instance = new HudInline(current);
        }
        return instance;
    }

    public void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, boolean leftDown, long now) {
        this.editor.renderInline(canvas, width, height, mouseX, mouseY, leftDown, now);
    }

    public boolean press(int x, int y, int button, long now) {
        return this.editor.pressInline(x, y, button, 14, now);
    }

    public void released(int button) {
        this.editor.releasedInline(button);
    }

    public boolean leftHeld() {
        return this.editor.leftHeld();
    }

    public boolean scroll(int x, int y, double amount) {
        return this.editor.scrollInline(x, y, amount);
    }

    public void closed() {
        this.editor.closedInline();
    }
}

