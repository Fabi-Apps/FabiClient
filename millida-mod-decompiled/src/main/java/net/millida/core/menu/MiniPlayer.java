/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Calendar;
import java.util.Locale;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.MenuApp;
import net.millida.core.music.Cover;
import net.millida.core.music.Music;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.MusicSeason;
import net.millida.core.music.MusicText;
import net.millida.core.music.Station;
import net.millida.core.music.Track;

final class MiniPlayer {
    static final float W = 340.0f;
    static final float W_COMPACT = 236.0f;
    static final float H = 96.0f;
    private static final float PAD = 12.0f;
    private static final float COVER = 68.0f;
    private static final float BTN = 30.0f;
    private static final float VOL_W = 96.0f;
    private final MenuApp app;
    private boolean holdVolume;
    private float sliderX;
    private float sliderY;
    private float[] box;
    private boolean open;
    private float[] pillBox;

    MiniPlayer(MenuApp app) {
        this.app = app;
    }

    float[] box() {
        return this.box;
    }

    static float widthFor(float width, float column) {
        float room = (width - column) / 2.0f - 48.0f - 24.0f;
        return room >= 340.0f ? 340.0f : (room >= 236.0f ? 236.0f : 0.0f);
    }

    float[] pillBox() {
        return this.pillBox;
    }

    boolean opened() {
        return this.open;
    }

