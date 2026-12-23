/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.title;

import com.fabiclient.mod.ui.fabi.util.ClipRecorder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import com.fabiclient.mod.ui.fabi.BugReportScreen;
import com.fabiclient.mod.ui.fabi.store.WardrobeScreen;
import com.fabiclient.mod.ui.fabi.widget.FabiAnim;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.modules.fabiapi.Module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * The 0.9.7 pause menu over the blurred game: on the left "Paused", a big "Back to game", one glass panel with
 * every menu entry (Velo menu, Advancements, Statistics, Store, Options, Friends, Report a bug, then whatever the
 * server adds - custom options, server links, quick actions, LAN - and buttons other mods put into the menu), and
 * Disconnect right under the menu panel; on the right the server you're on (ping, session, FPS, players), your quick toggles,
 * your party and "Save the last seconds as a clip".
 *
 * <p>Other mods: as on the title screen, real buttons stay real widgets, only moved and painted. Buttons a mod
 * puts into vanilla's centre column become rows in the panel; icon-like ones (feedback, bugs, reporting...) a small
 * icon row; anything a mod places elsewhere is left exactly where it is. With Essential installed (its own panel and
 * character take the right side) the cards move next to the menu instead.
 */
public final class PauseMenu {

	/**
	 * A recorder's live status for the pause menu ("REC 1:23", "Paused 0:40") - set by Velo Rewind; null shows nothing.
	 */
	public static volatile java.util.function.Supplier<String> recordingStatus = () -> null;

	// This frame's recording buttons (a recorder mod's or Velo Rewind's), drawn as small icon buttons on the quick-access card.
	private static final List<AbstractWidget> recordWidgets = new ArrayList<>();
	private static final List<String> recordIcons = new ArrayList<>();
	private static Env recordEnv;

	public interface Env {
		List<AbstractWidget> buttons();

		/** The vanilla key of a pause-menu button (incl. the LAN fallback), or null. */
		String keyOf(AbstractWidget widget);

		void undraw(AbstractWidget widget);

		AbstractWidget ukulib();
	}

	private static final List<String> MAIN = List.of("gui.advancements", "gui.stats", "menu.options");
	private static final List<String> SERVER = List.of("menu.custom_options", "menu.server_links", "menu.quick_actions", "menu.shareToLan");
	private static final Map<String, String> ICONS = Map.of(
			"gui.advancements", "trophy", "gui.stats", "stats", "menu.options", "sliders",
			"menu.custom_options", "flag", "menu.server_links", "link", "menu.quick_actions", "bolt", "menu.shareToLan", "globe");
	private static final Map<String, String> KEYS = Map.of("gui.advancements", "L");

	private static final Map<AbstractWidget, int[]> FIRST_SEEN = new WeakHashMap<>();
	private static final Set<AbstractWidget> RESTYLED = Collections.newSetFromMap(new WeakHashMap<>());

	/**
	 * Whether {@code widget} is a real button Velo paints itself here - MenuWidgetDrawMixin skips vanilla's drawing of it
	 * always, not only while vanilla renders the screen (anything drawing the widgets outside that made the vanilla
	 * buttons flash in the middle when hovering ours - bug report, 2026-11-06).
	 */
	public static boolean paintsItself(Object widget) {
		return widget instanceof AbstractWidget w && RESTYLED.contains(w);
	}

	private static HotspotButton fabiMenu;
	private static HotspotButton settingsBtn;
	private static HotspotButton wardrobe;
	private static HotspotButton accountsBtn;
	private static HotspotButton waypointsBtn;
	private static HotspotButton hudEditorBtn;
	private static HotspotButton bug;
	private static HotspotButton tabFavorites;
	private static HotspotButton tabRecent;
	private static HotspotButton allModules;
	private static HotspotButton clip;
	private static final List<HotspotButton> toggles = new ArrayList<>();
	/**
	 * With Essential: stand-ins for vanilla's pause buttons (and ukulib's). Essential hangs its character left of
	 * "Back to Game" and its panel right of the button column, so the real buttons stay - invisible - in a narrow column
	 * in the free space right of our cards, and these take the clicks in our menu.
	 */
	private static final Map<String, HotspotButton> PROXIES = new java.util.HashMap<>();
	private static final String UKULIB = "$ukulib";
	private static List<Module> shownToggles = List.of();
	private static boolean showRecent;
	private static long clipSavedAt;
	private static String clipMessage;

	private record Row(AbstractWidget widget, String label, String icon, String key) {
	}

	private PauseMenu() {
	}

	private static long openedAt;

