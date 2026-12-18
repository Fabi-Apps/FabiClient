/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1937
 *  net.minecraft.class_1959$class_1963
 *  net.minecraft.class_2338
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudWorld;
import net.minecraft.class_1937;
import net.minecraft.class_1959;
import net.minecraft.class_2338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Pseudo
@Mixin(targets={"net/minecraft/class_638"})
public abstract class HudSnowLevelMixin {
    @Inject(method={"getPrecipitationAt"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$precipitation(class_2338 pos, CallbackInfoReturnable<class_1959.class_1963> info) {
        info.setReturnValue((class_1959.class_1963)((class_1937)((Object)HudWorld.precipitation((class_1937)(Object)this, (class_1959.class_1963)info.getReturnValue()))));
    }
}

