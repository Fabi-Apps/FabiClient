/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.PartyPlates;
import net.millida.core.hud.view.PartyView;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;
import net.millida.core.party.PartyMates;

public final class PartyPause {
    public static final String OPTION = "pausePanel";
    static final int EDGE = 6;
    static final int GAP = 8;
    static final int MIN_WIDTH = 92;
    static final int MAX_WIDTH = 178;
    static final int MIN_HEIGHT = 76;
    static final int COLUMN_BUTTON = 90;
    static final int PAD = 5;
    static final int HEADER = 15;
    static final int ROW = 38;
    static final int ROW_GAP = 2;
    static final int MAX_CELL = 18;
    static final int WIDE = 130;
    private static String chosen;

    private PartyPause() {
    }

    public static void draw(HudCanvas canvas, int width, int height, List<int[]> widgets, int mouseX, int mouseY) {
        List<PartyCodec.Member> members;
        Hud hud = HudHooks.hud();
        PartyFeed party = PartyView.feed();
        if (!(hud != null && party != null && HudHooks.active("party") && HudHooks.bool("party", OPTION) && party.signedIn())) {
            return;
        }
        party.seen(System.currentTimeMillis());
        List<PartyCodec.Member> list = members = party.party() == null ? null : party.others();
        if (members == null || members.isEmpty()) {
            return;
        }
        int[] room = PartyPause.room(width, height, widgets);
        if (room == null) {
            return;
        }
        MenuLook.paint(hud.theme());
        PartyPause.panel(canvas, party, members, room, mouseX, mouseY, MenuLook.modern(hud.settings().theme()));
    }

    static int[] room(int width, int height, List<int[]> widgets) {
        int[] nArray;
        if (widgets.isEmpty()) {
            return null;
        }
        int column = width / 2 - 102;
        for (int[] widget : widgets) {
            if (widget[2] < 90 || widget[0] >= width / 2 || widget[0] + widget[2] <= width / 2 - 4) continue;
            column = Math.min(column, widget[0]);
        }
        int right = column - 8;
        int w = Math.min(178, right - 6);
        if (w < 92) {
            return null;
        }
        int left = right - w;
        ArrayList<int[]> blocked = new ArrayList<int[]>();
        for (int[] widget : widgets) {
            if (widget[2] <= 0 || widget[3] <= 0 || widget[0] >= right + 2 || widget[0] + widget[2] <= left - 2) continue;
            blocked.add(new int[]{widget[1] - 4, widget[1] + widget[3] + 4});
        }
        int[] best = null;
        int from = 6;
        while (from < height - 6) {
            int until = height - 6;
            int skip = -1;
            for (int[] band : blocked) {
                if (band[0] <= from && band[1] > from) {
                    skip = Math.max(skip, band[1]);
                    continue;
                }
                if (band[0] <= from) continue;
                until = Math.min(until, band[0]);
            }
            if (skip > from) {
                from = skip;
                continue;
            }
            if (best == null || until - from > best[1] - best[0]) {
                best = new int[]{from, until};
            }
            from = until + 1;
        }
        if (best == null || best[1] - best[0] < 76) {
            nArray = null;
        } else {
            int[] nArray2 = new int[4];
            nArray2[0] = left;
            nArray2[1] = best[0];
            nArray2[2] = w;
            nArray = nArray2;
            nArray2[3] = best[1] - best[0];
        }
        return nArray;
    }

    private static int cell(int width) {
        return Math.min(18, (width - 10) / 9);
    }

    static int inventoryHeight(int width) {
        return PartyPause.cell(width) * 5 + 6;
    }

    private static void panel(HudCanvas canvas, PartyFeed party, List<PartyCodec.Member> members, int[] room, int mouseX, int mouseY, boolean modern) {
        int i;
        int w = room[2];
        int bag = PartyPause.inventoryHeight(w);
        int forRows = room[3] - 15 - 5;
        boolean withBag = party.seesInventory() && forRows - bag >= 38;
        int shown = Math.max(1, Math.min(members.size(), (forRows - (withBag ? bag : 0)) / 40));
        int h = 15 + shown * 40 + (withBag ? bag : 0) + 5;
        int x = room[0];
        int y = room[1] + (room[3] - h) / 2;
        Gfx.rect(canvas, x - 1, y - 1, w + 2, h + 2, -16777216);
        Gfx.rect(canvas, x, y, w, h, modern ? -15263718 : -14803168);
        PartyCodec.Party current = party.party();
        String title = current.look != null && !current.look.name.isEmpty() ? current.look.name : Lang.tr("hub.app.party");
        String count = shown < members.size() ? shown + "/" + members.size() : String.valueOf(members.size());
        float cw = Type.width(canvas, count, Type.Face.REGULAR, 7.5f);
        PartyPause.text(canvas, HudMenu.fitBold(canvas, title, (float)(w - 15) - cw, 8.5f), x + 5, y + 3, 8.5f, true, -1183762);
        PartyPause.text(canvas, count, (float)(x + w - 5) - cw, y + 4, 7.5f, false, -2131890194);
        if (chosen == null || current.member(chosen) == null || chosen.equals(party.me())) {
            chosen = members.get((int)0).userId;
        }
        for (i = 0; i < shown; ++i) {
            if (!Hits.over(mouseX, mouseY, x, y + 15 + i * 40, w, 38)) continue;
            chosen = members.get((int)i).userId;
        }
        for (i = 0; i < shown; ++i) {
            PartyPause.member(canvas, party, members.get(i), x + 2, y + 15 + i * 40, w - 4, modern);
        }
        if (withBag) {
            PartyPause.bag(canvas, party.share(chosen), x + 5, y + 15 + shown * 40 + 2, PartyPause.cell(w));
        }
    }