	public static List<AbstractWidget> createHotspots(Screen screen) {
		openedAt = System.nanoTime();
		GLASS_RECTS.clear();   // the panels of the last time it was open sit where the opening animation isn't yet
		Minecraft client = Minecraft.getInstance();
		fabiMenu = new HotspotButton(Component.literal("Menú FabiClient"), () -> client.setScreen(new com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen()));
		settingsBtn = new HotspotButton(Component.literal("Ajustes FabiClient"), () -> client.setScreen(new com.fabiclient.mod.ui.fabi.FabiSettingsScreen(screen)));
		wardrobe = new HotspotButton(Component.literal("Armario"), () -> client.setScreen(new WardrobeScreen(screen)));
		accountsBtn = new HotspotButton(Component.literal("Cuentas"), () -> client.setScreen(new com.fabiclient.mod.ui.fabi.AccountSwitcherScreen(screen)));
		waypointsBtn = new HotspotButton(Component.literal("Waypoints"), () -> client.setScreen(new com.fabiclient.mod.waypoints.WaypointsScreen(screen)));
		hudEditorBtn = new HotspotButton(Component.literal("Editor HUD"), () -> client.setScreen(new com.fabiclient.mod.ui.HudEditorScreen(screen)));
		bug = new HotspotButton(Component.literal("Reportar fallo"), () -> client.setScreen(new BugReportScreen(screen)));
		tabFavorites = new HotspotButton(Component.literal("Favoritos"), () -> showRecent = false);
		tabRecent = new HotspotButton(Component.literal("Recientes"), () -> showRecent = true);
		allModules = new HotspotButton(Component.literal("Todos los módulos"), () -> client.setScreen(new com.fabiclient.mod.ui.fabi.drawer.FabiDrawerScreen().full()));
		clip = new HotspotButton(Component.literal("Guardar clip"), PauseMenu::saveClip);
		toggles.clear();
		for (int i = 0; i < 6; i++) {
			int index = i;
			toggles.add(new HotspotButton(Component.literal("Toggle"), () -> {
				if (index < shownToggles.size()) {
					QuickToggles.toggle(shownToggles.get(index));
				}
			}));
		}
		List<AbstractWidget> all = new ArrayList<>(List.of(fabiMenu, settingsBtn, wardrobe, accountsBtn, waypointsBtn, hudEditorBtn, bug, tabFavorites, tabRecent, allModules, clip));
		all.addAll(toggles);
		PROXIES.clear();
		List<String> proxied = new ArrayList<>(List.of("menu.returnToGame", "menu.disconnect", "menu.returnToMenu", UKULIB));
		proxied.addAll(MAIN);
		proxied.addAll(SERVER);
		for (String key : proxied) {
			HotspotButton proxy = new HotspotButton(Component.literal(key), null);
			PROXIES.put(key, proxy);
			all.add(proxy);
		}
		return all;
	}

	public static void adopt(AbstractWidget widget) {
		RESTYLED.add(widget);
		widget.visible = false;
	}

	private static boolean menuWasShown;
	private static boolean skippedBlur;
	private static final com.fabiclient.mod.ui.fabi.glass.SharpFrame.Pacer BLUR_PACER = new com.fabiclient.mod.ui.fabi.glass.SharpFrame.Pacer();

	/**
	 * PauseBlurPaceMixin, before the background: true = skip vanilla's blur this frame (the glass look, the menu fully
	 * open, panels known from the last frame) - the blur runs for real at most 60 times a second.
	 */
	public static boolean skipBlur() {
		boolean velo = menuWasShown && com.fabiclient.mod.ui.fabi.FabiScreens.pause() && com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass();
		if (velo && !com.fabiclient.mod.ui.fabi.glass.SharpFrame.blurActive()) {
			// glass with Blur 0: no blur and no copies - and not vanilla's dark in-world backdrop either (the copy covered it
			// before): the game stays clear under Velo's own dim
			skippedBlur = true;
			return true;
		}
		// only Velo's pause menu draws the blurred copy back: with vanilla's screen picked (Settings > Screens) the panels left
		// over from before would have switched vanilla's blur off on most frames
		boolean steady = menuWasShown && com.fabiclient.mod.ui.fabi.FabiScreens.pause()
				&& com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass() && !GLASS_RECTS.isEmpty()
				&& System.nanoTime() - openedAt > 400_000_000L;
		skippedBlur = steady && !BLUR_PACER.blurNow(false);
		return skippedBlur;
	}

	/**
	 * Start of the frame: hides what we paint and lays the dim down first - under vanilla and under other mods'
	 * menus (Essential's panels draw during the screen render, so a dim painted afterwards greyed them out).
	 */
	public static void beforeVanilla(GuiGraphics context, int width, int height) {
		for (AbstractWidget widget : RESTYLED) {
			widget.visible = false;
		}
		MenuKit.panelSink = null;
		List<int[]> glassRects = new ArrayList<>(GLASS_RECTS.size() <= MAX_GLASS_RECTS ? GLASS_RECTS : List.of());
		GLASS_RECTS.clear();
		if (!menuWasShown) {
			return;
		}
		if (skippedBlur) {
			// no blur this frame (SharpFrame.Pacer): the live game, and the last blurred copy behind each panel
			skippedBlur = false;
			for (int[] r : glassRects) {
				com.fabiclient.mod.ui.fabi.glass.SharpFrame.drawBlurredInside(context, width, height, r[0], r[1], r[2], r[3], r.length > 4 ? r[4] : 0);
			}
		} else if (com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass() && com.fabiclient.mod.ui.fabi.glass.SharpFrame.prepareBoth()) {
			// the game stays sharp; only behind the panels and buttons it's frosted (rects from the last frame - none yet on
			// the first frame after opening: then all sharp, not one frame of frost over the whole game)
			com.fabiclient.mod.ui.fabi.glass.SharpFrame.drawSharpExcept(context, width, height, glassRects);
		}
		float open = Math.min(1f, (System.nanoTime() - openedAt) / 320_000_000f);
		float eased = 1f - (float) Math.pow(1f - open, 3);
		// Customize: how dark (100 = Velo's default, up to twice as dark), the tint, and the side the menu is on
		ScreenLook.Pause look = ScreenLook.pause();
		float k = look.dim / 100f * (com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass() ? 0.45f : 1f);   // glass: the game stays visible
		int dimA = Math.min(255, Math.round(0xD0 * eased * k));
		int dimB = Math.min(255, Math.round(0x59 * eased * k * (k > 1f ? k : 1f)));
		int tint = look.tint & 0xFFFFFF;
		int split = Math.round(width * 0.55f);
		boolean rightSide = look.align.equals("right") && !FabricLoader.getInstance().isModLoaded("essential");
		if (rightSide) {
			MenuKit.hGradient(context, width - split, 0, split, height, (dimB << 24) | tint, (dimA << 24) | tint);
			context.fill(0, 0, width - split, height, (dimB << 24) | tint);
		} else {
			MenuKit.hGradient(context, 0, 0, split, height, (dimA << 24) | tint, (dimB << 24) | tint);
			context.fill(split, 0, width, height, (dimB << 24) | tint);
		}
	}

