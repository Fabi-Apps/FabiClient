/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.hud;

import java.util.Random;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.modules.impl.visuals.Animations;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.visual.Palette;
import net.millida.core.hud.visual.fx.FxEase;

public final class ChatTyping {
    public static final String CAPABILITY = "animations.typing";
    static final int CAPACITY = 64;
    static final long SPARK_MILLIS = 650L;
    static final long PULSE_MILLIS = 420L;
    static final long STREAK_GAP_MILLIS = 1200L;
    static final long STREAK_SHOWN_MILLIS = 1600L;
    static final float GRAVITY = 140.0f;
    private static final float[] X = new float[64];
    private static final float[] Y = new float[64];
    private static final float[] VX = new float[64];
    private static final float[] VY = new float[64];
    private static final float[] HUE = new float[64];
    private static final long[] BORN = new long[64];
    private static final Random RANDOM = new Random();
    private static int next;
    private static int lastLength;
    private static long pulseAt;
    private static float pulseX;
    private static float pulseY;
    private static int streak;
    private static long typedAt;
    private static boolean offered;

    private ChatTyping() {
    }

    public static Style style() {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return Style.OFF;
        }
        if (!offered) {
            offered = true;
            hud.provide(CAPABILITY);
        }
        if (!hud.active("animations")) {
            return Style.OFF;
        }
        HudModule module = hud.registry().get("animations");
        return module instanceof Animations ? (Style)((Animations)module).typing.get() : Style.OFF;
    }

    public static void draw(HudCanvas canvas, String text, float caretX, float caretY, long now) {
        int tone;
        Style style = ChatTyping.style();
        if (style == Style.OFF || text == null) {
            lastLength = -1;
            return;
        }
        int length = text.length();
        if (lastLength >= 0 && length != lastLength) {
            ChatTyping.typed(style, length > lastLength, caretX, caretY, now);
        }
        lastLength = length;
        int accent = HudHooks.hud().theme().accentColor() | 0xFF000000;
        for (int i = 0; i < 64; ++i) {
            long age = now - BORN[i];
            if (BORN[i] == 0L || age < 0L || age > 650L) continue;
            float seconds = (float)age / 1000.0f;
            float k = (float)age / 650.0f;
            float px = X[i] + VX[i] * seconds;
            float py = Y[i] + VY[i] * seconds + 70.0f * seconds * seconds;
            tone = HUE[i] < 0.0f ? (HUE[i] < -1.5f ? -5723223 : accent) : Palette.hsv(HUE[i], 0.7f, 1.0f);
            float size = 2.6f * (1.0f - 0.45f * k);
            float fade = 1.0f - FxEase.inQuad(k);
            float halo = size * 2.4f;
            Gfx.roundRect(canvas, px - halo / 2.0f, py - halo / 2.0f, halo, halo, halo / 2.0f, Plates.alpha(tone, 0.3f * fade));
            Gfx.roundRect(canvas, px - size / 2.0f, py - size / 2.0f, size, size, size / 2.0f, Plates.alpha(tone, fade));
        }
        long pulsing = now - pulseAt;
        if ((style == Style.PULSE || style == Style.POWER) && pulseAt != Long.MIN_VALUE && pulsing >= 0L && pulsing < 420L) {
            float k = FxEase.outCubic((float)pulsing / 420.0f);
            float radius = 3.0f + 10.0f * k;
            Gfx.outline(canvas, pulseX - radius, pulseY - radius, radius * 2.0f, radius * 2.0f, radius, 1.5f, Plates.alpha(accent, 1.0f - k));
        }
        if (style == Style.POWER && streak >= 5 && now - typedAt < 1600L) {
            Hud hud = HudHooks.hud();
            String label = "x" + streak;
            float fade = 1.0f - FxEase.clamp((float)(now - typedAt - 1200L) / 400.0f);
            float pop = 1.0f + 0.25f * (1.0f - FxEase.clamp((float)(now - typedAt) / 120.0f));
            float size = 9.0f * pop;
            tone = Palette.hsv((float)(streak % 30) / 30.0f, 0.7f, 1.0f);
            hud.theme().label(canvas, label, caretX + 6.0f, caretY - 18.0f - size * 0.2f, size, true, Plates.alpha(tone, fade));
        }
    }

    private static void typed(Style style, boolean added, float x, float y, long now) {
        streak = now - typedAt <= 1200L && added ? streak + 1 : (added ? 1 : 0);
        typedAt = now;
        if (style == Style.PULSE || style == Style.POWER) {
            pulseAt = now;
            pulseX = x;
            pulseY = y;
        }
        if (style == Style.PULSE) {
            return;
        }
        int count = !added ? 4 : (style == Style.POWER ? 12 : 7);
        for (int i = 0; i < count; ++i) {
            int slot = next;
            next = (next + 1) % 64;
            ChatTyping.X[slot] = x;
            ChatTyping.Y[slot] = y;
            double angle = -1.5707963267948966 + (double)(RANDOM.nextFloat() - 0.5f) * Math.PI * (added ? 1.1 : 1.6);
            float speed = (style == Style.POWER ? 70.0f : 45.0f) * (0.5f + RANDOM.nextFloat());
            ChatTyping.VX[slot] = (float)Math.cos(angle) * speed;
            ChatTyping.VY[slot] = (float)Math.sin(angle) * speed;
            ChatTyping.HUE[slot] = !added ? -2.0f : (style == Style.SPARKS ? -1.0f : RANDOM.nextFloat());
            ChatTyping.BORN[slot] = now;
        }
    }

    static {
        lastLength = -1;
        pulseAt = Long.MIN_VALUE;
        typedAt = Long.MIN_VALUE;
    }

    public static enum Style implements Labeled
    {
        OFF("\u041d\u0435\u0442", false),
        SPARKS("\u0418\u0441\u043a\u0440\u044b", false),
        PULSE("\u041f\u0443\u043b\u044c\u0441", true),
        RAINBOW("\u0420\u0430\u0434\u0443\u0436\u043d\u044b\u0435 \u0438\u0441\u043a\u0440\u044b", true),
        POWER("\u0420\u0435\u0436\u0438\u043c \u043c\u043e\u0449\u0438", true);

        private final String label;
        private final boolean paid;

        private Style(String label, boolean paid) {
            this.label = label;
            this.paid = paid;
        }

        @Override
        public String label() {
            return this.label;
        }

        @Override
        public boolean plus() {
            return this.paid;
        }
    }
}

