/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.cosmetics.ArmorPart;
import net.millida.core.cosmetics.CosmeticAccess;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVariant;

public final class CosmeticItem {
    private final String id;
    private final String name;
    private final CosmeticSlot slot;
    private final String modelId;
    private final String textureUrl;
    private final String emissiveUrl;
    private final String animationId;
    private final CosmeticAccess access;
    private final boolean dyeable;
    private final int defaultColor;
    private final boolean hidesHelmet;
    private final List<CosmeticVariant> variants;
    private final Map<String, String> masks;
    private final Map<String, Set<String>> hides;
    private final Set<ArmorPart> hidesArmor;
    private final String side;
    private final int frames;
    private final String previewUrl;

    public CosmeticItem(String id, String name, CosmeticSlot slot, String modelId, String textureUrl, String animationId, CosmeticAccess access, boolean dyeable, int defaultColor, boolean hidesHelmet) {
        this(id, name, slot, modelId, textureUrl, null, animationId, access, dyeable, defaultColor, hidesHelmet, null, null, null, null, null, 1);
    }

    public CosmeticItem(String id, String name, CosmeticSlot slot, String modelId, String textureUrl, String emissiveUrl, String animationId, CosmeticAccess access, boolean dyeable, int defaultColor, boolean hidesHelmet, List<CosmeticVariant> variants, Map<String, String> masks, Map<String, Set<String>> hides, Set<ArmorPart> hidesArmor, String side, int frames) {
        this(id, name, slot, modelId, textureUrl, emissiveUrl, animationId, access, dyeable, defaultColor, hidesHelmet, variants, masks, hides, hidesArmor, side, frames, null);
    }

    public CosmeticItem(String id, String name, CosmeticSlot slot, String modelId, String textureUrl, String emissiveUrl, String animationId, CosmeticAccess access, boolean dyeable, int defaultColor, boolean hidesHelmet, List<CosmeticVariant> variants, Map<String, String> masks, Map<String, Set<String>> hides, Set<ArmorPart> hidesArmor, String side, int frames, String previewUrl) {
        this.id = id == null ? "" : id.trim();
        this.name = name == null ? this.id : name;
        this.slot = slot;
        this.modelId = modelId;
        this.textureUrl = textureUrl;
        this.emissiveUrl = emissiveUrl;
        this.animationId = animationId;
        this.access = access == null ? CosmeticAccess.FREE : access;
        this.dyeable = dyeable;
        this.defaultColor = defaultColor;
        this.hidesHelmet = hidesHelmet;
        this.variants = variants == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<CosmeticVariant>(variants));
        this.masks = masks == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<String, String>(masks));
        this.hides = hides == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<String, Set<String>>(hides));
        this.hidesArmor = hidesArmor == null || hidesArmor.isEmpty() ? Collections.emptySet() : Collections.unmodifiableSet(EnumSet.copyOf(hidesArmor));
        this.side = CosmeticVariant.empty(side) ? null : side.trim().toUpperCase(Locale.ROOT);
        this.frames = frames < 1 ? 1 : frames;
        this.previewUrl = previewUrl == null || previewUrl.trim().isEmpty() ? null : previewUrl.trim();
    }

    public int frames(String variantName) {
        CosmeticVariant variant = this.variant(variantName);
        if (variant != null && variant.textureUrl() != null) {
            return variant.frames();
        }
        if (this.textureUrl != null || this.variants.isEmpty()) {
            return this.frames;
        }
        return this.variants.get(0).frames();
    }

    public String id() {
        return this.id;
    }

    public String name() {
        return this.name;
    }

    public CosmeticSlot slot() {
        return this.slot;
    }

    public String modelId() {
        return this.modelId;
    }

    public String textureUrl() {
        return this.textureUrl;
    }

    public String previewUrl() {
        return this.previewUrl;
    }

    public String emissiveUrl() {
        return this.emissiveUrl;
    }

    public String name(String variantName) {
        CosmeticVariant variant = this.variant(variantName);
        return variant != null && variant.title() != null ? variant.title() : this.name;
    }

    public String previewUrl(String variantName) {
        CosmeticVariant variant = this.variant(variantName);
        return variant != null && variant.previewUrl() != null ? variant.previewUrl() : this.previewUrl;
    }

    public String animationId() {
        return this.animationId == null || this.animationId.trim().isEmpty() ? null : this.animationId;
    }

    public CosmeticAccess access() {
        return this.access;
    }

    public boolean dyeable() {
        return this.dyeable;
    }

    public int defaultColor() {
        return this.defaultColor;
    }

    public boolean hidesHelmet() {
        return this.hidesHelmet || this.hidesArmor.contains((Object)ArmorPart.HEAD);
    }

    public List<CosmeticVariant> variants() {
        return this.variants;
    }

    public CosmeticVariant variant(String name) {
        if (name == null) {
            return null;
        }
        for (CosmeticVariant variant : this.variants) {
            if (!variant.name().equalsIgnoreCase(name.trim())) continue;
            return variant;
        }
        return null;
    }

    public String textureUrl(String variantName) {
        CosmeticVariant variant = this.variant(variantName);
        if (variant != null && variant.textureUrl() != null) {
            return variant.textureUrl();
        }
        if (this.textureUrl != null) {
            return this.textureUrl;
        }
        return this.variants.isEmpty() ? null : this.variants.get(0).textureUrl();
    }

    public String emissiveUrl(String variantName) {
        CosmeticVariant variant = this.variant(variantName);
        if (variant != null && variant.emissiveUrl() != null) {
            return variant.emissiveUrl();
        }
        return this.emissiveUrl;
    }

    public String maskUrl(boolean slim, String sideName) {
        String sided;
        String wanted;
        String model = slim ? "alex" : "steve";
        String string = wanted = sideName == null ? null : sideName.trim().toLowerCase(Locale.ROOT);
        if (wanted != null && (sided = this.masks.get(model + "." + wanted)) != null) {
            return sided;
        }
        String plain = this.masks.get(model);
        if (plain != null) {
            return plain;
        }
        String sided2 = this.anySide(model);
        if (sided2 != null) {
            return sided2;
        }
        String other = slim ? "steve" : "alex";
        plain = this.masks.get(other);
        return plain != null ? plain : this.anySide(other);
    }

    private String anySide(String model) {
        String best = null;
        String bestKey = null;
        String prefix = model + ".";
        for (Map.Entry<String, String> entry : this.masks.entrySet()) {
            String key = entry.getKey();
            if (entry.getValue() == null || !key.startsWith(prefix) || bestKey != null && key.compareTo(bestKey) >= 0) continue;
            bestKey = key;
            best = entry.getValue();
        }
        return best;
    }

    public Map<String, String> masks() {
        return this.masks;
    }

    public Set<String> hiddenBonesOf(String otherItemId) {
        Set<String> bones = this.hides.get(otherItemId);
        return bones == null ? Collections.emptySet() : bones;
    }

    public Map<String, Set<String>> hides() {
        return this.hides;
    }

    public Set<ArmorPart> hidesArmor() {
        return this.hidesArmor;
    }

    public String side() {
        return this.side;
    }

    public boolean valid() {
        if (this.id.isEmpty() || this.slot == null) {
            return false;
        }
        if (this.slot == CosmeticSlot.SPRAY) {
            return this.textureUrl != null && !this.textureUrl.trim().isEmpty();
        }
        return this.modelId != null && !this.modelId.trim().isEmpty();
    }
}

