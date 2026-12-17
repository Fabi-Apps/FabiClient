/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.mixin;

import net.millida.core.menu.ComfortScale;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value={class_310.class})
public abstract class ComfortScaleMixin {
    @Redirect(method={"method_15993"}, require=0, at=@At(value="INVOKE", target="Lnet/minecraft/class_1041;method_4476(IZ)I"))
    private int millida$comfortScale(class_1041 window, int requested, boolean unicode) {
        int game = window.method_4476(requested, unicode);
        if (requested != 0 || System.getProperty("millida.vanillaAutoScale") != null) {
            return game;
        }
        int ratio = window.method_4480() > 0 ? Math.max(1, Math.round((float)window.method_4489() / (float)window.method_4480())) : 1;
        String forced = System.getProperty("millida.screenRatio");
        if (forced != null) {
            ratio = Integer.parseInt(forced.trim());
        }
        int pick = ComfortScale.pick(window.method_4506(), game, ratio);
        if (unicode && pick > 1 && pick % 2 != 0) {
            --pick;
        }
        return pick;
    }
}

