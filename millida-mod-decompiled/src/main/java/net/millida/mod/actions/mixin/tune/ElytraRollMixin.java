/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_243
 *  net.minecraft.class_4587
 *  net.minecraft.class_742
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.spongepowered.asm.mixin.Mixin
 *  org.spongepowered.asm.mixin.Unique
 *  org.spongepowered.asm.mixin.injection.At
 *  org.spongepowered.asm.mixin.injection.Inject
 *  org.spongepowered.asm.mixin.injection.callback.CallbackInfo
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 */
package net.millida.mod.actions.mixin.tune;

import net.millida.mod.actions.mob.player.PlayerRenderState;
import net.millida.mod.actions.mob.player.PlayerRenderer;
import net.millida.mod.actions.tune.GlideState;
import net.millida.mod.actions.tune.WaterNear;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_4587;
import net.minecraft.class_742;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

@Mixin(value={PlayerRenderer.class}, remap=false)
public abstract class ElytraRollMixin {
    @Unique
    private static final DataTicket<Float> ANS_ROLL = DataTicket.create((String)"ans_elytra_roll", Float.class);
    @Unique
    private static final boolean ANS_WATER = !"false".equals(System.getProperty("ans.swimSurface", "true"));
    @Unique
    private static final boolean ANS_ON = !"false".equals(System.getProperty("ans.elytraRoll", "true"));

    @Inject(method={"extract"}, at={@At(value="TAIL")}, require=0)
    private static void actions$extract(class_742 var0, PlayerRenderState var1, float var2, CallbackInfo var3) {
        float var4 = 0.0f;
        boolean var5 = GlideState.gliding((class_1309)var0);
        if (var5 && !WaterNear.touching((class_1297)var0)) {
            var1.field_53411 = true;
            var1.fallFlyingTimeInTicks = GlideState.ticks((class_1309)var0, var2);
        }
        if (ANS_ON && var5 && !WaterNear.touching((class_1297)var0)) {
            class_243 var6 = var0.method_5828(var2);
            class_243 var7 = var0.method_74192().method_74195().method_35590(var0.method_18798(), (double)var2);
            double var8 = var7.method_37268();
            double var10 = var6.method_37268();
            if (var8 > 1.0E-5 && var10 > 1.0E-5) {
                double var12 = (var7.field_1352 * var6.field_1352 + var7.field_1350 * var6.field_1350) / Math.sqrt(var8 * var10);
                double var14 = var7.field_1352 * var6.field_1350 - var7.field_1350 * var6.field_1352;
                var4 = (float)(Math.signum(var14) * Math.acos(Math.min(1.0, Math.max(-1.0, var12))));
                float var16 = Math.min(1.0f, GlideState.ticks((class_1309)var0, var2) / 10.0f) * (float)Math.min(1.0, Math.sqrt(var8) / 0.3);
                var4 *= var16;
            }
        }
        var1.addGeckolibData(ANS_ROLL, Float.valueOf(var4));
        if (ANS_WATER && var1.field_53411 && WaterNear.touching((class_1297)var0)) {
            var1.field_53411 = false;
        }
    }

    @Inject(method={"applyRotations"}, at={@At(value="RETURN")}, require=0)
    private void actions$roll(RenderPassInfo<?> var1, class_4587 var2, float var3, CallbackInfo var4) {
        GeoRenderState geoRenderState;
        Float var5 = (Float)var1.getGeckolibData(ANS_ROLL);
        if (var5 != null && var5.floatValue() != 0.0f && ((geoRenderState = var1.renderState()) instanceof PlayerRenderState)) {
            PlayerRenderState var6 = (PlayerRenderState)geoRenderState;
            if (var6.field_53411) {
                var2.method_34425((Matrix4fc)new Matrix4f().rotationY(var5.floatValue()));
            }
        }
    }
}

