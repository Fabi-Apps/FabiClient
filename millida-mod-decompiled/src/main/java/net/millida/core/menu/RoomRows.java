/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Clipboard;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.Room;
import net.millida.core.menu.RoomCheck;
import net.millida.core.menu.RoomFlags;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.RoomsNet;
import net.millida.core.menu.ServerRow;
import net.millida.core.menu.ServerRows;

final class RoomRows {
    private static final long POLL_NANOS = 4000000000L;
    static final float LINE_H = 56.0f;
    static final float PITCH = 64.0f;
    private static final float TOP_H = 48.0f;
    private static final float FILTER_H = 36.0f;
    private static final int CODE_LEN = 6;
    private static final long ARM_NANOS = 4000000000L;
    private final MenuApp app;
    private long polledAt;
    String lang = "";
    private String mode = "";
    boolean showAll;
    private String selected = "";
    private long clickedAt;
    private String clickedId = "";
    int drop;
    boolean codeOpen;
    private final StringBuilder code = new StringBuilder();
    String codeError = "";
    boolean noQuick;
    private boolean joining;
    private String armed = "";
    private long armedAt;
    private final float[] dropWidth = new float[2];

    RoomRows(MenuApp app) {
        this.app = app;
    }

    void opened() {
        this.refresh();
    }

    void refresh() {
        this.polledAt = System.nanoTime();
        this.app.feeds.loadRooms();
    }

    boolean type(char character) {
        if (!(this.codeOpen && this.code.length() < 6 && (character >= '0' && character <= '9' || character >= 'a' && character <= 'z' || character >= 'A' && character <= 'Z'))) {
            return this.codeOpen;
        }
        this.code.append(Character.toUpperCase(character));
        this.codeError = "";
        return true;
    }

    boolean key(int keyCode, boolean control) {
        if (!this.codeOpen) {
            return false;
        }
        if (keyCode == 259) {
            if (this.code.length() > 0) {
                this.code.setLength(this.code.length() - 1);
            }
            this.codeError = "";
            return true;
        }
        if (control && keyCode == 86) {
            this.paste(Clipboard.get());
            return true;
        }
        if (keyCode == 257) {
            this.submitCode();
            return true;
        }
        return false;
    }

    boolean escape() {
        if (this.noQuick) {
            this.noQuick = false;
            return true;
        }
        if (this.drop != 0) {
            this.drop = 0;
            return true;
        }
        if (!this.codeOpen) {
            return false;
        }
        this.closeCode();
        return true;
    }

