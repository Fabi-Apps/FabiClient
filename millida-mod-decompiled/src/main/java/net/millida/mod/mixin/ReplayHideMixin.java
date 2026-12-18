/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_4604
 *  net.minecraft.class_898
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.replay.ReplaySession;
import net.minecraft.class_1297;
import net.minecraft.class_4604;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_898.class})
abstract class ReplayHideMixin {
    ReplayHideMixin() {
    }

    @Inject(method={"method_3950"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$hideBody(class_1297 entity, class_4604 frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
        if (ReplaySession.hidden(entity)) {
            info.setReturnValue((Boolean)((Object)false));
        }
    }
}