    private static void member(HudCanvas canvas, PartyFeed party, PartyCodec.Member member, float x, float y, float w, boolean modern) {
        boolean on = member.userId.equals(chosen);
        Gfx.rect(canvas, x, y, w, 38.0f, modern ? (on ? -14671580 : -15066339) : (on ? -14013650 : -14474201));
        if (on) {
            Gfx.rect(canvas, x, y, 2.0f, 38.0f, MenuLook.ACCENT);
        }
        float left = x + 5.0f;
        Heads.draw(canvas, member.nickname, left, y + 3.0f, 10.0f);
        PartyCodec.Share share = party.share(member.userId);
        float right = PartyPause.cooldowns(canvas, party, member.userId, share, x + w - 3.0f, y + 3.0f, w >= 130.0f ? 2 : 1);
        PartyPause.text(canvas, HudMenu.fitBold(canvas, member.nickname, right - left - 15.0f, 8.0f), left + 13.0f, y + 3.0f, 8.0f, true, -1183762);
        if (share == null || share.health < 0.0f) {
            PartyPause.text(canvas, HudMenu.fitBold(canvas, Lang.tr("party.no_share"), w - 10.0f, 7.0f), left, y + 18.0f, 7.0f, false, -2131890194);
            return;
        }
        PartyPlates.heartRow(canvas, share.health, share.maxHealth, left, y + 15.0f, 7.5f);
        if (!party.seesInventory()) {
            return;
        }
        float step = Math.min(34.0f, (w - 8.0f) / 4.0f);
        for (int i = 0; i < 4; ++i) {
            int percent = PartyMates.armor(share, i);
            if (percent < 0) continue;
            float ax = left + (float)i * step;
            PartyPlates.item(canvas, PartyMates.armorItem((PartyCodec.Share)share, (int)i).id, ax, y + 25.0f, 10.0f);
            PartyPause.text(canvas, w >= 130.0f ? percent + "%" : String.valueOf(percent), ax + 11.0f, y + 27.0f, 6.5f, true, PartyMates.armorInk(percent));
        }
    }

    private static float cooldowns(HudCanvas canvas, PartyFeed party, String userId, PartyCodec.Share share, float edge, float y, int most) {
        if (share == null || share.cooldowns == null) {
            return edge;
        }
        float right = edge;
        int drawn = 0;
        for (String item : share.cooldowns.keySet()) {
            long left = party.cooldownLeft(userId, item);
            if (left <= 0L || drawn >= most) continue;
            String label = String.valueOf((left + 999L) / 1000L);
            PartyPause.text(canvas, label, right -= Type.width(canvas, label, Type.Face.BOLD, 7.5f), y + 1.0f, 7.5f, true, -1183762);
            PartyPlates.item(canvas, item, right -= 11.0f, y, 10.0f);
            right -= 3.0f;
            ++drawn;
        }
        return right;
    }

    private static void bag(HudCanvas canvas, PartyCodec.Share share, float x, float y, int cell) {
        int i;
        PartyCodec.Item[] slots = new PartyCodec.Item[46];
        if (share != null) {
            Iterator<PartyCodec.Item> iterator = share.items().iterator();
            while (iterator.hasNext()) {
                PartyCodec.Item item;
                slots[item.slot] = item = iterator.next();
            }
        }
        for (i = 0; i < 4; ++i) {
            PartyPause.slot(canvas, slots[36 + i], x + (float)(i * cell), y, cell);
        }
        PartyPause.slot(canvas, slots[40], x + (float)(8 * cell), y, cell);
        for (i = 0; i < 27; ++i) {
            PartyPause.slot(canvas, slots[9 + i], x + (float)(i % 9 * cell), y + (float)((1 + i / 9) * cell) + 2.0f, cell);
        }
        for (i = 0; i < 9; ++i) {
            PartyPause.slot(canvas, slots[0 + i], x + (float)(i * cell), y + (float)(4 * cell) + 4.0f, cell);
        }
    }

    private static void slot(HudCanvas canvas, PartyCodec.Item item, float x, float y, int cell) {
        Gfx.rect(canvas, x, y, cell - 1, cell - 1, -14013392);
        if (item == null) {
            return;
        }
        PartyPlates.item(canvas, item.id, x + 0.5f, y + 0.5f, cell - 2);
        if (item.count > 1) {
            String count = String.valueOf(item.count);
            float size = Math.max(5.5f, (float)cell * 0.42f);
            PartyPause.text(canvas, count, x + (float)cell - 1.0f - Type.width(canvas, count, Type.Face.BOLD, size), y + (float)cell - 1.0f - size * 1.15f, size, true, -1);
        }
        if (item.damage > 0.0) {
            Gfx.rect(canvas, x + 1.0f, y + (float)cell - 2.5f, (float)(cell - 3) * (float)(1.0 - item.damage), 1.0f, PartyMates.armorInk((int)Math.round((1.0 - item.damage) * 100.0)));
        }
    }

    private static void text(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int argb) {
        Type.draw(canvas, text, x, y, bold ? Type.Face.BOLD : Type.Face.REGULAR, size, argb);
    }
}

