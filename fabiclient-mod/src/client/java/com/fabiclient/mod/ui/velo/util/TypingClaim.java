/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

/**
 * 26.3 (SDL3) only delivers typed text while someone has switched text input on - vanilla does that for its own text fields
 * only. Velo's screens that take typing without one (the R-Shift search: "type anywhere", the windows' own fields) got no
 * letters at all on Windows, where SDL is strict about it (2026-11-28: "search bar on windows doesn't work in R-Shift").
 * They claim text input while they're open. Elsewhere (GLFW) characters always arrive: nothing to do.
 */
public final class TypingClaim {

	private TypingClaim() {
	}

	/** Switches text input on ({@code on}) or off for {@code owner} (the screen). */
	public static void set(Object owner, boolean on) {
	}
}
