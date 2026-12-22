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
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.Minecraft;

public final class WaypointManager {
    public static final int[] PALETTE = {
        0xFF5EC46D, // Verde FabiClient
        0xFF5EC3FF, // Cian
        0xFFB78BFF, // Violeta
        0xFFFFD84A, // Ámbar
        0xFFFF7A5E, // Coral
        0xFFFFFFFF  // Blanco
    };

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final Type LIST_TYPE = new TypeToken<List<Waypoint>>() {}.getType();

    private final Path file;
    private final List<Waypoint> waypoints = new ArrayList<>();

    public WaypointManager(Path gameDir) {
        this.file = gameDir.resolve("config").resolve("fabiclient").resolve("waypoints.json");
        load();
    }

    public synchronized void load() {
        waypoints.clear();
        if (!Files.isRegularFile(file)) return;
        try {
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            List<Waypoint> parsed = GSON.fromJson(raw, LIST_TYPE);
            if (parsed != null) {
                for (Waypoint wp : parsed) {
                    if (wp != null && wp.name != null && wp.scope != null && wp.dimension != null) {
                        waypoints.add(wp);
                    }
                }
            }
        } catch (Exception e) {
            FabiClientMod.LOGGER.warn("No se pudieron cargar waypoints.json", e);
        }
    }

    public synchronized void save() {
        try {
            Files.createDirectories(file.getParent());
            Path tmp = file.resolveSibling("waypoints.json.tmp");
            Files.writeString(tmp, GSON.toJson(waypoints), StandardCharsets.UTF_8);
            Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            FabiClientMod.LOGGER.warn("No se pudieron guardar waypoints.json", e);
        }
    }

    public String currentScope(Minecraft mc) {
        if (mc == null || mc.level == null) return null;
        if (mc.isLocalServer() && mc.getSingleplayerServer() != null) {
            return "local:" + mc.getSingleplayerServer().getWorldData().getLevelName();
        }
        if (mc.getCurrentServer() != null) {
            return "server:" + mc.getCurrentServer().ip.toLowerCase();
        }
        return "session:default";
    }

    public String currentDimension(Minecraft mc) {
        if (mc == null || mc.level == null) return "minecraft:overworld";
        return mc.level.dimension().identifier().toString();
    }

    public synchronized List<String> scopes() {
        Set<String> out = new LinkedHashSet<>();
        for (Waypoint wp : waypoints) out.add(wp.scope);
        return new ArrayList<>(out);
    }

    public synchronized List<Waypoint> list(String scope) {
        if (scope == null) return Collections.emptyList();
        List<Waypoint> out = new ArrayList<>();
        for (Waypoint wp : waypoints) {
            if (scope.equals(wp.scope)) out.add(wp);
        }
        return out;
    }

    public synchronized List<Waypoint> visibleInCurrentWorld(Minecraft mc) {
        String scope = currentScope(mc);
        String dim = currentDimension(mc);
        if (scope == null) return Collections.emptyList();
        List<Waypoint> out = new ArrayList<>();
        for (Waypoint wp : waypoints) {
            if (wp.visible && scope.equals(wp.scope) && dim.equals(wp.dimension)) {
                out.add(wp);
            }
        }
        return out;
    }

    public synchronized Waypoint addAtPlayer(Minecraft mc, String name, int color) {
        if (mc == null || mc.player == null || mc.level == null) return null;
        String scope = currentScope(mc);
        String dim = currentDimension(mc);
        String cleanName = (name == null || name.isBlank()) ? "Marcador #" + (list(scope).size() + 1) : name.trim();
        Waypoint wp = new Waypoint(
            cleanName,
            scope,
            dim,
            Math.floor(mc.player.getX()) + 0.5,
            Math.floor(mc.player.getY()),
            Math.floor(mc.player.getZ()) + 0.5,
            color | 0xFF000000
        );
        waypoints.add(wp);
        save();
        return wp;
    }

    public synchronized Waypoint addAt(Minecraft mc, String name, String dimension, double x, double y, double z, int color) {
        if (mc == null || mc.level == null) return null;
        String scope = currentScope(mc);
        String dim = (dimension == null || dimension.isBlank()) ? currentDimension(mc) : dimension;
        String cleanName = (name == null || name.isBlank()) ? "Marcador #" + (list(scope).size() + 1) : name.trim();
        Waypoint wp = new Waypoint(cleanName, scope, dim, Math.floor(x) + 0.5, Math.floor(y), Math.floor(z) + 0.5, color | 0xFF000000);
        waypoints.add(wp);
        save();
        return wp;
    }

    public synchronized void toggleVisible(String id) {
        for (Waypoint wp : waypoints) {
            if (wp.id.equals(id)) {
                wp.visible = !wp.visible;
                save();
                return;
            }
        }
    }

    public synchronized void setColor(String id, int color) {
        for (Waypoint wp : waypoints) {
            if (wp.id.equals(id)) {
                wp.color = color | 0xFF000000;
                save();
                return;
            }
        }
    }

    public synchronized void rename(String id, String name) {
        if (name == null || name.isBlank()) return;
        for (Waypoint wp : waypoints) {
            if (wp.id.equals(id)) {
                wp.name = name.trim();
                save();
                return;
            }
        }
    }

    public synchronized void remove(String id) {
        if (waypoints.removeIf(w -> w.id.equals(id))) {
            save();
        }
    }
}
