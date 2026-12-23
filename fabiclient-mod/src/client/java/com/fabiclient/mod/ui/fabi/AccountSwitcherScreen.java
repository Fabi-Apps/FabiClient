package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.AccountBridgeClient;
import com.fabiclient.mod.core.AccountBridgeClient.Account;
import com.fabiclient.mod.ui.fabi.title.MenuInfo;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.widget.FabiAnim;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/**
 * In-game account switcher synced with the FabiClient launcher (replaces the old Friends screen).
 */
public final class AccountSwitcherScreen extends Screen {
    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private static final int ROW_H = 38;
    private static final int ROW_GAP = 6;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private List<Account> accounts = List.of();
    private boolean loading = true;
    private boolean busy;
    private boolean liveBridge;
    private String statusMessage;
    private boolean statusIsError;
    private int scroll;
    private int maxScroll;

    public AccountSwitcherScreen(Screen parent) {
        super(Component.literal(FabiClientMod.lang().trOr("account.title", "Cuentas")));
        this.parent = parent;
    }

    @Override
    protected void init() {
        refresh();
    }

    private void refresh() {
        loading = true;
        statusMessage = null;
        statusIsError = false;
        PlayerHeads.clearFailed();
        AccountBridgeClient.listAccountsAsync().thenAccept(res -> {
            Minecraft mc = this.minecraft != null ? this.minecraft : Minecraft.getInstance();
            mc.execute(() -> {
                this.loading = false;
                this.accounts = res.accounts();
                this.liveBridge = res.liveBridge();
                if (res.sourceError() != null && !res.sourceError().isBlank()) {
                    this.statusMessage = res.sourceError();
                    this.statusIsError = true;
                }
            });
        });
    }

    private void switchTo(Account acc) {
        if (busy || acc == null) return;
        if (acc.current()) {
            statusMessage = "Esta cuenta ya está activa.";
            statusIsError = false;
            return;
        }
        busy = true;
        statusMessage = "Cambiando a " + acc.nick() + "...";
        statusIsError = false;
        AccountBridgeClient.switchAccountLiveAsync(acc).thenAccept(res -> {
            Minecraft mc = this.minecraft != null ? this.minecraft : Minecraft.getInstance();
            mc.execute(() -> {
                this.busy = false;
                this.statusMessage = res.message();
                this.statusIsError = !res.ok();
                if (res.ok()) {
                    List<Account> updated = new ArrayList<>(this.accounts.size());
                    for (Account row : this.accounts) {
                        updated.add(new Account(row.id(), row.nick(), row.kind(), row.uuid(), row.id().equals(acc.id())));
                    }
                    this.accounts = updated;
                }
            });
        });
    }

    private void removeAccount(Account acc) {
        if (busy || acc == null || acc.current()) return;
        busy = true;
        statusMessage = "Eliminando " + acc.nick() + "...";
        statusIsError = false;
        AccountBridgeClient.removeAccountAsync(acc.id()).thenAccept(res -> {
            Minecraft mc = this.minecraft != null ? this.minecraft : Minecraft.getInstance();
            mc.execute(() -> {
                this.busy = false;
                this.statusMessage = res.message();
                this.statusIsError = !res.ok();
                if (res.ok()) {
                    refresh();
                }
            });
        });
    }

    private void addAccount() {
        if (busy) return;
        busy = true;
        AccountBridgeClient.requestAddAccountAsync().thenAccept(res -> {
            Minecraft mc = this.minecraft != null ? this.minecraft : Minecraft.getInstance();
            mc.execute(() -> {
                this.busy = false;
                this.statusMessage = res.message();
                this.statusIsError = !res.ok();
            });
        });
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx, mouseX, mouseY, delta);
        hits.clear();

        int w = Math.min(390, this.width - 36);
        int h = Math.min(310, this.height - 36);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;
        int accent = MenuKit.accent();

        FabiDraw.fillRounded(gfx, x, y, w, h, FabiStyle.RADIUS_WINDOW, FabiStyle.window());
        FabiDraw.strokeRounded(gfx, x, y, w, h, FabiStyle.RADIUS_WINDOW, 1f, FabiStyle.border());

        // Encabezado
        Component title = MenuKit.displaySm(FabiClientMod.lang().trOr("account.title", "Cuentas"));
        MenuKit.text(gfx, this.font, title, x + 16, y + 14, FabiStyle.text());
        String sub = liveBridge ? "Sincronizado con el launcher" : "Solo lectura (abre desde el launcher para cambiar)";
        MenuKit.text(gfx, this.font, MenuKit.small(sub), x + 16, y + 27, liveBridge ? 0xFF3DDC97 : FabiStyle.textMuted());

