package com.fabiclient.mod.ui.velo;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.ui.velo.title.MenuKit;
import com.fabiclient.mod.ui.velo.util.TypingClaim;
import com.fabiclient.mod.ui.velo.widget.VeloDraw;
import com.fabiclient.mod.ui.velo.widget.VeloStyle;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.Person;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/**
 * In-game Mods browser powered directly by FabricLoader.getInstance().getAllMods().
 * Lists real installed mods with name, id, version, authors, description, search, and folder shortcut.
 */
public final class VeloModsScreen extends Screen {

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    private static final int WIN_W = 560;
    private static final int WIN_H = 380;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final StringBuilder query = new StringBuilder();
    private List<ModMetadata> allMods = List.of();
    private List<ModMetadata> filtered = List.of();
    private int selectedIdx = 0;
    private int scroll = 0;
    private int maxScroll = 0;
    private String statusMsg;

    public VeloModsScreen(Screen parent) {
        super(Component.literal("Mods"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        TypingClaim.set(this, true);
        allMods = FabricLoader.getInstance().getAllMods().stream()
            .map(ModContainer::getMetadata)
            .sorted(Comparator.comparing(m -> m.getName().toLowerCase(Locale.ROOT)))
            .toList();
        refilter();
    }

    @Override
    public void removed() {
        TypingClaim.set(this, false);
        super.removed();
    }

    private void refilter() {
        String q = query.toString().trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) {
            filtered = allMods;
        } else {
            filtered = allMods.stream()
                .filter(m -> m.getName().toLowerCase(Locale.ROOT).contains(q)
                    || m.getId().toLowerCase(Locale.ROOT).contains(q)
                    || m.getDescription().toLowerCase(Locale.ROOT).contains(q))
                .toList();
        }
        scroll = 0;
        selectedIdx = filtered.isEmpty() ? -1 : 0;
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        super.render(gfx, mouseX, mouseY, delta);
        hits.clear();

        int wx = (this.width - WIN_W) / 2;
        int wy = (this.height - WIN_H) / 2;
        int accent = MenuKit.accent();

        gfx.fill(0, 0, this.width, this.height, 0x66000000);
        VeloDraw.shadow(gfx, wx, wy, WIN_W, WIN_H, VeloStyle.RADIUS_WINDOW, 18, 6, 0x80000000);
        VeloDraw.fillRounded(gfx, wx, wy, WIN_W, WIN_H, VeloStyle.RADIUS_WINDOW, VeloStyle.window());
        VeloDraw.strokeRounded(gfx, wx, wy, WIN_W, WIN_H, VeloStyle.RADIUS_WINDOW, 1f, VeloStyle.border());

        int pad = 16;
        MenuKit.icon(gfx, "mods", wx + pad, wy + 15, 14, accent);
        MenuKit.text(gfx, this.font, MenuKit.uiBold("Mods (" + filtered.size() + "/" + allMods.size() + ")"), wx + pad + 20, wy + 17, MenuKit.TEXT);

        // Buscador
        int srchX = wx + 180;
        int srchW = 240;
        VeloDraw.fillRounded(gfx, srchX, wy + 13, srchW, 20, 6, 0x16FFFFFF);
        VeloDraw.strokeRounded(gfx, srchX, wy + 13, srchW, 20, 6, 1f, 0x24FFFFFF);
        MenuKit.icon(gfx, "d_search", srchX + 6, wy + 18, 10, MenuKit.TEXT_2);
        String qTxt = query.length() == 0 ? "Buscar mod..." : query.toString();
        MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small(qTxt), srchW - 24), srchX + 20, wy + 19,
            query.length() == 0 ? MenuKit.TEXT_2 : MenuKit.TEXT);

        // Botón cerrar
        int closeX = wx + WIN_W - pad - 22;
        boolean cHov = MenuKit.inside(mouseX, mouseY, closeX, wy + 13, 22, 22);
        VeloDraw.fillRounded(gfx, closeX, wy + 13, 22, 22, 6, cHov ? 0x28FFFFFF : 0x12FFFFFF);
        MenuKit.icon(gfx, "close", closeX + 6, wy + 19, 10, MenuKit.TEXT);
        hits.add(new Hit(closeX, wy + 13, 22, 22, this::onClose));

        gfx.fill(wx + pad, wy + 44, wx + WIN_W - pad, wy + 45, 0x18FFFFFF);

