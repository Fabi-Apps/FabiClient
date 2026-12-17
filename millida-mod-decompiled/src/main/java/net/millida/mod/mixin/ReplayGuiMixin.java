/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_329
 *  net.minecraft.class_332
 *  net.minecraft.class_9779
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.replay.ReplaySession;
import net.millida.mod.ui.ReplayScreen;
import net.minecraft.class_329;
import net.minecraft.class_332;
import net.minecraft.class_9779;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_329.class}, priority=2000)
abstract class ReplayGuiMixin {
    ReplayGuiMixin() {
    }

    @Inject(method={"method_1753"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$replayBar(class_332 graphics, class_9779 delta, CallbackInfo info) {
        if (ReplaySession.current() != null) {
            ReplayScreen.bar(graphics);
            info.cancel();
        }
    }
}

