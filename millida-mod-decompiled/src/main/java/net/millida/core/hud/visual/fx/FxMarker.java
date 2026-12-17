/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.FxScene;
import net.millida.core.hud.visual.fx.marker.MarkerMode;
import net.millida.core.hud.visual.fx.marker.MarkerModes;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

public final class FxMarker {
    public static final String RINGS = "ring";
    public static final String GHOSTS = "ghosts";
    public static final String COMETS = "comets";
    public static final String SQUARE = "square";
    public static final String ELECTRIC = "electric";
    static final int TICK_MS = 50;
    static final float FADE_MS = 220.0f;
    static final float BOOST_MS = 450.0f;
    static final float FLASH_MS = 260.0f;
    static final int RING_STEPS = 40;
    static final int TAIL_STEPS = 14;
    static final int ARC_STEPS = 10;
    static final long FLICKER_MS = 70L;
    static final double TAU = Math.PI * 2;
    static final float NEAR = 12.0f;
    static final float FAR = 24.0f;
    static final float HIT_SWELL = 0.12f;
    private final MarkerModes modes = new MarkerModes();
    private final MarkerPose pose = new MarkerPose();
    private final float[] arcX = new float[11];
    private final float[] arcY = new float[11];
    private final float[] arcZ = new float[11];
    private boolean wanted;
    private boolean seen;
    private float visible;
    private long lastFrame;
    private double phase;
    private long hitAt = -4611686018427387904L;
    private double prevX;
    private double prevY;
    private double prevZ;
    private double curX;
    private double curY;
    private double curZ;
    private long curAt;
    private float width = 0.6f;
    private float height = 1.8f;

    public void tick(boolean show, double x, double y, double z, float targetWidth, float targetHeight, long now) {
        this.wanted = show;
        if (!show) {
            return;
        }
        if (!this.seen || Math.abs(x - this.curX) + Math.abs(z - this.curZ) > 6.0) {
            this.prevX = x;
            this.prevY = y;
            this.prevZ = z;
        } else {
            this.prevX = this.curX;
            this.prevY = this.curY;
            this.prevZ = this.curZ;
        }
        this.curX = x;
        this.curY = y;
        this.curZ = z;
        this.curAt = now;
        this.width = Math.max(0.3f, targetWidth);
        this.height = Math.max(0.3f, targetHeight);
        this.seen = true;
    }

    public void hit(long now) {
        this.hitAt = now;
    }

    public void reset() {
        this.wanted = false;
        this.seen = false;
        this.visible = 0.0f;
    }

