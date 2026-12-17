/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Calendar;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.music.Cover;
import net.millida.core.music.Music;
import net.millida.core.music.MusicCatalog;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.MusicSeason;
import net.millida.core.music.MusicText;
import net.millida.core.music.Station;
import net.millida.core.music.Track;

final class MusicView {
    private static final float LEFT = 48.0f;
    private static final float STATIONS_W = 340.0f;
    private static final float TOP = 128.0f;
    private static final float CARD_H = 72.0f;
    private static final float ROW_H = 48.0f;
    private static final float PLATE_H = 268.0f;
    private static final float COVER = 168.0f;
    private final MenuApp app;
    private boolean holdVolume;
    private float sliderX;
    private float sliderW;
    private float sliderY;
    private float scroll;
    private float listHeight;
    private String browsing = "";

    MusicView(MenuApp app) {
        this.app = app;
    }

    void opened() {
        MusicText.language(this.app.prefs.languageId());
        MusicPlayer player = Music.player();
        this.scroll = 0.0f;
        Music.reload();
        if (player != null && player.station() == null && this.festive()) {
            player.select(player.catalog().station("ny"));
        }
        if (player != null && player.station() != null) {
            this.browsing = player.station().id;
        } else if (player != null && !player.catalog().stations().isEmpty()) {
            Station first = player.catalog().station(this.festive() ? "ny" : "");
            this.browsing = first != null ? first.id : player.catalog().stations().get((int)0).id;
        }
    }

    private boolean festive() {
        return MusicSeason.festive(this.app.prefs.background(), Calendar.getInstance());
    }

    boolean press(float x, float y) {
        if (this.sliderW > 0.0f && x >= this.sliderX - 6.0f && x <= this.sliderX + this.sliderW + 6.0f && y >= this.sliderY - 14.0f && y <= this.sliderY + 22.0f) {
            this.holdVolume = true;
            this.setVolume(x);
            return true;
        }
        return false;
    }

    boolean drag(float x) {
        if (!this.holdVolume) {
            return false;
        }
        this.setVolume(x);
        return true;
    }

    void release() {
        if (this.holdVolume) {
            this.holdVolume = false;
            MusicPlayer player = Music.player();
            if (player != null) {
                player.prefs().save();
            }
        }
    }

    boolean scroll(float amount) {
        this.scroll = Math.max(0.0f, Math.min(Math.max(0.0f, this.listHeight), this.scroll - amount * 40.0f));
        return true;
    }

    private void setVolume(float x) {
        MusicPlayer player = Music.player();
        if (player != null && this.sliderW > 0.0f) {
            player.prefs().volume(Math.round((x - this.sliderX) / this.sliderW * 100.0f));
        }
    }

