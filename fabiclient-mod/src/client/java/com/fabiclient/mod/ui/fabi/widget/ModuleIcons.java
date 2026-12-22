/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.widget;

import net.minecraft.resources.Identifier;

import java.util.Set;

/**
 * Maps each module id to a custom Lucide-derived icon texture (see
 * NOTICE.md) instead of a vanilla item stand-in - a uniform, modern icon set
 * that recolors live with the active theme (the source PNGs are white
 * strokes on transparent, tinted at draw time by {@link FabiModuleTile}) or
 * {@link #DEFAULT} if a module id has none registered.
 */
public final class ModuleIcons {

	// A real dedicated fallback asset - not a reference to one of the named
	// module icons above, which previously pointed at a filename ("target")
	// that only ever existed under its own module id ("custom-crosshair.png"),
	// making the fallback itself resolve to a missing texture.
	public static final Identifier DEFAULT = texture("default");

	private static final Set<String> KNOWN_IDS = Set.of(
			"fps-counter", "ping-display", "coordinates", "clock", "armor-durability",
			"potion-timers", "held-item", "keystrokes", "actionbar-log", "session-stats", "waypoints",
			"toggle-sprint", "toggle-sneak", "zoom", "cape-cosmetics", "frame-time-graph", "memory-monitor",
			"gpu-utilization", "particle-limiter", "performance-boost", "motion-blur",
			"full-bright", "fov", "mouse-buttons", "copy-coordinates", "entity-count-overlay", "chunk-border-overlay",
			"hitbox-visualizer", "world-border-visualizer", "light-level-overlay", "tps-tick-graph",
			"packet-traffic-monitor", "particle-debug-overlay", "sound-debug-overlay", "client-log-viewer",
			"resource-reload-hotkeys", "keybind-conflict-checker", "looking-at-inspector", "command-keybinds",
			"scoreboard-hud", "custom-crosshair", "minimap", "session-auto-fixer", "tnt-timer", "block-outline",
			"time-weather-fog", "small-caps", "kill-effects", "input-sampler", "background-queue", "friends", "totem-counter", "shader-cache",
			"hearts", "hunger", "armor-bar", "xp-bar", "hotbar", "hotbar-layout", "chat-layout", "world-map",
			"boss-bar", "shulker-preview", "better-f3", "spawn-radius", "simulation-distance",
			"old-animations", "hit-color", "hit-particles", "cooldowns", "health-indicator", "enemy-effects", "enemy-hunger", "opponent-armor",
			"target-hud", "combo-counter", "reach-display", "pot-counter", "anti-farm-lag", "item-position",
			"damage-numbers", "hit-sounds", "auto-gg", "height-limit", "speed-hud", "direction-hud", "arrow-counter",
			"low-health-warning", "low-fire", "clips", "fight-recap", "party-ping", "server-overlays", "player-levels", "mode-presets", "chat-tweaks", "hopper-speed", "fast-grow", "hud-style", "wings-cosmetics", "aura-cosmetics",
			// Core modules that showed the fallback grid before (tools/icons/module_icons.json)
			"attack-indicator", "auto-reconnect", "chunk-load-profiler", "entity-detail", "fly-speed", "free-look",
			"module-profiler", "nick-hider", "phantom", "render-culling", "fabi-network", "screen-stretch",
			"hide-foliage", "container-animations", "emoji-chat", "anti-coords-leak", "anti-deepslate", "fabi-shaders",
			"no-break-particles", "no-texture", "no-light", "distant-detail", "totem-pops", "emotes", "media-player", "lyrics", "tier-tagger", "sound-volume", "voice-chat");

