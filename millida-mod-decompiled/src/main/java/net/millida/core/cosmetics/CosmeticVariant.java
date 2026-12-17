/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.cosmetics;

public final class CosmeticVariant {
    private final String name;
    private final String textureUrl;
    private final String emissiveUrl;
    private final int color;
    private final int frames;
    private final String code;
    private final int price;
    private final String title;
    private final String previewUrl;

    public CosmeticVariant(String name, String textureUrl, String emissiveUrl, int color) {
        this(name, textureUrl, emissiveUrl, color, 1);
    }

    public CosmeticVariant(String name, String textureUrl, String emissiveUrl, int color, int frames) {
        this(name, textureUrl, emissiveUrl, color, frames, null, -1);
    }

    public CosmeticVariant(String name, String textureUrl, String emissiveUrl, int color, int frames, String code, int price) {
        this(name, textureUrl, emissiveUrl, color, frames, code, price, null, null);
    }

    public CosmeticVariant(String name, String textureUrl, String emissiveUrl, int color, int frames, String code, int price, String title, String previewUrl) {
        this.name = name == null ? "" : name.trim();
        this.textureUrl = CosmeticVariant.empty(textureUrl) ? null : textureUrl.trim();
        this.emissiveUrl = CosmeticVariant.empty(emissiveUrl) ? null : emissiveUrl.trim();
        this.color = color;
        this.frames = frames < 1 ? 1 : frames;
        this.code = CosmeticVariant.empty(code) ? null : code.trim();
        this.price = price > 0 ? price : -1;
        this.title = CosmeticVariant.empty(title) ? null : title.trim();
        this.previewUrl = CosmeticVariant.empty(previewUrl) ? null : previewUrl.trim();
    }

    public String title() {
        return this.title;
    }

    public String previewUrl() {
        return this.previewUrl;
    }

    public String code() {
        return this.code;
    }

    public int price() {
        return this.price;
    }

    public int frames() {
        return this.frames;
    }

    public String name() {
        return this.name;
    }

    public String textureUrl() {
        return this.textureUrl;
    }

    public String emissiveUrl() {
        return this.emissiveUrl;
    }

    public int color() {
        return this.color;
    }

    public boolean valid() {
        return !this.name.isEmpty() && this.textureUrl != null;
    }

    static boolean empty(String value) {
        return value == null || value.trim().isEmpty();
    }
}

