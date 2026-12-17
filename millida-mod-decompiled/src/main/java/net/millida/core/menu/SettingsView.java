/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.theme.Themes;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Kit;
import net.millida.core.menu.MenuApp;
import net.millida.core.menu.MenuBackground;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.OptRow;
import net.millida.core.music.Music;
import net.millida.core.music.MusicPlayer;
import net.millida.core.music.Station;

final class SettingsView {
    static final float TOP = 128.0f;
    static final float ROW_H = 52.0f;
    static final float GAP = 12.0f;
    private static final long FLASH_NANOS = 1600000000L;
    private static final int KEY_F = 70;
    static final String[][] GRID = new String[][]{{"skin", "shirt", "menu23.g.skin"}, {"sound", "volume", "menu23.g.sound"}, {"video", "monitor", "menu23.g.video"}, {"controls", "tap", "menu23.g.controls"}, {"language", "language", "menu23.g.language"}, {"chat", "msg", "menu23.g.chat"}, {"packs", "folder", "menu23.g.packs"}, {"access", "access", "menu23.g.access"}, {"online", "server", "menu23.g.online"}, {"other", "settings", "menu23.g.other"}};
    private static final String[][] WORDS = new String[][]{{"fov", "fov \u043f\u043e\u043b\u0435 \u0437\u0440\u0435\u043d\u0438\u044f \u0443\u0433\u043e\u043b \u043e\u0431\u0437\u043e\u0440\u0430 field of view"}, {"graphicsMode", "\u0433\u0440\u0430\u0444\u0438\u043a\u0430 \u0448\u0435\u0439\u0434\u0435\u0440\u044b \u0448\u0435\u0439\u0434\u0435\u0440 shaders fabulous \u043a\u0430\u0447\u0435\u0441\u0442\u0432\u043e"}, {"improvedTransparency", "\u0448\u0435\u0439\u0434\u0435\u0440\u044b \u0448\u0435\u0439\u0434\u0435\u0440 shaders \u043f\u0440\u043e\u0437\u0440\u0430\u0447\u043d\u043e\u0441\u0442\u044c"}, {"renderDistance", "\u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u043f\u0440\u043e\u0440\u0438\u0441\u043e\u0432\u043a\u0438 \u0447\u0430\u043d\u043a\u0438 render distance"}, {"simulationDistance", "\u0434\u0430\u043b\u044c\u043d\u043e\u0441\u0442\u044c \u0441\u0438\u043c\u0443\u043b\u044f\u0446\u0438\u0438 \u0447\u0430\u043d\u043a\u0438"}, {"gamma", "\u044f\u0440\u043a\u043e\u0441\u0442\u044c brightness"}, {"guiScale", "\u0438\u043d\u0442\u0435\u0440\u0444\u0435\u0439\u0441 \u043c\u0430\u0441\u0448\u0442\u0430\u0431 gui scale"}, {"sound.", "\u0433\u0440\u043e\u043c\u043a\u043e\u0441\u0442\u044c \u0437\u0432\u0443\u043a volume sound"}, {"chat", "\u0447\u0430\u0442 chat"}, {"sensitivity", "\u043c\u044b\u0448\u044c \u0447\u0443\u0432\u0441\u0442\u0432\u0438\u0442\u0435\u043b\u044c\u043d\u043e\u0441\u0442\u044c mouse"}, {"key.", "\u043a\u043b\u0430\u0432\u0438\u0448\u0430 \u043a\u043d\u043e\u043f\u043a\u0430 key bind"}, {"millida.menu", "\u043c\u0435\u043d\u044e millida menu"}, {"millida.motion", "\u0434\u0432\u0438\u0436\u0435\u043d\u0438\u0435 \u0444\u043e\u043d \u043a\u0430\u043c\u0435\u0440\u0430 motion"}, {"millida.bgauto", "\u0444\u043e\u043d \u0442\u0435\u043c\u0430 \u0441\u0435\u0437\u043e\u043d \u043d\u043e\u0432\u043e\u0433\u043e\u0434\u043d\u0438\u0439 \u0445\u044d\u043b\u043b\u043e\u0443\u0438\u043d \u043e\u0441\u0435\u043d\u044c \u0432\u0435\u0441\u043d\u0430 background season theme"}};
    private final MenuApp app;
    private List<OptRow> rows;
    private String section;
    private final StringBuilder query = new StringBuilder();
    private float scrollY;
    private float maxScroll;
    private OptRow dragRow;
    private float trackX;
    private float trackW;
    private String jumpTo;
    private String flash;
    private long flashUntil;
    static final String[][] SIDE = SettingsView.side();
    static final String MILLIDA = "millida";
    static final String RADIO = "radio";
    static final String LOOK = "look";
    static final String[][] LANGUAGES = new String[][]{{"", "menu23.look.lang.game"}, {"ru_ru", "\u0420\u0443\u0441\u0441\u043a\u0438\u0439"}, {"uk_ua", "\u0423\u043a\u0440\u0430\u0457\u043d\u0441\u044c\u043a\u0430"}, {"en_us", "English"}, {"de_de", "Deutsch"}, {"es_es", "Espa\u00f1ol"}, {"pt_br", "Portugu\u00eas"}};
    private static final float BG_ROW_H = 68.0f;
    private boolean picking;
    private float pickScroll;
    private float pickMax;

