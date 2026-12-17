/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.inventory;

import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;

public final class HotbarKeys {
    public static final String CHANGED_OPTION = "changedOnly";
    public static final String SIZE_OPTION = "size";
    public static final String COLOR_OPTION = "color";
    public static final int SLOTS = 9;
    static final int MAX_LETTERS = 3;
    static final int SHADOW_RGB = 0;

    private HotbarKeys() {
    }

    public static String label(String keyName, int slot, boolean changedOnly) {
        if (keyName == null || slot < 0 || slot >= 9) {
            return null;
        }
        String name = keyName.trim();
        if (name.isEmpty()) {
            return null;
        }
        if (changedOnly && name.equals(String.valueOf(slot + 1))) {
            return null;
        }
        return HotbarKeys.shorten(name);
    }

    static String shorten(String name) {
        if (name.codePointCount(0, name.length()) <= 3) {
            return name;
        }
        String[] words = name.split("\\s+");
        String last = words[words.length - 1];
        if (words.length > 1 && HotbarKeys.digits(last)) {
            return HotbarKeys.first(words[0], 1) + last;
        }
        return HotbarKeys.first(words.length > 1 ? last : name, 3);
    }

    private static boolean digits(String word) {
        if (word.isEmpty()) {
            return false;
        }
        for (int i = 0; i < word.length(); ++i) {
            if (Character.isDigit(word.charAt(i))) continue;
            return false;
        }
        return true;
    }

    private static String first(String text, int letters) {
        int count = Math.min(letters, text.codePointCount(0, text.length()));
        return text.substring(0, text.offsetByCodePoints(0, count));
    }

    public static boolean shown() {
        return HudHooks.active("hotbar_keys");
    }

    public static void paint(HudCanvas canvas, int x, int y, int slot, String keyName) {
        ModuleState state;
        ModuleState moduleState = state = HotbarKeys.shown() ? HudHooks.state("hotbar_keys") : null;
        if (state == null) {
            return;
        }
        String label = HotbarKeys.label(keyName, slot, state.bool(CHANGED_OPTION));
        if (label == null) {
            return;
        }
        float scale = Math.max(0.3f, (float)state.integer(SIZE_OPTION) / 100.0f);
        int color = state.integer(COLOR_OPTION);
        canvas.push();
        canvas.translate(x, y);
        canvas.scale(scale);
        canvas.text(label, 1, 1, color & 0xFF000000 | 0);
        canvas.text(label, 0, 0, color);
        canvas.pop();
    }
}

