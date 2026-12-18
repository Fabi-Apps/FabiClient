/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.particle;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.mod.actions.molang.Molang;
import net.millida.mod.actions.molang.MolangExpr;
import net.millida.mod.actions.molang.MolangVars;
import net.minecraft.class_2960;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class ParticleDef {
    static final Set<String> SUPPORTED = Set.of("minecraft:emitter_initialization", "minecraft:emitter_local_space", "minecraft:emitter_rate_instant", "minecraft:emitter_rate_steady", "minecraft:emitter_rate_manual", "minecraft:emitter_lifetime_once", "minecraft:emitter_lifetime_looping", "minecraft:emitter_lifetime_expression", "minecraft:emitter_lifetime_events", "minecraft:emitter_shape_point", "minecraft:emitter_shape_sphere", "minecraft:emitter_shape_box", "minecraft:emitter_shape_disc", "minecraft:emitter_shape_custom", "minecraft:emitter_shape_entity_aabb", "minecraft:particle_initial_speed", "minecraft:particle_initial_spin", "minecraft:particle_initialization", "minecraft:particle_lifetime_expression", "minecraft:particle_lifetime_events", "minecraft:particle_expire_if_in_blocks", "minecraft:particle_expire_if_not_in_blocks", "minecraft:particle_kill_plane", "minecraft:particle_motion_dynamic", "minecraft:particle_motion_parametric", "minecraft:particle_motion_collision", "minecraft:particle_appearance_billboard", "minecraft:particle_appearance_tinting", "minecraft:particle_appearance_lighting");
    public final String id;
    public final class_2960 texture;
    public final Render render;
    public final List<String> unsupported;
    final List<Curve> curves;
    final MolangExpr creation;
    final MolangExpr emitterPerUpdate;
    final boolean localPosition;
    final boolean localRotation;
    final boolean localVelocity;
    final Rate rate;
    final MolangExpr numParticles;
    final MolangExpr spawnRate;
    final MolangExpr maxParticles;
    final Life life;
    final MolangExpr activeTime;
    final MolangExpr sleepTime;
    final MolangExpr activation;
    final MolangExpr expiration;
    final List<String> emitterCreationEvents;
    final List<String> emitterExpirationEvents;
    final List<TimedEvents> emitterTimeline;
    final Shape shape;
    final MolangExpr[] offset;
    final MolangExpr radius;
    final MolangExpr[] halfDims;
    final boolean surfaceOnly;
    final MolangExpr[] planeNormal;
    final int directionMode;
    final MolangExpr[] direction;
    final MolangExpr speedScalar;
    final MolangExpr[] speedVector;
    final MolangExpr spinRotation;
    final MolangExpr spinRate;
    final MolangExpr particlePerUpdate;
    final MolangExpr particlePerRender;
    final MolangExpr maxLifetime;
    final MolangExpr particleExpiration;
    final List<String> particleCreationEvents;
    final List<String> particleExpirationEvents;
    final List<TimedEvents> particleTimeline;
    final Set<String> expireInBlocks;
    final Set<String> expireNotInBlocks;
    final double[] killPlane;
    final boolean dynamic;
    final MolangExpr[] linearAcceleration;
    final MolangExpr linearDrag;
    final MolangExpr rotationAcceleration;
    final MolangExpr rotationDrag;
    final MolangExpr[] parametricPosition;
    final MolangExpr[] parametricDirection;
    final MolangExpr parametricRotation;
    final boolean collision;
    final MolangExpr collisionEnabled;
    final double collisionDrag;
    final double restitution;
    final double collisionRadius;
    final boolean expireOnContact;
    final List<String> collisionEvents;
    final double[] collisionEventMinSpeed;
    final boolean visible;
    final MolangExpr[] size;
    final Facing facing;
    final boolean customDirection;
    final double minSpeedThreshold;
    final MolangExpr[] customDirectionExpr;
    final double texWidth;
    final double texHeight;
    final MolangExpr[] uv;
    final MolangExpr[] uvSize;
    final Flipbook flipbook;
    final MolangExpr[] color;
    final Gradient gradient;
    final boolean lit;
    final Map<String, Event> events;
    private static final Pattern TEMP = Pattern.compile("(?i)\\b(?:t|temp)\\.([a-z_][a-z0-9_.]*)");

    ParticleDef(String id, JsonObject root) {
        JsonObject fb;
        MolangExpr[] molangExprArray;
        JsonElement sz;
        String renderName;
        this.id = id;
        String tex = ParticleDef.str(root, "texture");
        this.texture = tex == null ? null : class_2960.method_12829((String)tex);
        this.render = switch (renderName = String.valueOf(ParticleDef.str(root, "render"))) {
            case "blend" -> Render.BLEND;
            case "opaque" -> Render.OPAQUE;
            case "add" -> Render.ADD;
            default -> Render.ALPHA;
        };
        JsonObject c = root.has("components") && root.get("components").isJsonObject() ? root.getAsJsonObject("components") : new JsonObject();
        ArrayList<String> unknown = new ArrayList<String>();
        for (Object k : c.keySet()) {
            if (SUPPORTED.contains(k)) continue;
            unknown.add((String)k);
        }
        this.unsupported = List.copyOf(unknown);
        ArrayList<Curve> curves = new ArrayList<Curve>();
        if (root.has("curves") && root.get("curves").isJsonObject()) {
            for (Map.Entry e : root.getAsJsonObject("curves").entrySet()) {
                if (!((JsonElement)e.getValue()).isJsonObject()) continue;
                JsonObject o = ((JsonElement)e.getValue()).getAsJsonObject();
                String name = ((String)e.getKey()).toLowerCase(Locale.ROOT);
                name = name.startsWith("variable.") ? name.substring(9) : (name.startsWith("v.") ? name.substring(2) : name);
                JsonElement nodes = o.get("nodes");
                MolangExpr[] n = nodes != null && nodes.isJsonArray() ? ParticleDef.exprs(nodes.getAsJsonArray()) : new MolangExpr[]{};
                curves.add(new Curve(MolangVars.id(name), String.valueOf(ParticleDef.str(o, "type")).toLowerCase(Locale.ROOT), ParticleDef.expr(o.get("input"), Molang.ZERO), ParticleDef.expr(o.get("horizontal_range"), Molang.ONE), n));
            }
        }
        this.curves = List.copyOf(curves);
        JsonObject init = ParticleDef.obj(c, "minecraft:emitter_initialization");
        this.creation = init == null ? null : ParticleDef.expr(init.get("creation_expression"), null);
        this.emitterPerUpdate = init == null ? null : ParticleDef.expr(init.get("per_update_expression"), null);
        JsonObject local = ParticleDef.obj(c, "minecraft:emitter_local_space");
        this.localPosition = local != null && ParticleDef.bool(local.get("position"));
        this.localRotation = local != null && ParticleDef.bool(local.get("rotation"));
        this.localVelocity = local != null && ParticleDef.bool(local.get("velocity"));
        JsonObject inst = ParticleDef.obj(c, "minecraft:emitter_rate_instant");
        JsonObject steady = ParticleDef.obj(c, "minecraft:emitter_rate_steady");
        JsonObject manual = ParticleDef.obj(c, "minecraft:emitter_rate_manual");
        if (steady != null) {
            this.rate = Rate.STEADY;
            this.spawnRate = ParticleDef.expr(steady.get("spawn_rate"), Molang.ONE);
            this.maxParticles = ParticleDef.expr(steady.get("max_particles"), MolangExpr.constant(50.0));
            this.numParticles = Molang.ZERO;
        } else if (inst != null) {
            this.rate = Rate.INSTANT;
            this.numParticles = ParticleDef.expr(inst.get("num_particles"), MolangExpr.constant(10.0));
            this.spawnRate = Molang.ZERO;
            this.maxParticles = MolangExpr.constant(1.0E9);
        } else {
            this.rate = Rate.MANUAL;
            this.maxParticles = manual == null ? MolangExpr.constant(50.0) : ParticleDef.expr(manual.get("max_particles"), MolangExpr.constant(50.0));
            this.numParticles = Molang.ZERO;
            this.spawnRate = Molang.ZERO;
        }
        JsonObject once = ParticleDef.obj(c, "minecraft:emitter_lifetime_once");
        JsonObject loop = ParticleDef.obj(c, "minecraft:emitter_lifetime_looping");
        JsonObject lex = ParticleDef.obj(c, "minecraft:emitter_lifetime_expression");
        if (loop != null) {
            this.life = Life.LOOPING;
            this.activeTime = ParticleDef.expr(loop.get("active_time"), Molang.ONE);
            this.sleepTime = ParticleDef.expr(loop.get("sleep_time"), Molang.ZERO);
            this.activation = Molang.ONE;
            this.expiration = Molang.ZERO;
        } else if (lex != null) {
            this.life = Life.EXPRESSION;
            this.activation = ParticleDef.expr(lex.get("activation_expression"), Molang.ONE);
            this.expiration = ParticleDef.expr(lex.get("expiration_expression"), Molang.ZERO);
            this.activeTime = Molang.ZERO;
            this.sleepTime = Molang.ZERO;
        } else {
            this.life = Life.ONCE;
            this.activeTime = once == null ? MolangExpr.constant(10.0) : ParticleDef.expr(once.get("active_time"), MolangExpr.constant(10.0));
            this.sleepTime = Molang.ZERO;
            this.activation = Molang.ONE;
            this.expiration = Molang.ZERO;
        }
        JsonObject lev = ParticleDef.obj(c, "minecraft:emitter_lifetime_events");
        this.emitterCreationEvents = ParticleDef.names(lev == null ? null : lev.get("creation_event"));
        this.emitterExpirationEvents = ParticleDef.names(lev == null ? null : lev.get("expiration_event"));
        this.emitterTimeline = ParticleDef.timeline(lev == null ? null : lev.get("timeline"));
        Shape shape = Shape.POINT;
        JsonObject s = ParticleDef.obj(c, "minecraft:emitter_shape_point");
        if (s == null && (s = ParticleDef.obj(c, "minecraft:emitter_shape_sphere")) != null) {
            shape = Shape.SPHERE;
        } else if (s == null && (s = ParticleDef.obj(c, "minecraft:emitter_shape_box")) != null) {
            shape = Shape.BOX;
        } else if (s == null && (s = ParticleDef.obj(c, "minecraft:emitter_shape_disc")) != null) {
            shape = Shape.DISC;
        } else if (s == null && (s = ParticleDef.obj(c, "minecraft:emitter_shape_custom")) != null) {
            shape = Shape.CUSTOM;
        } else if (s == null && (s = ParticleDef.obj(c, "minecraft:emitter_shape_entity_aabb")) != null) {
            shape = Shape.ENTITY_AABB;
        }
        if (s == null) {
            s = new JsonObject();
        }
        this.shape = shape;
        this.offset = ParticleDef.vec(s.get("offset"), Molang.ZERO);
        this.radius = ParticleDef.expr(s.get("radius"), Molang.ONE);
        this.halfDims = ParticleDef.vec(s.get("half_dimensions"), Molang.ZERO);
        this.surfaceOnly = ParticleDef.bool(s.get("surface_only"));
        JsonElement pn = s.get("plane_normal");
        if (pn != null && pn.isJsonPrimitive() && pn.getAsJsonPrimitive().isString()) {
            String axis = pn.getAsString().toLowerCase(Locale.ROOT);
            this.planeNormal = new MolangExpr[]{axis.equals("x") ? Molang.ONE : Molang.ZERO, axis.equals("y") ? Molang.ONE : Molang.ZERO, axis.equals("z") ? Molang.ONE : Molang.ZERO};
        } else {
            this.planeNormal = pn != null && pn.isJsonArray() ? ParticleDef.vec(pn, Molang.ZERO) : null;
        }
        JsonElement dir = s.get("direction");
        if (dir != null && dir.isJsonArray()) {
            this.directionMode = 2;
            this.direction = ParticleDef.vec(dir, Molang.ZERO);
        } else {
            MolangExpr[] molangExprArray2;
            int n = dir != null && dir.isJsonPrimitive() && dir.getAsString().equalsIgnoreCase("inwards") ? 1 : (this.directionMode = shape != Shape.POINT && shape != Shape.CUSTOM ? 0 : 2);
            if (this.directionMode == 2) {
                MolangExpr[] molangExprArray3 = new MolangExpr[3];
                molangExprArray3[0] = Molang.ZERO;
                molangExprArray3[1] = Molang.ZERO;
                molangExprArray2 = molangExprArray3;
                molangExprArray3[2] = Molang.ZERO;
            } else {
                molangExprArray2 = null;
            }
            this.direction = molangExprArray2;
        }
        JsonElement sp = c.get("minecraft:particle_initial_speed");
        if (sp != null && sp.isJsonArray()) {
            this.speedVector = ParticleDef.vec(sp, Molang.ZERO);
            this.speedScalar = null;
        } else {
            this.speedVector = null;
            this.speedScalar = ParticleDef.expr(sp, Molang.ZERO);
        }
        JsonObject spin = ParticleDef.obj(c, "minecraft:particle_initial_spin");
        this.spinRotation = spin == null ? Molang.ZERO : ParticleDef.expr(spin.get("rotation"), Molang.ZERO);
        this.spinRate = spin == null ? Molang.ZERO : ParticleDef.expr(spin.get("rotation_rate"), Molang.ZERO);
        JsonObject pinit = ParticleDef.obj(c, "minecraft:particle_initialization");
        this.particlePerUpdate = pinit == null ? null : ParticleDef.expr(pinit.get("per_update_expression"), null);
        this.particlePerRender = pinit == null ? null : ParticleDef.expr(pinit.get("per_render_expression"), null);
        JsonObject plife = ParticleDef.obj(c, "minecraft:particle_lifetime_expression");
        this.maxLifetime = plife == null ? MolangExpr.constant(1.0) : ParticleDef.expr(plife.get("max_lifetime"), plife.has("expiration_expression") ? null : MolangExpr.constant(1.0));
        this.particleExpiration = plife == null ? null : ParticleDef.expr(plife.get("expiration_expression"), null);
        JsonObject pev = ParticleDef.obj(c, "minecraft:particle_lifetime_events");
        this.particleCreationEvents = ParticleDef.names(pev == null ? null : pev.get("creation_event"));
        this.particleExpirationEvents = ParticleDef.names(pev == null ? null : pev.get("expiration_event"));
        this.particleTimeline = ParticleDef.timeline(pev == null ? null : pev.get("timeline"));
        this.expireInBlocks = ParticleDef.blocks(c.get("minecraft:particle_expire_if_in_blocks"));
        this.expireNotInBlocks = ParticleDef.blocks(c.get("minecraft:particle_expire_if_not_in_blocks"));
        JsonElement kp = c.get("minecraft:particle_kill_plane");
        if (kp != null && kp.isJsonArray() && kp.getAsJsonArray().size() == 4) {
            double[] plane = new double[4];
            for (int i = 0; i < 4; ++i) {
                plane[i] = kp.getAsJsonArray().get(i).getAsDouble();
            }
            this.killPlane = plane;
        } else {
            this.killPlane = null;
        }
        JsonObject dyn = ParticleDef.obj(c, "minecraft:particle_motion_dynamic");
        this.dynamic = dyn != null;
        this.linearAcceleration = ParticleDef.vec(dyn == null ? null : dyn.get("linear_acceleration"), Molang.ZERO);
        this.linearDrag = dyn == null ? Molang.ZERO : ParticleDef.expr(dyn.get("linear_drag_coefficient"), Molang.ZERO);
        this.rotationAcceleration = dyn == null ? Molang.ZERO : ParticleDef.expr(dyn.get("rotation_acceleration"), Molang.ZERO);
        this.rotationDrag = dyn == null ? Molang.ZERO : ParticleDef.expr(dyn.get("rotation_drag_coefficient"), Molang.ZERO);
        JsonObject par = ParticleDef.obj(c, "minecraft:particle_motion_parametric");
        this.parametricPosition = par != null && par.has("relative_position") ? ParticleDef.vec(par.get("relative_position"), Molang.ZERO) : null;
        this.parametricDirection = par != null && par.has("direction") ? ParticleDef.vec(par.get("direction"), Molang.ZERO) : null;
        this.parametricRotation = par == null ? null : ParticleDef.expr(par.get("rotation"), null);
        JsonObject col = ParticleDef.obj(c, "minecraft:particle_motion_collision");
        this.collision = col != null;
        this.collisionEnabled = col == null ? Molang.ZERO : ParticleDef.expr(col.get("enabled"), Molang.ONE);
        this.collisionDrag = col == null ? 0.0 : ParticleDef.num(col.get("collision_drag"), 0.0);
        this.restitution = col == null ? 0.0 : ParticleDef.num(col.get("coefficient_of_restitution"), 0.0);
        this.collisionRadius = col == null ? 0.0 : ParticleDef.num(col.get("collision_radius"), 0.0);
        this.expireOnContact = col != null && ParticleDef.bool(col.get("expire_on_contact"));
        ArrayList<String> cev = new ArrayList<String>();
        ArrayList<Double> cmin = new ArrayList<Double>();
        if (col != null && col.get("events") != null) {
            JsonArray arr;
            JsonElement ev = col.get("events");
            JsonArray jsonArray = arr = ev.isJsonArray() ? ev.getAsJsonArray() : new JsonArray();
            if (ev.isJsonObject()) {
                arr.add(ev);
            }
            for (JsonElement x : arr) {
                String n;
                if (!x.isJsonObject() || (n = ParticleDef.str(x.getAsJsonObject(), "event")) == null) continue;
                cev.add(n);
                cmin.add(ParticleDef.num(x.getAsJsonObject().get("min_speed"), 2.0));
            }
        }
        this.collisionEvents = List.copyOf(cev);
        this.collisionEventMinSpeed = cmin.stream().mapToDouble(Double::doubleValue).toArray();
        JsonObject bb = ParticleDef.obj(c, "minecraft:particle_appearance_billboard");
        boolean bl = this.visible = bb != null;
        if (bb == null) {
            bb = new JsonObject();
        }
        if ((sz = bb.get("size")) != null && sz.isJsonArray()) {
            molangExprArray = ParticleDef.vec2(sz, Molang.ZERO);
        } else {
            MolangExpr[] molangExprArray4 = new MolangExpr[2];
            molangExprArray4[0] = MolangExpr.constant(0.1);
            molangExprArray = molangExprArray4;
            molangExprArray4[1] = MolangExpr.constant(0.1);
        }
        this.size = molangExprArray;
        this.facing = ParticleDef.facing(ParticleDef.str(bb, "facing_camera_mode"));
        JsonObject dircomp = ParticleDef.obj(bb, "direction");
        this.customDirection = dircomp != null && "custom".equalsIgnoreCase(ParticleDef.str(dircomp, "mode"));
        this.minSpeedThreshold = dircomp == null ? 0.01 : ParticleDef.num(dircomp.get("min_speed_threshold"), 0.01);
        this.customDirectionExpr = dircomp != null && dircomp.has("custom_direction") ? ParticleDef.vec(dircomp.get("custom_direction"), Molang.ZERO) : null;
        JsonObject uvo = ParticleDef.obj(bb, "uv");
        this.texWidth = uvo == null ? 1.0 : ParticleDef.num(uvo.get("texture_width"), 1.0);
        this.texHeight = uvo == null ? 1.0 : ParticleDef.num(uvo.get("texture_height"), 1.0);
        JsonObject jsonObject = fb = uvo == null ? null : ParticleDef.obj(uvo, "flipbook");
        if (fb != null) {
            this.flipbook = new Flipbook(ParticleDef.vec2(fb.get("base_UV"), Molang.ZERO), ParticleDef.vec2(fb.get("size_UV"), Molang.ZERO), ParticleDef.vec2(fb.get("step_UV"), Molang.ZERO), ParticleDef.expr(fb.get("frames_per_second"), Molang.ONE), ParticleDef.expr(fb.get("max_frame"), Molang.ONE), ParticleDef.bool(fb.get("stretch_to_lifetime")), ParticleDef.bool(fb.get("loop")));
            this.uv = null;
            this.uvSize = null;
        } else {
            this.flipbook = null;
            this.uv = uvo != null && uvo.has("uv") ? ParticleDef.vec2(uvo.get("uv"), Molang.ZERO) : null;
            this.uvSize = uvo != null && uvo.has("uv_size") ? ParticleDef.vec2(uvo.get("uv_size"), Molang.ZERO) : null;
        }
        JsonObject tint = ParticleDef.obj(c, "minecraft:particle_appearance_tinting");
        JsonElement colour = tint == null ? null : tint.get("color");
        MolangExpr[] color = null;
        Gradient gradient = null;
        if (colour != null && colour.isJsonArray()) {
            JsonArray a = colour.getAsJsonArray();
            color = new MolangExpr[]{ParticleDef.expr(ParticleDef.at(a, 0), Molang.ONE), ParticleDef.expr(ParticleDef.at(a, 1), Molang.ONE), ParticleDef.expr(ParticleDef.at(a, 2), Molang.ONE), ParticleDef.expr(ParticleDef.at(a, 3), Molang.ONE)};
        } else if (colour != null && colour.isJsonPrimitive() && colour.getAsString().startsWith("#")) {
            float[] f = ParticleDef.hex(colour.getAsString());
            color = new MolangExpr[]{MolangExpr.constant(f[0]), MolangExpr.constant(f[1]), MolangExpr.constant(f[2]), MolangExpr.constant(f[3])};
        } else if (colour != null && colour.isJsonObject()) {
            JsonObject g = colour.getAsJsonObject();
            JsonElement gr = g.get("gradient");
            ArrayList<double[]> keys = new ArrayList<double[]>();
            ArrayList<float[]> cols = new ArrayList<float[]>();
            if (gr != null && gr.isJsonObject()) {
                for (Map.Entry ex : gr.getAsJsonObject().entrySet()) {
                    try {
                        keys.add(new double[]{Double.parseDouble((String)ex.getKey()), keys.size()});
                        cols.add(ParticleDef.colorValue((JsonElement)ex.getValue()));
                    }
                    catch (NumberFormatException numberFormatException) {}
                }
            } else if (gr != null && gr.isJsonArray()) {
                JsonArray a = gr.getAsJsonArray();
                for (int i = 0; i < a.size(); ++i) {
                    keys.add(new double[]{a.size() == 1 ? 0.0 : (double)i / (double)(a.size() - 1), i});
                    cols.add(ParticleDef.colorValue(a.get(i)));
                }
            }
            keys.sort((xx, y) -> Double.compare(xx[0], y[0]));
            double[] kx = new double[keys.size()];
            float[][] cc = new float[keys.size()][];
            for (int i = 0; i < kx.length; ++i) {
                kx[i] = ((double[])keys.get(i))[0];
                cc[i] = (float[])cols.get((int)((double[])keys.get(i))[1]);
            }
            if (kx.length > 0) {
                gradient = new Gradient(ParticleDef.expr(g.get("interpolant"), Molang.ZERO), kx, cc);
            }
        }
        this.color = color;
        this.gradient = gradient;
        this.lit = c.has("minecraft:particle_appearance_lighting");
        LinkedHashMap<String, Event> events = new LinkedHashMap<String, Event>();
        if (root.has("events") && root.get("events").isJsonObject()) {
            for (Map.Entry ex : root.getAsJsonObject("events").entrySet()) {
                events.put((String)ex.getKey(), ParticleDef.event((JsonElement)ex.getValue()));
            }
        }
        this.events = events;
    }

    public List<String> unsupported() {
        return this.unsupported;
    }

    private static String str(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : null;
    }

    private static JsonObject obj(JsonObject o, String k) {
        JsonElement e = o.get(k);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : null;
    }

    private static boolean bool(JsonElement e) {
        if (e == null || !e.isJsonPrimitive()) {
            return false;
        }
        if (e.getAsJsonPrimitive().isBoolean()) {
            return e.getAsBoolean();
        }
        return e.getAsJsonPrimitive().isNumber() ? e.getAsDouble() != 0.0 : "true".equalsIgnoreCase(e.getAsString());
    }

    private static double num(JsonElement e, double fallback) {
        if (e != null && e.isJsonPrimitive()) {
            try {
                return e.getAsDouble();
            }
            catch (RuntimeException var5) {
                MolangExpr x = Molang.compile(e, null);
                return x != null && x.isConstant() ? x.constantValue() : fallback;
            }
        }
        return fallback;
    }

    private static JsonElement at(JsonArray a, int i) {
        return i < a.size() ? a.get(i) : null;
    }

    static MolangExpr expr(JsonElement e, MolangExpr fallback) {
        MolangExpr x = Molang.compile(e, fallback);
        return x == null ? fallback : x;
    }

    private static MolangExpr[] exprs(JsonArray a) {
        MolangExpr[] out = new MolangExpr[a.size()];
        for (int i = 0; i < out.length; ++i) {
            out[i] = ParticleDef.expr(a.get(i), Molang.ZERO);
        }
        return out;
    }

    private static MolangExpr[] vec(JsonElement e, MolangExpr fill) {
        MolangExpr[] out = new MolangExpr[]{fill, fill, fill};
        if (e != null && e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            for (int i = 0; i < 3 && i < a.size(); ++i) {
                out[i] = ParticleDef.expr(a.get(i), fill);
            }
        } else if (e != null && e.isJsonPrimitive()) {
            Arrays.fill(out, ParticleDef.expr(e, fill));
        }
        return out;
    }

    private static MolangExpr[] vec2(JsonElement e, MolangExpr fill) {
        MolangExpr[] out = new MolangExpr[]{fill, fill};
        if (e != null && e.isJsonArray()) {
            JsonArray a = e.getAsJsonArray();
            for (int i = 0; i < 2 && i < a.size(); ++i) {
                out[i] = ParticleDef.expr(a.get(i), fill);
            }
        }
        return out;
    }

    private static List<String> names(JsonElement e) {
        if (e != null && !e.isJsonNull()) {
            ArrayList<String> out = new ArrayList<String>();
            if (e.isJsonArray()) {
                for (JsonElement x : e.getAsJsonArray()) {
                    if (!x.isJsonPrimitive()) continue;
                    out.add(x.getAsString());
                }
            } else if (e.isJsonPrimitive()) {
                out.add(e.getAsString());
            }
            return List.copyOf(out);
        }
        return List.of();
    }

    private static List<TimedEvents> timeline(JsonElement e) {
        if (e != null && e.isJsonObject()) {
            ArrayList<TimedEvents> out = new ArrayList<TimedEvents>();
            for (Map.Entry kv : e.getAsJsonObject().entrySet()) {
                try {
                    out.add(new TimedEvents(Double.parseDouble((String)kv.getKey()), ParticleDef.names((JsonElement)kv.getValue())));
                }
                catch (NumberFormatException numberFormatException) {}
            }
            out.sort((a, b) -> Double.compare(a.time(), b.time()));
            return List.copyOf(out);
        }
        return List.of();
    }

    private static Set<String> blocks(JsonElement e) {
        if (e != null && e.isJsonArray()) {
            TreeSet<String> out = new TreeSet<String>();
            for (JsonElement x : e.getAsJsonArray()) {
                Object id = x.isJsonPrimitive() ? x.getAsString() : (x.isJsonObject() ? ParticleDef.str(x.getAsJsonObject(), "name") : null);
                if (id == null) continue;
                if (!((String)(id = ((String)id).toLowerCase(Locale.ROOT))).contains(":")) {
                    id = "minecraft:" + (String)id;
                }
                if (((String)id).equals("minecraft:flowing_water")) {
                    id = "minecraft:water";
                }
                if (((String)id).equals("minecraft:flowing_lava")) {
                    id = "minecraft:lava";
                }
                out.add((String)id);
            }
            return out;
        }
        return null;
    }

    private static Facing facing(String s) {
        if (s == null) {
            return Facing.ROTATE_XYZ;
        }
        try {
            return Facing.valueOf(s.toUpperCase(Locale.ROOT));
        }
        catch (IllegalArgumentException var2) {
            return Facing.ROTATE_XYZ;
        }
    }

    private static float[] colorValue(JsonElement e) {
        if (e.isJsonPrimitive()) {
            return ParticleDef.hex(e.getAsString());
        }
        if (!e.isJsonArray()) {
            return new float[]{1.0f, 1.0f, 1.0f, 1.0f};
        }
        JsonArray a = e.getAsJsonArray();
        float[] f = new float[]{1.0f, 1.0f, 1.0f, 1.0f};
        for (int i = 0; i < 4 && i < a.size(); ++i) {
            f[i] = (float)ParticleDef.num(a.get(i), 1.0);
        }
        return f;
    }

    static float[] hex(String s) {
        String h = s.startsWith("#") ? s.substring(1) : s;
        try {
            float[] fArray;
            long v = Long.parseLong(h, 16);
            if (h.length() <= 6) {
                float[] fArray2 = new float[4];
                fArray2[0] = (float)(v >> 16 & 0xFFL) / 255.0f;
                fArray2[1] = (float)(v >> 8 & 0xFFL) / 255.0f;
                fArray2[2] = (float)(v & 0xFFL) / 255.0f;
                fArray = fArray2;
                fArray2[3] = 1.0f;
            } else {
                float[] fArray3 = new float[4];
                fArray3[0] = (float)(v >> 16 & 0xFFL) / 255.0f;
                fArray3[1] = (float)(v >> 8 & 0xFFL) / 255.0f;
                fArray3[2] = (float)(v & 0xFFL) / 255.0f;
                fArray = fArray3;
                fArray3[3] = (float)(v >> 24 & 0xFFL) / 255.0f;
            }
            return fArray;
        }
        catch (NumberFormatException var4) {
            return new float[]{1.0f, 1.0f, 1.0f, 1.0f};
        }
    }

    private static Event event(JsonElement e) {
        JsonObject se;
        if (!e.isJsonObject()) {
            return new Event(List.of(), List.of(), new double[0], null, null, null, new int[0], new int[0], null, null);
        }
        JsonObject o = e.getAsJsonObject();
        ArrayList<Event> seq = new ArrayList<Event>();
        if (o.has("sequence") && o.get("sequence").isJsonArray()) {
            for (JsonElement x : o.getAsJsonArray("sequence")) {
                seq.add(ParticleDef.event(x));
            }
        }
        ArrayList<Event> rnd = new ArrayList<Event>();
        ArrayList<Double> w = new ArrayList<Double>();
        if (o.has("randomize") && o.get("randomize").isJsonArray()) {
            for (JsonElement x : o.getAsJsonArray("randomize")) {
                rnd.add(ParticleDef.event(x));
                w.add(x.isJsonObject() ? ParticleDef.num(x.getAsJsonObject().get("weight"), 1.0) : 1.0);
            }
        }
        String effect = null;
        String type = null;
        String sound = null;
        MolangExpr pre = null;
        int[] slots = new int[]{};
        int[] targets = new int[]{};
        JsonObject pe = ParticleDef.obj(o, "particle_effect");
        if (pe != null) {
            effect = ParticleDef.str(pe, "effect");
            type = String.valueOf(ParticleDef.str(pe, "type")).toLowerCase(Locale.ROOT);
            String src = ParticleDef.str(pe, "pre_effect_expression");
            if (src != null && !src.isBlank()) {
                Matcher m = TEMP.matcher(src);
                TreeSet<String> temps = new TreeSet<String>();
                StringBuilder sb = new StringBuilder();
                while (m.find()) {
                    String n = m.group(1).toLowerCase(Locale.ROOT);
                    temps.add(n);
                    m.appendReplacement(sb, Matcher.quoteReplacement("v.__evt_" + n));
                }
                m.appendTail(sb);
                pre = Molang.compile(sb.toString());
                slots = new int[temps.size()];
                targets = new int[temps.size()];
                int i = 0;
                for (String n : temps) {
                    slots[i] = MolangVars.id(n);
                    targets[i] = MolangVars.id("__evt_" + n);
                    ++i;
                }
            }
        }
        if ((se = ParticleDef.obj(o, "sound_effect")) != null) {
            sound = ParticleDef.str(se, "event_name");
        }
        MolangExpr ex = ParticleDef.expr(o.get("expression"), null);
        return new Event(List.copyOf(seq), List.copyOf(rnd), w.stream().mapToDouble(Double::doubleValue).toArray(), effect, type, pre, slots, targets, sound, ex);
    }

    public static enum Render {
        ALPHA,
        BLEND,
        OPAQUE,
        ADD;

    }

    record Curve(int slot, String type, MolangExpr input, MolangExpr range, MolangExpr[] nodes) {
    }

    public static enum Rate {
        INSTANT,
        STEADY,
        MANUAL;

    }

    public static enum Life {
        ONCE,
        LOOPING,
        EXPRESSION;

    }

    public static enum Shape {
        POINT,
        SPHERE,
        BOX,
        DISC,
        CUSTOM,
        ENTITY_AABB;

    }

    public static enum Facing {
        ROTATE_XYZ,
        ROTATE_Y,
        LOOKAT_XYZ,
        LOOKAT_Y,
        LOOKAT_DIRECTION,
        DIRECTION_X,
        DIRECTION_Y,
        DIRECTION_Z,
        EMITTER_TRANSFORM_XY,
        EMITTER_TRANSFORM_XZ,
        EMITTER_TRANSFORM_YZ;

    }

    record Flipbook(MolangExpr[] base, MolangExpr[] size, MolangExpr[] step, MolangExpr fps, MolangExpr maxFrame, boolean stretch, boolean loop) {
    }

    record Gradient(MolangExpr interpolant, double[] keys, float[][] colors) {
    }

    record Event(List<Event> sequence, List<Event> randomize, double[] weights, String effect, String effectType, MolangExpr preEffect, int[] tempSlots, int[] tempTargets, String sound, MolangExpr expression) {
    }

    record TimedEvents(double time, List<String> events) {
    }
}

