/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.hud;

import net.minecraft.client.gui.GuiGraphics;
import com.fabiclient.mod.modules.fabiapi.Module;

/**
 * A module that draws something on the HUD layer. Purely a local overlay over
 * data the client already has (design spec section 2) - never reads or infers
 * anything the server hasn't sent this client.
 */
public interface HudModule extends Module {

	HudPosition position();

	/** Renders this element's content with its top-left corner at (x, y), resolved from {@link #position()}. */
	void render(GuiGraphics context, int x, int y, float tickDelta);

	/** Rendered size in pixels, used to keep the element on-screen and for drag hit-testing. */
	int width();

	int height();
}
