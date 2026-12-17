/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.equipment.EquipmentQueries;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.tune.AvoidMobs;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={EquipmentQueries.class}, remap=false)
public abstract class AvoidMobsMixin {
    @Inject(method={"install"}, at={@At(value="TAIL")})
    private static void actions$avoidMobs(CallbackInfo var0) {
        MolangQueries.simple("is_avoiding_mobs", AvoidMobs::query);
    }
}

