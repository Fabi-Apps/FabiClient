/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.menu;

import java.util.Locale;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.visual.menu.MenuSnow;

public enum MenuSnowMode implements Labeled
{
    DECEMBER("\u0422\u043e\u043b\u044c\u043a\u043e \u0432 \u0434\u0435\u043a\u0430\u0431\u0440\u0435"),
    ALWAYS("\u0412\u0441\u0435\u0433\u0434\u0430"),
    OFF("\u0412\u044b\u043a\u043b\u044e\u0447\u0435\u043d");

    private final String label;

    private MenuSnowMode(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return this.label;
    }

    public static MenuSnowMode of(String stored) {
        for (MenuSnowMode each : MenuSnowMode.values()) {
            if (!each.name().toLowerCase(Locale.ROOT).equals(stored)) continue;
            return each;
        }
        return DECEMBER;
    }

    public boolean snowing(int calendarMonth) {
        return this == ALWAYS || this == DECEMBER && MenuSnow.season(calendarMonth);
    }
}

