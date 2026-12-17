/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.animation.BoneAnimation;
import net.millida.core.animation.BonePose;

public final class AnimationClip {
    private final String name;
    private final float lengthSeconds;
    private final boolean loop;
    private final Map<String, BoneAnimation> bones;
    private final List<ParticleEvent> particleEvents;
    private List<ParticleEvent> soundEvents = Collections.emptyList();

    public AnimationClip(String name, float lengthSeconds, boolean loop, Map<String, BoneAnimation> bones) {
        this(name, lengthSeconds, loop, bones, Collections.emptyList());
    }

    public AnimationClip(String name, float lengthSeconds, boolean loop, Map<String, BoneAnimation> bones, List<ParticleEvent> particleEvents) {
        this.name = name;
        this.lengthSeconds = Math.max(0.0f, lengthSeconds);
        this.loop = loop;
        this.bones = Collections.unmodifiableMap(new LinkedHashMap<String, BoneAnimation>(bones));
        this.particleEvents = particleEvents == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<ParticleEvent>(particleEvents));
    }

    public AnimationClip(String name, float lengthSeconds, boolean loop, Map<String, BoneAnimation> bones, List<ParticleEvent> particleEvents, List<ParticleEvent> soundEvents) {
        this(name, lengthSeconds, loop, bones, particleEvents);
        this.soundEvents = soundEvents == null || soundEvents.isEmpty() ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<ParticleEvent>(soundEvents));
    }

    public List<ParticleEvent> particleEvents() {
        return this.particleEvents;
    }

    public List<ParticleEvent> soundEvents() {
        return this.soundEvents;
    }

    public String name() {
        return this.name;
    }

    public float lengthSeconds() {
        return this.lengthSeconds;
    }

    public boolean loop() {
        return this.loop;
    }

    public Map<String, BoneAnimation> bones() {
        return this.bones;
    }

    public BoneAnimation bone(String boneName) {
        return this.bones.get(boneName);
    }

    public boolean worldRotation(String boneName) {
        BoneAnimation animation = this.bones.get(boneName);
        return animation != null && animation.worldRotation();
    }

    public float clampTime(float seconds) {
        if (this.lengthSeconds <= 0.0f) {
            return 0.0f;
        }
        if (!this.loop) {
            return Math.min(seconds, this.lengthSeconds);
        }
        float wrapped = seconds % this.lengthSeconds;
        return wrapped < 0.0f ? wrapped + this.lengthSeconds : wrapped;
    }

    public void pose(String boneName, float seconds, BonePose out, float weight) {
        BoneAnimation animation = this.bones.get(boneName);
        if (animation == null || weight <= 0.0f) {
            return;
        }
        float time = this.clampTime(seconds);
        float[] buffer = new float[3];
        animation.rotation().sample(time, buffer);
        out.addRotation(buffer[0] * weight, buffer[1] * weight, buffer[2] * weight);
        animation.position().sample(time, buffer);
        out.addPosition(buffer[0] * weight, buffer[1] * weight, buffer[2] * weight);
        animation.scale().sample(time, buffer);
        out.multiplyScale(1.0f + (buffer[0] - 1.0f) * weight, 1.0f + (buffer[1] - 1.0f) * weight, 1.0f + (buffer[2] - 1.0f) * weight);
    }

    public static final class ParticleEvent {
        private final float time;
        private final String effect;
        private final String locator;

        public ParticleEvent(float time, String effect, String locator) {
            this.time = time;
            this.effect = effect;
            this.locator = locator;
        }

        public float time() {
            return this.time;
        }

        public String effect() {
            return this.effect;
        }

        public String locator() {
            return this.locator;
        }
    }
}

