/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_338
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudChat;
import net.millida.mod.hud.HudChatHeads;
import net.millida.mod.hud.HudStreamerText;
import net.minecraft.class_2561;
import net.minecraft.class_338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={class_338.class})
public abstract class HudChatMixin {
    @ModifyVariable(method={"method_1812", "method_44811(Lnet/minecraft/class_2561;Lnet/minecraft/class_7469;Lnet/minecraft/class_7591;)V"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_2561 millida$timestamp(class_2561 message) {
        return HudChatHeads.seen(HudChat.stamp(HudStreamerText.chat(HudChatHeads.decorate(message))));
    }
}

