/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_370
 *  net.minecraft.class_370$class_9037
 *  net.minecraft.class_374
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.minecraft.class_2561;
import net.minecraft.class_370;
import net.minecraft.class_374;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_370.class})
abstract class QuietToastMixin {
    QuietToastMixin() {
    }

    @Inject(method={"method_27024", "method_1990"}, at={@At(value="HEAD")}, cancellable=true)
    private static void millida$quiet(class_374 toasts, class_370.class_9037 id, class_2561 title, class_2561 message, CallbackInfo info) {
        if (id == class_370.class_9037.field_47589) {
            info.cancel();
        }
    }
}

