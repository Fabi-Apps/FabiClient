/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1007
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.ModifyVariable
 */
package net.millida.mod.mixin;

import net.millida.mod.Millida;
import net.minecraft.class_1007;
import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value={class_1007.class})
public abstract class AvatarHandMixin {
    @ModifyVariable(method={"method_23205"}, at=@At(value="HEAD"), argsOnly=true, require=0)
    private class_2960 millida$plainHand(class_2960 skin) {
        return Millida.started() ? Millida.skins().handSkin(skin) : skin;
    }
}

