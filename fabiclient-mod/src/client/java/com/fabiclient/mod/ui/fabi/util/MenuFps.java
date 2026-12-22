/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.util;

/** The menus' frame cap: 120, or the monitor's refresh rate if that's lower (at least vanilla's 60). */
public final class MenuFps {

	private static long checkedAt;
	private static int cap = 120;

	private MenuFps() {
	}

	public static int cap() {
		long now = System.currentTimeMillis();
		if (now - checkedAt > 2000) {   // the window can move to another monitor
			checkedAt = now;
			try {
				int refresh = refreshRate();
				cap = refresh >= 30 ? Math.max(60, Math.min(120, refresh)) : 120;
			} catch (Throwable ignored) {
				cap = 120;
			}
		}
		return cap;
	}

	/**
	 * The Escape menu is open over a world. Vanilla doesn't cap that at all (only menus outside a world), so it drew the
	 * world and its blur as fast as it could - uneven pacing on high-FPS PCs, and a hot iGPU (players called it laggy).
	 */
	public static boolean pauseMenuOpen() {
		var client = net.minecraft.client.Minecraft.getInstance();
		return client.level != null && client.screen instanceof net.minecraft.client.gui.screens.PauseScreen;
	}

	public static int refreshRate() {
		return net.minecraft.client.Minecraft.getInstance().getWindow().getRefreshRate();
	}
}
