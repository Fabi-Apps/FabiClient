package com.fabiclient.mod.mixin;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.cosmetics.CosmeticRenderLayer;
import com.fabiclient.mod.modules.FabiModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.ClientAvatarEntity;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin<AvatarlikeEntity extends Avatar & ClientAvatarEntity>
        extends LivingEntityRenderer<AvatarlikeEntity, AvatarRenderState, PlayerModel> {

    protected AvatarRendererMixin(EntityRendererProvider.Context ctx, PlayerModel model, float shadow) {
        super(ctx, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void fabiclient$attachCosmeticsLayer(EntityRendererProvider.Context ctx, boolean slim, CallbackInfo ci) {
        this.addLayer(new CosmeticRenderLayer(this));
    }

    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z", at = @At("HEAD"), cancellable = true)
    private void fabiclient$ownNametag(AvatarlikeEntity entity, double distSq, CallbackInfoReturnable<Boolean> cir) {
        if (FabiClientMod.modules() == null) return;
        FabiModule mod = FabiClientMod.modules().get("nametag_style");
        if (mod != null && mod.isEnabled() && mod.boolOpt("own_nametag", true)) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player != null && entity == mc.player && !mc.options.hideGui) {
                cir.setReturnValue(true);
            }
        }
    }
}
