/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.viewmodel.config;

import java.util.Locale;

public enum ViewmodelSetting {
    OFFSET_X(Section.POSITION, Axis.X, "oreville_ans:offsetx", -50.0f, 50.0f, 1.0f),
    OFFSET_Y(Section.POSITION, Axis.Y, "oreville_ans:offsety", -50.0f, 50.0f, 1.0f),
    OFFSET_Z(Section.POSITION, Axis.Z, "oreville_ans:offsetz", -50.0f, 50.0f, 1.0f),
    SCALE_X(Section.SCALE, Axis.X, "oreville_ans:sclx", -1.0f, 1.0f, 0.01f),
    SCALE_Y(Section.SCALE, Axis.Y, "oreville_ans:scly", -1.0f, 1.0f, 0.01f),
    SCALE_Z(Section.SCALE, Axis.Z, "oreville_ans:sclz", -1.0f, 1.0f, 0.01f),
    ROTATION_X(Section.ROTATION, Axis.X, "oreville_ans:rotx", -50.0f, 50.0f, 1.0f),
    ROTATION_Y(Section.ROTATION, Axis.Y, "oreville_ans:roty", -50.0f, 50.0f, 1.0f),
    ROTATION_Z(Section.ROTATION, Axis.Z, "oreville_ans:rotz", -50.0f, 50.0f, 1.0f);

    public static final ViewmodelSetting[] VALUES;
    public final Section section;
    public final Axis axis;
    public final String bedrockId;
    public final float min;
    public final float max;
    public final float step;
    public final float defaultValue = 0.0f;

    private ViewmodelSetting(Section section, Axis axis, String bedrockId, float min, float max, float step) {
        this.section = section;
        this.axis = axis;
        this.bedrockId = bedrockId;
        this.min = min;
        this.max = max;
        this.step = step;
    }

    public float sanitize(float value) {
        if (!Float.isFinite(value)) {
            return 0.0f;
        }
        float clamped = Math.clamp(value, this.min, this.max);
        float snapped = (float)Math.round(clamped / this.step) * this.step;
        return (snapped = (float)Math.round(snapped * 1000.0f) / 1000.0f) == 0.0f ? 0.0f : snapped;
    }

    public String translationKey() {
        return "ans_viewmodel.setting." + this.name().toLowerCase(Locale.ROOT);
    }

    static {
        VALUES = ViewmodelSetting.values();
    }

    public static enum Section {
        POSITION("offset"),
        SCALE("scale"),
        ROTATION("rotation");

        public final String jsonKey;

        private Section(String jsonKey) {
            this.jsonKey = jsonKey;
        }

        public String translationKey() {
            return "ans_viewmodel.section." + this.name().toLowerCase(Locale.ROOT);
        }
    }

    public static enum Axis {
        X,
        Y,
        Z;

        public final int index = this.ordinal();

        public String jsonKey() {
            return this.name().toLowerCase(Locale.ROOT);
        }
    }
}

