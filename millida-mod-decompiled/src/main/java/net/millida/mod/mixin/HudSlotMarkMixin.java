/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1735
 *  net.minecraft.class_465
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Coerce
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.HudSlotLook;
import net.millida.mod.ui.HudSlotMarks;
import net.millida.mod.ui.HudSlotMotion;
import net.minecraft.class_1735;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_465.class})
public abstract class HudSlotMarkMixin {
    @Shadow
    protected class_1735 field_2787;

    @Inject(method={"method_2385", "extractSlot"}, at={@At(value="HEAD")}, require=0)
    private void millida$behind(@Coerce Object graphics, class_1735 slot, int mouseX, int mouseY, CallbackInfo info) {
        HudSlotMotion.begin(graphics, slot);
        HudSlotLook.slotBehind(graphics, slot);
    }

    @Inject(method={"method_2385", "extractSlot"}, at={@At(value="RETURN")}, require=0)
    private void millida$mark(@Coerce Object graphics, class_1735 slot, int mouseX, int mouseY, CallbackInfo info) {
        HudSlotMarks.draw(graphics, slot, slot == this.field_2787);
        HudSlotLook.slotOver(graphics, slot);
        HudSlotMotion.end(graphics);
    }
}

