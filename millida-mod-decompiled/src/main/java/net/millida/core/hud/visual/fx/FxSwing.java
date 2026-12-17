/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxSwing {
    public static final long CROSS_MS = 240L;
    public static final long MIN_LIFE_MS = 200L;
    public static final long MAX_LIFE_MS = 400L;
    public static final int POINTS = 22;
    public static final String BY_RARITY = "rarity";
    public static final String OWN = "own";
    static final float REACH = 2.1f;
    static final float SHOULDER_DROP = 0.25f;
    static final float AZIMUTH_FROM = 62.0f;
    static final float AZIMUTH_TO = -48.0f;
    static final float ELEVATION_FROM = 34.0f;
    static final float ELEVATION_TO = -24.0f;
    static final float HALF_WIDTH = 0.11f;
    static final float GLOW_WIDTH = 2.4f;
    private final double[] at = new double[3];
    private long startedAt = Long.MIN_VALUE;
    private double eyeX;
    private double eyeY;
    private double eyeZ;
    private float yaw;
    private float pitch;
    private boolean mirrored;
    private long life = 200L;
    private int head = -1510145;
    private int tail = -1510145;
    private float opacity = 1.0f;
    private float size = 1.0f;
    private float glow = 0.6f;

    public void start(long now, double eyeX, double eyeY, double eyeZ, float yaw, float pitch, boolean mirrored, long lifeMs, int head, int tail, float opacity, float size, float glow) {
        this.startedAt = now;
        this.eyeX = eyeX;
        this.eyeY = eyeY - 0.25;
        this.eyeZ = eyeZ;
        this.yaw = yaw;
        this.pitch = pitch;
        this.mirrored = mirrored;
        this.life = Math.max(200L, Math.min(400L, lifeMs));
        this.head = head;
        this.tail = tail;
        this.opacity = opacity;
        this.size = size;
        this.glow = glow;
    }

    public void reset() {
        this.startedAt = Long.MIN_VALUE;
    }

    public boolean showing(long now) {
        return this.startedAt != Long.MIN_VALUE && now >= this.startedAt && now - this.startedAt < 240L + this.life;
    }

    static float across(long elapsed) {
        return FxEase.outCubic(FxEase.clamp((float)elapsed / 240.0f));
    }

    static void tip(double[] out, double shoulderX, double shoulderY, double shoulderZ, float yawDegrees, float pitchDegrees, boolean mirrored, float u) {
        float side = FxEase.clamp(u);
        float azimuth = 62.0f + -110.0f * side;
        float elevation = 34.0f + -58.0f * side;
        double yaw = Math.toRadians(yawDegrees + (mirrored ? -azimuth : azimuth));
        double pitch = Math.toRadians(pitchDegrees - elevation);
        double flat = Math.cos(pitch);
        float reach = 2.1f * (0.9f + 0.1f * (float)Math.sin(Math.PI * (double)side));
        out[0] = shoulderX - Math.sin(yaw) * flat * (double)reach;
        out[1] = shoulderY - Math.sin(pitch) * (double)reach;
        out[2] = shoulderZ + Math.cos(yaw) * flat * (double)reach;
    }

    static float fade(long age, long life) {
        float left = 1.0f - (float)age / (float)life;
        return left <= 0.0f ? 0.0f : left * left;
    }

    public void draw(FxMesh mesh, FxRibbon ribbon, long now, float share, boolean halos) {
        long tailAt;
        if (!this.showing(now) || share <= 0.0f) {
            return;
        }
        long elapsed = now - this.startedAt;
        long headAt = Math.min(elapsed, 240L);
        if (headAt - (tailAt = Math.max(0L, elapsed - this.life)) < 8L) {
            return;
        }
        int points = share >= 0.99f ? 22 : 11;
        for (int pass = 0; pass < (halos && this.glow > 0.05f ? 2 : 1); ++pass) {
            ribbon.begin();
            for (int i = 0; i <= points && !ribbon.full(); ++i) {
                long moment = tailAt + (headAt - tailAt) * (long)i / (long)points;
                float alpha = FxSwing.fade(elapsed - moment, this.life);
                if (alpha <= 0.01f) continue;
                FxSwing.tip(this.at, this.eyeX, this.eyeY, this.eyeZ, this.yaw, this.pitch, this.mirrored, FxSwing.across(moment));
                float age = (float)(elapsed - moment) / (float)this.life;
                float width = 0.11f * this.size * (0.25f + 0.75f * (1.0f - age));
                int color = FxColor.lerp(this.head, this.tail, FxEase.clamp(age));
                if (pass == 0) {
                    ribbon.add(mesh, this.at[0], this.at[1], this.at[2], width, color, this.opacity * alpha);
                    continue;
                }
                ribbon.add(mesh, this.at[0], this.at[1], this.at[2], width * 2.4f, color, this.opacity * alpha * this.glow * 0.45f);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
        }
    }
}

