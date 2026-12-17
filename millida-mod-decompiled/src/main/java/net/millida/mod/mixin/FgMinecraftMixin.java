/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.At$Shift
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.Redirect
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.fg.FgBridge;
import net.millida.mod.fg.FramePresentHook;
import net.millida.mod.fg.FramePresenter;
import net.minecraft.class_276;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_310.class})
public abstract class FgMinecraftMixin {
    @Inject(method={"method_1523"}, require=0, at={@At(value="HEAD")})
    private void millida$fgTickStart(CallbackInfo info) {
        FramePresenter.onTickPoint(true);
    }

    @Inject(method={"method_1523"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_310;method_5383()V", shift=At.Shift.AFTER)})
    private void millida$fgAfterTasks(CallbackInfo info) {
        FramePresenter.onTickPoint(true);
    }

    @Inject(method={"method_1523"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_310;method_1574()V", shift=At.Shift.AFTER)})
    private void millida$fgAfterClientTick(CallbackInfo info) {
        FgBridge.tick();
        FramePresenter.onTickPoint(true);
    }

    @Inject(method={"method_1523"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_312;method_55793()V", shift=At.Shift.AFTER)})
    private void millida$fgAfterMouse(CallbackInfo info) {
        FramePresenter.onTickPoint(true);
    }

    @Inject(method={"method_1523"}, require=0, at={@At(value="INVOKE", target="Lnet/minecraft/class_757;method_3192(Lnet/minecraft/class_9779;Z)V")})
    private void millida$fgFrameStart(CallbackInfo info) {
        FramePresentHook.setInRenderFrame(true);
        FramePresentHook.setPastFramePresent(false);
    }

    @Redirect(method={"method_1523"}, require=0, at=@At(value="INVOKE", target="Lnet/minecraft/class_276;method_1237()V"))
    private void millida$fgPresent(class_276 target) {
        FramePresentHook.present(target);
    }

    @Inject(method={"method_1523"}, require=0, at={@At(value="RETURN")})
    private void millida$fgFrameEnd(CallbackInfo info) {
        FramePresentHook.setInRenderFrame(false);
    }
}

