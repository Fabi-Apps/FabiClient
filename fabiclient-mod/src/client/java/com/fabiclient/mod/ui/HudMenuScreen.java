package com.fabiclient.mod.ui;

import com.fabiclient.mod.FabiClientMod;
import com.fabiclient.mod.core.FabiConfig;
import com.fabiclient.mod.modules.FabiModule;
import com.fabiclient.mod.modules.ModuleGroup;
import com.fabiclient.mod.modules.ModuleOption;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class HudMenuScreen extends Screen {
    public enum Tab {
        MODULES("Módulos"),
        COSMETICS("Cosméticos"),
        WAYPOINTS("Waypoints"),
        REWIND("Rewind"),
        SETTINGS("Ajustes");

        final String label;
        Tab(String label) { this.label = label; }
    }

    private Tab tab;
    private ModuleGroup groupFilter = null; // null = Todos
    private String selectedModuleId;
    private final StringBuilder search = new StringBuilder();
    private boolean searchFocused = false;
    private int modScroll = 0;
    private int drawerScroll = 0;

    private String capturingOptionKey = null;
    private ModuleOption.Range draggingRange = null;
    private int rangeSliderX, rangeSliderW;
    private String openColorOptionKey = null;
    private boolean draggingSv = false;
    private boolean draggingHue = false;
    private int pickerX, pickerY;

    private final MenuPages.CosmeticsState cosmeticsState = new MenuPages.CosmeticsState();
    private final MenuPages.WaypointsState waypointsState = new MenuPages.WaypointsState();
    private final MenuPages.SettingsState settingsState = new MenuPages.SettingsState();
    private final List<MenuPages.HitBox> hits = new ArrayList<>();
    private final long openedAt = System.currentTimeMillis();

    public static HudMenuScreen openTab(Tab tab) {
        return new HudMenuScreen(tab, null);
    }

    public static HudMenuScreen openModuleSettings(String moduleId) {
        return new HudMenuScreen(Tab.MODULES, moduleId);
    }

    private HudMenuScreen(Tab tab, String moduleId) {
        super(Component.literal(FabiClientMod.BRAND_NAME));
        this.tab = tab == null ? Tab.MODULES : tab;
        this.selectedModuleId = moduleId;
    }

    @Override
    public void render(GuiGraphics gfx, int mouseX, int mouseY, float delta) {
        hits.clear();
        FabiConfig cfg = FabiClientMod.config();
        ThemeManager.Palette p = ThemeManager.current(cfg);

        if (cfg.menuBlur()) {
            renderBlurredBackground(gfx);
        }
        gfx.fill(0, 0, width, height, 0x72090B0F);

        int winW = Math.min(640, Math.max(420, width - 36));
        int winH = Math.min(390, Math.max(260, height - 36));
        float intro = Math.min(1f, (System.currentTimeMillis() - openedAt) / 180f);
        float ease = 1f - (1f - intro) * (1f - intro);
        int wx = (width - winW) / 2;
        int wy = (height - winH) / 2 + Math.round((1f - ease) * 8f);

        UiGfx.panel(gfx, wx, wy, winW, winH, p.windowBg(), p.border(), p.pixel());

        // Barra superior: Marca + Buscador + Botón Editor HUD
        int pad = 12;
        gfx.drawString(font, "FABICLIENT", wx + pad, wy + 11, p.text(), true);
        gfx.drawString(font, "MOD", wx + pad + font.width("FABICLIENT ") + 2, wy + 11, p.accent(), true);

        int editorW = 84;
        int editorX = wx + winW - pad - editorW;
        UiGfx.button(gfx, font, editorX, wy + 6, editorW, 18, "Editor HUD",
            UiGfx.hit(mouseX, mouseY, editorX, wy + 6, editorW, 18), false, p);
        hits.add(new MenuPages.HitBox(editorX, wy + 6, editorW, 18, () -> {
            UiAudio.click();
            minecraft.setScreen(new HudEditorScreen(this));
        }));

        if (tab == Tab.MODULES) {
            int searchW = Math.min(165, winW / 3);
            int searchX = editorX - searchW - 8;
            UiGfx.panel(gfx, searchX, wy + 6, searchW, 18, 0xFF0E1117, searchFocused ? p.accent() : p.border(), p.pixel());
            String sTxt = search.isEmpty() && !searchFocused
                ? "Buscar módulo..."
                : UiGfx.fitText(font, search + (searchFocused && (System.currentTimeMillis() / 450L) % 2 == 0 ? "_" : ""), searchW - 12);
            gfx.drawString(font, sTxt, searchX + 6, wy + 11, search.isEmpty() && !searchFocused ? p.muted() : p.text(), false);
            hits.add(new MenuPages.HitBox(searchX, wy + 6, searchW, 18, () -> {
                searchFocused = true;
                UiAudio.click();
            }));
        }

        // Pestañas horizontales
        int tabY = wy + 30;
        int tx = wx + pad;
        for (Tab t : Tab.values()) {
            int tw = font.width(t.label) + 18;
            boolean active = t == tab;
            UiGfx.button(gfx, font, tx, tabY, tw, 18, t.label, UiGfx.hit(mouseX, mouseY, tx, tabY, tw, 18), active, p);
            hits.add(new MenuPages.HitBox(tx, tabY, tw, 18, () -> {
                tab = t;
                searchFocused = false;
                capturingOptionKey = null;
                settingsState.capturingGlobalKey = null;
                UiAudio.click();
            }));
            tx += tw + 5;
        }

        gfx.fill(wx + pad, tabY + 23, wx + winW - pad, tabY + 24, p.border());
        int bodyX = wx + pad;
        int bodyY = tabY + 29;
        int bodyW = winW - pad * 2;
        int bodyH = wy + winH - bodyY - pad;

        switch (tab) {
            case MODULES -> renderModulesTab(gfx, p, bodyX, bodyY, bodyW, bodyH, mouseX, mouseY);
            case COSMETICS -> MenuPages.renderCosmetics(gfx, minecraft, font, p, bodyX, bodyY, bodyW, bodyH, mouseX, mouseY, cosmeticsState, hits);
            case WAYPOINTS -> MenuPages.renderWaypoints(gfx, minecraft, font, p, bodyX, bodyY, bodyW, bodyH, mouseX, mouseY, waypointsState, hits);
            case REWIND -> MenuPages.renderRewind(gfx, minecraft, font, p, bodyX, bodyY, bodyW, bodyH, mouseX, mouseY, hits);
            case SETTINGS -> MenuPages.renderSettings(gfx, minecraft, font, p, bodyX, bodyY, bodyW, bodyH, mouseX, mouseY, settingsState, hits);
        }
    }

    private void renderModulesTab(GuiGraphics gfx, ThemeManager.Palette p, int x, int y, int w, int h, int mx, int my) {
        // Chips de categoría
        int cx = x;
        int chipAllW = 48;
        UiGfx.button(gfx, font, cx, y, chipAllW, 16, "Todos", UiGfx.hit(mx, my, cx, y, chipAllW, 16), groupFilter == null, p);
        hits.add(new MenuPages.HitBox(cx, y, chipAllW, 16, () -> {
            groupFilter = null;
            modScroll = 0;
            UiAudio.click();
        }));
        cx += chipAllW + 4;

        for (ModuleGroup g : ModuleGroup.values()) {
            int cw = font.width(g.fallbackLabel()) + 14;
            if (cx + cw > x + w) break;
            boolean sel = groupFilter == g;
            UiGfx.button(gfx, font, cx, y, cw, 16, g.fallbackLabel(), UiGfx.hit(mx, my, cx, y, cw, 16), sel, p);
            hits.add(new MenuPages.HitBox(cx, y, cw, 16, () -> {
                groupFilter = g;
                modScroll = 0;
                UiAudio.click();
            }));
            cx += cw + 4;
        }

        int listY = y + 22;
        int listH = h - 22;
        FabiModule selectedMod = selectedModuleId == null ? null : FabiClientMod.modules().get(selectedModuleId);
        int drawerW = selectedMod != null ? Math.min(200, w / 3 + 12) : 0;
        int gridW = selectedMod != null ? (w - drawerW - 8) : w;

        // Grilla de 3 columnas (o 2 si el drawer está abierto y el ancho es compacto)
        List<FabiModule> list = FabiClientMod.modules().filter(groupFilter, search.toString());
        int cols = gridW >= 420 ? 3 : 2;
        int gap = 6;
        int cardW = (gridW - gap * (cols - 1)) / cols;
        int cardH = 44;

        gfx.enableScissor(x, listY, x + gridW, listY + listH);
        for (int i = 0; i < list.size(); i++) {
            FabiModule m = list.get(i);
            int col = i % cols;
            int row = i / cols;
            int bx = x + col * (cardW + gap);
            int by = listY + row * (cardH + gap) - modScroll;
            if (by + cardH < listY || by > listY + listH) continue;

            boolean on = m.isEnabled();
            boolean hover = UiGfx.hit(mx, my, bx, by, cardW, cardH);
            boolean sel = selectedMod == m;
            int fill = sel ? p.cardHover() : (hover ? p.cardHover() : p.cardBg());
            int border = sel ? p.accentHi() : (on ? p.accent() : p.border());
            UiGfx.panel(gfx, bx, by, cardW, cardH, fill, border, p.pixel());

            if (on) {
                gfx.fill(bx + 1, by + 4, bx + 4, by + cardH - 4, p.accent());
            }

            gfx.drawString(font, UiGfx.fitText(font, m.fallbackTitle(), cardW - 44), bx + 8, by + 7, p.text(), false);
            gfx.drawString(font, UiGfx.fitText(font, m.fallbackDescription(), cardW - 44), bx + 8, by + 20, p.muted(), false);

            // Estrella de favorito para Panel Rápido
            boolean fav = FabiClientMod.modules().isFavourite(m.id());
            int starX = bx + cardW - 34;
            gfx.drawString(font, fav ? "★" : "☆", starX, by + 6, fav ? 0xFFFFC53D : p.muted(), false);
            hits.add(new MenuPages.HitBox(starX - 2, by + 4, 14, 14, () -> {
                boolean added = FabiClientMod.modules().toggleFavourite(m.id());
                UiAudio.click();
                ToastOverlay.push("Panel Rápido", added ? m.fallbackTitle() + " fijado" : m.fallbackTitle() + " quitado", p.accent());
            }));

            // Botón de opciones del módulo
            int gearX = bx + cardW - 18;
            gfx.drawString(font, "⚙", gearX, by + 6, sel ? p.accent() : p.muted(), false);
            hits.add(new MenuPages.HitBox(gearX - 2, by + 4, 16, 14, () -> {
                selectedModuleId = (selectedMod == m) ? null : m.id();
                drawerScroll = 0;
                openColorOptionKey = null;
                UiAudio.click();
            }));

            // Clic en la tarjeta para activar/desactivar
            hits.add(new MenuPages.HitBox(bx, by, cardW - 36, cardH, () -> {
                boolean next = m.toggle();
                FabiClientMod.saveConfig();
                UiAudio.toggle(next);
            }));
        }
        gfx.disableScissor();

        if (selectedMod != null) {
            renderDrawer(gfx, p, x + gridW + 8, listY, drawerW, listH, mx, my, selectedMod);
        }
    }

    private void renderDrawer(GuiGraphics gfx, ThemeManager.Palette p, int x, int y, int w, int h, int mx, int my, FabiModule mod) {
        UiGfx.panel(gfx, x, y, w, h, p.panelBg(), p.border(), p.pixel());
        gfx.drawString(font, UiGfx.fitText(font, mod.fallbackTitle(), w - 30), x + 8, y + 8, p.accent(), true);

        UiGfx.button(gfx, font, x + w - 22, y + 5, 16, 16, "×", UiGfx.hit(mx, my, x + w - 22, y + 5, 16, 16), false, p);
        hits.add(new MenuPages.HitBox(x + w - 22, y + 5, 16, 16, () -> {
            selectedModuleId = null;
            openColorOptionKey = null;
            UiAudio.click();
        }));

        int oy = y + 28 - drawerScroll;
        gfx.enableScissor(x + 2, y + 24, x + w - 2, y + h - 4);

        // Toggle principal dentro del drawer
        UiGfx.toggleSwitch(gfx, x + w - 36, oy, 28, 14, mod.isEnabled(), UiGfx.hit(mx, my, x + w - 36, oy, 28, 14), p);
        gfx.drawString(font, "Activado", x + 8, oy + 3, p.text(), false);
        hits.add(new MenuPages.HitBox(x + 8, oy, w - 16, 16, () -> {
            boolean next = mod.toggle();
            FabiClientMod.saveConfig();
            UiAudio.toggle(next);
        }));
        oy += 22;

        if (mod.options().isEmpty()) {
            gfx.drawString(font, "Sin ajustes extra.", x + 8, oy + 6, p.muted(), false);
        }

        for (ModuleOption opt : mod.options()) {
            if (opt instanceof ModuleOption.Toggle t) {
                boolean val = mod.boolOpt(t.key(), t.defaultValue());
                gfx.drawString(font, UiGfx.fitText(font, t.fallbackLabel(), w - 46), x + 8, oy + 3, p.text(), false);
                UiGfx.toggleSwitch(gfx, x + w - 36, oy, 28, 14, val, UiGfx.hit(mx, my, x + w - 36, oy, 28, 14), p);
                hits.add(new MenuPages.HitBox(x + 8, oy, w - 16, 16, () -> {
                    mod.state().setOpt(t.key(), !val);
                    FabiClientMod.saveConfig();
                    UiAudio.toggle(!val);
                }));
                oy += 20;
            } else if (opt instanceof ModuleOption.Range r) {
                double val = mod.numOpt(r.key(), r.defaultValue());
                String vStr = (r.step() >= 1.0 ? String.valueOf(Math.round(val)) : String.format("%.2f", val)) + r.suffix();
                gfx.drawString(font, UiGfx.fitText(font, r.fallbackLabel(), w - font.width(vStr) - 20), x + 8, oy, p.text(), false);
                gfx.drawString(font, vStr, x + w - font.width(vStr) - 8, oy, p.accent(), false);

                int sx = x + 8;
                int sw = w - 16;
                int sy = oy + 12;
                float norm = (float) Math.max(0.0, Math.min(1.0, (val - r.min()) / Math.max(1e-5, r.max() - r.min())));
                UiGfx.panel(gfx, sx, sy, sw, 6, 0xFF1A1E26, p.border(), true);
                gfx.fill(sx + 1, sy + 1, sx + 1 + Math.round((sw - 2) * norm), sy + 5, p.accent());
                hits.add(new MenuPages.HitBox(sx - 2, sy - 4, sw + 4, 14, () -> {
                    draggingRange = r;
                    rangeSliderX = sx;
                    rangeSliderW = sw;
                    updateSliderValue(mod, r, mx);
                }));
                oy += 24;
            } else if (opt instanceof ModuleOption.Choice c) {
                String cur = mod.strOpt(c.key(), c.defaultValue());
                gfx.drawString(font, UiGfx.fitText(font, c.fallbackLabel(), w - 76), x + 8, oy + 4, p.text(), false);
                UiGfx.button(gfx, font, x + w - 68, oy, 60, 16, cur, UiGfx.hit(mx, my, x + w - 68, oy, 60, 16), false, p);
                hits.add(new MenuPages.HitBox(x + w - 68, oy, 60, 16, () -> {
                    int idx = c.choices().indexOf(cur);
                    String next = c.choices().get((idx + 1) % c.choices().size());
                    mod.state().setOpt(c.key(), next);
                    FabiClientMod.saveConfig();
                    UiAudio.click();
                }));
                oy += 22;
            } else if (opt instanceof ModuleOption.Keybind kb) {
                int code = mod.intOpt(kb.key(), kb.defaultKey());
                boolean cap = kb.key().equals(capturingOptionKey);
                gfx.drawString(font, UiGfx.fitText(font, kb.fallbackLabel(), w - 76), x + 8, oy + 4, p.text(), false);
                UiGfx.button(gfx, font, x + w - 68, oy, 60, 16, cap ? "[Tecla]" : MenuPages.keyName(code),
                    UiGfx.hit(mx, my, x + w - 68, oy, 60, 16), cap, p);
                hits.add(new MenuPages.HitBox(x + w - 68, oy, 60, 16, () -> {
                    capturingOptionKey = kb.key();
                    UiAudio.click();
                }));
                oy += 22;
            } else if (opt instanceof ModuleOption.Color colOpt) {
                int color = mod.intOpt(colOpt.key(), colOpt.defaultValue());
                gfx.drawString(font, UiGfx.fitText(font, colOpt.fallbackLabel(), w - 42), x + 8, oy + 4, p.text(), false);
                UiGfx.panel(gfx, x + w - 34, oy + 1, 26, 14, color | 0xFF000000, p.border(), true);
                hits.add(new MenuPages.HitBox(x + w - 34, oy + 1, 26, 14, () -> {
                    openColorOptionKey = colOpt.key().equals(openColorOptionKey) ? null : colOpt.key();
                    UiAudio.click();
                }));
                oy += 20;

                if (colOpt.key().equals(openColorOptionKey)) {
                    oy = renderHsvPicker(gfx, p, x + 8, oy, w - 16, mod, colOpt, mx, my);
                }
            }
        }
        gfx.disableScissor();
    }

    private int renderHsvPicker(GuiGraphics gfx, ThemeManager.Palette p, int px, int py, int pw,
                                FabiModule mod, ModuleOption.Color opt, int mx, int my) {
        int cur = mod.intOpt(opt.key(), opt.defaultValue());
        float[] hsv = UiGfx.rgbToHsv(cur);
        int svW = pw;
        int svH = 64;
        pickerX = px;
        pickerY = py;

        // Cuadro SV en resolución gruesa de 4px para mantener FPS máximos
        int step = 4;
        for (int yy = 0; yy < svH; yy += step) {
            float v = 1f - (float) yy / Math.max(1, svH - 1);
            for (int xx = 0; xx < svW; xx += step) {
                float s = (float) xx / Math.max(1, svW - 1);
                gfx.fill(px + xx, py + yy, Math.min(px + svW, px + xx + step), Math.min(py + svH, py + yy + step),
                    UiGfx.hsvToRgb(hsv[0], s, v));
            }
        }
        int selX = px + Math.round(hsv[1] * (svW - 1));
        int selY = py + Math.round((1f - hsv[2]) * (svH - 1));
        UiGfx.borderRect(gfx, selX - 2, selY - 2, 5, 5, 0xFFFFFFFF);

        hits.add(new MenuPages.HitBox(px, py, svW, svH, () -> {
            draggingSv = true;
            applyPickerSv(mod, opt, svW, svH, mx, my);
        }));

        int hueY = py + svH + 5;
        for (int xx = 0; xx < svW; xx += 2) {
            float h = (float) xx / Math.max(1, svW - 1);
            gfx.fill(px + xx, hueY, Math.min(px + svW, px + xx + 2), hueY + 8, UiGfx.hsvToRgb(h, 1f, 1f));
        }
        int hueX = px + Math.round(hsv[0] * (svW - 1));
        gfx.fill(hueX - 1, hueY - 1, hueX + 1, hueY + 9, 0xFFFFFFFF);
        hits.add(new MenuPages.HitBox(px, hueY - 2, svW, 12, () -> {
            draggingHue = true;
            applyPickerHue(mod, opt, svW, mx);
        }));

        return hueY + 14;
    }

    private void applyPickerSv(FabiModule mod, ModuleOption.Color opt, int svW, int svH, int mx, int my) {
        float[] hsv = UiGfx.rgbToHsv(mod.intOpt(opt.key(), opt.defaultValue()));
        float s = Math.max(0f, Math.min(1f, (mx - pickerX) / (float) Math.max(1, svW - 1)));
        float v = 1f - Math.max(0f, Math.min(1f, (my - pickerY) / (float) Math.max(1, svH - 1)));
        mod.state().setOpt(opt.key(), UiGfx.hsvToRgb(hsv[0], s, v));
        FabiClientMod.saveConfig();
    }

    private void applyPickerHue(FabiModule mod, ModuleOption.Color opt, int svW, int mx) {
        float[] hsv = UiGfx.rgbToHsv(mod.intOpt(opt.key(), opt.defaultValue()));
        float h = Math.max(0f, Math.min(1f, (mx - pickerX) / (float) Math.max(1, svW - 1)));
        mod.state().setOpt(opt.key(), UiGfx.hsvToRgb(h, Math.max(0.2f, hsv[1]), Math.max(0.2f, hsv[2])));
        FabiClientMod.saveConfig();
    }

    private void updateSliderValue(FabiModule mod, ModuleOption.Range r, int mx) {
        double k = Math.max(0.0, Math.min(1.0, (mx - rangeSliderX) / (double) Math.max(1, rangeSliderW)));
        double raw = r.min() + k * (r.max() - r.min());
        double stepped = Math.round(raw / r.step()) * r.step();
        stepped = Math.max(r.min(), Math.min(r.max(), stepped));
        mod.state().setOpt(r.key(), stepped);
        FabiClientMod.saveConfig();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent evt, boolean doubleClick) {
        if (evt.button() == 0) {
            searchFocused = false;
            for (int i = hits.size() - 1; i >= 0; i--) {
                MenuPages.HitBox hb = hits.get(i);
                if (UiGfx.hit(evt.x(), evt.y(), hb.x(), hb.y(), hb.w(), hb.h())) {
                    hb.action().run();
                    return true;
                }
            }
        }
        return super.mouseClicked(evt, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent evt, double dx, double dy) {
        if (evt.button() == 0 && selectedModuleId != null) {
            FabiModule mod = FabiClientMod.modules().get(selectedModuleId);
            if (mod != null) {
                if (draggingRange != null) {
                    updateSliderValue(mod, draggingRange, (int) evt.x());
                    return true;
                }
                if (openColorOptionKey != null) {
                    for (ModuleOption o : mod.options()) {
                        if (o instanceof ModuleOption.Color c && c.key().equals(openColorOptionKey)) {
                            int pw = Math.min(200, (Math.min(640, width - 36) - 24) / 3 + 12) - 16;
                            if (draggingSv) { applyPickerSv(mod, c, pw, 64, (int) evt.x(), (int) evt.y()); return true; }
                            if (draggingHue) { applyPickerHue(mod, c, pw, (int) evt.x()); return true; }
                        }
                    }
                }
            }
        }
        return super.mouseDragged(evt, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent evt) {
        draggingRange = null;
        draggingSv = false;
        draggingHue = false;
        return super.mouseReleased(evt);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int step = (int) Math.round(-sy * 22);
        if (tab == Tab.MODULES) {
            modScroll = Math.max(0, modScroll + step);
            return true;
        }
        if (tab == Tab.COSMETICS) {
            cosmeticsState.scroll = Math.max(0, cosmeticsState.scroll + step);
            return true;
        }
        if (tab == Tab.WAYPOINTS) {
            waypointsState.scroll = Math.max(0, waypointsState.scroll + step);
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public boolean keyPressed(KeyEvent evt) {
        if (settingsState.capturingGlobalKey != null) {
            int k = evt.key() == GLFW.GLFW_KEY_ESCAPE ? -1 : evt.key();
            if (k > 0) {
                FabiConfig cfg = FabiClientMod.config();
                switch (settingsState.capturingGlobalKey) {
                    case "menu" -> cfg.menuKey(k);
                    case "quick" -> cfg.quickPanelKey(k);
                    case "waypoint" -> cfg.waypointKey(k);
                    case "emote" -> cfg.emoteWheelKey(k);
                }
                FabiClientMod.saveConfig();
            }
            settingsState.capturingGlobalKey = null;
            UiAudio.toggle(true);
            return true;
        }

        if (capturingOptionKey != null && selectedModuleId != null) {
            FabiModule mod = FabiClientMod.modules().get(selectedModuleId);
            if (mod != null) {
                int k = evt.key() == GLFW.GLFW_KEY_ESCAPE ? -1 : evt.key();
                mod.state().setOpt(capturingOptionKey, k);
                FabiClientMod.saveConfig();
            }
            capturingOptionKey = null;
            UiAudio.toggle(true);
            return true;
        }

        if (searchFocused && tab == Tab.MODULES) {
            if (evt.key() == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
                search.deleteCharAt(search.length() - 1);
                modScroll = 0;
                return true;
            }
            if (evt.key() == GLFW.GLFW_KEY_ESCAPE) {
                searchFocused = false;
                return true;
            }
        }

        if (evt.key() == GLFW.GLFW_KEY_ESCAPE || evt.key() == FabiClientMod.config().menuKey()) {
            UiAudio.close();
            FabiClientMod.saveConfig();
            minecraft.setScreen(null);
            return true;
        }
        return super.keyPressed(evt);
    }

    @Override
    public boolean charTyped(CharacterEvent evt) {
        if (tab == Tab.MODULES && searchFocused && evt.isAllowedChatCharacter() && search.length() < 32) {
            search.append(evt.codepointAsString());
            modScroll = 0;
            return true;
        }
        return super.charTyped(evt);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
