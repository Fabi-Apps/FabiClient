/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.LogoLayout;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuHost;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.MiniPlayer;
import net.millida.core.menu.RoomInvites;
import net.millida.core.music.MusicText;
import net.millida.core.sound.UiSounds;

final class MainView {
    static final String DISCORD_URL = "https://millida.net/account";
    static final String TOP_UP_URL = "millida://shop/rubies";
    private static final float COLUMN = 440.0f;
    private float column = 440.0f;
    private static final float BUTTON = 44.0f;
    private static final float STEP = 8.0f;
    private static final float SMALL = 44.0f;
    private static final float FIGURE_MIN_SPACE = 230.0f;
    private static final float RETURN_PER_SECOND = 3.0f;
    private static final long RESUME_NANOS = 2500000000L;
    private final MenuApp app;
    private float yaw;
    private long clock;
    private long heldUntil;
    private boolean pressing;
    private boolean dragged;
    private float pressX;
    private float lastX;
    private float rectX;
    private float rectY;
    private float rectW;
    private float rectH;
    private boolean figureShown;
    private float logoTop = 112.0f;
    private final List<float[]> boxes = new ArrayList<float[]>();
    float[] logoBox;
    float[] columnBox;
    private final MiniPlayer radio;
    private float nickBoxWidth;
    private float walletWidth;
    private static final float NOTE_W = 380.0f;
    private static final float NOTE_H = 136.0f;
    private static final long NOTE_DELAY = 400000000L;
    private static final long NOTE_SLIDE = 450000000L;
    private static boolean noteClosed;
    private long noteAt;
    private long copiedAt;
    static final String SHARDS_LINK = "millida://shop/shards";
    static final int SHARDS_CAP = 1500;
    private float[] shardsTip;
    boolean invitePlaced;

    MainView(MenuApp app) {
        this.app = app;
        this.radio = new MiniPlayer(app);
    }

    float yaw() {
        long now = System.nanoTime();
        if (this.clock != 0L && !this.pressing && now > this.heldUntil) {
            float home = (float)Math.round(this.yaw / 360.0f) * 360.0f;
            float step = Math.min(1.0f, (float)(now - this.clock) / 1.0E9f * 3.0f);
            this.yaw += (home - this.yaw) * step;
            if (Math.abs(home - this.yaw) < 0.05f) {
                this.yaw = 0.0f;
            }
        }
        this.clock = now;
        return this.yaw;
    }

    int[] figureRect(float u) {
        if (!this.figureShown) {
            return null;
        }
        return new int[]{Math.round(this.rectX * u), Math.round(this.rectY * u), Math.round((this.rectX + this.rectW) * u), Math.round((this.rectY + this.rectH) * u)};
    }

    boolean press(float x, float y) {
        if (this.radio.press(x, y)) {
            return true;
        }
        if (this.figureShown && x >= this.rectX && x < this.rectX + this.rectW && y >= this.rectY && y < this.rectY + this.rectH) {
            this.pressing = true;
            this.dragged = false;
            this.pressX = x;
            this.lastX = x;
            return true;
        }
        return false;
    }

    boolean turn(float x, float y, double amountX) {
        if (!this.figureShown || amountX == 0.0 || x < this.rectX || x >= this.rectX + this.rectW || y < this.rectY || y >= this.rectY + this.rectH) {
            return false;
        }
        this.yaw += (float)amountX * 14.0f;
        this.heldUntil = System.nanoTime() + 1500000000L;
        return true;
    }

    boolean drag(float x, float y) {
        if (this.radio.drag(x)) {
            return true;
        }
        if (!this.pressing) {
            return false;
        }
        if (Math.abs(x - this.pressX) > 4.0f) {
            this.dragged = true;
        }
        this.yaw += (x - this.lastX) * 0.9f;
        this.lastX = x;
        return true;
    }

    void release(float x, float y) {
        if (this.radio.release()) {
            return;
        }
        if (!this.pressing) {
            return;
        }
        this.pressing = false;
        this.heldUntil = System.nanoTime() + 2500000000L;
        if (!this.dragged) {
            this.app.host.click();
            this.app.host.openWardrobe();
        }
    }

