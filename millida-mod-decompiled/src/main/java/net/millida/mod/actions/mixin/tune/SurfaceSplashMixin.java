/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_243
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.particle.ActionsSplash;
import net.millida.mod.actions.tune.WaterNear;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1297.class})
public abstract class SurfaceSplashMixin {
    @Unique
    private static boolean actions$logged;
    @Unique
    private static final boolean ANS_ON;

    @Inject(method={"method_5670"}, at={@At(value="TAIL")}, require=0)
    private void actions$surface(CallbackInfo var1) {
        class_1297 var2 = (class_1297)(Object)this;
        if (ANS_ON && ActionsSwitch.live() && var2 instanceof class_1657 && var2.method_73183().method_8608() && !var2.method_7325() && !var2.method_5869() && WaterNear.touching(var2) && var2.method_5799()) {
            class_243 var3 = var2.method_18798();
            double var4 = var3.method_37267();
            double var6 = Math.abs(var2.method_23318() - var2.field_6036);
            boolean var8 = var4 >= 0.02 || var6 >= 0.02;
            if (var2.field_6012 % (var8 ? 2 : 4) == 0) {
                int var9;
                int n = var9 = var8 ? 2 + (int)Math.min(3.0, (var4 + var6) * 12.0) : 1;
                if (!actions$logged) {
                    actions$logged = true;
                    ActionsCommon.LOGGER.info("[ans] surface splash active ({} drops)", (Object)var9);
                }
                ActionsSplash.surface(var2, var9);
            }
        }
    }

    static {
        ANS_ON = !"false".equals(System.getProperty("ans.surfaceSplash", "true"));
    }
}

