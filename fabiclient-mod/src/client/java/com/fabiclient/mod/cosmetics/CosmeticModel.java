package com.fabiclient.mod.cosmetics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Modelo de cosmético unificado: parsea tanto geometrías Bedrock (.json) como modelos
 * Blockbench (.bbmodel) y los dibuja anclados al jugador.
 *
 * <p>La conversión de coordenadas replica la de Millida: el espacio del modelo vanilla
 * tiene el origen en el cuello, Y positiva hacia abajo y 1 píxel = 1/16 de bloque.</p>
 */
public final class CosmeticModel {
    public static final int MAX_BONES = 768;
    public static final int MAX_CUBES = 1024;
    public static final float PIXEL = 0.0625f;
    private static final float BODY_HEIGHT = 24.0f;

    public final int texWidth;
    public final int texHeight;
    /** Atlas vertical/horizontal de frames de la textura (1 cuando la textura es de un solo frame). */
    public int atlasCols = 1;
    public int atlasRows = 1;
    public final List<Bone> bones;
    public final Map<String, Clip> clips;
    public final String embeddedTexture;
    public final boolean hasAnchors;

    /** Proveedor de matrices (3x4, en píxeles) de las partes del jugador. */
    public interface PartProvider {
        float[] matrix(CosmeticAnchor anchor);
    }

    public static final class Quad {
        public final float[] data; // 4 vértices * (x, y, z, u, v)
        public final float nx;
        public final float ny;
        public final float nz;

        Quad(float[] data, float nx, float ny, float nz) {
            this.data = data;
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
        }
    }

    public static final class Bone {
        public final String name;
        public final int parent;
        public final float offsetX;
        public final float offsetY;
        public final float offsetZ;
        public final float rotationX;
        public final float rotationY;
        public final float rotationZ;
        public final float absoluteX;
        public final float absoluteY;
        public final float absoluteZ;
        public final CosmeticAnchor anchor;
        public final List<Quad> quads;

        Bone(String name, int parent, float offsetX, float offsetY, float offsetZ,
             float rotationX, float rotationY, float rotationZ,
             float absoluteX, float absoluteY, float absoluteZ,
             CosmeticAnchor anchor, List<Quad> quads) {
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
            this.quads = quads;
        }
    }

    public static final class Channel {
        final TreeMap<Float, float[]> keys;
        final float[] def;

        Channel(TreeMap<Float, float[]> keys, float[] def) {
            this.keys = keys;
            this.def = def;
        }

        static Channel constant(float[] def) {
            return new Channel(new TreeMap<>(), def);
        }

        static Channel of(TreeMap<Float, float[]> keys, float[] def) {
            return keys.isEmpty() ? constant(def) : new Channel(keys, def);
        }

        boolean isEmpty() {
            return keys.isEmpty();
        }

        float[] sample(float time) {
            if (keys.isEmpty()) return def;
            Map.Entry<Float, float[]> lo = keys.floorEntry(time);
            Map.Entry<Float, float[]> hi = keys.ceilingEntry(time);
            if (lo == null) return hi.getValue().clone();
            if (hi == null) return lo.getValue().clone();
            if (hi.getKey().equals(lo.getKey())) return lo.getValue().clone();
            float span = hi.getKey() - lo.getKey();
            float k = span <= 1e-6f ? 0f : (time - lo.getKey()) / span;
            float[] a = lo.getValue();
            float[] b = hi.getValue();
            return new float[] {
                a[0] + (b[0] - a[0]) * k,
                a[1] + (b[1] - a[1]) * k,
                a[2] + (b[2] - a[2]) * k
            };
        }
    }

    public static final class BoneAnim {
        public final Channel rotation;
        public final Channel position;
        public final Channel scale;

        BoneAnim(Channel rotation, Channel position, Channel scale) {
            this.rotation = rotation;
            this.position = position;
            this.scale = scale;
        }
    }

    public static final class Clip {
        public final String name;
        public final boolean loop;
        public final float length;
        public final Map<String, BoneAnim> bones;
        private final Map<String, BoneAnim> lowerBones = new HashMap<>();

        Clip(String name, boolean loop, float length, Map<String, BoneAnim> bones) {
            this.name = name;
            this.loop = loop;
            this.length = length;
            this.bones = bones;
            for (Map.Entry<String, BoneAnim> e : bones.entrySet()) {
                lowerBones.putIfAbsent(e.getKey().toLowerCase(Locale.ROOT), e.getValue());
            }
        }
    }

    private CosmeticModel(int texWidth, int texHeight, List<Bone> bones,
                          Map<String, Clip> clips, String embeddedTexture) {
        this.texWidth = texWidth <= 0 ? 64 : texWidth;
        this.texHeight = texHeight <= 0 ? 64 : texHeight;
        this.bones = bones;
        this.clips = clips;
        this.embeddedTexture = embeddedTexture == null || embeddedTexture.isBlank() ? null : embeddedTexture;
        boolean anchored = false;
        for (Bone bone : bones) {
            if (bone.anchor != null && bone.anchor != CosmeticAnchor.ROOT) {
                anchored = true;
                break;
            }
        }
        this.hasAnchors = anchored;
    }

    // ---------------------------------------------------------------------
    // Parseo
    // ---------------------------------------------------------------------

