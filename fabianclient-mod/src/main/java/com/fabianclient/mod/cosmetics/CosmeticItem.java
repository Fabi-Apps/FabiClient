package com.fabianclient.mod.cosmetics;

/** Un cosmético del catálogo del launcher (equivalente simple de CosmeticItem de Millida). */
public final class CosmeticItem {
    public enum Slot {
        CAPE,
        HAT,
        BACK;

        public static Slot of(String value) {
            if (value == null) {
                return CAPE;
            }
            return switch (value.trim().toUpperCase(java.util.Locale.ROOT)) {
                case "HAT", "HEAD" -> HAT;
                case "BACK", "BACKPACK" -> BACK;
                default -> CAPE;
            };
        }
    }

    private final String id;
    private final String name;
    private final Slot slot;
    private final String rarity;
    private final String texture;

    public CosmeticItem(String id, String name, Slot slot, String rarity, String texture) {
        this.id = id;
        this.name = name;
        this.slot = slot;
        this.rarity = rarity == null ? "common" : rarity;
        this.texture = texture;
    }

    public String id() {
        return id;
    }

    public String name() {
        return name == null || name.isBlank() ? id : name;
    }

    public Slot slot() {
        return slot;
    }

    public String rarity() {
        return rarity.toLowerCase(java.util.Locale.ROOT);
    }

    /** URL http(s) o ruta relativa dentro de fabianclient/cosmetics/. */
    public String texture() {
        return texture;
    }

    public boolean remote() {
        return texture != null && (texture.startsWith("http://") || texture.startsWith("https://"));
    }
}
