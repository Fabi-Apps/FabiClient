/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import java.util.ArrayList;
import java.util.Locale;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.Setting;

public final class ModeSetting<E extends Enum<E>>
extends Setting<E> {
    private final Class<E> type;

    public ModeSetting(String moduleId, String id, String label, Class<E> type, E fallback) {
        super(moduleId, HudOption.choice(id, label, ModeSetting.key(fallback), ModeSetting.pairs(type)));
        this.type = type;
        ((HudOption.Choice)this.option).markPlus(ModeSetting.paid(type));
    }

    static <E extends Enum<E>> String[] paid(Class<E> type) {
        ArrayList<String> out = new ArrayList<String>();
        for (Enum each : (Enum[])type.getEnumConstants()) {
            if (!((Labeled)((Object)each)).plus()) continue;
            out.add(ModeSetting.key(each));
        }
        return out.toArray(new String[0]);
    }

    static String key(Enum<?> value) {
        return value.name().toLowerCase(Locale.ROOT);
    }

    static <E extends Enum<E>> String[] pairs(Class<E> type) {
        Enum[] all = (Enum[])type.getEnumConstants();
        String[] out = new String[all.length * 2];
        for (int i = 0; i < all.length; ++i) {
            out[i * 2] = ModeSetting.key(all[i]);
            out[i * 2 + 1] = ((Labeled)((Object)all[i])).label();
        }
        return out;
    }

    @Override
    protected E read(ModuleState state) {
        String stored = state.text(this.option.id);
        for (Enum each : (Enum[])this.type.getEnumConstants()) {
            if (!ModeSetting.key(each).equals(stored)) continue;
            return (E)each;
        }
        return (E)((Enum[])this.type.getEnumConstants())[0];
    }

    public boolean is(E value) {
        return this.get() == value;
    }
}

