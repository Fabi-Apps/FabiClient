/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix3f
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3f
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 */
package net.millida.mod.actions.bedrock;

import java.util.ArrayList;
import java.util.Map;
import java.util.Set;
import net.millida.mod.actions.bedrock.BedrockRules;
import net.millida.mod.actions.bedrock.MobPose;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;

public final class RelativeBones {
    private RelativeBones() {
    }

    public static void enable(String mobId) {
    }

    static boolean enabled(String mobId) {
        return BedrockRules.relativeToEntity(mobId);
    }

    static void resolve(MobPose pose, BakedGeoModel model) {
        Set<String> marked = pose.entityRelative();
        if (!marked.isEmpty()) {
            Map bones = (Map)model.boneLookup().get();
            ArrayList<GeoBone> todo = new ArrayList<GeoBone>();
            for (String name : marked) {
                GeoBone b2 = (GeoBone)bones.get(name);
                if (b2 == null) continue;
                todo.add(b2);
            }
            todo.sort((a, b) -> Integer.compare(RelativeBones.depth(a), RelativeBones.depth(b)));
            Quaternionf chain = new Quaternionf();
            Quaternionf desired = new Quaternionf();
            Vector3f euler = new Vector3f();
            for (GeoBone bone : todo) {
                chain.identity();
                ArrayList<GeoBone> parents = new ArrayList<GeoBone>();
                for (GeoBone p = bone.parent(); p != null; p = p.parent()) {
                    parents.add(p);
                }
                for (int i = parents.size() - 1; i >= 0; --i) {
                    chain.mul((Quaternionfc)RelativeBones.rotation((GeoBone)parents.get(i), pose, new Quaternionf()));
                }
                RelativeBones.rotation(bone, pose, desired);
                Quaternionf local = chain.conjugate().mul((Quaternionfc)desired);
                new Matrix3f().set((Quaternionfc)local).getEulerAnglesZYX(euler);
                float[] v = pose.bone(bone.name());
                v[0] = euler.x - bone.baseRotX();
                v[1] = euler.y - bone.baseRotY();
                v[2] = euler.z - bone.baseRotZ();
            }
        }
    }

    private static int depth(GeoBone b) {
        int d = 0;
        for (GeoBone p = b.parent(); p != null; p = p.parent()) {
            ++d;
        }
        return d;
    }

    private static Quaternionf rotation(GeoBone b, MobPose pose, Quaternionf out) {
        float[] v = pose.get(b.name());
        float x = b.baseRotX() + (v == null ? 0.0f : RelativeBones.fin(v[0]));
        float y = b.baseRotY() + (v == null ? 0.0f : RelativeBones.fin(v[1]));
        float z = b.baseRotZ() + (v == null ? 0.0f : RelativeBones.fin(v[2]));
        return out.rotationZYX(z, y, x);
    }

    private static float fin(float f) {
        return Float.isFinite(f) ? f : 0.0f;
    }
}

