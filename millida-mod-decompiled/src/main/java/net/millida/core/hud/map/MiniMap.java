/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map;

import java.util.Arrays;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.map.MapProbe;
import net.millida.core.hud.map.MapSample;
import net.millida.core.hud.map.MapTiles;
import net.millida.core.hud.map.MapView;
import net.millida.core.hud.visual.fx.FxScene;

public final class MiniMap {
    public static final String OPTION_ZOOM = "zoom";
    public static final String OPTION_SHAPE = "shape";
    public static final String SHAPE_CIRCLE = "circle";
    public static final int MIN_ZOOM = 1;
    public static final int MAX_ZOOM = 4;
    public static final int DEFAULT_ZOOM = 2;
    public static final int SIDE = 128;
    public static final int LOW_SIDE = 64;
    static final int WIDEST = 256;
    static final int TILES_PER_TICK = 2;
    static final int LOW_TILES_PER_TICK = 1;
    static final int MAX_RADIUS = 13;
    static final int KEEP = 15;
    static final int TRIM_TICKS = 100;
    static final int HOME_TICKS = 20;
    static final double TELEPORT = 8.0;
    static final long TICK_NANOS = 50000000L;
    static final long LIVE_NANOS = 500000000L;
    static final long LOW_FRAME_NANOS = 50000000L;
    static final long FRAME_NANOS = 15000000L;
    private static final int NO_WORLD = 0;
    private static final long NEVER = Long.MIN_VALUE;
    private static final int[][] SPIRAL = MiniMap.spiral();
    private static final MiniMap CLIENT = new MiniMap();
    private final MapTiles tiles = new MapTiles();
    private final MapView view = new MapView();
    private final int[][] pixels = new int[][]{new int[16384], new int[4096]};
    private final Object[] handles = new Object[2];
    private final long[] painted = new long[]{Long.MIN_VALUE, Long.MIN_VALUE};
    private final long[] paintedAt = new long[2];
    private MapTiles sample;
    private int world = 0;
    private long ticks;
    private long tickedAt;
    private long revision;
    private double lastX;
    private double lastZ;
    private float lastYaw;
    private double x;
    private double z;
    private float yaw;

    MiniMap() {
    }

    public static MiniMap client() {
        return CLIENT;
    }