	/** Maps FabiClient's snake_case/short module ids onto the real Lucide icon PNGs in textures/icon/module/. */
	private static final java.util.Map<String, String> ALIASES = java.util.Map.ofEntries(
			java.util.Map.entry("animations", "old-animations"),
			java.util.Map.entry("armor_status", "armor-durability"),
			java.util.Map.entry("block_outline", "block-outline"),
			java.util.Map.entry("chunk_borders", "chunk-border-overlay"),
			java.util.Map.entry("clock", "clock"),
			java.util.Map.entry("coordinates", "coordinates"),
			java.util.Map.entry("cps", "mouse-buttons"),
			java.util.Map.entry("custom_crosshair", "custom-crosshair"),
			java.util.Map.entry("damage_tint", "low-health-warning"),
			java.util.Map.entry("day_playtime", "session-stats"),
			java.util.Map.entry("direction", "direction-hud"),
			java.util.Map.entry("fov_changer", "fov"),
			java.util.Map.entry("fps", "fps-counter"),
			java.util.Map.entry("freelook", "free-look"),
			java.util.Map.entry("fullbright", "full-bright"),
			java.util.Map.entry("hide_armor", "opponent-armor"),
			java.util.Map.entry("hitboxes", "hitbox-visualizer"),
			java.util.Map.entry("inventory_hud", "inventory-hud"),
			java.util.Map.entry("item_physics", "item-physics"),
			java.util.Map.entry("keystrokes", "keystrokes"),
			java.util.Map.entry("leave_guard", "shield-indicator"),
			java.util.Map.entry("low_fire", "low-fire"),
			java.util.Map.entry("low_shield", "shield-indicator"),
			java.util.Map.entry("memory", "memory-monitor"),
			java.util.Map.entry("menu_blur", "color-grading"),
			java.util.Map.entry("menu_style", "hud-style"),
			java.util.Map.entry("minimap", "minimap"),
			java.util.Map.entry("motion_blur", "motion-blur"),
			java.util.Map.entry("nametag_style", "own-name-tag"),
			java.util.Map.entry("no_bobbing", "item-position"),
			java.util.Map.entry("no_fluid_overlay", "clear-liquids"),
			java.util.Map.entry("no_hurt_cam", "hit-color"),
			java.util.Map.entry("optimization", "performance-boost"),
			java.util.Map.entry("particles_trails", "hit-particles"),
			java.util.Map.entry("ping", "ping-display"),
			java.util.Map.entry("potions", "potion-timers"),
			java.util.Map.entry("quick_panel", "rm-toolbar"),
			java.util.Map.entry("rewind", "fabi-rewind"),
			java.util.Map.entry("server", "server-hud"),
			java.util.Map.entry("skin_layers_3d", "mini-player"),
			java.util.Map.entry("speed", "speed-hud"),
			java.util.Map.entry("stable_fov", "fov"),
			java.util.Map.entry("streamer_mode", "nick-hider"),
			java.util.Map.entry("target_hud", "target-hud"),
			java.util.Map.entry("time_changer", "time-weather-fog"),
			java.util.Map.entry("toggle_sprint", "toggle-sprint"),
			java.util.Map.entry("waila", "looking-at-inspector"),
			java.util.Map.entry("wavey_cape", "cape-cosmetics"),
			java.util.Map.entry("waypoints", "waypoints"),
			java.util.Map.entry("weather_local", "time-weather-fog"),
			java.util.Map.entry("zoom", "zoom"),
			java.util.Map.entry("browser", "youtube"),
			java.util.Map.entry("inventory_scale", "inventory-hud"),
			java.util.Map.entry("low_latency", "input-sampler"),
			java.util.Map.entry("fabi_shaders_info", "fabi-shaders"));

	private ModuleIcons() {
	}

	/** Icons other jars (an add-on) bring for their own modules. */
	private static final java.util.Map<String, Identifier> EXTRA = new java.util.concurrent.ConcurrentHashMap<>();
	private static final java.util.Map<String, Identifier> RESOLVED = new java.util.concurrent.ConcurrentHashMap<>();

	public static void register(String moduleId, Identifier texture) {
		EXTRA.put(moduleId, texture);
	}

	public static Identifier textureFor(String moduleId) {
		Identifier extra = EXTRA.get(moduleId);
		if (extra != null) {
			return extra;
		}
		if (moduleId.equals("low-latency")) {
			return texture("input-sampler"); // same subject: input lag
		}
		if (moduleId.equals("fabi-shaders-info")) {
			return texture("fabi-shaders"); // the note shown instead of Velo Shaders on versions without them
		}
		String mapped = ALIASES.getOrDefault(moduleId, moduleId);
		// by what really exists (alias first, then exact id, then hyphenated id): avoids the 4-square default icon
		return RESOLVED.computeIfAbsent(moduleId, id -> {
			String hyphen = id.replace('_', '-');
			String[] candidates = {mapped, id, hyphen};
			try {
				var rm = net.minecraft.client.Minecraft.getInstance().getResourceManager();
				for (String c : candidates) {
					Identifier tex = texture(c);
					if (rm.getResource(tex).isPresent()) {
						return tex;
					}
				}
				return DEFAULT;
			} catch (RuntimeException e) {
				if (KNOWN_IDS.contains(mapped)) return texture(mapped);
				if (KNOWN_IDS.contains(id)) return texture(id);
				if (KNOWN_IDS.contains(hyphen)) return texture(hyphen);
				return DEFAULT;
			}
		});
	}

	private static Identifier texture(String id) {
		return Identifier.fromNamespaceAndPath("fabiclient", "textures/icon/module/" + id + ".png");
	}
}
