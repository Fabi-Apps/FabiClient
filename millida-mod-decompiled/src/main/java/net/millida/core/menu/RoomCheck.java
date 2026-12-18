/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Locale;
import java.util.Set;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.Room;
import net.millida.core.menu.RoomLogic;

final class RoomCheck {
    private final MenuApp app;
    private Room room;

    RoomCheck(MenuApp app) {
        this.app = app;
    }

    void show(Room value) {
        this.room = value;
    }

    static boolean needed(Room room, String gameVersion, Set<String> installed) {
        if (room.otherVersion(gameVersion)) {
            return true;
        }
        for (String[] mod : room.mods) {
            if (RoomCheck.has(installed, mod[0])) continue;
            return true;
        }
        return false;
    }

    static boolean has(Set<String> installed, String id) {
        return installed != null && installed.contains(id.toLowerCase(Locale.ROOT));
    }

    static String link(Room room) {
        return RoomLogic.roomLink(room);
    }

    void render(Ds d) {
        if (this.room == null) {
            this.app.back();
            return;
        }
        float w = d.width;
        float h = d.height;
        Kit.button(d, this.app.hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                RoomCheck.this.app.open(MenuApp.Page.NET);
            }
        });
        d.textMid(d.fit(this.room.title, Ds.BOLD, 28.0f, w - 240.0f), 120.0f, 76.0f, Ds.BOLD, 28.0f, -527894);
        float column = Math.min(720.0f, w - 96.0f);
        float x = d.centred(column);
        float y = 140.0f;
        String game = this.app.host.gameVersion();
        boolean otherVersion = this.room.otherVersion(game);
        if (otherVersion) {
            d.plate(x, y, column, 56.0f, 5.0f, 872377182, -38050, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon("alert", x + 16.0f, y + 18.0f, 20.0f, -38050);
            String line = MenuLang.text("menu23.rooms.version").replace("{need}", this.room.version).replace("{have}", game);
            d.textMid(d.fit(line, Ds.BOLD, 16.0f, column - 64.0f), x + 48.0f, y + 28.0f, Ds.BOLD, 16.0f, -527894);
            y += 72.0f;
        }
        if (!this.room.modpack.isEmpty()) {
            d.textMid(MenuLang.text("menu23.rooms.mods"), x, y + 14.0f, Ds.BOLD, 18.0f, -527894);
            d.plate(x, y += 40.0f, column, 44.0f, 5.0f, -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon("download", x + 14.0f, y + 12.0f, 20.0f, -14029);
            String pack = this.room.loader.isEmpty() ? this.room.modpack : this.room.modpack + " \u00b7 " + this.room.loader;
            d.textMid(d.fit(pack, Ds.BOLD, 15.0f, column - 260.0f), x + 46.0f, y + 22.0f, Ds.BOLD, 15.0f, -527894);
            String state = MenuLang.text("menu23.rooms.mod.need");
            d.textMid(state, x + column - 16.0f - d.measure(state, Ds.TEXT, 14.0f), y + 22.0f, Ds.TEXT, 14.0f, -14029);
            y += 50.0f;
        }
        if (!this.room.mods.isEmpty()) {
            d.textMid(MenuLang.text("menu23.rooms.mods"), x, y + 14.0f, Ds.BOLD, 18.0f, -527894);
            y += 40.0f;
            float bottom = h - 48.0f - 64.0f - 16.0f;
            for (String[] mod : this.room.mods) {
                if (y + 44.0f > bottom) break;
                boolean ok = RoomCheck.has(this.app.host.mods(), mod[0]);
                d.plate(x, y, column, 44.0f, 5.0f, -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
                d.icon(ok ? "check" : "download", x + 14.0f, y + 12.0f, 20.0f, ok ? -10566067 : -14029);
                d.textMid(d.fit(mod[1], Ds.BOLD, 15.0f, column - 260.0f), x + 46.0f, y + 22.0f, Ds.BOLD, 15.0f, -527894);
                String state = MenuLang.text(ok ? "menu23.rooms.mod.ok" : "menu23.rooms.mod.need");
                d.textMid(state, x + column - 16.0f - d.measure(state, Ds.TEXT, 14.0f), y + 22.0f, Ds.TEXT, 14.0f, ok ? -10566067 : -14029);
                y += 50.0f;
            }
        }
        float by = h - 48.0f - 64.0f;
        final String link = RoomCheck.link(this.room);
        Kit.button(d, this.app.hits, x, by, column, 56.0f, MenuLang.text("menu23.rooms.launcher"), "ext", Kit.Look.ACCENT, link != null, new Runnable(){

            @Override
            public void run() {
                ((RoomCheck)RoomCheck.this).app.host.openLink(link);
            }
        });
    }
}

