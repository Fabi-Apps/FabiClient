/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.particle.Molang;
import net.millida.core.particle.ParticleCurves;
import net.millida.core.particle.ParticleEffect;
import net.millida.core.particle.ParticleTint;
import net.millida.core.particle.ParticleUv;

public final class ParticleCodec {
    static final Set<String> KNOWN = new HashSet<String>(Arrays.asList("minecraft:emitter_lifetime_once", "minecraft:emitter_lifetime_looping", "minecraft:emitter_lifetime_expression", "minecraft:emitter_rate_steady", "minecraft:emitter_rate_instant", "minecraft:emitter_shape_point", "minecraft:emitter_shape_box", "minecraft:emitter_shape_sphere", "minecraft:emitter_shape_disc", "minecraft:emitter_local_space", "minecraft:emitter_initialization", "minecraft:particle_lifetime_expression", "minecraft:particle_initial_speed", "minecraft:particle_initial_spin", "minecraft:particle_motion_dynamic", "minecraft:particle_motion_parametric", "minecraft:particle_motion_collision", "minecraft:particle_appearance_billboard", "minecraft:particle_appearance_tinting", "minecraft:particle_appearance_lighting", "minecraft:particle_lifetime_events", "essential:particle_visibility"));

    private ParticleCodec() {
    }

    public static Map<String, ParticleEffect> parseAll(JsonValue object) {
        if (object == null || !object.isObject()) {
            return Collections.emptyMap();
        }
        LinkedHashMap<String, ParticleEffect> out = new LinkedHashMap<String, ParticleEffect>();
        for (String key : object.keys()) {
            ParticleEffect effect = ParticleCodec.parse(object.get(key));
            if (effect == null) continue;
            out.put(effect.identifier() == null ? key : effect.identifier(), effect);
        }
        return Collections.unmodifiableMap(out);
    }

    public static ParticleEffect parse(String json) {
        return ParticleCodec.parse(Json.parse(json));
    }

