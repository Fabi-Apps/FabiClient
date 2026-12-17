/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonArray
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1011
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_3300
 */
package net.millida.mod.actions.attachable;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.minecraft.class_1011;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3300;

public final class AtlasSources {
    private static final class_2960 FILE = ActionsCommon.id("attachable/_atlas_sources.json");
    public static volatile boolean enabled = !"false".equalsIgnoreCase(System.getProperty("ans.atlasSources"));
    private static Map<class_2960, List<Cell>> atlases = Map.of();
    private static int cellSize = 16;
    private static int seenGeneration = -1;

    private AtlasSources() {
    }

    public static boolean has(class_2960 texture) {
        return !enabled ? false : AtlasSources.current(class_310.method_1551().method_1478()).containsKey(texture);
    }

    private static synchronized Map<class_2960, List<Cell>> current(class_3300 resources) {
        int generation = AnimationLookup.generation();
        if (generation != seenGeneration) {
            seenGeneration = generation;
            atlases = AtlasSources.read(resources);
        }
        return atlases;
    }

    private static Map<class_2960, List<Cell>> read(class_3300 resources) {
        HashMap<class_2960, List<Cell>> out = new HashMap<class_2960, List<Cell>>();
        Optional res = resources.method_14486(FILE);
        if (res.isEmpty()) {
            return out;
        }
        try (BufferedReader reader = ((class_3298)res.get()).method_43039();){
            JsonObject root = JsonParser.parseReader((Reader)reader).getAsJsonObject();
            if (root.has("cell")) {
                cellSize = root.get("cell").getAsInt();
            }
            for (Map.Entry e : root.getAsJsonObject("atlases").entrySet()) {
                class_2960 atlas = class_2960.method_12829((String)((String)e.getKey()));
                if (atlas == null) continue;
                ArrayList<Cell> cells = new ArrayList<Cell>();
                for (JsonElement c : ((JsonElement)e.getValue()).getAsJsonArray()) {
                    JsonArray a = c.getAsJsonArray();
                    class_2960 src = class_2960.method_12829((String)a.get(2).getAsString());
                    if (src == null) continue;
                    cells.add(new Cell(a.get(0).getAsInt(), a.get(1).getAsInt(), src));
                }
                out.put(atlas, List.copyOf(cells));
            }
        }
        catch (Exception var15) {
            ActionsCommon.LOGGER.error("[ans] Could not read {}", (Object)FILE, (Object)var15);
        }
        return out;
    }

    public static class_1011 patch(class_3300 resources, class_2960 id, class_1011 image) {
        if (!enabled) {
            return image;
        }
        List<Cell> cells = AtlasSources.current(resources).get(id);
        if (cells == null) {
            return image;
        }
        int n = cellSize;
        for (Cell c : cells) {
            Optional res = resources.method_14486(c.source());
            if (res.isEmpty()) continue;
            try {
                InputStream in = ((class_3298)res.get()).method_14482();
                try {
                    class_1011 src = class_1011.method_4309((InputStream)in);
                    try {
                        int w = src.method_4307();
                        int h = Math.min(src.method_4323(), w);
                        if (w <= 0 || h <= 0) continue;
                        for (int y = 0; y < n; ++y) {
                            for (int x = 0; x < n; ++x) {
                                int dx = c.x() + x;
                                int dy = c.y() + y;
                                if (dx >= image.method_4307() || dy >= image.method_4323()) continue;
                                image.method_61941(dx, dy, src.method_61940(x * w / n, y * h / n));
                            }
                        }
                    }
                    finally {
                        if (src == null) continue;
                        src.close();
                    }
                }
                finally {
                    if (in == null) continue;
                    in.close();
                }
            }
            catch (Exception var20) {
                ActionsCommon.LOGGER.warn("[ans] atlas cell source {} unreadable: {}", (Object)c.source(), (Object)var20.toString());
            }
        }
        return image;
    }

    private record Cell(int x, int y, class_2960 source) {
    }
}

