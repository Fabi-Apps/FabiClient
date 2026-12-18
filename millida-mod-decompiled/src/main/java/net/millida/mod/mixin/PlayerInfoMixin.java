/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_640
 *  net.minecraft.class_8685
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import com.mojang.authlib.GameProfile;
import net.millida.mod.Millida;
import net.minecraft.class_640;
import net.minecraft.class_8685;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={class_640.class})
public abstract class PlayerInfoMixin {
    @Inject(method={"method_52810"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$applyOwnSkin(CallbackInfoReturnable<class_8685> info) {
        if (!Millida.started()) {
            return;
        }
        class_8685 vanilla = (class_8685)info.getReturnValue();
        if (vanilla == null) {
            return;
        }
        GameProfile profile = ((class_640)(Object)this).method_2966();
        class_8685 patched = Millida.skins().apply(profile, vanilla);
        if (patched != vanilla) {
            info.setReturnValue((class_8685)((Object)patched));
        }
    }
}