    float pill(Ds d, float right, float y, float h, float maxW) {
        int tint;
        Track track;
        MusicPlayer player;
        this.pillBox = null;
        if (System.getProperty("millida.radio.open") != null) {
            this.open = Boolean.getBoolean("millida.radio.open");
        }
        if ((player = Music.player()) == null || maxW < h + 60.0f) {
            return 0.0f;
        }
        MusicText.language(this.app.prefs.languageId());
        Station station = player.station();
        if (station == null && !player.catalog().stations().isEmpty()) {
            Station season = MusicSeason.festive(this.app.prefs.background(), Calendar.getInstance()) ? player.catalog().station("ny") : null;
            Station station2 = station = season != null ? season : player.catalog().stations().get(0);
        }
        String title = (track = player.track()) != null ? track.title : (station != null ? station.name : "FabiClient Radio");
        float pad = 8.0f;
        float tile = h - pad * 2.0f - 4.0f;
        float textMax = Math.min(220.0f, maxW - tile - pad * 3.0f - 22.0f);
        String shown = d.fit(title, Ds.BOLD, 15.0f, textMax);
        float w = pad + tile + 12.0f + d.measure(shown, Ds.BOLD, 15.0f) + 12.0f + 14.0f + pad;
        float x = right - w;
        boolean hover = this.app.hits.over(x, y, w, h);
        d.plate(x, y, w, h, 5.0f, hover || this.open ? -433578213 : -871100659, this.open ? -10566067 : (hover ? -2130706433 : 0x33FFFFFF), 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        int n = tint = station != null ? station.tint : -13997254;
        if (track != null) {
            Cover.draw(d.canvas, (x + pad) * d.u, (y + pad) * d.u, tile * d.u, track.seed(), tint);
        } else {
            d.plate(x + pad, y + pad, tile, tile, 3.0f, tint, 0, 0.0f, 0x33FFFFFF, 2.0f, 0x4D000000, 2.0f);
        }
        boolean playing = player.isPlaying();
        float bob = playing && this.app.prefs.motion() ? (System.currentTimeMillis() / 300L % 2L == 0L ? -1.0f : 0.0f) : 0.0f;
        d.icon("music", x + pad + tile / 2.0f - 9.0f, y + pad + tile / 2.0f - 9.0f + bob, 18.0f, -1);
        float mid = y + (h - 4.0f) / 2.0f;
        d.textMid(shown, x + pad + tile + 12.0f, mid, Ds.BOLD, 15.0f, -527894);
        d.icon(this.open ? "chev-u" : "chev-d", x + w - pad - 14.0f, mid - 7.0f, 14.0f, -1711803926);
        this.pillBox = new float[]{x, y, w, h};
        this.app.hits.add(x, y, w, h, new Runnable(){

            @Override
            public void run() {
                MiniPlayer.this.open = !MiniPlayer.this.open;
            }
        });
        return w;
    }

    void render(Ds d, float x, float y, float plateW) {
        int tint;
        float W = plateW;
        this.box = null;
        MusicPlayer player = Music.player();
        if (player == null) {
            return;
        }
        MusicText.language(this.app.prefs.languageId());
        Hits hits = this.app.hits;
        Station station = player.station();
        if (station == null && !player.catalog().stations().isEmpty()) {
            Station season = MusicSeason.festive(this.app.prefs.background(), Calendar.getInstance()) ? player.catalog().station("ny") : null;
            station = season != null ? season : player.catalog().stations().get(0);
        }
        Track track = player.track();
        this.box = new float[]{x, y, W, 96.0f};
        boolean hover = hits.over(x, y, W, 96.0f);
        d.plate(x, y, W, 96.0f, 5.0f, hover ? -433578213 : -871100659, hover ? -2130706433 : 0x33FFFFFF, 2.0f, 0x14FFFFFF, 2.0f, 0x59000000, 4.0f);
        float cx = x + 12.0f;
        float cy = y + 12.0f;
        int n = tint = station != null ? station.tint : -13997254;
        if (track != null) {
            Cover.draw(d.canvas, cx * d.u, cy * d.u, 68.0f * d.u, track.seed(), tint);
        } else {
            d.plate(cx, cy, 68.0f, 68.0f, 5.0f, tint, 0, 0.0f, 0x33FFFFFF, 2.0f, 0x4D000000, 3.0f);
            d.icon("music", cx + 34.0f - 12.0f, cy + 34.0f - 12.0f, 24.0f, -1);
        }
        Runnable openPage = new Runnable(){

            @Override
            public void run() {
                MiniPlayer.this.app.open(MenuApp.Page.MUSIC);
            }
        };
        float tx = cx + 68.0f + 12.0f;
        float room = x + W - 12.0f - tx;
        if (station != null) {
            d.textMid(d.fit(station.name.toUpperCase(Locale.ROOT), Ds.BOLD, 11.0f, room), tx, y + 20.0f, Ds.BOLD, 11.0f, -6299249);
        }
        String title = track != null ? track.title : (station != null ? station.name : "FabiClient Radio");
        d.textMid(d.fit(title, Ds.BOLD, 15.0f, room), tx, station != null ? y + 39.0f : y + 30.0f, Ds.BOLD, 15.0f, -527894);
        hits.add(x, y, 92.0f + room, 46.0f, openPage);
        float by = y + 96.0f - 4.0f - 12.0f - 30.0f;
        boolean playing = player.isPlaying();
        final Station first = station;
        MiniPlayer.control(d, hits, tx, by, "skip-back", false, new Runnable(){

            @Override
            public void run() {
                Music.player().previous();
            }
        });
        MiniPlayer.control(d, hits, tx + 30.0f + 6.0f, by, playing ? "pause" : "play", true, new Runnable(){

            @Override
            public void run() {
                MusicPlayer p = Music.player();
                if (p.station() == null && first != null) {
                    p.play(first, null);
                } else {
                    p.toggle();
                }
            }
        });
        MiniPlayer.control(d, hits, tx + 72.0f, by, "skip-fwd", false, new Runnable(){

            @Override
            public void run() {
                Music.player().next();
            }
        });
        if (W < 340.0f) {
            this.sliderX = -1000.0f;
            return;
        }
        float vx = tx + 108.0f + 8.0f;
        final boolean heard = this.app.prefs.radioMenu();
        boolean overIcon = hits.over(vx - 4.0f, by, 18.0f, 30.0f);
        d.icon(heard ? "volume" : "mute", vx, by + 15.0f - 7.0f, 14.0f, heard ? (overIcon ? -527894 : -1711803926) : -34182);
        hits.add(vx - 4.0f, by, 18.0f, 30.0f, new Runnable(){

            @Override
            public void run() {
                ((MiniPlayer)MiniPlayer.this).app.prefs.radioMenu(!heard);
            }
        });
        this.sliderX = vx + 22.0f;
        this.sliderY = by + 15.0f;
        float sw = Math.min(96.0f, x + W - 12.0f - this.sliderX);
        float level = (float)player.prefs().volume() / 100.0f;
        d.rect(this.sliderX, this.sliderY - 2.0f, sw, 4.0f, 0x33FFFFFF);
        d.rect(this.sliderX, this.sliderY - 2.0f, sw * level, 4.0f, -527894);
        d.rect(this.sliderX + sw * level - 3.0f, this.sliderY - 7.0f, 6.0f, 14.0f, -1);
    }

    private static void control(Ds d, Hits hits, float x, float y, String icon, boolean main, Runnable action) {
        boolean over = hits.over(x, y, 30.0f, 30.0f);
        if (main) {
            d.plate(x, y, 30.0f, 30.0f, 3.0f, over ? -9382561 : -10566067, 0, 0.0f, 0x4DFFFFFF, 2.0f, 0x4D000000, 2.0f);
        } else if (over) {
            d.plate(x, y, 30.0f, 30.0f, 3.0f, 0x1FFFFFFF, 0, 0.0f, 0, 0.0f, 0, 0.0f);
        }
        d.icon(icon, x + 15.0f - 8.0f, y + 15.0f - 8.0f, 16.0f, main ? -16375539 : -527894);
        hits.add(x, y, 30.0f, 30.0f, action);
    }

    boolean press(float x, float y) {
        if (this.box == null || x < this.sliderX - 6.0f || x > this.sliderX + 96.0f + 6.0f || y < this.sliderY - 12.0f || y > this.sliderY + 12.0f) {
            return false;
        }
        this.holdVolume = true;
        this.volume(x);
        return true;
    }

    boolean drag(float x) {
        if (!this.holdVolume) {
            return false;
        }
        this.volume(x);
        return true;
    }

    boolean release() {
        if (!this.holdVolume) {
            return false;
        }
        this.holdVolume = false;
        MusicPlayer player = Music.player();
        if (player != null) {
            player.prefs().save();
        }
        return true;
    }

    private void volume(float x) {
        MusicPlayer player = Music.player();
        if (player != null) {
            player.prefs().volume(Math.max(0, Math.min(100, Math.round((x - this.sliderX) / 96.0f * 100.0f))));
        }
    }
}

