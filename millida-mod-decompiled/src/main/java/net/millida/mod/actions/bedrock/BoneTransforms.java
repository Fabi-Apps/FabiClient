/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector3f
 *  software.bernie.geckolib.cache.GeckoLibResources
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 */
package net.millida.mod.actions.bedrock;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.bedrock.MobPose;
import net.millida.mod.actions.compat.Geo;
import net.minecraft.class_2960;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.GeckoLibResources;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;

public final class BoneTransforms {
    private static final String AL = "0123456789abcdefghijklmnopqrstuvwxyz";
    private static final Map<String, String> RESOLVED = new ConcurrentHashMap<String, String>();

    private BoneTransforms() {
    }

    public static BakedGeoModel model(class_2960 id) {
        BakedGeoModel m = GeckoLibResources.getBakedModels().getModel(id);
        return m != null && !Geo.missing(m) ? m : null;
    }

    public static GeoBone resolve(BakedGeoModel model, class_2960 modelId, String raw) {
        Map bones = (Map)model.boneLookup().get();
        String key = String.valueOf(modelId) + "|" + raw;
        String known = RESOLVED.get(key);
        if (known != null) {
            return (GeoBone)bones.get(known);
        }
        for (String candidate : BoneTransforms.candidates(raw)) {
            GeoBone b = (GeoBone)bones.get(candidate);
            if (b == null) continue;
            RESOLVED.put(key, candidate);
            return b;
        }
        return null;
    }

    static List<String> candidates(String raw) {
        int digits;
        String n = raw.toLowerCase(Locale.ROOT);
        ArrayList<String> out = new ArrayList<String>();
        out.add(n);
        out.add(BoneTransforms.dec(n));
        for (digits = 0; digits < n.length() && Character.isDigit(n.charAt(n.length() - 1 - digits)); ++digits) {
        }
        for (int k = 1; k <= digits && k < n.length(); ++k) {
            out.add(BoneTransforms.dec(n.substring(0, n.length() - k)) + n.substring(n.length() - k));
        }
        return out;
    }

    private static String dec(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); ++i) {
            char c = s.charAt(i);
            int idx = AL.indexOf(c);
            sb.append(idx >= 2 && idx < 28 ? AL.charAt((idx + 8) % 36) : c);
        }
        return sb.toString();
    }

    public static double[] trs(GeoBone bone, MobPose pose) {
        ArrayList<GeoBone> chain = new ArrayList<GeoBone>();
        for (GeoBone b = bone; b != null; b = b.parent()) {
            chain.add(b);
        }
        Matrix4f m = new Matrix4f();
        for (int i = chain.size() - 1; i >= 0; --i) {
            float[] v;
            GeoBone b = (GeoBone)chain.get(i);
            float[] fArray = v = pose == null ? null : pose.get(b.name());
            if (v != null) {
                m.translate(-v[3] / 16.0f, v[4] / 16.0f, v[5] / 16.0f);
            }
            m.translate(b.pivotX() / 16.0f, b.pivotY() / 16.0f, b.pivotZ() / 16.0f);
            float rx = b.baseRotX() + (v == null ? 0.0f : v[0]);
            float ry = b.baseRotY() + (v == null ? 0.0f : v[1]);
            float rz = b.baseRotZ() + (v == null ? 0.0f : v[2]);
            if (rx != 0.0f || ry != 0.0f || rz != 0.0f) {
                m.rotateZYX(rz, ry, rx);
            }
            if (v != null) {
                m.scale(v[6], v[7], v[8]);
            }
            if (i <= 0) continue;
            m.translate(-b.pivotX() / 16.0f, -b.pivotY() / 16.0f, -b.pivotZ() / 16.0f);
        }
        Vector3f t = m.getTranslation(new Vector3f());
        Vector3f s = m.getScale(new Vector3f());
        Vector3f r = new Matrix4f((Matrix4fc)m).normalize3x3().getEulerAnglesZYX(new Vector3f());
        return new double[]{-t.x * 16.0f, t.y * 16.0f, t.z * 16.0f, -Math.toDegrees(r.x), -Math.toDegrees(r.y), Math.toDegrees(r.z), s.x, s.y, s.z};
    }

    public static double[] origin(GeoBone bone) {
        return new double[]{-bone.pivotX(), 24.0f - bone.pivotY(), bone.pivotZ()};
    }
}

