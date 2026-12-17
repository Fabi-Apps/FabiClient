/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Redirect
 */
package net.millida.mod.actions.mixin.tune;

import net.minecraft.class_2960;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(targets={"net/millida/mod/actions/attachable/TrimTextures$Composed"}, remap=false)
public abstract class TrimKeyPaletteMixin {
    @Unique
    private static final class_2960 ANS_KEY = class_2960.method_60656((String)"textures/palettes/trim_base.png");

    @Redirect(method={"method_65809"}, at=@At(value="FIELD", target="Lcom/ans/client/attachable/TrimTextures;KEY_PALETTE:Lnet/minecraft/class_2960;"), require=0)
    private class_2960 actions$key() {
        return ANS_KEY;
    }
}

