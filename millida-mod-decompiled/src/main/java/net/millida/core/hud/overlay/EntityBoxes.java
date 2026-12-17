/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

public interface EntityBoxes {
    public static final int PLAYER = 0;
    public static final int MOB = 1;
    public static final int ITEM = 2;
    public static final int PROJECTILE = 3;
    public static final int OTHER = 4;

    public void each(float var1, Visitor var2);

    default public void eachLiving(float partial, LivingVisitor visitor) {
    }

    public static interface Visitor {
        public void box(int var1, boolean var2, boolean var3, double var4, double var6, double var8, double var10, double var12, double var14);
    }

    public static interface LivingVisitor {
        public void living(int var1, boolean var2, boolean var3, boolean var4, boolean var5, float var6, float var7, float var8, double var9, double var11, double var13, float var15);
    }
}

