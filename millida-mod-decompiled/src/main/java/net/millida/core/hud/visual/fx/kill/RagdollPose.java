/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.kill.Ragdoll;

final class RagdollPose {
    static final int PHYSICS = 0;
    static final int KNEES = 1;
    static final int KNOCKOUT = 2;
    static final int KNOCKBACK = 3;
    static final int TELEKINESIS = 4;
    static final int SOUL = 5;
    static final int KNEEL_MS = 380;
    static final int TOPPLE_FROM_MS = 750;
    static final int TOPPLE_MS = 420;
    static final int STAGGER_MS = 180;
    static final int KNOCKOUT_LAND_MS = 700;
    static final int KNOCKBACK_LAND_MS = 600;
    static final int SLIDE_MS = 350;
    static final float KNOCKBACK_REACH = 1.45f;
    static final float KNOCKBACK_SLIDE = 0.55f;
    static final float KNOCKBACK_APEX = 1.1f;
    static final int LIFT_MS = 850;
    static final float LIFT = 1.4f;
    static final int SOUL_MS = 1500;
    static final float SOUL_RISE = 2.4f;
    final float[][] rotation = new float[6][9];
    final float[][] centre = new float[6][3];
    private final float[] body = new float[9];
    private final float[] local = new float[9];
    private final float[] spare = new float[9];
    private float cx;
    private float cy;
    private float cz;

    RagdollPose() {
    }

    void pose(int motion, float ms, float scale, float push) {
        switch (motion) {
            case 1: {
                this.knees(ms);
                break;
            }
            case 2: {
                this.knockout(ms);
                break;
            }
            case 3: {
                this.knockback(ms, scale, push);
                break;
            }
            case 4: {
                this.telekinesis(ms, scale);
                break;
            }
            default: {
                this.soul(ms, scale);
            }
        }
        if (motion != 5) {
            this.ground();
        }
    }

    private void knees(float ms) {
        float kneel = FxEase.outQuad(FxEase.clamp(ms / 380.0f));
        float topple = FxEase.inQuad(FxEase.clamp((ms - 750.0f) / 420.0f));
        float landed = ms - 750.0f - 420.0f;
        float settle = landed > 0.0f ? 5.0f * (float)Math.exp(-landed / 110.0f) * (float)Math.abs(Math.sin(landed / 45.0f)) : 0.0f;
        this.turn(this.body, 12.0f * kneel + 76.0f * topple - settle, 0.0f, 0.0f);
        float hipY = 12.0f - 9.0f * kneel;
        this.place(0.0f, hipY + this.body[4] * 6.0f, this.body[7] * 6.0f);
        this.world(0, this.body);
        this.attach(1, 28.0f * kneel * (1.0f - topple), 70.0f * topple, 0.0f);
        this.attach(2, -12.0f * kneel * (1.0f - topple) - 8.0f * topple, 0.0f, -6.0f - 10.0f * topple);
        this.attach(3, -12.0f * kneel * (1.0f - topple) - 8.0f * topple, 0.0f, 6.0f + 10.0f * topple);
        this.turn(this.local, 82.0f * kneel, 0.0f, -4.0f * kneel);
        this.world(4, this.local);
        this.turn(this.local, 82.0f * kneel, 0.0f, 4.0f * kneel);
        this.world(5, this.local);
        this.assemble();
    }

