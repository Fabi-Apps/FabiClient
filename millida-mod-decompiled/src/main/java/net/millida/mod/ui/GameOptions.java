/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_304
 *  net.minecraft.class_310
 *  net.minecraft.class_315
 *  net.minecraft.class_339
 *  net.minecraft.class_3419
 *  net.minecraft.class_3675
 *  net.minecraft.class_3675$class_307
 *  net.minecraft.class_7172
 */
package net.millida.mod.ui;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.menu.OptRow;
import net.minecraft.class_1074;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_315;
import net.minecraft.class_339;
import net.minecraft.class_3419;
import net.minecraft.class_3675;
import net.minecraft.class_7172;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;

final class GameOptions {
    private static final Set<String> VIDEO = new HashSet<String>(Arrays.asList("fov", "renderDistance", "simulationDistance", "framerateLimit", "guiScale", "gamma", "graphicsMode", "ambientOcclusion", "cloudStatus", "particles", "biomeBlendRadius", "entityDistanceScaling", "entityShadows", "bobView", "enableVsync", "fullscreen", "attackIndicator", "mipmapLevels", "maxAnisotropyBit", "improvedTransparency", "menuBackgroundBlurriness", "screenEffectScale", "fovEffectScale", "damageTiltStrength", "inactivityFpsLimit", "cutoutLeaves", "weatherRadius", "vignette", "textureFiltering"));
    private static final Set<String> CONTROLS = new HashSet<String>(Arrays.asList("sensitivity", "invertYMouse", "touchscreen", "discreteMouseScroll", "mouseWheelSensitivity", "rawMouseInput", "autoJump", "toggleCrouch", "toggleSprint", "sneakToggled", "sprintToggled", "operatorItemsTab", "allowCursorChanges", "notificationDisplayTime"));
    private static final Set<String> CHAT = new HashSet<String>(Arrays.asList("chatVisibility", "chatScale", "chatOpacity", "chatLineSpacing", "chatDelay", "chatWidth", "chatHeightFocused", "chatHeightUnfocused", "textBackgroundOpacity", "autoSuggestions", "chatColors", "chatLinks", "chatLinksPrompt", "hideMatchedNames", "onlyShowSecureChat", "reducedDebugInfo", "saveChatDrafts"));
    private static final Set<String> ACCESS = new HashSet<String>(Arrays.asList("narrator", "darkMojangStudiosBackground", "hideLightningFlash", "highContrast", "panoramaSpeed", "glintSpeed", "glintStrength", "showSubtitles", "highContrastBlockOutline", "hideSplashTexts", "narratorHotkey", "backgroundForChatOnly"));
    private static final Map<String, String> CAPTIONS = new HashMap<String, String>();

    private GameOptions() {
    }

    static List<OptRow> rows(class_310 game) {
        ArrayList<OptRow> rows = new ArrayList<OptRow>();
        class_315 options = game.field_1690;
        for (Method method : class_315.class.getMethods()) {
            if (method.getParameterCount() != 0 || method.getReturnType() != class_7172.class) continue;
            try {
                class_7172 instance = (class_7172)method.invoke((Object)options, new Object[0]);
                if (instance == null) continue;
                String id = GameOptions.id(method.getName(), instance);
                rows.add(new Row(game, GameOptions.section(id), id, instance));
            }
            catch (ReflectiveOperationException | RuntimeException exception) {
                // empty catch block
            }
        }
        for (Object methodIter : class_3419.values()) {
            class_3419 method = (class_3419)methodIter;
            try {
                rows.add(new Row(game, "sound", "sound." + method.method_14840(), options.method_45578((class_3419)method)));
            }
            catch (LinkageError | RuntimeException throwable) {
                // empty catch block
            }
        }
        for (Object methodIter : options.field_1839) {
            class_304 method = (class_304)methodIter;
            rows.add(new KeyRow(game, (class_304)method));
        }
        Collections.sort(rows, new Comparator<OptRow>(){

            @Override
            public int compare(OptRow a, OptRow b) {
                return a.section().compareTo(b.section());
            }
        });
        return rows;
    }

    private static String id(String method, class_7172<?> instance) {
        if (!method.startsWith("method_") && !method.startsWith("m_")) {
            return method;
        }
        String key = GameOptions.captionKey(instance);
        if (key == null) {
            return method;
        }
        String known = CAPTIONS.get(key);
        if (known != null) {
            return known;
        }
        return key.startsWith("options.") ? key.substring("options.".length()) : key;
    }

