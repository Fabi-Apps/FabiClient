/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/**
 * A non-interactive, word-wrapped line (or few lines) of text that can still
 * be dropped into a {@link FabiScrollRegion} as an ordinary row - useful for
 * inline notices/section headers that need to sit at a specific point in an
 * otherwise all-widget list, rather than being drawn separately and having
 * to fight the row layout's fixed row height to line up with it.
 */
public final class FabiLabel extends AbstractWidget {

	private final int color;

	public FabiLabel(int x, int y, int width, int height, String text, int color) {
		super(x, y, width, height, Component.literal(text));
		this.color = color;
		this.active = false;
	}

	@Override
	public void onClick(net.minecraft.client.input.MouseButtonEvent click, boolean doubled) {
		// Intentionally inert - a label, not a control.
	}

	@Override
	protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
		Font font = Minecraft.getInstance().font;
		int lineY = getY();
		for (var line : font.split(getMessage(), getWidth())) {
			context.drawString(font, line, getX(), lineY, color);
			lineY += font.lineHeight + 1;
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
	}
}
