/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.Room;
import net.millida.core.menu.RoomLogic;
import net.millida.core.menu.RoomsNet;

final class RoomManage {
    private static final long ARM_NANOS = 4000000000L;
    private static final float PLAYER_H = 52.0f;
    private final MenuApp app;
    private Room room;
    private volatile List<RoomLogic.Player> players = Collections.emptyList();
    private volatile boolean loaded;
    private volatile boolean busy;
    private volatile String me = "owner";
    private String armed = "";
    private long armedAt;
    private float scroll;

    RoomManage(MenuApp app) {
        this.app = app;
    }

    void show(Room value) {
        this.room = value;
        this.players = Collections.emptyList();
        this.loaded = false;
        this.scroll = 0.0f;
        this.me = "mod".equals(value.role) ? "mod" : "owner";
        this.load();
    }

    private void load() {
        final Room target = this.room;
        this.app.roomsNet().players(target, new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                if (target != RoomManage.this.room) {
                    return;
                }
                if (ok) {
                    String[] right = new String[]{RoomManage.this.me};
                    RoomManage.this.players = RoomLogic.players(body, right);
                    RoomManage.this.me = right[0];
                } else {
                    RoomManage.this.app.toast(MenuLang.text(RoomLogic.errorKey(code)));
                }
                RoomManage.this.loaded = true;
            }
        });
    }

    boolean scroll(float amount) {
        this.scroll = Math.max(0.0f, this.scroll - amount * 60.0f);
        return true;
    }

    void render(Ds d) {
        if (this.room == null) {
            this.app.open(MenuApp.Page.NET);
            return;
        }
        this.app.roomsNet().drain();
        float w = d.width;
        float h = d.height;
        Kit.button(d, this.app.hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomManage.this.app.open(MenuApp.Page.NET);
            }
        });
        d.textMid(d.fit(this.room.title, Ds.BOLD, 28.0f, w - 240.0f), 120.0f, 76.0f, Ds.BOLD, 28.0f, -527894);
        float column = Math.min(720.0f, w - 96.0f);
        float x = d.centred(column);
        float top = 140.0f;
        float bottom = h - 48.0f;
        d.textMid(MenuLang.text("menu23.rooms.players") + "  " + this.players.size(), x, top + 10.0f, Ds.BOLD, 18.0f, -527894);
        float y = top + 36.0f;
        float view = bottom - y;
        d.clip(0.0f, y, w, view);
        this.app.hits.clip(0.0f, y, w, view);
        float ry = y - this.scroll;
        ArrayList<RoomLogic.Player> list = new ArrayList<RoomLogic.Player>(this.players);
        for (RoomLogic.Player player : list) {
            if (ry + 52.0f > y && ry < bottom) {
                this.line(d, player, x, ry, column);
            }
            ry += 58.0f;
        }
        if (list.isEmpty()) {
            if (this.loaded) {
                d.textMid(MenuLang.text("menu23.rooms.nobody"), x, ry + 20.0f, Ds.TEXT, 16.0f, -1711803926);
            } else {
                for (int i = 0; i < 3; ++i) {
                    d.notch(x, ry + (float)i * 58.0f, column, 52.0f, 4.0f, 0x14FFFFFF);
                }
            }
        }
        this.scroll = Math.min(this.scroll, Math.max(0.0f, ry + this.scroll - y - view));
        this.app.hits.unclip();
        d.unclip();
    }

    private void line(Ds d, final RoomLogic.Player player, float x, float y, float column) {
        Hits hits = this.app.hits;
        d.plate(x, y, column, 52.0f, 5.0f, -1290531059, 570418376, 2.0f, 0xFFFFFFF, 2.0f, 0x4D000000, 4.0f);
        Heads.draw(d.canvas, player.name, (x + 12.0f) * d.u, (y + 10.0f) * d.u, 32.0f * d.u);
        float nameX = x + 56.0f;
        d.textMid(d.fit(player.name, Ds.BOLD, 17.0f, column * 0.4f), nameX, y + 26.0f, Ds.BOLD, 17.0f, -527894);
        float tagX = nameX + Math.min(column * 0.4f, d.measure(player.name, Ds.BOLD, 17.0f)) + 10.0f;
        if (!player.role.isEmpty()) {
            Kit.tag(d, tagX, y + 26.0f, MenuLang.text("owner".equals(player.role) ? "menu23.rooms.role.owner" : "menu23.rooms.role.mod"), -14029, 872401203);
        }
        boolean protectedOne = !player.role.isEmpty() && !"owner".equals(this.me) || "owner".equals(player.role);
        float bx = x + column - 12.0f - 120.0f - 12.0f;
        if (protectedOne) {
            return;
        }
        final boolean isMod = "mod".equals(player.role);
        boolean banArmed = player.name.equals(this.armed) && System.nanoTime() - this.armedAt < 4000000000L;
        this.icon(d, bx, y + 6.0f, "logout", Kit.Look.DARK, MenuLang.text("menu23.rooms.kick"), new Runnable(){

            @Override
            public void run() {
                RoomManage.this.act("kick", player, false, "menu23.rooms.kicked");
            }
        });
        this.icon(d, bx + 46.0f, y + 6.0f, banArmed ? "check" : "ban", Kit.Look.DANGER, MenuLang.text(banArmed ? "menu23.btn.sure" : "menu23.rooms.ban"), new Runnable(){

            @Override
            public void run() {
                if (player.name.equals(RoomManage.this.armed) && System.nanoTime() - RoomManage.this.armedAt < 4000000000L) {
                    RoomManage.this.armed = "";
                    RoomManage.this.act("ban", player, false, "menu23.rooms.banned");
                } else {
                    RoomManage.this.armed = player.name;
                    RoomManage.this.armedAt = System.nanoTime();
                }
            }
        });
        boolean owner = "owner".equals(this.me);
        this.icon(d, bx + 92.0f, y + 6.0f, "crown", isMod ? Kit.Look.GREEN : Kit.Look.DARK, MenuLang.text(isMod ? "menu23.rooms.unmod" : "menu23.rooms.mod"), owner ? new Runnable(){

            @Override
            public void run() {
                RoomManage.this.act("mods", player, isMod, isMod ? "menu23.rooms.unmoded" : "menu23.rooms.moded");
            }
        } : null);
    }

    private void icon(Ds d, float x, float y, String name, Kit.Look look, String tip, Runnable action) {
        Kit.button(d, this.app.hits, x, y, 40.0f, 40.0f, null, name, look, action != null && !this.busy, action == null ? new Runnable(){

            @Override
            public void run() {
            }
        } : action);
        if (this.app.hits.over(x, y, 40.0f, 40.0f)) {
            Kit.tooltip(d, tip, x + 20.0f, y);
        }
    }

    private void act(String action, RoomLogic.Player player, boolean remove, final String done) {
        if (this.busy) {
            return;
        }
        this.busy = true;
        final String name = player.name;
        this.app.roomsNet().moderate(this.room, action, name, remove, new RoomsNet.Done(){

            @Override
            public void done(boolean ok, String code, String body) {
                RoomManage.this.busy = false;
                if (!ok) {
                    RoomManage.this.app.toast(MenuLang.text(RoomLogic.errorKey(code)));
                    return;
                }
                RoomManage.this.app.toast(MenuLang.text(done).replace("{nick}", name));
                RoomManage.this.load();
            }
        });
    }
}

