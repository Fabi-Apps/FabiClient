/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_11785
 *  net.minecraft.class_1297
 *  net.minecraft.class_1921
 *  net.minecraft.class_4587
 *  net.minecraft.class_5617
 *  net.minecraft.class_5617$class_5618
 *  net.minecraft.class_7833
 *  net.minecraft.class_897
 *  org.joml.Quaternionfc
 *  software.bernie.geckolib.animatable.GeoAnimatable
 *  software.bernie.geckolib.animatable.manager.AnimatableManager
 *  software.bernie.geckolib.constant.DataTickets
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoReplacedEntityRenderer
 *  software.bernie.geckolib.renderer.base.BoneSnapshots
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 */
package net.millida.mod.actions.render;

import java.lang.reflect.Field;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.bedrock.EntityBundles;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.render.LayerSubmitter;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.MobGeoModel;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10017;
import net.minecraft.class_11785;
import net.minecraft.class_1297;
import net.minecraft.class_1921;
import net.minecraft.class_4587;
import net.minecraft.class_5617;
import net.minecraft.class_7833;
import net.minecraft.class_897;
import org.joml.Quaternionfc;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.manager.AnimatableManager;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoReplacedEntityRenderer;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public class ReplacedEntityRenderer<E extends class_1297>
extends GeoReplacedEntityRenderer<MobAnimatable, E, class_10017> {
    private static final DataTicket<EntityRuntime> RUNTIME = DataTicket.create((String)"ans_runtime_entity", EntityRuntime.class);
    private static final DataTicket<Float> YAW = DataTicket.create((String)"ans_yaw", Float.class);
    protected final AnimatedMob<E> mob;
    private boolean failed;

    public ReplacedEntityRenderer(class_5617.class_5618 context, AnimatedMob<E> mob, class_5617<E> vanilla) {
        super(context, (GeoModel)new MobGeoModel(mob), (MobAnimatable)((GeoAnimatable)new MobAnimatable(mob)));
        this.mob = mob;
        this.field_4673 = Float.isNaN(mob.shadowRadius()) ? ReplacedEntityRenderer.vanillaShadow(context, vanilla) : mob.shadowRadius();
    }

    private static float vanillaShadow(class_5617.class_5618 context, class_5617<?> vanilla) {
        if (vanilla == null) {
            return 0.0f;
        }
        try {
            class_897 renderer = vanilla.create(context);
            Field f = class_897.class.getDeclaredField("shadowRadius");
            f.setAccessible(true);
            return f.getFloat(renderer);
        }
        catch (ReflectiveOperationException | RuntimeException var4) {
            return 0.0f;
        }
    }

    public void addRenderData(MobAnimatable animatable, E entity, class_10017 renderState, float partialTick) {
        if (entity != null) {
            renderState.addGeckolibData(YAW, Float.valueOf(this.mob.yaw((class_1297)entity, partialTick)));
            EntityBundle bundle = EntityBundles.get(this.mob.id(), this.mob.bundleFor((class_1297)entity));
            AnimatableManager manager = (AnimatableManager)renderState.getGeckolibData(DataTickets.ANIMATABLE_MANAGER);
            if (bundle != null && manager != null) {
                EntityRuntime runtime = (EntityRuntime)manager.getAnimatableData(RUNTIME);
                if (runtime == null || runtime.bundle() != bundle) {
                    runtime = new EntityRuntime(this.mob.id(), bundle);
                    manager.setAnimatableData(RUNTIME, (Object)runtime);
                }
                try {
                    renderState.addGeckolibData(FrameResult.TICKET, runtime.tick((class_1297)entity, partialTick, (GeoRenderState)renderState));
                    if (ReplacedMobRenderer.debug) {
                        ReplacedMobRenderer.DEBUG_RUNTIMES.put(entity.method_5628(), runtime);
                    }
                }
                catch (RuntimeException var9) {
                    if (!this.failed) {
                        ActionsCommon.LOGGER.error("[ans] {} failed to animate {}; drawing its rest pose (logged once)", new Object[]{this.mob, entity, var9});
                    }
                    this.failed = true;
                }
            }
        }
    }

    public void applyAnimationControllers(RenderPassInfo<class_10017> renderPassInfo, BoneSnapshots snapshots) {
        LayerSubmitter.applyPose((FrameResult)renderPassInfo.getGeckolibData(FrameResult.TICKET), snapshots);
    }

    public void submitRenderTasks(RenderPassInfo<class_10017> renderPassInfo, class_11785 renderTasks, class_1921 renderType) {
        if (renderType != null) {
            FrameResult frame = (FrameResult)renderPassInfo.getGeckolibData(FrameResult.TICKET);
            if (frame == null) {
                super.submitRenderTasks(renderPassInfo, renderTasks, renderType);
            } else {
                LayerSubmitter.submit(this.getGeoModel(), renderPassInfo, renderTasks, frame, ((class_10017)renderPassInfo.renderState()).field_53333);
            }
        }
    }

    protected void applyRotations(RenderPassInfo<class_10017> renderPassInfo, class_4587 poseStack, float nativeScale) {
        float yaw = ((Float)((class_10017)renderPassInfo.renderState()).getOrDefaultGeckolibData(YAW, Float.valueOf(0.0f))).floatValue();
        Gfx.rotate(poseStack, (Quaternionfc)class_7833.field_40716.rotationDegrees(180.0f - yaw));
    }

    public void scaleModelForRender(RenderPassInfo<class_10017> renderPassInfo, float widthScale, float heightScale) {
        super.scaleModelForRender(renderPassInfo, widthScale, heightScale);
        FrameResult frame = (FrameResult)renderPassInfo.getGeckolibData(FrameResult.TICKET);
        if (frame != null && (frame.scaleX() != 1.0f || frame.scaleY() != 1.0f || frame.scaleZ() != 1.0f)) {
            renderPassInfo.poseStack().method_22905(frame.scaleX(), frame.scaleY(), frame.scaleZ());
        }
    }

    protected float method_55831(class_10017 renderState) {
        FrameResult frame = (FrameResult)renderState.getGeckolibData(FrameResult.TICKET);
        float scale = frame == null ? 1.0f : Math.max(frame.scaleX(), frame.scaleZ());
        return this.field_4673 * scale;
    }
}