    public static void tick(MapProbe probe, int world, double x, double z, float yaw) {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.active("minimap")) {
            CLIENT.rest();
            return;
        }
        ModuleState state = hud.state("minimap");
        CLIENT.step(probe, world, x, z, yaw, state.integer(OPTION_ZOOM), SHAPE_CIRCLE.equals(state.text(OPTION_SHAPE)), FxScene.lowQuality(), System.nanoTime());
    }

    void rest() {
        if (this.world != 0) {
            this.tiles.clear();
            this.world = 0;
            ++this.revision;
        }
    }

    void step(MapProbe probe, int world, double x, double z, float yaw, int zoom, boolean round, boolean low, long nanos) {
        boolean entered;
        boolean bl = entered = world != this.world;
        if (entered) {
            this.tiles.clear();
            this.world = world;
            this.ticks = 0L;
            ++this.revision;
        }
        this.sample = null;
        boolean jumped = entered || Math.abs(x - this.x) > 8.0 || Math.abs(z - this.z) > 8.0;
        this.lastX = jumped ? x : this.x;
        this.lastZ = jumped ? z : this.z;
        this.lastYaw = jumped ? yaw : this.yaw;
        this.x = x;
        this.z = z;
        this.yaw = yaw;
        this.tickedAt = nanos;
        ++this.ticks;
        int chunkX = MapView.floor(x) >> 4;
        int chunkZ = MapView.floor(z) >> 4;
        if (this.ticks % 100L == 0L) {
            this.tiles.trim(chunkX, chunkZ, 15);
        }
        if (this.read(probe, chunkX, chunkZ, MiniMap.radius(zoom, round), low ? 1 : 2) > 0) {
            ++this.revision;
        }
    }

    int read(MapProbe probe, int chunkX, int chunkZ, int radius, int budget) {
        MapTiles.Tile again;
        int dz;
        int dx;
        int done = 0;
        int limit = radius * radius + radius;
        MapTiles.Tile oldest = null;
        for (int i = 0; i < SPIRAL.length && done < budget && (dx = SPIRAL[i][0]) * dx + (dz = SPIRAL[i][1]) * dz <= limit; ++i) {
            MapTiles.Tile tile = this.tiles.get(chunkX + dx, chunkZ + dz);
            if (tile == null) {
                if (!probe.loaded(chunkX + dx, chunkZ + dz)) continue;
                this.tiles.sample(chunkX + dx, chunkZ + dz, probe, this.ticks);
                ++done;
                continue;
            }
            if (oldest != null && tile.sampledAt >= oldest.sampledAt) continue;
            oldest = tile;
        }
        if (done >= budget) {
            return done;
        }
        MapTiles.Tile home = this.tiles.get(chunkX, chunkZ);
        MapTiles.Tile tile = again = home != null && this.ticks % 20L == 0L ? home : oldest;
        if (again == null || again.sampledAt == this.ticks) {
            return done;
        }
        if (!probe.loaded(again.chunkX, again.chunkZ)) {
            again.sampledAt = this.ticks;
            return done;
        }
        this.tiles.sample(again.chunkX, again.chunkZ, probe, this.ticks);
        return done + 1;
    }

    public boolean live(long nanos) {
        return this.world != 0 && nanos - this.tickedAt < 500000000L;
    }

    public void pose(long nanos, Pose out) {
        double part = FxScene.lowQuality() ? 1.0 : Math.max(0.0, Math.min(1.0, (double)(nanos - this.tickedAt) / 5.0E7));
        this.between(part, out);
    }

    void between(double part, Pose out) {
        out.x = this.lastX + (this.x - this.lastX) * part;
        out.z = this.lastZ + (this.z - this.lastZ) * part;
        out.yaw = this.lastYaw + MiniMap.turn(this.lastYaw, this.yaw) * (float)part;
    }

    public MapView view() {
        return this.view;
    }

    public boolean draw(HudCanvas canvas, Pose pose, boolean rotate, int zoom, boolean round, boolean sampled, int x, int y, int size, long nanos) {
        boolean low = FxScene.lowQuality();
        int slot = low ? 1 : 0;
        int side = low ? 64 : 128;
        float turned = rotate ? pose.yaw : 180.0f;
        this.view.set(pose.x, pose.z, turned, (double)MiniMap.blocks(zoom) / (double)side, side, round);
        MapTiles source = this.tiles;
        if (sampled) {
            if (this.sample == null) {
                this.sample = MapSample.tiles();
            }
            source = this.sample;
        }
        long stamp = this.stamp(pose, turned, zoom, round, sampled);
        String key = "millida-minimap-" + side;
        if (this.handles[slot] == null) {
            this.paint(source, this.pixels[slot], side, pose.yaw - turned);
            this.handles[slot] = canvas.texture(key, side, side, this.pixels[slot]);
            if (this.handles[slot] == null) {
                return false;
            }
            this.painted[slot] = stamp;
            this.paintedAt[slot] = nanos;
        } else if (this.painted[slot] == Long.MIN_VALUE || stamp != this.painted[slot] && nanos - this.paintedAt[slot] >= (low ? 50000000L : 15000000L)) {
            this.paint(source, this.pixels[slot], side, pose.yaw - turned);
            if (canvas.textureUpdate(this.handles[slot], key, side, side, this.pixels[slot])) {
                this.painted[slot] = stamp;
                this.paintedAt[slot] = nanos;
            }
        }
        return canvas.image(this.handles[slot], x, y, size, size, -1);
    }

    private void paint(MapTiles source, int[] target, int side, float arrow) {
        this.view.compose(source, target);
        MapView.arrow(target, side, arrow);
    }

    private long stamp(Pose pose, float turned, int zoom, boolean round, boolean sampled) {
        long hash = this.revision;
        hash = hash * 31L + Math.round(pose.x * 8.0);
        hash = hash * 31L + Math.round(pose.z * 8.0);
        hash = hash * 31L + (long)Math.round(turned * 4.0f);
        hash = hash * 31L + (long)Math.round(pose.yaw * 4.0f);
        hash = hash * 31L + (long)zoom;
        hash = hash * 31L + (long)(round ? 1 : 0) + (long)(sampled ? 2 : 0);
        return hash == Long.MIN_VALUE ? 0L : hash;
    }

    public static int blocks(int zoom) {
        return 256 >> Math.max(1, Math.min(4, zoom)) - 1;
    }

    static int radius(int zoom, boolean round) {
        double reach = (double)MiniMap.blocks(zoom) / 2.0 * (round ? 1.0 : Math.sqrt(2.0));
        return Math.min(13, (int)Math.ceil(reach / 16.0) + 1);
    }

    static float turn(float from, float to) {
        float delta = (to - from) % 360.0f;
        if (delta > 180.0f) {
            delta -= 360.0f;
        } else if (delta < -180.0f) {
            delta += 360.0f;
        }
        return delta;
    }

    MapTiles tiles() {
        return this.tiles;
    }

    private static int[][] spiral() {
        int width = 27;
        long[] keys = new long[width * width];
        int found = 0;
        for (int dx = -13; dx <= 13; ++dx) {
            for (int dz = -13; dz <= 13; ++dz) {
                keys[found++] = (long)(dx * dx + dz * dz) << 16 | (long)(dx + 13 << 8) | (long)(dz + 13);
            }
        }
        Arrays.sort(keys);
        int[][] out = new int[found][2];
        for (int i = 0; i < found; ++i) {
            out[i][0] = (int)(keys[i] >> 8 & 0xFFL) - 13;
            out[i][1] = (int)(keys[i] & 0xFFL) - 13;
        }
        return out;
    }

    public static final class Pose {
        public double x;
        public double z;
        public float yaw;
    }
}