    private static String captionKey(class_7172<?> instance) {
        for (Field field : class_7172.class.getDeclaredFields()) {
            if (field.getType() != class_2561.class) continue;
            try {
                field.setAccessible(true);
                Object caption = field.get(instance);
                if (!(caption instanceof class_2561) || !(((class_2561)caption).method_10851() instanceof class_2588)) continue;
                return ((class_2588)((class_2561)caption).method_10851()).method_11022();
            }
            catch (ReflectiveOperationException | RuntimeException unreadable) {
                return null;
            }
        }
        return null;
    }

    private static String section(String name) {
        if (VIDEO.contains(name)) {
            return "video";
        }
        if (CONTROLS.contains(name)) {
            return "controls";
        }
        if (CHAT.contains(name)) {
            return "chat";
        }
        if (ACCESS.contains(name)) {
            return "access";
        }
        return name.toLowerCase(Locale.ROOT).contains("sound") ? "sound" : "other";
    }

    static boolean press(int code) {
        KeyRow row = KeyRow.waiting;
        if (row == null) {
            return false;
        }
        if (code == 256) {
            KeyRow.waiting = null;
        } else {
            row.bind(code);
        }
        return true;
    }

    static {
        String[] pairs = new String[]{"options.graphics", "graphicsMode", "options.ao", "ambientOcclusion", "options.renderClouds", "cloudStatus", "options.viewBobbing", "bobView", "options.vsync", "enableVsync", "options.accessibility.menu_background_blurriness", "menuBackgroundBlurriness", "options.invertMouse", "invertYMouse", "options.discrete_mouse_scroll", "discreteMouseScroll", "key.sneak", "toggleCrouch", "key.sprint", "toggleSprint", "options.notifications.display_time", "notificationDisplayTime", "options.chat.visibility", "chatVisibility", "options.chat.scale", "chatScale", "options.chat.opacity", "chatOpacity", "options.chat.line_spacing", "chatLineSpacing", "options.chat.delay_instant", "chatDelay", "options.chat.width", "chatWidth", "options.chat.height.focused", "chatHeightFocused", "options.chat.height.unfocused", "chatHeightUnfocused", "options.accessibility.text_background_opacity", "textBackgroundOpacity", "options.autoSuggestCommands", "autoSuggestions", "options.chat.color", "chatColors", "options.chat.links", "chatLinks", "options.chat.links.prompt", "chatLinksPrompt", "options.darkMojangStudiosBackgroundColor", "darkMojangStudiosBackground", "options.hideLightningFlashes", "hideLightningFlash", "options.accessibility.high_contrast", "highContrast", "options.accessibility.panorama_speed", "panoramaSpeed", "options.accessibility.narrator_hotkey", "narratorHotkey", "options.accessibility.high_contrast_block_outline", "highContrastBlockOutline"};
        int i = 0;
        while (i + 1 < pairs.length) {
            CAPTIONS.put(pairs[i], pairs[i + 1]);
            i += 2;
        }
    }

