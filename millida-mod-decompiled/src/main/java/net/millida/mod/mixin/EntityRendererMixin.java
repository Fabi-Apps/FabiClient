/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1657
 *  net.minecraft.class_2561
 *  net.minecraft.class_897
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.Millida;
import net.millida.mod.name.PlayerBadges;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2561;
import net.minecraft.class_897;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_897.class})
public abstract class EntityRendererMixin {
    @Inject(method={"method_62426"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$badge(class_1297 entity, CallbackInfoReturnable<class_2561> cir) {
        if (!Millida.started() || !(entity instanceof class_1657)) {
            return;
        }
        class_2561 named = PlayerBadges.mark(entity.method_5667(), (class_2561)cir.getReturnValue());
        if (named != null) {
            cir.setReturnValue((class_2561)((Object)named));
        }
    }
}

