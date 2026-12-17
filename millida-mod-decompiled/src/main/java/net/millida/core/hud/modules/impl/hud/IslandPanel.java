/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import net.millida.core.combat.ServerEvents;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.media.Lrc;
import net.millida.core.hud.media.LyricsSource;
import net.millida.core.hud.media.Media;
import net.millida.core.hud.media.MediaState;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.hud.Island;
import net.millida.core.i18n.Lang;
import net.millida.core.party.PartyCodec;
import net.millida.core.party.PartyFeed;
import net.millida.core.voice.VoiceHooks;

final class IslandPanel {
    static final int WIDTH = 300;
    static final int HEIGHT = 176;
    static final int MIN_WIDTH = 184;
    static final float PAD = 8.0f;
    static final float TAB_Y = 6.0f;
    static final float TAB_HEIGHT = 14.0f;
    static final float TAB_TEXT = 7.0f;
    static final float TAB_PAD = 6.0f;
    static final float TAB_GAP = 2.0f;
    static final float BODY_Y = 26.0f;
    static final float BODY_BOTTOM = 170.0f;
    static final float COLUMN = 84.0f;
    static final float TITLE_Y = 113.0f;
    static final float ARTIST_Y = 123.0f;
    static final float SEEK_Y = 134.0f;
    static final float SEEK_HEIGHT = 3.0f;
    static final float TIMES_Y = 140.0f;
    static final float CONTROL_Y = 158.0f;
    static final float CONTROL_GAP = 24.0f;
    static final float CONTROL_SIZE = 14.0f;
    static final float CONTROL_ICON = 8.0f;
    static final float LYRICS_GAP = 12.0f;
    static final float LYRIC_SIZE = 8.0f;
    static final float LYRIC_ROW = 11.0f;
    static final float LYRIC_ANCHOR = 36.0f;
    static final float LYRIC_EDGE = 14.0f;
    static final float LYRIC_SPILL = 6.6000004f;
    static final float SCROLL_MILLIS = 120.0f;
    static final int MAX_ROWS = 800;
    static final float ROW_HEIGHT = 22.0f;
    static final float ROW_GAP = 3.0f;
    static final int ROWS = 5;
    static final float ROW_HEAD = 16.0f;
    static final float HEALTH_WIDTH = 40.0f;
    static final long SOON_MILLIS = 120000L;
    private static final Comparator<ServerEvents.Event> BY_START = new Comparator<ServerEvents.Event>(){

        @Override
        public int compare(ServerEvents.Event a, ServerEvents.Event b) {
            return a.startsAt < b.startsAt ? -1 : (a.startsAt > b.startsAt ? 1 : 0);
        }
    };
    private final Island island;
    private volatile Tab selected = Tab.MUSIC;
    private Lrc.Lyrics wrappedFor;
    private Object wrappedTheme;
    private float wrappedWidth;
    private final List<String> rows = new ArrayList<String>();
    private final List<Integer> rowLine = new ArrayList<Integer>();
    private int[] firstRow = new int[0];
    private Lrc.Lyrics scrollFor;
    private float scroll;
    private long scrolledAt = -1L;

    IslandPanel(Island island) {
        this.island = island;
    }

    List<Tab> tabs(HudContext context) {
        ArrayList<Tab> out = new ArrayList<Tab>();
        if (((Boolean)this.island.tabMusic.get(context)).booleanValue()) {
            out.add(Tab.MUSIC);
        }
        if (((Boolean)this.island.tabNotices.get(context)).booleanValue()) {
            out.add(Tab.NOTICES);
        }
        if (((Boolean)this.island.tabParty.get(context)).booleanValue() && Island.partyFeed() != null) {
            out.add(Tab.PARTY);
        }
        if (((Boolean)this.island.tabEvents.get(context)).booleanValue() && !ServerEvents.list().isEmpty()) {
            out.add(Tab.EVENTS);
        }
        return out;
    }

    boolean hasTabs(HudContext context) {
        return !this.tabs(context).isEmpty();
    }

    static Tab current(List<Tab> tabs, Tab wanted) {
        if (tabs.isEmpty()) {
            return null;
        }
        return tabs.contains((Object)wanted) ? wanted : tabs.get(0);
    }

