/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_310
 *  net.minecraft.class_4604
 *  net.minecraft.class_8113
 *  net.minecraft.class_898
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.millida.core.hud.visual.fx.kill.KillBodies;
import net.millida.core.hud.visual.fx.kill.Ragdolls;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_310;
import net.minecraft.class_4604;
import net.minecraft.class_8113;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_898.class})
public abstract class HudEntityCullMixin {
    private static final double HOLOGRAM_REACH = 6.0;

    @Inject(method={"method_3950(Lnet/minecraft/class_1297;Lnet/minecraft/class_4604;DDD)Z"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$distance(class_1297 entity, class_4604 frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
        HudEntityCullMixin.millida$cull(entity, frustum, x, y, z, info);
    }

    @Inject(method={"shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z"}, at={@At(value="RETURN")}, cancellable=true, require=0)
    private void millida$distanceAt(class_1297 entity, class_4604 frustum, double x, double y, double z, float partial, CallbackInfoReturnable<Boolean> info) {
        HudEntityCullMixin.millida$cull(entity, frustum, x, y, z, info);
    }

    private static void millida$cull(class_1297 entity, class_4604 frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
        if (!info.getReturnValueZ()) {
            return;
        }
        class_310 client = class_310.method_1551();
        if (entity == client.field_1724 || entity == client.method_1560()) {
            return;
        }
        if (entity instanceof class_1309 && ((class_1309)entity).field_6213 > 0) {
            class_1309 dying = (class_1309)entity;
            KillBodies.client().see(entity.method_5628(), entity.method_23317(), entity.method_23321(), dying.field_6283, entity.method_17682());
        }
        if (Ragdolls.client().hides(entity.method_5628()) || KillBodies.client().hides(entity.method_5628())) {
            info.setReturnValue((Boolean)((Object)false));
            return;
        }
        if (PlayTweaks.entityHidden(entity instanceof class_1657, entity.method_5649(x, y, z))) {
            info.setReturnValue((Boolean)((Object)false));
            return;
        }
        if (entity instanceof class_8113 && !((class_8113)entity).method_61402() && PlayTweaks.offscreenHologramsCulled() && !frustum.method_23093(HudEntityCullMixin.millida$around(entity))) {
            info.setReturnValue((Boolean)((Object)false));
        }
    }

    private static class_238 millida$around(class_1297 entity) {
        return new class_238(entity.method_23317() - 6.0, entity.method_23318() - 6.0, entity.method_23321() - 6.0, entity.method_23317() + 6.0, entity.method_23318() + 6.0, entity.method_23321() + 6.0);
    }
}

