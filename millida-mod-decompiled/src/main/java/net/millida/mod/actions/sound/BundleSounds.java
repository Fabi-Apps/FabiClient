/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package net.millida.mod.actions.sound;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class BundleSounds {
    public static final BundleSounds EMPTY = new BundleSounds(Map.of(), Map.of());
    private final Map<String, List<Key>> animations;
    private final Map<String, Map<String, List<String>>> states;

    private BundleSounds(Map<String, List<Key>> animations, Map<String, Map<String, List<String>>> states) {
        this.animations = animations;
        this.states = states;
    }

    public boolean isEmpty() {
        return this.animations.isEmpty() && this.states.isEmpty();
    }

    public List<Key> animation(String key) {
        return this.animations.getOrDefault(key, List.of());
    }

    public List<String> state(String controllerKey, String state) {
        Map<String, List<String>> m = this.states.get(controllerKey);
        return m == null ? List.of() : m.getOrDefault(state, List.of());
    }

    public static BundleSounds parse(JsonObject root) {
        if (root != null && root.has("animations") && root.get("animations").isJsonObject()) {
            HashMap anims = new HashMap();
            HashMap<String, Map> states = new HashMap<String, Map>();
            for (Map.Entry e : root.getAsJsonObject("animations").entrySet()) {
                JsonObject c;
                if (!((JsonElement)e.getValue()).isJsonObject()) continue;
                JsonObject o = ((JsonElement)e.getValue()).getAsJsonObject();
                String key = ((String)e.getKey()).toLowerCase(Locale.ROOT);
                if (o.has("sound_effects") && o.get("sound_effects").isJsonObject()) {
                    ArrayList<Key> keys = new ArrayList<Key>();
                    for (Map.Entry k : o.getAsJsonObject("sound_effects").entrySet()) {
                        double t;
                        try {
                            t = Double.parseDouble((String)k.getKey());
                        }
                        catch (NumberFormatException var13) {
                            continue;
                        }
                        List<String> ev = BundleSounds.events((JsonElement)k.getValue());
                        if (ev.isEmpty()) continue;
                        keys.add(new Key(t, ev));
                    }
                    keys.sort((a, b) -> Double.compare(a.time(), b.time()));
                    if (!keys.isEmpty()) {
                        anims.put(key, List.copyOf(keys));
                    }
                }
                if (!o.has("controller") || !o.get("controller").isJsonObject() || !(c = o.getAsJsonObject("controller")).has("states") || !c.get("states").isJsonObject()) continue;
                for (Map.Entry s : c.getAsJsonObject("states").entrySet()) {
                    List<String> ev;
                    if (!((JsonElement)s.getValue()).isJsonObject() || (ev = BundleSounds.events(((JsonElement)s.getValue()).getAsJsonObject().get("sound_effects"))).isEmpty()) continue;
                    states.computeIfAbsent(key, var0x -> new HashMap()).put((String)s.getKey(), ev);
                }
            }
            return anims.isEmpty() && states.isEmpty() ? EMPTY : new BundleSounds((Map)Collections.unmodifiableMap(anims), (Map)Collections.unmodifiableMap(states));
        }
        return EMPTY;
    }

    private static List<String> events(JsonElement e) {
        if (e != null && !e.isJsonNull()) {
            ArrayList<String> out = new ArrayList<String>();
            if (e.isJsonArray()) {
                for (JsonElement x : (JsonArray)e) {
                    BundleSounds.add(x, out);
                }
            } else {
                BundleSounds.add(e, out);
            }
            return List.copyOf(out);
        }
        return List.of();
    }

    private static void add(JsonElement x, List<String> out) {
        if (x.isJsonObject()) {
            JsonElement r;
            JsonObject o = x.getAsJsonObject();
            JsonElement jsonElement = r = o.has("resolved") ? o.get("resolved") : o.get("effect");
            if (r != null && r.isJsonPrimitive() && !r.getAsString().isEmpty()) {
                out.add(r.getAsString());
            }
        }
    }

    public record Key(double time, List<String> events) {
    }
}

