/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_1011
 *  net.minecraft.class_10539
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3300
 *  software.bernie.geckolib.cache.model.BakedGeoModel
 *  software.bernie.geckolib.cache.model.GeoBone
 *  software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone
 *  software.bernie.geckolib.cache.model.cuboid.GeoCube
 */
package net.millida.mod.actions.attachable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HexFormat;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.compat.Geo;
import net.minecraft.class_1011;
import net.minecraft.class_10539;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3300;
import software.bernie.geckolib.cache.model.BakedGeoModel;
import software.bernie.geckolib.cache.model.GeoBone;
import software.bernie.geckolib.cache.model.cuboid.CuboidGeoBone;
import software.bernie.geckolib.cache.model.cuboid.GeoCube;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class TextureMeshes {
    private static final boolean ENABLED = !"false".equalsIgnoreCase(System.getProperty("ans.runtimeTextureMeshes"));
    private static final int MAX_SIZE = 256;
    private static final Map<String, Map<String, GeoCube[]>> CACHE = new HashMap<String, Map<String, GeoCube[]>>();
    private static int seenGeneration = -1;

    private TextureMeshes() {
    }

    static Map<class_2960, Spec> parse(JsonElement json) {
        if (json != null && json.isJsonObject()) {
            LinkedHashMap<class_2960, Spec> out = new LinkedHashMap<class_2960, Spec>();
            for (Map.Entry e : json.getAsJsonObject().entrySet()) {
                JsonObject o;
                class_2960 model = class_2960.method_12829((String)((String)e.getKey()));
                if (model == null || !((JsonElement)e.getValue()).isJsonObject() || !(o = ((JsonElement)e.getValue()).getAsJsonObject()).has("texture") || !o.has("mask") || !o.has("image")) continue;
                LinkedHashMap<String, BoneSpec> bones = new LinkedHashMap<String, BoneSpec>();
                for (Map.Entry b : o.getAsJsonObject("bones").entrySet()) {
                    JsonObject bo = ((JsonElement)b.getValue()).getAsJsonObject();
                    ArrayList<double[][]> meshes = new ArrayList<double[][]>();
                    for (JsonElement m : bo.getAsJsonArray("meshes")) {
                        JsonObject mo = m.getAsJsonObject();
                        meshes.add(new double[][]{TextureMeshes.vec(mo, "position", 0.0), TextureMeshes.vec(mo, "local_pivot", 0.0), TextureMeshes.vec(mo, "rotation", 0.0), TextureMeshes.vec(mo, "scale", 1.0)});
                    }
                    bones.put((String)b.getKey(), new BoneSpec(bo.get("cubes_before").getAsInt(), bo.get("pivot_y").getAsDouble(), bo.has("mirror") ? Boolean.valueOf(bo.get("mirror").getAsBoolean()) : null, bo.has("inflate") ? Double.valueOf(bo.get("inflate").getAsDouble()) : null, List.copyOf(meshes)));
                }
                JsonArray img = o.getAsJsonArray("image");
                out.put(model, new Spec(o.get("texture").getAsString(), o.get("texture_width").getAsInt(), o.get("texture_height").getAsInt(), img.get(0).getAsInt(), img.get(1).getAsInt(), o.get("mask").getAsString(), Map.copyOf(bones)));
            }
            return Map.copyOf(out);
        }
        return Map.of();
    }

    private static double[] vec(JsonObject o, String key, double fallback) {
        double[] v = new double[]{fallback, fallback, fallback};
        if (o.has(key) && o.get(key).isJsonArray()) {
            JsonArray a = o.getAsJsonArray(key);
            for (int i = 0; i < 3 && i < a.size(); ++i) {
                v[i] = a.get(i).getAsDouble();
            }
        }
        return v;
    }

    public static synchronized Map<String, GeoCube[]> overrides(BakedGeoModel model, class_2960 modelId, Spec spec, class_2960 texture) {
        String key;
        Map<String, GeoCube[]> cached;
        if (!ENABLED) {
            return Map.of();
        }
        int generation = AnimationLookup.generation();
        if (generation != seenGeneration) {
            seenGeneration = generation;
            CACHE.clear();
        }
        if ((cached = (Map<String,GeoCube[]>)CACHE.get(key = String.valueOf(modelId) + "|" + String.valueOf(texture))) == null) {
            try {
                cached = TextureMeshes.build(model, modelId, spec, texture);
            }
            catch (Exception var8) {
                ActionsCommon.LOGGER.warn("[ans] texture mesh of {} with {} could not be rebuilt; the converter's cubes are drawn", new Object[]{modelId, texture, var8});
                cached = Map.of();
            }
            CACHE.put(key, cached);
        }
        return cached;
    }

    private static Map<String, GeoCube[]> build(BakedGeoModel model, class_2960 modelId, Spec spec, class_2960 texture) throws Exception {
        Map<String, GeoCube[]> out;
        block12: {
            Map<String, GeoCube[]> var23;
            block13: {
                Map<String, GeoCube[]> out2;
                if (class_310.method_1551().method_1478().method_14486(texture).isEmpty()) {
                    return Map.of();
                }
                try (class_1011 image = class_10539.method_65871((class_3300)class_310.method_1551().method_1478(), (class_2960)texture).comp_3447();){
                    int w = image.method_4307();
                    int h = image.method_4323();
                    boolean[] opaque = new boolean[w * h];
                    byte[] maskBytes = new byte[w * h];
                    for (int v = 0; v < h; ++v) {
                        for (int u = 0; u < w; ++u) {
                            boolean o;
                            opaque[v * w + u] = o = image.method_61940(u, v) >>> 24 != 0;
                            maskBytes[v * w + u] = (byte)(o ? 1 : 0);
                        }
                    }
                    if (w == spec.imageWidth() && h == spec.imageHeight() && HexFormat.of().formatHex(MessageDigest.getInstance("SHA-1").digest(maskBytes)).equals(spec.mask())) {
                        out = Map.of();
                        break block12;
                    }
                    if (w <= 256 && h <= 256) {
                        HashMap<String, GeoCube[]> out3 = new HashMap<String, GeoCube[]>();
                        for (Map.Entry<String, BoneSpec> e : spec.bones().entrySet()) {
                            GeoBone bone = (GeoBone)((Map)model.boneLookup().get()).get(e.getKey());
                            if (!(bone instanceof CuboidGeoBone)) continue;
                            CuboidGeoBone cb = (CuboidGeoBone)bone;
                            GeoCube[] mesh = TextureMeshes.extrude(modelId, spec, e.getValue(), opaque, w, h);
                            GeoCube[] kept = Arrays.copyOf(cb.cubes, Math.min(e.getValue().cubesBefore(), cb.cubes.length));
                            GeoCube[] all = Arrays.copyOf(kept, kept.length + mesh.length);
                            System.arraycopy(mesh, 0, all, kept.length, mesh.length);
                            out3.put(e.getKey(), all);
                        }
                        ActionsCommon.LOGGER.info("[ans] texture mesh {} re-extruded from {} ({}x{}, {} bones)", new Object[]{modelId, texture, w, h, out3.size()});
                        var23 = Map.copyOf(out3);
                        break block13;
                    }
                    ActionsCommon.LOGGER.warn("[ans] texture mesh texture {} is {}x{} (max {}): the converter's cubes are drawn", new Object[]{texture, w, h, 256});
                    out2 = Map.of();
                }
                return out2;
            }
            return var23;
        }
        return out;
    }

    private static GeoCube[] extrude(class_2960 modelId, Spec spec, BoneSpec bone, boolean[] opaque, int w, int h) {
        GeoCube[] geoCubeArray;
        GeoBone geoBone;
        int tw = spec.textureWidth();
        int th = spec.textureHeight();
        double ku = (double)tw / (double)w;
        double kv = (double)th / (double)h;
        JsonArray cubes = new JsonArray();
        for (double[][] mesh : bone.meshes()) {
            double[] p = mesh[0];
            double[] lp = mesh[1];
            double[] rot = mesh[2];
            double[] sc = mesh[3];
            double[] pos = new double[]{p[0], 2.0 * bone.pivotY() - p[1], p[2]};
            for (int v = 0; v < h; ++v) {
                for (int u = 0; u < w; ++u) {
                    if (!opaque[v * w + u]) continue;
                    JsonObject uv = new JsonObject();
                    TextureMeshes.addFace(uv, "up", (double)u * (double)tw / (double)w, (double)v * (double)th / (double)h, (double)tw / (double)w, (double)th / (double)h);
                    TextureMeshes.addFace(uv, "down", (double)u * (double)tw / (double)w, (double)v * (double)th / (double)h, (double)tw / (double)w, (double)th / (double)h);
                    String[] names = new String[]{"east", "west", "north", "south"};
                    int[][] d = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
                    for (int i = 0; i < 4; ++i) {
                        int uu = u + d[i][0];
                        int vv = v + d[i][1];
                        if (uu >= 0 && uu < w && vv >= 0 && vv < h && opaque[vv * w + uu]) continue;
                        TextureMeshes.addFace(uv, names[i], (double)u * (double)tw / (double)w, (double)v * (double)th / (double)h, (double)tw / (double)w, (double)th / (double)h);
                    }
                    JsonObject cube = new JsonObject();
                    cube.add("origin", (JsonElement)TextureMeshes.arr(pos[0] + ((double)u * ku - lp[0]) * sc[0], pos[1] + (lp[1] - 1.0) * sc[1], pos[2] + ((double)v * kv - lp[2]) * sc[2]));
                    cube.add("size", (JsonElement)TextureMeshes.arr(ku * sc[0], sc[1], kv * sc[2]));
                    cube.add("pivot", (JsonElement)TextureMeshes.arr(pos[0], pos[1], pos[2]));
                    cube.add("rotation", (JsonElement)TextureMeshes.arr(rot[0], rot[1], rot[2]));
                    cube.add("uv", (JsonElement)uv);
                    cubes.add((JsonElement)cube);
                }
            }
        }
        JsonObject b = new JsonObject();
        b.addProperty("name", "mesh");
        if (bone.mirror() != null) {
            b.addProperty("mirror", bone.mirror());
        }
        if (bone.inflate() != null) {
            b.addProperty("inflate", (Number)bone.inflate());
        }
        b.add("cubes", (JsonElement)cubes);
        JsonArray bones = new JsonArray();
        bones.add((JsonElement)b);
        JsonObject desc = new JsonObject();
        desc.addProperty("identifier", "geometry.ans.runtime_texture_mesh");
        desc.addProperty("texture_width", (Number)tw);
        desc.addProperty("texture_height", (Number)th);
        JsonObject def = new JsonObject();
        def.add("description", (JsonElement)desc);
        def.add("bones", (JsonElement)bones);
        JsonArray defs = new JsonArray();
        defs.add((JsonElement)def);
        JsonObject geo = new JsonObject();
        geo.addProperty("format_version", "1.12.0");
        geo.add("minecraft:geometry", (JsonElement)defs);
        BakedGeoModel baked = Geo.bake(geo, modelId);
        if (baked.topLevelBones().length > 0 && (geoBone = baked.topLevelBones()[0]) instanceof CuboidGeoBone) {
            CuboidGeoBone cb = (CuboidGeoBone)geoBone;
            geoCubeArray = cb.cubes;
        } else {
            geoCubeArray = new GeoCube[]{};
        }
        return geoCubeArray;
    }

    private static void addFace(JsonObject uv, String face, double u, double v, double su, double sv) {
        JsonObject f = new JsonObject();
        f.add("uv", (JsonElement)TextureMeshes.arr(u, v));
        f.add("uv_size", (JsonElement)TextureMeshes.arr(su, sv));
        uv.add(face, (JsonElement)f);
    }

    private static JsonArray arr(double ... values) {
        JsonArray a = new JsonArray();
        for (double d : values) {
            a.add((Number)d);
        }
        return a;
    }

    record BoneSpec(int cubesBefore, double pivotY, Boolean mirror, Double inflate, List<double[][]> meshes) {
    }

    public record Spec(String textureKey, int textureWidth, int textureHeight, int imageWidth, int imageHeight, String mask, Map<String, BoneSpec> bones) {
    }
}

