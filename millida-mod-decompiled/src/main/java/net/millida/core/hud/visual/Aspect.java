/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual;

public final class Aspect {
    static final float MIN = 0.5f;
    static final float MAX = 2.5f;

    private Aspect() {
    }

    static float ratio(String text) {
        if (text == null) {
            return 0.0f;
        }
        int colon = text.indexOf(58);
        if (colon <= 0 || colon == text.length() - 1) {
            return 0.0f;
        }
        try {
            float width = Float.parseFloat(text.substring(0, colon));
            float height = Float.parseFloat(text.substring(colon + 1));
            return width > 0.0f && height > 0.0f ? width / height : 0.0f;
        }
        catch (NumberFormatException notRatio) {
            return 0.0f;
        }
    }

    public static float stretch(int windowWidth, int windowHeight, String format) {
        float target = Aspect.ratio(format);
        if (target <= 0.0f || windowWidth <= 0 || windowHeight <= 0) {
            return 1.0f;
        }
        float window = (float)windowWidth / (float)windowHeight;
        return Math.max(0.5f, Math.min(2.5f, window / target));
    }
}