    public static ParticleEffect parse(JsonValue root) {
        if (root == null || !root.isObject()) {
            return null;
        }
        JsonValue body = root.has("particle_effect") ? root.get("particle_effect") : root;
        JsonValue components = body.get("components");
        if (!components.isObject()) {
            return null;
        }
        for (String name : components.keys()) {
            if (KNOWN.contains(name)) continue;
            return null;
        }
        Map<String, Molang.Expr> curves = ParticleCurves.parse(body.get("curves"));
        boolean looping = components.has("minecraft:emitter_lifetime_looping");
        float active = ParticleCodec.seconds(components, looping ? "minecraft:emitter_lifetime_looping" : "minecraft:emitter_lifetime_once", "active_time", looping ? 4.0f : 1.0f);
        float sleep = ParticleCodec.seconds(components, "minecraft:emitter_lifetime_looping", "sleep_time", 0.0f);
        if (components.has("minecraft:emitter_lifetime_expression")) {
            looping = true;
        }
        JsonValue steady = components.get("minecraft:emitter_rate_steady");
        JsonValue instant = components.get("minecraft:emitter_rate_instant");
        Molang.Expr spawnRate = steady.isObject() ? ParticleCodec.expr(steady.get("spawn_rate"), curves, 4.0f) : null;
        int instantCount = instant.isObject() ? (int)ParticleCodec.number(instant.get("num_particles"), 8.0f) : 0;
        int maxParticles = steady.isObject() ? (int)ParticleCodec.number(steady.get("max_particles"), 64.0f) : Math.max(1, instantCount);
        ParticleEffect.Shape shape = ParticleEffect.Shape.POINT;
        JsonValue shapeBody = components.get("minecraft:emitter_shape_point");
        Molang.Expr[] halfSize = null;
        Molang.Expr radius = null;
        boolean surfaceOnly = false;
        if (components.has("minecraft:emitter_shape_box")) {
            shape = ParticleEffect.Shape.BOX;
            shapeBody = components.get("minecraft:emitter_shape_box");
            halfSize = ParticleCodec.vector(shapeBody.get("half_dimensions"), curves);
        } else if (components.has("minecraft:emitter_shape_sphere")) {
            shape = ParticleEffect.Shape.SPHERE;
            shapeBody = components.get("minecraft:emitter_shape_sphere");
            radius = ParticleCodec.expr(shapeBody.get("radius"), curves, 0.5f);
            surfaceOnly = "outwards".equals(shapeBody.get("direction").asString(null)) || shapeBody.get("surface_only").asBoolean(false);
        } else if (components.has("minecraft:emitter_shape_disc")) {
            shape = ParticleEffect.Shape.DISC;
            shapeBody = components.get("minecraft:emitter_shape_disc");
            radius = ParticleCodec.expr(shapeBody.get("radius"), curves, 0.5f);
        }
        Molang.Expr[] offset = shapeBody.isObject() ? ParticleCodec.vector(shapeBody.get("offset"), curves) : null;
        JsonValue lifetimeBody = components.get("minecraft:particle_lifetime_expression");
        Molang.Expr lifetime = ParticleCodec.expr(lifetimeBody.get("max_lifetime"), curves, 1.0f);
        JsonValue speedBody = components.get("minecraft:particle_initial_speed");
        Molang.Expr speed = speedBody.isArray() ? ParticleCodec.expr(speedBody.get(1), curves, 0.0f) : ParticleCodec.expr(speedBody, curves, 0.0f);
        JsonValue motion = components.get("minecraft:particle_motion_dynamic");
        float[] acceleration = ParticleCodec.numbers(motion.get("linear_acceleration"));
        float drag = ParticleCodec.number(motion.get("linear_drag_coefficient"), 0.0f);
        JsonValue billboard = components.get("minecraft:particle_appearance_billboard");
        if (!billboard.isObject()) {
            return null;
        }
        JsonValue size = billboard.get("size");
        Molang.Expr sizeX = ParticleCodec.expr(size.isArray() ? size.get(0) : size.get("first"), curves, 0.1f);
        Molang.Expr sizeY = ParticleCodec.expr(size.isArray() ? size.get(1) : size.get("second"), curves, 0.1f);
        ParticleUv uv = ParticleCodec.uv(billboard.get("uv"), curves);
        if (uv == null) {
            return null;
        }
        JsonValue spinBody = components.get("minecraft:particle_initial_spin");
        Molang.Expr spin = ParticleCodec.expr(spinBody.get("rotation"), curves, 0.0f);
        Molang.Expr spinRate = ParticleCodec.expr(spinBody.get("rotation_rate"), curves, 0.0f);
        JsonValue parametricBody = components.get("minecraft:particle_motion_parametric");
        Molang.Expr[] parametric = parametricBody.isObject() && parametricBody.get("relative_position").isArray() ? ParticleCodec.vector(parametricBody.get("relative_position"), curves) : null;
        return new ParticleEffect(body.get("description").get("identifier").asString(null), looping, active, sleep, spawnRate, instantCount, maxParticles, shape, offset, halfSize, radius, surfaceOnly, lifetime, speed, acceleration, drag, sizeX, sizeY, uv, ParticleCodec.tint(components.get("minecraft:particle_appearance_tinting"), curves), spin, spinRate).withParametric(parametric);
    }

    static ParticleUv uv(JsonValue uv, Map<String, Molang.Expr> curves) {
        if (!uv.isObject()) {
            return null;
        }
        float width = ParticleCodec.number(uv.get("texture_width"), 64.0f);
        float height = ParticleCodec.number(uv.get("texture_height"), 64.0f);
        JsonValue flipbook = uv.get("flipbook");
        if (flipbook.isObject()) {
            return new ParticleUv(width, height, ParticleCodec.expr(ParticleCodec.pair(flipbook.get("base_UV"), 0), curves, 0.0f), ParticleCodec.expr(ParticleCodec.pair(flipbook.get("base_UV"), 1), curves, 0.0f), ParticleCodec.number(ParticleCodec.pair(flipbook.get("size_UV"), 0), 1.0f), ParticleCodec.number(ParticleCodec.pair(flipbook.get("size_UV"), 1), 1.0f), ParticleCodec.number(ParticleCodec.pair(flipbook.get("step_UV"), 0), 0.0f), ParticleCodec.number(ParticleCodec.pair(flipbook.get("step_UV"), 1), 0.0f), ParticleCodec.number(flipbook.get("frames_per_second"), 20.0f), ParticleCodec.number(flipbook.get("max_frame"), 1.0f), flipbook.get("stretch_to_lifetime").asBoolean(false));
        }
        return new ParticleUv(width, height, ParticleCodec.expr(ParticleCodec.pair(uv.get("uv"), 0), curves, 0.0f), ParticleCodec.expr(ParticleCodec.pair(uv.get("uv"), 1), curves, 0.0f), ParticleCodec.number(ParticleCodec.pair(uv.get("uv_size"), 0), width), ParticleCodec.number(ParticleCodec.pair(uv.get("uv_size"), 1), height), 0.0f, 0.0f, 1.0f, 1.0f, false);
    }

