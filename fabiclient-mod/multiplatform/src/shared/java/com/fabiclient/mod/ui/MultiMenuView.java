package com.fabiclient.mod.ui;

import com.fabiclient.mod.core.AccountBridgeClient;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import com.fabiclient.mod.modules.MultiModule;
import com.fabiclient.mod.modules.MultiModuleRegistry;
import com.fabiclient.mod.platform.GuiBridge;
import com.fabiclient.mod.waypoints.MultiWaypoints;
import com.fabiclient.mod.waypoints.Waypoint;
import java.util.ArrayList;
import java.util.List;

public final class MultiMenuView {
    private static final int KEY_ESCAPE = 256;
    private static final int KEY_BACKSPACE = 259;
    private static final int KEY_LEFT = 263;
    private static final int KEY_RIGHT = 262;
    private static final int KEY_UP = 265;
    private static final int KEY_DOWN = 264;

    private final FabiConfig config;
    private final MultiModuleRegistry modules;
    private final MultiWaypoints waypoints;
    private final Runnable saveConfig;
    private final String mcVersion;
    private final boolean inWorld;
    private final double px, py, pz;
    private final String worldScope;
    private final String dimension;

    private String search = "";
    private ModuleGroup selectedGroup = null;
    private MultiModule editingModule = null;
    private int page = 0;
    private String accountSummary = "FabiClient";
    private String statusBanner = "";
    private long statusExpiresAt = 0L;

    private final List<ClickZone> zones = new ArrayList<>();

