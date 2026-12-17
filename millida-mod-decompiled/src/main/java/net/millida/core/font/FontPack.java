/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Locale;
import net.millida.core.font.GameFont;

public final class FontPack {
    public static final String FOLDER = "millida-font";
    public static final String PACK_ID = "file/millida-font";
    static final String META = "pack.mcmeta";
    static final String DEFINITION = "assets/minecraft/font/default.json";
    static final int EM = 9;
    static final int MIN_OVERSAMPLE = 2;
    static final int MAX_OVERSAMPLE = 8;
    static final float BASELINE = 7.0f;
    static final float OLD_GLYPH_ORIGIN = 3.0f;
    static final int RANGED_FORMAT = 65;
    private static final int[] FREETYPE = new int[]{1, 20, 5};
    private static final int[][] FORMATS = new int[][]{{1, 13, 0, 4}, {1, 15, 0, 5}, {1, 16, 0, 5}, {1, 16, 2, 6}, {1, 17, 0, 7}, {1, 18, 0, 8}, {1, 19, 0, 9}, {1, 19, 3, 12}, {1, 19, 4, 13}, {1, 20, 0, 15}, {1, 20, 2, 18}, {1, 20, 3, 22}, {1, 20, 5, 32}, {1, 21, 0, 34}, {1, 21, 2, 42}, {1, 21, 4, 46}, {1, 21, 5, 55}, {1, 21, 6, 63}, {1, 21, 7, 64}, {1, 21, 9, 69}, {1, 21, 11, 75}, {26, 1, 0, 84}, {26, 2, 0, 88}, {26, 3, 0, 97}, {26, 4, 0, -1}};

    private FontPack() {
    }

    static int[] version(String name) {
        String[] parts;
        if (name == null) {
            return null;
        }
        String release = name.trim();
        int cut = release.indexOf(45);
        if (cut >= 0) {
            release = release.substring(0, cut);
        }
        if ((parts = release.split("\\.")).length < 2 || parts.length > 3) {
            return null;
        }
        int[] out = new int[3];
        try {
            for (int i = 0; i < parts.length; ++i) {
                out[i] = Integer.parseInt(parts[i]);
                if (out[i] >= 0) continue;
                return null;
            }
        }
        catch (NumberFormatException notANumber) {
            return null;
        }
        return out;
    }

    private static int compare(int[] a, int[] b) {
        for (int i = 0; i < 3; ++i) {
            if (a[i] == b[i]) continue;
            return a[i] < b[i] ? -1 : 1;
        }
        return 0;
    }

    public static int resourceFormat(String gameVersion) {
        int[] version = FontPack.version(gameVersion);
        if (version == null) {
            return -1;
        }
        int format = -1;
        for (int[] row : FORMATS) {
            if (FontPack.compare(version, Arrays.copyOf(row, 3)) < 0) continue;
            format = row[3];
        }
        return format;
    }

    public static boolean supported(String gameVersion) {
        return FontPack.resourceFormat(gameVersion) > 0;
    }

    static boolean freeType(String gameVersion) {
        int[] version = FontPack.version(gameVersion);
        return version != null && FontPack.compare(version, FREETYPE) >= 0;
    }

    public static int oversampleFor(int guiScale) {
        return Math.max(2, Math.min(8, guiScale));
    }

    public static String meta(String gameVersion) {
        int format = FontPack.resourceFormat(gameVersion);
        if (format <= 0) {
            throw new IllegalArgumentException("no resource pack format for Minecraft " + gameVersion);
        }
        String description = "\"description\":{\"translate\":\"millida.font_pack.description\"}";
        if (format >= 65) {
            return "{\"pack\":{" + description + ",\"min_format\":" + format + ",\"max_format\":" + format + "}}\n";
        }
        return "{\"pack\":{" + description + ",\"pack_format\":" + format + "}}\n";
    }

    public static String definition(GameFont font, String gameVersion, int oversample) {
        String filter;
        float shift;
        float size;
        if (FontPack.freeType(gameVersion)) {
            size = 9.0f;
            shift = 0.0f;
            filter = ",\"filter\":{\"uniform\":false}";
        } else {
            float height = font.ascent - font.descent;
            size = 9.0f * height / (float)font.unitsPerEm;
            float ascent = 9.0f * (float)font.ascent / (float)font.unitsPerEm;
            shift = (10.0f - ascent) / 2.0f;
            filter = "";
        }
        return "{\"providers\":[{\"type\":\"ttf\",\"file\":\"millida:" + font.file + "\",\"shift\":[0.0," + FontPack.number(shift) + "],\"size\":" + FontPack.number(size) + ",\"oversample\":" + FontPack.number(FontPack.oversampleFor(oversample)) + filter + "}]}\n";
    }

    private static String number(float value) {
        return String.format(Locale.ROOT, "%.3f", Float.valueOf(value));
    }

    public static boolean write(File packsFolder, GameFont font, String gameVersion, int oversample) throws IOException {
        File root = new File(packsFolder, FOLDER);
        boolean changed = FontPack.put(new File(root, META), FontPack.meta(gameVersion));
        return FontPack.put(new File(root, DEFINITION), FontPack.definition(font, gameVersion, oversample)) || changed;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean put(File target, String text) throws IOException {
        byte[] bytes = text.getBytes(StandardCharsets.UTF_8);
        if (target.isFile() && Arrays.equals(Files.readAllBytes(target.toPath()), bytes)) {
            return false;
        }
        File parent = target.getParentFile();
        if (!parent.isDirectory() && !parent.mkdirs()) {
            throw new IOException("cannot create " + parent);
        }
        File part = new File(parent, target.getName() + ".part");
        try {
            Files.write(part.toPath(), bytes, new OpenOption[0]);
            try {
                Files.move(part.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
            catch (AtomicMoveNotSupportedException sameVolumeOnly) {
                Files.move(part.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        finally {
            Files.deleteIfExists(part.toPath());
        }
        return true;
    }
}

