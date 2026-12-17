/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;

public final class FxAura {
    public static final String SPIRAL = "spiral";
    public static final String RINGS = "rings";
    public static final String ORBIT = "orbit";
    public static final String TENTACLES = "tentacles";
    public static final String WINGS = "wings";
    public static final String TORNADO = "tornado";
    public static final String HEARTS = "hearts";
    public static final String HALO = "halo";
    public static final String HAT = "hat";
    public static final String GHOST_HAT = "ghostHat";
    public static final String STAR = "star";
    public static final String SPIRITS = "spirits";
    static final double TAU = Math.PI * 2;
    static final int TAIL_STEPS = 10;
    static final int RING_STEPS = 36;
    static final int RINGS_COUNT = 3;
    static final int ORBITS = 3;
    static final long MAX_STEP_MS = 100L;
    static final int TENTACLE_STEPS = 18;
    static final int FEATHERS = 5;
    static final int FEATHER_STEPS = 10;
    static final float TURN_RATE = 10.0f;
    static final int HAT_RIBS = 16;
    static final float HAT_RISE = 0.32f;
    static final int CONE_SIDES = 24;
    static final float HAT_FILL = 0.3f;
    static final float GHOST_FILL = 0.22f;
    static final int STAR_TIPS = 5;
    static final float STAR_INNER = 0.42f;
    static final float STAR_LIFT = 0.75f;
    static final int GHOST_MOTES = 6;
    static final double HEAD_PIVOT = 0.3;
    static final float HEAD_RATE = 12.0f;
    static final int SPIRITS_MIN = 3;
    static final int SPIRITS_MAX = 8;
    static final int SPIRIT_TAIL = 24;
    static final double SPIRIT_STEP = 0.025;
    private double phase;
    private long lastFrame;
    private float yaw;
    private float facing;
    private boolean faced;
    private float headYaw;
    private float headPitch;
    private boolean headed;
    private double hx;
    private double hy;
    private double hz;
    private final float[] starX = new float[11];
    private final float[] starY = new float[11];
    private final float[] starZ = new float[11];

    public void reset() {
        this.lastFrame = 0L;
        this.faced = false;
        this.headed = false;
    }

    public void facing(float bodyYawDegrees) {
        this.yaw = bodyYawDegrees;
    }

    static float approach(float from, float to, float share) {
        float delta = to - from;
        delta -= 360.0f * (float)Math.floor((delta + 180.0f) / 360.0f);
        return from + delta * share;
    }

    public static float radius(int size) {
        return 0.55f + (float)Math.max(1, size) * 0.04f;
    }

    static float moteSize(int size) {
        return 0.045f + (float)Math.max(1, size) * 0.008f;
    }

    static double pace(int speed) {
        return 0.6 + (double)Math.max(1, speed) * 0.25;
    }

