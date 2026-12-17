/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Calendar;
import net.millida.core.hud.gfx.EdgeShade;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.visual.scene.SceneBackdrop;
import net.millida.core.hud.visual.scene.SceneStyle;
import net.millida.core.menu.Ds;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.MenuPrefs;
import net.millida.core.menu.NewYear;
import net.millida.core.menu.NewYearVillage;

public final class MenuBackground {
    public static final String MILLIDA = "millida";
    public static final String DARK = "dark";
    public static final String MOSAIC = "mosaic";
    public static final String NEW_YEAR = "newyear";
    public static final String HALLOWEEN = "halloween";
    public static final String AUTUMN = "autumn";
    public static final String SPRING = "spring";
    public static final String MOUNTAINS = "mountains";
    public static final String OCEAN = "ocean";
    public static final String SAKURA = "sakura";
    public static final String NETHER = "nether";
    public static final String WINTER = "winter";
    public static final String NIGHT_FOREST = "night_forest";
    public static final String END = "end";
    private static final String[] PLACES = new String[]{"mountains", "ocean", "sakura", "nether", "winter", "night_forest", "end"};
    static final String[][] CHOICES = new String[][]{{"millida", "menu23.bg.millida", "menu23.bg.always"}, {"dark", "menu23.bg.dark", "menu23.bg.always"}, {"mosaic", "menu23.bg.mosaic", "menu23.bg.always"}, {"newyear", "menu23.bg.newyear", "menu23.bg.newyear.when"}, {"halloween", "menu23.bg.halloween", "menu23.bg.halloween.when"}, {"autumn", "menu23.bg.autumn", "menu23.bg.autumn.when"}, {"spring", "menu23.bg.spring", "menu23.bg.spring.when"}, {"mountains", "menu23.bg.mountains", "menu23.bg.always"}, {"ocean", "menu23.bg.ocean", "menu23.bg.always"}, {"sakura", "menu23.bg.sakura", "menu23.bg.always"}, {"nether", "menu23.bg.nether", "menu23.bg.always"}, {"winter", "menu23.bg.winter", "menu23.bg.always"}, {"night_forest", "menu23.bg.night_forest", "menu23.bg.always"}, {"end", "menu23.bg.end", "menu23.bg.always"}};
    static final String[][] ICONS = new String[][]{{"................", ".....111111.....", "....12344321....", "...1234443321...", "..123444433321..", ".12222222222221.", ".12333333332221.", "..123333332221..", "...1233332221...", "....12332221....", ".....122221.....", "......1221......", ".......11.......", "................", "................", "................"}, {"................", "..1111....1111..", ".124421..122221.", "1244322112222221", "1243222222222221", "1232222222222221", "1222222222222221", ".12222222222221.", "..122222222221..", "...1222222221...", "....12222221....", ".....122221.....", "......1221......", ".......11.......", "................", "................"}, {"1111111111111111", "1332333323332331", "1323332333233321", "1311113333111131", "1311113233111131", "1311113333111131", "1333332113333321", "1323331111332331", "1333111111113331", "1332111111112331", "1333111331113321", "1323111331113331", "1333333333333231", "1332333233333331", "1333233333323331", "1111111111111111"}, {"............111.", "...........14431", "..........143321", ".........143321.", "........143321..", ".......143321...", "..11..143321....", "..121143321.....", "...12143321.....", "...1221321......", "....12221.......", "...1211221......", "..121..1221.....", ".121....11......", "111.............", "11.............."}, {"1111111111111111", "1443443344434431", "1333433343343331", "1323332333233231", "1232323223232321", "1222122221222121", "1221222122212221", "1222221222222221", "1212222221222121", "1222212222212221", "1222222212222221", "1221222222221221", "1222221222122221", "1212222222222121", "1222122212222221", "1111111111111111"}, {"......1111......", ".....144431.....", "....14444331....", "....14443321....", ".....143321.....", "......1221......", "......1321......", "......1321......", "......1321......", "......1321......", "......1321......", "......1321......", "......1321......", "......1221......", "......1111......", "................"}, {"................", "....11111111....", "...1444333331...", "....11111122331.", ".........1122331", "........121.1231", ".......121..1231", "......121....131", ".....121.....11.", "....121.........", "...121..........", "..121...........", ".121............", ".11.............", "................", "................"}};
    private static final int[] AUTUMN_COLOURS = new int[]{-2530773, -1531334, -4702177, -3571666, -998838};
    private static final int[] SPRING_COLOURS = new int[]{-543022, -10520, -746815, -1};
    private static final int[] HALLOWEEN_COLOURS = new int[]{-30177, -19641, -11713};

