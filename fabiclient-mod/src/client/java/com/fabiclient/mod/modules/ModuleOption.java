package com.fabiclient.mod.modules;

import java.util.List;

public sealed interface ModuleOption permits
    ModuleOption.Toggle,
    ModuleOption.Range,
    ModuleOption.Choice,
    ModuleOption.Color,
    ModuleOption.Keybind {

    String key();
    String labelKey();
    String fallbackLabel();

    record Toggle(String key, String labelKey, String fallbackLabel, boolean defaultValue) implements ModuleOption {}

    record Range(String key, String labelKey, String fallbackLabel, double min, double max, double step, double defaultValue, String suffix) implements ModuleOption {}

    record Choice(String key, String labelKey, String fallbackLabel, List<String> choices, String defaultValue) implements ModuleOption {}

    record Color(String key, String labelKey, String fallbackLabel, int defaultValue) implements ModuleOption {}

    record Keybind(String key, String labelKey, String fallbackLabel, int defaultKey) implements ModuleOption {}
}