    public boolean showing() {
        return this.seen && (this.wanted || this.visible > 0.0f);
    }

    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, long now, boolean halos) {
        long step = this.lastFrame == 0L ? 0L : Math.max(0L, Math.min(100L, now - this.lastFrame));
        this.lastFrame = now;
        this.visible = FxEase.clamp(this.visible + (float)(this.wanted ? step : -step) / 220.0f);
        if (!this.seen || this.visible <= 0.0f) {
            return;
        }
        float boost = (float)Math.exp((float)(-Math.max(0L, now - this.hitAt)) / 450.0f);
        float flash = (float)Math.exp((float)(-Math.max(0L, now - this.hitAt)) / 260.0f);
        float pace = 0.9f + (float)look.speed * 0.3f;
        this.phase += (double)step / 1000.0 * (double)pace * (double)(1.0f + 2.5f * boost);
        float partial = FxEase.clamp((float)(now - this.curAt) / 50.0f);
        double x = this.prevX + (this.curX - this.prevX) * (double)partial;
        double y = this.prevY + (this.curY - this.prevY) * (double)partial;
        double z = this.prevZ + (this.curZ - this.prevZ) * (double)partial;
        float grow = 0.7f + (float)look.size * 0.06f;
        float radius = Math.max(0.45f, this.width * 0.85f) * grow;
        float alpha = FxEase.outCubic(this.visible);
        float hot = Math.min(1.0f, flash * 0.8f);
        MarkerMode mode = this.modes.find(look.style);
        if (mode != null) {
            this.pose.x = x;
            this.pose.y = y;
            this.pose.z = z;
            this.pose.width = this.width;
            this.pose.height = this.height;
            this.pose.appear = this.visible;
            this.pose.radius = radius * (0.6f + 0.4f * FxEase.outBack(this.visible)) * (1.0f + 0.12f * flash);
            this.pose.alpha = alpha;
            this.pose.hot = hot;
            this.pose.boost = boost;
            this.pose.flash = flash;
            this.pose.grow = FxMarker.modeGrow(look);
            this.pose.detail = FxMarker.detail(mesh, x, y + (double)this.height * 0.5, z);
            this.pose.phase = this.phase;
            this.pose.now = now;
            this.pose.halos = halos;
            mode.draw(mesh, ribbon, look, this.pose);
            return;
        }
        if (look.is(GHOSTS)) {
            this.ghosts(mesh, ribbon, look, x, y, z, radius, alpha, hot, now, halos);
        } else if (look.is(COMETS)) {
            this.comets(mesh, ribbon, look, x, y, z, radius, alpha, hot, now, halos);
        } else if (look.is(SQUARE)) {
            this.square(mesh, look, x, y, z, alpha, hot, flash, now, halos);
        } else if (look.is(ELECTRIC)) {
            this.electric(mesh, look, x, y, z, radius, alpha, hot, boost, now, halos);
        } else {
            this.rings(mesh, ribbon, look, x, y, z, radius, alpha, hot, now, halos);
        }
    }

    private void rings(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float radius, float alpha, float hot, long now, boolean halos) {
        double middle = y + (double)this.height * (0.45 + 0.08 * Math.sin(this.phase * 0.9));
        for (int ring = 0; ring < 2; ++ring) {
            double tilt = ring == 0 ? 0.5 : -0.5;
            double turn = ring == 0 ? this.phase : -this.phase * 1.3 + 1.5707963267948966;
            float r = radius * (ring == 0 ? 1.0f : 0.86f);
            ribbon.begin();
            for (int i = 0; i <= 40; ++i) {
                double a = Math.PI * 2 * (double)i / 40.0;
                double cx = Math.cos(a) * (double)r;
                double cz = Math.sin(a) * (double)r;
                double ty = cz * Math.sin(tilt);
                double tz = cz * Math.cos(tilt);
                double px = cx * Math.cos(turn) - tz * Math.sin(turn);
                double pz = cx * Math.sin(turn) + tz * Math.cos(turn);
                float t = (float)i / 40.0f;
                float wave = t < 0.5f ? t * 2.0f : (1.0f - t) * 2.0f;
                int color = MarkerMode.heat(look, look.pick(wave, now), hot);
                float shine = 0.55f + 0.45f * (float)Math.cos(a - this.phase * 3.0);
                ribbon.add(mesh, x + px, middle + ty, z + pz, 0.045f * FxMarker.grow(look), color, alpha * shine);
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 3.2f, alpha * look.glow * 0.35f, false);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
        }
    }

    private void ghosts(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float radius, float alpha, float hot, long now, boolean halos) {
        int count = Math.max(2, Math.min(8, look.count / 4));
        for (int g = 0; g < count; ++g) {
            double offset = Math.PI * 2 * (double)g / (double)count;
            ribbon.begin();
            float head = 0.16f * FxMarker.grow(look);
            int color = MarkerMode.heat(look, look.pick((float)g / (float)count, now), hot);
            for (int s = 0; s <= 14; ++s) {
                double back = this.phase * 1.6 + offset - (double)s * 0.07;
                double bob = Math.sin(this.phase * 1.3 + offset * 2.0 - (double)s * 0.05);
                double px = x + Math.cos(back) * (double)radius;
                double py = y + (double)this.height * (0.5 + 0.32 * bob);
                double pz = z + Math.sin(back) * (double)radius;
                float k = (float)s / 14.0f;
                ribbon.add(mesh, px, py, pz, head * (1.0f - k * 0.85f), color, alpha * (1.0f - k) * (1.0f - k));
                if (s != 0) continue;
                float r = FxColor.red(color);
                float gr = FxColor.green(color);
                float b = FxColor.blue(color);
                if (halos && look.glow > 0.0f) {
                    mesh.sprite(px, py, pz, head * 3.2f, 0.0f, 0, r, gr, b, alpha * look.glow * 0.5f);
                }
                mesh.sprite(px, py, pz, head * 1.3f, 0.0f, 0, r, gr, b, alpha);
            }
            ribbon.flush(mesh, 1.4f, 0.8f, false);
        }
    }

    private void comets(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float radius, float alpha, float hot, long now, boolean halos) {
        int steps = Math.max(8, Math.min(28, look.count));
        for (int c = 0; c < 3; ++c) {
            double tilt = (double)(c - 1) * 0.75;
            double offset = Math.PI * 2 * (double)c / 3.0;
            float r = radius * (1.0f + (float)c * 0.08f);
            double middle = y + (double)this.height * 0.5;
            int color = MarkerMode.heat(look, look.pick((float)c / 3.0f, now), hot);
            ribbon.begin();
            double hx = 0.0;
            double hy = 0.0;
            double hz = 0.0;
            for (int s = 0; s <= steps; ++s) {
                double a = this.phase * 2.2 + offset - (double)s * 0.09;
                double cx = Math.cos(a) * (double)r;
                double cz = Math.sin(a) * (double)r;
                double py = middle + cz * Math.sin(tilt);
                double tz = cz * Math.cos(tilt);
                double px = x + cx;
                double pz = z + tz;
                float k = (float)s / (float)steps;
                ribbon.add(mesh, px, py, pz, 0.07f * FxMarker.grow(look) * (1.0f - k), look.pick(k, now), alpha * (1.0f - k));
                if (s != 0) continue;
                hx = px;
                hy = py;
                hz = pz;
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 3.0f, alpha * look.glow * 0.3f, false);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
            float red = FxColor.red(color);
            float green = FxColor.green(color);
            float blue = FxColor.blue(color);
            if (halos && look.glow > 0.0f) {
                mesh.sprite(hx, hy, hz, 0.4f * FxMarker.grow(look), 0.0f, 0, red, green, blue, alpha * look.glow * 0.6f);
            }
            mesh.sprite(hx, hy, hz, 0.16f * FxMarker.grow(look), (float)this.phase * 3.0f, 2, red, green, blue, alpha);
        }
    }

    private void square(FxMesh mesh, FxLook look, double x, double y, double z, float alpha, float hot, float flash, long now, boolean halos) {
        float half = this.height * 0.4f * (0.85f + (float)look.size * 0.03f) * (1.0f + flash * 0.12f);
        double towardX = mesh.originX - x;
        double middle = y + (double)this.height * 0.5;
        double towardY = mesh.originY - middle;
        double towardZ = mesh.originZ - z;
        double distance = Math.sqrt(towardX * towardX + towardY * towardY + towardZ * towardZ);
        if (distance > 0.001) {
            double shift = Math.min(distance * 0.5, (double)this.width * 0.75) / distance;
            x += towardX * shift;
            middle += towardY * shift;
            z += towardZ * shift;
        }
        float turn = (float)(this.phase * 0.8);
        int color = MarkerMode.heat(look, look.pick((float)((Math.sin(this.phase) + 1.0) * 0.5), now), hot);
        float red = FxColor.red(color);
        float green = FxColor.green(color);
        float blue = FxColor.blue(color);
        if (halos && look.glow > 0.0f) {
            mesh.sprite(x, middle, z, half * 1.1f, turn, 6, red, green, blue, alpha * look.glow * 0.5f);
        }
        mesh.sprite(x, middle, z, half, turn, 6, red, green, blue, alpha);
        int inner = look.pick(1.0f, now);
        mesh.sprite(x, middle, z, half * 0.72f, -turn * 1.4f, 6, FxColor.red(inner), FxColor.green(inner), FxColor.blue(inner), alpha * 0.6f);
    }

    private void electric(FxMesh mesh, FxLook look, double x, double y, double z, float radius, float alpha, float hot, float boost, long now, boolean halos) {
        int arcs = FxMarker.arcs(look.count, boost);
        long epoch = now / 70L;
        float grow = FxMarker.grow(look);
        float reach = radius * 0.95f;
        for (int a = 0; a < arcs && !mesh.full(); ++a) {
            double start = this.phase * 1.7 + (double)a * (Math.PI * 2) / (double)arcs + (double)FxMarker.spark(epoch / 4L, a, 0) * 0.8;
            double sweep = 0.9 + 0.7 * (double)FxMarker.spark(epoch / 4L, a, 1);
            double low = y + (double)this.height * (0.1 + 0.5 * (double)FxMarker.spark(epoch / 3L, a, 2));
            double high = y + (double)this.height * (0.5 + 0.45 * (double)FxMarker.spark(epoch / 3L, a, 3));
            int color = MarkerMode.heat(look, look.pick((float)a / (float)arcs, now), Math.max(hot, 0.35f));
            float flicker = 0.55f + 0.45f * FxMarker.spark(epoch, a, 4);
            for (int s = 0; s <= 10; ++s) {
                float t = (float)s / 10.0f;
                boolean end = s == 0 || s == 10;
                double jag = end ? 0.0 : ((double)FxMarker.spark(epoch, a, 10 + s) - 0.5) * 0.22 * (double)grow;
                double lift = end ? 0.0 : ((double)FxMarker.spark(epoch, a, 40 + s) - 0.5) * 0.25 * (double)grow;
                double angle = start + sweep * (double)t;
                double r = (double)reach + jag;
                this.arcX[s] = (float)(x + Math.cos(angle) * r - mesh.originX);
                this.arcY[s] = (float)(low + (high - low) * (double)t + lift - mesh.originY);
                this.arcZ[s] = (float)(z + Math.sin(angle) * r - mesh.originZ);
            }
            float red = FxColor.red(color);
            float green = FxColor.green(color);
            float blue = FxColor.blue(color);
            float shine = alpha * flicker;
            for (int s = 0; s < 10; ++s) {
                if (halos && look.glow > 0.0f) {
                    FxRibbon.line(mesh, this.arcX[s], this.arcY[s], this.arcZ[s], this.arcX[s + 1], this.arcY[s + 1], this.arcZ[s + 1], 0.11f * grow, red, green, blue, shine * look.glow * 0.35f, shine * look.glow * 0.35f);
                }
                FxRibbon.line(mesh, this.arcX[s], this.arcY[s], this.arcZ[s], this.arcX[s + 1], this.arcY[s + 1], this.arcZ[s + 1], 0.026f * grow, red, green, blue, shine, shine);
            }
            for (int side = 0; side < 2; ++side) {
                double angle = start + sweep * (double)side;
                double py = side == 0 ? low : high;
                mesh.sprite(x + Math.cos(angle) * (double)reach, py, z + Math.sin(angle) * (double)reach, 0.07f * grow, 0.0f, 0, red, green, blue, alpha * flicker);
            }
        }
    }

    static float detail(FxMesh mesh, double x, double y, double z) {
        double dx = x - mesh.originX;
        double dy = y - mesh.originY;
        double dz = z - mesh.originZ;
        double distance = Math.sqrt(dx * dx + dy * dy + dz * dz);
        float share = distance > 24.0 ? 0.5f : (distance > 12.0 ? 0.75f : 1.0f);
        return FxScene.lowQuality() ? share * 0.6f : share;
    }

    static int arcs(int count, float boost) {
        return Math.max(2, Math.min(7, 2 + count / 6)) + (boost > 0.3f ? 2 : 0);
    }

    static float spark(long epoch, int arc, int salt) {
        int h = (int)(epoch * 2654435761L) ^ arc * -2048144789 ^ salt * -1028477387;
        h ^= h >>> 16;
        h *= 2146121005;
        h ^= h >>> 15;
        h *= -2073254261;
        h ^= h >>> 16;
        return (float)(h & 0xFFFFFF) / 1.6777216E7f;
    }

    private static float grow(FxLook look) {
        return 0.7f + (float)look.size * 0.06f;
    }

    static float modeGrow(FxLook look) {
        return 0.95f + (float)look.size * 0.11f;
    }
}

