/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.media;

import java.util.prefs.Preferences;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.media.Rewind;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.replay.Replays;

public final class RecIndicator {
    public static final int TIMER = 0;
    public static final int DOT = 1;
    public static final int HIDDEN = 2;
    public static final int REC = 3;
    public static final int TOP_RIGHT = 1;
    static final float[] SCALES = new float[]{0.8f, 1.0f, 1.4f};
    private static final Preferences PREFS = RecIndicator.preferences();
    private static volatile int style = PREFS == null ? 0 : RecIndicator.clamp(PREFS.getInt("indicatorStyle", 0), 0, 3);
    private static volatile int corner = PREFS == null ? 1 : RecIndicator.clamp(PREFS.getInt("indicatorCorner", 1), 0, 3);
    private static volatile int size = PREFS == null ? 1 : RecIndicator.clamp(PREFS.getInt("indicatorSize", 1), 0, 2);
    private static volatile boolean panel = PREFS == null || PREFS.getBoolean("pausePanel", true);
    private static volatile long coveredUntil;
    private static float shown;
    private static long last;
    private static String lastTime;
    private static boolean lastPaused;
    public static final float MARGIN = 5.0f;

    private RecIndicator() {
    }

    private static Preferences preferences() {
        try {
            return Preferences.userRoot().node("net/millida/rewind");
        }
        catch (Error | RuntimeException unavailable) {
            return null;
        }
    }

    private static int clamp(int value, int low, int high) {
        return Math.max(low, Math.min(high, value));
    }

    public static int style() {
        return style;
    }

    public static void style(int value) {
        style = RecIndicator.clamp(value, 0, 3);
        RecIndicator.store();
    }

    public static int corner() {
        return corner;
    }

    public static void corner(int value) {
        corner = RecIndicator.clamp(value, 0, 3);
        RecIndicator.store();
    }

    public static int size() {
        return size;
    }

    public static void size(int value) {
        size = RecIndicator.clamp(value, 0, 2);
        RecIndicator.store();
    }

    public static boolean panel() {
        return panel;
    }

    public static void panel(boolean value) {
        panel = value;
        RecIndicator.store();
    }

    private static void store() {
        if (PREFS == null) {
            return;
        }
        try {
            PREFS.putInt("indicatorStyle", style);
            PREFS.putInt("indicatorCorner", corner);
            PREFS.putInt("indicatorSize", size);
            PREFS.putBoolean("pausePanel", panel);
            PREFS.flush();
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    public static void cover(long now) {
        coveredUntil = now + 150L;
    }

    public static void draw(HudCanvas canvas, int screenWidth, int screenHeight, long now) {
        boolean active;
        boolean paused = false;
        String time = lastTime;
        Replays.Recorder replays = Replays.recorder();
        if (replays != null && replays.fullOn()) {
            active = true;
            paused = replays.fullPaused();
            time = Rewind.clock(replays.fullMillis());
        } else {
            ClipRecorder recorder = ClipRecorder.get();
            active = recorder.fullRecording();
            if (active) {
                paused = recorder.fullPaused();
                time = Rewind.clock(recorder.fullMillis());
            }
        }
        long step = last == 0L ? 0L : Math.max(0L, Math.min(100L, now - last));
        last = now;
        float target = active && style != 2 && now >= coveredUntil ? 1.0f : 0.0f;
        shown += (target - shown) * (1.0f - (float)Math.exp((double)(-step) / 70.0));
        if (Math.abs(target - shown) < 0.002f) {
            shown = target;
        }
        if (active) {
            lastTime = time;
            lastPaused = paused;
        }
        if (shown < 0.01f) {
            return;
        }
        RecIndicator.sign(canvas, screenWidth, screenHeight, style == 2 ? 0 : style, corner, size, lastTime, lastPaused, shown, now);
    }

    public static float[] measure(HudCanvas canvas, int look, int scale, String time) {
        float k = SCALES[RecIndicator.clamp(scale, 0, 2)];
        boolean dotOnly = look == 1;
        float h = (dotOnly ? 9.0f : 10.0f) * k;
        float w = dotOnly ? h : Type.width(canvas, look == 3 ? "REC" : time, Type.Face.BOLD, 5.5f * k) + 16.0f * k;
        return new float[]{w, h};
    }

    public static void sign(HudCanvas canvas, int screenWidth, int screenHeight, int look, int where, int scale, String time, boolean paused, float shown, long now) {
        float k = SCALES[RecIndicator.clamp(scale, 0, 2)];
        float eased = shown * shown * (3.0f - 2.0f * shown);
        boolean dotOnly = look == 1;
        String text = look == 3 ? "REC" : time;
        float font = 5.5f * k;
        float[] size = RecIndicator.measure(canvas, look, scale, time);
        float w = size[0];
        float h = size[1];
        float margin = 5.0f;
        boolean left = where == 0 || where == 2;
        boolean bottom = where >= 2;
        float x = left ? margin : (float)screenWidth - margin - w;
        float y = bottom ? (float)screenHeight - margin - h : margin;
        float f = left ? -1.0f : 1.0f;
        Gfx.pushAlpha(eased);
        Gfx.roundRect(canvas, x += f * (1.0f - eased) * (w + margin + 4.0f), y, w, h, h / 2.0f, -1509949440);
        float cx = dotOnly ? x + w / 2.0f : x + 6.0f * k;
        float cy = y + h / 2.0f;
        if (paused) {
            Gfx.rect(canvas, cx - 2.0f * k, cy - 2.5f * k, 1.4f * k, 5.0f * k, -1);
            Gfx.rect(canvas, cx + 0.6f * k, cy - 2.5f * k, 1.4f * k, 5.0f * k, -1);
        } else {
            float pulse = 0.6f + 0.4f * (float)Math.sin((double)now / 260.0);
            Gfx.circle(canvas, cx, cy, 2.4f * k, (Math.round(255.0f * pulse) & 0xFF) << 24 | 0xE5484D);
        }
        if (!dotOnly) {
            Type.draw(canvas, text, x + 11.0f * k, y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, font), Type.Face.BOLD, font, -1);
        }
        Gfx.popAlpha();
    }

    static {
        lastTime = "0:00";
    }
}

