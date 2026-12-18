/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_9919
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.IdleWindow;
import net.minecraft.class_310;
import net.minecraft.class_9919;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_9919.class})
public abstract class HudIdleFpsMixin {
    @Inject(method={"method_61937"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$idleFrames(CallbackInfoReturnable<Integer> info) {
        int vanilla = info.getReturnValueI();
        int limit = IdleWindow.frameLimit(vanilla, class_310.method_1551().method_1569());
        if (limit != vanilla) {
            info.setReturnValue((Integer)((Object)limit));
        }
    }
}

