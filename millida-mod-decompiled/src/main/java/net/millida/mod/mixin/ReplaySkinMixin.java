/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_742
 *  net.minecraft.class_8685
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.mod.rewind.replay.ReplaySession;
import net.minecraft.class_1297;
import net.minecraft.class_742;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_742.class})
abstract class ReplaySkinMixin {
    ReplaySkinMixin() {
    }

    @Inject(method={"method_52814"}, at={@At(value="HEAD")}, cancellable=true)
    private void millida$puppetSkin(CallbackInfoReturnable<class_8685> info) {
        class_8685 skin = ReplaySession.puppetSkin((class_1297)((class_742)(Object)this));
        if (skin != null) {
            info.setReturnValue((class_8685)((Object)skin));
        }
    }
}