    public static CosmeticModel parse(String json) {
        if (json == null || json.isBlank()) return null;
        try {
            JsonElement el = JsonParser.parseString(json);
            if (!el.isJsonObject()) return null;
            JsonObject root = el.getAsJsonObject();
            if (looksLikeBbmodel(root)) return parseBbmodel(root);
            return parseGeometry(root);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static boolean looksLikeBbmodel(JsonObject root) {
        return root.has("elements") && root.get("elements").isJsonArray()
            && root.has("outliner") && root.get("outliner").isJsonArray();
    }

    // ---- Geometría Bedrock (.json) --------------------------------------

    private static CosmeticModel parseGeometry(JsonObject root) {
        JsonObject container = root;
        JsonElement geoEl = root.get("geometry");
        if (geoEl != null && geoEl.isJsonObject()) container = geoEl.getAsJsonObject();

        int width = 64;
        int height = 64;
        List<RawBone> rawBones = new ArrayList<>();
        String embedded = null;

        JsonElement modern = container.get("minecraft:geometry");
        if (modern != null && modern.isJsonArray()) {
            JsonObject first = null;
            for (JsonElement e : modern.getAsJsonArray()) {
                if (e.isJsonObject()) {
                    first = e.getAsJsonObject();
                    break;
                }
            }
            if (first != null) {
                JsonObject desc = obj(first, "description");
                if (desc != null) {
                    width = intOf(desc, "texture_width", 64);
                    height = intOf(desc, "texture_height", 64);
                }
                parseGeoBones(first.get("bones"), rawBones);
            }
        } else {
            for (Map.Entry<String, JsonElement> e : container.entrySet()) {
                if (e.getKey().startsWith("geometry.") && e.getValue().isJsonObject()) {
                    JsonObject body = e.getValue().getAsJsonObject();
                    width = intOf(body, "texturewidth", 64);
                    height = intOf(body, "textureheight", 64);
                    parseGeoBones(body.get("bones"), rawBones);
                    break;
                }
            }
            if (rawBones.isEmpty() && container.has("bones")) {
                parseGeoBones(container.get("bones"), rawBones);
            }
        }
        if (rawBones.isEmpty()) return null;

        JsonElement animsEl = root.get("animations");
        if (animsEl == null && container != root) animsEl = container.get("animations");
        Map<String, Clip> clips = parseGeoAnimations(animsEl);

        return build(width, height, rawBones, clips, embedded);
    }

    private static void parseGeoBones(JsonElement bonesEl, List<RawBone> out) {
        if (bonesEl == null || !bonesEl.isJsonArray()) return;
        int cubesBudget = MAX_CUBES;
        for (JsonElement be : bonesEl.getAsJsonArray()) {
            if (out.size() >= MAX_BONES) break;
            if (!be.isJsonObject()) continue;
            JsonObject bo = be.getAsJsonObject();
            String name = str(bo, "name", "bone");
            String parent = bo.has("parent") && bo.get("parent").isJsonPrimitive() ? str(bo, "parent", null) : null;
            boolean mirror = boolOf(bo, "mirror", false);
            float[] pivot = vector(bo.get("pivot"), 3);
            float[] rotation = turn(vector(bo.get("rotation"), 3));
            String side = str(bo, "side", null);
            List<RawCube> cubes = new ArrayList<>();
            JsonElement cubesEl = bo.get("cubes");
            if (cubesEl != null && cubesEl.isJsonArray()) {
                for (JsonElement ce : cubesEl.getAsJsonArray()) {
                    if (cubes.size() >= cubesBudget || !ce.isJsonObject()) continue;
                    RawCube cube = parseGeoCube(ce.getAsJsonObject(), mirror);
                    if (cube != null && !cube.isEmpty()) {
                        cubes.add(cube);
                        cubesBudget--;
                    }
                }
            }
            out.add(new RawBone(name, parent, pivot, rotation, side, cubes));
        }
    }

    private static RawCube parseGeoCube(JsonObject co, boolean boneMirror) {
        float[] origin = vector(co.get("origin"), 3);
        float[] size = vector(co.get("size"), 3);
        JsonElement uv = co.get("uv");
        float[] boxUv = geoUv(uv);
        float inflate = flt(co, "inflate", 0f);
        boolean mirror = co.has("mirror") ? boolOf(co, "mirror", boneMirror) : boneMirror;
        float[] rotation = turn(vector(co.get("rotation"), 3));
        float[] pivot = co.has("pivot") ? vector(co.get("pivot"), 3) : null;
        Map<Face, float[]> faces = geoFaces(uv, size);
        return new RawCube(origin, size, boxUv, inflate, mirror, rotation, pivot, faces);
    }

    private static float[] geoUv(JsonElement uv) {
        if (uv != null && uv.isJsonObject()) {
            JsonObject o = uv.getAsJsonObject();
            JsonElement north = o.get("north");
            if (north != null && north.isJsonObject()) {
                return vector(north.getAsJsonObject().get("uv"), 2);
            }
        }
        return vector(uv, 2);
    }

    private static Map<Face, float[]> geoFaces(JsonElement uv, float[] size) {
        if (uv == null || !uv.isJsonObject()) return null;
        JsonObject o = uv.getAsJsonObject();
        EnumMap<Face, float[]> faces = new EnumMap<>(Face.class);
        for (Face face : Face.values()) {
            JsonElement bodyEl = o.get(face.fileKey());
            if (bodyEl == null || !bodyEl.isJsonObject()) continue;
            JsonObject body = bodyEl.getAsJsonObject();
            float[] corner = vector(body.get("uv"), 2);
            float[] extent = body.has("uv_size")
                ? vector(body.get("uv_size"), 2)
                : defaultUvSize(face, size);
            faces.put(face, new float[] { corner[0], corner[1], corner[0] + extent[0], corner[1] + extent[1] });
        }
        return faces.isEmpty() ? null : faces;
    }

    private static float[] defaultUvSize(Face face, float[] size) {
        return switch (face) {
            case UP, DOWN -> new float[] { size[0], size[2] };
            case EAST, WEST -> new float[] { size[2], size[1] };
            default -> new float[] { size[0], size[1] };
        };
    }

    // ---- Blockbench (.bbmodel) ------------------------------------------

    private static CosmeticModel parseBbmodel(JsonObject root) {
        JsonObject res = obj(root, "resolution");
        int width = res == null ? 64 : intOf(res, "width", 64);
        int height = res == null ? 64 : intOf(res, "height", 64);

        Map<String, JsonObject> elements = new HashMap<>();
        JsonElement elementsEl = root.get("elements");
        if (elementsEl != null && elementsEl.isJsonArray()) {
            for (JsonElement e : elementsEl.getAsJsonArray()) {
                if (!e.isJsonObject()) continue;
                JsonObject element = e.getAsJsonObject();
                elements.put(str(element, "uuid", ""), element);
            }
        }

        BbBuilder builder = new BbBuilder(elements);
        builder.walk(root.get("outliner"), null);
        if (builder.bones.isEmpty()) return null;

        Map<String, Clip> clips = parseBbAnimations(root.get("animations"), builder.boneNameByUuid);
        String embedded = null;
        JsonElement texturesEl = root.get("textures");
        if (texturesEl != null && texturesEl.isJsonArray()) {
            for (JsonElement t : texturesEl.getAsJsonArray()) {
                if (!t.isJsonObject()) continue;
                String source = str(t.getAsJsonObject(), "source", null);
                if (source != null && source.startsWith("data:image/png;base64,")) {
                    embedded = source;
                    break;
                }
            }
        }
        return build(width, height, builder.bones, clips, embedded);
    }

    private static RawCube bbCube(JsonObject element) {
        float[] from = vectorLoose(element.get("from"), 3);
        float[] to = vectorLoose(element.get("to"), 3);
        float[] size = new float[] { to[0] - from[0], to[1] - from[1], to[2] - from[2] };
        float[] pivot = vectorLoose(element.get("origin"), 3);
        float[] rotation = vectorLoose(element.get("rotation"), 3);
        float inflate = flt(element, "inflate", 0f);
        boolean boxUv = boolOf(element, "box_uv", false);
        float[] uv = boxUv ? vectorLoose(element.get("uv_offset"), 2) : new float[] { 0f, 0f };
        Map<Face, float[]> faces = boxUv ? null : bbFaces(element.get("faces"));
        return new RawCube(from, size, uv, inflate, false, rotation, pivot, faces);
    }

    private static Map<Face, float[]> bbFaces(JsonElement facesEl) {
        if (facesEl == null || !facesEl.isJsonObject()) return null;
        JsonObject o = facesEl.getAsJsonObject();
        EnumMap<Face, float[]> faces = new EnumMap<>(Face.class);
        for (String key : o.keySet()) {
            Face face = Face.byKey(key);
            if (face == null) continue;
            JsonElement bodyEl = o.get(key);
            if (bodyEl == null || !bodyEl.isJsonObject()) continue;
            JsonObject body = bodyEl.getAsJsonObject();
            if (!body.has("texture") || body.get("texture").isJsonNull()) continue;
            float[] rect = vector(body.get("uv"), 4);
            float rotation = flt(body, "rotation", 0f);
            faces.put(face, new float[] { rect[2], rect[1], rect[0], rect[3], rotation });
        }
        return faces.isEmpty() ? null : faces;
    }

    private static final class BbBuilder {
        private final Map<String, JsonObject> elements;
        private final List<RawBone> bones = new ArrayList<>();
        private final Map<String, String> boneNameByUuid = new LinkedHashMap<>();
        private final Set<String> taken = new HashSet<>();
        private int cubeBudget = MAX_CUBES;

        BbBuilder(Map<String, JsonObject> elements) {
            this.elements = elements;
        }

        void walk(JsonElement nodes, String parentName) {
            if (nodes == null || !nodes.isJsonArray()) return;
            for (JsonElement node : nodes.getAsJsonArray()) {
                if (node.isJsonObject()) group(node.getAsJsonObject(), parentName);
            }
        }

        private void group(JsonObject node, String parentName) {
            if (bones.size() >= MAX_BONES) return;
            String name = unique(str(node, "name", "bone"));
            String uuid = str(node, "uuid", "");
            if (!uuid.isEmpty()) boneNameByUuid.put(uuid, name);
            float[] pivot = vectorLoose(node.get("origin"), 3);
            float[] rotation = vectorLoose(node.get("rotation"), 3);

            List<RawCube> cubes = new ArrayList<>();
            List<JsonObject> groups = new ArrayList<>();
            JsonElement children = node.get("children");
            if (children != null && children.isJsonArray()) {
                for (JsonElement child : children.getAsJsonArray()) {
                    if (child.isJsonPrimitive() && child.getAsJsonPrimitive().isString()) {
                        JsonObject element = elements.get(child.getAsString());
                        if (element == null || cubes.size() >= cubeBudget) continue;
                        RawCube cube = bbCube(element);
                        if (cube == null || cube.isEmpty()) continue;
                        cubes.add(cube);
                    } else if (child.isJsonObject()) {
                        groups.add(child.getAsJsonObject());
                    }
                }
            }
            cubeBudget -= cubes.size();
            bones.add(new RawBone(name, parentName, pivot, rotation, null, cubes));
            for (JsonObject child : groups) group(child, name);
        }

        private String unique(String name) {
            String candidate = name;
            int suffix = 2;
            while (!taken.add(candidate)) {
                candidate = name + "_" + suffix;
                suffix++;
            }
            return candidate;
        }
    }

    // ---- Animaciones -----------------------------------------------------

    private static Map<String, Clip> parseGeoAnimations(JsonElement animsEl) {
        Map<String, Clip> clips = new LinkedHashMap<>();
        if (animsEl == null || !animsEl.isJsonObject()) return clips;
        for (Map.Entry<String, JsonElement> entry : animsEl.getAsJsonObject().entrySet()) {
            if (!entry.getValue().isJsonObject()) continue;
            JsonObject ao = entry.getValue().getAsJsonObject();
            boolean loop = parseLoop(ao.get("loop"));
            float length = flt(ao, "animation_length", -1f);
            Map<String, BoneAnim> bones = new LinkedHashMap<>();
            JsonObject bonesObj = obj(ao, "bones");
            if (bonesObj != null) {
                for (Map.Entry<String, JsonElement> be : bonesObj.entrySet()) {
                    if (!be.getValue().isJsonObject()) continue;
                    JsonObject bo = be.getValue().getAsJsonObject();
                    Channel rot = parseGeoChannel(bo.get("rotation"), new float[] { 0f, 0f, 0f });
                    Channel pos = parseGeoChannel(bo.get("position"), new float[] { 0f, 0f, 0f });
                    Channel scl = parseGeoChannel(bo.get("scale"), new float[] { 1f, 1f, 1f });
                    if (rot == null && pos == null && scl == null) continue;
                    bones.put(be.getKey(), new BoneAnim(
                        rot != null ? rot : Channel.constant(new float[] { 0f, 0f, 0f }),
                        pos != null ? pos : Channel.constant(new float[] { 0f, 0f, 0f }),
                        scl != null ? scl : Channel.constant(new float[] { 1f, 1f, 1f })));
                }
            }
            if (length <= 0f) length = maxKeyTime(bones);
            if (length <= 0f) length = 1.0f;
            if (!bones.isEmpty()) clips.put(entry.getKey(), new Clip(entry.getKey(), loop, length, bones));
        }
        return clips;
    }

    private static float maxKeyTime(Map<String, BoneAnim> bones) {
        float max = 0f;
        for (BoneAnim anim : bones.values()) {
            max = Math.max(max, lastKey(anim.rotation));
            max = Math.max(max, lastKey(anim.position));
            max = Math.max(max, lastKey(anim.scale));
        }
        return max;
    }

    private static float lastKey(Channel ch) {
        return ch.keys.isEmpty() ? 0f : ch.keys.lastKey();
    }

    private static boolean parseLoop(JsonElement loopEl) {
        if (loopEl == null || loopEl.isJsonNull()) return false;
        if (loopEl.isJsonPrimitive()) {
            var prim = loopEl.getAsJsonPrimitive();
            if (prim.isBoolean()) return prim.getAsBoolean();
            if (prim.isString()) {
                String s = prim.getAsString().trim().toLowerCase(Locale.ROOT);
                return !s.isEmpty() && !"false".equals(s) && !"hold_on_last_frame".equals(s) && !"once".equals(s);
            }
            if (prim.isNumber()) return prim.getAsInt() != 0;
        }
        return false;
    }

    private static Channel parseGeoChannel(JsonElement el, float[] def) {
        if (el == null || el.isJsonNull()) return null;
        TreeMap<Float, float[]> keys = new TreeMap<>();
        if (el.isJsonArray()) {
            float[] v = geoValue(el, def);
            if (v == null) return null;
            keys.put(0f, v);
            return new Channel(keys, def);
        }
        if (el.isJsonPrimitive()) {
            Float v = numOrNull(el);
            if (v == null) return null;
            keys.put(0f, new float[] { v, v, v });
            return new Channel(keys, def);
        }
        if (el.isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : el.getAsJsonObject().entrySet()) {
                Float time = parseFloatOrNull(e.getKey());
                if (time == null) continue;
                float[] v = geoValue(e.getValue(), def);
                if (v == null) continue;
                keys.put(time, v);
            }
            return keys.isEmpty() ? null : new Channel(keys, def);
        }
        return null;
    }

    private static float[] geoValue(JsonElement el, float[] def) {
        if (el == null || el.isJsonNull()) return null;
        if (el.isJsonPrimitive()) {
            Float v = numOrNull(el);
            return v == null ? null : new float[] { v, v, v };
        }
        if (el.isJsonArray()) {
            JsonArray arr = el.getAsJsonArray();
            if (arr.isEmpty()) return null;
            float a = numOr(arr.get(0), def[0]);
            if (arr.size() == 1) return new float[] { a, a, a };
            float b = numOr(arr.get(1), def[1]);
            if (arr.size() == 2) return new float[] { a, b, def[2] };
            float c = numOr(arr.get(2), def[2]);
            return new float[] { a, b, c };
        }
        if (el.isJsonObject()) {
            JsonObject o = el.getAsJsonObject();
            JsonElement post = o.get("post");
            if (post != null && !post.isJsonNull()) {
                float[] v = geoValue(post, def);
                if (v != null) return v;
            }
            JsonElement pre = o.get("pre");
            if (pre != null && !pre.isJsonNull()) return geoValue(pre, def);
        }
        return null;
    }

    private static Map<String, Clip> parseBbAnimations(JsonElement animsEl, Map<String, String> boneNameByUuid) {
        Map<String, Clip> clips = new LinkedHashMap<>();
        if (animsEl == null || !animsEl.isJsonArray()) return clips;
        for (JsonElement animEl : animsEl.getAsJsonArray()) {
            if (!animEl.isJsonObject()) continue;
            JsonObject animation = animEl.getAsJsonObject();
            String name = str(animation, "name", "animation");
            String loopStr = str(animation, "loop", "once");
            boolean loop = "loop".equalsIgnoreCase(loopStr) || boolOf(animation, "loop", false);
            float length = flt(animation, "length", 0f);
            Map<String, BoneAnim> bones = new LinkedHashMap<>();
            JsonObject animators = obj(animation, "animators");
            if (animators != null) {
                for (String uuid : animators.keySet()) {
                    JsonElement animatorEl = animators.get(uuid);
                    if (animatorEl == null || !animatorEl.isJsonObject()) continue;
                    JsonObject animator = animatorEl.getAsJsonObject();
                    String bone = boneNameByUuid.get(uuid);
                    if (bone == null) bone = str(animator, "name", null);
                    if (bone == null) continue;
                    TreeMap<Float, float[]> rotation = new TreeMap<>();
                    TreeMap<Float, float[]> position = new TreeMap<>();
                    TreeMap<Float, float[]> scale = new TreeMap<>();
                    JsonElement kfEl = animator.get("keyframes");
                    if (kfEl != null && kfEl.isJsonArray()) {
                        for (JsonElement frameEl : kfEl.getAsJsonArray()) {
                            if (!frameEl.isJsonObject()) continue;
                            JsonObject frame = frameEl.getAsJsonObject();
                            String channel = str(frame, "channel", "");
                            JsonElement points = frame.get("data_points");
                            JsonElement point = points != null && points.isJsonArray() && !points.getAsJsonArray().isEmpty()
                                ? points.getAsJsonArray().get(0)
                                : null;
                            if (point == null || !point.isJsonObject()) continue;
                            JsonObject po = point.getAsJsonObject();
                            float time = flt(frame, "time", 0f);
                            float[] value = new float[] {
                                numOr(po.get("x"), 0f),
                                numOr(po.get("y"), 0f),
                                numOr(po.get("z"), 0f)
                            };
                            if ("rotation".equals(channel)) rotation.put(time, value);
                            else if ("position".equals(channel)) position.put(time, value);
                            else if ("scale".equals(channel)) scale.put(time, value);
                        }
                    }
                    bones.put(bone, new BoneAnim(
                        Channel.of(rotation, new float[] { 0f, 0f, 0f }),
                        Channel.of(position, new float[] { 0f, 0f, 0f }),
                        Channel.of(scale, new float[] { 1f, 1f, 1f })));
                }
            }
            if (bones.isEmpty()) continue;
            if (length <= 0f) length = maxKeyTime(bones);
            if (length <= 0f) length = 1.0f;
            clips.put(name, new Clip(name, loop, length, bones));
        }
        return clips;
    }

    // ---- Construcción del modelo (malla + huesos) -----------------------

    private static final class RawBone {
        final String name;
        final String parent;
        final float[] pivot;
        final float[] rotation;
        final String side;
        final List<RawCube> cubes;

        RawBone(String name, String parent, float[] pivot, float[] rotation, String side, List<RawCube> cubes) {
            this.name = name;
            this.parent = parent;
            this.pivot = pivot;
            this.rotation = rotation;
            this.side = side;
            this.cubes = cubes;
        }
    }

    private static final class RawCube {
        final float[] origin;
        final float[] size;
        final float[] uv;
        final float inflate;
        final boolean mirror;
        final float[] rotation;
        final float[] pivot;
        final Map<Face, float[]> faces;

        RawCube(float[] origin, float[] size, float[] uv, float inflate, boolean mirror,
                float[] rotation, float[] pivot, Map<Face, float[]> faces) {
            this.origin = origin;
            this.size = size;
            this.uv = uv;
            this.inflate = inflate;
            this.mirror = mirror;
            this.rotation = rotation;
            this.pivot = pivot;
            this.faces = faces;
        }

        boolean isEmpty() {
            return size[0] <= 0f && size[1] <= 0f && size[2] <= 0f;
        }

        boolean rotated() {
            return rotation[0] != 0f || rotation[1] != 0f || rotation[2] != 0f;
        }

        float pivotX() { return pivot == null ? origin[0] + size[0] / 2f : pivot[0]; }
        float pivotY() { return pivot == null ? origin[1] + size[1] / 2f : pivot[1]; }
        float pivotZ() { return pivot == null ? origin[2] + size[2] / 2f : pivot[2]; }
    }

    private static CosmeticModel build(int width, int height, List<RawBone> rawBones,
                                       Map<String, Clip> clips, String embedded) {
        Map<String, RawBone> byName = new HashMap<>();
        for (RawBone bone : rawBones) byName.put(bone.name, bone);

        List<RawBone> ordered = order(rawBones, byName);
        List<Bone> bones = new ArrayList<>();
        Map<String, Integer> indexByName = new HashMap<>();
        Map<String, float[]> pivotByName = new HashMap<>();
        float tw = width <= 0 ? 64f : width;
        float th = height <= 0 ? 64f : height;

        for (RawBone rb : ordered) {
            Integer parentIndex = rb.parent == null ? null : indexByName.get(rb.parent);
            float[] pivot = new float[] { rb.pivot[0], flipY(rb.pivot[1]), rb.pivot[2] };
            float[] parentPivot;
            if (parentIndex == null) {
                parentPivot = new float[] { 0f, 0f, 0f };
            } else {
                float[] pp = pivotByName.get(rb.parent);
                parentPivot = pp != null ? pp : new float[] { 0f, 0f, 0f };
            }
            List<Quad> quads = new ArrayList<>();
            if (!boundingBox(rb.name)) {
                for (RawCube cube : rb.cubes) {
                    addCube(quads, cube, pivot, tw, th);
                }
            }
            CosmeticAnchor anchor = anchorOf(rb, byName);
            Bone bone = new Bone(
                rb.name,
                parentIndex == null ? -1 : parentIndex,
                pivot[0] - parentPivot[0],
                pivot[1] - parentPivot[1],
                pivot[2] - parentPivot[2],
                (float) Math.toRadians(-rb.rotation[0]),
                (float) Math.toRadians(rb.rotation[1]),
                (float) Math.toRadians(-rb.rotation[2]),
                pivot[0], pivot[1], pivot[2],
                anchor, quads);
            indexByName.put(rb.name, bones.size());
            pivotByName.put(rb.name, pivot);
            bones.add(bone);
        }
        return new CosmeticModel(width, height, bones, clips, embedded);
    }

    private static List<RawBone> order(List<RawBone> raw, Map<String, RawBone> byName) {
        List<RawBone> pending = new ArrayList<>(raw);
        List<RawBone> out = new ArrayList<>(pending.size());
        Map<String, Boolean> placed = new HashMap<>();
        boolean progress = true;
        while (!pending.isEmpty() && progress) {
            progress = false;
            for (int i = 0; i < pending.size(); i++) {
                RawBone bone = pending.get(i);
                String parent = bone.parent;
                if (parent != null && !placed.containsKey(parent) && byName.containsKey(parent)) continue;
                out.add(bone);
                placed.put(bone.name, Boolean.TRUE);
                pending.remove(i);
                progress = true;
                i--;
            }
        }
        out.addAll(pending);
        return out;
    }

    private static CosmeticAnchor anchorOf(RawBone bone, Map<String, RawBone> byName) {
        String parent = bone.parent;
        if (parent != null && !parent.equalsIgnoreCase("root")) {
            if (CosmeticAnchor.of(bone.name) == CosmeticAnchor.CAPE && throughEmptyGroups(bone, byName)) {
                return CosmeticAnchor.CAPE;
            }
            return null;
        }
        if (parent == null && CosmeticAnchor.of(bone.name) != CosmeticAnchor.ROOT) {
            return byName.containsKey("root") ? null : CosmeticAnchor.of(bone.name);
        }
        return CosmeticAnchor.of(bone.name);
    }

    private static boolean throughEmptyGroups(RawBone bone, Map<String, RawBone> byName) {
        String name = bone.parent;
        for (int depth = 0; depth < 16 && name != null && !name.equalsIgnoreCase("root"); depth++) {
            RawBone parent = byName.get(name);
            if (parent == null || !parent.cubes.isEmpty()) return false;
            name = parent.parent;
        }
        return true;
    }

    private static boolean boundingBox(String name) {
        return name != null && name.startsWith("bbox_");
    }

    private static float flipY(float value) {
        return BODY_HEIGHT - value;
    }

    private static void addCube(List<Quad> quads, RawCube cube, float[] bonePivot, float tw, float th) {
        float inflate = cube.inflate;
        for (float layer : new float[] { 0.25f, 0.5f }) {
            if (Math.abs(inflate - layer) < 0.005f) {
                inflate += 0.01f;
                break;
            }
        }
        float x0 = cube.origin[0] - inflate;
        float y0 = cube.origin[1] - inflate;
        float z0 = cube.origin[2] - inflate;
        float x1 = cube.origin[0] + cube.size[0] + inflate;
        float y1 = cube.origin[1] + cube.size[1] + inflate;
        float z1 = cube.origin[2] + cube.size[2] + inflate;
        boolean mirror = cube.mirror && (cube.faces == null || cube.faces.isEmpty());
        if (mirror) {
            float swap = x0;
            x0 = x1;
            x1 = swap;
        }
        float[][] corners = new float[8][];
        int index = 0;
        for (int xi = 0; xi < 2; xi++) {
            for (int yi = 0; yi < 2; yi++) {
                for (int zi = 0; zi < 2; zi++) {
                    corners[index++] = new float[] { xi == 0 ? x0 : x1, yi == 0 ? y0 : y1, zi == 0 ? z0 : z1 };
                }
            }
        }
        if (cube.rotated()) {
            float[] pivot = new float[] { cube.pivotX(), cube.pivotY(), cube.pivotZ() };
            for (float[] corner : corners) {
                rotate(corner, pivot, cube.rotation[0], cube.rotation[1], cube.rotation[2]);
            }
        }
        for (float[] corner : corners) {
            corner[0] -= bonePivot[0];
            corner[1] = flipY(corner[1]) - bonePivot[1];
            corner[2] -= bonePivot[2];
        }
        for (Face face : Face.values()) {
            float[] uv = faceUv(cube, face, tw, th);
            if (uv == null) continue;
            quads.add(quad(corners, face, uv, mirror));
        }
    }

    private static float[] faceUv(RawCube cube, Face face, float tw, float th) {
        float[] rect = cube.faces == null ? null : cube.faces.get(face);
        float rotation = 0f;
        if (rect == null) {
            if (cube.faces != null && !cube.faces.isEmpty()) return null;
            rect = boxUv(cube, face);
        } else if (rect.length > 4) {
            rotation = rect[4];
        }
        if (outside(rect, tw, th)) return null;
        return new float[] { rect[0] / tw, rect[1] / th, rect[2] / tw, rect[3] / th, rotation };
    }

    private static boolean outside(float[] rect, float tw, float th) {
        float edge = 1.0E-4f;
        float lowU = Math.min(rect[0], rect[2]) / tw;
        float highU = Math.max(rect[0], rect[2]) / tw;
        float lowV = Math.min(rect[1], rect[3]) / th;
        float highV = Math.max(rect[1], rect[3]) / th;
        return highU <= edge || lowU >= 1.0f - edge || highV <= edge || lowV >= 1.0f - edge;
    }

    private static float[] boxUv(RawCube cube, Face face) {
        float u = cube.uv[0];
        float v = cube.uv[1];
        float sx = Math.abs(cube.size[0]);
        float sy = Math.abs(cube.size[1]);
        float sz = Math.abs(cube.size[2]);
        return switch (face) {
            case UP -> new float[] { u + sz, v, u + sz + sx, v + sz };
            case DOWN -> new float[] { u + sz + sx, v + sz, u + sz + sx + sx, v };
            case WEST -> new float[] { u, v + sz, u + sz, v + sz + sy };
            case NORTH -> new float[] { u + sz, v + sz, u + sz + sx, v + sz + sy };
            case EAST -> new float[] { u + sz + sx, v + sz, u + sz + sx + sz, v + sz + sy };
            default -> new float[] { u + sz + sx + sz, v + sz, u + sz + sx + sz + sx, v + sz + sy };
        };
    }

    private static Quad quad(float[][] corners, Face face, float[] uv, boolean mirror) {
        int[] order = winding(face);
        float u1 = uv[0];
        float v1 = uv[1];
        float u2 = uv[2];
        float v2 = uv[3];
        float[][] texture = rotateUv(new float[][] { { u2, v1 }, { u1, v1 }, { u1, v2 }, { u2, v2 } },
            uv.length > 4 ? uv[4] : 0f);
        float[] data = new float[20];
        for (int i = 0; i < 4; i++) {
            int from = mirror ? 3 - i : i;
            float[] corner = corners[order[from]];
            float[] point = texture[from];
            int at = i * 5;
            data[at] = corner[0];
            data[at + 1] = corner[1];
            data[at + 2] = corner[2];
            data[at + 3] = point[0];
            data[at + 4] = point[1];
        }
        float nx = mirror ? -face.nx : face.nx;
        return new Quad(data, nx, -face.ny, face.nz);
    }

    private static float[][] rotateUv(float[][] points, float degrees) {
        int steps = Math.round(degrees / 90f) & 3;
        if (steps == 0) return points;
        float[][] out = new float[points.length][];
        for (int i = 0; i < points.length; i++) {
            out[i] = points[(i + steps) % points.length];
        }
        return out;
    }

    private static int[] winding(Face face) {
        return switch (face) {
            case NORTH -> new int[] { 6, 2, 0, 4 };
            case SOUTH -> new int[] { 3, 7, 5, 1 };
            case EAST -> new int[] { 7, 6, 4, 5 };
            case WEST -> new int[] { 2, 3, 1, 0 };
            case UP -> new int[] { 7, 3, 2, 6 };
            case DOWN -> new int[] { 4, 0, 1, 5 };
        };
    }

    private static void rotate(float[] point, float[] pivot, float degreesX, float degreesY, float degreesZ) {
        float x = point[0] - pivot[0];
        float y = point[1] - pivot[1];
        float z = point[2] - pivot[2];
        float rx = (float) Math.toRadians(degreesX);
        float ry = (float) Math.toRadians(degreesY);
        float rz = (float) Math.toRadians(degreesZ);
        float cos = (float) Math.cos(rx);
        float sin = (float) Math.sin(rx);
        float ny = y * cos - z * sin;
        float nz = y * sin + z * cos;
        y = ny;
        z = nz;
        cos = (float) Math.cos(ry);
        sin = (float) Math.sin(ry);
        float nx = x * cos + z * sin;
        nz = -x * sin + z * cos;
        x = nx;
        z = nz;
        cos = (float) Math.cos(rz);
        sin = (float) Math.sin(rz);
        nx = x * cos - y * sin;
        ny = x * sin + y * cos;
        x = nx;
        y = ny;
        point[0] = x + pivot[0];
        point[1] = y + pivot[1];
        point[2] = z + pivot[2];
    }

    private enum Face {
        NORTH(0f, 0f, -1f),
        EAST(1f, 0f, 0f),
        SOUTH(0f, 0f, 1f),
        WEST(-1f, 0f, 0f),
        UP(0f, 1f, 0f),
        DOWN(0f, -1f, 0f);

        final float nx;
        final float ny;
        final float nz;

        Face(float nx, float ny, float nz) {
            this.nx = nx;
            this.ny = ny;
            this.nz = nz;
        }

        String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        String fileKey() {
            if (this == EAST) return "west";
            if (this == WEST) return "east";
            return key();
        }

        static Face byKey(String key) {
            if (key == null) return null;
            String lower = key.toLowerCase(Locale.ROOT);
            for (Face face : values()) {
                if (face.key().equals(lower)) return face;
            }
            return null;
        }
    }

    // ---------------------------------------------------------------------
    // Render
    // ---------------------------------------------------------------------

    /**
     * Declara el tamaño real de la textura: si es un múltiplo exacto del tamaño declarado por la
     * geometría, el sobrante son frames de animación (atlas de Millida) y se activa el remapeo.
     */
    public void setAtlas(int realWidth, int realHeight) {
        if (realWidth <= 0 || realHeight <= 0 || texWidth <= 0 || texHeight <= 0) return;
        if (realWidth % texWidth == 0) atlasCols = Math.max(1, realWidth / texWidth);
        if (realHeight % texHeight == 0) atlasRows = Math.max(1, realHeight / texHeight);
    }

    public void render(PoseStack.Pose pose, VertexConsumer vc, int light, int overlay, int tintArgb,
                       float timeSec, float[] fallbackAnchor, PartProvider provider) {
        int r = (tintArgb >> 16) & 0xFF;
        int g = (tintArgb >> 8) & 0xFF;
        int b = tintArgb & 0xFF;
        int a = (tintArgb >>> 24) & 0xFF;
        if (a == 0) a = 255;

        int n = bones.size();
        float[] rot = new float[n * 3];
        float[] off = new float[n * 3];
        float[] scl = new float[n * 3];
        for (int i = 0; i < n; i++) {
            scl[i * 3] = 1f;
            scl[i * 3 + 1] = 1f;
            scl[i * 3 + 2] = 1f;
        }

        // frame activo del atlas de la textura (Millida anima las partículas cambiando de frame)
        int atlasFrames = atlasCols * atlasRows;
        int atlasIndex = atlasFrames > 1 && timeSec > 0f
            ? (int) ((timeSec * ATLAS_FPS) % atlasFrames)
            : 0;
        int atlasCol = atlasFrames > 1 ? atlasIndex % atlasCols : 0;
        int atlasRow = atlasFrames > 1 ? atlasIndex / atlasCols : 0;

        Clip clip = chooseClip();
        if (clip != null && timeSec >= 0f) {
            float t = 0f;
            if (clip.length > 0f) {
                t = clip.loop ? (timeSec % clip.length + clip.length) % clip.length : Math.min(timeSec, clip.length);
            }
            for (int i = 0; i < n; i++) {
                Bone bone = bones.get(i);
                BoneAnim anim = clip.bones.get(bone.name);
                if (anim == null) anim = clip.lowerBones.get(bone.name.toLowerCase(Locale.ROOT));
                if (anim == null) continue;
                float[] rv = anim.rotation.sample(t);
                rot[i * 3] += (float) Math.toRadians(-rv[0]);
                rot[i * 3 + 1] += (float) Math.toRadians(rv[1]);
                rot[i * 3 + 2] += (float) Math.toRadians(-rv[2]);
                float[] pv = anim.position.sample(t);
                off[i * 3] += pv[0];
                off[i * 3 + 1] -= pv[1];
                off[i * 3 + 2] += pv[2];
                float[] sv = anim.scale.sample(t);
                scl[i * 3] *= sv[0];
                scl[i * 3 + 1] *= sv[1];
                scl[i * 3 + 2] *= sv[2];
            }
        }

        float[][] matrices = new float[n][];
        for (int i = 0; i < n; i++) {
            Bone bone = bones.get(i);
            float[] rest = rotationMatrix(bone.rotationX, bone.rotationY, bone.rotationZ);
            float tx = rot[i * 3];
            float ty = rot[i * 3 + 1];
            float tz = rot[i * 3 + 2];
            float[] turned = (tx == 0f && ty == 0f && tz == 0f)
                ? rest
                : multiply(rest, rotationMatrix(tx, ty, tz));
            float ox = off[i * 3];
            float oy = off[i * 3 + 1];
            float oz = off[i * 3 + 2];

            float[] anchorMatrix = null;
            if (bone.anchor != null && bone.anchor != CosmeticAnchor.ROOT && provider != null) {
                anchorMatrix = provider.matrix(bone.anchor);
            }
            float[] matrix;
            if (bone.anchor != null && bone.anchor != CosmeticAnchor.ROOT) {
                // Hueso anclado a una parte del jugador: traslación absoluta salvo el resto del anclaje.
                turned[3] = bone.absoluteX - bone.anchor.restX + ox;
                turned[7] = bone.absoluteY - bone.anchor.restY + oy;
                turned[11] = bone.absoluteZ - bone.anchor.restZ + oz;
                matrix = anchorMatrix != null ? multiply(anchorMatrix, turned) : turned;
            } else {
                float sx = scl[i * 3];
                float sy = scl[i * 3 + 1];
                float sz = scl[i * 3 + 2];
                turned[0] *= sx;
                turned[4] *= sx;
                turned[8] *= sx;
                turned[1] *= sy;
                turned[5] *= sy;
                turned[9] *= sy;
                turned[2] *= sz;
                turned[6] *= sz;
                turned[10] *= sz;
                turned[3] = bone.offsetX + ox;
                turned[7] = bone.offsetY + oy;
                turned[11] = bone.offsetZ + oz;
                float[] parent;
                if (bone.parent >= 0) {
                    parent = matrices[bone.parent];
                } else {
                    parent = fallbackAnchor;
                }
                matrix = parent == null ? turned : multiply(parent, turned);
            }
            matrices[i] = matrix;
            for (Quad quad : bone.quads) {
                emitQuad(quad, matrix, pose, vc, light, overlay, r, g, b, a, atlasCol, atlasRow, atlasCols, atlasRows);
            }
        }
    }

    private Clip chooseClip() {
        if (clips.isEmpty()) return null;
        for (Map.Entry<String, Clip> e : clips.entrySet()) {
            if (e.getKey().toLowerCase(Locale.ROOT).contains("idle")) return e.getValue();
        }
        return clips.values().iterator().next();
    }

    /** Velocidad de la animación del atlas, en frames por segundo. */
    private static final float ATLAS_FPS = 10.0f;

    private static void emitQuad(Quad q, float[] m, PoseStack.Pose pose, VertexConsumer vc,
                                 int light, int overlay, int r, int g, int b, int a,
                                 int col, int row, int cols, int rows) {
        float nx = m[0] * q.nx + m[1] * q.ny + m[2] * q.nz;
        float ny = m[4] * q.nx + m[5] * q.ny + m[6] * q.nz;
        float nz = m[8] * q.nx + m[9] * q.ny + m[10] * q.nz;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len > 1.0E-5f) {
            nx /= len;
            ny /= len;
            nz /= len;
        } else {
            nx = 0f;
            ny = 1f;
            nz = 0f;
        }
        for (int v = 0; v < 4; v++) {
            int at = v * 5;
            float x = q.data[at];
            float y = q.data[at + 1];
            float z = q.data[at + 2];
            float vx = (m[0] * x + m[1] * y + m[2] * z + m[3]) * PIXEL;
            float vy = (m[4] * x + m[5] * y + m[6] * z + m[7]) * PIXEL;
            float vz = (m[8] * x + m[9] * y + m[10] * z + m[11]) * PIXEL;
            float u = (q.data[at + 3] + col) / cols;
            float fv = (q.data[at + 4] + row) / rows;
            vc.addVertex(pose, vx, vy, vz)
                .setColor(r, g, b, a)
                .setUv(u, fv)
                .setOverlay(overlay)
                .setLight(light)
                .setNormal(pose, nx, ny, nz);
        }
    }

