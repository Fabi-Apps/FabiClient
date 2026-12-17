/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudFeed;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.media.Lrc;
import net.millida.core.hud.media.LyricsSource;
import net.millida.core.hud.media.Media;
import net.millida.core.hud.media.MediaOrigin;
import net.millida.core.hud.media.MediaState;
import net.millida.core.hud.media.NoMedia;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;

final class HubMusicApp
extends HubApp {
    static final long SEND_MILLIS = 120L;
    static final long FOLLOW_PAUSE_MILLIS = 4000L;
    static final int SCROLL_STEP = 36;
    private boolean picking;
    private float seekFraction = -1.0f;
    private int volumeLevel = -1;
    private long volumeSentAt;
    private int lastVolume = 50;
    private float lyricsScroll;
    private float lyricsMax;
    private long scrolledAt;
    private float lyricsTop;
    private float lyricsBottom;
    private Lrc.Lyrics wrappedFor;
    private float wrappedWidth;
    private final List<String> rows = new ArrayList<String>();
    private final List<Integer> rowLine = new ArrayList<Integer>();

    HubMusicApp() {
        super("music", "hub.app.music", "h-music", -2537857, 330, 560);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return new int[]{hubWidth - 48 - 330, 200, 330, Math.max(320, hubHeight - 340)};
    }

    @Override
    void tick(long now) {
        if (this.volumeLevel >= 0 && now - this.volumeSentAt >= 120L) {
            Media.volume(this.volumeLevel);
            this.volumeLevel = -1;
            this.volumeSentAt = now;
        }
    }

    @Override
    void hidden() {
        this.picking = false;
        this.release();
    }

    @Override
    void closed() {
        this.hidden();
    }

    @Override
    void release() {
        if (this.seekFraction >= 0.0f) {
            Media.seek(this.seekFraction);
            this.seekFraction = -1.0f;
        }
        if (this.volumeLevel >= 0) {
            Media.volume(this.volumeLevel);
            this.volumeLevel = -1;
        }
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        MediaState state = Media.state();
        if (state == null) {
            this.picking = false;
            boolean linked = Media.source() != NoMedia.INSTANCE;
            frame.empty(x, y, width, height, "music", Lang.tr("hub.music.idle"), Lang.tr(linked ? "hub.music.idle_hint" : "hub.music.no_launcher"));
            return;
        }
        float cover = frame.u(72.0f);
        float cy = y;
        this.drawCover(frame, state, x, cy, cover);
        float tx = (float)x + cover + frame.u(12.0f);
        float tw = (float)width - cover - frame.u(12.0f);
        float titleSize = frame.u(16.0f);
        float artistSize = frame.u(13.0f);
        float block = titleSize * 1.3f + frame.u(4.0f) + artistSize * 1.3f;
        float ty = cy + (cover - block) / 2.0f;
        frame.bold(frame.fit(state.title, titleSize, true, tw), tx, ty, titleSize, -1183762);
        String artist = state.artist.isEmpty() ? Lang.tr("hub.music.no_artist") : state.artist;
        frame.text(frame.fit(artist, artistSize, false, tw), tx, ty + titleSize * 1.3f + frame.u(4.0f), artistSize, -2131890194);
        float sourceY = cy += cover + frame.u(12.0f);
        float sourceH = frame.u(44.0f);
        this.source(frame, state, x, sourceY, width, sourceH);
        cy += sourceH + frame.u(14.0f);
        cy = this.progress(frame, state, x, cy, width);
        cy = this.controls(frame, state, x, cy, width);
        frame.line(x, cy, width);
        frame.icon("book", x, cy += frame.u(12.0f), frame.u(14.0f), -2131890194);
        frame.text(Lang.tr("hub.music.lyrics"), (float)x + frame.u(20.0f), cy, frame.u(12.0f), -2131890194);
        this.lyrics(frame, state, x, cy += frame.u(24.0f), width, (float)(y + height) - cy);
        if (this.picking) {
            this.menu(frame, x, sourceY + sourceH + frame.u(4.0f), width);
        }
    }

    private void drawCover(HubFrame frame, MediaState state, float x, float y, float size) {
        if (state.hasCover()) {
            frame.theme.coverArt(frame.canvas, "media." + state.coverKey, state.cover, state.coverSize, state.coverSize, x, y, size);
            return;
        }
        frame.plate(x, y, size, size, -15790063);
        float icon = size * 0.5f;
        frame.icon("music", x + (size - icon) / 2.0f, y + (size - icon) / 2.0f, icon, this.colour());
    }

    private void source(final HubFrame frame, MediaState state, float x, float y, float w, float h) {
        boolean over = frame.over(x, y, w, h);
        float lit = frame.hover("hub:music:source", over || this.picking);
        frame.plate(x, y, w, h, MenuLook.mix(frame.modern() ? -15066339 : -14474201, frame.modern() ? -14671580 : -14013650, lit));
        float dot = frame.u(10.0f);
        Gfx.circle(frame.canvas, x + frame.u(14.0f) + dot / 2.0f, y + h / 2.0f, dot / 2.0f, state.playing ? MenuLook.ACCENT : -2131890194);
        float tx = x + frame.u(14.0f) + dot + frame.u(10.0f);
        float room = w - (tx - x) - frame.u(34.0f);
        String name = state.app.isEmpty() ? Lang.tr("hub.music.source_unknown") : state.app;
        frame.bold(frame.fit(name, frame.u(13.0f), true, room), tx, y + frame.u(6.0f), frame.u(13.0f), -1183762);
        frame.text(frame.fit(Lang.tr(state.playing ? "hub.music.playing" : "hub.music.paused"), frame.u(11.0f), false, room), tx, y + frame.u(6.0f) + frame.u(13.0f) * 1.3f, frame.u(11.0f), -2131890194);
        float chev = frame.u(14.0f);
        frame.icon(this.picking ? "chev-u" : "chev-d", x + w - frame.u(14.0f) - chev, y + (h - chev) / 2.0f, chev, -1460801554);
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
                if (Media.origins().isEmpty()) {
                    HubMusicApp.this.picking = false;
                    frame.say(Lang.tr("hub.music.one_source"));
                    return;
                }
                HubMusicApp.this.picking = !HubMusicApp.this.picking;
            }
        });
    }

    private void menu(HubFrame frame, float x, float y, float w) {
        List<MediaOrigin> origins = Media.origins();
        if (origins.isEmpty()) {
            this.picking = false;
            return;
        }
        float pad = frame.u(6.0f);
        float rowH = frame.u(40.0f);
        float head = frame.u(26.0f);
        float h = pad * 2.0f + head + rowH * (float)origins.size();
        frame.look.popup(frame.canvas, x, y, w, h);
        frame.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
            }
        });
        frame.text(Lang.tr("hub.music.sources"), x + frame.u(12.0f), y + pad + frame.u(6.0f), frame.u(11.0f), -2131890194);
        float ry = y + pad + head;
        for (final MediaOrigin origin : origins) {
            boolean over = frame.over(x + pad, ry, w - pad * 2.0f, rowH);
            frame.look.popupRow(frame.canvas, x + pad, ry, w - pad * 2.0f, rowH, false, frame.hover("hub:music:origin:" + origin.id, over));
            float dot = frame.u(8.0f);
            Gfx.circle(frame.canvas, x + pad + frame.u(10.0f) + dot / 2.0f, ry + rowH / 2.0f, dot / 2.0f, origin.playing ? MenuLook.ACCENT : -2131890194);
            float tx = x + pad + frame.u(10.0f) + dot + frame.u(10.0f);
            float room = w - pad * 2.0f - (tx - x - pad) - frame.u(30.0f);
            frame.bold(frame.fit(origin.name, frame.u(13.0f), true, room), tx, ry + frame.u(5.0f), frame.u(13.0f), -1183762);
            frame.text(Lang.tr(origin.playing ? "hub.music.playing" : "hub.music.paused"), tx, ry + frame.u(5.0f) + frame.u(13.0f) * 1.3f, frame.u(11.0f), -2131890194);
            if (origin.current) {
                float check = frame.u(14.0f);
                frame.icon("check", x + w - pad - frame.u(10.0f) - check, ry + (rowH - check) / 2.0f, check, MenuLook.ACCENT);
            }
            frame.hit(x + pad, ry, w - pad * 2.0f, rowH, new Runnable(){

                @Override
                public void run() {
                    HubMusicApp.this.picking = false;
                    if (!origin.current) {
                        Media.origin(origin.id);
                    }
                }
            });
            ry += rowH;
        }
    }

    private float progress(HubFrame frame, MediaState state, float x, float y, float w) {
        float fraction;
        float f = fraction = this.seekFraction >= 0.0f ? this.seekFraction : state.progress(frame.now);
        if (state.canSeek && frame.live) {
            frame.slider(x, y, w, fraction, "hub:music:seek", new HubFrame.Slide(){

                @Override
                public void to(float value) {
                    HubMusicApp.this.seekFraction = Math.max(0.0f, Math.min(1.0f, value));
                }
            });
        } else {
            float track = frame.u(6.0f);
            float ty = y + (frame.u(22.0f) - track) / 2.0f;
            frame.rect(x, ty, w, track, 0x24FFFFFF);
            frame.rect(x, ty, w * Math.max(0.0f, Math.min(1.0f, fraction)), track, MenuLook.ACCENT);
        }
        float ty = y + frame.u(22.0f) + frame.u(4.0f);
        long at = this.seekFraction >= 0.0f ? Math.round((double)this.seekFraction * (double)state.durationMillis) : state.position(frame.now);
        frame.text(HudFeed.clock(at), x, ty, frame.u(11.0f), -2131890194);
        if (state.durationMillis > 0L) {
            String total = HudFeed.clock(state.durationMillis);
            frame.text(total, x + w - frame.width(total, frame.u(11.0f), false), ty, frame.u(11.0f), -2131890194);
        }
        return ty + frame.u(11.0f) * 1.3f + frame.u(10.0f);
    }

    private float controls(HubFrame frame, MediaState state, float x, float y, float w) {
        int volume;
        float size = frame.u(34.0f);
        frame.iconButton(x, y, size, "skip-back", "hub:music:prev", new Runnable(){

            @Override
            public void run() {
                Media.previous();
            }
        });
        float px = x + size + frame.u(6.0f);
        boolean over = frame.over(px, y, size, size);
        frame.look.plate(frame.canvas, px, y, size, size, MenuLook.Kind.GREEN, frame.hover("hub:music:play", over), false);
        float glyph = frame.u(18.0f);
        frame.icon(state.playing ? "pause" : "play", px + (size - glyph) / 2.0f, y + (size - glyph) / 2.0f, glyph, MenuLook.ON_ACCENT);
        frame.hit(px, y, size, size, new Runnable(){

            @Override
            public void run() {
                Media.toggle();
            }
        });
        frame.iconButton(px + size + frame.u(6.0f), y, size, "skip-fwd", "hub:music:next", new Runnable(){

            @Override
            public void run() {
                Media.next();
            }
        });
        float vx = x + size * 3.0f + frame.u(6.0f) * 2.0f + frame.u(12.0f);
        float vw = x + w - vx;
        int n = volume = this.volumeLevel >= 0 ? this.volumeLevel : Media.volume();
        if (volume < 0) {
            String hint = Lang.tr("hub.music.volume_player");
            frame.text(frame.fit(hint, frame.u(11.0f), false, vw), vx, y + (size - frame.u(11.0f) * 1.2f) / 2.0f, frame.u(11.0f), -2131890194);
            return y + size + frame.u(14.0f);
        }
        float mute = frame.u(28.0f);
        frame.glyphButton(vx, y + (size - mute) / 2.0f, mute, volume == 0 ? "mute" : "volume", false, "hub:music:mute", new Runnable(){

            @Override
            public void run() {
                if (volume > 0) {
                    HubMusicApp.this.lastVolume = volume;
                    Media.volume(0);
                } else {
                    Media.volume(HubMusicApp.this.lastVolume > 0 ? HubMusicApp.this.lastVolume : 50);
                }
            }
        });
        String label = volume + "%";
        float labelW = frame.width("100%", frame.u(11.0f), true);
        float sx = vx + mute + frame.u(4.0f);
        float sw = Math.max(frame.u(24.0f), x + w - sx - labelW - frame.u(6.0f));
        frame.slider(sx, y + (size - frame.u(22.0f)) / 2.0f, sw, (float)volume / 100.0f, "hub:music:volume", new HubFrame.Slide(){

            @Override
            public void to(float value) {
                HubMusicApp.this.volumeLevel = Math.round(Math.max(0.0f, Math.min(1.0f, value)) * 100.0f);
            }
        });
        frame.bold(label, x + w - frame.width(label, frame.u(11.0f), true), y + (size - frame.u(11.0f) * 1.2f) / 2.0f, frame.u(11.0f), -1460801554);
        return y + size + frame.u(14.0f);
    }

    private void lyrics(HubFrame frame, final MediaState state, float x, float y, float w, float h) {
        this.lyricsTop = y;
        this.lyricsBottom = y + h;
        if (h < frame.u(20.0f)) {
            return;
        }
        Lrc.Lyrics found = LyricsSource.client().lookup(state);
        if (found == null) {
            this.wrappedFor = null;
            String note = Lang.tr(LyricsSource.client().pending(state) ? "hud.island.lyrics_loading" : "hud.island.lyrics_none");
            frame.text(frame.fit(note, frame.u(13.0f), false, w), x, y + frame.u(4.0f), frame.u(13.0f), -2131890194);
            return;
        }
        float size = frame.u(14.0f);
        float line = size * 1.45f;
        this.wrap(frame, found, size, w);
        int active = found.synced ? Lrc.active(found.lines, state.position(frame.now)) : -1;
        float total = (float)this.rows.size() * line;
        this.lyricsMax = Math.max(0.0f, total - h);
        if (frame.now - this.scrolledAt > 4000L) {
            float target = 0.0f;
            if (found.synced && active >= 0) {
                int first = this.rowLine.indexOf(active);
                target = first < 0 ? 0.0f : (float)first * line - h / 3.0f;
            } else if (!found.synced) {
                target = this.lyricsMax * state.progress(frame.now);
            }
            float goal = Math.max(0.0f, Math.min(this.lyricsMax, target));
            this.lyricsScroll += (goal - this.lyricsScroll) * 0.18f;
        }
        this.lyricsScroll = Math.max(0.0f, Math.min(this.lyricsMax, this.lyricsScroll));
        HubFrame inside = frame.within(x, y, w, h);
        frame.canvas.clip(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h));
        for (int r = 0; r < this.rows.size(); ++r) {
            int ink;
            boolean current;
            float ry = y + (float)r * line - this.lyricsScroll;
            if (ry + line < y || ry > y + h) continue;
            int index = this.rowLine.get(r);
            String text = this.rows.get(r);
            boolean bl = current = index == active;
            int n = !found.synced ? -1460801554 : (current ? -1183762 : (ink = index < active ? -2131890194 : -1460801554));
            if (text.isEmpty()) {
                text = "...";
            }
            if (current) {
                inside.bold(text, x, ry, size, ink);
            } else {
                inside.text(text, x, ry, size, ink);
            }
            final Lrc.Line target = found.lines.get(index);
            if (!found.synced || !state.canSeek || state.durationMillis <= 0L) continue;
            inside.hit(x, ry, w, line, new Runnable(){

                @Override
                public void run() {
                    HubMusicApp.this.scrolledAt = 0L;
                    Media.seek((float)target.at / (float)state.durationMillis);
                }
            });
        }
        frame.canvas.unclip();
    }

    private void wrap(HubFrame frame, Lrc.Lyrics found, float size, float width) {
        if (found == this.wrappedFor && Math.abs(width - this.wrappedWidth) < 0.5f) {
            return;
        }
        this.wrappedFor = found;
        this.wrappedWidth = width;
        this.rows.clear();
        this.rowLine.clear();
        for (int i = 0; i < found.lines.size(); ++i) {
            for (String row : frame.wrap(found.lines.get((int)i).text, size, false, width)) {
                this.rows.add(row);
                this.rowLine.add(i);
            }
        }
    }

    @Override
    boolean click(int x, int y, int button) {
        this.picking = false;
        return true;
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        if ((float)y < this.lyricsTop || (float)y > this.lyricsBottom || this.lyricsMax <= 0.0f) {
            return false;
        }
        this.lyricsScroll = Math.max(0.0f, Math.min(this.lyricsMax, this.lyricsScroll + (float)(amount > 0.0 ? -36 : 36)));
        this.scrolledAt = System.currentTimeMillis();
        return true;
    }

    @Override
    boolean pinnable() {
        return true;
    }
}

