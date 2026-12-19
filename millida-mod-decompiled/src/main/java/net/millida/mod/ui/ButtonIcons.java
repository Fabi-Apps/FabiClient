/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2561
 *  net.minecraft.class_2588
 *  net.minecraft.class_339
 *  net.minecraft.class_5676
 *  net.minecraft.class_7417
 */
package net.millida.mod.ui;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.class_2561;
import net.minecraft.class_2588;
import net.minecraft.class_339;
import net.minecraft.class_5676;
import net.minecraft.class_7417;

final class ButtonIcons {
    private static final Map<String, String> KEYS = new HashMap<String, String>();
    private static final Map<class_339, String> FORCED = new WeakHashMap<class_339, String>();

    private ButtonIcons() {
    }

    static void force(class_339 widget, String icon) {
        FORCED.put(widget, icon);
    }

    private static void put(String icon, String ... keys) {
        for (String key : keys) {
            KEYS.put(key, icon);
        }
    }

    static String of(class_339 widget) {
        String key;
        String icon;
        String forced = FORCED.get(widget);
        if (forced != null) {
            return forced;
        }
        if (widget instanceof class_5676) {
            Enum choice;
            String byValue;
            class_5676 cycle = (class_5676)widget;
            Object value = cycle.method_32603();
            if (value instanceof Enum && (byValue = ButtonIcons.value((choice = (Enum)value).name().toLowerCase(Locale.ROOT))) != null) {
                return byValue;
            }
            if (value instanceof Boolean) {
                String icon2;
                Boolean on = (Boolean)value;
                String key2 = ButtonIcons.key(widget.method_25369(), true);
                String string = icon2 = key2 == null ? null : KEYS.get(key2);
                return icon2 != null ? icon2 : (on != false ? "check" : "x");
            }
        }
        String string = icon = (key = ButtonIcons.key(widget.method_25369(), true)) == null ? null : KEYS.get(key);
        if (icon == null && widget.method_25369() != null && widget.method_25369().getString().startsWith("FabiClient")) {
            return "millida-mark";
        }
        return icon != null ? icon : "chev-r";
    }

    private static String value(String name) {
        switch (name) {
            case "survival": {
                return "sword";
            }
            case "hardcore": {
                return "heart";
            }
            case "creative": {
                return "blocks";
            }
            case "adventure": {
                return "map";
            }
            case "spectator": {
                return "eye";
            }
            case "debug": {
                return "settings";
            }
            case "peaceful": {
                return "sun";
            }
            case "easy": {
                return "smile";
            }
            case "normal": {
                return "star";
            }
            case "hard": {
                return "flame";
            }
        }
        return null;
    }

    private static String key(class_2561 message, boolean name) {
        Object object;
        class_7417 class_74172;
        if (message == null || !((class_74172 = message.method_10851()) instanceof class_2588)) {
            return null;
        }
        class_2588 translatable = (class_2588)class_74172;
        if (name && translatable.method_11022().equals("options.generic_value") && translatable.method_11023().length > 0 && (object = translatable.method_11023()[0]) instanceof class_2561) {
            class_2561 inner = (class_2561)object;
            return ButtonIcons.key(inner, false);
        }
        return translatable.method_11022();
    }

