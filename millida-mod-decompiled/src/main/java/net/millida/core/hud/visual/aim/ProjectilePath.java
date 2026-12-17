/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.aim;

import net.millida.core.hud.visual.scan.WorldProbe;

public final class ProjectilePath {
    public static final int MAX_TICKS = 160;
    public static final double MAX_DISTANCE = 160.0;
    static final double SUB_STEP = 0.3;
    static final double LAUNCH_DROP = 0.1;
    static final int REFINE_STEPS = 12;
    static final int BOW_FULL_TICKS = 20;
    static final float MIN_BOW_POWER = 0.1f;
    public static final String ARROW = "arrow";
    public static final String PEARL = "pearl";
    public static final String THROWN = "thrown";
    public static final String POTION = "potion";
    public static final String TRIDENT = "trident";

    private ProjectilePath() {
    }

    public static float bowPower(int useTicks) {
        float f = (float)useTicks / 20.0f;
        f = (f * f + f * 2.0f) / 3.0f;
        return Math.min(1.0f, f);
    }

    public static Kind kind(String item, String useKind, int useTicks) {
        if (item == null) {
            return null;
        }
        if ("bow".equals(item)) {
            if (!"BOW".equals(useKind) || useTicks <= 0) {
                return null;
            }
            float power = ProjectilePath.bowPower(useTicks);
            return power < 0.1f ? null : new Kind(ARROW, power * 3.0f, 0.05f, 0.99f, 0.6f, 0.0f);
        }
        if ("crossbow".equals(item)) {
            return new Kind(ARROW, 3.15f, 0.05f, 0.99f, 0.6f, 0.0f);
        }
        if (TRIDENT.equals(item)) {
            return "SPEAR".equals(useKind) && useTicks >= 10 ? new Kind(TRIDENT, 2.5f, 0.05f, 0.99f, 0.99f, 0.0f) : null;
        }
        if ("ender_pearl".equals(item)) {
            return new Kind(PEARL, 1.5f, 0.03f, 0.99f, 0.8f, 0.0f);
        }
        if ("snowball".equals(item) || "egg".equals(item) || "blue_egg".equals(item) || "brown_egg".equals(item)) {
            return new Kind(THROWN, 1.5f, 0.03f, 0.99f, 0.8f, 0.0f);
        }
        if ("splash_potion".equals(item) || "lingering_potion".equals(item)) {
            return new Kind(POTION, 0.5f, 0.05f, 0.99f, 0.8f, -20.0f);
        }
        if ("experience_bottle".equals(item)) {
            return new Kind(POTION, 0.7f, 0.07f, 0.99f, 0.8f, -20.0f);
        }
        return null;
    }

    public static void trace(Kind kind, double x, double y, double z, float yaw, float pitch, WorldProbe probe, Trace out) {
        out.count = 0;
        out.hit = false;
        double yawRadians = Math.toRadians(yaw);
        double pitchRadians = Math.toRadians(pitch + kind.pitchOffset);
        double flatPitch = Math.toRadians(pitch);
        double vx = -Math.sin(yawRadians) * Math.cos(flatPitch);
        double vy = -Math.sin(pitchRadians);
        double vz = Math.cos(yawRadians) * Math.cos(flatPitch);
        double length = Math.sqrt(vx * vx + vy * vy + vz * vz);
        vx = vx / length * (double)kind.speed;
        vy = vy / length * (double)kind.speed;
        vz = vz / length * (double)kind.speed;
        double px = x;
        double py = y - 0.1;
        double pz = z;
        ProjectilePath.put(out, px, py, pz);
        double travelled = 0.0;
        for (int tick = 0; tick < 160 && travelled < 160.0; ++tick) {
            double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
            int steps = Math.max(1, (int)Math.ceil(speed / 0.3));
            boolean wet = false;
            for (int s = 1; s <= steps; ++s) {
                int block;
                double t = (double)s / (double)steps;
                double cx = px + vx * t;
                double cy = py + vy * t;
                double cz = pz + vz * t;
                int n = block = probe == null ? 0 : probe.kind(ProjectilePath.floor(cx), ProjectilePath.floor(cy), ProjectilePath.floor(cz));
                if (ProjectilePath.stops(block)) {
                    double low = (double)(s - 1) / (double)steps;
                    double high = t;
                    for (int r = 0; r < 12; ++r) {
                        double mid = (low + high) * 0.5;
                        if (ProjectilePath.stops(probe == null ? 0 : probe.kind(ProjectilePath.floor(px + vx * mid), ProjectilePath.floor(py + vy * mid), ProjectilePath.floor(pz + vz * mid)))) {
                            high = mid;
                            continue;
                        }
                        low = mid;
                    }
                    out.hit = true;
                    out.hitX = px + vx * high;
                    out.hitY = py + vy * high;
                    out.hitZ = pz + vz * high;
                    ProjectilePath.put(out, out.hitX, out.hitY, out.hitZ);
                    return;
                }
                wet |= block == 2 || block == 3;
            }
            px += vx;
            py += vy;
            pz += vz;
            travelled += speed;
            float drag = wet ? kind.waterDrag : kind.drag;
            vx *= (double)drag;
            vy *= (double)drag;
            vz *= (double)drag;
            vy -= (double)kind.gravity;
            ProjectilePath.put(out, px, py, pz);
        }
    }

    static boolean stops(int block) {
        return block == 1 || block == 7 || block == 5 || block == 4;
    }

    private static void put(Trace out, double x, double y, double z) {
        if (out.count > 160) {
            return;
        }
        int at = out.count * 3;
        out.points[at] = x;
        out.points[at + 1] = y;
        out.points[at + 2] = z;
        ++out.count;
    }

    static int floor(double value) {
        int i = (int)value;
        return value < (double)i ? i - 1 : i;
    }

    public static final class Kind {
        public final String id;
        public final float speed;
        public final float gravity;
        public final float drag;
        public final float waterDrag;
        public final float pitchOffset;

        Kind(String id, float speed, float gravity, float drag, float waterDrag, float pitchOffset) {
            this.id = id;
            this.speed = speed;
            this.gravity = gravity;
            this.drag = drag;
            this.waterDrag = waterDrag;
            this.pitchOffset = pitchOffset;
        }
    }

    public static final class Trace {
        public final double[] points = new double[483];
        public int count;
        public boolean hit;
        public double hitX;
        public double hitY;
        public double hitZ;
    }
}

