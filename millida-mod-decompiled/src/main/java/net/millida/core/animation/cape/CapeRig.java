/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation.cape;

import net.millida.core.animation.cape.CapeMotion;
import net.millida.core.animation.cape.CapeSimulation;
import net.millida.core.animation.cape.StickSimulation;
import net.millida.core.animation.cape.StickSimulation3d;
import net.millida.core.animation.cape.StickSimulationDungeons;

public final class CapeRig {
    public static final int POINTS = 16;
    static final int CATCH_UP = 5;
    static final int SETTLE_TICKS = 5;
    static final float REST_PITCH = 6.0f;
    static final float WIND_SWING = 3.0f;
    static final float RECENTRE_AT = 4096.0f;
    private final Kind kind;
    private final CapeSimulation simulation;
    private final float[] above = new float[9];
    private final float[] here = new float[9];
    private long tick;
    private boolean laidOut;

    public CapeRig(Kind kind) {
        this.kind = kind;
        this.simulation = CapeRig.create(kind);
        this.simulation.init(16);
    }

    private static CapeSimulation create(Kind kind) {
        switch (kind.ordinal()) {
            case 1: {
                return new StickSimulation3d();
            }
            case 2: {
                return new StickSimulationDungeons();
            }
        }
        return new StickSimulation();
    }

    public Kind kind() {
        return this.kind;
    }

    CapeSimulation simulation() {
        return this.simulation;
    }

    public void advance(CapeMotion motion, long nanos, float gravity, float heightMultiplier, float strafeMultiplier) {
        long now = motion.tickAt(nanos);
        float g = CapeMotion.finite(gravity);
        float height = CapeMotion.finite(heightMultiplier);
        float strafe = CapeMotion.finite(strafeMultiplier);
        if (!this.laidOut || now < this.tick || now - this.tick > 5L) {
            this.settle(motion, g, height, strafe);
            this.tick = now;
            return;
        }
        while (this.tick < now) {
            this.step(motion, g, height, strafe);
            ++this.tick;
        }
        if (!this.simulation.finite()) {
            this.settle(motion, g, height, strafe);
        }
    }

    private void settle(CapeMotion motion, float gravity, float height, float strafe) {
        this.simulation.layOut();
        this.simulation.setSneaking(false);
        this.simulation.applyMovement(1.0f, 1.0f, 0.0f);
        for (int i = 0; i <= 5; ++i) {
            this.step(motion, gravity, height, strafe);
        }
        if (!this.simulation.finite()) {
            this.simulation.layOut();
        }
        this.laidOut = true;
    }

    private void step(CapeMotion motion, float gravity, float heightMultiplier, float strafeMultiplier) {
        float height = motion.underwater ? heightMultiplier * 2.0f : heightMultiplier;
        float rise = motion.rise();
        float fall = Math.max(0.0f, Math.min(1.0f, -rise * 10.0f));
        this.simulation.setGravity(motion.underwater ? gravity / 10.0f : gravity);
        boolean kick = motion.crouching && !this.simulation.isSneaking();
        float changeX = motion.forward() + fall + (kick ? 3.0f : 0.0f);
        float changeY = rise * height + (kick ? 1.0f : 0.0f);
        float changeZ = -motion.strafe() * strafeMultiplier;
        this.simulation.setSneaking(motion.crouching);
        float gravityX = 0.0f;
        float gravityY = -1.0f;
        if (motion.swimming) {
            double radians = Math.toRadians(motion.pitch + 90.0f);
            float cos = (float)Math.cos(radians);
            float sin = (float)Math.sin(radians);
            gravityX = -sin * gravityY;
            gravityY = cos * gravityY;
            float x = changeX;
            changeX = cos * x - sin * changeY;
            changeY = sin * x + cos * changeY;
        }
        this.simulation.setGravityDirection(gravityX, gravityY, 0.0f);
        this.simulation.applyMovement(changeX, changeY, changeZ);
        this.simulation.simulate();
        this.simulation.recentre(4096.0f);
    }

