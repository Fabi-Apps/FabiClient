/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_2680
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import java.util.Locale;
import net.millida.mod.actions.molang.BlockTagQueries;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.molang.Node;
import net.millida.mod.actions.tune.WaterNear;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_2680;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={BlockTagQueries.class}, remap=false)
public abstract class SwimSurfaceMixin {
    @Shadow
    private static class_2680 block(Node[] var0, MolangContext var1) {
        throw new AssertionError();
    }

    @Shadow
    private static boolean has(class_2680 var0, String var1) {
        throw new AssertionError();
    }

    @Inject(method={"install"}, at={@At(value="TAIL")})
    private static void actions$swim(CallbackInfo var0) {
        if (!"false".equals(System.getProperty("ans.swimSurface", "true"))) {
            MolangQueries.register("relative_block_has_any_tag", var0x -> var1 -> {
                class_1309 var17;
                String[] var3;
                class_2680 var2 = SwimSurfaceMixin.block(var0x, var1);
                if (var2 == null) {
                    return 0.0;
                }
                for (String var7 : var3 = MolangQueries.strings(var0x, 3, var1)) {
                    if (!SwimSurfaceMixin.has(var2, var7)) continue;
                    return 1.0;
                }
                class_1297 patt0$temp = var1.actor;
                if (patt0$temp instanceof class_1309 && WaterNear.near((class_1297)(var17 = (class_1309)patt0$temp)) && (var17.method_5681() || var17.method_20232()) && var0x.length >= 3) {
                    double var18 = var0x[0].eval(var1);
                    double var8 = var0x[1].eval(var1);
                    double var10 = var0x[2].eval(var1);
                    if (Math.abs(var18) < 0.01 && Math.abs(var10) < 0.01 && var8 <= 0.0 && var8 >= -2.0) {
                        for (String var15 : var3) {
                            if (!SwimSurfaceMixin.actions$water(var15)) continue;
                            return 1.0;
                        }
                    }
                }
                return 0.0;
            });
        }
    }

    @Unique
    private static boolean actions$water(String var0) {
        return "water".equals(var0.toLowerCase(Locale.ROOT).replace("minecraft:", ""));
    }
}

