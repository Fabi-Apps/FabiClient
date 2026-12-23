/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import com.fabiclient.mod.ui.fabi.scene.SceneQuality;
import com.fabiclient.mod.ui.fabi.scene.SceneStyle;
import com.fabiclient.mod.ui.fabi.theme.ThemeManager;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.util.FabiKeybinds;
import com.fabiclient.mod.ui.fabi.util.UiPrefs;
import com.fabiclient.mod.ui.fabi.widget.FabiAnim;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Ajustes generales de FabiClient en estilo clásico sólido (sin efecto glass ni desenfoque).
 * Todas las opciones aquí afectan al cliente en conjunto y se guardan al instante.
 * Los ajustes propios del menú de Shift derecho (tamaño, modo de apertura, recorrido y
 * teclas de cada módulo) permanecen exclusivamente en dicho menú.
 */
public final class FabiSettingsScreen extends Screen {

    private enum Tab {
        GENERAL("General", "settings"),
        COSMETICS("Cosméticos", "skins"),
        MENUS("Menús y 3D", "grid"),
        CONTROLS("Controles", "keyboard");

        final String label;
        final String icon;

        Tab(String label, String icon) {
            this.label = label;
            this.icon = icon;
        }
    }

    private enum RowKind { TOGGLE, SELECT, BIND, ACTION, NOTE }

    private record Row(RowKind kind, String label, String desc, String key) {
        static Row toggle(String label, String desc, String key) {
            return new Row(RowKind.TOGGLE, label, desc, key);
        }

        static Row select(String label, String desc, String key) {
            return new Row(RowKind.SELECT, label, desc, key);
        }

        static Row bind(String label, String desc, String key) {
            return new Row(RowKind.BIND, label, desc, key);
        }

        static Row action(String label, String desc, String key) {
            return new Row(RowKind.ACTION, label, desc, key);
        }

        static Row note(String label, String desc) {
            return new Row(RowKind.NOTE, label, desc, "note");
        }
    }

