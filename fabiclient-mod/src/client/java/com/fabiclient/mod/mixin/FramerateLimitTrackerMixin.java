package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.mojang.blaze3d.platform.FramerateLimitTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FramerateLimitTracker.class)
public final class FramerateLimitTrackerMixin {
    @Inject(method = "getFramerateLimit", at = @At("RETURN"), cancellable = true)
    private void fabiclient$capUnfocusedFps(CallbackInfoReturnable<Integer> cir) {
        if (FabiClientMod.modules() == null) return;
        FabiModule opt = FabiClientMod.modules().get("optimization");
        if (opt != null && opt.isEnabled() && opt.boolOpt("unfocused_cap", true)) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && !mc.isWindowActive()) {
                int current = cir.getReturnValueI();
                if (current <= 0 || current > 24) {
                    cir.setReturnValue(24);
                }
            }
        }
    }
}
