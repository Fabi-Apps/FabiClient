/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

final class DragScroll {
    static final int PASS = -1;
    static final int THRESHOLD = 6;
    private final Area area;
    private Press held;
    private int heldButton;
    private boolean scrolling;
    private int step;
    private int startX;
    private int startY;
    private int lastY;
    private int carry;

    DragScroll(Area area) {
        this.area = area;
    }

    boolean press(int x, int y, int button, Press press) {
        int notch;
        this.reset();
        int n = notch = button == 0 ? this.area.step(x, y) : 0;
        if (notch <= 0) {
            return press.run(x, y, button);
        }
        this.held = press;
        this.heldButton = button;
        this.step = notch;
        this.startX = x;
        this.startY = y;
        this.lastY = y;
        return true;
    }

    boolean drag(int x, int y) {
        if (this.held == null && !this.scrolling) {
            return false;
        }
        if (!this.scrolling) {
            int dx = x - this.startX;
            int dy = y - this.startY;
            if (Math.max(Math.abs(dx), Math.abs(dy)) < 6) {
                return true;
            }
            if (Math.abs(dx) > Math.abs(dy)) {
                this.fire();
                return false;
            }
            this.held = null;
            this.scrolling = true;
            this.lastY = this.startY;
        }
        this.carry += y - this.lastY;
        this.lastY = y;
        while (Math.abs(this.carry) >= this.step) {
            int sign = this.carry > 0 ? 1 : -1;
            this.area.turn(this.startX, this.startY, sign);
            this.carry -= sign * this.step;
        }
        return true;
    }

    void release() {
        if (this.held != null) {
            this.fire();
        }
        this.reset();
    }

    private void fire() {
        Press press = this.held;
        this.held = null;
        press.run(this.startX, this.startY, this.heldButton);
    }

    private void reset() {
        this.held = null;
        this.scrolling = false;
        this.carry = 0;
    }

    static interface Area {
        public int step(int var1, int var2);

        public void turn(int var1, int var2, double var3);
    }

    static interface Press {
        public boolean run(int var1, int var2, int var3);
    }
}

