package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.cosmetics.CosmeticItem;
import com.fabiclient.mod.cosmetics.CosmeticSlot;
import com.fabiclient.mod.cosmetics.EmoteManager;
import com.fabiclient.mod.rewind.RewindClip;
import com.fabiclient.mod.rewind.RewindManager;
import com.fabiclient.mod.waypoints.QuickWaypointScreen;
import com.fabiclient.mod.waypoints.Waypoint;
import com.fabiclient.mod.waypoints.WaypointManager;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.lwjgl.glfw.GLFW;

final class MenuPages {
    @FunctionalInterface
    interface HitAction { void run(); }

    record HitBox(int x, int y, int w, int h, HitAction action) {}

    private MenuPages() {}

    // ======================== COSMÉTICOS & EMOTES ========================
    static final class CosmeticsState {
        CosmeticSlot slot = CosmeticSlot.HAT;
        int emoteWheelTarget = 0;
        int scroll = 0;
        boolean refreshedOnce = false;
    }

    static void renderCosmetics(GuiGraphics gfx, Minecraft mc, Font font, ThemeManager.Palette p,
                                int x, int y, int w, int h, int mx, int my,
                                CosmeticsState st, List<HitBox> hits) {
        if (!st.refreshedOnce) {
            st.refreshedOnce = true;
            FabiClientMod.cosmetics().refreshCatalogAsync();
        }

        // Sub-pestañas de slots (los mismos grupos que el launcher)
        CosmeticSlot[] slots = {
            CosmeticSlot.HAT, CosmeticSlot.FACE, CosmeticSlot.EARS,
            CosmeticSlot.WINGS, CosmeticSlot.BACK, CosmeticSlot.CAPE,
            CosmeticSlot.PET, CosmeticSlot.AURA, CosmeticSlot.BODY,
            CosmeticSlot.TOP, CosmeticSlot.PANTS, CosmeticSlot.SHOES,
            CosmeticSlot.ARMS, CosmeticSlot.WAIST, CosmeticSlot.SHOULDERS,
            CosmeticSlot.ACCESSORY, CosmeticSlot.EMOTE
        };
        int tx = x;
        for (CosmeticSlot s : slots) {
            int tw = font.width(s.label()) + 14;
            boolean active = st.slot == s;
            boolean hover = UiGfx.hit(mx, my, tx, y, tw, 18);
            UiGfx.button(gfx, font, tx, y, tw, 18, s.label(), hover, active, p);
            hits.add(new HitBox(tx, y, tw, 18, () -> {
                st.slot = s;
                st.scroll = 0;
                UiAudio.click();
            }));
            tx += tw + 4;
        }

        // Botón refrescar catálogo API
        int syncW = 74;
        int syncX = x + w - syncW;
        UiGfx.button(gfx, font, syncX, y, syncW, 18, "Sincronizar", UiGfx.hit(mx, my, syncX, y, syncW, 18), false, p);
        hits.add(new HitBox(syncX, y, syncW, 18, () -> {
            UiAudio.click();
            FabiClientMod.cosmetics().refreshCatalogAsync();
            ToastOverlay.push("API FabiClient", "Actualizando cosméticos...", p.accent());
        }));

        int bodyY = y + 24;
        int bodyH = h - 24;
        int previewW = Math.min(148, w / 3);
        int listX = x + previewW + 8;
        int listW = w - previewW - 8;

        // Panel izquierdo: vista previa 3D del personaje o estado de armario
        UiGfx.panel(gfx, x, bodyY, previewW, bodyH, p.panelBg(), p.border(), p.pixel());
        gfx.drawString(font, "Vista previa 3D", x + 8, bodyY + 8, p.text(), false);
        if (mc.player != null) {
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                gfx,
                x + 8, bodyY + 22,
                x + previewW - 8, bodyY + bodyH - 36,
                42,
                0.0625f,
                mx, my,
                mc.player
            );
        } else {
            String hint = "Entra en un mundo";
            String hint2 = "para ver tu avatar 3D";
            gfx.drawString(font, hint, x + (previewW - font.width(hint)) / 2, bodyY + bodyH / 2 - 8, p.muted(), false);
            gfx.drawString(font, hint2, x + (previewW - font.width(hint2)) / 2, bodyY + bodyH / 2 + 4, p.muted(), false);
        }

