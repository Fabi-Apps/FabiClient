/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_327
 *  net.minecraft.class_332
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.MenuStyleDraw;
import net.minecraft.class_2561;
import net.minecraft.class_327;
import net.minecraft.class_332;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_332.class})
public abstract class MenuScreenTitleMixin {
    @Inject(method={"method_27534(Lnet/minecraft/class_327;Lnet/minecraft/class_2561;III)V"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$title(class_327 font, class_2561 text, int x, int y, int color, CallbackInfo info) {
        if (MenuStyleDraw.title((class_332)(Object)this, font, text, x, y)) {
            info.cancel();
        }
    }
}