    Lrc.Lyrics lyricsFor(HudContext context, MediaState state) {
        if (state == null || !((Boolean)this.island.lyrics.get(context)).booleanValue()) {
            return null;
        }
        return LyricsSource.client().lookup(state);
    }

    int[] size(HudContext context) {
        List<Tab> tabs = this.tabs(context);
        Tab tab = IslandPanel.current(tabs, this.selected);
        if (!(tab != Tab.MUSIC || Media.state() != null && ((Boolean)this.island.lyrics.get(context)).booleanValue())) {
            return new int[]{Math.max(184, Math.round(this.tabsWidth(context, tabs) + 16.0f)), 176};
        }
        return new int[]{300, 176};
    }

    private float tabWidth(HudContext context, Tab tab) {
        float width = Plates.labelWidth(context, Lang.tr(tab.key), 7.0f, true) + 12.0f;
        int badge = this.badge(tab);
        return badge > 0 ? width + IslandPanel.badgeWidth(context, badge) + 3.0f : width;
    }

    private float tabsWidth(HudContext context, List<Tab> tabs) {
        float width = 0.0f;
        for (Tab tab : tabs) {
            width += this.tabWidth(context, tab) + 2.0f;
        }
        return Math.max(0.0f, width - 2.0f);
    }

    private int badge(Tab tab) {
        return tab == Tab.NOTICES ? this.island.pendingInvites().size() : 0;
    }

    private static float badgeWidth(HudContext context, int count) {
        return Plates.labelWidth(context, String.valueOf(count), 6.0f, true) + 5.0f;
    }

    void draw(HudContext context, int width) {
        List<Tab> tabs = this.tabs(context);
        Tab tab = IslandPanel.current(tabs, this.selected);
        if (tab == null) {
            return;
        }
        float x = 8.0f;
        for (Tab each : tabs) {
            boolean hover;
            float tabWidth = this.tabWidth(context, each);
            boolean on = each == tab;
            boolean bl = hover = !on && this.island.hovering(context, x, 6.0f, tabWidth, 14.0f);
            if (on) {
                this.island.shape(context, x, 6.0f, tabWidth, 14.0f, context.theme.textColor() & 0xFFFFFF | 0x17000000);
            }
            String text = Lang.tr(each.key);
            this.island.label(context, text, x + 6.0f, 8.799999f, 7.0f, true, on || hover ? context.style.textColor : Plates.muted(context));
            int count = this.badge(each);
            if (count > 0) {
                float badgeX = x + 6.0f + Plates.labelWidth(context, text, 7.0f, true) + 3.0f;
                float badgeWidth = IslandPanel.badgeWidth(context, count);
                this.island.shape(context, badgeX, 9.0f, badgeWidth, 8.0f, context.theme.accentColor() | 0xFF000000);
                this.island.label(context, String.valueOf(count), badgeX + 2.5f, 9.4f, 6.0f, true, context.theme.onAccentColor());
            }
            this.island.hit(x, 6.0f, tabWidth, 14.0f, (px, py) -> {
                this.selected = each;
            });
            x += tabWidth + 2.0f;
        }
        switch (tab.ordinal()) {
            case 1: {
                this.notices(context, width);
                break;
            }
            case 2: {
                this.party(context, width);
                break;
            }
            case 3: {
                this.events(context, width);
                break;
            }
            default: {
                this.music(context, width);
            }
        }
    }

    private void centred(HudContext context, int width, String text, float y) {
        String shown = Plates.fit(context, text, 7.0f, false, (float)width - 16.0f);
        this.island.label(context, shown, ((float)width - Plates.labelWidth(context, shown, 7.0f, false)) / 2.0f, y, 7.0f, false, Plates.muted(context));
    }

