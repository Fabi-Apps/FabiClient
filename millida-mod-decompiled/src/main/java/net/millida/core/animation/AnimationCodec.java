/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.animation.AnimationChannel;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.BoneAnimation;
import net.millida.core.animation.Interpolation;
import net.millida.core.animation.Keyframe;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class AnimationCodec {
    private AnimationCodec() {
    }

    public static Map<String, AnimationClip> parse(String json) {
        JsonValue root = Json.parse(json);
        JsonValue animations = root.get("animations");
        if (!animations.isObject()) {
            return Collections.emptyMap();
        }
        LinkedHashMap<String, AnimationClip> clips = new LinkedHashMap<String, AnimationClip>();
        for (String name : animations.keys()) {
            AnimationClip clip;
            JsonValue body = animations.get(name);
            if (!body.isObject() || (clip = AnimationCodec.clip(name, body)).bones().isEmpty() && clip.particleEvents().isEmpty()) continue;
            clips.put(name, clip);
        }
        return Collections.unmodifiableMap(clips);
    }

    static AnimationClip clip(String name, JsonValue object) {
        boolean loop = object.get("loop").asBoolean(false);
        float length = object.get("animation_length").asFloat(0.0f);
        LinkedHashMap<String, BoneAnimation> bones = new LinkedHashMap<String, BoneAnimation>();
        JsonValue boneRoot = object.get("bones");
        if (boneRoot.isObject()) {
            for (String boneName : boneRoot.keys()) {
                JsonValue bone = boneRoot.get(boneName);
                if (!bone.isObject()) continue;
                bones.put(boneName, new BoneAnimation(boneName, AnimationCodec.turned(AnimationCodec.channel(bone.get("rotation"), 0.0f)), AnimationCodec.channel(bone.get("position"), 0.0f), AnimationCodec.channel(bone.get("scale"), 1.0f), AnimationCodec.worldRotation(bone.get("relative_to"))));
            }
        }
        if (length <= 0.0f) {
            length = AnimationCodec.longestFrame(bones);
        }
        return new AnimationClip(name, length, loop, bones, AnimationCodec.particleEvents(object.get("particle_effects")), AnimationCodec.particleEvents(object.get("sound_effects")));
    }

    static boolean worldRotation(JsonValue relativeTo) {
        String rotation = relativeTo.get("rotation").asString(null);
        return rotation != null && !rotation.trim().isEmpty();
    }

    static List<AnimationClip.ParticleEvent> particleEvents(JsonValue object) {
        if (!object.isObject()) {
            return Collections.emptyList();
        }
        ArrayList<AnimationClip.ParticleEvent> out = new ArrayList<AnimationClip.ParticleEvent>();
        for (String key : object.keys()) {
            float time;
            try {
                time = Float.parseFloat(key);
            }
            catch (NumberFormatException skip) {
                continue;
            }
            JsonValue body = object.get(key);
            if (body.isArray()) {
                for (JsonValue entry : body.items()) {
                    AnimationCodec.addEvent(out, time, entry);
                }
                continue;
            }
            AnimationCodec.addEvent(out, time, body);
        }
        return Collections.unmodifiableList(out);
    }

    static void addEvent(List<AnimationClip.ParticleEvent> out, float time, JsonValue body) {
        String effect;
        String string = effect = body.isObject() ? body.get("effect").asString(null) : body.asString(null);
        if (effect == null || effect.trim().isEmpty()) {
            return;
        }
        out.add(new AnimationClip.ParticleEvent(time, effect.trim(), body.isObject() ? body.get("locator").asString(null) : null));
    }

    static float longestFrame(Map<String, BoneAnimation> bones) {
        float longest = 0.0f;
        for (BoneAnimation bone : bones.values()) {
            longest = Math.max(longest, AnimationCodec.lastTime(bone.rotation()));
            longest = Math.max(longest, AnimationCodec.lastTime(bone.position()));
            longest = Math.max(longest, AnimationCodec.lastTime(bone.scale()));
        }
        return longest;
    }

    static float lastTime(AnimationChannel channel) {
        List<Keyframe> frames = channel.frames();
        return frames.isEmpty() ? 0.0f : frames.get(frames.size() - 1).time();
    }

    static AnimationChannel turned(AnimationChannel channel) {
        ArrayList<Keyframe> frames = new ArrayList<Keyframe>(channel.frames().size());
        for (Keyframe frame : channel.frames()) {
            frames.add(new Keyframe(frame.time(), -frame.preX(), frame.preY(), -frame.preZ(), -frame.x(), frame.y(), -frame.z(), frame.interpolation()));
        }
        float[] rest = channel.fallback();
        return new AnimationChannel(frames, new float[]{-rest[0], rest[1], -rest[2]});
    }

    static AnimationChannel channel(JsonValue value, float fallbackValue) {
        float[] fallback = new float[]{fallbackValue, fallbackValue, fallbackValue};
        if (value.isNull()) {
            return new AnimationChannel(Collections.emptyList(), fallback);
        }
        if (value.isArray() || value.isNumber()) {
            float[] vector = AnimationCodec.vector(value, fallbackValue);
            return AnimationChannel.constant(vector[0], vector[1], vector[2]);
        }
        if (!value.isObject()) {
            return new AnimationChannel(Collections.emptyList(), fallback);
        }
        ArrayList<Keyframe> frames = new ArrayList<Keyframe>();
        for (String key : value.keys()) {
            float time;
            try {
                time = Float.parseFloat(key);
            }
            catch (NumberFormatException e) {
                continue;
            }
            JsonValue frame = value.get(key);
            Interpolation interpolation = Interpolation.LINEAR;
            JsonValue arriving = frame;
            if (frame.isObject()) {
                JsonValue leaving;
                if (frame.has("lerp_mode")) {
                    interpolation = Interpolation.parse(frame.get("lerp_mode").asString(null));
                }
                JsonValue jsonValue = leaving = frame.has("post") ? frame.get("post") : frame.get("pre");
                if (leaving.isNull()) {
                    leaving = frame.get("vector");
                }
                arriving = frame.has("pre") ? frame.get("pre") : leaving;
                frame = leaving;
            }
            if (frame.isNull()) continue;
            float[] vector = AnimationCodec.vector(frame, fallbackValue);
            float[] before = arriving.isNull() ? vector : AnimationCodec.vector(arriving, fallbackValue);
            frames.add(new Keyframe(time, before[0], before[1], before[2], vector[0], vector[1], vector[2], interpolation));
        }
        return new AnimationChannel(frames, fallback);
    }

    static float[] vector(JsonValue value, float fallback) {
        float[] out = new float[]{fallback, fallback, fallback};
        if (value.isNumber()) {
            float single = value.asFloat(fallback);
            return new float[]{single, single, single};
        }
        if (value.isArray()) {
            for (int i = 0; i < 3 && i < value.size(); ++i) {
                out[i] = value.get(i).asFloat(fallback);
            }
        }
        return out;
    }
}

