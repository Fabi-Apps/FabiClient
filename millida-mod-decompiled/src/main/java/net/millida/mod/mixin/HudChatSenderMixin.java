/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  net.minecraft.class_2556$class_7602
 *  net.minecraft.class_2561
 *  net.minecraft.class_7471
 *  net.minecraft.class_7594
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import com.mojang.authlib.GameProfile;
import java.time.Instant;
import net.millida.mod.hud.HudChatHeads;
import net.minecraft.class_2556;
import net.minecraft.class_2561;
import net.minecraft.class_7471;
import net.minecraft.class_7594;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_7594.class})
public abstract class HudChatSenderMixin {
    @Inject(method={"method_44943"}, at={@At(value="HEAD")})
    private void millida$sender(class_2556.class_7602 bound, class_7471 chat, class_2561 decorated, GameProfile profile, boolean filtered, Instant at, CallbackInfoReturnable<Boolean> info) {
        HudChatHeads.sender(profile);
    }

    @Inject(method={"method_44943"}, at={@At(value="RETURN")})
    private void millida$senderDone(class_2556.class_7602 bound, class_7471 chat, class_2561 decorated, GameProfile profile, boolean filtered, Instant at, CallbackInfoReturnable<Boolean> info) {
        HudChatHeads.sender(null);
    }
}

