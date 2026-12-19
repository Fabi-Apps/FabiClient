/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.millida.core.hud.gfx.Type;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.Motd;
import net.millida.core.menu.ServerRow;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class ServerRows {
    private static final String ELLIPSIS = "\u2026";
    private static final int[] TILES = new int[]{-12756406, -11580821, -9745859, -12755093, -10597790, -10133185};
    private final MenuApp app;

    ServerRows(MenuApp app) {
        this.app = app;
    }

    float render(Ds d, List<ServerRow> rows, String selected, float left, float column, float top, float viewHeight, float scroll, Pick pick) {
        float y = top + 10.0f - scroll;
        int rank = 0;
        for (ServerRow row : rows) {
            int shownRank = row.isTop() ? ++rank : 0;
            if (y + 80.0f > top && y < top + viewHeight) {
                this.row(d, row, shownRank, left, y, column, row.address.equals(selected), pick);
            }
            y += 92.0f;
        }
        if (this.app.net.emptyHint()) {
            d.textMidCentered(MenuLang.text("menu23.net.empty"), d.width / 2.0f, y + 24.0f, Ds.TEXT, 15.0f, 1727525354);
        }
        float content = y + scroll - top + 10.0f;
        return Math.max(0.0f, content - viewHeight);
    }

    private void row(Ds d, final ServerRow row, int rank, float left, float y, float column, boolean selected, final Pick pick) {
        int fill;
        Hits hits = this.app.hits;
        boolean hover = hits.over(left, y, column, 80.0f);
        hits.add(left, y, column, 80.0f, new Runnable(){

            @Override
            public void run() {
                pick.pick(row);
            }
        });
        fill = selected ? -619570672 : hover ? -870443245 : -1290531059;
        int ring = selected ? -10566067 : 570418376;
        d.plate(left, y, column, 80.0f, 5.0f, fill, ring, 2.0f, 0xFFFFFFF, 2.0f, 0x4D000000, 4.0f);
        this.tile(d, row, left + 8.0f, y + 8.0f);
        float x = left + 88.0f;
        float nameWidth = column - 88.0f - 230.0f;
        float textX = x;
        float textWidth = nameWidth;
        if (rank > 0) {
            String badge = "#" + rank;
            int badgeColor = rank <= 3 ? -10566067 : -1711803926;
            float bw = d.textMid(badge, textX, y + 22.0f, Ds.BOLD, 16.0f, badgeColor);
            textX += bw + 10.0f;
            textWidth -= bw + 10.0f;
        }
        String title = row.title();
        String name = d.fit(title, Ds.BOLD, 18.0f, textWidth);
        float width = d.textMid(name, textX, y + 22.0f, Ds.BOLD, 18.0f, -527894);
        float metaX = textX + width + 12.0f;
        float limit = x + nameWidth;
        if (row.isTop()) {
            boolean premium = row.source == ServerRow.Source.TOP_PREMIUM;
            String tier = MenuLang.text(premium ? "menu23.net.premium" : "menu23.net.nopremium");
            int tierColor = premium ? -14029 : -10566067;
            if (metaX + d.measure(tier, Ds.BOLD, 12.0f) <= limit) {
                metaX += d.textMid(tier, metaX, y + 22.0f, Ds.BOLD, 12.0f, tierColor) + 12.0f;
            }
        }
        ServerRows.address(d, row, title, metaX, limit, y + 22.0f);
        ServerRows.status(d, row, x, y + 42.0f, nameWidth, 2);
        float right = left + column;
        if (row.online >= 0) {
            String online = row.max > 0 ? row.online + "/" + row.max : Kit.count(row.online);
            float ow = d.measure(online, Ds.BOLD, 15.0f);
            d.textMid(online, right - 8.0f - 112.0f - 14.0f - 26.0f - 6.0f - ow, y + 24.0f, Ds.BOLD, 15.0f, -1711803926);
        }
        if (row.bars() > 0) {
            Kit.bars(d, right - 8.0f - 112.0f - 14.0f - 22.0f, y + 31.0f, row.bars());
        }
        Kit.button(d, hits, right - 8.0f - 112.0f, y + 20.0f, 112.0f, 40.0f, MenuLang.text("menu23.btn.play"), "play", Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                pick.play(row);
            }
        });
    }

    private static void address(Ds d, ServerRow row, String title, float from, float limit, float middle) {
        if (row.address.isEmpty() || row.address.equals(title)) {
            return;
        }
        if (from + d.measure(row.address, Ds.TEXT, 13.0f) <= limit) {
            d.textMid(row.address, from, middle, Ds.TEXT, 13.0f, 1727525354);
        }
    }

    private static void status(Ds d, ServerRow row, float x, float middle, float width, int lines) {
        if (row.address.isEmpty()) {
            return;
        }
        if (!row.checked) {
            d.textMid(d.fit(MenuLang.text("menu23.net.pinging"), Ds.TEXT, 14.0f, width), x, middle, Ds.TEXT, 14.0f, 1727525354);
            return;
        }
        if (row.failed) {
            d.textMid(d.fit(MenuLang.text("menu23.net.unreachable"), Ds.TEXT, 14.0f, width), x, middle, Ds.TEXT, 14.0f, -38050);
            return;
        }
        Motd motd = row.motd;
        for (int i = 0; i < Math.min(lines, motd.lines.size()); ++i) {
            ServerRows.motdLine(d, motd.lines.get(i), x, middle + (float)i * 18.0f, width);
        }
    }

    private static void motdLine(Ds d, List<Motd.Run> runs, float x, float middle, float width) {
        String[] text = new String[runs.size()];
        boolean[] cut = new boolean[runs.size()];
        float total = 0.0f;
        for (int i = 0; i < runs.size(); ++i) {
            Motd.Run run = runs.get(i);
            text[i] = run.obfuscated ? ServerRows.scramble(run.text) : run.text;
            total += d.measure(text[i], ServerRows.face(run), 14.0f);
        }
        if (total > width) {
            float limit = width - d.measure(ELLIPSIS, Ds.TEXT, 14.0f);
            total = 0.0f;
            for (int i = 0; i < runs.size(); ++i) {
                Motd.Run run = runs.get(i);
                boolean clipped = total + d.measure(text[i], ServerRows.face(run), 14.0f) > limit;
                while (clipped && !text[i].isEmpty() && total + d.measure(text[i], ServerRows.face(run), 14.0f) > limit) {
                    text[i] = text[i].substring(0, text[i].length() - 1);
                }
                cut[i] = clipped;
                if (clipped) {
                    text[i] += ELLIPSIS;
                }
                total += d.measure(text[i], ServerRows.face(run), 14.0f);
                if (clipped) {
                    break;
                }
            }
        }
        float pen = x + (width - total) / 2.0f;
        for (int i = 0; i < runs.size(); ++i) {
            if (text[i] == null) {
                break;
            }
            Motd.Run run = runs.get(i);
            pen += ServerRows.span(d, run, text[i], pen, middle);
            if (cut[i]) {
                return;
            }
        }
    }

    private static float span(Ds d, Motd.Run run, String text, float x, float middle) {
        int colour = run.rgb == -1 ? -1711803926 : 0xFF000000 | run.rgb;
        float drawn = d.textMid(text, x, middle, ServerRows.face(run), 14.0f, colour);
        if (run.underline) {
            d.rect(x, middle + 7.0f, drawn, 1.0f, colour);
        }
        if (run.strikethrough) {
            d.rect(x, middle, drawn, 1.0f, colour);
        }
        return drawn;
    }

    private static Type.Face face(Motd.Run run) {
        return run.bold ? Ds.BOLD : Ds.TEXT;
    }

    private static String scramble(String text) {
        String pool = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder out = new StringBuilder(text.length());
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int i = 0; i < text.length(); ++i) {
            char c = text.charAt(i);
            out.append(Character.isWhitespace(c) ? c : pool.charAt(((Random)random).nextInt(pool.length())));
        }
        return out.toString();
    }

    private void tile(Ds d, ServerRow row, float x, float y) {
        int[] icon = row.favicon;
        if (icon != null) {
            d.plate(x, y, 64.0f, 64.0f, 4.0f, -15065829, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            this.pixels(d, icon, x, y);
            return;
        }
        int color = TILES[Math.floorMod(row.name.hashCode(), TILES.length)];
        d.plate(x, y, 64.0f, 64.0f, 4.0f, color, 570418376, 2.0f, 0x1AFFFFFF, 3.0f, 0x33000000, 3.0f);
        String letter = row.name.isEmpty() ? "?" : row.name.substring(0, 1).toUpperCase(Locale.ROOT);
        d.textMidCentered(letter, x + 32.0f, y + 32.0f, Ds.BOLD, 28.0f, -419430401);
    }

    private void pixels(Ds d, int[] icon, float x, float y) {
        float cell = 2.0f;
        for (int row = 0; row < 32; ++row) {
            int start = 0;
            while (start < 32) {
                int end;
                int color = icon[row * 32 + start];
                for (end = start + 1; end < 32 && icon[row * 32 + end] == color; ++end) {
                }
                if (color >>> 24 > 0) {
                    float x0 = (float)Math.round((x + (float)start * cell) * d.u) / d.u;
                    float x1 = (float)Math.round((x + (float)end * cell) * d.u) / d.u;
                    float y0 = (float)Math.round((y + (float)row * cell) * d.u) / d.u;
                    float y1 = (float)Math.round((y + (float)(row + 1) * cell) * d.u) / d.u;
                    d.rect(x0, y0, x1 - x0, y1 - y0, color | 0xFF000000);
                }
                start = end;
            }
        }
    }

    static interface Pick {
        public void pick(ServerRow var1);

        public void play(ServerRow var1);
    }
}