    private void music(HudContext context, int width) {
        MediaState state = Media.state();
        if (state == null) {
            this.centred(context, width, Lang.tr("hud.island.nothing_playing"), 94.0f);
            return;
        }
        Lrc.Lyrics found = this.lyricsFor(context, state);
        boolean lyricsShown = (Boolean)this.island.lyrics.get(context);
        float left = lyricsShown ? 8.0f : ((float)width - 84.0f) / 2.0f;
        this.island.cover(context, state, left, 26.0f, 84.0f);
        this.island.label(context, Plates.fit(context, state.title, 8.0f, true, 84.0f), left, 113.0f, 8.0f, true, context.style.textColor);
        this.island.label(context, Plates.fit(context, state.artist, 7.0f, false, 84.0f), left, 123.0f, 7.0f, false, Plates.muted(context));
        long position = state.position(context.now);
        boolean overBar = state.canSeek && this.island.hovering(context, left - 2.0f, 130.0f, 88.0f, 10.0f);
        Gfx.pushAlpha(this.island.strength());
        context.theme.seekBar(context.canvas, left, 134.0f, 84.0f, 3.0f, state.progress(context.now), overBar);
        Gfx.popAlpha();
        if (state.canSeek) {
            this.island.hit(left - 2.0f, 130.0f, 88.0f, 10.0f, (px, py) -> Media.seek(Island.clamp((px - 2.0f) / 84.0f)));
        }
        String elapsed = HudFeed.clock(position);
        String remaining = Island.remaining(state, position);
        this.island.label(context, elapsed, left, 140.0f, 6.0f, false, Plates.muted(context));
        this.island.label(context, remaining, left + 84.0f - Plates.labelWidth(context, remaining, 6.0f, false), 140.0f, 6.0f, false, Plates.muted(context));
        int[] icons = new int[]{57699, state.playing ? 57650 : 57664, 57700};
        for (int i = 0; i < icons.length; ++i) {
            int index = i;
            float centre = left + 42.0f + (float)(i - 1) * 24.0f;
            float buttonX = centre - 7.0f;
            float buttonY = 151.0f;
            boolean main = i == 1;
            boolean hover = this.island.hovering(context, buttonX, buttonY, 14.0f, 14.0f);
            Gfx.pushAlpha(this.island.strength());
            context.theme.islandButton(context.canvas, buttonX, buttonY, 14.0f, main, hover, 0.0f);
            Gfx.popAlpha();
            this.island.icon(context, icons[i], centre - 4.0f, 154.0f, 8.0f, main ? context.theme.onAccentColor() : context.style.textColor);
            this.island.hit(buttonX, buttonY, 14.0f, 14.0f, (px, py) -> IslandPanel.control(index));
        }
        float lyricsX = 104.0f;
        if (found != null) {
            this.lyrics(context, state, found, lyricsX, (float)width - lyricsX - 8.0f);
        } else if (lyricsShown) {
            String note = Lang.tr(LyricsSource.client().pending(state) ? "hud.island.lyrics_loading" : "hud.island.lyrics_none");
            float room = (float)width - lyricsX - 8.0f;
            String shown = Plates.fit(context, note, 7.0f, false, room);
            this.island.label(context, shown, lyricsX + (room - Plates.labelWidth(context, shown, 7.0f, false)) / 2.0f, 94.0f, 7.0f, false, Plates.muted(context));
        }
    }

    private static void control(int index) {
        if (index == 0) {
            Media.previous();
        } else if (index == 1) {
            Media.toggle();
        } else {
            Media.next();
        }
    }

    static float lyricTarget(Lrc.Lyrics found, int[] firstRows, int rowCount, int active, float progress) {
        float total = (float)rowCount * 11.0f;
        float view = 144.0f;
        float target = found.synced ? (active < 0 || active >= firstRows.length ? 0.0f : (float)firstRows[active] * 11.0f - 36.0f) : Math.max(0.0f, total - view) * Island.clamp(progress);
        return Math.max(0.0f, Math.min(target, Math.max(0.0f, total - 11.0f)));
    }

    private void lyrics(HudContext context, MediaState state, Lrc.Lyrics found, float x, float width) {
        this.wrap(context, found, width);
        int active = found.synced ? Lrc.active(found.lines, state.position(context.now)) : -1;
        this.follow(context, found, IslandPanel.lyricTarget(found, this.firstRow, this.rows.size(), active, state.progress(context.now)));
        float shift = context.theme.roundedCorners() ? this.scroll : (float)Math.round(this.scroll);
        for (int r = 0; r < this.rows.size(); ++r) {
            float y = 26.0f + (float)r * 11.0f - shift;
            float fade = IslandPanel.visibility(y);
            if (fade <= 0.02f) continue;
            int line = this.rowLine.get(r);
            int color = !found.synced ? Plates.alpha(context.style.textColor, 0.8f) : (line == active ? context.style.textColor : (line < active ? Plates.alpha(context.theme.mutedColor(), 0.45f) : context.theme.mutedColor()));
            color = Plates.alpha(color, fade);
            String text = this.rows.get(r);
            if (text == null) {
                this.gap(context, x, y, color, line == active);
                continue;
            }
            this.island.label(context, text, x, y + 1.0f, 8.0f, true, color);
        }
    }

