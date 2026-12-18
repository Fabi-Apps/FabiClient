/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.ui;

import java.util.UUID;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.view.MenuPanel;
import net.millida.core.hud.view.WardrobeLook;
import net.millida.mod.Millida;
import net.millida.mod.ui.Paint;
import net.millida.mod.ui.WardrobeView;

abstract class EmbeddedWardrobe
implements MenuPanel {
    private WardrobeView view;
    private int left;
    private int top;
    private int width;
    private int height;
    private int scale = 1;

    EmbeddedWardrobe() {
    }

    protected abstract UUID owner();

    protected String ownerName() {
        return null;
    }

    protected abstract int screenHeight();

    protected abstract void figure(WardrobeView var1, int[] var2, int[] var3, int var4, int var5);

    protected void prepare(WardrobeView view) {
    }

    private WardrobeView view() {
        if (this.view == null) {
            WardrobeView made = new WardrobeView(Millida.wardrobe());
            made.embedded(true);
            this.prepare(made);
            made.wardrobe().bind(this.owner(), this.ownerName());
            this.view = made;
        }
        return this.view;
    }

    @Override
    public void render(HudCanvas canvas, int x, int y, int w, int h, int mouseX, int mouseY, long now) {
        if (!(canvas instanceof Paint) || w <= 0 || h <= 0 || !Millida.started()) {
            return;
        }
        Paint paint = (Paint)canvas;
        this.scale = Math.max(1, paint.guiScale());
        this.left = x;
        this.top = y;
        this.width = w;
        this.height = h;
        WardrobeView current = this.view();
        canvas.clip(x, y, x + w, y + h);
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(1.0f / (float)this.scale);
        current.render(paint, w * this.scale, h * this.scale, this.real(mouseX - x), this.real(mouseY - y), WardrobeLook.unit(w, this.scale));
        canvas.pop();
        canvas.unclip();
        int[] stage = current.stage();
        if (stage == null) {
            return;
        }
        int[] screen = new int[]{x * this.scale + stage[0], y * this.scale + stage[1], x * this.scale + stage[2], y * this.scale + stage[3]};
        int[] gui = new int[]{(int)Math.ceil((double)screen[0] / (double)this.scale), (int)Math.ceil((double)screen[1] / (double)this.scale), (int)Math.floor((double)screen[2] / (double)this.scale), (int)Math.floor((double)screen[3] / (double)this.scale)};
        this.figure(current, gui, screen, mouseX, mouseY);
    }

    private int real(int gui) {
        return gui * this.scale;
    }

    private boolean inside(int x, int y) {
        return x >= this.left && x < this.left + this.width && y >= this.top && y < this.top + this.height;
    }

    @Override
    public boolean click(int x, int y, int button) {
        return this.view != null && this.inside(x, y) && this.view.click(this.real(x - this.left), this.real(y - this.top));
    }

    @Override
    public boolean drag(int x, int y) {
        return this.view != null && this.view.drag(this.real(x - this.left), this.real(y - this.top));
    }

    @Override
    public void release() {
        if (this.view != null) {
            this.view.release();
        }
    }

    @Override
    public boolean scroll(int x, int y, double amount) {
        if (this.view == null || !this.inside(x, y)) {
            return false;
        }
        this.view.scroll(this.real(x - this.left), this.real(y - this.top), amount);
        return true;
    }

    @Override
    public boolean type(char character) {
        return this.view != null && this.view.type(character);
    }

    @Override
    public boolean backspace() {
        return this.view != null && this.view.backspace();
    }

    @Override
    public boolean enter() {
        return this.view != null && this.view.enter();
    }

    @Override
    public boolean typing() {
        return this.view != null && this.view.typing();
    }

    @Override
    public String query() {
        return this.view == null ? null : this.view.query();
    }

    @Override
    public void focusSearch() {
        if (this.view != null) {
            this.view.focusSearch();
        }
    }

    @Override
    public boolean escape() {
        return this.view != null && this.view.escape();
    }

    @Override
    public void hidden() {
        WardrobeView current = this.view;
        this.view = null;
        if (current != null) {
            current.close();
        }
    }
}

