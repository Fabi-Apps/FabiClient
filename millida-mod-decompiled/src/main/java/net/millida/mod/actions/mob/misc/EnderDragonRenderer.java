/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10042
 *  net.minecraft.class_11659
 *  net.minecraft.class_11785
 *  net.minecraft.class_12075
 *  net.minecraft.class_12249
 *  net.minecraft.class_1510
 *  net.minecraft.class_1511
 *  net.minecraft.class_1921
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  net.minecraft.class_4608
 *  net.minecraft.class_5617
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_5819
 *  net.minecraft.class_7833
 *  net.minecraft.class_892
 *  net.minecraft.class_895
 *  net.minecraft.class_9848
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  software.bernie.geckolib.animation.state.BoneSnapshot
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 */
package net.millida.mod.actions.mob.misc;

import java.util.ArrayList;
import java.util.Map;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.RenderKind;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.render.BedrockTextures;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10017;
import net.minecraft.class_10042;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_12075;
import net.minecraft.class_12249;
import net.minecraft.class_1510;
import net.minecraft.class_1511;
import net.minecraft.class_1921;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_4608;
import net.minecraft.class_5617;
import net.minecraft.class_5819;
import net.minecraft.class_7833;
import net.minecraft.class_892;
import net.minecraft.class_895;
import net.minecraft.class_9848;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class EnderDragonRenderer
extends ReplacedMobRenderer<class_1510> {
    private static final class_2960 EXPLODING = class_2960.method_60656((String)"textures/entity/enderdragon/dragon_exploding.png");
    private static final DataTicket<class_243> BEAM = DataTicket.create((String)"ans_dragon_beam", class_243.class);
    private static final DataTicket<Float> DEATH = DataTicket.create((String)"ans_dragon_death", Float.class);
    private static final DataTicket<Float> YAW = DataTicket.create((String)"ans_dragon_yaw", Float.class);
    private static final DataTicket<Float> PITCH = DataTicket.create((String)"ans_dragon_pitch", Float.class);
    private static final DataTicket<Float> AGE = DataTicket.create((String)"ans_dragon_age", Float.class);
    private static final float HALF_SQRT_3 = (float)(Math.sqrt(3.0) / 2.0);

    public EnderDragonRenderer(class_5617.class_5618 context, AnimatedMob<class_1510> mob, class_5617<class_1510> vanilla) {
        super(context, mob, vanilla);
    }

    protected boolean affectedByCulling(class_1510 entity) {
        return false;
    }

    @Override
    public void addRenderData(MobAnimatable animatable, class_1510 entity, class_10042 renderState, float partialTick) {
        super.addRenderData(animatable, entity, renderState, partialTick);
        if (entity != null) {
            renderState.field_53446 = entity.field_52493.method_61485(0, partialTick).comp_2917();
            class_1511 crystal = entity.field_7024;
            class_243 beam = crystal == null ? class_243.field_1353 : crystal.method_30950(partialTick).method_1031(0.0, (double)class_892.method_23155((float)((float)crystal.field_7034 + partialTick)), 0.0).method_1020(entity.method_30950(partialTick));
            renderState.addGeckolibData(BEAM, beam);
            renderState.addGeckolibData(DEATH, Float.valueOf(entity.field_7031 > 0 ? (float)entity.field_7031 + partialTick : 0.0f));
            renderState.addGeckolibData(YAW, Float.valueOf(entity.field_52493.method_61485(7, partialTick).comp_2917()));
            renderState.addGeckolibData(PITCH, Float.valueOf((float)(entity.field_52493.method_61485(5, partialTick).comp_2916() - entity.field_52493.method_61485(10, partialTick).comp_2916()) * 10.0f));
            renderState.addGeckolibData(AGE, Float.valueOf((float)entity.field_6012 + partialTick));
        }
    }

    @Override
    public void submitRenderTasks(RenderPassInfo<class_10042> info, class_11785 renderTasks, class_1921 renderType) {
        Float death = (Float)info.getGeckolibData(DEATH);
        FrameResult frame = (FrameResult)info.getGeckolibData(FrameResult.TICKET);
        if (renderType != null && death != null && !(death.floatValue() <= 0.0f) && frame != null && !((class_10042)info.renderState()).field_53333) {
            BakedGeoModel model;
            RenderLayer body = null;
            for (RenderLayer layer : frame.layers()) {
                if (EXPLODING.equals((Object)layer.texture())) continue;
                body = layer;
                break;
            }
            if (body != null && !Geo.missing(model = this.getGeoModel().getBakedModel(body.model()))) {
                boolean emissive = body.kindOf("body") == RenderKind.EMISSIVE_ALPHA;
                class_2960 texture = emissive ? BedrockTextures.emissiveSplit(body.texture()).plain() : BedrockTextures.resolve(body.texture());
                int alpha = class_9848.method_61317((float)(1.0f - death.floatValue() / 200.0f));
                int light = info.packedLight();
                RenderLayer layer = body;
                renderTasks.method_73483(info.poseStack(), Mc.cutoutDissolve(texture, EXPLODING), (pose, buffer) -> {
                    class_4587 ps = info.poseStack();
                    ps.method_22903();
                    ps.method_23760().method_66521(pose);
                    EnderDragonRenderer.posed(model, frame.pose(), layer, () -> model.render(info, buffer, light, class_4608.field_21444, alpha));
                    ps.method_22909();
                });
                if (emissive) {
                    class_2960 glow = BedrockTextures.emissiveSplit(body.texture()).tinted();
                    renderTasks.method_73483(info.poseStack(), class_12249.method_76002((class_2960)glow), (pose, buffer) -> {
                        class_4587 ps = info.poseStack();
                        ps.method_22903();
                        ps.method_23760().method_66521(pose);
                        EnderDragonRenderer.posed(model, frame.pose(), layer, () -> model.render(info, buffer, light, class_4608.field_21444, -1));
                        ps.method_22909();
                    });
                }
            }
        } else {
            super.submitRenderTasks(info, renderTasks, renderType);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void posed(BakedGeoModel model, MobPose pose, RenderLayer layer, Runnable render) {
        ArrayList<BoneSnapshot> applied = new ArrayList<BoneSnapshot>();
        try {
            for (Object boneIter : (((Map)model.boneLookup().get()).values())) {
                GeoBone bone = (GeoBone)boneIter;
                boolean hidden;
                float[] v = pose.get(bone.name());
                boolean bl = hidden = !layer.visible(bone.name());
                if (v == null && !hidden) continue;
                BoneSnapshot s = BoneSnapshot.create((GeoBone)bone);
                if (v != null) {
                    s.setRotation(v[0], v[1], v[2]);
                    s.setTranslation(v[3], v[4], v[5]);
                    s.setScale(v[6], v[7], v[8]);
                }
                if (hidden) {
                    s.skipRender(true);
                }
                s.apply();
                applied.add(s);
            }
            render.run();
        }
        finally {
            for (BoneSnapshot sx : applied) {
                sx.cleanup();
            }
        }
    }

    public void submit(class_10042 state, class_4587 poseStack, class_11659 collector, class_12075 camera) {
        class_243 beam;
        super.method_3936((class_10042)((class_10017)state), poseStack, collector, camera);
        Float death = (Float)state.getGeckolibData(DEATH);
        Float age = (Float)state.getGeckolibData(AGE);
        if (death != null && death.floatValue() > 0.0f) {
            Float yaw = (Float)state.getGeckolibData(YAW);
            Float pitch = (Float)state.getGeckolibData(PITCH);
            poseStack.method_22903();
            Gfx.rotate(poseStack, (Quaternionfc)class_7833.field_40716.rotationDegrees(-(yaw == null ? 0.0f : yaw.floatValue())));
            Gfx.rotate(poseStack, (Quaternionfc)class_7833.field_40714.rotationDegrees(pitch == null ? 0.0f : pitch.floatValue()));
            poseStack.method_46416(0.0f, 0.0f, 1.0f);
            poseStack.method_22905(-1.0f, -1.0f, 1.0f);
            poseStack.method_46416(0.0f, -1.501f, 0.0f);
            poseStack.method_46416(0.0f, -1.0f, -2.0f);
            EnderDragonRenderer.submitRays(poseStack, death.floatValue() / 200.0f, collector);
            poseStack.method_22909();
        }
        if ((beam = (class_243)state.getGeckolibData(BEAM)) != null && beam != class_243.field_1353) {
            class_895.method_3917((float)((float)beam.field_1352), (float)((float)beam.field_1351), (float)((float)beam.field_1350), (float)(age == null ? 0.0f : age.floatValue()), (class_4587)poseStack, (class_11659)collector, (int)state.field_61820);
        }
    }

    private static void submitRays(class_4587 poseStack, float deathTime, class_11659 collector) {
        collector.method_73483(poseStack, class_12249.method_76005(), (pose, buffer) -> {
            float overDrive = Math.min(deathTime > 0.8f ? (deathTime - 0.8f) / 0.2f : 0.0f, 1.0f);
            int innerColor = class_9848.method_61318((float)(1.0f - overDrive), (float)1.0f, (float)1.0f, (float)1.0f);
            class_5819 random = Mc.threadRandom(432L);
            Vector3f origin = new Vector3f();
            Vector3f outerLeft = new Vector3f();
            Vector3f outerRight = new Vector3f();
            Vector3f outerBottom = new Vector3f();
            Quaternionf rot = new Quaternionf();
            int rayCount = class_3532.method_15375((float)((deathTime + deathTime * deathTime) / 2.0f * 60.0f));
            for (int i = 0; i < rayCount; ++i) {
                rot.rotationXYZ(random.method_43057() * ((float)Math.PI * 2), random.method_43057() * ((float)Math.PI * 2), random.method_43057() * ((float)Math.PI * 2)).rotateXYZ(random.method_43057() * ((float)Math.PI * 2), random.method_43057() * ((float)Math.PI * 2), random.method_43057() * ((float)Math.PI * 2) + deathTime * 1.5707964f);
                pose.method_67798((Quaternionfc)rot);
                float length = random.method_43057() * 20.0f + 5.0f + overDrive * 10.0f;
                float width = random.method_43057() * 2.0f + 1.0f + overDrive * 2.0f;
                outerLeft.set(-HALF_SQRT_3 * width, length, -0.5f * width);
                outerRight.set(HALF_SQRT_3 * width, length, -0.5f * width);
                outerBottom.set(0.0f, length, width);
                buffer.method_61032(pose, origin).method_39415(innerColor);
                buffer.method_61032(pose, outerLeft).method_39415(0xFF00FF);
                buffer.method_61032(pose, outerRight).method_39415(0xFF00FF);
                buffer.method_61032(pose, origin).method_39415(innerColor);
                buffer.method_61032(pose, outerRight).method_39415(0xFF00FF);
                buffer.method_61032(pose, outerBottom).method_39415(0xFF00FF);
                buffer.method_61032(pose, origin).method_39415(innerColor);
                buffer.method_61032(pose, outerBottom).method_39415(0xFF00FF);
                buffer.method_61032(pose, outerLeft).method_39415(0xFF00FF);
            }
        });
    }
}

