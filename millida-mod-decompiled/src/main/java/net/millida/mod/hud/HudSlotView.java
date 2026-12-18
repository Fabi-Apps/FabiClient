/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1263
 *  net.minecraft.class_1657
 *  net.minecraft.class_1661
 *  net.minecraft.class_1703
 *  net.minecraft.class_1707
 *  net.minecraft.class_1723
 *  net.minecraft.class_1733
 *  net.minecraft.class_1734
 *  net.minecraft.class_1735
 *  net.minecraft.class_1747
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_465
 *  net.minecraft.class_746
 *  net.minecraft.class_7923
 *  net.minecraft.class_9334
 */
package net.millida.mod.hud;

import java.util.ArrayList;
import net.millida.core.hud.inventory.SlotView;
import net.minecraft.class_1263;
import net.minecraft.class_1657;
import net.minecraft.class_1661;
import net.minecraft.class_1703;
import net.minecraft.class_1707;
import net.minecraft.class_1723;
import net.minecraft.class_1733;
import net.minecraft.class_1734;
import net.minecraft.class_1735;
import net.minecraft.class_1747;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_465;
import net.minecraft.class_746;
import net.minecraft.class_7923;
import net.minecraft.class_9334;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudSlotView
implements SlotView {
    private static final int MAIN_FROM = 9;
    private static final int MAIN_TO = 35;
    private static final int SLOT = 16;
    private static final int[] NONE = new int[0];
    private final class_1703 menu;
    private final class_1657 player;
    private final int left;
    private final int top;

    private HudSlotView(class_1703 menu, class_1657 player, int left, int top) {
        this.menu = menu;
        this.player = player;
        this.left = left;
        this.top = top;
    }

    public static HudSlotView of(class_465<?> screen, int left, int top) {
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        if (player == null || client.field_1761 == null || screen.method_17577() == null || player.field_7512 != screen.method_17577()) {
            return null;
        }
        return new HudSlotView(screen.method_17577(), (class_1657)player, left, top);
    }

    public int slotAt(double x, double y) {
        for (int i = 0; i < this.menu.field_7761.size(); ++i) {
            class_1735 slot = (class_1735)this.menu.field_7761.get(i);
            double dx = x - (double)(this.left + slot.field_7873);
            double dy = y - (double)(this.top + slot.field_7872);
            if (!slot.method_7682() || !(dx >= 0.0) || !(dx < 16.0) || !(dy >= 0.0) || !(dy < 16.0)) continue;
            return i;
        }
        return -1;
    }

    public boolean holding() {
        return !this.menu.method_34255().method_7960();
    }

    public int containerId() {
        return this.menu.field_7763;
    }

    private class_1735 slot(int index) {
        return (class_1735)this.menu.field_7761.get(index);
    }

    private class_1799 stack(int index) {
        return this.slot(index).method_7677();
    }

    @Override
    public int size() {
        return this.menu.field_7761.size();
    }

    @Override
    public boolean own(int index) {
        return this.slot((int)index).field_7871 instanceof class_1661;
    }

    @Override
    public boolean empty(int index) {
        return this.stack(index).method_7960();
    }

    @Override
    public int count(int index) {
        return this.stack(index).method_7947();
    }

    @Override
    public int limit(int index) {
        class_1799 stack = this.stack(index);
        return stack.method_7960() ? 0 : Math.min(stack.method_7914(), this.slot(index).method_7676(stack));
    }

    @Override
    public String kind(int index) {
        class_1799 stack = this.stack(index);
        return stack.method_7960() ? "" : this.id(index) + "#" + class_1799.method_57355((class_1799)stack);
    }

    @Override
    public String id(int index) {
        class_1799 stack = this.stack(index);
        return stack.method_7960() ? "" : class_7923.field_41178.method_10221((class_1792)((Object)stack.method_7909())).toString();
    }

    @Override
    public String label(int index) {
        class_1799 stack = this.stack(index);
        return stack.method_7960() ? "" : stack.method_7964().getString();
    }

    @Override
    public int traits(int index) {
        class_1799 stack = this.stack(index);
        if (stack.method_7960()) {
            return 0;
        }
        return (stack.method_7909() instanceof class_1747 ? 1 : 0) | (stack.method_57826(class_9334.field_50075) ? 2 : 0) | (stack.method_7963() ? 4 : 0);
    }

    @Override
    public boolean takes(int index) {
        class_1735 slot = this.slot(index);
        class_1799 stack = slot.method_7677();
        return slot.method_7682() && !(slot instanceof class_1734) && slot.method_7674(this.player) && (stack.method_7960() || slot.method_7680(stack));
    }

    @Override
    public boolean accepts(int index, int from) {
        class_1735 slot = this.slot(index);
        return slot.method_7682() && !(slot instanceof class_1734) && slot.method_7680(this.stack(from));
    }

    @Override
    public int handCount() {
        return this.menu.method_34255().method_7947();
    }

    @Override
    public String handKind() {
        class_1799 carried = this.menu.method_34255();
        return carried.method_7960() ? "" : String.valueOf(class_7923.field_41178.method_10221((class_1792)((Object)carried.method_7909()))) + "#" + class_1799.method_57355((class_1799)carried);
    }

    @Override
    public boolean acceptsHand(int index) {
        class_1735 slot = this.slot(index);
        return slot.method_7682() && !(slot instanceof class_1734) && slot.method_7680(this.menu.method_34255());
    }

    private boolean sortable() {
        return !this.player.method_7325() && (this.menu instanceof class_1707 || this.menu instanceof class_1733 || this.menu instanceof class_1723);
    }

    @Override
    public int[] region(int anchor) {
        boolean mine;
        class_1263 container;
        if (!this.sortable()) {
            return NONE;
        }
        class_1263 class_12632 = container = anchor >= 0 && anchor < this.size() ? this.slot((int)anchor).field_7871 : null;
        if (container == null) {
            for (class_1735 slot : this.menu.field_7761) {
                if (slot.field_7871 instanceof class_1661 || this.menu instanceof class_1723) continue;
                container = slot.field_7871;
                break;
            }
        }
        if (container == null) {
            container = this.player.method_31548();
        }
        if ((mine = container instanceof class_1661) ? this.player.method_68878() : this.menu instanceof class_1723) {
            return NONE;
        }
        ArrayList<Integer> run = new ArrayList<Integer>();
        for (int i = 0; i < this.size(); ++i) {
            class_1735 slot = this.slot(i);
            if (slot.field_7871 != container) continue;
            int at = slot.method_34266();
            if (mine && (at < 9 || at > 35)) continue;
            run.add(i);
        }
        int[] out = new int[run.size()];
        for (int i = 0; i < out.length; ++i) {
            out[i] = (Integer)run.get(i);
        }
        return out;
    }

    @Override
    public int[] buttonAt(int[] region) {
        int right = Integer.MIN_VALUE;
        int topRow = Integer.MAX_VALUE;
        for (int index : region) {
            class_1735 slot = this.slot(index);
            right = Math.max(right, slot.field_7873 + 16);
            topRow = Math.min(topRow, slot.field_7872);
        }
        return new int[]{right - 10, topRow - 14};
    }
}

