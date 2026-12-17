/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.mod.hud.HudStreamerText;
import net.minecraft.class_2561;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets={"net/minecraft/class_329", "net/minecraft/client/gui/Hud"})
public abstract class HudStreamerTitleMixin {
    @ModifyVariable(method={"method_34004", "method_34002", "method_1758"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_2561 millida$streamerTitle(class_2561 text) {
        return HudStreamerText.title(text);
    }
}

