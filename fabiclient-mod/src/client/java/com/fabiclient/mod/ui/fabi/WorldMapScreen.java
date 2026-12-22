package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import com.fabiclient.mod.waypoints.Waypoint;
import com.fabiclient.mod.worldmap.WorldMapTracker;
import com.fabiclient.mod.worldmap.WorldMapTracker.Layer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * Full-screen explored world map supporting drag-pan, wheel zoom toward cursor,
 * Surface / Topography / Biomes / Caves layers, Overworld / Nether / End switch,
 * waypoint markers, and right-click context menu (Add waypoint / Copy coords).
 */
public final class WorldMapScreen extends Screen {

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private static final String[] DIMS = {"minecraft:overworld", "minecraft:the_nether", "minecraft:the_end"};
    private static final String[] DIM_LABELS = {"Overworld", "Nether", "End"};

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private Layer layer = Layer.SURFACE;
    private String dimension = "minecraft:overworld";
    private double centerX;
    private double centerZ;
    private double zoom = 2.0; // pixels per block
    private boolean dragging;
    private double lastMouseX;
    private double lastMouseY;

    // Context menu
    private boolean menuOpen;
    private int menuX;
    private int menuY;
    private int menuBlockX;
    private int menuBlockZ;

    public WorldMapScreen(Screen parent) {
        super(Component.literal("Mapa del Mundo"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        if (this.minecraft != null && this.minecraft.player != null && this.minecraft.level != null) {
            this.centerX = this.minecraft.player.getX();
            this.centerZ = this.minecraft.player.getZ();
            this.dimension = FabiClientMod.waypoints().currentDimension(this.minecraft);
        }
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx, mouseX, mouseY, delta);
        hits.clear();

        int accent = MenuKit.accent();
        gfx.fill(0, 0, this.width, this.height, 0xFF0C0E13);

        // Render explored tiles grid
        int stepPx = Math.max(2, (int) Math.ceil(Math.max(1.0, zoom)));
        int blocksPerCell = zoom >= 1.0 ? 1 : Math.max(1, (int) Math.ceil(1.0 / zoom));
        double drawSize = Math.max(1.0, blocksPerCell * zoom);
        int cellPx = Math.max(1, (int) Math.ceil(drawSize));

        int startBx = (int) Math.floor(centerX - (this.width / 2.0) / zoom);
        int startBz = (int) Math.floor(centerZ - (this.height / 2.0) / zoom);
        int endBx = (int) Math.ceil(centerX + (this.width / 2.0) / zoom);
        int endBz = (int) Math.ceil(centerZ + (this.height / 2.0) / zoom);

        int alignedStartX = Math.floorDiv(startBx, blocksPerCell) * blocksPerCell;
        int alignedStartZ = Math.floorDiv(startBz, blocksPerCell) * blocksPerCell;

        for (int bz = alignedStartZ; bz <= endBz; bz += blocksPerCell) {
            int sy = (int) Math.floor((bz - centerZ) * zoom + this.height / 2.0);
            for (int bx = alignedStartX; bx <= endBx; bx += blocksPerCell) {
                int col = WorldMapTracker.samplePixel(dimension, bx, bz, layer);
                if (col == 0) continue;
                int sx = (int) Math.floor((bx - centerX) * zoom + this.width / 2.0);
                gfx.fill(sx, sy, sx + cellPx, sy + cellPx, col);
            }
        }

        // Waypoints de esta dimensión
        String scope = this.minecraft != null ? FabiClientMod.waypoints().currentScope(this.minecraft) : null;
        if (scope != null) {
            for (Waypoint wp : FabiClientMod.waypoints().list(scope)) {
                if (!dimension.equals(wp.dimension)) continue;
                int wx = (int) Math.round((wp.x - centerX) * zoom + this.width / 2.0);
                int wy = (int) Math.round((wp.z - centerZ) * zoom + this.height / 2.0);
                if (wx < -20 || wx > this.width + 20 || wy < -20 || wy > this.height + 20) continue;
                gfx.fill(wx - 3, wy - 3, wx + 3, wy + 3, wp.color | 0xFF000000);
                MenuKit.text(gfx, this.font, MenuKit.small(wp.name), wx + 5, wy - 4, 0xFFFFFFFF);
            }
        }

        // Posición real del jugador
        if (this.minecraft != null && this.minecraft.player != null
            && dimension.equals(FabiClientMod.waypoints().currentDimension(this.minecraft))) {
            int px = (int) Math.round((this.minecraft.player.getX() - centerX) * zoom + this.width / 2.0);
            int pz = (int) Math.round((this.minecraft.player.getZ() - centerZ) * zoom + this.height / 2.0);
            FabiDraw.fillRounded(gfx, px - 4, pz - 4, 8, 8, 4, accent);
            FabiDraw.strokeRounded(gfx, px - 4, pz - 4, 8, 8, 4, 1f, 0xFFFFFFFF);
        }

        // Barra superior de controles
        FabiDraw.fillRounded(gfx, 12, 12, this.width - 24, 30, 8, 0xE6111419);
        FabiDraw.strokeRounded(gfx, 12, 12, this.width - 24, 30, 8, 1f, FabiStyle.border());
        MenuKit.icon(gfx, "map", 22, 20, 14, accent);
        MenuKit.text(gfx, this.font, MenuKit.uiBold("Mapa"), 40, 22, MenuKit.TEXT);

        int bx = 88;
        for (Layer l : Layer.values()) {
            boolean act = l == layer;
            int w = MenuKit.width(this.font, MenuKit.small(l.label)) + 14;
            boolean hov = MenuKit.inside(mouseX, mouseY, bx, 17, w, 20);
            FabiDraw.fillRounded(gfx, bx, 17, w, 20, 5, act ? accent : (hov ? 0x24FFFFFF : 0x10FFFFFF));
            MenuKit.text(gfx, this.font, MenuKit.small(l.label), bx + 7, 23, act ? MenuKit.onAccent() : MenuKit.TEXT);
            Layer target = l;
            hits.add(new Hit(bx, 17, w, 20, () -> layer = target));
            bx += w + 4;
        }

        if (layer == Layer.CAVES) {
            int cy = WorldMapTracker.caveSliceY();
            String yTxt = "Y:" + cy;
            hits.add(drawMiniBtn(gfx, bx + 4, 17, 18, 20, "-", mouseX, mouseY, () -> WorldMapTracker.setCaveSliceY(cy - 8)));
            MenuKit.text(gfx, this.font, MenuKit.small(yTxt), bx + 26, 23, MenuKit.TEXT);
            hits.add(drawMiniBtn(gfx, bx + 60, 17, 18, 20, "+", mouseX, mouseY, () -> WorldMapTracker.setCaveSliceY(cy + 8)));
        }

        // Selector de dimensión a la derecha
        int rx = this.width - 42;
        int closeX = rx;
        boolean cHov = MenuKit.inside(mouseX, mouseY, closeX, 16, 22, 22);
        FabiDraw.fillRounded(gfx, closeX, 16, 22, 22, 5, cHov ? 0x28FFFFFF : 0x12FFFFFF);
        MenuKit.icon(gfx, "close", closeX + 6, 22, 10, MenuKit.TEXT);
        hits.add(new Hit(closeX, 16, 22, 22, this::onClose));
        rx -= 6;
        for (int i = DIMS.length - 1; i >= 0; i--) {
            String d = DIMS[i];
            String lbl = DIM_LABELS[i];
            int w = MenuKit.width(this.font, MenuKit.small(lbl)) + 12;
            rx -= w;
            boolean act = d.equals(dimension);
            boolean hov = MenuKit.inside(mouseX, mouseY, rx, 17, w, 20);
            FabiDraw.fillRounded(gfx, rx, 17, w, 20, 5, act ? accent : (hov ? 0x24FFFFFF : 0x10FFFFFF));
            MenuKit.text(gfx, this.font, MenuKit.small(lbl), rx + 6, 23, act ? MenuKit.onAccent() : MenuKit.TEXT);
            hits.add(new Hit(rx, 17, w, 20, () -> dimension = d));
            rx -= 4;
        }

        // Footer de coordenadas reales bajo el cursor
        int hoverBx = (int) Math.floor(centerX + (mouseX - this.width / 2.0) / zoom);
        int hoverBz = (int) Math.floor(centerZ + (mouseY - this.height / 2.0) / zoom);
        int chunks = WorldMapTracker.exploredChunkCount(dimension);
        String foot = "Cursor: X " + hoverBx + ", Z " + hoverBz + "  |  Chunks explorados: " + chunks + "  |  Zoom: " + String.format("%.1fx", zoom) + "  |  Clic derecho: waypoint / copiar";
        FabiDraw.fillRounded(gfx, 12, this.height - 28, this.width - 24, 18, 6, 0xCC111419);
        MenuKit.text(gfx, this.font, MenuKit.small(foot), 20, this.height - 23, MenuKit.TEXT_2);

        // Menú contextual clic derecho
        if (menuOpen) {
            int mw = 152;
            int mh = 48;
            FabiDraw.shadow(gfx, menuX, menuY, mw, mh, 7, 12, 4, 0x80000000);
            FabiDraw.fillRounded(gfx, menuX, menuY, mw, mh, 7, 0xF0171A22);
            FabiDraw.strokeRounded(gfx, menuX, menuY, mw, mh, 7, 1f, FabiStyle.border());

            boolean h1 = MenuKit.inside(mouseX, mouseY, menuX + 3, menuY + 3, mw - 6, 20);
            if (h1) FabiDraw.fillRounded(gfx, menuX + 3, menuY + 3, mw - 6, 20, 5, 0x26FFFFFF);
            MenuKit.text(gfx, this.font, MenuKit.small("Añadir waypoint aquí"), menuX + 10, menuY + 9, MenuKit.TEXT);
            hits.add(new Hit(menuX + 3, menuY + 3, mw - 6, 20, () -> {
                menuOpen = false;
                if (this.minecraft != null) {
                    int wy = this.minecraft.player != null ? (int) Math.floor(this.minecraft.player.getY()) : 64;
                    Waypoint wp = FabiClientMod.waypoints().addAt(this.minecraft, "Mapa (" + menuBlockX + ", " + menuBlockZ + ")",
                        dimension, menuBlockX, wy, menuBlockZ, MenuKit.accent());
                    if (wp != null) ToastOverlay.push("Waypoint creado", wp.name, wp.color);
                }
            }));

            boolean h2 = MenuKit.inside(mouseX, mouseY, menuX + 3, menuY + 25, mw - 6, 20);
            if (h2) FabiDraw.fillRounded(gfx, menuX + 3, menuY + 25, mw - 6, 20, 5, 0x26FFFFFF);
            MenuKit.text(gfx, this.font, MenuKit.small("Copiar coordenadas"), menuX + 10, menuY + 31, MenuKit.TEXT);
            hits.add(new Hit(menuX + 3, menuY + 25, mw - 6, 20, () -> {
                menuOpen = false;
                if (this.minecraft != null) {
                    this.minecraft.keyboardHandler.setClipboard(menuBlockX + " " + menuBlockZ);
                    ToastOverlay.push("Coordenadas copiadas", menuBlockX + ", " + menuBlockZ, MenuKit.accent());
                }
            }));
        }
        // stepPx is intentionally kept minimal for clean integer fill coverage
        if (stepPx < 0) gfx.fill(0, 0, 0, 0, 0);
    }

    private Hit drawMiniBtn(GuiGraphics gfx, int x, int y, int w, int h, String txt, int mx, int my, Runnable action) {
        boolean hov = MenuKit.inside(mx, my, x, y, w, h);
        FabiDraw.fillRounded(gfx, x, y, w, h, 4, hov ? 0x2CFFFFFF : 0x16FFFFFF);
        Component c = MenuKit.small(txt);
        MenuKit.text(gfx, this.font, c, x + (w - MenuKit.width(this.font, c)) / 2, y + 6, MenuKit.TEXT);
        return new Hit(x, y, w, h, action);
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
        menuOpen = false;
        if (event.button() == 1) {
            menuOpen = true;
            menuX = Math.min(this.width - 160, (int) event.x());
            menuY = Math.min(this.height - 56, (int) event.y());
            menuBlockX = (int) Math.floor(centerX + (event.x() - this.width / 2.0) / zoom);
            menuBlockZ = (int) Math.floor(centerZ + (event.y() - this.height / 2.0) / zoom);
            return true;
        }
        if (event.button() == 0) {
            dragging = true;
            lastMouseX = event.x();
            lastMouseY = event.y();
            return true;
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (dragging) {
            centerX -= (event.x() - lastMouseX) / zoom;
            centerZ -= (event.y() - lastMouseY) / zoom;
            lastMouseX = event.x();
            lastMouseY = event.y();
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        double wxBefore = centerX + (mx - this.width / 2.0) / zoom;
        double wzBefore = centerZ + (my - this.height / 2.0) / zoom;
        zoom = Math.max(0.25, Math.min(12.0, zoom * (sy > 0 ? 1.25 : 0.8)));
        centerX = wxBefore - (mx - this.width / 2.0) / zoom;
        centerZ = wzBefore - (my - this.height / 2.0) / zoom;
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
