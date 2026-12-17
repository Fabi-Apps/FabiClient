/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executor;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.i18n.Lang;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointProjection;
import net.millida.core.waypoints.WaypointScope;
import net.millida.core.waypoints.WaypointStore;

public final class WaypointService {
    public static final String MODULE_ID = "waypoints";
    public static final String OPTION_LABELS = "labels";
    public static final String OPTION_DISTANCE = "distance";
    public static final String OPTION_DEATHS = "deaths";
    public static final String OPTION_KEEP_DEATHS = "keepDeaths";
    public static final String OPTION_ENTRY = "entry";
    public static final String OPTION_RANGE = "range";
    public static final String OPTION_BEAMS = "beams";
    public static final int DEFAULT_COLOR = 6211149;
    public static final int DEATH_COLOR = 16739166;
    public static final int ENTRY_COLOR = 6210815;
    static final long SAVE_DELAY_MILLIS = 1000L;
    private final WaypointStore store;
    private final Path file;
    private final Executor io;
    private final Gate gate;
    private final Clock clock;
    private final Random random;
    private final Object fileLock = new Object();
    private volatile String world;
    private volatile String scope;
    private volatile long version;
    private boolean alive = true;
    private boolean entryPending;
    private volatile boolean dirty;
    private long changedAt;
    private boolean placed;
    private double lastX;
    private double lastY;
    private double lastZ;

    public WaypointService(WaypointStore store, Path file, Executor io, Gate gate, Clock clock, Random random) {
        this.store = store;
        this.file = file;
        this.io = io;
        this.gate = gate;
        this.clock = clock;
        this.random = random;
    }

    public void world(String name) {
        this.world = name;
    }

    public String scope() {
        return this.scope;
    }

    public long version() {
        return this.version;
    }

    public boolean blockedByServer() {
        return this.gate.blockedByServer();
    }

    public void tick(HudSnapshot game, long now) {
        boolean living;
        if (!game.inWorld) {
            this.scope = null;
            this.placed = false;
            this.alive = true;
            this.flush(now);
            return;
        }
        String key = WaypointScope.key(game.server, this.world, game.dimension);
        if (key == null ? this.scope != null : !key.equals(this.scope)) {
            this.scope = key;
            this.entryPending = true;
            this.alive = true;
            this.changed(now);
        }
        boolean bl = living = game.health != 0.0f;
        if (living) {
            this.placed = true;
            this.lastX = game.x;
            this.lastY = game.y;
            this.lastZ = game.z;
        }
        if (key != null && this.gate.active()) {
            if (this.entryPending && living && this.gate.option(OPTION_ENTRY) && !this.store.has(key, Waypoint.Kind.SPAWN)) {
                this.put(key, Waypoint.Kind.SPAWN, null, game.x, game.y, game.z, 6210815, now);
            }
            if (this.alive && !living && this.gate.option(OPTION_DEATHS)) {
                this.put(key, Waypoint.Kind.DEATH, Lang.tr("waypoints.death_named", WaypointService.time(now)), game.x, game.y, game.z, 16739166, now);
                this.store.trim(key, Waypoint.Kind.DEATH, Math.max(1, this.gate.number(OPTION_KEEP_DEATHS)));
            }
        }
        if (living) {
            this.entryPending = false;
        }
        this.alive = living;
        this.flush(now);
    }

    public Waypoint quick() {
        String key = this.scope;
        if (key == null || !this.placed || !this.gate.active()) {
            return null;
        }
        int number = this.store.list(key).size() + 1;
        return this.put(key, Waypoint.Kind.MANUAL, Lang.tr("waypoints.numbered", number), this.lastX, this.lastY, this.lastZ, 6211149, this.clock.millis());
    }

    public Waypoint add(String name, double x, double y, double z, int color) {
        String key = this.scope;
        if (key == null || this.gate.blockedByServer()) {
            return null;
        }
        return this.put(key, Waypoint.Kind.MANUAL, name, x, y, z, color, this.clock.millis());
    }