    private void knockout(float ms) {
        float stagger = FxEase.outQuad(FxEase.clamp(ms / 180.0f));
        float fall = FxEase.inQuad(FxEase.clamp((ms - 180.0f) / 520.0f));
        float since = ms - 700.0f;
        float landed = since > 0.0f ? 1.0f - (float)Math.exp(-since / 80.0f) : 0.0f;
        float bounce = since > 0.0f ? 9.0f * (float)Math.exp(-since / 110.0f) * (float)Math.abs(Math.sin(since / 70.0f)) : 0.0f;
        this.turn(this.body, -8.0f * stagger - 82.0f * fall + bounce, 0.0f, 0.0f);
        this.place(this.body[1] * 18.0f, this.body[4] * 18.0f, this.body[7] * 18.0f);
        this.world(0, this.body);
        this.attach(1, -25.0f * stagger * (1.0f - fall) + 10.0f * landed, 35.0f * landed, 0.0f);
        float spread = 15.0f * stagger + 60.0f * fall + 10.0f * landed;
        this.attach(2, -40.0f * stagger * (1.0f - fall), 0.0f, -spread);
        this.attach(3, -40.0f * stagger * (1.0f - fall), 0.0f, spread);
        this.attach(4, 0.0f, 0.0f, -3.0f - 6.0f * landed);
        this.attach(5, 0.0f, 0.0f, 3.0f + 6.0f * landed);
        this.assemble();
    }

    private void knockback(float ms, float scale, float push) {
        float t = FxEase.clamp(ms / 600.0f);
        float flight = 1.0f - (float)Math.pow(1.0f - t, 1.5);
        float slide = FxEase.outQuad(FxEase.clamp((ms - 600.0f) / 350.0f));
        float reach = push * 1.45f / scale;
        float apex = 1.1f / scale;
        this.turn(this.body, -450.0f * flight, 0.0f, 0.0f);
        float arc = (float)Math.sin(Math.PI * (double)t);
        this.place(0.0f, 18.0f * (1.0f - t) + 3.0f * t + apex * 4.0f * t * (1.0f - t), -reach * t - 0.55f / scale * slide);
        this.world(0, this.body);
        this.attach(1, -20.0f * arc, 0.0f, 0.0f);
        float spread = 55.0f * arc + 75.0f * slide + (ms < 600.0f ? 15.0f * t : 15.0f);
        this.attach(2, -50.0f * arc, 0.0f, -spread);
        this.attach(3, -50.0f * arc, 0.0f, spread);
        this.attach(4, 15.0f * arc, 0.0f, -12.0f);
        this.attach(5, -15.0f * arc, 0.0f, 12.0f);
        this.assemble();
    }

    private void telekinesis(float ms, float scale) {
        float seconds = ms / 1000.0f;
        float rise = FxEase.outCubic(FxEase.clamp(ms / 850.0f)) * 1.4f / scale + (float)Math.sin(seconds * 3.2f) * 0.07f / scale * FxEase.clamp(ms / 850.0f);
        float lean = FxEase.inOutSine(FxEase.clamp(ms / 600.0f));
        float spin = (float)Math.toDegrees(0.9f * seconds + 0.9f * seconds * seconds);
        this.turn(this.body, -18.0f * lean, spin, 6.0f * (float)Math.sin(seconds * 2.2f));
        this.place(this.body[1] * 6.0f, 12.0f + rise + this.body[4] * 6.0f, this.body[7] * 6.0f);
        this.world(0, this.body);
        float sway = (float)Math.sin(seconds * 3.0f);
        this.attach(1, -35.0f * lean, 0.0f, 0.0f);
        this.attach(2, 12.0f * lean, 0.0f, -28.0f * lean - 6.0f * sway);
        this.attach(3, 12.0f * lean, 0.0f, 28.0f * lean + 6.0f * sway);
        this.attach(4, 10.0f * (float)Math.sin(seconds * 2.6f) * lean, 0.0f, -5.0f * lean);
        this.attach(5, -10.0f * (float)Math.sin(seconds * 2.6f) * lean, 0.0f, 5.0f * lean);
        this.assemble();
    }

    private void soul(float ms, float scale) {
        float t = FxEase.clamp(ms / 1500.0f);
        float rise = FxEase.outQuad(t) * 2.4f / scale;
        this.turn(this.body, -8.0f, 0.0f, 5.0f * (float)Math.sin(t * 6.0f));
        this.place(0.0f, 18.0f + rise, 0.0f);
        this.world(0, this.body);
        this.attach(1, -12.0f - 10.0f * t, 0.0f, 0.0f);
        this.attach(2, 0.0f, 0.0f, -12.0f - 30.0f * t);
        this.attach(3, 0.0f, 0.0f, 12.0f + 30.0f * t);
        this.attach(4, 6.0f * t, 0.0f, -3.0f);
        this.attach(5, 6.0f * t, 0.0f, 3.0f);
        this.assemble();
    }

