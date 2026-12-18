/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.loading;

import java.util.Locale;
import net.millida.core.hud.setting.Labeled;

public enum LoadingStyle implements Labeled
{
    LOGO("FabiClient"),
    BLOCKS("\u0411\u043b\u043e\u043a\u0438"),
    PICKAXE("\u041a\u0438\u0440\u043a\u0430"),
    MOJANG("Mojang");

    static final String RETIRED_PORTAL = "portal";
    private final String label;

    private LoadingStyle(String label) {
        this.label = label;
    }

    @Override
    public String label() {
        return this.label;
    }

    float introMs() {
        switch (this.ordinal()) {
            case 0: {
                return 700.0f;
            }
            case 1: {
                return 1820.0f;
            }
            case 2: {
                return 2660.0f;
            }
        }
        return 1235.0f;
    }

    float buildEnd() {
        switch (this.ordinal()) {
            case 0: {
                return 0.0f;
            }
            case 1: {
                return 910.0f;
            }
            case 2: {
                return 1900.0f;
            }
        }
        return 675.0f;
    }

    public static LoadingStyle of(String stored) {
        if (RETIRED_PORTAL.equals(stored)) {
            return PICKAXE;
        }
        for (LoadingStyle each : LoadingStyle.values()) {
            if (!each.name().toLowerCase(Locale.ROOT).equals(stored)) continue;
            return each;
        }
        return BLOCKS;
    }
}

