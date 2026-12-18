/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_11785
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1921
 *  net.minecraft.class_4050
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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.EntityBundle;
import net.millida.mod.actions.bedrock.EntityBundles;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.equipment.EquipmentLayer;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.render.LayerSubmitter;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.MobGeoModel;
import net.minecraft.class_10042;
import net.minecraft.class_11785;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1921;
import net.minecraft.class_4050;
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

public class ReplacedMobRenderer<E extends class_1309>
extends GeoReplacedEntityRenderer<MobAnimatable, E, class_10042> {
    private static final DataTicket<EntityRuntime> RUNTIME = DataTicket.create((String)"ans_runtime", EntityRuntime.class);
    private static final int FULL_BRIGHT = 0xF000F0;
    protected final AnimatedMob<E> mob;
    private boolean failed;
    public static boolean debug;
    public static final Map<Integer, EntityRuntime> DEBUG_RUNTIMES;
    static final boolean BEDROCK_BED_POSITION;

    public ReplacedMobRenderer(class_5617.class_5618 context, AnimatedMob<E> mob, class_5617<E> vanilla) {
        super(context, (GeoModel)new MobGeoModel(mob), (MobAnimatable)((GeoAnimatable)new MobAnimatable(mob)));
        this.mob = mob;
        this.field_4673 = Float.isNaN(mob.shadowRadius()) ? ReplacedMobRenderer.vanillaShadow(context, vanilla) : mob.shadowRadius();
        this.withRenderLayer(new EquipmentLayer(this, context, MobEquipment.get(mob.type())));
    }

    private static float vanillaShadow(class_5617.class_5618 context, class_5617<?> vanilla) {
        if (vanilla == null) {
            return 0.5f;
        }
        try {
            class_897 renderer = vanilla.create(context);
            Field f = class_897.class.getDeclaredField("shadowRadius");
            f.setAccessible(true);
            return f.getFloat(renderer);
        }
        catch (ReflectiveOperationException | RuntimeException var4) {
            return 0.5f;
        }
    }

    public void addRenderData(MobAnimatable animatable, E entity, class_10042 renderState, float partialTick) {
        if (entity != null) {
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
                    if (debug) {
                        DEBUG_RUNTIMES.put(entity.method_5628(), runtime);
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

    public void applyAnimationControllers(RenderPassInfo<class_10042> renderPassInfo, BoneSnapshots snapshots) {
        LayerSubmitter.applyPose((FrameResult)renderPassInfo.getGeckolibData(FrameResult.TICKET), snapshots);
    }

    public void submitRenderTasks(RenderPassInfo<class_10042> renderPassInfo, class_11785 renderTasks, class_1921 renderType) {
        if (renderType != null) {
            FrameResult frame = (FrameResult)renderPassInfo.getGeckolibData(FrameResult.TICKET);
            if (frame == null) {
                super.submitRenderTasks(renderPassInfo, renderTasks, renderType);
            } else {
                LayerSubmitter.submit(this.getGeoModel(), renderPassInfo, renderTasks, frame, ((class_10042)renderPassInfo.renderState()).field_53333);
            }
        }
    }

    public void scaleModelForRender(RenderPassInfo<class_10042> renderPassInfo, float widthScale, float heightScale) {
        float age = ((class_10042)renderPassInfo.renderState()).field_53454;
        super.scaleModelForRender(renderPassInfo, widthScale * age, heightScale * age);
        FrameResult frame = (FrameResult)renderPassInfo.getGeckolibData(FrameResult.TICKET);
        if (frame != null && (frame.scaleX() != 1.0f || frame.scaleY() != 1.0f || frame.scaleZ() != 1.0f)) {
            renderPassInfo.poseStack().method_22905(frame.scaleX(), frame.scaleY(), frame.scaleZ());
        }
    }

    protected float getShadowRadius(class_10042 renderState) {
        FrameResult frame = (FrameResult)renderState.getGeckolibData(FrameResult.TICKET);
        float scale = frame == null ? 1.0f : Math.max(frame.scaleX(), frame.scaleZ());
        return this.field_4673 * renderState.field_53454 * scale;
    }

    protected void applyRotations(RenderPassInfo<class_10042> renderPassInfo, class_4587 poseStack, float nativeScale) {
        class_10042 state = (class_10042)renderPassInfo.renderState();
        if (state.field_53463 != null && state.getGeckolibData((DataTicket)DataTickets.ENTITY_POSE) == class_4050.field_18078 && state.field_53449 <= 0.0f) {
            Gfx.rotate(poseStack, (Quaternionfc)class_7833.field_40716.rotationDegrees(-state.field_53463.method_10144()));
        } else {
            super.applyRotations(renderPassInfo, poseStack, nativeScale);
        }
    }

    public void adjustRenderPose(RenderPassInfo<class_10042> renderPassInfo) {
        class_10042 state = (class_10042)renderPassInfo.renderState();
        if (BEDROCK_BED_POSITION && state.field_53463 != null && !(state.field_53449 > 0.0f) && state.getGeckolibData((DataTicket)DataTickets.ENTITY_POSE) == class_4050.field_18078) {
            FrameResult frame = (FrameResult)renderPassInfo.getGeckolibData(FrameResult.TICKET);
            float sx = Math.max(1.0E-4f, state.field_53454 * (frame == null ? 1.0f : frame.scaleX()));
            float sz = Math.max(1.0E-4f, state.field_53454 * (frame == null ? 1.0f : frame.scaleZ()));
            class_4587 poseStack = renderPassInfo.poseStack();
            poseStack.method_46416((float)(-state.field_53463.method_10148()) * 0.5f / sx, 0.0f, (float)(-state.field_53463.method_10165()) * 0.5f / sz);
            this.applyRotations(renderPassInfo, poseStack, state.field_53453);
            poseStack.method_46416(0.0f, 0.01f, 0.0f);
        } else {
            super.adjustRenderPose(renderPassInfo);
        }
    }

    protected float getDeathMaxRotation(GeoRenderState renderState) {
        if (!this.mob.vanillaDeathRotation()) {
            return 0.0f;
        }
        return Float.isNaN(this.mob.deathRotation()) ? super.getDeathMaxRotation(renderState) : this.mob.deathRotation();
    }

    static {
        DEBUG_RUNTIMES = new ConcurrentHashMap<Integer, EntityRuntime>();
        BEDROCK_BED_POSITION = !"false".equalsIgnoreCase(System.getProperty("ans.bedrockBedPosition", "true"));
    }
}

