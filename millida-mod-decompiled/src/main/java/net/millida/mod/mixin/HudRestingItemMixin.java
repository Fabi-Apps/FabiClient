/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1542
 *  net.minecraft.class_638
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_1542;
import net.minecraft.class_638;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1542.class})
public abstract class HudRestingItemMixin {
    private static final int FROZEN_AGE = Short.MIN_VALUE;
    private static final double STILL_SPEED_SQUARED = 1.0E-5;
    @Shadow
    private int field_7204;

    @Inject(method={"method_5773()V"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$rest(CallbackInfo info) {
        class_1542 self = (class_1542)(Object)this;
        if ((self.field_6012 + self.method_5628()) % 4 == 0 || !(self.method_73183() instanceof class_638) || !self.method_24828() || self.method_5799() || self.method_18798().method_37268() > 1.0E-5 || !PlayTweaks.restingItemsSkipped()) {
            return;
        }
        if (this.field_7204 != Short.MIN_VALUE) {
            ++this.field_7204;
        }
        info.cancel();
    }
}