    void render(Ds d) {
        Hits hits = this.app.hits;
        float w = d.width;
        Kit.button(d, hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                MusicView.this.app.back();
            }
        });
        float titleWidth = d.textMid(MusicText.t("title"), 120.0f, 76.0f, Ds.BOLD, 28.0f, -527894);
        d.plate(120.0f + titleWidth + 16.0f, 66.0f, 34.0f, 20.0f, 4.0f, 0x26FFFFFF, 0, 0.0f, 0, 0.0f, 0, 0.0f);
        d.textMidCentered("Esc", 120.0f + titleWidth + 33.0f, 76.0f, Ds.BOLD, 12.0f, -527894);
        MusicPlayer player = Music.player();
        if (player == null) {
            this.message(d, MusicText.t("unavailable"));
            return;
        }
        MusicCatalog catalog = player.catalog();
        if (catalog.stations().isEmpty()) {
            if (Music.catalog() == Music.Catalog.FAILED) {
                this.failed(d);
            } else {
                this.skeleton(d, w);
            }
            return;
        }
        Station shown = catalog.station(this.browsing);
        if (shown == null) {
            shown = catalog.stations().get(0);
            this.browsing = shown.id;
        }
        this.stations(d, player, catalog);
        float x0 = 412.0f;
        float pw = w - 48.0f - x0;
        this.nowPlaying(d, player, shown, x0, pw);
        this.tracks(d, player, shown, x0, 412.0f, pw);
    }

    private void message(Ds d, String text) {
        float w = d.measure(text, Ds.BOLD, 17.0f) + 64.0f;
        float x = (d.width - w) / 2.0f;
        d.plate(x, 248.0f, w, 72.0f, 10.0f, -652863720, 1207952584, 2.0f, 0, 0.0f, 0, 0.0f);
        d.textMidCentered(text, d.width / 2.0f, 284.0f, Ds.BOLD, 17.0f, -1711803926);
    }

    private void failed(Ds d) {
        this.message(d, MusicText.t("offline"));
        Kit.button(d, this.app.hits, d.width / 2.0f - 80.0f, 336.0f, 160.0f, 44.0f, MusicText.t("retry"), null, Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                Music.reload();
            }
        });
    }

    private void skeleton(Ds d, float w) {
        float pulse = 0.55f + 0.2f * (float)Math.sin((double)System.nanoTime() / 4.0E8);
        Gfx.pushAlpha(pulse);
        for (int i = 0; i < 4; ++i) {
            d.plate(48.0f, 156.0f + (float)i * 84.0f, 340.0f, 72.0f, 5.0f, -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        }
        float x0 = 412.0f;
        d.plate(x0, 128.0f, w - 48.0f - x0, 268.0f, 10.0f, -1290397928, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        Gfx.popAlpha();
    }

    private void stations(Ds d, final MusicPlayer player, MusicCatalog catalog) {
        Hits hits = this.app.hits;
        d.textMid(MusicText.t("stations"), 48.0f, 136.0f, Ds.BOLD, 13.0f, -1711803926);
        float y = 156.0f;
        for (Station station : catalog.stations()) {
            int fill;
            boolean chosen = station.id.equals(this.browsing);
            boolean onAir = player.station() == station && player.active();
            boolean hover = hits.over(48.0f, y, 340.0f, 72.0f);
            int n = chosen ? -619570672 : (fill = hover ? -433578213 : -871100659);
            int ring = chosen ? -1285634483 : (hover ? 1509421546 : 570418376);
            d.plate(48.0f, y, 340.0f, 72.0f, 5.0f, fill, ring, 2.0f, 0x1AFFFFFF, 3.0f, 0x59000000, 4.0f);
            d.plate(60.0f, y + 12.0f, 44.0f, 44.0f, 4.0f, station.tint, 0x4D000000, 2.0f, 0x33FFFFFF, 3.0f, 0x4D000000, 3.0f);
            d.icon(station.icon, 68.0f, y + 20.0f, 28.0f, -1);
            d.textMid(d.fit(station.name, Ds.BOLD, 17.0f, 190.0f), 118.0f, y + 27.0f, Ds.BOLD, 17.0f, -527894);
            d.textMid(station.tracks.size() + " " + MusicText.t("count") + " \u00b7 " + station.totalSeconds() / 60L + " " + MusicText.t("min"), 118.0f, y + 49.0f, Ds.TEXT, 13.0f, -1711803926);
            if (onAir) {
                this.equalizer(d, 348.0f, y + 36.0f + 10.0f, player.isPlaying());
            }
            final Station target = station;
            hits.add(48.0f, y, 340.0f, 72.0f, new Runnable(){

                @Override
                public void run() {
                    MusicView.this.browsing = target.id;
                    MusicView.this.scroll = 0.0f;
                    if (player.station() != target) {
                        player.play(target, null);
                    } else {
                        player.toggle();
                    }
                }
            });
            y += 84.0f;
        }
    }

    private void equalizer(Ds d, float x, float bottom, boolean moving) {
        double phase = (double)System.nanoTime() / 2.2E8;
        for (int i = 0; i < 3; ++i) {
            float h = moving && this.app.prefs.motion() ? 8.0f + 12.0f * (0.5f + 0.5f * (float)Math.sin(phase + (double)i * 1.7)) : 8.0f;
            d.rect(x + (float)i * 8.0f, bottom - h, 5.0f, h, -10566067);
        }
    }

    private void nowPlaying(Ds d, final MusicPlayer player, Station browse, float x, float w) {
        Track track;
        Hits hits = this.app.hits;
        d.plate(x, 128.0f, w, 268.0f, 10.0f, -652863720, 1207952584, 2.0f, 0, 0.0f, 0, 0.0f);
        Track track2 = track = player.station() == browse || player.station() == null ? player.track() : null;
        if (track == null) {
            track = player.track() != null && player.station() != null && player.station().id.equals(browse.id) ? player.track() : null;
        }
        float cx = x + 24.0f;
        float cy = 152.0f;
        if (track != null) {
            Cover.draw(d.canvas, cx * d.u, cy * d.u, 168.0f * d.u, track.seed(), browse.tint);
        } else {
            d.rect(cx, cy, 168.0f, 168.0f, 871887338);
            d.icon("music", cx + 84.0f - 32.0f, cy + 84.0f - 32.0f, 64.0f, -2130706433);
        }
        float tx = cx + 168.0f + 28.0f;
        float tw = x + w - 24.0f - tx;
        Kit.tag(d, tx, cy + 11.0f, browse.name, -527894, 0x26FFFFFF);
        if (track == null) {
            d.textMid(MusicText.t("nothing"), tx, cy + 56.0f, Ds.BOLD, 26.0f, -1711803926);
        } else {
            d.textMid(d.fit(track.title, Ds.BOLD, 28.0f, tw), tx, cy + 46.0f, Ds.BOLD, 28.0f, -527894);
            d.textMid(d.fit(track.artist, Ds.TEXT, 16.0f, tw), tx, cy + 72.0f, Ds.TEXT, 16.0f, -1711803926);
            float fraction = Math.min(1.0f, (float)player.positionNow() / (float)Math.max(1L, track.millis()));
            String now = MusicText.clock(player.positionNow());
            String all = MusicText.clock(track.millis());
            float nowW = d.measure(now, Ds.TEXT, 13.0f);
            float allW = d.measure(all, Ds.TEXT, 13.0f);
            d.textMid(now, tx, cy + 98.0f, Ds.TEXT, 13.0f, -1711803926);
            d.textMid(all, tx + tw - allW, cy + 98.0f, Ds.TEXT, 13.0f, -1711803926);
            float barX = tx + nowW + 12.0f;
            float barW = tw - nowW - allW - 24.0f;
            d.notch(barX, cy + 94.0f, barW, 8.0f, 2.0f, 871887338);
            d.notch(barX, cy + 94.0f, Math.max(4.0f, barW * fraction), 8.0f, 2.0f, -10566067);
        }
        float by = cy + 168.0f - 56.0f;
        boolean playing = player.isPlaying();
        Kit.button(d, hits, tx, by, 56.0f, 56.0f, null, "skip-back", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                player.previous();
            }
        });
        Kit.button(d, hits, tx + 68.0f, by, 72.0f, 56.0f, null, playing ? "pause" : "play", Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                player.toggle();
            }
        });
        Kit.button(d, hits, tx + 152.0f, by, 56.0f, 56.0f, null, "skip-fwd", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                player.next();
            }
        });
        if (!player.problem().isEmpty() && player.phase() == MusicPlayer.Phase.FAILED) {
            d.textMid(player.problem(), tx + 224.0f, by + 28.0f, Ds.BOLD, 14.0f, -38050);
        }
        this.strip(d, player, x + 24.0f, cy + 168.0f + 20.0f, w - 48.0f);
    }

    private void strip(Ds d, final MusicPlayer player, float x, float y, float w) {
        int volume = player.prefs().volume();
        d.icon(volume == 0 ? "mute" : "volume", x, y + 6.0f, 24.0f, -527894);
        float followW = 60.0f + d.measure(MusicText.t("follow"), Ds.BOLD, 14.0f);
        float shuffleW = 60.0f + d.measure(MusicText.t("shuffle"), Ds.BOLD, 14.0f);
        float pctW = d.measure("100%", Ds.BOLD, 15.0f);
        this.sliderX = x + 40.0f;
        this.sliderW = Math.max(60.0f, Math.min(260.0f, w - 40.0f - pctW - 32.0f - followW - shuffleW - 28.0f - 16.0f));
        this.sliderY = y + 18.0f;
        d.notch(this.sliderX, this.sliderY - 3.0f, this.sliderW, 6.0f, 2.0f, 871887338);
        d.notch(this.sliderX, this.sliderY - 3.0f, Math.max(3.0f, this.sliderW * (float)volume / 100.0f), 6.0f, 2.0f, -10566067);
        float knob = this.sliderX + this.sliderW * (float)volume / 100.0f;
        d.plate(knob - 7.0f, this.sliderY - 11.0f, 14.0f, 22.0f, 3.0f, -527894, 0x4D000000, 2.0f, 0, 0.0f, 0x33000000, 3.0f);
        d.textMid(volume + "%", this.sliderX + this.sliderW + 16.0f, this.sliderY, Ds.BOLD, 15.0f, -527894);
        float right = x + w;
        right = this.toggle(d, right, y + 18.0f, MusicText.t("follow"), player.prefs().followsGame(), new Runnable(){

            @Override
            public void run() {
                player.prefs().followsGame(!player.prefs().followsGame());
            }
        });
        this.toggle(d, right - 28.0f, y + 18.0f, MusicText.t("shuffle"), player.prefs().shuffle(), new Runnable(){

            @Override
            public void run() {
                player.shuffle(!player.prefs().shuffle());
            }
        });
    }

    private float toggle(Ds d, float right, float middle, String label, boolean on, Runnable action) {
        float lw = d.measure(label, Ds.BOLD, 14.0f);
        float x = right - 44.0f;
        Kit.lever(d, x, middle - 12.0f, on);
        d.textMid(label, x - 12.0f - lw, middle, Ds.BOLD, 14.0f, -527894);
        this.app.hits.add(x - 16.0f - lw, middle - 16.0f, lw + 16.0f + 44.0f, 32.0f, action);
        return x - 16.0f - lw;
    }

    private void tracks(Ds d, final MusicPlayer player, final Station station, float x, float y, float w) {
        Track shown;
        Hits hits = this.app.hits;
        float bottom = d.height - 96.0f;
        float area = Math.max(48.0f, bottom - y - 24.0f);
        d.textMid(MusicText.t("tracks"), x, y + 8.0f, Ds.BOLD, 13.0f, -1711803926);
        float top = y + 24.0f;
        this.listHeight = Math.max(0.0f, (float)station.tracks.size() * 54.0f - area);
        this.scroll = Math.min(this.scroll, this.listHeight);
        d.clip(x, top, w, area);
        hits.clip(x, top, w, area);
        Track current = player.station() == station ? player.track() : null;
        float ry = top - this.scroll;
        for (Track track : station.tracks) {
            if (ry + 48.0f > top - 48.0f && ry < top + area) {
                int fill;
                boolean on = track == current;
                boolean hover = hits.over(x, ry, w, 48.0f);
                int n = on ? -619570672 : (fill = hover ? -433578213 : -871100659);
                int ring = on ? -1285634483 : (hover ? 1509421546 : 570418376);
                d.plate(x, ry, w, 48.0f, 5.0f, fill, ring, 2.0f, 0x14FFFFFF, 2.0f, 0x4D000000, 3.0f);
                Cover.draw(d.canvas, (x + 8.0f) * d.u, (ry + 8.0f) * d.u, 32.0f * d.u, track.seed(), station.tint);
                d.textMid(d.fit(track.title, Ds.BOLD, 16.0f, w - 230.0f), x + 54.0f, ry + 18.0f, Ds.BOLD, 16.0f, on ? -10566067 : -527894);
                d.textMid(d.fit(track.artist + " \u00b7 " + track.license, Ds.TEXT, 12.0f, w - 230.0f), x + 54.0f, ry + 36.0f, Ds.TEXT, 12.0f, -1711803926);
                String time = MusicText.clock(track.millis());
                d.textMid(time, x + w - 16.0f - d.measure(time, Ds.TEXT, 14.0f), ry + 24.0f, Ds.TEXT, 14.0f, -1711803926);
                if (on && player.isPlaying()) {
                    this.equalizer(d, x + w - 70.0f - d.measure(time, Ds.TEXT, 14.0f), ry + 24.0f + 10.0f, true);
                }
                final Track target = track;
                hits.add(x, ry, w, 48.0f, new Runnable(){

                    @Override
                    public void run() {
                        player.play(station, target);
                    }
                });
            }
            ry += 54.0f;
        }
        hits.unclip();
        d.unclip();
        String credit = null;
        Track track = shown = current != null ? current : player.track();
        if (shown != null) {
            credit = MusicText.t("credit") + ": " + shown.artist + " \u00b7 " + shown.license + " \u00b7 " + MusicView.hostOf(shown.source);
        }
        float fy = d.height - 59.0f;
        d.textMid(credit == null ? MusicText.t("hint") : credit, 48.0f, fy, Ds.TEXT, 13.0f, -1711803926);
    }

    private static String hostOf(String url) {
        String s = url == null ? "" : url.replaceFirst("^https?://", "");
        int slash = s.indexOf(47);
        return slash < 0 ? s : s.substring(0, slash);
    }
}

