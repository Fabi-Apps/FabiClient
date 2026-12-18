/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_332
 *  net.minecraft.class_4011
 *  net.minecraft.class_425
 *  net.minecraft.class_437
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import java.util.function.IntSupplier;
import net.millida.core.hud.visual.loading.LoadingAnimation;
import net.millida.core.hud.visual.loading.LoadingFrame;
import net.millida.mod.ui.LoadingPaint;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4011;
import net.minecraft.class_425;
import net.minecraft.class_437;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_425.class})
public abstract class LoadingAnimMixin {
    private static final String FADE_OUT_START = "Lnet/minecraft/client/gui/screens/LoadingOverlay;fadeOutStart:J";
    @Shadow
    @Final
    private static IntSupplier field_25041;
    @Shadow
    @Final
    private class_310 field_18217;
    @Shadow
    @Final
    private class_4011 field_17767;
    @Shadow
    @Final
    private boolean field_18219;
    @Shadow
    private long field_17771;
    @Shadow
    private long field_18220;
    @Unique
    private LoadingAnimation millida$animation;
    @Unique
    private boolean millida$decided;
    @Unique
    private boolean millida$cover;
    @Unique
    private long millida$clock;

    @ModifyVariable(method={"method_25394"}, at=@At(value="STORE"), ordinal=0, require=0)
    private long millida$clock(long now) {
        this.millida$clock = now;
        return now;
    }

    @Inject(method={"method_25394"}, at={@At(value="FIELD", target="Lnet/minecraft/class_425;field_17771:J", opcode=180, ordinal=0)}, cancellable=true, require=0)
    private void millida$render(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        LoadingAnimation animation;
        this.millida$cover = false;
        long now = this.millida$clock;
        if (!this.millida$decided) {
            this.millida$decided = true;
            this.millida$animation = LoadingAnimation.begin(now);
        }
        if ((animation = this.millida$animation) == null) {
            return;
        }
        LoadingFrame frame = animation.frame(now, this.field_17771, this.field_18220, this.field_18219, this.field_17767.method_18229(), this.field_17767.method_18787());
        if (frame.handBack()) {
            return;
        }
        if (this.field_17771 == -1L && this.field_17767.method_18787() && (!this.field_18219 || frame.fadeInSettled()) && !animation.holdsFadeOut()) {
            this.millida$cover = true;
            return;
        }
        try {
            class_437 screen = this.field_18217.field_1755;
            if (frame.screenBehind() && screen != null) {
                boolean still = frame.stillMouse();
                screen.method_25394(graphics, still ? 0 : mouseX, still ? 0 : mouseY, partial);
            }
            LoadingPaint.draw(graphics, animation, frame, field_25041.getAsInt());
        }
        catch (LinkageError | RuntimeException failed) {
            this.millida$animation = null;
            LoadingAnimation.failed(failed);
            return;
        }
        info.cancel();
    }

    @Inject(method={"method_25394"}, at={@At(value="TAIL")}, require=0)
    private void millida$afterRender(class_332 graphics, int mouseX, int mouseY, float partial, CallbackInfo info) {
        LoadingAnimation animation = this.millida$animation;
        if (!this.millida$cover || animation == null) {
            return;
        }
        this.millida$cover = false;
        long now = this.millida$clock;
        try {
            LoadingFrame frame = animation.frame(now, this.field_17771, this.field_18220, this.field_18219, this.field_17767.method_18229(), this.field_17767.method_18787());
            LoadingPaint.draw(graphics, animation, frame, field_25041.getAsInt());
        }
        catch (LinkageError | RuntimeException failed) {
            this.millida$animation = null;
            LoadingAnimation.failed(failed);
        }
    }

    @Inject(method={"method_74218"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$holdFadeOut(CallbackInfoReturnable<Boolean> info) {
        LoadingAnimation animation = this.millida$animation;
        if (animation != null && info.getReturnValueZ() && animation.holdsFadeOut()) {
            info.setReturnValue((Boolean)((Object)false));
        }
    }
}