    // ---------------------------------------------------------------------
    // Utilidades de matrices (3x4, fila-mayor, píxeles)
    // ---------------------------------------------------------------------

    public static float[] rotationMatrix(float rx, float ry, float rz) {
        float cx = (float) Math.cos(rx);
        float sx = (float) Math.sin(rx);
        float cy = (float) Math.cos(ry);
        float sy = (float) Math.sin(ry);
        float cz = (float) Math.cos(rz);
        float sz = (float) Math.sin(rz);
        float[] out = new float[12];
        out[0] = cz * cy;
        out[1] = cz * sy * sx - sz * cx;
        out[2] = cz * sy * cx + sz * sx;
        out[4] = sz * cy;
        out[5] = sz * sy * sx + cz * cx;
        out[6] = sz * sy * cx - cz * sx;
        out[8] = -sy;
        out[9] = cy * sx;
        out[10] = cy * cx;
        return out;
    }

    public static float[] multiply(float[] parent, float[] child) {
        float[] out = new float[12];
        for (int row = 0; row < 3; row++) {
            int p = row * 4;
            for (int col = 0; col < 3; col++) {
                out[p + col] = parent[p] * child[col] + parent[p + 1] * child[4 + col] + parent[p + 2] * child[8 + col];
            }
            out[p + 3] = parent[p] * child[3] + parent[p + 1] * child[7] + parent[p + 2] * child[11] + parent[p + 3];
        }
        return out;
    }

