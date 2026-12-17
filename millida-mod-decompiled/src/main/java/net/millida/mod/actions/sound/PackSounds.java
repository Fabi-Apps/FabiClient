/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1109
 *  net.minecraft.class_1113
 *  net.minecraft.class_1113$class_1114
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_243
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_3419
 *  net.minecraft.class_5819
 */
package net.millida.mod.actions.sound;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.Reader;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangExpr;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.sound.LocalPlayerSounds;
import net.millida.mod.actions.sound.MobAttackSounds;
import net.minecraft.class_1109;
import net.minecraft.class_1113;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_243;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3419;
import net.minecraft.class_5819;

public final class PackSounds {
    public static final class_2960 META = ActionsCommon.id("sound_meta.json");
    public static final boolean DEBUG_ALL = "all".equalsIgnoreCase(System.getProperty("ans.debugSounds"));
    public static final boolean DEBUG = DEBUG_ALL || Boolean.getBoolean("ans.debugSounds");
    private static volatile int seenGeneration = -1;
    private static Map<String, Event> events = Map.of();
    private static Map<String, Set<String>> mute = Map.of();
    private static Set<class_2960> silencedVanilla = Set.of();
    private static Set<class_2960> twoD = Set.of();
    private static Map<String, Map<String, Override>> entityEvents = Map.of();
    private static Map<String, Variants> variants = Map.of();
    private static Map<String, Override> individual = Map.of();
    private static final Set<String> WARNED = new HashSet<String>();

    private PackSounds() {
    }

