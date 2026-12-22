/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.compat;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.modules.fabiapi.ConfigField;
import com.fabiclient.mod.modules.fabiapi.Configurable;
import com.fabiclient.mod.modules.fabiapi.Module;
import com.fabiclient.mod.modules.fabiapi.ModuleCategory;
import com.fabiclient.mod.modules.fabiapi.ModuleRegistry;
import com.fabiclient.mod.modules.fabiapi.SafetyTag;
import com.fabiclient.mod.ui.ThemeManager;
import com.fabiclient.mod.ui.fabi.hud.HudModule;
import com.fabiclient.mod.ui.fabi.hud.HudPosition;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

import java.util.ArrayList;
import java.util.List;

/**
 * Bridges FabiClient's own module system ({@link FabiModule}) onto the ported Velo
 * module API ({@link Module}, {@link HudModule}) so the Right Shift drawer, module
 * pages, quick toggles and live HUD drag/scale editor operate on FabiClient's real modules.
 */
public final class FabiModulesBridge {

    private FabiModulesBridge() {
    }

    /** Registers every FabiClient module into the ported Velo registry (call once at client init). */
    public static void init() {
        for (FabiModule mod : FabiClientMod.modules().all()) {
            if (mod.isHudElement()) {
                ModuleRegistry.register(new HudAdapter(mod));
            } else {
                ModuleRegistry.register(new Adapter(mod));
            }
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
    public static class Adapter implements Module, Configurable {

        protected final FabiModule mod;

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
                return new ConfigField.KeybindField(labelOf(k),
                        () -> {
                            int code = mod.intOpt(k.key(), k.defaultKey());
                            String name = org.lwjgl.glfw.GLFW.glfwGetKeyName(code, 0);
                            return name != null && !name.isEmpty() ? name.toUpperCase() : "Key" + code;
                        },
                        () -> mod.intOpt(k.key(), k.defaultKey()),
                        code2 -> mod.state().setOpt(k.key(), code2));
            }
            throw new IllegalStateException("Unknown option " + opt);
        }
    }

    /** Wraps a HUD FabiModule so FabiDrawerScreen can drag, scale, preview and reset it live. */
    public static final class HudAdapter extends Adapter implements HudModule {

        private final HudPosition position;

        HudAdapter(FabiModule mod) {
            super(mod);
            this.position = new HudPosition(mod.normX(), mod.normY());
            this.position.setScale(mod.scale());
            this.position.setPlaced(true);
        }

        @Override
        public HudPosition position() {
            return position;
        }

        /** Pulls the latest persisted coordinates/scale from FabiModule (e.g. after switching profiles). */
        public void refreshFromFabi() {
            position.set(mod.normX(), mod.normY());
            position.setScale(mod.scale());
            position.setPlaced(true);
        }

        /** Called after FabiDrawerScreen drags/resizes/resets this element. */
        public void syncBackToFabi() {
            mod.setPosition(position.xFraction(), position.yFraction());
            mod.setScale(position.scale());
        }

        @Override
        public void render(GuiGraphics context, int x, int y, float tickDelta) {
            Minecraft mc = Minecraft.getInstance();
            if (mc == null || mc.getWindow() == null) {
                return;
            }
            ThemeManager.Palette palette = ThemeManager.current(FabiClientMod.config());
            float sw = mc.getWindow().getGuiScaledWidth();
            float sh = mc.getWindow().getGuiScaledHeight();
            mod.renderHud(context, mc, palette, sw, sh, true);
        }

        @Override
        public int width() {
            return Math.max(24, Math.round(mod.renderedWidth()));
        }

        @Override
        public int height() {
            return Math.max(12, Math.round(mod.renderedHeight()));
        }
    }
}