    static {
        ButtonIcons.put("play", "selectWorld.select", "selectWorld.play", "menu.singleplayer");
        ButtonIcons.put("plus", "selectWorld.create");
        ButtonIcons.put("edit", "selectWorld.edit", "selectWorld.edit.title");
        ButtonIcons.put("trash", "selectWorld.delete", "selectWorld.deleteButton");
        ButtonIcons.put("restart", "selectWorld.recreate");
        ButtonIcons.put("arrow-l", "gui.back", "gui.cancel", "gui.toMenu", "gui.toTitle");
        ButtonIcons.put("check", "gui.done", "gui.proceed", "gui.yes", "gui.ok", "gui.continue", "selectWorld.edit.save");
        ButtonIcons.put("x", "gui.no");
        ButtonIcons.put("download", "selectWorld.edit.backup");
        ButtonIcons.put("box", "selectWorld.dataPacks");
        ButtonIcons.put("folder", "selectWorld.edit.backupFolder", "selectWorld.edit.openFolder");
        ButtonIcons.put("brush", "selectWorld.edit.resetIcon");
        ButtonIcons.put("zap", "selectWorld.edit.optimize");
        ButtonIcons.put("upload", "selectWorld.edit.export_worldgen_settings");
        ButtonIcons.put("list", "selectWorld.gameRules", "editGamerule.title");
        ButtonIcons.put("sparkle", "selectWorld.experiments");
        ButtonIcons.put("settings", "selectWorld.customizeType");
        ButtonIcons.put("map", "selectWorld.mapType");
        ButtonIcons.put("key", "selectWorld.allowCommands", "selectWorld.allowCommands.new");
        ButtonIcons.put("blocks", "selectWorld.mapFeatures");
        ButtonIcons.put("chest", "selectWorld.bonusItems");
        ButtonIcons.put("search", "selectWorld.search");
        ButtonIcons.put("link", "selectWorld.seedInfo", "selectWorld.enterSeed");
        ButtonIcons.put("ext", "chat.link.open");
        ButtonIcons.put("copy", "chat.copy", "chat.copy.click");
        ButtonIcons.put("play", "menu.returnToGame");
        ButtonIcons.put("settings", "menu.options", "options.title");
        ButtonIcons.put("logout", "menu.returnToMenu", "menu.disconnect", "menu.quit");
        ButtonIcons.put("users", "menu.shareToLan");
        ButtonIcons.put("trophy", "gui.advancements", "menu.advancements");
        ButtonIcons.put("list", "gui.stats", "menu.stats");
        ButtonIcons.put("msg", "menu.feedback", "menu.sendFeedback");
        ButtonIcons.put("alert", "menu.reportBugs");
        ButtonIcons.put("flag", "menu.playerReporting");
        ButtonIcons.put("link", "menu.server_links");
        ButtonIcons.put("shirt", "options.skinCustomisation", "options.skinCustomisation.title");
        ButtonIcons.put("volume", "options.sounds", "options.sounds.title");
        ButtonIcons.put("monitor", "options.video", "options.videoTitle", "options.vsync");
        ButtonIcons.put("hand", "options.controls", "controls.title");
        ButtonIcons.put("language", "options.language", "options.language.title");
        ButtonIcons.put("msg", "options.chat", "options.chat.title", "options.chat.visibility", "options.showSubtitles");
        ButtonIcons.put("box", "options.resourcepack", "resourcePack.title");
        ButtonIcons.put("access", "options.accessibility", "options.accessibility.title");
        ButtonIcons.put("info", "options.telemetry", "telemetry_info.screen.title");
        ButtonIcons.put("book", "options.credits_and_attribution", "credits_and_attribution.screen.title");
        ButtonIcons.put("server", "options.online", "options.online.title");
        ButtonIcons.put("tap", "options.mouse_settings", "options.mouse_settings.title");
        ButtonIcons.put("key", "controls.keybinds", "controls.keybinds.title");
        ButtonIcons.put("restart", "controls.resetAll", "controls.reset");
        ButtonIcons.put("sparkle", "options.graphics.preset", "options.graphics");
        ButtonIcons.put("maximize", "options.fullscreen");
        ButtonIcons.put("m-clouds", "options.renderClouds");
        ButtonIcons.put("m-particles", "options.particles");
        ButtonIcons.put("sun", "options.ao");
        ButtonIcons.put("m-no-bobbing", "options.viewBobbing");
        ButtonIcons.put("m-attack-indicator", "options.attackIndicator");
        ButtonIcons.put("m-jump", "options.autoJump");
        ButtonIcons.put("m-sprint", "options.sprint", "key.sprint");
        ButtonIcons.put("headset", "options.directionalAudio");
        ButtonIcons.put("ear", "options.narrator");
        ButtonIcons.put("link", "options.chat.links", "options.chat.links.prompt");
        ButtonIcons.put("m-font", "options.font", "options.font.title");
        ButtonIcons.put("cape", "options.modelPart.cape");
    }
}

