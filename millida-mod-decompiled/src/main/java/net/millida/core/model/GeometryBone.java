/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.millida.core.model.GeometryCube;

public final class GeometryBone {
    private final String name;
    private final String parent;
    private final float[] pivot;
    private final float[] rotation;
    private final boolean mirror;
    private final String side;
    private final List<GeometryCube> cubes;

    public GeometryBone(String name, String parent, float[] pivot, float[] rotation, boolean mirror, List<GeometryCube> cubes) {
        this(name, parent, pivot, rotation, mirror, null, cubes);
    }

    public GeometryBone(String name, String parent, float[] pivot, float[] rotation, boolean mirror, String side, List<GeometryCube> cubes) {
        float[] fArray;
        float[] fArray2;
        this.side = side == null || side.trim().isEmpty() ? null : side.trim().toLowerCase(Locale.ROOT);
        this.name = name;
        this.parent = parent;
        if (pivot == null) {
            float[] fArray3 = new float[3];
            fArray3[0] = 0.0f;
            fArray3[1] = 0.0f;
            fArray2 = fArray3;
            fArray3[2] = 0.0f;
        } else {
            fArray2 = this.pivot = (float[])pivot.clone();
        }
        if (rotation == null) {
            float[] fArray4 = new float[3];
            fArray4[0] = 0.0f;
            fArray4[1] = 0.0f;
            fArray = fArray4;
            fArray4[2] = 0.0f;
        } else {
            fArray = (float[])rotation.clone();
        }
        this.rotation = fArray;
        this.mirror = mirror;
        this.cubes = Collections.unmodifiableList(new ArrayList<GeometryCube>(cubes));
    }

    public String side() {
        return this.side;
    }

    public String name() {
        return this.name;
    }

    public String parent() {
        return this.parent;
    }

    public boolean mirror() {
        return this.mirror;
    }

    public List<GeometryCube> cubes() {
        return this.cubes;
    }

    public float pivotX() {
        return this.pivot[0];
    }

    public float pivotY() {
        return this.pivot[1];
    }

    public float pivotZ() {
        return this.pivot[2];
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
}

