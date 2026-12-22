/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import com.fabiclient.mod.ui.fabi.title.TitleScreenTheme;
import com.fabiclient.mod.ui.fabi.theme.Theme;
import com.fabiclient.mod.ui.fabi.theme.ThemeManager;

import java.util.function.Consumer;

/**
 * Flat, theme-colored button with an animated hover/press response - the
 * mod panel's own widget instead of vanilla's beveled gray button texture.
 */
public class FabiButton extends AbstractWidget {

	private final Consumer<FabiButton> onPress;
	private float hoverProgress;
	private boolean primary;
	private boolean selected;
	private long lastNanos;
	private long pressedAt;

	public FabiButton(int x, int y, int width, int height, Component message, Consumer<FabiButton> onPress) {
		super(x, y, width, height, message);
		this.onPress = onPress;
	}

	public FabiButton primary() {
		this.primary = true;
		return this;
	}

	/** Tints the button as "currently active" (e.g. the selected sidebar category), independent of hover. */
	public FabiButton selected(boolean selected) {
		this.selected = selected;
		return this;
	}

	@Override
	public void onClick(net.minecraft.client.input.MouseButtonEvent click, boolean doubled) {
		if (this.active && this.visible) {
			com.fabiclient.mod.ui.fabi.util.FabiUiSounds.click(1.0f);
			pressedAt = System.nanoTime();
			onPress.accept(this);
		}
	}

	@Override
	protected void renderWidget(GuiGraphics context, int mouseX, int mouseY, float delta) {
		Theme theme = ThemeManager.active();
		boolean hovered = this.active && isHovered();
		long now = System.nanoTime();
		float dt = FabiStyle.frameDelta(lastNanos, now);
		lastNanos = now;
		hoverProgress = FabiAnim.step(hoverProgress, hovered ? 1f : 0f, dt);

		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		boolean glass = FabiStyle.glass();
		float radius = glass ? Math.min(h / 2f, 10f) : Math.min(FabiStyle.RADIUS_CONTROL, h / 2);   // glass: pills (tall buttons get corners, not a stadium)
		FabiStyle.pushScale(context, x + w / 2f, y + h / 2f, FabiStyle.pressScale(pressedAt));

		// 0.9.7 (launcher look): primary = flat accent; selected (a sidebar entry) = soft accent tint with white text;
		// everything else = graphite with a hairline that brightens on hover.
		boolean tinted = primary;
		if (primary) {
			int fill = FabiAnim.lerpArgb(FabiStyle.accent(), FabiStyle.accentHover(), hoverProgress);
			if (!this.active) {
				fill = FabiAnim.lerpArgb(fill, 0xFF000000, 0.5f);
			}
			// launcher look: flat, no glow on hover
			FabiDraw.fillRounded(context, x, y, w, h, radius, fill);
		} else if (selected && glass) {
			// glass: the selected one is a white pill with dark text (like the R-Shift tabs)
			tinted = true;
			FabiDraw.fillRounded(context, x, y, w, h, radius, FabiAnim.lerpArgb(FabiStyle.accent(), 0xFF000000, 0.08f * hoverProgress));
		} else if (selected) {
			FabiDraw.fillRounded(context, x, y, w, h, radius, FabiUi.withAlpha(theme.accentStart(), 0x33 + Math.round(0x14 * hoverProgress)));
		} else {
			int bg = glass ? FabiAnim.lerpArgb(0x16FFFFFF, 0x26FFFFFF, hoverProgress) : FabiAnim.lerpArgb(0x0DFFFFFF, 0x1AFFFFFF, hoverProgress);
			if (!this.active) {
				bg = 0x08FFFFFF;
			}
			FabiDraw.fillRounded(context, x, y, w, h, radius, bg);
			if (!glass) {
				FabiDraw.strokeRounded(context, x, y, w, h, (int) radius, FabiAnim.lerpArgb(0x17FFFFFF, 0x38FFFFFF, hoverProgress));
			}
		}

		int textColor = tinted ? (glass ? com.fabiclient.mod.ui.fabi.glass.GlassPrefs.onAccent() : FabiStyle.onAccent()) : selected ? 0xFFFFFFFF : FabiStyle.text();
		if (!this.active) {
			textColor = FabiStyle.textFaint();
		}
		// Long labels are cut with "..." instead of spilling past the button (and the window).
		net.minecraft.network.chat.Component label = FabiUi.trimStyled(getMessage(), w - 8, TitleScreenTheme::bodyFont);
		if (glass) {
			// no shadow on glass (dark text on a white pill would get a smear)
			var tr = Minecraft.getInstance().font;
			com.fabiclient.mod.ui.fabi.title.MenuKit.text(context, tr, label, x + (w - com.fabiclient.mod.ui.fabi.title.MenuKit.width(tr, label)) / 2, y + (h - 8) / 2, textColor);
		} else {
			context.drawCenteredString(Minecraft.getInstance().font, label, x + w / 2, y + (h - 8) / 2, textColor);
		}
		FabiStyle.popScale(context);
	}

	private static int lighten(int argb, float amount) {
		return FabiAnim.lerpArgb(argb, 0xFFFFFFFF, amount);
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput builder) {
		builder.add(NarratedElementType.TITLE, getMessage());
	}
}
