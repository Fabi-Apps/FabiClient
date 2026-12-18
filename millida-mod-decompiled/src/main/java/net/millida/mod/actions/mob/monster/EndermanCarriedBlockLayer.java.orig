/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_11659
 *  net.minecraft.class_1309
 *  net.minecraft.class_2680
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_7833
 *  org.joml.Quaternionfc
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package net.millida.mod.actions.mob.monster;

import java.util.Optional;
import net.millida.mod.actions.ActionsLayers;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.compat.Mobs;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10042;
import net.minecraft.class_11659;
import net.minecraft.class_1309;
import net.minecraft.class_2680;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_7833;
import org.joml.Quaternionfc;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public final class EndermanCarriedBlockLayer<E extends class_1309>
extends GeoRenderLayer<MobAnimatable, E, class_10042> {
    private static final DataTicket<Object> BLOCK = DataTicket.create((String)"ans_enderman_block", Object.class);
    private static final String BONE = "fakearms";
    private static final float DY = 0.03125f;
    private static final float DZ = -0.125f;
    private static final float ADULT_PIVOT_Y = 13.5f;

    private EndermanCarriedBlockLayer(GeoRenderer<MobAnimatable, E, class_10042> renderer) {
        super(renderer);
    }

    public static void install() {
        ActionsLayers.register(renderer -> {
            ReplacedMobRenderer r;
            if (renderer instanceof ReplacedMobRenderer && ((MobAnimatable)(r = (ReplacedMobRenderer)((Object)renderer)).getAnimatable()).mob().type() == EntityTypes.ENDERMAN) {
                r.withRenderLayer(new EndermanCarriedBlockLayer(r));
            }
        });
    }

    public void addRenderData(MobAnimatable animatable, E entity, class_10042 renderState, float partialTick) {
        class_2680 carried = Mobs.carriedBlock(entity);
        if (carried == null) {
            if (renderState.hasGeckolibData(BLOCK)) {
                renderState.addGeckolibData(BLOCK, (Object)Boolean.FALSE);
            }
        } else {
            renderState.addGeckolibData(BLOCK, Mc.carriedBlock(carried));
        }
    }

    public void submitRenderTask(RenderPassInfo<class_10042> info, class_11659 collector) {
        Object block = info.getGeckolibData(BLOCK);
        FrameResult frame = (FrameResult)info.getGeckolibData(FrameResult.TICKET);
        if (block != null && !Mc.carriedEmpty(block) && frame != null) {
            GeoBone bone = null;
            for (RenderLayer layer : frame.layers()) {
                Optional b;
                BakedGeoModel model = this.getGeoModel().getBakedModel(layer.model());
                if (Geo.missing(model) || !layer.visible(BONE) || !(b = model.getBone(BONE)).isPresent()) continue;
                bone = (GeoBone)b.get();
                break;
            }
            if (bone != null) {
                class_4587 ps = info.poseStack();
                ps.method_22903();
                ps.method_23760().method_66521(info.getModelRenderMatrixPose());
                EquipmentLayer.toBone(ps, bone, frame.pose());
                ps.method_22905(-1.0f, -1.0f, 1.0f);
                float s = Math.abs(bone.pivotY()) / 13.5f;
                if (s > 0.01f && Math.abs(s - 1.0f) > 0.05f) {
                    ps.method_22905(s, s, s);
                }
                ps.method_46416(0.0f, 0.03125f, -0.125f);
                Gfx.rotate(ps, (Quaternionfc)class_7833.field_40714.rotationDegrees(20.0f));
                Gfx.rotate(ps, (Quaternionfc)class_7833.field_40716.rotationDegrees(45.0f));
                ps.method_46416(0.25f, 0.1875f, 0.25f);
                ps.method_22905(-0.5f, -0.5f, 0.5f);
                Gfx.rotate(ps, (Quaternionfc)class_7833.field_40716.rotationDegrees(90.0f));
                Mc.submitCarried(block, ps, collector, info.packedLight(), class_4608.field_21444, ((class_10042)info.renderState()).field_61821);
                ps.method_22909();
            }
        }
    }
}

