package com.fabiclient.mod.ui.fabi.title;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;

final class FabiButtonIcons {
	private static final Map<String, String> KEYS = new HashMap<>();
	private static final Map<AbstractWidget, String> FORCED = new WeakHashMap<>();

	private FabiButtonIcons() {
	}

	static void force(AbstractWidget widget, String icon) {
		FORCED.put(widget, icon);
	}

	private static void put(String icon, String... keys) {
		for (String key : keys) {
			KEYS.put(key, icon);
		}
	}

	static String of(AbstractWidget widget) {
		String forced = FORCED.get(widget);
		if (forced != null) {
			return forced;
		}
		if (widget instanceof CycleButton<?> cycle) {
			Object value = cycle.getValue();
			if (value instanceof Enum<?> choice) {
				String byValue = value(choice.name().toLowerCase(Locale.ROOT));
				if (byValue != null) {
					return byValue;
				}
			}
			if (value instanceof Boolean on) {
				String key = key(widget.getMessage(), true);
				String mapped = key == null ? null : KEYS.get(key);
				return mapped != null ? mapped : (on ? "d_check" : "d_x");
			}
		}
		String key = key(widget.getMessage(), true);
		String icon = key == null ? null : KEYS.get(key);
		if (icon == null && widget.getMessage() != null && widget.getMessage().getString().startsWith("FabiClient")) {
			return "menu";
		}
		return icon != null ? icon : "d_chev_r";
	}

	private static String value(String name) {
		return switch (name) {
			case "survival" -> "sword";
			case "hardcore" -> "skull";
			case "creative" -> "d_sparkles";
			case "adventure" -> "map";
			case "spectator" -> "eye";
			case "debug" -> "settings";
			case "peaceful" -> "d_sparkles";
			case "easy" -> "star";
			case "normal" -> "star_on";
			case "hard" -> "d_swords";
			default -> null;
		};
	}

	private static String key(Component message, boolean resolveGeneric) {
		if (message == null) {
			return null;
		}
		ComponentContents contents = message.getContents();
		if (!(contents instanceof TranslatableContents translatable)) {
			return null;
		}
		if (resolveGeneric && "options.generic_value".equals(translatable.getKey())
				&& translatable.getArgs().length > 0 && translatable.getArgs()[0] instanceof Component inner) {
			return key(inner, false);
		}
		return translatable.getKey();
	}

	static {
		put("play", "selectWorld.select", "selectWorld.play", "menu.singleplayer", "menu.returnToGame");
		put("d_plus", "selectWorld.create");
		put("d_wrench", "selectWorld.edit", "selectWorld.edit.title");
		put("trash", "selectWorld.delete", "selectWorld.deleteButton");
		put("d_reset", "selectWorld.recreate", "controls.resetAll", "controls.reset");
		put("arrow_left", "gui.back", "gui.cancel", "gui.toMenu", "gui.toTitle");
		put("d_check", "gui.done", "gui.proceed", "gui.yes", "gui.ok", "gui.continue", "selectWorld.edit.save");
		put("d_x", "gui.no");
		put("download", "selectWorld.edit.backup");
		put("mods_folder", "selectWorld.dataPacks", "selectWorld.edit.backupFolder", "selectWorld.edit.openFolder",
				"options.resourcepack", "resourcePack.title");
		put("reload", "selectWorld.edit.resetIcon");
		put("d_zap", "selectWorld.edit.optimize");
		put("d_external", "selectWorld.edit.export_worldgen_settings", "chat.link.open");
		put("d_sliders", "selectWorld.gameRules", "editGamerule.title");
		put("d_sparkles", "selectWorld.experiments", "options.graphics.preset", "options.graphics", "options.particles");
		put("settings", "selectWorld.customizeType", "menu.options", "options.title", "options.mouse_settings", "options.mouse_settings.title");
		put("map", "selectWorld.mapType");
		put("keyboard", "selectWorld.allowCommands", "selectWorld.allowCommands.new", "controls.keybinds", "controls.keybinds.title");
		put("extensions", "selectWorld.mapFeatures");
		put("store", "selectWorld.bonusItems");
		put("d_search", "selectWorld.search");
		put("link", "selectWorld.seedInfo", "selectWorld.enterSeed", "menu.server_links", "options.chat.links", "options.chat.links.prompt");
		put("copy", "chat.copy", "chat.copy.click");
		put("logout", "menu.returnToMenu", "menu.disconnect", "menu.quit");
		put("friends", "menu.shareToLan", "options.controls", "controls.title");
		put("trophy", "gui.advancements", "menu.advancements");
		put("stats", "gui.stats", "menu.stats");
		put("feedback", "menu.feedback", "menu.sendFeedback", "options.chat", "options.chat.title", "options.chat.visibility", "options.showSubtitles");
		put("bugs", "menu.reportBugs");
		put("flag", "menu.playerReporting");
		put("skins", "options.skinCustomisation", "options.skinCustomisation.title");
		put("volume", "options.sounds", "options.sounds.title", "options.directionalAudio", "options.narrator");
		put("rendering", "options.video", "options.videoTitle", "options.vsync");
		put("language", "options.language", "options.language.title");
		put("accessibility", "options.accessibility", "options.accessibility.title");
		put("globe", "options.online", "options.online.title");
		put("debug", "options.telemetry", "telemetry_info.screen.title", "options.credits_and_attribution", "credits_and_attribution.screen.title");
		put("expand", "options.fullscreen");
		put("d_cloud", "options.renderClouds");
		put("d_bulb", "options.ao");
		put("walk", "options.viewBobbing");
		put("sword", "options.attackIndicator");
		put("jump", "options.autoJump");
		put("bolt", "options.sprint", "key.sprint");
		put("hud", "options.font", "options.font.title");
		put("capes", "options.modelPart.cape");
	}
}
