/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.photo;

public final class PhotoLook {
    public static final String FILTER_NONE = "none";
    public static final String FILTER_WARM = "warm";
    public static final String FILTER_COLD = "cold";
    public static final String FILTER_NOIR = "noir";
    public static final String FILTER_SEPIA = "sepia";
    public static final String FILTER_VINTAGE = "vintage";
    public static final String FILTER_VIVID = "vivid";
    public static final String[] FILTERS = new String[]{"none", "warm", "cold", "noir", "sepia", "vintage", "vivid"};
    public static final String FRAME_NONE = "none";
    public static final String FRAME_THIN = "thin";
    public static final String FRAME_POLAROID = "polaroid";
    public static final String FRAME_FILM = "film";
    public static final String[] FRAMES = new String[]{"none", "thin", "polaroid", "film"};
    public static final String FORMAT_SCREEN = "screen";
    public static final String FORMAT_STORY = "9:16";
    public static final String FORMAT_SQUARE = "1:1";
    public static final String FORMAT_PORTRAIT = "4:5";
    static final float FILM_RATIO = 2.39f;
    static final float THIN_SHARE = 0.012f;
    static final float POLAROID_SIDE_SHARE = 0.04f;
    static final float POLAROID_BOTTOM_SHARE = 0.16f;
    static final int VINTAGE_LIFT = 18;

    private PhotoLook() {
    }

    public static String next(String[] list, String current, int step) {
        int at = 0;
        for (int i = 0; i < list.length; ++i) {
            if (!list[i].equals(current)) continue;
            at = i;
            break;
        }
        return list[((at + step) % list.length + list.length) % list.length];
    }

    public static float ratio(String format) {
        if (FORMAT_STORY.equals(format)) {
            return 0.5625f;
        }
        if (FORMAT_SQUARE.equals(format)) {
            return 1.0f;
        }
        if (FORMAT_PORTRAIT.equals(format)) {
            return 0.8f;
        }
        return 0.0f;
    }

    public static int[] crop(String format, int width, int height) {
        float ratio = PhotoLook.ratio(format);
        if (ratio <= 0.0f || width <= 0 || height <= 0) {
            return new int[]{0, 0, width, height};
        }
        int w = width;
        int h = Math.round((float)w / ratio);
        if (h > height) {
            h = height;
            w = Math.round((float)h * ratio);
        }
        return new int[]{(width - w) / 2, (height - h) / 2, w, h};
    }

    public static float desaturation(String filter) {
        if (FILTER_NOIR.equals(filter) || FILTER_SEPIA.equals(filter)) {
            return 1.0f;
        }
        return FILTER_VINTAGE.equals(filter) ? 0.3f : 0.0f;
    }

    public static int previewTint(String filter) {
        if (FILTER_WARM.equals(filter)) {
            return 352297024;
        }
        if (FILTER_COLD.equals(filter)) {
            return 340430079;
        }
        if (FILTER_SEPIA.equals(filter)) {
            return 781871664;
        }
        if (FILTER_VINTAGE.equals(filter)) {
            return 518571664;
        }
        return 0;
    }

    public static int filter(String filter, int rgb) {
        int r = rgb >> 16 & 0xFF;
        int g = rgb >> 8 & 0xFF;
        int b = rgb & 0xFF;
        float luma = 0.2126f * (float)r + 0.7152f * (float)g + 0.0722f * (float)b;
        float nr = r;
        float ng = g;
        float nb = b;
        if (FILTER_WARM.equals(filter)) {
            nr = (float)r * 1.08f + 8.0f;
            ng = (float)g * 1.02f;
            nb = (float)b * 0.88f;
        } else if (FILTER_COLD.equals(filter)) {
            nr = (float)r * 0.9f;
            ng = g;
            nb = (float)b * 1.1f + 6.0f;
        } else if (FILTER_NOIR.equals(filter)) {
            float contrasted;
            nr = contrasted = (luma - 128.0f) * 1.15f + 128.0f;
            ng = contrasted;
            nb = contrasted;
        } else if (FILTER_SEPIA.equals(filter)) {
            nr = (float)r * 0.393f + (float)g * 0.769f + (float)b * 0.189f;
            ng = (float)r * 0.349f + (float)g * 0.686f + (float)b * 0.168f;
            nb = (float)r * 0.272f + (float)g * 0.534f + (float)b * 0.131f;
        } else if (FILTER_VINTAGE.equals(filter)) {
            nr = PhotoLook.mix(r, luma, 0.25f) * 0.9f + 18.0f + 6.0f;
            ng = PhotoLook.mix(g, luma, 0.25f) * 0.9f + 18.0f;
            nb = PhotoLook.mix(b, luma, 0.25f) * 0.85f + 18.0f;
        } else if (FILTER_VIVID.equals(filter)) {
            nr = luma + ((float)r - luma) * 1.3f;
            ng = luma + ((float)g - luma) * 1.3f;
            nb = luma + ((float)b - luma) * 1.3f;
        }
        return rgb & 0xFF000000 | PhotoLook.channel(nr) << 16 | PhotoLook.channel(ng) << 8 | PhotoLook.channel(nb);
    }

    static float mix(float from, float to, float share) {
        return from + (to - from) * share;
    }

    static int channel(float value) {
        return value <= 0.0f ? 0 : (value >= 255.0f ? 255 : Math.round(value));
    }
}

