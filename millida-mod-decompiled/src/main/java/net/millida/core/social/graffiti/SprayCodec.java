/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social.graffiti;

import java.util.Locale;
import java.util.UUID;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.social.graffiti.Spray;

public final class SprayCodec {
    public static final double MAX_COORDINATE = 3.0E7;
    public static final int MAX_ID = 64;

    private SprayCodec() {
    }

    public static String write(Spray spray) {
        StringBuilder out = new StringBuilder(256);
        out.append("{\"art\":\"").append(Json.escape(spray.art)).append('\"');
        out.append(",\"dimension\":\"").append(Json.escape(spray.dimension)).append('\"');
        if (spray.owner != null) {
            out.append(",\"owner\":\"").append(spray.owner).append('\"');
        }
        out.append(",\"x\":").append(SprayCodec.number(spray.x));
        out.append(",\"y\":").append(SprayCodec.number(spray.y));
        out.append(",\"z\":").append(SprayCodec.number(spray.z));
        out.append(",\"right\":[").append(SprayCodec.number(spray.rightX)).append(',').append(SprayCodec.number(spray.rightY)).append(',').append(SprayCodec.number(spray.rightZ)).append(']');
        out.append(",\"up\":[").append(SprayCodec.number(spray.upX)).append(',').append(SprayCodec.number(spray.upY)).append(',').append(SprayCodec.number(spray.upZ)).append("]}");
        return out.toString();
    }

    public static Spray read(String json, long now) {
        JsonValue root = Json.parse(json);
        if (!root.isObject()) {
            return null;
        }
        String art = root.get("art").asString(null);
        if (art == null || art.isEmpty() || art.length() > 64) {
            return null;
        }
        UUID owner = SprayCodec.uuid(root.get("owner").asString(null));
        double x = root.get("x").asDouble(Double.NaN);
        double y = root.get("y").asDouble(Double.NaN);
        double z = root.get("z").asDouble(Double.NaN);
        float[] right = SprayCodec.unit(root.get("right"));
        float[] up = SprayCodec.unit(root.get("up"));
        if (!(owner != null && SprayCodec.inWorld(x) && SprayCodec.inWorld(y) && SprayCodec.inWorld(z) && right != null && up != null)) {
            return null;
        }
        float dot = right[0] * up[0] + right[1] * up[1] + right[2] * up[2];
        if (Math.abs(dot) > 0.05f) {
            return null;
        }
        String dimension = root.get("dimension").asString("");
        return new Spray(owner, art.toLowerCase(Locale.ROOT), dimension.length() > 64 ? "" : dimension, x, y, z, right[0], right[1], right[2], up[0], up[1], up[2], now);
    }

    static float[] unit(JsonValue array) {
        if (array == null || !array.isArray() || array.items().size() != 3) {
            return null;
        }
        float[] out = new float[3];
        for (int i = 0; i < 3; ++i) {
            double value = array.items().get(i).asDouble(Double.NaN);
            if (Double.isNaN(value) || Double.isInfinite(value)) {
                return null;
            }
            out[i] = (float)value;
        }
        float length = (float)Math.sqrt(out[0] * out[0] + out[1] * out[1] + out[2] * out[2]);
        if (Math.abs(length - 1.0f) > 0.05f) {
            return null;
        }
        return out;
    }

    static boolean inWorld(double value) {
        return !Double.isNaN(value) && Math.abs(value) <= 3.0E7;
    }

    static UUID uuid(String raw) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.length() == 32) {
            value = value.substring(0, 8) + "-" + value.substring(8, 12) + "-" + value.substring(12, 16) + "-" + value.substring(16, 20) + "-" + value.substring(20);
        }
        try {
            return UUID.fromString(value);
        }
        catch (IllegalArgumentException broken) {
            return null;
        }
    }

    static String number(double value) {
        return String.format(Locale.ROOT, "%.4f", value);
    }
}

