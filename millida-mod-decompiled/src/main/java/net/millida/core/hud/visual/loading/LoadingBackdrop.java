/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import java.util.Locale;
import net.millida.core.hud.setting.Labeled;

public enum LoadingBackdrop implements Labeled
{
    VANILLA("\u041a\u0430\u043a \u0432 \u0438\u0433\u0440\u0435"),
    DARK("\u0422\u0451\u043c\u043d\u044b\u0439");

    static final int DARK_RGB = 0x131314;
    private final String label;

    private LoadingBackdrop(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return this.label;
    }

    public int rgb(int vanillaArgb) {
        return this == DARK ? 0x131314 : vanillaArgb & 0xFFFFFF;
    }

    public static LoadingBackdrop of(String stored) {
        for (LoadingBackdrop each : LoadingBackdrop.values()) {
            if (!each.name().toLowerCase(Locale.ROOT).equals(stored)) continue;
            return each;
        }
        return VANILLA;
    }
}

