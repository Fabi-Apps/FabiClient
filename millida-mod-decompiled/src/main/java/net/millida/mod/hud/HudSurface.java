/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1922
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.scan.SurfaceProbe;
import net.minecraft.class_1922;
import net.minecraft.class_2338;
import net.minecraft.class_310;
import net.minecraft.class_638;

final class HudSurface
implements SurfaceProbe {
    private final class_2338.class_2339 at = new class_2338.class_2339();

    HudSurface() {
    }

    @Override
    public int surface(int x, int z, int fromY, int toY) {
        class_638 level = class_310.method_1551().field_1687;
        if (level == null) {
            return -2147483647;
        }
        boolean above = this.solid(level, x, fromY + 1, z);
        for (int y = fromY; y >= toY; --y) {
            boolean here = this.solid(level, x, y, z);
            if (here && !above) {
                return y;
            }
            above = here;
        }
        return -2147483647;
    }

    private boolean solid(class_638 level, int x, int y, int z) {
        this.at.method_10103(x, y, z);
        return !level.method_8320((class_2338)this.at).method_26220((class_1922)level, (class_2338)this.at).method_1110();
    }
}

