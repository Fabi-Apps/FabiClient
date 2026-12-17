/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  net.minecraft.class_329
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyArg
 */
package net.millida.mod.mixin;

import net.millida.mod.fg.Vignette;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_329;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(value={class_329.class})
public abstract class FgVignetteMixin {
    @ModifyArg(method={"method_1735"}, require=0, index=10, at=@At(value="INVOKE", target="Lnet/minecraft/class_332;method_25291(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/class_2960;IIFFIIIII)V"))
    private int millida$fgRecordVignette(int color) {
        class_1041 window = class_310.method_1551().method_22683();
        int scale = window.method_4495();
        Vignette.recordArgb(color, window.method_4486() * scale, window.method_4502() * scale);
        return color;
    }
}