        // Botones del encabezado: recargar y cerrar
        int closeSize = 20;
        int closeX = x + w - 12 - closeSize;
        int btnY = y + 12;
        boolean closeHover = MenuKit.inside(mouseX, mouseY, closeX, btnY, closeSize, closeSize);
        FabiDraw.fillRounded(gfx, closeX, btnY, closeSize, closeSize, 6, closeHover ? 0x33FFFFFF : 0x18FFFFFF);
        MenuKit.icon(gfx, "close", closeX + 5, btnY + 5, 10, FabiStyle.text());
        hits.add(new Hit(closeX, btnY, closeSize, closeSize, this::onClose));

        int relX = closeX - closeSize - 6;
        boolean relHover = MenuKit.inside(mouseX, mouseY, relX, btnY, closeSize, closeSize);
        FabiDraw.fillRounded(gfx, relX, btnY, closeSize, closeSize, 6, relHover ? 0x33FFFFFF : 0x18FFFFFF);
        MenuKit.icon(gfx, "reload", relX + 5, btnY + 5, 10, FabiStyle.text());
        hits.add(new Hit(relX, btnY, closeSize, closeSize, this::refresh));

        MenuKit.hairline(gfx, x + 14, y + 42, w - 28);

        // Lista de cuentas
        int footerH = 44;
        int statusH = (statusMessage != null && !statusMessage.isBlank()) ? 20 : 0;
        int listX = x + 14;
        int listY = y + 50;
        int listW = w - 28;
        int listH = h - 50 - footerH - statusH - 6;

        int contentH = Math.max(1, accounts.size()) * (ROW_H + ROW_GAP);
        maxScroll = Math.max(0, contentH - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        gfx.enableScissor(listX, listY, listX + listW, listY + listH);
        if (loading) {
            Component loadMsg = MenuKit.ui("Cargando cuentas del launcher...");
            MenuKit.text(gfx, this.font, loadMsg, x + (w - MenuKit.width(this.font, loadMsg)) / 2, listY + listH / 2 - 4, FabiStyle.textMuted());
        } else if (accounts.isEmpty()) {
            String currentNick = MenuInfo.username();
            String currentUuid = MenuInfo.uuid();
            if (currentNick != null && !currentNick.isBlank()) {
                drawAccountRow(gfx, new Account("", currentNick, "offline", currentUuid, true), listX, listY, listW, mouseX, mouseY, accent, false, true);
                Component hint = MenuKit.small("Agrega más cuentas en el launcher para cambiar rápido.");
                MenuKit.text(gfx, this.font, hint, x + (w - MenuKit.width(this.font, hint)) / 2, listY + ROW_H + 14, FabiStyle.textMuted());
            } else {
                Component emptyMsg = MenuKit.ui("No hay cuentas en el launcher todavía.");
                MenuKit.text(gfx, this.font, emptyMsg, x + (w - MenuKit.width(this.font, emptyMsg)) / 2, listY + listH / 2 - 4, FabiStyle.textMuted());
            }
        } else {
            int ry = listY - scroll;
            for (Account acc : accounts) {
                if (ry + ROW_H >= listY && ry <= listY + listH) {
                    drawAccountRow(gfx, acc, listX, ry, listW, mouseX, mouseY, accent, liveBridge, false);
                }
                ry += ROW_H + ROW_GAP;
            }
        }
        gfx.disableScissor();

        if (maxScroll > 0) {
            int track = Math.max(12, listH - 8);
            int thumb = Math.max(18, Math.round(track * (listH / (float) (listH + maxScroll))));
            int ty = listY + 4 + Math.round((track - thumb) * (scroll / (float) maxScroll));
            FabiDraw.fillRounded(gfx, x + w - 7, ty, 3, thumb, 2, 0x45FFFFFF);
        }

        // Mensaje de estado
        if (statusH > 0) {
            Component st = MenuKit.fit(this.font, MenuKit.small(statusMessage), w - 32);
            int color = statusIsError ? MenuKit.RED_TEXT : 0xFF3DDC97;
            MenuKit.text(gfx, this.font, st, x + 16, y + h - footerH - statusH + 2, color);
        }

        // Pie: botón "+ Agregar cuenta"
        MenuKit.hairline(gfx, x + 14, y + h - footerH, w - 28);
        int addH = 26;
        int addY = y + h - footerH + (footerH - addH) / 2;
        int addW = w - 28;
        boolean addHover = !busy && MenuKit.inside(mouseX, mouseY, listX, addY, addW, addH);
        int addBg = busy ? 0x1AFFFFFF : (addHover ? FabiAnim.lerpArgb(accent, 0xFFFFFFFF, 0.14f) : accent);
        int addFg = busy ? FabiStyle.textMuted() : MenuKit.onAccent();
        FabiDraw.fillRounded(gfx, listX, addY, addW, addH, 7, addBg);
        String addAccText = "+ " + FabiClientMod.lang().trOr("account.add", "Añadir cuenta") + " en el launcher";
        Component addLabel = MenuKit.uiBold(liveBridge ? addAccText : "Abrir para gestionar desde el launcher");
        int tw = MenuKit.width(this.font, addLabel);
        MenuKit.text(gfx, this.font, addLabel, listX + (addW - tw) / 2, addY + (addH - MenuKit.H_UI) / 2, addFg);
        if (!busy && liveBridge) {
            hits.add(new Hit(listX, addY, addW, addH, this::addAccount));
        }
    }

