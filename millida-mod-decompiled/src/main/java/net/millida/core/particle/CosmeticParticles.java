/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.millida.core.animation.AnimationClip;
import net.millida.core.model.GeometryMesh;
import net.millida.core.model.MeshPose;
import net.millida.core.particle.EmitterSpace;
import net.millida.core.particle.ParticleEffect;
import net.millida.core.particle.ParticleSystem;

public final class CosmeticParticles {
    public static final int MAX_EFFECTS = 8;
    private final Map<String, ParticleEffect> effects;
    private final List<ParticleSystem> systems = new ArrayList<ParticleSystem>();
    private final List<String> locators = new ArrayList<String>();
    private final double[] world = new double[3];
    private float lastClipTime = -1.0f;
    private AnimationClip lastClip;

    public CosmeticParticles(Map<String, ParticleEffect> effects) {
        this.effects = effects;
    }

    public boolean idle() {
        return this.systems.isEmpty();
    }

    public List<ParticleSystem> systems() {
        return this.systems;
    }

    public void clear() {
        this.systems.clear();
        this.locators.clear();
        this.lastClipTime = -1.0f;
    }

    public void update(AnimationClip clip, float clipTime, float delta, MeshPose pose, EmitterSpace space) {
        if (this.effects.isEmpty()) {
            return;
        }
        if (clip != this.lastClip) {
            this.lastClip = clip;
            this.lastClipTime = -1.0f;
        }
        if (clip != null) {
            this.fireEvents(clip, clipTime);
        }
        this.lastClipTime = clipTime;
        int at = 0;
        while (at < this.systems.size()) {
            ParticleSystem system = this.systems.get(at);
            float[] origin = CosmeticParticles.originOf(pose, this.locators.get(at));
            space.toWorld(origin[0], origin[1], origin[2], this.world);
            system.update(delta, this.world[0], this.world[1], this.world[2]);
            if (system.finished()) {
                this.systems.remove(at);
                this.locators.remove(at);
                continue;
            }
            ++at;
        }
    }

    private void fireEvents(AnimationClip clip, float clipTime) {
        if (clip.particleEvents().isEmpty()) {
            return;
        }
        boolean wrapped = clipTime < this.lastClipTime;
        for (AnimationClip.ParticleEvent event : clip.particleEvents()) {
            ParticleEffect effect;
            boolean bl = wrapped ? event.time() > this.lastClipTime || event.time() <= clipTime : event.time() > this.lastClipTime && event.time() <= clipTime;
            boolean due = bl;
            if (!due || (effect = this.effects.get(event.effect())) == null || this.systems.size() >= 8 || effect.looping() && this.running(event.effect())) continue;
            this.systems.add(new ParticleSystem(effect));
            this.locators.add(event.locator());
        }
    }

    private boolean running(String effect) {
        for (ParticleSystem system : this.systems) {
            if (!effect.equals(system.effect().identifier())) continue;
            return true;
        }
        return false;
    }

    static float[] originOf(MeshPose pose, String locator) {
        float[] out = new float[3];
        if (pose == null || locator == null) {
            return out;
        }
        GeometryMesh mesh = pose.mesh();
        int index = mesh.indexOf(locator);
        if (index < 0) {
            return out;
        }
        float[] matrix = pose.matrixOf(index);
        if (matrix == null) {
            return out;
        }
        out[0] = matrix[3] * 0.0625f;
        out[1] = matrix[7] * 0.0625f;
        out[2] = matrix[11] * 0.0625f;
        return out;
    }
}