    public Waypoint addTo(String key, String name, double x, double y, double z, int color) {
        String here = this.scope;
        if (!WaypointScope.validKey(key) || here != null && WaypointService.place(here).equals(WaypointService.place(key)) && this.gate.blockedByServer()) {
            return null;
        }
        return this.put(key, Waypoint.Kind.MANUAL, name, x, y, z, color, this.clock.millis());
    }

    public List<Waypoint> current() {
        return this.store.list(this.scope);
    }

    public List<Waypoint> everywhere() {
        ArrayList<Waypoint> out = new ArrayList<Waypoint>(this.current());
        for (String key : this.store.scopeKeys()) {
            if (key.equals(this.scope)) continue;
            out.addAll(this.store.list(key));
        }
        return out;
    }

    public boolean here(Waypoint mark) {
        return this.scope != null && this.store.get(this.scope, mark.id) != null;
    }

    public boolean rename(String id, String name) {
        Waypoint mark = this.store.get(this.scope, id);
        return mark != null && this.edit(mark.named(WaypointStore.name(name, mark.kind)));
    }

    public boolean recolor(String id, int color) {
        Waypoint mark = this.store.get(this.scope, id);
        return mark != null && this.edit(mark.colored(color));
    }

    public boolean show(String id, boolean visible) {
        Waypoint mark = this.store.get(this.scope, id);
        return mark != null && this.edit(mark.shown(visible));
    }

    public boolean remove(String id) {
        boolean removed = this.store.remove(this.scope, id);
        if (removed) {
            this.changed(this.clock.millis());
        }
        return removed;
    }

    public List<String> scopes() {
        ArrayList<String> out = new ArrayList<String>();
        if (this.scope != null) {
            out.add(this.scope);
        }
        for (String key : this.store.scopeKeys()) {
            if (key.equals(this.scope)) continue;
            out.add(key);
        }
        return out;
    }

    public List<Waypoint> list(String key) {
        return this.store.list(key);
    }

    public boolean remove(String key, String id) {
        boolean removed;
        boolean bl = removed = key != null && this.store.remove(key, id);
        if (removed) {
            this.changed(this.clock.millis());
        }
        return removed;
    }

    public boolean show(String key, String id, boolean visible) {
        Waypoint mark = key == null ? null : this.store.get(key, id);
        return mark != null && this.editIn(key, mark.shown(visible));
    }

    public boolean rename(String key, String id, String name) {
        Waypoint mark = key == null ? null : this.store.get(key, id);
        return mark != null && this.editIn(key, mark.named(WaypointStore.name(name, mark.kind)));
    }

    public boolean recolor(String key, String id, int color) {
        Waypoint mark = key == null ? null : this.store.get(key, id);
        return mark != null && this.editIn(key, mark.colored(color));
    }

    private boolean editIn(String key, Waypoint mark) {
        boolean done = this.store.replace(key, mark);
        if (done) {
            this.changed(this.clock.millis());
        }
        return done;
    }

    public static String place(String key) {
        int bar = key == null ? -1 : key.indexOf(124);
        return bar < 0 ? key : key.substring(0, bar);
    }

    public static String dimension(String key) {
        int bar = key == null ? -1 : key.indexOf(124);
        return bar < 0 ? "minecraft:overworld" : key.substring(bar + 1);
    }

    public double distance(Waypoint mark) {
        return this.placed ? mark.distanceTo(this.lastX, this.lastY, this.lastZ) : -1.0;
    }

    public List<Marker> markers(HudSnapshot game, double fovDegrees, int width, int height) {
        return this.markers(game, null, fovDegrees, width, height);
    }

    public List<Marker> markers(HudSnapshot game, WaypointCamera camera, double fovDegrees, int width, int height) {
        String key = this.scope;
        if (!(key != null && game.inWorld && this.gate.active() && this.gate.option(OPTION_LABELS))) {
            return Collections.emptyList();
        }
        return WaypointService.project(this.store.list(key), game, camera, fovDegrees, width, height, this.gate.number(OPTION_RANGE));
    }

    public static List<Marker> layerMarkers(List<Waypoint> marks, HudSnapshot game, WaypointCamera camera, double fovDegrees, int width, int height) {
        if (marks.isEmpty() || !game.inWorld) {
            return Collections.emptyList();
        }
        return WaypointService.project(marks, game, camera, fovDegrees, width, height, 0);
    }