    SettingsView(MenuApp app) {
        this.app = app;
    }

    void minecraftTab(boolean value) {
        this.opened();
    }

    void opened() {
        this.picking = false;
        this.rows = null;
        this.section = null;
        this.scrollY = 0.0f;
        this.query.setLength(0);
    }

    private static String[][] side() {
        String[][] all = new String[GRID.length + 3][];
        all[0] = new String[]{MILLIDA, "bolt", "menu23.g.millida"};
        all[1] = new String[]{LOOK, "sparkle", "menu23.g.look"};
        all[2] = new String[]{RADIO, "music", "menu23.g.radio"};
        System.arraycopy(GRID, 0, all, 3, GRID.length);
        return all;
    }

    void render(Ds d) {
        if (this.rows == null) {
            this.rows = new ArrayList<OptRow>(this.app.host.options());
            this.rows.add(new PrefRow(MILLIDA, "millida.menu", "menu23.set.menu.millida", true));
            this.rows.add(new PrefRow(MILLIDA, "millida.bgauto", "menu23.bg.auto", false));
            this.rows.add(new PrefRow(MILLIDA, "millida.motion", "menu23.set.motion", false));
            this.rows.add(new LookRow("look.theme", "menu23.look.theme", 2));
            this.rows.add(new LookRow("look.font", "menu23.look.font", 2));
            this.rows.add(new LookRow("look.scale", "menu23.look.scale", 1));
            this.rows.add(new LookRow("look.lang", "menu23.look.lang", 2));
            this.rows.add(new RadioRow("radio.volume", "menu23.radio.volume", 1));
            this.rows.add(new RadioRow("radio.station", "menu23.radio.station", 2));
            this.rows.add(new RadioRow("radio.menu", "menu23.radio.menu", 0));
            this.rows.add(new RadioRow("radio.world", "menu23.radio.world", 0));
            this.rows.add(new RadioRow("radio.off", "menu23.radio.off", 0));
        }
        float w = d.width;
        Kit.button(d, this.app.hits, 48.0f, 48.0f, 56.0f, 56.0f, null, "arrow-l", Kit.Look.DARK, true, new Runnable(){

            @Override
            public void run() {
                SettingsView.this.up();
            }
        });
        float wallet = this.app.main.wallet(d);
        float right = w - 48.0f - (wallet > 0.0f ? wallet + 24.0f : 0.0f);
        float wide = Math.min(320.0f, Math.max(0.0f, (right - 120.0f) * 0.5f));
        boolean showWide = wide >= 200.0f;
        d.textMid(d.fit(MenuLang.text("menu23.set.title"), Ds.BOLD, 28.0f, right - 120.0f - (showWide ? wide + 24.0f : 0.0f)), 120.0f, 76.0f, Ds.BOLD, 28.0f, -527894);
        if (showWide) {
            Kit.button(d, this.app.hits, right - wide, 48.0f, wide, 56.0f, MenuLang.text("menu23.vs.quick"), "bolt", Kit.Look.DARK, true, new Runnable(){

                @Override
                public void run() {
                    ((SettingsView)SettingsView.this).app.host.openMillida();
                }
            });
        }
        float px = 48.0f;
        float pw = w - 96.0f;
        float top = 128.0f;
        float ph = d.height - 32.0f - top;
        d.plate(px, top, pw, ph, 10.0f, -652863720, 1207952584, 2.0f, 0, 0.0f, 0, 0.0f);
        if (this.picking) {
            this.picker(d, px, top, pw, ph);
            return;
        }
        boolean narrow = pw < 760.0f;
        float sideW = narrow ? 72.0f : Math.min(260.0f, Math.max(200.0f, pw * 0.24f));
        this.side(d, px, top, sideW, ph, narrow);
        d.rect(px + sideW, top + 2.0f, 2.0f, ph - 4.0f, 570418376);
        float x = px + sideW + 28.0f;
        float column = pw - sideW - 56.0f;
        if (this.query.length() > 0) {
            d.textMid(d.fit(MenuLang.text("menu23.g.search") + ": " + this.query, Ds.BOLD, 22.0f, column), x, top + 36.0f, Ds.BOLD, 22.0f, -527894);
            this.results(d, x, top + 68.0f, column, ph - 68.0f - 16.0f);
        } else {
            d.textMid(SettingsView.label(this.shown()), x, top + 36.0f, Ds.BOLD, 24.0f, -527894);
            this.page(d, x, top + 68.0f, column, ph - 68.0f - 16.0f);
        }
    }

    private String shown() {
        return this.section == null ? "video" : this.section;
    }