	/** The glass panels and buttons drawn this frame - next frame the blur goes behind them. */
	private static final List<int[]> GLASS_RECTS = new ArrayList<>();
	/** More panels than the pause menu ever has: something else filled the list - drop it rather than freeze. */
	private static final int MAX_GLASS_RECTS = 64;

	/** Word colour of the menu rows (Customize), set per frame. */
	private static int navColor = 0xFFE4E4E8;

	/** The menu's panel in the chosen style. */
	private static void panel(GuiGraphics context, int x, int y, int w, int h, String style) {
		switch (style) {
			case "solid" -> {
				FabiDraw.shadow(context, x, y, w, h, 9, 14, 4, 0x55000000);
				FabiDraw.fillRounded(context, x, y, w, h, 9, 0xF40E0C10);
				FabiDraw.strokeRounded(context, x, y, w, h, 9, MenuKit.HAIRLINE);
			}
			case "clear" -> {
				// just the words over the game
			}
			default -> MenuKit.panel(context, x, y, w, h, 9);
		}
	}

	private static boolean hovered(int mouseX, int mouseY, AbstractWidget w) {
		return w.visible && MenuKit.inside(mouseX, mouseY, w.getX(), w.getY(), w.getWidth(), w.getHeight());
	}

	private static void place(AbstractWidget widget, int x, int y, int w, int h) {
		if (widget instanceof HotspotButton hotspot) {
			hotspot.place(x, y, w, h, true);
			if (hotspot.forward() != null) {
				hotspot.active = hotspot.forward().active;
			}
		} else {
			widget.setX(x);
			widget.setY(y);
			widget.setWidth(w);
			widget.setHeight(h);
			RESTYLED.add(widget);
		}
	}

	public static void render(GuiGraphics context, int width, int height, int mouseX, int mouseY, Env env) {
		MenuKit.accentOverride = ScreenLook.pause().accent;
		try {
			renderMenu(context, width, height, mouseX, mouseY, env);
		} finally {
			MenuKit.accentOverride = -1;
		}
	}

