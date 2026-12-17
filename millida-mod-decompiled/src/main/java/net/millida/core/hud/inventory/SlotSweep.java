/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import net.millida.core.hud.inventory.ClickQueue;
import net.millida.core.hud.inventory.SlotView;

public final class SlotSweep {
    static final int BUSY = 2;
    static final int MAX_SLOTS = 256;
    private final boolean[] visited = new boolean[256];
    private Mode mode = Mode.NONE;
    private int handLeft;

    public Mode mode() {
        return this.mode;
    }

    public void release() {
        if (this.mode != Mode.NONE) {
            for (int i = 0; i < 256; ++i) {
                this.visited[i] = false;
            }
        }
        this.mode = Mode.NONE;
        this.handLeft = 0;
    }

    public boolean press(SlotView view, int slot, int button, boolean shift, boolean spread, boolean move, ClickQueue queue) {
        this.release();
        if (slot < 0 || slot >= 256 || slot >= view.size()) {
            return false;
        }
        if (button == 1 && !shift && spread && view.handCount() > 0 && view.acceptsHand(slot) && SlotSweep.roomFor(view, slot)) {
            this.mode = Mode.SPREAD;
            this.handLeft = view.handCount();
            this.visited[slot] = true;
            this.lay(slot, queue);
            return true;
        }
        if (button == 0 && shift && move && view.handCount() == 0 && !view.empty(slot) && view.takes(slot)) {
            this.mode = Mode.MOVE;
            this.visited[slot] = true;
            return false;
        }
        return false;
    }

    public void enter(SlotView view, int slot, ClickQueue queue) {
        if (this.mode == Mode.NONE || slot < 0 || slot >= 256 || slot >= view.size() || this.visited[slot]) {
            return;
        }
        this.visited[slot] = true;
        if (this.mode == Mode.SPREAD) {
            if (this.handLeft > 0 && view.acceptsHand(slot) && SlotSweep.roomFor(view, slot)) {
                this.lay(slot, queue);
            }
        } else if (!view.empty(slot) && view.takes(slot)) {
            queue.push(slot, 0, 1);
        }
    }

    private void lay(int slot, ClickQueue queue) {
        if (queue.push(slot, 1, 0, 1, 0)) {
            --this.handLeft;
        }
    }

    private static boolean roomFor(SlotView view, int slot) {
        if (view.empty(slot)) {
            return true;
        }
        return view.kind(slot).equals(view.handKind()) && view.count(slot) < view.limit(slot);
    }

    public boolean scroll(SlotView view, int slot, double notches, ClickQueue queue) {
        if (slot < 0 || slot >= view.size() || notches == 0.0 || view.handCount() > 0 || view.empty(slot) || !view.takes(slot)) {
            return false;
        }
        if (queue.size() > 2) {
            return true;
        }
        if (notches > 0.0) {
            int to = SlotSweep.target(view, slot);
            if (to >= 0) {
                SlotSweep.carryOne(view, slot, to, queue);
            }
        } else {
            int from = SlotSweep.source(view, slot);
            if (from >= 0) {
                SlotSweep.carryOne(view, from, slot, queue);
            }
        }
        return true;
    }

    private static int target(SlotView view, int from) {
        boolean side = view.own(from);
        int gap = -1;
        for (int i = 0; i < view.size(); ++i) {
            if (view.own(i) == side || !view.accepts(i, from)) continue;
            if (view.empty(i)) {
                if (gap >= 0) continue;
                gap = i;
                continue;
            }
            if (!view.kind(i).equals(view.kind(from)) || view.count(i) >= view.limit(i)) continue;
            return i;
        }
        return gap;
    }

    private static int source(SlotView view, int slot) {
        boolean side = view.own(slot);
        if (view.count(slot) >= view.limit(slot)) {
            return -1;
        }
        int best = -1;
        for (int i = 0; i < view.size(); ++i) {
            if (view.own(i) == side || view.empty(i) || !view.takes(i) || !view.kind(i).equals(view.kind(slot)) || !view.accepts(slot, i) || best >= 0 && view.count(i) >= view.count(best)) continue;
            best = i;
        }
        return best;
    }

    private static void carryOne(SlotView view, int from, int to, ClickQueue queue) {
        int group = queue.group();
        queue.push(from, 0, 0, 2, group);
        queue.push(to, 1, 0, 1, group);
        if (view.count(from) > 1) {
            queue.push(from, 0, 0, 1, group);
        }
    }

    public static enum Mode {
        NONE,
        SPREAD,
        MOVE;

    }
}