    private MenuBackground() {
    }

    public static String[] ids() {
        String[] out = new String[CHOICES.length];
        for (int i = 0; i < CHOICES.length; ++i) {
            out[i] = CHOICES[i][0];
        }
        return out;
    }

    public static String name(String id) {
        for (String[] choice : CHOICES) {
            if (!choice[0].equals(id)) continue;
            return MenuLang.text(choice[1]);
        }
        return id;
    }

    static boolean known(String id) {
        for (String[] choice : CHOICES) {
            if (!choice[0].equals(id)) continue;
            return true;
        }
        return false;
    }

    static String season(Calendar day) {
        int month = day.get(2) + 1;
        int date = day.get(5);
        if (month == 12 || month == 1 && date <= 15) {
            return NEW_YEAR;
        }
        if (month == 10 && date >= 20 || month == 11 && date <= 3) {
            return HALLOWEEN;
        }
        if (month >= 9 && month <= 11) {
            return AUTUMN;
        }
        if (month >= 3 && month <= 5) {
            return SPRING;
        }
        return null;
    }

    static String seasonNow() {
        String forced = System.getProperty("millida.newyear", System.getenv("MILLIDA_NEWYEAR"));
        if (forced != null) {
            return Boolean.parseBoolean(forced) ? NEW_YEAR : null;
        }
        if (NewYear.on()) {
            return NEW_YEAR;
        }
        return MenuBackground.season(Calendar.getInstance());
    }

    public static boolean pick(MenuPrefs prefs, String id) {
        prefs.background(id);
        String holding = MenuBackground.seasonNow();
        if (prefs.backgroundAuto() && holding != null && !holding.equals(id)) {
            prefs.backgroundAuto(false);
            return true;
        }
        return false;
    }

    public static String effective(MenuPrefs prefs) {
        String season;
        if (prefs.backgroundAuto() && (season = MenuBackground.seasonNow()) != null) {
            return season;
        }
        String picked = prefs.background();
        return MenuBackground.known(picked) ? picked : MILLIDA;
    }

    public static SceneStyle scene(String id) {
        if (NEW_YEAR.equals(id)) {
            return SceneStyle.NEW_YEAR;
        }
        if (HALLOWEEN.equals(id)) {
            return SceneStyle.HALLOWEEN;
        }
        if (AUTUMN.equals(id)) {
            return SceneStyle.AUTUMN;
        }
        if (SPRING.equals(id)) {
            return SceneStyle.SPRING;
        }
        for (String place : PLACES) {
            if (!place.equals(id)) continue;
            return SceneStyle.of(id);
        }
        return null;
    }

    public static boolean flat(String id) {
        return MOSAIC.equals(id);
    }

