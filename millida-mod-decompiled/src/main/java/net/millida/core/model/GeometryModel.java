/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.model.GeometryBone;

public final class GeometryModel {
    private final String identifier;
    private final int textureWidth;
    private final int textureHeight;
    private final List<GeometryBone> bones;

    public GeometryModel(String identifier, int textureWidth, int textureHeight, List<GeometryBone> bones) {
        this.identifier = identifier;
        this.textureWidth = textureWidth <= 0 ? 64 : textureWidth;
        this.textureHeight = textureHeight <= 0 ? 64 : textureHeight;
        this.bones = Collections.unmodifiableList(new ArrayList<GeometryBone>(bones));
    }

    public String identifier() {
        return this.identifier;
    }

    public int textureWidth() {
        return this.textureWidth;
    }

    public int textureHeight() {
        return this.textureHeight;
    }

    public List<GeometryBone> bones() {
        return this.bones;
    }

    public GeometryBone bone(String name) {
        for (GeometryBone bone : this.bones) {
            if (!bone.name().equals(name)) continue;
            return bone;
        }
        return null;
    }

    public boolean hasBone(String name) {
        return this.bone(name) != null;
    }

    public int cubeCount() {
        int total = 0;
        for (GeometryBone bone : this.bones) {
            total += bone.cubes().size();
        }
        return total;
    }
}