    static JsonValue pair(JsonValue value, int index) {
        if (value.isArray()) {
            return value.get(index);
        }
        return value.get(index == 0 ? "first" : "second");
    }

    static ParticleTint tint(JsonValue tinting, Map<String, Molang.Expr> curves) {
        JsonValue stopsBody;
        if (!tinting.isObject()) {
            return ParticleTint.WHITE;
        }
        JsonValue color = tinting.get("color");
        if (color.isArray()) {
            return ParticleTint.constant(ParticleCodec.number(color.get(0), 1.0f), ParticleCodec.number(color.get(1), 1.0f), ParticleCodec.number(color.get(2), 1.0f), ParticleCodec.number(color.get(3), 1.0f));
        }
        JsonValue gradient = color.get("gradient");
        JsonValue jsonValue = stopsBody = gradient.isObject() ? gradient : color;
        if (!stopsBody.isObject()) {
            return ParticleTint.WHITE;
        }
        ArrayList<Float> stops = new ArrayList<Float>();
        ArrayList<float[]> colors = new ArrayList<float[]>();
        for (String key : stopsBody.keys()) {
            float at;
            try {
                at = Float.parseFloat(key);
            }
            catch (NumberFormatException skip) {
                continue;
            }
            JsonValue stop = stopsBody.get(key);
            if (!stop.isArray()) continue;
            stops.add(Float.valueOf(at));
            colors.add(new float[]{ParticleCodec.number(stop.get(0), 1.0f), ParticleCodec.number(stop.get(1), 1.0f), ParticleCodec.number(stop.get(2), 1.0f), ParticleCodec.number(stop.get(3), 1.0f)});
        }
        if (stops.isEmpty()) {
            return ParticleTint.WHITE;
        }
        float[] steps = new float[stops.size()];
        float[][] table = new float[colors.size()][];
        for (int i = 0; i < steps.length; ++i) {
            steps[i] = ((Float)stops.get(i)).floatValue();
            table[i] = (float[])colors.get(i);
        }
        return new ParticleTint(steps, table);
    }

    static float seconds(JsonValue components, String component, String field, float fallback) {
        JsonValue body = components.get(component);
        return body.isObject() ? ParticleCodec.number(body.get(field), fallback) : fallback;
    }

    static Molang.Expr[] vector(JsonValue value, Map<String, Molang.Expr> curves) {
        Molang.Expr[] out = new Molang.Expr[3];
        for (int i = 0; i < 3; ++i) {
            out[i] = ParticleCodec.expr(value.get(i), curves, 0.0f);
        }
        return out;
    }

    static float[] numbers(JsonValue value) {
        float[] out = new float[3];
        for (int i = 0; i < 3; ++i) {
            out[i] = ParticleCodec.number(value.get(i), 0.0f);
        }
        return out;
    }

    static float number(JsonValue value, float fallback) {
        if (value.isNumber()) {
            return value.asFloat(fallback);
        }
        Molang.Expr expr = Molang.parse(value.asString(null));
        return expr == null ? fallback : expr.eval(Molang.NO_VARS);
    }

    static Molang.Expr expr(JsonValue value, final Map<String, Molang.Expr> curves, float fallback) {
        if (value.isNumber()) {
            return Molang.constant(value.asFloat(fallback));
        }
        String text = value.asString(null);
        if (text == null) {
            return Molang.constant(fallback);
        }
        final Molang.Expr parsed = Molang.parse(text);
        if (parsed == null) {
            return Molang.constant(fallback);
        }
        if (curves.isEmpty()) {
            return parsed;
        }
        return new Molang.Expr(){

            @Override
            public float eval(final Molang.Vars vars) {
                return parsed.eval(new Molang.Vars(){

                    @Override
                    public float value(String name) {
                        Molang.Expr curve = (Molang.Expr)curves.get(name);
                        return curve == null ? vars.value(name) : curve.eval(vars);
                    }
                });
            }
        };
    }
}

