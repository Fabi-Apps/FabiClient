/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.fabi;

import com.fabiclient.mod.core.FabiPaths;
import com.fabiclient.mod.ui.fabi.title.LastServer;
import com.fabiclient.mod.ui.fabi.title.MenuKit;
import com.fabiclient.mod.ui.fabi.util.ClientCompat;
import com.fabiclient.mod.ui.ToastOverlay;
import com.fabiclient.mod.ui.fabi.widget.FabiDraw;
import com.fabiclient.mod.ui.fabi.widget.FabiStyle;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Multijugador al estilo Velo: continuar donde estabas, conexión directa y tu
 * propia lista de servidores guardados (servers.json), todo conectando con el
 * mismo mecanismo del launcher ({@code ClientCompat.joinServer}).
 */
public final class FabiMultiplayerScreen extends Screen {

    /** Servidores guardados (config/fabiclient/servers.json). */
    static final class ServerStore {
        static final class Entry {
            String name;
            String address;

            Entry(String name, String address) {
                this.name = name;
                this.address = address;
            }
        }

        final List<Entry> servers = new ArrayList<>();

        private static Path file() {
            return FabiPaths.config().resolve("servers.json");
        }

        static ServerStore load() {
            ServerStore st = new ServerStore();
            try {
                if (Files.exists(file())) {
                    JsonObject o = new Gson().fromJson(Files.readString(file(), StandardCharsets.UTF_8), JsonObject.class);
                    if (o != null && o.has("servers") && o.get("servers").isJsonArray()) {
                        for (var el : o.getAsJsonArray("servers")) {
                            if (!el.isJsonObject()) continue;
                            var e = el.getAsJsonObject();
                            String a = e.has("address") ? e.get("address").getAsString() : "";
                            if (!a.isBlank()) {
                                st.servers.add(new Entry(e.has("name") ? e.get("name").getAsString() : a, a));
                            }
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            return st;
        }

        void save() {
            try {
                JsonObject o = new JsonObject();
                var arr = new com.google.gson.JsonArray();
                for (Entry e : servers) {
                    JsonObject e2 = new JsonObject();
                    e2.addProperty("name", e.name);
                    e2.addProperty("address", e.address);
                    arr.add(e2);
                }
                o.add("servers", arr);
                Files.createDirectories(file().getParent());
                Files.writeString(file(), o.toString(), StandardCharsets.UTF_8);
            } catch (Exception ignored) {
            }
        }
    }

    private static final int ROW_H = 26;

    private record Item(String name, String sub, String kind) {
    }

    private final Screen parent;
    private final ServerStore store = ServerStore.load();
    private EditBox address;
    private final List<Object[]> rowSpots = new ArrayList<>();
    private int scroll;
    private int maxScroll;
    private int listY, listH;

    public FabiMultiplayerScreen(Screen parent) {
        super(Component.literal("Multijugador"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int w = Math.min(420, this.width - 48);
        int x = (this.width - w) / 2;
        address = new EditBox(this.font, x + 2, 0, w - 96, 20, Component.literal("Dirección del servidor"));
        address.setHint(Component.literal("Direccion: 8b8t.org"));
        address.setValue("");
        address.setMaxLength(256);
        addRenderableWidget(address);
        setInitialFocus(address);
    }

    private void connect(String addr) {
        String a = addr == null ? "" : addr.trim();
        if (a.isBlank()) return;
        if (!a.contains(":")) a = a + ":25565";
        ToastOverlay.push("Multijugador", "Conectando a " + a, MenuKit.accent());
        ClientCompat.joinServer(a, a);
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
        MenuKit.icon(gfx, "globe", x + pad, y + pad + 2, 13, MenuKit.accent());
        gfx.drawString(this.font, "Multijugador", x + pad + 20, y + pad, MenuKit.TEXT);
        gfx.drawString(this.font, "Conexión directa y tus servidores guardados", x + pad + 20, y + pad + 11, MenuKit.TEXT_3);

        int close = 22;
        int cx = x + w - pad - close;
        int cy = y + pad - 2;
        boolean ch = mx >= cx && mx < cx + close && my >= cy && my < cy + close;
        FabiDraw.fillRounded(gfx, cx, cy, close, close, 6, ch ? 0x33FFFFFF : 0x14FFFFFF);
        MenuKit.icon(gfx, "close", cx + 5, cy + 5, 12, ch ? 0xFFFFFFFF : 0xFFB8B6BE);
        rowSpots.clear();
        rowSpots.add(new Object[] {"close", new int[] {cx, cy, close, close}});

        // ---- barra de conexión directa ----
        int fw = Math.min(420, w - pad * 2);
        int fx = x + (w - fw) / 2;
        int fy = y + pad + 26;
        if (address != null) {
            address.setX(fx + 2);
            address.setY(fy + 2);
            address.setWidth(fw - 106);
            address.setHeight(22);
        }
        gfx.fill(fx, fy, fx + fw, fy + 26, 0x14FFFFFF);
        FabiDraw.strokeRounded(gfx, fx, fy, fw, 26, 8, 0x2BFFFFFF);

        int bx = fx + fw - 102;
        boolean playHover = mx >= bx && mx < fx + fw && my >= fy + 2 && my < fy + 24;
        FabiDraw.fillRounded(gfx, bx, fy + 2, 98, 22, 7, playHover ? MenuKit.accent() : (MenuKit.accent() & 0xFFFFFF) | 0x88000000);
        Component play = MenuKit.uiBold("Conectar");
        int pw = MenuKit.width(this.font, play);
        gfx.drawString(this.font, play, bx + (98 - pw) / 2, fy + 9, MenuKit.onAccent());
        rowSpots.add(new Object[] {"connect", new int[] {bx, fy + 2, 98, 22}});

        // ---- lista ----
        listY = fy + 34;
        listH = y + h - pad - 12 - listY;
        List<Item> items = new ArrayList<>();
        LastServer.Entry last = LastServer.get();
        if (last != null) {
            items.add(new Item(last.serverName(), last.address(), "continue"));
        }
        if (store.servers.stream().noneMatch(s -> s.address.contains("8b8t"))) {
            items.add(new Item("8b8t", "8b8t.org", "preset"));
        }
        for (ServerStore.Entry s : store.servers) {
            items.add(new Item(s.name, s.address, "saved"));
        }
        int content = items.size() * (ROW_H + 2);
        maxScroll = Math.max(0, content - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        gfx.enableScissor(x + 4, listY, x + w - 4, listY + listH);
        int ry = listY + 4 - scroll;
        int rw = Math.min(420, w - pad * 2);
        int rx = x + (w - rw) / 2;
        for (Item it : items) {
            boolean hover = mx >= rx && mx < rx + rw && my >= ry && my < ry + ROW_H;
            FabiDraw.fillRounded(gfx, rx, ry, rw, ROW_H, 8, hover ? 0x24FFFFFF : 0x14FFFFFF);
            FabiDraw.strokeRounded(gfx, rx, ry, rw, ROW_H, 8, hover ? (MenuKit.accent() & 0xFFFFFF) | 0x66000000 : 0x1FFFFFFF);
            gfx.drawString(this.font, MenuKit.uiBold(it.name()), rx + 10, ry + 5, 0xFFEDE6E6);
            gfx.drawString(this.font, MenuKit.mono(it.sub()), rx + 10, ry + 16, 0xFF8E8384);
            String tag = it.kind().equals("continue") ? "CONTINUAR" : it.kind().equals("preset") ? "PREDETERMINADO" : "JUGAR";
            Component t = MenuKit.mono(tag);
            int tw = MenuKit.width(this.font, t);
            gfx.drawString(this.font, t, rx + rw - tw - 12, ry + 9, hover ? MenuKit.accentText() : 0xFF8E8384);
            if (it.kind().equals("saved")) {
                MenuKit.icon(gfx, "trash", rx + rw - tw - 34, ry + 7, 12, hover ? 0xFFFF8A8A : 0xFF66666E);
            }
            rowSpots.add(new Object[] {it, new int[] {rx, ry, rw, ROW_H, rx + rw - tw - 38}});
            ry += ROW_H + 2;
        }
        gfx.disableScissor();
        if (maxScroll > 0) {
            int track = listH - 8;
            int thumb = Math.max(20, (int) (track * (float) listH / (listH + maxScroll)));
            int ty = listY + 4 + (int) ((track - thumb) * scroll / (float) maxScroll);
            FabiDraw.fillRounded(gfx, x + w - 7, ty, 3, thumb, 2, 0x40FFFFFF);
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
        for (Object[] spot : rowSpots) {
            String kind = (String) spot[0];
            int[] r = (int[]) spot[1];
            if (mx < r[0] || mx >= r[0] + r[2] || my < r[1] || my >= r[1] + r[3]) continue;
            if (kind.equals("close")) {
                onClose();
                return true;
            }
            if (kind.equals("connect")) {
                connect(address != null ? address.getValue() : "");
                return true;
            }
            if (spot[0] instanceof Item it) {
                int trashX = r.length > 4 ? r[4] : -1000;
                boolean trashHit = it.kind().equals("saved") && mx >= trashX && mx < trashX + 16 && my >= r[1] && my < r[1] + ROW_H;
                if (trashHit) {
                    store.servers.removeIf(s -> s.address.equals(it.sub()));
                    store.save();
                    ToastOverlay.push("Multijugador", "Servidor eliminado", 0xFFFF7A45);
                    return true;
                }
                if (it.kind().equals("continue")) {
                    LastServer.join();
                    return true;
                }
                connect(it.sub());
                if (it.kind().equals("preset")) {
                    store.servers.add(new ServerStore.Entry(it.name(), it.sub()));
                    store.save();
                }
                return true;
            }
        }
        return super.mouseClicked(event, doubled);
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == org.lwjgl.glfw.GLFW.GLFW_KEY_ENTER && address != null && address.isFocused()) {
            connect(address.getValue());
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
