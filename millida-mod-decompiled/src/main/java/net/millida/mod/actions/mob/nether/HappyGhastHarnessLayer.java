/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_10186$class_10190
 *  net.minecraft.class_10192
 *  net.minecraft.class_10197
 *  net.minecraft.class_11259
 *  net.minecraft.class_11262
 *  net.minecraft.class_11659
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1799
 *  net.minecraft.class_310
 *  net.minecraft.class_3879
 *  net.minecraft.class_4587
 *  net.minecraft.class_5321
 *  net.minecraft.class_5602
 *  net.minecraft.class_9334
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package net.millida.mod.actions.mob.nether;

import java.util.Optional;
import net.millida.mod.actions.ActionsLayers;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10042;
import net.minecraft.class_10186;
import net.minecraft.class_10192;
import net.minecraft.class_10197;
import net.minecraft.class_11259;
import net.minecraft.class_11262;
import net.minecraft.class_11659;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_310;
import net.minecraft.class_3879;
import net.minecraft.class_4587;
import net.minecraft.class_5321;
import net.minecraft.class_5602;
import net.minecraft.class_9334;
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

public final class HappyGhastHarnessLayer<E extends class_1309>
extends GeoRenderLayer<MobAnimatable, E, class_10042> {
    private static final DataTicket<Data> DATA = DataTicket.create((String)"ans_happy_ghast_harness", Data.class);
    private static final String BONE = "body";
    private static final float SQUEEZED = 0.93529f;
    private static final float NORMAL = 0.99375f;
    private static final float HARNESS_CENTRE_Y = -8.048004f;
    private final ReplacedMobRenderer<?> owner;
    private class_11259 model;

    private HappyGhastHarnessLayer(GeoRenderer<MobAnimatable, E, class_10042> renderer, ReplacedMobRenderer<?> owner) {
        super(renderer);
        this.owner = owner;
    }

    public static void install() {
        ActionsLayers.register(renderer -> {
            ReplacedMobRenderer r;
            if (renderer instanceof ReplacedMobRenderer && ((MobAnimatable)(r = (ReplacedMobRenderer)((Object)renderer)).getAnimatable()).mob().type() == EntityTypes.HAPPY_GHAST) {
                r.withRenderLayer(new HappyGhastHarnessLayer(r, r));
            }
        });
    }

    public void addRenderData(MobAnimatable animatable, E entity, class_10042 renderState, float partialTick) {
        class_1799 body = entity != null && !entity.method_6109() ? entity.method_6118(class_1304.field_48824) : class_1799.field_8037;
        class_10192 equippable = (class_10192)body.method_58694(class_9334.field_54196);
        if (!(body.method_7960() || equippable == null || equippable.comp_3176().isEmpty() || HappyGhastHarnessLayer.hasName(entity, new String[]{"saddleless", "Saddleless"}))) {
            class_11262 state = new class_11262();
            state.field_59978 = body.method_7972();
            state.field_59979 = entity.method_5782();
            boolean fakeBaby = HappyGhastHarnessLayer.hasName(entity, new String[]{"baby", "Baby", "ghastlet", "Ghastlet", "smiley", "Smiley"});
            float squeeze = fakeBaby ? 0.99375f : 0.93529f;
            renderState.addGeckolibData(DATA, new Data(state.field_59978, state, squeeze));
        } else if (renderState.hasGeckolibData(DATA)) {
            renderState.addGeckolibData(DATA, new Data(class_1799.field_8037, new class_11262(), 1.0f));
        }
    }

    private static boolean hasName(class_1309 e, String ... names) {
        if (e != null && e.method_16914()) {
            String n = e.method_5797().getString();
            for (String s : names) {
                if (!s.equals(n)) continue;
                return true;
            }
            return false;
        }
        return false;
    }

    public void submitRenderTask(RenderPassInfo<class_10042> info, class_11659 collector) {
        Data data = (Data)info.getGeckolibData(DATA);
        FrameResult frame = (FrameResult)info.getGeckolibData(FrameResult.TICKET);
        if (data != null && !data.stack.method_7960() && frame != null) {
            class_10192 equippable = (class_10192)data.stack.method_58694(class_9334.field_54196);
            class_10197 equipment = this.equipmentRenderer();
            if (equippable != null && !equippable.comp_3176().isEmpty() && equipment != null) {
                GeoBone bone = null;
                for (RenderLayer layer : frame.layers()) {
                    Optional b;
                    BakedGeoModel model = this.getGeoModel().getBakedModel(layer.model());
                    if (Geo.missing(model) || !(b = model.getBone(BONE)).isPresent()) continue;
                    bone = (GeoBone)b.get();
                    break;
                }
                if (bone != null) {
                    if (this.model == null) {
                        this.model = new class_11259(class_310.method_1551().method_31974().method_32072(class_5602.field_59958));
                    }
                    class_4587 ps = info.poseStack();
                    ps.method_22903();
                    ps.method_23760().method_66521(info.getModelRenderMatrixPose());
                    EquipmentLayer.toBone(ps, bone, frame.pose());
                    float s = 1.0f / data.squeeze;
                    ps.method_22905(s, s, s);
                    ps.method_22905(-1.0f, -1.0f, 1.0f);
                    ps.method_46416(0.0f, 0.50300026f, 0.0f);
                    equipment.method_64077(class_10186.class_10190.field_59984, (class_5321)equippable.comp_3176().get(), (class_3879)this.model, (Object)data.state, data.stack, ps, collector, info.packedLight(), ((class_10042)info.renderState()).field_61821);
                    ps.method_22909();
                }
            }
        }
    }

    private class_10197 equipmentRenderer() {
        for (GeoRenderLayer layer : this.owner.getRenderLayers()) {
            if (!(layer instanceof EquipmentLayer)) continue;
            EquipmentLayer e = (EquipmentLayer)layer;
            return e.equipmentRenderer();
        }
        return null;
    }

    private record Data(class_1799 stack, class_11262 state, float squeeze) {
    }
}

