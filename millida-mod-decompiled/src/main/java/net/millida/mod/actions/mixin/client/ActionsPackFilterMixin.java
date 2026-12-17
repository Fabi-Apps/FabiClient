/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  net.minecraft.class_3258
 *  net.minecraft.class_3262
 *  net.minecraft.class_3264
 *  net.minecraft.class_7367
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.actions.mixin.client;

import java.io.InputStream;
import net.millida.mod.actions.ActionsPackSource;
import net.minecraft.class_2960;
import net.minecraft.class_3258;
import net.minecraft.class_3262;
import net.minecraft.class_3264;
import net.minecraft.class_7367;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_3258.class})
public abstract class ActionsPackFilterMixin {
    @Inject(method={"method_14405(Lnet/minecraft/class_3264;Lnet/minecraft/class_2960;)Lnet/minecraft/class_7367;"}, at={@At(value="HEAD")}, cancellable=true)
    private void actions$hideTitleScreen(class_3264 type, class_2960 location, CallbackInfoReturnable<class_7367<InputStream>> cir) {
        if ("millida/actions".equals(((class_3262)this).method_14409()) && ActionsPackSource.hides(location)) {
            cir.setReturnValue(null);
        }
    }
}

