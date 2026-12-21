/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.window;

/**
 * A page of the one-window Velo menu (dev build, {@link com.fabiclient.mod.ui.velo.client.Preview#ON}): every page shares the
 * same frame and the icon rail on the left ({@link MenuShell}); switching pages only swaps what's inside.
 */
public interface MenuPage {

	/** The rail entry this page belongs to ("modules", "skins", "friends"...). */
	String railId();

	/** Pages built for a narrow window keep that width, centred in the frame, instead of stretching across it. */
	default int shellMaxContentWidth() {
		return Integer.MAX_VALUE;
	}
}
