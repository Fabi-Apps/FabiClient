package com.fabiclient.mod.cosmetics;

import java.util.Collections;
import java.util.List;

public final class CosmeticItem {
    public final String id;
    public final String name;
    public final CosmeticSlot slot;
    public final String rarity;
    public final String textureUrl;
    public final String modelId;
    public final boolean local;
    public final List<String> variants;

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
        this.id = id;
        this.name = name;
        this.slot = slot;
        this.rarity = rarity == null ? "common" : rarity;
        this.textureUrl = textureUrl == null ? "" : textureUrl;
        this.modelId = modelId == null ? id : modelId;
        this.local = local;
        this.variants = variants == null ? Collections.emptyList() : variants;
    }

    public record Equipped(String id, CosmeticSlot slot, String variant, String color, String side) {}
}
