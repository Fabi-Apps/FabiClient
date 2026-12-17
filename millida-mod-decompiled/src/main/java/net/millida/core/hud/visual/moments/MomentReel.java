/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.moments;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.moments.Moments;

public final class MomentReel {
    public static final String CARD = "card";
    public static final String FULL = "full";
    public static final String STRIP = "strip";
    static final long FADE_IN_MS = 250L;
    static final long HOLD_MS = 500L;
    static final long FADE_OUT_MS = 450L;
    static final float CROSS_SHARE = 0.35f;
    static final float ZOOM = 0.06f;
    static final float CARD_HEIGHT_SHARE = 0.3f;
    static final float CARD_BOTTOM_SHARE = 0.05f;
    static final float FULL_ALPHA = 0.85f;
    static final int STRIP_VISIBLE = 5;
    static final int BORDER = 2;
    static final int PAPER = 0xFFFFFF;
    static final int SHADOW = 0;
    static final int SLOTS = 2;
    static final int STRIP_SLOTS = 7;
    private final Object[] textures = new Object[2];
    private final Moments.Frame[] loaded = new Moments.Frame[2];
    private final Object[] stripTextures = new Object[7];
    private final Moments.Frame[] stripLoaded = new Moments.Frame[7];
    private List<Moments.Frame> frames = Collections.emptyList();
    private long startedAt = Long.MIN_VALUE;
    private long duration;

    public void start(List<Moments.Frame> list, long now, long durationMs) {
        this.frames = list == null ? Collections.emptyList() : new ArrayList<Moments.Frame>(list);
        this.startedAt = this.frames.isEmpty() ? Long.MIN_VALUE : now;
        this.duration = Math.max(1000L, durationMs);
    }

    public void stop() {
        this.startedAt = Long.MIN_VALUE;
        this.frames = Collections.emptyList();
    }

    public boolean playing(long now) {
        return this.startedAt != Long.MIN_VALUE && now >= this.startedAt && now - this.startedAt < this.duration + 500L + 450L;
    }

    float envelope(long age) {
        float in = FxEase.clamp((float)age / 250.0f);
        long outFrom = this.duration + 500L;
        float out = age <= outFrom ? 1.0f : 1.0f - FxEase.clamp((float)(age - outFrom) / 450.0f);
        return FxEase.outQuad(in) * out;
    }

