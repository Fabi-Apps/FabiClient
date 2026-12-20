package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public final class GuiOverlayMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void fabiclient$renderCustomCrosshair(GuiGraphics gfx, DeltaTracker delta, CallbackInfo ci) {
        if (FabiClientMod.modules() == null || minecraft.options.hideGui) return;
        FabiModule mod = FabiClientMod.modules().get("custom_crosshair");
        if (mod == null || !mod.isEnabled()) return;
        if (!minecraft.options.getCameraType().isFirstPerson()) return;

        ci.cancel();
        int cx = gfx.guiWidth() / 2;
        int cy = gfx.guiHeight() / 2;
        int col = mod.intOpt("color", 0xFF5EC46D);
        int size = (int) Math.round(mod.numOpt("size", 5));
        int gap = (int) Math.round(mod.numOpt("gap", 2));
        String shape = mod.strOpt("shape", "CROSS");

        if ("DOT".equalsIgnoreCase(shape)) {
            int r = Math.max(1, size / 3);
            gfx.fill(cx - r, cy - r, cx + r + 1, cy + r + 1, col);
        } else if ("CIRCLE".equalsIgnoreCase(shape)) {
            int r = Math.max(2, size);
            gfx.fill(cx, cy, cx + 1, cy + 1, col);
            gfx.fill(cx - r, cy - 1, cx - r + 1, cy + 2, col);
            gfx.fill(cx + r, cy - 1, cx + r + 1, cy + 2, col);
            gfx.fill(cx - 1, cy - r, cx + 2, cy - r + 1, col);
            gfx.fill(cx - 1, cy + r, cx + 2, cy + r + 1, col);
        } else {
            gfx.fill(cx - gap - size, cy, cx - gap, cy + 1, col);
            gfx.fill(cx + gap + 1, cy, cx + gap + size + 1, cy + 1, col);
            gfx.fill(cx, cy - gap - size, cx + 1, cy - gap, col);
            gfx.fill(cx, cy + gap + 1, cx + 1, cy + gap + size + 1, col);
        }
    }
}
