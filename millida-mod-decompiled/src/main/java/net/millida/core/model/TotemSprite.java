/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import net.millida.core.model.SkinShell;

public final class TotemSprite {
    public static final int SIZE = 16;
    private static final int GRID = 64;
    private static final int OPAQUE = -16777216;
    private static final int FRAME_FALLBACK = -9014424;
    private static final int ARM_FALLBACK = -8356492;

    private TotemSprite() {
    }

    public static int[] paint(int width, int height, int[] argb) {
        int armSoft;
        if (argb == null || !SkinShell.fits(width, height) || argb.length < width * height) {
            return null;
        }
        Skin skin = new Skin(width, height, argb);
        int[] out = new int[256];
        int hatTop = TotemSprite.average(skin.hat(1, 0), skin.hat(2, 0), skin.hat(3, 0), skin.hat(4, 0), skin.hat(5, 0), skin.hat(6, 0));
        int hatSide = TotemSprite.average(skin.hat(0, 2), skin.hat(7, 2), skin.hat(0, 3), skin.hat(7, 3), skin.hat(0, 4), skin.hat(7, 4));
        int hair = TotemSprite.average(skin.face(0, 0), skin.face(1, 0), skin.face(6, 0), skin.face(7, 0));
        int frame = hatSide != 0 ? hatSide : (hatTop != 0 ? hatTop : (hair != 0 ? hair : -9014424));
        int frameSoft = hatTop != 0 ? hatTop : frame;
        int frameDark = TotemSprite.scale(frame, 0.7f);
        for (int y = 0; y < 8; ++y) {
            for (int x = 0; x < 8; ++x) {
                TotemSprite.over(out, 4 + x, y, skin.face(x, y));
            }
        }
        TotemSprite.pair(out, 3, 2, frameSoft, frameSoft);
        TotemSprite.pair(out, 3, 3, frame, frame);
        TotemSprite.pair(out, 2, 4, frame, frameSoft);
        TotemSprite.pair(out, 3, 4, frameDark, frameDark);
        TotemSprite.pair(out, 2, 5, frameSoft, frame);
        TotemSprite.pair(out, 3, 5, frameDark, frameDark);
        TotemSprite.pair(out, 2, 6, frameSoft, frameSoft);
        TotemSprite.pair(out, 3, 6, frameDark, frameDark);
        TotemSprite.pair(out, 3, 7, frameSoft, frameSoft);
        int arm = TotemSprite.average(skin.rightArm(1, 1), skin.rightArm(2, 1), skin.rightArm(1, 2), skin.rightArm(2, 2), skin.leftArm(1, 1), skin.leftArm(2, 1));
        if (arm == 0) {
            arm = -8356492;
        }
        if ((armSoft = TotemSprite.average(skin.rightArm(0, 1), skin.rightArm(3, 1), skin.leftArm(0, 1), skin.leftArm(3, 1))) == 0) {
            armSoft = arm;
        }
        int armBright = TotemSprite.scale(arm, 1.2f);
        TotemSprite.pair(out, 2, 8, armSoft, armSoft);
        TotemSprite.pair(out, 3, 8, arm, arm);
        TotemSprite.pair(out, 2, 9, arm, arm);
        TotemSprite.pair(out, 3, 9, armBright, armBright);
        TotemSprite.pair(out, 3, 10, armSoft, armSoft);
        for (int y = 0; y < 6; ++y) {
            for (int x = 0; x < 4; ++x) {
                TotemSprite.over(out, 6 + x, 8 + y, skin.torso(2 + x, 1 + y * 3 / 2));
            }
        }
        for (int x = 0; x < 4; ++x) {
            TotemSprite.over(out, 6 + x, 13, skin.torso(2 + x, 10));
        }
        int[] armRows = new int[]{2, 4, 6, 8, 10, 11};
        for (int i = 0; i < armRows.length; ++i) {
            int y = 8 + i;
            TotemSprite.set(out, 4, y, skin.rightArm(2, armRows[i]));
            TotemSprite.set(out, 5, y, skin.rightArm(3, armRows[i]));
            TotemSprite.set(out, 10, y, skin.leftArm(0, armRows[i]));
            TotemSprite.set(out, 11, y, skin.leftArm(1, armRows[i]));
        }
        TotemSprite.set(out, 5, 14, skin.rightLeg(1, 2));
        TotemSprite.set(out, 6, 14, skin.rightLeg(2, 4));
        TotemSprite.set(out, 7, 14, skin.rightLeg(3, 6));
        TotemSprite.set(out, 8, 14, skin.leftLeg(0, 6));
        TotemSprite.set(out, 9, 14, skin.leftLeg(1, 4));
        TotemSprite.set(out, 10, 14, skin.leftLeg(2, 2));
        TotemSprite.set(out, 6, 15, skin.rightLeg(1, 10));
        TotemSprite.set(out, 7, 15, skin.rightLeg(2, 11));
        TotemSprite.set(out, 8, 15, skin.leftLeg(1, 11));
        TotemSprite.set(out, 9, 15, skin.leftLeg(2, 10));
        return out;
    }

