/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_11785
 *  net.minecraft.class_2960
 *  net.minecraft.class_4587
 *  net.minecraft.class_4587$class_4665
 *  net.minecraft.class_4588
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.cache.model.cuboid.GeoCube
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.base.GeoRenderState
 *  software.bernie.geckolib.renderer.base.RenderPassInfo
 *  software.bernie.geckolib.util.RenderUtil
 */
package net.millida.mod.actions.attachable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.attachable.TextureMeshes;
import net.millida.mod.actions.bedrock.BoneTransforms;
import net.millida.mod.actions.bedrock.FrameResult;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.bedrock.RenderLayer;
import net.millida.mod.actions.compat.Geo;
import net.millida.mod.actions.particle.BedrockParticles;
import net.millida.mod.actions.render.LayerSubmitter;
import net.minecraft.class_11659;
import net.minecraft.class_11785;
import net.minecraft.class_2960;
import net.minecraft.class_4587;
import net.minecraft.class_4588;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.cache.model.cuboid.GeoCube;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.base.GeoRenderState;
import software.bernie.geckolib.renderer.base.RenderPassInfo;
import software.bernie.geckolib.util.RenderUtil;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class AttachableRenderer {
    public static boolean relativeAllLayers = !"false".equalsIgnoreCase(System.getProperty("ans.relativeAllLayers"));
    public static boolean relativeDropsParentScale = !"false".equalsIgnoreCase(System.getProperty("ans.relativeScale"));

    private AttachableRenderer() {
    }

    private static GeoBone holderBone(GeoModel<?> geoModel, FrameResult holder, String name) {
        for (RenderLayer layer : holder.layers()) {
            GeoBone b;
            BakedGeoModel model = geoModel.getBakedModel(layer.model());
            if (Geo.missing(model) || (b = BoneTransforms.resolve(model, layer.model(), name)) == null) continue;
            return b;
        }
        return null;
    }

    private static boolean holderHasExact(GeoModel<?> geoModel, FrameResult holder, String name) {
        for (RenderLayer layer : holder.layers()) {
            BakedGeoModel model = geoModel != null ? geoModel.getBakedModel(layer.model()) : BoneTransforms.model(layer.model());
            if (model == null || Geo.missing(model) || !((Map)model.boneLookup().get()).containsKey(name)) continue;
            return true;
        }
        return false;
    }

    private static GeoBone holderBone(FrameResult holder, String name) {
        for (RenderLayer layer : holder.layers()) {
            GeoBone b;
            BakedGeoModel model = BoneTransforms.model(layer.model());
            if (model == null || (b = BoneTransforms.resolve(model, layer.model(), name)) == null) continue;
            return b;
        }
        return null;
    }

    private static String anchorName(GeoBone bone, Map<String, String> bindings, boolean[] bound, Predicate<String> holderHas) {
        String b = bindings.get(bone.name());
        if (b != null) {
            bound[0] = true;
            return b;
        }
        bound[0] = false;
        return holderHas.test(bone.name()) ? bone.name() : null;
    }

    static Matrix4f holderMatrix(GeoBone bone, MobPose pose) {
        ArrayList<GeoBone> chain = new ArrayList<GeoBone>();
        for (GeoBone b = bone; b != null; b = b.parent()) {
            chain.add(b);
        }
        Matrix4f m = new Matrix4f();
        for (int i = chain.size() - 1; i >= 0; --i) {
            GeoBone b = (GeoBone)chain.get(i);
            float[] v = pose.get(b.name());
            if (v != null) {
                m.translate(-AttachableRenderer.fin(v[3], 0.0f) / 16.0f, AttachableRenderer.fin(v[4], 0.0f) / 16.0f, AttachableRenderer.fin(v[5], 0.0f) / 16.0f);
            }
            m.translate(b.pivotX() / 16.0f, b.pivotY() / 16.0f, b.pivotZ() / 16.0f);
            float rx = b.baseRotX() + (v == null ? 0.0f : AttachableRenderer.fin(v[0], 0.0f));
            float ry = b.baseRotY() + (v == null ? 0.0f : AttachableRenderer.fin(v[1], 0.0f));
            float rz = b.baseRotZ() + (v == null ? 0.0f : AttachableRenderer.fin(v[2], 0.0f));
            if (rx != 0.0f || ry != 0.0f || rz != 0.0f) {
                m.rotate((Quaternionfc)new Quaternionf().rotationZYX(rz, ry, rx));
            }
            if (v != null) {
                m.scale(AttachableRenderer.fin(v[6], 1.0f), AttachableRenderer.fin(v[7], 1.0f), AttachableRenderer.fin(v[8], 1.0f));
            }
            m.translate(-b.pivotX() / 16.0f, -b.pivotY() / 16.0f, -b.pivotZ() / 16.0f);
        }
        m.translate(bone.pivotX() / 16.0f, bone.pivotY() / 16.0f, bone.pivotZ() / 16.0f);
        return m;
    }

    private static float fin(float f, float fallback) {
        return Float.isFinite(f) ? f : fallback;
    }

    private static Quaternionf chainRotation(GeoBone bone, MobPose pose, Quaternionf out) {
        ArrayList<GeoBone> chain = new ArrayList<GeoBone>();
        for (GeoBone b = bone; b != null; b = b.parent()) {
            chain.add(b);
        }
        out.identity();
        for (int i = chain.size() - 1; i >= 0; --i) {
            out.mul((Quaternionfc)AttachableRenderer.rotation((GeoBone)chain.get(i), pose, new Quaternionf()));
        }
        return out;
    }

    private static Quaternionf rotation(GeoBone b, MobPose pose, Quaternionf out) {
        float[] v = pose.get(b.name());
        float x = b.baseRotX() + (v == null ? 0.0f : AttachableRenderer.fin(v[0], 0.0f));
        float y = b.baseRotY() + (v == null ? 0.0f : AttachableRenderer.fin(v[1], 0.0f));
        float z = b.baseRotZ() + (v == null ? 0.0f : AttachableRenderer.fin(v[2], 0.0f));
        return out.rotationZYX(z, y, x);
    }

    public static void resolveRelative(Attachables.Frame f, FrameResult holder) {
        f.runtime().boneTrsSource(name -> AttachableRenderer.holderTrs(f, holder, name));
        MobPose pose = f.frame().pose();
        if (!pose.entityRelative().isEmpty() && !f.frame().layers().isEmpty()) {
            LinkedHashMap<String, GeoBone> found = new LinkedHashMap<String, GeoBone>();
            IdentityHashMap bindsOf = new IdentityHashMap();
            for (RenderLayer layer : f.frame().layers()) {
                BakedGeoModel model = BoneTransforms.model(layer.model());
                if (model == null) continue;
                Map bones = (Map)model.boneLookup().get();
                for (String n : pose.entityRelative()) {
                    GeoBone b = found.containsKey(n) ? null : (GeoBone)bones.get(n);
                    if (b == null) continue;
                    found.put(n, b);
                    bindsOf.put(b, f.bindings().getOrDefault(layer.model(), Map.of()));
                }
                if (relativeAllLayers) continue;
                break;
            }
            ArrayList todo = new ArrayList(found.values());
            todo.sort((a, bx) -> Integer.compare(AttachableRenderer.depth((GeoBone)a), AttachableRenderer.depth((GeoBone)bx)));
            boolean[] bound = new boolean[1];
            Quaternionf chain = new Quaternionf();
            Quaternionf desired = new Quaternionf();
            Quaternionf tmp = new Quaternionf();
            Vector3f euler = new Vector3f();
            for (Object boneIter : todo) {
                GeoBone bone = (GeoBone)boneIter;
                Map binds = (Map)bindsOf.get(bone);
                ArrayList<GeoBone> parents = new ArrayList<GeoBone>();
                GeoBone holderAnchor = null;
                String self = AttachableRenderer.anchorName(bone, binds, bound, nx -> AttachableRenderer.holderHasExact(null, holder, nx));
                if (self != null) {
                    holderAnchor = AttachableRenderer.holderBone(holder, self);
                } else {
                    for (GeoBone p = bone.parent(); p != null; p = p.parent()) {
                        parents.add(p);
                        String a2 = AttachableRenderer.anchorName(p, binds, bound, nx -> AttachableRenderer.holderHasExact(null, holder, nx));
                        if (a2 == null) continue;
                        holderAnchor = AttachableRenderer.holderBone(holder, a2);
                        break;
                    }
                }
                if (holderAnchor != null) {
                    AttachableRenderer.chainRotation(holderAnchor, holder.pose(), chain);
                } else {
                    chain.identity();
                }
                for (int i = parents.size() - 1; i >= 0; --i) {
                    chain.mul((Quaternionfc)AttachableRenderer.rotation((GeoBone)parents.get(i), pose, tmp));
                }
                AttachableRenderer.rotation(bone, pose, desired);
                Quaternionf local = chain.conjugate().mul((Quaternionfc)desired);
                new Matrix3f().set((Quaternionfc)local).getEulerAnglesZYX(euler);
                float[] v = pose.get(bone.name());
                if (v == null) continue;
                v[0] = euler.x - bone.baseRotX();
                v[1] = euler.y - bone.baseRotY();
                v[2] = euler.z - bone.baseRotZ();
                if (!relativeDropsParentScale) continue;
                float sx = 1.0f;
                float sy = 1.0f;
                float sz = 1.0f;
                if (holderAnchor != null) {
                    Vector3f hs = AttachableRenderer.holderMatrix(holderAnchor, holder.pose()).getScale(new Vector3f());
                    sx = hs.x;
                    sy = hs.y;
                    sz = hs.z;
                }
                for (GeoBone px : parents) {
                    float[] pv = pose.get(px.name());
                    if (pv == null) continue;
                    sx *= AttachableRenderer.fin(pv[6], 1.0f);
                    sy *= AttachableRenderer.fin(pv[7], 1.0f);
                    sz *= AttachableRenderer.fin(pv[8], 1.0f);
                }
                if (!(Math.abs(sx) > 0.001f) || !(Math.abs(sy) > 0.001f) || !(Math.abs(sz) > 0.001f) || !(Math.abs(sx - 1.0f) > 1.0E-4f) && !(Math.abs(sy - 1.0f) > 1.0E-4f) && !(Math.abs(sz - 1.0f) > 1.0E-4f)) continue;
                v[6] = AttachableRenderer.fin(v[6], 1.0f) / sx;
                v[7] = AttachableRenderer.fin(v[7], 1.0f) / sy;
                v[8] = AttachableRenderer.fin(v[8], 1.0f) / sz;
            }
        }
    }

    static double[] holderTrs(Attachables.Frame f, FrameResult holder, String name) {
        MobPose pose = f.frame().pose();
        boolean[] bound = new boolean[1];
        for (RenderLayer layer : f.frame().layers()) {
            BakedGeoModel model = BoneTransforms.model(layer.model());
            GeoBone bone = model == null ? null : BoneTransforms.resolve(model, layer.model(), name);
            if (bone == null) continue;
            Map<String, String> binds = f.bindings().getOrDefault(layer.model(), Map.of());
            ArrayList<GeoBone> chain = new ArrayList<GeoBone>();
            Matrix4f m = new Matrix4f();
            for (GeoBone b = bone; b != null; b = b.parent()) {
                chain.add(b);
                String a = AttachableRenderer.anchorName(b, binds, bound, n -> AttachableRenderer.holderHasExact(null, holder, n));
                if (a == null) continue;
                GeoBone hb = AttachableRenderer.holderBone(holder, a);
                if (hb == null) {
                    return null;
                }
                m = AttachableRenderer.holderMatrix(hb, holder.pose());
                if (bound[0] && b.parent() == null) {
                    m.translate(0.0f, -1.5f, 0.0f);
                    break;
                }
                AttachableRenderer.anchorOffset(m, b, bound[0]);
                break;
            }
            for (int i = chain.size() - 1; i >= 0; --i) {
                GeoBone bx = (GeoBone)chain.get(i);
                float[] v = pose.get(bx.name());
                if (v != null) {
                    m.translate(-AttachableRenderer.fin(v[3], 0.0f) / 16.0f, AttachableRenderer.fin(v[4], 0.0f) / 16.0f, AttachableRenderer.fin(v[5], 0.0f) / 16.0f);
                }
                m.translate(bx.pivotX() / 16.0f, bx.pivotY() / 16.0f, bx.pivotZ() / 16.0f);
                float rx = bx.baseRotX() + (v == null ? 0.0f : AttachableRenderer.fin(v[0], 0.0f));
                float ry = bx.baseRotY() + (v == null ? 0.0f : AttachableRenderer.fin(v[1], 0.0f));
                float rz = bx.baseRotZ() + (v == null ? 0.0f : AttachableRenderer.fin(v[2], 0.0f));
                if (rx != 0.0f || ry != 0.0f || rz != 0.0f) {
                    m.rotateZYX(rz, ry, rx);
                }
                if (v != null) {
                    m.scale(AttachableRenderer.fin(v[6], 1.0f), AttachableRenderer.fin(v[7], 1.0f), AttachableRenderer.fin(v[8], 1.0f));
                }
                if (i <= 0) continue;
                m.translate(-bx.pivotX() / 16.0f, -bx.pivotY() / 16.0f, -bx.pivotZ() / 16.0f);
            }
            Vector3f t = m.getTranslation(new Vector3f());
            Vector3f s = m.getScale(new Vector3f());
            Vector3f r = new Matrix4f((Matrix4fc)m).normalize3x3().getEulerAnglesZYX(new Vector3f());
            return new double[]{-t.x * 16.0f, t.y * 16.0f, t.z * 16.0f, -Math.toDegrees(r.x), -Math.toDegrees(r.y), Math.toDegrees(r.z), s.x, s.y, s.z};
        }
        return null;
    }

    static String describeAnchors(Attachables.Frame f, FrameResult holder) {
        StringBuilder sb = new StringBuilder();
        Iterator<Map.Entry<class_2960, Map<String, String>>> var3 = f.bindings().entrySet().iterator();
        if (var3.hasNext()) {
            Map.Entry<class_2960, Map<String, String>> e = var3.next();
            for (Map.Entry<String, String> b : e.getValue().entrySet()) {
                GeoBone hb = AttachableRenderer.holderBone(holder, b.getValue());
                sb.append(' ').append(b.getKey()).append("->").append(b.getValue());
                if (hb == null) {
                    sb.append("(missing)");
                    continue;
                }
                Matrix4f m = AttachableRenderer.holderMatrix(hb, holder.pose());
                Vector3f t = m.getTranslation(new Vector3f());
                Vector3f sc = m.getScale(new Vector3f());
                sb.append(String.format(Locale.ROOT, "[t=(%.2f,%.2f,%.2f) s=(%.2f,%.2f,%.2f) chain:", Float.valueOf(t.x * 16.0f), Float.valueOf(t.y * 16.0f), Float.valueOf(t.z * 16.0f), Float.valueOf(sc.x), Float.valueOf(sc.y), Float.valueOf(sc.z)));
                for (GeoBone p = hb; p != null; p = p.parent()) {
                    float[] v = holder.pose().get(p.name());
                    sb.append(' ').append(p.name());
                    if (v == null) continue;
                    sb.append(String.format(Locale.ROOT, "{p(%.1f,%.1f,%.1f)s(%.2f,%.2f,%.2f)}", Float.valueOf(v[3]), Float.valueOf(v[4]), Float.valueOf(v[5]), Float.valueOf(v[6]), Float.valueOf(v[7]), Float.valueOf(v[8])));
                }
                sb.append(']');
            }
        }
        return sb.toString();
    }

    private static int depth(GeoBone b) {
        int d = 0;
        for (GeoBone p = b.parent(); p != null; p = p.parent()) {
            ++d;
        }
        return d;
    }

    private static Map<String, Matrix4f> anchors(GeoModel<?> geoModel, BakedGeoModel model, Map<String, String> binds, FrameResult holder) {
        HashMap<String, Matrix4f> out = new HashMap<String, Matrix4f>();
        boolean[] bound = new boolean[1];
        for (Object boneIter : (((Map)model.boneLookup().get()).values())) {
            GeoBone bone = (GeoBone)boneIter;
            String target = AttachableRenderer.anchorName(bone, binds, bound, n -> AttachableRenderer.holderHasExact(geoModel, holder, n));
            if (target == null) continue;
            GeoBone hb = AttachableRenderer.holderBone(geoModel, holder, target);
            if (hb == null) {
                out.put(bone.name(), null);
                continue;
            }
            Matrix4f m = AttachableRenderer.holderMatrix(hb, holder.pose());
            if (bound[0] && bone.parent() == null) {
                m.translate(0.0f, -1.5f, 0.0f);
            } else {
                AttachableRenderer.anchorOffset(m, bone, bound[0]);
            }
            out.put(bone.name(), m);
        }
        return out;
    }

    static void anchorOffset(Matrix4f m, GeoBone bone, boolean bound) {
        GeoBone ref = bound && bone.parent() != null ? bone.parent() : bone;
        m.translate(-ref.pivotX() / 16.0f, -ref.pivotY() / 16.0f, -ref.pivotZ() / 16.0f);
    }

    public static <R extends GeoRenderState> void submit(GeoModel<?> geoModel, RenderPassInfo<R> info, class_11659 collector, FrameResult holder, List<Attachables.Frame> frames) {
        for (Attachables.Frame f : frames) {
            IdentityHashMap<BakedGeoModel, Map<String, Matrix4f>> anchors = new IdentityHashMap<BakedGeoModel, Map<String, Matrix4f>>();
            IdentityHashMap<BakedGeoModel, Map<String, GeoCube[]>> meshes = new IdentityHashMap<BakedGeoModel, Map<String, GeoCube[]>>();
            for (RenderLayer layer : f.frame().layers()) {
                BakedGeoModel model = geoModel.getBakedModel(layer.model());
                if (Geo.missing(model) || anchors.containsKey(model)) continue;
                anchors.put(model, AttachableRenderer.anchors(geoModel, model, f.bindings().getOrDefault(layer.model(), Map.of()), holder));
                TextureMeshes.Spec spec = f.bundle().textureMeshes.get(layer.model());
                class_2960 meshTexture = spec == null ? null : f.bundle().bundle.textures.get(spec.textureKey());
                if (meshTexture == null) continue;
                meshes.put(model, TextureMeshes.overrides(model, layer.model(), spec, meshTexture));
            }
            BedrockParticles.captureAttachable(f.runtime(), (Matrix4fc)info.getModelRenderMatrixPose().method_23761(), info.cameraState().field_63078, f.frame(), anchors);
            LayerSubmitter.submit(geoModel, info, (class_11785)collector, f.frame(), false, (modelx, rinfo, out, light, overlay, color) -> AttachableRenderer.draw(modelx, anchors.getOrDefault(modelx, Map.of()), meshes.getOrDefault(modelx, Map.of()), rinfo, out, light, overlay, color));
        }
    }

    private static void draw(BakedGeoModel model, Map<String, Matrix4f> anchors, Map<String, GeoCube[]> meshes, RenderPassInfo<?> info, class_4588 out, int light, int overlay, int color) {
        class_4587 ps = info.poseStack();
        class_4587.class_4665 base = ps.method_23760().method_56822();
        for (GeoBone top : model.topLevelBones()) {
            AttachableRenderer.renderTree(top, ps, base, anchors, meshes, info, out, light, overlay, color);
        }
    }

    private static void renderTree(GeoBone bone, class_4587 ps, class_4587.class_4665 base, Map<String, Matrix4f> anchors, Map<String, GeoCube[]> meshes, RenderPassInfo<?> info, class_4588 out, int light, int overlay, int color) {
        boolean anchored = anchors.containsKey(bone.name());
        Matrix4f anchor = anchors.get(bone.name());
        if (!anchored || anchor != null) {
            ps.method_22903();
            if (anchor != null) {
                ps.method_23760().method_66521(base);
                ps.method_34425((Matrix4fc)anchor);
            }
            RenderUtil.prepMatrixForBone((class_4587)ps, (GeoBone)bone);
            GeoCube[] meshCubes = meshes.get(bone.name());
            if (meshCubes == null) {
                bone.render(info, ps, out, light, overlay, color);
            } else if (bone.frameSnapshot == null || !bone.frameSnapshot.isHidden()) {
                for (GeoCube geoCube : meshCubes) {
                    ps.method_22903();
                    geoCube.render(ps, out, light, overlay, color);
                    ps.method_22909();
                }
            }
            for (GeoBone geoCube : bone.children()) {
            GeoBone boneChild = (GeoBone)geoCubeIter;
            AttachableRenderer.renderTree(boneChild, ps, base, anchors, meshes, info, out, light, overlay, color);
            }
            ps.method_22909();
        }
    }
}

