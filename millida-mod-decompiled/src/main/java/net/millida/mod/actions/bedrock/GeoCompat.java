/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  software.bernie.geckolib.animation.state.AnimationPoint
 */
package net.millida.mod.actions.bedrock;

import net.millida.mod.actions.compat.Gfx;
import software.bernie.geckolib.animation.state.AnimationPoint;

public final class GeoCompat {
    private GeoCompat() {
    }

    public static AnimationPoint next(AnimationPoint var0, double var1) {
        return Gfx.nextPoint(var0, var1);
    }
}