	private static void renderMenu(GuiGraphics context, int width, int height, int mouseX, int mouseY, Env env) {
		Font renderer = Minecraft.getInstance().font;
		for (AbstractWidget widget : RESTYLED) {
			widget.visible = true;
		}
		boolean menuShown = false;
		for (AbstractWidget widget : env.buttons()) {
			if ("menu.returnToGame".equals(env.keyOf(widget))) {
				menuShown = true;
			}
		}
		menuWasShown = menuShown;
		MenuKit.panelSink = GLASS_RECTS;
		if (!menuShown) {
			// F3+Esc pauses without a menu: nothing of ours either.
			hideCards();
			for (HotspotButton hotspot : List.of(fabiMenu, settingsBtn, wardrobe, accountsBtn, bug)) {
				hotspot.place(0, 0, 0, 0, false);
			}
			return;
		}
		// Opening: the dim fades in, the menu slides in from the left and the cards from the right.
		float open = Math.min(1f, (System.nanoTime() - openedAt) / 320_000_000f);
		float eased = 1f - (float) Math.pow(1f - open, 3);

		boolean compact = height < 300;
		int margin = clamp(Math.round(width * 0.05f), 12, 48);
		int top = clamp(Math.round(height * 0.07f), 8, 48);
		int colW = clamp(Math.round(width * 0.27f), 150, 200);

		// ---- Sort the buttons ----
		java.util.Map<String, AbstractWidget> byKey = new java.util.HashMap<>();
		List<Row> modRows = new ArrayList<>();
		Row modsRow = null;
		recordWidgets.clear();
		recordIcons.clear();
		recordEnv = env;
		List<AbstractWidget> iconWidgets = new ArrayList<>();
		List<String> iconKeys = new ArrayList<>();
		AbstractWidget ukulib = env.ukulib();
		for (AbstractWidget widget : env.buttons()) {
			if (widget instanceof HotspotButton) {
				continue;
			}
			int[] first = FIRST_SEEN.computeIfAbsent(widget, w -> new int[] {w.getX(), w.getY(), w.getWidth(), w.getHeight()});
			String key = env.keyOf(widget);
			if (key != null) {
				byKey.put(key, widget);
				KEY_OF.put(widget, key);
				continue;
			}
			if (widget == ukulib) {
				// ukulib paints a player face over its button every frame: keep the real one off-screen, click it via ours.
				RESTYLED.remove(widget);
				widget.setX(-10000);
				widget.setY(-10000);
				HotspotButton proxy = PROXIES.get(UKULIB);
				if (proxy != null) {
					iconWidgets.add(proxy.forwardTo(widget));
					iconKeys.add("extensions");
				}
				continue;
			}
			String label = MenuKit.plainLabel(widget.getMessage().getString(), "");
			String className = widget.getClass().getName();
			// Essential builds its own pause panel around its widgets - never move or restyle them.
			if (className.startsWith("gg.essential.") || label.startsWith("<") && label.endsWith(">")) {
				continue;
			}
			// Mod Menu gets a labelled row in the panel - as a small icon nobody recognised it.
			if (className.startsWith("com.terraformersmc.modmenu")) {
				modsRow = new Row(widget, "Mods", "mods", null);
				continue;
			}
			String iconKey = matchPauseIcon(widget, label);
			String recording = TitleScreenTheme.matchExtraIcon(TitleScreenTheme.RECORDING_SIDE_ICONS, label);
			// Vanilla's own extras (Report Bugs, Feedback...) always belong to the menu, wherever vanilla put them.
			boolean vanilla = widget.getClass().getName().startsWith("net.minecraft.");
			boolean meantForMenu = vanilla || Math.abs(first[0] + first[2] / 2 - width / 2) <= 110 || first[0] < margin + colW + 10;
			if (vanilla && iconKey == null && recording == null) {
				iconKey = "bugs";
				if (!label.toLowerCase(java.util.Locale.ROOT).contains("bug")
						&& !label.toLowerCase(java.util.Locale.ROOT).contains("error")) {
					iconKey = "extensions";
				}
			}
			if (recording != null) {
				// Start / pause / stop of a recorder: small square buttons on the quick-access card (see recordButtons).
				recordWidgets.add(widget);
				recordIcons.add(recording);
			} else if (iconKey != null && (meantForMenu || first[2] <= 24)) {
				iconWidgets.add(widget);
				iconKeys.add(iconKey);
			} else if (meantForMenu && !label.isEmpty() && first[2] >= 40) {
				modRows.add(new Row(widget, label, "extensions", null));
			} else if (label.isEmpty() || first[2] <= 24 && first[3] <= 24) {
				// Small icon buttons from any mod join the icon row in the panel.
				iconWidgets.add(widget);
				iconKeys.add("extensions");
			}
			// Anything else belongs to its mod's own layout: untouched.
		}

		boolean essentialMode = FabricLoader.getInstance().isModLoaded("essential");
		Map<String, AbstractWidget> anchors = new java.util.HashMap<>();
		if (essentialMode) {
			for (Map.Entry<String, AbstractWidget> entry : new ArrayList<>(byKey.entrySet())) {
				HotspotButton proxy = PROXIES.get(entry.getKey());
				if (proxy != null) {
					RESTYLED.remove(entry.getValue());
					anchors.put(entry.getKey(), entry.getValue());
					byKey.put(entry.getKey(), proxy.forwardTo(entry.getValue()));
				}
			}
		}

		// ---- Left column (Customize: or on the right - never with Essential, its character needs the left half) ----
		ScreenLook.Pause look = ScreenLook.pause();
		boolean rightSide = look.align.equals("right") && !essentialMode;
		int colX = rightSide ? width - margin - colW : margin;
		navColor = look.color >= 0 ? 0xFF000000 | look.color : 0xFFE4E4E8;
		context.pose().pushMatrix();
		MenuKit.sinkOffsetX = Math.round((rightSide ? 30f : -30f) * (1f - eased));   // the blur behind a panel slides with it (VELO-183)
		context.pose().translate((rightSide ? 30f : -30f) * (1f - eased), 0f);
		int y = top;
		// The logo centred on the word's capitals (Sora at this size draws its caps 2..16 below y).
		MenuKit.logo(context, colX, y, 18);
		MenuKit.text(context, renderer, MenuKit.displayLg("Paused"), colX + 24, y, MenuKit.TEXT);
		y += 24;

		AbstractWidget back = byKey.get("menu.returnToGame");
		int backH = compact ? 20 : 24;
		if (back != null) {
			place(back, colX, y, colW, backH);
			GLASS_RECTS.add(new int[] {colX + MenuKit.sinkOffsetX, y, colW, backH, backH / 2});
			float hover = MenuKit.hover(back, hovered(mouseX, mouseY, back));
			int accent = MenuKit.accent();
			boolean glass = com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass();
			if (!glass) {
				FabiDraw.shadow(context, colX, y, colW, backH, 7, 10, 3, (accent & 0xFFFFFF) | 0x50000000);
			}
			FabiDraw.fillRounded(context, colX, y, colW, backH, glass ? backH / 2f : 7, glass ? FabiAnim.lerpArgb(accent, 0xFF000000, 0.08f * hover)
					: FabiAnim.lerpArgb(accent, FabiAnim.lerpArgb(accent, 0xFFFFFFFF, 0.12f), hover));
			MenuKit.icon(context, "play", colX + 9, y + (backH - 10) / 2, 10, MenuKit.onAccent());
			MenuKit.text(context, renderer, MenuKit.uiBold(label(back)), colX + 25, y + (backH - MenuKit.H_UI) / 2, MenuKit.onAccent());
			MenuKit.keyHint(context, renderer, "ESC", colX + colW - 9, y + (backH - MenuKit.H_MONO) / 2, (MenuKit.onAccent() & 0xFFFFFF) | 0xB0000000);
			y += backH + 8;
		}

		List<Row> rows = new ArrayList<>();
		rows.add(new Row(fabiMenu, "Menú FabiClient", "grid", MenuInfo.menuKey()));
		rows.add(new Row(settingsBtn, "Ajustes FabiClient", "settings", null));
		rows.add(new Row(waypointsBtn, "Waypoints", "waypoints", null));
		rows.add(new Row(hudEditorBtn, "Editor HUD", "hud", null));
		for (String key : MAIN) {
			if (byKey.containsKey(key)) {
				rows.add(new Row(byKey.get(key), label(byKey.get(key)), ICONS.get(key), KEYS.get(key)));
			}
			if (key.equals("gui.stats")) {
				rows.add(new Row(wardrobe, "Armario", "cosmetics", null));
				rows.add(new Row(accountsBtn, "Cuentas", "d_users", null));
			}
			if (key.equals("menu.options") && modsRow != null) {
				rows.add(modsRow);
			}
		}
		rows.add(new Row(bug, "Reportar fallo", "bug", null));
		List<Row> serverRows = new ArrayList<>();
		for (String key : SERVER) {
			if (byKey.containsKey(key)) {
				serverRows.add(new Row(byKey.get(key), label(byKey.get(key)), ICONS.get(key), null));
			}
		}

		AbstractWidget leave = byKey.containsKey("menu.disconnect") ? byKey.get("menu.disconnect") : byKey.get("menu.returnToMenu");
		int leaveH = compact ? 16 : 20;
		int rowH = compact ? 14 : 16;
		int iconRowH = iconWidgets.isEmpty() ? 0 : 22;
		int panelBottomLimit = height - top - (leave != null ? leaveH + 8 : 0);
		int needed = 8 + (rows.size() + serverRows.size() + modRows.size()) * rowH + (serverRows.isEmpty() ? 0 : 7) + (modRows.isEmpty() ? 0 : 7) + iconRowH;
		if (y + needed > panelBottomLimit) {
			rowH = Math.max(11, (panelBottomLimit - y - 8 - iconRowH - 14) / Math.max(1, rows.size() + serverRows.size() + modRows.size()));
			needed = 8 + (rows.size() + serverRows.size() + modRows.size()) * rowH + (serverRows.isEmpty() ? 0 : 7) + (modRows.isEmpty() ? 0 : 7) + iconRowH;
		}
		panel(context, colX, y, colW, needed, look.panel);
		int ry = y + 4;
		for (Row row : rows) {
			drawNavRow(context, renderer, row, colX + 4, ry, colW - 8, rowH, mouseX, mouseY);
			ry += rowH;
		}
		for (List<Row> group : List.of(serverRows, modRows)) {
			if (group.isEmpty()) {
				continue;
			}
			MenuKit.hairline(context, colX + 10, ry + 3, colW - 20);
			ry += 7;
			for (Row row : group) {
				drawNavRow(context, renderer, row, colX + 4, ry, colW - 8, rowH, mouseX, mouseY);
				ry += rowH;
			}
		}
		if (!iconWidgets.isEmpty()) {
			int ix = colX + 8;
			for (int i = 0; i < iconWidgets.size(); i++) {
				AbstractWidget widget = iconWidgets.get(i);
				if (widget instanceof HotspotButton hotspot) {
					hotspot.place(ix, ry + 3, 16, 16, true);
				} else {
					env.undraw(widget);
					widget.setX(ix);
					widget.setY(ry + 3);
					widget.setWidth(16);
					widget.setHeight(16);
				}
				float hover = MenuKit.hover(widget, hovered(mouseX, mouseY, widget));
				FabiDraw.fillRounded(context, ix, ry + 3, 16, 16, 4, FabiAnim.lerpArgb(0x0FFFFFFF, 0x26FFFFFF, hover));
				MenuKit.icon(context, iconKeys.get(i), ix + 3, ry + 6, 10, widget.active ? 0xFFC9C9D1 : 0xFF66666E);
				ix += 20;
			}
		}

		if (leave != null) {
			// right under the menu panel (anchored top-left with it), not at the bottom of the screen - the same 8 gap as
			// between Back to Game and the panel (the panel already leaves leaveH + 8 for it)
			int ly = Math.min(y + needed + 8, height - top - leaveH);
			place(leave, colX, ly, colW, leaveH);
			GLASS_RECTS.add(new int[] {colX + MenuKit.sinkOffsetX, ly, colW, leaveH, leaveH / 2});
			float hover = MenuKit.hover(leave, hovered(mouseX, mouseY, leave));
			if (com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass()) {
				// glass pill; it only warms up red when you point at it
				// clearly a button, even over the blur: a red-tinted pill with a soft edge, warmer on hover
				FabiDraw.fillRounded(context, colX, ly, colW, leaveH, leaveH / 2f, FabiAnim.lerpArgb(0xCC2A1618, 0xE0442024, hover));
				FabiDraw.strokeRounded(context, colX, ly, colW, leaveH, leaveH / 2f, 1f, FabiAnim.lerpArgb(0x55FF5A5F, 0xAAFF5A5F, hover));
			} else {
				FabiDraw.fillRounded(context, colX, ly, colW, leaveH, 7, FabiAnim.lerpArgb(0x00000000, 0x24FF5A5F, hover));
				FabiDraw.strokeRounded(context, colX, ly, colW, leaveH, 7, FabiAnim.lerpArgb(0x59FF5A5F, 0xFFFF5A5F, hover));
			}
			Component label = MenuKit.uiBold(label(leave));
			MenuKit.text(context, renderer, label, colX + (colW - MenuKit.width(renderer, label)) / 2, ly + (leaveH - MenuKit.H_UI) / 2, MenuKit.RED_TEXT);
		}
		// Vanilla's other leftovers (the other leave button when both exist) go under Disconnect's spot.
		for (String key : List.of("menu.returnToMenu", "menu.disconnect")) {
			AbstractWidget widget = byKey.get(key);
			if (widget != null && widget != leave) {
				widget.setX(-10000);
			}
		}

		context.pose().popMatrix();
		MenuKit.sinkOffsetX = 0;

		// ---- Right column: cards ----
		int cardW = clamp(Math.round(width * 0.26f), 160, 210);
		int cardX = essentialMode ? margin + colW + 16 : rightSide ? margin : width - margin - cardW;
		boolean room = essentialMode || (rightSide ? cardX + cardW + 16 < colX : cardX > margin + colW + 16);
		if (essentialMode) {
			// Essential's character goes right next to the menu - it has to stay in the left half of the screen (see
			// EssentialAnchors) - and the cards after it, when they fit before Essential's side menu; else they give way.
			// One top anchor here (Back to Game) - split anyway: see anchorForEssential (a wide anchor, its left edge off-screen).
			EssentialAnchors.Plan plan = EssentialAnchors.plan(width, margin + colW, true);
			if (plan != null && plan.playerShown()) {
				cardX = EssentialAnchors.playerRight(margin + colW) + 14;
				room = cardX + cardW + 8 <= EssentialAnchors.menuLeft(width, plan.topX() + EssentialAnchors.ANCHOR_W);
			} else if (plan != null) {
				// No room for Essential's character: it goes, its side menu (host, invite...) stays - right of our cards if they fit.
				cardX = margin + colW + 16;
				room = cardX + cardW + 8 <= EssentialAnchors.menuLeft(width, plan.menuX() + EssentialAnchors.ANCHOR_W);
			} else {
				room = true;
			}
			anchorForEssential(anchors, plan);
		}
		if (!room || !look.cards) {
			hideCards();
			return;
		}
		context.pose().pushMatrix();
		MenuKit.sinkOffsetX = Math.round((rightSide ? -30f : 30f) * (1f - eased));
		context.pose().translate((rightSide ? -30f : 30f) * (1f - eased), 0f);
		int cy = top;
		cy = serverCard(context, renderer, cardX, cy, cardW);
		cy += 8;
		int beforeToggles = cy;
		cy = togglesCard(context, renderer, cardX, cy, cardW, mouseX, mouseY, height - top);
		if (cy < beforeToggles && !recordWidgets.isEmpty()) {
			// No room for the toggles: the recording buttons get a slim card of their own.
			cy = beforeToggles;
			MenuKit.panel(context, cardX, cy, cardW, 32, 9);
			recordButtons(context, renderer, cardX + 8, cardX + cardW - 8, cy + 8, mouseX, mouseY);
			cy += 32;
		} else if (cy < beforeToggles) {
			cy = beforeToggles - 8;
		}
		if (com.fabiclient.mod.ui.fabi.util.ClipRecorder.active() && cy + 30 < height - top) {
			int ch = 22;
			int clipY = Math.max(cy + 8, height - top - ch);
			clip.place(cardX, clipY, cardW, ch, true);
			float hover = MenuKit.hover(clip, hovered(mouseX, mouseY, clip));
			MenuKit.panel(context, cardX, clipY, cardW, ch, 8);
			if (hover > 0.01f) {
				FabiDraw.strokeRounded(context, cardX, clipY, cardW, ch, 8, FabiAnim.lerpArgb(MenuKit.HAIRLINE, MenuKit.accent(), hover));
			}
			boolean recent = System.currentTimeMillis() - clipSavedAt < 3000 && clipMessage != null;
			String text = recent ? clipMessage : "Save last " + Math.round(Math.min(30, com.fabiclient.mod.ui.fabi.util.ClipRecorder.bufferedSeconds())) + " s as clip";
			Component label = MenuKit.uiBold(text);
			int lw = MenuKit.width(renderer, label) + 12;
			int lx = cardX + (cardW - lw) / 2;
			FabiDraw.fillCircle(context, lx + 3, clipY + ch / 2f, 3f, recent ? MenuKit.GREEN : 0xFFFF5A5F);
			MenuKit.text(context, renderer, label, lx + 12, clipY + (ch - MenuKit.H_UI) / 2, MenuKit.TEXT);
		} else {
			clip.place(0, 0, 0, 0, false);
		}
		context.pose().popMatrix();
		MenuKit.sinkOffsetX = 0;
	}

