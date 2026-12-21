/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;

/** A small muted, letter-spaced group label inside a list (e.g. "MODULES" / "TOOLS" in the sidebar). Not clickable. */
public final class VeloSectionHeader extends AbstractWidget {

	public VeloSectionHeader(int x, int y, int width, int height, String label) {
		super(x, y, width, height, Component.literal(label));
	}

	@Override
	public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent click, boolean doubled) {
		return false;
	}

	@Override
	protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
		String label = getMessage().getString().toUpperCase(java.util.Locale.ROOT);
		var font = Minecraft.getInstance().font;
		// flush with the rows' labels below it (an indent made every title look shifted)
		int x = getX();
		int y = getY() + getHeight() - 11;
		// Drawn at native size (scaling the per-GUI-scale font down made it pixelated), in the
		// semibold UI font, with a little letter spacing so it reads as a caption.
		int cursor = x;
		for (int i = 0; i < label.length(); i++) {
			net.minecraft.network.chat.Component ch = com.fabiclient.mod.ui.velo.title.TitleScreenTheme.tileFont(String.valueOf(label.charAt(i)));
			context.drawString(font, ch, cursor, y, VeloStyle.textFaint());
			cursor += font.width(ch) + 1;
		}
		// a hairline after the title marks where the group starts
		int lineX = cursor + 6;
		if (lineX < getX() + getWidth()) {
			context.fill(lineX, y + 3, getX() + getWidth(), y + 4, VeloStyle.border());
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
		builder.add(NarratedElementType.TITLE, getMessage());
	}
}
