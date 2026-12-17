/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.scene.SceneStyle;
import net.millida.core.hud.visual.scene.WorldCut;
import net.millida.core.hud.visual.scene.WorldSnapshot;
import net.millida.core.platform.ModLogger;

public final class WorldMemory {
    public static final String GLUE_CLASS = "net.millida.mod.ui.WorldCapture";
    public static final String MENU_SERVERS = "world_servers";
    public static final String FOLDER = "world-memory";
    static final String SUFFIX = ".mws";
    static final String PARTIAL = ".part";
    static final int KEEP = 3;
    static final long MAX_FILE_BYTES = 0x200000L;
    static final long GRAB_BUDGET_NANOS = 150000000L;
    static final int MIN_SOLID = 200;
    private static final Object FILES = new Object();
    private static final AtomicInteger REVISION = new AtomicInteger();
    private static final AtomicBoolean CUTTING = new AtomicBoolean();
    private static volatile Path root;
    private static volatile Probe probe;
    private static volatile boolean glueTried;

    private WorldMemory() {
    }

    public static void root(Path folder) {
        root = folder;
    }

    public static void install(Probe value) {
        probe = value;
    }

    public static int revision() {
        return REVISION.get();
    }

    public static String worldKey(String levelName) {
        return "world:" + levelName;
    }

    public static String serverKey(String address) {
        return "server:" + address.trim().toLowerCase(Locale.ROOT);
    }

