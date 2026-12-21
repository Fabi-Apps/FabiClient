/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.drawer;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.fabiclient.mod.core.FabiPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * What R-Shift opens (Settings > Controls): the last size you used (default), always the panel, or always the full menu.
 * Saved in {@code drawer.json}.
 */
public final class DrawerPrefs {

	public static final String LAST = "Last used";
	public static final String PANEL = "Panel";
	public static final String FULL = "Full menu";

	private static String mode;
	private static boolean lastFull;
	private static boolean toured;
	/** Menu size (Settings > Controls): 1 = the designed size, up to 1.4 for players who find it too small. */
	private static float size = 1f;

	private DrawerPrefs() {
	}

	private static Path file() {
		return FabiPaths.config().resolve("drawer.json");
	}

	private static void load() {
		if (mode != null) {
			return;
		}
		mode = LAST;
		// FabiClient: el menú abre como panel lateral compacto (como el launcher); "Last used" recuerda si lo expanden.
		// (Antes arrancaba con el menú completo y en pantallas grandes se veía enorme - reporte Fabi, 2026-12-21.)
		lastFull = false;
		try {
			if (Files.exists(file())) {
				JsonObject o = new Gson().fromJson(Files.readString(file(), StandardCharsets.UTF_8), JsonObject.class);
				if (o != null && o.has("mode")) {
					String m = o.get("mode").getAsString();
					mode = m.equals(PANEL) || m.equals(FULL) ? m : LAST;
				}
				lastFull = o != null && o.has("lastFull") && o.get("lastFull").getAsBoolean();
				toured = o != null && o.has("toured") && o.get("toured").getAsBoolean();
				size = o != null && o.has("size") ? Math.max(1f, Math.min(1.4f, o.get("size").getAsFloat())) : 1f;
				// Migración 1.0.5: quien venía de la 1.0.4 tiene lastFull=true guardado; el panel compacto pasa a ser
				// el default una vez (su elección se recuerda a partir de ahí).
				int prefsVersion = o != null && o.has("prefsVersion") ? o.get("prefsVersion").getAsInt() : 1;
				if (prefsVersion < 2) {
					lastFull = false;
					toured = true;
					save();
				}
			}
		} catch (Exception ignored) {
			// unreadable: defaults
		}
	}

	private static void save() {
		try {
			JsonObject o = new JsonObject();
			o.addProperty("mode", mode);
			o.addProperty("lastFull", lastFull);
			o.addProperty("toured", toured);
			o.addProperty("size", size);
			o.addProperty("prefsVersion", 2);
			Files.createDirectories(file().getParent());
			Files.writeString(file(), o.toString(), StandardCharsets.UTF_8);
		} catch (Exception ignored) {
			// not saved this time
		}
	}

	public static String mode() {
		load();
		return mode;
	}

	/** Settings row: Last used > Panel > Full menu > ... */
	public static void cycleMode() {
		load();
		mode = mode.equals(LAST) ? PANEL : mode.equals(PANEL) ? FULL : LAST;
		save();
	}

	/** Whether R-Shift opens the full menu. */
	public static boolean startFull() {
		load();
		return mode.equals(FULL) || (mode.equals(LAST) && lastFull);
	}

	/** Whether the short R-Shift tour has been shown (or skipped). */
	public static boolean toured() {
		load();
		return toured;
	}

	/** Settings > Controls "Menu tour": false shows it again the next time the menu opens. */
	public static void setToured(boolean value) {
		load();
		if (toured != value) {
			toured = value;
			save();
		}
	}

	/** How big the R-Shift menu is drawn: 1 (the designed size) to 1.4. */
	public static float size() {
		load();
		return size;
	}

	public static void setSize(float value) {
		load();
		float v = Math.max(1f, Math.min(1.4f, value));
		if (v != size) {
			size = v;
			save();
		}
	}

	/** The size the menu was left in (for "Last used"). */
	public static void rememberFull(boolean full) {
		load();
		if (lastFull != full) {
			lastFull = full;
			save();
		}
	}
}
