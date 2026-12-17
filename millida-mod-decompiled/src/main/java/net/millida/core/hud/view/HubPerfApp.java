/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.i18n.Lang;

final class HubPerfApp
extends HubApp {
    private static final float MIN_SHRINK = 0.6f;
    static final long SAMPLE_MILLIS = 250L;
    static final int SAMPLES = 150;
    static final int GOOD = -10566067;
    static final int BAD = -1750963;
    static final float GIB = 1.0737418E9f;
    private final List<Sample> samples = new ArrayList<Sample>();
    private long sampledAt;
    private Metric metric = Metric.FPS;

    HubPerfApp() {
        super("perf", "hub.app.perf", "h-perf", -1750963, 420, 340);
    }

    @Override
    int[] place(int hubWidth, int hubHeight) {
        return new int[]{hubWidth - 48 - 420, 110, 420, 340};
    }

    @Override
    void tick(long now) {
        if (now - this.sampledAt < 250L) {
            return;
        }
        this.sampledAt = now;
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return;
        }
        HudSnapshot game = hud.game();
        int fps = Math.max(0, hud.fps());
        Runtime runtime = Runtime.getRuntime();
        float used = (float)(runtime.totalMemory() - runtime.freeMemory()) / 1.0737418E9f;
        this.samples.add(new Sample(fps, fps > 0 ? 1000.0f / (float)fps : 0.0f, game.ping == Integer.MIN_VALUE ? 0 : game.ping, used));
        while (this.samples.size() > 150) {
            this.samples.remove(0);
        }
    }

    @Override
    void render(HubFrame frame, int x, int y, int width, int height) {
        Sample last = this.samples.isEmpty() ? new Sample(0.0f, 0.0f, 0, 0.0f) : this.samples.get(this.samples.size() - 1);
        float gap = frame.u(8.0f);
        float tileW = ((float)width - gap * 3.0f) / 4.0f;
        float tileH = frame.u(10.0f) + frame.u(11.0f) * 1.3f + frame.u(4.0f) + frame.u(22.0f) * 1.2f + frame.u(10.0f);
        float maxMemory = (float)Runtime.getRuntime().maxMemory() / 1.0737418E9f;
        this.tile(frame, x, y, tileW, tileH, Lang.tr("hub.perf.fps"), String.valueOf(Math.round(last.fps)), "");
        this.tile(frame, (float)x + (tileW + gap), y, tileW, tileH, Lang.tr("hub.perf.frame"), HubPerfApp.decimal(last.frame), Lang.tr("hub.perf.ms"));
        this.tile(frame, (float)x + (tileW + gap) * 2.0f, y, tileW, tileH, Lang.tr("hub.perf.memory"), HubPerfApp.decimal(last.memory), Lang.tr("hub.perf.of", String.valueOf(Math.round(maxMemory))));
        this.tile(frame, (float)x + (tileW + gap) * 3.0f, y, tileW, tileH, Lang.tr("hub.perf.ping"), String.valueOf(last.ping), Lang.tr("hub.perf.ms"));
        float cy = (float)y + tileH + frame.u(10.0f);
        if (frame.live) {
            float cx = x;
            cx += this.chip(frame, cx, cy, Metric.FPS, Lang.tr("hub.perf.fps")) + frame.u(4.0f);
            cx += this.chip(frame, cx, cy, Metric.FRAME, Lang.tr("hub.perf.frame_time")) + frame.u(4.0f);
            this.chip(frame, cx, cy, Metric.PING, Lang.tr("hub.perf.ping"));
            cy += frame.u(34.0f) + frame.u(10.0f);
        }
        float legend = frame.u(12.0f) * 1.3f;
        float more = frame.u(12.0f) * 1.3f;
        float graphH = Math.max(frame.u(40.0f), (float)(y + height) - cy - legend - more - frame.u(16.0f));
        this.graph(frame, x, cy, width, graphH);
        this.legend(frame, x, cy += graphH + frame.u(8.0f));
        frame.text(Lang.tr("hub.perf.more", Runtime.getRuntime().availableProcessors(), System.getProperty("java.version", "?")), x, cy += legend + frame.u(6.0f), frame.u(12.0f), -2131890194);
    }

    private float chip(HubFrame frame, float x, float y, final Metric which, String label) {
        return frame.chip(x, y, label, null, this.metric == which, "hub:perf:" + which.name(), new Runnable(){

            @Override
            public void run() {
                HubPerfApp.this.metric = which;
            }
        });
    }

    private void tile(HubFrame frame, float x, float y, float w, float h, String label, String value, String unit) {
        frame.panel(x, y, w, h);
        float px = x + frame.u(12.0f);
        float py = y + frame.u(10.0f);
        frame.caption(label, px, py);
        float vy = py + frame.u(11.0f) * 1.3f + frame.u(4.0f);
        float room = w - frame.u(20.0f);
        float wanted = frame.width(value, frame.u(22.0f), true) + (unit.isEmpty() ? 0.0f : frame.u(3.0f) + frame.width(unit, frame.u(12.0f), false));
        float shrink = wanted > room ? Math.max(0.6f, room / wanted) : 1.0f;
        float big = frame.u(22.0f) * shrink;
        float small = frame.u(12.0f) * shrink;
        float drawn = frame.bold(value, px, vy += (frame.u(22.0f) - big) * 0.6f, big, -1183762);
        if (!unit.isEmpty()) {
            frame.text(frame.fit(unit, small, false, x + w - frame.u(8.0f) - (px + drawn + frame.u(3.0f))), px + drawn + frame.u(3.0f), vy + big * 1.2f - small * 1.25f, small, -1460801554);
        }
    }

    private void graph(HubFrame frame, float x, float y, float w, float h) {
        frame.panel(x, y, w, h);
        float inset = frame.u(8.0f);
        float gx = x + inset;
        float gy = y + inset;
        float gw = w - inset * 2.0f;
        float gh = h - inset * 2.0f;
        for (int i = 1; i < 4; ++i) {
            frame.rect(gx, gy + (float)Math.round(gh * (float)i / 4.0f), gw, Math.max(1.0f, frame.u(1.0f)), 0xFFFFFFF);
        }
        float max = this.metric == Metric.FPS ? Math.max(60.0f, this.peak() * 1.15f) : (this.metric == Metric.FRAME ? 34.0f : 150.0f);
        float bar = Math.max(1.0f, frame.u(3.0f));
        int count = Math.min(this.samples.size(), (int)(gw / bar));
        for (int i = 0; i < count; ++i) {
            Sample sample = this.samples.get(this.samples.size() - count + i);
            float value = sample.value(this.metric);
            float bh = Math.max(1.0f, Math.min(1.0f, value / max) * (gh - 2.0f));
            boolean bad = this.metric == Metric.FPS ? value < 60.0f : (this.metric == Metric.FRAME ? value > 16.7f : value > 120.0f);
            float bx = gx + gw - (float)(count - i) * bar;
            frame.rect(bx, gy + gh - bh, bar, Math.max(1.0f, frame.u(1.0f)), bad ? -1750963 : -10566067);
            frame.rect(bx, gy + gh - bh + Math.max(1.0f, frame.u(1.0f)), bar, Math.max(0.0f, bh - frame.u(1.0f)), bad ? 1088768077 : 777963085);
        }
    }

    private float peak() {
        float top = 0.0f;
        for (Sample sample : this.samples) {
            top = Math.max(top, sample.fps);
        }
        return top;
    }

    private void legend(HubFrame frame, float x, float y) {
        if (this.samples.isEmpty()) {
            return;
        }
        ArrayList<Float> values = new ArrayList<Float>();
        float sum = 0.0f;
        for (Sample sample : this.samples) {
            float value = sample.value(this.metric);
            values.add(Float.valueOf(value));
            sum += value;
        }
        Collections.sort(values);
        float min = ((Float)values.get(0)).floatValue();
        float max = ((Float)values.get(values.size() - 1)).floatValue();
        float average = sum / (float)values.size();
        float size = frame.u(12.0f);
        float lx = x;
        frame.rect(lx, y + size * 0.5f, frame.u(10.0f), frame.u(3.0f), -10566067);
        lx += frame.u(16.0f);
        lx += frame.text(Lang.tr("hub.perf.min", this.format(min)), lx, y, size, -2131890194) + frame.u(14.0f);
        lx += frame.text(Lang.tr("hub.perf.avg", this.format(average)), lx, y, size, -2131890194) + frame.u(14.0f);
        String top = Lang.tr("hub.perf.max", this.format(max));
        if (this.metric == Metric.FPS) {
            top = top + " \u00b7 " + Lang.tr("hub.perf.low", this.format(((Float)values.get((int)Math.floor((float)values.size() * 0.01f))).floatValue()));
        }
        frame.text(top, lx, y, size, -2131890194);
    }

    private String format(float value) {
        return this.metric == Metric.FRAME ? HubPerfApp.decimal(value) : String.valueOf(Math.round(value));
    }

    static String decimal(float value) {
        String shown = String.format(Locale.ROOT, "%.1f", Float.valueOf(value));
        return Lang.russian() ? shown.replace('.', ',') : shown;
    }

    static enum Metric {
        FPS,
        FRAME,
        PING;

    }

    static final class Sample {
        final float fps;
        final float frame;
        final int ping;
        final float memory;

        Sample(float fps, float frame, int ping, float memory) {
            this.fps = fps;
            this.frame = frame;
            this.ping = ping;
            this.memory = memory;
        }

        float value(Metric metric) {
            return metric == Metric.FPS ? this.fps : (metric == Metric.FRAME ? this.frame : (float)this.ping);
        }
    }
}