    public void draw(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        long step = this.lastFrame == 0L ? 0L : Math.max(0L, Math.min(100L, now - this.lastFrame));
        this.lastFrame = now;
        this.phase += (double)step / 1000.0 * FxAura.pace(look.speed);
        this.facing = this.faced ? FxAura.approach(this.facing, this.yaw, Math.min(1.0f, (float)step / 1000.0f * 10.0f)) : this.yaw;
        this.faced = true;
        this.readHead(step);
        if (look.is(TENTACLES)) {
            this.tentacles(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(WINGS)) {
            this.wings(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(TORNADO)) {
            this.tornado(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(HALO)) {
            this.halo(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(HAT)) {
            this.hat(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(GHOST_HAT)) {
            this.ghostHat(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(STAR)) {
            this.star(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(SPIRITS)) {
            this.spirits(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(HEARTS)) {
            this.hearts(mesh, look, x, y, z, height, now, halos);
        } else if (look.is(RINGS)) {
            this.rings(mesh, ribbon, look, x, y, z, height, now, halos);
        } else if (look.is(ORBIT)) {
            this.orbits(mesh, ribbon, look, x, y, z, height, now, halos);
        } else {
            this.spiral(mesh, ribbon, look, x, y, z, height, now, halos);
        }
    }

    static double rise(int index, int count, double phase) {
        double u = (double)index / (double)count + phase * 0.25;
        return u - Math.floor(u);
    }

    private void spiral(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        int motes = Math.max(2, Math.min(24, look.count));
        float radius = FxAura.radius(look.size);
        float mote = FxAura.moteSize(look.size);
        for (int i = 0; i < motes && !mesh.full(); ++i) {
            double back;
            int strand = i % 2;
            double u = FxAura.rise(i / 2, (motes + 1) / 2, this.phase);
            float fade = (float)Math.sin(Math.PI * u);
            if (fade <= 0.02f) continue;
            int color = look.pick((float)u, now);
            ribbon.begin();
            double headX = 0.0;
            double headY = 0.0;
            double headZ = 0.0;
            for (int s = 0; s <= 10 && !((back = u - (double)s * 0.012) < 0.0); ++s) {
                double angle = this.phase * 2.4 + back * (Math.PI * 2) * 1.5 + (double)strand * Math.PI;
                float reach = radius * (1.0f - 0.25f * (float)back);
                double px = x + Math.cos(angle) * (double)reach;
                double py = y + back * (double)height * 1.05;
                double pz = z + Math.sin(angle) * (double)reach;
                float k = (float)s / 10.0f;
                ribbon.add(mesh, px, py, pz, mote * 0.6f * (1.0f - k * 0.8f), color, fade * (1.0f - k) * (1.0f - k));
                if (s != 0) continue;
                headX = px;
                headY = py;
                headZ = pz;
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 3.0f, fade * look.glow * 0.3f, false);
            }
            ribbon.flush(mesh, 1.0f, 0.9f, false);
            FxAura.glow(mesh, look, headX, headY, headZ, mote, color, fade, halos);
        }
    }

    private void rings(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        float radius = FxAura.radius(look.size);
        int beads = Math.max(2, Math.min(12, look.count / 2));
        float mote = FxAura.moteSize(look.size);
        for (int r = 0; r < 3 && !mesh.full(); ++r) {
            double a;
            double u = FxAura.rise(r, 3, this.phase * 0.6);
            float fade = (float)Math.sin(Math.PI * u);
            if (fade <= 0.02f) continue;
            double level = y + u * (double)height * 1.05;
            float reach = radius * (0.85f + 0.3f * (float)Math.sin(Math.PI * u));
            ribbon.begin();
            for (int i = 0; i <= 36; ++i) {
                a = Math.PI * 2 * (double)i / 36.0 + this.phase * (r % 2 == 0 ? 1.2 : -1.2);
                float t = (float)i / 36.0f;
                float wave = t < 0.5f ? t * 2.0f : (1.0f - t) * 2.0f;
                ribbon.add(mesh, x + Math.cos(a) * (double)reach, level, z + Math.sin(a) * (double)reach, mote * 0.35f, look.pick(wave, now), fade * 0.8f);
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 4.0f, fade * look.glow * 0.3f, false);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
            for (int b = 0; b < beads; ++b) {
                a = Math.PI * 2 * (double)b / (double)beads + this.phase * (r % 2 == 0 ? 1.2 : -1.2);
                int color = look.pick((float)b / (float)beads, now);
                FxAura.glow(mesh, look, x + Math.cos(a) * (double)reach, level, z + Math.sin(a) * (double)reach, mote * 0.8f, color, fade, halos);
            }
        }
    }

    private void orbits(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        float radius = FxAura.radius(look.size) * 1.1f;
        float mote = FxAura.moteSize(look.size);
        int steps = Math.max(8, Math.min(28, look.count + 4));
        double middle = y + (double)height * 0.55;
        for (int o = 0; o < 3 && !mesh.full(); ++o) {
            double tilt = (double)(o - 1) * 1.05;
            double turn = (double)o * (Math.PI * 2) / 3.0;
            int color = look.pick((float)o / 3.0f, now);
            ribbon.begin();
            double headX = 0.0;
            double headY = 0.0;
            double headZ = 0.0;
            for (int s = 0; s <= steps; ++s) {
                double a = this.phase * 2.6 * (double)(o % 2 == 0 ? 1 : -1) + (double)o * 2.1 - (double)s * 0.1 * (double)(o % 2 == 0 ? 1 : -1);
                double cx = Math.cos(a) * (double)radius;
                double cz = Math.sin(a) * (double)radius;
                double py = cz * Math.sin(tilt);
                double tz = cz * Math.cos(tilt);
                double px = cx * Math.cos(turn) - tz * Math.sin(turn);
                double pz = cx * Math.sin(turn) + tz * Math.cos(turn);
                float k = (float)s / (float)steps;
                ribbon.add(mesh, x + px, middle + py, z + pz, mote * 0.7f * (1.0f - k), look.pick(k, now), 1.0f - k);
                if (s != 0) continue;
                headX = x + px;
                headY = middle + py;
                headZ = z + pz;
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 3.0f, look.glow * 0.3f, false);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
            FxAura.glow(mesh, look, headX, headY, headZ, mote * 1.2f, color, 1.0f, halos);
        }
    }

    private void tentacles(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        double turn = Math.toRadians(this.facing);
        double fx = -Math.sin(turn);
        double fz = Math.cos(turn);
        double sx = -Math.cos(turn);
        double sz = -Math.sin(turn);
        float scale = 0.7f + (float)look.size * 0.06f;
        float length = 1.5f * scale;
        int arms = Math.max(2, Math.min(8, look.count / 3));
        for (int arm = 0; arm < arms && !mesh.full(); ++arm) {
            float side = ((float)arm / (float)(arms - 1) - 0.5f) * 2.0f;
            boolean upper = arm % 2 == 0;
            double baseX = x - fx * 0.22 + sx * (double)side * 0.12;
            double baseY = y + (double)height * (upper ? 0.68 : 0.55);
            double baseZ = z - fz * 0.22 + sz * (double)side * 0.12;
            double outX = -fx * 0.55 + sx * (double)side * 0.85;
            double outY = upper ? 0.55 : 0.05;
            double outZ = -fz * 0.55 + sz * (double)side * 0.85;
            double sway = this.phase * 1.6 + (double)arm * 1.3;
            ribbon.begin();
            for (int s = 0; s <= 18; ++s) {
                float t = (float)s / 18.0f;
                double curl = Math.sin((double)t * Math.PI * 1.3 + sway) * 0.28 * (double)t;
                double lift = Math.cos((double)t * Math.PI * 0.9 + sway * 0.7) * 0.18 * (double)t - 0.25 * (double)t * (double)t;
                double px = baseX + outX * (double)t * (double)length + sx * curl - fx * curl * 0.3;
                double py = baseY + outY * (double)t * (double)length + lift;
                double pz = baseZ + outZ * (double)t * (double)length + sz * curl - fz * curl * 0.3;
                float width = (0.12f - 0.095f * t) * scale;
                ribbon.add(mesh, px, py, pz, width, look.pick(t, now), 1.0f - t * 0.35f);
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 2.6f, look.glow * 0.35f, false);
            }
            ribbon.flush(mesh, 1.0f, 1.0f, false);
        }
    }

    private void wings(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        double turn = Math.toRadians(this.facing);
        double fx = -Math.sin(turn);
        double fz = Math.cos(turn);
        double sx = -Math.cos(turn);
        double sz = -Math.sin(turn);
        float scale = 0.7f + (float)look.size * 0.06f;
        double flap = Math.sin(this.phase * 2.2) * 0.28;
        for (int wing = -1; wing <= 1 && !mesh.full(); wing += 2) {
            double rootX = x - fx * 0.2 + sx * (double)wing * 0.1;
            double rootY = y + (double)height * 0.76;
            double rootZ = z - fz * 0.2 + sz * (double)wing * 0.1;
            for (int f = 0; f < 5; ++f) {
                float share = (float)f / 4.0f;
                double rise = 1.15 - (double)share * 1.0 + flap;
                double reach = (1.3 - (double)share * 0.45) * (double)scale;
                double back = 0.35 + (double)share * 0.25;
                ribbon.begin();
                for (int s = 0; s <= 10; ++s) {
                    float t = (float)s / 10.0f;
                    double spread = Math.cos(rise) * (double)t * reach;
                    double up = Math.sin(rise) * (double)t * reach - 0.18 * (double)t * (double)t * reach;
                    double px = rootX + sx * (double)wing * spread - fx * back * (double)t;
                    double py = rootY + up;
                    double pz = rootZ + sz * (double)wing * spread - fz * back * (double)t;
                    float width = (0.05f + 0.02f * (1.0f - share)) * scale * (1.0f - t * 0.7f);
                    ribbon.add(mesh, px, py, pz, width, look.pick(share * 0.6f + t * 0.4f, now), 0.85f * (1.0f - t * 0.3f));
                }
                if (halos && look.glow > 0.0f) {
                    ribbon.flush(mesh, 2.8f, look.glow * 0.3f, false);
                }
                ribbon.flush(mesh, 1.0f, 1.0f, false);
            }
        }
    }

    private void tornado(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        int motes = Math.max(4, Math.min(48, look.count * 2));
        float mote = FxAura.moteSize(look.size) * 0.8f;
        float top = FxAura.radius(look.size) * 1.4f;
        int tail = 5;
        for (int i = 0; i < motes && !mesh.full(); ++i) {
            double back;
            double u = FxAura.rise(i, motes, this.phase * 1.6);
            float fade = (float)Math.sin(Math.PI * u);
            if (fade <= 0.02f) continue;
            int color = look.pick((float)u, now);
            ribbon.begin();
            double headX = 0.0;
            double headY = 0.0;
            double headZ = 0.0;
            for (int s = 0; s <= tail && !((back = u - (double)s * 0.01) < 0.0); ++s) {
                double angle = this.phase * 5.0 + back * (Math.PI * 2) * 2.5 + (double)i * 2.39996;
                double reach = 0.15 + (double)top * back;
                double px = x + Math.cos(angle) * reach;
                double py = y + back * (double)height * 1.2;
                double pz = z + Math.sin(angle) * reach;
                float k = (float)s / (float)tail;
                ribbon.add(mesh, px, py, pz, mote * 0.5f * (1.0f - k), color, fade * (1.0f - k));
                if (s != 0) continue;
                headX = px;
                headY = py;
                headZ = pz;
            }
            ribbon.flush(mesh, 1.0f, 0.9f, false);
            FxAura.glow(mesh, look, headX, headY, headZ, mote, color, fade, halos);
        }
    }

    private void hearts(FxMesh mesh, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        int count = Math.max(2, Math.min(12, look.count / 2));
        float radius = FxAura.radius(look.size);
        float size = FxAura.moteSize(look.size) * 2.6f;
        for (int i = 0; i < count && !mesh.full(); ++i) {
            double angle = this.phase * 1.4 + Math.PI * 2 * (double)i / (double)count;
            double bob = Math.sin(this.phase * 2.0 + (double)i * 1.7) * 0.12;
            double px = x + Math.cos(angle) * (double)radius;
            double py = y + (double)height * 0.6 + bob;
            double pz = z + Math.sin(angle) * (double)radius;
            int color = look.pick((float)i / (float)count, now);
            float r = FxColor.red(color);
            float g = FxColor.green(color);
            float b = FxColor.blue(color);
            if (halos && look.glow > 0.0f) {
                mesh.sprite(px, py, pz, size * 2.0f, 0.0f, 0, r, g, b, look.glow * 0.4f);
            }
            float beat = 1.0f + 0.12f * (float)Math.max(0.0, Math.sin(this.phase * 6.0 + (double)i));
            mesh.sprite(px, py, pz, size * beat, 0.0f, 3, r, g, b, 1.0f);
        }
    }

    static float haloRadius(int size) {
        return 0.22f + (float)Math.max(1, size) * 0.012f;
    }

    static float hatRadius(int size) {
        return 0.42f + (float)Math.max(1, size) * 0.03f;
    }

    private void spirits(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        int count = Math.max(3, Math.min(8, look.count / 3));
        float radius = FxAura.radius(look.size);
        float mote = FxAura.moteSize(look.size);
        for (int i = 0; i < count && !mesh.full(); ++i) {
            int color = look.pick((float)i / (float)count, now);
            double headX = 0.0;
            double headY = 0.0;
            double headZ = 0.0;
            ribbon.begin();
            for (int s = 0; s <= 24; ++s) {
                double at = this.phase - (double)s * 0.025;
                double turn = (0.9 + 0.25 * (double)(i % 3)) * (i % 2 == 0 ? 1.0 : -1.0);
                double angle = at * turn * 1.6 + (double)i * (Math.PI * 2) / (double)count;
                double reach = (double)radius * (1.25 + 0.35 * Math.sin(at * 0.7 + (double)i * 1.9));
                double px = x + Math.cos(angle) * reach;
                double py = y + (double)height * (0.5 + 0.42 * Math.sin(at * (1.1 + 0.15 * (double)(i % 4)) + (double)i * 2.3));
                double pz = z + Math.sin(angle) * reach;
                float k = (float)s / 24.0f;
                float left = 1.0f - k;
                ribbon.add(mesh, px, py, pz, mote * 0.75f * left, color, left * left);
                if (s != 0) continue;
                headX = px;
                headY = py;
                headZ = pz;
            }
            if (halos && look.glow > 0.0f) {
                ribbon.flush(mesh, 3.2f, look.glow * 0.3f, false);
            }
            ribbon.flush(mesh, 1.0f, 0.85f, false);
            float pulse = 0.8f + 0.2f * (float)Math.sin(this.phase * 3.0 + (double)i * 1.7);
            FxAura.glow(mesh, look, headX, headY, headZ, mote * 1.6f, color, pulse, halos);
        }
    }

    private void halo(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        float radius = FxAura.haloRadius(look.size);
        float mote = FxAura.moteSize(look.size);
        double level = y + (double)height + 0.18 + Math.sin(this.phase * 1.8) * 0.03;
        double tilt = Math.sin(this.phase * 0.9) * 0.08;
        ribbon.begin();
        for (int i = 0; i <= 36; ++i) {
            double a = Math.PI * 2 * (double)i / 36.0;
            float t = (float)i / 36.0f;
            float wave = t < 0.5f ? t * 2.0f : (1.0f - t) * 2.0f;
            double px = Math.cos(a) * (double)radius;
            double pz = Math.sin(a) * (double)radius;
            ribbon.add(mesh, x + px, level + px * tilt, z + pz, mote * 0.55f, look.pick(wave, now), 0.95f);
        }
        if (halos && look.glow > 0.0f) {
            ribbon.flush(mesh, 3.4f, look.glow * 0.35f, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
        int beads = Math.max(2, Math.min(12, look.count / 2));
        for (int b = 0; b < beads; ++b) {
            double a = Math.PI * 2 * (double)b / (double)beads + this.phase * 1.5;
            double px = Math.cos(a) * (double)radius;
            double pz = Math.sin(a) * (double)radius;
            float pulse = 0.6f + 0.4f * (float)Math.sin(this.phase * 4.0 + (double)b * 1.3);
            FxAura.glow(mesh, look, x + px, level + px * tilt, z + pz, mote * 0.7f, look.pick((float)b / (float)beads, now), pulse, halos);
        }
    }

    private void hat(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        float radius = FxAura.hatRadius(look.size);
        float mote = FxAura.moteSize(look.size);
        double pivot = y + (double)height - 0.3;
        double brim = 0.32;
        double tip = brim + (double)0.32f;
        this.head(x, pivot, z, 0.0, tip, 0.0);
        double tipX = this.hx;
        double tipY = this.hy;
        double tipZ = this.hz;
        float tx = (float)(tipX - mesh.originX);
        float ty = (float)(tipY - mesh.originY);
        float tz = (float)(tipZ - mesh.originZ);
        double spin = this.phase * 0.8;
        this.cone(mesh, look, x, pivot, z, brim, tip, radius, spin, 0.3f, 0.0f, now);
        for (int i = 0; i < 16 && !mesh.full(); ++i) {
            double a = spin + Math.PI * 2 * (double)i / 16.0;
            int color = look.pick(FxAura.wave((float)i / 16.0f), now);
            this.head(x, pivot, z, Math.cos(a) * (double)radius, brim, Math.sin(a) * (double)radius);
            float bx = (float)(this.hx - mesh.originX);
            float by = (float)(this.hy - mesh.originY);
            float bz = (float)(this.hz - mesh.originZ);
            float r = FxColor.red(color);
            float g = FxColor.green(color);
            float b = FxColor.blue(color);
            if (halos && look.glow > 0.0f) {
                FxRibbon.line(mesh, bx, by, bz, tx, ty, tz, mote * 1.4f, r, g, b, look.glow * 0.2f, look.glow * 0.1f);
            }
            FxRibbon.line(mesh, bx, by, bz, tx, ty, tz, mote * 0.35f, r, g, b, 0.75f, 0.35f);
        }
        this.brimRing(mesh, ribbon, look, x, pivot, z, brim, radius, spin, mote * 0.45f, 1.0f, 0.0f, now);
        if (halos && look.glow > 0.0f) {
            ribbon.flush(mesh, 3.0f, look.glow * 0.35f, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
        FxAura.glow(mesh, look, tipX, tipY, tipZ, mote * 1.1f, look.pick(0.0f, now), 1.0f, halos);
    }

    private void brimRing(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double pivot, double z, double brim, float radius, double spin, float width, float alpha, float whiten, long now) {
        ribbon.begin();
        for (int i = 0; i <= 36; ++i) {
            double a = spin + Math.PI * 2 * (double)i / 36.0;
            this.head(x, pivot, z, Math.cos(a) * (double)radius, brim, Math.sin(a) * (double)radius);
            ribbon.add(mesh, this.hx, this.hy, this.hz, width, FxColor.hot(look.pick(FxAura.wave((float)i / 36.0f), now), whiten), alpha);
        }
    }

    static float wave(float t) {
        return t < 0.5f ? t * 2.0f : (1.0f - t) * 2.0f;
    }

    static float sheen(double angle, double light) {
        double c = Math.cos(angle - light);
        return c <= 0.0 ? 0.0f : (float)(c * c * c * c) * 1.2f;
    }

    private void readHead(long step) {
        Hud hud = HudHooks.hud();
        HudSnapshot game = hud == null ? null : hud.game();
        float wantedYaw = game == null ? this.yaw : game.yaw;
        float wantedPitch = game == null ? 0.0f : Math.max(-90.0f, Math.min(90.0f, game.pitch));
        float share = this.headed ? Math.min(1.0f, (float)step / 1000.0f * 12.0f) : 1.0f;
        this.headYaw = FxAura.approach(this.headYaw, wantedYaw, share);
        this.headPitch += (wantedPitch - this.headPitch) * share;
        this.headed = true;
    }

    private void head(double px, double py, double pz, double lx, double ly, double lz) {
        double pitch = Math.toRadians(this.headPitch);
        double cp = Math.cos(pitch);
        double sp = Math.sin(pitch);
        double y1 = ly * cp - lz * sp;
        double z1 = ly * sp + lz * cp;
        double turn = -Math.toRadians(this.headYaw);
        double cw = Math.cos(turn);
        double sw = Math.sin(turn);
        this.hx = px + lx * cw + z1 * sw;
        this.hy = py + y1;
        this.hz = pz - lx * sw + z1 * cw;
    }

    private void cone(FxMesh mesh, FxLook look, double x, double pivot, double z, double brim, double tip, float radius, double spin, float fill, float whiten, long now) {
        this.head(x, pivot, z, 0.0, tip, 0.0);
        float tx = (float)(this.hx - mesh.originX);
        float ty = (float)(this.hy - mesh.originY);
        float tz = (float)(this.hz - mesh.originZ);
        double light = this.phase * 1.6;
        int top = FxColor.hot(look.pick(1.0f, now), Math.max(0.35f, whiten));
        float topAlpha = fill * 0.35f;
        this.head(x, pivot, z, Math.cos(spin) * (double)radius, brim, Math.sin(spin) * (double)radius);
        float lastX = (float)(this.hx - mesh.originX);
        float lastY = (float)(this.hy - mesh.originY);
        float lastZ = (float)(this.hz - mesh.originZ);
        for (int i = 0; i < 24 && !mesh.full(); ++i) {
            double a0 = spin + Math.PI * 2 * (double)i / 24.0;
            double a1 = spin + Math.PI * 2 * (double)(i + 1) / 24.0;
            int c0 = FxColor.hot(look.pick(FxAura.wave((float)i / 24.0f), now), whiten);
            int c1 = FxColor.hot(look.pick(FxAura.wave((float)(i + 1) / 24.0f), now), whiten);
            this.head(x, pivot, z, Math.cos(a1) * (double)radius, brim, Math.sin(a1) * (double)radius);
            float nextX = (float)(this.hx - mesh.originX);
            float nextY = (float)(this.hy - mesh.originY);
            float nextZ = (float)(this.hz - mesh.originZ);
            mesh.patch(lastX, lastY, lastZ, c0, fill * (1.0f + FxAura.sheen(a0, light)), nextX, nextY, nextZ, c1, fill * (1.0f + FxAura.sheen(a1, light)), tx, ty, tz, top, topAlpha, tx, ty, tz, top, topAlpha);
            lastX = nextX;
            lastY = nextY;
            lastZ = nextZ;
        }
    }

    private void ghostHat(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        float radius = FxAura.hatRadius(look.size);
        float mote = FxAura.moteSize(look.size);
        double pivot = y + (double)height - 0.3;
        double brim = 0.38 + Math.sin(this.phase * 1.5) * 0.04;
        double tip = brim + 0.3519999921321869;
        double spin = this.phase * 0.5;
        float breath = 0.75f + 0.25f * (float)Math.sin(this.phase * 2.2);
        this.cone(mesh, look, x, pivot, z, brim, tip, radius, spin, 0.22f * breath, 0.45f, now);
        this.brimRing(mesh, ribbon, look, x, pivot, z, brim, radius, spin, mote * 0.3f, 0.6f * breath, 0.45f, now);
        if (halos && look.glow > 0.0f) {
            ribbon.flush(mesh, 4.0f, look.glow * 0.3f * breath, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
        for (int i = 0; i < 6 && !mesh.full(); ++i) {
            double u = FxAura.rise(i, 6, this.phase * 0.7);
            float fade = (float)Math.sin(Math.PI * u) * 0.7f;
            if (fade <= 0.02f) continue;
            double a = spin * 2.0 + (double)i * 2.39996;
            double reach = (double)radius * (1.0 - u * 0.5);
            this.head(x, pivot, z, Math.cos(a) * reach, brim + u * 0.5, Math.sin(a) * reach);
            int color = FxColor.hot(look.pick((float)u, now), 0.5f);
            FxAura.glow(mesh, look, this.hx, this.hy, this.hz, mote * 0.6f, color, fade, halos);
        }
        this.head(x, pivot, z, 0.0, tip, 0.0);
        FxAura.glow(mesh, look, this.hx, this.hy, this.hz, mote * 0.9f, FxColor.hot(look.pick(1.0f, now), 0.5f), 0.6f * breath, halos);
    }

    private void star(FxMesh mesh, FxRibbon ribbon, FxLook look, double x, double y, double z, float height, long now, boolean halos) {
        int j;
        float outer = FxAura.haloRadius(look.size) * 1.05f;
        float inner = outer * 0.42f;
        float mote = FxAura.moteSize(look.size);
        double middle = y + (double)height + 0.75 + Math.sin(this.phase * 1.8) * 0.04;
        double turn = this.phase * 1.1;
        float rx = (float)Math.cos(turn);
        float rz = (float)Math.sin(turn);
        int points = 10;
        for (int j2 = 0; j2 <= points; ++j2) {
            double theta = Math.PI * 2 * (double)j2 / (double)points;
            float r = j2 % 2 == 0 ? outer : inner;
            float side = r * (float)Math.sin(theta);
            this.starX[j2] = (float)(x + (double)(rx * side) - mesh.originX);
            this.starY[j2] = (float)(middle + (double)r * Math.cos(theta) - mesh.originY);
            this.starZ[j2] = (float)(z + (double)(rz * side) - mesh.originZ);
        }
        float cx = (float)(x - mesh.originX);
        float cy = (float)(middle - mesh.originY);
        float cz = (float)(z - mesh.originZ);
        int core = FxColor.hot(look.pick(0.0f, now), 0.5f);
        for (j = 0; j < points && !mesh.full(); ++j) {
            int a = look.pick(FxAura.wave((float)j / (float)points), now);
            int b = look.pick(FxAura.wave((float)(j + 1) / (float)points), now);
            mesh.patch(cx, cy, cz, core, 0.35f, this.starX[j], this.starY[j], this.starZ[j], a, 0.15f, this.starX[j + 1], this.starY[j + 1], this.starZ[j + 1], b, 0.15f, this.starX[j + 1], this.starY[j + 1], this.starZ[j + 1], b, 0.15f);
        }
        ribbon.begin();
        for (j = 0; j <= points; ++j) {
            ribbon.add(mesh, (double)this.starX[j] + mesh.originX, (double)this.starY[j] + mesh.originY, (double)this.starZ[j] + mesh.originZ, mote * 0.45f, look.pick(FxAura.wave((float)j / (float)points), now), 1.0f);
        }
        if (halos && look.glow > 0.0f) {
            ribbon.flush(mesh, 3.4f, look.glow * 0.35f, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
        for (j = 0; j < points; j += 2) {
            float pulse = 0.55f + 0.45f * (float)Math.sin(this.phase * 5.0 + (double)j * 1.3);
            FxAura.glow(mesh, look, (double)this.starX[j] + mesh.originX, (double)this.starY[j] + mesh.originY, (double)this.starZ[j] + mesh.originZ, mote * 0.6f, look.pick((float)j / (float)points, now), pulse, halos);
        }
        FxAura.glow(mesh, look, x, middle, z, mote * 1.4f, look.pick(0.0f, now), 0.9f, halos);
    }

    private static void glow(FxMesh mesh, FxLook look, double x, double y, double z, float size, int color, float alpha, boolean halos) {
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        if (halos && look.glow > 0.0f) {
            mesh.sprite(x, y, z, size * 3.2f, 0.0f, 0, r, g, b, alpha * look.glow * 0.5f);
        }
        int hot = FxColor.hot(color, 0.45f);
        mesh.sprite(x, y, z, size * 1.3f, 0.0f, 0, FxColor.red(hot), FxColor.green(hot), FxColor.blue(hot), alpha);
    }
}