        if (st.slot != CosmeticSlot.EMOTE) {
            int clearY = bodyY + bodyH - 26;
            UiGfx.button(gfx, font, x + 8, clearY, previewW - 16, 18, "Quitar " + st.slot.label(),
                UiGfx.hit(mx, my, x + 8, clearY, previewW - 16, 18), false, p);
            hits.add(new HitBox(x + 8, clearY, previewW - 16, 18, () -> {
                FabiClientMod.cosmetics().unequipSlot(st.slot);
                UiAudio.toggle(false);
            }));
        }

        // Panel derecho: Emotes o Cosméticos
        UiGfx.panel(gfx, listX, bodyY, listW, bodyH, p.panelBg(), p.border(), p.pixel());
        if (st.slot == CosmeticSlot.EMOTE) {
            renderEmoteManager(gfx, font, p, listX + 8, bodyY + 8, listW - 16, bodyH - 16, mx, my, st, hits);
            return;
        }

        List<CosmeticItem> items = FabiClientMod.cosmetics().catalogBySlot(st.slot);
        if (items.isEmpty()) {
            String empty1 = FabiClientMod.cosmetics().isCatalogLoaded()
                ? "No hay cosméticos en esta categoría."
                : "Cargando catálogo desde api.fabiapps.us.ci...";
            gfx.drawString(font, empty1, listX + 12, bodyY + 18, p.muted(), false);
            return;
        }

