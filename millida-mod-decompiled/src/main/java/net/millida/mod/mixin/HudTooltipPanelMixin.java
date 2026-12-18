/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1735
 *  net.minecraft.class_310
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudTooltips;
import net.minecraft.class_1735;
import net.minecraft.class_310;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_465.class})
public abstract class HudTooltipPanelMixin {
    @Shadow
    protected class_1735 field_2787;

    @Inject(method={"method_2380", "extractTooltip"}, at={@At(value="HEAD")}, require=0)
    private void millida$panel(@Coerce Object graphics, int mouseX, int mouseY, CallbackInfo info) {
        class_1735 slot = this.field_2787;
        class_465 self = (class_465)(Object)this;
        if (slot == null || !slot.method_7681() || !self.method_17577().method_34255().method_7960()) {
            return;
        }
        HudTooltips.panel(graphics, slot.method_7677(), mouseX, mouseY, class_310.method_1551().method_74187());
    }
}