    private void place(float x, float y, float z) {
        this.cx = x;
        this.cy = y;
        this.cz = z;
    }

    private void world(int part, float[] matrix) {
        System.arraycopy(matrix, 0, this.rotation[part], 0, 9);
    }

    private void attach(int part, float pitch, float yaw, float roll) {
        this.turn(this.local, pitch, yaw, roll);
        RagdollPose.multiply(this.body, this.local, this.rotation[part]);
    }

    private void assemble() {
        this.centre[0][0] = this.cx;
        this.centre[0][1] = this.cy;
        this.centre[0][2] = this.cz;
        for (int p = 1; p < 6; ++p) {
            float[] w = this.rotation[p];
            float[] anchor = Ragdoll.ANCHOR[p];
            float[] joint = Ragdoll.JOINT[p];
            for (int axis = 0; axis < 3; ++axis) {
                int row = axis * 3;
                this.centre[p][axis] = this.centre[0][axis] + this.body[row] * anchor[0] + this.body[row + 1] * anchor[1] + this.body[row + 2] * anchor[2] - (w[row] * joint[0] + w[row + 1] * joint[1] + w[row + 2] * joint[2]);
            }
        }
    }

    private void ground() {
        int p;
        float lowest = Float.MAX_VALUE;
        for (p = 0; p < 6; ++p) {
            float[] r = this.rotation[p];
            float hx = Ragdoll.SIZE[p][0] * 0.5f;
            float hy = Ragdoll.SIZE[p][1] * 0.5f;
            float hz = Ragdoll.SIZE[p][2] * 0.5f;
            float reach = Math.abs(r[3]) * hx + Math.abs(r[4]) * hy + Math.abs(r[5]) * hz;
            lowest = Math.min(lowest, this.centre[p][1] - reach);
        }
        if (lowest < 0.0f) {
            for (p = 0; p < 6; ++p) {
                float[] fArray = this.centre[p];
                fArray[1] = fArray[1] - lowest;
            }
        }
    }

    void turn(float[] out, float pitchDegrees, float yawDegrees, float rollDegrees) {
        float p = (float)Math.toRadians(pitchDegrees);
        float y = (float)Math.toRadians(yawDegrees);
        float r = (float)Math.toRadians(rollDegrees);
        float cp = (float)Math.cos(p);
        float sp = (float)Math.sin(p);
        float cy = (float)Math.cos(y);
        float sy = (float)Math.sin(y);
        float cr = (float)Math.cos(r);
        float sr = (float)Math.sin(r);
        this.spare[0] = cr;
        this.spare[1] = -sr;
        this.spare[2] = 0.0f;
        this.spare[3] = cp * sr;
        this.spare[4] = cp * cr;
        this.spare[5] = -sp;
        this.spare[6] = sp * sr;
        this.spare[7] = sp * cr;
        this.spare[8] = cp;
        out[0] = cy * this.spare[0] + sy * this.spare[6];
        out[1] = cy * this.spare[1] + sy * this.spare[7];
        out[2] = cy * this.spare[2] + sy * this.spare[8];
        out[3] = this.spare[3];
        out[4] = this.spare[4];
        out[5] = this.spare[5];
        out[6] = -sy * this.spare[0] + cy * this.spare[6];
        out[7] = -sy * this.spare[1] + cy * this.spare[7];
        out[8] = -sy * this.spare[2] + cy * this.spare[8];
    }

    static void multiply(float[] left, float[] right, float[] out) {
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 3; ++col) {
                out[row * 3 + col] = left[row * 3] * right[col] + left[row * 3 + 1] * right[3 + col] + left[row * 3 + 2] * right[6 + col];
            }
        }
    }
}

