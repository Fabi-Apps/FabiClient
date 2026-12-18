/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import java.util.HashSet;
import java.util.Iterator;
import net.millida.core.cosmetics.PlusPromo;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PlusMark {
    private static final String[][] GLYPHS = new String[][]{{"P", "####.", "##.##", "##.##", "####.", "##...", "##..."}, {"L", "##...", "##...", "##...", "##...", "#####", "#####"}, {"U", "##.##", "##.##", "##.##", "##.##", "#####", ".###."}, {"S", ".####", "##...", ".###.", "...##", "...##", "####."}, {"D", "####.", "##.##", "##.##", "##.##", "##.##", "####."}, {"I", "##", "##", "##", "##", "##", "##"}, {"A", ".###.", "##.##", "##.##", "#####", "##.##", "##.##"}, {"M", "##...##", "###.###", "#######", "##.#.##", "##...##", "##...##"}, {"O", ".###.", "##.##", "##.##", "##.##", "##.##", ".###."}, {"N", "##..##", "###.##", "######", "##.###", "##..##", "##..##"}};
    private static final int HEIGHT = 9;
    private static final int[] PLUS = new int[]{-14938109, -12967162, -672468, -6774, -3898353};
    private static final int[] DIAMOND = new int[]{-16378837, -16047290, -11552513, -2952705, -13995056};
    private static final int[] RED = new int[]{-13957883, -11924982, -2080704, -25958, -6283232};
    private static final int STRIKE = -50373;
    private static final int TIMER = -30070;
    private static int[] redPixels;
    private static int redWidth;
    private static int[] plusPixels;
    private static int[] diamondPixels;
    private static int plusWidth;
    private static int diamondWidth;

    private PlusMark() {
    }

    public static float width(float height) {
        return PlusMark.width(height, false);
    }

    public static float width(float height, boolean diamond) {
        return PlusMark.plainWidth(height, diamond);
    }

    public static float widthFor(HudCanvas canvas, float height, boolean open) {
        float mark = PlusMark.plainWidth(height, false);
        return PlusMark.timed(open) ? mark + PlusMark.timerGap(height) + PlusMark.timerWidth(canvas, height) : mark;
    }

    public static boolean timed(boolean open) {
        return open && HudHooks.promoLeft() >= 0L;
    }

    private static float plainWidth(float height, boolean diamond) {
        PlusMark.pixels(diamond);
        return (float)(diamond ? diamondWidth : plusWidth) * height / 9.0f;
    }

    private static float timerSize(float height) {
        return Math.max(7.0f, height * 0.72f);
    }

    private static float timerGap(float height) {
        return height * 0.5f;
    }

    private static float timerWidth(HudCanvas canvas, float height) {
        return Type.width(canvas, PlusPromo.text(HudHooks.promoLeft()), Type.Face.BOLD, PlusMark.timerSize(height));
    }

    public static boolean draw(HudCanvas canvas, float x, float y, float height, boolean diamond) {
        return PlusMark.drawPlain(canvas, x, y, height, diamond);
    }

    public static boolean drawFor(HudCanvas canvas, float x, float y, float height, boolean open) {
        if (!open || HudHooks.promoLeft() < 0L) {
            return PlusMark.drawPlain(canvas, x, y, height, false);
        }
        String text = PlusPromo.text(HudHooks.promoLeft());
        float size = PlusMark.timerSize(height);
        float textW = Type.width(canvas, text, Type.Face.BOLD, size);
        Type.draw(canvas, text, x, y + (height - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -30070);
        float markX = x + textW + PlusMark.timerGap(height);
        final int[] argb = PlusMark.redPixels();
        Object texture = Gfx.texture(canvas, "pmark.r", redWidth, 9, new Gfx.Source(){

            @Override
            public int[] pixels() {
                return argb;
            }
        });
        if (texture == null) {
            return false;
        }
        canvas.push();
        canvas.translate(markX, y);
        canvas.scale(height / 9.0f);
        boolean drawn = canvas.image(texture, 0, 0, redWidth, 9, Gfx.fade(-1));
        canvas.pop();
        float line = Math.max(1.0f, height / 9.0f);
        float strikeW = (float)redWidth * height / 9.0f;
        Gfx.rect(canvas, markX - line, y + height * 0.5f - line / 2.0f, strikeW + 2.0f * line, line, -50373);
        return drawn;
    }

    public static boolean drawPlain(HudCanvas canvas, float x, float y, float height, boolean diamond) {
        int[] argb;
        int w;
        argb = PlusMark.pixels(diamond);
        Object texture = Gfx.texture(canvas, diamond ? "pmark.d" : "pmark.p", w = diamond ? diamondWidth : plusWidth, 9, new Gfx.Source(){
            @Override
            public int[] pixels() {
                return argb;
            }
        });
        if (texture == null) {
            return false;
        }
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(height / 9.0f);
        boolean drawn = canvas.image(texture, 0, 0, w, 9, Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    private static synchronized int[] redPixels() {
        if (redPixels == null) {
            int[] out = PlusMark.build("PLUS", RED);
            redPixels = out;
            redWidth = out.length / 9;
        }
        return redPixels;
    }

    static synchronized int[] pixels(boolean diamond) {
        if (diamond ? diamondPixels != null : plusPixels != null) {
            return diamond ? diamondPixels : plusPixels;
        }
        int[] out = PlusMark.build(diamond ? "DIAMOND" : "PLUS", diamond ? DIAMOND : PLUS);
        int width = out.length / 9;
        if (diamond) {
            diamondPixels = out;
            diamondWidth = width;
        } else {
            plusPixels = out;
            plusWidth = width;
        }
        return out;
    }

    private static int[] build(String word, int[] palette) {
        HashSet<Integer> cells = new HashSet<Integer>();
        int x = 1;
        for (char ch : word.toCharArray()) {
            String[] glyph = PlusMark.glyph(ch);
            if (glyph == null) {
                x += 3;
                continue;
            }
            for (int row = 1; row < glyph.length; ++row) {
                for (int i = 0; i < glyph[row].length(); ++i) {
                    if (glyph[row].charAt(i) != '#') continue;
                    cells.add(PlusMark.key(x + i, row));
                }
            }
            x += glyph[1].length() + 1;
        }
        int width = x;
        int[] out = new int[width * 9];
        HashSet<Integer> ring = new HashSet<Integer>();
        Iterator iterator = cells.iterator();
        while (iterator.hasNext()) {
            int cell = (Integer)iterator.next();
            for (int dx = -1; dx <= 1; ++dx) {
                for (int dy = -1; dy <= 1; ++dy) {
                    ring.add(PlusMark.key(PlusMark.cx(cell) + dx, PlusMark.cy(cell) + dy));
                }
            }
        }
        iterator = ring.iterator();
        while (iterator.hasNext()) {
            int cell = (Integer)iterator.next();
            if (ring.contains(PlusMark.key(PlusMark.cx(cell), PlusMark.cy(cell) + 1))) continue;
            PlusMark.put(out, width, PlusMark.cx(cell), PlusMark.cy(cell) + 1, palette[0]);
        }
        iterator = ring.iterator();
        while (iterator.hasNext()) {
            int cell = (Integer)iterator.next();
            PlusMark.put(out, width, PlusMark.cx(cell), PlusMark.cy(cell), palette[1]);
        }
        iterator = cells.iterator();
        while (iterator.hasNext()) {
            int b;
            int cell = (Integer)iterator.next();
            int a = PlusMark.cx(cell);
            int colour = !cells.contains(PlusMark.key(a, (b = PlusMark.cy(cell)) - 1)) ? palette[3] : (!cells.contains(PlusMark.key(a, b + 1)) ? palette[4] : palette[2]);
            PlusMark.put(out, width, a, b, colour);
        }
        return out;
    }

    private static String[] glyph(char ch) {
        for (String[] each : GLYPHS) {
            if (each[0].charAt(0) != ch) continue;
            return each;
        }
        return null;
    }

    private static void put(int[] out, int width, int x, int y, int argb) {
        if (x >= 0 && x < width && y >= 0 && y < 9) {
            out[y * width + x] = argb;
        }
    }

    private static int key(int x, int y) {
        return (x + 64) * 256 + (y + 64);
    }

    private static int cx(int key) {
        return key / 256 - 64;
    }

    private static int cy(int key) {
        return key % 256 - 64;
    }
}