    static void paint(Ds d, String id, boolean main, long millis, boolean motion) {
        long time;
        long l = time = motion ? millis : 0L;
        if (MOSAIC.equals(id)) {
            MenuBackground.mosaic(d, time);
            MenuBackground.vignette(d, 266246, 140);
        } else if (DARK.equals(id)) {
            d.rect(0.0f, 0.0f, d.width, d.height, -1291845632);
            MenuBackground.vignette(d, 0, 217);
        } else if (NEW_YEAR.equals(id)) {
            MenuBackground.village(d, time);
            MenuBackground.vignette(d, 527900, 153);
            NewYear.snow(d, time);
        } else if (HALLOWEEN.equals(id)) {
            MenuBackground.mist(d, time);
            MenuBackground.vignette(d, 1049624, 179);
            MenuBackground.particles(d, time, 90, HALLOWEEN_COLOURS, new float[]{3.0f, 4.0f, 6.0f}, 0.02f, 0.045f, 0.01f, 0.0f, true);
        } else if (AUTUMN.equals(id)) {
            MenuBackground.particles(d, time, 90, AUTUMN_COLOURS, new float[]{6.0f, 8.0f, 6.0f, 10.0f}, 0.03f, 0.06f, 0.03f, 0.0f, false);
        } else if (SPRING.equals(id)) {
            MenuBackground.particles(d, time, 110, SPRING_COLOURS, new float[]{4.0f, 6.0f, 4.0f, 8.0f}, 0.02f, 0.04f, 0.04f, 0.02f, false);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void village(Ds d, long millis) {
        float bare = SceneBackdrop.shared().bare();
        if (bare <= 0.01f || System.getProperty("millida.menu.flat") != null) {
            return;
        }
        Gfx.pushAlpha(bare);
        try {
            NewYearVillage.paint(d, millis);
        }
        finally {
            Gfx.popAlpha();
        }
    }

    private static void mist(Ds d, long millis) {
        float t = (float)(millis % 86400000L) / 1000.0f;
        int banks = 9;
        for (int i = 0; i < banks; ++i) {
            int seed = NewYear.hash(i, 1031);
            float width = d.width * (0.35f + (float)(seed & 0xFF) / 255.0f * 0.3f);
            float height = 26.0f + (float)(seed >>> 8 & 0x1F);
            float span = d.width + width;
            float speed = 6.0f + (float)(seed >>> 13 & 7) * 1.5f * ((i & 1) == 0 ? 1.0f : -1.0f);
            float x = ((float)(seed >>> 16 & 0xFFFF) / 65536.0f * span + speed * t) % span;
            if (x < 0.0f) {
                x += span;
            }
            x -= width;
            float y = d.height * (0.62f + (float)i / (float)banks * 0.3f);
            for (int layer = 0; layer < 4; ++layer) {
                float inset = (float)layer * width * 0.12f;
                float lift = (float)layer * height * 0.18f;
                d.rect((float)Math.round((x + inset) / 2.0f) * 2.0f, (float)Math.round((y + lift) / 2.0f) * 2.0f, width - inset * 2.0f, height - lift * 2.0f, 481927896);
            }
        }
    }

    private static void vignette(Ds d, int rgb, int alpha) {
        float depth = Math.min(d.width, d.height) * 0.35f * d.u;
        EdgeShade.paint(d.canvas, 0.0f, 0.0f, d.width * d.u, d.height * d.u, depth, rgb, alpha / 3);
    }

    private static void particles(Ds d, long millis, int base, int[] colours, float[] sizes, float slow, float fast, float sway, float drift, boolean up) {
        int count = Math.max(12, Math.round((float)base * d.width * d.height / 1296000.0f));
        float t = (float)(millis % 86400000L) / 1000.0f;
        for (int i = 0; i < count; ++i) {
            int seed = NewYear.hash(i, 4271);
            float x0 = (float)(seed & 0xFFFF) / 65536.0f;
            float y0 = (float)(seed >>> 16 & 0xFFFF) / 65536.0f;
            float speed = slow + (float)(NewYear.hash(i, 97) >>> 4 & 0xFF) / 255.0f * (fast - slow);
            float phase = (float)(NewYear.hash(i, 13) >>> 4 & 0x3FF) / 1023.0f * 6.28f;
            float y = y0 + (up ? -1.0f : 1.0f) * speed * t;
            y -= (float)Math.floor(y);
            float x = x0 + drift * t;
            x -= (float)Math.floor(x);
            x += (float)Math.sin(phase + t * 0.8f) * sway;
            float size = sizes[i % sizes.length];
            int colour = colours[i % colours.length];
            if (up) {
                int alpha = (int)(255.0f * (0.35f + 0.65f * y));
                colour = alpha << 24 | colour & 0xFFFFFF;
            }
            d.rect((float)Math.round(x * d.width / 2.0f) * 2.0f, (float)Math.round(y * d.height / 2.0f) * 2.0f, size, size, colour);
        }
    }

    static void mosaic(Ds d, long millis) {
        float cell = 36.0f;
        float cx = d.width / 2.0f;
        float cy = d.height * 0.48f;
        float reach = Math.max(d.width, d.height) * 0.75f;
        double t = (double)(millis % 86400000L) / 1000.0;
        for (float y = 0.0f; y < d.height; y += cell) {
            for (float x = 0.0f; x < d.width; x += cell) {
                float dx = x + cell / 2.0f - cx;
                float dy = y + cell / 2.0f - cy;
                float dist = (float)Math.sqrt(dx * dx + dy * dy);
                float r = Math.min(1.0f, dist / reach);
                int colour = r < 0.45f ? MenuBackground.mix(-11555262, -14853600, r / 0.45f) : MenuBackground.mix(-14853600, -16311798, (r - 0.45f) / 0.55f);
                d.rect(x, y, cell, cell, colour);
                float wave = (float)Math.sin(t * 1.2 - (double)dist / 90.0);
                if (wave > 0.55f) {
                    d.rect(x, y, cell, cell, (int)((wave - 0.55f) / 0.45f * 22.0f) << 24 | 0xFFFFFF);
                }
                d.rect(x, y + cell - 1.0f, cell, 1.0f, 0x14000000);
                d.rect(x + cell - 1.0f, y, 1.0f, cell, 0x14000000);
            }
        }
        float s = 4.0f;
        float step = 112.0f;
        int index = 0;
        int gy = 0;
        while ((float)gy * step < d.height + step) {
            int gx = 0;
            while ((float)gx * step < d.width + step) {
                float ex = (float)gx * step + (gy % 2 == 1 ? step / 2.0f : 0.0f) - 24.0f;
                float ey = (float)gy * step + 20.0f;
                String[] icon = ICONS[Math.floorMod(gx * 3 + gy * 5, ICONS.length)];
                boolean gold = index % 19 == 18;
                for (int row = 0; row < 16; ++row) {
                    String line = icon[row];
                    int col = 0;
                    while (col < 16) {
                        int end;
                        char c = line.charAt(col);
                        for (end = col + 1; end < 16 && line.charAt(end) == c; ++end) {
                        }
                        int colour = MenuBackground.tone(c, gold);
                        if (colour != 0) {
                            d.rect(ex + (float)col * s, ey + (float)row * s, (float)(end - col) * s, s, colour);
                        }
                        col = end;
                    }
                }
                ++gx;
                ++index;
            }
            ++gy;
        }
    }

    private static int tone(char c, boolean gold) {
        switch (c) {
            case '1': {
                return gold ? -1938138604 : 0x24000000;
            }
            case '2': {
                return gold ? -1715960289 : 0xFFFFFFF;
            }
            case '3': {
                return gold ? -1493774502 : 0x1CFFFFFF;
            }
            case '4': {
                return gold ? -1275072072 : 0x2EFFFFFF;
            }
        }
        return 0;
    }

    static int mix(int a, int b, float f) {
        f = Math.max(0.0f, Math.min(1.0f, f));
        int r = Math.round((float)(a >> 16 & 0xFF) + (float)((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * f);
        int g = Math.round((float)(a >> 8 & 0xFF) + (float)((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * f);
        int bl = Math.round((float)(a & 0xFF) + (float)((b & 0xFF) - (a & 0xFF)) * f);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    static void preview(Ds d, String id, float x, float y, float w, float h, long millis) {
        float size = Math.max(h, w / 1.6f);
        d.clip(x, y, w, h);
        d.picture("bg/" + (MenuBackground.known(id) ? id : MILLIDA) + ".png", x + (w - size * 1.6f) / 2.0f, y + (h - size) / 2.0f, size);
        d.unclip();
    }
}

