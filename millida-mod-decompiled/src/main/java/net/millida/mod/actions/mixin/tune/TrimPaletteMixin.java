/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.attachable.TrimTextures;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={TrimTextures.class}, remap=false)
public abstract class TrimPaletteMixin {
    @Redirect(method={"palette"}, at=@At(value="INVOKE", target="Lnet/minecraft/class_2960;method_12829(Ljava/lang/String;)Lnet/minecraft/class_2960;"), require=0)
    private static class_2960 actions$palette(String var0) {
        return class_2960.method_12829((String)var0.replace("textures/trims/color_palettes/", "textures/palettes/trim/"));
    }
}

