/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social.graffiti;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.json.JsonValue;

public final class SprayArt {
    public static final int MIN_SIZE = 4;
    public static final int MAX_SIZE = 32;
    public static final int MAX_COLORS = 36;
    public static final String DIGITS = "0123456789abcdefghijklmnopqrstuvwxyz";
    public static final String FREE = "millida";
    private static final Map<String, SprayArt> BUILT_IN = new LinkedHashMap<String, SprayArt>();
    private final String id;
    private final String name;
    private final boolean plus;
    private final int size;
    private final int[] pixels;

    SprayArt(String id, String name, boolean plus, int size, int[] pixels) {
        this.id = id;
        this.name = name;
        this.plus = plus;
        this.size = size;
        this.pixels = pixels;
    }

    private static void add(String id, String name, boolean plus, String[] palette, String rows) {
        SprayArt art = SprayArt.decode(id, name, plus, 16, palette, rows);
        if (art != null) {
            BUILT_IN.put(id, art);
        }
    }

    public static SprayArt builtIn(String id) {
        return id == null ? null : BUILT_IN.get(id.toLowerCase(Locale.ROOT));
    }

    public static List<SprayArt> builtIns() {
        return Collections.unmodifiableList(new ArrayList<SprayArt>(BUILT_IN.values()));
    }

    public static SprayArt parse(String id, String name, JsonValue spray) {
        if (id == null || spray == null || !spray.isObject()) {
            return null;
        }
        int size = spray.get("size").asInt(0);
        JsonValue paletteJson = spray.get("palette");
        if (!paletteJson.isArray()) {
            return null;
        }
        ArrayList<String> palette = new ArrayList<String>();
        for (JsonValue entry : paletteJson.items()) {
            palette.add(entry.asString(""));
        }
        return SprayArt.decode(id, name, false, size, palette.toArray(new String[0]), spray.get("pixels").asString(null));
    }

    static SprayArt decode(String id, String name, boolean plus, int size, String[] palette, String rows) {
        if (size < 4 || size > 32 || rows == null || rows.length() != size * size || palette == null || palette.length == 0 || palette.length > 36) {
            return null;
        }
        int[] colors = new int[palette.length];
        for (int i = 0; i < palette.length; ++i) {
            Integer argb = SprayArt.argb(palette[i]);
            if (argb == null) {
                return null;
            }
            colors[i] = argb;
        }
        int[] pixels = new int[size * size];
        for (int i = 0; i < pixels.length; ++i) {
            int index = DIGITS.indexOf(Character.toLowerCase(rows.charAt(i)));
            if (index < 0 || index >= colors.length) {
                return null;
            }
            pixels[i] = colors[index];
        }
        return new SprayArt(id, name == null ? id : name, plus, size, pixels);
    }

    static Integer argb(String hex) {
        if (hex == null) {
            return null;
        }
        String value = hex.trim();
        if (value.startsWith("#")) {
            value = value.substring(1);
        }
        if (value.length() == 6) {
            value = "FF" + value;
        }
        if (value.length() != 8) {
            return null;
        }
        try {
            return (int)Long.parseLong(value, 16);
        }
        catch (NumberFormatException broken) {
            return null;
        }
    }

    public String id() {
        return this.id;
    }

    public String name() {
        return this.name;
    }

    public boolean plus() {
        return this.plus;
    }

    public int size() {
        return this.size;
    }

    public int pixel(int column, int row) {
        return this.pixels[row * this.size + column];
    }

    public int painted() {
        int count = 0;
        for (int pixel : this.pixels) {
            if (pixel >>> 24 == 0) continue;
            ++count;
        }
        return count;
    }

    static {
        SprayArt.add(FREE, "Millida", false, new String[]{"00000000", "FF5EC64D", "FF8ED782", "FF408734", "FFFFFFFF", "FF4A9C3D", "FF52AE44"}, "0222222222222220111111111111111611111111111111161114444441144116111444444514451611144555544155161114451114451116111445144154411611144514451445161114451155144516111445111114451611144444444445161114444444444516111155555555551611111111111111160333333333333330");
        SprayArt.add("heart", "\u0421\u0435\u0440\u0434\u0446\u0435", true, new String[]{"00000000", "FFFF6B9E", "FFFFB3CC", "FF8A1F45"}, "0000000000000000003330000333000003111300311130003122113311111300312111111111130031111111111113003111111111111300031111111111300000311111111300000003111111300000000031111300000000000311300000000000003300000000000000000000000000000000000000000000000000000000");
        SprayArt.add("gg", "GG", true, new String[]{"00000000", "FFFFD45E", "FF8F6A12"}, "0000000000000000011111000111110011222220112222201120000011200000112000001120000011201110112011101120022011200220112000201120002011111120111111200222222002222220000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000000");
    }
}

