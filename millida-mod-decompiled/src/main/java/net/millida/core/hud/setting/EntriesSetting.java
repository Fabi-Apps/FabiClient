/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import net.millida.core.hud.EntryList;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Setting;

public final class EntriesSetting
extends Setting<EntryList> {
    public EntriesSetting(String moduleId, String id, String label, String item, String help, int max, int legacySlots, HudOption.Field ... fields) {
        super(moduleId, HudOption.entries(id, label, item, help, max, legacySlots, fields));
    }

    public HudOption.Entries entries() {
        return (HudOption.Entries)this.option;
    }

    @Override
    protected EntryList read(ModuleState state) {
        return state.entries(this.option.id);
    }
}

