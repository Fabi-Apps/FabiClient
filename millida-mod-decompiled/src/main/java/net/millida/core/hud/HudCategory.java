/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.Locale;
import net.millida.core.i18n.Lang;

public enum HudCategory {
    INFO("\u0418\u043d\u0444\u043e\u0440\u043c\u0430\u0446\u0438\u044f"),
    PVP("\u0411\u043e\u0439"),
    MOVEMENT("\u0414\u0432\u0438\u0436\u0435\u043d\u0438\u0435"),
    VISUAL("\u0412\u0438\u0434"),
    CAMERA("\u041a\u0430\u043c\u0435\u0440\u0430"),
    CHAT("\u0427\u0430\u0442");

    public final String label;

    private HudCategory(String label) {
        this.label = label;
    }

    public String title() {
        return Lang.or("category." + this.name().toLowerCase(Locale.ROOT), this.label);
    }
}

