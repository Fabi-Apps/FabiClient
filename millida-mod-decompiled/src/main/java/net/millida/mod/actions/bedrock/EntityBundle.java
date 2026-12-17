/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.bedrock;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.BonePattern;
import net.millida.mod.actions.bedrock.RenderKind;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangExpr;
import net.millida.mod.actions.particle.BundleParticles;
import net.millida.mod.actions.sound.BundleSounds;
import net.minecraft.class_2960;

public final class EntityBundle {
    public final String id;
    public final class_2960 animationFile;
    public final Map<String, class_2960> geometry;
    public final Map<String, class_2960> textures;
    public final Map<String, Material> materials;
    public final Map<String, AnimationDef> animations;
    public final Map<String, ControllerDef> controllers;
    public final List<MolangExpr> initialize;
    public final List<MolangExpr> preAnimation;
    public final List<Entry> animate;
    public final MolangExpr scale;
    public final MolangExpr scaleX;
    public final MolangExpr scaleY;
    public final MolangExpr scaleZ;
    public final List<RenderControllerDef> renderControllers;
    public final Map<String, List<String>> relativeToEntity;
    public final BundleSounds sounds;
    public final BundleParticles particles;
    private final String source;

    private EntityBundle(String id, JsonObject root, String source) {
        this.id = id;
        this.source = source;
        this.animationFile = root.has("animation_file") && !root.get("animation_file").isJsonNull() ? class_2960.method_60654((String)root.get("animation_file").getAsString()) : null;
        this.geometry = this.identifiers(root.getAsJsonObject("geometry"));
        this.textures = this.identifiers(root.getAsJsonObject("textures"));
        LinkedHashMap<String, Material> mats = new LinkedHashMap<String, Material>();
        JsonObject m = root.getAsJsonObject("materials");
        if (m != null) {
            for (Map.Entry e : m.entrySet()) {
                JsonElement v = (JsonElement)e.getValue();
                if (v.isJsonObject()) {
                    JsonObject o = v.getAsJsonObject();
                    mats.put(EntityBundle.key((String)e.getKey()), new Material(EntityBundle.str(o, "bedrock", ""), RenderKind.parse(EntityBundle.str(o, "render_type", "cutout")), o.has("color_mask") && o.get("color_mask").getAsBoolean(), o.has("multi_texture") && o.get("multi_texture").getAsBoolean(), o.has("uv_anim") && o.get("uv_anim").getAsBoolean(), o.has("glint") && o.get("glint").getAsBoolean()));
                    continue;
                }
                if (!v.isJsonPrimitive()) continue;
                mats.put(EntityBundle.key((String)e.getKey()), new Material(v.getAsString(), RenderKind.CUTOUT));
            }
        }
        this.materials = Collections.unmodifiableMap(mats);
        LinkedHashMap<String, AnimationDef> anims = new LinkedHashMap<String, AnimationDef>();
        LinkedHashMap<String, ControllerDef> ctrls = new LinkedHashMap<String, ControllerDef>();
        LinkedHashMap relative = new LinkedHashMap();
        JsonObject a = root.getAsJsonObject("animations");
        if (a != null) {
            for (Map.Entry ex : a.entrySet()) {
                if (!((JsonElement)ex.getValue()).isJsonObject()) continue;
                JsonObject o = ((JsonElement)ex.getValue()).getAsJsonObject();
                String k = EntityBundle.key((String)ex.getKey());
                if (o.has("relative_to_entity") && o.get("relative_to_entity").isJsonArray()) {
                    ArrayList<String> bones = new ArrayList<String>();
                    for (JsonElement x : o.getAsJsonArray("relative_to_entity")) {
                        bones.add(x.getAsString().toLowerCase(Locale.ROOT));
                    }
                    relative.put(k, List.copyOf(bones));
                }
                if (o.has("controller")) {
                    ctrls.put(k, this.controller(k, o.getAsJsonObject("controller")));
                    continue;
                }
                if (o.has("missing") && o.get("missing").getAsBoolean()) continue;
                anims.put(k, this.animation(k, o));
            }
        }
        this.animations = Collections.unmodifiableMap(anims);
        this.controllers = Collections.unmodifiableMap(ctrls);
        this.relativeToEntity = Collections.unmodifiableMap(relative);
        this.sounds = BundleSounds.parse(root);
        this.particles = BundleParticles.parse(root);
        JsonObject scripts = root.has("scripts") ? root.getAsJsonObject("scripts") : new JsonObject();
        this.initialize = EntityBundle.scriptList(scripts.get("initialize"));
        this.preAnimation = EntityBundle.scriptList(scripts.get("pre_animation"));
        this.animate = EntityBundle.entries(scripts.get("animate"));
        this.scale = Molang.compile(scripts.get("scale"), null);
        this.scaleX = Molang.compile(scripts.get("scaleX"), null);
        this.scaleY = Molang.compile(scripts.get("scaleY"), null);
        this.scaleZ = Molang.compile(scripts.get("scaleZ"), null);
        ArrayList<RenderControllerDef> rcs = new ArrayList<RenderControllerDef>();
        JsonArray rca = root.getAsJsonArray("render_controllers");
        if (rca != null) {
            for (JsonElement exx : rca) {
                JsonObject ox;
                if (!exx.isJsonObject() || (ox = exx.getAsJsonObject()).has("missing") && ox.get("missing").getAsBoolean()) continue;
                rcs.add(this.renderController(ox));
            }
        }
        this.renderControllers = Collections.unmodifiableList(rcs);
    }

