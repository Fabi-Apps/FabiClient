/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.bedrock;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public final class MobPose {
    private final Map<String, float[]> bones = new HashMap<String, float[]>();
    private Set<String> entityRelative;
    public Object owner;

    void markEntityRelative(String bone) {
        if (this.entityRelative == null) {
            this.entityRelative = new HashSet<String>();
        }
        this.entityRelative.add(bone);
    }

    public Set<String> entityRelative() {
        return this.entityRelative == null ? Set.of() : this.entityRelative;
    }

    float[] bone(String name) {
        float[] v = this.bones.get(name);
        if (v == null) {
            v = new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f};
            this.bones.put(name, v);
        }
        return v;
    }

    public float[] get(String bone) {
        return this.bones.get(bone);
    }

    public boolean isEmpty() {
        return this.bones.isEmpty();
    }

    public Map<String, float[]> bones() {
        return this.bones;
    }

    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        for (Map.Entry<String, float[]> e : new TreeMap<String, float[]>(this.bones).entrySet()) {
            float[] v = e.getValue();
            if (sb.length() > 1) {
                sb.append(", ");
            }
            sb.append(e.getKey()).append(String.format(Locale.ROOT, "=r(%.1f,%.1f,%.1f) p(%.2f,%.2f,%.2f) s(%.2f,%.2f,%.2f)", Math.toDegrees(v[0]), Math.toDegrees(v[1]), Math.toDegrees(v[2]), Float.valueOf(v[3]), Float.valueOf(v[4]), Float.valueOf(v[5]), Float.valueOf(v[6]), Float.valueOf(v[7]), Float.valueOf(v[8])));
        }
        return sb.append('}').toString();
    }
}

