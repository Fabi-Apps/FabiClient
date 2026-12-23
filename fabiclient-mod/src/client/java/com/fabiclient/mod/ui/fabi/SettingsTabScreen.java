/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import com.fabiclient.mod.ui.fabi.widget.FabiValueRow;
import com.fabiclient.mod.ui.fabi.window.FabiWindow;

/**
 * Catch-all "Settings" tab (gear icon) grouping actions that don't belong to
 * any particular module - previously two of their own standalone sidebar
 * rows in {@link ModMenuScreen} (Theme Editor, Open Mods Folder), folded in
 * here to cut down on side-nav clutter.
 */
public final class SettingsTabScreen extends FabiWindow implements com.fabiclient.mod.ui.fabi.window.MenuPage {

	@Override
	public String railId() {
		return "settings";
	}

	@Override
	public int shellMaxContentWidth() {
		return 440;
	}


	private static final int ROW_HEIGHT = 22;
	private static final int CARD_PAD = 8;
	private static final int SECTION_GAP = 22;

	private Component status = Component.literal("");
	/** Card rectangles + their section titles, computed in layout and drawn behind the rows. */
	private final java.util.List<int[]> cards = new java.util.ArrayList<>();
	private final java.util.List<String> cardTitles = new java.util.ArrayList<>();

	public SettingsTabScreen(Screen parent) {
		super(Component.literal("Ajustes"), 340, 384);
		returnTo(parent);
	}

