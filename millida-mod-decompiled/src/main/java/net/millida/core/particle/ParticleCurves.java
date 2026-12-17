/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.json.JsonValue;
import net.millida.core.particle.Molang;

public final class ParticleCurves {
    private ParticleCurves() {
    }

    public static Map<String, Molang.Expr> parse(JsonValue curves) {
        if (!curves.isObject()) {
            return Collections.emptyMap();
        }
        LinkedHashMap<String, Molang.Expr> out = new LinkedHashMap<String, Molang.Expr>();
        for (String name : curves.keys()) {
            String key;
            JsonValue body = curves.get(name);
            float[] nodes = ParticleCurves.nodes(body.get("nodes"));
            if (nodes.length == 0 || (key = Molang.Parser.key(name.toLowerCase(Locale.ROOT))) == null) continue;
            String input = Molang.Parser.key(String.valueOf(body.get("input").asString("variable.particle_age")).toLowerCase(Locale.ROOT));
            String range = Molang.Parser.key(String.valueOf(body.get("horizontal_range").asString("variable.particle_lifetime")).toLowerCase(Locale.ROOT));
            out.put(key, ParticleCurves.curve(nodes, input, range));
        }
        return out;
    }

    static Molang.Expr curve(final float[] nodes, final String input, final String range) {
        return new Molang.Expr(){

            @Override
            public float eval(Molang.Vars vars) {
                float progress;
                float at = input == null ? 0.0f : vars.value(input);
                float over = range == null ? 1.0f : vars.value(range);
                float f = progress = over <= 0.0f ? 0.0f : at / over;
                if (progress <= 0.0f) {
                    return nodes[0];
                }
                if (progress >= 1.0f) {
                    return nodes[nodes.length - 1];
                }
                float position = progress * (float)(nodes.length - 1);
                int index = (int)position;
                float weight = position - (float)index;
                float from = nodes[index];
                float to = nodes[Math.min(nodes.length - 1, index + 1)];
                return from + (to - from) * weight;
            }
        };
    }

    static float[] nodes(JsonValue value) {
        if (value.isArray()) {
            float[] out = new float[value.size()];
            for (int i = 0; i < out.length; ++i) {
                out[i] = value.get(i).asFloat(0.0f);
            }
            return out;
        }
        if (value.isObject()) {
            Set<String> keys = value.keys();
            float[] out = new float[keys.size()];
            int at = 0;
            for (String key : keys) {
                out[at++] = value.get(key).asFloat(0.0f);
            }
            return out;
        }
        return new float[0];
    }
}

