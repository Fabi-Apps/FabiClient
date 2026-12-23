package com.fabiclient.mod.waypoints;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.UiAudio;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.util.TypingClaim;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * Pantalla completa de gestión de marcadores (waypoints) de FabiClient.
 * Permite listar, filtrar por mundo/servidor y dimensión, buscar, crear, renombrar,
 * cambiar de color, ocultar/mostrar, copiar coordenadas, teletransportarse y eliminar.
 */
public final class WaypointsScreen extends Screen {

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private static final int WIN_W = 620;
    private static final int WIN_H = 390;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final StringBuilder query = new StringBuilder();
    private final StringBuilder renameBuffer = new StringBuilder();

    private String selectedScope;
    private String dimensionFilter = "all"; // all, overworld, nether, end
    private String renamingId;
    private int scroll = 0;
    private int maxScroll = 0;
    private String statusMsg;

    public WaypointsScreen(Screen parent) {
        super(Component.literal("Waypoints"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        TypingClaim.set(this, true);
        if (selectedScope == null) {
            String current = FabiClientMod.waypoints().currentScope(this.minecraft);
            if (current != null) {
                selectedScope = current;
            } else {
                List<String> all = FabiClientMod.waypoints().scopes();
                selectedScope = all.isEmpty() ? null : all.get(0);
            }
        }
    }

    @Override
    public void removed() {
        TypingClaim.set(this, false);
        super.removed();
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        // Sin desenfoque adicional detrás de la ventana para mantener buena legibilidad
    }

    private List<String> availableScopes() {
        List<String> out = new ArrayList<>();
        String current = FabiClientMod.waypoints().currentScope(this.minecraft);
        if (current != null) {
            out.add(current);
        }
        for (String sc : FabiClientMod.waypoints().scopes()) {
            if (!out.contains(sc)) {
                out.add(sc);
            }
        }
        return out;
    }

    private List<Waypoint> filteredWaypoints() {
        if (selectedScope == null) {
            return List.of();
        }
        String q = query.toString().trim().toLowerCase(Locale.ROOT);
        List<Waypoint> out = new ArrayList<>();
        for (Waypoint wp : FabiClientMod.waypoints().list(selectedScope)) {
            if (!matchesDimension(wp.dimension)) {
                continue;
            }
            if (!q.isEmpty() && !wp.name.toLowerCase(Locale.ROOT).contains(q)) {
                continue;
            }
            out.add(wp);
        }
        return out;
    }

    private boolean matchesDimension(String dim) {
        if ("all".equals(dimensionFilter)) {
            return true;
        }
        if (dim == null) {
            return false;
        }
        String d = dim.toLowerCase(Locale.ROOT);
        return switch (dimensionFilter) {
            case "overworld" -> d.contains("overworld");
            case "nether" -> d.contains("nether");
            case "end" -> d.contains("the_end") || d.endsWith(":end");
            default -> true;
        };
    }

    private static String scopeLabel(String scope, String current) {
        if (scope == null) {
            return "Sin mundo";
        }
        String clean;
        if (scope.startsWith("local:")) {
            clean = scope.substring(6);
        } else if (scope.startsWith("server:")) {
            clean = scope.substring(7);
        } else {
            clean = scope;
        }
        return scope.equals(current) ? clean + " (actual)" : clean;
    }

    private static String dimShort(String dim) {
        if (dim == null) {
            return "—";
        }
        String d = dim.toLowerCase(Locale.ROOT);
        if (d.contains("nether")) return "Nether";
        if (d.contains("the_end") || d.endsWith(":end")) return "End";
        if (d.contains("overworld")) return "Overworld";
        int colon = dim.indexOf(':');
        return colon >= 0 && colon + 1 < dim.length() ? dim.substring(colon + 1) : dim;
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx, mouseX, mouseY, delta);
        hits.clear();

        int wx = (this.width - WIN_W) / 2;
        int wy = (this.height - WIN_H) / 2;
        int accent = MenuKit.accent();
        String currentScope = FabiClientMod.waypoints().currentScope(this.minecraft);
        List<String> scopes = availableScopes();
        List<Waypoint> items = filteredWaypoints();

        gfx.fill(0, 0, this.width, this.height, 0x66000000);
        FabiDraw.shadow(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, 18, 6, 0x80000000);
        FabiDraw.fillRounded(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(gfx, wx, wy, WIN_W, WIN_H, FabiStyle.RADIUS_WINDOW, 1f, FabiStyle.border());

        int pad = 16;
        MenuKit.icon(gfx, "waypoints", wx + pad, wy + 15, 14, accent);
        MenuKit.text(gfx, this.font, MenuKit.uiBold("Marcadores (" + items.size() + ")"), wx + pad + 20, wy + 17, MenuKit.TEXT);

        // Buscador
        int srchX = wx + 185;
        int srchW = 215;
        boolean searchFocused = renamingId == null;
        FabiDraw.fillRounded(gfx, srchX, wy + 13, srchW, 22, 6, 0x16FFFFFF);
        FabiDraw.strokeRounded(gfx, srchX, wy + 13, srchW, 22, 6, 1f, searchFocused ? 0x38FFFFFF : 0x1EFFFFFF);
        MenuKit.icon(gfx, "d_search", srchX + 6, wy + 19, 10, MenuKit.TEXT_2);
        String qTxt = query.length() == 0 ? "Buscar marcador..." : query.toString();
        MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(qTxt), srchW - 24), srchX + 20, wy + 20,
                query.length() == 0 ? MenuKit.TEXT_2 : MenuKit.TEXT);
        hits.add(new Hit(srchX, wy + 13, srchW, 22, () -> renamingId = null));

        // Botón "+ Nuevo aquí"
        int newW = 104;
        int newX = wx + WIN_W - pad - 22 - 8 - newW;
        boolean canCreate = this.minecraft.player != null;
        boolean nHov = canCreate && MenuKit.inside(mouseX, mouseY, newX, wy + 13, newW, 22);
        FabiDraw.fillRounded(gfx, newX, wy + 13, newW, 22, 6, canCreate ? (nHov ? accent : 0x26FFFFFF) : 0x0FFFFFFF);
        MenuKit.text(gfx, this.font, MenuKit.small("+ Nuevo aquí"), newX + 18, wy + 20,
                canCreate ? (nHov ? MenuKit.onAccent() : MenuKit.TEXT) : MenuKit.TEXT_2);
        if (canCreate) {
            hits.add(new Hit(newX, wy + 13, newW, 22, () -> {
                UiAudio.click();
                this.minecraft.setScreen(new QuickWaypointScreen(this));
            }));
        }

        // Botón cerrar
        int closeX = wx + WIN_W - pad - 22;
        boolean cHov = MenuKit.inside(mouseX, mouseY, closeX, wy + 13, 22, 22);
        FabiDraw.fillRounded(gfx, closeX, wy + 13, 22, 22, 6, cHov ? 0x28FFFFFF : 0x12FFFFFF);
        MenuKit.icon(gfx, "close", closeX + 6, wy + 19, 10, MenuKit.TEXT);
        hits.add(new Hit(closeX, wy + 13, 22, 22, this::onClose));

        gfx.fill(wx + pad, wy + 44, wx + WIN_W - pad, wy + 45, 0x18FFFFFF);

        // Barra lateral izquierda: Mundos / Servidores
        int sideX = wx + pad;
        int sideY = wy + 54;
        int sideW = 152;
        int sideH = WIN_H - 96;
        MenuKit.text(gfx, this.font, MenuKit.small("Mundos y servidores"), sideX + 2, sideY, MenuKit.TEXT_2);
        int sy = sideY + 14;
        if (scopes.isEmpty()) {
            MenuKit.text(gfx, this.font, MenuKit.small("Sin datos todavía"), sideX + 4, sy + 4, MenuKit.TEXT_2);
        } else {
            int maxScopeRows = (sideH - 18) / 24;
            for (int i = 0; i < Math.min(scopes.size(), maxScopeRows); i++) {
                String sc = scopes.get(i);
                boolean sel = sc.equals(selectedScope);
                boolean hov = MenuKit.inside(mouseX, mouseY, sideX, sy, sideW, 21);
                FabiDraw.fillRounded(gfx, sideX, sy, sideW, 21, 5, sel ? 0x28FFFFFF : (hov ? 0x18FFFFFF : 0x0CFFFFFF));
                if (sel) {
                    FabiDraw.strokeRounded(gfx, sideX, sy, sideW, 21, 5, 1f, accent);
                }
                String label = scopeLabel(sc, currentScope);
                MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(label), sideW - 12), sideX + 6, sy + 6,
                        sel ? MenuKit.TEXT : MenuKit.TEXT_2);
                String targetScope = sc;
                hits.add(new Hit(sideX, sy, sideW, 21, () -> {
                    selectedScope = targetScope;
                    renamingId = null;
                    scroll = 0;
                    UiAudio.click();
                }));
                sy += 24;
            }
        }

        // Filtros de dimensión
        int mainX = sideX + sideW + 14;
        int mainW = wx + WIN_W - pad - mainX;
        int filterY = sideY;
        String[][] dims = {
            {"all", "Todos"},
            {"overworld", "Overworld"},
            {"nether", "Nether"},
            {"end", "End"}
        };
        int fx = mainX;
        for (String[] d : dims) {
            int fw = Math.max(46, MenuKit.width(this.font, MenuKit.small(d[1])) + 16);
            boolean sel = d[0].equals(dimensionFilter);
            boolean hov = MenuKit.inside(mouseX, mouseY, fx, filterY, fw, 19);
            FabiDraw.fillRounded(gfx, fx, filterY, fw, 19, 5, sel ? accent : (hov ? 0x22FFFFFF : 0x12FFFFFF));
            int tw = MenuKit.width(this.font, MenuKit.small(d[1]));
            MenuKit.text(gfx, this.font, MenuKit.small(d[1]), fx + (fw - tw) / 2, filterY + 5,
                    sel ? MenuKit.onAccent() : MenuKit.TEXT);
            String targetDim = d[0];
            hits.add(new Hit(fx, filterY, fw, 19, () -> {
                dimensionFilter = targetDim;
                scroll = 0;
                UiAudio.click();
            }));
            fx += fw + 6;
        }

        // Lista derecha de marcadores
        int listY = filterY + 26;
        int listH = sideH - 26;
        int rowH = 40;
        int gap = 5;
        maxScroll = Math.max(0, items.size() * (rowH + gap) - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        if (items.isEmpty()) {
            FabiDraw.fillRounded(gfx, mainX, listY, mainW, listH, 8, 0x0FFFFFFF);
            String empty = this.minecraft.player == null
                    ? "Entra a un mundo o servidor para crear y gestionar marcadores."
                    : "No hay marcadores en esta vista. Pulsa «+ Nuevo aquí» para crear uno.";
            int ew = MenuKit.width(this.font, MenuKit.small(empty));
            MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(empty), mainW - 24),
                    mainX + Math.max(12, (mainW - ew) / 2), listY + listH / 2 - 4, MenuKit.TEXT_2);
        } else {
            gfx.enableScissor(mainX, listY, mainX + mainW, listY + listH);
            boolean insideList = MenuKit.inside(mouseX, mouseY, mainX, listY, mainW, listH);
            int ry = listY - scroll;
            for (Waypoint wp : items) {
                if (ry + rowH >= listY && ry <= listY + listH) {
                    boolean hov = insideList && MenuKit.inside(mouseX, mouseY, mainX, ry, mainW, rowH);
                    FabiDraw.fillRounded(gfx, mainX, ry, mainW, rowH, 7, hov ? 0x1EFFFFFF : 0x12FFFFFF);
                    FabiDraw.strokeRounded(gfx, mainX, ry, mainW, rowH, 7, 1f, wp.visible ? 0x1AFFFFFF : 0x0FFFFFFF);

                    // Cuadro de color (clic para rotar paleta)
                    int swatchX = mainX + 9;
                    int swatchY = ry + 12;
                    gfx.fill(swatchX, swatchY, swatchX + 16, swatchY + 16, wp.color | 0xFF000000);
                    FabiDraw.strokeRounded(gfx, swatchX - 1, swatchY - 1, 18, 18, 2, 1f, 0x66FFFFFF);
                    if (insideList) {
                        hits.add(new Hit(swatchX - 1, swatchY - 1, 18, 18, () -> {
                            int nextColor = nextPaletteColor(wp.color);
                            FabiClientMod.waypoints().setColor(wp.id, nextColor);
                            UiAudio.click();
                        }));
                    }

                    // Nombre o editor de nombre en línea
                    int textX = swatchX + 24;
                    int actionAreaW = 196;
                    int textMaxW = mainW - (textX - mainX) - actionAreaW - 8;
                    if (wp.id.equals(renamingId)) {
                        FabiDraw.fillRounded(gfx, textX, ry + 5, Math.max(80, textMaxW), 16, 4, 0xFF0E1117);
                        FabiDraw.strokeRounded(gfx, textX, ry + 5, Math.max(80, textMaxW), 16, 4, 1f, accent);
                        String cursor = ((System.currentTimeMillis() / 450L) % 2 == 0) ? "_" : "";
                        MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(renameBuffer + cursor), textMaxW - 8),
                                textX + 4, ry + 9, MenuKit.TEXT);
                    } else {
                        MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.uiBold(wp.name), textMaxW),
                                textX, ry + 8, wp.visible ? MenuKit.TEXT : MenuKit.TEXT_2);
                    }

                    String coords = String.format(Locale.ROOT, "%d, %d, %d · %s",
                            (int) Math.floor(wp.x), (int) Math.floor(wp.y), (int) Math.floor(wp.z), dimShort(wp.dimension));
                    if (this.minecraft.player != null && wp.scope.equals(currentScope)
                            && wp.dimension.equals(FabiClientMod.waypoints().currentDimension(this.minecraft))) {
                        int dist = (int) Math.round(wp.distanceTo(
                                this.minecraft.player.getX(), this.minecraft.player.getY(), this.minecraft.player.getZ()));
                        coords += " · " + dist + " m";
                    }
                    MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(coords), textMaxW),
                            textX, ry + 23, MenuKit.TEXT_2);

                    // Botones de acción a la derecha
                    int bx = mainX + mainW - 8;
                    // Eliminar
                    bx -= 20;
                    int delX = bx;
                    boolean dHov = insideList && MenuKit.inside(mouseX, mouseY, delX, ry + 10, 20, 20);
                    FabiDraw.fillRounded(gfx, delX, ry + 10, 20, 20, 5, dHov ? 0xCC7F2929 : 0x18FFFFFF);
                    MenuKit.text(gfx, this.font, MenuKit.small("×"), delX + 7, ry + 16, MenuKit.TEXT);
                    if (insideList) {
                        hits.add(new Hit(delX, ry + 10, 20, 20, () -> {
                            FabiClientMod.waypoints().remove(wp.id);
                            if (wp.id.equals(renamingId)) renamingId = null;
                            statusMsg = "Marcador eliminado: " + wp.name;
                            UiAudio.click();
                        }));
                    }

                    // TP (solo en partida y mismo mundo)
                    boolean canTp = this.minecraft.player != null && this.minecraft.getConnection() != null
                            && wp.scope.equals(currentScope);
                    bx -= 28;
                    int tpX = bx;
                    boolean tpHov = canTp && insideList && MenuKit.inside(mouseX, mouseY, tpX, ry + 10, 24, 20);
                    FabiDraw.fillRounded(gfx, tpX, ry + 10, 24, 20, 5, canTp ? (tpHov ? accent : 0x18FFFFFF) : 0x0CFFFFFF);
                    MenuKit.text(gfx, this.font, MenuKit.small("TP"), tpX + 6, ry + 16,
                            canTp ? (tpHov ? MenuKit.onAccent() : MenuKit.TEXT) : MenuKit.TEXT_2);
                    if (canTp && insideList) {
                        hits.add(new Hit(tpX, ry + 10, 24, 20, () -> {
                            String cmd = String.format(Locale.ROOT, "tp @s %d %d %d",
                                    (int) Math.floor(wp.x), (int) Math.floor(wp.y), (int) Math.floor(wp.z));
                            this.minecraft.getConnection().sendCommand(cmd);
                            UiAudio.click();
                            this.minecraft.setScreen(null);
                        }));
                    }

                    // Copiar coordenadas
                    bx -= 44;
                    int copyX = bx;
                    boolean cpHov = insideList && MenuKit.inside(mouseX, mouseY, copyX, ry + 10, 40, 20);
                    FabiDraw.fillRounded(gfx, copyX, ry + 10, 40, 20, 5, cpHov ? 0x2AFFFFFF : 0x18FFFFFF);
                    MenuKit.text(gfx, this.font, MenuKit.small("Copiar"), copyX + 5, ry + 16, MenuKit.TEXT);
                    if (insideList) {
                        hits.add(new Hit(copyX, ry + 10, 40, 20, () -> {
                            String txt = String.format(Locale.ROOT, "%d %d %d",
                                    (int) Math.floor(wp.x), (int) Math.floor(wp.y), (int) Math.floor(wp.z));
                            this.minecraft.keyboardHandler.setClipboard(txt);
                            statusMsg = "Coordenadas copiadas: " + txt;
                            ToastOverlay.push("Coordenadas copiadas", txt, wp.color);
                            UiAudio.click();
                        }));
                    }

                    // Renombrar
                    bx -= 42;
                    int renX = bx;
                    boolean isRen = wp.id.equals(renamingId);
                    boolean rHov = insideList && MenuKit.inside(mouseX, mouseY, renX, ry + 10, 38, 20);
                    FabiDraw.fillRounded(gfx, renX, ry + 10, 38, 20, 5, isRen ? accent : (rHov ? 0x2AFFFFFF : 0x18FFFFFF));
                    String renLabel = isRen ? "OK" : "Editar";
                    int renTw = MenuKit.width(this.font, MenuKit.small(renLabel));
                    MenuKit.text(gfx, this.font, MenuKit.small(renLabel), renX + (38 - renTw) / 2, ry + 16,
                            isRen ? MenuKit.onAccent() : MenuKit.TEXT);
                    if (insideList) {
                        hits.add(new Hit(renX, ry + 10, 38, 20, () -> {
                            if (wp.id.equals(renamingId)) {
                                commitRename();
                            } else {
                                renamingId = wp.id;
                                renameBuffer.setLength(0);
                                renameBuffer.append(wp.name);
                            }
                            UiAudio.click();
                        }));
                    }

                    // Visible / Oculto
                    bx -= 48;
                    int visX = bx;
                    boolean vHov = insideList && MenuKit.inside(mouseX, mouseY, visX, ry + 10, 44, 20);
                    FabiDraw.fillRounded(gfx, visX, ry + 10, 44, 20, 5,
                            wp.visible ? (vHov ? 0x355EC46D : 0x245EC46D) : (vHov ? 0x24FFFFFF : 0x12FFFFFF));
                    String visTxt = wp.visible ? "Visible" : "Oculto";
                    int vtW = MenuKit.width(this.font, MenuKit.small(visTxt));
                    MenuKit.text(gfx, this.font, MenuKit.small(visTxt), visX + (44 - vtW) / 2, ry + 16,
                            wp.visible ? MenuKit.TEXT : MenuKit.TEXT_2);
                    if (insideList) {
                        hits.add(new Hit(visX, ry + 10, 44, 20, () -> {
                            FabiClientMod.waypoints().toggleVisible(wp.id);
                            UiAudio.toggle(!wp.visible);
                        }));
                    }
                }
                ry += rowH + gap;
            }
            gfx.disableScissor();

            if (maxScroll > 0) {
                int barH = Math.max(20, listH * listH / (listH + maxScroll));
                int barY = listY + (listH - barH) * scroll / maxScroll;
                FabiDraw.fillRounded(gfx, mainX + mainW + 3, barY, 3, barH, 1.5f, 0x45FFFFFF);
            }
        }

        // Pie de página
        int footY = wy + WIN_H - 28;
        String hint = statusMsg != null ? statusMsg : "Clic en el color para cambiarlo · Usa Editar + Enter para renombrar";
        MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(hint), WIN_W - 140),
                wx + pad, footY + 5, statusMsg != null ? accent : MenuKit.TEXT_2);

        int backW = 76;
        int backX = wx + WIN_W - pad - backW;
        boolean bHov = MenuKit.inside(mouseX, mouseY, backX, footY, backW, 20);
        FabiDraw.fillRounded(gfx, backX, footY, backW, 20, 6, bHov ? 0x2CFFFFFF : 0x18FFFFFF);
        int btw = MenuKit.width(this.font, MenuKit.small("Cerrar"));
        MenuKit.text(gfx, this.font, MenuKit.small("Cerrar"), backX + (backW - btw) / 2, footY + 6, MenuKit.TEXT);
        hits.add(new Hit(backX, footY, backW, 20, this::onClose));
    }

    private void commitRename() {
        if (renamingId != null && !renameBuffer.toString().isBlank()) {
            FabiClientMod.waypoints().rename(renamingId, renameBuffer.toString());
            statusMsg = "Nombre actualizado.";
        }
        renamingId = null;
        renameBuffer.setLength(0);
    }

    private static int nextPaletteColor(int current) {
        int masked = current | 0xFF000000;
        for (int i = 0; i < WaypointManager.PALETTE.length; i++) {
            if ((WaypointManager.PALETTE[i] | 0xFF000000) == masked) {
                return WaypointManager.PALETTE[(i + 1) % WaypointManager.PALETTE.length];
            }
        }
        return WaypointManager.PALETTE[0];
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.contains(event.x(), event.y())) {
                h.action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (maxScroll > 0) {
            scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 26)));
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (renamingId != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                renamingId = null;
                return true;
            }
            if (event.key() == GLFW.GLFW_KEY_ENTER || event.key() == GLFW.GLFW_KEY_KP_ENTER) {
                commitRename();
                return true;
            }
            if (event.key() == GLFW.GLFW_KEY_BACKSPACE && renameBuffer.length() > 0) {
                renameBuffer.setLength(renameBuffer.length() - 1);
                return true;
            }
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && query.length() > 0) {
            query.setLength(query.length() - 1);
            scroll = 0;
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int cp = event.codepoint();
        if (cp >= 32 && cp != 127) {
            if (renamingId != null) {
                if (renameBuffer.length() < 32) {
                    renameBuffer.append((char) cp);
                    return true;
                }
            } else if (query.length() < 32) {
                query.append((char) cp);
                scroll = 0;
                return true;
            }
        }
        return super.charTyped(event);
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
