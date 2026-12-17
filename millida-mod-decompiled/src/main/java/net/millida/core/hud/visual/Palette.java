/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class Palette {
    public static final String SOLID = "solid";
    public static final String GRADIENT = "gradient";
    public static final String CHROMA = "chroma";
    static final long CHROMA_PERIOD_MS = 4000L;

    private Palette() {
    }

    public static String[] modes() {
        return new String[]{SOLID, "\u041e\u0434\u0438\u043d \u0446\u0432\u0435\u0442", GRADIENT, "\u0413\u0440\u0430\u0434\u0438\u0435\u043d\u0442", CHROMA, "\u0420\u0430\u0434\u0443\u0433\u0430"};
    }

    public static int pick(String mode, int first, int second, float t, long now) {
        if (CHROMA.equals(mode)) {
            float phase = (float)Math.floorMod(now, 4000L) / 4000.0f;
            return Palette.hsv(Palette.fraction(phase + t), 0.75f, 1.0f);
        }
        if (GRADIENT.equals(mode)) {
            return Palette.lerp(first, second, t);
        }
        return first;
    }

    static float fraction(float value) {
        return value - (float)Math.floor(value);
    }

    public static int lerp(int from, int to, float t) {
        float k = Math.max(0.0f, Math.min(1.0f, t));
        int a = Palette.mix(from >>> 24 & 0xFF, to >>> 24 & 0xFF, k);
        int r = Palette.mix(from >> 16 & 0xFF, to >> 16 & 0xFF, k);
        int g = Palette.mix(from >> 8 & 0xFF, to >> 8 & 0xFF, k);
        int b = Palette.mix(from & 0xFF, to & 0xFF, k);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int mix(int from, int to, float k) {
        return Math.round((float)from + (float)(to - from) * k);
    }

    public static int hsv(float hue, float saturation, float value) {
        float b;
        float g;
        float r;
        float h = Palette.fraction(hue) * 6.0f;
        int sector = (int)h;
        float f = h - (float)sector;
        float p = value * (1.0f - saturation);
        float q = value * (1.0f - saturation * f);
        float u = value * (1.0f - saturation * (1.0f - f));
        switch (sector) {
            case 0: {
                r = value;
                g = u;
                b = p;
                break;
            }
            case 1: {
                r = q;
                g = value;
                b = p;
                break;
            }
            case 2: {
                r = p;
                g = value;
                b = u;
                break;
            }
            case 3: {
                r = p;
                g = q;
                b = value;
                break;
            }
            case 4: {
                r = u;
                g = p;
                b = value;
                break;
            }
            default: {
                r = value;
                g = p;
                b = q;
            }
        }
        return 0xFF000000 | Palette.channel(r) << 16 | Palette.channel(g) << 8 | Palette.channel(b);
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255.0f)));
    }
}

