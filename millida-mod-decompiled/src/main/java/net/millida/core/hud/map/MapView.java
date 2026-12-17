/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map;

import net.millida.core.hud.map.MapTiles;

public final class MapView {
    public static final float NORTH_UP = 180.0f;
    static final int EMPTY = -804252390;
    static final int RIM = -15723238;
    static final int ARROW = -1;
    static final double RIM_WIDTH = 1.5;
    static final double BASE_SIDE = 128.0;
    private double centerX;
    private double centerZ;
    private double blocksPerPixel = 1.0;
    private double cos = -1.0;
    private double sin;
    private int side = 1;
    private boolean round;

    public void set(double centerX, double centerZ, float yaw, double blocksPerPixel, int side, boolean round) {
        this.centerX = centerX;
        this.centerZ = centerZ;
        this.blocksPerPixel = blocksPerPixel;
        this.side = Math.max(1, side);
        this.round = round;
        double radians = Math.toRadians(yaw);
        this.cos = Math.cos(radians);
        this.sin = Math.sin(radians);
    }

    public int side() {
        return this.side;
    }

    public boolean round() {
        return this.round;
    }

    public double worldX(double dx, double dy) {
        return this.centerX + (-this.cos * dx + this.sin * dy) * this.blocksPerPixel;
    }

    public double worldZ(double dx, double dy) {
        return this.centerZ + (-this.sin * dx - this.cos * dy) * this.blocksPerPixel;
    }

    public void toMap(double x, double z, double[] out) {
        double east = (x - this.centerX) / this.blocksPerPixel;
        double south = (z - this.centerZ) / this.blocksPerPixel;
        out[0] = -this.cos * east - this.sin * south;
        out[1] = this.sin * east - this.cos * south;
    }

    public void heading(double east, double south, double[] out) {
        out[0] = -this.cos * east - this.sin * south;
        out[1] = this.sin * east - this.cos * south;
    }

    public static boolean place(double[] point, double half, boolean round) {
        double reach;
        double d = reach = round ? Math.sqrt(point[0] * point[0] + point[1] * point[1]) : Math.max(Math.abs(point[0]), Math.abs(point[1]));
        if (reach <= half) {
            return true;
        }
        double shrink = half / reach;
        point[0] = point[0] * shrink;
        point[1] = point[1] * shrink;
        return false;
    }

    void compose(MapTiles tiles, int[] pixels) {
        double half = (double)this.side / 2.0;
        double outer = half * half;
        double inner = (half - 1.5 * (double)this.side / 128.0) * (half - 1.5 * (double)this.side / 128.0);
        MapTiles.Tile tile = null;
        int tileX = Integer.MIN_VALUE;
        int tileZ = Integer.MIN_VALUE;
        for (int row = 0; row < this.side; ++row) {
            double dy = (double)row + 0.5 - half;
            for (int column = 0; column < this.side; ++column) {
                double dx = (double)column + 0.5 - half;
                int at = row * this.side + column;
                if (this.round) {
                    double distance = dx * dx + dy * dy;
                    if (distance > outer) {
                        pixels[at] = 0;
                        continue;
                    }
                    if (distance > inner) {
                        pixels[at] = -15723238;
                        continue;
                    }
                }
                int x = MapView.floor(this.worldX(dx, dy));
                int z = MapView.floor(this.worldZ(dx, dy));
                if (x >> 4 != tileX || z >> 4 != tileZ) {
                    tileX = x >> 4;
                    tileZ = z >> 4;
                    tile = tiles.get(tileX, tileZ);
                }
                int color = tile == null ? 0 : tile.shaded[MapTiles.index(x & 0xF, z & 0xF)];
                pixels[at] = color == 0 ? -804252390 : color;
            }
        }
    }

    static void arrow(int[] pixels, int side, float degrees) {
        double scale = (double)side / 128.0;
        double radians = Math.toRadians(degrees);
        double c = Math.cos(radians);
        double s = Math.sin(radians);
        double half = (double)side / 2.0;
        int reach = (int)Math.ceil(9.0 * scale);
        int from = Math.max(0, (int)half - reach);
        int to = Math.min(side - 1, (int)half + reach);
        for (int row = from; row <= to; ++row) {
            for (int column = from; column <= to; ++column) {
                double dx = (double)column + 0.5 - half;
                double dy = (double)row + 0.5 - half;
                double across = (dx * c + dy * s) / scale;
                double along = (dx * s - dy * c) / scale;
                if (MapView.inArrow(across, along, 0.0)) {
                    pixels[row * side + column] = -1;
                    continue;
                }
                if (!MapView.inArrow(across, along, 1.2)) continue;
                pixels[row * side + column] = -15723238;
            }
        }
    }

    static boolean inArrow(double across, double along, double grow) {
        double wide = Math.abs(across);
        if (along > 6.0 + grow * 1.6 || along < -4.0 - grow) {
            return false;
        }
        if (wide > (6.0 - along) * 0.42 + grow) {
            return false;
        }
        return along >= -4.0 - grow + (4.2 + grow - wide) * 0.6 - grow;
    }

    static int floor(double value) {
        int whole = (int)value;
        return value < (double)whole ? whole - 1 : whole;
    }
}