    private static void pair(int[] out, int x, int y, int left, int right) {
        TotemSprite.set(out, x, y, left);
        TotemSprite.set(out, 15 - x, y, right);
    }

    private static void set(int[] out, int x, int y, int color) {
        out[y * 16 + x] = color;
    }

    private static void over(int[] out, int x, int y, int top) {
        out[y * 16 + x] = TotemSprite.blend(out[y * 16 + x], top);
    }

    static int blend(int base, int top) {
        int alpha = top >>> 24;
        if (alpha == 0) {
            return base;
        }
        if (alpha == 255 || base >>> 24 == 0) {
            return top;
        }
        float share = (float)alpha / 255.0f;
        int out = Math.max(alpha, base >>> 24) << 24;
        for (int shift = 0; shift <= 16; shift += 8) {
            int mixed = Math.round((float)(top >> shift & 0xFF) * share + (float)(base >> shift & 0xFF) * (1.0f - share));
            out |= mixed << shift;
        }
        return out;
    }

    static int average(int ... pixels) {
        int red = 0;
        int green = 0;
        int blue = 0;
        int count = 0;
        for (int pixel : pixels) {
            if (pixel >>> 24 == 0) continue;
            red += pixel >> 16 & 0xFF;
            green += pixel >> 8 & 0xFF;
            blue += pixel & 0xFF;
            ++count;
        }
        if (count == 0) {
            return 0;
        }
        return 0xFF000000 | Math.round((float)red / (float)count) << 16 | Math.round((float)green / (float)count) << 8 | Math.round((float)blue / (float)count);
    }

    static int scale(int color, float factor) {
        int out = color & 0xFF000000;
        for (int shift = 0; shift <= 16; shift += 8) {
            out |= Math.max(0, Math.min(255, Math.round((float)(color >> shift & 0xFF) * factor))) << shift;
        }
        return out;
    }

    private static final class Skin {
        private final int width;
        private final int[] argb;
        private final int cell;
        private final boolean old;

        Skin(int width, int height, int[] argb) {
            this.width = width;
            this.argb = argb;
            this.cell = width / 64;
            this.old = height * 2 == width;
        }

        private int at(int x, int y) {
            if (x < 0 || y < 0 || x >= 64 || y >= (this.old ? 32 : 64)) {
                return 0;
            }
            return this.argb[(y * this.cell + this.cell / 2) * this.width + x * this.cell + this.cell / 2];
        }

        private int layered(int x, int y, int outerX, int outerY) {
            return this.old ? this.at(x, y) : TotemSprite.blend(this.at(x, y), this.at(outerX, outerY));
        }

        int hat(int x, int y) {
            return this.at(40 + x, 8 + y);
        }

        int face(int x, int y) {
            return TotemSprite.blend(this.at(8 + x, 8 + y), this.hat(x, y));
        }

        int torso(int x, int y) {
            return this.layered(20 + x, 20 + y, 20 + x, 36 + y);
        }

        int rightArm(int x, int y) {
            return this.layered(44 + x, 20 + y, 44 + x, 36 + y);
        }

        int leftArm(int x, int y) {
            return this.old ? this.at(47 - x, 20 + y) : TotemSprite.blend(this.at(36 + x, 52 + y), this.at(52 + x, 52 + y));
        }

        int rightLeg(int x, int y) {
            return this.layered(4 + x, 20 + y, 4 + x, 36 + y);
        }

        int leftLeg(int x, int y) {
            return this.old ? this.at(7 - x, 20 + y) : TotemSprite.blend(this.at(20 + x, 52 + y), this.at(4 + x, 52 + y));
        }
    }
}