        int cols = Math.max(2, listW / 128);
        int gap = 6;
        int cardW = (listW - 16 - (cols - 1) * gap) / cols;
        int cardH = 44;
        gfx.enableScissor(listX + 4, bodyY + 6, listX + listW - 4, bodyY + bodyH - 6);
        for (int i = 0; i < items.size(); i++) {
            CosmeticItem item = items.get(i);
            int col = i % cols;
            int row = i / cols;
            int cx = listX + 8 + col * (cardW + gap);
            int cy = bodyY + 8 + row * (cardH + gap) - st.scroll;
            if (cy + cardH < bodyY || cy > bodyY + bodyH) continue;

            boolean worn = FabiClientMod.cosmetics().isWorn(item.id);
            boolean hover = UiGfx.hit(mx, my, cx, cy, cardW, cardH);
            UiGfx.panel(gfx, cx, cy, cardW, cardH,
                worn ? p.accentLo() : (hover ? p.cardHover() : p.cardBg()),
                worn ? p.accent() : p.border(), p.pixel());
            gfx.drawString(font, UiGfx.fitText(font, item.name, cardW - 12), cx + 6, cy + 7, p.text(), false);
            String sub = (item.local ? "Local" : item.rarity) + (worn ? " · Puesto" : "");
            gfx.drawString(font, UiGfx.fitText(font, sub, cardW - 12), cx + 6, cy + 22, worn ? p.accentHi() : p.muted(), false);
            hits.add(new HitBox(cx, cy, cardW, cardH, () -> {
                FabiClientMod.cosmetics().equip(item);
                UiAudio.toggle(!worn);
            }));
        }
        gfx.disableScissor();
    }

    private static void renderEmoteManager(GuiGraphics gfx, Font font, ThemeManager.Palette p,
                                           int x, int y, int w, int h, int mx, int my,
                                           CosmeticsState st, List<HitBox> hits) {
        gfx.drawString(font, "Rueda de Emotes (8 ranuras · Tecla G) — Elige una ranura:", x, y, p.text(), false);
        List<String> wheel = FabiClientMod.config().emoteWheel();
        int sw = (w - 3 * 4) / 4;
        for (int i = 0; i < 8; i++) {
            int col = i % 4;
            int row = i / 4;
            int sx = x + col * (sw + 4);
            int sy = y + 14 + row * 22;
            String eid = i < wheel.size() ? wheel.get(i) : "";
            EmoteManager.EmoteDef def = eid.isEmpty() ? null : FabiClientMod.emotes().get(eid);
            String lbl = (i + 1) + ": " + (def != null ? def.name() : (eid.isEmpty() ? "Vacío" : eid));
            boolean active = st.emoteWheelTarget == i;
            UiGfx.button(gfx, font, sx, sy, sw, 18, lbl, UiGfx.hit(mx, my, sx, sy, sw, 18), active, p);
            final int slotIdx = i;
            hits.add(new HitBox(sx, sy, sw, 18, () -> {
                st.emoteWheelTarget = slotIdx;
                UiAudio.click();
            }));
        }

        int listY = y + 66;
        gfx.drawString(font, "Emotes disponibles (clic para reproducir y asignar a ranura " + (st.emoteWheelTarget + 1) + "):",
            x, listY, p.muted(), false);
        List<EmoteManager.EmoteDef> all = FabiClientMod.emotes().all();
        int cy = listY + 14;
        for (EmoteManager.EmoteDef def : all) {
            if (cy + 22 > y + h) break;
            boolean hover = UiGfx.hit(mx, my, x, cy, w, 20);
            UiGfx.panel(gfx, x, cy, w, 20, hover ? p.cardHover() : p.cardBg(), p.border(), p.pixel());
            gfx.drawString(font, def.name(), x + 8, cy + 6, p.text(), false);
            String tag = def.loop() ? "Bucle" : String.format("%.1fs", def.durationSec());
            gfx.drawString(font, tag, x + w - font.width(tag) - 8, cy + 6, p.accent(), false);
            hits.add(new HitBox(x, cy, w, 20, () -> {
                FabiClientMod.emotes().assignWheelSlot(st.emoteWheelTarget, def.id());
                FabiClientMod.emotes().trigger(def.id());
            }));
            cy += 24;
        }
    }

    // ======================== WAYPOINTS ========================
    static final class WaypointsState {
        String selectedScope;
        int scroll = 0;
    }

    static void renderWaypoints(GuiGraphics gfx, Minecraft mc, Font font, ThemeManager.Palette p,
                                int x, int y, int w, int h, int mx, int my,
                                WaypointsState st, List<HitBox> hits) {
        WaypointManager mgr = FabiClientMod.waypoints();
        String currentScope = mgr.currentScope(mc);
        List<String> scopes = new ArrayList<>(mgr.scopes());
        if (currentScope != null && !scopes.contains(currentScope)) {
            scopes.add(0, currentScope);
        }
        if (st.selectedScope == null || !scopes.contains(st.selectedScope)) {
            st.selectedScope = currentScope != null ? currentScope : (scopes.isEmpty() ? null : scopes.get(0));
        }

        int sideW = Math.min(150, w / 3);
        UiGfx.panel(gfx, x, y, sideW, h, p.panelBg(), p.border(), p.pixel());
        gfx.drawString(font, "Mundos / Servidores", x + 8, y + 8, p.text(), false);

        int sy = y + 24;
        for (String sc : scopes) {
            if (sy + 20 > y + h - 28) break;
            boolean sel = sc.equals(st.selectedScope);
            String label = sc.replace("local:", "").replace("server:", "");
            UiGfx.button(gfx, font, x + 6, sy, sideW - 12, 18, label, UiGfx.hit(mx, my, x + 6, sy, sideW - 12, 18), sel, p);
            hits.add(new HitBox(x + 6, sy, sideW - 12, 18, () -> {
                st.selectedScope = sc;
                st.scroll = 0;
                UiAudio.click();
            }));
            sy += 22;
        }

        if (mc.player != null) {
            int addY = y + h - 26;
            UiGfx.button(gfx, font, x + 6, addY, sideW - 12, 20, "+ Crear aquí",
                UiGfx.hit(mx, my, x + 6, addY, sideW - 12, 20), true, p);
            hits.add(new HitBox(x + 6, addY, sideW - 12, 20, () -> {
                UiAudio.click();
                mc.setScreen(new QuickWaypointScreen());
            }));
        }

        int mainX = x + sideW + 8;
        int mainW = w - sideW - 8;
        UiGfx.panel(gfx, mainX, y, mainW, h, p.panelBg(), p.border(), p.pixel());

        List<Waypoint> list = mgr.list(st.selectedScope);
        if (list.isEmpty()) {
            String msg = mc.level == null
                ? "Entra en un mundo o servidor para gestionar marcadores."
                : "Sin marcadores aquí. Pulsa '+ Crear aquí' o la tecla B.";
            gfx.drawString(font, UiGfx.fitText(font, msg, mainW - 20), mainX + 12, y + 16, p.muted(), false);
            return;
        }

        int ry = y + 8 - st.scroll;
        gfx.enableScissor(mainX + 4, y + 4, mainX + mainW - 4, y + h - 4);
        for (Waypoint wp : list) {
            if (ry + 36 >= y && ry <= y + h) {
                UiGfx.panel(gfx, mainX + 8, ry, mainW - 16, 34, p.cardBg(), p.border(), p.pixel());
                gfx.fill(mainX + 12, ry + 6, mainX + 18, ry + 28, wp.color);
                gfx.drawString(font, UiGfx.fitText(font, wp.name, mainW - 160), mainX + 24, ry + 6, p.text(), false);

                String coords = Math.round(wp.x) + ", " + Math.round(wp.y) + ", " + Math.round(wp.z);
                if (mc.player != null) {
                    coords += " · " + Math.round(wp.distanceTo(mc.player.getX(), mc.player.getY(), mc.player.getZ())) + "m";
                }
                gfx.drawString(font, coords, mainX + 24, ry + 19, p.muted(), false);

                int delX = mainX + mainW - 34;
                UiGfx.button(gfx, font, delX, ry + 7, 20, 20, "X", UiGfx.hit(mx, my, delX, ry + 7, 20, 20), false, p);
                hits.add(new HitBox(delX, ry + 7, 20, 20, () -> {
                    mgr.remove(wp.id);
                    UiAudio.toggle(false);
                }));

                int visX = delX - 54;
                UiGfx.button(gfx, font, visX, ry + 7, 50, 20, wp.visible ? "Visible" : "Oculto",
                    UiGfx.hit(mx, my, visX, ry + 7, 50, 20), wp.visible, p);
                hits.add(new HitBox(visX, ry + 7, 50, 20, () -> {
                    mgr.toggleVisible(wp.id);
                    UiAudio.toggle(!wp.visible);
                }));

                int colX = visX - 24;
                UiGfx.button(gfx, font, colX, ry + 7, 20, 20, "●", UiGfx.hit(mx, my, colX, ry + 7, 20, 20), false, p);
                hits.add(new HitBox(colX, ry + 7, 20, 20, () -> {
                    int nextIdx = 0;
                    for (int ci = 0; ci < WaypointManager.PALETTE.length; ci++) {
                        if (WaypointManager.PALETTE[ci] == wp.color) {
                            nextIdx = (ci + 1) % WaypointManager.PALETTE.length;
                            break;
                        }
                    }
                    mgr.setColor(wp.id, WaypointManager.PALETTE[nextIdx]);
                    UiAudio.click();
                }));
            }
            ry += 38;
        }
        gfx.disableScissor();
    }

    // ======================== REPLAY / REWIND ========================
    static void renderRewind(GuiGraphics gfx, Minecraft mc, Font font, ThemeManager.Palette p,
                             int x, int y, int w, int h, int mx, int my, List<HitBox> hits) {
        RewindManager rw = FabiClientMod.rewind();
        boolean rec = rw.isRecording();

        // Cabecera de grabación
        UiGfx.panel(gfx, x, y, w, 30, p.panelBg(), p.border(), p.pixel());
        String status = rec ? "● GRABANDO SESIÓN EN VIVO" : "Grabación en espera";
        gfx.drawString(font, status, x + 10, y + 11, rec ? 0xFFFF5A5A : p.text(), false);

        int recBtnX = x + w - 190;
        UiGfx.button(gfx, font, recBtnX, y + 5, 90, 20, rec ? "Detener y Guardar" : "Iniciar Grabación",
            UiGfx.hit(mx, my, recBtnX, y + 5, 90, 20), rec, p);
        hits.add(new HitBox(recBtnX, y + 5, 90, 20, () -> {
            rw.toggleRecording(mc);
            UiAudio.toggle(!rec);
        }));

        int saveX = x + w - 94;
        UiGfx.button(gfx, font, saveX, y + 5, 86, 20, "Guardar Clip",
            UiGfx.hit(mx, my, saveX, y + 5, 86, 20), false, p);
        hits.add(new HitBox(saveX, y + 5, 86, 20, () -> {
            rw.saveCurrentClip(mc, null);
            UiAudio.click();
        }));

        int bodyY = y + 36;
        int bodyH = h - 36;
        int listW = Math.min(220, w / 2 - 4);
        int viewerX = x + listW + 8;
        int viewerW = w - listW - 8;

        // Lista de clips reales en disco
        UiGfx.panel(gfx, x, bodyY, listW, bodyH, p.panelBg(), p.border(), p.pixel());
        gfx.drawString(font, "Clips guardados", x + 8, bodyY + 8, p.text(), false);
        List<RewindManager.ClipSummary> clips = rw.listClips();
        if (clips.isEmpty()) {
            gfx.drawString(font, "Sin clips aún.", x + 8, bodyY + 24, p.muted(), false);
        } else {
            int cy = bodyY + 24;
            for (RewindManager.ClipSummary c : clips) {
                if (cy + 30 > bodyY + bodyH) break;
                boolean hover = UiGfx.hit(mx, my, x + 6, cy, listW - 36, 26);
                UiGfx.panel(gfx, x + 6, cy, listW - 36, 26, hover ? p.cardHover() : p.cardBg(), p.border(), p.pixel());
                gfx.drawString(font, UiGfx.fitText(font, c.name(), listW - 46), x + 12, cy + 4, p.text(), false);
                String meta = String.format("%.1fs · %d frames", c.durationMs() / 1000f, c.frameCount());
                gfx.drawString(font, meta, x + 12, cy + 15, p.muted(), false);
                hits.add(new HitBox(x + 6, cy, listW - 36, 26, () -> {
                    rw.openPlayback(c.file());
                    UiAudio.click();
                }));

                int dx = x + listW - 26;
                UiGfx.button(gfx, font, dx, cy + 3, 20, 20, "X", UiGfx.hit(mx, my, dx, cy + 3, 20, 20), false, p);
                hits.add(new HitBox(dx, cy + 3, 20, 20, () -> {
                    rw.deleteClip(c.file());
                    UiAudio.toggle(false);
                }));
                cy += 30;
            }
        }

        // Visor de reproducción con línea de tiempo
        UiGfx.panel(gfx, viewerX, bodyY, viewerW, bodyH, p.panelBg(), p.border(), p.pixel());
        RewindClip active = rw.activePlayback();
        if (active == null || active.frames.isEmpty()) {
            String empty = "Selecciona un clip para abrir el visor Rewind.";
            gfx.drawString(font, UiGfx.fitText(font, empty, viewerW - 20), viewerX + 12, bodyY + bodyH / 2 - 4, p.muted(), false);
            return;
        }

        int idx = Math.max(0, Math.min(active.frames.size() - 1, rw.playbackIndex()));
        RewindClip.Frame f = active.frames.get(idx);
        gfx.drawString(font, active.name, viewerX + 10, bodyY + 8, p.accent(), true);
        gfx.drawString(font, String.format("Pos: %.1f, %.1f, %.1f  |  HP: %.1f", f.x, f.y, f.z, f.health),
            viewerX + 10, bodyY + 24, p.text(), false);
        gfx.drawString(font, String.format("Yaw: %.1f°  Pitch: %.1f°  Entidades cercanas: %d", f.yaw, f.pitch, f.nearby.size()),
            viewerX + 10, bodyY + 36, p.muted(), false);

        // Mini radar espacial del fotograma actual
        int radarSize = Math.min(110, bodyH - 94);
        if (radarSize >= 40) {
            int rx = viewerX + (viewerW - radarSize) / 2;
            int ry = bodyY + 50;
            UiGfx.panel(gfx, rx, ry, radarSize, radarSize, 0xFF0E1117, p.border(), p.pixel());
            int rcx = rx + radarSize / 2;
            int rcy = ry + radarSize / 2;
            gfx.fill(rcx - 2, rcy - 2, rcx + 2, rcy + 2, p.accent());
            for (RewindClip.EntitySample es : f.nearby) {
                int ex = rcx + (int) Math.round((es.x - f.x) * (radarSize / 48.0));
                int ey = rcy + (int) Math.round((es.z - f.z) * (radarSize / 48.0));
                if (ex > rx + 2 && ex < rx + radarSize - 2 && ey > ry + 2 && ey < ry + radarSize - 2) {
                    gfx.fill(ex - 1, ey - 1, ex + 2, ey + 2, 0xFFFF7A45);
                }
            }
        }

        // Línea de tiempo + controles
        int barX = viewerX + 10;
        int barW = viewerW - 20;
        int barY = bodyY + bodyH - 42;
        UiGfx.panel(gfx, barX, barY, barW, 8, 0xFF1F242D, p.border(), true);
        float progress = active.frames.size() <= 1 ? 1f : (float) idx / (active.frames.size() - 1);
        gfx.fill(barX + 1, barY + 1, barX + 1 + Math.round((barW - 2) * progress), barY + 7, p.accent());
        hits.add(new HitBox(barX, barY - 4, barW, 16, () -> {
            double k = Math.max(0.0, Math.min(1.0, (mx - barX) / (double) Math.max(1, barW)));
            rw.setPlaybackIndex((int) Math.round(k * (active.frames.size() - 1)));
        }));

        int ctrlY = bodyY + bodyH - 26;
        UiGfx.button(gfx, font, barX, ctrlY, 72, 18, rw.isPlaybackPlaying() ? "Pausar" : "Reproducir",
            UiGfx.hit(mx, my, barX, ctrlY, 72, 18), true, p);
        hits.add(new HitBox(barX, ctrlY, 72, 18, () -> {
            rw.togglePlaybackPause();
            UiAudio.click();
        }));

        UiGfx.button(gfx, font, barX + 78, ctrlY, 54, 18, rw.playbackSpeed() + "x",
            UiGfx.hit(mx, my, barX + 78, ctrlY, 54, 18), false, p);
        hits.add(new HitBox(barX + 78, ctrlY, 54, 18, () -> {
            rw.cyclePlaybackSpeed();
            UiAudio.click();
        }));

        String frameLbl = String.format("%.1fs / %.1fs", f.tMs / 1000f, active.durationMs / 1000f);
        gfx.drawString(font, frameLbl, barX + barW - font.width(frameLbl), ctrlY + 5, p.muted(), false);
    }

    // ======================== AJUSTES GLOBALES ========================
    static final class SettingsState {
        String capturingGlobalKey = null;
        int scroll = 0;
    }

    static void renderSettings(GuiGraphics gfx, Minecraft mc, Font font, ThemeManager.Palette p,
                               int x, int y, int w, int h, int mx, int my,
                               SettingsState st, List<HitBox> hits) {
        FabiConfig cfg = FabiClientMod.config();
        int colW = (w - 10) / 2;
        int leftX = x;
        int rightX = x + colW + 10;

        // Columna izquierda: Apariencia y Menús
        UiGfx.panel(gfx, leftX, y, colW, h, p.panelBg(), p.border(), p.pixel());
        int ly = y + 10;
        gfx.drawString(font, "Apariencia e Interfaz", leftX + 10, ly, p.accent(), true);
        ly += 16;

        // Tema Moderno vs Pixel
        gfx.drawString(font, "Estilo visual", leftX + 10, ly + 4, p.text(), false);
        UiGfx.button(gfx, font, leftX + colW - 144, ly, 66, 18, "Moderno",
            UiGfx.hit(mx, my, leftX + colW - 144, ly, 66, 18), "modern".equals(cfg.themeId()), p);
        hits.add(new HitBox(leftX + colW - 144, ly, 66, 18, () -> {
            cfg.themeId("modern");
            FabiClientMod.saveConfig();
            UiAudio.click();
        }));
        UiGfx.button(gfx, font, leftX + colW - 74, ly, 64, 18, "Pixel",
            UiGfx.hit(mx, my, leftX + colW - 74, ly, 64, 18), "pixel".equals(cfg.themeId()), p);
        hits.add(new HitBox(leftX + colW - 74, ly, 64, 18, () -> {
            cfg.themeId("pixel");
            FabiClientMod.saveConfig();
            UiAudio.click();
        }));
        ly += 24;

        // 8 acentos de color
        gfx.drawString(font, "Color acento", leftX + 10, ly + 4, p.text(), false);
        int ax = leftX + colW - 8 * 18 - 8;
        for (int col : ThemeManager.ACCENTS) {
            boolean sel = (cfg.accentColor() & 0xFFFFFF) == (col & 0xFFFFFF);
            if (sel) UiGfx.borderRect(gfx, ax - 2, ly + 1, 16, 16, 0xFFFFFFFF);
            gfx.fill(ax, ly + 3, ax + 12, ly + 15, col);
            hits.add(new HitBox(ax, ly + 2, 14, 14, () -> {
                cfg.accentColor(col);
                FabiClientMod.saveConfig();
                UiAudio.click();
            }));
            ax += 18;
        }
        ly += 24;

        ly = settingToggle(gfx, font, p, leftX + 10, ly, colW - 20, mx, my, hits,
            "Menú Principal personalizado", cfg.customMainMenu(), () -> cfg.customMainMenu(!cfg.customMainMenu()));
        ly = settingToggle(gfx, font, p, leftX + 10, ly, colW - 20, mx, my, hits,
            "Menú de Pausa personalizado", cfg.customPauseMenu(), () -> cfg.customPauseMenu(!cfg.customPauseMenu()));
        ly = settingToggle(gfx, font, p, leftX + 10, ly, colW - 20, mx, my, hits,
            "Desenfoque (Blur) en menús", cfg.menuBlur(), () -> cfg.menuBlur(!cfg.menuBlur()));
        ly = settingToggle(gfx, font, p, leftX + 10, ly, colW - 20, mx, my, hits,
            "Tarjeta de cuenta en menú", cfg.menuCardShown(), () -> cfg.menuCardShown(!cfg.menuCardShown()));
        ly = settingToggle(gfx, font, p, leftX + 10, ly, colW - 20, mx, my, hits,
            "Sonidos de interfaz", cfg.soundsEnabled(), () -> cfg.soundsEnabled(!cfg.soundsEnabled()));
        ly = settingToggle(gfx, font, p, leftX + 10, ly, colW - 20, mx, my, hits,
            "Ocultar HUD al abrir F3", cfg.hideInF3(), () -> cfg.hideInF3(!cfg.hideInF3()));

        // Modo nieve
        gfx.drawString(font, "Nieve en menú", leftX + 10, ly + 4, p.text(), false);
        UiGfx.button(gfx, font, leftX + colW - 88, ly, 78, 18, cfg.menuSnow(),
            UiGfx.hit(mx, my, leftX + colW - 88, ly, 78, 18), false, p);
        hits.add(new HitBox(leftX + colW - 88, ly, 78, 18, () -> {
            String cur = cfg.menuSnow();
            cfg.menuSnow("DECEMBER".equals(cur) ? "ALWAYS" : ("ALWAYS".equals(cur) ? "NEVER" : "DECEMBER"));
            FabiClientMod.saveConfig();
            UiAudio.click();
        }));

        // Columna derecha: Cosméticos, API y Teclas rápidas
        UiGfx.panel(gfx, rightX, y, colW, h, p.panelBg(), p.border(), p.pixel());
        int ry = y + 10;
        gfx.drawString(font, "Skins, Capas, Cosméticos y Teclas", rightX + 10, ry, p.accent(), true);
        ry += 16;

        ry = settingToggle(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits,
            "Skins de FabiClient API", cfg.skinsEnabled(), () -> cfg.skinsEnabled(!cfg.skinsEnabled()));
        ry = settingToggle(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits,
            "Capas personalizadas", cfg.capesEnabled(), () -> cfg.capesEnabled(!cfg.capesEnabled()));
        ry = settingToggle(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits,
            "Cosméticos 3D en jugadores", cfg.cosmeticsEnabled(), () -> cfg.cosmeticsEnabled(!cfg.cosmeticsEnabled()));
        ry = settingToggle(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits,
            "Mostrar mis cosméticos", cfg.ownCosmeticsVisible(), () -> cfg.ownCosmeticsVisible(!cfg.ownCosmeticsVisible()));
        ry = settingToggle(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits,
            "Ocultar cosméticos en combate", cfg.hideCosmeticsInCombat(), () -> cfg.hideCosmeticsInCombat(!cfg.hideCosmeticsInCombat()));

        ry += 6;
        gfx.drawString(font, "Atajos de teclado globales", rightX + 10, ry, p.accent(), true);
        ry += 15;
        ry = keyRow(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits, st, "menu", "Menú FabiClient", cfg.menuKey());
        ry = keyRow(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits, st, "quick", "Panel Rápido (rueda)", cfg.quickPanelKey());
        ry = keyRow(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits, st, "waypoint", "Crear Waypoint", cfg.waypointKey());
        ry = keyRow(gfx, font, p, rightX + 10, ry, colW - 20, mx, my, hits, st, "emote", "Rueda de Emotes", cfg.emoteWheelKey());
    }

    private static int settingToggle(GuiGraphics gfx, Font font, ThemeManager.Palette p,
                                     int x, int y, int w, int mx, int my, List<HitBox> hits,
                                     String label, boolean value, Runnable toggle) {
        gfx.drawString(font, UiGfx.fitText(font, label, w - 42), x, y + 4, p.text(), false);
        int sx = x + w - 30;
        UiGfx.toggleSwitch(gfx, sx, y + 1, 28, 14, value, UiGfx.hit(mx, my, sx, y + 1, 28, 14), p);
        hits.add(new HitBox(x, y, w, 18, () -> {
            toggle.run();
            FabiClientMod.saveConfig();
            UiAudio.toggle(!value);
        }));
        return y + 20;
    }

    private static int keyRow(GuiGraphics gfx, Font font, ThemeManager.Palette p,
                              int x, int y, int w, int mx, int my, List<HitBox> hits,
                              SettingsState st, String id, String label, int keyCode) {
        gfx.drawString(font, label, x, y + 4, p.text(), false);
        boolean cap = id.equals(st.capturingGlobalKey);
        String name = cap ? "[Pulsa tecla]" : keyName(keyCode);
        int bx = x + w - 82;
        UiGfx.button(gfx, font, bx, y, 82, 16, name, UiGfx.hit(mx, my, bx, y, 82, 16), cap, p);
        hits.add(new HitBox(bx, y, 82, 16, () -> {
            st.capturingGlobalKey = id;
            UiAudio.click();
        }));
        return y + 20;
    }

    static String keyName(int key) {
        if (key <= 0) return "Sin tecla";
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) return "R-SHIFT";
        if (key == GLFW.GLFW_KEY_LEFT_ALT) return "L-ALT";
        return InputConstants.Type.KEYSYM.getOrCreate(key).getDisplayName().getString().toUpperCase();
    }
}
