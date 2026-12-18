/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_11785
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 *  net.minecraft.class_4587
 *  net.minecraft.class_4588
 *  net.minecraft.class_4608
 *  net.minecraft.class_9848
 *  org.joml.Matrix4fc
 *  software.bernie.geckolib.animation.state.BoneSnapshot
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.base.BoneSnapshots
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 */
package net.millida.mod.actions.render;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.RenderKind;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.particle.BedrockParticles;
import net.millida.mod.actions.render.BedrockTextures;
import net.millida.mod.actions.render.CullingQuadConsumer;
import net.millida.mod.actions.render.NormalizingVertexConsumer;
import net.millida.mod.actions.render.ReversedQuadConsumer;
import net.millida.mod.actions.render.StencilClipConsumer;
import net.millida.mod.actions.render.UvAnimConsumer;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_1921;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import net.minecraft.class_4608;
import net.minecraft.class_9848;
import org.joml.Matrix4fc;
import software.bernie.geckolib.animation.state.BoneSnapshot;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.BoneSnapshots;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class LayerSubmitter {
    static final int FULL_BRIGHT = 0xF000F0;
    private static float fade = 1.0f;
    private static final int MIX_ORDER = 1000;
    private static final int AFTER_MIX_ORDER = 2000;

    private LayerSubmitter() {
    }

    public static float fade(float alpha) {
        float previous = fade;
        fade = alpha;
        return previous;
    }

    public static void applyPose(FrameResult frame, BoneSnapshots snapshots) {
        if (frame != null) {
            for (Map.Entry<String, float[]> e : frame.pose().bones().entrySet()) {
                snapshots.get(e.getKey()).ifPresent(s -> LayerSubmitter.set(s, (float[])e.getValue()));
            }
        }
    }

    public static <R extends GeoRenderState> void submit(GeoModel<?> geoModel, RenderPassInfo<R> renderPassInfo, class_11785 renderTasks, FrameResult frame, boolean ghost) {
        LayerSubmitter.submit(geoModel, renderPassInfo, renderTasks, frame, ghost, null);
    }

    public static <R extends GeoRenderState> void submit(GeoModel<?> geoModel, RenderPassInfo<R> renderPassInfo, class_11785 renderTasks, FrameResult frame, boolean ghost, ModelDrawer drawer) {
        if (drawer == null) {
            BedrockParticles.capture(frame.pose(), (Matrix4fc)renderPassInfo.getModelRenderMatrixPose().method_23761(), renderPassInfo.cameraState().field_63078);
        }
        int baseColor = renderPassInfo.renderColor();
        if (fade < 1.0f) {
            ghost = true;
            baseColor = class_9848.method_75601((int)baseColor, (float)fade);
        }
        int light = renderPassInfo.packedLight();
        int overlay = renderPassInfo.packedOverlay();
        List<RenderLayer> layers = frame.layers();
        for (int index = 0; index < layers.size(); ++index) {
            class_11785 class_117852;
            class_11785 class_117853;
            RenderLayer layer = layers.get(index);
            BakedGeoModel model = geoModel.getBakedModel(layer.model());
            if (Geo.missing(model)) continue;
            if (index > 0 && renderTasks instanceof class_11659) {
                class_11659 c = (class_11659)renderTasks;
                class_117853 = c.method_73529(index);
            } else {
                class_117853 = renderTasks;
            }
            class_11785 tasks = class_117853;
            LinkedHashSet<Pass> passes = new LinkedHashSet<Pass>();
            for (Object boneIter : ((Map)model.boneLookup().get()).keySet()) {
                String bone = (String)boneIter;
                passes.add(new Pass(layer.kindOf(bone), layer.colorMasked(bone), layer.uvAnimated(bone)));
            }
            if (passes.isEmpty()) {
                passes.add(new Pass(RenderKind.CUTOUT, false, layer.hasUvAnim()));
            }
            boolean split = passes.size() > 1;
            int layerColor = class_9848.method_61322((int)baseColor, (int)layer.tint());
            int packedOverlay = layer.hurtOverlay() ? overlay : class_4608.field_21444;
            int packedLight = layer.ignoreLighting() ? 0xF000F0 : light;
            boolean anyMix = false;
            if (layer.overlay() != 0 && !ghost) {
                for (Pass p : passes) {
                    anyMix |= LayerSubmitter.mixable(p.kind());
                }
            }
            class_11785 layerTasks = tasks;
            if (anyMix && renderTasks instanceof class_11659) {
                class_11659 cx = (class_11659)renderTasks;
                class_117852 = cx.method_73529(2000 + index);
            } else {
                class_117852 = tasks;
            }
            class_11785 afterMixTasks = class_117852;
            for (Pass p : passes) {
                class_11785 class_117854;
                int color;
                Pass filter;
                Pass pass = filter = split ? p : null;
                RenderKind kind = p.kind();
                if (kind == RenderKind.INVISIBLE) continue;
                tasks = anyMix && !LayerSubmitter.mixable(kind) ? afterMixTasks : layerTasks;
                boolean mixPass = layer.overlay() != 0 && !ghost && LayerSubmitter.mixable(kind);
                int n = color = layer.overlay() != 0 && !mixPass ? LayerSubmitter.multiplyOverlay(layerColor, layer.overlay()) : layerColor;
                if (p.colorMasked()) {
                    BedrockTextures.Split mask = BedrockTextures.colorMask(layer.texture());
                    LayerSubmitter.submitPass(renderPassInfo, tasks, frame, layer, model, filter, kind, mask.plain(), ghost, packedLight, packedOverlay, color, p.uvAnimated(), drawer);
                    if (layer.changeColor() >>> 24 != 0) {
                        LayerSubmitter.submitPass(renderPassInfo, tasks, frame, layer, model, filter, kind, mask.tinted(), ghost, packedLight, packedOverlay, class_9848.method_61322((int)color, (int)layer.changeColor()), p.uvAnimated(), drawer);
                    }
                } else if (!(kind != RenderKind.EMISSIVE_ALPHA && kind != RenderKind.EMISSIVE_ALPHA_CULL && kind != RenderKind.EMISSIVE_OPAQUE && kind != RenderKind.EMISSIVE_OPAQUE_CULL || ghost)) {
                    boolean cull = kind == RenderKind.EMISSIVE_ALPHA_CULL || kind == RenderKind.EMISSIVE_OPAQUE_CULL;
                    BedrockTextures.Split glow = kind != RenderKind.EMISSIVE_OPAQUE && kind != RenderKind.EMISSIVE_OPAQUE_CULL ? BedrockTextures.emissiveSplit(layer.texture()) : BedrockTextures.emissiveOpaqueSplit(layer.texture());
                    LayerSubmitter.submitPass(renderPassInfo, tasks, frame, layer, model, filter, cull ? RenderKind.CUTOUT_CULL : RenderKind.CUTOUT, glow.plain(), false, packedLight, packedOverlay, color, p.uvAnimated(), drawer);
                    LayerSubmitter.submitPass(renderPassInfo, tasks, frame, layer, model, filter, cull ? RenderKind.EMISSIVE_ALPHA_CULL : RenderKind.TRANSLUCENT_EMISSIVE, glow.tinted(), false, packedLight, packedOverlay, color, p.uvAnimated(), drawer);
                } else {
                    LayerSubmitter.submitPass(renderPassInfo, tasks, frame, layer, model, filter, kind, BedrockTextures.resolve(layer.texture()), ghost, packedLight, packedOverlay, color, p.uvAnimated(), drawer);
                }
                if (!mixPass) continue;
                if (renderTasks instanceof class_11659) {
                    class_11659 cxx = (class_11659)renderTasks;
                    class_117854 = cxx.method_73529(1000 + index);
                } else {
                    class_117854 = tasks;
                }
                class_11785 mixTasks = class_117854;
                LayerSubmitter.submitPass(renderPassInfo, mixTasks, frame, layer, model, filter, RenderKind.TRANSLUCENT, BedrockTextures.whiteMask(layer.texture()), false, packedLight, class_4608.field_21444, class_9848.method_61322((int)baseColor, (int)layer.overlay()), p.uvAnimated(), drawer, kind == RenderKind.SOLID || kind == RenderKind.CUTOUT_CULL || kind == RenderKind.TRANSLUCENT_CULL);
            }
            if (!layer.hasGlint() || ghost) continue;
            LayerSubmitter.submitGlint(renderPassInfo, afterMixTasks, frame, layer, model, packedLight, drawer);
        }
    }

    private static <R extends GeoRenderState> void submitGlint(RenderPassInfo<R> renderPassInfo, class_11785 renderTasks, FrameResult frame, RenderLayer layer, BakedGeoModel model, int packedLight, ModelDrawer drawer) {
        Pass glintBones = new Pass(RenderKind.CUTOUT, false, false, true);
        renderTasks.method_73483(renderPassInfo.poseStack(), Gfx.shieldGlint(), (pose, vertexConsumer) -> {
            class_4587 poseStack = renderPassInfo.poseStack();
            poseStack.method_22903();
            poseStack.method_23760().method_66521(pose);
            NormalizingVertexConsumer out = new NormalizingVertexConsumer(vertexConsumer);
            LayerSubmitter.renderPosed(model, frame.pose(), layer, glintBones, () -> {
                if (drawer != null) {
                    drawer.draw(model, renderPassInfo, out, packedLight, class_4608.field_21444, -1);
                } else {
                    model.render(renderPassInfo, out, packedLight, class_4608.field_21444, -1);
                }
            });
            poseStack.method_22909();
        });
    }

    private static boolean mixable(RenderKind kind) {
        return kind == RenderKind.SOLID || kind == RenderKind.CUTOUT || kind == RenderKind.CUTOUT_CULL || kind == RenderKind.TRANSLUCENT || kind == RenderKind.TRANSLUCENT_CULL;
    }

    private static int multiplyOverlay(int color, int overlay) {
        float a = (float)class_9848.method_61320((int)overlay) / 255.0f;
        float r = 1.0f + ((float)class_9848.method_61327((int)overlay) / 255.0f - 1.0f) * a;
        float g = 1.0f + ((float)class_9848.method_61329((int)overlay) / 255.0f - 1.0f) * a;
        float b = 1.0f + ((float)class_9848.method_61331((int)overlay) / 255.0f - 1.0f) * a;
        return class_9848.method_61322((int)color, (int)class_9848.method_61318((float)1.0f, (float)r, (float)g, (float)b));
    }

    private static <R extends GeoRenderState> void submitPass(RenderPassInfo<R> renderPassInfo, class_11785 renderTasks, FrameResult frame, RenderLayer layer, BakedGeoModel model, Pass pass, RenderKind kind, class_2960 texture, boolean ghost, int packedLight, int packedOverlay, int color, boolean uvAnimated, ModelDrawer drawer) {
        LayerSubmitter.submitPass(renderPassInfo, renderTasks, frame, layer, model, pass, kind, texture, ghost, packedLight, packedOverlay, color, uvAnimated, drawer, false);
    }

    private static <R extends GeoRenderState> void submitPass(RenderPassInfo<R> renderPassInfo, class_11785 renderTasks, FrameResult frame, RenderLayer layer, BakedGeoModel model, Pass pass, RenderKind kind, class_2960 texture, boolean ghost, int packedLight, int packedOverlay, int color, boolean uvAnimated, ModelDrawer drawer, boolean cpuCull) {
        class_1921 type = ghost ? Gfx.translucentCull(texture) : kind.renderType(texture, layer.uvOffsetU(), layer.uvOffsetV());
        boolean matrixOffset = !ghost && kind.textureMatrixOffset();
        boolean uvAnim = layer.hasUvAnim() && (uvAnimated || matrixOffset);
        float su = layer.uvScaleU();
        float sv = layer.uvScaleV();
        float ou = matrixOffset ? 0.0f : layer.uvOffsetU();
        float ov = matrixOffset ? 0.0f : layer.uvOffsetV();
        int passColor = !ghost && kind.fadesByAlpha() ? RenderKind.fadeToAlpha(color) : color;
        boolean inverted = !ghost && kind == RenderKind.STENCIL_OUTLINE;
        boolean invertedCulled = !ghost && kind == RenderKind.STENCIL_OUTLINE_ADDITIVE;
        Pass maskPass = null;
        if (!ghost && kind == RenderKind.CUTOUT_STENCIL_CLIP) {
            for (Object boneIter : ((Map)model.boneLookup().get()).keySet()) {
                String bone = (String)boneIter;
                if (layer.kindOf(bone) != RenderKind.INVISIBLE) continue;
                maskPass = new Pass(RenderKind.INVISIBLE, layer.colorMasked(bone), layer.uvAnimated(bone));
                break;
            }
        }
        Pass stencilMask = maskPass;
        renderTasks.method_73483(renderPassInfo.poseStack(), type, (pose, vertexConsumer) -> {
            class_4588 base;
            class_4587 poseStack = renderPassInfo.poseStack();
            poseStack.method_22903();
            poseStack.method_23760().method_66521(pose);
            class_4588 class_45882 = base = uvAnim ? new UvAnimConsumer(vertexConsumer, su, sv, ou, ov) : vertexConsumer;
            if (stencilMask != null) {
                StencilClipConsumer.Capture mask = new StencilClipConsumer.Capture();
                LayerSubmitter.renderPosed(model, frame.pose(), layer, stencilMask, () -> {
                    if (drawer != null) {
                        drawer.draw(model, renderPassInfo, mask, packedLight, packedOverlay, passColor);
                    } else {
                        model.render(renderPassInfo, (class_4588)mask, packedLight, packedOverlay, passColor);
                    }
                });
                base = new StencilClipConsumer(base, mask);
            }
            NormalizingVertexConsumer out = new NormalizingVertexConsumer((class_4588)(inverted ? new ReversedQuadConsumer(base) : (invertedCulled ? new ReversedQuadConsumer(new CullingQuadConsumer(base)) : (ghost || !cpuCull && kind != RenderKind.EMISSIVE_ALPHA_CULL ? base : new CullingQuadConsumer(base)))));
            LayerSubmitter.renderPosed(model, frame.pose(), layer, pass, () -> {
                if (drawer != null) {
                    drawer.draw(model, renderPassInfo, out, packedLight, packedOverlay, passColor);
                } else {
                    model.render(renderPassInfo, out, packedLight, packedOverlay, passColor);
                }
            });
            poseStack.method_22909();
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void renderPosed(BakedGeoModel model, MobPose pose, RenderLayer layer, Pass pass, Runnable render) {
        ArrayList<BoneSnapshot> applied = new ArrayList<BoneSnapshot>();
        try {
            for (Object boneIter : (((Map)model.boneLookup().get()).values())) {
                GeoBone bone = (GeoBone)boneIter;
                boolean otherPass;
                String name = bone.name();
                float[] v = pose.get(name);
                boolean hidden = !layer.visible(name);
                boolean bl = otherPass = pass != null && !pass.contains(layer, name);
                if (v == null && !hidden && !otherPass) continue;
                BoneSnapshot s = BoneSnapshot.create((GeoBone)bone);
                if (v != null) {
                    LayerSubmitter.set(s, v);
                }
                if (hidden || otherPass) {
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

    static void set(BoneSnapshot s, float[] v) {
        s.setRotation(LayerSubmitter.finite(v[0]), LayerSubmitter.finite(v[1]), LayerSubmitter.finite(v[2]));
        s.setTranslation(LayerSubmitter.finite(v[3]), LayerSubmitter.finite(v[4]), LayerSubmitter.finite(v[5]));
        s.setScale(LayerSubmitter.finite1(v[6]), LayerSubmitter.finite1(v[7]), LayerSubmitter.finite1(v[8]));
    }

    private static float finite(float f) {
        return Float.isFinite(f) ? f : 0.0f;
    }

    private static float finite1(float f) {
        return Float.isFinite(f) ? f : 1.0f;
    }

    @FunctionalInterface
    public static interface ModelDrawer {
        public void draw(BakedGeoModel var1, RenderPassInfo<?> var2, class_4588 var3, int var4, int var5, int var6);
    }

    record Pass(RenderKind kind, boolean colorMasked, boolean uvAnimated, boolean glintOnly) {
        Pass(RenderKind kind, boolean colorMasked, boolean uvAnimated) {
            this(kind, colorMasked, uvAnimated, false);
        }

        boolean contains(RenderLayer layer, String bone) {
            return this.glintOnly ? layer.glint(bone) : layer.kindOf(bone) == this.kind && layer.colorMasked(bone) == this.colorMasked && layer.uvAnimated(bone) == this.uvAnimated;
        }
    }
}

