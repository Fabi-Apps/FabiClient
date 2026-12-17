/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.music.Cover;
import net.millida.core.music.Music;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.Station;
import net.millida.core.music.Track;

@ModuleInfo(id="music_player", name="\u041c\u0443\u0437\u044b\u043a\u0430", description="\u041c\u0438\u043d\u0438-\u043f\u043b\u0435\u0435\u0440: \u0442\u0440\u0435\u043a, \u0441\u0442\u0430\u043d\u0446\u0438\u044f, \u043a\u043d\u043e\u043f\u043a\u0438", category=HudCategory.INFO, group=HudGroup.HUD, enabled=false, at={Anchor.TOP_RIGHT}, x=2, y=30)
public final class MusicHud
extends HudModule {
    public static final String ID = "music_player";
    static final int WIDTH = 170;
    static final int HEIGHT = 34;
    private static final int PAD = 4;
    private static final int COVER = 26;
    private static final int ICON = 9;
    private static final long VOLUME_SHOWN_MILLIS = 1600L;
    private static final int VOLUME_STEP = 5;
    private final KeySetting pauseKey = this.key("pause", "\u041f\u0430\u0443\u0437\u0430 \u0438 \u043f\u0440\u043e\u0434\u043e\u043b\u0436\u0435\u043d\u0438\u0435", "glfw:296");
    private final KeySetting nextKey = this.key("next", "\u0421\u043b\u0435\u0434\u0443\u044e\u0449\u0438\u0439 \u0442\u0440\u0435\u043a", "glfw:297");
    private final KeySetting previousKey = this.key("previous", "\u041f\u0440\u0435\u0434\u044b\u0434\u0443\u0449\u0438\u0439 \u0442\u0440\u0435\u043a", "glfw:295");
    private final KeySetting louderKey = this.key("louder", "\u0413\u0440\u043e\u043c\u0447\u0435", "glfw:299");
    private final KeySetting quieterKey = this.key("quieter", "\u0422\u0438\u0448\u0435", "glfw:298");
    private final KeySetting hideKey = this.key("hide", "\u0421\u043f\u0440\u044f\u0442\u0430\u0442\u044c \u043f\u043b\u0435\u0435\u0440", "glfw:293");
    private final BoolSetting progress = this.bool("progress", "\u041f\u043e\u043b\u043e\u0441\u0430 \u0432\u0440\u0435\u043c\u0435\u043d\u0438", true);
    private final BoolSetting cover = this.bool("cover", "\u041e\u0431\u043b\u043e\u0436\u043a\u0430", true);
    private volatile boolean hidden;
    private volatile long volumeUntil;

    @Override
    public void keyPressed(String optionId) {
        MusicPlayer player = Music.player();
        if (player == null) {
            return;
        }
        if (this.pauseKey.id().equals(optionId)) {
            player.toggle();
        } else if (this.nextKey.id().equals(optionId)) {
            player.next();
        } else if (this.previousKey.id().equals(optionId)) {
            player.previous();
        } else if (this.louderKey.id().equals(optionId) || this.quieterKey.id().equals(optionId)) {
            int sign = this.louderKey.id().equals(optionId) ? 1 : -1;
            player.prefs().volume(player.prefs().volume() + sign * 5);
            this.volumeUntil = System.currentTimeMillis() + 1600L;
        } else if (this.hideKey.id().equals(optionId)) {
            this.hidden = !this.hidden;
        }
    }

    @Override
    public boolean interactive() {
        return true;
    }

    @Override
    public boolean visible(HudContext context) {
        MusicPlayer player = Music.player();
        if (context.preview) {
            return true;
        }
        return !this.hidden && player != null && player.active();
    }

    @Override
    public int[] measure(HudContext context) {
        return new int[]{170, 34};
    }

    @Override
    public boolean click(HudContext context, int x, int y, int button) {
        MusicPlayer player = Music.player();
        if (player == null || button != 0) {
            return false;
        }
        int slot = MusicHud.buttonAt(x, y);
        if (slot == 0) {
            player.previous();
        } else if (slot == 1) {
            player.toggle();
        } else if (slot == 2) {
            player.next();
        } else {
            return false;
        }
        return true;
    }

    private static int buttonAt(int x, int y) {
        int top = 15;
        if (y < top || y > top + 9 + 4) {
            return -1;
        }
        int left = 130;
        int slot = (x - left) / 12;
        return x >= left && slot >= 0 && slot < 3 ? slot : -1;
    }

    @Override
    public void draw(HudContext context, int width, int height) {
        String title;
        MusicPlayer.inWorld();
        HudCanvas canvas = context.canvas;
        MusicPlayer player = Music.player();
        Track track = player == null ? null : player.track();
        Station station = player == null ? null : player.station();
        boolean sample = track == null;
        String string = title = sample ? "Jingle Bells" : track.title;
        String line = sample ? "Kevin MacLeod" : (station == null ? track.artist : station.name + " \u00b7 " + track.artist);
        int tint = station == null ? -10566067 : station.tint;
        boolean playing = sample || player.isPlaying();
        float fraction = sample ? 0.4f : Math.min(1.0f, (float)player.positionNow() / (float)Math.max(1L, track.millis()));
        Gfx.notch(canvas, 0.0f, 0.0f, width, height, 2.0f, -652996851);
        Gfx.notchRing(canvas, 0.0f, 0.0f, width, height, 2.0f, 1.0f, 1207952584);
        int textX = 4;
        if (((Boolean)this.cover.get(context)).booleanValue()) {
            Cover.draw(canvas, 4.0f, 4.0f, 26.0f, sample ? 7 : track.seed(), tint);
            textX = 35;
        }
        boolean showButtons = context.pointed() || context.preview;
        int right = width - 4;
        context.plainText(MusicHud.clip(context, title, right - textX), textX, 4, -527894);
        int lineWidth = right - textX - (showButtons ? 36 : 0);
        context.plainText(MusicHud.clip(context, this.volumeLine(player, line), lineWidth), textX, 15, -1711803926);
        if (showButtons) {
            int left = width - 4 - 36;
            int top = height - 4 - 9 - 6;
            PxArt.icon(canvas, "skip-back", left, top, 9.0f, true, -527894);
            PxArt.icon(canvas, playing ? "pause" : "play", left + 9 + 3, top, 9.0f, true, -527894);
            PxArt.icon(canvas, "skip-fwd", left + 24, top, 9.0f, true, -527894);
        }
        if (((Boolean)this.progress.get(context)).booleanValue()) {
            int barLeft = textX;
            int barWidth = right - textX;
            Gfx.rect(canvas, barLeft, height - 4 - 1, barWidth, 2.0f, 871887338);
            Gfx.rect(canvas, barLeft, height - 4 - 1, Math.max(1, Math.round((float)barWidth * fraction)), 2.0f, tint | 0xFF000000);
        }
    }

    private String volumeLine(MusicPlayer player, String normal) {
        if (player != null && System.currentTimeMillis() < this.volumeUntil) {
            return "\u0413\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c " + player.prefs().volume() + "%";
        }
        return normal;
    }

    private static String clip(HudContext context, String text, int room) {
        if (context.width(text) <= room) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && context.width(cut + "\u2026") > room) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }
}