    private static List<Marker> project(List<Waypoint> marks, HudSnapshot game, WaypointCamera camera, double fovDegrees, int width, int height, int range) {
        double eyeX = camera != null ? camera.x : game.x;
        double eyeY = camera != null ? camera.y : game.y + 1.62;
        double eyeZ = camera != null ? camera.z : game.z;
        float yaw = camera != null ? camera.yaw : game.yaw;
        float pitch = camera != null ? camera.pitch : game.pitch;
        ArrayList<Marker> out = new ArrayList<Marker>();
        for (Waypoint mark : marks) {
            double[] at;
            if (!mark.visible) continue;
            double distance = mark.distanceTo(game.x, game.y, game.z);
            if (range > 0 && distance > (double)range || (at = WaypointProjection.project(eyeX, eyeY, eyeZ, yaw, pitch, fovDegrees, width, height, mark.centerX(), mark.y + 1.0, mark.centerZ())) == null || !(at[0] >= 0.0) || !(at[0] <= (double)width) || !(at[1] >= 0.0) || !(at[1] <= (double)height)) continue;
            out.add(new Marker(mark, (int)Math.round(at[0]), (int)Math.round(at[1]), distance));
        }
        Collections.sort(out, new Comparator<Marker>(){

            @Override
            public int compare(Marker a, Marker b) {
                return Double.compare(b.distance, a.distance);
            }
        });
        return out;
    }

    public List<Waypoint> beamMarks(double x, double y, double z) {
        String key = this.scope;
        if (key == null || !this.gate.active() || !this.gate.option(OPTION_BEAMS)) {
            return Collections.emptyList();
        }
        int range = this.gate.number(OPTION_RANGE);
        ArrayList<Waypoint> out = new ArrayList<Waypoint>();
        for (Waypoint mark : this.store.list(key)) {
            if (!mark.visible || range > 0 && !(mark.distanceTo(x, y, z) <= (double)range)) continue;
            out.add(mark);
        }
        return out;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void saveNow() {
        if (this.dirty) {
            this.dirty = false;
            Object object = this.fileLock;
            synchronized (object) {
                this.store.save(this.file);
            }
        }
    }

    private Waypoint put(String key, Waypoint.Kind kind, String name, double x, double y, double z, int color, long now) {
        Waypoint mark = new Waypoint(this.newId(), WaypointStore.name(name, kind), x, y, z, color, kind, now, true);
        if (!this.store.add(key, mark)) {
            return null;
        }
        this.changed(now);
        return mark;
    }

    private boolean edit(Waypoint mark) {
        boolean done = this.store.replace(this.scope, mark);
        if (done) {
            this.changed(this.clock.millis());
        }
        return done;
    }

    private void changed(long now) {
        ++this.version;
        this.dirty = true;
        this.changedAt = now;
    }

    private void flush(long now) {
        if (this.dirty && now - this.changedAt >= 1000L) {
            this.dirty = false;
            this.write();
        }
    }

    private void write() {
        this.io.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                Object object = WaypointService.this.fileLock;
                synchronized (object) {
                    WaypointService.this.store.save(WaypointService.this.file);
                }
            }
        });
    }

    private String newId() {
        String alphabet = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder out = new StringBuilder(12);
        for (int i = 0; i < 12; ++i) {
            out.append(alphabet.charAt(this.random.nextInt(alphabet.length())));
        }
        return out.toString();
    }

    private static String time(long now) {
        return new SimpleDateFormat("HH:mm").format(new Date(now));
    }

    public static interface Gate {
        public boolean active();

        public boolean blockedByServer();

        public boolean option(String var1);

        public int number(String var1);
    }

    public static interface Clock {
        public long millis();
    }

    public static final class Marker {
        public final Waypoint mark;
        public final int x;
        public final int y;
        public final double distance;

        Marker(Waypoint mark, int x, int y, double distance) {
            this.mark = mark;
            this.x = x;
            this.y = y;
            this.distance = distance;
        }
    }
}

