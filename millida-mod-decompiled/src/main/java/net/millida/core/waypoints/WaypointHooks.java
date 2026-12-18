/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.waypoints;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executor;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.platform.ExitHooks;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointCamera;
import net.millida.core.waypoints.WaypointService;
import net.millida.core.waypoints.WaypointStore;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class WaypointHooks {
    public static final String FILE_NAME = "millida-waypoints.json";
    public static final double DEFAULT_FOV = 70.0;
    private static volatile WaypointService service;
    private static volatile double fov;
    private static volatile boolean beams;
    private static final long FRAME_FRESH_NANOS = 250000000L;
    private static volatile WaypointCamera frame;
    private static volatile long frameAt;
    private static volatile Layer layer;
    public static final long PREVIEW_MILLIS = 300000L;
    private static volatile Preview preview;

    private WaypointHooks() {
    }

    public static void layer(Layer value) {
        layer = value;
    }

    public static List<Waypoint> layerMarks() {
        String scope;
        WaypointService current = service;
        Layer source = layer;
        String string = scope = current == null ? null : current.scope();
        if (scope == null) {
            return Collections.emptyList();
        }
        List<Waypoint> marks = source == null ? Collections.emptyList() : source.marks(scope);
        Preview shown = preview;
        if (shown == null || !shown.scope.equals(scope) || System.currentTimeMillis() >= shown.until) {
            return marks;
        }
        ArrayList<Waypoint> both = new ArrayList<Waypoint>(marks.size() + 1);
        both.addAll(marks);
        both.add(shown.mark);
        return both;
    }

    public static void preview(String scope, Waypoint mark) {
        preview = scope == null || mark == null ? null : new Preview(scope, mark, System.currentTimeMillis() + 300000L);
    }

    public static boolean previewing(String scope, Waypoint mark) {
        Preview shown = preview;
        return shown != null && mark != null && shown.scope.equals(scope) && shown.mark.name.equals(mark.name) && shown.mark.x == mark.x && shown.mark.y == mark.y && shown.mark.z == mark.z && System.currentTimeMillis() < shown.until;
    }

    public static synchronized WaypointService start(Path configDir, Executor io) {
        Path file;
        WaypointService started;
        if (service == null && !ExitHooks.add("millida-waypoints-save", new Runnable(started = (service = new WaypointService(WaypointStore.load(file = configDir == null ? null : configDir.resolve(FILE_NAME)), file, io, new HudGate(), new WaypointService.Clock(){

            @Override
            public long millis() {
                return System.currentTimeMillis();
            }
        }, new Random()))){

            {

            }

            @Override
            public void run() {
                started.saveNow();
            }
        })) {
            started.saveNow();
        }
        return service;
    }

    public static WaypointService service() {
        return service;
    }

    public static void fov(double degrees) {
        if (degrees > 1.0 && degrees < 179.0) {
            fov = degrees;
        }
    }

    public static double fov() {
        return fov;
    }

    public static void supportBeams() {
        beams = true;
    }

    public static boolean beamsSupported() {
        return beams;
    }

    public static boolean pixelBeams() {
        Hud hud = HudHooks.hud();
        return hud != null && "pixel".equals(hud.theme().id());
    }

    public static void frame(WaypointCamera camera) {
        frame = camera;
        frameAt = System.nanoTime();
    }

    public static WaypointCamera frame() {
        WaypointCamera last = frame;
        return last != null && System.nanoTime() - frameAt < 250000000L ? last : null;
    }

    public static void world(String name) {
        WaypointService current = service;
        if (current != null) {
            current.world(name);
        }
    }

    public static void tick(HudSnapshot game, long now) {
        WaypointService current = service;
        if (current != null && game != null) {
            current.tick(game, now);
        }
    }

    public static Waypoint quick() {
        WaypointService current = service;
        return current == null ? null : current.quick();
    }

    static {
        fov = 70.0;
    }

    public static interface Layer {
        public List<Waypoint> marks(String var1);
    }

    private static final class Preview {
        final String scope;
        final Waypoint mark;
        final long until;

        Preview(String scope, Waypoint mark, long until) {
            this.scope = scope;
            this.mark = mark;
            this.until = until;
        }
    }

    static final class HudGate
    implements WaypointService.Gate {
        HudGate() {
        }

        @Override
        public boolean active() {
            return HudHooks.active("waypoints");
        }

        @Override
        public boolean blockedByServer() {
            Hud hud = HudHooks.hud();
            HudModule module = hud == null ? null : hud.registry().get("waypoints");
            return module != null && hud.blockedByServer(module);
        }

        @Override
        public boolean option(String id) {
            return HudHooks.bool("waypoints", id);
        }

        @Override
        public int number(String id) {
            ModuleState state = HudHooks.state("waypoints");
            return state == null ? 0 : state.integer(id);
        }
    }
}