	@Override
	protected void layoutContent() {
		this.clearWidgets();
		cards.clear();
		cardTitles.clear();
		int x = contentX() + CARD_PAD;
		int width = contentWidth() - CARD_PAD * 2;
		int y = contentY() + 12 - settingsScroll;

		y = section("Apariencia", y, 2);
		// Glass (frosted, the default) or Classic (the solid look from before the glass redesign) - same menus either way
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Estilo del menú"), FabiValueRow.Kind.CHOICE,
				com.fabiclient.mod.ui.fabi.glass.MenuTheme::name, null,
				b -> com.fabiclient.mod.ui.fabi.glass.MenuTheme.set(!com.fabiclient.mod.ui.fabi.glass.MenuTheme.classic())));
		y += ROW_HEIGHT;
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Tema"), FabiValueRow.Kind.LINK,
				() -> com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass() ? com.fabiclient.mod.ui.fabi.glass.GlassPrefs.accentName()
						: com.fabiclient.mod.ui.fabi.theme.ThemeManager.active().name(), null,
				b -> this.minecraft.setScreen(com.fabiclient.mod.ui.fabi.widget.FabiStyle.glass()
						? new com.fabiclient.mod.ui.fabi.glass.ThemeScreen(this) : new ThemeEditorScreen(this))));
		y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;


		y = section("Sonido", y, 2);
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Sonidos de interfaz"), FabiValueRow.Kind.CHOICE,
				() -> com.fabiclient.mod.ui.fabi.util.UiPrefs.sounds() ? "Activados" : "Desactivados", null,
				b -> com.fabiclient.mod.ui.fabi.util.UiPrefs.setSounds(!com.fabiclient.mod.ui.fabi.util.UiPrefs.sounds())));
		y += ROW_HEIGHT;
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Música del menú principal"), FabiValueRow.Kind.CHOICE,
				() -> com.fabiclient.mod.ui.fabi.util.UiPrefs.titleMusic() ? "Activada" : "Desactivada", null,
				b -> com.fabiclient.mod.ui.fabi.util.UiPrefs.setTitleMusic(!com.fabiclient.mod.ui.fabi.util.UiPrefs.titleMusic())));
		y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;

		y = section("Controles", y, 4);
		var menuKey = com.fabiclient.mod.ui.fabi.util.FabiKeybinds.OPEN_MOD_MENU;
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Abrir menú de FabiClient"), FabiValueRow.Kind.KEY,
				() -> menuKey.getBoundKeyLocalizedText().getString(), null,
				b -> {
					listeningForMenuKey = true;
					layoutContent();
				}).listening(listeningForMenuKey));
		y += ROW_HEIGHT;
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("La tecla del menú abre"), FabiValueRow.Kind.CHOICE,
				SettingsTabScreen::drawerModeLabel, null, b -> com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.cycleMode()));
		y += ROW_HEIGHT;
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Recorrido del menú"), FabiValueRow.Kind.CHOICE,
				() -> com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.toured() ? "Mostrar otra vez" : "Al abrir el menú", null,
				b -> com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.setToured(!com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.toured())));
		y += ROW_HEIGHT;
		// 2026-11-28: some players find the menu too small - 100 % stays the designed size
		addRenderableWidget(new com.fabiclient.mod.ui.fabi.widget.FabiSlider(x, y + 2, width, ROW_HEIGHT - 4, "Tamaño del menú", 100, 140,
				() -> com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.size() * 100.0,
				v -> com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.setSize((float) (v / 100.0)),
				v -> Math.round(v / 5.0) * 5.0, v -> Math.round(v) + " %").strongLabel());
		y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;

		// One "all" switch, then two columns of single screens.
		y = section("Pantallas FabiClient", y, 6);
		int half = (width - CARD_PAD) / 2;
		int right = x + half + CARD_PAD;
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Todas las pantallas de Minecraft"), FabiValueRow.Kind.CHOICE,
				() -> allScreens() == null ? "Mixto" : allScreens() ? "FabiClient" : "Estándar", null,
				b -> FabiScreens.setAll(!Boolean.TRUE.equals(allScreens()))));
		y += ROW_HEIGHT;
		addRenderableWidget(screenRow(x, y, half, "Multijugador", FabiScreens::servers, FabiScreens::setServers));
		addRenderableWidget(screenRow(right, y, half, "Un jugador", FabiScreens::worlds, FabiScreens::setWorlds));
		y += ROW_HEIGHT;
		addRenderableWidget(screenRow(x, y, half, "Diálogos (añadir servidor, mundo...)", FabiScreens::dialogs, FabiScreens::setDialogs));
		y += ROW_HEIGHT;
		addRenderableWidget(screenRow(x, y, half, "Pantalla principal", FabiScreens::titleEnabled, FabiScreens::setTitle));
		addRenderableWidget(screenRow(right, y, half, "Menú de pausa", FabiScreens::pauseEnabled, FabiScreens::setPause));
		y += ROW_HEIGHT;
		addRenderableWidget(screenRow(x, y, half, "Paquetes de recursos", FabiScreens::resourcePacks, FabiScreens::setResourcePacks));
		addRenderableWidget(screenRow(right, y, half, "Controles (teclas)", FabiScreens::controls, FabiScreens::setControls));
		y += ROW_HEIGHT;
		addRenderableWidget(screenRow(x, y, half, "Estadísticas", FabiScreens::statistics, FabiScreens::setStatistics));
		addRenderableWidget(screenRow(right, y, half, "Progresos", FabiScreens::advancements, FabiScreens::setAdvancements));
		y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;

		y = section("Configuración y archivos", y, 2);
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Guía de inicio"), FabiValueRow.Kind.LINK,
				() -> "Iniciar", null, b -> {
					try {
						com.fabiclient.mod.ui.fabi.util.GuideTrigger.open();
					} catch (LinkageError missing) {
						status = Component.literal("La guía de inicio no está disponible en esta compilación.");
					}
				}));
		y += ROW_HEIGHT;
		addRenderableWidget(new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal("Carpeta de mods"), FabiValueRow.Kind.LINK,
				() -> "Abrir", null,
				b -> FileManagerOpener.open(FabricLoader.getInstance().getGameDir().resolve("mods").toFile(),
						msg -> status = Component.literal(msg))));
		y += ROW_HEIGHT + CARD_PAD + 16;
		// scrolling: how far the page goes, and rows out of view can't be clicked
		maxScroll = Math.max(0, y + settingsScroll - contentBottom());
		if (settingsScroll > maxScroll) {
			settingsScroll = maxScroll;
			layoutContent();
			return;
		}
		for (var child : this.children()) {
			if (child instanceof net.minecraft.client.gui.components.AbstractWidget w) {
				w.visible = w.getY() + w.getHeight() > contentY() && w.getY() < contentBottom();
			}
		}
	}

	private int settingsScroll;
	private int maxScroll;

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (maxScroll > 0) {
			settingsScroll = Math.max(0, Math.min(maxScroll, settingsScroll - (int) Math.round(verticalAmount * 24)));
			layoutContent();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	protected void renderOverlayLayer(GuiGraphics context, int mouseX, int mouseY, float delta) {
		context.disableScissor();
		if (maxScroll > 0) {
			// a thin scroll bar on the right edge
			int areaH = contentBottom() - contentY();
			int barH = Math.max(20, areaH * areaH / (areaH + maxScroll));
			int barY = contentY() + (areaH - barH) * settingsScroll / maxScroll;
			FabiDraw.fillRounded(context, windowX + windowWidth - 7, barY, 3, barH, 1.5f, 0x40FFFFFF);
		}
	}

	private static String drawerModeLabel() {
		String mode = com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.mode();
		return switch (mode) {
			case com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.PANEL -> "Panel lateral";
			case com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs.FULL -> "Menú completo";
			default -> "Último usado";
		};
	}

	/** True / false when every screen is FabiClient / estándar, null when mixed. */
	private static Boolean allScreens() {
		boolean[] all = {FabiScreens.titleEnabled(), FabiScreens.pauseEnabled(), FabiScreens.resourcePacks(), FabiScreens.controls(), FabiScreens.statistics(),
				FabiScreens.advancements(), FabiScreens.servers(), FabiScreens.worlds(), FabiScreens.dialogs()};
		boolean first = all[0];
		for (boolean b : all) {
			if (b != first) {
				return null;
			}
		}
		return first;
	}

	/** "Velo" / "Vanilla" switch for one of the screens Velo replaces. */
	private FabiValueRow screenRow(int x, int y, int width, String label, java.util.function.BooleanSupplier get,
			java.util.function.Consumer<Boolean> set) {
		return new FabiValueRow(x, y, width, ROW_HEIGHT, Component.literal(label), FabiValueRow.Kind.CHOICE,
				() -> get.getAsBoolean() ? "FabiClient" : "Estándar", null, b -> set.accept(!get.getAsBoolean()));
	}

	/** Reserves a titled card for {@code rows} rows starting at {@code y}; returns the first row's y. */
	private int section(String title, int y, int rows) {
		int height = rows * ROW_HEIGHT + CARD_PAD;
		cards.add(new int[] {contentX(), y, contentWidth(), height});
		cardTitles.add(title);
		return y + CARD_PAD / 2;
	}

	@Override
	protected void renderContentLayer(GuiGraphics context, int mouseX, int mouseY, float delta) {
		// the page scrolls under the header: everything up to renderOverlayLayer is clipped to the content area
		context.enableScissor(windowX, contentY() - 4, windowX + windowWidth, contentBottom());
		for (int i = 0; i < cards.size(); i++) {
			int[] c = cards.get(i);
			context.drawString(this.font, com.fabiclient.mod.ui.fabi.title.TitleScreenTheme.tileFont(cardTitles.get(i)),
					c[0] + 2, c[1] - 12, FabiStyle.textMuted());
			FabiDraw.fillRounded(context, c[0], c[1], c[2], c[3], FabiStyle.RADIUS_CARD, FabiStyle.card());
			FabiDraw.strokeRounded(context, c[0], c[1], c[2], c[3], FabiStyle.RADIUS_CARD, FabiStyle.border());
		}
	}

	private boolean listeningForMenuKey;

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyEvent input) {
		if (listeningForMenuKey) {
			listeningForMenuKey = false;
			if (input.key() != com.fabiclient.mod.ui.fabi.util.Keys.ESCAPE) {
				com.fabiclient.mod.ui.fabi.util.MenuKeySync.setCode(input.key());
				status = Component.literal("Tecla de apertura guardada.");
			}
			layoutContent();
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		if (listeningForMenuKey) {
			context.drawString(this.font, "Pulsa la nueva tecla (Esc cancela)", contentX() + 2, contentBottom() - 10, FabiStyle.textMuted());
		} else {
			context.drawString(this.font, status, contentX() + 2, contentBottom() - 10, FabiStyle.textMuted());
		}
	}
}
