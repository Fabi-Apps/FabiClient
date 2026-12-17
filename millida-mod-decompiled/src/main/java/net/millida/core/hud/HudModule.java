/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.EntryList;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.hud.Placement;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.ChoiceSetting;
import net.millida.core.hud.setting.ColorSetting;
import net.millida.core.hud.setting.EntriesSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.setting.Setting;
import net.millida.core.hud.setting.TextSetting;

public abstract class HudModule {
    private final String id;
    private final String name;
    private final String description;
    private final HudCategory category;
    private final HudGroup group;
    private final String defaultKey;
    private final boolean defaultHold;
    private final boolean defaultEnabled;
    private final Placement defaultPlacement;
    private final String capability;
    private List<HudOption> options;
    private List<HudOption> allOptions;
    private final List<HudOption> declared = new ArrayList<HudOption>();
    private final boolean premiumByInfo;
    private final boolean cosmeticByInfo;

    protected HudModule() {
        ModuleInfo info = this.getClass().getAnnotation(ModuleInfo.class);
        if (info == null) {
            throw new IllegalStateException(this.getClass().getName() + " has no @ModuleInfo");
        }
        this.id = info.id();
        this.name = info.name();
        this.description = info.description();
        this.category = info.category();
        this.group = info.group();
        this.defaultKey = info.glfwKey() > 0 ? KeyBinding.of("glfw", info.glfwKey()) : "";
        this.defaultHold = info.holdKey();
        this.defaultEnabled = info.enabled();
        this.defaultPlacement = info.at().length == 0 ? null : new Placement(info.at()[0], info.x(), info.y());
        this.capability = info.capability().isEmpty() ? null : info.capability();
        this.premiumByInfo = info.premium();
        this.cosmeticByInfo = info.cosmetic();
    }

    protected HudModule(String id, String name, String description, HudCategory category, boolean defaultEnabled, Placement defaultPlacement, String capability) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.group = defaultPlacement != null ? HudGroup.HUD : (category == HudCategory.VISUAL || category == HudCategory.CAMERA ? HudGroup.VISUALS : HudGroup.UTILITIES);
        this.defaultKey = "";
        this.defaultHold = false;
        this.defaultEnabled = defaultEnabled;
        this.defaultPlacement = defaultPlacement;
        this.capability = capability;
        this.premiumByInfo = false;
        this.cosmeticByInfo = false;
    }

    private <S extends Setting<?>> S declare(S setting) {
        this.declared.add(setting.option());
        return setting;
    }

    protected final BoolSetting bool(String optionId, String label, boolean fallback) {
        return this.declare(new BoolSetting(this.id, optionId, label, fallback));
    }

    protected final IntSetting slider(String optionId, String label, int min, int max, int step, int fallback, String unit) {
        return this.declare(new IntSetting(this.id, optionId, label, min, max, step, fallback, unit));
    }

    protected final ColorSetting color(String optionId, String label, int fallback, int ... presets) {
        return this.declare(new ColorSetting(this.id, optionId, label, fallback, presets));
    }

    protected final KeySetting key(String optionId, String label) {
        return this.declare(new KeySetting(this.id, optionId, label));
    }

    protected final KeySetting key(String optionId, String label, String fallback) {
        return this.declare(new KeySetting(this.id, optionId, label, fallback));
    }

    protected final TextSetting text(String optionId, String label, int max) {
        return this.declare(new TextSetting(this.id, optionId, label, max));
    }

    protected final EntriesSetting entries(String optionId, String label, String item, String help, int max, int legacySlots, HudOption.Field ... fields) {
        return this.declare(new EntriesSetting(this.id, optionId, label, item, help, max, legacySlots, fields));
    }

    protected final ChoiceSetting choice(String optionId, String label, String fallback, String ... pairs) {
        return this.declare(new ChoiceSetting(this.id, optionId, label, fallback, pairs));
    }

    protected final <E extends Enum<E>> ModeSetting<E> mode(String optionId, String label, Class<E> type, E fallback) {
        return this.declare(new ModeSetting<E>(this.id, optionId, label, type, fallback));
    }

    public final String id() {
        return this.id;
    }

    public final String name() {
        return this.name;
    }

    public final String description() {
        return this.description;
    }

    public final HudCategory category() {
        return this.category;
    }

    public final HudGroup group() {
        return this.group;
    }

    public final String defaultKey() {
        return this.defaultKey;
    }

    public final boolean defaultHold() {
        return this.defaultHold;
    }

    public final boolean defaultEnabled() {
        return this.defaultEnabled;
    }

    public final Placement defaultPlacement() {
        return this.defaultPlacement == null ? new Placement(Anchor.TOP_LEFT, 0, 0) : this.defaultPlacement;
    }

    public final boolean positioned() {
        return this.defaultPlacement != null;
    }

    public final String capability() {
        return this.capability;
    }

    public List<String> parts() {
        return Collections.emptyList();
    }

    protected List<HudOption> declareOptions() {
        return Collections.emptyList();
    }

    public final synchronized List<HudOption> options() {
        if (this.options == null) {
            ArrayList<HudOption> all = new ArrayList<HudOption>(this.declared);
            all.addAll(this.declareOptions());
            this.options = Collections.unmodifiableList(all);
        }
        return this.options;
    }

    public final synchronized List<HudOption> allOptions() {
        if (this.allOptions == null) {
            ArrayList<HudOption> all = new ArrayList<HudOption>(this.options());
            if (this.positioned()) {
                all.addAll(ModuleStyle.options());
            }
            this.allOptions = Collections.unmodifiableList(all);
        }
        return this.allOptions;
    }

    public final HudOption option(String optionId) {
        for (HudOption option : this.allOptions()) {
            if (!option.id.equals(optionId)) continue;
            return option;
        }
        return null;
    }

    public int[] measure(HudContext context) {
        return new int[]{0, 0};
    }

    public void draw(HudContext context, int width, int height) {
    }

    public boolean bindable() {
        return !this.positioned();
    }

    public boolean premium() {
        return this.premiumByInfo;
    }

    public boolean cosmetic() {
        return this.cosmeticByInfo;
    }

    public File folder() {
        return null;
    }

    public void keyPressed(String optionId) {
    }

    public void keyUp(String optionId) {
    }

    public void entryKeyPressed(String optionId, int entry) {
    }

    public String entryProblem(String optionId, EntryList entries, int entry) {
        return null;
    }

    public boolean click(HudContext context, int x, int y, int button) {
        return false;
    }

    public boolean interactive() {
        return false;
    }

    public boolean dodgesToasts() {
        return false;
    }

    public boolean visible(HudContext context) {
        return true;
    }
}