    private record HitBox(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    // Paleta clásica sólida (basada en FabiMenuStyle sin transparencias glass)
    private static final int BACKDROP_DIM = 0xD80A090E;
    private static final int PANEL_BG = 0xFF100F15;
    private static final int PANEL_HEADER = 0xFF16151E;
    private static final int PANEL_FOOTER = 0xFF13121A;
    private static final int RING_IDLE = 0xFF3A3830;
    private static final int RING_INNER = 0xFF21202A;
    private static final int ROW_BG = 0xFF161520;
    private static final int ROW_BG_HOVER = 0xFF222030;
    private static final int ROW_NOTE_BG = 0xFF14141C;
    private static final int INK_TITLE = 0xFFF2EDE6;
    private static final int INK_BODY = 0xFFC8C2BA;
    private static final int INK_MUTED = 0xFF8C867E;
    private static final int ROW_H = 38;
    private static final int ROW_GAP = 5;

    private final Screen parent;
    private final List<HitBox> hits = new ArrayList<>();
    private Tab activeTab = Tab.GENERAL;
    private String capturing;
    private int scroll;
    private int maxScroll;
    private int listX, listY, listW, listH;
    private String feedback;
    private long feedbackAt;

    public FabiSettingsScreen(Screen parent) {
        super(Component.literal("Ajustes de FabiClient"));
        this.parent = parent;
    }

    private FabiConfig cfg() {
        return FabiClientMod.config();
    }

    private static FabiModule menuModule() {
        return FabiClientMod.modules() != null ? FabiClientMod.modules().get("menu_style") : null;
    }

    private static int accent() {
        try {
            return ThemeManager.active().accentStart() | 0xFF000000;
        } catch (Throwable ignored) {
            return FabiConfig.DEFAULT_ACCENT;
        }
    }

    private static int onAccent(int bg) {
        int r = (bg >> 16) & 0xFF;
        int g = (bg >> 8) & 0xFF;
        int b = bg & 0xFF;
        double luma = 0.299 * r + 0.587 * g + 0.114 * b;
        return luma > 160 ? 0xFF111015 : 0xFFF7F4EE;
    }

    private void flash(String message) {
        this.feedback = message;
        this.feedbackAt = System.currentTimeMillis();
    }

    private static String sceneStyleLabel() {
        FabiModule mod = menuModule();
        if (mod == null) {
            return "Cueva";
        }
        if (SceneBackdrop.choice() == null && mod.boolOpt("scene_auto_season", false)) {
            return "Auto (" + SceneStyle.seasonal().label() + ")";
        }
        return SceneBackdrop.effectiveStyle().label();
    }

    private static String sceneQualityLabel() {
        FabiModule mod = menuModule();
        if (mod == null) {
            return "Media";
        }
        return switch (SceneQuality.of(mod.strOpt("scene_quality", "medium"))) {
            case LOW -> "Baja";
            case MEDIUM -> "Media";
            case HIGH -> "Alta";
            case ULTRA -> "Ultra";
        };
    }

    private List<Row> rowsFor(Tab tab) {
        List<Row> out = new ArrayList<>();
        switch (tab) {
            case GENERAL -> {
                out.add(Row.toggle("Sonidos de interfaz", "Reproduce efectos discretos al interactuar con los menús.", "soundsEnabled"));
                out.add(Row.toggle("Modo PC modesto", "Reduce efectos visuales secundarios para priorizar rendimiento.", "lowPcMode"));
                out.add(Row.toggle("Ocultar HUD con F3", "Oculta los indicadores de FabiClient mientras está abierta la depuración.", "hideInF3"));
                out.add(Row.toggle("Desenfoque en otros menús", "Controla el desenfoque del menú de Shift derecho y ventanas compatibles.", "menuBlur"));
                out.add(Row.toggle("Música en pantalla principal", "Activa o silencia la música ambiental del menú principal.", "titleMusic"));
                out.add(Row.action("Editor de tema", "Personaliza colores de acento, superficies y apariencia general.", "themeEditor"));
            }
            case COSMETICS -> {
                out.add(Row.toggle("Cosméticos activos", "Muestra u oculta todos los cosméticos de FabiClient.", "cosmeticsEnabled"));
                out.add(Row.toggle("Ver los míos en 3ª persona", "Renderiza tus propios accesorios al cambiar de cámara.", "ownCosmeticsVisible"));
                out.add(Row.toggle("Ocultar al recibir golpes", "Despeja momentáneamente los cosméticos durante el combate.", "hideCosmeticsInCombat"));
                out.add(Row.toggle("Skins personalizadas", "Permite cargar las skins sincronizadas de FabiClient.", "skinsEnabled"));
                out.add(Row.toggle("Capas", "Muestra capas personalizadas en los jugadores compatibles.", "capesEnabled"));
            }
            case MENUS -> {
                out.add(Row.toggle("Menú principal FabiClient", "Usa el menú de inicio propio en lugar del estándar de Minecraft.", "customMainMenu"));
                out.add(Row.toggle("Menú de pausa FabiClient", "Usa el menú de pausa propio con accesos rápidos.", "customPauseMenu"));
                out.add(Row.toggle("Pantalla de carga FabiClient", "Muestra el diseño de FabiClient en las pantallas de carga, guardado y estado.", "customLoadingScreen"));
                out.add(Row.toggle("Animaciones de menús", "Activa las transiciones de entrada en menús principales y el movimiento del fondo 3D.", "menuAnimations"));
                out.add(Row.toggle("Fondo 3D interactivo", "Habilita los escenarios en tiempo real detrás de los menús.", "sceneEnabled"));
                out.add(Row.toggle("Escenario automático", "Cambia el escenario 3D según la temporada del año.", "sceneAutoSeason"));
                out.add(Row.select("Escenario 3D", "Selecciona el fondo mostrado en los menús principales.", "cycleSceneStyle"));
                out.add(Row.select("Calidad del fondo 3D", "Ajusta el detalle visual del escenario de fondo.", "cycleSceneQuality"));
                out.add(Row.toggle("Paralaje con ratón", "Desplaza ligeramente la cámara del fondo al mover el cursor.", "sceneParallax"));
            }
            case CONTROLS -> {
                out.add(Row.bind("Abrir menú FabiClient", "Tecla global para desplegar el panel principal en partida.", "menuKey"));
                out.add(Row.bind("Rueda de emotes", "Tecla global para abrir la rueda de gestos.", "emoteWheelKey"));
                out.add(Row.note("Ajustes del menú de Shift derecho",
                        "El tamaño del panel, modo de apertura, recorrido y las teclas de módulos (Zoom, Cámara libre, Panel rápido y Waypoints) se gestionan desde el menú de Shift derecho."));
            }
        }
        return out;
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mx, int my, float delta) {
        // Sin desenfoque: fondo sólido atenuado clásico
        gfx.fill(0, 0, this.width, this.height, BACKDROP_DIM);
    }

    @Override
    public void render(GuiGraphics gfx, int mx, int my, float delta) {
        hits.clear();
        renderBackground(gfx, mx, my, delta);

        int maxW = Math.min(580, this.width - 28);
        int maxH = Math.min(392, this.height - 24);
        int w = Math.max(320, maxW);
        int h = Math.max(230, maxH);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int accent = accent();

        // Marco principal sólido con esquinas recortadas (estilo clásico)
        drawCutPanel(gfx, x, y, w, h, PANEL_BG, RING_IDLE, 6);
        drawCutBorder(gfx, x + 1, y + 1, w - 2, h - 2, RING_INNER, 5);
        gfx.fill(x + 7, y + 1, x + w - 7, y + 3, accent);

        // Encabezado sólido
        int headerH = 44;
        gfx.fill(x + 2, y + 3, x + w - 2, y + headerH, PANEL_HEADER);
        gfx.fill(x + 2, y + headerH, x + w - 2, y + headerH + 1, RING_IDLE);

        MenuKit.icon(gfx, "settings", x + 16, y + 14, 15, accent);
        gfx.drawString(this.font, MenuKit.displaySm("Ajustes de FabiClient"), x + 38, y + 11, INK_TITLE, false);
        gfx.drawString(this.font, MenuKit.ui("Configuración general del cliente — guardado automático"), x + 38, y + 24, INK_MUTED, false);

        // Botón Volver clásico en el encabezado
        int closeW = 68;
        int closeH = 22;
        int closeX = x + w - 14 - closeW;
        int closeY = y + (headerH - closeH) / 2 + 1;
        boolean closeHover = mx >= closeX && mx < closeX + closeW && my >= closeY && my < closeY + closeH;
        drawClassicPlate(gfx, closeX, closeY, closeW, closeH, closeHover, false, accent);
        drawCenteredLabel(gfx, "Volver", closeX, closeY, closeW, closeH, closeHover ? INK_TITLE : INK_BODY);
        hits.add(new HitBox(closeX, closeY, closeW, closeH, this::onClose));

        // Barra horizontal de pestañas clásicas
        int tabBarY = y + headerH + 8;
        int tabH = 24;
        int pad = 14;
        Tab[] tabs = Tab.values();
        int tabGap = 5;
        int tabW = (w - pad * 2 - tabGap * (tabs.length - 1)) / tabs.length;
        for (int i = 0; i < tabs.length; i++) {
            Tab tab = tabs[i];
            int tx = x + pad + i * (tabW + tabGap);
            boolean chosen = tab == activeTab;
            boolean hover = mx >= tx && mx < tx + tabW && my >= tabBarY && my < tabBarY + tabH;
            drawClassicTab(gfx, tx, tabBarY, tabW, tabH, chosen, hover, accent);
            int iconSize = 10;
            Component tabLabel = MenuKit.uiBold(tab.label);
            int tw = MenuKit.width(this.font, tabLabel);
            int total = iconSize + 5 + tw;
            int contentX = tx + Math.max(4, (tabW - total) / 2);
            int ink = chosen ? onAccent(accent) : (hover ? INK_TITLE : INK_BODY);
            MenuKit.icon(gfx, tab.icon, contentX, tabBarY + (tabH - iconSize) / 2, iconSize, ink);
            gfx.drawString(this.font, tabLabel, contentX + iconSize + 5, tabBarY + (tabH - MenuKit.H_UI) / 2, ink, false);
            hits.add(new HitBox(tx, tabBarY, tabW, tabH, () -> {
                if (activeTab != tab) {
                    activeTab = tab;
                    scroll = 0;
                    capturing = null;
                }
            }));
        }

        // Pie de ventana sólido
        int footerH = 26;
        int footerY = y + h - footerH - 2;
        gfx.fill(x + 2, footerY, x + w - 2, footerY + 1, RING_IDLE);
        gfx.fill(x + 2, footerY + 1, x + w - 2, y + h - 2, PANEL_FOOTER);

        // Área de lista con recorte
        listX = x + pad;
        listY = tabBarY + tabH + 10;
        listW = w - pad * 2;
        listH = footerY - 8 - listY;

        List<Row> rows = rowsFor(activeTab);
        int contentH = 0;
        for (Row r : rows) {
            contentH += rowHeight(r) + ROW_GAP;
        }
        if (contentH > 0) {
            contentH -= ROW_GAP;
        }
        maxScroll = Math.max(0, contentH - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        int usableW = maxScroll > 0 ? listW - 8 : listW;
        gfx.enableScissor(x + 2, listY, x + w - 2, listY + listH);
        int ry = listY - scroll;
        for (Row r : rows) {
            int rh = rowHeight(r);
            if (ry + rh >= listY && ry <= listY + listH) {
                boolean hover = r.kind != RowKind.NOTE
                        && mx >= listX && mx < listX + usableW
                        && my >= Math.max(ry, listY) && my < Math.min(ry + rh, listY + listH);
                renderRow(gfx, r, listX, ry, usableW, rh, hover, accent);
                if (r.kind != RowKind.NOTE) {
                    int clickY = Math.max(ry, listY);
                    int clickH = Math.min(ry + rh, listY + listH) - clickY;
                    if (clickH > 0) {
                        Row captured = r;
                        hits.add(new HitBox(listX, clickY, usableW, clickH, () -> handleRowClick(captured)));
                    }
                }
            }
            ry += rh + ROW_GAP;
        }
        gfx.disableScissor();

        // Barra de desplazamiento clásica
        if (maxScroll > 0 && listH > 20) {
            int trackX = listX + listW - 4;
            gfx.fill(trackX, listY, trackX + 3, listY + listH, 0xFF1E1D27);
            int thumbH = Math.max(22, Math.round(listH * (listH / (float) (listH + maxScroll))));
            int thumbY = listY + Math.round((listH - thumbH) * (scroll / (float) maxScroll));
            gfx.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, RING_IDLE);
            gfx.fill(trackX, thumbY, trackX + 3, thumbY + 2, accent);
        }

        // Texto de estado en el pie
        String statusText;
        int statusColor;
        if (capturing != null) {
            statusText = "Pulsa la nueva tecla deseada (Esc para cancelar).";
            statusColor = accent;
        } else if (feedback != null && System.currentTimeMillis() - feedbackAt < 2600L) {
            statusText = feedback;
            statusColor = 0xFF7AD689;
        } else {
            statusText = "Esc para volver  ·  Todos los cambios se guardan en disco";
            statusColor = INK_MUTED;
        }
        gfx.drawString(this.font, MenuKit.ui(statusText), x + pad, footerY + 9, statusColor, false);

        super.render(gfx, mx, my, delta);
    }

    private int rowHeight(Row r) {
        if (r.kind == RowKind.NOTE) {
            List<Component> lines = MenuKit.wrap(this.font, r.desc, MenuKit::ui, Math.max(120, listW - 28));
            return Math.max(46, 22 + lines.size() * 11 + 8);
        }
        return ROW_H;
    }

    private void renderRow(GuiGraphics gfx, Row r, int x, int y, int w, int h, boolean hover, int accent) {
        if (r.kind == RowKind.NOTE) {
            drawCutPanel(gfx, x, y, w, h, ROW_NOTE_BG, RING_IDLE, 4);
            gfx.fill(x + 1, y + 6, x + 3, y + h - 6, accent);
            gfx.drawString(this.font, MenuKit.uiBold(r.label), x + 12, y + 7, INK_TITLE, false);
            List<Component> lines = MenuKit.wrap(this.font, r.desc, MenuKit::ui, Math.max(120, w - 24));
            int ly = y + 20;
            for (Component line : lines) {
                gfx.drawString(this.font, line, x + 12, ly, INK_MUTED, false);
                ly += 11;
            }
            return;
        }

        drawCutPanel(gfx, x, y, w, h, hover ? ROW_BG_HOVER : ROW_BG, hover ? accent : RING_IDLE, 4);
        if (hover) {
            gfx.fill(x + 5, y + 1, x + w - 5, y + 2, FabiAnim.lerpArgb(accent, PANEL_BG, 0.45f));
        }

        int textMaxW = Math.max(90, w - 132);
        Component title = MenuKit.fit(this.font, MenuKit.uiBold(r.label), textMaxW);
        Component desc = MenuKit.fit(this.font, MenuKit.ui(r.desc), textMaxW);
        gfx.drawString(this.font, title, x + 11, y + 8, hover ? 0xFFFFFFFF : INK_TITLE, false);
        gfx.drawString(this.font, desc, x + 11, y + 21, INK_MUTED, false);

        switch (r.kind) {
            case TOGGLE -> drawClassicSwitch(gfx, x + w - 54, y + (h - 16) / 2, toggleValue(r.key), accent);
            case SELECT -> {
                String value = selectValue(r.key);
                drawClassicBadge(gfx, x + w - 12, y + (h - 20) / 2, value, hover, false, accent);
            }
            case BIND -> {
                boolean isCapturing = r.key.equals(capturing);
                String text = isCapturing ? "Pulsa tecla..." : FabiKeybinds.keyName(bindValue(r.key));
                drawClassicBadge(gfx, x + w - 12, y + (h - 20) / 2, text, hover || isCapturing, isCapturing, accent);
            }
            case ACTION -> drawClassicBadge(gfx, x + w - 12, y + (h - 20) / 2, "Abrir", hover, false, accent);
            default -> {
            }
        }
    }

    private boolean toggleValue(String key) {
        return switch (key) {
            case "cosmeticsEnabled" -> cfg().cosmeticsEnabled();
            case "ownCosmeticsVisible" -> cfg().ownCosmeticsVisible();
            case "hideCosmeticsInCombat" -> cfg().hideCosmeticsInCombat();
            case "skinsEnabled" -> cfg().skinsEnabled();
            case "capesEnabled" -> cfg().capesEnabled();
            case "customMainMenu" -> FabiScreens.titleEnabled();
            case "customPauseMenu" -> FabiScreens.pauseEnabled();
            case "customLoadingScreen" -> cfg().customLoadingScreen();
            case "sceneEnabled" -> menuModule() != null && menuModule().boolOpt("scene_enabled", true);
            case "sceneAutoSeason" -> menuModule() != null && menuModule().boolOpt("scene_auto_season", false);
            case "sceneParallax" -> menuModule() != null && menuModule().boolOpt("scene_parallax", true);
            case "menuBlur" -> cfg().menuBlur();
            case "menuAnimations" -> cfg().menuAnimations();
            case "soundsEnabled" -> cfg().soundsEnabled();
            case "titleMusic" -> UiPrefs.titleMusic();
            case "lowPcMode" -> cfg().lowPcMode();
            case "hideInF3" -> cfg().hideInF3();
            default -> false;
        };
    }

    private String selectValue(String key) {
        return switch (key) {
            case "cycleSceneStyle" -> sceneStyleLabel();
            case "cycleSceneQuality" -> sceneQualityLabel();
            default -> "";
        };
    }

    private int bindValue(String key) {
        return switch (key) {
            case "menuKey" -> cfg().menuKey();
            case "emoteWheelKey" -> cfg().emoteWheelKey();
            default -> -1;
        };
    }

    private void handleRowClick(Row row) {
        if (capturing != null) {
            return;
        }
        switch (row.kind) {
            case TOGGLE -> {
                switch (row.key) {
                    case "cosmeticsEnabled" -> cfg().cosmeticsEnabled(!cfg().cosmeticsEnabled());
                    case "ownCosmeticsVisible" -> cfg().ownCosmeticsVisible(!cfg().ownCosmeticsVisible());
                    case "hideCosmeticsInCombat" -> cfg().hideCosmeticsInCombat(!cfg().hideCosmeticsInCombat());
                    case "skinsEnabled" -> cfg().skinsEnabled(!cfg().skinsEnabled());
                    case "capesEnabled" -> cfg().capesEnabled(!cfg().capesEnabled());
                    case "customMainMenu" -> FabiScreens.setTitle(!FabiScreens.titleEnabled());
                    case "customPauseMenu" -> FabiScreens.setPause(!FabiScreens.pauseEnabled());
                    case "customLoadingScreen" -> cfg().customLoadingScreen(!cfg().customLoadingScreen());
                    case "menuBlur" -> cfg().menuBlur(!cfg().menuBlur());
                    case "menuAnimations" -> {
                        boolean next = !cfg().menuAnimations();
                        cfg().menuAnimations(next);
                        SceneBackdrop.motion(next);
                    }
                    case "soundsEnabled" -> UiPrefs.setSounds(!UiPrefs.sounds());
                    case "titleMusic" -> UiPrefs.setTitleMusic(!UiPrefs.titleMusic());
                    case "lowPcMode" -> cfg().lowPcMode(!cfg().lowPcMode());
                    case "hideInF3" -> cfg().hideInF3(!cfg().hideInF3());
                    case "sceneEnabled" -> {
                        FabiModule m = menuModule();
                        if (m != null && m.state() != null) {
                            m.state().setOpt("scene_enabled", !m.boolOpt("scene_enabled", true));
                        }
                    }
                    case "sceneAutoSeason" -> {
                        FabiModule m = menuModule();
                        if (m != null && m.state() != null) {
                            boolean next = !m.boolOpt("scene_auto_season", false);
                            m.state().setOpt("scene_auto_season", next);
                            SceneBackdrop.choice(next ? null : SceneStyle.of(m.strOpt("scene_style", "cave")));
                        }
                    }
                    case "sceneParallax" -> {
                        FabiModule m = menuModule();
                        if (m != null && m.state() != null) {
                            m.state().setOpt("scene_parallax", !m.boolOpt("scene_parallax", true));
                        }
                    }
                }
                FabiClientMod.saveConfig();
                flash("Guardado.");
            }
            case SELECT -> {
                FabiModule m = menuModule();
                if (m != null && m.state() != null) {
                    if ("cycleSceneStyle".equals(row.key)) {
                        SceneStyle cur = SceneBackdrop.effectiveStyle();
                        SceneStyle[] all = SceneStyle.values();
                        SceneStyle next = all[(cur.ordinal() + 1) % all.length];
                        m.state().setOpt("scene_auto_season", false);
                        m.state().setOpt("scene_style", next.name().toLowerCase(Locale.ROOT));
                        SceneBackdrop.choice(next);
                        FabiClientMod.saveConfig();
                        flash("Escenario guardado: " + next.label() + ".");
                    } else if ("cycleSceneQuality".equals(row.key)) {
                        SceneQuality cur = SceneQuality.of(m.strOpt("scene_quality", "medium"));
                        SceneQuality[] all = SceneQuality.values();
                        SceneQuality next = all[(cur.ordinal() + 1) % all.length];
                        m.state().setOpt("scene_quality", next.name().toLowerCase(Locale.ROOT));
                        FabiClientMod.saveConfig();
                        flash("Calidad 3D guardada: " + sceneQualityLabel() + ".");
                    }
                }
            }
            case BIND -> capturing = row.key;
            case ACTION -> {
                if ("themeEditor".equals(row.key)) {
                    this.minecraft.setScreen(new ThemeEditorScreen(this));
                }
            }
            default -> {
            }
        }
    }

    private void drawClassicSwitch(GuiGraphics gfx, int x, int y, boolean on, int accent) {
        int sw = 42;
        int sh = 16;
        int bg = on ? accent : 0xFF201F29;
        int ring = on ? FabiAnim.lerpArgb(accent, 0xFF000000, 0.25f) : RING_IDLE;
        drawCutPanel(gfx, x, y, sw, sh, bg, ring, 3);
        int knobW = 14;
        int knobX = on ? x + sw - knobW - 2 : x + 2;
        int knobColor = on ? onAccent(accent) : 0xFFB8B2AA;
        gfx.fill(knobX, y + 2, knobX + knobW, y + sh - 2, knobColor);
    }

    private void drawClassicBadge(GuiGraphics gfx, int rightX, int y, String text, boolean hover, boolean active, int accent) {
        Component comp = MenuKit.mono(text);
        int tw = MenuKit.width(this.font, comp);
        int bw = Math.max(54, tw + 16);
        int bh = 20;
        int bx = rightX - bw;
        if (active) {
            drawCutPanel(gfx, bx, y, bw, bh, accent, FabiAnim.lerpArgb(accent, 0xFF000000, 0.25f), 3);
            gfx.drawString(this.font, comp, bx + (bw - tw) / 2, y + (bh - MenuKit.H_MONO) / 2, onAccent(accent), false);
        } else {
            drawCutPanel(gfx, bx, y, bw, bh, hover ? 0xFF2B283A : 0xFF1E1D27, hover ? accent : RING_IDLE, 3);
            gfx.drawString(this.font, comp, bx + (bw - tw) / 2, y + (bh - MenuKit.H_MONO) / 2, hover ? INK_TITLE : INK_BODY, false);
        }
    }

    private void drawCenteredLabel(GuiGraphics gfx, String text, int x, int y, int w, int h, int color) {
        Component comp = MenuKit.uiBold(text);
        int tw = MenuKit.width(this.font, comp);
        gfx.drawString(this.font, comp, x + (w - tw) / 2, y + (h - MenuKit.H_UI) / 2, color, false);
    }

    private static void drawClassicPlate(GuiGraphics gfx, int x, int y, int w, int h, boolean hover, boolean active, int accent) {
        int bg = active ? accent : (hover ? 0xFF28253B : 0xFF1A1923);
        int ring = hover || active ? accent : RING_IDLE;
        drawCutPanel(gfx, x, y, w, h, bg, ring, 4);
    }

    private static void drawClassicTab(GuiGraphics gfx, int x, int y, int w, int h, boolean chosen, boolean hover, int accent) {
        if (chosen) {
            int ring = FabiAnim.lerpArgb(accent, 0xFF000000, 0.22f);
            int fill = hover ? FabiAnim.lerpArgb(accent, 0xFFFFFFFF, 0.12f) : accent;
            drawCutPanel(gfx, x, y, w, h, fill, ring, 4);
            gfx.fill(x + 4, y + h - 3, x + w - 4, y + h - 1, FabiAnim.lerpArgb(accent, 0xFF000000, 0.20f));
        } else {
            drawCutPanel(gfx, x, y, w, h, hover ? 0xFF242233 : 0xFF181722, hover ? accent : RING_IDLE, 4);
        }
    }

    private static void drawCutPanel(GuiGraphics gfx, int x, int y, int w, int h, int fill, int ring, int maxCut) {
        if (w <= 0 || h <= 0) {
            return;
        }
        int cut = Math.min(maxCut, Math.min(w, h) / 3);
        for (int r = 0; r < h; r++) {
            int edge = Math.min(r, h - 1 - r);
            int inset = Math.max(0, cut - edge);
            int left = x + inset;
            int right = x + w - inset;
            int top = y + r;
            if (right <= left) {
                continue;
            }
            if (edge == 0) {
                gfx.fill(left, top, right, top + 1, ring);
            } else {
                gfx.fill(left, top, left + 1, top + 1, ring);
                gfx.fill(right - 1, top, right, top + 1, ring);
                if (right - left > 2) {
                    gfx.fill(left + 1, top, right - 1, top + 1, fill);
                }
            }
        }
    }

    private static void drawCutBorder(GuiGraphics gfx, int x, int y, int w, int h, int color, int maxCut) {
        if (w <= 2 || h <= 2) {
            return;
        }
        int cut = Math.min(maxCut, Math.min(w, h) / 3);
        gfx.fill(x + cut, y, x + w - cut, y + 1, color);
        gfx.fill(x + cut, y + h - 1, x + w - cut, y + h, color);
        gfx.fill(x, y + cut, x + 1, y + h - cut, color);
        gfx.fill(x + w - 1, y + cut, x + w, y + h - cut, color);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
        for (int i = hits.size() - 1; i >= 0; i--) {
            HitBox hit = hits.get(i);
            if (hit.contains(mx, my)) {
                hit.action.run();
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (capturing != null) {
            int key = event.key();
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                if ("menuKey".equals(capturing)) {
                    cfg().menuKey(key);
                } else if ("emoteWheelKey".equals(capturing)) {
                    cfg().emoteWheelKey(key);
                }
                FabiClientMod.saveConfig();
                flash("Tecla guardada: " + FabiKeybinds.keyName(key) + ".");
            } else {
                flash("Asignación de tecla cancelada.");
            }
            capturing = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (maxScroll > 0) {
            scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 28)));
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
