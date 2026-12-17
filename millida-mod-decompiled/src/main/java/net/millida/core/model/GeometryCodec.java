/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.model.CubeFace;
import net.millida.core.model.GeometryBone;
import net.millida.core.model.GeometryCube;
import net.millida.core.model.GeometryModel;

public final class GeometryCodec {
    public static final int MAX_BONES = 768;
    public static final int MAX_CUBES = 1024;

    private GeometryCodec() {
    }

    public static Map<String, GeometryModel> parse(String json) {
        JsonValue root = Json.parse(json);
        if (!root.isObject()) {
            return Collections.emptyMap();
        }
        LinkedHashMap<String, GeometryModel> models = new LinkedHashMap<String, GeometryModel>();
        JsonValue modern = root.get("minecraft:geometry");
        if (modern.isArray()) {
            for (JsonValue element : modern.items()) {
                GeometryModel model = GeometryCodec.modernModel(element);
                if (model == null) continue;
                models.put(model.identifier(), model);
            }
            return Collections.unmodifiableMap(models);
        }
        for (String key : root.keys()) {
            if (!key.startsWith("geometry.") || !root.get(key).isObject()) continue;
            JsonValue body = root.get(key);
            models.put(key, GeometryCodec.model(key, body.get("texturewidth").asInt(64), body.get("textureheight").asInt(64), body.get("bones")));
        }
        return Collections.unmodifiableMap(models);
    }

    public static GeometryModel parseSingle(String json) {
        Map<String, GeometryModel> models = GeometryCodec.parse(json);
        return models.isEmpty() ? null : models.values().iterator().next();
    }

    static GeometryModel modernModel(JsonValue object) {
        JsonValue description = object.get("description");
        if (!description.isObject()) {
            return null;
        }
        return GeometryCodec.model(description.get("identifier").asString("geometry.unknown"), description.get("texture_width").asInt(64), description.get("texture_height").asInt(64), object.get("bones"));
    }

    static GeometryModel model(String identifier, int width, int height, JsonValue boneRoot) {
        ArrayList<GeometryBone> bones = new ArrayList<GeometryBone>();
        int cubeBudget = 1024;
        if (boneRoot.isArray()) {
            for (JsonValue element : boneRoot.items()) {
                if (bones.size() >= 768 || !element.isObject()) continue;
                GeometryBone bone = GeometryCodec.bone(element, cubeBudget);
                cubeBudget -= bone.cubes().size();
                bones.add(bone);
            }
        }
        return new GeometryModel(identifier, width, height, bones);
    }

    static GeometryBone bone(JsonValue object, int cubeBudget) {
        String name = object.get("name").asString("bone");
        String parent = object.get("parent").asString(null);
        boolean mirror = object.get("mirror").asBoolean(false);
        ArrayList<GeometryCube> cubes = new ArrayList<GeometryCube>();
        JsonValue cubeRoot = object.get("cubes");
        if (cubeRoot.isArray()) {
            for (JsonValue element : cubeRoot.items()) {
                GeometryCube cube;
                if (cubes.size() >= cubeBudget || !element.isObject() || (cube = GeometryCodec.cube(element, mirror)).isEmpty()) continue;
                cubes.add(cube);
            }
        }
        return new GeometryBone(name, parent, GeometryCodec.vector(object.get("pivot"), 3), GeometryCodec.turn(object.get("rotation")), mirror, object.get("side").asString(null), cubes);
    }

    static float[] turn(JsonValue value) {
        float[] out = GeometryCodec.vector(value, 3);
        out[0] = -out[0];
        out[2] = -out[2];
        return out;
    }

    static GeometryCube cube(JsonValue object, boolean boneMirror) {
        JsonValue uv = object.get("uv");
        return new GeometryCube(GeometryCodec.vector(object.get("origin"), 3), GeometryCodec.vector(object.get("size"), 3), GeometryCodec.uv(uv), object.get("inflate").asFloat(0.0f), object.has("mirror") ? object.get("mirror").asBoolean(boneMirror) : boneMirror, GeometryCodec.turn(object.get("rotation")), object.has("pivot") ? GeometryCodec.vector(object.get("pivot"), 3) : null, GeometryCodec.faces(uv, GeometryCodec.vector(object.get("origin"), 3), GeometryCodec.vector(object.get("size"), 3)));
    }

    static Map<CubeFace, float[]> faces(JsonValue value, float[] origin, float[] size) {
        if (!value.isObject()) {
            return null;
        }
        EnumMap<CubeFace, float[]> faces = new EnumMap<CubeFace, float[]>(CubeFace.class);
        for (CubeFace face : CubeFace.values()) {
            JsonValue body = value.get(face.fileKey());
            if (!body.isObject()) continue;
            float[] corner = GeometryCodec.vector(body.get("uv"), 2);
            float[] extent = body.has("uv_size") ? GeometryCodec.vector(body.get("uv_size"), 2) : GeometryCodec.defaultUvSize(face, size);
            faces.put(face, new float[]{corner[0], corner[1], corner[0] + extent[0], corner[1] + extent[1]});
        }
        return faces;
    }

    static float[] defaultUvSize(CubeFace face, float[] size) {
        switch (face) {
            case UP: 
            case DOWN: {
                return new float[]{size[0], size[2]};
            }
            case EAST: 
            case WEST: {
                return new float[]{size[2], size[1]};
            }
        }
        return new float[]{size[0], size[1]};
    }

    static float[] uv(JsonValue value) {
        JsonValue north;
        if (value.isObject() && (north = value.get("north")).isObject()) {
            return GeometryCodec.vector(north.get("uv"), 2);
        }
        return GeometryCodec.vector(value, 2);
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
}

