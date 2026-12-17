/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.modules.impl.visuals;

import net.millida.core.hud.HudModule;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.Palette;

abstract class Visual
extends HudModule {
    private static final int[] PRESETS = new int[]{-10566067, -10566401, -4748033, -37986, -11170, -38050, -1};

    Visual() {
    }

    final ChoiceSetting colorMode(String fallback) {
        return this.choice("colorMode", "\u041e\u043a\u0440\u0430\u0441\u043a\u0430", fallback, Palette.modes());
    }

    final ColorSetting tint(String optionId, String label, int fallback) {
        return this.color(optionId, label, fallback, PRESETS);
    }

    final IntSetting offset(String optionId, String label) {
        return this.slider(optionId, label, -50, 50, 2, 0, "");
    }

    final IntSetting angle(String optionId, String label) {
        return this.slider(optionId, label, -90, 90, 5, 0, "\u00b0");
    }
}

