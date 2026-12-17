/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_312
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.zoom.Zoom;
import net.millida.mod.ui.SelfTestGame;
import net.minecraft.class_310;
import net.minecraft.class_312;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_312.class})
public abstract class ZoomMouseMixin {
    @Shadow
    private double field_1789;
    @Shadow
    private double field_1787;

    @Inject(method={"method_1598"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$zoomWheel(long window, double horizontal, double vertical, CallbackInfo info) {
        if (SelfTestGame.screen(class_310.method_1551()) == null && Zoom.client().scroll(vertical)) {
            info.cancel();
        }
    }

    @Inject(method={"method_1606"}, at={@At(value="HEAD")})
    private void millida$zoomSensitivity(CallbackInfo info) {
        double[] turn = new double[]{this.field_1789, this.field_1787};
        Zoom.client().smoothMouse(turn, System.nanoTime());
        this.field_1789 = turn[0];
        this.field_1787 = turn[1];
        double factor = Zoom.client().factor();
        this.field_1789 *= factor;
        this.field_1787 *= factor;
    }
}

