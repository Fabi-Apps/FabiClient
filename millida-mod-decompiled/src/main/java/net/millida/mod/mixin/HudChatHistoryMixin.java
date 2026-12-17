/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_338
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Constant
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.ModifyConstant
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.ChatMemory;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value={class_338.class})
public abstract class HudChatHistoryMixin {
    @ModifyConstant(method={"method_1815", "method_58744"}, constant={@Constant(intValue=100)}, require=0)
    private int millida$chatLines(int vanilla) {
        return ChatMemory.lines(vanilla);
    }

    @Inject(method={"method_1808"}, at={@At(value="HEAD")}, cancellable=true, require=0)
    private void millida$keepChat(boolean sentHistoryToo, CallbackInfo info) {
        if (ChatMemory.keeps(sentHistoryToo)) {
            info.cancel();
        }
    }
}

