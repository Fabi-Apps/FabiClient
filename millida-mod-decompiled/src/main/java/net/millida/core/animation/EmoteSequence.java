/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.animation.AnimationClip;

public final class EmoteSequence {
    private final AnimationClip intro;
    private final AnimationClip main;

    private EmoteSequence(AnimationClip intro, AnimationClip main) {
        this.intro = intro;
        this.main = main;
    }

    public static EmoteSequence single(AnimationClip clip) {
        return clip == null ? null : new EmoteSequence(null, clip);
    }

    public static EmoteSequence of(Map<String, AnimationClip> clips, AnimationClip chosen) {
        if (chosen == null) {
            return null;
        }
        if (clips == null || clips.isEmpty()) {
            return EmoteSequence.single(chosen);
        }
        if (chosen.loop()) {
            return new EmoteSequence(EmoteSequence.introOf(clips, chosen), chosen);
        }
        AnimationClip loop = EmoteSequence.loopOf(clips, chosen);
        return loop == null ? EmoteSequence.single(chosen) : new EmoteSequence(chosen, loop);
    }

    private static AnimationClip introOf(Map<String, AnimationClip> clips, AnimationClip chosen) {
        for (Map.Entry<String, AnimationClip> entry : clips.entrySet()) {
            AnimationClip clip = entry.getValue();
            List<String> name = EmoteSequence.words(entry.getKey());
            if (clip == chosen || EmoteSequence.backup(name) || !name.contains("start") && !name.contains("pre") && !name.contains("first")) continue;
            return clip;
        }
        return null;
    }

    private static AnimationClip loopOf(Map<String, AnimationClip> clips, AnimationClip chosen) {
        AnimationClip named = null;
        for (Map.Entry<String, AnimationClip> entry : clips.entrySet()) {
            AnimationClip clip = entry.getValue();
            List<String> name = EmoteSequence.words(entry.getKey());
            if (clip == chosen || EmoteSequence.backup(name) || !name.contains("loop")) continue;
            if (clip.loop()) {
                return clip;
            }
            if (named != null) continue;
            named = clip;
        }
        return named;
    }

    private static List<String> words(String name) {
        return Arrays.asList((name == null ? "" : name.toLowerCase(Locale.ROOT)).split("[^a-z0-9]+"));
    }

    private static boolean backup(List<String> name) {
        for (String word : name) {
            if (!word.contains("bkp")) continue;
            return true;
        }
        return false;
    }

    public AnimationClip clipAt(float seconds) {
        return this.intro != null && seconds < this.intro.lengthSeconds() ? this.intro : this.main;
    }

    public float timeAt(float seconds) {
        if (this.intro == null) {
            return seconds;
        }
        return seconds < this.intro.lengthSeconds() ? seconds : seconds - this.intro.lengthSeconds();
    }

    public boolean finishedAt(float seconds) {
        if (this.main.loop()) {
            return false;
        }
        float total = (this.intro == null ? 0.0f : this.intro.lengthSeconds()) + this.main.lengthSeconds();
        return seconds >= total;
    }

    public AnimationClip intro() {
        return this.intro;
    }

    public AnimationClip main() {
        return this.main;
    }
}

