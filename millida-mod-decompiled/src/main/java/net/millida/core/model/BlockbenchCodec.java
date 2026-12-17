/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.millida.core.animation.AnimationChannel;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.BoneAnimation;
import net.millida.core.animation.Interpolation;
import net.millida.core.animation.Keyframe;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.model.Base64Png;
import net.millida.core.model.BlockbenchModel;
import net.millida.core.model.CubeFace;
import net.millida.core.model.GeometryBone;
import net.millida.core.model.GeometryCube;
import net.millida.core.model.GeometryModel;

public final class BlockbenchCodec {
    public static final int MAX_BONES = 768;
    public static final int MAX_CUBES = 1024;

    private BlockbenchCodec() {
    }

    public static boolean looksLikeBbmodel(String json) {
        if (json == null) {
            return false;
        }
        JsonValue root = Json.parse(json);
        return root.isObject() && root.get("elements").isArray() && root.get("outliner").isArray();
    }

    public static BlockbenchModel parse(String json, String identifier) {
        JsonValue root = Json.parse(json);
        if (!root.isObject()) {
            return null;
        }
        JsonValue resolution = root.get("resolution");
        int width = resolution.get("width").asInt(64);
        int height = resolution.get("height").asInt(64);
        Map<String, JsonValue> elements = BlockbenchCodec.elementsByUuid(root.get("elements"));
        Builder builder = new Builder(elements);
        builder.walk(root.get("outliner"), null);
        String name = identifier != null ? identifier : "geometry." + root.get("name").asString("model");
        GeometryModel geometry = new GeometryModel(name, width, height, builder.bones);
        Map<String, AnimationClip> animations = BlockbenchCodec.animations(root.get("animations"), builder.boneNameByUuid);
        return new BlockbenchModel(geometry, animations, BlockbenchCodec.texture(root.get("textures")));
    }

    static Map<String, JsonValue> elementsByUuid(JsonValue array) {
        HashMap<String, JsonValue> byUuid = new HashMap<String, JsonValue>();
        if (!array.isArray()) {
            return byUuid;
        }
        for (JsonValue element : array.items()) {
            if (!element.isObject()) continue;
            byUuid.put(element.get("uuid").asString(""), element);
        }
        return byUuid;
    }

    static GeometryCube cube(JsonValue element) {
        float[] fArray;
        float[] from = BlockbenchCodec.vector(element.get("from"), 3);
        float[] to = BlockbenchCodec.vector(element.get("to"), 3);
        float[] size = new float[]{to[0] - from[0], to[1] - from[1], to[2] - from[2]};
        float[] pivot = BlockbenchCodec.vector(element.get("origin"), 3);
        float[] rotation = BlockbenchCodec.vector(element.get("rotation"), 3);
        float inflate = element.get("inflate").asFloat(0.0f);
        boolean boxUv = element.get("box_uv").asBoolean(false);
        if (boxUv) {
            fArray = BlockbenchCodec.vector(element.get("uv_offset"), 2);
        } else {
            float[] fArray2 = new float[2];
            fArray2[0] = 0.0f;
            fArray = fArray2;
            fArray2[1] = 0.0f;
        }
        float[] uv = fArray;
        Map<CubeFace, float[]> faces = boxUv ? null : BlockbenchCodec.faces(element.get("faces"));
        return new GeometryCube(from, size, uv, inflate, false, rotation, pivot, faces);
    }

    static Map<CubeFace, float[]> faces(JsonValue object) {
        if (!object.isObject()) {
            return null;
        }
        EnumMap<CubeFace, float[]> faces = new EnumMap<CubeFace, float[]>(CubeFace.class);
        for (String key : object.keys()) {
            CubeFace face = CubeFace.byKey(key);
            JsonValue body = object.get(key);
            if (face == null || !body.isObject() || body.get("texture").isNull()) continue;
            float[] rect = BlockbenchCodec.vector(body.get("uv"), 4);
            float rotationDegrees = body.get("rotation").asFloat(0.0f);
            faces.put(face, new float[]{rect[2], rect[1], rect[0], rect[3], rotationDegrees});
        }
        return faces;
    }

    static byte[] texture(JsonValue textures) {
        if (!textures.isArray()) {
            return null;
        }
        for (JsonValue texture : textures.items()) {
            byte[] data;
            if (!texture.isObject() || (data = Base64Png.decode(texture.get("source").asString(null))) == null) continue;
            return data;
        }
        return null;
    }

