/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.kill;

import net.millida.core.hud.visual.fx.kill.KillBodies;
import net.millida.core.hud.visual.fx.kill.KillModel;
import net.millida.core.hud.visual.fx.kill.KillModels;
import net.millida.core.hud.visual.fx.kill.KillProp;
import net.millida.core.model.MeshPose;

public final class KillProps {
    public static final int SLOTS = 40;
    public static final int FLOATS = 9;
    static final int MAX_BATCHES = 24;
    static final float GROUND = 1.5f;
    private static final KillProps CLIENT;
    private static KillProps target;
    private final KillProp[] props = new KillProp[40];
    private final KillModel[] batchModel = new KillModel[24];
    private final boolean[] batchAdditive = new boolean[24];
    private final int[] batchQuads = new int[24];
    private final float[][] batchVertices = new float[24][];
    private final float[] matrix = new float[9];
    private int batches;

    KillProps() {
        for (int i = 0; i < 40; ++i) {
            this.props[i] = new KillProp();
        }
    }

    public static KillProps client() {
        return CLIENT;
    }

    public static void into(KillProps own) {
        target = own == null ? CLIENT : own;
    }

    public static KillProps apart() {
        return new KillProps();
    }

    public static boolean previewing() {
        return target != CLIENT;
    }

    static KillProps target() {
        return target;
    }

    KillProp add(String modelName, KillProp.Motion motion, long born, int lifeMs, double x, double y, double z, float heading, float size) {
        KillModel model = KillModels.get(modelName);
        if (model == null) {
            return null;
        }
        KillProp slot = this.props[0];
        for (KillProp prop : this.props) {
            if (!prop.active()) {
                slot = prop;
                break;
            }
            if (prop.born >= slot.born) continue;
            slot = prop;
        }
        slot.model = model;
        slot.motion = motion;
        slot.born = born;
        slot.lifeMs = Math.max(1, lifeMs);
        slot.x = x;
        slot.y = y;
        slot.z = z;
        slot.heading = heading;
        slot.size = size;
        slot.seed = 0.0f;
        slot.index = 0;
        slot.additive = false;
        slot.body = -1;
        return slot;
    }

    public void clear() {
        for (KillProp prop : this.props) {
            prop.clear();
        }
        this.batches = 0;
    }

    public int build(double cameraX, double cameraY, double cameraZ, long now) {
        this.batches = 0;
        for (int i = 0; i < 24; ++i) {
            this.batchQuads[i] = 0;
            this.batchModel[i] = null;
        }
        for (KillProp prop : this.props) {
            int batch;
            if (!prop.active()) continue;
            long age = now - prop.born;
            if (age >= (long)prop.lifeMs) {
                prop.clear();
                continue;
            }
            if (age < 0L) continue;
            float seconds = (float)age / 1000.0f;
            MeshPose pose = prop.model.pose;
            pose.reset();
            prop.frame();
            prop.motion.pose(prop, seconds, (float)age / (float)prop.lifeMs, pose);
            if (prop.hidden || prop.alpha <= 0.004f || prop.scale <= 0.0f || (batch = this.batch(prop.model, prop.additive)) < 0) continue;
            pose.bake();
            this.emit(prop, pose, batch, cameraX, cameraY, cameraZ);
        }
        return this.batches;
    }

    public KillModel model(int batch) {
        return this.batchModel[batch];
    }

    public boolean additive(int batch) {
        return this.batchAdditive[batch];
    }

    public int quads(int batch) {
        return this.batchQuads[batch];
    }

    public float[] vertices(int batch) {
        return this.batchVertices[batch];
    }

    private int batch(KillModel model, boolean additive) {
        for (int i = 0; i < this.batches; ++i) {
            if (this.batchModel[i] != model || this.batchAdditive[i] != additive) continue;
            return i;
        }
        if (this.batches >= 24) {
            return -1;
        }
        this.batchModel[this.batches] = model;
        this.batchAdditive[this.batches] = additive;
        this.batchQuads[this.batches] = 0;
        return this.batches++;
    }

