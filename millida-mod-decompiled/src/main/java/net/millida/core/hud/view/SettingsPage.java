/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.cloud.CloudConfigs;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PlusMark;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.theme.Themes;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HubFrame;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.KeyMap;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.ScrollPane;
import net.millida.core.i18n.Lang;
import net.millida.core.menu.MenuPrefs;
import net.millida.core.quick.Quick;
import net.millida.core.sound.UiSounds;
import net.millida.core.voice.VoiceHooks;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class SettingsPage
extends MenuPage {
    static final String MENU_KEY = "key.millida.hud";
    static final float CARD_GAP = 14.0f;
    static final float PAD = 16.0f;
    static final float ROW_GAP = 16.0f;
    static final float CONFIG_ROW = 68.0f;
    private boolean capturingKey;
    private boolean cloudAsked;
    private final KeyMap keyMap = new KeyMap();
    private final ScrollPane lookPane = this.pane();
    private final ScrollPane menuPane = this.pane();
    private final HudMenu.Slider scaleSlider;
    private final HudMenu.Slider magnetSlider;
    private final HudMenu.Slider inertiaSlider;
    private final HudMenu.Slider cornersSlider;
    private int section = 1;
    private String renaming;
    private final StringBuilder draft = new StringBuilder();
    private String picking;
    private final int[] lastButton = new int[4];
    private int bandTop;
    private int bandBottom;

    SettingsPage(HudMenu menu) {
        super(menu);
        this.scaleSlider = new HudMenu.Slider("s:scale"){

            @Override
            void set(float fraction) {
                HudSettings settings = SettingsPage.this.hud.settings();
                int span = 40;
                settings.menuScale(80 + Math.round(fraction * (float)span));
            }
        };
        this.magnetSlider = new HudMenu.Slider("s:magnet"){

            @Override
            void set(float fraction) {
                int span = 14;
                SettingsPage.this.hud.settings().magnet(2 + Math.round(fraction * (float)span));
            }
        };
        this.cornersSlider = new HudMenu.Slider("s:corners"){

            @Override
            void set(float fraction) {
                int span = 200;
                SettingsPage.this.hud.settings().corners(0 + Math.round(fraction * (float)span));
            }
        };
        this.inertiaSlider = new HudMenu.Slider("s:inertia"){

            @Override
            void set(float fraction) {
                int span = 90;
                SettingsPage.this.hud.settings().inertiaStrength(10 + Math.round(fraction * (float)span));
            }
        };
    }

    @Override
    void render(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        MenuLook look = this.menu.look();
        boolean modal = this.picking != null;
        int mx = modal ? -100000 : mouseX;
        int my = modal ? -100000 : mouseY;
        this.menu.pills(canvas, "settings", x, top, new String[]{Lang.tr("menu.settings.tab_profiles"), Lang.tr("menu.settings.tab_general"), Lang.tr("menu.settings.tab_controls")}, new String[]{"pf-crown", "sec-screen", "pf-keys"}, this.section, mx, my, now, new HudMenu.Pick(){

            @Override
            public void pick(int index) {
                if (SettingsPage.this.section != index) {
                    SettingsPage.this.scroll = 0;
                    SettingsPage.this.resetPanes();
                    UiSounds.tab();
                }
                SettingsPage.this.section = index;
                SettingsPage.this.renaming = null;
            }
        });
        int body = top + look.ui(36.0f) + look.ui(14.0f);
        if (this.section == 0) {
            this.profiles(canvas, theme, look, x, body, width, bottom, mx, my, now);
        } else if (this.section == 1) {
            this.scrollMax = 0;
            int leftW = Math.round(((float)width - look.u(14.0f)) / 2.0f);
            this.appearance(canvas, theme, look, x, body, leftW, bottom, mx, my, now, 0);
            this.appearance(canvas, theme, look, x + leftW + look.ui(14.0f), body, width - leftW - look.ui(14.0f), bottom, mx, my, now, 1);
        } else {
            this.controls(canvas, theme, look, x, body, width, bottom, mx, my, now);
        }
        if (this.picking != null) {
            this.iconPicker(canvas, look, x, top, width, bottom, mouseX, mouseY, now);
        }
    }

    private void profiles(HudCanvas canvas, Theme theme, MenuLook look, int x, int top, int width, int bottom, int mouseX, int mouseY, long now) {
        final HudSettings settings = this.hud.settings();
        final CloudConfigs clouds = HudMenu.clouds();
        if (!(clouds == null || clouds.known() || clouds.busy() || this.cloudAsked)) {
            this.cloudAsked = true;
            clouds.refresh(this.report(null));
        }
        if (this.renaming != null) {
            this.hits.add(-100000, -100000, 200000, 200000, new Runnable(){

                @Override
                public void run() {
                    SettingsPage.this.finishRename(true);
                }
            });
        }
        canvas.clip(x - look.ui(4.0f), top, x + width + look.ui(4.0f), bottom);
        this.bandTop = top;
        this.bandBottom = bottom;
        boolean inside = mouseY >= top && mouseY < bottom;
        int mx = inside ? mouseX : -100000;
        int my = inside ? mouseY : -100000;
        float y = top - this.scroll;
        final String active = settings.activeProfile();
        float heroH = look.u(132.0f);
        float heroW = (float)width - look.u(10.0f);
        this.card(canvas, look, x, y, heroW, heroH, true, 0.0f);
        float icon = look.u(88.0f);
        float iconX = (float)x + look.u(22.0f);
        float iconY = y + (heroH - icon) / 2.0f;
        Gfx.circle(canvas, iconX + icon / 2.0f, iconY + icon / 2.0f, icon * 0.62f, 442418765);
        PxArt.icon(canvas, settings.profileIcon(active), iconX, iconY, icon, false, -1);
        boolean iconOver = Hits.over(mx, my, Math.round(iconX), Math.round(iconY), Math.round(icon), Math.round(icon));
        if (this.menu.hover("pf:heroicon", iconOver, now) > 0.01f) {
            Gfx.pushAlpha(this.menu.hover("pf:heroicon", iconOver, now));
            PxArt.icon(canvas, look.modern ? "mo-image" : "image", iconX + icon - look.u(20.0f), iconY + icon - look.u(20.0f), look.u(20.0f), true, -1);
            Gfx.popAlpha();
        }
        this.hit(iconX, iconY, icon, icon, new Runnable(){

            @Override
            public void run() {
                SettingsPage.this.picking = active;
            }
        });
        float tx = iconX + icon + look.u(24.0f);
        Type.draw(canvas, Lang.tr("menu.profiles.in_use"), tx, y + look.u(22.0f), Type.Face.BOLD, look.u(12.0f), MenuLook.ACCENT);
        float nameSize = look.u(24.0f);
        if (active.equals(this.renaming)) {
            look.field(canvas, tx, y + look.u(40.0f), look.u(380.0f), look.u(40.0f), this.draft.toString(), Lang.tr("menu.profiles.name"), true, now);
        } else {
            String name = HudMenu.fitBold(canvas, HudSettings.shown(active), heroW - (tx - (float)x) - look.u(330.0f), nameSize);
            Type.draw(canvas, name, tx, y + look.u(42.0f), Type.Face.BOLD, nameSize, -1183762);
        }
        Type.draw(canvas, SettingsPage.modules(settings.enabledCount(active)), tx, y + look.u(84.0f), Type.Face.REGULAR, look.u(13.0f), -1460801554);
        float bh = look.u(38.0f);
        float bx = (float)x + heroW - look.u(18.0f);
        float by = y + heroH - look.u(18.0f) - bh;
        bx = this.heroButton(canvas, look, bx, by, bh, Lang.tr("menu.profiles.save_new"), "plus", MenuLook.Kind.GREEN, "pf:new", mx, my, now, new Runnable(){

            @Override
            public void run() {
                String made = settings.addProfile();
                if (made == null) {
                    SettingsPage.this.say(Lang.tr("menu.configs.limit"), System.currentTimeMillis());
                } else {
                    SettingsPage.this.hud.save();
                    SettingsPage.this.say(Lang.tr("menu.profiles.saved", made), System.currentTimeMillis());
                }
            }
        });
        bx = this.heroButton(canvas, look, bx - look.u(8.0f), by, bh, Lang.tr("menu.profiles.rename"), look.modern ? "mo-pencil" : "edit", MenuLook.Kind.DARK, "pf:rename", mx, my, now, new Runnable(){

            @Override
            public void run() {
                SettingsPage.this.startRename(active);
            }
        });
        if (clouds != null) {
            this.heroButton(canvas, look, bx - look.u(8.0f), by, bh, Lang.tr("menu.profiles.to_cloud"), "upload", MenuLook.Kind.DARK, "pf:up", mx, my, now, new Runnable(){

                @Override
                public void run() {
                    if (!clouds.busy()) {
                        clouds.upload(SettingsPage.this.report(Lang.tr("menu.configs.saved")));
                    }
                }
            });
        }
        look.caption(canvas, Lang.tr("menu.profiles.all"), x, y += heroH + look.u(20.0f));
        y += look.u(26.0f);
        List<String> names = settings.profileNames();
        int columns = 3;
        float gap = look.u(12.0f);
        float cardW = ((float)width - look.u(10.0f) - gap * (float)(columns - 1)) / (float)columns;
        float cardH = look.u(86.0f);
        for (int i = 0; i < names.size(); ++i) {
            float cx = (float)x + (float)(i % columns) * (cardW + gap);
            float cy = y + (float)(i / columns) * (cardH + gap);
            this.profileCard(canvas, look, settings, names.get(i), names.size() > 1, cx, cy, cardW, cardH, mx, my, now);
        }
        y += (float)((names.size() + columns - 1) / columns) * (cardH + gap) + look.u(14.0f);
        y = this.cloudRows(canvas, look, clouds, x, y, (float)width - look.u(10.0f), mx, my, now) + look.u(10.0f);
        canvas.unclip();
        int content = Math.round(y + (float)this.scroll - (float)top);
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        if (this.scrollMax > 0) {
            this.menu.scrollbarAt(canvas, theme, x + width - look.ui(4.0f), top, bottom - top, content, this.scroll);
        }
    }

    private void startRename(String name) {
        this.renaming = name;
        this.draft.setLength(0);
        this.draft.append(HudSettings.shown(name));
    }

    private void finishRename(boolean keep) {
        String name = this.renaming;
        this.renaming = null;
        if (!keep || name == null) {
            return;
        }
        HudSettings settings = this.hud.settings();
        if (settings.renameProfile(name, this.draft.toString())) {
            this.hud.save();
        } else if (!this.draft.toString().trim().equals(HudSettings.shown(name))) {
            this.say(Lang.tr("menu.profiles.name_taken"), System.currentTimeMillis());
        }
    }

    private void card(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, boolean on, float lit) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, look.u(16.0f), on ? -15260646 : MenuLook.mix(-15066339, -14671580, lit));
            Gfx.outline(canvas, x, y, w, h, look.u(16.0f), on ? look.u(2.0f) : Math.max(look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), on ? MenuLook.M_ON_RING : MenuLook.mix(0xFFFFFFF, 0x24FFFFFF, lit));
            return;
        }
        int fill = on ? -14730725 : MenuLook.mix(-14474201, -14013650, lit);
        Px.framed(canvas, x, y, w, h, look.u(5.0f), on ? MenuLook.ACCENT : MenuLook.mix(-13947599, -11907756, lit), look.u(2.0f), look.u(4.0f), fill, 0xFFFFFFF, look.u(2.0f), 0x59000000, look.u(4.0f));
    }

    private float heroButton(HudCanvas canvas, MenuLook look, float right, float y, float h, String text, String icon, MenuLook.Kind kind, String key, int mouseX, int mouseY, long now, Runnable action) {
        float size = look.u(13.0f);
        float i = look.u(14.0f);
        float w = Type.width(canvas, text, Type.Face.BOLD, size) + i + look.u(40.0f);
        float bx = right - w;
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(y), Math.round(w), Math.round(h));
        look.plate(canvas, bx, y, w, h, kind, this.menu.hover(key, over, now), false);
        float lift = look.modern ? 0.0f : look.u(1.0f);
        int ink = MenuLook.ink(kind);
        PxArt.icon(canvas, icon, bx + look.u(16.0f), y + (h - i) / 2.0f - lift, i, true, ink);
        Type.draw(canvas, text, bx + look.u(16.0f) + i + look.u(8.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) - lift, Type.Face.BOLD, size, ink);
        this.hit(bx, y, w, h, action);
        return bx;
    }

    private void profileCard(HudCanvas canvas, MenuLook look, final HudSettings settings, final String name, boolean removable, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        boolean active = name.equals(settings.activeProfile());
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("pf:card:" + name, over, now);
        this.card(canvas, look, x, y, w, h, active, lit);
        float icon = look.u(52.0f);
        float ix = x + look.u(16.0f);
        float iy = y + (h - icon) / 2.0f;
        PxArt.icon(canvas, settings.profileIcon(name), ix, iy, icon, false, -1);
        float tx = ix + icon + look.u(16.0f);
        float room = w - (tx - x) - look.u(16.0f);
        if (name.equals(this.renaming)) {
            look.field(canvas, tx, y + look.u(16.0f), room, look.u(32.0f), this.draft.toString(), Lang.tr("menu.profiles.name"), true, now);
        } else {
            Type.draw(canvas, HudMenu.fitBold(canvas, HudSettings.shown(name), room - look.u(60.0f) * lit, look.u(15.0f)), tx, y + look.u(20.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
        }
        String status = active ? Lang.tr("menu.configs.active") : SettingsPage.modules(settings.enabledCount(name));
        Type.draw(canvas, HudMenu.fitBold(canvas, status, room, look.u(12.0f)), tx, y + look.u(46.0f), active ? Type.Face.BOLD : Type.Face.REGULAR, look.u(12.0f), active ? MenuLook.ACCENT : -2131890194);
        this.hit(x, y, w, h, new Runnable(){

            @Override
            public void run() {
                if (!name.equals(settings.activeProfile())) {
                    settings.selectProfile(name);
                    SettingsPage.this.hud.save();
                    SettingsPage.this.say(Lang.tr("menu.profiles.switched", HudSettings.shown(name)), System.currentTimeMillis());
                }
            }
        });
        if (lit > 0.01f && !name.equals(this.renaming)) {
            Gfx.pushAlpha(lit);
            float b = look.u(26.0f);
            float bx = x + w - look.u(10.0f) - b;
            float by = y + look.u(10.0f);
            if (removable) {
                this.miniAction(canvas, look, bx, by, b, look.modern ? "mo-trash" : "trash", "pf:del:" + name, mouseX, mouseY, now, new Runnable(){

                    @Override
                    public void run() {
                        if (settings.removeProfile(name)) {
                            SettingsPage.this.hud.save();
                        }
                    }
                });
                bx -= b + look.u(4.0f);
            }
            this.miniAction(canvas, look, bx, by, b, look.modern ? "mo-image" : "image", "pf:pic:" + name, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    SettingsPage.this.picking = name;
                }
            });
            this.miniAction(canvas, look, bx -= b + look.u(4.0f), by, b, look.modern ? "mo-pencil" : "edit", "pf:ren:" + name, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    SettingsPage.this.startRename(name);
                }
            });
            Gfx.popAlpha();
        }
    }

    private void miniAction(HudCanvas canvas, MenuLook look, float x, float y, float b, String icon, String key, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(b), Math.round(b));
        look.iconPlate(canvas, x, y, b, b, this.menu.hover(key, over, now), false);
        float i = b * 0.56f;
        PxArt.icon(canvas, icon, x + (b - i) / 2.0f, y + (b - i) / 2.0f, i, true, -1183762);
        this.hit(x, y, b, b, action);
    }

    private void iconPicker(HudCanvas canvas, MenuLook look, int x, int top, int width, int bottom, int mouseX, int mouseY, long now) {
        final HudSettings settings = this.hud.settings();
        final String name = this.picking;
        this.bandTop = -100000;
        this.bandBottom = 100000;
        this.hits.add(-100000, -100000, 200000, 200000, new Runnable(){

            @Override
            public void run() {
                SettingsPage.this.picking = null;
            }
        });
        String[] icons = HudSettings.PROFILE_ICONS;
        int columns = 6;
        float cell = look.u(64.0f);
        float gap = look.u(10.0f);
        float pad = look.u(22.0f);
        float w = (float)columns * cell + (float)(columns - 1) * gap + pad * 2.0f;
        int rows = (icons.length + columns - 1) / columns;
        float h = pad * 2.0f + look.u(36.0f) + (float)rows * cell + (float)(rows - 1) * gap;
        float px = (float)x + ((float)width - w) / 2.0f;
        float py = (float)top + ((float)(bottom - top) - h) / 2.0f;
        Gfx.rect(canvas, (float)x - look.u(40.0f), (float)top - look.u(160.0f), (float)width + look.u(80.0f), (float)(bottom - top) + look.u(200.0f), -1945433075);
        look.popup(canvas, px, py, w, h);
        this.hits.add(Math.round(px), Math.round(py), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
            }
        });
        Type.draw(canvas, Lang.tr("menu.profiles.pick_icon"), px + pad, py + pad, Type.Face.BOLD, look.u(16.0f), -1183762);
        String current = settings.profileIcon(name);
        for (int i = 0; i < icons.length; ++i) {
            final String icon = icons[i];
            float cx = px + pad + (float)(i % columns) * (cell + gap);
            float cy = py + pad + look.u(36.0f) + (float)(i / columns) * (cell + gap);
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(cell), Math.round(cell));
            float lit = this.menu.hover("pf:icon:" + icon, over, now);
            this.card(canvas, look, cx, cy, cell, cell, icon.equals(current), lit);
            float size = cell * 0.62f + cell * 0.08f * lit;
            PxArt.icon(canvas, icon, cx + (cell - size) / 2.0f, cy + (cell - size) / 2.0f, size, false, -1);
            this.hits.add(Math.round(cx), Math.round(cy), Math.round(cell), Math.round(cell), new Runnable(){

                @Override
                public void run() {
                    settings.profileIcon(name, icon);
                    SettingsPage.this.hud.save();
                    SettingsPage.this.picking = null;
                    UiSounds.click();
                }
            });
        }
    }

    private void controls(HudCanvas canvas, Theme theme, MenuLook look, int x, int top, int width, int bottom, int mouseX, int mouseY, long now) {
        look.panel(canvas, x, top, width, bottom - top);
        int clipTop = top + look.ui(2.0f);
        int clipBottom = bottom - look.ui(4.0f);
        canvas.clip(x + look.ui(2.0f), clipTop, x + width - look.ui(2.0f), clipBottom);
        this.bandTop = clipTop;
        this.bandBottom = clipBottom;
        boolean inside = mouseY >= clipTop && mouseY < clipBottom;
        int mx = inside ? mouseX : -100000;
        int my = inside ? mouseY : -100000;
        float pad = look.u(16.0f);
        float colGap = look.u(28.0f);
        float colW = ((float)width - pad * 2.0f - colGap) / 2.0f;
        float y = (float)top + pad - (float)this.scroll;
        if ("glfw".equals(this.hud.keySpace())) {
            look.caption(canvas, Lang.tr("menu.keymap.title"), (float)x + pad, y);
            y += look.u(30.0f);
            y = this.keyMap.draw(this.menu, canvas, look, (float)x + pad, y, (float)width - pad * 2.0f, KeyMap.uses(this.hud, this.host, now), this, mx, my, now) + look.u(16.0f);
        }
        look.caption(canvas, Lang.tr("menu.keys.millida"), (float)x + pad, y);
        y += look.u(30.0f);
        ArrayList<String[]> fixed = new ArrayList<String[]>();
        fixed.add(new String[]{Lang.tr("menu.keys.moment"), "F10"});
        fixed.add(new String[]{Lang.tr("menu.keys.record"), "F9"});
        fixed.add(new String[]{Lang.tr("menu.keys.pause"), "F7"});
        fixed.add(new String[]{Lang.tr("menu.keys.mark"), "F8"});
        fixed.add(new String[]{Lang.tr("menu.keys.language"), "Alt + L"});
        fixed.add(new String[]{Lang.tr("menu.keys.packs"), "Alt + P"});
        float rowH = look.u(42.0f);
        this.keyLine(canvas, look, (float)x + pad, y, colW, Lang.tr("menu.settings.menu_key"), this.capturingKey ? Lang.tr("menu.module.press_key") : SettingsPage.menuKeyName(), true, this.capturingKey, "keys:menu", mx, my, now, new Runnable(){

            @Override
            public void run() {
                SettingsPage.this.capturingKey = !SettingsPage.this.capturingKey;
            }
        });
        for (int i = 0; i < fixed.size(); ++i) {
            int slot = i + 1;
            float cx = (float)x + pad + (float)(slot % 2) * (colW + colGap);
            float cy = y + (float)(slot / 2) * rowH;
            this.keyLine(canvas, look, cx, cy, colW, ((String[])fixed.get(i))[0], ((String[])fixed.get(i))[1], false, false, "keys:f" + i, mx, my, now, null);
        }
        look.caption(canvas, Lang.tr("menu.keys.modules"), (float)x + pad, y += (float)((fixed.size() + 2) / 2) * rowH + look.u(16.0f));
        y += look.u(30.0f);
        int slot = 0;
        if (!this.hud.keySpace().isEmpty()) {
            for (final HudModule module : this.hud.registry().modules()) {
                if (!this.hud.listed(module) || !module.bindable()) continue;
                ModuleState state = this.hud.state(module.id());
                boolean waiting = this.menu.capturingKey(module.id(), null);
                String name = this.hud.keyName(state.toggleKey());
                String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
                float cx = (float)x + pad + (float)(slot % 2) * (colW + colGap);
                float cy = y + (float)(slot / 2) * rowH;
                this.keyLine(canvas, look, cx, cy, colW, ModuleText.name(module), key, true, waiting, "keys:m:" + module.id(), mx, my, now, new Runnable(){

                    @Override
                    public void run() {
                        SettingsPage.this.menu.captureKey(module.id(), null);
                    }
                });
                ++slot;
            }
        }
        look.caption(canvas, Lang.tr("menu.keys.inside"), (float)x + pad, y += (float)((slot + 1) / 2) * rowH + look.u(16.0f));
        y += look.u(30.0f);
        slot = 0;
        for (final HudModule module : this.hud.registry().modules()) {
            if (!this.hud.listed(module)) continue;
            ModuleState state = this.hud.state(module.id());
            for (final HudOption option : module.allOptions()) {
                if (!(option instanceof HudOption.Key) || !option.visible()) continue;
                boolean waiting = this.menu.capturingKey(module.id(), option.id);
                String name = this.hud.keyName(state.text(option.id));
                String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
                float cx = (float)x + pad + (float)(slot % 2) * (colW + colGap);
                float cy = y + (float)(slot / 2) * rowH;
                String label = ModuleText.name(module) + " \u00b7 " + ModuleText.option(module, option);
                this.keyLine(canvas, look, cx, cy, colW, label, key, true, waiting, "keys:o:" + module.id() + ":" + option.id, mx, my, now, new Runnable(){

                    @Override
                    public void run() {
                        SettingsPage.this.menu.captureKey(module.id(), option.id);
                    }
                });
                ++slot;
            }
        }
        canvas.unclip();
        int content = Math.round((y += (float)((slot + 1) / 2) * rowH + look.u(10.0f)) + (float)this.scroll - (float)top);
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        if (this.scrollMax > 0) {
            this.menu.scrollbarAt(canvas, theme, x + width - look.ui(10.0f), top, bottom - top, content, this.scroll);
        }
    }

    void showControls() {
        this.section = 2;
        this.scroll = 0;
    }

    void choose(int key) {
        this.keyMap.choose(key);
    }

    void useLine(HudCanvas canvas, MenuLook look, float x, float y, float w, String label, String key, boolean editable, boolean waiting, String id, int mouseX, int mouseY, long now, Runnable action) {
        this.keyLine(canvas, look, x, y, w, label, key, editable, waiting, id, mouseX, mouseY, now, action);
    }

    void keyHit(float x, float y, float w, float h, Runnable action) {
        this.hit(x, y, w, h, action);
    }

    private void keyLine(HudCanvas canvas, MenuLook look, float x, float y, float w, String label, String key, boolean editable, boolean waiting, String id, int mouseX, int mouseY, long now, Runnable action) {
        float h = look.u(34.0f);
        float size = look.u(13.0f);
        float kw = Type.width(canvas, key, Type.Face.BOLD, look.u(12.5f)) + look.u(28.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, label, w - kw - look.u(14.0f), size), x, y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, size), Type.Face.REGULAR, size, -1183762);
        float kx = x + w - kw;
        if (editable) {
            boolean over = Hits.over(mouseX, mouseY, Math.round(kx), Math.round(y), Math.round(kw), Math.round(h));
            look.button(canvas, kx, y, kw, h, key, waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, this.menu.hover(id, over, now), false, look.u(12.5f));
            this.hit(kx, y, kw, h, action);
        } else {
            look.keyCap(canvas, kx, y + look.u(3.0f), kw, h - look.u(6.0f), key, look.u(12.0f));
        }
        Gfx.rect(canvas, x, y + h + look.u(3.0f), w, look.u(1.0f), 0xDFFFFFF);
    }

    private void appearance(HudCanvas canvas, Theme theme, MenuLook look, int x, int top, int width, int bottom, int mouseX, int mouseY, long now, int part) {
        final HudSettings settings = this.hud.settings();
        look.panel(canvas, x, top, width, bottom - top);
        float cx = (float)x + look.u(16.0f);
        float cw = (float)width - look.u(32.0f);
        int clipTop = top + look.ui(2.0f);
        int clipBottom = bottom - look.ui(5.0f);
        canvas.clip(x + look.ui(2.0f), clipTop, x + width - look.ui(2.0f), clipBottom);
        this.bandTop = clipTop;
        this.bandBottom = clipBottom;
        boolean inside = mouseX >= x && mouseX < x + width && mouseY >= clipTop && mouseY < clipBottom;
        int mx = inside ? mouseX : -100000;
        int my = inside ? mouseY : -100000;
        float start = (float)top + look.u(16.0f);
        ScrollPane pane = part == 0 ? this.lookPane : this.menuPane;
        float y = start - (float)pane.offset();
        if (part == 0) {
            Quick.Control quick;
            Runnable allSettings;
            look.caption(canvas, Lang.tr("menu.settings.appearance"), cx, y);
            y += look.u(35.0f);
            if (Themes.get(settings.theme()).roundedCorners()) {
                boolean cornersShown = (y = this.accentRow(canvas, look, settings, cx, y, cw, mx, my, now) + look.u(16.0f)) + look.u(27.0f) >= (float)clipTop && y + look.u(51.0f) <= (float)clipBottom;
                y = this.sliderRow(canvas, look, Lang.tr("menu.settings.corners"), settings.corners() + "%", (float)(settings.corners() - 0) / 200.0f, this.cornersSlider, cx, y, cw, inside && cornersShown, now) + look.u(16.0f);
            }
            y = this.iconsRow(canvas, look, settings, cx, y, cw, mx, my, now) + look.u(16.0f);
            if (Themes.get(settings.theme()).roundedCorners()) {
                y = this.cornerStyleRow(canvas, look, settings, cx, y, cw, mx, my, now) + look.u(16.0f);
            }
            if ((allSettings = HudHooks.menuLook()) != null) {
                y = this.buttonLine(canvas, look, Lang.tr("menu.settings.menu_look"), Lang.tr("menu.settings.menu_look.open"), MenuLook.Kind.DARK, null, "s:all", cx, y, cw, mx, my, now, allSettings) + look.u(16.0f);
            }
            if ((quick = Quick.control()) != null) {
                y = this.buttonLine(canvas, look, Lang.tr("menu.settings.game_language"), Quick.name(quick.language()), MenuLook.Kind.DARK, null, "s:gamelang", cx, y, cw, mx, my, now, new Runnable(){

                    @Override
                    public void run() {
                        quick.openLanguages();
                    }
                }) + look.u(16.0f);
            }
        } else {
            MenuPrefs titlePrefs;
            look.caption(canvas, Lang.tr("menu.settings.menu"), cx, y);
            y += look.u(35.0f);
            y = this.keyRow(canvas, look, cx, y, cw, mx, my, now) + look.u(16.0f);
            HudModule sounds = this.hud.registry().get("ui_sounds");
            if (sounds != null && this.hud.listed(sounds)) {
                final ModuleState state = this.hud.state(sounds.id());
                y = this.switchLine(canvas, look, Lang.tr("menu.settings.sounds"), state.enabled(), "s:sounds", cx, y, cw, mx, my, now, new Runnable(){

                    @Override
                    public void run() {
                        state.enabled(!state.enabled());
                        SettingsPage.this.hud.save();
                    }
                }) + look.u(16.0f);
            }
            if ((titlePrefs = MenuPrefs.shared()).loaded()) {
                y = this.switchLine(canvas, look, Lang.tr("menu.settings.title_menu"), titlePrefs.millidaMenu(), "s:titlemenu", cx, y, cw, mx, my, now, new Runnable(){

                    @Override
                    public void run() {
                        titlePrefs.millidaMenu(!titlePrefs.millidaMenu());
                    }
                }) + look.u(16.0f);
            }
            y = this.buttonLine(canvas, look, Lang.tr("menu.settings.place_hud"), Lang.tr("menu.settings.open"), MenuLook.Kind.GREEN, null, "s:editor", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    SettingsPage.this.host.showEditor();
                }
            }) + look.u(16.0f);
            y = this.switchLine(canvas, look, Lang.tr("menu.settings.glue"), settings.glue(), "s:glue", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    settings.glue(!settings.glue());
                    SettingsPage.this.hud.save();
                }
            }) + look.u(16.0f);
            if (settings.glue()) {
                boolean magnetShown = y + look.u(27.0f) >= (float)clipTop && y + look.u(51.0f) <= (float)clipBottom;
                y = this.sliderRow(canvas, look, Lang.tr("menu.settings.magnet"), settings.magnet() + " px", (float)(settings.magnet() - 2) / 14.0f, this.magnetSlider, cx, y, cw, inside && magnetShown, now) + look.u(16.0f);
            }
            y = this.switchLine(canvas, look, Lang.tr("menu.settings.jelly"), settings.jelly(), "s:jelly", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    settings.jelly(!settings.jelly());
                    SettingsPage.this.hud.save();
                }
            }) + look.u(16.0f);
            y = this.switchLine(canvas, look, Lang.tr("menu.settings.inertia"), settings.inertia(), "s:inertia_on", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    settings.inertia(!settings.inertia());
                    SettingsPage.this.hud.save();
                }
            }) + look.u(16.0f);
            if (settings.inertia()) {
                boolean inertiaShown = y + look.u(27.0f) >= (float)clipTop && y + look.u(51.0f) <= (float)clipBottom;
                y = this.sliderRow(canvas, look, Lang.tr("menu.settings.inertia_strength"), settings.inertiaStrength() + "%", (float)(settings.inertiaStrength() - 10) / 90.0f, this.inertiaSlider, cx, y, cw, inside && inertiaShown, now) + look.u(16.0f);
            }
            this.menu.spot("settings:guide", cx, y, cw, look.u(38.0f));
            y = this.buttonLine(canvas, look, Lang.tr("menu.settings.guide"), Lang.tr("menu.settings.guide_again"), MenuLook.Kind.DARK, null, "s:guide", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    SettingsPage.this.menu.guide().startSetup(System.currentTimeMillis());
                }
            }) + look.u(16.0f);
            y = this.switchLine(canvas, look, Lang.tr("menu.settings.all"), settings.enabled(), "s:enabled", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    settings.enabled(!settings.enabled());
                    SettingsPage.this.hud.save();
                }
            }) + look.u(16.0f);
            y = this.switchLine(canvas, look, Lang.tr("menu.settings.low"), settings.lowQuality(), "s:low", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    settings.lowQuality(!settings.lowQuality());
                    SettingsPage.this.hud.save();
                }
            }) + look.u(16.0f);
            y = this.switchLine(canvas, look, Lang.tr("menu.settings.debug"), settings.hideInDebug(), "s:debug", cx, y, cw, mx, my, now, new Runnable(){

                @Override
                public void run() {
                    settings.hideInDebug(!settings.hideInDebug());
                    SettingsPage.this.hud.save();
                }
            }) + look.u(16.0f);
            float noteSize = look.u(10.0f);
            for (String line : HudMenu.wrapFace(canvas, Lang.tr("menu.settings.not_official"), cw, noteSize, Type.Face.REGULAR)) {
                Type.draw(canvas, line, cx, y, Type.Face.REGULAR, noteSize, -2131890194);
                y += noteSize * 1.4f;
            }
        }
        canvas.unclip();
        int content = Math.round(y + (float)pane.offset() - start);
        int visible = Math.round((float)clipBottom - look.u(16.0f) - start);
        pane.measure(content, visible);
        pane.area(x, clipTop, x + width, clipBottom);
        if (pane.max() > 0) {
            this.menu.scrollbarAt(canvas, theme, x + width - look.ui(10.0f), Math.round(start), visible, content, pane);
        }
    }

    private float themes(HudCanvas canvas, MenuLook look, final HudSettings settings, float x, float y, float width, int mouseX, int mouseY, long now) {
        List<Theme> all = Themes.all();
        int count = Math.max(1, all.size());
        float gap = look.u(11.0f);
        float cardW = (width - gap * (float)(count - 1)) / (float)count;
        float cardH = look.u(96.0f);
        for (int i = 0; i < all.size(); ++i) {
            int fill;
            final Theme each = all.get(i);
            float cardX = x + (float)i * (cardW + gap);
            final boolean locked = each.premium() && !this.hud.plus();
            boolean chosen = each.id().equals(settings.theme()) && !locked;
            boolean over = Hits.over(mouseX, mouseY, Math.round(cardX), Math.round(y), Math.round(cardW), Math.round(cardH));
            float lit = this.menu.hover("s:theme:" + each.id(), over, now);
            boolean round = look.modern;
            float radius = round ? look.u(12.0f) : 0.0f;
            int n = fill = MenuLook.modern(each.id()) ? -15723502 : -14803168;
            if (round) {
                Gfx.roundRect(canvas, cardX, y, cardW, cardH, radius, fill);
            } else {
                Gfx.rect(canvas, cardX, y, cardW, cardH, fill);
            }
            if (chosen) {
                Gfx.outline(canvas, cardX, y, cardW, cardH, radius, look.u(2.0f), MenuLook.ACCENT);
            } else {
                Gfx.outline(canvas, cardX, y, cardW, cardH, radius, Math.max(look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), MenuLook.mix(0x1AFFFFFF, 0x40FFFFFF, lit));
            }
            Type.draw(canvas, SettingsPage.themeName(each), cardX + look.u(14.0f), y + look.u(65.0f), Type.Face.BOLD, look.u(15.0f), -1);
            if (locked) {
                float markH = look.u(16.0f);
                PlusMark.draw(canvas, cardX + cardW - look.u(12.0f) - PlusMark.width(markH), y + look.u(12.0f), markH, false);
            }
            this.hit(Math.round(cardX), Math.round(y), Math.round(cardW), Math.round(cardH), new Runnable(){

                @Override
                public void run() {
                    if (locked) {
                        SettingsPage.this.say(Lang.tr("menu.settings.style_plus"), System.currentTimeMillis());
                        return;
                    }
                    settings.pickTheme(each.id());
                    SettingsPage.this.hud.save();
                }
            });
        }
        return y + cardH;
    }

    private float accentRow(HudCanvas canvas, MenuLook look, final HudSettings settings, float x, float y, float width, int mouseX, int mouseY, long now) {
        float rowH = look.u(38.0f);
        this.label(canvas, look, Lang.tr("menu.settings.accent"), x, y, rowH);
        float size = look.u(20.0f);
        float step = size + look.u(8.0f);
        int[] presets = Themes.ACCENTS;
        float cx = x + width - look.u(14.0f) - size;
        float cy = y + (rowH - size) / 2.0f;
        for (int i = presets.length; i >= 0; --i) {
            final int value = i == presets.length ? 0 : presets[i];
            boolean chosen = settings.accent() == value;
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(size), Math.round(size));
            float lit = this.menu.hover("s:accent:" + i, over, now);
            if (value == 0) {
                int own = Themes.get(settings.theme()).accentColor() | 0xFF000000;
                Gfx.circle(canvas, cx + size / 2.0f, cy + size / 2.0f, size / 2.0f, MenuLook.mix(0x33FFFFFF, 0x55FFFFFF, lit));
                Gfx.circle(canvas, cx + size / 2.0f, cy + size / 2.0f, size / 4.0f, own);
            } else {
                Gfx.circle(canvas, cx + size / 2.0f, cy + size / 2.0f, size / 2.0f, value);
            }
            if (chosen || lit > 0.01f) {
                Gfx.outline(canvas, cx - look.u(3.0f), cy - look.u(3.0f), size + look.u(6.0f), size + look.u(6.0f), size / 2.0f + look.u(3.0f), look.u(2.0f), chosen ? -1 : MenuLook.mix(0xFFFFFF, 0x66FFFFFF, lit));
            }
            this.hit(cx, cy, size, size, new Runnable(){

                @Override
                public void run() {
                    settings.accent(value);
                    SettingsPage.this.hud.save();
                }
            });
            cx -= step;
        }
        return y + rowH;
    }

    private static String themeName(Theme theme) {
        String found;
        String key = "menu.settings.theme_" + theme.id();
        return key.equals(found = Lang.tr(key)) ? Lang.or("theme." + theme.id(), theme.name()) : found;
    }

    private void label(HudCanvas canvas, MenuLook look, String text, float x, float y, float rowH) {
        float size = look.u(14.0f);
        Type.draw(canvas, text, x, y + (rowH - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, -1183762);
    }

    private float languageRow(HudCanvas canvas, MenuLook look, final HudSettings settings, float x, float y, float width, int mouseX, int mouseY, long now) {
        float rowH = look.u(34.0f);
        this.label(canvas, look, Lang.tr("menu.settings.language"), x, y, rowH);
        String[][] all = new String[][]{{"ru_ru", "RU"}, {"uk_ua", "UK"}, {"en_us", "EN"}, {"de_de", "DE"}, {"es_es", "ES"}, {"pt_br", "PT"}};
        ArrayList<String[]> shown = new ArrayList<String[]>();
        for (String[] each : all) {
            if (!"ru_ru".equals(each[0]) && Lang.table(each[0]).isEmpty()) continue;
            shown.add(each);
        }
        String[][] choices = (String[][])shown.toArray(new String[0][]);
        String current = Lang.code();
        float size = look.u(13.0f);
        float cx = x + width;
        for (int i = choices.length - 1; i >= 0; --i) {
            final String code = choices[i][0];
            String text = choices[i][1];
            float w = look.u(32.0f) + Type.width(canvas, text, Type.Face.BOLD, size);
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx -= w), Math.round(y), Math.round(w), Math.round(rowH));
            look.chip(canvas, cx, y, text, null, code.equals(current), this.menu.hover("s:lang:" + code, over, now));
            this.hit(Math.round(cx), Math.round(y), Math.round(w), Math.round(rowH), new Runnable(){

                @Override
                public void run() {
                    settings.language(code.equals(Lang.gameCode()) ? "" : code);
                    SettingsPage.this.hud.save();
                }
            });
            cx -= look.u(6.0f);
        }
        return y + rowH;
    }

    private float scaleRow(HudCanvas canvas, MenuLook look, HudSettings settings, float x, float y, float width, boolean live, long now) {
        float span = 40.0f;
        return this.sliderRow(canvas, look, Lang.tr("menu.settings.scale"), settings.menuScale() + "%", (float)(settings.menuScale() - 80) / span, this.scaleSlider, x, y, width, live, now);
    }

    private float sliderRow(HudCanvas canvas, MenuLook look, String title, String value, float fraction, HudMenu.Slider slider, float x, float y, float width, boolean live, long now) {
        float inner = x + look.u(14.0f);
        float innerW = width - look.u(28.0f);
        float size = look.u(14.0f);
        Type.draw(canvas, title, inner, y + look.u(12.0f), Type.Face.REGULAR, size, -1183762);
        float valueSize = look.u(13.0f);
        Type.draw(canvas, value, inner + innerW - Type.width(canvas, value, Type.Face.REGULAR, valueSize), y + look.u(13.0f), Type.Face.REGULAR, valueSize, -1460801554);
        this.menu.track(canvas, inner, y + look.u(39.0f), innerW, fraction, slider, live, now);
        Gfx.rect(canvas, x, y + look.u(58.0f), width, look.u(1.0f), 0x14FFFFFF);
        return y + look.u(59.0f);
    }

    private float keyRow(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
        String shown = this.capturingKey ? Lang.tr("menu.module.press_key") : SettingsPage.menuKeyName();
        return this.buttonLine(canvas, look, Lang.tr("menu.settings.menu_key"), shown, MenuLook.Kind.DARK, null, "s:key", x, y, width, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                SettingsPage.this.capturingKey = !SettingsPage.this.capturingKey;
            }
        });
    }

    static String menuKeyName() {
        String fallback = Lang.tr("key.right_shift");
        VoiceHooks.Screen screen = VoiceHooks.screen();
        String name = screen == null ? null : screen.keyName(MENU_KEY, fallback);
        return name == null || name.isEmpty() ? fallback : name;
    }

    private float fontRow(HudCanvas canvas, MenuLook look, final HudSettings settings, float x, float y, float width, int mouseX, int mouseY, long now) {
        final Type.Family[] families = Type.Family.values();
        final ArrayList<String> labels = new ArrayList<String>();
        int current = 0;
        for (int i = 0; i < families.length; ++i) {
            labels.add(SettingsPage.fontLabel(families[i]));
            if (!families[i].id.equals(settings.font())) continue;
            current = i;
        }
        final int chosen = current;
        return this.buttonLine(canvas, look, Lang.tr("menu.settings.font"), (String)labels.get(current), MenuLook.Kind.DARK, "chev-d", "s:font", x, y, width, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                int[] at = SettingsPage.this.lastButton;
                SettingsPage.this.menu.pickList(at[0], at[1], at[1] + at[3], Math.max(at[2], SettingsPage.this.menu.look().ui(200.0f)), labels, chosen, new HudMenu.Pick(){

                    @Override
                    public void pick(int index) {
                        settings.font(families[index].id);
                        Type.family(families[index]);
                        SettingsPage.this.hud.save();
                    }
                });
            }
        });
    }

    private float iconsRow(HudCanvas canvas, MenuLook look, final HudSettings settings, float x, float y, float width, int mouseX, int mouseY, long now) {
        final ArrayList<String> labels = new ArrayList<String>();
        labels.add(Lang.tr("menu.settings.icons_millida"));
        labels.add(Lang.tr("menu.settings.icons_colour"));
        final int chosen = settings.colourIcons() ? 1 : 0;
        return this.buttonLine(canvas, look, Lang.tr("menu.settings.icons"), (String)labels.get(chosen), MenuLook.Kind.DARK, "chev-d", "s:icons", x, y, width, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                int[] at = SettingsPage.this.lastButton;
                SettingsPage.this.menu.pickList(at[0], at[1], at[1] + at[3], Math.max(at[2], SettingsPage.this.menu.look().ui(200.0f)), labels, chosen, new HudMenu.Pick(){

                    @Override
                    public void pick(int index) {
                        settings.colourIcons(index == 1);
                        PxArt.colourful(index == 1);
                        SettingsPage.this.hud.save();
                    }
                });
            }
        });
    }

    private float cornerStyleRow(HudCanvas canvas, MenuLook look, final HudSettings settings, float x, float y, float width, int mouseX, int mouseY, long now) {
        final ArrayList<String> labels = new ArrayList<String>();
        labels.add(Lang.tr("menu.settings.corner_style_cut"));
        labels.add(Lang.tr("menu.settings.corner_style_round"));
        final int chosen = settings.roundCorners() ? 1 : 0;
        return this.buttonLine(canvas, look, Lang.tr("menu.settings.corner_style"), (String)labels.get(chosen), MenuLook.Kind.DARK, "chev-d", "s:cornerstyle", x, y, width, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                int[] at = SettingsPage.this.lastButton;
                SettingsPage.this.menu.pickList(at[0], at[1], at[1] + at[3], Math.max(at[2], SettingsPage.this.menu.look().ui(200.0f)), labels, chosen, new HudMenu.Pick(){

                    @Override
                    public void pick(int index) {
                        settings.roundCorners(index == 1);
                        SettingsPage.this.hud.save();
                    }
                });
            }
        });
    }

    private static String fontLabel(Type.Family family) {
        return Lang.or("font." + family.id, family.label);
    }

    private void hit(float x, float y, float width, float height, Runnable action) {
        int from = Math.max(Math.round(y), this.bandTop);
        int to = Math.min(Math.round(y + height), this.bandBottom);
        if (to > from) {
            this.hits.add(Math.round(x), from, Math.round(width), to - from, action);
        }
    }

    private float buttonLine(HudCanvas canvas, MenuLook look, String title, String text, MenuLook.Kind kind, String icon, String key, float x, float y, float width, int mouseX, int mouseY, long now, final Runnable action) {
        float rowH = look.u(38.0f);
        this.label(canvas, look, title, x, y, rowH);
        float size = look.u(13.0f);
        float iconSize = look.u(14.0f);
        float textW = Type.width(canvas, text, Type.Face.BOLD, size);
        float w = textW + look.u(32.0f) + (icon == null ? 0.0f : iconSize + look.u(8.0f));
        float bx = x + width - w;
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(y), Math.round(w), Math.round(rowH));
        look.plate(canvas, bx, y, w, rowH, kind, this.menu.hover(key, over, now), false);
        float ty = y + (rowH - size * 1.2f) / 2.0f - (look.modern ? 0.0f : look.u(1.0f));
        Type.draw(canvas, text, bx + look.u(16.0f), ty, Type.Face.BOLD, size, MenuLook.ink(kind));
        if (icon != null) {
            PxArt.icon(canvas, icon, bx + look.u(16.0f) + textW + look.u(8.0f), y + (rowH - iconSize) / 2.0f - look.u(1.0f), iconSize, true, MenuLook.ink(kind));
        }
        final int hx = Math.round(bx);
        final int hy = Math.round(y);
        final int hw = Math.round(w);
        final int hh = Math.round(rowH);
        this.hit(hx, hy, hw, hh, new Runnable(){

            @Override
            public void run() {
                ((SettingsPage)SettingsPage.this).lastButton[0] = hx;
                ((SettingsPage)SettingsPage.this).lastButton[1] = hy;
                ((SettingsPage)SettingsPage.this).lastButton[2] = hw;
                ((SettingsPage)SettingsPage.this).lastButton[3] = hh;
                action.run();
            }
        });
        return y + rowH;
    }

    private float switchLine(HudCanvas canvas, MenuLook look, String title, final boolean on, String key, float x, float y, float width, int mouseX, int mouseY, long now, final Runnable action) {
        float rowH = look.u(22.0f);
        this.label(canvas, look, title, x, y, rowH);
        float tx = x + width - look.u(42.0f);
        look.toggle(canvas, tx, y, this.menu.motion().to(key, on ? 1.0f : 0.0f, now));
        this.hit(Math.round(tx - look.u(4.0f)), Math.round(y - look.u(6.0f)), look.ui(50.0f), look.ui(34.0f), new Runnable(){

            @Override
            public void run() {
                action.run();
                UiSounds.toggle(!on);
            }
        });
        return y + rowH;
    }

    private float cloudRows(HudCanvas canvas, MenuLook look, final CloudConfigs clouds, float x, float y, float width, int mouseX, int mouseY, long now) {
        look.caption(canvas, Lang.tr("menu.configs.cloud_title"), x, y);
        y += look.u(15.0f) + look.u(8.0f);
        String note = null;
        if (clouds == null) {
            String label = Lang.tr("hub.signin");
            float bh = look.u(38.0f);
            float bw = Type.width(canvas, label, Type.Face.BOLD, look.u(13.0f)) + look.u(40.0f);
            boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(bw), Math.round(bh));
            look.button(canvas, x, y, bw, bh, label, MenuLook.Kind.GREEN, this.menu.hover("cfg:signin", over, now), false, look.u(13.0f));
            this.hits.add(Math.round(x), Math.round(y), Math.round(bw), Math.round(bh), HubFrame.SIGN_IN);
            return y + bh + look.u(8.0f);
        }
        if (!clouds.known()) {
            note = clouds.busy() ? Lang.tr("menu.configs.cloud_loading") : Lang.tr("menu.configs.cloud_not_loaded");
        } else if (clouds.names().isEmpty()) {
            note = Lang.tr("menu.configs.cloud_empty_hint");
        }
        if (note != null) {
            float size = look.u(12.0f);
            List<String> lines = HudMenu.wrapFace(canvas, note, width, size, Type.Face.REGULAR);
            for (String line : lines) {
                Type.draw(canvas, line, x, y, Type.Face.REGULAR, size, -1930563602);
                y += look.u(16.8f);
            }
            return y;
        }
        List<String> names = clouds.names();
        float rowH = look.u(68.0f);
        for (int i = 0; i < names.size(); ++i) {
            final String name = names.get(i);
            float by = y + look.u(15.0f);
            float bw = look.u(48.0f);
            float bh = look.u(38.0f);
            float trashX = x + width - bw;
            this.iconAction(canvas, look, trashX, by, bw, bh, "trash", "cfg:cdel:" + name, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    clouds.remove(name, SettingsPage.this.report(Lang.tr("menu.configs.removed")));
                }
            });
            float left = this.rowButton(canvas, look, Lang.tr("menu.configs.enable"), trashX - look.u(8.0f), by, bh, "cfg:capply:" + name, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    clouds.apply(name, SettingsPage.this.report(Lang.tr("menu.configs.applied")));
                }
            });
            Type.draw(canvas, HudMenu.fitBold(canvas, HudSettings.shown(name), left - x - look.u(12.0f), look.u(15.0f)), x, y + (rowH - look.u(15.0f) * 1.2f) / 2.0f, Type.Face.BOLD, look.u(15.0f), -1183762);
            if (i < names.size() - 1) {
                Gfx.rect(canvas, x, y + rowH - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
            }
            y += rowH;
        }
        return y;
    }

    private float rowButton(HudCanvas canvas, MenuLook look, String text, float right, float y, float h, String key, int mouseX, int mouseY, long now, Runnable action) {
        float size = look.u(12.0f);
        float w = Type.width(canvas, text, Type.Face.BOLD, size) + look.u(32.0f);
        float bx = right - w;
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(y), Math.round(w), Math.round(h));
        look.button(canvas, bx, y, w, h, text, MenuLook.Kind.DARK, this.menu.hover(key, over, now), false, size);
        this.hit(Math.round(bx), Math.round(y), Math.round(w), Math.round(h), action);
        return bx;
    }

    private void iconAction(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, String icon, String key, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        look.iconButton(canvas, x, y, w, h, icon, this.menu.hover(key, over, now), false);
        this.hit(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
    }

    static String modules(int count) {
        if (!Lang.russian()) {
            return Lang.tr(count == 1 ? "menu.configs.modules_one" : "menu.configs.modules_many", count);
        }
        int tens = count % 100;
        int ones = count % 10;
        if (tens >= 11 && tens <= 14 || ones == 0 || ones >= 5) {
            return Lang.tr("menu.configs.modules_many", count);
        }
        return Lang.tr(ones == 1 ? "menu.configs.modules_one" : "menu.configs.modules_few", count);
    }

    private CloudConfigs.Done report(final String success) {
        return new CloudConfigs.Done(){

            @Override
            public void done(String error) {
                if (error != null || success != null) {
                    SettingsPage.this.say(error != null ? error : success, System.currentTimeMillis());
                }
            }
        };
    }

    @Override
    void entered() {
        super.entered();
        this.cloudAsked = false;
    }

    @Override
    boolean typing() {
        return this.capturingKey || this.renaming != null;
    }

    @Override
    boolean type(char character) {
        if (this.renaming == null) {
            return false;
        }
        if (character >= ' ' && this.draft.length() < 24) {
            this.draft.append(character);
        }
        return true;
    }

    void general() {
        this.section = 1;
        this.scroll = 0;
        this.resetPanes();
        this.renaming = null;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (this.renaming != null) {
            if (enter) {
                this.finishRename(true);
            }
            return true;
        }
        if (!this.capturingKey) {
            return false;
        }
        this.capturingKey = false;
        VoiceHooks.Screen screen = VoiceHooks.screen();
        if (screen == null || !screen.rebind(MENU_KEY, code)) {
            this.say(Lang.tr("voice.key_controls_only"), System.currentTimeMillis());
        }
        return true;
    }

    @Override
    boolean backspace() {
        if (this.renaming != null) {
            if (this.draft.length() > 0) {
                this.draft.setLength(this.draft.length() - 1);
            }
            return true;
        }
        if (!this.capturingKey) {
            return false;
        }
        this.capturingKey = false;
        return true;
    }

    @Override
    boolean back() {
        if (this.picking != null) {
            this.picking = null;
            return true;
        }
        if (this.renaming != null) {
            this.finishRename(false);
            return true;
        }
        if (!this.capturingKey) {
            return false;
        }
        this.capturingKey = false;
        return true;
    }

    @Override
    void left() {
        this.capturingKey = false;
        this.renaming = null;
        this.picking = null;
    }
}

