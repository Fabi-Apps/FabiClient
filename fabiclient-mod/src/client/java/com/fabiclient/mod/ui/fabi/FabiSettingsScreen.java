/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.ui.fabi.drawer.DrawerPrefs;
import com.fabiclient.mod.ui.fabi.scene.SceneBackdrop;
import com.fabiclient.mod.ui.fabi.scene.SceneQuality;
import com.fabiclient.mod.ui.fabi.scene.SceneStyle;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * La Configuración del cliente: toggles reales del config,
 * rebinding de teclas capturando la siguiente pulsación, editor de tema y escenas 3D.
 * Todo se guarda con {@link FabiClientMod#saveConfig()} al instante.
 */
public final class FabiSettingsScreen extends Screen {

    private record Row(String kind, String label, String note, String key) {
        static Row toggle(String label, String key) {
            return new Row("toggle", label, null, key);
        }

        static Row bind(String label, String key) {
            return new Row("bind", label, null, key);
        }

        static Row action(String label, String key) {
            return new Row("action", label, null, key);
        }
    }

    private static final int ROW_H = 26;

    private final Screen parent;
    private final List<Object[]> rowSpots = new ArrayList<>();
    private String capturing;   // key de la fila esperando tecla, o null
    private int scroll;
    private int maxScroll;
    private int listY, listH;
    private float menuSize;

    public FabiSettingsScreen(Screen parent) {
        super(Component.literal("Configuración"));
        this.parent = parent;
    }

    private FabiConfig cfg() {
        return FabiClientMod.config();
    }

    private static FabiModule menuModule() {
        return FabiClientMod.modules() != null ? FabiClientMod.modules().get("menu_style") : null;
    }

    private static String sceneStyleLabel() {
        FabiModule mod = menuModule();
        if (mod == null) return "Cueva";
        if (SceneBackdrop.choice() == null && mod.boolOpt("scene_auto_season", false)) {
            return "Auto (" + SceneStyle.seasonal().label() + ")";
        }
        SceneStyle s = SceneBackdrop.effectiveStyle();
        return s.label();
    }

    private static String sceneQualityLabel() {
        FabiModule mod = menuModule();
        if (mod == null) return "Media";
        return switch (SceneQuality.of(mod.strOpt("scene_quality", "medium"))) {
            case LOW -> "Baja";
            case MEDIUM -> "Media";
            case HIGH -> "Alta";
            case ULTRA -> "Ultra";
        };
    }

    private List<Row> rows() {
        List<Row> out = new ArrayList<>();
        out.add(new Row("section", "Cosméticos", null, null));
        out.add(Row.toggle("Cosméticos activos", "cosmeticsEnabled"));
        out.add(Row.toggle("Ver los míos en 3ª persona", "ownCosmeticsVisible"));
        out.add(Row.toggle("Ocultar al recibir golpes", "hideCosmeticsInCombat"));
        out.add(Row.toggle("Skins personalizadas", "skinsEnabled"));
        out.add(Row.toggle("Capas", "capesEnabled"));
        out.add(new Row("section", "Menús y Fondo 3D", null, null));
        out.add(Row.toggle("Menú principal FabiClient", "customMainMenu"));
        out.add(Row.toggle("Menú de pausa FabiClient", "customPauseMenu"));
        out.add(Row.toggle("Pantalla de carga FabiClient", "customLoadingScreen"));
        out.add(Row.toggle("Fondo 3D interactivo", "sceneEnabled"));
        out.add(Row.toggle("Escenario automático (temporada)", "sceneAutoSeason"));
        out.add(Row.action("Escenario 3D: " + sceneStyleLabel(), "cycleSceneStyle"));
        out.add(Row.action("Calidad 3D: " + sceneQualityLabel(), "cycleSceneQuality"));
        out.add(Row.toggle("Paralaje con ratón", "sceneParallax"));
        out.add(Row.toggle("Desenfoque de los menús", "menuBlur"));
        out.add(Row.toggle("Sonidos de interfaz", "soundsEnabled"));
        out.add(Row.toggle("Modo PC modesto", "lowPcMode"));
        out.add(new Row("section", "Controles", null, null));
        out.add(Row.bind("Abrir el menú", "menuKey"));
        out.add(Row.bind("Panel rápido", "quickPanelKey"));
        out.add(Row.bind("Zoom", "zoomKey"));
        out.add(Row.bind("Cámara libre", "freelookKey"));
        out.add(Row.bind("Waypoints", "waypointKey"));
        out.add(Row.bind("Rueda de emotes", "emoteWheelKey"));
        out.add(new Row("section", "Apariencia", null, null));
        out.add(Row.action("Editor de tema", "themeEditor"));
        out.add(Row.action("Tamaño del menú: " + Math.round(menuSize * 100f) + "%", "menuSize"));
        return out;
    }

    @Override
    protected void init() {
        menuSize = DrawerPrefs.size();
    }

    @Override
    public void render(GuiGraphics gfx, int mx, int my, float delta) {
        super.render(gfx, mx, my, delta);
        int margin = 24;
        int w = this.width - margin * 2;
        int h = this.height - margin * 2;
        int x = margin;
        int y = margin;
        FabiDraw.fillRounded(gfx, x, y, w, h, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(gfx, x, y, w, h, FabiStyle.RADIUS_WINDOW, FabiStyle.border());

        int pad = 14;
        MenuKit.icon(gfx, "settings", x + pad, y + pad + 2, 13, MenuKit.accent());
        gfx.drawString(this.font, "Configuración", x + pad + 20, y + pad, MenuKit.TEXT);
        gfx.drawString(this.font, "Los cambios se guardan al momento", x + pad + 20, y + pad + 11, MenuKit.TEXT_3);

        int close = 22;
        int cx = x + w - pad - close;
        int cy = y + pad - 2;
        boolean ch = mx >= cx && mx < cx + close && my >= cy && my < cy + close;
        FabiDraw.fillRounded(gfx, cx, cy, close, close, 6, ch ? 0x33FFFFFF : 0x14FFFFFF);
        MenuKit.icon(gfx, "close", cx + 5, cy + 5, 12, ch ? 0xFFFFFFFF : 0xFFB8B6BE);
        rowSpots.clear();
        rowSpots.add(new Object[] {"close", new int[] {cx, cy, close, close}});

        listY = y + pad + 26;
        listH = y + h - pad - 12 - listY;
        List<Row> rows = rows();
        int content = 0;
        for (Row r : rows) {
            content += r.kind().equals("section") ? 22 : ROW_H;
        }
        maxScroll = Math.max(0, content - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        gfx.enableScissor(x + 4, listY, x + w - 4, listY + listH);
        int ry = listY + 4 - scroll;
        int rw = w - pad * 2 - 6;
        int rx = x + pad + 3;
        for (Row r : rows) {
            if (ry > listY + listH || ry + 22 < listY) {
                ry += r.kind().equals("section") ? 22 : ROW_H;
                continue;
            }
            if (r.kind().equals("section")) {
                gfx.drawString(this.font, MenuKit.mono(r.label().toUpperCase(java.util.Locale.ROOT)),
                        rx + 2, ry + 6, MenuKit.accentText());
                ry += 22;
                continue;
            }
            boolean hover = mx >= rx && mx < rx + rw && my >= ry && my < ry + ROW_H - 2;
            if (hover && !r.kind().equals("toggle")) {
                FabiDraw.fillRounded(gfx, rx, ry, rw, ROW_H - 2, 7, 0x14FFFFFF);
            }
            Component label = MenuKit.uiBold(r.label());
            gfx.drawString(this.font, label, rx + 8, ry + (ROW_H - 2 - 9) / 2, hover ? 0xFFFFFFFF : MenuKit.TEXT_2);

            String note = null;
            if (r.kind().equals("toggle")) {
                boolean on = switch (r.key()) {
                    case "cosmeticsEnabled" -> cfg().cosmeticsEnabled();
                    case "ownCosmeticsVisible" -> cfg().ownCosmeticsVisible();
                    case "hideCosmeticsInCombat" -> cfg().hideCosmeticsInCombat();
                    case "skinsEnabled" -> cfg().skinsEnabled();
                    case "capesEnabled" -> cfg().capesEnabled();
                    case "customMainMenu" -> cfg().customMainMenu();
                    case "customPauseMenu" -> cfg().customPauseMenu();
                    case "customLoadingScreen" -> cfg().customLoadingScreen();
                    case "menuBlur" -> cfg().menuBlur();
                    case "sceneEnabled" -> menuModule() != null && menuModule().boolOpt("scene_enabled", true);
                    case "sceneAutoSeason" -> menuModule() != null && menuModule().boolOpt("scene_auto_season", false);
                    case "sceneParallax" -> menuModule() != null && menuModule().boolOpt("scene_parallax", true);
                    case "soundsEnabled" -> cfg().soundsEnabled();
                    case "lowPcMode" -> cfg().lowPcMode();
                    default -> false;
                };
                drawToggle(gfx, rx + rw - 40, ry + (ROW_H - 2 - 14) / 2, on);
                rowSpots.add(new Object[] {r, new int[] {rx, ry, rw, ROW_H - 2}});
            } else if (r.kind().equals("bind")) {
                int value = switch (r.key()) {
                    case "menuKey" -> cfg().menuKey();
                    case "quickPanelKey" -> cfg().quickPanelKey();
                    case "zoomKey" -> cfg().zoomKey();
                    case "freelookKey" -> cfg().freelookKey();
                    case "waypointKey" -> cfg().waypointKey();
                    default -> cfg().emoteWheelKey();
                };
                boolean isCapturing = r.key().equals(capturing);
                note = isCapturing ? "Pulsa una tecla..." : keyName(value);
                rowSpots.add(new Object[] {r, new int[] {rx, ry, rw, ROW_H - 2}});
            } else {
                note = (r.key().equals("cycleSceneStyle") || r.key().equals("cycleSceneQuality")) ? "Cambiar" : "Abrir";
                rowSpots.add(new Object[] {r, new int[] {rx, ry, rw, ROW_H - 2}});
            }
            if (note != null) {
                Component n = MenuKit.mono(note);
                int nw = MenuKit.width(this.font, n);
                FabiDraw.fillRounded(gfx, rx + rw - nw - 20, ry + 5, nw + 12, 15, 7,
                        r.kind().equals("bind") ? (hover || capturing != null && capturing.equals(r.key()) ? MenuKit.accent() : 0x24FFFFFF) : 0x24FFFFFF);
                gfx.drawString(this.font, n, rx + rw - nw - 14, ry + 9,
                        r.kind().equals("bind") && hover ? MenuKit.onAccent() : 0xFFC9C7CF);
            }
            ry += ROW_H;
        }
        gfx.disableScissor();
        if (maxScroll > 0) {
            int track = listH - 8;
            int thumb = Math.max(20, (int) (track * (float) listH / (listH + maxScroll)));
            int ty = listY + 4 + (int) ((track - thumb) * scroll / (float) maxScroll);
            FabiDraw.fillRounded(gfx, x + w - 7, ty, 3, thumb, 2, 0x40FFFFFF);
        }
    }

    private void drawToggle(GuiGraphics gfx, int x, int y, boolean on) {
        FabiDraw.fillRounded(gfx, x, y, 36, 14, 7, on ? MenuKit.accent() : 0x30FFFFFF);
        int knobX = on ? x + 36 - 12 : x + 2;
        FabiDraw.fillRounded(gfx, knobX, y + 2, 10, 10, 5, on ? MenuKit.onAccent() : 0xE8FFFFFF);
    }

    private static String keyName(int key) {
        if (key <= 0) return "Sin tecla";
        if (key == GLFW.GLFW_KEY_LEFT_SHIFT) return "Shift izq.";
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) return "Shift der.";
        if (key == GLFW.GLFW_KEY_LEFT_ALT) return "Alt izq.";
        if (key == GLFW.GLFW_KEY_RIGHT_ALT) return "Alt der.";
        if (key == GLFW.GLFW_KEY_LEFT_CONTROL) return "Ctrl izq.";
        if (key >= 32 && key < 96) {
            String n = GLFW.glfwGetKeyName(key, 0);
            if (n != null && !n.isBlank()) return n.toUpperCase(java.util.Locale.ROOT);
        }
        return "Tecla " + key;
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
        for (Object[] spot : rowSpots) {
            int[] r = (int[]) spot[1];
            if (mx < r[0] || mx >= r[0] + r[2] || my < r[1] || my >= r[1] + r[3]) continue;
            if ("close".equals(spot[0])) {
                onClose();
                return true;
            }
            Row row = (Row) spot[0];
            if (capturing != null) return true;
            switch (row.kind()) {
                case "toggle" -> {
                    switch (row.key()) {
                        case "cosmeticsEnabled" -> cfg().cosmeticsEnabled(!cfg().cosmeticsEnabled());
                        case "ownCosmeticsVisible" -> cfg().ownCosmeticsVisible(!cfg().ownCosmeticsVisible());
                        case "hideCosmeticsInCombat" -> cfg().hideCosmeticsInCombat(!cfg().hideCosmeticsInCombat());
                        case "skinsEnabled" -> cfg().skinsEnabled(!cfg().skinsEnabled());
                        case "capesEnabled" -> cfg().capesEnabled(!cfg().capesEnabled());
                        case "customMainMenu" -> cfg().customMainMenu(!cfg().customMainMenu());
                        case "customPauseMenu" -> cfg().customPauseMenu(!cfg().customPauseMenu());
                        case "customLoadingScreen" -> cfg().customLoadingScreen(!cfg().customLoadingScreen());
                        case "menuBlur" -> cfg().menuBlur(!cfg().menuBlur());
                        case "sceneEnabled" -> {
                            FabiModule m = menuModule();
                            if (m != null && m.state() != null) m.state().setOpt("scene_enabled", !m.boolOpt("scene_enabled", true));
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
                            if (m != null && m.state() != null) m.state().setOpt("scene_parallax", !m.boolOpt("scene_parallax", true));
                        }
                        case "soundsEnabled" -> cfg().soundsEnabled(!cfg().soundsEnabled());
                        case "lowPcMode" -> cfg().lowPcMode(!cfg().lowPcMode());
                    }
                    FabiClientMod.saveConfig();
                }
                case "bind" -> capturing = row.key();
                case "action" -> {
                    if (row.key().equals("cycleSceneStyle")) {
                        FabiModule m = menuModule();
                        if (m != null && m.state() != null) {
                            SceneStyle cur = SceneBackdrop.effectiveStyle();
                            SceneStyle[] all = SceneStyle.values();
                            SceneStyle next = all[(cur.ordinal() + 1) % all.length];
                            m.state().setOpt("scene_auto_season", false);
                            m.state().setOpt("scene_style", next.name().toLowerCase(java.util.Locale.ROOT));
                            SceneBackdrop.choice(next);
                            FabiClientMod.saveConfig();
                        }
                        return true;
                    }
                    if (row.key().equals("cycleSceneQuality")) {
                        FabiModule m = menuModule();
                        if (m != null && m.state() != null) {
                            SceneQuality cur = SceneQuality.of(m.strOpt("scene_quality", "medium"));
                            SceneQuality[] all = SceneQuality.values();
                            SceneQuality next = all[(cur.ordinal() + 1) % all.length];
                            m.state().setOpt("scene_quality", next.name().toLowerCase(java.util.Locale.ROOT));
                            FabiClientMod.saveConfig();
                        }
                        return true;
                    }
                    if (row.key().equals("themeEditor")) {
                        this.minecraft.setScreen(new ThemeEditorScreen(this));
                        return true;
                    }
                    if (row.key().equals("menuSize")) {
                        float next = menuSize >= 1.4f ? 1f : Math.round((menuSize + 0.2f) * 10f) / 10f;
                        DrawerPrefs.setSize(next);
                        menuSize = next;
                    }
                }
            }
            return true;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (capturing != null) {
            int key = event.key();
            if (key != GLFW.GLFW_KEY_ESCAPE) {
                switch (capturing) {
                    case "menuKey" -> cfg().menuKey(key);
                    case "quickPanelKey" -> cfg().quickPanelKey(key);
                    case "zoomKey" -> cfg().zoomKey(key);
                    case "freelookKey" -> cfg().freelookKey(key);
                    case "waypointKey" -> cfg().waypointKey(key);
                    case "emoteWheelKey" -> cfg().emoteWheelKey(key);
                }
                FabiClientMod.saveConfig();
            }
            capturing = null;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 34)));
        return true;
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