    private void noQuickPopup(Ds d) {
        Hits hits = this.app.hits;
        d.rect(0.0f, 0.0f, d.width, d.height, -1291845632);
        hits.add(0.0f, 0.0f, d.width, d.height, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.noQuick = false;
            }
        });
        float w = 400.0f;
        float h = 196.0f;
        float x = (d.width - w) / 2.0f;
        float y = Math.max(16.0f, (d.height - h) / 2.0f);
        d.plate(x, y, w, h, 10.0f, -15462386, 1207952584, 2.0f, 0xFFFFFFF, 2.0f, 0x59000000, 4.0f);
        hits.add(x, y, w, h, null);
        d.textMidCentered(MenuLang.text("menu23.rooms.nofree"), d.width / 2.0f, y + 56.0f, Ds.BOLD, 22.0f, -527894);
        float bw = (w - 64.0f - 12.0f) / 2.0f;
        float by = y + h - 32.0f - 48.0f;
        Kit.button(d, hits, x + 32.0f, by, bw, 48.0f, MenuLang.text("menu23.btn.cancel"), null, Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.noQuick = false;
            }
        });
        Kit.button(d, hits, x + 32.0f + bw + 12.0f, by, bw, 48.0f, MenuLang.text("menu23.rooms.create"), null, Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.noQuick = false;
                RoomRows.this.createRoom();
            }
        });
    }

    private void openCode() {
        this.drop = 0;
        this.code.setLength(0);
        this.codeError = "";
        this.codeOpen = true;
    }

    private void closeCode() {
        this.codeOpen = false;
        this.code.setLength(0);
        this.codeError = "";
    }

    private void paste(String text) {
        this.code.setLength(0);
        for (int i = 0; i < text.length() && this.code.length() < 6; ++i) {
            char c = text.charAt(i);
            if (!(c >= '0' && c <= '9' || c >= 'a' && c <= 'z') && (c < 'A' || c > 'Z')) continue;
            this.code.append(Character.toUpperCase(c));
        }
        this.codeError = "";
    }

    float render(Ds d, float left, float column, float top, float viewHeight, float scroll) {
        float y;
        MenuFeeds feeds = this.app.feeds;
        this.app.roomsNet().drain();
        if (System.nanoTime() - this.polledAt > 4000000000L) {
            this.refresh();
        }
        float y0 = top + 8.0f - scroll;
        this.header(d, left, column, y0);
        List<Room> all = feeds.rooms();
        float filtersY = y = y0 + 48.0f + 12.0f;
        List<Room> rooms = this.visible(all);
        float hdr = (y += 50.0f) - (top + 8.0f - scroll);
        ArrayList<ServerRow> lines = new ArrayList<ServerRow>();
        if (this.drop == 0) {
            for (Room room : rooms) {
                lines.add(this.line(room));
            }
        }
        boolean loading = !feeds.roomsLoaded() && rooms.isEmpty();
        float more = this.app.net.servers.render(d, lines, this.selected, left, column, top, viewHeight, scroll - hdr + 2.0f, loading, new ServerRows.Pick(){

            @Override
            public void pick(ServerRow row) {
                long now = System.nanoTime();
                boolean again = row.room.id.equals(RoomRows.this.clickedId) && now - RoomRows.this.clickedAt < 450000000L;
                RoomRows.this.selected = row.room.id;
                RoomRows.this.clickedId = row.room.id;
                RoomRows.this.clickedAt = now;
                if (again) {
                    RoomRows.this.act(row.room);
                }
            }

            @Override
            public void play(ServerRow row) {
                RoomRows.this.act(row.room);
            }
        }) + hdr - 2.0f;
        if (lines.isEmpty() && !loading) {
            more = 0.0f;
        }
        if (rooms.isEmpty() && feeds.roomsLoaded()) {
            if (!this.lang.isEmpty() || !this.mode.isEmpty()) {
                this.emptyFiltered(d, y, viewHeight + top - y);
            } else if (!this.showAll && this.hasHiddenByVersion(all)) {
                this.nothingFits(d, y, viewHeight + top - y);
            } else {
                this.empty(d, y, viewHeight + top - y);
            }
        }
        this.filters(d, left, column, filtersY, all);
        return Math.max(0.0f, more);
    }

    private boolean hasHiddenByVersion(List<Room> all) {
        for (Room room : RoomLogic.filter(all, this.lang)) {
            if (!RoomLogic.modsOk(room, this.app.host.mods()) || RoomLogic.fits(room, this.app.host.gameVersion(), this.app.host.mods())) continue;
            return true;
        }
        return false;
    }

    Room selectedRoom() {
        for (Room each : this.app.feeds.rooms()) {
            if (!each.id.equals(this.selected)) continue;
            return each;
        }
        return null;
    }

    String joinLabel() {
        Room room = this.selectedRoom();
        return MenuLang.text(room != null && !RoomLogic.fits(room, this.app.host.gameVersion(), this.app.host.mods()) ? "menu23.rooms.launcher" : "menu23.rooms.enter");
    }

    boolean canJoin() {
        Room room = this.selectedRoom();
        return room != null && RoomLogic.blocked(room, this.app.host.gameVersion(), this.app.host.licensed()).isEmpty() && (!room.full() || !RoomLogic.fits(room, this.app.host.gameVersion(), this.app.host.mods()));
    }

    void joinSelected() {
        this.act(this.selectedRoom());
    }

    private void act(Room room) {
        if (room == null) {
            return;
        }
        String blocked = RoomLogic.blocked(room, this.app.host.gameVersion(), this.app.host.licensed());
        if (!blocked.isEmpty()) {
            this.app.toast("license".equals(blocked) ? MenuLang.text("menu23.rooms.needlicense.hint") : MenuLang.text("menu23.rooms.needver").replace("{v}", room.version));
            return;
        }
        if (RoomLogic.fits(room, this.app.host.gameVersion(), this.app.host.mods())) {
            this.join(room);
        } else {
            this.inLauncher(room);
        }
    }

    private ServerRow line(Room room) {
        ServerRow row = new ServerRow(ServerRow.Source.TOP, room.title, room.id, -1);
        row.room = room;
        row.online = room.size;
        row.max = room.capacity;
        row.checked = true;
        row.pingMillis = RoomLogic.pingBars(room.ping) > 0 ? room.ping : -1;
        return row;
    }

    private List<Room> visible(List<Room> all) {
        ArrayList<Room> out = new ArrayList<Room>();
        for (Room room : RoomLogic.filter(all, this.lang)) {
            boolean modeOk = this.mode.isEmpty() || this.mode.equals(RoomRows.modeOf(room));
            if (!modeOk || !RoomLogic.modsOk(room, this.app.host.mods()) || !this.showAll && !RoomLogic.fits(room, this.app.host.gameVersion(), this.app.host.mods())) continue;
            out.add(room);
        }
        return out;
    }

    private static String modeOf(Room room) {
        String key = RoomLogic.modeKey(room);
        return key.endsWith("vanilla") ? "vanilla" : (key.endsWith("minigame") ? "minigame" : "mods");
    }

    private void header(Ds d, float left, float column, float y) {
        Hits hits = this.app.hits;
        float gap = 10.0f;
        float[] weight = new float[]{4.2f, 3.4f, 2.5f, 2.9f};
        float sum = 0.0f;
        for (float each : weight) {
            sum += each;
        }
        float unit = (column - gap * 3.0f) / sum;
        float x = left;
        Kit.button(d, hits, x, y, weight[0] * unit, 48.0f, MenuLang.text("menu23.rooms.quick"), "bolt", Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.quickPlay();
            }
        });
        Kit.button(d, hits, x += weight[0] * unit + gap, y, weight[1] * unit, 48.0f, MenuLang.text("menu23.rooms.create"), "plus", Kit.Look.ACCENT, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.createRoom();
            }
        });
        Kit.button(d, hits, x += weight[1] * unit + gap, y, weight[2] * unit, 48.0f, MenuLang.text("menu23.rooms.bycode"), "key", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.openCode();
            }
        });
        Kit.button(d, hits, x += weight[2] * unit + gap, y, weight[3] * unit, 48.0f, MenuLang.text("menu23.btn.refresh"), "restart", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.refresh();
            }
        });
    }

    void codePopup(Ds d) {
        if (this.noQuick) {
            this.noQuickPopup(d);
        }
        if (!this.codeOpen) {
            return;
        }
        Hits hits = this.app.hits;
        d.rect(0.0f, 0.0f, d.width, d.height, -1291845632);
        hits.add(0.0f, 0.0f, d.width, d.height, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.closeCode();
            }
        });
        float cell = 48.0f;
        float gap = 8.0f;
        float fieldW = 6.0f * cell + 5.0f * gap;
        float w = fieldW + 64.0f;
        float h = 252.0f;
        float x = (d.width - w) / 2.0f;
        float y = Math.max(16.0f, (d.height - h) / 2.0f);
        d.plate(x, y, w, h, 10.0f, -15462386, 1207952584, 2.0f, 0xFFFFFFF, 2.0f, 0x59000000, 4.0f);
        hits.add(x, y, w, h, null);
        d.textMidCentered(MenuLang.text("menu23.rooms.codetitle"), d.width / 2.0f, y + 38.0f, Ds.BOLD, 22.0f, -527894);
        float fx = x + 32.0f;
        float fy = y + 68.0f;
        String shown = this.code.toString();
        boolean blink = System.currentTimeMillis() / 500L % 2L == 0L;
        for (int i = 0; i < 6; ++i) {
            boolean bad;
            float cx = fx + (float)i * (cell + gap);
            boolean active = i == Math.min(shown.length(), 5);
            boolean bl = bad = !this.codeError.isEmpty();
            d.plate(cx, fy, cell, 60.0f, 5.0f, -16119801, bad ? -38050 : (active ? -14029 : 1207952584), 2.0f, 0, 0.0f, 0, 0.0f);
            if (i < shown.length()) {
                d.textMidCentered(String.valueOf(shown.charAt(i)), cx + cell / 2.0f, fy + 30.0f, Ds.BOLD, 30.0f, -527894);
                continue;
            }
            if (i != shown.length() || !blink) continue;
            d.rect(cx + cell / 2.0f - 1.0f, fy + 16.0f, 2.0f, 28.0f, -1711803926);
        }
        d.textMidCentered(this.codeError.isEmpty() ? "" : this.codeError, d.width / 2.0f, y + 150.0f, Ds.BOLD, 14.0f, -38050);
        float by = y + h - 32.0f - 48.0f;
        float bw = (fieldW - 12.0f) / 2.0f;
        Kit.button(d, hits, fx, by, bw, 48.0f, MenuLang.text("menu23.btn.cancel"), null, Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.closeCode();
            }
        });
        Kit.button(d, hits, fx + bw + 12.0f, by, bw, 48.0f, MenuLang.text("menu23.rooms.enter"), null, Kit.Look.GREEN, RoomLogic.validCode(this.code.toString()) && !this.joining, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.submitCode();
            }
        });
    }

    private void filters(Ds d, float left, float column, float y, List<Room> all) {
        float sw;
        float sx;
        List<String> langs = RoomLogic.languages(all);
        String[] langValues = new String[langs.size() + 1];
        String[] langLabels = new String[langs.size() + 1];
        langValues[0] = "";
        langLabels[0] = MenuLang.text("menu23.rooms.all");
        for (int i = 0; i < langs.size(); ++i) {
            langValues[i + 1] = langs.get(i);
            langLabels[i + 1] = langs.get(i).toUpperCase(Locale.ROOT);
        }
        String[] modeValues = new String[]{"", "vanilla", "mods", "minigame"};
        String[] modeLabels = new String[]{MenuLang.text("menu23.rooms.all"), MenuLang.text("menu23.rooms.vanilla"), MenuLang.text("menu23.rooms.modded"), MenuLang.text("menu23.rooms.minigame")};
        float x = left;
        x += this.dropButton(d, x, y, 1, MenuLang.text("menu23.rooms.lang"), RoomRows.labelOf(langValues, langLabels, this.lang), this.lang) + 10.0f;
        x += this.dropButton(d, x, y, 2, MenuLang.text("menu23.rooms.mode"), RoomRows.labelOf(modeValues, modeLabels, this.mode), "") + 10.0f;
        String all2 = MenuLang.text("menu23.rooms.allrooms");
        boolean hot = this.app.hits.over(sx = left + column - (sw = 68.0f + d.measure(all2, Ds.BOLD, 14.0f) + 14.0f), y, sw, 36.0f);
        d.plate(sx, y, sw, 36.0f, 4.0f, hot ? -14016227 : -14936814, hot ? -7700359 : -10726579, 2.0f, 0, 0.0f, 0, 0.0f);
        Kit.lever(d, sx + 14.0f, y + 6.0f, this.showAll);
        d.textMid(all2, sx + 14.0f + 44.0f + 10.0f, y + 18.0f, Ds.BOLD, 14.0f, -527894);
        this.app.hits.add(sx, y, sw, 36.0f, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.showAll = !RoomRows.this.showAll;
            }
        });
        if (this.drop == 1) {
            this.popup(d, left, y + 36.0f + 4.0f, langValues, langLabels, true);
        } else if (this.drop == 2) {
            this.popup(d, left + this.dropWidth[0] + 10.0f, y + 36.0f + 4.0f, modeValues, modeLabels, false);
        }
    }

    private static String labelOf(String[] values, String[] labels, String value) {
        for (int i = 0; i < values.length; ++i) {
            if (!values[i].equals(value)) continue;
            return labels[i];
        }
        return labels[0];
    }

    private float dropButton(Ds d, float x, float y, final int id, String title, String value, String flagLang) {
        float w;
        float flag = !flagLang.isEmpty() && RoomFlags.has(flagLang) ? 22.0f : 0.0f;
        this.dropWidth[id - 1] = w = d.measure(title + ": " + value, Ds.BOLD, 14.0f) + 44.0f + flag;
        boolean open = this.drop == id;
        boolean hover = this.app.hits.over(x, y, w, 36.0f);
        d.plate(x, y, w, 36.0f, 4.0f, open ? -14016227 : (hover ? -14410728 : -14936814), open || hover ? -7700359 : -10726579, 2.0f, 0, 0.0f, 0, 0.0f);
        float mid = y + 18.0f;
        d.textMid(title + ": ", x + 12.0f, mid, Ds.BOLD, 14.0f, -1711803926);
        float vx = x + 12.0f + d.measure(title + ": ", Ds.BOLD, 14.0f);
        if (flag > 0.0f) {
            RoomFlags.draw(d, flagLang, vx, mid - 6.0f);
            vx += flag;
        }
        d.textMid(value, vx, mid, Ds.BOLD, 14.0f, -527894);
        d.icon(open ? "chev-u" : "chev-d", x + w - 26.0f, mid - 8.0f, 16.0f, -1711803926);
        this.app.hits.add(x, y, w, 36.0f, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.drop = RoomRows.this.drop == id ? 0 : id;
            }
        });
        return w;
    }

    private void popup(Ds d, float x, float y, String[] values, String[] labels, final boolean language) {
        float w = 0.0f;
        for (String label : labels) {
            w = Math.max(w, d.measure(label, Ds.BOLD, 14.0f));
        }
        this.app.hits.add(0.0f, 0.0f, d.width, d.height, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.drop = 0;
            }
        });
        d.plate(x, y, w += 64.0f, (float)labels.length * 32.0f + 8.0f, 5.0f, -267120883, 1207952584, 2.0f, 0, 0.0f, 0, 0.0f);
        for (int i = 0; i < labels.length; ++i) {
            final String value = values[i];
            float oy = y + 4.0f + (float)i * 32.0f;
            boolean on = (language ? this.lang : this.mode).equals(value);
            boolean hover = this.app.hits.over(x + 4.0f, oy, w - 8.0f, 32.0f);
            if (on || hover) {
                d.notch(x + 4.0f, oy, w - 8.0f, 32.0f, 3.0f, on ? 872401203 : 0x24FFFFFF);
            }
            float tx = x + 14.0f;
            if (language && RoomFlags.has(value)) {
                RoomFlags.draw(d, value, tx, oy + 10.0f);
                tx += 22.0f;
            }
            d.textMid(labels[i], tx, oy + 16.0f, Ds.BOLD, 14.0f, on ? -14029 : -527894);
            this.app.hits.add(x + 4.0f, oy, w - 8.0f, 32.0f, new Runnable(){

                @Override
                public void run() {
                    if (language) {
                        RoomRows.this.lang = value;
                    } else {
                        RoomRows.this.mode = value;
                    }
                    RoomRows.this.drop = 0;
                }
            });
        }
    }

    private void nothingFits(Ds d, float y, float room) {
        float cx = d.width / 2.0f;
        float top = y + Math.max(0.0f, (room - 150.0f) / 2.0f) + 10.0f;
        d.icon("filter", cx - 20.0f, top, 40.0f, -1711803926);
        d.textMidCentered(MenuLang.text("menu23.rooms.nofit"), cx, top + 68.0f, Ds.BOLD, 20.0f, -527894);
        String label = MenuLang.text("menu23.rooms.allrooms");
        float bw = d.measure(label, Ds.BOLD, 16.0f) + 64.0f;
        Kit.button(d, this.app.hits, cx - bw / 2.0f, top + 96.0f, bw, 48.0f, label, "eye", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.showAll = true;
            }
        });
    }

    private void empty(Ds d, float y, float room) {
        float cx = d.width / 2.0f;
        float top = y + Math.max(0.0f, (room - 190.0f) / 2.0f) + 10.0f;
        if ("failed".equals(this.app.feeds.roomsError())) {
            this.failed(d, cx, top);
            return;
        }
        this.emptyBody(d, cx, top, "menu23.rooms.noneyet", false);
    }

    private void emptyFiltered(Ds d, float y, float room) {
        float cx = d.width / 2.0f;
        float top = y + Math.max(0.0f, (room - 190.0f) / 2.0f) + 10.0f;
        this.emptyBody(d, cx, top, "menu23.rooms.nofit", true);
    }

    private void emptyBody(Ds d, float cx, float top, String key, boolean filtered) {
        d.plate(cx - 40.0f, top, 80.0f, 80.0f, 6.0f, -15462643, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.icon(filtered ? "filter" : "users", cx - 20.0f, top + 20.0f, 40.0f, -1711803926);
        d.textMidCentered(MenuLang.text(key), cx, top + 108.0f, Ds.BOLD, 20.0f, -527894);
        String create = MenuLang.text("menu23.rooms.create");
        float cw = d.measure(create, Ds.BOLD, 16.0f) + 64.0f;
        String reset = MenuLang.text("menu23.rooms.resetf");
        float rw = filtered ? d.measure(reset, Ds.BOLD, 16.0f) + 48.0f : 0.0f;
        float total = cw + (filtered ? rw + 12.0f : 0.0f);
        float x = cx - total / 2.0f;
        Kit.button(d, this.app.hits, x, top + 138.0f, cw, 48.0f, create, "plus", Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                RoomRows.this.createRoom();
            }
        });
        if (filtered) {
            Kit.button(d, this.app.hits, x + cw + 12.0f, top + 138.0f, rw, 48.0f, reset, null, Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    RoomRows.this.lang = "";
                    RoomRows.this.mode = "";
                    RoomRows.this.drop = 0;
                }
            });
        }
    }

    private void failed(Ds d, float cx, float top) {
        d.plate(cx - 40.0f, top, 80.0f, 80.0f, 6.0f, 1712590605, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.icon("users", cx - 20.0f, top + 20.0f, 40.0f, -1711803926);
        d.textMidCentered(MenuLang.text("menu23.rooms.failed"), cx, top + 108.0f, Ds.BOLD, 20.0f, -527894);
        String label = MenuLang.text("menu23.rooms.retry");
        float bw = d.measure(label, Ds.BOLD, 16.0f) + 64.0f;
        Kit.button(d, this.app.hits, cx - bw / 2.0f, top + 138.0f, bw, 48.0f, label, null, Kit.Look.ACCENT, true, new Runnable(){

            @Override
            public void run() {
                ((RoomRows)RoomRows.this).app.feeds.loadRooms();
            }
        });
    }

    private void quickPlay() {
        Room best = RoomLogic.quickPick(this.app.feeds.rooms(), this.app.host.gameVersion(), this.app.host.mods(), this.lang.isEmpty() ? this.app.prefs.languageId() : this.lang, this.app.host.licensed());
        if (best == null) {
            this.noQuick = true;
        } else {
            this.join(best);
        }
    }

    private void createRoom() {
        if (!this.app.feeds.signedInOrMock() && this.app.signIn(new Runnable(){

            @Override
            public void run() {
                RoomRows.this.app.open(MenuApp.Page.NET);
                RoomRows.this.createRoom();
            }
        }, "menu23.login.why.room")) {
            return;
        }
        this.app.roomWizard.show();
        this.app.open(MenuApp.Page.ROOM_WIZARD);
    }

    private void inLauncher(Room room) {
        String link = RoomLogic.roomLink(room);
        if (link != null) {
            this.app.host.openLink(link);
        }
    }

    private void submitCode() {
        final String value = this.code.toString();
        if (!RoomLogic.validCode(value) || this.joining) {
            return;
        }
        this.joining = true;
        this.app.roomsNet().joinByCode(value, this.app.host.nick(), this.app.host.uuid(), new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String error, String body) {
                String address;
                RoomRows.this.joining = false;
                String string = address = ok ? RoomRows.addressOf(body) : "";
                if (!address.isEmpty()) {
                    RoomRows.this.closeCode();
                    ((RoomRows)RoomRows.this).app.host.connect(new ServerRow(ServerRow.Source.TOP, MenuLang.text("menu23.rooms.named").replace("{code}", value.toUpperCase(Locale.ROOT)), address, -1));
                } else {
                    RoomRows.this.codeError = MenuLang.text(RoomLogic.errorKey(error.isEmpty() ? "ROOM_NOT_FOUND" : error));
                }
            }
        });
    }

    void join(final Room room) {
        if (this.joining) {
            return;
        }
        if (room.locked) {
            this.openCode();
            this.app.toast(MenuLang.text("menu23.rooms.locked"));
            return;
        }
        if (RoomCheck.needed(room, this.app.host.gameVersion(), this.app.host.mods())) {
            this.app.roomCheck.show(room);
            this.app.open(MenuApp.Page.ROOM);
            return;
        }
        if (room.full()) {
            this.app.toast(MenuLang.text("menu23.rooms.err.full"));
            return;
        }
        if (room.risky() && (!room.id.equals(this.armed) || System.nanoTime() - this.armedAt >= 4000000000L)) {
            this.armed = room.id;
            this.armedAt = System.nanoTime();
            this.app.toast(MenuLang.text("menu23.rooms.risky"));
            return;
        }
        if (room.address.isEmpty()) {
            this.app.toast(MenuLang.text("menu23.rooms.failed"));
            return;
        }
        this.joining = true;
        this.app.roomsNet().reserve(room, this.app.host.nick(), this.app.host.uuid(), new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String error, String body) {
                RoomRows.this.joining = false;
                if (ok) {
                    ((RoomRows)RoomRows.this).app.host.connect(new ServerRow(ServerRow.Source.TOP, room.title, room.address, -1));
                } else {
                    RoomRows.this.app.toast(MenuLang.text(RoomLogic.errorKey(error)));
                }
            }
        });
    }

    static boolean validId(String id) {
        return RoomLogic.validToken(id);
    }

    static String addressOf(String body) {
        try {
            JsonValue root = Json.parse(body);
            for (String key : new String[]{"address", "addr", "ip", "server"}) {
                String found = root.get(key).asString("");
                if (found.isEmpty()) continue;
                return found;
            }
            return root.get("target").get("ref").asString("");
        }
        catch (RuntimeException unreadable) {
            return "";
        }
    }
}

