package com.fabiclient.mod.ui.fabi.title;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.fabi.widget.FabiAnim;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class FabiMenuStyle {
	private static final int RING_IDLE = 0xFF3A3830;
	private static final int RING_HOT = 0xFF6B6871;
	private static final int FILL_IDLE = 0xCC14131D;
	private static final int FILL_HOT = 0xE628253B;

	private FabiMenuStyle() {
	}

	public static boolean enabled() {
		return FabiClientMod.menuStyleEnabled();
	}

	public static int withAlpha(int argb, float alpha) {
		int a = Math.max(0, Math.min(255, Math.round(((argb >>> 24) & 0xFF) * Math.max(0.0f, Math.min(1.0f, alpha)))));
		return (a << 24) | (argb & 0xFFFFFF);
	}

	public static void plate(GuiGraphics graphics, int x, int y, int width, int height, boolean hover, boolean active, float alpha) {
		if (width <= 0 || height <= 0) {
			return;
		}
		int ringColor = withAlpha(hover ? MenuKit.accent() : RING_IDLE, alpha);
		int fill = withAlpha(hover ? FILL_HOT : FILL_IDLE, active ? alpha : alpha * 0.72f);
		int cut = Math.min(5, Math.min(width, height) / 3);
		for (int r = 0; r < height; ++r) {
			int edge = Math.min(r, height - 1 - r);
			int inset = Math.max(0, cut - edge);
			int left = x + inset;
			int right = x + width - inset;
			int top = y + r;
			if (right <= left) {
				continue;
			}
			if (edge < 1) {
				graphics.fill(left, top, right, top + 1, ringColor);
				continue;
			}
			graphics.fill(left, top, left + 1, top + 1, ringColor);
			graphics.fill(right - 1, top, right, top + 1, ringColor);
			if (right - left > 2) {
				graphics.fill(left + 1, top, right - 1, top + 1, fill);
			}
		}
		if (hover && active && width > cut * 2 + 4) {
			graphics.fill(x + cut + 1, y + 1, x + width - cut - 1, y + 2, withAlpha(MenuKit.accent(), alpha * 0.45f));
		}
	}

	public static void tab(GuiGraphics graphics, int x, int y, int width, int height, boolean chosen, boolean hover, float alpha) {
		if (!chosen) {
			plate(graphics, x, y, width, height, hover, true, alpha);
			return;
		}
		int accent = MenuKit.accent();
		int ringColor = withAlpha(FabiAnim.lerpArgb(accent, 0xFF000000, 0.25f), alpha);
		int fill = withAlpha(hover ? FabiAnim.lerpArgb(accent, 0xFFFFFFFF, 0.14f) : accent, alpha);
		int sole = withAlpha(FabiAnim.lerpArgb(accent, 0xFF000000, 0.18f), alpha);
		int cut = Math.min(5, Math.min(width, height) / 3);
		for (int r = 0; r < height; ++r) {
			int edge = Math.min(r, height - 1 - r);
			int inset = Math.max(0, cut - edge);
			int left = x + inset;
			int right = x + width - inset;
			int top = y + r;
			if (right <= left) {
				continue;
			}
			if (edge < 1) {
				graphics.fill(left, top, right, top + 1, ringColor);
				continue;
			}
			graphics.fill(left, top, left + 1, top + 1, ringColor);
			graphics.fill(right - 1, top, right, top + 1, ringColor);
			if (right - left > 2) {
				graphics.fill(left + 1, top, right - 1, top + 1, r >= height - 3 ? sole : fill);
			}
		}
	}

	public static void label(GuiGraphics graphics, Font font, String text, String icon, int x, int y, int width, int height, float alpha, int ink) {
		if (font == null) {
			return;
		}
		int colour = withAlpha(ink, alpha);
		int room = Math.max(8, width - 10);
		String words = text == null ? "" : text;
		int iconSize = Math.max(9, Math.min(11, Math.round((float) height * 0.52f)));
		Component styled = words.isEmpty() ? Component.empty() : MenuKit.uiBold(words);
		int textWidth = words.isEmpty() ? 0 : MenuKit.width(font, styled);
		int iconGap = words.isEmpty() ? 0 : 5;
		int iconSpace = icon == null ? 0 : iconSize + iconGap;

		if (icon != null && textWidth + iconSpace > room && width <= height * 2.5f) {
			words = "";
			styled = Component.empty();
			textWidth = 0;
			iconSize = Math.max(9, Math.min(14, Math.round(Math.min(width, height) * 0.62f)));
			iconSpace = iconSize;
		}
		if (icon != null && !words.isEmpty() && textWidth + iconSpace > room) {
			icon = null;
			iconSpace = 0;
		}
		if (!words.isEmpty() && textWidth > room - iconSpace) {
			styled = MenuKit.fit(font, styled, Math.max(8, room - iconSpace));
			textWidth = MenuKit.width(font, styled);
		}

		int totalW = textWidth + iconSpace;
		int left = x + Math.max(4, (width - totalW) / 2);
		int midY = y + height / 2;
		if (icon != null) {
			MenuKit.icon(graphics, icon, left, midY - iconSize / 2, iconSize, colour);
		}
		if (!words.isEmpty()) {
			int ty = midY - MenuKit.H_UI / 2;
			graphics.drawString(font, styled, left + iconSpace, ty + 1, withAlpha(0x99000000, alpha), false);
			graphics.drawString(font, styled, left + iconSpace, ty, colour, false);
		}
	}

	public static void caption(GuiGraphics graphics, Font font, String text, float centreX, float middleY, float room, boolean title, int colour) {
		if (font == null || text == null || text.isEmpty()) {
			return;
		}
		String words = text.replace('\u202f', ' ').replace('\u00a0', ' ').replace('\u2007', ' ');
		Component styled = title ? MenuKit.displaySm(words) : MenuKit.ui(words);
		if (room > 8.0f && MenuKit.width(font, styled) > room) {
			styled = MenuKit.fit(font, styled, Math.round(room));
		}
		int w = MenuKit.width(font, styled);
		int tx = Math.round(centreX - w / 2.0f);
		int lineH = title ? MenuKit.H_DISPLAY_SM : MenuKit.H_UI;
		int ty = Math.round(middleY - lineH / 2.0f);
		int ink = title ? 0xFFFFFFFF : ((colour >>> 24) == 0 ? (colour | 0xFF000000) : colour);
		graphics.drawString(font, styled, tx, ty + 1, 0x80000000, false);
		graphics.drawString(font, styled, tx, ty, ink, false);
	}

	public static void sliderHandle(GuiGraphics graphics, int hx, int y, int handleW, int h, boolean hot) {
		int body = hot ? 0xFFF7F2EA : 0xFFB9B5AA;
		int lip = hot ? MenuKit.accent() : RING_HOT;
		FabiDraw.fillRounded(graphics, hx, y + 3, handleW, Math.max(4, h - 6), 2, body);
		graphics.fill(hx, y + h - 4, hx + handleW, y + h - 3, lip);
	}
}
