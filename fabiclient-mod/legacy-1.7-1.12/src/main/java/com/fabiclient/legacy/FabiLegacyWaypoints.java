package com.fabiclient.legacy;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

/**
 * Almacén de waypoints por servidor/mundo y dimensión para Minecraft Legacy (Java 8).
 */
public final class FabiLegacyWaypoints {
    public static final class Waypoint {
        public final String id;
        public final String name;
        public final String world;
        public final int dimension;
        public final double x;
        public final double y;
        public final double z;
        public final int color;
        public final boolean visible;

        public Waypoint(String id, String name, String world, int dimension, double x, double y, double z, int color, boolean visible) {
            this.id = id;
            this.name = name;
            this.world = world;
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
            this.color = color;
            this.visible = visible;
        }

        public double distanceTo(double px, double py, double pz) {
            double dx = this.x - px;
            double dy = this.y - py;
            double dz = this.z - pz;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
    }

    private final File file;
    private final List<Waypoint> items = new ArrayList<Waypoint>();

    public FabiLegacyWaypoints(File file) {
        this.file = file;
    }

    public synchronized void load() {
        items.clear();
        if (file == null || !file.isFile()) {
            return;
        }
        Properties p = new Properties();
        FileInputStream in = null;
        try {
            in = new FileInputStream(file);
            p.load(in);
        } catch (IOException ignored) {
            return;
        } finally {
            if (in != null) {
                try { in.close(); } catch (IOException ignored) {}
            }
        }
        int count = parseInt(p.getProperty("count"), 0);
        for (int i = 0; i < count; i++) {
            String prefix = "wp." + i + ".";
            String id = p.getProperty(prefix + "id");
            String name = p.getProperty(prefix + "name");
            if (id == null || name == null) {
                continue;
            }
            items.add(new Waypoint(
                id,
                name,
                p.getProperty(prefix + "world", "default"),
                parseInt(p.getProperty(prefix + "dim"), 0),
                parseDouble(p.getProperty(prefix + "x"), 0.0),
                parseDouble(p.getProperty(prefix + "y"), 64.0),
                parseDouble(p.getProperty(prefix + "z"), 0.0),
                parseInt(p.getProperty(prefix + "color"), 0x5EC46D),
                Boolean.parseBoolean(p.getProperty(prefix + "visible", "true"))
            ));
        }
    }

    public synchronized void save() {
        if (file == null) {
            return;
        }
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        Properties p = new Properties();
        p.setProperty("count", Integer.toString(items.size()));
        for (int i = 0; i < items.size(); i++) {
            Waypoint w = items.get(i);
            String prefix = "wp." + i + ".";
            p.setProperty(prefix + "id", w.id);
            p.setProperty(prefix + "name", w.name);
            p.setProperty(prefix + "world", w.world);
            p.setProperty(prefix + "dim", Integer.toString(w.dimension));
            p.setProperty(prefix + "x", Double.toString(w.x));
            p.setProperty(prefix + "y", Double.toString(w.y));
            p.setProperty(prefix + "z", Double.toString(w.z));
            p.setProperty(prefix + "color", Integer.toString(w.color));
            p.setProperty(prefix + "visible", Boolean.toString(w.visible));
        }
        FileOutputStream out = null;
        try {
            out = new FileOutputStream(file);
            p.store(out, "FabiClient Legacy waypoints");
        } catch (IOException ignored) {
        } finally {
            if (out != null) {
                try { out.close(); } catch (IOException ignored) {}
            }
        }
    }

    public synchronized List<Waypoint> list(String world, int dimension) {
        List<Waypoint> out = new ArrayList<Waypoint>();
        for (Waypoint w : items) {
            if (w.dimension == dimension && (world == null || world.equals(w.world))) {
                out.add(w);
            }
        }
        return Collections.unmodifiableList(out);
    }

    public synchronized void add(Waypoint wp) {
        if (wp == null) {
            return;
        }
        remove(wp.id);
        items.add(wp);
        save();
    }

    public synchronized boolean remove(String id) {
        if (id == null) {
            return false;
        }
        boolean removed = false;
        for (int i = items.size() - 1; i >= 0; i--) {
            if (id.equals(items.get(i).id)) {
                items.remove(i);
                removed = true;
            }
        }
        if (removed) {
            save();
        }
        return removed;
    }

    private static int parseInt(String s, int fallback) {
        if (s == null) return fallback;
        try { return Integer.parseInt(s.trim()); } catch (NumberFormatException ignored) { return fallback; }
    }

    private static double parseDouble(String s, double fallback) {
        if (s == null) return fallback;
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException ignored) { return fallback; }
    }
}
