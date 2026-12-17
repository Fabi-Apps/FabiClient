/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import net.millida.core.model.CubeFace;

public final class GeometryCube {
    private final float[] origin;
    private final float[] size;
    private final float[] uv;
    private final float inflate;
    private final boolean mirror;
    private final float[] rotation;
    private final float[] pivot;
    private final Map<CubeFace, float[]> faces;

    public GeometryCube(float[] origin, float[] size, float[] uv, float inflate, boolean mirror) {
        this(origin, size, uv, inflate, mirror, null, null, null);
    }

    public GeometryCube(float[] origin, float[] size, float[] uv, float inflate, boolean mirror, float[] rotation, float[] pivot, Map<CubeFace, float[]> faces) {
        float[] fArray;
        float[] fArray2;
        float[] fArray3;
        float[] fArray4;
        if (origin == null) {
            float[] fArray5 = new float[3];
            fArray5[0] = 0.0f;
            fArray5[1] = 0.0f;
            fArray4 = fArray5;
            fArray5[2] = 0.0f;
        } else {
            fArray4 = this.origin = (float[])origin.clone();
        }
        if (size == null) {
            float[] fArray6 = new float[3];
            fArray6[0] = 0.0f;
            fArray6[1] = 0.0f;
            fArray3 = fArray6;
            fArray6[2] = 0.0f;
        } else {
            fArray3 = this.size = (float[])size.clone();
        }
        if (uv == null) {
            float[] fArray7 = new float[2];
            fArray7[0] = 0.0f;
            fArray2 = fArray7;
            fArray7[1] = 0.0f;
        } else {
            fArray2 = (float[])uv.clone();
        }
        this.uv = fArray2;
        this.inflate = inflate;
        this.mirror = mirror;
        if (rotation == null) {
            float[] fArray8 = new float[3];
            fArray8[0] = 0.0f;
            fArray8[1] = 0.0f;
            fArray = fArray8;
            fArray8[2] = 0.0f;
        } else {
            fArray = (float[])rotation.clone();
        }
        this.rotation = fArray;
        float[] fArray9 = this.pivot = pivot == null ? null : (float[])pivot.clone();
        if (faces == null || faces.isEmpty()) {
            this.faces = Collections.emptyMap();
        } else {
            EnumMap<CubeFace, float[]> copy = new EnumMap<CubeFace, float[]>(CubeFace.class);
            for (Map.Entry<CubeFace, float[]> entry : faces.entrySet()) {
                if (entry.getValue() == null || entry.getValue().length < 4) continue;
                copy.put(entry.getKey(), (float[])entry.getValue().clone());
            }
            this.faces = Collections.unmodifiableMap(copy);
        }
    }

    public float originX() {
        return this.origin[0];
    }

    public float originY() {
        return this.origin[1];
    }

    public float originZ() {
        return this.origin[2];
    }

    public float sizeX() {
        return this.size[0];
    }

    public float sizeY() {
        return this.size[1];
    }

    public float sizeZ() {
        return this.size[2];
    }

    public float textureU() {
        return this.uv[0];
    }

    public float textureV() {
        return this.uv[1];
    }

    public float inflate() {
        return this.inflate;
    }

    public boolean mirror() {
        return this.mirror;
    }

    public float rotationX() {
        return this.rotation[0];
    }

    public float rotationY() {
        return this.rotation[1];
    }

    public float rotationZ() {
        return this.rotation[2];
    }

    public boolean rotated() {
        return this.rotation[0] != 0.0f || this.rotation[1] != 0.0f || this.rotation[2] != 0.0f;
    }

    public float pivotX() {
        return this.pivot == null ? this.originX() + this.sizeX() / 2.0f : this.pivot[0];
    }

    public float pivotY() {
        return this.pivot == null ? this.originY() + this.sizeY() / 2.0f : this.pivot[1];
    }

    public float pivotZ() {
        return this.pivot == null ? this.originZ() + this.sizeZ() / 2.0f : this.pivot[2];
    }

    public float[] face(CubeFace face) {
        float[] rect = this.faces.get((Object)face);
        return rect == null ? null : (float[])rect.clone();
    }

    public boolean hasFaceUv() {
        return !this.faces.isEmpty();
    }

    public boolean isEmpty() {
        return this.sizeX() <= 0.0f && this.sizeY() <= 0.0f && this.sizeZ() <= 0.0f;
    }
}

