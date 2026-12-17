/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1303
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.mob.groups.ObjectMobs;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_1303;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={ObjectMobs.class}, remap=false)
public abstract class XpOrbSizeMixin {
    @Unique
    private static final double ANS_MAX = XpOrbSizeMixin.actions$max();

    @Unique
    private static double actions$max() {
        try {
            return Double.parseDouble(System.getProperty("ans.xpOrbMaxSize", "4"));
        }
        catch (NumberFormatException var1) {
            return 4.0;
        }
    }

    @Inject(method={"register"}, at={@At(value="TAIL")})
    private static void actions$xpOrbSize(CallbackInfo var0) {
        MolangQueries.actor("texture_frame_index", var0x -> {
            double d;
            if (var0x instanceof class_1303) {
                class_1303 var1 = (class_1303)var0x;
                d = Math.min((double)var1.method_5920(), ANS_MAX);
            } else {
                d = 0.0;
            }
            return d;
        });
    }
}

