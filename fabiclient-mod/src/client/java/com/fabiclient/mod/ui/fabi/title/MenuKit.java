/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.title;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.fabiclient.mod.ui.fabi.widget.FabiAnim;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiNavIcons;
import com.fabiclient.mod.ui.fabi.theme.ThemeManager;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The 0.9.7 menu look shared by the title screen and the pause menu (and the redesigned Velo screens): Sora for
 * headings, Inter for text, JetBrains Mono for numbers and keys; graphite glass panels with a hairline edge; the
 * theme accent only for what's primary or active. Same tokens as the launcher.
 */
public final class MenuKit {

	public static final int TEXT = 0xFFEDE6E6;
	public static final int TEXT_2 = 0xFFB3A8A9;
	public static final int TEXT_3 = 0xFF8E8384;
	public static final int PANEL = 0xC40C0A0A;
	public static final int SURFACE_2 = 0x0FFFFFFF;
	public static final int HAIRLINE = 0x17FFFFFF;
	public static final int GREEN = 0xFF3DDC97;
	public static final int GOLD = 0xFFF7C04A;
	public static final int BLUE = 0xFF5AA9FF;
	public static final int RED_TEXT = 0xFFFF7A7E;

	private static final Identifier LOGO = Identifier.fromNamespaceAndPath("fabiclient", "textures/icon/logo.png");
	private static final Identifier DISPLAY = Identifier.fromNamespaceAndPath("fabiclient", "display");
	private static final Identifier DISPLAY_SM = Identifier.fromNamespaceAndPath("fabiclient", "display_sm");
	private static final Identifier DISPLAY_LG = Identifier.fromNamespaceAndPath("fabiclient", "display_lg");
	private static final Identifier HERO = Identifier.fromNamespaceAndPath("fabiclient", "hero");
	private static final Identifier UI_SM = Identifier.fromNamespaceAndPath("fabiclient", "ui_sm");
	private static final Identifier MONO = Identifier.fromNamespaceAndPath("fabiclient", "mono");
	private static final Identifier UI = Identifier.fromNamespaceAndPath("fabiclient", "ui");
	private static final Identifier UI_BOLD = Identifier.fromNamespaceAndPath("fabiclient", "ui_bold");

	/** Line heights of the fonts above, in GUI pixels (for centring text in a row). */
	public static final int H_DISPLAY = 10;
	public static final int H_DISPLAY_SM = 8;
	public static final int H_DISPLAY_LG = 14;
	public static final int H_HERO = 21;
	public static final int H_MONO = 6;
	public static final int H_UI = 8;

	private MenuKit() {
	}

	// ---- Colours ----

	/** Velo+ Customize: an accent for the screen being drawn (0xRRGGBB), -1 for the theme's. Set and cleared around one render. */
	public static int accentOverride = -1;

	public static int accent() {
		if (com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass()) {
			return com.fabiclient.mod.ui.fabi.glass.GlassPrefs.accent();   // glass: the accent from Settings > Theme (white by default)
		}
		return accentOverride >= 0 ? accentOverride | 0xFF000000 : ThemeManager.active().accentStart() | 0xFF000000;
	}

	/** The accent lifted for text on dark glass (readable even for dark accents). */
	public static int accentText() {
		return FabiAnim.lerpArgb(accent(), 0xFFFFFFFF, 0.28f);
	}

	public static int onAccent() {
		if (com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass()) {
			return com.fabiclient.mod.ui.fabi.glass.GlassPrefs.onAccent();
		}
		return ThemeManager.active().onAccent();
	}

	// ---- Fonts ----

	public static Component display(String s) {
		return font(s, DISPLAY);
	}

	public static Component displaySm(String s) {
		return font(s, DISPLAY_SM);
	}

	public static Component displayLg(String s) {
		return font(s, DISPLAY_LG);
	}

	/** Inter SemiBold 7 - kickers ("WINGS · AFTERLIFE"), section labels and counts, like the launcher's small caps. */
	public static Component small(String s) {
		return font(s, UI_SM);
	}

