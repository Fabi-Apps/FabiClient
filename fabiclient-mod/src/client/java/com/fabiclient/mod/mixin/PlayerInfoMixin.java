package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.entity.player.PlayerSkin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerInfo.class)
public final class PlayerInfoMixin {
    @Shadow @Final private GameProfile profile;

    @Inject(method = "getSkin", at = @At("RETURN"), cancellable = true)
    private void fabiclient$overrideSkinAndCape(CallbackInfoReturnable<PlayerSkin> cir) {
        if (FabiClientMod.skinResolver() == null || profile == null) return;
        PlayerSkin vanilla = cir.getReturnValue();
        PlayerSkin resolved = FabiClientMod.skinResolver().resolvePlayerSkin(profile.id(), profile.name(), vanilla);
        if (resolved != vanilla && resolved != null) {
            cir.setReturnValue(resolved);
        }
    }
}
