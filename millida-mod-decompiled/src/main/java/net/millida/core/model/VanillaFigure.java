/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.model;

import net.millida.core.model.PartMatrix;
import net.millida.core.model.PlayerAnchor;

public final class VanillaFigure {
    public static final float OUTER_INFLATE = 0.25f;
    private static final Part[] PARTS = new Part[]{new Part(PlayerAnchor.HEAD, "head", new float[]{0.0f, 24.0f, 0.0f}, new float[]{-4.0f, 24.0f, -4.0f}, new float[]{8.0f, 8.0f, 8.0f}, new float[]{0.0f, 0.0f}, new float[]{32.0f, 0.0f}), new Part(PlayerAnchor.BODY, "body", new float[]{0.0f, 24.0f, 0.0f}, new float[]{-4.0f, 12.0f, -2.0f}, new float[]{8.0f, 12.0f, 4.0f}, new float[]{16.0f, 16.0f}, new float[]{16.0f, 32.0f}), new Part(PlayerAnchor.RIGHT_ARM, "arm_right", new float[]{-5.0f, 22.0f, 0.0f}, new float[]{-8.0f, 12.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{40.0f, 16.0f}, new float[]{40.0f, 32.0f}), new Part(PlayerAnchor.LEFT_ARM, "arm_left", new float[]{5.0f, 22.0f, 0.0f}, new float[]{4.0f, 12.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{32.0f, 48.0f}, new float[]{48.0f, 48.0f}), new Part(PlayerAnchor.RIGHT_LEG, "leg_right", new float[]{-1.9f, 12.0f, 0.0f}, new float[]{-3.9f, 0.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{0.0f, 16.0f}, new float[]{0.0f, 32.0f}), new Part(PlayerAnchor.LEFT_LEG, "leg_left", new float[]{1.9f, 12.0f, 0.0f}, new float[]{-0.1f, 0.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{16.0f, 48.0f}, new float[]{0.0f, 48.0f})};

    private VanillaFigure() {
    }

    public static Part[] parts() {
        return (Part[])PARTS.clone();
    }

    public static Part of(PlayerAnchor anchor) {
        for (Part part : PARTS) {
            if (part.anchor != anchor) continue;
            return part;
        }
        return null;
    }

    public static float width(Part part, boolean slim) {
        return VanillaFigure.arm(part) && slim ? 3.0f : part.size[0];
    }

    public static float originX(Part part, boolean slim) {
        return slim && part.anchor == PlayerAnchor.RIGHT_ARM ? part.origin[0] + 1.0f : part.origin[0];
    }

    private static boolean arm(Part part) {
        return part.anchor == PlayerAnchor.LEFT_ARM || part.anchor == PlayerAnchor.RIGHT_ARM;
    }

    public static float[] restMatrix(PlayerAnchor anchor) {
        Part part = VanillaFigure.of(anchor);
        if (part == null) {
            return PartMatrix.of(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
        }
        return PartMatrix.of(part.pivot[0], 24.0f - part.pivot[1], part.pivot[2], 0.0f, 0.0f, 0.0f);
    }

    public static String geometryJson(boolean slim) {
        return VanillaFigure.geometryJson(slim, true);
    }

    public static String outerJson(boolean slim) {
        StringBuilder out = new StringBuilder();
        out.append("{\"format_version\":\"1.12.0\",\"minecraft:geometry\":[{\"description\":{").append("\"identifier\":\"geometry.player_outer\",\"texture_width\":64,\"texture_height\":64},\"bones\":[");
        boolean first = true;
        for (Part part : PARTS) {
            float originX;
            boolean arm = part.anchor == PlayerAnchor.LEFT_ARM || part.anchor == PlayerAnchor.RIGHT_ARM;
            float width = arm && slim ? 3.0f : part.size[0];
            float f = originX = arm && slim && part.anchor == PlayerAnchor.RIGHT_ARM ? part.origin[0] + 1.0f : part.origin[0];
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append("{\"name\":\"").append(part.name).append("\",\"pivot\":[").append(VanillaFigure.num(part.pivot[0])).append(',').append(VanillaFigure.num(part.pivot[1])).append(',').append(VanillaFigure.num(part.pivot[2])).append("],\"cubes\":[");
            VanillaFigure.cube(out, originX, part.origin[1], part.origin[2], width, part.size[1], part.size[2], part.outerUv, 0.25f);
            out.append("]}");
        }
        out.append("]}]}");
        return out.toString();
    }

    public static String geometryJson(boolean slim, boolean outer) {
        StringBuilder out = new StringBuilder();
        out.append("{\"format_version\":\"1.12.0\",\"minecraft:geometry\":[{\"description\":{").append("\"identifier\":\"geometry.player\",\"texture_width\":64,\"texture_height\":64},\"bones\":[");
        boolean first = true;
        for (Part part : PARTS) {
            float originX;
            boolean arm = part.anchor == PlayerAnchor.LEFT_ARM || part.anchor == PlayerAnchor.RIGHT_ARM;
            float width = arm && slim ? 3.0f : part.size[0];
            float f = originX = arm && slim && part.anchor == PlayerAnchor.RIGHT_ARM ? part.origin[0] + 1.0f : part.origin[0];
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append("{\"name\":\"").append(part.name).append("\",\"pivot\":[").append(VanillaFigure.num(part.pivot[0])).append(',').append(VanillaFigure.num(part.pivot[1])).append(',').append(VanillaFigure.num(part.pivot[2])).append("],\"cubes\":[");
            VanillaFigure.cube(out, originX, part.origin[1], part.origin[2], width, part.size[1], part.size[2], part.uv, 0.0f);
            if (outer) {
                out.append(',');
                VanillaFigure.cube(out, originX, part.origin[1], part.origin[2], width, part.size[1], part.size[2], part.outerUv, 0.25f);
            }
            out.append("]}");
        }
        out.append("]}]}");
        return out.toString();
    }

    private static void cube(StringBuilder out, float x, float y, float z, float sx, float sy, float sz, float[] uv, float inflate) {
        out.append("{\"origin\":[").append(VanillaFigure.num(x)).append(',').append(VanillaFigure.num(y)).append(',').append(VanillaFigure.num(z)).append("],\"size\":[").append(VanillaFigure.num(sx)).append(',').append(VanillaFigure.num(sy)).append(',').append(VanillaFigure.num(sz)).append("],\"uv\":[").append(VanillaFigure.num(uv[0])).append(',').append(VanillaFigure.num(uv[1])).append(']');
        if (inflate != 0.0f) {
            out.append(",\"inflate\":").append(VanillaFigure.num(inflate));
        }
        out.append('}');
    }

    private static String num(float value) {
        if (value == (float)Math.round(value)) {
            return String.valueOf(Math.round(value));
        }
        return String.valueOf(value);
    }

    public static final class Part {
        public final PlayerAnchor anchor;
        public final String name;
        public final float[] pivot;
        public final float[] origin;
        public final float[] size;
        public final float[] uv;
        public final float[] outerUv;

        Part(PlayerAnchor anchor, String name, float[] pivot, float[] origin, float[] size, float[] uv, float[] outerUv) {
            this.anchor = anchor;
            this.name = name;
            this.pivot = pivot;
            this.origin = origin;
            this.size = size;
            this.uv = uv;
            this.outerUv = outerUv;
        }
    }
}