	/** A row's words: the real button's label, also through a stand-in. */
	private static String label(AbstractWidget widget) {
		AbstractWidget real = widget instanceof HotspotButton hotspot && hotspot.forward() != null ? hotspot.forward() : widget;
		// a server pack's picture characters are dropped (VELO-185); a label made only of them reads vanilla's English
		String key = KEY_OF.get(real);   // null for Velo's own and mods' buttons - Map.ofEntries throws on a null key
		return MenuKit.plainLabel(real.getMessage().getString(), key == null ? "" : ENGLISH.getOrDefault(key, ""));
	}

	/** Which vanilla key each of this frame's buttons has (for {@link #label}'s fallback). */
	private static final Map<AbstractWidget, String> KEY_OF = new java.util.WeakHashMap<>();
	private static final Map<String, String> ENGLISH = Map.ofEntries(
			Map.entry("menu.returnToGame", "Back to Game"), Map.entry("gui.advancements", "Advancements"),
			Map.entry("gui.stats", "Statistics"), Map.entry("menu.options", "Options..."),
			Map.entry("menu.custom_options", "Custom Options..."), Map.entry("menu.server_links", "Server Links..."),
			Map.entry("menu.quick_actions", "Quick Actions..."), Map.entry("menu.shareToLan", "Open to LAN"),
			Map.entry("menu.returnToMenu", "Save and Quit to Title"), Map.entry("menu.disconnect", "Disconnect"));

