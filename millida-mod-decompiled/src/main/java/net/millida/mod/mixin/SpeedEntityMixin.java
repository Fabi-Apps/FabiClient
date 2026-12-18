/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1303
 *  net.minecraft.class_1531
 *  net.minecraft.class_1533
 *  net.minecraft.class_1534
 *  net.minecraft.class_1540
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1665
 *  net.minecraft.class_310
 *  net.minecraft.class_4604
 *  net.minecraft.class_898
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable
 */
package net.millida.mod.mixin;

import net.millida.core.hud.play.PlayTweaks;
import net.millida.mod.mixin.SpeedArrowAccess;
import net.millida.mod.speed.Occlusion;
import net.minecraft.class_1297;
import net.minecraft.class_1303;
import net.minecraft.class_1531;
import net.minecraft.class_1533;
import net.minecraft.class_1534;
import net.minecraft.class_1540;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1665;
import net.minecraft.class_310;
import net.minecraft.class_4604;
import net.minecraft.class_898;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={class_898.class})
abstract class SpeedEntityMixin {
    SpeedEntityMixin() {
    }

    @Inject(method={"method_3950(Lnet/minecraft/class_1297;Lnet/minecraft/class_4604;DDD)Z"}, at={@At(value="RETURN")}, cancellable=true)
    private void millida$light(class_1297 entity, class_4604 frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> info) {
        boolean hologram;
        if (!info.getReturnValueZ()) {
            return;
        }
        class_310 client = class_310.method_1551();
        if (entity == client.field_1724 || entity == client.method_1560()) {
            return;
        }
        int kind = SpeedEntityMixin.millida$kind(entity);
        boolean bl = hologram = entity instanceof class_1531 && (entity.method_5767() || ((class_1531)entity).method_6912()) && entity.method_16914();
        if (kind != 0 && PlayTweaks.lightHidden(kind, hologram, entity.method_5649(x, y, z))) {
            info.setReturnValue((Boolean)((Object)false));
            return;
        }
        if (!PlayTweaks.cullsEntity(entity instanceof class_1657) || entity.method_16914() || entity.method_5851() || client.method_27022(entity)) {
            return;
        }
        if (Occlusion.entityHidden(entity, x, y, z)) {
            info.setReturnValue((Boolean)((Object)false));
        }
    }

    private static int millida$kind(class_1297 entity) {
        if (entity instanceof class_1542) {
            return 3;
        }
        if (entity instanceof class_1533 || entity instanceof class_1534) {
            return 2;
        }
        if (entity instanceof class_1531) {
            return 1;
        }
        if (entity instanceof class_1303) {
            return 4;
        }
        if (entity instanceof class_1540) {
            return 5;
        }
        if (entity instanceof class_1665 && ((SpeedArrowAccess)entity).millida$inGround()) {
            return 6;
        }
        return 0;
    }
}

