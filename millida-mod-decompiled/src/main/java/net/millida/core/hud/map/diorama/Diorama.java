/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.map.diorama.DioramaBuild;
import net.millida.core.hud.map.diorama.DioramaCamera;
import net.millida.core.hud.map.diorama.DioramaCapture;
import net.millida.core.hud.map.diorama.DioramaChunk;
import net.millida.core.hud.map.diorama.DioramaMemory;
import net.millida.core.hud.map.diorama.DioramaPalette;
import net.millida.core.hud.map.diorama.DioramaProbe;
import net.millida.core.hud.map.diorama.DioramaStage;
import net.millida.core.hud.map.diorama.DioramaStore;
import net.millida.core.hud.visual.budget.EffectBudget;
import net.millida.core.hud.visual.scene.DioramaScenes;
import net.millida.core.platform.ModLogger;

public final class Diorama {
    public static final String GLUE_CLASS = "net.millida.mod.ui.DioramaGlue";
    public static final String BUDGET_SLOT = "minimap_diorama";
    public static final int MIN_RADIUS = 16;
    public static final int MAX_RADIUS = 48;
    public static final int RADIUS_STEP = 8;
    public static final int DEFAULT_RADIUS = 32;
    public static final int MIN_TILT = 30;
    public static final int MAX_TILT = 80;
    public static final int TILT_STEP = 5;
    public static final int DEFAULT_TILT = 55;
    public static final int ON_GROUND = 0;
    public static final int ABOVE = 1;
    public static final int BELOW = 2;
    static final double UNDER = 5.0;
    static final double ABOVE_FROM = 1.5;
    static final int STEP = 4;
    static final int LIGHT_LEVELS = 8;
    static final int MIN_PIXELS = 64;
    static final int MAX_PIXELS = 512;
    static final int PLACES = 4;
    static final long BUDGET_NANOS = 1500000L;
    static final long OVER_NANOS = 6000000L;
    static final long PAUSE_NANOS = 30000000000L;
    static final long TICK_NANOS = 50000000L;
    static final long SAVE_NANOS = 30000000000L;
    static final String SESSION = "session:";
    static final float COST_SMOOTHING = 0.1f;
    static final int SHADOW = 0x50000000;
    static final int OUTLINE = -1877994214;
    private static final int[][] OUTLINE_STEPS = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    private static final long[] REBUILD_NANOS = new long[]{Long.MAX_VALUE, 1500000000L, 800000000L, 400000000L};
    private static final long[] FRAME_NANOS = new long[]{Long.MAX_VALUE, 100000000L, 33000000L, 0L};
    private static final int[] CHUNKS_PER_TICK = new int[]{0, 1, 1, 2};
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "FabiClient minimap diorama store");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });
    private static final Diorama CLIENT = new Diorama();
    private static volatile DioramaProbe probe;
    private static volatile DioramaStage stage;
    private static volatile boolean glueTried;
    private final Map<String, DioramaMemory> places = new LinkedHashMap<String, DioramaMemory>(8, 0.75f, true);
    private final DioramaCamera camera = new DioramaCamera();
    private final DioramaStage.View view = new DioramaStage.View();
    private final AtomicBoolean building = new AtomicBoolean();
    private DioramaMemory memory = new DioramaMemory(null, null, IO);
    private DioramaCapture capture;
    private volatile DioramaBuild pending;
    private DioramaBuild shown;
    private DioramaBuild drawn;
    private volatile int world;
    private long lastTick;
    private long lastBuild;
    private long lastFrame;
    private long lastSave;
    private long frameStamp;
    private long pausedUntil;
    private float cost;
    private boolean broken;
    private int quality;
    private long started;
    private long builtRevision;
    private int builtCenterX;
    private int builtCenterZ;
    private int builtRadius;
    private boolean builtRound;
    private int builtLight;
    private double playerX;
    private double playerZ;

    Diorama() {
        this.capture = this.memory.capture;
        this.lastTick = Long.MIN_VALUE;
        this.lastBuild = Long.MIN_VALUE;
        this.lastFrame = Long.MIN_VALUE;
        this.lastSave = Long.MIN_VALUE;
        this.pausedUntil = Long.MIN_VALUE;
        this.quality = 3;
        this.started = Long.MIN_VALUE;
        this.builtRevision = -1L;
        this.builtLight = -1;
    }

    public static Diorama client() {
        return CLIENT;
    }

    public static void install(DioramaProbe worldProbe, DioramaStage renderStage) {
        probe = worldProbe;
        stage = renderStage;
    }

    private static void glue() {
        if (glueTried) {
            return;
        }
        glueTried = true;
        try {
            Class.forName(GLUE_CLASS).getMethod("install", new Class[0]).invoke(null, new Object[0]);
        }
        catch (ClassNotFoundException absent) {
            return;
        }
        catch (LinkageError | ReflectiveOperationException | RuntimeException failure) {
            Diorama.warn("FabiClient: the block minimap could not start, the flat one stays: " + failure);
        }
    }

    public static int stance(double y, double ground, double top) {
        if (Double.isNaN(ground) || Double.isNaN(top)) {
            return 0;
        }
        if (ground - y >= 5.0) {
            return 2;
        }
        return y - top > 1.5 ? 1 : 0;
    }

    public static int radius(int wanted, int zoom) {
        int clamped = Math.max(16, Math.min(48, wanted));
        int cap = zoom >= 4 ? 16 : (zoom == 3 ? 32 : 48);
        return Math.min(clamped, cap);
    }

    static int chunkRadius(int radius) {
        return (radius + 4 + 2 + 15) / 16 + 1;
    }

    static int snap(double coordinate) {
        return Math.floorDiv((int)Math.floor(coordinate), 4) * 4 + 2;
    }

    static String placeKey(String place, int dimension, int world) {
        return place == null || place.isEmpty() ? SESSION + world + "|" + dimension : place + "|" + dimension;
    }

    public void rest() {
        if (this.world == 0 && this.shown == null && this.pending == null && this.places.isEmpty()) {
            return;
        }
        this.memory.save();
        this.places.clear();
        this.memory = new DioramaMemory(null, null, IO);
        this.capture = this.memory.capture;
        this.world = 0;
        this.dropScene();
    }

    private void dropScene() {
        this.pending = null;
        this.shown = null;
        this.drawn = null;
        this.builtRevision = -1L;
        DioramaStage renderer = stage;
        if (renderer != null) {
            renderer.release();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean ready(HudSnapshot game, Options options, long now) {
        if (this.broken || !game.inWorld) {
            return false;
        }
        Diorama.glue();
        DioramaProbe worldProbe = probe;
        DioramaStage renderer = stage;
        if (worldProbe == null || renderer == null) {
            return false;
        }
        long nanos = System.nanoTime();
        if (this.pausedUntil != Long.MIN_VALUE && nanos - this.pausedUntil < 0L) {
            return false;
        }
        EffectBudget budget = EffectBudget.client();
        EffectBudget.Slot slot = budget.slot(BUDGET_SLOT, 1500000L);
        this.quality = budget.quality(slot, now);
        if (this.quality == 0) {
            return false;
        }
        this.started = nanos;
        boolean ready = false;
        try {
            ready = this.update(game, options, worldProbe, renderer, nanos);
        }
        catch (LinkageError | RuntimeException failure) {
            this.fail(failure);
        }
        finally {
            if (!ready) {
                this.spend(slot, now);
            }
        }
        return ready && !this.broken;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean draw(HudCanvas canvas, HudSnapshot game, Options options, int x, int y, int size, long now) {
        DioramaStage renderer = stage;
        DioramaBuild built = this.shown;
        if (this.broken || renderer == null || built == null || this.started == Long.MIN_VALUE) {
            return false;
        }
        EffectBudget.Slot slot = EffectBudget.client().slot(BUDGET_SLOT, 1500000L);
        try {
            boolean bl = this.paint(canvas, game, options, renderer, built, x, y, size, System.nanoTime());
            return bl;
        }
        catch (LinkageError | RuntimeException failure) {
            this.fail(failure);
            boolean bl = false;
            return bl;
        }
        finally {
            this.spend(slot, now);
        }
    }

    private void fail(Throwable failure) {
        this.broken = true;
        Diorama.warn("FabiClient: the block minimap stopped, the flat one stays: " + failure);
    }

    private void spend(EffectBudget.Slot slot, long now) {
        long spent = System.nanoTime() - this.started;
        this.started = Long.MIN_VALUE;
        slot.spent(spent, now);
        this.cost += ((float)spent - this.cost) * 0.1f;
        if (this.cost > 6000000.0f) {
            this.pausedUntil = System.nanoTime() + 30000000000L;
            this.cost = 0.0f;
        }
    }

    private boolean update(HudSnapshot game, Options options, DioramaProbe worldProbe, DioramaStage renderer, long nanos) {
        int current = worldProbe.world();
        int dimension = worldProbe.dimension();
        if (current != this.world) {
            this.enter(Diorama.placeKey(worldProbe.place(), dimension, current));
            this.world = current;
        }
        if (dimension == 1) {
            return false;
        }
        int radius = Diorama.radius(options.radius, options.zoom);
        int blockX = (int)Math.floor(game.x);
        int blockZ = (int)Math.floor(game.z);
        if (this.lastTick == Long.MIN_VALUE || nanos - this.lastTick >= 50000000L) {
            this.lastTick = nanos;
            this.memory.tick(worldProbe, blockX >> 4, blockZ >> 4, Diorama.chunkRadius(radius), CHUNKS_PER_TICK[this.quality]);
        }
        if (this.lastSave == Long.MIN_VALUE) {
            this.lastSave = nanos;
        } else if (nanos - this.lastSave >= 30000000000L) {
            this.lastSave = nanos;
            this.memory.save();
        }
        float day = DioramaScenes.day(worldProbe.dayTime());
        this.schedule(game, dimension, day, radius, options.round, this.quality, nanos);
        DioramaBuild next = this.pending;
        if (next != null && next != this.shown) {
            int state = renderer.prepare(next.scene);
            if (state == 2) {
                this.broken = true;
                return false;
            }
            if (state == 0) {
                this.shown = next;
            }
        }
        return this.shown != null;
    }

    private void enter(String key) {
        this.memory.save();
        this.dropScene();
        DioramaMemory known = this.places.get(key);
        if (known == null) {
            known = new DioramaMemory(key, DioramaStore.root(), IO);
            this.places.put(key, known);
            while (this.places.size() > 4) {
                String eldest = this.places.keySet().iterator().next();
                this.places.remove(eldest);
            }
        }
        this.memory = known;
        this.capture = known.capture;
    }

    private boolean paint(HudCanvas canvas, HudSnapshot game, Options options, DioramaStage renderer, DioramaBuild built, int x, int y, int size, long nanos) {
        this.playerX = game.x;
        this.playerZ = game.z;
        this.camera.set(options.rotate ? game.yaw : 180.0f, options.tilt, DioramaCamera.half(built.radius, built.round, options.rotate));
        long stamp = this.stamp(game, options, built);
        boolean redraw = built != this.drawn || stamp != this.frameStamp && (this.lastFrame == Long.MIN_VALUE || nanos - this.lastFrame >= FRAME_NANOS[this.quality]);
        this.view.targetX = (float)(game.x - (double)built.originX);
        this.view.targetY = built.surface - built.baseY;
        this.view.targetZ = (float)(game.z - (double)built.originZ);
        this.view.forwardX = this.camera.forwardX();
        this.view.forwardY = this.camera.forwardY();
        this.view.forwardZ = this.camera.forwardZ();
        this.view.half = this.camera.half();
        this.view.seconds = (float)(nanos % 3600000000000L) / 1.0E9f;
        int scale = Math.max(1, canvas.guiScale());
        this.view.pixels = Math.max(64, Math.min(512, size * scale / (this.quality == 1 ? 2 : 1)));
        this.view.redraw = redraw;
        Object texture = renderer.render(this.view);
        if (texture == null) {
            return false;
        }
        if (redraw) {
            this.drawn = built;
            this.frameStamp = stamp;
            this.lastFrame = nanos;
        }
        canvas.image(texture, x + 2, y + 3, size, size, 0x50000000);
        for (int[] step : OUTLINE_STEPS) {
            canvas.image(texture, x + step[0], y + step[1], size, size, -1877994214);
        }
        return canvas.image(texture, x, y, size, size, -1);
    }

    private void schedule(HudSnapshot game, int dimension, float day, int radius, boolean round, int quality, long nanos) {
        boolean same;
        if (this.building.get() || this.capture.size() == 0) {
            return;
        }
        int centerX = Diorama.snap(game.x);
        int centerZ = Diorama.snap(game.z);
        int light = Math.round(DioramaScenes.daylight(day) * 8.0f);
        boolean bl = same = this.capture.revision() == this.builtRevision && centerX == this.builtCenterX && centerZ == this.builtCenterZ && radius == this.builtRadius && round == this.builtRound && light == this.builtLight;
        if (same) {
            return;
        }
        if (this.lastBuild != Long.MIN_VALUE && nanos - this.lastBuild < REBUILD_NANOS[quality]) {
            return;
        }
        int reach = radius + 1 + 1;
        final Map<Long, DioramaChunk> chunks = this.capture.snapshot(centerX - reach >> 4, centerZ - reach >> 4, centerX + reach >> 4, centerZ + reach >> 4);
        DioramaPalette palette = this.capture.palette();
        final String[] names = palette.names();
        final boolean[] opaque = palette.opaque();
        final int builtDimension = dimension;
        final float builtDay = day;
        final int builtX = centerX;
        final int builtZ = centerZ;
        final int builtReach = radius;
        final boolean builtShape = round;
        this.lastBuild = nanos;
        this.builtRevision = this.capture.revision();
        this.builtCenterX = centerX;
        this.builtCenterZ = centerZ;
        this.builtRadius = radius;
        this.builtRound = round;
        this.builtLight = light;
        this.building.set(true);
        final int forWorld = this.world;
        Thread thread = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    DioramaBuild made = DioramaBuild.make(chunks, names, opaque, builtDimension, builtDay, builtX, builtZ, builtReach, builtShape);
                    if (made != null && forWorld == Diorama.this.world) {
                        Diorama.this.pending = made;
                    }
                }
                catch (RuntimeException failure) {
                    Diorama.warn("FabiClient: the block minimap could not assemble the area: " + failure);
                }
                finally {
                    Diorama.this.building.set(false);
                }
            }
        }, "FabiClient minimap diorama");
        thread.setDaemon(true);
        thread.setPriority(1);
        thread.start();
    }

    public double ground() {
        int found = this.capture.ground((int)Math.floor(this.playerX), (int)Math.floor(this.playerZ));
        return found == Integer.MIN_VALUE ? Double.NaN : (double)found;
    }

    public double top() {
        int found = this.capture.top((int)Math.floor(this.playerX), (int)Math.floor(this.playerZ));
        return found == Integer.MIN_VALUE ? Double.NaN : (double)(found + 1);
    }

    public boolean mark(double x, double y, double z, double[] out) {
        DioramaBuild built = this.shown;
        int radius = built == null ? 16 : built.radius;
        boolean round = built != null && built.round;
        double surface = built == null ? y : (double)built.surface;
        double dx = x - this.playerX;
        double dz = z - this.playerZ;
        double reach = round ? Math.sqrt(dx * dx + dz * dz) : Math.max(Math.abs(dx), Math.abs(dz));
        boolean inside = reach <= (double)radius;
        double dy = y - surface;
        if (!inside) {
            double shrink = (double)radius / reach;
            dx *= shrink;
            dz *= shrink;
            dy = 0.0;
        }
        this.camera.project(dx, dy, dz, out);
        return inside;
    }

    public void heading(double east, double south, double[] out) {
        DioramaBuild built = this.shown;
        double radius = built == null ? 16.0 : (double)((float)built.radius + 1.5f);
        this.camera.project(east * radius, 0.0, south * radius, out);
    }

    private long stamp(HudSnapshot game, Options options, DioramaBuild built) {
        long hash = System.identityHashCode(built);
        hash = hash * 31L + Math.round(game.x * 16.0);
        hash = hash * 31L + Math.round(game.z * 16.0);
        hash = hash * 31L + (long)(options.rotate ? Math.round(game.yaw * 8.0f) : 0);
        hash = hash * 31L + (long)options.tilt;
        return hash;
    }

    private static void warn(String message) {
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn(message);
        }
    }

    public static final class Options {
        public boolean round;
        public boolean rotate;
        public int zoom;
        public int tilt;
        public int radius;
    }
}