    private void side(Ds d, float x, float top, float w, float h, boolean narrow) {
        float y = top + 16.0f;
        if (!narrow) {
            boolean hot = this.query.length() > 0;
            d.plate(x + 14.0f, y, w - 28.0f, 44.0f, 5.0f, -1291845632, hot ? -10566067 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            d.icon("search", x + 26.0f, y + 14.0f, 16.0f, hot ? -527894 : -1711803926);
            String shown = hot ? this.query.toString() + (System.nanoTime() / 500000000L % 2L == 0L ? "_" : "") : MenuLang.text("menu23.g.search");
            d.textMid(d.fit(shown, Ds.TEXT, 15.0f, w - 80.0f), x + 50.0f, y + 22.0f, Ds.TEXT, 15.0f, hot ? -527894 : -1711803926);
            y += 56.0f;
        }
        float step = Math.max(30.0f, Math.min(48.0f, (top + h - 12.0f - y) / (float)SIDE.length));
        float rowH = step - 4.0f;
        String open = this.query.length() > 0 ? null : this.shown();
        for (final String[] entry : SIDE) {
            float iconSize;
            boolean on = entry[0].equals(open);
            float ex = x + 12.0f;
            float ew = w - 24.0f;
            boolean hover = this.app.hits.over(ex, y, ew, rowH);
            if (on) {
                d.notch(ex, y, ew, rowH, 5.0f, -14865633);
                d.rect(ex, y + rowH - 3.0f, ew, 3.0f, -10566067);
            } else if (hover) {
                d.notch(ex, y, ew, rowH, 5.0f, -433578213);
            }
            int ink = on ? -10566067 : (hover ? -527894 : -638062102);
            float f = iconSize = rowH >= 40.0f ? 18.0f : 16.0f;
            if (narrow) {
                d.icon(entry[1], ex + (ew - iconSize) / 2.0f, y + (rowH - iconSize) / 2.0f, iconSize, ink);
            } else {
                d.icon(entry[1], ex + 12.0f, y + (rowH - iconSize) / 2.0f, iconSize, ink);
                float size = rowH >= 40.0f ? 15.0f : 13.0f;
                d.textMid(d.fit(MenuLang.text(entry[2]), Ds.BOLD, size, ew - 64.0f), ex + 22.0f + iconSize, y + rowH / 2.0f, Ds.BOLD, size, ink);
                if (SettingsView.external(entry[0])) {
                    d.icon("ext", ex + ew - 24.0f, y + (rowH - 12.0f) / 2.0f, 12.0f, 1727525354);
                }
            }
            this.app.hits.add(ex, y, ew, rowH, new Runnable(){

                @Override
                public void run() {
                    SettingsView.this.query.setLength(0);
                    SettingsView.this.openSection(entry[0]);
                }
            });
            y += step;
        }
    }

    private static boolean external(String id) {
        return id.equals("skin") || id.equals("language") || id.equals("packs") || id.equals("online");
    }

    void jumpFirst() {
        List<OptRow> found = this.search(this.query.toString());
        if (!found.isEmpty()) {
            this.jump(found.get(0));
        }
    }

    void openSection(String id) {
        if (SettingsView.external(id)) {
            this.app.host.openVanilla(id);
            return;
        }
        this.section = id;
        this.scrollY = 0.0f;
    }

    private void results(Ds d, float x, float y, float column, float height) {
        List<OptRow> found = this.search(this.query.toString());
        if (found.isEmpty()) {
            d.icon("search", x + column / 2.0f - 16.0f, y + 40.0f, 32.0f, 1727525354);
            d.textMidCentered(MenuLang.text("menu23.osec.none"), x + column / 2.0f, y + 100.0f, Ds.BOLD, 18.0f, -1711803926);
            return;
        }
        int cols = 1;
        float cellW = column;
        d.clip(x, y, column, height);
        this.app.hits.clip(x, y, column, height);
        for (int i = 0; i < found.size(); ++i) {
            final OptRow row = found.get(i);
            float cx = x + (float)(i % cols) * (cellW + 12.0f);
            float cy = y + (float)(i / cols) * 64.0f - this.scrollY;
            if (cy + 52.0f < y || cy > y + height) continue;
            boolean hover = this.app.hits.over(cx, cy, cellW, 52.0f);
            d.plate(cx, cy, cellW, 52.0f, 5.0f, hover ? -433578213 : -871100659, hover ? 1207952584 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
            String where = SettingsView.label(SettingsView.group(row.section()));
            float tagW = d.measure(where, Ds.BOLD, 12.0f) + 16.0f;
            d.textMid(d.fit(row.name(), Ds.BOLD, 16.0f, cellW - tagW - 48.0f), cx + 16.0f, cy + 26.0f, Ds.BOLD, 16.0f, -527894);
            Kit.tag(d, cx + cellW - 16.0f - tagW, cy + 26.0f, where, -1711803926, 0x26FFFFFF);
            this.app.hits.add(cx, cy, cellW, 52.0f, new Runnable(){

                @Override
                public void run() {
                    SettingsView.this.jump(row);
                }
            });
        }
        d.unclip();
        this.app.hits.unclip();
        int lines = (found.size() + cols - 1) / cols;
        this.maxScroll = Math.max(0.0f, (float)lines * 64.0f - 12.0f - height);
    }

    private void jump(OptRow row) {
        this.section = SettingsView.group(row.section());
        this.flash = this.jumpTo = SettingsView.key(row);
        this.flashUntil = System.nanoTime() + 1600000000L;
        this.query.setLength(0);
        this.scrollY = 0.0f;
    }

    private void page(Ds d, float x, float y, float column, float height) {
        boolean picker;
        String open = this.shown();
        ArrayList<OptRow> list = new ArrayList<OptRow>();
        for (OptRow row : this.rows) {
            if (!SettingsView.group(row.section()).equals(open)) continue;
            list.add(row);
        }
        float step = 60.0f;
        if (this.jumpTo != null) {
            for (int i = 0; i < list.size(); ++i) {
                if (!SettingsView.key((OptRow)list.get(i)).equals(this.jumpTo)) continue;
                this.scrollY = Math.max(0.0f, (float)i * step - height / 3.0f);
            }
            this.jumpTo = null;
        }
        float lead = (picker = MILLIDA.equals(open)) ? 76.0f : 0.0f;
        float content = lead + (float)list.size() * step - 8.0f;
        this.maxScroll = Math.max(0.0f, content - height);
        this.scrollY = Math.min(this.scrollY, this.maxScroll);
        d.clip(x - 4.0f, y - 4.0f, column + 8.0f, height + 8.0f);
        this.app.hits.clip(x, y, column, height);
        boolean flashing = this.flash != null && System.nanoTime() < this.flashUntil;
        for (int i = 0; i < list.size(); ++i) {
            OptRow row = (OptRow)list.get(i);
            float cy = y + lead + (float)i * step - this.scrollY;
            if (cy + 52.0f < y || cy > y + height) continue;
            this.optionRow(d, row, x, cy, column, flashing && SettingsView.key(row).equals(this.flash));
        }
        if (picker) {
            this.backgroundRow(d, x, y - this.scrollY, column);
        }
        d.unclip();
        this.app.hits.unclip();
        if (list.isEmpty() && !picker) {
            d.textMidCentered(MenuLang.text("menu23.osec.none"), x + column / 2.0f, y + 60.0f, Ds.TEXT, 15.0f, 1727525354);
        }
    }

    private void backgroundRow(Ds d, float x, float y, float w) {
        String shown = MenuBackground.effective(this.app.prefs);
        boolean hover = this.app.hits.over(x, y, w, 68.0f);
        d.plate(x, y, w, 68.0f, 5.0f, hover ? -433578213 : -871100659, hover ? 1207952584 : 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.textMid(MenuLang.text("menu23.set.bg"), x + 16.0f, y + 34.0f, Ds.BOLD, 16.0f, -527894);
        float bw = Math.max(120.0f, d.measure(MenuLang.text("menu23.bg.pick"), Ds.BOLD, 15.0f) + 40.0f);
        float bx = x + w - 12.0f - bw;
        Kit.button(d, this.app.hits, bx, y + 14.0f, bw, 40.0f, MenuLang.text("menu23.bg.pick"), null, Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                SettingsView.this.openPicker();
            }
        });
        String name = MenuLang.text(SettingsView.nameKey(shown));
        float nw = Math.min(200.0f, d.measure(name, Ds.BOLD, 15.0f));
        float nx = bx - 16.0f - nw;
        d.textMid(d.fit(name, Ds.BOLD, 15.0f, 200.0f), nx, y + 34.0f, Ds.BOLD, 15.0f, -527894);
        float pw = 80.0f;
        float ph = 50.0f;
        float pxl = nx - 14.0f - pw;
        if (pxl > x + 200.0f) {
            MenuBackground.preview(d, shown, pxl, y + (68.0f - ph) / 2.0f, pw, ph, System.currentTimeMillis());
            d.ring(pxl, y + (68.0f - ph) / 2.0f, pw, ph, 0.0f, 1.0f, 570418376);
        }
        this.app.hits.add(x, y, w, 68.0f, new Runnable(){

            @Override
            public void run() {
                SettingsView.this.openPicker();
            }
        });
    }

    private void openPicker() {
        this.picking = true;
        this.pickScroll = 0.0f;
    }

    static String nameKey(String id) {
        for (String[] choice : MenuBackground.CHOICES) {
            if (!choice[0].equals(id)) continue;
            return choice[1];
        }
        return "menu23.bg.millida";
    }

    private void picker(Ds d, float px, float top, float pw, float ph) {
        float x = px + 24.0f;
        float w = pw - 48.0f;
        float y = top + 20.0f;
        d.textMid(MenuLang.text("menu23.set.bg"), x, y + 24.0f, Ds.BOLD, 22.0f, -527894);
        final boolean auto = this.app.prefs.backgroundAuto();
        String autoText = MenuLang.text("menu23.bg.auto");
        float aw = d.measure(autoText, Ds.BOLD, 15.0f) + 28.0f + 44.0f + 12.0f;
        float ax = x + w - aw;
        boolean autoHover = this.app.hits.over(ax, y, aw, 48.0f);
        d.plate(ax, y, aw, 48.0f, 5.0f, autoHover ? -433578213 : -871100659, 570418376, 2.0f, 0, 0.0f, 0, 0.0f);
        d.textMid(autoText, ax + 14.0f, y + 24.0f, Ds.BOLD, 15.0f, -527894);
        Kit.lever(d, ax + aw - 14.0f - 44.0f, y + 10.0f, auto);
        this.app.hits.add(ax, y, aw, 48.0f, new Runnable(){

            @Override
            public void run() {
                ((SettingsView)SettingsView.this).app.prefs.backgroundAuto(!auto);
            }
        });
        float footer = 84.0f;
        float room = top + ph - footer - (y += 68.0f);
        int cols = w >= 880.0f ? 4 : (w >= 600.0f ? 3 : 2);
        float gap = 16.0f;
        float cw = (w - gap * (float)(cols - 1)) / (float)cols;
        int lines = (MenuBackground.CHOICES.length + cols - 1) / cols;
        float labelH = 58.0f;
        float picH = Math.min(cw * 10.0f / 16.0f, Math.max(96.0f, (room - gap * (float)(lines - 1)) / (float)lines - labelH - 4.0f));
        float ch = picH + 4.0f + labelH;
        this.pickMax = Math.max(0.0f, (float)lines * ch + (float)(lines - 1) * gap + 4.0f - room);
        this.pickScroll = Math.min(this.pickScroll, this.pickMax);
        d.clip(px + 2.0f, y - 4.0f, pw - 4.0f, room + 4.0f);
        this.app.hits.clip(px + 2.0f, y - 4.0f, pw - 4.0f, room + 4.0f);
        String season = MenuBackground.seasonNow();
        String shown = MenuBackground.effective(this.app.prefs);
        long now = System.currentTimeMillis();
        for (int i = 0; i < MenuBackground.CHOICES.length; ++i) {
            final String id = MenuBackground.CHOICES[i][0];
            float cx = x + (float)(i % cols) * (cw + gap);
            float cy = y + (float)(i / cols) * (ch + gap) - this.pickScroll;
            boolean on = id.equals(shown);
            boolean hover = this.app.hits.over(cx, cy, cw, ch);
            d.plate(cx, cy + (hover ? -2.0f : 0.0f), cw, ch, 10.0f, on ? -619570672 : (hover ? -433578213 : -871100659), on ? -10566067 : (hover ? 1207952584 : 570418376), 2.0f, 0, 0.0f, 0, 0.0f);
            float lift = hover ? -2.0f : 0.0f;
            MenuBackground.preview(d, id, cx + 2.0f, cy + 2.0f + lift, cw - 4.0f, picH, now);
            if (on) {
                d.notch(cx + cw - 36.0f, cy + 8.0f + lift, 28.0f, 28.0f, 4.0f, -10566067);
                d.icon("check", cx + cw - 31.0f, cy + 13.0f + lift, 18.0f, -16375539);
            }
            if (auto && id.equals(season)) {
                String tag = MenuLang.text("menu23.bg.byseason");
                float tw = d.measure(tag, Ds.BOLD, 11.0f) + 14.0f;
                d.notch(cx + 8.0f, cy + 8.0f + lift, tw, 22.0f, 3.0f, -10566067);
                d.textMid(tag, cx + 15.0f, cy + 19.0f + lift, Ds.BOLD, 11.0f, -16375539);
            }
            d.textMid(d.fit(MenuLang.text(MenuBackground.CHOICES[i][1]), Ds.BOLD, 16.0f, cw - 28.0f), cx + 14.0f, cy + picH + 4.0f + 20.0f + lift, Ds.BOLD, 16.0f, on ? -10566067 : -527894);
            d.textMid(d.fit(MenuLang.text(MenuBackground.CHOICES[i][2]), Ds.TEXT, 13.0f, cw - 28.0f), cx + 14.0f, cy + picH + 4.0f + 42.0f + lift, Ds.TEXT, 13.0f, -1711803926);
            this.app.hits.add(cx, cy, cw, ch, new Runnable(){

                @Override
                public void run() {
                    MenuBackground.pick(((SettingsView)SettingsView.this).app.prefs, id);
                }
            });
        }
        d.unclip();
        this.app.hits.unclip();
        d.rect(px + 2.0f, top + ph - footer, pw - 4.0f, 2.0f, 570418376);
        String done = MenuLang.text("menu23.bg.done");
        float bw = Math.max(140.0f, d.measure(done, Ds.BOLD, 16.0f) + 48.0f);
        Kit.button(d, this.app.hits, px + pw - 24.0f - bw, top + ph - footer + 16.0f, bw, 52.0f, done, null, Kit.Look.GREEN, true, new Runnable(){

            @Override
            public void run() {
                SettingsView.this.picking = false;
            }
        });
    }

    private void optionRow(Ds d, final OptRow row, float x, float y, float w, boolean ring) {
        boolean hover = this.app.hits.over(x, y, w, 52.0f);
        int edge = ring || row.listening() ? -10566067 : (hover ? 1207952584 : 570418376);
        d.plate(x, y, w, 52.0f, 5.0f, hover ? -433578213 : -871100659, edge, ring ? 3.0f : 2.0f, 0, 0.0f, 0, 0.0f);
        float right = x + w - 16.0f;
        switch (row.kind()) {
            case 0: {
                d.textMid(d.fit(row.name(), Ds.BOLD, 16.0f, w - 96.0f), x + 16.0f, y + 26.0f, Ds.BOLD, 16.0f, -527894);
                Kit.lever(d, right - 44.0f, y + 14.0f, row.on());
                this.app.hits.add(x, y, w, 52.0f, new Runnable(){

                    @Override
                    public void run() {
                        row.click();
                    }
                });
                break;
            }
            case 1: {
                String value = row.value();
                float vw = d.measure(value, Ds.BOLD, 14.0f);
                d.textMid(d.fit(row.name(), Ds.BOLD, 15.0f, w - vw - 48.0f), x + 16.0f, y + 17.0f, Ds.BOLD, 15.0f, -527894);
                d.textMid(value, right - vw, y + 17.0f, Ds.BOLD, 14.0f, -10566067);
                float tx = x + 16.0f;
                float tw = w - 32.0f;
                d.rect(tx, y + 35.0f, tw, 6.0f, 0x66000000);
                d.rect(tx, y + 35.0f, tw * row.fraction(), 6.0f, -10566067);
                d.plate(tx + tw * row.fraction() - 5.0f, y + 29.0f, 10.0f, 18.0f, 2.0f, -2501426, 0, 0.0f, 0, 0.0f, 0, 0.0f);
                final float fx = tx;
                final float fw = tw;
                this.app.hits.add(x, y, w, 52.0f, new Runnable(){

                    @Override
                    public void run() {
                        SettingsView.this.dragRow = row;
                        SettingsView.this.trackX = fx;
                        SettingsView.this.trackW = fw;
                        row.set((((SettingsView)SettingsView.this).app.hits.mouseX() - fx) / fw);
                    }
                });
                break;
            }
            case 2: {
                String text = row.listening() ? MenuLang.text("menu23.osec.press") : row.value();
                float kw = Math.min(w * 0.45f, Math.max(96.0f, d.measure(text, Ds.BOLD, 14.0f) + 32.0f));
                d.textMid(d.fit(row.name(), Ds.BOLD, 16.0f, w - kw - 40.0f), x + 16.0f, y + 26.0f, Ds.BOLD, 16.0f, -527894);
                Kit.button(d, this.app.hits, right - kw + 8.0f, y + 8.0f, kw, 36.0f, text, null, row.listening() ? Kit.Look.GREEN : Kit.Look.DARK, true, new Runnable(){

                    @Override
                    public void run() {
                        row.click();
                    }
                });
                break;
            }
            default: {
                String value = row.value();
                float vw = Math.min(w * 0.45f, d.measure(value, Ds.BOLD, 15.0f));
                d.textMid(d.fit(row.name(), Ds.BOLD, 16.0f, w - vw - 48.0f), x + 16.0f, y + 26.0f, Ds.BOLD, 16.0f, -527894);
                d.textMid(d.fit(value, Ds.BOLD, 15.0f, w * 0.45f), right - vw, y + 26.0f, Ds.BOLD, 15.0f, -1711803926);
                this.app.hits.add(x, y, w, 52.0f, new Runnable(){

                    @Override
                    public void run() {
                        ((SettingsView)SettingsView.this).app.host.openVanilla(row.section().equals("video") ? "video" : "all");
                    }
                });
                break;
            }
        }
    }

    List<OptRow> search(String words) {
        ArrayList<OptRow> out = new ArrayList<OptRow>();
        String q = SettingsView.norm(words).trim();
        if (q.isEmpty() || this.rows == null) {
            return out;
        }
        for (String[] entry : SIDE) {
            for (OptRow row : this.rows) {
                if (!SettingsView.group(row.section()).equals(entry[0]) || !this.haystack(row).contains(q)) continue;
                out.add(row);
            }
        }
        return out;
    }

    private String haystack(OptRow row) {
        StringBuilder all = new StringBuilder();
        all.append(row.name()).append(' ').append(row.id()).append(' ').append(SettingsView.label(SettingsView.group(row.section())));
        String id = row.id();
        for (String[] words : WORDS) {
            if (!id.startsWith(words[0]) && !id.equals(words[0]) && (!words[0].equals("chat") || !"chat".equals(row.section()))) continue;
            all.append(' ').append(words[1]);
        }
        return SettingsView.norm(all.toString());
    }

    static String norm(String text) {
        return text.toLowerCase(Locale.ROOT).replace('\u0451', '\u0435');
    }

    private static String group(String rowSection) {
        return "keys".equals(rowSection) ? "controls" : rowSection;
    }

    private static String label(String id) {
        for (String[] entry : SIDE) {
            if (!entry[0].equals(id)) continue;
            return MenuLang.text(entry[2]);
        }
        return id;
    }

    private static String key(OptRow row) {
        return row.section() + "/" + (row.id().isEmpty() ? row.name() : row.id());
    }

    private OptRow find(String id) {
        for (OptRow row : this.rows) {
            if (!id.equals(row.id())) continue;
            return row;
        }
        return null;
    }

    private void up() {
        if (this.picking) {
            this.picking = false;
        } else if (this.query.length() > 0) {
            this.query.setLength(0);
            this.scrollY = 0.0f;
        } else {
            this.app.back();
        }
    }

    boolean escape() {
        if (this.picking || this.query.length() > 0) {
            this.up();
            return true;
        }
        return false;
    }

    boolean scroll(float amount) {
        if (this.picking) {
            this.pickScroll = Math.max(0.0f, Math.min(this.pickMax, this.pickScroll - amount * 60.0f));
            return true;
        }
        this.scrollY = Math.max(0.0f, Math.min(this.maxScroll, this.scrollY - amount * 60.0f));
        return true;
    }

    boolean type(char character) {
        if (character < ' ' || this.query.length() > 32) {
            return false;
        }
        this.query.append(character);
        this.scrollY = 0.0f;
        return true;
    }

    boolean key(int code, boolean control) {
        if (control && code == 70) {
            this.scrollY = 0.0f;
            return true;
        }
        if (code == 259 && this.query.length() > 0) {
            this.query.setLength(this.query.length() - 1);
            return true;
        }
        return false;
    }

    boolean drag(float designX) {
        if (this.dragRow == null) {
            return false;
        }
        this.dragRow.set((designX - this.trackX) / this.trackW);
        return true;
    }

    void release() {
        this.dragRow = null;
    }

    void picking(boolean value) {
        this.picking = value;
    }

    String section() {
        return this.section;
    }

    void query(String words) {
        this.query.setLength(0);
        this.query.append(words);
        this.section = null;
        this.scrollY = 0.0f;
    }

    private final class PrefRow
    implements OptRow {
        private final String section;
        private final String id;
        private final String name;
        private final boolean menu;

        PrefRow(String section, String id, String name, boolean menu) {
            this.section = section;
            this.id = id;
            this.name = name;
            this.menu = menu;
        }

        @Override
        public String section() {
            return this.section;
        }

        @Override
        public String id() {
            return this.id;
        }

        @Override
        public String name() {
            return MenuLang.text(this.name);
        }

        @Override
        public String value() {
            return "";
        }

        @Override
        public int kind() {
            return 0;
        }

        @Override
        public float fraction() {
            return 0.0f;
        }

        @Override
        public void set(float fraction) {
        }

        @Override
        public void click() {
            if (this.menu) {
                boolean now = !((SettingsView)SettingsView.this).app.prefs.millidaMenu();
                ((SettingsView)SettingsView.this).app.prefs.millidaMenu(now);
                if (!now) {
                    ((SettingsView)SettingsView.this).app.host.showVanillaTitle();
                }
            } else if ("millida.bgauto".equals(this.id)) {
                ((SettingsView)SettingsView.this).app.prefs.backgroundAuto(!((SettingsView)SettingsView.this).app.prefs.backgroundAuto());
            } else {
                ((SettingsView)SettingsView.this).app.prefs.motion(!((SettingsView)SettingsView.this).app.prefs.motion());
            }
        }

        @Override
        public boolean on() {
            if (this.menu) {
                return ((SettingsView)SettingsView.this).app.prefs.millidaMenu();
            }
            return "millida.bgauto".equals(this.id) ? ((SettingsView)SettingsView.this).app.prefs.backgroundAuto() : ((SettingsView)SettingsView.this).app.prefs.motion();
        }

        @Override
        public boolean listening() {
            return false;
        }
    }

    private final class LookRow
    implements OptRow {
        private final String id;
        private final String name;
        private final int kind;

        LookRow(String id, String name, int kind) {
            this.id = id;
            this.name = name;
            this.kind = kind;
        }

        private HudSettings settings() {
            Hud hud = HudHooks.hud();
            return hud == null ? null : hud.settings();
        }

        private void save() {
            Hud hud = HudHooks.hud();
            if (hud != null) {
                hud.save();
            }
        }

        @Override
        public String section() {
            return SettingsView.LOOK;
        }

        @Override
        public String id() {
            return this.id;
        }

        @Override
        public String name() {
            return MenuLang.text(this.name);
        }

        @Override
        public String value() {
            HudSettings s = this.settings();
            if (s == null) {
                return "-";
            }
            if ("look.theme".equals(this.id)) {
                return MenuLang.themeName(Themes.get(s.theme()));
            }
            if ("look.font".equals(this.id)) {
                return MenuLang.fontName(Type.Family.of(s.font()));
            }
            if ("look.scale".equals(this.id)) {
                return s.menuScale() + "%";
            }
            for (String[] each : LANGUAGES) {
                if (!each[0].equals(s.language())) continue;
                return each[0].isEmpty() ? MenuLang.text(each[1]) : each[1];
            }
            return s.language();
        }

        @Override
        public int kind() {
            return this.kind;
        }

        @Override
        public float fraction() {
            HudSettings s = this.settings();
            if (s == null) {
                return 0.0f;
            }
            return (float)(s.menuScale() - 80) / 40.0f;
        }

        @Override
        public void set(float fraction) {
            HudSettings s = this.settings();
            if (s != null) {
                float f = Math.max(0.0f, Math.min(1.0f, fraction));
                s.menuScale(Math.round(80.0f + f * 40.0f));
                this.save();
            }
        }

        @Override
        public void click() {
            HudSettings s = this.settings();
            if (s == null) {
                return;
            }
            if ("look.theme".equals(this.id)) {
                List<Theme> all = Themes.all();
                int at = 0;
                for (int i = 0; i < all.size(); ++i) {
                    if (!all.get(i).id().equals(s.theme())) continue;
                    at = i;
                }
                s.pickTheme(all.get((at + 1) % all.size()).id());
            } else if ("look.font".equals(this.id)) {
                Type.Family[] all = Type.Family.values();
                int at = Type.Family.of(s.font()).ordinal();
                s.font(all[(at + 1) % all.length].id);
            } else if ("look.lang".equals(this.id)) {
                int at = 0;
                for (int i = 0; i < LANGUAGES.length; ++i) {
                    if (!LANGUAGES[i][0].equals(s.language())) continue;
                    at = i;
                }
                for (int step = 1; step <= LANGUAGES.length; ++step) {
                    String next = LANGUAGES[(at + step) % LANGUAGES.length][0];
                    if (!next.isEmpty() && !"ru_ru".equals(next) && Lang.table(next).isEmpty()) continue;
                    s.language(next);
                    break;
                }
            }
            this.save();
        }

        @Override
        public boolean on() {
            return false;
        }

        @Override
        public boolean listening() {
            return false;
        }
    }

    private final class RadioRow
    implements OptRow {
        private final String id;
        private final String name;
        private final int kind;

        RadioRow(String id, String name, int kind) {
            this.id = id;
            this.name = name;
            this.kind = kind;
        }

        private MusicPlayer player() {
            return Music.player();
        }

        @Override
        public String section() {
            return SettingsView.RADIO;
        }

        @Override
        public String id() {
            return this.id;
        }

        @Override
        public String name() {
            return MenuLang.text(this.name);
        }

        @Override
        public String value() {
            MusicPlayer p = this.player();
            if ("radio.volume".equals(this.id)) {
                return (p == null ? 0 : p.prefs().volume()) + "%";
            }
            if ("radio.station".equals(this.id)) {
                Station station;
                Station station2 = station = p == null ? null : p.station();
                if (station == null && p != null && !p.catalog().stations().isEmpty()) {
                    station = p.catalog().stations().get(0);
                }
                return station == null ? "-" : station.name;
            }
            return "";
        }

        @Override
        public int kind() {
            return this.kind;
        }

        @Override
        public float fraction() {
            MusicPlayer p = this.player();
            return p == null ? 0.0f : (float)p.prefs().volume() / 100.0f;
        }

        @Override
        public void set(float fraction) {
            MusicPlayer p = this.player();
            if (p != null) {
                p.prefs().volume(Math.max(0, Math.min(100, Math.round(fraction * 100.0f))));
            }
        }

        @Override
        public void click() {
            if ("radio.station".equals(this.id)) {
                MusicPlayer p = this.player();
                if (p == null || p.catalog().stations().isEmpty()) {
                    return;
                }
                List<Station> all = p.catalog().stations();
                int at = all.indexOf(p.station());
                p.select(all.get((at + 1) % all.size()));
            } else if ("radio.menu".equals(this.id)) {
                ((SettingsView)SettingsView.this).app.prefs.radioMenu(!((SettingsView)SettingsView.this).app.prefs.radioMenu());
            } else if ("radio.world".equals(this.id)) {
                ((SettingsView)SettingsView.this).app.prefs.radioWorld(!((SettingsView)SettingsView.this).app.prefs.radioWorld());
            } else if ("radio.off".equals(this.id)) {
                ((SettingsView)SettingsView.this).app.prefs.radioOff(!((SettingsView)SettingsView.this).app.prefs.radioOff());
            }
        }

        @Override
        public boolean on() {
            if ("radio.menu".equals(this.id)) {
                return ((SettingsView)SettingsView.this).app.prefs.radioMenu();
            }
            if ("radio.world".equals(this.id)) {
                return ((SettingsView)SettingsView.this).app.prefs.radioWorld();
            }
            return "radio.off".equals(this.id) && ((SettingsView)SettingsView.this).app.prefs.radioOff();
        }

        @Override
        public boolean listening() {
            return false;
        }
    }
}

