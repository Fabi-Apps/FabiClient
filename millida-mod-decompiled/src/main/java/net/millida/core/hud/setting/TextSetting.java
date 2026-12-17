/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Setting;

public final class TextSetting
extends Setting<String> {
    public TextSetting(String moduleId, String id, String label, int max) {
        super(moduleId, HudOption.text(id, label, max));
    }

    @Override
    protected String read(ModuleState state) {
        return state.text(this.option.id);
    }
}