	/** Sora Bold 26 - store hero titles. */
	public static Component hero(String s) {
		return font(s, HERO);
	}

	public static Component mono(String s) {
		return font(s, MONO);
	}

	/** Window titles: Geist SemiBold, a size up (crisp per GUI scale). */
	public static Component title13(String s) {
		return font(s, Identifier.fromNamespaceAndPath("fabiclient", "menu_title"));
	}

	/** {@code s} in any Velo font by its id path (e.g. {@code dr_r_5}). */
	public static Component inFont(String s, String fontPath) {
		return font(s, Identifier.fromNamespaceAndPath("fabiclient", fontPath));
	}

	public static Component ui(String s) {
		return font(s, UI);
	}

	public static Component uiBold(String s) {
		return font(s, UI_BOLD);
	}

	/** {@code text} (a vanilla button label, any language) in the given Velo font, keeping its words. */
	public static Component restyle(Component text, boolean bold) {
		return font(plainLabel(text.getString(), ""), bold ? UI_BOLD : UI);
	}

	/**
	 * A vanilla button label as plain words for Velo's own menus. Server resource packs re-word vanilla's buttons with
	 * private-use characters that their pack draws as pictures (a logo above "Back to Game", info boxes under
	 * "Disconnect"), placed for vanilla's layout - in Velo's menus they landed in the wrong places (VELO-185). Those
	 * characters are dropped; when no words are left, {@code fallback} is used instead.
	 */
	public static String plainLabel(String label, String fallback) {
		if (label == null) {
			return fallback;
		}
		StringBuilder out = new StringBuilder(label.length());
		boolean words = false;
		for (int i = 0; i < label.length(); ) {
			int cp = label.codePointAt(i);
			i += Character.charCount(cp);
			boolean privateUse = cp >= 0xE000 && cp <= 0xF8FF || cp >= 0xF0000;
			if (privateUse || Character.getType(cp) == Character.FORMAT || Character.isISOControl(cp)) {
				continue;
			}
			words |= Character.isLetterOrDigit(cp);
			out.appendCodePoint(cp);
		}
		String plain = SPACES.matcher(out).replaceAll(" ").strip();
		return words ? plain : fallback;
	}

	/** Runs of whitespace ({@link #plainLabel} runs for every button every frame: compiled once). */
	private static final java.util.regex.Pattern SPACES = java.util.regex.Pattern.compile("\\s+");

	/** {@code text} keeping its own colours and formatting, in Inter semibold - or Sora when {@code sora} (the HUD's fonts). */
	public static Component inFont(Component text, boolean sora) {
		var copy = text.copy();
		copy.setStyle(copy.getStyle().withFont(new net.minecraft.network.chat.FontDescription.Resource(sora ? DISPLAY_SM : UI_BOLD)));
		return copy;
	}

	/** {@code s} / {@code text} in one of Velo's fonts by name ("hud_sora", "ui_bold"...), keeping the text's own styling. */
	public static Component inNamedFont(String s, String fontPath) {
		return font(s, Identifier.fromNamespaceAndPath("fabiclient", fontPath));
	}

	public static Component inNamedFont(Component text, String fontPath) {
		var copy = text.copy();
		copy.setStyle(copy.getStyle().withFont(new net.minecraft.network.chat.FontDescription.Resource(Identifier.fromNamespaceAndPath("fabiclient", fontPath))));
		return copy;
	}

	private static Component font(String s, Identifier id) {
		return Component.literal(s).setStyle(Style.EMPTY.withFont(new net.minecraft.network.chat.FontDescription.Resource(id)));
	}

	public static int width(Font renderer, Component text) {
		return renderer.width(text);
	}

	/** Component without the vanilla drop shadow. */
	public static void text(GuiGraphics context, Font renderer, Component text, int x, int y, int color) {
		context.drawString(renderer, text, x, y, color, false);
	}

