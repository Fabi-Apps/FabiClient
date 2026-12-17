/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.Locale;
import net.millida.core.hud.HudModule;
import net.millida.core.i18n.Lang;

public enum HudGroup {
    VISUALS("\u0412\u0438\u0437\u0443\u0430\u043b\u044b"),
    HUD("HUD"),
    UTILITIES("\u0423\u0442\u0438\u043b\u0438\u0442\u044b"),
    OPTIMIZATION("\u041e\u043f\u0442\u0438\u043c\u0438\u0437\u0430\u0446\u0438\u044f");

    public final String label;

    private HudGroup(String label) {
        this.label = label;
    }

    public String title() {
        return Lang.or("group." + this.name().toLowerCase(Locale.ROOT), this.label);
    }

    public static HudGroup of(HudModule module) {
        return module.group();
    }
}

