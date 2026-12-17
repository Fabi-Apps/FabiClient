/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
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
import net.millida.mod.ui.HudSlotMotion;
import net.minecraft.class_465;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_465.class})
public abstract class HudSearchFieldMixin {
    @Shadow
    protected int field_2776;
    @Shadow
    protected int field_2800;
    @Shadow
    protected int field_2792;

    @Inject(method={"method_25394", "extractRenderState"}, at={@At(value="HEAD")}, require=0)
    private void millida$motion(@Coerce Object graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        HudSlotMotion.frame(this, this.field_2776, this.field_2800, mouseX, mouseY);
    }

    @Inject(method={"method_25394", "extractRenderState"}, at={@At(value="RETURN")}, require=0)
    private void millida$field(@Coerce Object graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        HudSlotLook.searchField(graphics, this, this.field_2776, this.field_2800, this.field_2792);
    }
}