    public static EntityBundle parse(String id, JsonObject root, String source) {
        return new EntityBundle(id, root, source);
    }

    public String toString() {
        return "EntityBundle[" + this.source + "]";
    }

    private static String key(String k) {
        return k.toLowerCase(Locale.ROOT);
    }

    private static String str(JsonObject o, String k, String fallback) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : fallback;
    }

    private Map<String, class_2960> identifiers(JsonObject o) {
        LinkedHashMap<String, class_2960> out = new LinkedHashMap<String, class_2960>();
        if (o == null) {
            return out;
        }
        for (Map.Entry e : o.entrySet()) {
            if (!((JsonElement)e.getValue()).isJsonPrimitive()) continue;
            class_2960 id = class_2960.method_12829((String)((JsonElement)e.getValue()).getAsString());
            if (id != null) {
                out.put(EntityBundle.key((String)e.getKey()), id);
                continue;
            }
            this.warn("bad resource id " + String.valueOf(e.getValue()));
        }
        return Collections.unmodifiableMap(out);
    }

    private static List<MolangExpr> scriptList(JsonElement e) {
        ArrayList<MolangExpr> out = new ArrayList<MolangExpr>();
        if (e != null && !e.isJsonNull()) {
            if (e.isJsonArray()) {
                for (JsonElement s : e.getAsJsonArray()) {
                    MolangExpr x = Molang.compile(s, null);
                    if (x == null) continue;
                    out.add(x);
                }
            } else {
                MolangExpr x = Molang.compile(e, null);
                if (x != null) {
                    out.add(x);
                }
            }
            return List.copyOf(out);
        }
        return out;
    }

    private static List<Entry> entries(JsonElement e) {
        ArrayList<Entry> out = new ArrayList<Entry>();
        if (e != null && e.isJsonArray()) {
            for (JsonElement x : e.getAsJsonArray()) {
                if (x.isJsonPrimitive()) {
                    out.add(new Entry(EntityBundle.key(x.getAsString()), null));
                    continue;
                }
                if (!x.isJsonObject()) continue;
                for (Map.Entry kv : x.getAsJsonObject().entrySet()) {
                    out.add(new Entry(EntityBundle.key((String)kv.getKey()), Molang.compile((JsonElement)kv.getValue(), Molang.ONE)));
                }
            }
            return List.copyOf(out);
        }
        return out;
    }

    private AnimationDef animation(String key, JsonObject o) {
        String anim = o.has("animation") && !o.get("animation").isJsonNull() ? o.get("animation").getAsString() : null;
        Loop loop = Loop.ONCE;
        JsonElement l = o.get("loop");
        if (l != null && l.isJsonPrimitive()) {
            String s;
            loop = l.getAsJsonPrimitive().isBoolean() ? (l.getAsBoolean() ? Loop.LOOP : Loop.ONCE) : ((s = l.getAsString().toLowerCase(Locale.ROOT)).equals("hold_on_last_frame") ? Loop.HOLD : (!s.equals("true") && !s.equals("loop") ? Loop.ONCE : Loop.LOOP));
        }
        double length = Double.NaN;
        JsonElement len = o.get("animation_length");
        if (len != null && len.isJsonPrimitive() && len.getAsJsonPrimitive().isNumber()) {
            length = len.getAsDouble();
        }
        ArrayList<TimelineEvent> timeline = new ArrayList<TimelineEvent>();
        JsonObject tl = o.getAsJsonObject("timeline");
        if (tl != null) {
            for (Map.Entry e : tl.entrySet()) {
                try {
                    timeline.add(new TimelineEvent(Double.parseDouble((String)e.getKey()), EntityBundle.scriptList((JsonElement)e.getValue())));
                }
                catch (NumberFormatException var14) {
                    this.warn("animation " + key + ": bad timeline time '" + (String)e.getKey() + "'");
                }
            }
            timeline.sort((x, y) -> Double.compare(x.time(), y.time()));
        }
        boolean override = o.has("override_previous_animation") && o.get("override_previous_animation").isJsonPrimitive() && o.get("override_previous_animation").getAsBoolean();
        return new AnimationDef(key, anim, loop, length, Molang.compile(o.get("anim_time_update"), null), Molang.compile(o.get("blend_weight"), null), Molang.compile(o.get("start_delay"), null), Molang.compile(o.get("loop_delay"), null), override, List.copyOf(timeline));
    }

    private ControllerDef controller(String key, JsonObject o) {
        String initial;
        LinkedHashMap<String, State> states = new LinkedHashMap<String, State>();
        JsonObject so = o.getAsJsonObject("states");
        if (so != null) {
            for (Map.Entry e : so.entrySet()) {
                if (!((JsonElement)e.getValue()).isJsonObject()) continue;
                JsonObject s = ((JsonElement)e.getValue()).getAsJsonObject();
                ArrayList<Transition> transitions = new ArrayList<Transition>();
                JsonArray ta = s.getAsJsonArray("transitions");
                if (ta != null) {
                    for (JsonElement t : ta) {
                        if (!t.isJsonObject()) continue;
                        for (Map.Entry kv : t.getAsJsonObject().entrySet()) {
                            transitions.add(new Transition((String)kv.getKey(), Molang.compile((JsonElement)kv.getValue(), Molang.ZERO)));
                        }
                    }
                }
                states.put((String)e.getKey(), new State((String)e.getKey(), EntityBundle.entries(s.get("animations")), List.copyOf(transitions), EntityBundle.blend(s.get("blend_transition")), EntityBundle.scriptList(s.get("on_entry")), EntityBundle.scriptList(s.get("on_exit"))));
            }
        }
        if (states.isEmpty()) {
            this.warn("controller " + key + " has no states");
            states.put("default", new State("default", List.of(), List.of(), Blend.NONE, List.of(), List.of()));
        }
        if (!states.containsKey(initial = EntityBundle.str(o, "initial_state", states.containsKey("default") ? "default" : (String)states.keySet().iterator().next()))) {
            initial = (String)states.keySet().iterator().next();
        }
        return new ControllerDef(key, initial, Collections.unmodifiableMap(states));
    }

    private static Blend blend(JsonElement e) {
        if (e == null || e.isJsonNull()) {
            return Blend.NONE;
        }
        if (e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
            return new Blend(Math.max(0.0, e.getAsDouble()), null, null);
        }
        if (!e.isJsonObject()) {
            return Blend.NONE;
        }
        ArrayList<double[]> points = new ArrayList<double[]>();
        for (Map.Entry kv : e.getAsJsonObject().entrySet()) {
            try {
                points.add(new double[]{Double.parseDouble((String)kv.getKey()), ((JsonElement)kv.getValue()).getAsDouble()});
            }
            catch (RuntimeException runtimeException) {}
        }
        if (points.isEmpty()) {
            return Blend.NONE;
        }
        points.sort((x, y) -> Double.compare(x[0], y[0]));
        double[] t = new double[points.size()];
        double[] v = new double[points.size()];
        for (int i = 0; i < t.length; ++i) {
            t[i] = ((double[])points.get(i))[0];
            v[i] = ((double[])points.get(i))[1];
        }
        return new Blend(t[t.length - 1], t, v);
    }

    private RenderControllerDef renderController(JsonObject o) {
        LinkedHashMap arrays = new LinkedHashMap();
        JsonObject ao = o.getAsJsonObject("arrays");
        if (ao != null) {
            for (Map.Entry e : ao.entrySet()) {
                if (!((JsonElement)e.getValue()).isJsonArray()) continue;
                ArrayList list = new ArrayList();
                for (JsonElement x : ((JsonElement)e.getValue()).getAsJsonArray()) {
                    list.add(x.getAsString().toLowerCase(Locale.ROOT));
                }
                arrays.put(((String)e.getKey()).toLowerCase(Locale.ROOT), List.copyOf(list));
            }
        }
        ArrayList<MolangExpr> textures = new ArrayList<MolangExpr>();
        JsonElement te = o.get("textures");
        if (te != null && te.isJsonArray()) {
            for (JsonElement t : te.getAsJsonArray()) {
                textures.add(Molang.compile(t, Molang.ZERO));
            }
        } else if (te != null) {
            textures.add(Molang.compile(te, Molang.ZERO));
        }
        boolean ignoreLighting = o.has("ignore_lighting") && o.get("ignore_lighting").isJsonPrimitive() && o.get("ignore_lighting").getAsBoolean();
        return new RenderControllerDef(EntityBundle.str(o, "id", "?"), Molang.compile(o.get("condition"), null), Collections.unmodifiableMap(arrays), Molang.compile(o.get("geometry"), null), List.copyOf(textures), EntityBundle.rules(o.get("materials")), EntityBundle.rules(o.get("part_visibility")), EntityBundle.color(o.get("color")), EntityBundle.color(o.get("overlay_color")), EntityBundle.color(o.get("on_fire_color")), EntityBundle.color(o.get("is_hurt_color")), ignoreLighting, EntityBundle.uvAnim(o.get("uv_anim")));
    }

    private static UvAnim uvAnim(JsonElement e) {
        if (e != null && e.isJsonObject() && e.getAsJsonObject().has("offset") && e.getAsJsonObject().get("offset").isJsonArray()) {
            JsonArray off = e.getAsJsonObject().getAsJsonArray("offset");
            JsonElement sc = e.getAsJsonObject().get("scale");
            JsonArray scale = sc != null && sc.isJsonArray() ? sc.getAsJsonArray() : new JsonArray();
            return new UvAnim(off.size() > 0 ? Molang.compile(off.get(0), Molang.ZERO) : Molang.ZERO, off.size() > 1 ? Molang.compile(off.get(1), Molang.ZERO) : Molang.ZERO, scale.size() > 0 ? Molang.compile(scale.get(0), Molang.ONE) : Molang.ONE, scale.size() > 1 ? Molang.compile(scale.get(1), Molang.ONE) : Molang.ONE);
        }
        return null;
    }

    private static List<Rule> rules(JsonElement e) {
        ArrayList<Rule> out = new ArrayList<Rule>();
        if (e != null && e.isJsonArray()) {
            for (JsonElement x : e.getAsJsonArray()) {
                if (x.isJsonArray() && x.getAsJsonArray().size() == 2) {
                    JsonArray p = x.getAsJsonArray();
                    out.add(new Rule(new BonePattern(p.get(0).getAsString()), Molang.compile(p.get(1), Molang.ZERO)));
                    continue;
                }
                if (!x.isJsonObject()) continue;
                for (Map.Entry kv : x.getAsJsonObject().entrySet()) {
                    out.add(new Rule(new BonePattern((String)kv.getKey()), Molang.compile((JsonElement)kv.getValue(), Molang.ZERO)));
                }
            }
            return List.copyOf(out);
        }
        return out;
    }

    private static Color color(JsonElement e) {
        if (e != null && e.isJsonObject()) {
            JsonObject o = e.getAsJsonObject();
            return new Color(Molang.compile(o.get("r"), Molang.ZERO), Molang.compile(o.get("g"), Molang.ZERO), Molang.compile(o.get("b"), Molang.ZERO), Molang.compile(o.get("a"), Molang.ONE));
        }
        return null;
    }

    private void warn(String message) {
        ActionsCommon.LOGGER.warn("[ans] {}: {}", (Object)this.source, (Object)message);
    }

    public record Material(String bedrock, RenderKind kind, boolean colorMask, boolean multiTexture, boolean uvAnim, boolean glint) {
        public Material(String bedrock, RenderKind kind, boolean colorMask, boolean multiTexture, boolean uvAnim) {
            this(bedrock, kind, colorMask, multiTexture, uvAnim, false);
        }

        public Material(String bedrock, RenderKind kind) {
            this(bedrock, kind, false, false);
        }

        public Material(String bedrock, RenderKind kind, boolean colorMask, boolean multiTexture) {
            this(bedrock, kind, colorMask, multiTexture, false);
        }
    }

    public record ControllerDef(String key, String initialState, Map<String, State> states) {
    }

    public record AnimationDef(String key, String animation, Loop loop, double length, MolangExpr animTimeUpdate, MolangExpr blendWeight, MolangExpr startDelay, MolangExpr loopDelay, boolean overridePrevious, List<TimelineEvent> timeline) {
    }

    public record RenderControllerDef(String id, MolangExpr condition, Map<String, List<String>> arrays, MolangExpr geometry, List<MolangExpr> textures, List<Rule> materials, List<Rule> partVisibility, Color color, Color overlayColor, Color onFireColor, Color isHurtColor, boolean ignoreLighting, UvAnim uvAnim) {
    }

    public record Entry(String ref, MolangExpr weight) {
    }

    public static enum Loop {
        ONCE,
        LOOP,
        HOLD;

    }

    public record TimelineEvent(double time, List<MolangExpr> scripts) {
    }

    public record Transition(String target, MolangExpr condition) {
    }

    public record State(String name, List<Entry> animations, List<Transition> transitions, Blend blend, List<MolangExpr> onEntry, List<MolangExpr> onExit) {
    }

    public record Blend(double seconds, double[] curveTimes, double[] curveValues) {
        static final Blend NONE = new Blend(0.0, null, null);

        public double outgoing(double t) {
            if (this.curveTimes != null && this.curveValues != null) {
                if (t <= this.curveTimes[0]) {
                    return this.curveValues[0];
                }
                for (int i = 1; i < this.curveTimes.length; ++i) {
                    if (!(t <= this.curveTimes[i])) continue;
                    double t1 = this.curveTimes[i];
                    double t0 = this.curveTimes[i - 1];
                    double f = t1 == t0 ? 1.0 : (t - t0) / (t1 - t0);
                    return this.curveValues[i - 1] + (this.curveValues[i] - this.curveValues[i - 1]) * f;
                }
                return this.curveValues[this.curveValues.length - 1];
            }
            return this.seconds <= 0.0 ? 0.0 : Math.max(0.0, 1.0 - t / this.seconds);
        }
    }

    public record Color(MolangExpr r, MolangExpr g, MolangExpr b, MolangExpr a) {
    }

    public record UvAnim(MolangExpr offsetU, MolangExpr offsetV, MolangExpr scaleU, MolangExpr scaleV) {
        public UvAnim(MolangExpr offsetU, MolangExpr offsetV) {
            this(offsetU, offsetV, Molang.ONE, Molang.ONE);
        }
    }

    public record Rule(BonePattern pattern, MolangExpr expr) {
    }
}

