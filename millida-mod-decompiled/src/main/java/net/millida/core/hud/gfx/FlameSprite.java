/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.gfx;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

public final class FlameSprite {
    public static final int WIDTH = 31;
    public static final int HEIGHT = 37;
    private static final String KEYS = "abcdefghijklmnopqrstuv";
    private static final int[] COLOURS = new int[]{-6936556, -47586, -24536, -1322, -5000, -14788076, -9300992, -30867, -906496, -10566067, -15451628, -983060, -327688, -6887306, -12806606, -13335508, -12960176, -15329762, -14013124, -592136, -8900086, -28114};
    private static final String[] ROWS = new String[]{"...............aa..............", ".........a....abba.............", "........aba..abbba...aa........", ".......abba..abcbba.abba.......", ".......abba.abbcbba.abba.......", "......abbbbabbcccbbabbba.......", "......abbbbbbbcccbbbbbbba......", "......abbbbbbcccccbbcbbba......", "......abbbbbccccccbbcbbba......", ".......abbcbcccccccccbbba......", ".......abbccccccccccccbba......", ".......abbccccccccccccba.......", ".......abcddcccccccddcba.......", "......abbddddcccccddddbba......", "......abddccddcccddccddba......", "......abdccccdceedccccdba......", "...fffabbccccceeecccccbbafff...", "...fggabbcccceeeeeccccbbafggf..", "...ghbgbbcceeeeeeeeeccbbaghbg..", "...gbigabcceeeeeeeeeccbafgbig..", "....ggjjbbeeeeeeeeeeebbajjgg...", ".....fjjjaceeeeeeeeeebajjjf....", "......fjjjaeeeeeeeeeaajjjf.....", ".......kjjjaaaaaaaaajjjjf......", ".......kjjjljmmmjmjlnjjjf......", ".......kojjljmjjmjjlnjjk.......", ".......kojnjjmjmjmjjnjok.......", ".......kojjjjmjjjmjjjjok.......", ".......kojjjjmmmmmjjjjok.......", ".......kojjpppppppppjjok.......", ".......kojjpjjjjjjjpjjok.......", "........kpppppppppppppk........", ".........kkqqqqkqqqqkk.........", "..........rqsqqrqqsqr..........", ".........rtjtttrtttjtr.........", ".........uvvvvvuvvvvvu.........", "..........uuuuu.uuuuu.........."};

    private FlameSprite() {
    }

    public static void draw(HudCanvas canvas, float x, float y, float cell) {
        int px = Math.max(1, canvas.guiScale());
        float c = Math.max(1.0f, (float)Math.round(cell * (float)px)) / (float)px;
        float left = (float)Math.round(x * (float)px) / (float)px;
        float top = (float)Math.round(y * (float)px) / (float)px;
        for (int row = 0; row < ROWS.length; ++row) {
            String line = ROWS[row];
            int col = 0;
            while (col < line.length()) {
                int end;
                char key = line.charAt(col);
                for (end = col + 1; end < line.length() && line.charAt(end) == key; ++end) {
                }
                int at = KEYS.indexOf(key);
                if (at >= 0) {
                    Gfx.rect(canvas, left + (float)col * c, top + (float)row * c, (float)(end - col) * c, c, COLOURS[at]);
                }
                col = end;
            }
        }
    }
}

