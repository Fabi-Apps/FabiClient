/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.LinkedHashMap;
import java.util.Map;

public final class GameVideo {
    public static final String RENDER = "renderDistance";
    public static final String SIMULATION = "simulationDistance";
    public static final String GRAPHICS = "graphics";
    public static final String CLOUDS = "clouds";
    public static final String SMOOTH = "smoothLighting";
    public static final String SHADOWS = "entityShadows";
    public static final String BIOME_BLEND = "biomeBlend";
    public static final String MIPMAPS = "mipmaps";
    public static final String PARTICLES = "particles";
    public static final String VSYNC = "vsync";
    public static final String MAX_FPS = "maxFps";
    public static final String ENTITIES = "entityDistance";
    public static final String CHUNK_FADE = "chunkFade";
    public static final String WEATHER = "weatherRadius";
    public static final String LEAVES = "cutoutLeaves";
    public static final String VIGNETTE = "vignette";
    public static final String TRANSPARENCY = "improvedTransparency";
    public static final String CHUNK_UPDATES = "chunkUpdates";
    public static final String MENU_BLUR = "menuBlur";
    public static final String FILTERING = "textureFiltering";
    public static final String ANISOTROPY = "anisotropy";
    public static final String IDLE_FPS = "inactivityFps";
    private static volatile Access access;

    private GameVideo() {
    }

    public static void access(Access value) {
        access = value;
    }

    public static boolean available() {
        return access != null;
    }

    public static Map<String, String> read() {
        Access known = access;
        return known == null ? new LinkedHashMap() : known.read();
    }

    public static void apply(Map<String, String> values) {
        Access known = access;
        if (known != null && values != null && !values.isEmpty()) {
            known.apply(values);
        }
    }

    public static String write(Map<String, String> values) {
        StringBuilder out = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (out.length() > 0) {
                out.append(';');
            }
            out.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return out.toString();
    }

    public static Map<String, String> parse(String text) {
        LinkedHashMap<String, String> out = new LinkedHashMap<String, String>();
        if (text == null) {
            return out;
        }
        for (String pair : text.split(";")) {
            int eq = pair.indexOf(61);
            if (eq <= 0) continue;
            out.put(pair.substring(0, eq), pair.substring(eq + 1));
        }
        return out;
    }

    public static interface Access {
        public Map<String, String> read();

        public void apply(Map<String, String> var1);
    }
}

