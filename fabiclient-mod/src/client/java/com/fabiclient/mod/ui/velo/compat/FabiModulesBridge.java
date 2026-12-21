/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.compat;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.modules.veloapi.ConfigField;
import com.fabiclient.mod.modules.veloapi.Configurable;
import com.fabiclient.mod.modules.veloapi.Module;
import com.fabiclient.mod.modules.veloapi.ModuleCategory;
import com.fabiclient.mod.modules.veloapi.ModuleRegistry;
import com.fabiclient.mod.modules.veloapi.SafetyTag;

import java.util.ArrayList;
import java.util.List;

/**
 * Bridges FabiClient's own module system ({@link FabiModule}) onto the ported Velo
 * module API ({@link Module}) so the ported Velo drawer, module pages and quick
 * toggles list FabiClient's real modules.
 *
 * <p>Ported from Velo Client (MIT) - see THIRD_PARTY_NOTICES.md.
 */
public final class FabiModulesBridge {

    private FabiModulesBridge() {
    }

    /** Registers every FabiClient module into the ported Velo registry (call once at client init). */
    public static void init() {
        for (FabiModule mod : FabiClientMod.modules().all()) {
            ModuleRegistry.register(new Adapter(mod));
        }
    }

    private static ModuleCategory categoryOf(ModuleGroup group) {
        return switch (group) {
            case VISUALS -> ModuleCategory.RENDERING;
            case HUD -> ModuleCategory.HUD;
            case COMBAT -> ModuleCategory.PVP;
            case PLAYER -> ModuleCategory.QOL;
            case WORLD -> ModuleCategory.SERVER_TOOLS;
            case UTILITY -> ModuleCategory.QOL;
        };
    }

    private static SafetyTag safetyOf(FabiModule mod) {
        return mod.group() == ModuleGroup.COMBAT ? SafetyTag.CHECK_SERVER_RULES : SafetyTag.ALWAYS_SAFE;
    }

    /** Wraps one FabiModule as a Velo Module + Configurable. */
    public static final class Adapter implements Module, Configurable {

        private final FabiModule mod;

        Adapter(FabiModule mod) {
            this.mod = mod;
        }

        public FabiModule fabi() {
            return mod;
        }

        @Override
        public String id() {
            return mod.id();
        }

        @Override
        public String displayName() {
            return mod.displayName(FabiClientMod.lang());
        }

        @Override
        public String description() {
            return mod.description(FabiClientMod.lang());
        }

        @Override
        public ModuleCategory category() {
            return categoryOf(mod.group());
        }

        @Override
        public SafetyTag safetyTag() {
            return safetyOf(mod);
        }

        @Override
        public boolean defaultEnabled() {
            return mod.isHudElement();
        }

        @Override
        public boolean isEnabled() {
            return mod.isEnabled();
        }

        @Override
        public void setEnabled(boolean enabled) {
            mod.setEnabled(enabled);
            FabiClientMod.saveConfig();
        }

        @Override
        public List<ConfigField> configFields() {
            List<ConfigField> out = new ArrayList<>();
            for (ModuleOption opt : mod.options()) {
                out.add(fieldOf(opt));
            }
            return out;
        }

        private String labelOf(ModuleOption opt) {
            return FabiClientMod.lang().trOr(opt.labelKey(), opt.fallbackLabel());
        }

        private ConfigField fieldOf(ModuleOption opt) {
            if (opt instanceof ModuleOption.Toggle t) {
                return new ConfigField.ToggleField(labelOf(t), () -> mod.boolOpt(t.key(), t.defaultValue()),
                        v -> mod.state().setOpt(t.key(), v));
            }
            if (opt instanceof ModuleOption.Range r) {
                return new ConfigField.SliderField(labelOf(r), r.min(), r.max(), () -> mod.numOpt(r.key(), r.defaultValue()),
                        v -> mod.state().setOpt(r.key(), v), v -> r.suffix().isEmpty() ? String.valueOf(Math.round(v)) : Math.round(v) + r.suffix());
            }
            if (opt instanceof ModuleOption.Choice c) {
                return new ConfigField.ChoiceField(labelOf(c), c.choices(), () -> mod.strOpt(c.key(), c.defaultValue()),
                        v -> mod.state().setOpt(c.key(), v));
            }
            if (opt instanceof ModuleOption.Color col) {
                return new ConfigField.ColorField(labelOf(col), () -> mod.intOpt(col.key(), col.defaultValue()),
                        v -> mod.state().setOpt(col.key(), v), false);
            }
            if (opt instanceof ModuleOption.Keybind k) {
                int code = mod.intOpt(k.key(), k.defaultKey());
                String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(code, 0);
                return new ConfigField.KeybindField(labelOf(k),
                        () -> name != null && !name.isEmpty() ? name.toUpperCase() : "Key" + code,
                        () -> mod.intOpt(k.key(), k.defaultKey()),
                        code2 -> mod.state().setOpt(k.key(), code2));
            }
            throw new IllegalStateException("Unknown option " + opt);
        }
    }
}
