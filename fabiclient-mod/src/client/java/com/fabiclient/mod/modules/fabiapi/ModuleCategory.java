/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.modules.fabiapi;

/**
 * Top-level categories shown as tabs in the in-game mod panel and the
 * launcher's module browser. Mirrors section 5/6 of the design spec.
 */
public enum ModuleCategory {
	PERFORMANCE("Performance"),
	HUD("HUD"),
	RENDERING("Rendering"),
	SERVER_TOOLS("Server Tools"),
	DEBUG("Debug"),
	COSMETICS("Cosmetics"),
	QOL("Quality of Life"),
	PVP("PvP"),
	/** Addons (the optional velo-addons jar, invite only) - listed on their own, below the core categories. */
	ADDONS("Addons");

	private final String displayName;

	ModuleCategory(String displayName) {
		this.displayName = displayName;
	}

	public String displayName() {
		return displayName;
	}
}
