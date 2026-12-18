/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10051
 *  net.minecraft.class_11659
 *  net.minecraft.class_11785
 *  net.minecraft.class_1453$class_7989
 *  net.minecraft.class_1657
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_5602
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_584
 *  net.minecraft.class_584$class_585
 *  net.minecraft.class_930
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package net.millida.mod.actions.mob.player;

import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.mob.player.PlayerRenderState;
import net.millida.mod.actions.mob.player.PlayerRenderer;
import net.millida.mod.actions.render.MobAnimatable;
import net.minecraft.class_10051;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_1453;
import net.minecraft.class_1657;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5602;
import net.minecraft.class_5617;
import net.minecraft.class_584;
import net.minecraft.class_930;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class ShoulderParrotLayer
extends GeoRenderLayer<MobAnimatable, class_1657, GeoRenderState> {
    private final class_584 model;

    ShoulderParrotLayer(PlayerRenderer var1, class_5617.class_5618 var2) {
        super((GeoRenderer)var1);
        this.model = new class_584(var2.method_32167(class_5602.field_27619));
    }

    public void submitRenderTask(RenderPassInfo<GeoRenderState> var1, class_11659 var2) {
        GeoRenderState geoRenderState = var1.renderState();
        if (geoRenderState instanceof PlayerRenderState) {
            PlayerRenderState var3 = (PlayerRenderState)geoRenderState;
            if (!(var3.field_53333 || var3.isSpectator || var3.parrotOnLeftShoulder == null && var3.parrotOnRightShoulder == null)) {
                GeoBone var5;
                FrameResult var6 = (FrameResult)var1.getGeckolibData(FrameResult.TICKET);
                GeoBone geoBone = var5 = var6 == null ? null : PlayerRenderer.bone(this.getGeoModel(), var6, "body");
                if (var5 != null) {
                    if (var3.parrotOnLeftShoulder != null) {
                        this.submit(var1, var2, var6, var5, var3, var3.parrotOnLeftShoulder, true);
                    }
                    if (var3.parrotOnRightShoulder != null) {
                        this.submit(var1, var2, var6, var5, var3, var3.parrotOnRightShoulder, false);
                    }
                }
            }
        }
    }

    private void submit(RenderPassInfo<GeoRenderState> var1, class_11659 var2, FrameResult var3, GeoBone var4, PlayerRenderState var5, class_1453.class_7989 var6, boolean var7) {
        class_4587 var8 = var1.poseStack();
        var8.method_22903();
        var8.method_23760().method_66521(var1.getModelRenderMatrixPose());
        EquipmentLayer.toBone(var8, var4, var3.pose());
        var8.method_22905(-1.0f, -1.0f, 1.0f);
        var8.method_46416(var7 ? 0.4f : -0.4f, -1.5f, 0.0f);
        class_10051 var9 = new class_10051();
        var9.field_53512 = class_584.class_585.field_3464;
        var9.field_53328 = var5.field_53328;
        var9.field_53450 = var5.field_53450;
        var9.field_53451 = var5.field_53451;
        var9.field_53447 = var5.field_53447;
        var9.field_53448 = var5.field_53448;
        Gfx.submitModel((class_11785)var2, this.model, var9, var8, class_930.method_47906((class_1453.class_7989)var6), var1.packedLight(), class_4608.field_21444, var5.field_61821);
        var8.method_22909();
    }
}