	/**
	 * Essential: the real buttons stay as invisible, unclickable anchors (our proxies take the clicks), parked so
	 * Essential draws its character right of our menu and cards and its side menu at the right edge - see
	 * {@link EssentialAnchors}.
	 */
	private static void anchorForEssential(Map<String, AbstractWidget> anchors, EssentialAnchors.Plan plan) {
		for (AbstractWidget widget : anchors.values()) {
			int[] first = FIRST_SEEN.get(widget);
			if (plan != null && !plan.playerShown()) {
				// Essential takes its character from this button's left edge and its side menu from its right edge: one
				// very wide anchor puts the character off-screen and keeps the side menu where the plan wants it.
				widget.setX(plan.topX());
				widget.setWidth(plan.menuX() + EssentialAnchors.ANCHOR_W - plan.topX());
			} else {
				widget.setX(plan == null ? -10000 : plan.topX());
				widget.setWidth(EssentialAnchors.ANCHOR_W);
			}
			if (first != null) {
				widget.setY(first[1]);
				widget.setHeight(first[3]);
			}
			widget.visible = false;
		}
	}

	private static void hideCards() {
		for (HotspotButton hotspot : List.of(tabFavorites, tabRecent, allModules, clip)) {
			hotspot.place(0, 0, 0, 0, false);
		}
		for (HotspotButton toggle : toggles) {
			toggle.place(0, 0, 0, 0, false);
		}
	}