    static Map<String, AnimationClip> animations(JsonValue array, Map<String, String> boneNameByUuid) {
        LinkedHashMap<String, AnimationClip> clips = new LinkedHashMap<String, AnimationClip>();
        if (!array.isArray()) {
            return clips;
        }
        for (JsonValue animation : array.items()) {
            if (!animation.isObject()) continue;
            String name = animation.get("name").asString("animation");
            boolean loop = "loop".equalsIgnoreCase(animation.get("loop").asString("once")) || animation.get("loop").asBoolean(false);
            float length = animation.get("length").asFloat(0.0f);
            LinkedHashMap<String, BoneAnimation> bones = new LinkedHashMap<String, BoneAnimation>();
            JsonValue animators = animation.get("animators");
            if (animators.isObject()) {
                for (String uuid : animators.keys()) {
                    JsonValue animator = animators.get(uuid);
                    if (!animator.isObject()) continue;
                    String bone = boneNameByUuid.get(uuid);
                    if (bone == null) {
                        bone = animator.get("name").asString(null);
                    }
                    if (bone == null) continue;
                    bones.put(bone, BlockbenchCodec.boneAnimation(bone, animator.get("keyframes")));
                }
            }
            if (bones.isEmpty()) continue;
            clips.put(name, new AnimationClip(name, length, loop, bones));
        }
        return clips;
    }

    static BoneAnimation boneAnimation(String bone, JsonValue keyframes) {
        ArrayList<Keyframe> rotation = new ArrayList<Keyframe>();
        ArrayList<Keyframe> position = new ArrayList<Keyframe>();
        ArrayList<Keyframe> scale = new ArrayList<Keyframe>();
        if (keyframes.isArray()) {
            for (JsonValue frame : keyframes.items()) {
                JsonValue point;
                if (!frame.isObject()) continue;
                String channel = frame.get("channel").asString("");
                JsonValue points = frame.get("data_points");
                JsonValue jsonValue = point = points.isArray() && points.size() > 0 ? points.get(0) : JsonValue.NULL;
                if (!point.isObject()) continue;
                Keyframe made = new Keyframe(frame.get("time").asFloat(0.0f), BlockbenchCodec.number(point.get("x")), BlockbenchCodec.number(point.get("y")), BlockbenchCodec.number(point.get("z")), Interpolation.parse(frame.get("interpolation").asString("linear")));
                if ("rotation".equals(channel)) {
                    rotation.add(made);
                    continue;
                }
                if ("position".equals(channel)) {
                    position.add(made);
                    continue;
                }
                if (!"scale".equals(channel)) continue;
                scale.add(made);
            }
        }
        return new BoneAnimation(bone, new AnimationChannel(rotation, new float[]{0.0f, 0.0f, 0.0f}), new AnimationChannel(position, new float[]{0.0f, 0.0f, 0.0f}), new AnimationChannel(scale, new float[]{1.0f, 1.0f, 1.0f}));
    }

    static float number(JsonValue value) {
        if (value.isNumber()) {
            return value.asFloat(0.0f);
        }
        String raw = value.asString(null);
        if (raw == null) {
            return 0.0f;
        }
        try {
            return Float.parseFloat(raw.trim());
        }
        catch (NumberFormatException e) {
            return 0.0f;
        }
    }

    static float[] vector(JsonValue value, int length) {
        float[] out = new float[length];
        if (!value.isArray()) {
            return out;
        }
        for (int i = 0; i < length && i < value.size(); ++i) {
            out[i] = value.get(i).asFloat(0.0f);
        }
        return out;
    }

    private static final class Builder {
        private final Map<String, JsonValue> elements;
        private final List<GeometryBone> bones = new ArrayList<GeometryBone>();
        private final Map<String, String> boneNameByUuid = new LinkedHashMap<String, String>();
        private final Set<String> taken = new HashSet<String>();
        private int cubeBudget = 1024;

        Builder(Map<String, JsonValue> elements) {
            this.elements = elements;
        }

        void walk(JsonValue nodes, String parentName) {
            if (!nodes.isArray()) {
                return;
            }
            for (JsonValue node : nodes.items()) {
                if (!node.isObject()) continue;
                this.group(node, parentName);
            }
        }

        private void group(JsonValue node, String parentName) {
            if (this.bones.size() >= 768) {
                return;
            }
            String name = this.unique(node.get("name").asString("bone"));
            this.boneNameByUuid.put(node.get("uuid").asString(""), name);
            float[] pivot = BlockbenchCodec.vector(node.get("origin"), 3);
            float[] rotation = BlockbenchCodec.vector(node.get("rotation"), 3);
            ArrayList<GeometryCube> cubes = new ArrayList<GeometryCube>();
            JsonValue children = node.get("children");
            ArrayList<JsonValue> groups = new ArrayList<JsonValue>();
            if (children.isArray()) {
                for (JsonValue child : children.items()) {
                    if (child.isString()) {
                        GeometryCube cube;
                        JsonValue element = this.elements.get(child.asString(""));
                        if (element == null || cubes.size() >= this.cubeBudget || (cube = BlockbenchCodec.cube(element)).isEmpty()) continue;
                        cubes.add(cube);
                        continue;
                    }
                    if (!child.isObject()) continue;
                    groups.add(child);
                }
            }
            this.cubeBudget -= cubes.size();
            this.bones.add(new GeometryBone(name, parentName, pivot, rotation, false, cubes));
            for (JsonValue child : groups) {
                this.group(child, name);
            }
        }

        private String unique(String name) {
            String candidate = name;
            int suffix = 2;
            while (!this.taken.add(candidate)) {
                candidate = name + "_" + suffix;
                ++suffix;
            }
            return candidate;
        }
    }
}