	/** Already reordered text (cached by the HUD) without the drop shadow. */
	public static void textOrdered(GuiGraphics context, Font renderer, net.minecraft.util.FormattedCharSequence text, int x, int y, int color) {
		context.drawString(renderer, text, x, y, color, false);
	}

	/** Component cut with "..." only as a last resort, at {@code maxWidth}. */
	public static Component fit(Font renderer, Component text, int maxWidth) {
		if (renderer.width(text) <= maxWidth) {
			return text;
		}
		String s = text.getString();
		Style style = text.getStyle();
		for (int n = s.length() - 1; n > 0; n--) {
			Component cut = Component.literal(s.substring(0, n).stripTrailing() + "...").setStyle(style);
			if (renderer.width(cut) <= maxWidth) {
				return cut;
			}
		}
		return Component.literal("...").setStyle(style);
	}

	/** Word-wraps {@code text} measured in the font {@code style} applies (Sora is wider than the default font). */
	public static java.util.List<Component> wrap(Font renderer, String text, java.util.function.Function<String, Component> style, int maxWidth) {
		java.util.List<Component> lines = new java.util.ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" ")) {
			String candidate = line.length() == 0 ? word : line + " " + word;
			if (line.length() > 0 && renderer.width(style.apply(candidate)) > maxWidth) {
				lines.add(style.apply(line.toString()));
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(candidate);
			}
		}
		if (line.length() > 0) {
			lines.add(style.apply(line.toString()));
		}
		return lines;
	}

	// ---- Shapes ----

	/** Easter egg: the logo was clicked 10 times on the title screen - gold for the rest of the session. */
	public static boolean goldLogo;
	private static final Identifier LOGO_GOLD = Identifier.fromNamespaceAndPath("fabiclient", "textures/icon/logo_gold.png");

	public static void logo(GuiGraphics context, int x, int y, int size) {
		context.blit(RenderPipelines.GUI_TEXTURED, goldLogo ? LOGO_GOLD : LOGO, x, y, 0f, 0f, size, size, 256, 256, 256, 256);
	}

	public static void icon(GuiGraphics context, String key, int x, int y, int size, int color) {
		context.blit(RenderPipelines.GUI_TEXTURED, FabiNavIcons.of(key), x, y, 0f, 0f, size, size, 1024, 1024, 1024, 1024, color);
	}

	public static void texture(GuiGraphics context, Identifier texture, int x, int y, int size, int sourceSize) {
		context.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, size, size, sourceSize, sourceSize, sourceSize, sourceSize);
	}

	/** A glass card: soft shadow, dark translucent fill, hairline edge. */
	/** When set (the pause menu, while it draws), every panel's rect is collected here - the blur goes behind them. */
	public static java.util.List<int[]> panelSink;
	/** The pause menu's slide-in offset while it draws a column: the blur behind a panel follows the panel (VELO-183). */
	public static int sinkOffsetX;

	public static void panel(GuiGraphics context, int x, int y, int w, int h, int radius) {
		// only while the pause menu is the open screen: the sink stays set after it, and every Velo screen opened from it
		// (the Locker...) kept adding its panels every frame - back in the menu thousands were frosted at once and the
		// game froze (reported 2026-11-28)
		if (panelSink != null && panelSink.size() < 64 && com.fabiclient.mod.ui.fabi.util.ClientCompat.screen()
				instanceof net.minecraft.client.gui.screens.PauseScreen) {
			boolean g = com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass();
			panelSink.add(new int[] {x + sinkOffsetX, y, w, h, g ? Math.round(com.fabiclient.mod.ui.fabi.glass.GlassPrefs.radius(radius)) : radius});
		}
		if (com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass()) {
			// the glass of the menus: no drop shadow (it showed through), light edge, light along the top
			float r = com.fabiclient.mod.ui.fabi.glass.GlassPrefs.radius(radius);
			FabiDraw.fillRounded(context, x, y, w, h, r, com.fabiclient.mod.ui.fabi.glass.GlassPrefs.tint(0xA6141418));
			FabiDraw.strokeRounded(context, x, y, w, h, r, 1f, 0x26FFFFFF);
			int ri = Math.round(r);
			if (w > ri * 2) {
				context.fill(x + ri, y, x + w - ri, y + 1, 0x33FFFFFF);
			}
			return;
		}
		FabiDraw.shadow(context, x, y, w, h, radius, 14, 4, 0x55000000);
		FabiDraw.fillRounded(context, x, y, w, h, radius, PANEL);
		FabiDraw.strokeRounded(context, x, y, w, h, radius, HAIRLINE);
	}

	/** An inner tile on a panel. */
	public static void tile(GuiGraphics context, int x, int y, int w, int h, int radius) {
		FabiDraw.fillRounded(context, x, y, w, h, radius, com.fabiclient.mod.ui.fabi.widget.FabiStyle.glassOr(SURFACE_2, 0x14FFFFFF));
	}

	public static void hairline(GuiGraphics context, int x, int y, int w) {
		context.fill(x, y, x + w, y + 1, HAIRLINE);
	}

	/** A small switch (on = accent); {@code progress} 0..1 animates the knob. */
	public static void toggle(GuiGraphics context, int x, int y, float progress) {
		int w = 16;
		int h = 9;
		boolean glass = com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass();
		int track = FabiAnim.lerpArgb(glass ? 0x40FFFFFF : 0xFF3A3A42, accent(), progress);
		FabiDraw.fillRounded(context, x, y, w, h, h / 2, track);
		float knobX = x + 1 + (w - h) * progress;
		// glass: the track turns white when on, so the knob turns dark (white on white vanished)
		int knob = FabiAnim.lerpArgb(0xFFFFFFFF, onAccent() | 0xFF000000, progress);   // white on a white accent vanished
		FabiDraw.fillCircle(context, knobX + (h - 2) / 2f, y + h / 2f, (h - 2) / 2f, knob);
	}

	/** A keyboard key hint ("ESC", "R-SHIFT") in mono, right-aligned at {@code right}. */
	public static void keyHint(GuiGraphics context, Font renderer, String key, int right, int y, int color) {
		if (key == null || key.isEmpty()) {
			return;
		}
		Component t = mono(key);
		text(context, renderer, t, right - renderer.width(t), y, color);
	}

	// ---- Motion ----

	private static final Map<Object, double[]> HOVER = new WeakHashMap<>();

	/** Eased 0..1 hover progress per object (a widget, a hotspot), stepped every frame it's asked. */
	public static float hover(Object key, boolean hovered) {
		// [0] the fade, [1] the last frame in nanoseconds. A double on purpose: as milliseconds-since-boot in a float the
		// time only moved in 16 ms steps after a couple of days of uptime, and every hover fade stuttered.
		double[] state = HOVER.computeIfAbsent(key, k -> new double[] {0, 0, 0});
		// [2] was it hovered last frame - a new hover plays the soft hover sound (2026-11-25)
		if (hovered && state[2] == 0) {
			com.fabiclient.mod.ui.fabi.util.FabiUiSounds.hoverSoft();
		}
		state[2] = hovered ? 1 : 0;
		long now = System.nanoTime();
		float dt = state[1] == 0 ? 0f : (float) Math.min(0.1, (now - state[1]) / 1e9);
		state[1] = now;
		state[0] = FabiAnim.step((float) state[0], hovered ? 1f : 0f, dt);
		return (float) state[0];
	}

	public static boolean inside(int mouseX, int mouseY, int x, int y, int w, int h) {
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	/** A horizontal fade (for the dark scrim behind a menu column): {@code left} at x to {@code right} at x + w. */
	public static void hGradient(GuiGraphics context, int x, int y, int w, int h, int left, int right) {
		int steps = Math.max(1, Math.min(48, w / 4));
		for (int i = 0; i < steps; i++) {
			int x0 = x + w * i / steps;
			int x1 = x + w * (i + 1) / steps;
			context.fill(x0, y, x1, y + h, FabiAnim.lerpArgb(left, right, (i + 0.5f) / steps));
		}
	}
}