	private static void drawNavRow(GuiGraphics context, Font renderer, Row row, int x, int y, int w, int h, int mouseX, int mouseY) {
		AbstractWidget widget = row.widget();
		place(widget, x, y, w, h);
		float hover = MenuKit.hover(widget, widget.active && hovered(mouseX, mouseY, widget));
		if (hover > 0.01f) {
			FabiDraw.fillRounded(context, x, y, w, h, 5, ((Math.round(0x12 * hover)) << 24) | 0xFFFFFF);
		}
		int slide = Math.round(hover * 3);
		int box = Math.min(12, h - 3);
		FabiDraw.fillRounded(context, x + 4 + slide, y + (h - box) / 2, box, box, 3, 0x10FFFFFF);
		MenuKit.icon(context, row.icon(), x + 4 + slide + (box - 8) / 2, y + (h - 8) / 2, 8, widget.active ? 0xFFC9C9D1 : 0xFF55555C);
		int color = widget.active ? FabiAnim.lerpArgb(navColor, 0xFFFFFFFF, hover) : 0xFF6E6E78;
		int maxLabel = w - box - 14 - (row.key() == null ? 4 : MenuKit.width(renderer, MenuKit.mono(row.key())) + 10);
		MenuKit.text(context, renderer, MenuKit.fit(renderer, MenuKit.uiBold(row.label()), maxLabel), x + 4 + slide + box + 6, y + (h - MenuKit.H_UI) / 2, color);
		MenuKit.keyHint(context, renderer, row.key(), x + w - 5, y + (h - MenuKit.H_MONO) / 2, MenuKit.TEXT_3);
	}

	private static int serverCard(GuiGraphics context, Font renderer, int x, int y, int w) {
		int h = 64;
		MenuKit.panel(context, x, y, w, h, 9);
		boolean single = MenuInfo.singleplayer();
		String name = single ? MenuInfo.worldName() : MenuInfo.serverName();
		String address = single ? "Singleplayer" : MenuInfo.serverAddress();
		Identifier icon = single ? null : LastServer.icon();
		if (icon != null) {
			MenuKit.texture(context, icon, x + 8, y + 8, 18, 64);
		} else {
			MenuKit.logo(context, x + 8, y + 8, 18);
		}
		MenuKit.text(context, renderer, MenuKit.fit(renderer, MenuKit.uiBold(name == null ? "This world" : name), w - 40), x + 32, y + 8, MenuKit.TEXT);
		int ping = MenuInfo.ping();
		String sub = (address == null ? "" : address) + (single || ping < 0 ? "" : "  ·  " + ping + " ms");
		MenuKit.text(context, renderer, MenuKit.fit(renderer, MenuKit.mono(sub), w - 40), x + 32, y + 19, 0xFF8A8A95);
		int tileW = (w - 16 - 8) / 3;
		long start = LastServer.sessionStart();
		long minutes = start == 0 ? 0 : (System.currentTimeMillis() - start) / 60_000;
		String session = minutes >= 60 ? (minutes / 60) + "h " + (minutes % 60) + "m" : minutes + "m";
		int players = MenuInfo.playersOnline();
		String[][] stats = {{"Session", session}, {"FPS", String.valueOf(MenuInfo.fps())}, {single ? "Players" : "Online", players < 0 ? "-" : String.valueOf(players)}};
		for (int i = 0; i < 3; i++) {
			int tx = x + 8 + i * (tileW + 4);
			MenuKit.tile(context, tx, y + 34, tileW, 24, 6);
			MenuKit.text(context, renderer, MenuKit.ui(stats[i][0]), tx + 5, y + 37, 0xFF8A8A95);
			MenuKit.text(context, renderer, MenuKit.displaySm(stats[i][1]), tx + 5, y + 47, MenuKit.TEXT);
		}
		return y + h;
	}

	private static int togglesCard(GuiGraphics context, Font renderer, int x, int y, int w, int mouseX, int mouseY, int maxBottom) {
		List<Module> modules = showRecent ? QuickToggles.recent() : QuickToggles.favorites();
		int rowH = 15;
		int fit = Math.max(0, (maxBottom - 30 - y - 50) / rowH);
		int rows = Math.min(Math.min(toggles.size(), modules.size()), fit);
		int h = 8 + 16 + 4 + rows * rowH + 4 + 14 + 4;
		if (rows == 0) {
			hideToggles();
			return y - 8;
		}
		MenuKit.panel(context, x, y, w, h, 9);
		// Tabs: Favorites / Recent
		int tx = x + 8;
		int ty = y + 8;
		Component fav = MenuKit.uiBold("Favorites");
		Component rec = MenuKit.uiBold("Recent");
		int favW = MenuKit.width(renderer, fav) + 14;
		int recW = MenuKit.width(renderer, rec) + 14;
		boolean glass = com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass();
		FabiDraw.fillRounded(context, tx, ty, favW + recW + 4, 16, glass ? 8 : 5, glass ? 0x47000000 : 0x0DFFFFFF);
		// the pill glides to the picked tab (it jumped before)
		float t = MenuKit.hover("pause:recentTab", showRecent);
		float pillX = tx + 2 + favW * t;
		float pillW = favW + (recW - favW) * t;
		FabiDraw.fillRounded(context, pillX, ty + 2, pillW, 12, glass ? 6 : 4, glass ? MenuKit.accent() : 0xFF2A2A32);
		int on = glass ? MenuKit.onAccent() : MenuKit.TEXT;
		MenuKit.text(context, renderer, fav, tx + 2 + 7, ty + 4, com.fabiclient.mod.ui.fabi.widget.FabiAnim.lerpArgb(on, 0xFF9D9DA8, t));
		MenuKit.text(context, renderer, rec, tx + 2 + favW + 7, ty + 4, com.fabiclient.mod.ui.fabi.widget.FabiAnim.lerpArgb(0xFF9D9DA8, on, t));
		tabFavorites.place(tx + 2, ty, favW, 16, true);
		tabRecent.place(tx + 2 + favW, ty, recW, 16, true);
		recordButtons(context, renderer, tx + favW + recW + 10, x + w - 8, ty, mouseX, mouseY);

		shownToggles = modules.subList(0, rows);
		int ry = y + 28;
		for (int i = 0; i < toggles.size(); i++) {
			HotspotButton hotspot = toggles.get(i);
			if (i >= shownToggles.size()) {
				hotspot.place(0, 0, 0, 0, false);
				continue;
			}
			Module module = shownToggles.get(i);
			hotspot.place(x + 4, ry, w - 8, rowH, true);
			float hover = MenuKit.hover(hotspot, hovered(mouseX, mouseY, hotspot));
			if (hover > 0.01f) {
				FabiDraw.fillRounded(context, x + 4, ry, w - 8, rowH, 5, ((Math.round(0x12 * hover)) << 24) | 0xFFFFFF);
			}
			MenuKit.text(context, renderer, MenuKit.fit(renderer, MenuKit.uiBold(module.displayName()), w - 44), x + 10, ry + (rowH - MenuKit.H_UI) / 2, MenuKit.TEXT);
			MenuKit.toggle(context, x + w - 28, ry + (rowH - 9) / 2, MenuKit.hover(module, module.isEnabled()));
			ry += rowH;
		}
		MenuKit.hairline(context, x + 8, ry + 3, w - 16);
		Component all = MenuKit.uiBold("Todos los módulos  ›");
		int allW = MenuKit.width(renderer, all);
		allModules.place(x + 8, ry + 6, allW, 12, true);
		MenuKit.text(context, renderer, all, x + 10, ry + 8,
				FabiAnim.lerpArgb(MenuKit.accentText(), 0xFFFFFFFF, MenuKit.hover(allModules, hovered(mouseX, mouseY, allModules))));
		return y + h;
	}

