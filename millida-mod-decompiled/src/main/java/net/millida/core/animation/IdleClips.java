/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.Map;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.EmoteSequence;

public final class IdleClips {
    private IdleClips() {
    }

    public static AnimationClip bones(Map<String, AnimationClip> clips, AnimationClip named) {
        if (named == null || named.loop() || clips == null || clips.isEmpty()) {
            return named;
        }
        EmoteSequence sequence = EmoteSequence.of(clips, named);
        AnimationClip loop = sequence == null ? null : sequence.main();
        return loop == null || loop.bones().isEmpty() ? named : loop;
    }

    public static AnimationClip events(Map<String, AnimationClip> clips, AnimationClip named, float seconds) {
        AnimationClip loop = IdleClips.eventLoop(clips, named);
        return loop != null && seconds >= named.lengthSeconds() ? loop : named;
    }

    public static float eventsTime(Map<String, AnimationClip> clips, AnimationClip named, float seconds) {
        if (named == null) {
            return seconds;
        }
        AnimationClip loop = IdleClips.eventLoop(clips, named);
        if (loop != null && seconds >= named.lengthSeconds()) {
            return loop.clampTime(seconds - named.lengthSeconds());
        }
        return named.clampTime(seconds);
    }

    private static AnimationClip eventLoop(Map<String, AnimationClip> clips, AnimationClip named) {
        AnimationClip loop;
        if (named == null || named.loop() || clips == null || clips.isEmpty() || named.lengthSeconds() <= 0.0f) {
            return null;
        }
        EmoteSequence sequence = EmoteSequence.of(clips, named);
        AnimationClip animationClip = loop = sequence == null ? null : sequence.main();
        if (loop == null || loop == named || !loop.loop() || loop.particleEvents().isEmpty()) {
            return null;
        }
        return loop;
    }
}