    void render(Ds d) {
        float pillW;
        Hits hits = this.app.hits;
        final MenuHost host = this.app.host;
        float w = d.width;
        float h = d.height;
        this.boxes.clear();
        this.shardsTip = null;
        this.logoTop = LogoLayout.top(h);
        this.header(d);
        String[] labels = new String[]{MenuLang.text("menu23.main.single"), MenuLang.text("menu23.main.multi"), MenuLang.text("menu23.main.hosting"), MenuLang.text("menu23.main.friends"), MenuLang.text("menu23.main.settings")};
        String[] pictures = new String[]{"pic:main/grass.png", "pic:main/globe.png", "pic:main/server.png", "pic:main/friends.png", "pic:main/gear.png"};
        float top = this.logoTop + 84.0f + 40.0f;
        this.column = Math.min(440.0f, w - 48.0f);
        float left = d.centred(this.column);
        int rows = 5;
        float limit = h - 96.0f;
        float step = 8.0f;
        float gap = 24.0f;
        if (top + (float)rows * 44.0f + (float)(rows - 1) * step + gap + 44.0f > limit) {
            gap = 14.0f;
            step = 6.0f;
        }
        Runnable[] actions = new Runnable[]{new Runnable(){

            @Override
            public void run() {
                host.openSingleplayer();
            }
        }, new Runnable(){

            @Override
            public void run() {
                MainView.this.app.open(MenuApp.Page.NET);
            }
        }, new Runnable(){

            @Override
            public void run() {
                MainView.this.app.hosting();
            }
        }, new Runnable(){

            @Override
            public void run() {
                MainView.this.app.friends();
            }
        }, new Runnable(){

            @Override
            public void run() {
                if (((MainView)MainView.this).app.host.vanillaSettings()) {
                    ((MainView)MainView.this).app.host.openVanilla("main");
                } else {
                    MainView.this.app.open(MenuApp.Page.SETTINGS);
                }
            }
        }};
        for (int i = 0; i < 5; ++i) {
            float y = top + (float)i * (44.0f + step);
            boolean over = Kit.button(d, hits, left, y, this.column, 44.0f, labels[i], pictures[i], Kit.Look.DARK, true, actions[i]);
            if (over) {
                d.rect(left + 8.0f, y - 1.0f + 10.0f, 4.0f, 24.0f, -10566067);
                d.rect(left + this.column - 12.0f, y - 1.0f + 10.0f, 4.0f, 24.0f, -10566067);
            }
            if (i != 3) continue;
            this.friendsBadge(d, left + this.column - 16.0f, y + 22.0f - 2.0f);
        }
        float lastY = top + 4.0f * (44.0f + step);
        float right = left + this.column;
        this.figureShown = w - 48.0f - right >= 230.0f;
        float end = top + (float)rows * 44.0f + (float)(rows - 1) * step;
        float inviteH = 84.0f;
        float inviteGap = 16.0f;
        boolean showInvite = end + gap + 44.0f + inviteGap + inviteH <= limit;
        this.columnBox = new float[]{left, top, this.column, end - top};
        this.boxes.add(this.columnBox);
        float rowY = end + gap;
        this.smallRow(d, rowY, w, !this.figureShown);
        if (this.figureShown) {
            float rect;
            float centre = (right + w - 48.0f) / 2.0f;
            float wardrobeY = lastY;
            Kit.button(d, hits, centre - 83.0f, wardrobeY, 166.0f, 44.0f, MenuLang.text("menu23.main.wardrobe"), "pic:main/chestplate.png", Kit.Look.ACCENT, true, new Runnable(){

                @Override
                public void run() {
                    host.openWardrobe();
                }
            });
            float feet = wardrobeY - 14.0f;
            float body = feet - top;
            this.rectH = rect = body * 2.6f / 1.8f;
            this.rectW = Math.min(rect * 2.2f / 2.6f, w - 48.0f - right - 24.0f);
            this.rectX = centre - this.rectW / 2.0f;
            this.rectY = top + body / 2.0f - rect / 2.0f - body * 0.035f;
            this.shadow(d, centre, feet + 2.0f);
        }
        this.invitePlaced = false;
        if (showInvite && RoomInvites.shown() != null) {
            RoomInvites.render(d, this.app.hits, left, rowY + 44.0f + inviteGap + Math.max(0.0f, (inviteH - 60.0f) / 2.0f), this.column);
            this.invitePlaced = true;
            this.boxes.add(new float[]{left, rowY + 44.0f + inviteGap, this.column, inviteH});
        }
        float[] note = null;
        if (this.app.feeds.invite() != null && !noteClosed) {
            note = new float[]{w - 48.0f - 380.0f, h - 48.0f - 136.0f, 380.0f, 136.0f};
            ArrayList<float[]> near = new ArrayList<float[]>(this.boxes);
            near.add(this.columnBox);
            if (this.figureShown) {
                near.add(new float[]{this.rectX, top, this.rectW, lastY - 14.0f - top});
                near.add(new float[]{(right + w - 48.0f) / 2.0f - 83.0f, lastY, 166.0f, 44.0f});
            }
            int count = 5 + (this.app.host.hasMods() ? 1 : 0) + (this.figureShown ? 0 : 1);
            float width = (float)count * 44.0f + 8.0f * (float)(count - 1);
            near.add(new float[]{d.centred(width), rowY, width, 44.0f});
            for (float[] box : near) {
                if (box == null || !MainView.meets(box, note, 12.0f)) continue;
                note = null;
                break;
            }
        }
        this.footer(d, note == null ? 0.0f : 404.0f);
        float radioRight = d.width - 48.0f - (this.walletWidth > 0.0f ? this.walletWidth + 12.0f : 0.0f);
        float f = pillW = this.app.prefs.radioOff() ? 0.0f : this.radio.pill(d, radioRight, 48.0f, 56.0f, radioRight - (48.0f + this.nickBoxWidth + 24.0f));
        if (pillW > 0.0f) {
            this.boxes.add(this.radio.pillBox());
            if (this.radio.opened()) {
                float panelW = Math.min(340.0f, d.width - 96.0f);
                this.radio.render(d, radioRight - panelW, 114.0f, panelW);
                if (this.radio.box() != null) {
                    this.boxes.add(this.radio.box());
                }
            }
        }
        if (this.figureShown) {
            this.boxes.add(new float[]{this.rectX, top, this.rectW, lastY - 14.0f - top});
            this.boxes.add(new float[]{(right + w - 48.0f) / 2.0f - 83.0f, lastY, 166.0f, 44.0f});
        }
        int smallCount = 5 + (this.app.host.hasMods() ? 1 : 0) + (this.figureShown ? 0 : 1);
        float rowWidth = (float)smallCount * 44.0f + 8.0f * (float)(smallCount - 1);
        this.boxes.add(new float[]{d.centred(rowWidth), rowY, rowWidth, 44.0f});
        if (note != null) {
            this.inviteNote(d, note[0], note[1]);
            this.boxes.add(note);
        }
        if (this.shardsTip != null) {
            Kit.tooltip(d, MenuLang.text("menu23.shards.tip"), this.shardsTip[0], this.shardsTip[1]);
        }
    }