    public static void init() {
        LocalPlayerSounds.init();
        MobAttackSounds.init();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    private static void ensureLoaded() {
        int generation = AnimationLookup.generation();
        if (generation == seenGeneration) return;
        Class<PackSounds> clazz = PackSounds.class;
        synchronized (PackSounds.class) {
            HashMap<String, Override> ind;
            HashMap<String, Variants> va;
            HashMap<String, Map<String, Override>> ee;
            HashSet<class_2960> flat;
            HashSet<class_2960> sil;
            HashMap mu;
            HashMap<String, Event> ev;
            block25: {
                if (generation == seenGeneration) return;
                ev = new HashMap<String, Event>();
                mu = new HashMap();
                sil = new HashSet<class_2960>();
                flat = new HashSet<class_2960>();
                ee = new HashMap<String, Map<String, Override>>();
                va = new HashMap<String, Variants>();
                ind = new HashMap<String, Override>();
                try {
                    Optional res = class_310.method_1551().method_1478().method_14486(META);
                    if (res.isEmpty()) {
                        ActionsCommon.LOGGER.warn("[ans] {} not found: run work/converter/sounds.py (pack sounds are not played)", (Object)META);
                        break block25;
                    }
                    try (BufferedReader reader = ((class_3298)res.get()).method_43039();){
                        JsonObject o;
                        JsonObject root = JsonParser.parseReader((Reader)reader).getAsJsonObject();
                        if (root.has("events")) {
                            for (Map.Entry e : root.getAsJsonObject("events").entrySet()) {
                                o = ((JsonElement)e.getValue()).getAsJsonObject();
                                class_2960 id = o.has("id") ? class_2960.method_12829((String)o.get("id").getAsString()) : null;
                                class_3419 src = o.has("category") ? PackSounds.source(o.get("category").getAsString()) : null;
                                boolean is3d = !o.has("3d") || o.get("3d").getAsBoolean();
                                boolean silent = id == null || o.has("silent") && o.get("silent").getAsBoolean();
                                ev.put((String)e.getKey(), new Event(id, src, is3d, silent));
                                if (is3d || id == null) continue;
                                flat.add(id);
                            }
                        }
                        if (root.has("entity_events")) {
                            for (Map.Entry ex : root.getAsJsonObject("entity_events").entrySet()) {
                                ee.put((String)ex.getKey(), PackSounds.overrides(((JsonElement)ex.getValue()).getAsJsonObject()));
                            }
                        }
                        if (root.has("variants")) {
                            for (Map.Entry ex : root.getAsJsonObject("variants").entrySet()) {
                                o = ((JsonElement)ex.getValue()).getAsJsonObject();
                                HashMap<String, Map<String, Override>> m = new HashMap<String, Map<String, Override>>();
                                for (Map.Entry k : o.getAsJsonObject("map").entrySet()) {
                                    m.put((String)k.getKey(), PackSounds.overrides(((JsonElement)k.getValue()).getAsJsonObject()));
                                }
                                va.put((String)ex.getKey(), new Variants(Molang.compile(o.get("key").getAsString()), Map.copyOf(m)));
                            }
                        }
                        if (root.has("individual_events")) {
                            ind.putAll(PackSounds.overrides(root.getAsJsonObject("individual_events")));
                        }
                        if (root.has("mute")) {
                            for (Map.Entry ex : root.getAsJsonObject("mute").entrySet()) {
                                HashSet<String> s = new HashSet<String>();
                                for (JsonElement x : ((JsonElement)ex.getValue()).getAsJsonArray()) {
                                    s.add(x.getAsString());
                                }
                                mu.put((String)ex.getKey(), Set.copyOf(s));
                            }
                        }
                        if (root.has("silenced_vanilla")) {
                            for (JsonElement x : root.getAsJsonArray("silenced_vanilla")) {
                                class_2960 id = class_2960.method_12829((String)x.getAsString());
                                if (id == null) continue;
                                sil.add(id);
                            }
                        }
                    }
                }
                catch (Exception var22) {
                    ActionsCommon.LOGGER.error("[ans] Could not read {}", (Object)META, (Object)var22);
                }
            }
            events = Map.copyOf(ev);
            mute = Map.copyOf(mu);
            silencedVanilla = Set.copyOf(sil);
            twoD = Set.copyOf(flat);
            entityEvents = Map.copyOf(ee);
            variants = Map.copyOf(va);
            individual = Map.copyOf(ind);
            WARNED.clear();
            seenGeneration = generation;
            ActionsCommon.LOGGER.info("[ans] Pack sounds: {} events, {} entities with muted engine sounds, {} silenced vanilla events, {} entities with event overrides, {} with variants, {} individual events{}", new Object[]{events.size(), mute.size(), silencedVanilla.size(), entityEvents.size(), variants.size(), individual.size(), DEBUG ? " (debug log on)" : ""});
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return;
        }
    }

    private static Map<String, Override> overrides(JsonObject o) {
        HashMap<String, Override> out = new HashMap<String, Override>();
        for (Map.Entry e : o.entrySet()) {
            boolean mute;
            if (!((JsonElement)e.getValue()).isJsonObject()) continue;
            JsonObject x = ((JsonElement)e.getValue()).getAsJsonObject();
            class_2960 id = x.has("id") && x.get("id").isJsonPrimitive() ? class_2960.method_12829((String)x.get("id").getAsString()) : null;
            float volume = x.has("volume") && x.get("volume").isJsonPrimitive() ? x.get("volume").getAsFloat() : 1.0f;
            float pMin = 1.0f;
            float pMax = 1.0f;
            JsonElement p = x.get("pitch");
            if (p != null && p.isJsonArray() && p.getAsJsonArray().size() >= 2) {
                pMin = p.getAsJsonArray().get(0).getAsFloat();
                pMax = p.getAsJsonArray().get(1).getAsFloat();
            } else if (p != null && p.isJsonPrimitive()) {
                pMin = pMax = p.getAsFloat();
            }
            boolean bl = mute = x.has("mute") && x.get("mute").getAsBoolean();
            if (id == null && !mute) continue;
            out.put((String)e.getKey(), new Override(id, volume, pMin, pMax, mute));
        }
        return Map.copyOf(out);
    }

    public static Override entityOverride(String bedrockId, class_1297 entity, String event) {
        Map<String, Override> top;
        PackSounds.ensureLoaded();
        Variants v = variants.get(bedrockId);
        if (v != null) {
            Override o;
            String key = PackSounds.variantKey(v.key(), entity);
            Map<String, Override> m = key == null ? null : v.map().get(key);
            Override override = o = m == null ? null : m.get(event);
            if (o != null) {
                return o;
            }
        }
        return (top = entityEvents.get(bedrockId)) == null ? null : top.get(event);
    }

    public static boolean hasOverride(String bedrockId, String event) {
        PackSounds.ensureLoaded();
        Map<String, Override> top = entityEvents.get(bedrockId);
        if (top != null && top.containsKey(event)) {
            return true;
        }
        Variants v = variants.get(bedrockId);
        if (v != null) {
            for (Map<String, Override> m : v.map().values()) {
                if (!m.containsKey(event)) continue;
                return true;
            }
        }
        return false;
    }

    public static Override individual(String event) {
        PackSounds.ensureLoaded();
        return individual.get(event);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String variantKey(MolangExpr key, class_1297 entity) {
        String var8;
        class_1309 living;
        MolangContext c = new MolangContext(new MolangScope());
        c.actor = entity;
        c.entity = entity instanceof class_1309 ? (living = (class_1309)entity) : null;
        c.partialTick = 1.0f;
        MolangContext previous = c.enter();
        try {
            Object v = key.value(c);
            if (v instanceof String) {
                String s;
                String string = s = (String)v;
                return string;
            }
            if (!(v instanceof Number)) {
                String string = null;
                return string;
            }
            Number n = (Number)v;
            double d = n.doubleValue();
            var8 = d == Math.rint(d) ? Long.toString((long)d) : Double.toString(d);
        }
        catch (RuntimeException var12) {
            String string = null;
            return string;
        }
        finally {
            MolangContext.restore(previous);
        }
        return var8;
    }

    public static boolean playOverride(Override o, double x, double y, double z, class_3419 source, String log) {
        if (o.id() == null) {
            return false;
        }
        class_310 mc = class_310.method_1551();
        class_5819 random = class_1113.method_43221();
        float pitch = o.pitchMin() == o.pitchMax() ? o.pitchMin() : o.pitchMin() + random.method_43057() * (o.pitchMax() - o.pitchMin());
        boolean flat = twoD.contains(o.id());
        class_1109 sound = new class_1109(o.id(), source, o.volume(), pitch, random, false, 0, flat ? class_1113.class_1114.field_5478 : class_1113.class_1114.field_5476, flat ? 0.0 : x, flat ? 0.0 : y, flat ? 0.0 : z, flat);
        mc.method_1483().method_4873((class_1113)sound);
        if (DEBUG) {
            ActionsCommon.LOGGER.info(String.format(Locale.ROOT, "[ans-sound] replace %s -> %s vol=%.2f pitch=%.2f pos=%.2f,%.2f,%.2f", log, o.id(), Float.valueOf(o.volume()), Float.valueOf(pitch), x, y, z));
        }
        return true;
    }

    static class_3419 source(String category) {
        String var1;
        return switch (var1 = category.toLowerCase(Locale.ROOT)) {
            case "player" -> class_3419.field_15248;
            case "neutral" -> class_3419.field_15254;
            case "hostile" -> class_3419.field_15251;
            case "block", "bottle" -> class_3419.field_15245;
            case "weather" -> class_3419.field_15252;
            case "music" -> class_3419.field_15253;
            case "record" -> class_3419.field_15247;
            case "ambient" -> class_3419.field_15256;
            case "ui" -> class_3419.field_61058;
            case "master" -> class_3419.field_15250;
            default -> null;
        };
    }

    public static Set<String> muted(String bundleId) {
        PackSounds.ensureLoaded();
        return mute.getOrDefault(bundleId, Set.of());
    }

    public static boolean silenced(class_2960 id) {
        PackSounds.ensureLoaded();
        return silencedVanilla.contains(id);
    }

    public static void play(class_1297 entity, float partialTick, List<String> names, String mobId, String origin) {
        if (!names.isEmpty()) {
            PackSounds.ensureLoaded();
            class_310 mc = class_310.method_1551();
            if (mc.field_1687 != null && entity.method_73183() == mc.field_1687) {
                for (String name : names) {
                    Event ev = events.get(name);
                    if (ev != null && !ev.silent() && ev.id() != null) {
                        if (entity.method_5701()) {
                            if (!DEBUG) continue;
                            ActionsCommon.LOGGER.info("[ans-sound] skip {} #{} {} ({}): entity is silent", new Object[]{mobId, entity.method_5628(), name, origin});
                            continue;
                        }
                        class_3419 src = ev.source() != null ? ev.source() : entity.method_5634();
                        class_243 pos = entity.method_30950(partialTick);
                        class_1109 sound = ev.is3d() ? new class_1109(ev.id(), src, 1.0f, 1.0f, class_1113.method_43221(), false, 0, class_1113.class_1114.field_5476, pos.field_1352, pos.field_1351, pos.field_1350, false) : new class_1109(ev.id(), src, 1.0f, 1.0f, class_1113.method_43221(), false, 0, class_1113.class_1114.field_5478, 0.0, 0.0, 0.0, true);
                        mc.method_1483().method_4873((class_1113)sound);
                        if (!DEBUG) continue;
                        ActionsCommon.LOGGER.info(String.format(Locale.ROOT, "[ans-sound] play %s #%d %s -> %s (%s)%s t=%d pos=%.2f,%.2f,%.2f", mobId, entity.method_5628(), name, ev.id(), origin, ev.is3d() ? "" : " 2D", entity.field_6012, pos.field_1352, pos.field_1351, pos.field_1350));
                        continue;
                    }
                    if (!DEBUG || !WARNED.add(name)) continue;
                    ActionsCommon.LOGGER.info("[ans-sound] {} #{}: '{}' ({}) has no playable sound", new Object[]{mobId, entity.method_5628(), name, origin});
                }
            }
        }
    }

    public record Event(class_2960 id, class_3419 source, boolean is3d, boolean silent) {
    }

    private record Variants(MolangExpr key, Map<String, Map<String, Override>> map) {
    }

    public record Override(class_2960 id, float volume, float pitchMin, float pitchMax, boolean mute) {
    }
}