    public static float[] affine(float x, float y, float z, float rx, float ry, float rz) {
        float[] out = rotationMatrix(rx, ry, rz);
        out[3] = x;
        out[7] = y;
        out[11] = z;
        return out;
    }

    public static float[] partMatrix(ModelPart part) {
        if (part == null) return null;
        return affine(part.x, part.y, part.z, part.xRot, part.yRot, part.zRot);
    }

    public static float[] capeHang(float[] body) {
        float[] hang = affine(0f, 0f, 2f, 0f, 0f, 0f);
        return body == null ? hang : multiply(body, hang);
    }

    // ---------------------------------------------------------------------
    // Utilidades JSON
    // ---------------------------------------------------------------------

    private static float[] turn(float[] v) {
        return new float[] { -v[0], v[1], -v[2] };
    }

    private static float[] vector(JsonElement el, int len) {
        float[] out = new float[len];
        if (el == null || !el.isJsonArray()) return out;
        JsonArray arr = el.getAsJsonArray();
        for (int i = 0; i < len && i < arr.size(); i++) {
            out[i] = numOr(arr.get(i), 0f);
        }
        return out;
    }

    private static float[] vectorLoose(JsonElement el, int len) {
        if (el != null && el.isJsonPrimitive() && el.getAsJsonPrimitive().isString()) {
            String raw = el.getAsString().trim();
            if (!raw.isEmpty()) {
                String[] parts = raw.split("[\\s,]+");
                float[] out = new float[len];
                for (int i = 0; i < len && i < parts.length; i++) {
                    out[i] = parseFloatOrZero(parts[i]);
                }
                return out;
            }
        }
        return vector(el, len);
    }

