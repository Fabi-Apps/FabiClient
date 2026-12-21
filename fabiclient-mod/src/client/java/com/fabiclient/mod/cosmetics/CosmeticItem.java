package com.fabiclient.mod.cosmetics;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class CosmeticItem {
    public final String id;
    public final String name;
    public final CosmeticSlot slot;
    public final String rarity;
    public final String textureUrl;
    public final String modelId;
    public final boolean local;
    public final List<String> variants;
    /** Slot original de la API (HAT, FACE, EARS, ARMS, FULL_BODY, ...). Puede estar vacío en ítems locales. */
    public final String apiSlot;
    /** Textura por nombre/código de variante (clave normalizada a minúsculas). */
    public final Map<String, String> variantTextures;
    public final String previewUrl;

    public CosmeticItem(
        String id,
        String name,
        CosmeticSlot slot,
        String rarity,
        String textureUrl,
        String modelId,
        boolean local,
        List<String> variants
    ) {
        this(id, name, slot, rarity, textureUrl, modelId, local, variants, "", Collections.emptyMap(), "");
    }

    public CosmeticItem(
        String id,
        String name,
        CosmeticSlot slot,
        String rarity,
        String textureUrl,
        String modelId,
        boolean local,
        List<String> variants,
        String apiSlot,
        Map<String, String> variantTextures,
        String previewUrl
    ) {
        this.id = id;
        this.name = name;
        this.slot = slot;
        this.rarity = rarity == null ? "common" : rarity;
        this.textureUrl = textureUrl == null ? "" : textureUrl;
        this.modelId = modelId == null ? id : modelId;
        this.local = local;
        this.variants = variants == null ? Collections.emptyList() : variants;
        this.apiSlot = apiSlot == null ? "" : apiSlot;
        this.variantTextures = variantTextures == null ? Collections.emptyMap() : variantTextures;
        this.previewUrl = previewUrl == null ? "" : previewUrl;
    }

    /** Textura de una variante concreta, o cadena vacía si no hay. */
    public String variantTexture(String variant) {
        if (variant == null || variant.isBlank() || variantTextures.isEmpty()) return "";
        String direct = variantTextures.get(variant.trim().toLowerCase());
        if (direct != null) return direct;
        // La API usa códigos "ID~variante" en algunos casos.
        int tilde = variant.lastIndexOf('~');
        if (tilde >= 0 && tilde + 1 < variant.length()) {
            String tail = variantTextures.get(variant.substring(tilde + 1).trim().toLowerCase());
            if (tail != null) return tail;
        }
        return "";
    }

    public record Equipped(String id, CosmeticSlot slot, String apiSlot, String variant, String color, String side) {}
}
