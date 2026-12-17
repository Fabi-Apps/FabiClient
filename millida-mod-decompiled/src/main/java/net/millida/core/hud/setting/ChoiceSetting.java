/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Setting;

public final class ChoiceSetting
extends Setting<String> {
    public ChoiceSetting(String moduleId, String id, String label, String fallback, String ... pairs) {
        super(moduleId, HudOption.choice(id, label, fallback, pairs));
    }

    public ChoiceSetting plus(String ... ids) {
        ((HudOption.Choice)this.option).markPlus(ids);
        return this;
    }

    @Override
    protected String read(ModuleState state) {
        return state.text(this.option.id);
    }
}

