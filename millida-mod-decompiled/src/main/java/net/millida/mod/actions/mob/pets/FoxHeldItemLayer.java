/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_10444
 *  net.minecraft.class_11659
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_7833
 *  net.minecraft.class_811
 *  org.joml.Quaternionfc
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package net.millida.mod.actions.mob.pets;

import java.util.Optional;
import net.millida.mod.actions.ActionsLayers;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10042;
import net.minecraft.class_10444;
import net.minecraft.class_11659;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_7833;
import net.minecraft.class_811;
import org.joml.Quaternionfc;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class FoxHeldItemLayer<E extends class_1309>
extends GeoRenderLayer<MobAnimatable, E, class_10042> {
    private static final DataTicket<class_10444> ITEM = DataTicket.create((String)"ans_fox_held_item", class_10444.class);
    private static final String BONE = "held_item";

    private FoxHeldItemLayer(GeoRenderer<MobAnimatable, E, class_10042> renderer) {
        super(renderer);
    }

    public static void install() {
        ActionsLayers.register(renderer -> {
            ReplacedMobRenderer r;
            if (renderer instanceof ReplacedMobRenderer && ((MobAnimatable)(r = (ReplacedMobRenderer)((Object)renderer)).getAnimatable()).mob().type() == EntityTypes.FOX) {
                r.withRenderLayer(new FoxHeldItemLayer(r));
            }
        });
    }

    public void addRenderData(MobAnimatable animatable, E entity, class_10042 renderState, float partialTick) {
        class_1799 stack = entity == null ? class_1799.field_8037 : entity.method_6118(class_1304.field_6173);
        class_10444 state = new class_10444();
        if (!stack.method_7960()) {
            class_310.method_1551().method_65386().method_65597(state, stack, class_811.field_4318, entity);
        }
        if (!state.method_65606() || renderState.hasGeckolibData(ITEM)) {
            renderState.addGeckolibData(ITEM, state);
        }
    }

    public void submitRenderTask(RenderPassInfo<class_10042> info, class_11659 collector) {
        class_10444 item = (class_10444)info.getGeckolibData(ITEM);
        FrameResult frame = (FrameResult)info.getGeckolibData(FrameResult.TICKET);
        if (item != null && !item.method_65606() && frame != null) {
            GeoBone bone = null;
            for (RenderLayer layer : frame.layers()) {
                Optional b;
                BakedGeoModel model = this.getGeoModel().getBakedModel(layer.model());
                if (Geo.missing(model) || !(b = model.getBone(BONE)).isPresent()) continue;
                bone = (GeoBone)b.get();
                break;
            }
            if (bone != null) {
                class_4587 ps = info.poseStack();
                ps.method_22903();
                ps.method_23760().method_66521(info.getModelRenderMatrixPose());
                EquipmentLayer.toBone(ps, bone, frame.pose());
                ps.method_22905(-1.0f, -1.0f, 1.0f);
                Gfx.rotate(ps, (Quaternionfc)class_7833.field_40714.rotationDegrees(90.0f));
                item.method_65604(ps, collector, info.packedLight(), class_4608.field_21444, ((class_10042)info.renderState()).field_61821);
                ps.method_22909();
            }
        }
    }
}

