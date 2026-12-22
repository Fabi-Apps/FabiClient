/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.widget;

import net.minecraft.client.gui.GuiGraphics;
import com.fabiclient.mod.ui.fabi.theme.Theme;
import com.fabiclient.mod.ui.fabi.theme.ThemeManager;

/**
 * Design tokens shared by every Velo widget, all derived from the active {@link Theme} so custom
 * themes keep working: layered surfaces (window, card, raised), hairline borders, accent tints,
 * and the press/hover motion helpers. Keeping them in one place is what makes the menus read as
 * one consistent design instead of each widget picking its own grays.
 */
public final class FabiStyle {

	public static final int RADIUS_WINDOW = 10;
	public static final int RADIUS_CARD = 8;
	public static final int RADIUS_CONTROL = 6;

	private FabiStyle() {
	}

	/**
	 * Every menu look but Solid is glass (2026-11-24): translucent white surfaces over the blurred game. The Classic menu
	 * theme (2026-12-03, {@link com.fabiclient.mod.ui.fabi.glass.MenuTheme}) turns it off for everyone: solid panels,
	 * the theme's red accent, no blur.
	 */
	public static boolean glass() {
		return !classic() && !"solid".equals(com.fabiclient.mod.ui.fabi.title.ScreenLook.menu().style);
	}

	/** The Classic menu theme: the look from before the glass redesign, same layout. */
	public static boolean classic() {
		return com.fabiclient.mod.ui.fabi.glass.MenuTheme.classic();
	}

	/** Classic: the window ground - the launcher's warm black with a touch of the theme, fully solid. */
	public static int classicGround() {
		return FabiAnim.lerpArgb(0xFF100D0E, theme().surface() | 0xFF000000, 0.06f);
	}

	/** Classic: the red of the theme (Velo red by default) - toggles, the selected pill, the Edit HUD card. */
	public static int classicAccent() {
		return theme().accentStart() | 0xFF000000;
	}

	/** {@code opaque} in the solid look, {@code glass} in the glass look. */
	public static int glassOr(int opaque, int glass) {
		return glass() ? glass : opaque;
	}

	public static Theme theme() {
		return ThemeManager.active();
	}

	/** Opaque version of the theme surface - the base everything else is mixed from. */
	public static int base() {
		// 0.9.7: graphite with a touch of the theme's surface (same as the window frame), not the full tint.
		// 2026-11: the launcher's warm black, with only a touch of the theme (same as the window frame).
		return FabiAnim.lerpArgb(0xFF0C0A0A, theme().surface() | 0xFF000000, 0.06f);
	}

	/** Window body: the themed surface at its configured opacity. */
	public static int window() {
		return theme().surfaceWithOpacity();
	}

	/** A card sitting on the window (tiles, rows, inputs). */
	public static int card() {
		if (glass()) {
			return 0x14FFFFFF;
		}
		return over(FabiAnim.lerpArgb(base(), 0xFFFFFFFF, 0.045f));
	}

	public static int cardHover() {
		if (glass()) {
			return 0x24FFFFFF;
		}
		return over(FabiAnim.lerpArgb(base(), 0xFFFFFFFF, 0.085f));
	}

	/** Recessed areas: input fields, toggle tracks, slider tracks. */
	public static int sunken() {
		if (glass()) {
			return 0x38000000;
		}
		return over(FabiAnim.lerpArgb(base(), 0xFF000000, 0.35f));
	}

	/** Hairline border on cards/inputs. */
	public static int border() {
		if (glass()) {
			return 0x1CFFFFFF;
		}
		return FabiUi.withAlpha(theme().text(), 0x1C);
	}

	public static int borderStrong() {
		if (glass()) {
			return 0x38FFFFFF;
		}
		return FabiUi.withAlpha(theme().text(), 0x30);
	}

	public static int text() {
		return theme().text() | 0xFF000000;
	}

	public static int textMuted() {
		return FabiUi.withAlpha(theme().text(), 0x9C);
	}

	public static int textFaint() {
		return FabiUi.withAlpha(theme().text(), 0x66);
	}

	public static int accent() {
		return theme().accentStart() | 0xFF000000;
	}

	public static int accentEnd() {
		return theme().accentEnd() | 0xFF000000;
	}

	/** Readable text on a solid accent fill - see {@link Theme#onAccent()}. */
	public static int onAccent() {
		return theme().onAccent();
	}

	public static int accentHover() {
		return FabiAnim.lerpArgb(accent(), 0xFFFFFFFF, 0.14f);
	}

	/** Accent mixed into the card color - selected rows, enabled tiles. */
	public static int accentSoft(float amount) {
		return FabiAnim.lerpArgb(card(), accent(), amount);
	}

	public static int accentGlow(int alpha) {
		return FabiUi.withAlpha(accent(), alpha);
	}

	/** Keeps the window's own translucency for elements laid on top of it. */
	private static int over(int opaque) {
		int alpha = Math.max(0xD8, (theme().surfaceWithOpacity() >>> 24) & 0xFF);
		return FabiUi.withAlpha(opaque, alpha);
	}

	/** The shared text-input look: recessed rounded box, brighter border on hover, accent ring when focused. */
	public static void drawInputField(GuiGraphics context, int x, int y, int width, int height, boolean focused, boolean hovered) {
		int radius = Math.min(RADIUS_CONTROL, height / 2);
		// launcher input: the card surface (#141011) with a hairline, not a dark recess
		FabiDraw.fillRounded(context, x, y, width, height, radius, card());
		int border = focused ? accent() : hovered ? borderStrong() : border();
		FabiDraw.strokeRounded(context, x, y, width, height, radius, border);
		if (focused) {
			FabiDraw.strokeRounded(context, x - 1f, y - 1f, width + 2f, height + 2f, radius + 1f, 1f, accentGlow(0x40));
		}
	}

	/**
	 * Scale for a short "press" pulse: 1 at rest, dips to ~0.95 right after a click and springs back
	 * over ~180ms. {@code pressedAtNanos} is the click time, or 0 when never pressed.
	 */
	public static float pressScale(long pressedAtNanos) {
		if (pressedAtNanos == 0) {
			return 1f;
		}
		float t = (System.nanoTime() - pressedAtNanos) / 1_000_000_000f / 0.18f;
		if (t >= 1f) {
			return 1f;
		}
		return 1f - 0.05f * (float) Math.sin(Math.PI * t) * (1f - t * 0.35f);
	}

	/** Scales everything drawn until {@link #popScale} around the given center. */
	public static void pushScale(GuiGraphics context, float centerX, float centerY, float scale) {
		context.pose().pushMatrix();
		context.pose().translate(centerX, centerY);
		context.pose().scale(scale, scale);
		context.pose().translate(-centerX, -centerY);
	}

	public static void popScale(GuiGraphics context) {
		context.pose().popMatrix();
	}

	/** Seconds since the previous frame for a widget, given its last timestamp (0 on the first frame). */
	public static float frameDelta(long lastNanos, long now) {
		return lastNanos <= 0 ? 0f : Math.min(0.1f, (now - lastNanos) / 1_000_000_000f);
	}
}
