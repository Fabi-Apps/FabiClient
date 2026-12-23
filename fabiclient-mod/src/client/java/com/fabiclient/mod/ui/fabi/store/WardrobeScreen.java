/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi.store;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.cosmetics.CosmeticItem;
import com.fabiclient.mod.cosmetics.CosmeticsService;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.fabi.PlayerHeads;
import com.fabiclient.mod.ui.fabi.theme.ThemeManager;
import com.fabiclient.mod.ui.fabi.title.MenuInfo;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiAnim;
import com.fabiclient.mod.ui.fabi.widget.MenuAvatar;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/**
 * Armario de FabiClient en estilo clásico sólido (sin efecto glass ni desenfoque).
 * Muestra todos los cosméticos disponibles (integrados, locales y catálogo del servidor),
 * con vista previa 3D interactiva del personaje y carga de texturas con sus dimensiones reales.
 */
public final class WardrobeScreen extends Screen {

    private record HitBox(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private record CardSpot(CosmeticItem item, int x, int y, int w, int h) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    // Paleta clásica sólida (coherente con FabiSettingsScreen)
    private static final int BACKDROP_DIM = 0xD80A090E;
    private static final int PANEL_BG = 0xFF100F15;
    private static final int PANEL_HEADER = 0xFF16151E;
    private static final int PANEL_FOOTER = 0xFF13121A;
    private static final int STAGE_BG = 0xFF0C0B10;
    private static final int RING_IDLE = 0xFF3A3830;
    private static final int RING_INNER = 0xFF21202A;
    private static final int CARD_BG = 0xFF161520;
    private static final int CARD_BG_HOVER = 0xFF222030;
    private static final int CARD_BG_EQUIPPED = 0xFF1D1A2B;
    private static final int INK_TITLE = 0xFFF2EDE6;
    private static final int INK_BODY = 0xFFC8C2BA;
    private static final int INK_MUTED = 0xFF8C867E;

    private static final String FILTER_ALL = "Todos";
    private static final String FILTER_EQUIPPED = "Equipados";
    private static final int CARD_MIN_W = 84;
    private static final int CARD_H = 100;
    private static final int CARD_GAP = 6;
    private static final int TAB_H = 18;
    private static final int TAB_GAP = 4;

    private final Screen parent;
    private final List<CosmeticItem> items = new ArrayList<>();
    private final List<String> filters = new ArrayList<>();
    private final List<HitBox> hits = new ArrayList<>();
    private final List<CardSpot> cardSpots = new ArrayList<>();

    private String activeFilter = FILTER_ALL;
    private int lastCatalogVersion = -1;
    private int scrollY;
    private int maxScroll;
    private int gridX, gridY, gridW, gridH;
    private int stageX, stageY, stageW, stageH;

    private float previewYaw = 22f;
    private float previewPitch = 0f;
    private boolean draggingPreview;
    private double lastDragX;
    private double lastDragY;

    private String feedback;
    private long feedbackAt;

    public WardrobeScreen(Screen parent) {
        super(Component.literal("Armario"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        refreshCatalog(false);
    }

    private void refreshCatalog(boolean clearFailures) {
        CosmeticsService service = FabiClientMod.cosmetics();
        if (clearFailures) {
            service.clearFailedTextures();
            flash("Actualizando catálogo y texturas...");
        }
        service.refreshCatalogAsync();
        rebuild();
    }

    private void rebuild() {
        CosmeticsService service = FabiClientMod.cosmetics();
        items.clear();
        items.addAll(service.allCatalogItems());
        lastCatalogVersion = service.catalogVersion();

        filters.clear();
        filters.add(FILTER_ALL);
        if (!service.localEquipped().isEmpty()) {
            filters.add(FILTER_EQUIPPED);
        }
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (CosmeticItem it : items) {
            counts.merge(it.slot.label(), 1, Integer::sum);
        }
        filters.addAll(counts.keySet());
        if (!filters.contains(activeFilter)) {
            activeFilter = FILTER_ALL;
        }
        clampScroll();
    }

    private List<CosmeticItem> visibleItems() {
        CosmeticsService service = FabiClientMod.cosmetics();
        List<CosmeticItem> out = new ArrayList<>();
        for (CosmeticItem it : items) {
            if (FILTER_ALL.equals(activeFilter)) {
                out.add(it);
            } else if (FILTER_EQUIPPED.equals(activeFilter)) {
                CosmeticItem.Equipped eq = service.equippedInSlot(it.slot);
                if (eq != null && eq.id().equals(it.id)) {
                    out.add(it);
                }
            } else if (it.slot.label().equals(activeFilter)) {
                out.add(it);
            }
        }
        return out;
    }

    private int countForFilter(String filter) {
        if (FILTER_ALL.equals(filter)) {
            return items.size();
        }
        CosmeticsService service = FabiClientMod.cosmetics();
        int count = 0;
        for (CosmeticItem it : items) {
            if (FILTER_EQUIPPED.equals(filter)) {
                CosmeticItem.Equipped eq = service.equippedInSlot(it.slot);
                if (eq != null && eq.id().equals(it.id)) {
                    count++;
                }
            } else if (it.slot.label().equals(filter)) {
                count++;
            }
        }
        return count;
    }

    private int cols() {
        if (gridW <= 0) {
            return 1;
        }
        return Math.max(1, (gridW - 6 + CARD_GAP) / (CARD_MIN_W + CARD_GAP));
    }

    private int cardWidth() {
        int c = cols();
        int usable = Math.max(CARD_MIN_W, gridW - (maxScroll > 0 ? 8 : 0));
        return Math.max(CARD_MIN_W, (usable - (c - 1) * CARD_GAP) / c);
    }

    private void clampScroll() {
        int c = cols();
        int count = visibleItems().size();
        int rows = (count + c - 1) / c;
        int contentH = rows == 0 ? 0 : rows * CARD_H + (rows - 1) * CARD_GAP + 4;
        maxScroll = Math.max(0, contentH - Math.max(0, gridH));
        scrollY = Math.max(0, Math.min(maxScroll, scrollY));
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

    private void flash(String msg) {
        this.feedback = msg;
        this.feedbackAt = System.currentTimeMillis();
    }

    @Override
    public void renderBackground(GuiGraphics gfx, int mx, int my, float delta) {
        gfx.fill(0, 0, this.width, this.height, BACKDROP_DIM);
    }

    @Override
    public void render(GuiGraphics gfx, int mx, int my, float delta) {
        CosmeticsService service = FabiClientMod.cosmetics();
        if (service.catalogVersion() != lastCatalogVersion) {
            rebuild();
        }

        hits.clear();
        cardSpots.clear();
        renderBackground(gfx, mx, my, delta);

        int marginX = Math.max(12, Math.min(28, (this.width - 740) / 2));
        int marginY = Math.max(10, Math.min(22, (this.height - 430) / 2));
        int w = Math.max(360, this.width - marginX * 2);
        int h = Math.max(250, this.height - marginY * 2);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int accent = accent();

        // Marco principal sólido con esquinas recortadas (estilo clásico)
        drawCutPanel(gfx, x, y, w, h, PANEL_BG, RING_IDLE, 6);
        drawCutBorder(gfx, x + 1, y + 1, w - 2, h - 2, RING_INNER, 5);
        gfx.fill(x + 7, y + 1, x + w - 7, y + 3, accent);

        // Encabezado
        int headerH = 42;
        gfx.fill(x + 2, y + 3, x + w - 2, y + headerH, PANEL_HEADER);
        gfx.fill(x + 2, y + headerH, x + w - 2, y + headerH + 1, RING_IDLE);

        MenuKit.icon(gfx, "cosmetics", x + 14, y + 13, 15, accent);
        gfx.drawString(this.font, MenuKit.displaySm("Armario"), x + 36, y + 10, INK_TITLE, false);

        String nick = MenuInfo.username();
        int totalCount = items.size();
        int equippedCount = service.localEquipped().size();
        String subtitle = service.isCatalogLoading()
                ? "Sincronizando catálogo... · " + totalCount + " disponibles"
                : totalCount + " cosméticos · " + equippedCount + " equipados"
                  + (nick == null || nick.isBlank() ? "" : " · " + nick);
        gfx.drawString(this.font, MenuKit.fit(this.font, MenuKit.ui(subtitle), Math.max(120, w - 275)),
                x + 36, y + 23, INK_MUTED, false);

        // Botones del encabezado
        int btnH = 22;
        int btnY = y + (headerH - btnH) / 2 + 1;
        int rightX = x + w - 12;

        int backW = 62;
        rightX -= backW;
        drawHeaderButton(gfx, rightX, btnY, backW, btnH, "Volver", mx, my, accent, this::onClose);

        int clearW = 78;
        rightX -= clearW + 6;
        drawHeaderButton(gfx, rightX, btnY, clearW, btnH, "Quitar todo", mx, my, accent, () -> {
            service.unequipAll();
            rebuild();
            ToastOverlay.push("Armario", "Se quitaron todos los cosméticos", accent);
            flash("Todos los cosméticos han sido quitados.");
        });

        int reloadW = 68;
        rightX -= reloadW + 6;
        drawHeaderButton(gfx, rightX, btnY, reloadW, btnH, "Recargar", mx, my, accent, () -> refreshCatalog(true));

        // Pie de ventana
        int footerH = 24;
        int footerY = y + h - footerH - 2;
        gfx.fill(x + 2, footerY, x + w - 2, footerY + 1, RING_IDLE);
        gfx.fill(x + 2, footerY + 1, x + w - 2, y + h - 2, PANEL_FOOTER);

        // Geometría de columnas
        int pad = 12;
        int contentY = y + headerH + 10;
        int contentH = footerY - 10 - contentY;
        stageW = Math.max(132, Math.min(188, w / 3 - 10));
        stageX = x + pad;
        stageY = contentY;
        stageH = contentH;

        renderPreviewStage(gfx, service, mx, my, accent);

        // Columna derecha: barra de filtros envolvente + rejilla
        int rightColX = stageX + stageW + 12;
        int rightColW = (x + w - pad) - rightColX;
        int filterBottomY = renderFilterTabs(gfx, rightColX, contentY, rightColW, mx, my, accent);

        gridX = rightColX;
        gridY = filterBottomY + 8;
        gridW = rightColW;
        gridH = Math.max(40, (footerY - 10) - gridY);

        renderGrid(gfx, service, mx, my, accent);

        // Estado en el pie
        String statusText;
        int statusColor;
        if (feedback != null && System.currentTimeMillis() - feedbackAt < 2800L) {
            statusText = feedback;
            statusColor = 0xFF7AD689;
        } else {
            statusText = "Clic: equipar o quitar  ·  Clic derecho: variante  ·  Arrastra el personaje para girarlo";
            statusColor = INK_MUTED;
        }
        gfx.drawString(this.font, MenuKit.fit(this.font, MenuKit.ui(statusText), w - pad * 2),
                x + pad, footerY + 8, statusColor, false);

        super.render(gfx, mx, my, delta);
    }

    private void drawHeaderButton(GuiGraphics gfx, int bx, int by, int bw, int bh,
                                  String label, int mx, int my, int accent, Runnable action) {
        boolean hover = inside(mx, my, bx, by, bw, bh);
        drawCutPanel(gfx, bx, by, bw, bh, hover ? 0xFF28253B : 0xFF1A1923, hover ? accent : RING_IDLE, 4);
        Component text = MenuKit.uiBold(label);
        int tw = MenuKit.width(this.font, text);
        gfx.drawString(this.font, text, bx + (bw - tw) / 2, by + (bh - MenuKit.H_UI) / 2,
                hover ? INK_TITLE : INK_BODY, false);
        hits.add(new HitBox(bx, by, bw, bh, action));
    }

    private void renderPreviewStage(GuiGraphics gfx, CosmeticsService service, int mx, int my, int accent) {
        drawCutPanel(gfx, stageX, stageY, stageW, stageH, STAGE_BG, RING_IDLE, 5);
        drawCutBorder(gfx, stageX + 1, stageY + 1, stageW - 2, stageH - 2, RING_INNER, 4);
        gfx.fill(stageX + 6, stageY + 1, stageX + stageW - 6, stageY + 2, FabiAnim.lerpArgb(accent, STAGE_BG, 0.35f));

        String nick = MenuInfo.username();
        String title = (nick == null || nick.isBlank()) ? "Jugador" : nick;
        gfx.drawString(this.font, MenuKit.fit(this.font, MenuKit.uiBold(title), stageW - 20),
                stageX + 10, stageY + 8, INK_TITLE, false);

        int equippedCount = service.localEquipped().size();
        String eqText = equippedCount == 1 ? "1 equipado" : equippedCount + " equipados";
        gfx.drawString(this.font, MenuKit.mono(eqText), stageX + 10, stageY + 20, INK_MUTED, false);

        int viewX1 = stageX + 8;
        int viewY1 = stageY + 34;
        int viewX2 = stageX + stageW - 8;
        int viewY2 = stageY + stageH - 36;
        int viewW = Math.max(40, viewX2 - viewX1);
        int viewH = Math.max(60, viewY2 - viewY1);

        // Plataforma visual sutil bajo los pies del personaje
        int floorY = viewY2 - 10;
        int pedW = Math.min(viewW - 12, 92);
        int pedX = stageX + (stageW - pedW) / 2;
        gfx.fill(pedX, floorY, pedX + pedW, floorY + 2, 0xFF282634);
        gfx.fill(pedX + 10, floorY + 2, pedX + pedW - 10, floorY + 3, 0xFF1D1C26);

        int dollScale = Math.max(28, Math.min(62, Math.round(Math.min(viewW * 0.48f, viewH * 0.42f))));
        boolean drew3d = MenuAvatar.draw(gfx, viewX1, viewY1, viewX2, viewY2, dollScale, previewYaw, previewPitch);
        if (!drew3d) {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null) {
                try {
                    float lookX = (viewX1 + viewX2) * 0.5f + (float) Math.sin(Math.toRadians(previewYaw)) * 36f;
                    float lookY = viewY1 + viewH * 0.35f + previewPitch;
                    InventoryScreen.renderEntityInInventoryFollowsMouse(
                            gfx, viewX1, viewY1, viewX2, viewY2,
                            Math.max(24, dollScale - 4), 0.0625f, lookX, lookY, mc.player);
                    drew3d = true;
                } catch (Throwable ignored) {
                }
            }
        }
        if (!drew3d) {
            int headSize = Math.min(56, Math.max(36, viewW / 2));
            int hx = stageX + (stageW - headSize) / 2;
            int hy = viewY1 + Math.max(8, (viewH - headSize) / 2 - 8);
            PlayerHeads.draw(gfx, MenuInfo.uuid(), title, hx, hy, headSize);
        }

        // Controles inferiores del visor
        int btnY = stageY + stageH - 26;
        int centerW = 56;
        int centerX = stageX + stageW - 8 - centerW;
        boolean centerHover = inside(mx, my, centerX, btnY, centerW, 18);
        drawCutPanel(gfx, centerX, btnY, centerW, 18, centerHover ? 0xFF28253B : 0xFF1A1923,
                centerHover ? accent : RING_IDLE, 3);
        Component centerText = MenuKit.ui("Centrar");
        gfx.drawString(this.font, centerText,
                centerX + (centerW - MenuKit.width(this.font, centerText)) / 2,
                btnY + (18 - MenuKit.H_UI) / 2, centerHover ? INK_TITLE : INK_BODY, false);
        hits.add(new HitBox(centerX, btnY, centerW, 18, () -> {
            previewYaw = 22f;
            previewPitch = 0f;
        }));

        String hint = draggingPreview ? "Girando..." : "Arrastra para girar";
        gfx.drawString(this.font, MenuKit.fit(this.font, MenuKit.mono(hint), Math.max(40, centerX - stageX - 12)),
                stageX + 9, btnY + 6, draggingPreview ? accent : INK_MUTED, false);
    }

    private int renderFilterTabs(GuiGraphics gfx, int startX, int startY, int maxW, int mx, int my, int accent) {
        int fx = startX;
        int fy = startY;
        int maxX = startX + maxW;

        for (String filter : filters) {
            int count = countForFilter(filter);
            Component label = MenuKit.ui(filter + " " + count);
            int bw = Math.min(maxW, MenuKit.width(this.font, label) + 14);
            if (fx > startX && fx + bw > maxX) {
                fx = startX;
                fy += TAB_H + TAB_GAP;
            }
            boolean chosen = filter.equals(activeFilter);
            boolean hover = inside(mx, my, fx, fy, bw, TAB_H);
            if (chosen) {
                int ring = FabiAnim.lerpArgb(accent, 0xFF000000, 0.25f);
                drawCutPanel(gfx, fx, fy, bw, TAB_H, accent, ring, 3);
                gfx.drawString(this.font, label, fx + (bw - MenuKit.width(this.font, label)) / 2,
                        fy + (TAB_H - MenuKit.H_UI) / 2, onAccent(accent), false);
            } else {
                drawCutPanel(gfx, fx, fy, bw, TAB_H, hover ? 0xFF242233 : 0xFF181722,
                        hover ? accent : RING_IDLE, 3);
                gfx.drawString(this.font, label, fx + (bw - MenuKit.width(this.font, label)) / 2,
                        fy + (TAB_H - MenuKit.H_UI) / 2, hover ? INK_TITLE : INK_BODY, false);
            }
            String captured = filter;
            hits.add(new HitBox(fx, fy, bw, TAB_H, () -> {
                if (!captured.equals(activeFilter)) {
                    activeFilter = captured;
                    scrollY = 0;
                    clampScroll();
                }
            }));
            fx += bw + TAB_GAP;
        }
        return fy + TAB_H;
    }

    private void renderGrid(GuiGraphics gfx, CosmeticsService service, int mx, int my, int accent) {
        List<CosmeticItem> vis = visibleItems();
        clampScroll();

        if (vis.isEmpty()) {
            drawCutPanel(gfx, gridX, gridY, gridW, gridH, STAGE_BG, RING_INNER, 4);
            String msg = service.isCatalogLoading()
                    ? "Cargando cosméticos..."
                    : (FILTER_EQUIPPED.equals(activeFilter)
                            ? "No llevas cosméticos equipados."
                            : "No hay cosméticos en esta categoría.");
            Component comp = MenuKit.ui(msg);
            gfx.drawString(this.font, comp,
                    gridX + (gridW - MenuKit.width(this.font, comp)) / 2,
                    gridY + gridH / 2 - 4, INK_MUTED, false);
            return;
        }

        int c = cols();
        int cw = cardWidth();
        gfx.enableScissor(gridX, gridY, gridX + gridW, gridY + gridH);
        for (int i = 0; i < vis.size(); i++) {
            CosmeticItem item = vis.get(i);
            int cx = gridX + (i % c) * (cw + CARD_GAP);
            int cy = gridY + (i / c) * (CARD_H + CARD_GAP) - scrollY;
            if (cy + CARD_H < gridY || cy > gridY + gridH) {
                continue;
            }
            boolean hover = inside(mx, my, cx, cy, cw, CARD_H) && inside(mx, my, gridX, gridY, gridW, gridH);
            drawCard(gfx, service, item, cx, cy, cw, CARD_H, hover, accent);
            cardSpots.add(new CardSpot(item, cx, cy, cw, CARD_H));
        }
        gfx.disableScissor();

        if (maxScroll > 0 && gridH > 20) {
            int trackX = gridX + gridW - 4;
            gfx.fill(trackX, gridY, trackX + 3, gridY + gridH, 0xFF1E1D27);
            int thumbH = Math.max(22, Math.round(gridH * (gridH / (float) (gridH + maxScroll))));
            int thumbY = gridY + Math.round((gridH - thumbH) * (scrollY / (float) maxScroll));
            gfx.fill(trackX, thumbY, trackX + 3, thumbY + thumbH, RING_IDLE);
            gfx.fill(trackX, thumbY, trackX + 3, thumbY + 2, accent);
        }
    }

    private void drawCard(GuiGraphics gfx, CosmeticsService service, CosmeticItem item,
                          int x, int y, int w, int h, boolean hover, int accent) {
        CosmeticItem.Equipped worn = service.equippedInSlot(item.slot);
        boolean on = worn != null && worn.id().equals(item.id);
        int bg = on ? CARD_BG_EQUIPPED : (hover ? CARD_BG_HOVER : CARD_BG);
        int ring = on ? accent : (hover ? FabiAnim.lerpArgb(accent, RING_IDLE, 0.3f) : RING_IDLE);
        int rarityColor = rarityColor(item.rarity);

        drawCutPanel(gfx, x, y, w, h, bg, ring, 4);
        gfx.fill(x + 5, y + 1, x + w - 5, y + 3, on ? accent : rarityColor);

        // Marco de vista previa
        int pvBox = Math.min(54, Math.min(w - 14, h - 42));
        int pvX = x + (w - pvBox) / 2;
        int pvY = y + 8;
        drawCutPanel(gfx, pvX - 2, pvY - 2, pvBox + 4, pvBox + 4, STAGE_BG, RING_INNER, 3);

        Identifier tex = service.previewTexture(item);
        if (tex != null) {
            int[] dims = service.textureSizeOf(tex);
            int tw = (dims != null && dims[0] > 0) ? dims[0] : 64;
            int th = (dims != null && dims[1] > 0) ? dims[1] : 64;
            float scale = Math.min(pvBox / (float) tw, pvBox / (float) th);
            int dw = Math.max(1, Math.round(tw * scale));
            int dh = Math.max(1, Math.round(th * scale));
            int dx = pvX + (pvBox - dw) / 2;
            int dy = pvY + (pvBox - dh) / 2;
            gfx.blit(RenderPipelines.GUI_TEXTURED, tex, dx, dy, 0f, 0f, dw, dh, tw, th, tw, th);
        } else {
            MenuKit.icon(gfx, iconForSlot(item), pvX + (pvBox - 18) / 2, pvY + (pvBox - 18) / 2, 18,
                    hover ? INK_BODY : INK_MUTED);
        }

        if (on) {
            Component state = MenuKit.mono("EQUIPADO");
            int sw = MenuKit.width(this.font, state) + 8;
            int sx = x + w - sw - 4;
            int sy = y + 5;
            drawCutPanel(gfx, sx, sy, sw, 11, accent, FabiAnim.lerpArgb(accent, 0xFF000000, 0.25f), 2);
            gfx.drawString(this.font, state, sx + 4, sy + 2, onAccent(accent), false);
        }

        Component name = MenuKit.fit(this.font, MenuKit.uiBold(item.name), w - 10);
        gfx.drawString(this.font, name, x + 5, y + h - 29, on || hover ? 0xFFFFFFFF : INK_TITLE, false);

        String sub = (on && worn.variant() != null && !worn.variant().isEmpty())
                ? worn.variant()
                : item.slot.label();
        gfx.drawString(this.font, MenuKit.fit(this.font, MenuKit.mono(sub), w - 34),
                x + 5, y + h - 17, on ? FabiAnim.lerpArgb(accent, 0xFFFFFFFF, 0.25f) : INK_MUTED, false);

        String badge;
        int badgeColor;
        if (!item.variants.isEmpty()) {
            badge = item.variants.size() + "v";
            badgeColor = INK_BODY;
        } else {
            badge = rarityLabel(item.rarity);
            badgeColor = rarityColor;
        }
        Component badgeComp = MenuKit.mono(badge);
        int bw = MenuKit.width(this.font, badgeComp);
        gfx.drawString(this.font, badgeComp, x + w - bw - 5, y + h - 17, badgeColor, false);
    }

    private static String iconForSlot(CosmeticItem item) {
        return switch (item.slot) {
            case HAT, FACE, EARS -> "hat";
            case WINGS -> "wings";
            case CAPE -> "capes";
            case PET -> "paw";
            case EMOTE -> "emotes";
            case ARMS -> "sword";
            default -> "cosmetics";
        };
    }

    private static int rarityColor(String rarity) {
        String r = rarity == null ? "" : rarity.trim().toLowerCase(Locale.ROOT);
        return switch (r) {
            case "plus", "rare", "raro" -> 0xFF4DA6FF;
            case "epic", "epico", "épico" -> 0xFFB06BFF;
            case "legendary", "legendario", "mythic" -> 0xFFF2B649;
            case "uncommon", "poco común" -> 0xFF56C97D;
            default -> 0xFF595668;
        };
    }

    private static String rarityLabel(String rarity) {
        String r = rarity == null ? "" : rarity.trim().toLowerCase(Locale.ROOT);
        return switch (r) {
            case "plus" -> "Plus";
            case "rare", "raro" -> "Raro";
            case "epic", "epico", "épico" -> "Épico";
            case "legendary", "legendario", "mythic" -> "Legend.";
            case "free", "gratis", "common", "" -> "Gratis";
            default -> r;
        };
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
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
        int button = event.button();

        for (int i = hits.size() - 1; i >= 0; i--) {
            HitBox hit = hits.get(i);
            if (hit.contains(mx, my)) {
                hit.action.run();
                return true;
            }
        }

        if (button == 0 && inside(mx, my, stageX + 6, stageY + 32, stageW - 12, stageH - 64)) {
            draggingPreview = true;
            lastDragX = mx;
            lastDragY = my;
            return true;
        }

        if (inside(mx, my, gridX, gridY, gridW, gridH)) {
            for (CardSpot spot : cardSpots) {
                if (spot.contains(mx, my)) {
                    CosmeticsService service = FabiClientMod.cosmetics();
                    CosmeticItem item = spot.item;
                    if (button == 1 && !item.variants.isEmpty()) {
                        CosmeticItem.Equipped worn = service.equippedInSlot(item.slot);
                        String current = worn != null && worn.id().equals(item.id) ? worn.variant() : "";
                        int idx = item.variants.indexOf(current);
                        String next = item.variants.get((idx + 1) % item.variants.size());
                        service.equipVariant(item, next);
                        rebuild();
                        ToastOverlay.push("Armario", item.name + " · " + next, accent());
                        flash("Variante aplicada: " + item.name + " (" + next + ").");
                    } else {
                        CosmeticItem.Equipped worn = service.equippedInSlot(item.slot);
                        boolean wasOn = worn != null && worn.id().equals(item.id);
                        service.equip(item);
                        rebuild();
                        String msg = (wasOn ? "Quitado: " : "Equipado: ") + item.name;
                        ToastOverlay.push("Armario", msg, accent());
                        flash(msg + ".");
                    }
                    return true;
                }
            }
        }

        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingPreview) {
            double mx = event.x();
            double my = event.y();
            previewYaw += (float) ((mx - lastDragX) * 0.9);
            previewPitch = Math.max(-20f, Math.min(20f, previewPitch + (float) ((my - lastDragY) * 0.35)));
            lastDragX = mx;
            lastDragY = my;
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (draggingPreview) {
            draggingPreview = false;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double scrollX, double scrollY) {
        if (maxScroll > 0 && inside(mx, my, gridX, gridY, gridW, gridH)) {
            this.scrollY = Math.max(0, Math.min(maxScroll, this.scrollY - (int) (scrollY * 32)));
            return true;
        }
        return super.mouseScrolled(mx, my, scrollX, scrollY);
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
