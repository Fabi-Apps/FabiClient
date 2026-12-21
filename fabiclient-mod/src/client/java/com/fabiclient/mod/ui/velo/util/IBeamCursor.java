/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import net.minecraft.client.gui.GuiGraphics;

/** The text (I-beam) mouse cursor over text inputs Velo draws itself (1.21.10+; 1.21.1 has no cursor API). */
public final class IBeamCursor {

	private IBeamCursor() {
	}

	public static void ibeam(GuiGraphics context) {
		context.requestCursor(com.mojang.blaze3d.platform.cursor.CursorTypes.IBEAM);
	}
}
