/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.core.animation.AnimationClip;
import net.millida.core.model.GeometryModel;
import net.millida.core.particle.ParticleEffect;

public final class BlockbenchModel {
    private final GeometryModel geometry;
    private final GeometryModel slimGeometry;
    private final Map<String, AnimationClip> animations;
    private final Map<String, ParticleEffect> particles;
    private final byte[] texture;

    public BlockbenchModel(GeometryModel geometry, Map<String, AnimationClip> animations, byte[] texture) {
        this(geometry, null, animations, texture);
    }

    public BlockbenchModel(GeometryModel geometry, GeometryModel slimGeometry, Map<String, AnimationClip> animations, byte[] texture) {
        this(geometry, slimGeometry, animations, null, texture);
    }

    public BlockbenchModel(GeometryModel geometry, GeometryModel slimGeometry, Map<String, AnimationClip> animations, Map<String, ParticleEffect> particles, byte[] texture) {
        this.geometry = geometry;
        this.slimGeometry = slimGeometry;
        this.animations = animations == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<String, AnimationClip>(animations));
        this.particles = particles == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<String, ParticleEffect>(particles));
        this.texture = texture == null ? null : (byte[])texture.clone();
    }

    public Map<String, ParticleEffect> particles() {
        return this.particles;
    }

    public GeometryModel geometry() {
        return this.geometry;
    }

    public GeometryModel geometry(boolean slim) {
        return slim && this.slimGeometry != null ? this.slimGeometry : this.geometry;
    }

    public boolean hasSlimGeometry() {
        return this.slimGeometry != null;
    }

    public Map<String, AnimationClip> animations() {
        return this.animations;
    }

    public byte[] texture() {
        return this.texture == null ? null : (byte[])this.texture.clone();
    }

    public boolean hasTexture() {
        return this.texture != null && this.texture.length > 0;
    }
}

