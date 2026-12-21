/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/**
 * A clickable block the screen paints itself (banners, bundle cards, "All auras ›" links) - a widget so it can be
 * a row of a {@link VeloScrollRegion}: positioned, clipped and only clickable while visible, like the tiles around it.
 */
public final class DrawnCard extends AbstractWidget {

	@FunctionalInterface
	public interface Painter {
		void paint(GuiGraphics context, int x, int y, int width, int height, float hover);
	}

	private final Painter painter;
	private final Runnable onClick;
	private float hover;

	public DrawnCard(int width, int height, String name, Painter painter, Runnable onClick) {
		super(0, 0, width, height, Component.literal(name));
		this.painter = painter;
		this.onClick = onClick;
	}

	@Override
	public void onClick(net.minecraft.client.input.MouseButtonEvent click, boolean doubled) {
		if (onClick != null) {
			onClick.run();
		}
	}

	@Override
	protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
		hover = VeloAnim.step(hover, isHovered() && onClick != null ? 1f : 0f, 0.016f * 6);
		painter.paint(context, getX(), getY(), getWidth(), getHeight(), hover);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
		builder.add(NarratedElementType.TITLE, getMessage());
	}
}