    public void pose(CapeMotion motion, long nanos, int pieces, float wind, float[] bends, float[] turns) {
        if (pieces < 1 || 16 % pieces != 0 || bends.length < pieces || turns.length < pieces * 2) {
            throw new IllegalArgumentException("16 points do not split into " + pieces + " pieces");
        }
        float delta = motion.partialAt(nanos);
        int span = 16 / pieces;
        for (int piece = 0; piece < pieces; ++piece) {
            int top = piece * span;
            int bottom = Math.min(top + span, 15);
            if (bottom == top) {
                top = bottom - 1;
            }
            float dx = this.simulation.lerpX(bottom, delta) - this.simulation.lerpX(top, delta);
            float dy = this.simulation.lerpY(bottom, delta) - this.simulation.lerpY(top, delta);
            float dz = this.simulation.lerpZ(bottom, delta) - this.simulation.lerpZ(top, delta);
            float length = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
            float back = 0.0f;
            float down = 1.0f;
            float side = 0.0f;
            if (length > 1.0E-4f && !Float.isNaN(length) && !Float.isInfinite(length)) {
                back = -dx / length;
                down = -dy / length;
                side = dz / length;
            }
            double swing = Math.toRadians(6.0f + CapeRig.windSwing(piece * span, nanos, motion.underwater, wind));
            float cos = (float)Math.cos(swing);
            float sin = (float)Math.sin(swing);
            float hangs = down * cos - back * sin;
            float trails = down * sin + back * cos;
            if (piece == 0) {
                float pitch;
                bends[0] = pitch = (float)Math.toDegrees(Math.atan2(trails, hangs));
                turns[0] = 0.0f;
                turns[1] = 0.0f;
                CapeRig.orientation(0.0f, (float)Math.toRadians(-pitch), this.above);
                continue;
            }
            CapeRig.orientation((float)Math.asin(CapeRig.clamp(-side)), (float)Math.atan2(-trails, hangs), this.here);
            CapeRig.joint(this.above, this.here, piece, bends, turns);
            System.arraycopy(this.here, 0, this.above, 0, 9);
        }
    }

    private static void orientation(float roll, float pitch, float[] out) {
        float cr = (float)Math.cos(roll);
        float sr = (float)Math.sin(roll);
        float cp = (float)Math.cos(pitch);
        float sp = (float)Math.sin(pitch);
        out[0] = cr;
        out[1] = -sr;
        out[2] = 0.0f;
        out[3] = cp * sr;
        out[4] = cp * cr;
        out[5] = -sp;
        out[6] = sp * sr;
        out[7] = sp * cr;
        out[8] = cp;
    }

    private static void joint(float[] parent, float[] child, int piece, float[] bends, float[] turns) {
        float r00 = parent[0] * child[0] + parent[3] * child[3] + parent[6] * child[6];
        float r10 = parent[1] * child[0] + parent[4] * child[3] + parent[7] * child[6];
        float r20 = parent[2] * child[0] + parent[5] * child[3] + parent[8] * child[6];
        float r21 = parent[2] * child[1] + parent[5] * child[4] + parent[8] * child[7];
        float r22 = parent[2] * child[2] + parent[5] * child[5] + parent[8] * child[8];
        float yaw = (float)Math.asin(CapeRig.clamp(-r20));
        float pitch = (float)Math.atan2(r21, r22);
        float roll = (float)Math.atan2(r10, r00);
        bends[piece] = (float)(-Math.toDegrees(pitch));
        turns[piece * 2] = (float)Math.toDegrees(yaw);
        turns[piece * 2 + 1] = (float)Math.toDegrees(roll);
    }

    public static float windSwing(int part, long nanos, boolean underwater, float strength) {
        if (!(strength > 0.0f) || Float.isInfinite(strength)) {
            return 0.0f;
        }
        long millis = Math.floorDiv(nanos, 1000000L);
        long highlighted = Math.floorMod(Math.floorDiv(millis, underwater ? 9L : 3L), 360L);
        float relative = (float)(part + 1) / 16.0f;
        return (float)(Math.sin(Math.toRadians(relative * 360.0f - (float)highlighted)) * 3.0 * (double)strength);
    }

    private static float clamp(float value) {
        if (Float.isNaN(value)) {
            return 0.0f;
        }
        return Math.max(-1.0f, Math.min(1.0f, value));
    }

    public static enum Kind {
        SIMPLE,
        FULL_3D,
        DUNGEONS;

    }
}

