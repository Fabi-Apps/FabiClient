package com.fabiclient.mod.waypoints;

import com.fabiclient.mod.FabiClientMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MultiWaypoints {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Type LIST_TYPE = new TypeToken<List<Waypoint>>() {}.getType();

    private final Path file;
    private final List<Waypoint> items = new ArrayList<>();

    public MultiWaypoints(Path gameDir) {
        this.file = gameDir.resolve("config").resolve("fabiclient").resolve("waypoints.json");
        reload();
    }

    public synchronized void reload() {
        items.clear();
        if (!Files.isRegularFile(file)) return;
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            List<Waypoint> loaded = GSON.fromJson(raw, LIST_TYPE);
            if (loaded != null) {
                for (Waypoint wp : loaded) {
                    if (wp != null && wp.name != null && !wp.name.isBlank()) {
                        items.add(wp);
                    }
                }
            }
        } catch (Exception e) {
            FabiClientMod.LOGGER.warn("No se pudo leer waypoints.json", e);
        }
    }

    public synchronized void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(items), StandardCharsets.UTF_8);
        } catch (IOException e) {
            FabiClientMod.LOGGER.warn("No se pudo guardar waypoints.json", e);
        }
    }

    public synchronized List<Waypoint> all() {
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    public synchronized List<Waypoint> matching(String scope, String dimension) {
        List<Waypoint> out = new ArrayList<>();
        for (Waypoint wp : items) {
            if (!wp.visible) continue;
            if (scope != null && !scope.isBlank() && wp.scope != null && !wp.scope.isBlank() && !scope.equals(wp.scope)) {
                continue;
            }
            if (dimension != null && !dimension.isBlank() && wp.dimension != null && !wp.dimension.isBlank() && !dimension.equals(wp.dimension)) {
                continue;
            }
            out.add(wp);
        }
        return out;
    }

    public synchronized void add(Waypoint wp) {
        if (wp == null || wp.name == null || wp.name.isBlank()) return;
        items.add(wp);
        save();
    }

    public synchronized boolean remove(String id) {
        if (id == null) return false;
        boolean removed = items.removeIf(w -> id.equals(w.id));
        if (removed) save();
        return removed;
    }

    public synchronized void toggleVisible(String id) {
        for (Waypoint wp : items) {
            if (id != null && id.equals(wp.id)) {
                wp.visible = !wp.visible;
                save();
                return;
            }
        }
    }
}
