/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.store;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.cosmetics.CosmeticItem;
import com.fabiclient.mod.cosmetics.CosmeticSlot;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.velo.title.MenuKit;
import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * El armario (in-game, sin salir al launcher): muestra todo lo que el jugador posee
 * ({@code /cosmetics/owned}) agrupado por slot, con lo que lleva puesto resaltado.
 * Clic: equipa o desequipa. Clic derecho: cambia la variante (color) del item.
 * Guarda y sincroniza por {@code /cosmetics/worn} a través de {@code CosmeticsService}.
 */
public final class WardrobeScreen extends Screen {

    private static final int CARD_W = 92;
    private static final int CARD_H = 104;
    private static final int GAP = 8;

    private final Screen parent;
    private final List<CosmeticItem> items = new ArrayList<>();
    private final List<String> filters = new ArrayList<>();
    private String activeFilter = "Todos";
    private int scrollY;
    private int maxScroll;
    private int gridX, gridY, gridW, gridH;
    private boolean loaded;

    public WardrobeScreen(Screen parent) {
        super(Component.literal("Armario"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        reload();
    }

    private void reload() {
        FabiClientMod.cosmetics().refreshCatalogAsync();
        loaded = true;
        rebuild();
    }

    /** Vuelve a leer el catálogo/poseídos cada vez que la pantalla se abre. */
    private void rebuild() {
        items.clear();
        items.addAll(FabiClientMod.cosmetics().ownedItems());
        filters.clear();
        filters.add("Todos");
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (CosmeticItem it : items) {
            String key = filterOf(it);
            counts.merge(key, 1, Integer::sum);
        }
        for (Map.Entry<String, Integer> e : counts.entrySet()) {
            filters.add(e.getKey());
        }
        clampScroll();
    }

    private static String filterOf(CosmeticItem item) {
        // Agrupa por el slot del vestuario del mod (Sombreros, Alas, Capas, Auras, ...)
        return item.slot.label();
    }

    private List<CosmeticItem> visible() {
        List<CosmeticItem> out = new ArrayList<>();
        for (CosmeticItem it : items) {
            if (activeFilter.equals("Todos") || filterOf(it).equals(activeFilter)) {
                out.add(it);
            }
        }
        return out;
    }

    private void clampScroll() {
        int rows = (visible().size() + cols() - 1) / cols();
        int content = rows * (CARD_H + GAP) + 4;
        maxScroll = Math.max(0, content - gridH);
        if (scrollY > maxScroll) scrollY = maxScroll;
        if (scrollY < 0) scrollY = 0;
    }

    private int cols() {
        return Math.max(1, (gridW + GAP) / (CARD_W + GAP));
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        int margin = 24;
        int w = this.width - margin * 2;
        int h = this.height - margin * 2;
        int x = margin;
        int y = margin;
        VeloDraw.fillRounded(context, x, y, w, h, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(context, x, y, w, h, VeloStyle.RADIUS_WINDOW, VeloStyle.border());

        // ---- cabecera ----
        int pad = 14;
        MenuKit.icon(context, "cosmetics", x + pad, y + pad + 2, 13, MenuKit.accent());
        context.drawString(this.font, "Armario", x + pad + 20, y + pad, MenuKit.TEXT);
        String nick = com.fabiclient.mod.ui.velo.title.MenuInfo.username();
        Component sub = MenuKit.mono(items.isEmpty()
                ? (catalogReady() ? "NO TIENES COSMETICOS" : "CARGANDO CATALOGO...")
                : ownedCount() + " ITEMS" + (nick == null || nick.isEmpty() ? "" : " · " + nick.toUpperCase(Locale.ROOT)));
        context.drawString(this.font, sub, x + pad + 20, y + pad + 11, MenuKit.TEXT_3);

        int headButton = 22;
        int hx = x + w - pad - headButton;
        int hy = y + pad - 2;
        boolean reloadHover = inside(mouseX, mouseY, hx, hy, headButton, headButton);
        VeloDraw.fillRounded(context, hx, hy, headButton, headButton, 6, reloadHover ? 0x33FFFFFF : 0x14FFFFFF);
        MenuKit.icon(context, "reload", hx + 5, hy + 5, 12, reloadHover ? 0xFFFFFFFF : 0xFFB8B6BE);
        reloadSpot = new int[] {hx, hy, headButton, headButton};
        clearSpot = null;
        hx -= headButton + 6;
        boolean clearHover = inside(mouseX, mouseY, hx, hy, headButton, headButton);
        VeloDraw.fillRounded(context, hx, hy, headButton, headButton, 6, clearHover ? 0x33FFFFFF : 0x14FFFFFF);
        MenuKit.icon(context, "trash", hx + 5, hy + 5, 12, clearHover ? 0xFFFF8A8A : 0xFFB8B6BE);
        clearSpot = new int[] {hx, hy, headButton, headButton};

        // ---- filtros por slot ----
        int fy = y + pad + 24;
        int fx = x + pad;
        filterSpots.clear();
        for (int i = 0; i < filters.size(); i++) {
            String f = filters.get(i);
            int count = "Todos".equals(f) ? items.size() : countOf(f);
            Component label = MenuKit.small(f + " " + count);
            int bw = MenuKit.width(this.font, label) + 14;
            boolean on = f.equals(activeFilter);
            boolean hover = inside(mouseX, mouseY, fx, fy, bw, 16);
            int bg = on ? MenuKit.accent() : hover ? 0x2EFFFFFF : 0x14FFFFFF;
            VeloDraw.fillRounded(context, fx, fy, bw, 16, 8, bg);
            context.drawString(this.font, label, fx + 7, fy + 5,
                    on ? MenuKit.onAccent() : 0xFFC9C7CF);
            filterSpots.add(new Object[] {f, new int[] {fx, fy, bw, 16}});
            fx += bw + 6;
            if (fx > x + w - pad - 40 && i + 1 < filters.size()) {
                break; // no caben más filtros: con "Todos" basta para navegar
            }
        }

        // ---- rejilla ----
        gridX = x + pad;
        gridY = fy + 24;
        gridW = w - pad * 2;
        gridH = y + h - pad - 12 - gridY;
        clampScroll();
        context.enableScissor(gridX, gridY, gridX + gridW, gridY + gridH);
        List<CosmeticItem> vis = visible();
        cardSpots.clear();
        for (int i = 0; i < vis.size(); i++) {
            int cx = gridX + (i % cols()) * (CARD_W + GAP);
            int cy = gridY + 4 + (i / cols()) * (CARD_H + GAP) - scrollY;
            if (cy + CARD_H < gridY - CARD_H || cy > gridY + gridH) {
                cardSpots.add(null);
                continue;
            }
            drawCard(context, vis.get(i), cx, cy,
                    inside(mouseX, mouseY, cx, cy, CARD_W, CARD_H) ? 1f : 0f);
            cardSpots.add(new Object[] {vis.get(i), new int[] {cx, cy, CARD_W, CARD_H}});
        }
        context.disableScissor();
        if (maxScroll > 0) {
            int track = gridH - 8;
            int thumb = Math.max(20, (int) (track * (float) gridH / (gridH + maxScroll)));
            int ty = gridY + 4 + (int) ((track - thumb) * scrollY / (float) maxScroll);
            VeloDraw.fillRounded(context, gridX + gridW - 3, ty, 3, thumb, 2, 0x40FFFFFF);
        }
        if (vis.isEmpty() && !catalogReady()) {
            context.drawCenteredString(this.font, "Cargando catálogo...", gridX + gridW / 2,
                    gridY + gridH / 2 - 4, MenuKit.TEXT_3);
        }
    }

    private int ownedCount() {
        return FabiClientMod.cosmetics().ownedItems().size();
    }

    private boolean catalogReady() {
        return !FabiClientMod.cosmetics().ownedItems().isEmpty();
    }

    private int countOf(String filter) {
        int n = 0;
        for (CosmeticItem it : items) {
            if (filterOf(it).equals(filter)) n++;
        }
        return n;
    }

    private void drawCard(GuiGraphics context, CosmeticItem item, int x, int y, float hoverLift) {
        var service = FabiClientMod.cosmetics();
        CosmeticItem.Equipped worn = service.equippedInSlot(item.slot);
        boolean on = worn != null && worn.id().equals(item.id);
        int lift = Math.round(hoverLift * 2);
        int accent = MenuKit.accent();

        VeloDraw.fillRounded(context, x, y - lift, CARD_W, CARD_H, 8,
                on ? (accent & 0xFFFFFF) | 0x2E000000 : 0x1CFFFFFF);
        VeloDraw.strokeRounded(context, x, y - lift, CARD_W, CARD_H, 8,
                on ? accent : 0x2BFFFFFF);

        // preview (URL de tienda del catálogo; cae a la textura del cosmético)
        Identifier tex = service.previewTexture(item);
        int pv = 56;
        int px = x + (CARD_W - pv) / 2;
        int py = y + 8 - lift;
        if (tex != null) {
            MenuKit.texture(context, tex, px, py, pv, 64);
        } else {
            VeloDraw.fillRounded(context, px, py, pv, pv, 6, 0x22FFFFFF);
            MenuKit.logo(context, px + 14, py + 14, pv - 28);
        }

        Component name = MenuKit.fit(this.font, MenuKit.uiBold(item.name), CARD_W - 10);
        context.drawString(this.font, name, x + 5, y + 70 - lift, MenuKit.TEXT);
        String variant = on && worn.variant() != null && !worn.variant().isEmpty() ? worn.variant() : item.slot.label();
        Component tag = MenuKit.mono(variant.length() > 14 ? variant.substring(0, 14) : variant);
        context.drawString(this.font, tag, x + 5, y + 81 - lift, 0xFF9A96A0);
        if (on) {
            Component state = MenuKit.mono("EQUIPADO");
            int sw = MenuKit.width(this.font, state) + 8;
            VeloDraw.fillRounded(context, x + CARD_W - sw - 4, y + 4 - lift, sw, 11, 5, accent);
            context.drawString(this.font, state, x + CARD_W - sw + 0, y + 7 - lift, MenuKit.onAccent());
        } else if (!item.variants.isEmpty()) {
            Component n = MenuKit.mono(item.variants.size() + "col");
            context.drawString(this.font, n, x + CARD_W - MenuKit.width(this.font, n) - 6, y + 81 - lift, 0xFF8A8A95);
        }
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // zonas activas de esta frame (simplificación deliberada: la pantalla repinta cada frame)
    private int[] reloadSpot;
    private int[] clearSpot;
    private final List<Object[]> filterSpots = new ArrayList<>();
    private final List<Object[]> cardSpots = new ArrayList<>();

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
        int button = event.button();
        if (inside(mx, my, gridX, gridY, gridW, gridH)) {
            for (Object[] spot : cardSpots) {
                if (spot == null) continue;
                CosmeticItem item = (CosmeticItem) spot[0];
                int[] r = (int[]) spot[1];
                if (inside(mx, my, r[0], r[1], r[2], r[3])) {
                    var service = FabiClientMod.cosmetics();
                    if (button == 1 && !item.variants.isEmpty()) {
                        CosmeticItem.Equipped worn = service.equippedInSlot(item.slot);
                        String current = worn != null && worn.id().equals(item.id) ? worn.variant() : "";
                        int idx = item.variants.indexOf(current);
                        String next = item.variants.get((idx + 1) % item.variants.size());
                        service.equipVariant(item, next);
                        ToastOverlay.push("Armario", item.name + " · variante " + next, MenuKit.accent());
                    } else {
                        boolean wasOn = false;
                        CosmeticItem.Equipped worn = service.equippedInSlot(item.slot);
                        wasOn = worn != null && worn.id().equals(item.id);
                        service.equip(item);
                        ToastOverlay.push("Armario", (wasOn ? "Quitado: " : "Equipado: ") + item.name, MenuKit.accent());
                    }
                    return true;
                }
            }
        }
        if (reloadSpot != null && inside(mx, my, reloadSpot[0], reloadSpot[1], reloadSpot[2], reloadSpot[3])) {
            reload();
            return true;
        }
        if (clearSpot != null && inside(mx, my, clearSpot[0], clearSpot[1], clearSpot[2], clearSpot[3])) {
            FabiClientMod.cosmetics().unequipAll();
            ToastOverlay.push("Armario", "Cosméticos quitados", MenuKit.accent());
            return true;
        }
        for (Object[] spot : filterSpots) {
            String f = (String) spot[0];
            int[] r = (int[]) spot[1];
            if (inside(mx, my, r[0], r[1], r[2], r[3])) {
                activeFilter = f;
                scrollY = 0;
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (inside(mx, my, gridX, gridY, gridW, gridH)) {
            this.scrollY = Math.max(0, Math.min(maxScroll, this.scrollY - (int) (scrollY * 34)));
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
    }
    // ESC cierra solo: Screen.shouldCloseOnEsc() -> onClose() -> la pantalla anterior.

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
