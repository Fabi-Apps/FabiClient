/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;

public final class NewItemMarks {
    public static final int SLOTS = 36;
    public static final String CLEAR_OPTION = "clear";
    public static final String COLOR_OPTION = "color";
    public static final String CLEAR_ON_CLOSE = "close";
    static final int HOTBAR = 9;
    static final int MARK = 5;
    static final double PULSE_MILLIS = 320.0;
    private final String[] ids = new String[36];
    private final int[] counts = new int[36];
    private final boolean[] marked = new boolean[36];
    private final boolean[] gained = new boolean[36];
    private final Map<String, Integer> totals = new HashMap<String, Integer>();
    private boolean primed;
    private boolean viewing;

    public synchronized void tick(HudSnapshot game, boolean clearOnClose) {
        boolean refill;
        if (!game.inWorld) {
            this.reset();
            return;
        }
        if (this.viewing && !game.screenOpen) {
            this.viewing = false;
            if (clearOnClose) {
                this.clearMarks();
            }
        }
        int gains = 0;
        for (int slot = 0; slot < 36; ++slot) {
            boolean same;
            HudSnapshot.Item item = slot < 9 ? game.hotbar[slot] : game.storage[slot - 9];
            String id = item == null ? null : item.id;
            int count = item == null ? 0 : item.count;
            boolean bl = same = id != null && id.equals(this.ids[slot]);
            if (this.marked[slot] && !same) {
                this.marked[slot] = false;
            }
            boolean bl2 = this.gained[slot] = this.primed && id != null && (!same || count > this.counts[slot]) && game.counted(id) > this.total(id);
            if (this.gained[slot]) {
                ++gains;
            }
            this.ids[slot] = id;
            this.counts[slot] = count;
        }
        boolean bl = refill = this.totals.isEmpty() && gains > 1;
        if (!game.screenOpen && !refill) {
            for (int slot = 0; slot < 36; ++slot) {
                if (!this.gained[slot]) continue;
                this.marked[slot] = true;
            }
        }
        this.totals.clear();
        this.totals.putAll(game.inventory);
        this.primed = true;
    }

    private int total(String id) {
        Integer known = this.totals.get(id);
        return known == null ? 0 : known;
    }

    public synchronized void reset() {
        this.primed = false;
        this.viewing = false;
        this.totals.clear();
        for (int slot = 0; slot < 36; ++slot) {
            this.ids[slot] = null;
            this.counts[slot] = 0;
            this.marked[slot] = false;
        }
    }

    private void clearMarks() {
        for (int slot = 0; slot < 36; ++slot) {
            this.marked[slot] = false;
        }
    }

    public synchronized boolean marked(int slot) {
        return slot >= 0 && slot < 36 && this.marked[slot];
    }

    public synchronized boolean view(int slot, boolean hovered, boolean clearOnHover) {
        this.viewing = true;
        if (!this.marked(slot)) {
            return false;
        }
        if (hovered && clearOnHover) {
            this.marked[slot] = false;
            return false;
        }
        return true;
    }

    public static boolean clearsOnClose(ModuleState state) {
        return state != null && CLEAR_ON_CLOSE.equals(state.text(CLEAR_OPTION));
    }

    public static boolean shows(int slot, boolean hovered) {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.active("new_item_mark")) {
            return false;
        }
        return hud.marks().view(slot, hovered, !NewItemMarks.clearsOnClose(hud.state("new_item_mark")));
    }

    public static void paint(HudCanvas canvas, int x, int y, long now) {
        ModuleState state = HudHooks.state("new_item_mark");
        if (state == null) {
            return;
        }
        NewItemMarks.paint(canvas, x, y, state.integer(COLOR_OPTION), now);
    }

    public static void paint(HudCanvas canvas, int x, int y, int argb, long now) {
        float pulse = 0.7f + 0.3f * (float)Math.abs(Math.cos((double)now / 320.0));
        int alpha = Math.round((float)(argb >>> 24) * pulse);
        int color = alpha << 24 | argb & 0xFFFFFF;
        for (int row = 0; row < 5; ++row) {
            canvas.fill(x, y + row, x + 5 - row, y + row + 1, color);
        }
    }
}