	/**
	 * The recording controls, right-aligned in [left, right] at y: 16 px square icon buttons, a pulsing red dot and the
	 * recorder's status (when it reports one and there's room).
	 */
	private static void recordButtons(GuiGraphics context, Font renderer, int left, int right, int y, int mouseX, int mouseY) {
		if (recordWidgets.isEmpty()) {
			return;
		}
		int size = 16;
		int bx = right - recordWidgets.size() * (size + 4) + 4;
		for (int i = 0; i < recordWidgets.size(); i++) {
			AbstractWidget widget = recordWidgets.get(i);
			if (recordEnv != null) {
				recordEnv.undraw(widget);
			}
			widget.setX(bx);
			widget.setY(y);
			widget.setWidth(size);
			widget.setHeight(size);
			float hover = MenuKit.hover(widget, hovered(mouseX, mouseY, widget));
			String icon = recordIcons.get(i);
			boolean stop = icon.equals("record_stop") || icon.equals("record_cancel");
			int base = stop ? 0x1FFF5A5F : 0x14FFFFFF;
			FabiDraw.fillRounded(context, bx, y, size, size, 5, FabiAnim.lerpArgb(base, stop ? 0x55FF5A5F : 0x30FFFFFF, hover));
			if (hover > 0.01f) {
				FabiDraw.strokeRounded(context, bx, y, size, size, 5, FabiAnim.lerpArgb(0x00FFFFFF, stop ? 0xFFFF5A5F : 0x80FFFFFF, hover));
			}
			MenuKit.icon(context, icon, bx + 4, y + 4, 8, stop ? 0xFFFF7A7E : 0xFFE4E4E8);
			bx += size + 4;
		}
		String status = recordingStatus.get();
		int statusRight = right - recordWidgets.size() * (size + 4) - 2;
		if (status != null && !status.isEmpty()) {
			Component label = MenuKit.mono(status);
			int lw = MenuKit.width(renderer, label);
			if (statusRight - lw - 10 >= left) {
				boolean paused = status.startsWith("Paused");
				float pulse = paused ? 1f : 0.55f + 0.45f * (float) Math.abs(Math.sin(System.currentTimeMillis() / 400.0));
				int dot = paused ? 0xFFB0B0BA : (Math.round(255 * pulse) << 24) | 0xFF4A50;
				FabiDraw.fillCircle(context, statusRight - lw - 6, y + size / 2f, 3f, dot);
				MenuKit.text(context, renderer, label, statusRight - lw, y + (size - MenuKit.H_MONO) / 2, paused ? 0xFF9D9DA8 : 0xFFFF7A7E);
			}
		}
	}

	private static void hideToggles() {
		for (HotspotButton hotspot : List.of(tabFavorites, tabRecent, allModules)) {
			hotspot.place(0, 0, 0, 0, false);
		}
		for (HotspotButton toggle : toggles) {
			toggle.place(0, 0, 0, 0, false);
		}
	}

	private static void saveClip() {
		com.fabiclient.mod.ui.fabi.util.ClipRecorder.save("manual", null, 30, path -> {
			clipSavedAt = System.currentTimeMillis();
			clipMessage = path == null ? "Nothing to save yet" : "Clip saved";
		});
	}

	private static String matchPauseIcon(AbstractWidget widget, String label) {
		if (widget != null && widget.getMessage() != null
				&& widget.getMessage().getContents() instanceof net.minecraft.network.chat.contents.TranslatableContents tc) {
			String k = tc.getKey();
			if ("menu.sendFeedback".equals(k) || "menu.feedback".equals(k)) {
				return "feedback";
			}
			if ("menu.reportBugs".equals(k)) {
				return "bugs";
			}
			if ("menu.playerReporting".equals(k)) {
				return "report_player";
			}
		}
		return TitleScreenTheme.matchExtraIcon(TitleScreenTheme.ESCAPE_EXTRA_ICONS, label);
	}

	private static int clamp(int v, int min, int max) {
		return Math.max(min, Math.min(max, v));
	}
}
