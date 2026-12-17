/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.viewmodel.config;

import net.millida.mod.actions.viewmodel.config.ViewmodelConfig;
import net.millida.mod.actions.viewmodel.config.ViewmodelSetting;

public final class ConfigManager {
    private static final ViewmodelConfig CONFIG = new ViewmodelConfig();

    private ConfigManager() {
    }

    public static ViewmodelConfig get() {
        return CONFIG;
    }

    public static void apply(float[] hands) {
        CONFIG.setEnabled(hands != null);
        if (hands == null) {
            return;
        }
        for (ViewmodelSetting setting : ViewmodelSetting.VALUES) {
            float value = hands[setting.ordinal()];
            CONFIG.set(0, setting, value);
            CONFIG.set(1, setting, value);
        }
    }
}