    void entered() {
        this.noteAt = System.nanoTime();
    }

    private static boolean meets(float[] a, float[] b, float margin) {
        return a[0] < b[0] + b[2] + margin && b[0] < a[0] + a[2] + margin && a[1] < b[1] + b[3] + margin && b[1] < a[1] + a[3] + margin;
    }

    private void inviteNote(Ds d, float x, float y) {
        int fill;
        float size;
        long phase;
        Object picture;
        long age;
        final String[][] invite = this.app.feeds.invite();
        if (invite == null || invite.length < 2) {
            return;
        }
        long nowMs = System.currentTimeMillis();
        long l = age = this.noteAt == 0L ? Long.MAX_VALUE : System.nanoTime() - this.noteAt - 400000000L;
        if (age < 0L) {
            return;
        }
        float t = Math.min(1.0f, (float)age / 4.5E8f);
        float ease = 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
        d.plate(x += (1.0f - ease) * 440.0f, y, 380.0f, 136.0f, 10.0f, -15592419, -11174, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        this.app.hits.add(x, y, 380.0f, 136.0f, new Runnable(){

            @Override
            public void run() {
                MainView.this.app.open(MenuApp.Page.INVITE);
            }
        });
        float slot = 112.0f;
        float sx = x + 12.0f;
        float sy = y + 12.0f;
        d.plate(sx, sy, slot, slot, 5.0f, -14802384, 1728042074, 2.0f, 0, 0.0f, 0, 0.0f);
        int count = invite.length - 1;
        long period = 1200L;
        String[] gift = invite[1 + (int)(nowMs / period % (long)count)];
        float art = slot - 30.0f;
        float ax = sx + (slot - art) / 2.0f;
        float ay = sy + 6.0f;
        boolean drawn = false;
        if ("item".equals(gift[0]) && gift.length > 2 && !gift[2].isEmpty() && this.app.pictures() != null && (picture = this.app.pictures().picture(gift[2])) != null) {
            d.canvas.image(picture, Math.round(ax * d.u), Math.round(ay * d.u), Math.round(art * d.u), Math.round(art * d.u));
            drawn = true;
        }
        if (!drawn) {
            String icon = "plus".equals(gift[0]) ? "crown" : ("badge".equals(gift[0]) ? "trophy" : "gift");
            PxArt.icon(d.canvas, icon, ax * d.u, ay * d.u, art * d.u, false, -1);
        }
        if ("plus".equals(gift[0])) {
            String days = MenuLang.text("menu23.invite.days").replace("{n}", gift[1]);
            float dw = d.measure(days, Ds.BOLD, 13.0f) + 10.0f;
            d.plate(ax + art - dw + 4.0f, ay + art - 18.0f, dw, 18.0f, 2.0f, -13947014, 0, 0.0f, 0, 0.0f, 0, 0.0f);
            d.textMid(days, ax + art - dw + 9.0f, ay + art - 9.0f, Ds.BOLD, 13.0f, -1);
        }
        if ((phase = nowMs % period) < 180L) {
            int a = (int)(176.0f * (1.0f - (float)phase / 180.0f));
            float c = 6.0f;
            for (int i = 0; i < 6; ++i) {
                float px = sx + 6.0f + (float)(i * 37 % (int)(slot - 12.0f));
                float py = sy + 6.0f + (float)(i * 53 % (int)(slot - 30.0f));
                d.rect(px, py, c, c, a << 24 | 0xFFFFFF);
            }
        }
        String free = MenuLang.text("menu23.invite.free");
        float fw = d.measure(free, Ds.BOLD, 12.0f) + 12.0f;
        d.plate(sx + (slot - fw) / 2.0f, sy + slot - 22.0f, fw, 18.0f, 2.0f, -11174, 0, 0.0f, 0, 0.0f, 0, 0.0f);
        d.textMid(free, sx + (slot - fw) / 2.0f + 6.0f, sy + slot - 13.0f, Ds.BOLD, 12.0f, -14017536);
        float tx = sx + slot + 14.0f;
        float room = x + 380.0f - 44.0f - tx;
        String title = MenuLang.text("menu23.invite.title");
        for (size = 20.0f; size > 12.0f && d.measure(title, Ds.BOLD, size) > room; size -= 1.0f) {
        }
        d.textMid(title, tx, y + 28.0f, Ds.BOLD, size, -1);
        MenuFeeds.Ladder ladder = this.app.feeds.ladder();
        if (ladder != null && ladder.nextFriends > 0) {
            String next = MenuLang.text("menu23.invite.next").replace("{n}", String.valueOf(ladder.nextLeft));
            for (String[] step : ladder.steps) {
                if (!String.valueOf(ladder.nextFriends).equals(step[0])) continue;
                next = next + " " + (Integer.parseInt(step[1]) > 0 ? "PLUS " + MenuLang.text("menu23.invite.days").replace("{n}", step[1]) : (!step[3].isEmpty() ? step[3] : step[2]));
            }
            d.textMid(d.fit(next, Ds.BOLD, 13.0f, room), tx, y + 52.0f, Ds.BOLD, 13.0f, -11174);
            float done = Math.max(0.0f, Math.min(1.0f, (float)ladder.qualified / (float)ladder.nextFriends));
            d.rect(tx, y + 64.0f, room, 4.0f, 0x33FFFFFF);
            d.rect(tx, y + 64.0f, room * done, 4.0f, -11174);
        }
        boolean copied = nowMs - this.copiedAt < 2000L;
        String label = MenuLang.text(copied ? "menu23.invite.copied" : "menu23.invite.copy");
        float bx = tx;
        float bw = x + 380.0f - 14.0f - bx;
        float bh = 40.0f;
        float by = y + 136.0f - 14.0f - bh;
        boolean over = this.app.hits.over(bx, by, bw, bh);
        long beat = nowMs % 4000L;
        float pulse = beat < 500L ? (float)Math.sin((double)((float)beat / 500.0f) * Math.PI) : 0.0f;
        int n = fill = over ? -9382561 : -10566067;
        if (!over && pulse > 0.0f) {
            fill = MainView.mix(-10566067, -6492022, pulse);
        }
        float lift = over ? 1.0f : 0.0f;
        d.plate(bx, by - lift, bw, bh, 5.0f, fill, 0, 0.0f, 0x40FFFFFF, 2.0f, -13665755, 4.0f);
        float mid = by - lift + (bh - 4.0f) / 2.0f;
        float lw = d.measure(label, Ds.BOLD, 16.0f);
        d.textMid(label, bx + (bw - lw) / 2.0f, mid, Ds.BOLD, 16.0f, -16375539);
        this.app.hits.add(bx, by, bw, bh, new Runnable(){

            @Override
            public void run() {
                UiSounds.click();
                ((MainView)MainView.this).app.host.copy(invite[0][0]);
                MainView.this.copiedAt = System.currentTimeMillis();
            }
        });
        float cs = 30.0f;
        float cx = x + 380.0f - 6.0f - cs;
        float cy = y + 6.0f;
        boolean overX = this.app.hits.over(cx, cy, cs, cs);
        if (overX) {
            d.rect(cx, cy, cs, cs, 0x22FFFFFF);
        }
        d.icon("x", cx + 7.0f, cy + 7.0f, 16.0f, overX ? -1 : -5590316);
        this.app.hits.add(cx, cy, cs, cs, new Runnable(){

            @Override
            public void run() {
                noteClosed = true;
            }
        });
    }

    private static int mix(int a, int b, float k) {
        int r = Math.round((float)(a >> 16 & 0xFF) + (float)((b >> 16 & 0xFF) - (a >> 16 & 0xFF)) * k);
        int g = Math.round((float)(a >> 8 & 0xFF) + (float)((b >> 8 & 0xFF) - (a >> 8 & 0xFF)) * k);
        int bl = Math.round((float)(a & 0xFF) + (float)((b & 0xFF) - (a & 0xFF)) * k);
        return 0xFF000000 | r << 16 | g << 8 | bl;
    }

    List<float[]> boxes() {
        return this.boxes;
    }

    private void shadow(Ds d, float cx, float y) {
        for (int i = 0; i < 10; ++i) {
            float w = 130.0f - (float)i * 10.0f;
            float h = 18.0f - (float)i * 1.6f;
            d.rect(cx - w / 2.0f, y - h / 2.0f, w, h, 20 + i * 8 << 24);
        }
    }

    private void header(Ds d) {
        float boxWidth;
        MenuHost host = this.app.host;
        String nick = host.nick();
        float nickWidth = d.measure(nick, Ds.BOLD, 16.0f);
        boolean over = this.app.hits.over(48.0f, 48.0f, boxWidth = 54.0f + nickWidth + 12.0f + 12.0f + 12.0f, 56.0f);
        d.plate(48.0f, 48.0f, boxWidth, 56.0f, 5.0f, over ? -433578213 : -871100659, over ? 1509421546 : 570418376, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        Heads.draw(d.canvas, nick, 60.0f * d.u, 60.0f * d.u, 32.0f * d.u);
        this.boxes.add(new float[]{48.0f, 48.0f, boxWidth, 56.0f});
        this.app.hits.add(48.0f, 48.0f, boxWidth, 56.0f, new Runnable(){

            @Override
            public void run() {
                MainView.this.app.open(MenuApp.Page.ACCOUNTS);
            }
        });
        d.textMid(nick, 102.0f, 76.0f, Ds.BOLD, 16.0f, -527894);
        d.icon("chev-d", 48.0f + boxWidth - 12.0f - 14.0f, 69.0f, 14.0f, -527894);
        this.nickBoxWidth = boxWidth;
        this.logo(d);
        this.walletWidth = this.wallet(d);
    }

    private void logo(Ds d) {
        LogoLayout.draw(d.canvas, d.u, d.width, this.logoTop, this.app.feeds.plan());
        float total = LogoLayout.width(d.canvas, d.u);
        float logoLeft = LogoLayout.startX(d.canvas, d.u, d.width, total);
        this.logoBox = new float[]{logoLeft, this.logoTop, total, 84.0f};
        this.boxes.add(this.logoBox);
    }

    float wallet(Ds d) {
        int[] money = this.app.feeds.wallet();
        if (money == null) {
            return 0.0f;
        }
        String rubies = Kit.count(money[0]);
        boolean withShards = money[1] >= 0;
        String shards = withShards ? Kit.count(money[1]) : "";
        float rw = d.measure(rubies, Ds.BOLD, 16.0f);
        float sw = d.measure(shards, Ds.BOLD, 16.0f);
        float add = 36.0f;
        float box = 20.0f + (withShards ? 34.0f + sw + 11.0f + 2.0f + 11.0f : 0.0f) + 24.0f + 10.0f + rw + 12.0f + add + 10.0f;
        float x = d.width - 48.0f - box;
        d.plate(x, 48.0f, box, 56.0f, 5.0f, -871100659, 570418376, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        this.boxes.add(new float[]{x, 48.0f, box, 56.0f});
        float cx = x + 20.0f;
        if (withShards) {
            float shardsW = 34.0f + sw + 6.0f;
            boolean over = this.app.hits.over(cx - 8.0f, 52.0f, shardsW + 8.0f, 48.0f);
            if (over) {
                d.rect(cx - 8.0f, 52.0f, shardsW + 8.0f, 48.0f, 0x14FFFFFF);
            }
            boolean full = money[1] >= 1500;
            d.picture("shard-24.png", cx, 64.0f, 24.0f);
            d.textMid(shards, cx + 34.0f, 76.0f, Ds.BOLD, 16.0f, full ? -19641 : -527894);
            this.app.hits.add(cx - 8.0f, 52.0f, shardsW + 8.0f, 48.0f, new Runnable(){

                @Override
                public void run() {
                    ((MainView)MainView.this).app.host.openLink(MainView.SHARDS_LINK);
                }
            });
            if (over) {
                this.shardsTip = new float[]{cx + shardsW / 2.0f, 140.0f};
            }
            d.rect(cx += 34.0f + sw + 11.0f, 64.0f, 2.0f, 24.0f, 570418376);
            cx += 13.0f;
        }
        d.picture("ruby-24.png", cx, 64.0f, 24.0f);
        d.textMid(rubies, cx + 34.0f, 76.0f, Ds.BOLD, 16.0f, -527894);
        Kit.button(d, this.app.hits, x + box - 10.0f - add, 76.0f - add / 2.0f, add, add, null, "plus", Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                ((MainView)MainView.this).app.host.openLink(MainView.TOP_UP_URL);
            }
        });
        return box;
    }

    private void friendsBadge(Ds d, float right, float middle) {
        int online = this.app.host.friendsOnline();
        if (online <= 0) {
            return;
        }
        String text = String.valueOf(online);
        float w = d.measure(text, Ds.BOLD, 15.0f);
        d.rect(right - w - 8.0f - 8.0f, middle - 4.0f, 8.0f, 8.0f, -10566067);
        d.textMid(text, right - w, middle, Ds.BOLD, 15.0f, -7939977);
    }

    private void smallRow(Ds d, float y, float width, boolean withWardrobe) {
        final MenuHost host = this.app.host;
        String[] icons = new String[]{"realms", "blocks", "language", "access", "power", "music"};
        String[] tips = new String[]{MenuLang.text("menu23.tip.realms"), MenuLang.text("menu23.tip.mods"), MenuLang.text("menu23.tip.language"), MenuLang.text("menu23.tip.access"), MenuLang.text("menu23.tip.quit"), MusicText.t("tip.music")};
        boolean mods = host.hasMods();
        int count = 5 + (mods ? 1 : 0) + (withWardrobe ? 1 : 0);
        float total = (float)count * 44.0f + (float)(count - 1) * 8.0f;
        float x = d.centred(total);
        String hovered = null;
        float hoverX = 0.0f;
        for (int i = 0; i < count; ++i) {
            int musicSlot;
            int slot = withWardrobe ? i - 1 : i;
            final int index = slot == (musicSlot = 3 + (mods ? 1 : 0)) ? 5 : (slot == musicSlot + 1 ? 4 : (slot <= 0 || mods ? slot : slot + 1));
            String icon = index < 0 ? "shirt" : icons[index];
            String tip = index < 0 ? MenuLang.text("menu23.main.wardrobe") : tips[index];
            boolean over = this.app.hits.over(x, y, 44.0f, 44.0f);
            Kit.button(d, this.app.hits, x, y, 44.0f, 44.0f, null, icon, Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    switch (index) {
                        case -1: {
                            host.openWardrobe();
                            break;
                        }
                        case 0: {
                            host.openRealms();
                            break;
                        }
                        case 1: {
                            host.openMods();
                            break;
                        }
                        case 2: {
                            host.openVanilla("language");
                            break;
                        }
                        case 3: {
                            host.openVanilla("access");
                            break;
                        }
                        case 5: {
                            MusicText.language(((MainView)MainView.this).app.prefs.languageId());
                            MainView.this.app.open(MenuApp.Page.MUSIC);
                            break;
                        }
                        default: {
                            host.quit();
                        }
                    }
                }
            });
            if (over) {
                hovered = tip;
                hoverX = x + 22.0f;
            }
            x += 52.0f;
        }
        if (hovered != null) {
            Kit.tooltip(d, hovered, hoverX, y - 8.0f);
        }
    }

    private static int mix(int a, int b) {
        return 0xFF000000 | ((a >> 16 & 0xFF) + (b >> 16 & 0xFF)) / 2 << 16 | ((a >> 8 & 0xFF) + (b >> 8 & 0xFF)) / 2 << 8 | ((a & 0xFF) + (b & 0xFF)) / 2;
    }

    private void footer(Ds d, float reserved) {
        float h = d.height;
        String version = "Minecraft " + this.app.host.gameVersion() + " \u00b7 Millida";
        MainView.shadowed(d, version, 48.0f, h - 92.0f, 13.0f, -1711803926);
        float versionWidth = d.measure(version, Ds.TEXT, 13.0f);
        String first = "\u00a9 Mojang AB \u00b7 Not an official Minecraft product.";
        String second = "Not approved by or associated with Mojang or Microsoft.";
        float free = d.width - 96.0f - reserved;
        int dim = -1711803926;
        float w1 = Math.min(free, d.measure(first, Ds.TEXT, 11.0f));
        float w2 = Math.min(free, d.measure(second, Ds.TEXT, 11.0f));
        MainView.shadowed(d, d.fit(first, Ds.TEXT, 11.0f, free), 48.0f, h - 72.0f, 11.0f, dim);
        MainView.shadowed(d, d.fit(second, Ds.TEXT, 11.0f, free), 48.0f, h - 57.0f, 11.0f, dim);
        this.boxes.add(new float[]{48.0f, h - 100.0f, Math.max(versionWidth, Math.max(w1, w2)), 51.0f});
        String plain = MenuLang.text("menu23.main.vanilla");
        float plainW = d.measure(plain, Ds.TEXT, 13.0f) + 32.0f;
        Kit.button(d, this.app.hits, 48.0f, h - 148.0f, plainW, 32.0f, plain, null, Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                ((MainView)MainView.this).app.prefs.millidaMenu(false);
                ((MainView)MainView.this).app.host.showVanillaTitle();
            }
        });
        this.boxes.add(new float[]{48.0f, h - 148.0f, plainW, 32.0f});
    }

    private static void shadowed(Ds d, String text, float x, float middle, float size, int colour) {
        d.textMid(text, x + 1.0f, middle + 1.0f, Ds.TEXT, size, colour >>> 24 >= 230 ? -436207616 : -1728053248);
        d.textMid(text, x, middle, Ds.TEXT, size, colour);
    }
}

