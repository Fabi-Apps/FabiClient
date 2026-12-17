/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Setting;

public final class IntSetting
extends Setting<Integer> {
    public IntSetting(String moduleId, String id, String label, int min, int max, int step, int fallback, String unit) {
        super(moduleId, HudOption.range(id, label, min, max, step, fallback, unit));
    }

    @Override
    protected Integer read(ModuleState state) {
        return state.integer(this.option.id);
    }

    public int value() {
        return (Integer)this.get();
    }
}

