/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.font;

public enum GameFont {
    GEIST("geist", "Geist, \u043a\u0430\u043a \u0432 \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0435", "ui-geist-medium.ttf.bin", "ui-geist-ofl.txt", 1000, 920, -220),
    INTER("inter", "Inter", "ui-medium.ttf.bin", "ui-fonts-ofl.txt", 2048, 1984, -494),
    NUNITO("nunito", "Nunito, \u043e\u043a\u0440\u0443\u0433\u043b\u044b\u0439", "ui-nunito-semibold.ttf.bin", "ui-nunito-ofl.txt", 1000, 1011, -353);

    public final String id;
    public final String label;
    public final String file;
    public final String license;
    final int unitsPerEm;
    final int ascent;
    final int descent;

    private GameFont(String id, String label, String file, String license, int unitsPerEm, int ascent, int descent) {
        this.id = id;
        this.label = label;
        this.file = file;
        this.license = license;
        this.unitsPerEm = unitsPerEm;
        this.ascent = ascent;
        this.descent = descent;
    }

    public static GameFont of(String id) {
        for (GameFont each : GameFont.values()) {
            if (!each.id.equals(id)) continue;
            return each;
        }
        return GEIST;
    }

    public static String[] choices() {
        GameFont[] all = GameFont.values();
        String[] pairs = new String[all.length * 2];
        for (int i = 0; i < all.length; ++i) {
            pairs[i * 2] = all[i].id;
            pairs[i * 2 + 1] = all[i].label;
        }
        return pairs;
    }
}

