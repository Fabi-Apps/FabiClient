/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

import net.millida.core.font.GameFont;

public final class FontSwitch {
    public static final int SETTLE_TICKS = 40;
    static final String OFF = "off";
    private String seen;
    private int steady;
    private String applied;

    public static String wish(GameFont font, int oversample) {
        return font.id + "@" + oversample;
    }

    public boolean due(String wish) {
        String key;
        String string = key = wish == null ? OFF : wish;
        if (!key.equals(this.seen)) {
            this.seen = key;
            this.steady = 0;
        } else if (this.steady < 40) {
            ++this.steady;
        }
        return this.steady >= 40 && !key.equals(this.applied);
    }

    public void applied(String wish) {
        this.applied = wish == null ? OFF : wish;
    }
}

