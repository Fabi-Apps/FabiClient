/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10042
 *  net.minecraft.class_11659
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1577
 *  net.minecraft.class_243
 *  net.minecraft.class_3532
 *  net.minecraft.class_4587
 *  net.minecraft.class_907
 *  software.bernie.geckolib.constant.dataticket.DataTicket
 *  software.bernie.geckolib.renderer.base.GeoRenderer
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package net.millida.mod.actions.mob.aquatic;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsLayers;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.render.MobAnimatable;
import net.millida.mod.actions.render.ReplacedMobRenderer;
import net.minecraft.class_10042;
import net.minecraft.class_11659;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1577;
import net.minecraft.class_243;
import net.minecraft.class_3532;
import net.minecraft.class_4587;
import net.minecraft.class_907;
import software.bernie.geckolib.constant.dataticket.DataTicket;
import software.bernie.geckolib.renderer.base.GeoRenderer;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class GuardianBeamLayer<E extends class_1309>
extends GeoRenderLayer<MobAnimatable, E, class_10042> {
    private static final DataTicket<Beam> BEAM = DataTicket.create((String)"ans_guardian_beam", Beam.class);
    private static final Beam NONE = new Beam(false, class_243.field_1353, 0.0f, 0.0f, 0.0f);
    private static MethodHandle renderBeam;
    private static boolean failed;

    private GuardianBeamLayer(GeoRenderer<MobAnimatable, E, class_10042> renderer) {
        super(renderer);
    }

    public static void install() {
        ActionsLayers.register(renderer -> {
            ReplacedMobRenderer r;
            class_1299<?> type;
            if (renderer instanceof ReplacedMobRenderer && ((type = ((MobAnimatable)(r = (ReplacedMobRenderer)((Object)renderer)).getAnimatable()).mob().type()) == EntityTypes.GUARDIAN || type == EntityTypes.ELDER_GUARDIAN)) {
                r.withRenderLayer(new GuardianBeamLayer(r));
            }
        });
    }

    public void addRenderData(MobAnimatable animatable, E entity, class_10042 renderState, float partialTick) {
        class_1309 target;
        if (entity instanceof class_1577) {
            class_1577 g = (class_1577)entity;
            target = g.method_7052();
        } else {
            target = null;
        }
        if (target == null) {
            if (renderState.hasGeckolibData(BEAM)) {
                renderState.addGeckolibData(BEAM, NONE);
            }
        } else {
            class_1577 gx = (class_1577)entity;
            class_243 at = new class_243(class_3532.method_16436((double)partialTick, (double)target.field_6038, (double)target.method_23317()), class_3532.method_16436((double)partialTick, (double)target.field_5971, (double)target.method_23318()) + (double)target.method_17682() * 0.5, class_3532.method_16436((double)partialTick, (double)target.field_5989, (double)target.method_23321()));
            renderState.addGeckolibData(BEAM, new Beam(true, at.method_1020(gx.method_5836(partialTick)), gx.method_5751(), gx.method_48161() + partialTick, gx.method_7061(partialTick)));
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void submitRenderTask(RenderPassInfo<class_10042> info, class_11659 collector) {
        MethodHandle mh;
        Beam beam = (Beam)info.getGeckolibData(BEAM);
        if (beam != null && beam.active && (mh = GuardianBeamLayer.handle()) != null) {
            class_4587 ps = info.poseStack();
            ps.method_22903();
            ps.method_23760().method_66521(info.getPreRenderMatrixPose());
            ps.method_46416(0.0f, beam.eyeHeight, 0.0f);
            try {
                mh.invokeExact(ps, collector, beam.relative, beam.attackTime, beam.attackScale, beam.attackTime * 0.5f % 1.0f);
            }
            catch (Throwable var10) {
                if (!failed) {
                    ActionsCommon.LOGGER.error("[ans] guardian beam failed (logged once)", var10);
                }
                failed = true;
            }
            finally {
                ps.method_22909();
            }
        }
    }

    private static MethodHandle handle() {
        if (renderBeam == null && !failed) {
            try {
                MethodHandles.Lookup lookup = MethodHandles.privateLookupIn(class_907.class, MethodHandles.lookup());
                renderBeam = lookup.findStatic(class_907.class, "renderBeam", MethodType.methodType(Void.TYPE, class_4587.class, class_11659.class, class_243.class, Float.TYPE, Float.TYPE, Float.TYPE));
            }
            catch (ReflectiveOperationException | RuntimeException var1) {
                ActionsCommon.LOGGER.error("[ans] GuardianRenderer.renderBeam not found; guardian beams are not drawn", (Throwable)var1);
                failed = true;
            }
            return renderBeam;
        }
        return renderBeam;
    }

    private record Beam(boolean active, class_243 relative, float eyeHeight, float attackTime, float attackScale) {
    }
}

