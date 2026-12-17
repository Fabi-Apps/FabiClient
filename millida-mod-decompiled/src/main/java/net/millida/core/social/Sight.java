/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social;

import net.millida.core.hud.visual.scan.WorldProbe;

public final class Sight {
    public static final int MAX_BLOCKS = 96;

    private Sight() {
    }

    public static boolean blocks(int kind) {
        return kind == 1 || kind == 7 || kind == 5 || kind == 4;
    }

    public static boolean clear(WorldProbe probe, double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
        double nextY;
        double nextX;
        double deltaZ;
        if (probe == null) {
            return false;
        }
        int x = Sight.floor(fromX);
        int y = Sight.floor(fromY);
        int z = Sight.floor(fromZ);
        int endX = Sight.floor(toX);
        int endY = Sight.floor(toY);
        int endZ = Sight.floor(toZ);
        double dx = toX - fromX;
        double dy = toY - fromY;
        double dz = toZ - fromZ;
        int stepX = dx > 0.0 ? 1 : -1;
        int stepY = dy > 0.0 ? 1 : -1;
        int stepZ = dz > 0.0 ? 1 : -1;
        double deltaX = dx == 0.0 ? Double.MAX_VALUE : Math.abs(1.0 / dx);
        double deltaY = dy == 0.0 ? Double.MAX_VALUE : Math.abs(1.0 / dy);
        double d = deltaZ = dz == 0.0 ? Double.MAX_VALUE : Math.abs(1.0 / dz);
        double d2 = dx == 0.0 ? Double.MAX_VALUE : (nextX = deltaX * (dx > 0.0 ? (double)(x + 1) - fromX : fromX - (double)x));
        double d3 = dy == 0.0 ? Double.MAX_VALUE : (nextY = deltaY * (dy > 0.0 ? (double)(y + 1) - fromY : fromY - (double)y));
        double nextZ = dz == 0.0 ? Double.MAX_VALUE : deltaZ * (dz > 0.0 ? (double)(z + 1) - fromZ : fromZ - (double)z);
        for (int visited = 0; visited < 96; ++visited) {
            int kind;
            if (nextX <= nextY && nextX <= nextZ) {
                if (nextX > 1.0) {
                    return true;
                }
                x += stepX;
                nextX += deltaX;
            } else if (nextY <= nextZ) {
                if (nextY > 1.0) {
                    return true;
                }
                y += stepY;
                nextY += deltaY;
            } else {
                if (nextZ > 1.0) {
                    return true;
                }
                z += stepZ;
                nextZ += deltaZ;
            }
            if (x == endX && y == endY && z == endZ) {
                return true;
            }
            try {
                kind = probe.kind(x, y, z);
            }
            catch (RuntimeException unknown) {
                return false;
            }
            if (!Sight.blocks(kind)) continue;
            return false;
        }
        return false;
    }

    static int floor(double value) {
        return (int)Math.floor(value);
    }
}