    static float position(long age, long duration, int count) {
        if (count <= 1) {
            return 0.0f;
        }
        float t = Math.min(1.0f, Math.max(0.0f, (float)age / (float)duration));
        return Math.min((float)count - 1.0f, t * (float)count);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void draw(HudCanvas canvas, int width, int height, String style, long now) {
        float shown;
        float cross;
        if (!this.playing(now) || this.frames.isEmpty()) {
            return;
        }
        long age = now - this.startedAt;
        float alpha = this.envelope(age);
        if (alpha <= 0.004f) {
            return;
        }
        float at = MomentReel.position(age, this.duration, this.frames.size());
        int index = (int)Math.floor(at);
        float local = at - (float)index;
        float f = cross = index + 1 < this.frames.size() ? FxEase.clamp((local - 0.65f) / 0.35f) : 0.0f;
        if (STRIP.equals(style)) {
            this.strip(canvas, width, height, at, alpha);
            return;
        }
        Moments.Frame current = this.frames.get(index);
        float frameHeight = FULL.equals(style) ? (float)height : (float)height * 0.3f;
        float frameWidth = frameHeight * (float)current.width / (float)current.height;
        if (FULL.equals(style) && frameWidth < (float)width) {
            frameWidth = width;
            frameHeight = (float)(width * current.height) / (float)current.width;
        }
        float x = ((float)width - frameWidth) / 2.0f;
        float y = FULL.equals(style) ? ((float)height - frameHeight) / 2.0f : (float)height - frameHeight - (float)height * 0.05f;
        float f2 = shown = FULL.equals(style) ? alpha * 0.85f : alpha;
        if (!FULL.equals(style)) {
            canvas.fill(Math.round(x) - 2 - 1, Math.round(y) - 2 + 2, Math.round(x + frameWidth) + 2 + 1, Math.round(y + frameHeight) + 2 + 3, MomentReel.argb(0, shown * 0.35f));
            canvas.fill(Math.round(x) - 2, Math.round(y) - 2, Math.round(x + frameWidth) + 2, Math.round(y + frameHeight) + 2, MomentReel.argb(0xFFFFFF, shown));
            canvas.clip(Math.round(x), Math.round(y), Math.round(x + frameWidth), Math.round(y + frameHeight));
        }
        try {
            this.picture(canvas, index % 2, current, x, y, frameWidth, frameHeight, local, shown * (1.0f - cross));
            if (cross > 0.0f) {
                Moments.Frame following = this.frames.get(index + 1);
                this.picture(canvas, (index + 1) % 2, following, x, y, frameWidth, frameHeight, 0.0f, shown * cross);
            }
        }
        finally {
            if (!FULL.equals(style)) {
                canvas.unclip();
            }
        }
    }

    private void strip(HudCanvas canvas, int width, int height, float at, float alpha) {
        float thumbHeight = (float)height * 0.3f * 0.6f;
        Moments.Frame first = this.frames.get(0);
        float thumbWidth = thumbHeight * (float)first.width / (float)first.height;
        float gap = 6.0f;
        float y = (float)height - thumbHeight - (float)height * 0.05f;
        float centre = (float)width / 2.0f - thumbWidth / 2.0f;
        int from = Math.max(0, (int)Math.floor(at) - 2);
        int to = Math.min(this.frames.size() - 1, from + 5);
        for (int i = from; i <= to; ++i) {
            float offset = ((float)i - at) * (thumbWidth + gap);
            float x = centre + offset;
            float near = 1.0f - Math.min(1.0f, Math.abs((float)i - at) / 3.0f);
            float shown = alpha * (0.35f + 0.65f * near);
            canvas.fill(Math.round(x) - 2, Math.round(y) - 2, Math.round(x + thumbWidth) + 2, Math.round(y + thumbHeight) + 2, MomentReel.argb(0xFFFFFF, shown));
            Moments.Frame frame = this.frames.get(i);
            Object texture = this.texture(canvas, true, i % 7, frame);
            if (texture == null) continue;
            canvas.push();
            canvas.translate(x, y);
            canvas.scale(thumbWidth / (float)frame.width);
            canvas.image(texture, 0, 0, frame.width, frame.height, MomentReel.argb(0xFFFFFF, shown));
            canvas.pop();
        }
    }

    private void picture(HudCanvas canvas, int slot, Moments.Frame frame, float x, float y, float w, float h, float progress, float alpha) {
        if (alpha <= 0.004f) {
            return;
        }
        Object texture = this.texture(canvas, false, slot, frame);
        if (texture == null) {
            return;
        }
        float zoom = 1.0f + 0.06f * FxEase.inOutSine(FxEase.clamp(progress));
        float zw = w * zoom;
        float zh = h * zoom;
        canvas.push();
        canvas.translate(x - (zw - w) / 2.0f, y - (zh - h) / 2.0f);
        canvas.scale(zw / (float)frame.width);
        canvas.image(texture, 0, 0, frame.width, frame.height, MomentReel.argb(0xFFFFFF, alpha));
        canvas.pop();
    }

    private Object texture(HudCanvas canvas, boolean wide, int slot, Moments.Frame frame) {
        Object made;
        Moments.Frame[] marks;
        Object[] store = wide ? this.stripTextures : this.textures;
        Moments.Frame[] frameArray = marks = wide ? this.stripLoaded : this.loaded;
        if (store[slot] != null && marks[slot] == frame) {
            return store[slot];
        }
        String key = "millida.moments." + (wide ? "strip." : "card.") + slot;
        Moments.Frame before = marks[slot];
        if (store[slot] != null && before != null && before.width == frame.width && before.height == frame.height && canvas.textureUpdate(store[slot], key, frame.width, frame.height, frame.argb)) {
            marks[slot] = frame;
            return store[slot];
        }
        store[slot] = made = canvas.texture(key, frame.width, frame.height, frame.argb);
        marks[slot] = made == null ? null : frame;
        return made;
    }

    static int argb(int rgb, float alpha) {
        int a = Math.round(FxEase.clamp(alpha) * 255.0f);
        return a << 24 | rgb & 0xFFFFFF;
    }
}

