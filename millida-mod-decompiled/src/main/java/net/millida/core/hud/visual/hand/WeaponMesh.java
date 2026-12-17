/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.hand;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.visual.hand.WeaponSkins;
import net.millida.core.model.BlockbenchCodec;
import net.millida.core.model.BlockbenchModel;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.MeshBuilder;
import net.millida.core.model.MeshPose;
import net.millida.core.skin.PngImage;

public final class WeaponMesh {
    static final int STRIDE = 8;
    static final float GROUND = 1.5f;
    static final int MAX_CACHED = 16;
    static final float CENTRE = 0.5f;
    static final double DIAGONAL_DEGREES = -45.0;
    static final String BLADE = "fold_blade";
    static final String HANDLE = "fold_handle";
    static final int FOLD_FRAMES = 49;
    private static final float[][] FOLD = new float[][]{{0.0f, 0.0f, 0.0f}, {0.08f, 0.0f, 0.0f}, {0.22f, 180.0f, -180.0f}, {0.34f, 180.0f, 180.0f}, {0.46f, 0.0f, 360.0f}, {0.6f, 0.0f, 360.0f}, {0.7f, 180.0f, 180.0f}, {0.82f, 180.0f, 180.0f}, {0.94f, 0.0f, 360.0f}, {1.0f, 0.0f, 360.0f}};
    private static final Map<String, WeaponMesh> CACHE = new HashMap<String, WeaponMesh>();
    private static final Map<String, Boolean> MISSING = new HashMap<String, Boolean>();
    public final float[] vertices;
    public final float[] diagonal;
    public final int quads;
    public final int width;
    public final int height;
    public final int[] pixels;
    private float[][] folding;

    WeaponMesh(float[] vertices, int quads, int width, int height, int[] pixels) {
        this.vertices = vertices;
        this.diagonal = WeaponMesh.turned(vertices, quads, -45.0);
        this.quads = quads;
        this.width = width;
        this.height = height;
        this.pixels = pixels;
    }

    public float[] shown(float progress) {
        if (this.folding == null || progress <= 0.0f) {
            return this.diagonal;
        }
        return this.folding[Math.max(0, Math.min(this.folding.length - 1, Math.round(progress * (float)(this.folding.length - 1))))];
    }

    private static float[][] fold(MeshPose pose, int quads) {
        int blade = WeaponMesh.bone(pose, BLADE);
        int handle = WeaponMesh.bone(pose, HANDLE);
        if (blade < 0 || handle < 0) {
            return null;
        }
        float[][] frames = new float[49][];
        for (int i = 0; i < 49; ++i) {
            float[] turns = WeaponMesh.foldAt((float)i / 48.0f);
            pose.reset();
            pose.turnBone(blade, 0.0f, 0.0f, (float)Math.toRadians(turns[0]));
            pose.turnBone(handle, 0.0f, 0.0f, (float)Math.toRadians(turns[1]));
            pose.bake();
            frames[i] = WeaponMesh.turned(WeaponMesh.itemSpace(pose.vertices(), quads), quads, -45.0);
        }
        return frames;
    }

    static float[] foldAt(float progress) {
        int next;
        for (next = 1; next < FOLD.length - 1 && FOLD[next][0] < progress; ++next) {
        }
        float[] from = FOLD[next - 1];
        float[] to = FOLD[next];
        float t = Math.max(0.0f, Math.min(1.0f, (progress - from[0]) / (to[0] - from[0])));
        t = t * t * (3.0f - 2.0f * t);
        return new float[]{from[1] + (to[1] - from[1]) * t, from[2] + (to[2] - from[2]) * t};
    }

    private static int bone(MeshPose pose, String name) {
        for (int i = 0; i < pose.boneCount(); ++i) {
            if (!name.equals(pose.bone(i).name())) continue;
            return i;
        }
        return -1;
    }

    public static synchronized WeaponMesh get(String model, Source source) {
        if (!WeaponSkins.valid(model) || MISSING.containsKey(model)) {
            return null;
        }
        WeaponMesh known = CACHE.get(model);
        if (known != null) {
            return known;
        }
        WeaponMesh made = null;
        try {
            String json = source.read(model);
            made = json == null ? null : WeaponMesh.parse(json, model);
        }
        catch (RuntimeException broken) {
            made = null;
        }
        if (made == null) {
            MISSING.put(model, Boolean.TRUE);
            return null;
        }
        if (CACHE.size() >= 16) {
            CACHE.clear();
        }
        CACHE.put(model, made);
        return made;
    }

    public static WeaponMesh parse(String json, String model) {
        BlockbenchModel parsed = BlockbenchCodec.parse(json, "geometry." + model);
        if (parsed == null || !parsed.hasTexture()) {
            return null;
        }
        PngImage image = PngImage.read(parsed.texture());
        if (image == null) {
            return null;
        }
        GeometryMesh mesh = MeshBuilder.build(parsed.geometry());
        MeshPose pose = new MeshPose(mesh);
        pose.bake();
        int quads = pose.quadCount();
        if (quads <= 0) {
            return null;
        }
        WeaponMesh made = new WeaponMesh(WeaponMesh.itemSpace(pose.vertices(), quads), quads, image.width(), image.height(), image.pixels());
        made.folding = WeaponMesh.fold(pose, quads);
        return made;
    }

    static float[] itemSpace(float[] baked, int quads) {
        float[] out = new float[quads * 4 * 8];
        int[] order = new int[]{0, 3, 2, 1};
        for (int quad = 0; quad < quads; ++quad) {
            int base = quad * 4 * 8;
            for (int corner = 0; corner < 4; ++corner) {
                int from = base + order[corner] * 8;
                int to = base + corner * 8;
                out[to] = baked[from];
                out[to + 1] = 1.5f - baked[from + 1];
                out[to + 2] = baked[from + 2];
                out[to + 3] = baked[from + 3];
                out[to + 4] = baked[from + 4];
                out[to + 5] = baked[from + 5];
                out[to + 6] = -baked[from + 6];
                out[to + 7] = baked[from + 7];
            }
        }
        return out;
    }

    static float[] turned(float[] source, int quads, double degrees) {
        float cos = (float)Math.cos(Math.toRadians(degrees));
        float sin = (float)Math.sin(Math.toRadians(degrees));
        float[] out = (float[])source.clone();
        for (int at = 0; at < quads * 4 * 8; at += 8) {
            float x = source[at] - 0.5f;
            float y = source[at + 1] - 0.5f;
            out[at] = 0.5f + x * cos - y * sin;
            out[at + 1] = 0.5f + x * sin + y * cos;
            float nx = source[at + 5];
            float ny = source[at + 6];
            out[at + 5] = nx * cos - ny * sin;
            out[at + 6] = nx * sin + ny * cos;
        }
        return out;
    }

    public static synchronized void forget() {
        CACHE.clear();
        MISSING.clear();
    }

    public static interface Source {
        public String read(String var1);
    }
}

