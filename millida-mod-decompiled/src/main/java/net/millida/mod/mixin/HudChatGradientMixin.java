/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_5481
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Pseudo
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.mod.ui.HudChatGradient;
import net.minecraft.class_5481;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets={"net/minecraft/class_338$class_12333", "net/minecraft/class_338$class_12235"})
public abstract class HudChatGradientMixin {
    @ModifyVariable(method={"method_75807"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_5481 millida$gradient(class_5481 line) {
        return HudChatGradient.wrap(line);
    }
}