        // Lista izquierda
        int listX = wx + pad;
        int listY = wy + 54;
        int listW = 215;
        int listH = WIN_H - 96;
        int rowH = 36;
        int gap = 4;
        maxScroll = Math.max(0, filtered.size() * (rowH + gap) - listH);
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        gfx.enableScissor(listX, listY, listX + listW, listY + listH);
        int ry = listY - scroll;
        for (int i = 0; i < filtered.size(); i++) {
            ModMetadata meta = filtered.get(i);
            if (ry + rowH >= listY && ry <= listY + listH) {
                boolean sel = i == selectedIdx;
                boolean hov = MenuKit.inside(mouseX, mouseY, listX, ry, listW, rowH);
                VeloDraw.fillRounded(gfx, listX, ry, listW, rowH, 7, sel ? 0x26FFFFFF : (hov ? 0x1AFFFFFF : 0x10FFFFFF));
                VeloDraw.strokeRounded(gfx, listX, ry, listW, rowH, 7, sel ? 1.2f : 1f, sel ? accent : 0x16FFFFFF);
                MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.uiBold(meta.getName()), listW - 14), listX + 8, ry + 7, MenuKit.TEXT);
                MenuKit.text(gfx, this.font, MenuKit.small("v" + meta.getVersion().getFriendlyString() + " · " + meta.getId()), listX + 8, ry + 20, MenuKit.TEXT_2);
                int idx = i;
                if (MenuKit.inside(mouseX, mouseY, listX, listY, listW, listH)) {
                    hits.add(new Hit(listX, ry, listW, rowH, () -> selectedIdx = idx));
                }
            }
            ry += rowH + gap;
        }
        gfx.disableScissor();

        // Detalle derecho
        int detX = listX + listW + 14;
        int detW = wx + WIN_W - pad - detX;
        int detY = listY;
        int detH = listH;
        VeloDraw.fillRounded(gfx, detX, detY, detW, detH, 9, 0x12FFFFFF);
        VeloDraw.strokeRounded(gfx, detX, detY, detW, detH, 9, 1f, 0x18FFFFFF);

        if (selectedIdx >= 0 && selectedIdx < filtered.size()) {
            ModMetadata m = filtered.get(selectedIdx);
            MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.uiBold(m.getName()), detW - 24), detX + 12, detY + 14, MenuKit.TEXT);
            MenuKit.text(gfx, this.font, MenuKit.small("ID: " + m.getId() + "  ·  Versión: " + m.getVersion().getFriendlyString()), detX + 12, detY + 32, accent);
            String authors = m.getAuthors().stream().map(Person::getName).collect(Collectors.joining(", "));
            if (!authors.isEmpty()) {
                MenuKit.text(gfx, this.font, MenuKit.fit(this.font, MenuKit.small("Autores: " + authors), detW - 24), detX + 12, detY + 48, MenuKit.TEXT_2);
            }
            String desc = m.getDescription() == null || m.getDescription().isBlank() ? "Sin descripción." : m.getDescription();
            int dy = detY + 72;
            for (String line : wrap(desc, detW - 24, 9)) {
                MenuKit.text(gfx, this.font, MenuKit.small(line), detX + 12, dy, MenuKit.TEXT);
                dy += 12;
            }
            if ("fabiclient".equals(m.getId())) {
                int bw = 110;
                boolean bh = MenuKit.inside(mouseX, mouseY, detX + 12, detY + detH - 36, bw, 24);
                VeloDraw.fillRounded(gfx, detX + 12, detY + detH - 36, bw, 24, 6, bh ? accent : 0x22FFFFFF);
                MenuKit.text(gfx, this.font, MenuKit.small("Abrir ajustes"), detX + 34, detY + detH - 28, bh ? MenuKit.onAccent() : MenuKit.TEXT);
                hits.add(new Hit(detX + 12, detY + detH - 36, bw, 24, () -> this.minecraft.setScreen(new SettingsTabScreen(this))));
            }
        }

        // Pie: abrir carpeta mods
        int footY = wy + WIN_H - 30;
        boolean fHov = MenuKit.inside(mouseX, mouseY, listX, footY, 122, 20);
        VeloDraw.fillRounded(gfx, listX, footY, 122, 20, 6, fHov ? accent : 0x1EFFFFFF);
        MenuKit.text(gfx, this.font, MenuKit.small("Abrir carpeta mods"), listX + 14, footY + 6, fHov ? MenuKit.onAccent() : MenuKit.TEXT);
        hits.add(new Hit(listX, footY, 122, 20, () -> {
            Path modsDir = FabiClientMod.gameDir().resolve("mods");
            FileManagerOpener.open(modsDir.toFile(), s -> statusMsg = s);
        }));
        if (statusMsg != null) {
            MenuKit.text(gfx, this.font, MenuKit.small(statusMsg), listX + 132, footY + 6, accent);
        }
    }

    private List<String> wrap(String text, int maxW, int maxLines) {
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.replace('\n', ' ').split("\\s+")) {
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (MenuKit.width(this.font, MenuKit.small(test)) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                if (lines.size() >= maxLines) return lines;
                cur = new StringBuilder(word);
            } else {
                cur = new StringBuilder(test);
            }
        }
        if (cur.length() > 0 && lines.size() < maxLines) lines.add(cur.toString());
        return lines;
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
        scroll = Math.max(0, Math.min(maxScroll, scroll - (int) (sy * 24)));
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_BACKSPACE && query.length() > 0) {
            query.setLength(query.length() - 1);
            refilter();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        int cp = event.codepoint();
        if (cp >= 32 && cp != 127 && query.length() < 32) {
            query.append((char) cp);
            refilter();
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
