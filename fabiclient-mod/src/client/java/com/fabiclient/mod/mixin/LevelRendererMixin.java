package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LevelRenderer.class)
public final class LevelRendererMixin {
    @ModifyVariable(method = "renderHitOutline", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private int fabiclient$customBlockOutlineColor(int originalColor) {
        if (FabiClientMod.modules() == null) return originalColor;
        FabiModule mod = FabiClientMod.modules().get("block_outline");
        if (mod != null && mod.isEnabled()) {
            int c = mod.intOpt("color", 0xFF5EC46D);
            return (c & 0x00FFFFFF) | 0xBB000000;
        }
        return originalColor;
    }
}
