/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Setting;

public final class BoolSetting
extends Setting<Boolean> {
    public BoolSetting(String moduleId, String id, String label, boolean fallback) {
        super(moduleId, HudOption.toggle(id, label, fallback));
    }

    @Override
    protected Boolean read(ModuleState state) {
        return state.bool(this.option.id);
    }

    public boolean on() {
        return (Boolean)this.get();
    }
}

