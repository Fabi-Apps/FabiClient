/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4184
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudBodyView;
import net.minecraft.class_4184;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Pseudo
@Mixin(targets={"net/minecraft/client/renderer/extract/LevelExtractor"})
public abstract class HudBodyExtractMixin {
    @Redirect(method={"extractVisibleEntities"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_4184;method_19333()Z"), require=0)
    private boolean millida$admit(class_4184 camera) {
        return HudBodyView.admit(camera.method_19333());
    }
}