    private static final class Row
    implements OptRow {
        private final class_310 game;
        private final String section;
        private final String id;
        private final class_7172<?> option;
        private final int min;
        private final int max;
        private final boolean unit;
        private String name = "";
        private String value = "";

        Row(class_310 game, String section, String id, class_7172<?> option) {
            this.game = game;
            this.section = section;
            this.id = id;
            this.option = option;
            int lo = 0;
            int hi = 0;
            boolean fraction = false;
            for (Field field : class_7172.class.getDeclaredFields()) {
                if (!field.getType().getSimpleName().contains("ValueSet") && !field.getType().isInterface()) continue;
                try {
                    field.setAccessible(true);
                    Object set = field.get(option);
                    if (set == null) continue;
                    Method minimum = Row.find(set, "minInclusive");
                    Method maximum = Row.find(set, "maxInclusive");
                    if (minimum != null && maximum != null) {
                        lo = (Integer)minimum.invoke(set, new Object[0]);
                        hi = (Integer)maximum.invoke(set, new Object[0]);
                        if (hi - lo <= 4096) continue;
                        hi = lo;
                        continue;
                    }
                    if (!set.getClass().getSimpleName().contains("UnitDouble") && !set.toString().contains("UnitDouble")) continue;
                    fraction = true;
                }
                catch (ReflectiveOperationException | RuntimeException exception) {
                    // empty catch block
                }
            }
            this.min = lo;
            this.max = hi;
            this.unit = fraction;
            this.refresh();
        }

        private static Method find(Object target, String name) {
            try {
                Method m = target.getClass().getMethod(name, new Class[0]);
                m.setAccessible(true);
                return m;
            }
            catch (NoSuchMethodException | RuntimeException none) {
                for (Class<?> type : target.getClass().getInterfaces()) {
                    try {
                        return type.getMethod(name, new Class[0]);
                    }
                    catch (NoSuchMethodException noSuchMethodException) {
                    }
                }
                return null;
            }
        }

        private void refresh() {
            try {
                class_339 widget = this.option.method_57701(this.game.field_1690);
                String text = widget.method_25369().getString();
                int colon = text.indexOf(": ");
                this.name = colon > 0 ? text.substring(0, colon) : text;
                this.value = colon > 0 ? text.substring(colon + 2) : String.valueOf(this.option.method_41753());
            }
            catch (RuntimeException failed) {
                this.name = String.valueOf(this.option.method_41753());
            }
        }

        @Override
        public String section() {
            return this.section;
        }

        @Override
        public String id() {
            return this.id;
        }

        @Override
        public String name() {
            return this.name;
        }

        @Override
        public String value() {
            return this.value;
        }

        @Override
        public int kind() {
            Object now = this.option.method_41753();
            if (now instanceof Boolean) {
                return 0;
            }
            if (now instanceof Integer && this.max > this.min) {
                return 1;
            }
            if (now instanceof Double && this.unit) {
                return 1;
            }
            return 3;
        }

        @Override
        public float fraction() {
            Object now = this.option.method_41753();
            if (now instanceof Integer && this.max > this.min) {
                return (float)((Integer)now - this.min) / (float)(this.max - this.min);
            }
            return now instanceof Double ? ((Double)now).floatValue() : 0.0f;
        }

        @Override
        public void set(float fraction) {
            float f = Math.max(0.0f, Math.min(1.0f, fraction));
            Object now = this.option.method_41753();
            if (now instanceof Integer && this.max > this.min) {
                ((class_7172)this.option).method_41748((this.min + Math.round(f * (float)(this.max - this.min))));
            } else if (now instanceof Double) {
                ((class_7172)this.option).method_41748(f);
            } else {
                return;
            }
            this.game.field_1690.method_1640();
            this.refresh();
        }

        @Override
        public void click() {
            Object now = this.option.method_41753();
            if (now instanceof Boolean) {
                ((class_7172)this.option).method_41748(((Boolean)now == false ? 1 : 0));
                this.game.field_1690.method_1640();
                this.refresh();
            }
        }

        @Override
        public boolean on() {
            Object now = this.option.method_41753();
            return now instanceof Boolean && (Boolean)now != false;
        }

        @Override
        public boolean listening() {
            return false;
        }
    }

    private static final class KeyRow
    implements OptRow {
        static KeyRow waiting;
        private final class_310 game;
        private final class_304 key;

        KeyRow(class_310 game, class_304 key) {
            this.game = game;
            this.key = key;
        }

        @Override
        public String section() {
            return "keys";
        }

        @Override
        public String id() {
            return this.key.method_1431();
        }

        @Override
        public String name() {
            return class_1074.method_4662((String)this.key.method_1431(), (Object[])new Object[0]);
        }

        @Override
        public String value() {
            return this.key.method_16007().getString();
        }

        @Override
        public int kind() {
            return 2;
        }

        @Override
        public float fraction() {
            return 0.0f;
        }

        @Override
        public void set(float fraction) {
        }

        @Override
        public void click() {
            waiting = this;
        }

        @Override
        public boolean on() {
            return false;
        }

        @Override
        public boolean listening() {
            return waiting == this;
        }

        void bind(int code) {
            this.key.method_1422(code < 0 ? class_3675.field_16237 : class_3675.class_307.field_1668.method_1447(code));
            class_304.method_1426();
            this.game.field_1690.method_1640();
            waiting = null;
        }
    }
}

