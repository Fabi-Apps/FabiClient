/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.play.SmartF1;
import net.millida.mod.ui.HudOverlay;
import net.minecraft.class_310;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class}, priority=1500)
public abstract class HudSmartF1Mixin {
    private static final String RENDER = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V";
    private static int millida$passes;

    @Shadow
    private void method_1736(class_332 graphics, class_9779 delta) {
        throw new AssertionError();
    }

    @Shadow
    private void method_55802(class_332 graphics, class_9779 delta) {
        throw new AssertionError();
    }

    @Inject(method={"method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V"}, at={@At(value="HEAD")}, require=0)
    private void millida$f1Start(class_332 graphics, class_9779 delta, CallbackInfo info) {
        Hud hud = HudHooks.hud();
        millida$passes = hud == null ? 0 : hud.passes();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"method_1753(Lnet/minecraft/class_332;Lnet/minecraft/class_9779;)V"}, at={@At(value="RETURN")}, require=0)
    private void millida$f1End(class_332 graphics, class_9779 delta, CallbackInfo info) {
        class_310 client = class_310.method_1551();
        Hud hud = HudHooks.hud();
        if (hud == null || client.field_1724 == null || !client.field_1690.field_1842 || !hud.active("better_f1")) {
            return;
        }
        if (SmartF1.keepsCrosshair()) {
            this.method_1736(graphics, delta);
        }
        if (SmartF1.keepsChat()) {
            this.method_55802(graphics, delta);
        }
        if (SmartF1.wantsPass() && hud.passes() == millida$passes) {
            SmartF1.forced(true);
            try {
                HudOverlay.render(graphics);
            }
            finally {
                SmartF1.forced(false);
            }
        }
    }
}

