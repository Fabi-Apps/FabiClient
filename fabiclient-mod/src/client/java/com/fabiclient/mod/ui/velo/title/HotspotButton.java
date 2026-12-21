/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.title;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/**
 * A clickable area for one of Velo's own entries on the title / pause menu (Store, Friends, a quick toggle...).
 * It draws nothing itself: {@link TitleMenu} / {@link PauseMenu} paint every row, Velo's and vanilla's alike, so
 * they look the same; this only takes the click (and keyboard focus and narration) at the right place.
 */
public final class HotspotButton extends AbstractWidget {

	private final Runnable onPress;
	/** A real button this one presses instead (the real one stays where another mod expects it). */
	private AbstractWidget forward;

	public HotspotButton(Component message, Runnable onPress) {
		super(-10000, -10000, 1, 1, message);
		this.onPress = onPress;
	}

	/** The real button this one presses, or null. */
	public AbstractWidget forward() {
		return forward;
	}

	/** Clicks go to {@code widget} (null: the Runnable). */
	public HotspotButton forwardTo(AbstractWidget widget) {
		this.forward = widget;
		return this;
	}

	/** Puts it at a rectangle for this frame (or hides it with {@code show == false}). */
	public void place(int x, int y, int width, int height, boolean show) {
		setX(show ? x : -10000);
		setY(show ? y : -10000);
		setWidth(Math.max(1, width));
		setHeight(Math.max(1, height));
		this.visible = show;
		this.active = show;
	}

	@Override
	public void onClick(net.minecraft.client.input.MouseButtonEvent click, boolean doubled) {
		if (this.active && this.visible) {
			com.fabiclient.mod.ui.velo.util.VeloUiSounds.click(1.0f);
			if (forward != null) {
				if (forward.active) {
					forward.onClick(click, doubled);
				}
			} else if (onPress != null) {
				onPress.run();
			}
		}
	}

	@Override
	protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
		// Painted by the menu.
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
		builder.add(NarratedElementType.TITLE, getMessage());
	}
}
