/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_4184
 *  net.minecraft.class_5498
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.camera.ShoulderView;
import net.minecraft.class_310;
import net.minecraft.class_4184;
import net.minecraft.class_5498;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_4184.class}, priority=1100)
public abstract class HudShoulderMixin {
    @Shadow
    private float field_18717;
    @Shadow
    private float field_18718;

    @Shadow
    protected abstract void method_19324(float var1, float var2, float var3);

    @Shadow
    protected abstract void method_19325(float var1, float var2);

    @Inject(method={"method_19321", "alignWithEntity"}, at={@At(value="TAIL")}, require=0)
    private void millida$shoulder(CallbackInfo info) {
        class_310 client = class_310.method_1551();
        boolean behind = client.field_1690.method_31044() == class_5498.field_26665;
        float[] step = ShoulderView.camera(System.nanoTime(), behind);
        if (step == null) {
            return;
        }
        this.method_19324(0.0f, step[1], step[0]);
        this.method_19325(this.field_18718 + step[2], this.field_18717 + step[3]);
    }
}

