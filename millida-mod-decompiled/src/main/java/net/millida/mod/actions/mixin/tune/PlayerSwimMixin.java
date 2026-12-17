/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.tune.WaterNear;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net/millida/mod/actions/mob/player/PlayerQueries"}, remap=false)
public abstract class PlayerSwimMixin {
    @Inject(method={"perType"}, at={@At(value="TAIL")}, require=0)
    private static void actions$swim(CallbackInfo var0) {
        if (!"false".equals(System.getProperty("ans.swimSurface", "true"))) {
            MolangQueries.registerFor(EntityTypes.PLAYER, "is_swimming", var0x -> !var0x.method_5681() && (!var0x.method_20232() || !WaterNear.near((class_1297)var0x)) ? 0.0 : 1.0);
        }
    }
}

