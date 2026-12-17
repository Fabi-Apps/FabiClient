/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.millida.core.model.MeshBone;

public final class GeometryMesh {
    private final List<MeshBone> bones;
    private final int quadCount;
    private final float textureWidth;
    private final float textureHeight;

    public GeometryMesh(List<MeshBone> bones) {
        this(bones, 64.0f, 64.0f);
    }

    public GeometryMesh(List<MeshBone> bones, float textureWidth, float textureHeight) {
        this.textureWidth = textureWidth <= 0.0f ? 64.0f : textureWidth;
        this.textureHeight = textureHeight <= 0.0f ? 64.0f : textureHeight;
        this.bones = bones == null ? Collections.emptyList() : Collections.unmodifiableList(bones);
        int quads = 0;
        for (MeshBone bone : this.bones) {
            quads += bone.quads().size();
        }
        this.quadCount = quads;
    }

    public float textureWidth() {
        return this.textureWidth;
    }

    public float textureHeight() {
        return this.textureHeight;
    }

    public List<MeshBone> bones() {
        return this.bones;
    }

    public int quadCount() {
        return this.quadCount;
    }

    public boolean isEmpty() {
        return this.quadCount == 0;
    }

    public boolean hasAnchors() {
        for (MeshBone bone : this.bones) {
            if (bone.anchor() == null || !bone.anchor().follows()) continue;
            return true;
        }
        return false;
    }

    public Set<String> sides() {
        LinkedHashSet<String> out = new LinkedHashSet<String>();
        for (MeshBone bone : this.bones) {
            if (bone.side() == null) continue;
            out.add(bone.side());
        }
        return out;
    }

    public int indexOf(String boneName) {
        for (int i = 0; i < this.bones.size(); ++i) {
            if (!this.bones.get(i).name().equals(boneName)) continue;
            return i;
        }
        return -1;
    }
}

