/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.quick.Flags;

final class FlagAtlas {
    static final int COLUMNS = 16;
    private static final Map<String, Integer> SLOTS = new HashMap<String, Integer>();
    private static Object texture;
    private static int width;
    private static int height;
    private static int generation;
    private static boolean refused;

    private FlagAtlas() {
    }

    static synchronized boolean draw(HudCanvas canvas, List<String> codes, String code, float x, float y, float w, float h) {
        Integer slot;
        if (refused) {
            return false;
        }
        if (texture == null || !SLOTS.containsKey(code)) {
            FlagAtlas.build(canvas, codes, code);
            if (texture == null) {
                return false;
            }
        }
        if ((slot = SLOTS.get(code)) == null) {
            return false;
        }
        int u = slot % 16 * 48;
        int v = slot / 16 * 32;
        int scale = Math.max(1, canvas.guiScale());
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        boolean drawn = canvas.imageRegion(texture, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round((x + w) * (float)scale) - Math.round(x * (float)scale), Math.round((y + h) * (float)scale) - Math.round(y * (float)scale), width, height, u, v, 48, 32, Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    private static void build(HudCanvas canvas, List<String> codes, String extra) {
        ArrayList<String> all = new ArrayList<String>(codes);
        if (!all.contains(extra)) {
            all.add(extra);
        }
        int rows = (all.size() + 16 - 1) / 16;
        int w = 768;
        int h = Math.max(1, rows) * 32;
        int[] pixels = new int[w * h];
        SLOTS.clear();
        for (int i = 0; i < all.size(); ++i) {
            int[] flag = Flags.of((String)all.get(i));
            int ox = i % 16 * 48;
            int oy = i / 16 * 32;
            for (int y = 0; y < 32; ++y) {
                System.arraycopy(flag, y * 48, pixels, (oy + y) * w + ox, 48);
            }
            SLOTS.put((String)all.get(i), i);
        }
        try {
            texture = canvas.texture("millida.flags." + generation++, w, h, pixels);
        }
        catch (RuntimeException unsupported) {
            texture = null;
        }
        if (texture == null) {
            refused = true;
            SLOTS.clear();
            return;
        }
        width = w;
        height = h;
    }
}

