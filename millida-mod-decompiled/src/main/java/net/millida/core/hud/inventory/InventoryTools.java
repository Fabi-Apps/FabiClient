/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.SdlKeys;
import net.millida.core.hud.inventory.ClickQueue;
import net.millida.core.hud.inventory.InventorySorter;
import net.millida.core.hud.inventory.SlotSweep;
import net.millida.core.hud.inventory.SlotView;

public final class InventoryTools {
    public static final String SPREAD = "spread";
    public static final String MOVE = "move";
    public static final String WHEEL = "wheel";
    public static final String PAUSE = "pause";
    public static final String KEY_OPTION = "key";
    public static final String BUTTON = "button";
    public static final int KEY_R = 82;
    public static final int BUTTON_SIZE = 10;
    public static final int BUTTON_LIFT = 14;
    static final int FILL = -14999780;
    static final int EDGE = -6250336;
    static final int BAR = -2039584;
    private static final ClickQueue QUEUE = new ClickQueue();
    private static final SlotSweep SWEEP = new SlotSweep();
    private static int menu = Integer.MIN_VALUE;

    private InventoryTools() {
    }

    private static ModuleState sweep() {
        return HudHooks.active("slot_sweep") ? HudHooks.state("slot_sweep") : null;
    }

    private static ModuleState sort() {
        return HudHooks.active("inventory_sort") ? HudHooks.state("inventory_sort") : null;
    }

    public static boolean wanted() {
        return InventoryTools.sweep() != null || InventoryTools.sort() != null || !QUEUE.isEmpty();
    }

    public static void frame(int menuId) {
        if (menuId != menu) {
            menu = menuId;
            InventoryTools.reset();
        }
    }

    public static void reset() {
        QUEUE.clear();
        SWEEP.release();
    }

    public static int pause() {
        int gap = 100;
        ModuleState sweep = InventoryTools.sweep();
        ModuleState sort = InventoryTools.sort();
        if (sweep != null || sort != null) {
            gap = 80;
            if (sweep != null) {
                gap = Math.max(gap, sweep.integer(PAUSE));
            }
            if (sort != null) {
                gap = Math.max(gap, sort.integer(PAUSE));
            }
        }
        return gap;
    }

    public static ClickQueue.Click next(long nowMs) {
        return QUEUE.poll(nowMs, InventoryTools.pause());
    }

    public static void skipped(ClickQueue.Click click) {
        QUEUE.abandon(click.group);
    }

    public static boolean press(SlotView view, int hovered, int button, boolean shift) {
        ModuleState sweep = InventoryTools.sweep();
        if (sweep == null) {
            SWEEP.release();
            return false;
        }
        return SWEEP.press(view, hovered, button, shift, sweep.bool(SPREAD), sweep.bool(MOVE), QUEUE);
    }

    public static void drag(SlotView view, int hovered) {
        if (InventoryTools.sweep() == null) {
            SWEEP.release();
            return;
        }
        SWEEP.enter(view, hovered, QUEUE);
    }

    public static boolean release() {
        boolean was = SWEEP.mode() == SlotSweep.Mode.SPREAD;
        SWEEP.release();
        return was;
    }

    public static boolean scroll(SlotView view, int hovered, double notches) {
        ModuleState sweep = InventoryTools.sweep();
        return sweep != null && sweep.bool(WHEEL) && SWEEP.scroll(view, hovered, notches, QUEUE);
    }

    static int trigger(ModuleState state) {
        String binding = state.text(KEY_OPTION);
        if (KeyBinding.valid(binding) && "glfw".equals(KeyBinding.space(binding))) {
            return KeyBinding.code(binding);
        }
        return 82;
    }

    public static boolean key(SlotView view, int hovered, int key, int mods) {
        ModuleState state = InventoryTools.sort();
        if (state == null || mods != 0 || SdlKeys.fromGame(key) != InventoryTools.trigger(state)) {
            return false;
        }
        return InventoryTools.sortAt(view, hovered);
    }

    public static boolean sortAt(SlotView view, int anchor) {
        if (InventoryTools.sort() == null || !QUEUE.isEmpty()) {
            return false;
        }
        int[] region = view.region(anchor);
        if (region == null || region.length < 2) {
            return false;
        }
        int[] plan = InventorySorter.plan(view, region);
        if (plan == null) {
            return true;
        }
        int group = QUEUE.group();
        for (int slot : plan) {
            if (QUEUE.push(slot, 0, 0, 0, group)) continue;
            QUEUE.abandon(group);
            return true;
        }
        return true;
    }

    public static boolean clickButton(SlotView view, int left, int top, double x, double y, int button) {
        if (button != 0 || InventoryTools.sort() == null || !InventoryTools.sort().bool(BUTTON)) {
            return false;
        }
        for (int anchor : InventoryTools.anchors(view)) {
            int[] at = InventoryTools.place(view, anchor);
            if (at == null || !InventoryTools.hit(left + at[0], top + at[1], x, y)) continue;
            InventoryTools.sortAt(view, anchor);
            return true;
        }
        return false;
    }

    static int[] anchors(SlotView view) {
        int[] nArray;
        int container = -1;
        int own = -1;
        for (int i = 0; i < view.size(); ++i) {
            int[] region = view.region(i);
            if (region == null || region.length < 2) continue;
            if (view.own(i) && own < 0) {
                own = i;
                continue;
            }
            if (view.own(i) || container >= 0) continue;
            container = i;
        }
        if (container >= 0 && own >= 0) {
            return new int[]{container, own};
        }
        if (container >= 0) {
            int[] nArray2 = new int[1];
            nArray = nArray2;
            nArray2[0] = container;
        } else if (own >= 0) {
            int[] nArray3 = new int[1];
            nArray = nArray3;
            nArray3[0] = own;
        } else {
            nArray = new int[]{};
        }
        return nArray;
    }

    static int[] place(SlotView view, int anchor) {
        int[] region = view.region(anchor);
        return region == null || region.length < 2 ? null : view.buttonAt(region);
    }

    private static boolean hit(int x, int y, double mouseX, double mouseY) {
        return mouseX >= (double)x && mouseX < (double)(x + 10) && mouseY >= (double)y && mouseY < (double)(y + 10);
    }

    public static void paint(HudCanvas canvas, SlotView view, int left, int top, double mouseX, double mouseY, boolean busy) {
        ModuleState state = InventoryTools.sort();
        if (state == null || !state.bool(BUTTON)) {
            return;
        }
        for (int anchor : InventoryTools.anchors(view)) {
            int y;
            int x;
            int[] at = InventoryTools.place(view, anchor);
            if (at == null) continue;
            boolean over = InventoryTools.hit(x = left + at[0], y = top + at[1], mouseX, mouseY);
            canvas.fill(x, y, x + 10, y + 10, over ? -10566067 : -6250336);
            canvas.fill(x + 1, y + 1, x + 10 - 1, y + 10 - 1, -14999780);
            int bar = busy ? -6250336 : -2039584;
            canvas.fill(x + 2, y + 2, x + 8, y + 3, bar);
            canvas.fill(x + 2, y + 4, x + 6, y + 5, bar);
            canvas.fill(x + 2, y + 6, x + 4, y + 7, bar);
        }
    }

    public static boolean busy() {
        return !QUEUE.isEmpty();
    }
}