    static float visibility(float y) {
        float top = y >= 26.0f ? 1.0f : Island.clamp(1.0f + (y - 26.0f) / 6.6000004f);
        float bottomEdge = y + 11.0f;
        float bottom = bottomEdge <= 170.0f ? 1.0f : Island.clamp(1.0f - (bottomEdge - 170.0f) / 6.6000004f);
        float distance = Math.min(y - 26.0f, 170.0f - bottomEdge);
        float soft = 0.55f + 0.45f * Island.clamp(distance / 14.0f);
        return top * bottom * soft;
    }

    private void gap(HudContext context, float x, float y, int color, boolean active) {
        for (int i = 0; i < 3; ++i) {
            float pulse = active ? 0.3f + 0.7f * Math.abs((float)Math.sin((double)context.now / 400.0 + (double)i * 0.7)) : 1.0f;
            Gfx.rect(context.canvas, x + (float)i * 4.0f, y + 4.0f, 2.0f, 2.0f, this.island.ink(Plates.alpha(color, pulse)));
        }
    }

    private void follow(HudContext context, Lrc.Lyrics found, float target) {
        long elapsed = this.scrolledAt < 0L ? -1L : context.now - this.scrolledAt;
        this.scrolledAt = context.now;
        if (this.scrollFor != found || elapsed < 0L || elapsed > 1000L) {
            this.scrollFor = found;
            this.scroll = target;
            return;
        }
        float k = 1.0f - (float)Math.exp((float)(-elapsed) / 120.0f);
        this.scroll += (target - this.scroll) * k;
        if (Math.abs(target - this.scroll) < 0.05f) {
            this.scroll = target;
        }
    }

    private void wrap(HudContext context, Lrc.Lyrics found, float width) {
        if (this.wrappedFor == found && this.wrappedTheme == context.theme && this.wrappedWidth == width) {
            return;
        }
        this.wrappedFor = found;
        this.wrappedTheme = context.theme;
        this.wrappedWidth = width;
        this.rows.clear();
        this.rowLine.clear();
        this.firstRow = new int[found.lines.size()];
        for (int i = 0; i < found.lines.size(); ++i) {
            this.firstRow[i] = this.rows.size();
            Lrc.Line line = found.lines.get(i);
            if (this.rows.size() >= 800) continue;
            if (line.gap()) {
                this.addRow(null, i);
                continue;
            }
            StringBuilder current = new StringBuilder();
            for (String word : line.text.split(" ")) {
                String joined;
                String string = joined = current.length() == 0 ? word : current + " " + word;
                if (current.length() > 0 && Plates.labelWidth(context, joined, 8.0f, true) > width) {
                    this.addRow(Plates.fit(context, current.toString(), 8.0f, true, width), i);
                    current.setLength(0);
                    current.append(word);
                    continue;
                }
                current.setLength(0);
                current.append(joined);
            }
            if (current.length() <= 0) continue;
            this.addRow(Plates.fit(context, current.toString(), 8.0f, true, width), i);
        }
    }

    private void addRow(String text, int line) {
        this.rows.add(text);
        this.rowLine.add(line);
    }

    private void rowBack(HudContext context, int width, float y) {
        this.island.shape(context, 8.0f, y, (float)width - 16.0f, 22.0f, context.theme.textColor() & 0xFFFFFF | 0xD000000);
    }

    private void rowText(HudContext context, String title, String detail, float x, float y, float room) {
        this.island.label(context, Plates.fit(context, title, 7.0f, true, room), x, y + 4.0f, 7.0f, true, context.style.textColor);
        if (!detail.isEmpty()) {
            this.island.label(context, Plates.fit(context, detail, 6.5f, false, room), x, y + 13.0f, 6.5f, false, Plates.muted(context));
        }
    }

