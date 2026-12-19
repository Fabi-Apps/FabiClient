package net.millida.core.menu;

import net.millida.core.menu.Ds;
import net.millida.core.menu.MenuApp;

final class MiniPlayer {
    private final MenuApp app;
    private float[] pillBox;

    MiniPlayer(MenuApp app) {
        this.app = app;
    }

    float[] box() {
        return null;
    }

    static float widthFor(float width, float column) {
        return 0.0f;
    }

    float[] pillBox() {
        return this.pillBox;
    }

    boolean opened() {
        return false;
    }

    float pill(Ds d, float right, float y, float h, float maxW) {
        this.pillBox = null;
        if (maxW < h + 60.0f) {
            return 0.0f;
        }
        float w = Math.min(maxW, 164.0f);
        float x = right - w;
        d.plate(x, y, w, h, 5.0f, -871100659, 0x33FFFFFF, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        d.icon("music", x + 12.0f, y + h / 2.0f - 10.0f, 20.0f, -527894);
        d.textMid("Music platforms", x + 42.0f, y + h / 2.0f, Ds.BOLD, 14.0f, -527894);
        this.pillBox = new float[]{x, y, w, h};
        this.app.hits.add(x, y, w, h, () -> this.app.open(MenuApp.Page.MUSIC));
        return w;
    }

    void render(Ds d, float x, float y, float plateW) {
    }

    boolean press(float x, float y) {
        return false;
    }

    boolean drag(float x) {
        return false;
    }

    boolean release() {
        return false;
    }
}
