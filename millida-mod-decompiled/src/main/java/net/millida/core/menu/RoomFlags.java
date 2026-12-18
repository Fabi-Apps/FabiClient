/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Room;

final class RoomFlags {
    private static final Map<String, int[]> FLAGS = new HashMap<String, int[]>();
    private static final Set<String> VERTICAL = new HashSet<String>();

    private RoomFlags() {
    }

    static boolean has(String lang) {
        return FLAGS.containsKey(lang);
    }

    static void draw(Ds d, String lang, float x, float y) {
        int[] stripes = FLAGS.get(lang);
        if (stripes == null) {
            return;
        }
        boolean vertical = VERTICAL.contains(lang);
        float w = 16.0f;
        float h = 12.0f;
        for (int i = 0; i < stripes.length; ++i) {
            if (vertical) {
                d.rect(x + w * (float)i / (float)stripes.length, y, w / (float)stripes.length + 0.5f, h, stripes[i]);
                continue;
            }
            d.rect(x, y + h * (float)i / (float)stripes.length, w, h / (float)stripes.length + 0.5f, stripes[i]);
        }
    }

    static void logo(Ds d, Room room, float x, float y, float size) {
        int hash = 0;
        for (int i = 0; i < room.title.length(); ++i) {
            hash = (hash * 31 + room.title.charAt(i)) % 360;
        }
        d.notch(x, y, size, size, 4.0f, RoomFlags.hue(hash, 0.38f, 0.3f));
        d.icon("server", x + size * 0.2f, y + size * 0.2f, size * 0.6f, -856165910);
    }

    static int hue(int degrees, float saturation, float lightness) {
        float c = (1.0f - Math.abs(2.0f * lightness - 1.0f)) * saturation;
        float h = (float)degrees / 60.0f;
        float x = c * (1.0f - Math.abs(h % 2.0f - 1.0f));
        float r = 0.0f;
        float g = 0.0f;
        float b = 0.0f;
        int sector = (int)h;
        if (sector == 0) {
            r = c;
            g = x;
        } else if (sector == 1) {
            r = x;
            g = c;
        } else if (sector == 2) {
            g = c;
            b = x;
        } else if (sector == 3) {
            g = x;
            b = c;
        } else if (sector == 4) {
            r = x;
            b = c;
        } else {
            r = c;
            b = x;
        }
        float m = lightness - c / 2.0f;
        return 0xFF000000 | Math.round((r + m) * 255.0f) << 16 | Math.round((g + m) * 255.0f) << 8 | Math.round((b + m) * 255.0f);
    }

    static {
        FLAGS.put("ru", new int[]{-723724, -14000982, -2807010});
        FLAGS.put("en", new int[]{-12829842, -723724, -5103052});
        FLAGS.put("uk", new int[]{-13996357, -11008});
        FLAGS.put("de", new int[]{-15658735, -2293760, -12800});
        FLAGS.put("es", new int[]{-3798242, -15360, -3798242});
        FLAGS.put("pt", new int[]{-16487880, -16487880, -2479844, -2479844, -2479844});
        FLAGS.put("fr", new int[]{-16755292, -723724, -1097419});
        FLAGS.put("pl", new int[]{-723724, -2354116});
        VERTICAL.add("fr");
        VERTICAL.add("pt");
    }
}

