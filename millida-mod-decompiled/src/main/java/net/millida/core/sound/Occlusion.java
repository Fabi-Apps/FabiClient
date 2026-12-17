/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.sound.SoundMaterial;

public final class Occlusion {
    public static final int CELLS = 24;
    public static final int CELLS_LOW = 12;
    static final float FULL = 4.0f;
    static final float STEEPNESS = 0.7f;
    static final float GAIN_LOSS = 0.45f;
    static final float HIGHS_LOSS = 0.92f;

    private Occlusion() {
    }

    public static float between(WorldProbe probe, double earX, double earY, double earZ, double x, double y, double z, int cells) {
        double reached;
        double left;
        int stepY;
        int stepX;
        int cx = Occlusion.floor(earX);
        int cy = Occlusion.floor(earY);
        int cz = Occlusion.floor(earZ);
        int endX = Occlusion.floor(x);
        int endY = Occlusion.floor(y);
        int endZ = Occlusion.floor(z);
        double dx = x - earX;
        double dy = y - earY;
        double dz = z - earZ;
        int n = dx > 0.0 ? 1 : (stepX = dx < 0.0 ? -1 : 0);
        int n2 = dy > 0.0 ? 1 : (stepY = dy < 0.0 ? -1 : 0);
        int stepZ = dz > 0.0 ? 1 : (dz < 0.0 ? -1 : 0);
        double deltaX = stepX == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dx);
        double deltaY = stepY == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dy);
        double deltaZ = stepZ == 0 ? Double.POSITIVE_INFINITY : Math.abs(1.0 / dz);
        double nextX = Occlusion.first(earX, cx, stepX, deltaX);
        double nextY = Occlusion.first(earY, cy, stepY, deltaY);
        double nextZ = Occlusion.first(earZ, cz, stepZ, deltaZ);
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        float weight = 0.0f;
        for (int i = 0; i < cells && weight < 4.0f && (cx != endX || cy != endY || cz != endZ); weight += SoundMaterial.block(SoundMaterial.at(probe, cx, cy, cz)) * (float)((left - reached) * length), ++i) {
            if (nextX <= nextY && nextX <= nextZ) {
                reached = nextX;
                cx += stepX;
                nextX += deltaX;
            } else if (nextY <= nextZ) {
                reached = nextY;
                cy += stepY;
                nextY += deltaY;
            } else {
                reached = nextZ;
                cz += stepZ;
                nextZ += deltaZ;
            }
            if (reached > 1.0 || cx == endX && cy == endY && cz == endZ) break;
            left = Math.min(1.0, Math.min(nextX, Math.min(nextY, nextZ)));
        }
        return Math.min(4.0f, weight);
    }

    public static float muffle(float weight, int strengthPercent) {
        if (!(weight > 0.0f) || strengthPercent <= 0) {
            return 0.0f;
        }
        return (float)(1.0 - Math.exp((double)(-0.7f * weight * (float)strengthPercent) / 100.0));
    }

    public static float gain(float muffle) {
        return 1.0f - 0.45f * Occlusion.clamp(muffle);
    }

    public static float highs(float muffle) {
        return 1.0f - 0.92f * Occlusion.clamp(muffle);
    }

    private static double first(double origin, int cell, int step, double delta) {
        if (step == 0) {
            return Double.POSITIVE_INFINITY;
        }
        double toEdge = step > 0 ? (double)(cell + 1) - origin : origin - (double)cell;
        return toEdge * delta;
    }

    private static float clamp(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    static int floor(double value) {
        int whole = (int)value;
        return value < (double)whole ? whole - 1 : whole;
    }
}

