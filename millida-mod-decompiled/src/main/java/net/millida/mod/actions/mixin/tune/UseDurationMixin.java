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
import net.millida.mod.actions.mob.player.PlayerQueries;
import net.millida.mod.actions.molang.BedrockQueries;
import net.millida.mod.actions.molang.EngineQueries;
import net.millida.mod.actions.tune.UseDuration;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={PlayerQueries.class, EquipmentQueries.class, EngineQueries.class, BedrockQueries.class}, remap=false)
public abstract class UseDurationMixin {
    @Inject(method={"install"}, at={@At(value="TAIL")})
    private static void actions$useDuration(CallbackInfo var0) {
        UseDuration.install();
    }
}