    private void notices(HudContext context, int width) {
        List<PartyCodec.Invite> invites = this.island.pendingInvites();
        List<HudFeed.Notice> history = context.hud.feed().history();
        if (invites.isEmpty() && history.isEmpty()) {
            this.centred(context, width, Lang.tr("hud.island.no_notices"), 94.0f);
            return;
        }
        float y = 26.0f;
        int row = 0;
        float textX = 34.0f;
        for (PartyCodec.Invite each : invites) {
            if (row >= 5) {
                return;
            }
            this.rowBack(context, width, y);
            this.island.head(context, Island.nick(each), 12.0f, y + 3.0f, 16.0f);
            String decline = Lang.tr("hud.island.decline");
            String accept = Lang.tr("hud.island.accept");
            float chipY = y + 4.5f;
            float declineX = (float)width - 8.0f - 4.0f - this.island.chipWidth(context, decline);
            float acceptX = declineX - 4.0f - this.island.chipWidth(context, accept);
            this.island.chip(context, accept, acceptX, chipY, true, (px, py) -> this.island.answer(each, true));
            this.island.chip(context, decline, declineX, chipY, false, (px, py) -> this.island.answer(each, false));
            this.rowText(context, Island.nick(each), Lang.tr("hud.island.invite_sub"), textX, y, acceptX - textX - 6.0f);
            y += 25.0f;
            ++row;
        }
        for (HudFeed.Notice notice : history) {
            if (row >= 5) {
                return;
            }
            this.rowBack(context, width, y);
            int tone = notice.positive ? context.theme.accentColor() | 0xFF000000 : -38050;
            float tileY = y + 3.0f;
            this.island.tile(context, 12.0f, tileY, 16.0f, Plates.alpha(tone, 0.22f));
            this.island.icon(context, notice.icon, 16.0f, tileY + 4.0f, 8.0f, tone);
            String ago = IslandPanel.ago(context.now - notice.shownAt);
            float agoWidth = Plates.labelWidth(context, ago, 6.5f, false);
            this.island.label(context, ago, (float)width - 8.0f - 6.0f - agoWidth, y + 7.1f, 6.5f, false, Plates.muted(context));
            this.rowText(context, notice.title, notice.detail, textX, y, (float)width - 8.0f - 6.0f - agoWidth - 6.0f - textX);
            y += 25.0f;
            ++row;
        }
    }

    static String ago(long millis) {
        long minutes = Math.max(0L, millis) / 60000L;
        if (minutes < 1L) {
            return Lang.tr("hud.island.ago_now");
        }
        if (minutes < 60L) {
            return Lang.tr("hud.island.ago_minutes", minutes);
        }
        return Lang.tr("hud.island.ago_hours", minutes / 60L);
    }

