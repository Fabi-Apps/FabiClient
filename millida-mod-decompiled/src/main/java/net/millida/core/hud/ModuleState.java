/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.EntryList;
import net.millida.core.hud.HudGlue;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleStyle;
import net.millida.core.hud.Placement;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class ModuleState {
    public static final float MIN_SCALE = 0.5f;
    public static final float MAX_SCALE = 3.0f;
    public static final float SCALE_STEP = 0.1f;
    public static final int SCALE_SNAPS_PER_UNIT = 20;
    private final HudModule module;
    private boolean enabled;
    private Placement placement;
    private float scale = 1.0f;
    private String toggleKey = "";
    private boolean holdKey;
    private final Map<String, Object> values = new LinkedHashMap<String, Object>();
    private ModuleStyle style;
    private HudGlue.Link glue;
    private volatile Map<String, HudOption.Choice> paid;

    ModuleState(HudModule module) {
        this.module = module;
        this.reset();
    }

    public HudModule module() {
        return this.module;
    }

    public void reset() {
        this.enabled = this.module.defaultEnabled();
        this.placement = this.module.defaultPlacement();
        this.scale = 1.0f;
        this.toggleKey = this.module.defaultKey();
        this.holdKey = this.module.defaultHold();
        this.style = null;
        this.glue = null;
        this.values.clear();
        for (HudOption option : this.allOptions()) {
            this.values.put(option.id, option.defaultValue());
        }
    }

    public void resetPlacement() {
        this.placement = this.module.defaultPlacement();
        this.scale = 1.0f;
        this.glue = null;
    }

    List<HudOption> allOptions() {
        return this.module.allOptions();
    }

    public boolean enabled() {
        return this.enabled;
    }

    public void enabled(boolean value) {
        this.enabled = value;
    }

    public Placement placement() {
        return this.placement;
    }

    public void placement(Placement value) {
        if (value != null) {
            this.placement = value;
        }
    }

    public HudGlue.Link glue() {
        return this.glue;
    }

    public void glue(HudGlue.Link value) {
        this.glue = value == null || this.module.id().equals(value.to) ? null : value;
    }

    public float scale() {
        return this.scale;
    }

    public void scale(float value) {
        this.scale = ModuleState.clampScale(value);
    }

    public static float clampScale(float value) {
        if (Float.isNaN(value) || Float.isInfinite(value)) {
            return 1.0f;
        }
        float rounded = (float)Math.round(value * 20.0f) / 20.0f;
        return Math.max(0.5f, Math.min(3.0f, rounded));
    }

    public String toggleKey() {
        return this.toggleKey;
    }

    public void toggleKey(String value) {
        this.toggleKey = KeyBinding.valid(value) ? value : "";
    }

    public boolean holdKey() {
        return this.holdKey;
    }

    public void holdKey(boolean value) {
        this.holdKey = value;
    }

    public Object get(String id) {
        return this.unlocked(id, this.values.get(id));
    }

    private Object unlocked(String id, Object value) {
        if (!(value instanceof String)) {
            return value;
        }
        HudOption.Choice choice = this.paidChoices().get(id);
        if (choice == null || !choice.plus(value)) {
            return value;
        }
        return choice.unlocked(value, HudHooks.plusFor(this.module));
    }

    private Map<String, HudOption.Choice> paidChoices() {
        Map<String, HudOption.Choice> read = this.paid;
        if (read == null) {
            read = new HashMap<String, HudOption.Choice>();
            for (HudOption option : this.allOptions()) {
                if (!(option instanceof HudOption.Choice) || !((HudOption.Choice)option).hasPlus()) continue;
                read.put(option.id, (HudOption.Choice)option);
            }
            this.paid = read;
        }
        return read;
    }

    public boolean bool(String id) {
        Object value = this.values.get(id);
        return value instanceof Boolean && (Boolean)value != false;
    }

    public int integer(String id) {
        Object value = this.values.get(id);
        return value instanceof Integer ? (Integer)value : 0;
    }

    public String text(String id) {
        Object value = this.values.get(id);
        return value instanceof String ? (String)this.unlocked(id, value) : "";
    }

    public EntryList entries(String id) {
        Object value = this.values.get(id);
        return value instanceof EntryList ? (EntryList)value : EntryList.empty(0);
    }

    public void set(String id, Object value) {
        HudOption option = this.module.option(id);
        if (option != null) {
            this.values.put(id, option.validate(value));
            this.style = null;
        }
    }

    public ModuleStyle style() {
        ModuleStyle read = this.style;
        if (read == null) {
            this.style = read = new ModuleStyle(this);
        }
        return read;
    }

    String toJson() {
        StringBuilder out = new StringBuilder("{");
        out.append("\"enabled\":").append(this.enabled);
        out.append(",\"anchor\":\"").append(this.placement.anchor.id()).append('\"');
        out.append(",\"x\":").append(this.placement.dx);
        out.append(",\"y\":").append(this.placement.dy);
        out.append(",\"scale\":").append((double)Math.round(this.scale * 100.0f) / 100.0);
        if (this.glue != null) {
            out.append(",\"glue\":").append(this.glue.toJson());
        }
        if (!this.toggleKey.isEmpty() || !this.module.defaultKey().isEmpty()) {
            out.append(",\"key\":\"").append(Json.escape(this.toggleKey)).append('\"');
            if (this.holdKey || this.module.defaultHold()) {
                out.append(",\"keyMode\":\"").append(this.holdKey ? "hold" : "toggle").append('\"');
            }
        }
        out.append(",\"options\":{");
        boolean first = true;
        for (HudOption option : this.allOptions()) {
            if (!first) {
                out.append(',');
            }
            first = false;
            out.append('\"').append(Json.escape(option.id)).append("\":").append(option.toJson(this.values.get(option.id)));
        }
        return out.append("}}").toString();
    }

    void read(JsonValue raw) {
        float stored;
        this.reset();
        if (!raw.isObject()) {
            return;
        }
        this.enabled = raw.get("enabled").asBoolean(this.module.defaultEnabled());
        Placement fallback = this.module.defaultPlacement();
        if (raw.has("anchor") || raw.has("x") || raw.has("y")) {
            Anchor anchor = Anchor.parse(raw.get("anchor").asString(null), fallback.anchor);
            this.placement = new Placement(anchor, raw.get("x").asInt(fallback.dx), raw.get("y").asInt(fallback.dy));
        }
        this.scale = (stored = raw.get("scale").asFloat(1.0f)) >= 0.5f && stored <= 3.0f ? ModuleState.clampScale(stored) : 1.0f;
        this.glue(HudGlue.Link.read(raw.get("glue")));
        if (raw.has("key")) {
            this.toggleKey(raw.get("key").asString(""));
        }
        if (raw.has("keyMode")) {
            this.holdKey = "hold".equals(raw.get("keyMode").asString(""));
        } else if (raw.has("key")) {
            this.holdKey = false;
        }
        JsonValue options = raw.get("options");
        for (HudOption option : this.allOptions()) {
            if (options.has(option.id)) {
                this.values.put(option.id, option.read(options.get(option.id)));
                continue;
            }
            Object migrated = option.migrate(options);
            if (migrated == null) continue;
            this.values.put(option.id, option.validate(migrated));
        }
        this.style = null;
    }

    ModuleState copy() {
        ModuleState copy = new ModuleState(this.module);
        copy.enabled = this.enabled;
        copy.placement = this.placement;
        copy.scale = this.scale;
        copy.glue = this.glue;
        copy.toggleKey = this.toggleKey;
        copy.holdKey = this.holdKey;
        copy.values.putAll(this.values);
        return copy;
    }
}

