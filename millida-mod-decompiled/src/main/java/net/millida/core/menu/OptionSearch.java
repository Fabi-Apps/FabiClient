/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.Locale;

public final class OptionSearch {
    private static final String[][] SYNONYMS = new String[][]{{"\u0444\u043f\u0441 fps \u043b\u0430\u0433 \u043b\u0430\u0433\u0438 lag \u0442\u043e\u0440\u043c\u043e\u0437 \u0444\u0440\u0438\u0437\u044b \u043f\u0440\u043e\u0438\u0437\u0432\u043e\u0434\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c performance \u043a\u0430\u0434\u0440\u044b", "options.renderDistance options.simulationDistance options.framerateLimit options.vsync options.graphics options.particles options.renderClouds options.biomeBlendRadius options.entityDistanceScaling options.entityShadows options.ao options.mipmapLevels options.inactivityFpsLimit options.improvedTransparency options.chunkFade options.cutoutLeaves options.weatherRadius options.maxAnisotropy"}, {"\u0433\u0440\u0430\u0444\u0438\u043a\u0430 \u043a\u0430\u0447\u0435\u0441\u0442\u0432\u043e graphics quality \u043f\u0440\u043e\u0444\u0438\u043b\u044c preset", "options.graphics options.ao options.renderClouds options.particles options.improvedTransparency options.mipmapLevels"}, {"\u043f\u0440\u043e\u0440\u0438\u0441\u043e\u0432\u043a\u0430 \u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0447\u0430\u043d\u043a\u0438 distance chunks", "options.renderDistance options.simulationDistance options.entityDistanceScaling"}, {"\u044f\u0440\u043a\u043e\u0441\u0442\u044c \u0441\u0432\u0435\u0442\u043b\u0435\u0435 \u0442\u0435\u043c\u043d\u043e brightness gamma", "options.gamma"}, {"\u043c\u044b\u0448\u044c \u043c\u044b\u0448\u043a\u0430 \u0447\u0443\u0432\u0441\u0442\u0432\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0435\u043d\u0441\u0430 mouse sensitivity", "options.sensitivity options.invert options.rawMouseInput options.discrete_mouse_scroll options.mouseWheelSensitivity"}, {"\u0437\u0432\u0443\u043a \u0433\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u0442\u0438\u0445\u043e \u0433\u0440\u043e\u043c\u043a\u043e sound volume audio", "soundCategory options.showSubtitles options.directionalAudio options.sounds"}, {"\u043c\u0443\u0437\u044b\u043a\u0430 music", "soundCategory.music"}, {"\u0444\u043e\u0432 \u043e\u0431\u0437\u043e\u0440 \u0443\u0433\u043e\u043b fov", "options.fov options.fovEffectScale"}, {"\u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441 \u0440\u0430\u0437\u043c\u0435\u0440 gui scale", "options.guiScale"}, {"\u043e\u043a\u043d\u043e \u044d\u043a\u0440\u0430\u043d fullscreen window", "options.fullscreen options.fullscreen.resolution"}, {"\u0447\u0430\u0442 \u0441\u043e\u043e\u0431\u0449\u0435\u043d\u0438\u044f chat messages", "options.chat"}, {"\u0442\u0440\u044f\u0441\u043a\u0430 \u043a\u0430\u0447\u0430\u043d\u0438\u0435 bobbing shake", "options.viewBobbing options.screenEffectScale options.damageTiltStrength"}, {"\u043a\u043b\u0430\u0432\u0438\u0448\u0438 \u043a\u043d\u043e\u043f\u043a\u0438 \u0443\u043f\u0440\u0430\u0432\u043b\u0435\u043d\u0438\u0435 keys controls binds", "key."}, {"\u0431\u0435\u0433 \u0441\u043f\u0440\u0438\u043d\u0442 sprint", "key.sprint options.sprint"}, {"\u043f\u0440\u0438\u0441\u0435\u0434 crouch sneak", "key.sneak options.key.toggleSneak options.sneak"}, {"\u043f\u0440\u044b\u0436\u043e\u043a jump", "key.jump options.autoJump"}, {"\u043e\u0431\u043b\u0430\u043a\u0430 clouds", "options.renderClouds options.renderCloudsDistance"}, {"\u0442\u0435\u043d\u0438 shadows", "options.entityShadows options.ao"}};

    private OptionSearch() {
    }

    public static boolean matches(String query, String caption, String key) {
        String q = OptionSearch.norm(query);
        if (q.isEmpty()) {
            return false;
        }
        String hay = OptionSearch.norm(caption) + " " + (key == null ? "" : key.toLowerCase(Locale.ROOT)) + " " + OptionSearch.synonyms(key);
        for (String word : q.split(" +")) {
            if (hay.contains(word)) continue;
            return false;
        }
        return true;
    }

    static String synonyms(String key) {
        if (key == null || key.isEmpty()) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        block0: for (String[] row : SYNONYMS) {
            for (String target : row[1].split(" ")) {
                if (!key.startsWith(target)) continue;
                out.append(row[0]).append(' ');
                continue block0;
            }
        }
        return out.toString();
    }

    private static String norm(String text) {
        return text == null ? "" : text.toLowerCase(Locale.ROOT).replace('\u0451', '\u0435').trim();
    }
}

