/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.modules.veloapi.Module;
import com.fabiclient.mod.modules.veloapi.ModuleRegistry;
import com.fabiclient.mod.ui.velo.compat.FabiModulesBridge;
import com.fabiclient.mod.ui.velo.title.MenuKit;
import com.fabiclient.mod.ui.velo.util.TypingClaim;
import com.fabiclient.mod.ui.velo.util.VeloProfileManager;
import com.fabiclient.mod.ui.velo.util.VeloProfileStore;
import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** Real multi-profile manager backed by JSON snapshots in config/fabiclient/profiles/. */
public final class ProfileScreen extends Screen {

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private static final int WIN_W = 420;
    private static final int WIN_H = 340;
    private static final int ROW_H = 34;
    private static final int ROW_GAP = 6;
    private static final int MAX_NAME_LEN = 28;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final StringBuilder newName = new StringBuilder();
    private List<String> profiles = List.of();
    private boolean inputFocused;
    private String statusMessage;
    private boolean statusIsError;
    private int scroll;
    private int maxScroll;

    public ProfileScreen(Screen parent) {
        super(Component.literal("Perfiles"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        TypingClaim.set(this, true);
        reload();
    }

    @Override
    public void removed() {
        TypingClaim.set(this, false);
        super.removed();
    }

    private void reload() {
        profiles = VeloProfileManager.listProfileNames();
    }

    private void switchTo(String name) {
        String active = VeloProfileManager.activeName();
        if (name.equals(active)) {
            return;
        }
        VeloProfileStore.saveActive();
        var loaded = VeloProfileManager.loadByName(name);
        if (loaded.isPresent()) {
            VeloProfileStore.applyToLive(loaded.get());
            VeloProfileManager.setActiveName(name);
            refreshHudAdapters();
            statusMessage = "Perfil activo: " + name;
            statusIsError = false;
        } else {
            // El perfil aún no tenía archivo propio: guardamos el estado actual bajo ese nombre.
            VeloProfileManager.setActiveName(name);
            VeloProfileStore.saveActive();
            statusMessage = "Perfil activado: " + name;
            statusIsError = false;
        }
        reload();
    }

    private void createNew() {
        String clean = newName.toString().trim();
        if (clean.isEmpty()) {
            statusMessage = "Escribe un nombre para el perfil.";
            statusIsError = true;
            inputFocused = true;
            return;
        }
        if (VeloProfileManager.createProfile(clean)) {
            newName.setLength(0);
            inputFocused = false;
            statusMessage = "Perfil creado y activado: " + clean;
            statusIsError = false;
            reload();
        } else {
            statusMessage = "Ya existe un perfil con ese nombre.";
            statusIsError = true;
        }
    }

    private void delete(String name) {
        if (VeloProfileManager.deleteProfile(name)) {
            statusMessage = "Perfil eliminado: " + name;
            statusIsError = false;
            reload();
        } else {
            statusMessage = "No puedes eliminar el perfil activo ni el único perfil.";
            statusIsError = true;
        }
    }

    private static void refreshHudAdapters() {
        for (Module m : ModuleRegistry.all()) {
            if (m instanceof FabiModulesBridge.HudAdapter ha) {
                ha.refreshFromFabi();
            }
        }
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx, mouseX, mouseY, delta);
        hits.clear();

        int wx = (this.width - WIN_W) / 2;
        int wy = (this.height - WIN_H) / 2;
        int accent = MenuKit.accent();

        // Fondo sutil detrás de la ventana
        gfx.fill(0, 0, this.width, this.height, 0x66000000);

        VeloDraw.shadow(gfx, wx, wy, WIN_W, WIN_H, VeloStyle.RADIUS_WINDOW, 18, 6, 0x80000000);
        VeloDraw.fillRounded(gfx, wx, wy, WIN_W, WIN_H, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(gfx, wx, wy, WIN_W, WIN_H, VeloStyle.RADIUS_WINDOW, 1f, VeloStyle.border());

        // Encabezado
        int pad = 16;
        MenuKit.icon(gfx, "profiles", wx + pad, wy + 15, 14, accent);
        MenuKit.text(gfx, this.font, MenuKit.uiBold("Perfiles"), wx + pad + 20, wy + 17, MenuKit.TEXT);
        MenuKit.text(gfx, this.font, MenuKit.small("Guarda y cambia configuraciones de módulos"), wx + pad + 20, wy + 29, MenuKit.TEXT_2);

        // Botón cerrar
        int closeSize = 22;
        int closeX = wx + WIN_W - pad - closeSize;
        int closeY = wy + 14;
        boolean closeHover = MenuKit.inside(mouseX, mouseY, closeX, closeY, closeSize, closeSize);
        VeloDraw.fillRounded(gfx, closeX, closeY, closeSize, closeSize, 6, closeHover ? 0x28FFFFFF : 0x12FFFFFF);
        MenuKit.icon(gfx, "close", closeX + 6, closeY + 6, 10, closeHover ? MenuKit.TEXT : MenuKit.TEXT_2);
        hits.add(new Hit(closeX, closeY, closeSize, closeSize, this::onClose));

        gfx.fill(wx + pad, wy + 46, wx + WIN_W - pad, wy + 47, 0x18FFFFFF);

        // Lista de perfiles
        int listX = wx + pad;
        int listW = WIN_W - pad * 2;
        int listTop = wy + 56;
        int footerTop = wy + WIN_H - 76;
        int listH = Math.max(40, footerTop - listTop - 8);

        int totalH = Math.max(0, profiles.size() * (ROW_H + ROW_GAP) - ROW_GAP);
        maxScroll = Math.max(0, totalH - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        String active = VeloProfileManager.activeName();
        boolean canDeleteAny = profiles.size() > 1;

        gfx.enableScissor(listX, listTop, listX + listW, listTop + listH);
        int ry = listTop - scroll;
        for (String name : profiles) {
            if (ry + ROW_H >= listTop && ry <= listTop + listH) {
                boolean isActive = name.equals(active);
                boolean hover = MenuKit.inside(mouseX, mouseY, listX, ry, listW, ROW_H);
                int bg = isActive ? 0x24FFFFFF : (hover ? 0x1CFFFFFF : 0x10FFFFFF);
                int border = isActive ? accent : (hover ? 0x36FFFFFF : 0x16FFFFFF);
                VeloDraw.fillRounded(gfx, listX, ry, listW, ROW_H, 8, bg);
                VeloDraw.strokeRounded(gfx, listX, ry, listW, ROW_H, 8, isActive ? 1.2f : 1f, border);

                int iconBg = isActive ? accent : 0x1EFFFFFF;
                VeloDraw.fillRounded(gfx, listX + 7, ry + 7, 20, 20, 6, iconBg);
                MenuKit.icon(gfx, isActive ? "d_check" : "d_idcard", listX + 12, ry + 12, 10,
                        isActive ? MenuKit.onAccent() : MenuKit.TEXT_2);

                int reserve = isActive ? 68 : (canDeleteAny ? 88 : 58);
                Component nameText = MenuKit.fit(this.font, MenuKit.uiBold(name), Math.max(40, listW - 36 - reserve));
                MenuKit.text(gfx, this.font, nameText, listX + 35, ry + 12, MenuKit.TEXT);

                if (isActive) {
                    Component badge = MenuKit.mono("ACTIVO");
                    int bw = MenuKit.width(this.font, badge) + 12;
                    int bx = listX + listW - bw - 8;
                    int by = ry + (ROW_H - 16) / 2;
                    VeloDraw.fillRounded(gfx, bx, by, bw, 16, 6, accent);
                    MenuKit.text(gfx, this.font, badge, bx + 6, by + 4, MenuKit.onAccent());
                } else {
                    int rightEdge = listX + listW - 8;
                    if (canDeleteAny) {
                        int delSize = 20;
                        int delX = rightEdge - delSize;
                        int delY = ry + (ROW_H - delSize) / 2;
                        boolean delHover = MenuKit.inside(mouseX, mouseY, delX, delY, delSize, delSize);
                        VeloDraw.fillRounded(gfx, delX, delY, delSize, delSize, 6, delHover ? 0x55FF4A5E : 0x16FFFFFF);
                        MenuKit.icon(gfx, "trash", delX + 5, delY + 5, 10, delHover ? 0xFFFFFFFF : MenuKit.TEXT_2);
                        String target = name;
                        if (MenuKit.inside(mouseX, mouseY, listX, listTop, listW, listH)) {
                            hits.add(new Hit(delX, delY, delSize, delSize, () -> delete(target)));
                        }
                        rightEdge = delX - 6;
                    }
                    int useW = 50;
                    int useH = 20;
                    int useX = rightEdge - useW;
                    int useY = ry + (ROW_H - useH) / 2;
                    boolean useHover = MenuKit.inside(mouseX, mouseY, useX, useY, useW, useH);
                    VeloDraw.fillRounded(gfx, useX, useY, useW, useH, 6, useHover ? accent : 0x24FFFFFF);
                    Component useLbl = MenuKit.small("Usar");
                    int uw = MenuKit.width(this.font, useLbl);
                    MenuKit.text(gfx, this.font, useLbl, useX + (useW - uw) / 2, useY + 6,
                            useHover ? MenuKit.onAccent() : MenuKit.TEXT);
                    String target = name;
                    if (MenuKit.inside(mouseX, mouseY, listX, listTop, listW, listH)) {
                        hits.add(new Hit(useX, useY, useW, useH, () -> switchTo(target)));
                        hits.add(new Hit(listX, ry, Math.max(1, useX - listX), ROW_H, () -> switchTo(target)));
                    }
                }
            }
            ry += ROW_H + ROW_GAP;
        }
        gfx.disableScissor();

        // Pie: crear nuevo perfil
        gfx.fill(wx + pad, footerTop, wx + WIN_W - pad, footerTop + 1, 0x18FFFFFF);

        int inputY = footerTop + 12;
        int createW = 92;
        int inputW = listW - createW - 8;
        int ctrlH = 26;

        VeloDraw.fillRounded(gfx, listX, inputY, inputW, ctrlH, 7, 0x14FFFFFF);
        VeloDraw.strokeRounded(gfx, listX, inputY, inputW, ctrlH, 7, inputFocused ? 1.2f : 1f,
                inputFocused ? accent : 0x24FFFFFF);
        String display = newName.length() == 0
                ? (inputFocused ? "" : "Nombre del nuevo perfil...")
                : newName.toString();
        boolean blink = inputFocused && (System.currentTimeMillis() / 500L) % 2L == 0L;
        Component inputComp = MenuKit.fit(this.font, MenuKit.ui(display + (blink ? "|" : "")), inputW - 16);
        MenuKit.text(gfx, this.font, inputComp, listX + 9, inputY + 8,
                newName.length() == 0 && !inputFocused ? MenuKit.TEXT_2 : MenuKit.TEXT);
        hits.add(new Hit(listX, inputY, inputW, ctrlH, () -> inputFocused = true));

        int btnX = listX + inputW + 8;
        boolean btnHover = MenuKit.inside(mouseX, mouseY, btnX, inputY, createW, ctrlH);
        VeloDraw.fillRounded(gfx, btnX, inputY, createW, ctrlH, 7, btnHover ? VeloStyle.accentHover() : accent);
        MenuKit.icon(gfx, "d_plus", btnX + 12, inputY + 8, 10, MenuKit.onAccent());
        MenuKit.text(gfx, this.font, MenuKit.uiBold("Crear"), btnX + 28, inputY + 8, MenuKit.onAccent());
        hits.add(new Hit(btnX, inputY, createW, ctrlH, this::createNew));

        // Mensaje de estado o ayuda
        String footMsg = statusMessage != null
                ? statusMessage
                : "Los perfiles se guardan en config/fabiclient/profiles/";
        int footColor = statusMessage != null
                ? (statusIsError ? 0xFFFF6B73 : accent)
                : MenuKit.TEXT_2;
        MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(footMsg), listW),
                listX, inputY + ctrlH + 10, footColor);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
        inputFocused = false;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.contains(mx, my)) {
                h.action().run();
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 24)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if (inputFocused) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                inputFocused = false;
                return true;
            }
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                createNew();
                return true;
            }
            if (key == GLFW.GLFW_KEY_BACKSPACE && newName.length() > 0) {
                newName.setLength(newName.length() - 1);
                return true;
            }
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        if (inputFocused) {
            int cp = event.codepoint();
            if (cp >= 32 && cp != 127 && newName.length() < MAX_NAME_LEN) {
                char c = (char) cp;
                if ("\\/:*?\"<>|".indexOf(c) < 0) {
                    newName.append(c);
                }
            }
            return true;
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
