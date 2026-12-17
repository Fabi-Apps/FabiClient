/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

import java.util.Objects;
import net.millida.core.hud.visual.menu.MenuVariant;

public final class TitleLayout {
    public static final int LOGO_TOP = 30;
    public static final int LOGO_HEIGHT = 44;
    public static final int ROW_COUNT = 6;
    static final int FOOT = 22;
    public final MenuVariant variant;
    public final boolean fits;
    public final int bigWidth;
    public final int bigHeight;
    public final int square;
    public final int firstX;
    public final int firstY;
    public final int secondX;
    public final int secondY;
    private final int[][] slots;

    private TitleLayout(MenuVariant variant, boolean fits, int firstX, int firstY, int secondY, int[][] slots) {
        this.variant = variant;
        this.fits = fits;
        this.bigWidth = variant.bigWidth;
        Objects.requireNonNull(variant);
        this.bigHeight = 20;
        Objects.requireNonNull(variant);
        this.square = 20;
        this.firstX = firstX;
        this.firstY = firstY;
        this.secondX = firstX;
        this.secondY = secondY;
        this.slots = slots;
    }

    public int slotX(int index) {
        return this.slots[index][0];
    }

    public int slotY(int index) {
        return this.slots[index][1];
    }

    public static TitleLayout of(int width, int height) {
        MenuVariant v = MenuVariant.current();
        Objects.requireNonNull(v);
        Objects.requireNonNull(v);
        int stack = 20 * 2 + 4;
        int n = stack + v.rowAir;
        Objects.requireNonNull(v);
        int n2 = n + 20;
        Objects.requireNonNull(v);
        int blockHeight = n2 + 0;
        int top = 88;
        int first = Math.max(top, height / 4 + 44);
        if (first + blockHeight > height - 22) {
            first = top;
        }
        int left = (width - v.bigWidth) / 2;
        Objects.requireNonNull(v);
        Objects.requireNonNull(v);
        int secondY = first + 20 + 4;
        Objects.requireNonNull(v);
        Objects.requireNonNull(v);
        int rowWidth = 6 * 20 + 5 * 4;
        Objects.requireNonNull(v);
        int rowY = secondY + 20 + v.rowAir;
        int rowX = (width - rowWidth) / 2;
        int[][] slots = new int[6][2];
        for (int i = 0; i < 6; ++i) {
            int[] nArray = slots[i];
            Objects.requireNonNull(v);
            Objects.requireNonNull(v);
            nArray[0] = rowX + i * (20 + 4);
            slots[i][1] = rowY;
        }
        boolean fits = first + blockHeight <= height - 22 && width >= rowWidth + 8;
        return new TitleLayout(v, fits, left, first, secondY, slots);
    }
}

