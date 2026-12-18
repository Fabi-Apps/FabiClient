/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.combat;

import net.millida.core.hud.HudContext;
import net.millida.core.hud.modules.impl.Plates;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class RollingNumber {
    static final int DIGITS = 4;
    static final float ROLL_SECONDS = 0.28f;
    static final float FADE_SECONDS = 0.22f;
    static final float DROP = 6.0f;
    private final char[] shown = new char[4];
    private final float[] from = new float[4];
    private final long[] changedAt = new long[4];
    private int last = -1;

    RollingNumber() {
    }

    void follow(int value, long now, boolean instant) {
        int i;
        String text = String.valueOf(Math.max(0, value));
        char[] digits = new char[4];
        for (i = 0; i < 4; ++i) {
            int at = i - (4 - text.length());
            digits[i] = at >= 0 ? (char)text.charAt(at) : 32;
        }
        if (this.last < 0 || instant) {
            for (i = 0; i < 4; ++i) {
                this.shown[i] = digits[i];
                this.from[i] = 0.0f;
                this.changedAt[i] = now - 1000L;
            }
        } else if (value != this.last) {
            boolean falling = value < this.last;
            for (int i2 = 0; i2 < 4; ++i2) {
                if (digits[i2] == this.shown[i2]) continue;
                this.shown[i2] = digits[i2];
                this.from[i2] = falling ? 6.0f : -6.0f;
                this.changedAt[i2] = now;
            }
        }
        this.last = value;
    }

    void draw(HudContext context, float centreX, float y, float size, int color) {
        String text = this.text();
        float x = centreX - Plates.labelWidth(context, text, size, true) / 2.0f;
        int skip = 4 - text.length();
        for (int i = 0; i < text.length(); ++i) {
            int slot = skip + i;
            float seconds = (float)(context.now - this.changedAt[slot]) / 1000.0f;
            float t = Math.min(1.0f, seconds / 0.28f);
            float ease = 1.0f - (1.0f - t) * (1.0f - t) * (1.0f - t);
            float fade = (float)Math.sin((double)Math.min(1.0f, seconds / 0.22f) * Math.PI * 0.5);
            String digit = text.substring(i, i + 1);
            context.theme.label(context.canvas, digit, x, y + this.from[slot] * (1.0f - ease), size, true, Plates.alpha(color, fade));
            x += Plates.labelWidth(context, digit, size, true);
        }
    }

    private String text() {
        return this.last < 0 ? "0" : String.valueOf(this.last);
    }
}

