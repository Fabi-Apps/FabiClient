/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

public enum SceneShot {
    TITLE,
    WORLDS,
    SERVERS,
    OPTIONS;

    private static final String[] OPTION_TITLES;

    public static SceneShot byTitleKey(String key) {
        if (key == null) {
            return null;
        }
        for (String prefix : OPTION_TITLES) {
            if (!key.startsWith(prefix)) continue;
            return OPTIONS;
        }
        return null;
    }

    static {
        OPTION_TITLES = new String[]{"options.", "controls.", "accessibility.", "soundCategory.", "narrator.", "language.", "credits_and_attribution."};
    }
}

