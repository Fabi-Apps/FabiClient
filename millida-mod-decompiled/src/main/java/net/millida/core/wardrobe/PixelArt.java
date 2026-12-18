/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.wardrobe;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PixelArt {
    public static final int TEXT = 1;
    public static final int TEXT_DIM = 2;
    private static final Map<String, String[]> ART = new HashMap<String, String[]>();
    private static final Map<String, List<Run>> CACHE = new HashMap<String, List<Run>>();

    private PixelArt() {
    }

    public static boolean has(String name) {
        return ART.containsKey(name);
    }

    public static int size(String name) {
        String[] art = ART.get(name);
        return art == null ? 0 : art.length;
    }

    public static synchronized List<Run> runs(String name) {
        List<Run> known = CACHE.get(name);
        if (known != null) {
            return known;
        }
        String[] art = ART.get(name);
        if (art == null) {
            return Collections.emptyList();
        }
        boolean outline = !PixelArt.bare(name, art);
        int height = art.length;
        int width = art[0].length();
        char[][] grid = new char[height][width];
        for (int y = 0; y < height; ++y) {
            for (int x = 0; x < width; ++x) {
                char cell = PixelArt.cell(art, x, y);
                if (cell == '.') {
                    boolean near = !PixelArt.open(PixelArt.cell(art, x - 1, y)) || !PixelArt.open(PixelArt.cell(art, x + 1, y)) || !PixelArt.open(PixelArt.cell(art, x, y - 1)) || !PixelArt.open(PixelArt.cell(art, x, y + 1));
                    grid[y][x] = near && outline ? (char)107 : 46;
                    continue;
                }
                grid[y][x] = PixelArt.open(cell) ? 46 : cell;
            }
        }
        ArrayList<Run> out = new ArrayList<Run>();
        for (int y = 0; y < height; ++y) {
            int x = 0;
            while (x < width) {
                int end;
                char cell = grid[y][x];
                if (cell == '.') {
                    ++x;
                    continue;
                }
                for (end = x + 1; end < width && grid[y][end] == cell; ++end) {
                }
                out.add(new Run(x, y, end - x, PixelArt.color(cell)));
                x = end;
            }
        }
        List<Run> fixed = Collections.unmodifiableList(out);
        CACHE.put(name, fixed);
        return fixed;
    }

    static int color(char cell) {
        switch (cell) {
            case 'c': {
                return 1;
            }
            case 'C': {
                return 2;
            }
            case 'w': {
                return -1;
            }
            case 's': {
                return -3550260;
            }
            case 'd': {
                return -7629169;
            }
            case 'n': {
                return -11709104;
            }
            case 'g': {
                return -13660346;
            }
            case 'l': {
                return -10300817;
            }
            case 'r': {
                return -1951152;
            }
            case 'R': {
                return -6611149;
            }
            case 'p': {
                return -23629;
            }
            case 'y': {
                return -538557;
            }
            case 'Y': {
                return -3963878;
            }
            case 'o': {
                return -5212104;
            }
            case 'O': {
                return -9550560;
            }
            case 'b': {
                return -7937801;
            }
            case 'B': {
                return -13922364;
            }
            case 'v': {
                return -4752144;
            }
            case 'V': {
                return -9486416;
            }
            case 'f': {
                return -29654;
            }
            case 't': {
                return -926288;
            }
        }
        return -14999780;
    }

    private static boolean bare(String name, String[] art) {
        if (name.startsWith("ws-")) {
            return true;
        }
        for (String row : art) {
            for (int i = 0; i < row.length(); ++i) {
                char cell = row.charAt(i);
                if (cell == '.' || cell == 'c' || cell == '_' || cell == 'C' || cell == ' ') continue;
                return false;
            }
        }
        return true;
    }

    private static char cell(String[] art, int x, int y) {
        if (y < 0 || y >= art.length || x < 0 || x >= art[y].length()) {
            return '.';
        }
        return art[y].charAt(x);
    }

    private static boolean open(char cell) {
        return cell == '.' || cell == '_' || cell == ' ';
    }

    private static String[] flip(String[] art) {
        String[] out = new String[art.length];
        for (int i = 0; i < art.length; ++i) {
            out[i] = new StringBuilder(art[i]).reverse().toString();
        }
        return out;
    }

    static {
        ART.put("ws-looks", new String[]{"................", "................", "......cccc......", ".....cc..cc.....", ".........cc.....", "........cc......", ".......cc.......", "......cccc......", ".....ccCCcc.....", "....ccC..Ccc....", "...ccC....Ccc...", "..ccC......Ccc..", ".cccccccccccccc.", ".cccccccccccccc.", "................", "................"});
        ART.put("ws-skin", new String[]{"................", ".....cccccc.....", ".....cccccc.....", ".....c.cc.c.....", ".....cccccc.....", "................", "..cccccccccccc..", "..cccccccccccc..", "..cc.cccccc.cc..", "..cc.cccccc.cc..", "..cc.cccccc.cc..", ".....cccccc.....", ".....ccc.ccc....", ".....ccc.ccc....", ".....ccc.ccc....", "................"});
        ART.put("ws-cape", new String[]{"................", "................", "...cccccccccc...", "..cccccccccccc..", "..ccCccccccCcc..", "..ccCccccccCcc..", ".cccCccccccCccc.", ".cccCccccccCccc.", ".cccCccccccCccc.", "cccccCcccccCcccc", "cccccCcccccCcccc", "cccccCcccccCcccc", "cccccccccccccccc", "cc.ccc.cc.ccc.cc", "................", "................"});
        ART.put("ws-head", new String[]{"................", "................", "................", "................", "....cccccccc....", "....cccccccc....", "....cccccccc....", "....cccccccc....", "....CCCCCCCC....", "....cccccccc....", "..cccccccccccc..", ".cccccccccccccc.", "................", "................", "................", "................"});
        ART.put("ws-body", new String[]{"................", "................", "...ccc....ccc...", "..ccccc..ccccc..", ".cccccccccccccc.", "ccccccc..ccccccc", "cccccccccccccccc", ".ccc.cccccc.ccc.", ".ccc.cccccc.ccc.", ".....cccccc.....", ".....cccccc.....", ".....cccccc.....", ".....cccccc.....", "................", "................", "................"});
        ART.put("ws-back", new String[]{"................", "................", "ccc..........ccc", "ccccc......ccccc", "cccccc....cccccc", "ccccccc..ccccccc", "cccccccccccccccc", ".cccccccccccccc.", ".ccCccccccccCcc.", "..ccCccccccCcc..", "..cccCccccCccc..", "...cccCccCccc...", "....cccccccc....", ".....cccccc.....", "................", "................"});
        ART.put("ws-bag", new String[]{"................", "................", ".....cccccc.....", "....cccccccc....", "...cccccccccc...", "..cccccccccccc..", "..cccccccccccc..", "..ccCCCCCCCCcc..", "..cccccccccccc..", "..ccccc..ccccc..", "..cccccccccccc..", "..cccccccccccc..", "...cccccccccc...", "................", "................", "................"});
        ART.put("ws-pet", new String[]{"................", "................", "..cc........cc..", ".cccc..cc..cccc.", ".cccc.cccc.cccc.", "..cc..cccc..cc..", "......cccc......", "....cccccccc....", "...cccccccccc...", "..cccccccccccc..", "..ccccc..ccccc..", "..cccc....cccc..", "...cc......cc...", "................", "................", "................"});
        ART.put("ws-emote", new String[]{"................", "................", "....cccccccc....", "...cccccccccc...", "..cccccccccccc..", "..cc..cccc..cc..", "..cc..cccc..cc..", "..cccccccccccc..", "..cc.cccccc.cc..", "..ccc......ccc..", "..cccc....cccc..", "...cccccccccc...", "....cccccccc....", "................", "................", "................"});
        ART.put("ws-effect", new String[]{"................", "................", "................", ".......cc.......", ".......cc.......", "......cccc......", "..cccccccccccc..", ".cccccccccccccc.", "..cccccccccccc..", "......cccc......", ".......cc.......", ".......cc.......", "................", "................", "................", "................"});
        ART.put("ws-shop", new String[]{"................", "................", "......cccc......", ".....cc..cc.....", ".....c....c.....", "..cccccccccccc..", "..cccccccccccc..", "..cccccccccccc..", "..ccccCCCCcccc..", "..cccccccccccc..", "..cccccccccccc..", "..cccccccccccc..", "..cccccccccccc..", "................", "................", "................"});
        ART.put("ws-cases", new String[]{"................", "................", "................", "...cccccccccc...", "..cccccccccccc..", ".cccccccccccccc.", ".cccccccccccccc.", ".CCCCCCccCCCCCC.", ".ccccccCCcccccc.", ".ccccccCCcccccc.", ".cccccccccccccc.", ".cccccccccccccc.", ".cccccccccccccc.", "................", "................", "................"});
        ART.put("ws-profile", new String[]{"................", "................", "................", ".....cccccc.....", "....cccccccc....", "....cccccccc....", "....cccccccc....", ".....cccccc.....", "................", "...cccccccccc...", "..cccccccccccc..", "..cccccccccccc..", "..cccccccccccc..", "................", "................", "................"});
        ART.put("ws-ruby", new String[]{"................", "................", "................", "....cccccccc....", "...ccCCcccccc...", "..cccCcccccccc..", ".cccccccccccccc.", "..cccccccccccc..", "...cccccccccc...", "....cccccccc....", ".....cccccc.....", "......cccc......", ".......cc.......", "................", "................", "................"});
        ART.put("lock", new String[]{"............", "....ssss....", "...ss__ss...", "...s____s...", "...s____s...", "..yyyyyyyy..", "..yyyyyyyy..", "..yyykkyyy..", "..yyykkyyy..", "..yyyyyyyy..", "..YYYYYYYY..", "............"});
        ART.put("plus", new String[]{"............", "............", ".....cc.....", ".....cc.....", ".....cc.....", "..cccccccc..", "..cccccccc..", ".....cc.....", ".....cc.....", ".....cc.....", "............", "............"});
        ART.put("x", new String[]{"............", "............", "..cc....cc..", "..ccc..ccc..", "...cccccc...", "....cccc....", "....cccc....", "...cccccc...", "..ccc..ccc..", "..cc....cc..", "............", "............"});
        ART.put("check", new String[]{"............", "............", ".........cc.", "........ccc.", ".......ccc..", ".cc...ccc...", ".ccc.ccc....", "..ccccc.....", "...ccc......", "....c.......", "............", "............"});
        ART.put("arrow-l", PixelArt.flip(new String[]{"............", "............", "......c.....", "......cc....", "......ccc...", ".ccccccccc..", ".ccccccccc..", "......ccc...", "......cc....", "......c.....", "............", "............"}));
        ART.put("trash", new String[]{"............", "....wwww....", ".wwwwwwwwww.", ".ssssssssss.", "............", "..wwkwwkww..", "..wwkwwkww..", "..wwkwwkww..", "..wwkwwkww..", "..wwkwwkww..", "..ssssssss..", "............"});
        ART.put("edit", new String[]{"............", "........pp..", ".......pppp.", "......yyyp..", ".....yyyY...", "....yyyY....", "...yyyY.....", "..tyyY......", "..ttt.......", "..nt........", "............", "............"});
    }

    public static final class Run {
        public final int x;
        public final int y;
        public final int width;
        public final int color;

        Run(int x, int y, int width, int color) {
            this.x = x;
            this.y = y;
            this.width = width;
            this.color = color;
        }
    }
}

