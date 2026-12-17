/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2547
 *  net.minecraft.class_2596
 *  org.spongepowered.asm.mixin.Final
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.replay.ReplayRecorder;
import net.minecraft.class_2547;
import net.minecraft.class_2596;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets={"net/minecraft/class_11980$class_11981"})
abstract class ReplayPacketMixin {
    @Shadow
    @Final
    private class_2547 comp_4821;
    @Shadow
    @Final
    private class_2596<?> comp_4822;

    ReplayPacketMixin() {
    }

    @Inject(method={"method_74450"}, at={@At(value="HEAD")})
    private void millida$record(CallbackInfo info) {
        ReplayRecorder.INSTANCE.handled(this.comp_4821, this.comp_4822);
    }
}