    private void emit(KillProp prop, MeshPose pose, int batch, double cameraX, double cameraY, double cameraZ) {
        int quads = pose.quadCount();
        int need = (this.batchQuads[batch] + quads) * 4 * 9;
        float[] out = this.batchVertices[batch];
        if (out == null || out.length < need) {
            float[] grown = new float[Math.max(need, out == null ? 0 : out.length * 2)];
            if (out != null) {
                System.arraycopy(out, 0, grown, 0, this.batchQuads[batch] * 4 * 9);
            }
            out = grown;
            this.batchVertices[batch] = out;
        }
        this.rotation(prop.yaw, prop.pitch, prop.roll);
        float s = prop.scale;
        KillBodies bodies = KillBodies.client();
        float ox = (float)(prop.x + bodies.shiftX(prop.body) + (double)prop.dx - cameraX);
        float oy = (float)(prop.y + (double)prop.dy - cameraY);
        float oz = (float)(prop.z + bodies.shiftZ(prop.body) + (double)prop.dz - cameraZ);
        float red = (float)(prop.color >> 16 & 0xFF) / 255.0f;
        float green = (float)(prop.color >> 8 & 0xFF) / 255.0f;
        float blue = (float)(prop.color & 0xFF) / 255.0f;
        float alpha = (float)(prop.color >>> 24) / 255.0f * Math.min(1.0f, prop.alpha);
        float[] baked = pose.vertices();
        int at = this.batchQuads[batch] * 4 * 9;
        int vertices = quads * 4;
        for (int v = 0; v < vertices; ++v) {
            int from = v * 8;
            float lx = baked[from] * s;
            float ly = (1.5f - baked[from + 1]) * s;
            float lz = -baked[from + 2] * s;
            float nx = baked[from + 5];
            float ny = -baked[from + 6];
            float nz = -baked[from + 7];
            out[at] = ox + this.matrix[0] * lx + this.matrix[1] * ly + this.matrix[2] * lz;
            out[at + 1] = oy + this.matrix[3] * lx + this.matrix[4] * ly + this.matrix[5] * lz;
            out[at + 2] = oz + this.matrix[6] * lx + this.matrix[7] * ly + this.matrix[8] * lz;
            out[at + 3] = baked[from + 3];
            out[at + 4] = baked[from + 4];
            float wx = this.matrix[0] * nx + this.matrix[1] * ny + this.matrix[2] * nz;
            float wy = this.matrix[3] * nx + this.matrix[4] * ny + this.matrix[5] * nz;
            float shade = KillProps.shade(wx, wy);
            float lit = prop.additive ? alpha : 1.0f;
            out[at + 5] = red * shade * lit;
            out[at + 6] = green * shade * lit;
            out[at + 7] = blue * shade * lit;
            out[at + 8] = alpha;
            at += 9;
        }
        int n = batch;
        this.batchQuads[n] = this.batchQuads[n] + quads;
    }

    static float shade(float nx, float ny) {
        float light = ny >= 0.0f ? 0.8f + 0.2f * ny : 0.8f + 0.3f * ny;
        return light - 0.12f * Math.abs(nx);
    }

    private void rotation(float yaw, float pitch, float roll) {
        float cy = (float)Math.cos(yaw);
        float sy = (float)Math.sin(yaw);
        float cp = (float)Math.cos(pitch);
        float sp = (float)Math.sin(pitch);
        float cr = (float)Math.cos(roll);
        float sr = (float)Math.sin(roll);
        float a00 = cr;
        float a01 = -sr;
        float a10 = cp * sr;
        float a11 = cp * cr;
        float a12 = -sp;
        float a20 = sp * sr;
        float a21 = sp * cr;
        float a22 = cp;
        this.matrix[0] = cy * a00 + sy * a20;
        this.matrix[1] = cy * a01 + sy * a21;
        this.matrix[2] = sy * a22;
        this.matrix[3] = a10;
        this.matrix[4] = a11;
        this.matrix[5] = a12;
        this.matrix[6] = -sy * a00 + cy * a20;
        this.matrix[7] = -sy * a01 + cy * a21;
        this.matrix[8] = cy * a22;
    }

    static {
        target = CLIENT = new KillProps();
    }
}

