/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 */
package net.millida.mod.actions.particle;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangExpr;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class BundleParticles {
    public static final BundleParticles EMPTY = new BundleParticles(Map.of(), Map.of());
    private final Map<String, List<Key>> animations;
    private final Map<String, Map<String, List<Effect>>> states;

    private BundleParticles(Map<String, List<Key>> animations, Map<String, Map<String, List<Effect>>> states) {
        this.animations = animations;
        this.states = states;
    }

    public boolean isEmpty() {
        return this.animations.isEmpty() && this.states.isEmpty();
    }

    public List<Key> animation(String key) {
        return this.animations.getOrDefault(key, List.of());
    }

    public List<Effect> state(String controllerKey, String state) {
        Map<String, List<Effect>> m = this.states.get(controllerKey);
        return m == null ? List.of() : m.getOrDefault(state, List.of());
    }

    public static BundleParticles parse(JsonObject root) {
        if (root != null && root.has("animations") && root.get("animations").isJsonObject()) {
            HashMap anims = new HashMap();
            HashMap<String, Map> states = new HashMap<String, Map>();
            for (Map.Entry e : root.getAsJsonObject("animations").entrySet()) {
                JsonObject c;
                if (!((JsonElement)e.getValue()).isJsonObject()) continue;
                JsonObject o = ((JsonElement)e.getValue()).getAsJsonObject();
                String key = ((String)e.getKey()).toLowerCase(Locale.ROOT);
                if (o.has("particle_effects") && o.get("particle_effects").isJsonObject()) {
                    ArrayList<Key> keys = new ArrayList<Key>();
                    for (Map.Entry k : o.getAsJsonObject("particle_effects").entrySet()) {
                        double t;
                        try {
                            t = Double.parseDouble((String)k.getKey());
                        }
                        catch (NumberFormatException var13) {
                            continue;
                        }
                        List<Effect> ev = BundleParticles.effects((JsonElement)k.getValue());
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
                    List<Effect> ev;
                    if (!((JsonElement)s.getValue()).isJsonObject() || (ev = BundleParticles.effects(((JsonElement)s.getValue()).getAsJsonObject().get("particle_effects"))).isEmpty()) continue;
                    states.computeIfAbsent(key, var0x -> new HashMap()).put((String)s.getKey(), ev);
                }
            }
            return anims.isEmpty() && states.isEmpty() ? EMPTY : new BundleParticles((Map)Collections.unmodifiableMap(anims), (Map)Collections.unmodifiableMap(states));
        }
        return EMPTY;
    }

    private static List<Effect> effects(JsonElement e) {
        if (e != null && !e.isJsonNull()) {
            ArrayList<Effect> out = new ArrayList<Effect>();
            if (e.isJsonArray()) {
                for (JsonElement x : (JsonArray)e) {
                    BundleParticles.add(x, out);
                }
            } else {
                BundleParticles.add(e, out);
            }
            return List.copyOf(out);
        }
        return List.of();
    }

    private static void add(JsonElement x, List<Effect> out) {
        if (x.isJsonObject()) {
            JsonElement eff;
            String id;
            JsonObject o = x.getAsJsonObject();
            JsonElement r = o.get("resolved");
            String string = id = r != null && r.isJsonPrimitive() ? r.getAsString() : null;
            if (id == null && (eff = o.get("effect")) != null && eff.isJsonPrimitive() && eff.getAsString().contains(":")) {
                id = eff.getAsString();
            }
            if (id != null && !id.isEmpty()) {
                JsonElement loc = o.get("locator");
                JsonElement bind = o.get("bind_to_actor");
                boolean bound = bind == null || !bind.isJsonPrimitive() || (bind.getAsJsonPrimitive().isBoolean() ? bind.getAsBoolean() : !"false".equalsIgnoreCase(bind.getAsString()));
                out.add(new Effect(id.toLowerCase(Locale.ROOT), loc != null && loc.isJsonPrimitive() && !loc.getAsString().isEmpty() ? loc.getAsString() : null, Molang.compile(o.get("pre_effect_script"), null), bound));
            }
        }
    }

    public record Key(double time, List<Effect> effects) {
    }

    public record Effect(String effect, String locator, MolangExpr preEffect, boolean bound) {
    }
}

