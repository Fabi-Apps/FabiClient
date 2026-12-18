/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.post;

public final class ColorFilter {
    public static final String OFF = "off";
    public static final String PROTAN = "protan";
    public static final String DEUTAN = "deutan";
    public static final String TRITAN = "tritan";
    public static final String GRAY = "gray";
    private static final float[] PROTAN_SEEN = new float[]{0.152286f, 1.052583f, -0.204868f, 0.114503f, 0.786281f, 0.099216f, -0.003882f, -0.048116f, 1.051998f};
    private static final float[] DEUTAN_SEEN = new float[]{0.367322f, 0.860646f, -0.227968f, 0.280085f, 0.672501f, 0.047413f, -0.01182f, 0.04294f, 0.968881f};
    private static final float[] TRITAN_SEEN = new float[]{1.255528f, -0.076749f, -0.178779f, -0.078411f, 0.930809f, 0.147602f, 0.004733f, 0.691367f, 0.3039f};
    private static final float[] WARM_SHIFT = new float[]{0.0f, 0.0f, 0.0f, 0.7f, 1.0f, 0.0f, 0.7f, 0.0f, 1.0f};
    private static final float[] COOL_SHIFT = new float[]{1.0f, 0.0f, 0.7f, 0.0f, 1.0f, 0.7f, 0.0f, 0.0f, 0.0f};
    private static final float[] IDENTITY = new float[]{1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f};

    private ColorFilter() {
    }

    public static String[] choices() {
        return new String[]{PROTAN, "\u041a\u0440\u0430\u0441\u043d\u044b\u0439 (\u043f\u0440\u043e\u0442\u0430\u043d\u043e\u043f\u0438\u044f)", DEUTAN, "\u0417\u0435\u043b\u0451\u043d\u044b\u0439 (\u0434\u0435\u0439\u0442\u0435\u0440\u0430\u043d\u043e\u043f\u0438\u044f)", TRITAN, "\u0421\u0438\u043d\u0438\u0439 (\u0442\u0440\u0438\u0442\u0430\u043d\u043e\u043f\u0438\u044f)", GRAY, "\u0427\u0451\u0440\u043d\u043e-\u0431\u0435\u043b\u044b\u0439"};
    }

    public static boolean known(String mode) {
        return PROTAN.equals(mode) || DEUTAN.equals(mode) || TRITAN.equals(mode) || GRAY.equals(mode);
    }

    public static void matrix(String mode, float share, float[] out) {
        float[] full = ColorFilter.full(mode);
        float t = share < 0.0f ? 0.0f : (share > 1.0f ? 1.0f : share);
        for (int i = 0; i < 9; ++i) {
            out[i] = IDENTITY[i] + (full[i] - IDENTITY[i]) * t;
        }
    }

    private static float[] full(String mode) {
        float[] seen;
        if (GRAY.equals(mode)) {
            return new float[]{0.2126f, 0.7152f, 0.0722f, 0.2126f, 0.7152f, 0.0722f, 0.2126f, 0.7152f, 0.0722f};
        }
        Object object = PROTAN.equals(mode) ? PROTAN_SEEN : (DEUTAN.equals(mode) ? DEUTAN_SEEN : (seen = (float[])((Object)(TRITAN.equals(mode) ? TRITAN_SEEN : null))));
        if (seen == null) {
            return IDENTITY;
        }
        float[] shift = TRITAN.equals(mode) ? COOL_SHIFT : WARM_SHIFT;
        float[] lost = new float[9];
        for (int i = 0; i < 9; ++i) {
            lost[i] = IDENTITY[i] - seen[i];
        }
        float[] out = new float[9];
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 3; ++column) {
                float sum = IDENTITY[row * 3 + column];
                for (int k = 0; k < 3; ++k) {
                    sum += shift[row * 3 + k] * lost[k * 3 + column];
                }
                out[row * 3 + column] = sum;
            }
        }
        return out;
    }

    public static void apply(String mode, float share, float[] grade, int at) {
        float[] filter = new float[9];
        ColorFilter.matrix(mode, share, filter);
        float[] a = new float[9];
        System.arraycopy(grade, at, a, 0, 9);
        float[] b = new float[]{grade[at + 9], grade[at + 10], grade[at + 11]};
        for (int row = 0; row < 3; ++row) {
            for (int column = 0; column < 3; ++column) {
                grade[at + row * 3 + column] = filter[row * 3] * a[column] + filter[row * 3 + 1] * a[3 + column] + filter[row * 3 + 2] * a[6 + column];
            }
            grade[at + 9 + row] = filter[row * 3] * b[0] + filter[row * 3 + 1] * b[1] + filter[row * 3 + 2] * b[2];
        }
    }
}

