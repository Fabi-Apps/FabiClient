/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.skin;

import net.millida.core.skin.SkinModel;
import net.millida.core.skin.SkinTexture;

public final class SkinProfile {
    public static final SkinProfile EMPTY = new SkinProfile(null, null, null, null, "none");
    private final SkinTexture skin;
    private final SkinTexture cape;
    private final SkinTexture elytra;
    private final SkinModel model;
    private final String source;

    public SkinProfile(SkinTexture skin, SkinTexture cape, SkinTexture elytra, SkinModel model, String source) {
        this.skin = skin == null ? null : skin.asBody();
        this.cape = cape;
        this.elytra = elytra;
        this.model = model;
        this.source = source;
    }

    public SkinTexture skin() {
        return this.skin;
    }

    public SkinTexture cape() {
        return this.cape;
    }

    public SkinTexture elytra() {
        return this.elytra;
    }

    public SkinModel model() {
        return this.model;
    }

    public String source() {
        return this.source;
    }

    public boolean isEmpty() {
        return this.skin == null && this.cape == null && this.elytra == null;
    }

    public SkinProfile merge(SkinProfile lower) {
        if (lower == null || lower.isEmpty()) {
            return this;
        }
        return new SkinProfile(this.skin != null ? this.skin : lower.skin, this.cape != null ? this.cape : lower.cape, this.elytra != null ? this.elytra : lower.elytra, this.model != null ? this.model : lower.model, this.isEmpty() ? lower.source : this.source);
    }

    public SkinProfile withSource(String newSource) {
        return new SkinProfile(this.skin, this.cape, this.elytra, this.model, newSource);
    }

    public String toString() {
        return "SkinProfile[" + this.source + "]";
    }
}

