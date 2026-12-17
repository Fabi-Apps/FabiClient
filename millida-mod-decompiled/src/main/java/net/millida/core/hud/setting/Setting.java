/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.setting;

import java.util.concurrent.Callable;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;

public abstract class Setting<T> {
    protected final String moduleId;
    protected final HudOption option;

    protected Setting(String moduleId, HudOption option) {
        this.moduleId = moduleId;
        this.option = option;
    }

    public final HudOption option() {
        return this.option;
    }

    public final String id() {
        return this.option.id;
    }

    protected abstract T read(ModuleState var1);

    public final T fallback() {
        return (T)this.option.defaultValue();
    }

    public final T get() {
        ModuleState state = HudHooks.state(this.moduleId);
        return state == null ? this.fallback() : this.read(state);
    }

    public final T get(HudContext context) {
        return this.read(context.state);
    }

    public final void set(T value) {
        ModuleState state = HudHooks.state(this.moduleId);
        if (state != null) {
            state.set(this.option.id, value);
        }
    }

    public final Setting<T> visibleWhen(Callable<Boolean> condition) {
        this.option.visibleWhen(condition);
        return this;
    }
}

