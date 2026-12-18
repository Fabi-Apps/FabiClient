/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.Motd;
import net.millida.core.menu.NetView;
import net.millida.core.menu.Room;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.RoomModeIcons;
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

    float render(Ds d, List<ServerRow> rows, String selected, float left, float column, float top, float viewHeight, float scroll, boolean loading, Pick pick) {
        float y = top + 10.0f - scroll;
        for (ServerRow row : rows) {
            if (row.source == ServerRow.Source.HEADER) {
                d.textMid(row.name, left, y + 12.0f, Ds.BOLD, 14.0f, -1711803926);
                d.rect(left + d.measure(row.name, Ds.BOLD, 14.0f) + 14.0f, y + 11.0f, column - d.measure(row.name, Ds.BOLD, 14.0f) - 14.0f, 2.0f, 570418376);
                y += 34.0f;
                continue;
            }
            if (y + 80.0f > top && y < top + viewHeight) {
                this.row(d, row, left, y, column, row.address.equals(selected), pick);
            }
            y += 92.0f;
        }
        if (loading) {
            for (int i = 0; i < (loading ? 3 : 0); ++i) {
                this.skeleton(d, left, y, column);
                y += 92.0f;
            }
        }
        if (!loading && this.app.net.emptyHint()) {
            d.textMidCentered(MenuLang.text("menu23.net.empty"), d.width / 2.0f, y + 24.0f, Ds.TEXT, 15.0f, 1727525354);
        }
        float content = y + scroll - top + 10.0f;
        return Math.max(0.0f, content - viewHeight);
    }

    private void skeleton(Ds d, float left, float y, float column) {
        Gfx.pushAlpha(NetView.pulse());
        d.plate(left, y, column, 80.0f, 5.0f, 1712590605, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.notch(left + 8.0f, y + 8.0f, 64.0f, 64.0f, 4.0f, 0x14FFFFFF);
        d.notch(left + 88.0f, y + 14.0f, 160.0f, 16.0f, 3.0f, 0x14FFFFFF);
        d.notch(left + 88.0f, y + 40.0f, 110.0f, 12.0f, 3.0f, 0xDFFFFFF);
        Gfx.popAlpha();
    }

    private void row(Ds d, final ServerRow row, float left, float y, float column, boolean selected, final Pick pick) {
        String tag;
        String text;
        boolean manage;
        int fill;
        Hits hits = this.app.hits;
        boolean hover = hits.over(left, y, column, 80.0f);
        hits.add(left, y, column, 80.0f, new Runnable(){

            @Override
            public void run() {
                pick.pick(row);
            }
        });
        int n = selected ? -619570672 : (fill = hover ? -870443245 : -1290531059);
        int ring = selected ? (row.room != null ? -1 : -10566067) : (row.source == ServerRow.Source.MILLIDA || row.source == ServerRow.Source.SPONSORED ? -1285634483 : 570418376);
        d.plate(left, y, column, 80.0f, 5.0f, fill, ring, 2.0f, 0xFFFFFFF, 2.0f, 0x4D000000, 4.0f);
        this.tile(d, row, left + 8.0f, y + 8.0f);
        float x = left + 88.0f;
        float nameWidth = column - 88.0f - 230.0f;
        final Room room = row.room;
        String title = room == null ? row.title() : row.name;
        String name = d.fit(title, Ds.BOLD, 18.0f, nameWidth - this.badgeWidth(d, row));
        boolean roomFull = room != null && room.full();
        float width = d.textMid(name, x, y + 22.0f, Ds.BOLD, 18.0f, roomFull ? -1711803926 : -527894);
        if (room != null && room.risky()) {
            d.icon("alert", x + width + 10.0f, y + 14.0f, 16.0f, -38050);
        } else {
            this.badge(d, row, x + width + 10.0f, y + 22.0f);
        }
        if (room != null && room.locked) {
            d.icon("lock", x + width + (room.risky() ? 32.0f : 10.0f), y + 14.0f, 16.0f, -14029);
        }
        if (room == null) {
            ServerRows.address(d, row, title, x + width + (this.badgeWidth(d, row) > 0.0f ? this.badgeWidth(d, row) + 10.0f : 0.0f) + 12.0f, x + nameWidth, y + 22.0f);
            ServerRows.status(d, row, x, y + 42.0f, nameWidth, row.tags.isEmpty() ? 2 : 1);
        } else {
            String line = d.fit(ServerRows.motd(room), Ds.TEXT, 14.0f, nameWidth);
            float lineWidth = d.textMid(line, x, y + 42.0f, Ds.TEXT, 14.0f, -1711803926);
            float cx = x + lineWidth + 12.0f;
            if (RoomLogic.needsLicense(room, this.app.host.licensed())) {
                d.icon("lock", cx, y + 42.0f - 8.0f, 16.0f, -38050);
                cx += 20.0f + Kit.tag(d, cx + 20.0f, y + 42.0f, MenuLang.text("menu23.rooms.needlicense"), -38050, 872377182) + 8.0f;
            }
            if (RoomLogic.wrongVersion(room, this.app.host.gameVersion())) {
                Kit.tag(d, cx, y + 42.0f, MenuLang.text("menu23.rooms.needver").replace("{v}", room.version), -38050, 872377182);
            }
        }
        boolean bl = manage = room != null && room.manageable();
        float shift = room != null ? (manage ? -74.0f : -122.0f) : 0.0f;
        float tx = x;
        Iterator iterator = (room != null ? Collections.emptyList() : row.tags).iterator();
        while (iterator.hasNext() && !(tx + d.measure(text = ServerRows.tagName(tag = (String)iterator.next()), Ds.BOLD, 12.0f) + 16.0f > left + column - 232.0f - shift)) {
            tx += Kit.tag(d, tx, y + 62.0f, text, -856165910, 0x1FFFFFFF) + 8.0f;
        }
        float right = left + column;
        if (row.online >= 0) {
            String online = row.max > 0 ? row.online + "/" + row.max : Kit.count(row.online);
            float ow = d.measure(online, Ds.BOLD, 15.0f);
            d.textMid(online, right - 8.0f - 112.0f - 14.0f - 26.0f - 6.0f - ow - shift, y + 24.0f, Ds.BOLD, 15.0f, roomFull ? -38050 : -1711803926);
        }
        if (row.bars() > 0) {
            Kit.bars(d, right - 8.0f - 112.0f - 14.0f - 22.0f - shift, y + 31.0f, row.bars());
        }
        if (room == null) {
            Kit.button(d, hits, right - 8.0f - 112.0f, y + 20.0f, 112.0f, 40.0f, MenuLang.text("menu23.btn.play"), "play", Kit.Look.GREEN, true, new Runnable(){

                @Override
                public void run() {
                    pick.play(row);
                }
            });
            return;
        }
        if (manage) {
            Kit.button(d, hits, right - 8.0f - 40.0f, y + 20.0f, 40.0f, 40.0f, null, "settings", Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    ((ServerRows)ServerRows.this).app.roomManage.show(room);
                    ServerRows.this.app.open(MenuApp.Page.ROOM_MANAGE);
                }
            });
        }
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
        float total = 0.0f;
        for (Motd.Run run : runs) {
            total += d.measure(run.text, ServerRows.face(run), 14.0f);
        }
        float limit = total <= width ? x + width : x + width - d.measure(ELLIPSIS, Ds.TEXT, 14.0f);
        float pen = x;
        for (Motd.Run run : runs) {
            boolean cut;
            String text = run.obfuscated ? ServerRows.scramble(run.text) : run.text;
            boolean bl = cut = pen + d.measure(text, ServerRows.face(run), 14.0f) > limit;
            while (cut && !text.isEmpty() && pen + d.measure(text, ServerRows.face(run), 14.0f) > limit) {
                text = text.substring(0, text.length() - 1);
            }
            pen += ServerRows.span(d, run, cut ? text + ELLIPSIS : text, pen, middle);
            if (!cut) continue;
            return;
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

    private static String motd(Room room) {
        String mode = MenuLang.text(RoomLogic.modeKey(room));
        return room.version.isEmpty() ? mode : mode + " \u00b7 " + room.version;
    }

    private void tile(Ds d, ServerRow row, float x, float y) {
        if (row.source == ServerRow.Source.MILLIDA) {
            d.plate(x, y, 64.0f, 64.0f, 4.0f, -10566067, 0x4D000000, 2.0f, 0x26FFFFFF, 3.0f, 0x33000000, 3.0f);
            Brand.draw(d.canvas, Brand.status(), (x + 8.0f) * d.u, (y + 8.0f) * d.u, 48.0f * d.u);
            return;
        }
        int[] icon = row.favicon;
        if (icon == null && row.room != null) {
            d.plate(x, y, 64.0f, 64.0f, 4.0f, -15065829, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            if (!d.modeIcon(RoomModeIcons.code(row.name, row.room.mode.toLowerCase(Locale.ROOT).contains("minigame") ? "mini" : ""), x + 8.0f, y + 8.0f, 48.0f)) {
                d.icon("server", x + 16.0f, y + 16.0f, 32.0f, -1711803926);
            }
            return;
        }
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

    private float badgeWidth(Ds d, ServerRow row) {
        if (row.source == ServerRow.Source.MILLIDA) {
            return 80.0f;
        }
        return row.paid() ? 84.0f : 0.0f;
    }

    private void badge(Ds d, ServerRow row, float x, float middle) {
        if (row.source == ServerRow.Source.MILLIDA) {
            Kit.tag(d, x, middle, "MILLIDA", -10566067, 559859277);
            return;
        }
        if (row.paid()) {
            String points = String.valueOf(row.points);
            float w = d.measure(points, Ds.BOLD, 12.0f) + 36.0f;
            d.notch(x, middle - 11.0f, w, 22.0f, 4.0f, 559859277);
            d.icon("rocket", x + 8.0f, middle - 7.0f, 14.0f, -10566067);
            d.textMid(points, x + 28.0f, middle, Ds.BOLD, 12.0f, -10566067);
        }
    }

    static String tagName(String tag) {
        String key = "menu23.tag." + tag.toLowerCase(Locale.ROOT);
        String found = MenuLang.text(key);
        if (!found.equals(key)) {
            return found;
        }
        return tag.length() > 12 ? tag.substring(0, 12) : tag;
    }

    static interface Pick {
        public void pick(ServerRow var1);

        public void play(ServerRow var1);
    }
}

