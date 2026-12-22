/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.widget;

import net.minecraft.resources.Identifier;

/**
 * Lucide-derived sidebar navigation icons (see NOTICE.md) - same white-on-
 * transparent, tint-at-draw-time convention as {@link ModuleIcons}, just
 * under {@code textures/icon/nav/} instead of {@code textures/icon/module/}.
 */
public final class FabiNavIcons {

	private FabiNavIcons() {
	}

	public static Identifier of(String key) {
		return Identifier.fromNamespaceAndPath("fabiclient", "textures/icon/nav/" + key + ".png");
	}
}
