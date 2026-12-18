/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HubToasts {
    public static final long TTL_MILLIS = 7000L;
    static final int MAX_CARDS = 4;
    static final int SEGMENTS = 16;
    static final long OUT_MILLIS = 180L;
    static final String NOTIFY_FRIENDS = "notify_friends";
    static final String NOTIFY_MESSAGES = "notify_messages";
    static final String NOTIFY_PARTY = "notify_party";
    static final String NOTIFY_SOUND = "notify_sound";
    private static final List<Card> CARDS = new ArrayList<Card>();
    private static final HudFeed.Listener FEED = new HudFeed.Listener(){

        @Override
        public void posted(HudFeed.Notice notice, String kind) {
            boolean message;
            if (kind == null || "clip".equals(kind)) {
                return;
            }
            boolean bl = message = "msg".equals(kind) || "room".equals(kind);
            HubToasts.post(message ? Kind.MESSAGE : (notice.positive ? Kind.INFO : Kind.ERROR), notice.title, notice.detail, message ? "msg" : "info", null, 7000L, null, new Action[0]);
        }
    };
    private static long lastFrame;
    private static boolean held;

    private HubToasts() {
    }

    public static void attach(HudFeed feed) {
        if (feed != null) {
            feed.listen(FEED);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void post(Kind kind, String title, String text, String icon, List<String> nicks, long ttlMillis, Runnable open, Action ... actions) {
        Kind shown;
        Kind kind2 = shown = kind == null ? Kind.INFO : kind;
        if (!HudHooks.active("control_hub") || shown.option != null && !HubToasts.option(shown.option)) {
            return;
        }
        if (shown.option != null && HubToasts.option(NOTIFY_SOUND)) {
            if (shown == Kind.MESSAGE) {
                UiSounds.message();
            } else {
                UiSounds.notice();
            }
        }
        ArrayList<String> heads = nicks == null ? new ArrayList<String>() : new ArrayList<String>(nicks.subList(0, Math.min(3, nicks.size())));
        ArrayList<Action> buttons = actions == null ? new ArrayList<Action>() : new ArrayList<Action>(Arrays.asList(actions));
        List<Card> list = CARDS;
        synchronized (list) {
            CARDS.add(new Card(shown, title, text, icon, heads, Math.max(1000L, ttlMillis), open, buttons, System.currentTimeMillis()));
            while (CARDS.size() > 4) {
                CARDS.remove(0);
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static boolean recent(Kind kind, long millis) {
        long now = System.currentTimeMillis();
        List<Card> list = CARDS;
        synchronized (list) {
            for (Card card : CARDS) {
                if (card.kind != kind || now - card.at >= millis) continue;
                return true;
            }
        }
        return false;
    }

    static boolean option(String id) {
        return HudHooks.bool("control_hub", id);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static boolean any(long now) {
        List<Card> list = CARDS;
        synchronized (list) {
            HubToasts.prune(now);
            return !CARDS.isEmpty();
        }
    }

    private static void prune(long now) {
        for (int i = CARDS.size() - 1; i >= 0; --i) {
            Card card = CARDS.get(i);
            if (card.goneAt == 0L && now - card.at >= card.ttl) {
                card.goneAt = now;
            }
            if (card.goneAt == 0L || now - card.goneAt < 180L) continue;
            CARDS.remove(i);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void draw(HubFrame frame) {
        ArrayList<Card> shown;
        long now = frame.now;
        List<Card> list = CARDS;
        synchronized (list) {
            long step = lastFrame == 0L ? 0L : Math.max(0L, Math.min(250L, now - lastFrame));
            lastFrame = now;
            if (held && frame.live) {
                for (Card card : CARDS) {
                    if (card.goneAt != 0L) continue;
                    card.at += step;
                }
            }
            HubToasts.prune(now);
            shown = new ArrayList<Card>(CARDS);
        }
        float width = frame.u(420.0f);
        float x = (float)frame.screenWidth - frame.u(48.0f) - width;
        float bottom = (float)frame.screenHeight - frame.u(110.0f);
        float gap = frame.u(10.0f);
        float top = bottom;
        boolean anyOver = false;
        for (int i = shown.size() - 1; i >= 0; --i) {
            Card card = (Card)shown.get(i);
            float height = HubToasts.height(frame, card, width);
            float fade = card.goneAt == 0L ? Math.min(1.0f, (float)(now - card.at) / 160.0f) : 1.0f - Math.min(1.0f, (float)(now - card.goneAt) / 180.0f);
            boolean over = frame.over(x, top -= height, width, height);
            anyOver |= over;
            Gfx.pushAlpha(Math.max(0.0f, fade));
            HubToasts.card(frame, card, x + (over ? -frame.u(3.0f) : 0.0f), top, width, height, over, now);
            Gfx.popAlpha();
            top -= gap;
        }
        held = anyOver;
    }

    private static float height(HubFrame frame, Card card, float width) {
        float body = width - frame.u(160.0f);
        int lines = Math.min(3, card.text.isEmpty() ? 0 : frame.wrap(card.text, frame.u(13.0f), false, body).size());
        float inner = frame.u(15.0f) * 1.3f + (lines > 0 ? frame.u(4.0f) + (float)lines * frame.u(13.0f) * 1.35f : 0.0f) + (card.actions.isEmpty() ? 0.0f : frame.u(38.0f));
        return Math.max(frame.u(76.0f), frame.u(31.0f) + Math.max(inner, frame.u(46.0f)));
    }

    private static void card(HubFrame frame, final Card card, float x, float y, float width, float height, boolean over, long now) {
        float bodyX;
        int accent = card.kind.accent;
        if (frame.modern()) {
            Gfx.dropShadow(frame.canvas, x, y + frame.u(16.0f), width, height, frame.u(14.0f), frame.u(40.0f), Integer.MIN_VALUE);
            Gfx.roundRect(frame.canvas, x, y, width, height, frame.u(14.0f), over ? -15263718 : -15592684);
            Gfx.outline(frame.canvas, x, y, width, height, frame.u(14.0f), Math.max(frame.u(1.0f), 1.0f / (float)Math.max(1, frame.canvas.guiScale())), 0x14FFFFFF);
        } else {
            Px.framed(frame.canvas, x, y, width, height, frame.u(5.0f), -16777216, frame.u(3.0f), frame.u(4.0f), over ? -14605786 : -15000545, 0xDFFFFFF, frame.u(3.0f), 0x73000000, frame.u(5.0f));
        }
        float left = x + frame.u(14.0f);
        float headsTop = y + frame.u(14.0f);
        if (card.icon != null || card.nicks.isEmpty()) {
            float tile = frame.u(46.0f);
            frame.plate(left, headsTop, tile, tile, accent);
            frame.icon(card.icon == null ? "info" : card.icon, left + (tile - frame.u(28.0f)) / 2.0f, headsTop + (tile - frame.u(28.0f)) / 2.0f, frame.u(28.0f), -1207959552);
            bodyX = left + tile + frame.u(14.0f);
        } else {
            float head = frame.u(40.0f);
            float pad = frame.u(3.0f);
            float hx = left;
            for (String nick : card.nicks) {
                frame.rect(hx, headsTop, head + pad * 2.0f, head + pad * 2.0f, -16777216);
                Heads.draw(frame.canvas, nick, hx + pad, headsTop + pad, head);
                hx += head + pad * 2.0f - frame.u(14.0f);
            }
            float dot = frame.u(16.0f);
            float dx = hx + frame.u(14.0f) - dot + frame.u(4.0f);
            float dy = headsTop + head + pad * 2.0f - dot + frame.u(4.0f);
            frame.rect(dx, dy, dot, dot, -16777216);
            frame.rect(dx + frame.u(3.0f), dy + frame.u(3.0f), dot - frame.u(6.0f), dot - frame.u(6.0f), accent);
            bodyX = hx + frame.u(14.0f) + frame.u(14.0f);
        }
        String tag = card.kind.label().toUpperCase(Locale.ROOT);
        float tagSize = frame.u(10.0f);
        float tagW = frame.width(tag, tagSize, true) + frame.u(14.0f);
        float tagX = x + width - frame.u(16.0f) - tagW;
        if (!over) {
            frame.plate(tagX, y + frame.u(16.0f), tagW, frame.u(17.0f), accent);
            frame.bold(tag, tagX + frame.u(7.0f), y + frame.u(16.0f) + frame.u(3.0f), tagSize, -956301312);
        }
        float bodyW = tagX - frame.u(10.0f) - bodyX;
        float ty = y + frame.u(14.0f);
        frame.bold(frame.fit(card.title, frame.u(15.0f), true, bodyW), bodyX, ty, frame.u(15.0f), -1183762);
        ty += frame.u(15.0f) * 1.3f + frame.u(4.0f);
        List lines = card.text.isEmpty() ? Collections.emptyList() : frame.wrap(card.text, frame.u(13.0f), false, x + width - frame.u(16.0f) - bodyX);
        for (int i = 0; i < Math.min(3, lines.size()); ++i) {
            frame.text((String)lines.get(i), bodyX, ty, frame.u(13.0f), -1460801554);
            ty += frame.u(13.0f) * 1.35f;
        }
        frame.hit(x, y, width, height, new Runnable(){

            @Override
            public void run() {
                HubToasts.dismiss(card);
                if (card.open != null) {
                    card.open.run();
                }
            }
        });
        if (!card.actions.isEmpty()) {
            float bx = bodyX;
            float by = ty + frame.u(6.0f);
            for (int i = 0; i < card.actions.size(); ++i) {
                final Action action = card.actions.get(i);
                float bw = frame.buttonWidth(action.label);
                frame.button(bx, by, bw, frame.u(32.0f), action.label, action.primary ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "hub:toast:" + System.identityHashCode(card) + ":" + i, new Runnable(){

                    @Override
                    public void run() {
                        HubToasts.dismiss(card);
                        if (action.run != null) {
                            action.run.run();
                        }
                    }
                });
                bx += bw + frame.u(6.0f);
            }
        }
        if (over) {
            float size = frame.u(26.0f);
            frame.glyphButton(x + width - frame.u(10.0f) - size, y + frame.u(10.0f), size, "x", false, "hub:toast:x:" + System.identityHashCode(card), new Runnable(){

                @Override
                public void run() {
                    HubToasts.dismiss(card);
                }
            });
        }
        float barX = x + (frame.modern() ? frame.u(14.0f) : frame.u(3.0f));
        float barW = width - (frame.modern() ? frame.u(28.0f) : frame.u(6.0f));
        float barH = frame.modern() ? frame.u(3.0f) : frame.u(5.0f);
        float barY = y + height - (frame.modern() ? frame.u(6.0f) : frame.u(3.0f)) - barH;
        float segGap = frame.u(2.0f);
        float segW = (barW - segGap * 15.0f) / 16.0f;
        float left01 = 1.0f - Math.min(1.0f, (float)(now - card.at) / (float)card.ttl);
        int alive = (int)Math.ceil(left01 * 16.0f);
        for (int i = 0; i < alive; ++i) {
            frame.rect(barX + (float)i * (segW + segGap), barY, segW, barH, accent);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void dismiss(Card card) {
        List<Card> list = CARDS;
        synchronized (list) {
            if (card.goneAt == 0L) {
                card.goneAt = System.currentTimeMillis();
            }
        }
    }

    public static enum Kind {
        MESSAGE("msg", -9786903, "notify_messages"),
        ONLINE("online", -10566067, "notify_friends"),
        PLAY("play", -677320, "notify_friends"),
        STREAK("streak", -677320, "notify_friends"),
        PARTY("party", -30148, "notify_party"),
        CALL("call", -10566067, "notify_messages"),
        INFO("info", -7498852, null),
        ERROR("error", -38050, null);

        final String key;
        final int accent;
        final String option;

        private Kind(String key, int accent, String option) {
            this.key = key;
            this.accent = accent;
            this.option = option;
        }

        String label() {
            return Lang.tr("hub.toast." + this.key);
        }
    }

    static final class Card {
        final Kind kind;
        final String title;
        final String text;
        final String icon;
        final List<String> nicks;
        final long ttl;
        final Runnable open;
        final List<Action> actions;
        long at;
        long goneAt;

        Card(Kind kind, String title, String text, String icon, List<String> nicks, long ttl, Runnable open, List<Action> actions, long at) {
            this.kind = kind;
            this.title = title == null ? "" : title;
            this.text = text == null ? "" : text;
            this.icon = icon;
            this.nicks = nicks;
            this.ttl = ttl;
            this.open = open;
            this.actions = actions;
            this.at = at;
        }
    }

    public static final class Action {
        final String label;
        final boolean primary;
        final Runnable run;

        public Action(String label, boolean primary, Runnable run) {
            this.label = label == null ? "" : label;
            this.primary = primary;
            this.run = run;
        }
    }
}

