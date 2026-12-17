/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.bedrock;

import java.util.List;
import net.millida.mod.actions.bedrock.BonePattern;
import net.millida.mod.actions.bedrock.RenderKind;
import net.minecraft.class_2960;

public record RenderLayer(class_2960 model, class_2960 texture, List<MaterialRule> materials, List<VisibilityRule> visibility, int tint, boolean hurtOverlay, boolean ignoreLighting, float uvOffsetU, float uvOffsetV, int changeColor, int overlay, float uvScaleU, float uvScaleV) {
    public RenderLayer(class_2960 model, class_2960 texture, List<MaterialRule> materials, List<VisibilityRule> visibility, int tint, boolean hurtOverlay, boolean ignoreLighting, float uvOffsetU, float uvOffsetV, int changeColor) {
        this(model, texture, materials, visibility, tint, hurtOverlay, ignoreLighting, uvOffsetU, uvOffsetV, changeColor, 0);
    }

    public RenderLayer(class_2960 model, class_2960 texture, List<MaterialRule> materials, List<VisibilityRule> visibility, int tint, boolean hurtOverlay, boolean ignoreLighting, float uvOffsetU, float uvOffsetV, int changeColor, int overlay) {
        this(model, texture, materials, visibility, tint, hurtOverlay, ignoreLighting, uvOffsetU, uvOffsetV, changeColor, overlay, 1.0f, 1.0f);
    }

    public RenderLayer(class_2960 model, class_2960 texture, List<MaterialRule> materials, List<VisibilityRule> visibility, int tint, boolean hurtOverlay, boolean ignoreLighting) {
        this(model, texture, materials, visibility, tint, hurtOverlay, ignoreLighting, 0.0f, 0.0f, 0);
    }

    public RenderLayer(class_2960 model, class_2960 texture, List<MaterialRule> materials, List<VisibilityRule> visibility, int tint, boolean hurtOverlay, boolean ignoreLighting, float uvOffsetU, float uvOffsetV) {
        this(model, texture, materials, visibility, tint, hurtOverlay, ignoreLighting, uvOffsetU, uvOffsetV, 0);
    }

    public boolean hasUvAnim() {
        return this.uvOffsetU != 0.0f || this.uvOffsetV != 0.0f || this.uvScaleU != 1.0f || this.uvScaleV != 1.0f;
    }

    public RenderKind kindOf(String bone) {
        RenderKind kind = null;
        for (MaterialRule r : this.materials) {
            if (!r.pattern().matches(bone)) continue;
            kind = r.kind();
        }
        return kind != null ? kind : (this.materials.isEmpty() ? RenderKind.CUTOUT : this.materials.getFirst().kind());
    }

    public boolean colorMasked(String bone) {
        if (this.changeColor == 0) {
            return false;
        }
        MaterialRule rule = null;
        for (MaterialRule r : this.materials) {
            if (!r.pattern().matches(bone)) continue;
            rule = r;
        }
        if (rule == null) {
            rule = this.materials.isEmpty() ? null : this.materials.getFirst();
        }
        return rule != null && rule.colorMask();
    }

    public boolean uvAnimated(String bone) {
        if (!this.hasUvAnim()) {
            return false;
        }
        MaterialRule rule = null;
        for (MaterialRule r : this.materials) {
            if (!r.pattern().matches(bone)) continue;
            rule = r;
        }
        if (rule == null) {
            rule = this.materials.isEmpty() ? null : this.materials.getFirst();
        }
        return rule == null || rule.uvAnim();
    }

    public boolean glint(String bone) {
        MaterialRule rule = null;
        for (MaterialRule r : this.materials) {
            if (!r.pattern().matches(bone)) continue;
            rule = r;
        }
        if (rule == null) {
            rule = this.materials.isEmpty() ? null : this.materials.getFirst();
        }
        return rule != null && rule.glint();
    }

    public boolean hasGlint() {
        for (MaterialRule r : this.materials) {
            if (!r.glint()) continue;
            return true;
        }
        return false;
    }

    public boolean visible(String bone) {
        boolean visible = true;
        for (VisibilityRule r : this.visibility) {
            if (!r.pattern().matches(bone)) continue;
            visible = r.visible();
        }
        return visible;
    }

    public record MaterialRule(BonePattern pattern, RenderKind kind, boolean colorMask, boolean uvAnim, boolean glint) {
        public MaterialRule(BonePattern pattern, RenderKind kind, boolean colorMask, boolean uvAnim) {
            this(pattern, kind, colorMask, uvAnim, false);
        }

        public MaterialRule(BonePattern pattern, RenderKind kind) {
            this(pattern, kind, false);
        }

        public MaterialRule(BonePattern pattern, RenderKind kind, boolean colorMask) {
            this(pattern, kind, colorMask, true);
        }
    }

    public record VisibilityRule(BonePattern pattern, boolean visible) {
    }
}

