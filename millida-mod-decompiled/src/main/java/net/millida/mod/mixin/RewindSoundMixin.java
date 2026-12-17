/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1113
 *  net.minecraft.class_1140
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.SoundTap;
import net.minecraft.class_1113;
import net.minecraft.class_1140;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_1140.class})
abstract class RewindSoundMixin {
    RewindSoundMixin() {
    }

    @Inject(method={"method_19753(Lnet/minecraft/class_1113;)V"}, at={@At(value="HEAD")})
    private void millida$soundStopped(class_1113 instance, CallbackInfo info) {
        SoundTap.stopped(instance);
    }

    @Inject(method={"method_4843"}, at={@At(value="HEAD")})
    private void millida$soundsStopped(CallbackInfo info) {
        SoundTap.stoppedAll();
    }
}

