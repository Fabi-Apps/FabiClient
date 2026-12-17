/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.millida.core.milli.MilliRaster;
import net.millida.core.milli.MilliRig;

public final class MilliPose {
    private static final long BLINK_MILLIS = 200L;
    private final MilliRig rig;
    private final Map<String, long[]> started = new HashMap<String, long[]>();
    private final Map<String, String> running = new HashMap<String, String>();
    private final EnumMap<MilliRig.Flag, Long> flags = new EnumMap(MilliRig.Flag.class);
    private String state = "idle";
    private long stateSince = -1L;
    private long blinkAt = -1L;
    private int gazeX;
    private int gazeY;
    private String drawn;
    private int[] pixels;

    public MilliPose(MilliRig rig) {
        this.rig = rig;
    }

    public String state() {
        return this.state;
    }

    public void state(String value, long now) {
        String next;
        String string = next = this.rig.has(value) ? value : "idle";
        if (!next.equals(this.state) || this.stateSince < 0L) {
            this.state = next;
            this.stateSince = now;
        }
    }

    public void flag(MilliRig.Flag flag, boolean on, long now) {
        if (on && !this.flags.containsKey((Object)flag)) {
            this.flags.put(flag, now);
        } else if (!on) {
            this.flags.remove((Object)flag);
        }
    }

    public boolean flag(MilliRig.Flag flag) {
        return this.flags.containsKey((Object)flag);
    }

    public void blink(long now) {
        this.blinkAt = now;
    }

    public void gaze(int x, int y) {
        this.gazeX = Math.max(-2, Math.min(2, x));
        this.gazeY = Math.max(-2, Math.min(2, y));
    }

    public int[] pixels(int size, float degrees, long now) {
        boolean blinking;
        boolean bl = blinking = this.blinkAt >= 0L && now - this.blinkAt < 200L;
        if (blinking) {
            this.flags.put(MilliRig.Flag.BLINK, this.blinkAt);
        } else {
            this.flags.remove((Object)MilliRig.Flag.BLINK);
        }
        MilliRig.Figure figure = this.rig.figure(this.state);
        int n = figure.size();
        float[][] world = new float[n][];
        float[] alpha = new float[n];
        StringBuilder signature = new StringBuilder(this.state).append('|').append(size).append('|').append(Math.round(degrees / 5.0f)).append('|').append(this.gazeX).append(',').append(this.gazeY);
        signature.append(this.flags.keySet());
        for (int i = 0; i < n; ++i) {
            MilliRig.Props own = this.props(figure, i);
            float[] local = this.local(figure, i, own, now, signature);
            int parent = figure.parent[i];
            world[i] = parent < 0 ? local : MilliRig.multiply(world[parent], local);
            float opacity = own == null ? 1.0f : this.opacityAt(own, figure.key[i], now, signature);
            alpha[i] = (parent < 0 ? 1.0f : alpha[parent]) * opacity;
        }
        String key = signature.toString();
        if (key.equals(this.drawn) && this.pixels != null) {
            return this.pixels;
        }
        float scale = (float)size / this.rig.viewSize;
        float[] outer = new float[]{scale, 0.0f, 0.0f, scale, -this.rig.viewX * scale, -this.rig.viewY * scale};
        if (Math.abs(degrees) > 0.5f) {
            float px = 188.0f;
            float py = this.rig.viewY + this.rig.viewSize * 0.3f;
            double radians = Math.toRadians((float)Math.round(degrees / 5.0f) * 5.0f);
            float c = (float)Math.cos(radians);
            float s = (float)Math.sin(radians);
            outer = MilliRig.multiply(outer, new float[]{1.0f, 0.0f, 0.0f, 1.0f, px, py});
            outer = MilliRig.multiply(outer, new float[]{c, s, -s, c, 0.0f, 0.0f});
            outer = MilliRig.multiply(outer, new float[]{1.0f, 0.0f, 0.0f, 1.0f, -px, -py});
        }
        int[] out = new int[size * size];
        for (int i = 0; i < n; ++i) {
            int argb;
            int a;
            float[][] shape = figure.shapes[i];
            if (shape == null || alpha[i] <= 0.004f || (a = Math.round((float)((argb = figure.fill[i]) >>> 24 & 0xFF) * Math.min(1.0f, alpha[i]))) <= 0) continue;
            MilliRaster.fill(out, size, size, shape, MilliRig.multiply(outer, world[i]), a << 24 | argb & 0xFFFFFF);
        }
        this.drawn = key;
        this.pixels = out;
        return out;
    }

