/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.visual.photo.PhotoCamera;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_304.class})
public abstract class PhotoKeysMixin {
    @Inject(method={"method_1434"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$photoKeys(CallbackInfoReturnable<Boolean> info) {
        if (!PhotoCamera.holdsPlayer()) {
            return;
        }
        class_315 options = class_310.method_1551().field_1690;
        Object self = this;
        if (self == options.field_1894 || self == options.field_1881 || self == options.field_1913 || self == options.field_1849 || self == options.field_1903 || self == options.field_1832 || self == options.field_1867) {
            info.setReturnValue((Boolean)((Object)Boolean.FALSE));
        }
    }
}