    private void drawAccountRow(GuiGraphics gfx, Account acc, int rx, int ry, int rw, int mouseX, int mouseY, int accent, boolean canMutate, boolean sessionOnly) {
        boolean hover = MenuKit.inside(mouseX, mouseY, rx, ry, rw, ROW_H);
        int bg = acc.current() ? 0x24FFFFFF : (hover ? 0x1EFFFFFF : 0x12FFFFFF);
        int border = acc.current() ? accent : (hover ? 0x38FFFFFF : 0x16FFFFFF);
        FabiDraw.fillRounded(gfx, rx, ry, rw, ROW_H, 8, bg);
        FabiDraw.strokeRounded(gfx, rx, ry, rw, ROW_H, 8, acc.current() ? 1.2f : 1f, border);

        // Cabeza del jugador (Supabase, Mojang UUID o Mojang nick)
        int headSize = 24;
        PlayerHeads.draw(gfx, acc.uuid(), acc.nick(), acc.kind(), rx + 7, ry + (ROW_H - headSize) / 2, headSize);

        // Nombre y tipo de cuenta
        int tx = rx + 7 + headSize + 9;
        boolean canSwitchOffline = "offline".equalsIgnoreCase(acc.kind());
        boolean showSwitch = !acc.current() && (canMutate || canSwitchOffline);
        int rightReserve = acc.current() ? 66 : (canMutate ? 84 : (canSwitchOffline ? 60 : 24));
        Component name = MenuKit.fit(this.font, MenuKit.uiBold(acc.nick()), Math.max(40, rw - (tx - rx) - rightReserve));
        MenuKit.text(gfx, this.font, name, tx, ry + 9, MenuKit.TEXT);
        String meta = sessionOnly ? "Sesión actual" : acc.kindLabel();
        MenuKit.text(gfx, this.font, MenuKit.small(meta), tx, ry + 21, MenuKit.TEXT_2);

        if (acc.current()) {
            Component tag = MenuKit.mono("ACTIVA");
            int tw = MenuKit.width(this.font, tag);
            int px = rx + rw - tw - 16;
            int py = ry + (ROW_H - 15) / 2;
            FabiDraw.fillRounded(gfx, px, py, tw + 10, 15, 6, accent);
            MenuKit.text(gfx, this.font, tag, px + 5, py + 4, MenuKit.onAccent());
            return;
        }

        int useRight = rx + rw - 8;
        if (canMutate) {
            int delSize = 20;
            int delX = rx + rw - 8 - delSize;
            int delY = ry + (ROW_H - delSize) / 2;
            boolean delHover = MenuKit.inside(mouseX, mouseY, delX, delY, delSize, delSize);
            FabiDraw.fillRounded(gfx, delX, delY, delSize, delSize, 6, delHover ? 0x55FF4A5E : 0x1AFFFFFF);
            MenuKit.icon(gfx, "trash", delX + 5, delY + 5, 10, delHover ? 0xFFFFFFFF : MenuKit.TEXT_2);
            hits.add(new Hit(delX, delY, delSize, delSize, () -> removeAccount(acc)));
            useRight = delX - 6;
        }

        if (showSwitch) {
            int useW = 46;
            int useH = 20;
            int useX = useRight - useW;
            int useY = ry + (ROW_H - useH) / 2;
            boolean useHover = MenuKit.inside(mouseX, mouseY, useX, useY, useW, useH);
            FabiDraw.fillRounded(gfx, useX, useY, useW, useH, 6, useHover ? accent : 0x26FFFFFF);
            Component useLbl = MenuKit.small("Usar");
            int uw = MenuKit.width(this.font, useLbl);
            MenuKit.text(gfx, this.font, useLbl, useX + (useW - uw) / 2, useY + 6, useHover ? MenuKit.onAccent() : MenuKit.TEXT);
            hits.add(new Hit(useX, useY, useW, useH, () -> switchTo(acc)));
            hits.add(new Hit(rx, ry, Math.max(1, useX - rx), ROW_H, () -> switchTo(acc)));
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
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
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 28)));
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
