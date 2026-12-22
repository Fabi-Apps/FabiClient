package com.fabiclient.mod.mixin;

import com.fabiclient.mod.combat.FightRecapTracker;
import com.fabiclient.mod.modules.impl.HudWidgets;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MultiPlayerGameMode.class)
public final class MultiPlayerGameModeMixin {
    @Inject(method = "attack", at = @At("HEAD"))
    private void fabiclient$onAttackEntity(Player player, Entity target, CallbackInfo ci) {
        HudWidgets.recordTargetHit(target);
        FightRecapTracker.recordOutgoingHit(target);
    }
}