    private static float numOr(JsonElement el, float def) {
        Float v = numOrNull(el);
        return v == null ? def : v;
    }

    private static Float numOrNull(JsonElement el) {
        if (el == null || !el.isJsonPrimitive()) return null;
        var prim = el.getAsJsonPrimitive();
        if (prim.isNumber()) return prim.getAsFloat();
        if (prim.isString()) {
            try {
                return Float.parseFloat(prim.getAsString().trim());
            } catch (NumberFormatException e) {
                return null;
            }
        }
        return null;
    }

    private static Float parseFloatOrNull(String raw) {
        if (raw == null) return null;
        try {
            return Float.parseFloat(raw.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static float parseFloatOrZero(String raw) {
        Float v = parseFloatOrNull(raw);
        return v == null ? 0f : v;
    }

    private static JsonObject obj(JsonObject parent, String key) {
        if (parent == null) return null;
        JsonElement el = parent.get(key);
        return el != null && el.isJsonObject() ? el.getAsJsonObject() : null;
    }

    private static String str(JsonObject o, String key, String def) {
        if (o == null) return def;
        JsonElement el = o.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) return def;
        return el.getAsString();
    }

    private static float flt(JsonObject o, String key, float def) {
        if (o == null) return def;
        Float v = numOrNull(o.get(key));
        return v == null ? def : v;
    }

    private static int intOf(JsonObject o, String key, int def) {
        if (o == null) return def;
        Float v = numOrNull(o.get(key));
        return v == null ? def : Math.round(v);
    }

    private static boolean boolOf(JsonObject o, String key, boolean def) {
        if (o == null) return def;
        JsonElement el = o.get(key);
        if (el == null || el.isJsonNull() || !el.isJsonPrimitive()) return def;
        var prim = el.getAsJsonPrimitive();
        if (prim.isBoolean()) return prim.getAsBoolean();
        if (prim.isNumber()) return prim.getAsInt() != 0;
        if (prim.isString()) {
            String s = prim.getAsString().trim().toLowerCase(Locale.ROOT);
            return "true".equals(s) || "1".equals(s) || "yes".equals(s);
        }
        return def;
    }
}