    public static void leaving() {
        WorldCut.Grab grab;
        Path folder = root;
        if (folder == null || !HudHooks.started() || !WorldMemory.wanted(false) && !WorldMemory.wanted(true)) {
            return;
        }
        Probe source = WorldMemory.probe();
        if (source == null || CUTTING.get()) {
            return;
        }
        try {
            Spot spot = source.spot();
            if (spot == null || spot.key == null || spot.key.isEmpty() || !WorldMemory.wanted(spot.server)) {
                return;
            }
            grab = WorldCut.grab(spot, 150000000L, WorldCut.SYSTEM);
        }
        catch (LinkageError | RuntimeException failure) {
            WorldMemory.warn("Millida: the place you left could not be remembered for the menu: " + failure);
            return;
        }
        if (grab == null) {
            WorldMemory.warn("Millida: reading the place you left took too long, the menu keeps the previous scene");
            return;
        }
        if (!CUTTING.compareAndSet(false, true)) {
            return;
        }
        Thread thread = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    WorldMemory.remember(grab);
                }
                finally {
                    CUTTING.set(false);
                }
            }
        }, "Millida world memory");
        thread.setDaemon(true);
        thread.setPriority(1);
        thread.start();
    }

    static boolean wanted(boolean server) {
        ModuleState menu = HudHooks.state("menu_scene");
        boolean menuOn = menu != null && HudHooks.active("menu_scene") && SceneStyle.of(menu.text("style")) == SceneStyle.WORLD;
        return WorldMemory.wanted(server, menuOn, menuOn && menu.bool(MENU_SERVERS));
    }

    static boolean wanted(boolean server, boolean menuOn, boolean menuServers) {
        return menuOn && (!server || menuServers);
    }

    private static Probe probe() {
        block3: {
            Probe found = probe;
            if (found != null || glueTried) {
                return found;
            }
            glueTried = true;
            try {
                Class.forName(GLUE_CLASS).getMethod("install", new Class[0]).invoke(null, new Object[0]);
            }
            catch (LinkageError | ReflectiveOperationException absent) {
                ModLogger log = HudHooks.logger();
                if (log == null) break block3;
                log.debug("Millida: this game version cannot remember the world for the menu");
            }
        }
        return probe;
    }

    private static void remember(WorldCut.Grab grab) {
        WorldSnapshot snapshot;
        try {
            snapshot = WorldCut.build(grab, System.currentTimeMillis());
        }
        catch (LinkageError | RuntimeException failure) {
            WorldMemory.warn("Millida: the place you left could not be read for the menu: " + failure);
            return;
        }
        if (snapshot.solidCount() < 200) {
            return;
        }
        try {
            WorldMemory.save(root, snapshot);
        }
        catch (IOException failure) {
            WorldMemory.warn("Millida: the place you left could not be saved for the menu: " + failure);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void save(Path folder, WorldSnapshot snapshot) throws IOException {
        if (folder == null) {
            return;
        }
        Object object = FILES;
        synchronized (object) {
            Files.createDirectories(folder, new FileAttribute[0]);
            Path target = folder.resolve(WorldMemory.fileName(snapshot.key));
            Path partial = folder.resolve(WorldMemory.fileName(snapshot.key) + PARTIAL);
            try {
                try (OutputStream out = Files.newOutputStream(partial, new OpenOption[0]);){
                    snapshot.write(out);
                }
                if (Files.size(partial) > 0x200000L) {
                    throw new IOException("the snapshot is larger than 2097152 bytes");
                }
                try {
                    Files.move(partial, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
                }
                catch (AtomicMoveNotSupportedException unsupported) {
                    Files.move(partial, target, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            finally {
                Files.deleteIfExists(partial);
            }
            WorldMemory.prune(folder);
        }
        REVISION.incrementAndGet();
    }

    static void prune(Path folder) throws IOException {
        List<Path> kept = WorldMemory.snapshots(folder);
        for (int i = 3; i < kept.size(); ++i) {
            Files.deleteIfExists(kept.get(i));
        }
    }

    public static WorldSnapshot latest() {
        return WorldMemory.latest(root);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static WorldSnapshot latest(Path folder) {
        if (folder == null) {
            return null;
        }
        Object object = FILES;
        synchronized (object) {
            List<Path> found;
            try {
                found = WorldMemory.snapshots(folder);
            }
            catch (IOException unreadable) {
                return null;
            }
            for (Path file : found) {
                WorldSnapshot snapshot = WorldMemory.load(file, null);
                if (snapshot == null) continue;
                return snapshot;
            }
            return null;
        }
    }

    public static WorldSnapshot find(String key) {
        return WorldMemory.find(root, key);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static WorldSnapshot find(Path folder, String key) {
        if (folder == null || key == null || key.isEmpty()) {
            return null;
        }
        Object object = FILES;
        synchronized (object) {
            Path file = folder.resolve(WorldMemory.fileName(key));
            return Files.isRegularFile(file, new LinkOption[0]) ? WorldMemory.load(file, key) : null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static WorldSnapshot load(Path file, String key) {
        WorldSnapshot worldSnapshot;
        if (Files.size(file) > 0x200000L) {
            return null;
        }
        InputStream in = Files.newInputStream(file, new OpenOption[0]);
        try {
            WorldSnapshot snapshot = WorldSnapshot.read(in);
            worldSnapshot = key == null || key.equals(snapshot.key) ? snapshot : null;
        }
        catch (Throwable throwable) {
            try {
                in.close();
                throw throwable;
            }
            catch (IOException | RuntimeException broken) {
                ModLogger log = HudHooks.logger();
                if (log != null) {
                    log.debug("Millida: skipped a broken world snapshot " + file.getFileName() + ": " + broken);
                }
                return null;
            }
        }
        in.close();
        return worldSnapshot;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static List<Path> snapshots(Path folder) throws IOException {
        ArrayList<Path> found = new ArrayList<Path>();
        if (!Files.isDirectory(folder, new LinkOption[0])) {
            return found;
        }
        try (DirectoryStream<Path> listing = Files.newDirectoryStream(folder, "*.mws");){
            for (Path path : listing) {
                if (!Files.isRegularFile(path, new LinkOption[0])) continue;
                found.add(path);
            }
        }
        final ArrayList<Long> times = new ArrayList<Long>();
        for (Path each : found) {
            times.add(Files.getLastModifiedTime(each, new LinkOption[0]).toMillis());
        }
        ArrayList<Integer> arrayList = new ArrayList<Integer>();
        for (int i = 0; i < found.size(); ++i) {
            arrayList.add(i);
        }
        Collections.sort(arrayList, new Comparator<Integer>(){

            @Override
            public int compare(Integer a, Integer b) {
                return ((Long)times.get(b)).compareTo((Long)times.get(a));
            }
        });
        ArrayList<Path> sorted = new ArrayList<Path>();
        for (Integer index : arrayList) {
            sorted.add((Path)found.get(index));
        }
        return sorted;
    }

    static String fileName(String key) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-1").digest(key.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < 10; ++i) {
                hex.append(String.format(Locale.ROOT, "%02x", digest[i] & 0xFF));
            }
            return hex + SUFFIX;
        }
        catch (NoSuchAlgorithmException missing) {
            throw new IllegalStateException("SHA-1 is part of every Java runtime", missing);
        }
    }

    private static void warn(String message) {
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn(message);
        }
    }

    public static interface Probe {
        public Spot spot();
    }

    public static final class Spot {
        final String key;
        final boolean server;
        final double x;
        final double y;
        final double z;
        final float yawDegrees;
        final int dimension;
        final long dayTime;
        final Sight sight;

        public Spot(String key, boolean server, double x, double y, double z, float yawDegrees, int dimension, long dayTime, Sight sight) {
            this.key = key;
            this.server = server;
            this.x = x;
            this.y = y;
            this.z = z;
            this.yawDegrees = yawDegrees;
            this.dimension = dimension;
            this.dayTime = dayTime;
            this.sight = sight;
        }
    }

    public static interface Sight {
        public Object block(int var1, int var2, int var3);

        public boolean air(Object var1);

        public String name(Object var1);

        public int tint(int var1, int var2, int var3, int var4);

        public boolean opaque(Object var1);

        public boolean fluid(Object var1);

        public int emission(Object var1);
    }
}

