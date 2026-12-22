/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.window;

import net.minecraft.client.gui.screens.Screen;

/** A module that belongs to a bigger feature screen (Capes, Waypoints...) gets a big shortcut button in its settings window. */
public interface ModuleShortcut {

	String shortcutLabel();

	/** Opens the feature screen; {@code parent} is the settings window to come back to. */
	void openShortcut(Screen parent);
}
