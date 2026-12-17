/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Setting;

public final class ColorSetting
extends Setting<Integer> {
    public ColorSetting(String moduleId, String id, String label, int fallback, int ... presets) {
        super(moduleId, HudOption.color(id, label, fallback, presets));
    }

    @Override
    protected Integer read(ModuleState state) {
        return state.integer(this.option.id);
    }

    public int argb() {
        return (Integer)this.get();
    }
}

