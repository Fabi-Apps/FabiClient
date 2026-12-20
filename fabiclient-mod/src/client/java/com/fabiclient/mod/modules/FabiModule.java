package com.fabiclient.mod.modules;

import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.core.LangManager;
import com.fabiclient.mod.ui.ThemeManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public abstract class FabiModule {
    private final String id;
    private final ModuleGroup group;
    private final boolean defaultEnabled;
    private final boolean hudElement;
    private final float defaultX;
    private final float defaultY;
    private final List<ModuleOption> options = new ArrayList<>();

    private FabiConfig.ModuleConfig state;
    private float renderedWidth = 80f;
    private float renderedHeight = 18f;

    protected FabiModule(String id, ModuleGroup group, boolean defaultEnabled) {
        this(id, group, defaultEnabled, false, 0.02f, 0.02f);
    }

    protected FabiModule(String id, ModuleGroup group, boolean defaultEnabled, boolean hudElement, float defaultX, float defaultY) {
        this.id = id;
        this.group = group;
        this.defaultEnabled = defaultEnabled;
        this.hudElement = hudElement;
        this.defaultX = defaultX;
        this.defaultY = defaultY;
    }

    protected void addOption(ModuleOption option) {
        options.add(option);
    }

    public void bind(FabiConfig config) {
        this.state = config.moduleState(id, defaultEnabled, defaultX, defaultY);
    }

    public String id() { return id; }
    public ModuleGroup group() { return group; }
    public boolean isHudElement() { return hudElement; }
    public List<ModuleOption> options() { return Collections.unmodifiableList(options); }

    public boolean isEnabled() { return state != null && state.enabled; }

    public void setEnabled(boolean enabled) {
        if (state != null) {
            state.enabled = enabled;
            onToggle(enabled);
        }
    }

    public boolean toggle() {
        boolean next = !isEnabled();
        setEnabled(next);
        return next;
    }

    public FabiConfig.ModuleConfig state() { return state; }

    public float normX() { return state == null ? defaultX : Math.max(0f, Math.min(0.98f, state.x)); }
    public float normY() { return state == null ? defaultY : Math.max(0f, Math.min(0.98f, state.y)); }
    public void setPosition(float nx, float ny) {
        if (state != null) {
            state.x = Math.max(0f, Math.min(0.98f, nx));
            state.y = Math.max(0f, Math.min(0.98f, ny));
        }
    }

    public float scale() { return state == null ? 1.0f : Math.max(0.5f, Math.min(2.5f, state.scale)); }
    public void setScale(float scale) {
        if (state != null) state.scale = Math.max(0.5f, Math.min(2.5f, scale));
    }

    public void resetPosition() {
        if (state != null) {
            state.x = defaultX;
            state.y = defaultY;
            state.scale = 1.0f;
        }
    }

    public float renderedWidth() { return renderedWidth; }
    public float renderedHeight() { return renderedHeight; }
    protected void setRenderedSize(float w, float h) {
        this.renderedWidth = Math.max(24f, w);
        this.renderedHeight = Math.max(12f, h);
    }

    public boolean boolOpt(String key, boolean def) { return state == null ? def : state.boolOpt(key, def); }
    public double numOpt(String key, double def) { return state == null ? def : state.numOpt(key, def); }
    public int intOpt(String key, int def) { return state == null ? def : state.intOpt(key, def); }
    public String strOpt(String key, String def) { return state == null ? def : state.strOpt(key, def); }

    public String displayName(LangManager lang) {
        return lang.trOr("module." + id + ".name", fallbackTitle());
    }

    public String description(LangManager lang) {
        return lang.trOr("module." + id + ".description", fallbackDescription());
    }

    public abstract String fallbackTitle();
    public abstract String fallbackDescription();

    public void onToggle(boolean enabled) {}
    public void onClientTick(Minecraft mc) {}
    public void renderHud(GuiGraphics gfx, Minecraft mc, ThemeManager.Palette palette, float screenW, float screenH, boolean previewMode) {}
}
