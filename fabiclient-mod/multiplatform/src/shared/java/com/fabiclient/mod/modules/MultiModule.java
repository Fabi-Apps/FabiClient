package com.fabiclient.mod.modules;

import com.fabiclient.mod.core.FabiConfig;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class MultiModule {
    private final String id;
    private final String name;
    private final String description;
    private final ModuleGroup group;
    private final boolean hudElement;
    private final FabiConfig.ModuleConfig state;
    private final List<ModuleOption> options = new ArrayList<>();

    public MultiModule(
            String id,
            String name,
            String description,
            ModuleGroup group,
            boolean hudElement,
            FabiConfig.ModuleConfig state) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.group = group;
        this.hudElement = hudElement;
        this.state = state;
    }

    public MultiModule addBool(String key, String label, boolean def) {
        options.add(new ModuleOption.Toggle(key, "opt." + id + "." + key, label, def));
        return this;
    }

    public MultiModule addInt(String key, String label, int def, int min, int max, int step, String suffix) {
        options.add(new ModuleOption.Range(key, "opt." + id + "." + key, label, min, max, step, def, suffix));
        return this;
    }

    public MultiModule addChoice(String key, String label, String def, List<String> choices) {
        options.add(new ModuleOption.Choice(key, "opt." + id + "." + key, label, choices, def));
        return this;
    }

    public String id() { return id; }
    public String name() { return name; }
    public String description() { return description; }
    public ModuleGroup group() { return group; }
    public boolean isHudElement() { return hudElement; }
    public boolean isEnabled() { return state.enabled; }
    public void setEnabled(boolean enabled) { state.enabled = enabled; }
    public FabiConfig.ModuleConfig state() { return state; }
    public List<ModuleOption> options() { return Collections.unmodifiableList(options); }

    public boolean boolOpt(String key, boolean def) { return state.boolOpt(key, def); }
    public int intOpt(String key, int def) { return state.intOpt(key, def); }
    public double doubleOpt(String key, double def) { return state.numOpt(key, def); }
    public String strOpt(String key, String def) { return state.strOpt(key, def); }
    public void setOpt(String key, Object val) { state.setOpt(key, val); }
}
