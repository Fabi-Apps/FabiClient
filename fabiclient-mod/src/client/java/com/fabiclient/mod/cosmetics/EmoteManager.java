package com.fabiclient.mod.cosmetics;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.UiAudio;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.model.player.PlayerModel;

public final class EmoteManager {
    public record EmoteDef(
        String id,
        String name,
        boolean loop,
        float durationSec,
        Map<String, TreeMap<Float, float[]>> boneRotations
    ) {}

    private final Map<String, EmoteDef> emotes = new LinkedHashMap<>();
    private String activeEmoteId = "";
    private long startedAtMs = 0L;

    public EmoteManager() {
        loadBundled();
    }

    private void loadBundled() {
        try (InputStream in = EmoteManager.class.getResourceAsStream("/assets/fabiclient/emotes/player.json")) {
            if (in == null) return;
            JsonObject root = JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
            if (!root.has("animations") || !root.get("animations").isJsonObject()) return;
            for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("animations").entrySet()) {
                if (!e.getValue().isJsonObject()) continue;
                String id = e.getKey().replace("animation.player.", "");
                JsonObject obj = e.getValue().getAsJsonObject();
                boolean loop = obj.has("loop") && obj.get("loop").getAsBoolean();
                float dur = obj.has("animation_length") ? obj.get("animation_length").getAsFloat() : 2.0f;
                Map<String, TreeMap<Float, float[]>> boneRots = new LinkedHashMap<>();
                if (obj.has("bones") && obj.get("bones").isJsonObject()) {
                    for (Map.Entry<String, JsonElement> bEnt : obj.getAsJsonObject("bones").entrySet()) {
                        if (!bEnt.getValue().isJsonObject()) continue;
                        JsonObject bo = bEnt.getValue().getAsJsonObject();
                        if (bo.has("rotation")) {
                            TreeMap<Float, float[]> keys = new TreeMap<>();
                            parseChannel(bo.get("rotation"), keys);
                            if (!keys.isEmpty()) boneRots.put(bEnt.getKey(), keys);
                        }
                    }
                }
                String label = FabiClientMod.lang().trOr("emote." + id, capitalize(id));
                emotes.put(id, new EmoteDef(id, label, loop, Math.max(0.1f, dur), Collections.unmodifiableMap(boneRots)));
            }
        } catch (Exception ignored) {
        }

        List<String> wheel = FabiClientMod.config().emoteWheel();
        if (wheel.stream().allMatch(String::isBlank)) {
            int i = 0;
            for (String id : emotes.keySet()) {
                if (i >= wheel.size()) break;
                wheel.set(i++, id);
            }
        }
    }

    private static void parseChannel(JsonElement el, TreeMap<Float, float[]> out) {
        if (el == null) return;
        if (el.isJsonArray()) {
            out.put(0f, vec3(el));
        } else if (el.isJsonObject()) {
            for (Map.Entry<String, JsonElement> e : el.getAsJsonObject().entrySet()) {
                try {
                    float t = Float.parseFloat(e.getKey());
                    if (e.getValue().isJsonArray()) out.put(t, vec3(e.getValue()));
                } catch (NumberFormatException ignored) {
                }
            }
        }
    }

    private static float[] vec3(JsonElement el) {
        JsonArray arr = el.getAsJsonArray();
        if (arr.size() >= 3) {
            return new float[] { arr.get(0).getAsFloat(), arr.get(1).getAsFloat(), arr.get(2).getAsFloat() };
        }
        return new float[] { 0f, 0f, 0f };
    }

    public List<EmoteDef> all() {
        return new ArrayList<>(emotes.values());
    }

    public EmoteDef get(String id) {
        return emotes.get(id);
    }

    public void assignWheelSlot(int slot, String emoteId) {
        List<String> wheel = FabiClientMod.config().emoteWheel();
        if (slot < 0 || slot >= wheel.size()) return;
        for (int i = 0; i < wheel.size(); i++) {
            if (emoteId.equals(wheel.get(i))) wheel.set(i, "");
        }
        wheel.set(slot, emoteId == null ? "" : emoteId);
        FabiClientMod.saveConfig();
    }

    public void trigger(String emoteId) {
        if (emoteId == null || emoteId.isBlank()) return;
        if (emoteId.equals(activeEmoteId)) {
            activeEmoteId = "";
            return;
        }
        this.activeEmoteId = emoteId;
        this.startedAtMs = System.currentTimeMillis();
        UiAudio.emoteNote("emote.pling");
        EmoteDef def = emotes.get(emoteId);
        ToastOverlay.push("Emote", def != null ? def.name() : emoteId, FabiClientMod.config().accentColor());
    }

    public void stop() {
        activeEmoteId = "";
    }

    public String activeEmoteId() {
        if (activeEmoteId.isEmpty()) return "";
        EmoteDef def = emotes.get(activeEmoteId);
        if (def != null && !def.loop() && System.currentTimeMillis() - startedAtMs > Math.round(def.durationSec() * 1000f)) {
            activeEmoteId = "";
        }
        return activeEmoteId;
    }

    public float elapsedSec() {
        return (System.currentTimeMillis() - startedAtMs) / 1000f;
    }

    public void applyPose(PlayerModel model) {
        String id = activeEmoteId();
        if (id.isEmpty()) return;
        EmoteDef def = emotes.get(id);
        if (def == null) return;
        float t = def.loop() ? (elapsedSec() % def.durationSec()) : Math.min(def.durationSec(), elapsedSec());

        applyPart(model.head, def.boneRotations().get("head"), t);
        applyPart(model.hat, def.boneRotations().get("head"), t);
        applyPart(model.body, def.boneRotations().get("body"), t);
        applyPart(model.rightArm, def.boneRotations().get("right_arm"), t);
        applyPart(model.leftArm, def.boneRotations().get("left_arm"), t);
        applyPart(model.rightLeg, def.boneRotations().get("right_leg"), t);
        applyPart(model.leftLeg, def.boneRotations().get("left_leg"), t);
    }

    private static void applyPart(net.minecraft.client.model.geom.ModelPart part, TreeMap<Float, float[]> keys, float t) {
        if (part == null || keys == null || keys.isEmpty()) return;
        float[] deg = sample(keys, t);
        part.xRot = (float) Math.toRadians(deg[0]);
        part.yRot = (float) Math.toRadians(deg[1]);
        part.zRot = (float) Math.toRadians(deg[2]);
    }

    private static float[] sample(TreeMap<Float, float[]> keys, float t) {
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

    private static String capitalize(String s) {
        if (s == null || s.isEmpty()) return "";
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).replace('_', ' ');
    }
}
