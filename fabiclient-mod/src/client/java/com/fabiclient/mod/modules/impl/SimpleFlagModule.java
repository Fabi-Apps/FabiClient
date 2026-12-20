package com.fabiclient.mod.modules.impl;

import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import java.util.function.Consumer;

public final class SimpleFlagModule extends FabiModule {
    private final String title;
    private final String desc;

    public SimpleFlagModule(
        String id,
        ModuleGroup group,
        boolean defaultEnabled,
        String title,
        String desc,
        Consumer<Builder> configure
    ) {
        super(id, group, defaultEnabled);
        this.title = title;
        this.desc = desc;
        if (configure != null) {
            configure.accept(new Builder());
        }
    }

    public SimpleFlagModule(String id, ModuleGroup group, boolean defaultEnabled, String title, String desc) {
        this(id, group, defaultEnabled, title, desc, null);
    }

    @Override
    public String fallbackTitle() { return title; }

    @Override
    public String fallbackDescription() { return desc; }

    public final class Builder {
        public Builder toggle(String key, String label, boolean def) {
            addOption(new ModuleOption.Toggle(key, "opt." + id() + "." + key, label, def));
            return this;
        }

        public Builder range(String key, String label, double min, double max, double step, double def, String suffix) {
            addOption(new ModuleOption.Range(key, "opt." + id() + "." + key, label, min, max, step, def, suffix));
            return this;
        }

        public Builder choice(String key, String label, java.util.List<String> choices, String def) {
            addOption(new ModuleOption.Choice(key, "opt." + id() + "." + key, label, choices, def));
            return this;
        }

        public Builder color(String key, String label, int def) {
            addOption(new ModuleOption.Color(key, "opt." + id() + "." + key, label, def));
            return this;
        }

        public Builder keybind(String key, String label, int defKey) {
            addOption(new ModuleOption.Keybind(key, "opt." + id() + "." + key, label, defKey));
            return this;
        }
    }
}
