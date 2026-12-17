/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_3928$class_9678
 *  net.minecraft.class_634
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Shadow
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.replay.ReplaySession;
import net.minecraft.class_3928;
import net.minecraft.class_634;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_634.class})
abstract class ReplayLevelMixin {
    ReplayLevelMixin() {
    }

    @Shadow
    private void method_76761(boolean loaded) {
    }

    @Inject(method={"method_54133"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$noLoadingScreen(class_746 player, class_638 level, class_3928.class_9678 reason, CallbackInfo info) {
        if (ReplaySession.active()) {
            this.method_76761(true);
            info.cancel();
        }
    }
}

