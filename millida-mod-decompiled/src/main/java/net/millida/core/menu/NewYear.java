/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.menu.Ds;
import net.millida.core.pass.SeasonPass;

final class NewYear {
    private static final int CORD = -14730457;
    private static final int CAP = -7696490;
    private static final int[] BULBS = new int[]{-45747, -14020, -12136070, -11688193};
    private static final int SNOW = -1774347;
    private static final int SNOW_TOP = -1;
    private static final int SNOW_SHADE = -3680796;
    static final float DRIFT_MAX = 40.0f;

    private NewYear() {
    }

    static boolean on() {
        String forced = System.getProperty("millida.newyear", System.getenv("MILLIDA_NEWYEAR"));
        if (forced != null) {
            return Boolean.parseBoolean(forced);
        }
        try {
            SeasonPass pass = SeasonPass.get();
            if (pass == null) {
                return false;
            }
            pass.refresh(System.currentTimeMillis(), false);
            return pass.newYear();
        }
        catch (RuntimeException broken) {
            return false;
        }
    }

    static void paint(Ds d, long millis) {
        NewYear.snow(d, millis);
        NewYear.drift(d);
        NewYear.garland(d, millis);
    }

    static void snow(Ds d, long millis) {
        int count = (int)Math.max(24.0f, Math.min(160.0f, d.width * d.height / 9000.0f));
        float t = (float)(millis % 86400000L) / 1000.0f;
        for (int i = 0; i < count; ++i) {
            int seed = NewYear.hash(i, 7919);
            float speed = 14.0f + (float)(NewYear.hash(i, 31) >>> 3 & 0xF) * 1.6f;
            float y = ((float)(seed >>> 16 & 0xFFFF) / 65536.0f * d.height + speed * t) % d.height;
            float x = (float)(seed & 0xFFFF) / 65536.0f * d.width + (float)Math.sin(t * 0.5f + (float)(i % 13)) * 8.0f;
            float size = (NewYear.hash(i, 5) & 3) == 0 ? 4.0f : ((NewYear.hash(i, 5) & 1) == 0 ? 3.0f : 2.0f);
            int alpha = 96 + (NewYear.hash(i, 11) >>> 2 & 7) * 20;
            d.rect(x, y, size, size, alpha << 24 | 0xFFFFFF);
        }
    }

    static float driftHeight(float x, float width) {
        float span = 260.0f;
        int k = (int)Math.floor(x / span);
        float h = 12.0f;
        for (int i = k - 1; i <= k + 1; ++i) {
            float centre = (float)i * span + span / 2.0f + (float)((NewYear.hash(i, 17) & 0x3F) - 32);
            float peak = 18.0f + (float)(NewYear.hash(i, 23) & 0xF) * 1.4f;
            float r = (x - centre) / (span * 0.62f);
            if (!(Math.abs(r) < 1.0f)) continue;
            h = Math.max(h, peak * (1.0f - r * r));
        }
        return Math.max(8.0f, Math.min(40.0f, (float)Math.round(h / 3.0f) * 3.0f));
    }

    static void drift(Ds d) {
        float step = 6.0f;
        for (float x = 0.0f; x < d.width; x += step) {
            float h = NewYear.driftHeight(x + step / 2.0f, d.width);
            float top = d.height - h;
            d.rect(x, top, step, h, -1774347);
            d.rect(x, top, step, 3.0f, -1);
            d.rect(x, d.height - Math.min(h, 6.0f), step, Math.min(h, 6.0f), -3680796);
        }
    }

    static float sag(float x, float span) {
        float t = x % span / span;
        return 4.0f + 64.0f * t * (1.0f - t);
    }

    static void garland(Ds d, long millis) {
        float span = 240.0f;
        for (float x = 0.0f; x < d.width; x += 3.0f) {
            d.rect(x, NewYear.sag(x, span), 3.0f, 3.0f, -14730457);
        }
        int phase = (int)(millis / 700L) & 1;
        int index = 0;
        float x = 30.0f;
        while (x < d.width - 8.0f) {
            float y = NewYear.sag(x, span) + 3.0f;
            int color = BULBS[index % BULBS.length];
            boolean lit = (index & 1) == phase;
            d.rect(x - 3.0f, y, 6.0f, 4.0f, -7696490);
            if (lit) {
                d.rect(x - 10.0f, y, 20.0f, 22.0f, color & 0xFFFFFF | 0x2C000000);
            }
            d.rect(x - 5.0f, y + 4.0f, 10.0f, 13.0f, lit ? color : NewYear.dim(color));
            d.rect(x - 3.0f, y + 6.0f, 2.0f, 4.0f, lit ? -855638017 : 0x55FFFFFF);
            x += 60.0f;
            ++index;
        }
    }

    static int hash(int a, int b) {
        int h = a * 73856093 ^ b * 19349663;
        h ^= h >>> 13;
        return (h *= 1540483477) ^ h >>> 15;
    }

    static int dim(int argb) {
        int r = (argb >> 16 & 0xFF) * 11 / 20;
        int g = (argb >> 8 & 0xFF) * 11 / 20;
        int b = (argb & 0xFF) * 11 / 20;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }
}

