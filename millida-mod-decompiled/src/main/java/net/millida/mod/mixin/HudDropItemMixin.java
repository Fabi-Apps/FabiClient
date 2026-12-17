/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_636
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudAssist;
import net.minecraft.class_636;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_636.class})
public abstract class HudDropItemMixin {
    @Inject(method={"dropItem(Lnet/minecraft/client/player/LocalPlayer;Z)V"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$lockedSlot(class_746 player, boolean wholeStack, CallbackInfo info) {
        if (HudAssist.dropLocked(player)) {
            info.cancel();
        }
    }
}

