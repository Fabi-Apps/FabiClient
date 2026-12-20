package com.fabiclient.mod.cosmetics;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public final class BedrockCosmeticModel {
    public final int texWidth;
    public final int texHeight;
    public final List<Bone> bones = new ArrayList<>();
    public final boolean loopAnim;
    public final float animLengthSec;
    public final Map<String, BoneAnim> anims = new LinkedHashMap<>();

    public static final class Bone {
        public String name;
        public String parent;
        public float[] pivot = { 0f, 0f, 0f };
        public float[] rotation = { 0f, 0f, 0f };
        public boolean mirror;
        public final List<Cube> cubes = new ArrayList<>();
        public final List<Bone> children = new ArrayList<>();
    }

    public static final class Cube {
        public float[] origin = { 0f, 0f, 0f };
        public float[] size = { 1f, 1f, 1f };
        public float[] uv = { 0f, 0f };
        public float inflate = 0f;
        public boolean mirror;
    }

    public static final class BoneAnim {
        public final TreeMap<Float, float[]> rotationKeys = new TreeMap<>();
        public final TreeMap<Float, float[]> positionKeys = new TreeMap<>();
    }

    private BedrockCosmeticModel(int tw, int th, boolean loop, float len) {
        this.texWidth = Math.max(16, tw);
        this.texHeight = Math.max(16, th);
        this.loopAnim = loop;
        this.animLengthSec = Math.max(0.1f, len);
    }

    public static BedrockCosmeticModel parse(String rawJson) {
        if (rawJson == null || rawJson.isBlank()) return null;
        try {
            JsonElement rootEl = JsonParser.parseString(rawJson);
            if (!rootEl.isJsonObject()) return null;
            JsonObject root = rootEl.getAsJsonObject();

            JsonObject geomContainer = root.has("geometry") && root.get("geometry").isJsonObject()
                ? root.getAsJsonObject("geometry")
                : root;

            JsonObject geom = null;
            if (geomContainer.has("minecraft:geometry") && geomContainer.get("minecraft:geometry").isJsonArray()) {
                JsonArray arr = geomContainer.getAsJsonArray("minecraft:geometry");
                if (!arr.isEmpty() && arr.get(0).isJsonObject()) {
                    geom = arr.get(0).getAsJsonObject();
                }
            }
            if (geom == null) return null;

            int tw = 64, th = 64;
            if (geom.has("description") && geom.get("description").isJsonObject()) {
                JsonObject desc = geom.getAsJsonObject("description");
                tw = desc.has("texture_width") ? desc.get("texture_width").getAsInt() : 64;
                th = desc.has("texture_height") ? desc.get("texture_height").getAsInt() : 64;
            }

            boolean loop = false;
            float animLen = 1.0f;
            Map<String, BoneAnim> parsedAnims = new LinkedHashMap<>();
            if (root.has("animations") && root.get("animations").isJsonObject()) {
                JsonObject animsObj = root.getAsJsonObject("animations");
                for (Map.Entry<String, JsonElement> entry : animsObj.entrySet()) {
                    if (!entry.getValue().isJsonObject()) continue;
                    JsonObject a = entry.getValue().getAsJsonObject();
                    loop = a.has("loop") && a.get("loop").getAsBoolean();
                    animLen = a.has("animation_length") ? a.get("animation_length").getAsFloat() : 2.0f;
                    if (a.has("bones") && a.get("bones").isJsonObject()) {
                        for (Map.Entry<String, JsonElement> bEnt : a.getAsJsonObject("bones").entrySet()) {
                            if (!bEnt.getValue().isJsonObject()) continue;
                            BoneAnim ba = new BoneAnim();
                            JsonObject bo = bEnt.getValue().getAsJsonObject();
                            parseChannel(bo.get("rotation"), ba.rotationKeys);
                            parseChannel(bo.get("position"), ba.positionKeys);
                            parsedAnims.put(bEnt.getKey(), ba);
                        }
                    }
                    break;
                }
            }

            BedrockCosmeticModel model = new BedrockCosmeticModel(tw, th, loop, animLen);
            model.anims.putAll(parsedAnims);

            Map<String, Bone> byName = new LinkedHashMap<>();
            List<Bone> all = new ArrayList<>();
            if (geom.has("bones") && geom.get("bones").isJsonArray()) {
                for (JsonElement be : geom.getAsJsonArray("bones")) {
                    if (!be.isJsonObject()) continue;
                    JsonObject bo = be.getAsJsonObject();
                    Bone b = new Bone();
                    b.name = bo.has("name") ? bo.get("name").getAsString() : "bone_" + all.size();
                    b.parent = bo.has("parent") ? bo.get("parent").getAsString() : null;
                    b.mirror = bo.has("mirror") && bo.get("mirror").getAsBoolean();
                    if (bo.has("pivot")) b.pivot = vec3(bo.get("pivot"), 0f);
                    if (bo.has("rotation")) b.rotation = vec3(bo.get("rotation"), 0f);
                    if (bo.has("cubes") && bo.get("cubes").isJsonArray()) {
                        for (JsonElement ce : bo.getAsJsonArray("cubes")) {
                            if (!ce.isJsonObject()) continue;
                            JsonObject co = ce.getAsJsonObject();
                            Cube c = new Cube();
                            if (co.has("origin")) c.origin = vec3(co.get("origin"), 0f);
                            if (co.has("size")) c.size = vec3(co.get("size"), 1f);
                            if (co.has("uv") && co.get("uv").isJsonArray()) {
                                JsonArray u = co.getAsJsonArray("uv");
                                if (u.size() >= 2) {
                                    c.uv[0] = u.get(0).getAsFloat();
                                    c.uv[1] = u.get(1).getAsFloat();
                                }
                            }
                            if (co.has("inflate")) c.inflate = co.get("inflate").getAsFloat();
                            c.mirror = co.has("mirror") ? co.get("mirror").getAsBoolean() : b.mirror;
                            b.cubes.add(c);
                        }
                    }
                    byName.put(b.name, b);
                    all.add(b);
                }
            }

            for (Bone b : all) {
                if (b.parent != null && byName.containsKey(b.parent)) {
                    byName.get(b.parent).children.add(b);
                } else {
                    model.bones.add(b);
                }
            }
            return model;
        } catch (Exception e) {
            return null;
        }
    }

    private static void parseChannel(JsonElement el, TreeMap<Float, float[]> out) {
        if (el == null) return;
        if (el.isJsonArray()) {
            out.put(0f, vec3(el, 0f));
        } else if (el.isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : el.getAsJsonObject().entrySet()) {
                try {
                    float t = Float.parseFloat(e.getKey());
                    if (e.getValue().isJsonArray()) {
                        out.put(t, vec3(e.getValue(), 0f));
                    }
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    private static float[] vec3(JsonElement el, float def) {
        if (el != null && el.isJsonArray()) {
            JsonArray arr = el.getAsJsonArray();
            if (arr.size() >= 3) {
                return new float[] { arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat() };
            }
        }
        return new float[] { def, def, def };
    }

    public void render(PoseStack pose, VertexConsumer vc, int light, int overlay, int tintArgb, float timeSec) {
        float t = animLengthSec > 0f ? (loopAnim ? (timeSec % animLengthSec) : Math.min(animLengthSec, timeSec)) : 0f;
        int r = (tintArgb >>> 16) & 0xFF;
        int g = (tintArgb >>> 8) & 0xFF;
        int b = tintArgb & 0xFF;
        int a = (tintArgb >>> 24) & 0xFF;

        pose.pushPose();
        // Bedrock Y=0 en pies hacia arriba -> espacio de jugador Minecraft (Y=24px en pies hacia abajo)
        pose.translate(0f, 1.5f, 0f);
        pose.scale(1f / 16f, -1f / 16f, 1f / 16f);
        for (Bone root : bones) {
            renderBone(root, pose, vc, light, overlay, r, g, b, a, t);
        }
        pose.popPose();
    }

    private void renderBone(Bone bone, PoseStack pose, VertexConsumer vc, int light, int overlay, int r, int g, int b, int a, float t) {
        pose.pushPose();
        float[] animRot = sample(anims.get(bone.name) == null ? null : anims.get(bone.name).rotationKeys, t);
        float[] animPos = sample(anims.get(bone.name) == null ? null : anims.get(bone.name).positionKeys, t);

        pose.translate(bone.pivot[0] + animPos[0], bone.pivot[1] + animPos[1], bone.pivot[2] + animPos[2]);
        pose.mulPose(Axis.ZP.rotationDegrees(bone.rotation[2] + animRot[2]));
        pose.mulPose(Axis.YP.rotationDegrees(bone.rotation[1] + animRot[1]));
        pose.mulPose(Axis.XP.rotationDegrees(bone.rotation[0] + animRot[0]));
        pose.translate(-bone.pivot[0], -bone.pivot[1], -bone.pivot[2]);

        for (Cube c : bone.cubes) {
            drawCube(pose.last(), vc, c, light, overlay, r, g, b, a);
        }
        for (Bone child : bone.children) {
            renderBone(child, pose, vc, light, overlay, r, g, b, a, t);
        }
        pose.popPose();
    }

    private void drawCube(PoseStack.Pose p, VertexConsumer vc, Cube c, int light, int overlay, int r, int g, int b, int a) {
        float x0 = c.origin[0] - c.inflate;
        float y0 = c.origin[1] - c.inflate;
        float z0 = c.origin[2] - c.inflate;
        float x1 = c.origin[0] + c.size[0] + c.inflate;
        float y1 = c.origin[1] + c.size[1] + c.inflate;
        float z1 = c.origin[2] + c.size[2] + c.inflate;

        float u = c.uv[0];
        float v = c.uv[1];
        float dx = Math.max(0.5f, c.size[0]);
        float dy = Math.max(0.5f, c.size[1]);
        float dz = Math.max(0.5f, c.size[2]);

        // Mapeo estándar Bedrock UV box
        face(p, vc, x0, y0, z0, x1, y1, z0, u + dz, v + dz, dx, dy, 0, 0, -1, light, overlay, r, g, b, a);
        face(p, vc, x1, y0, z1, x0, y1, z1, u + dz + dx + dz, v + dz, dx, dy, 0, 0, 1, light, overlay, r, g, b, a);
        face(p, vc, x0, y0, z1, x0, y1, z0, u, v + dz, dz, dy, -1, 0, 0, light, overlay, r, g, b, a);
        face(p, vc, x1, y0, z0, x1, y1, z1, u + dz + dx, v + dz, dz, dy, 1, 0, 0, light, overlay, r, g, b, a);
        // Top & bottom
        float uTop = (u + dz) / texWidth;
        float vTop = v / texHeight;
        float uTop2 = (u + dz + dx) / texWidth;
        float vTop2 = (v + dz) / texHeight;
        quad(p, vc, x0, y1, z0, x0, y1, z1, x1, y1, z1, x1, y1, z0, uTop, vTop, uTop2, vTop2, 0, 1, 0, light, overlay, r, g, b, a);
        quad(p, vc, x0, y0, z1, x0, y0, z0, x1, y0, z0, x1, y0, z1, uTop2, vTop, (u + dz + dx + dx) / texWidth, vTop2, 0, -1, 0, light, overlay, r, g, b, a);
    }

    private void face(PoseStack.Pose p, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1,
                      float u, float v, float uw, float vh, float nx, float ny, float nz,
                      int light, int overlay, int r, int g, int b, int a) {
        float u0 = u / texWidth;
        float v0 = v / texHeight;
        float u1 = (u + uw) / texWidth;
        float v1 = (v + vh) / texHeight;
        quad(p, vc, x0, y1, z0, x0, y0, z0, x1, y0, z1, x1, y1, z1, u0, v0, u1, v1, nx, ny, nz, light, overlay, r, g, b, a);
    }

    private static void quad(PoseStack.Pose p, VertexConsumer vc,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2,
                             float x3, float y3, float z3,
                             float x4, float y4, float z4,
                             float u0, float v0, float u1, float v1,
                             float nx, float ny, float nz,
                             int light, int overlay, int r, int g, int b, int alpha) {
        vc.addVertex(p, x1, y1, z1).setColor(r, g, b, alpha).setUv(u0, v0).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        vc.addVertex(p, x2, y2, z2).setColor(r, g, b, alpha).setUv(u0, v1).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        vc.addVertex(p, x3, y3, z3).setColor(r, g, b, alpha).setUv(u1, v1).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
        vc.addVertex(p, x4, y4, z4).setColor(r, g, b, alpha).setUv(u1, v0).setOverlay(overlay).setLight(light).setNormal(p, nx, ny, nz);
    }

    private static float[] sample(TreeMap<Float, float[]> keys, float t) {
        if (keys == null || keys.isEmpty()) return new float[] { 0f, 0f, 0f };
        Map.Entry<Float, float[]> floor = keys.floorEntry(t);
        Map.Entry<Float, float[]> ceil = keys.ceilingEntry(t);
        if (floor == null) return ceil.getValue();
        if (ceil == null || floor.getKey().equals(ceil.getKey())) return floor.getValue();
        float span = Math.max(1e-4f, ceil.getKey() - floor.getKey());
        float k = (t - floor.getKey()) / span;
        float[] a = floor.getValue();
        float[] b = ceil.getValue();
        return new float[] {
            a[0] + (b[0] - a[0]) * k,
            a[1] + (b[1] - a[1]) * k,
            a[2] + (b[2] - a[2]) * k
        };
    }
}
