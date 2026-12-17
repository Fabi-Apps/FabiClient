/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Setting;

public final class KeySetting
extends Setting<String> {
    public KeySetting(String moduleId, String id, String label) {
        super(moduleId, HudOption.key(id, label));
    }

    public KeySetting(String moduleId, String id, String label, String fallback) {
        super(moduleId, HudOption.key(id, label, fallback));
    }

    @Override
    protected String read(ModuleState state) {
        return state.text(this.option.id);
    }
}