    private MilliRig.Props props(MilliRig.Figure figure, int i) {
        MilliRig.Props own = figure.props[i];
        for (Map.Entry<MilliRig.Flag, Long> flag : this.flags.entrySet()) {
            MilliRig.Props[] over = figure.flagged.get((Object)flag.getKey());
            if (over == null || over[i] == null) continue;
            own = over[i];
        }
        return own;
    }

    private float[] local(MilliRig.Figure figure, int i, MilliRig.Props own, long now, StringBuilder signature) {
        float[] animated;
        float[] css;
        float[] fArray = css = own == null ? null : own.transform;
        if (own != null && own.anim != null && (animated = this.transformAt(own.anim, figure.key[i], now, signature)) != null) {
            css = animated;
        }
        if (css != null) {
            return css;
        }
        if (figure.gaze[i] != 0 && (this.gazeX != 0 || this.gazeY != 0)) {
            int step = figure.gaze[i] == 1 ? 8 : 4;
            int gx = figure.gaze[i] == 1 ? this.gazeX : this.gazeX / 2 * 2;
            int gy = figure.gaze[i] == 1 ? this.gazeY : this.gazeY / 2 * 2;
            return new float[]{1.0f, 0.0f, 0.0f, 1.0f, gx * step, gy * step};
        }
        return figure.attr[i] == null ? MilliRig.identity() : figure.attr[i];
    }

    private long startOf(MilliRig.Anim anim, String part, long now) {
        String before = this.running.get(part);
        long[] since = this.started.get(part);
        if (since == null || !anim.key.equals(before)) {
            since = new long[]{this.startFor(anim, now)};
            this.started.put(part, since);
            this.running.put(part, anim.key);
        }
        return since[0];
    }

    private long startFor(MilliRig.Anim anim, long now) {
        if ("mm-blink-a".equals(anim.name) && this.blinkAt >= 0L) {
            return this.blinkAt;
        }
        for (Map.Entry<MilliRig.Flag, Long> flag : this.flags.entrySet()) {
            if (!anim.name.startsWith("pet")) continue;
            return flag.getValue();
        }
        return this.stateSince < 0L ? now : this.stateSince;
    }

    private int frameAt(MilliRig.Anim anim, MilliRig.Frames frames, String part, long now, boolean forTransform) {
        double percent;
        if (frames == null || anim.duration <= 0L) {
            return -2;
        }
        long local = now - this.startOf(anim, part, now) - anim.delay;
        if (local < 0L) {
            if ((anim.fill & 2) == 0) {
                return -2;
            }
            percent = 0.0;
        } else if (anim.iterations >= 0.0 && (double)local >= anim.iterations * (double)anim.duration) {
            if ((anim.fill & 1) == 0) {
                return -2;
            }
            percent = 100.0;
        } else {
            percent = (double)(local % anim.duration) * 100.0 / (double)anim.duration;
        }
        for (int k = frames.at.length - 1; k >= 0; --k) {
            boolean defines;
            boolean bl = forTransform ? frames.transform[k] != null : (defines = !Float.isNaN(frames.opacity[k]));
            if (!((double)frames.at[k] <= percent + 1.0E-6) || !defines) continue;
            return k;
        }
        return -1;
    }

    private float[] transformAt(MilliRig.Anim anim, String part, long now, StringBuilder signature) {
        MilliRig.Frames frames = this.rig.frames(anim.name);
        int k = this.frameAt(anim, frames, part, now, true);
        signature.append(';').append(k);
        return k >= 0 ? frames.transform[k] : null;
    }

    private float opacityAt(MilliRig.Props own, String part, long now, StringBuilder signature) {
        if (own.anim == null) {
            return own.opacity;
        }
        MilliRig.Frames frames = this.rig.frames(own.anim.name);
        int k = this.frameAt(own.anim, frames, part, now, false);
        signature.append(':').append(k);
        return k >= 0 ? frames.opacity[k] : own.opacity;
    }
}

