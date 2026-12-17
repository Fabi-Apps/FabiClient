/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Collections;
import java.util.List;
import net.millida.core.model.MeshQuad;
import net.millida.core.model.PlayerAnchor;

public final class MeshBone {
    private final String name;
    private final int parent;
    private final float offsetX;
    private final float offsetY;
    private final float offsetZ;
    private final float rotationX;
    private final float rotationY;
    private final float rotationZ;
    private final float absoluteX;
    private final float absoluteY;
    private final float absoluteZ;
    private final PlayerAnchor anchor;
    private final String side;
    private final List<MeshQuad> quads;

    public MeshBone(String name, int parent, float offsetX, float offsetY, float offsetZ, float rotationX, float rotationY, float rotationZ, List<MeshQuad> quads) {
        this(name, parent, offsetX, offsetY, offsetZ, rotationX, rotationY, rotationZ, offsetX, offsetY, offsetZ, null, quads);
    }

    public MeshBone(String name, int parent, float offsetX, float offsetY, float offsetZ, float rotationX, float rotationY, float rotationZ, float absoluteX, float absoluteY, float absoluteZ, PlayerAnchor anchor, List<MeshQuad> quads) {
        this(name, parent, offsetX, offsetY, offsetZ, rotationX, rotationY, rotationZ, absoluteX, absoluteY, absoluteZ, anchor, null, quads);
    }

    public MeshBone(String name, int parent, float offsetX, float offsetY, float offsetZ, float rotationX, float rotationY, float rotationZ, float absoluteX, float absoluteY, float absoluteZ, PlayerAnchor anchor, String side, List<MeshQuad> quads) {
        this.side = side;
        this.name = name;
        this.parent = parent;
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.rotationX = rotationX;
        this.rotationY = rotationY;
        this.rotationZ = rotationZ;
        this.absoluteX = absoluteX;
        this.absoluteY = absoluteY;
        this.absoluteZ = absoluteZ;
        this.anchor = anchor;
        this.quads = quads == null ? Collections.emptyList() : Collections.unmodifiableList(quads);
    }

    public PlayerAnchor anchor() {
        return this.anchor;
    }

    public float absoluteX() {
        return this.absoluteX;
    }

    public float absoluteY() {
        return this.absoluteY;
    }

    public float absoluteZ() {
        return this.absoluteZ;
    }

    public String side() {
        return this.side;
    }

    public String name() {
        return this.name;
    }

    public int parent() {
        return this.parent;
    }

    public float offsetX() {
        return this.offsetX;
    }

    public float offsetY() {
        return this.offsetY;
    }

    public float offsetZ() {
        return this.offsetZ;
    }

    public float rotationX() {
        return this.rotationX;
    }

    public float rotationY() {
        return this.rotationY;
    }

    public float rotationZ() {
        return this.rotationZ;
    }

    public List<MeshQuad> quads() {
        return this.quads;
    }
}

