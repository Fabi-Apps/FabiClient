/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_10186$class_10190
 *  net.minecraft.class_10192
 *  net.minecraft.class_10197
 *  net.minecraft.class_11659
 *  net.minecraft.class_1304
 *  net.minecraft.class_1657
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_5321
 *  net.minecraft.class_5602
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_563
 *  net.minecraft.class_8685
 *  net.minecraft.class_9334
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package net.millida.mod.actions.mob.player;

import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.mob.player.PlayerRenderState;
import net.millida.mod.actions.mob.player.PlayerRenderer;
import net.millida.mod.actions.render.MobAnimatable;
import net.minecraft.class_10042;
import net.minecraft.class_10186;
import net.minecraft.class_10192;
import net.minecraft.class_10197;
import net.minecraft.class_11659;
import net.minecraft.class_1304;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_5321;
import net.minecraft.class_5602;
import net.minecraft.class_5617;
import net.minecraft.class_563;
import net.minecraft.class_8685;
import net.minecraft.class_9334;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class PlayerWingsLayer
extends GeoRenderLayer<MobAnimatable, class_1657, class_10042> {
    private final class_563 model;
    private final class_10197 equipment;

    PlayerWingsLayer(PlayerRenderer renderer, class_5617.class_5618 context) {
        super((GeoRenderer)renderer);
        this.model = new class_563(context.method_32167(class_5602.field_27559));
        this.equipment = context.method_64072();
    }

    public void submitRenderTask(RenderPassInfo<class_10042> info, class_11659 collector) {
        GeoRenderState geoRenderState = info.renderState();
        if (geoRenderState instanceof PlayerRenderState) {
            Attachables.FrameList attached;
            class_1799 chest;
            class_10192 equippable;
            PlayerRenderState s = (PlayerRenderState)geoRenderState;
            if (!(s.field_53333 || s.isSpectator || (equippable = (class_10192)(chest = s.field_53418).method_58694(class_9334.field_54196)) == null || equippable.comp_3176().isEmpty() || (attached = (Attachables.FrameList)info.getGeckolibData(Attachables.FrameList.TICKET)) != null && attached.frames().stream().anyMatch(f -> f.javaSlot() == class_1304.field_6174))) {
                GeoBone body;
                FrameResult frame = (FrameResult)info.getGeckolibData(FrameResult.TICKET);
                GeoBone geoBone = body = frame == null ? null : PlayerRenderer.bone(this.getGeoModel(), frame, "body");
                if (body != null) {
                    class_4587 ps = info.poseStack();
                    ps.method_22903();
                    ps.method_23760().method_66521(info.getModelRenderMatrixPose());
                    EquipmentLayer.toBone(ps, body, frame.pose());
                    ps.method_22905(-1.0f, -1.0f, 1.0f);
                    ps.method_46416(0.0f, 0.0f, 0.125f);
                    this.equipment.method_64078(class_10186.class_10190.field_54127, (class_5321)equippable.comp_3176().get(), (class_3879)this.model, (Object)s, chest, ps, collector, info.packedLight(), PlayerWingsLayer.texture(s), s.field_61821, 0);
                    ps.method_22909();
                }
            }
        }
    }

    private static class_2960 texture(PlayerRenderState s) {
        class_8685 skin = s.skin;
        if (skin.comp_1628() != null) {
            return skin.comp_1628().comp_3627();
        }
        return skin.comp_1627() != null && s.showCape ? skin.comp_1627().comp_3627() : null;
    }
}