    private record ClickZone(int x, int y, int w, int h, Runnable onClick) {
        boolean contains(double mx, double my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    public MultiMenuView(
            FabiConfig config,
            MultiModuleRegistry modules,
            MultiWaypoints waypoints,
            Runnable saveConfig,
            String mcVersion,
            boolean inWorld,
            double px,
            double py,
            double pz,
            String worldScope,
            String dimension) {
        this.config = config;
        this.modules = modules;
        this.waypoints = waypoints;
        this.saveConfig = saveConfig;
        this.mcVersion = mcVersion == null ? "" : mcVersion;
        this.inWorld = inWorld;
        this.px = px;
        this.py = py;
        this.pz = pz;
        this.worldScope = worldScope == null ? "local:default" : worldScope;
        this.dimension = dimension == null ? "minecraft:overworld" : dimension;

        AccountBridgeClient.listAccountsAsync().thenAccept(res -> {
            if (res == null || res.accounts().isEmpty()) return;
            for (AccountBridgeClient.Account acc : res.accounts()) {
                if (acc.current()) {
                    accountSummary = acc.nick() + " (" + acc.kindLabel() + ")";
                    return;
                }
            }
            AccountBridgeClient.Account first = res.accounts().get(0);
            accountSummary = first.nick() + " (" + first.kindLabel() + ")";
        });
    }

    public void render(GuiBridge g, int sw, int sh, int mouseX, int mouseY) {
        zones.clear();
        ThemeManager.Palette pal = ThemeManager.current(config);

        g.fillRect(0, 0, sw, sh, 0x88080A0E);

        int pw = Math.min(540, Math.max(320, sw - 28));
        int ph = Math.min(340, Math.max(220, sh - 28));
        int px0 = (sw - pw) / 2;
        int py0 = (sh - ph) / 2;

        g.fillRect(px0, py0, px0 + pw, py0 + ph, pal.windowBg());
        g.fillRect(px0, py0, px0 + pw, py0 + 2, pal.accent());
        g.fillRect(px0, py0 + ph - 1, px0 + pw, py0 + ph, pal.border());
        g.fillRect(px0, py0, px0 + 1, py0 + ph, pal.border());
        g.fillRect(px0 + pw - 1, py0, px0 + pw, py0 + ph, pal.border());

        // Header
        String title = "FabiClient " + mcVersion;
        g.drawText(title, px0 + 12, py0 + 10, pal.text(), true);
        int accW = g.textWidth(accountSummary) + 12;
        g.fillRect(px0 + pw - accW - 10, py0 + 7, px0 + pw - 10, py0 + 21, pal.panelBg());
        g.drawText(accountSummary, px0 + pw - accW - 4, py0 + 10, pal.muted(), false);

        // Search box + quick theme/accent row
        int topBarY = py0 + 28;
        int searchW = Math.min(180, pw / 3);
        g.fillRect(px0 + 12, topBarY, px0 + 12 + searchW, topBarY + 18, pal.panelBg());
        g.fillRect(px0 + 12, topBarY + 17, px0 + 12 + searchW, topBarY + 18, pal.accent());
        String searchLabel = search.isEmpty() ? "Buscar módulo..." : search + "_";
        g.drawText(searchLabel, px0 + 17, topBarY + 5, search.isEmpty() ? pal.muted() : pal.text(), false);

        // Theme switch button
        int themeX = px0 + 18 + searchW;
        int themeW = 72;
        boolean themeHover = mouseX >= themeX && mouseX < themeX + themeW && mouseY >= topBarY && mouseY < topBarY + 18;
        g.fillRect(themeX, topBarY, themeX + themeW, topBarY + 18, themeHover ? pal.cardHover() : pal.cardBg());
        String themeText = "pixel".equals(config.themeId()) ? "Tema: Pixel" : "Tema: Glass";
        g.drawText(themeText, themeX + 6, topBarY + 5, pal.text(), false);
        zones.add(new ClickZone(themeX, topBarY, themeW, 18, () -> {
            config.themeId("pixel".equals(config.themeId()) ? "modern" : "pixel");
            saveConfig.run();
        }));

        // Accent swatches
        int swX = themeX + themeW + 8;
        for (int i = 0; i < ThemeManager.ACCENTS.length; i++) {
            int col = ThemeManager.ACCENTS[i];
            int bx = swX + i * 16;
            if (bx + 14 > px0 + pw - 96) break;
            if ((config.accentColor() | 0xFF000000) == (col | 0xFF000000)) {
                g.fillRect(bx - 1, topBarY + 1, bx + 13, topBarY + 15, 0xFFFFFFFF);
            }
            g.fillRect(bx, topBarY + 2, bx + 12, topBarY + 14, col);
            final int chosen = col;
            zones.add(new ClickZone(bx, topBarY + 2, 12, 12, () -> {
                config.accentColor(chosen);
                saveConfig.run();
            }));
        }

        // Quick +Waypoint button
        int wpBtnW = 78;
        int wpBtnX = px0 + pw - wpBtnW - 12;
        boolean wpHover = mouseX >= wpBtnX && mouseX < wpBtnX + wpBtnW && mouseY >= topBarY && mouseY < topBarY + 18;
        g.fillRect(wpBtnX, topBarY, wpBtnX + wpBtnW, topBarY + 18, wpHover ? pal.accentHover() : pal.accent());
        g.drawText("+ Waypoint", wpBtnX + 8, topBarY + 5, pal.onAccent(), false);
        zones.add(new ClickZone(wpBtnX, topBarY, wpBtnW, 18, this::createQuickWaypoint));

        // Category filter row
        int tabY = py0 + 52;
        int tabX = px0 + 12;
        tabX += drawTab(g, pal, tabX, tabY, "Todos", selectedGroup == null, mouseX, mouseY, () -> {
            selectedGroup = null;
            editingModule = null;
            page = 0;
        });
        ModuleGroup[] groups = { ModuleGroup.HUD, ModuleGroup.VISUALS, ModuleGroup.PLAYER, ModuleGroup.WORLD, ModuleGroup.UTILITY };
        for (ModuleGroup grp : groups) {
            tabX += drawTab(g, pal, tabX, tabY, grp.fallbackLabel(), selectedGroup == grp, mouseX, mouseY, () -> {
                selectedGroup = grp;
                editingModule = null;
                page = 0;
            });
        }

        // Main content area
        int bodyY = py0 + 74;
        int bodyH = ph - 102;
        if (editingModule != null) {
            renderModuleOptions(g, pal, px0 + 12, bodyY, pw - 24, bodyH, mouseX, mouseY);
        } else {
            renderModuleGrid(g, pal, px0 + 12, bodyY, pw - 24, bodyH, mouseX, mouseY);
        }

        // Footer status + pagination
        int footY = py0 + ph - 22;
        if (System.currentTimeMillis() < statusExpiresAt && !statusBanner.isEmpty()) {
            g.drawText(statusBanner, px0 + 12, footY + 4, pal.accent(), true);
        } else {
            g.drawText("Clic izq: activar | Clic der / Ajustes: opciones | ESC: cerrar", px0 + 12, footY + 4, pal.muted(), false);
        }
    }

    private int drawTab(
            GuiBridge g,
            ThemeManager.Palette pal,
            int x,
            int y,
            String label,
            boolean active,
            int mx,
            int my,
            Runnable action) {
        int w = g.textWidth(label) + 14;
        boolean hover = mx >= x && mx < x + w && my >= y && my < y + 16;
        int bg = active ? pal.accent() : (hover ? pal.cardHover() : pal.cardBg());
        int fg = active ? pal.onAccent() : pal.text();
        g.fillRect(x, y, x + w, y + 16, bg);
        g.drawText(label, x + 7, y + 4, fg, !active);
        zones.add(new ClickZone(x, y, w, 16, action));
        return w + 5;
    }

    private void renderModuleGrid(
            GuiBridge g,
            ThemeManager.Palette pal,
            int x,
            int y,
            int w,
            int h,
            int mx,
            int my) {
        List<MultiModule> list = modules.filter(search, selectedGroup);
        int cols = w >= 420 ? 3 : 2;
        int gap = 8;
        int cardW = (w - gap * (cols - 1)) / cols;
        int cardH = 44;
        int rows = Math.max(1, (h - 22) / (cardH + gap));
        int perPage = Math.max(1, cols * rows);
        int totalPages = Math.max(1, (list.size() + perPage - 1) / perPage);
        if (page >= totalPages) page = totalPages - 1;
        if (page < 0) page = 0;

        int start = page * perPage;
        int end = Math.min(list.size(), start + perPage);

        for (int idx = start; idx < end; idx++) {
            int local = idx - start;
            int col = local % cols;
            int row = local / cols;
            int cx = x + col * (cardW + gap);
            int cy = y + row * (cardH + gap);
            MultiModule mod = list.get(idx);

            boolean hover = mx >= cx && mx < cx + cardW && my >= cy && my < cy + cardH;
            g.fillRect(cx, cy, cx + cardW, cy + cardH, hover ? pal.cardHover() : pal.cardBg());
            g.fillRect(cx, cy, cx + 2, cy + cardH, mod.isEnabled() ? pal.accent() : pal.switchOff());

            g.drawText(mod.name(), cx + 8, cy + 7, pal.text(), true);
            String stateText = mod.isEnabled() ? "ON" : "OFF";
            int stBg = mod.isEnabled() ? pal.accent() : pal.switchOff();
            int stFg = mod.isEnabled() ? pal.onAccent() : pal.muted();
            int pillW = 28;
            int pillX = cx + cardW - pillW - 6;
            g.fillRect(pillX, cy + 6, pillX + pillW, cy + 18, stBg);
            g.drawText(stateText, pillX + (mod.isEnabled() ? 7 : 5), cy + 8, stFg, false);

            // Options button if options exist
            if (!mod.options().isEmpty()) {
                int optW = 46;
                int optX = cx + cardW - optW - 6;
                int optY = cy + 24;
                boolean optHover = mx >= optX && mx < optX + optW && my >= optY && my < optY + 14;
                g.fillRect(optX, optY, optX + optW, optY + 14, optHover ? pal.accentHover() : pal.panelBg());
                g.drawText("Ajustes", optX + 5, optY + 3, pal.muted(), false);
                zones.add(new ClickZone(optX, optY, optW, 14, () -> editingModule = mod));
            }

            g.drawText(mod.group().fallbackLabel(), cx + 8, cy + 26, pal.muted(), false);

            zones.add(new ClickZone(cx, cy, cardW, cardH, () -> {
                mod.setEnabled(!mod.isEnabled());
                saveConfig.run();
            }));
        }

        // Pagination buttons
        if (totalPages > 1) {
            int btnY = y + h - 18;
            int prevX = x + w - 96;
            int nextX = x + w - 44;
            g.fillRect(prevX, btnY, prevX + 44, btnY + 16, pal.cardBg());
            g.drawText("< Ant", prevX + 8, btnY + 4, pal.text(), false);
            zones.add(new ClickZone(prevX, btnY, 44, 16, () -> {
                if (page > 0) page--;
            }));

            g.fillRect(nextX, btnY, nextX + 44, btnY + 16, pal.cardBg());
            g.drawText("Sig >", nextX + 8, btnY + 4, pal.text(), false);
            zones.add(new ClickZone(nextX, btnY, 44, 16, () -> {
                if (page + 1 < totalPages) page++;
            }));
        }
    }

    private void renderModuleOptions(
            GuiBridge g,
            ThemeManager.Palette pal,
            int x,
            int y,
            int w,
            int h,
            int mx,
            int my) {
        g.fillRect(x, y, x + 66, y + 18, pal.cardBg());
        g.drawText("< Volver", x + 8, y + 5, pal.text(), false);
        zones.add(new ClickZone(x, y, 66, 18, () -> editingModule = null));

        g.drawText(editingModule.name() + " — " + editingModule.description(), x + 76, y + 5, pal.text(), true);

        int oy = y + 26;
        for (ModuleOption opt : editingModule.options()) {
            if (oy + 22 > y + h) break;
            boolean hover = mx >= x && mx < x + w && my >= oy && my < oy + 20;
            g.fillRect(x, oy, x + w, oy + 20, hover ? pal.cardHover() : pal.cardBg());
            g.drawText(opt.fallbackLabel(), x + 8, oy + 6, pal.text(), false);

            String valLabel = optionValueText(editingModule, opt);
            int vw = g.textWidth(valLabel) + 14;
            g.fillRect(x + w - vw - 6, oy + 3, x + w - 6, oy + 17, pal.panelBg());
            g.drawText(valLabel, x + w - vw + 1, oy + 6, pal.accent(), false);

            zones.add(new ClickZone(x, oy, w, 20, () -> cycleOption(editingModule, opt)));
            oy += 24;
        }
    }

    private static String optionValueText(MultiModule mod, ModuleOption opt) {
        if (opt instanceof ModuleOption.Toggle t) {
            return mod.boolOpt(t.key(), t.defaultValue()) ? "Activado" : "Desactivado";
        }
        if (opt instanceof ModuleOption.Range r) {
            int val = mod.intOpt(r.key(), (int) Math.round(r.defaultValue()));
            return val + (r.suffix() == null ? "" : r.suffix());
        }
        if (opt instanceof ModuleOption.Choice c) {
            return mod.strOpt(c.key(), c.defaultValue());
        }
        return "";
    }

    private void cycleOption(MultiModule mod, ModuleOption opt) {
        if (opt instanceof ModuleOption.Toggle t) {
            mod.setOpt(t.key(), !mod.boolOpt(t.key(), t.defaultValue()));
        } else if (opt instanceof ModuleOption.Range r) {
            int cur = mod.intOpt(r.key(), (int) Math.round(r.defaultValue()));
            int step = Math.max(1, (int) Math.round(r.step()));
            int next = cur + step;
            if (next > (int) Math.round(r.max())) {
                next = (int) Math.round(r.min());
            }
            mod.setOpt(r.key(), next);
        } else if (opt instanceof ModuleOption.Choice c) {
            List<String> choices = c.options();
            if (!choices.isEmpty()) {
                String cur = mod.strOpt(c.key(), c.defaultValue());
                int idx = choices.indexOf(cur);
                mod.setOpt(c.key(), choices.get((idx + 1) % choices.size()));
            }
        }
        saveConfig.run();
    }

    private void createQuickWaypoint() {
        if (!inWorld) {
            notifyStatus("Entra a un mundo para guardar un waypoint.");
            return;
        }
        int num = waypoints.matching(worldScope, dimension).size() + 1;
        int col = ThemeManager.ACCENTS[num % ThemeManager.ACCENTS.length];
        Waypoint wp = new Waypoint("Punto #" + num, worldScope, dimension, px, py, pz, col);
        waypoints.add(wp);
        notifyStatus("Waypoint guardado en " + Math.round(px) + ", " + Math.round(py) + ", " + Math.round(pz));
    }

    private void notifyStatus(String msg) {
        this.statusBanner = msg;
        this.statusExpiresAt = System.currentTimeMillis() + 3000L;
    }

    public boolean mouseClicked(double mx, double my, int button) {
        // Iterate reverse so inner zones (like Ajustes button inside a card) win over card click.
        for (int i = zones.size() - 1; i >= 0; i--) {
            ClickZone z = zones.get(i);
            if (z.contains(mx, my)) {
                z.onClick().run();
                return true;
            }
        }
        return false;
    }

    /** Returns true if Escape was pressed and the caller should close the screen. */
    public boolean keyPressed(int keyCode) {
        if (keyCode == KEY_ESCAPE) {
            if (editingModule != null) {
                editingModule = null;
                return false;
            }
            return true;
        }
        if (keyCode == KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            page = 0;
            return false;
        }
        if (keyCode == KEY_LEFT || keyCode == KEY_UP) {
            if (page > 0) page--;
        } else if (keyCode == KEY_RIGHT || keyCode == KEY_DOWN) {
            page++;
        }
        return false;
    }

    public boolean charTyped(char chr) {
        if (editingModule != null) return false;
        if (chr >= 32 && chr != 127 && search.length() < 28) {
            search += chr;
            page = 0;
            return true;
        }
        return false;
    }
}
