/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.tools;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Map;
import net.millida.core.animation.AnimationClip;
import net.millida.core.animation.AnimationCodec;
import net.millida.core.animation.EmoteSkeleton;
import net.millida.core.model.GeometryCodec;
import net.millida.core.model.GeometryModel;
import net.millida.core.model.MeshPose;
import net.millida.core.model.PlayerAnchor;

public final class EmotePosePreview {
    private static final int SAMPLES = 48;
    private static final float MAX_SECONDS = 6.0f;
    private static final float TILT_ALLOWED = (float)Math.toRadians(30.0);
    private static final float TILT_PENALTY = 8.0f;
    private static final float DETACH_ALLOWED = 2.0f;
    private static final float DETACH_PENALTY = 0.5f;
    private static final float AWAY_ALLOWED = (float)Math.toRadians(60.0);
    private static final float AWAY_PENALTY = 2.0f;
    private static final Part[] PARTS = new Part[]{new Part(PlayerAnchor.HEAD, "head", new float[]{0.0f, 24.0f, 0.0f}, new float[]{-4.0f, 24.0f, -4.0f}, new float[]{8.0f, 8.0f, 8.0f}, new float[]{0.0f, 0.0f}), new Part(PlayerAnchor.BODY, "body", new float[]{0.0f, 24.0f, 0.0f}, new float[]{-4.0f, 12.0f, -2.0f}, new float[]{8.0f, 12.0f, 4.0f}, new float[]{16.0f, 16.0f}), new Part(PlayerAnchor.RIGHT_ARM, "right_arm", new float[]{-5.0f, 22.0f, 0.0f}, new float[]{-8.0f, 12.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{40.0f, 16.0f}), new Part(PlayerAnchor.LEFT_ARM, "left_arm", new float[]{5.0f, 22.0f, 0.0f}, new float[]{4.0f, 12.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{32.0f, 48.0f}), new Part(PlayerAnchor.RIGHT_LEG, "right_leg", new float[]{-1.9f, 12.0f, 0.0f}, new float[]{-3.9f, 0.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{0.0f, 16.0f}), new Part(PlayerAnchor.LEFT_LEG, "left_leg", new float[]{1.9f, 12.0f, 0.0f}, new float[]{-0.1f, 0.0f, -2.0f}, new float[]{4.0f, 12.0f, 4.0f}, new float[]{16.0f, 48.0f})};

    private EmotePosePreview() {
    }

    public static void main(String[] args) throws IOException {
        String animations;
        if (args.length < 2) {
            System.err.println("\u043d\u0443\u0436\u043d\u044b \u0434\u0432\u0430 \u0444\u0430\u0439\u043b\u0430: \u0433\u0435\u043e\u043c\u0435\u0442\u0440\u0438\u044f \u044d\u043c\u043e\u0446\u0438\u0438 \u0438 \u0435\u0451 \u0430\u043d\u0438\u043c\u0430\u0446\u0438\u0438");
            System.exit(2);
            return;
        }
        String geometry = new String(Files.readAllBytes(Paths.get(args[0], new String[0])), StandardCharsets.UTF_8);
        String posed = EmotePosePreview.posedGeometry(geometry, animations = new String(Files.readAllBytes(Paths.get(args[1], new String[0])), StandardCharsets.UTF_8));
        if (posed == null) {
            System.err.println("\u043f\u043e\u0437\u0443 \u0441\u043e\u0431\u0440\u0430\u0442\u044c \u043d\u0435 \u0438\u0437 \u0447\u0435\u0433\u043e: \u043d\u0435\u0442 \u0441\u043a\u0435\u043b\u0435\u0442\u0430 \u0438\u0433\u0440\u043e\u043a\u0430 \u0438\u043b\u0438 \u043a\u043b\u0438\u043f\u0430");
            System.exit(1);
            return;
        }
        System.out.println(posed);
    }

    public static String posedGeometry(String geometryJson, String animationJson) {
        GeometryModel geometry = GeometryCodec.parseSingle(geometryJson);
        if (geometry == null) {
            return null;
        }
        EmoteSkeleton skeleton = new EmoteSkeleton(geometry);
        if (!skeleton.usable()) {
            return null;
        }
        Map<String, AnimationClip> clips = AnimationCodec.parse(EmotePosePreview.wrapped(animationJson));
        if (clips.isEmpty()) {
            return null;
        }
        AnimationClip bestClip = null;
        float best = -3.4028235E38f;
        float bestAt = 0.0f;
        for (Map.Entry<String, AnimationClip> named : clips.entrySet()) {
            if (EmotePosePreview.spare(named.getKey()) && clips.size() > 1) continue;
            AnimationClip clip = named.getValue();
            float length = clip.lengthSeconds() > 0.0f ? Math.min(clip.lengthSeconds(), 6.0f) : 1.0f;
            for (int at = 0; at < 48; ++at) {
                float seconds = length * (float)at / 48.0f;
                float score = EmotePosePreview.scoreAt(skeleton, clip, seconds);
                if (!(score > best)) continue;
                best = score;
                bestAt = seconds;
                bestClip = clip;
            }
        }
        if (bestClip == null) {
            return null;
        }
        skeleton.poseAt(bestClip, bestAt);
        return EmotePosePreview.build(skeleton);
    }

    static boolean spare(String name) {
        String lower = name == null ? "" : name.toLowerCase(Locale.ROOT);
        return lower.endsWith("_bkp") || lower.endsWith(".bkp") || lower.contains("backup");
    }

    static float scoreAt(EmoteSkeleton skeleton, AnimationClip clip, float seconds) {
        skeleton.poseAt(clip, seconds);
        float[] out = new float[6];
        if (!skeleton.poseOf(PlayerAnchor.BODY, out)) {
            return EmotePosePreview.spreadOfLimbs(skeleton, EmotePosePreview.identity());
        }
        float[] body = MeshPose.rotationMatrix(out[3], out[4], out[5]);
        float[] neck = new float[]{PlayerAnchor.BODY.restX() + out[0], PlayerAnchor.BODY.restY() + out[1], PlayerAnchor.BODY.restZ() + out[2]};
        float tilt = (float)Math.acos(EmotePosePreview.clampUnit(body[5]));
        float away = (float)Math.acos(EmotePosePreview.clampUnit(body[10]));
        return EmotePosePreview.spreadOfLimbs(skeleton, body) - 8.0f * Math.max(0.0f, tilt - TILT_ALLOWED) - 2.0f * Math.max(0.0f, away - AWAY_ALLOWED) - 0.5f * EmotePosePreview.detachment(skeleton, body, neck);
    }

    private static float detachment(EmoteSkeleton skeleton, float[] body, float[] neck) {
        float[] out = new float[6];
        float total = 0.0f;
        for (Part part : PARTS) {
            if (part.anchor == PlayerAnchor.BODY || !skeleton.poseOf(part.anchor, out)) continue;
            float dx = part.anchor.restX() - PlayerAnchor.BODY.restX();
            float dy = part.anchor.restY() - PlayerAnchor.BODY.restY();
            float dz = part.anchor.restZ() - PlayerAnchor.BODY.restZ();
            float gapX = part.anchor.restX() + out[0] - (neck[0] + body[0] * dx + body[1] * dy + body[2] * dz);
            float gapY = part.anchor.restY() + out[1] - (neck[1] + body[4] * dx + body[5] * dy + body[6] * dz);
            float gapZ = part.anchor.restZ() + out[2] - (neck[2] + body[8] * dx + body[9] * dy + body[10] * dz);
            float gap = (float)Math.sqrt(gapX * gapX + gapY * gapY + gapZ * gapZ);
            total += Math.max(0.0f, gap - 2.0f);
        }
        return total;
    }

    private static float spreadOfLimbs(EmoteSkeleton skeleton, float[] body) {
        float[] out = new float[6];
        float total = 0.0f;
        for (Part part : PARTS) {
            if (part.anchor == PlayerAnchor.BODY || !skeleton.poseOf(part.anchor, out)) continue;
            total += EmotePosePreview.angleBetween(body, MeshPose.rotationMatrix(out[3], out[4], out[5]));
        }
        return total;
    }

    static float angleBetween(float[] a, float[] b) {
        float trace = 0.0f;
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 3; ++column) {
                trace += a[row * 4 + column] * b[row * 4 + column];
            }
        }
        return (float)Math.acos(EmotePosePreview.clampUnit((trace - 1.0f) / 2.0f));
    }

    private static float[] identity() {
        return MeshPose.rotationMatrix(0.0f, 0.0f, 0.0f);
    }

    private static float clampUnit(float value) {
        return Math.max(-1.0f, Math.min(1.0f, value));
    }

    private static String wrapped(String json) {
        String trimmed;
        String string = trimmed = json == null ? "" : json.trim();
        if (trimmed.isEmpty()) {
            return "{}";
        }
        if (trimmed.contains("\"animations\"")) {
            return trimmed;
        }
        return "{\"animations\":" + trimmed + "}";
    }

    public static String geometryOf(EmoteSkeleton skeleton) {
        return EmotePosePreview.build(skeleton);
    }

    private static String build(EmoteSkeleton skeleton) {
        StringBuilder out = new StringBuilder();
        out.append("{\"format_version\":\"1.12.0\",\"minecraft:geometry\":[{\"description\":{").append("\"identifier\":\"geometry.emote_pose\",").append("\"texture_width\":64,\"texture_height\":64},\"bones\":[");
        float[] pose = new float[6];
        boolean first = true;
        for (Part part : PARTS) {
            float shiftZ;
            boolean posed = skeleton.poseOf(part.anchor, pose);
            float shiftX = posed ? pose[0] : 0.0f;
            float shiftY = posed ? -pose[1] : 0.0f;
            float f = shiftZ = posed ? pose[2] : 0.0f;
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append("{\"name\":\"").append(part.name).append("\",\"pivot\":[").append(EmotePosePreview.num(part.pivot[0] + shiftX)).append(',').append(EmotePosePreview.num(part.pivot[1] + shiftY)).append(',').append(EmotePosePreview.num(part.pivot[2] + shiftZ)).append(']');
            if (posed) {
                out.append(",\"rotation\":[").append(EmotePosePreview.num((float)(-Math.toDegrees(pose[3])))).append(',').append(EmotePosePreview.num((float)Math.toDegrees(pose[4]))).append(',').append(EmotePosePreview.num((float)(-Math.toDegrees(pose[5])))).append(']');
            }
            out.append(",\"cubes\":[{\"origin\":[").append(EmotePosePreview.num(part.origin[0] + shiftX)).append(',').append(EmotePosePreview.num(part.origin[1] + shiftY)).append(',').append(EmotePosePreview.num(part.origin[2] + shiftZ)).append("],\"size\":[").append(EmotePosePreview.num(part.size[0])).append(',').append(EmotePosePreview.num(part.size[1])).append(',').append(EmotePosePreview.num(part.size[2])).append("],\"uv\":[").append(EmotePosePreview.num(part.uv[0])).append(',').append(EmotePosePreview.num(part.uv[1])).append("]}]}");
        }
        out.append("]}]}");
        return out.toString();
    }

    private static String num(float value) {
        if (value == (float)Math.round(value)) {
            return String.valueOf(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.3f", Float.valueOf(value));
    }

    private static final class Part {
        final PlayerAnchor anchor;
        final String name;
        final float[] pivot;
        final float[] origin;
        final float[] size;
        final float[] uv;

        Part(PlayerAnchor anchor, String name, float[] pivot, float[] origin, float[] size, float[] uv) {
            this.anchor = anchor;
            this.name = name;
            this.pivot = pivot;
            this.origin = origin;
            this.size = size;
            this.uv = uv;
        }
    }
}