    private void party(HudContext context, int width) {
        PartyFeed feed = Island.partyFeed();
        if (feed == null) {
            return;
        }
        PartyCodec.Party party = feed.party();
        if (party == null) {
            float y = 84.0f;
            this.centred(context, width, Lang.tr("hud.island.no_party"), y);
            String create = Lang.tr("hud.island.party_create");
            this.island.chip(context, create, ((float)width - this.island.chipWidth(context, create)) / 2.0f, y + 14.0f, true, (px, py) -> feed.create(null, Island.failures()));
            return;
        }
        String me = feed.me();
        List<String> speakers = VoiceHooks.partySpeakers();
        float y = 26.0f;
        int row = 0;
        float micX = (float)width - 8.0f - 4.0f - 14.0f;
        float barX = micX - 6.0f - 40.0f;
        float textX = 34.0f;
        for (PartyCodec.Member member : party.members) {
            boolean speaking;
            float maxHealth;
            float health;
            String detail;
            PartyCodec.Share share;
            if (row >= 5) break;
            boolean self = member.userId.equals(me);
            this.rowBack(context, width, y);
            this.island.head(context, member.nickname, 12.0f, y + 3.0f, 16.0f);
            String name = Plates.fit(context, member.nickname, 7.0f, true, barX - textX - 18.0f);
            this.island.label(context, name, textX, y + 4.0f, 7.0f, true, context.style.textColor);
            if (member.leader) {
                this.island.icon(context, 57814, textX + Plates.labelWidth(context, name, 7.0f, true) + 3.0f, y + 4.5f, 7.0f, context.theme.accentColor() | 0xFF000000);
            }
            PartyCodec.Share share2 = share = self ? null : feed.share(member.userId);
            String string = self ? Lang.tr("hud.island.you") : (detail = share != null && share.server != null ? share.server : "");
            if (!detail.isEmpty()) {
                this.island.label(context, Plates.fit(context, detail, 6.5f, false, barX - textX - 6.0f), textX, y + 13.0f, 6.5f, false, Plates.muted(context));
            }
            float f = self ? context.game.health : (health = share != null ? share.health : -1.0f);
            float f2 = self ? context.game.maxHealth : (maxHealth = share != null ? share.maxHealth : -1.0f);
            if (health >= 0.0f && maxHealth > 0.0f) {
                this.health(context, barX, y + 9.5f, health / maxHealth);
            }
            boolean bl = speaking = self ? VoiceHooks.isTalking() : IslandPanel.contains(speakers, member.nickname);
            if (speaking) {
                this.island.bars(context, micX, y + 11.0f, 8.0f);
            } else {
                boolean muted = self && VoiceHooks.isMicMuted();
                this.island.icon(context, 57628, micX + 3.0f, y + 7.0f, 8.0f, muted ? Plates.alpha(context.theme.mutedColor(), 0.35f) : Plates.muted(context));
            }
            y += 25.0f;
            ++row;
        }
        String leave = Lang.tr("hud.island.party_leave");
        this.island.chip(context, leave, (float)width - 8.0f - this.island.chipWidth(context, leave), 157.0f, false, (px, py) -> feed.leave(Island.failures()));
    }

    private void health(HudContext context, float x, float y, float fraction) {
        float f = Island.clamp(fraction);
        Gfx.rect(context.canvas, x, y, 40.0f, 3.0f, this.island.ink(Plates.alpha(context.theme.mutedColor(), 0.3f)));
        int color = f < 0.3f ? -38050 : context.theme.accentColor() | 0xFF000000;
        Gfx.rect(context.canvas, x, y, 40.0f * f, 3.0f, this.island.ink(color));
    }

    static boolean contains(List<String> names, String nick) {
        if (nick == null) {
            return false;
        }
        for (String name : names) {
            if (name == null || !name.trim().equalsIgnoreCase(nick.trim())) continue;
            return true;
        }
        return false;
    }

    private void events(HudContext context, int width) {
        ArrayList<ServerEvents.Event> list = new ArrayList<ServerEvents.Event>(ServerEvents.list());
        Collections.sort(list, BY_START);
        float y = 26.0f;
        int row = 0;
        float textX = 34.0f;
        for (ServerEvents.Event each : list) {
            if (row >= 5) {
                return;
            }
            this.rowBack(context, width, y);
            this.island.eventIcon(context, each.icon, 12.0f, y + 3.0f);
            float right = (float)width - 8.0f - 4.0f;
            long left = each.startsAt - context.now;
            if (Island.joinCommand(each) != null) {
                boolean armed = this.island.joinArmed(each);
                String text = this.island.joinLabel(each);
                this.island.chip(context, text, right -= this.island.chipWidth(context, text), y + 4.5f, !armed && left < 120000L, armed ? null : (px, py) -> this.island.armJoin(each));
                right -= 6.0f;
            }
            String when = left > 0L ? HudFeed.clock(left + 999L) : Lang.tr("hud.island.started");
            float whenWidth = Plates.labelWidth(context, when, 6.5f, false);
            this.island.label(context, when, right - whenWidth, y + 7.1f, 6.5f, false, Plates.muted(context));
            this.rowText(context, each.name, each.place, textX, y, right - whenWidth - 6.0f - textX);
            y += 25.0f;
            ++row;
        }
    }

    static enum Tab {
        MUSIC("hud.island.tab.music"),
        NOTICES("hud.island.tab.notices"),
        PARTY("hud.island.tab.party"),
        EVENTS("hud.island.tab.events");

        final String key;

        private Tab(String key) {
            this.key = key;
        }
    }
}

