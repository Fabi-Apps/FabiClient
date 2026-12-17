/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Curves;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.SettingsPage;
import net.millida.core.hud.view.VoicePage;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoiceSettings;

final class MenuGuide {
    static final String SPOT_TABS = "tabs";
    static final String SPOT_BODY = "body";
    static final String SPOT_WALLET = "wallet";
    static final String SPOT_DRAWER = "drawer";
    static final String SPOT_REPLAY = "settings:guide";
    static final String SPOT_MODULE = "mod:";
    private static final String TOUR_MODULE = "fps";
    private static final long SWAP_MILLIS = 220L;
    private static final long MOVE_MILLIS = 320L;
    private static final float MODAL_WIDTH = 620.0f;
    private static final float MODAL_BODY = 280.0f;
    private static final float CARD_WIDTH = 340.0f;
    private static final int DIM = -1644167168;
    private static final int METER_BLOCKS = 28;
    static final Preset[] PRESETS = new Preset[]{new Preset("clean", "eye", new String[0]), new Preset("pvp", "zap", "cps", "combo", "reach_display", "keystrokes", "armor_status", "potion_effects", "item_cooldowns", "target_hud", "fps", "block_outline"), new Preset("bedwars", "mode-bedwars", "item_counter", "armor_status", "potion_effects", "cps", "tnt_timer", "ping", "fps", "block_outline"), new Preset("survival", "map", "coordinates", "direction", "clock", "death_point", "waypoints", "waila", "saturation", "armor_alert", "fps", "block_outline"), new Preset("stream", "cam", "fps", "ping", "cps", "keystrokes", "clock", "streamer_mode")};
    private static final Stop[] TOUR = new Stop[]{new Stop(null, null, "tabs", false, "tabs"), new Stop(HudMenu.Tab.HUD, null, "mod:fps", false, "module"), new Stop(HudMenu.Tab.HUD, "fps", "drawer", false, "drawer"), new Stop(HudMenu.Tab.COSMETICS, null, "body", true, "cosmetics"), new Stop(HudMenu.Tab.FRIENDS, null, "body", true, "friends"), new Stop(HudMenu.Tab.VOICE, null, "body", true, "voice"), new Stop(null, null, "wallet", false, "wallet"), new Stop(HudMenu.Tab.SETTINGS, null, "settings:guide", false, "settings")};
    private final HudMenu menu;
    private final List<Step> steps = new ArrayList<Step>();
    private int step = -1;
    private int stop = -1;
    private int direction = 1;
    private long openedAt;
    private long changedAt;
    private Preset preset;
    private List<String> inputs;
    private float[] hole;
    private float[] holeFrom;
    private float[] card;
    private float[] cardFrom;
    private long movedAt;

    MenuGuide(HudMenu menu) {
        this.menu = menu;
    }

    boolean active() {
        return this.step >= 0 || this.stop >= 0;
    }

    boolean setup() {
        return this.step >= 0;
    }

    void startSetup(long now) {
        this.steps.clear();
        this.steps.add(Step.WELCOME);
        this.steps.add(Step.PRESET);
        if (VoiceHooks.settings() != null) {
            this.steps.add(Step.VOICE);
        }
        this.steps.add(Step.READY);
        this.step = 0;
        this.stop = -1;
        this.preset = null;
        this.inputs = null;
        this.direction = 1;
        this.openedAt = now;
        this.changedAt = 0L;
        this.menu.popup(null);
        UiSounds.open();
    }

    private Step current() {
        return this.steps.get(this.step);
    }

    private void go(int by, long now) {
        int next = this.step + by;
        if (next < 0 || next >= this.steps.size()) {
            return;
        }
        if (this.current() == Step.VOICE) {
            MenuGuide.voiceDone();
        }
        this.direction = by > 0 ? 1 : -1;
        this.step = next;
        this.changedAt = now;
        this.menu.popup(null);
        UiSounds.tab();
    }

    private void finishSetup(boolean tour, long now) {
        if (this.step >= 0 && this.current() == Step.VOICE) {
            MenuGuide.voiceDone();
        }
        this.step = -1;
        this.menu.popup(null);
        if (!tour) {
            this.menu.host().close();
            return;
        }
        this.stop = 0;
        this.hole = null;
        this.card = null;
        this.menu.replayIntro(now);
        this.enter(now);
    }

    private void stopTour() {
        this.stop = -1;
        this.menu.host().close();
    }

    private void tourGo(int by, long now) {
        int next = this.stop + by;
        if (next < 0) {
            return;
        }
        if (next >= TOUR.length) {
            this.stopTour();
            return;
        }
        this.stop = next;
        this.enter(now);
    }

    private void enter(long now) {
        MenuPage settings;
        Stop at = TOUR[this.stop];
        if (at.tab != null && this.menu.tab() != at.tab) {
            this.menu.openTab(at.tab);
        }
        this.menu.select(at.drawer);
        if (at.tab == HudMenu.Tab.SETTINGS && (settings = this.menu.pageOf(HudMenu.Page.SETTINGS)) != null) {
            settings.scroll = 0;
        }
        this.holeFrom = this.hole;
        this.cardFrom = this.card;
        this.movedAt = now;
        this.changedAt = now;
    }

    private static void voiceDone() {
        VoiceSettings voice = VoiceHooks.settings();
        if (voice != null && !voice.onboarded()) {
            voice.onboarded(true);
            VoiceHooks.settingsChanged();
        }
    }

    boolean escape() {
        if (this.step >= 0) {
            this.finishSetup(false, System.currentTimeMillis());
        } else {
            this.stopTour();
        }
        return true;
    }

    boolean key(int code, boolean enter, int arrow) {
        long now = System.currentTimeMillis();
        if (this.step >= 0) {
            if (enter) {
                if (this.step == this.steps.size() - 1) {
                    this.finishSetup(true, now);
                } else {
                    this.go(1, now);
                }
            }
            return true;
        }
        if (enter || arrow > 0) {
            this.tourGo(1, now);
        } else if (arrow < 0) {
            this.tourGo(-1, now);
        }
        return true;
    }

    void choose(Preset next) {
        Hud hud = this.menu.hud();
        if (this.preset != null) {
            for (String id : this.preset.modules) {
                if (next.modules.contains(id)) continue;
                MenuGuide.enable(hud, id, false);
            }
        }
        for (String id : next.modules) {
            MenuGuide.enable(hud, id, true);
        }
        this.preset = next;
        hud.save();
    }

    private static void enable(Hud hud, String id, boolean on) {
        HudModule module = hud.registry().get(id);
        if (module == null || !hud.listed(module) || !hud.available(module) || hud.blockedByServer(module) || hud.locked(module)) {
            return;
        }
        ModuleState state = hud.state(id);
        if (state != null) {
            state.enabled(on);
        }
    }

    void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        if (this.step >= 0) {
            this.setupWindow(canvas, width, height, mouseX, mouseY, now);
        } else if (this.stop >= 0) {
            this.tour(canvas, width, height, mouseX, mouseY, now);
        }
    }

    private void setupWindow(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        MenuLook look = this.menu.look();
        long clickAt = now;
        this.menu.hits().add(0, 0, width, height, new Runnable(){

            @Override
            public void run() {
            }
        });
        float w = look.u(620.0f);
        float pad = look.u(26.0f);
        float h = look.u(24.0f) + look.u(4.0f) + look.u(20.0f) + look.u(280.0f) + look.u(22.0f) + look.u(38.0f) + look.u(22.0f);
        float x = Math.round(((float)width - w) / 2.0f);
        float y = Math.round(((float)height - h) / 2.0f);
        float intro = Curves.easeOut(Curves.clamp01((float)(now - this.openedAt) / 220.0f));
        Gfx.pushAlpha(intro);
        canvas.push();
        canvas.translate(0.0f, Math.round((1.0f - intro) * look.u(10.0f)));
        look.window(canvas, x, y, w, h);
        float ix = x + pad;
        float iw = w - pad * 2.0f;
        this.bar(canvas, look, ix, y + look.u(24.0f), iw, this.steps.size(), this.step);
        float top = y + look.u(48.0f);
        float swap = this.changedAt == 0L ? 1.0f : Curves.easeOut(Curves.clamp01((float)(now - this.changedAt) / 220.0f));
        Gfx.pushAlpha(swap);
        canvas.push();
        canvas.translate(Math.round((1.0f - swap) * look.u(12.0f) * (float)this.direction), 0.0f);
        switch (this.current().ordinal()) {
            case 0: {
                this.welcome(canvas, look, ix, top, iw);
                break;
            }
            case 1: {
                this.presets(canvas, look, ix, top, iw, mouseX, mouseY, now);
                break;
            }
            case 2: {
                this.voice(canvas, look, ix, top, iw, mouseX, mouseY, now);
                break;
            }
            default: {
                this.ready(canvas, look, ix, top, iw);
            }
        }
        canvas.pop();
        Gfx.popAlpha();
        this.setupActions(canvas, look, ix, top + look.u(280.0f) + look.u(22.0f), iw, mouseX, mouseY, clickAt);
        canvas.pop();
        Gfx.popAlpha();
    }

    private void setupActions(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
        boolean skipPreset;
        boolean last;
        boolean bl = last = this.step == this.steps.size() - 1;
        if (this.step > 0) {
            this.button(canvas, look, x, y, Lang.tr("guide.back"), MenuLook.Kind.DARK, "g:back", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    MenuGuide.this.go(-1, System.currentTimeMillis());
                }
            });
        } else {
            this.ghost(canvas, look, x, y, Lang.tr("guide.skip"), "g:skip", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    MenuGuide.this.finishSetup(false, System.currentTimeMillis());
                }
            });
        }
        float right = x + width;
        if (last) {
            right -= this.button(canvas, look, right, y, Lang.tr("guide.show_tour"), MenuLook.Kind.GREEN, "g:tour", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    MenuGuide.this.finishSetup(true, System.currentTimeMillis());
                }
            }, true) + look.u(8.0f);
            this.ghostRight(canvas, look, right, y, Lang.tr("guide.no_tour"), "g:notour", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    MenuGuide.this.finishSetup(false, System.currentTimeMillis());
                }
            });
            return;
        }
        boolean bl2 = skipPreset = this.current() == Step.PRESET && this.preset == null;
        String label = this.step == 0 ? Lang.tr("guide.start") : (skipPreset ? Lang.tr("guide.skip") : Lang.tr("guide.next"));
        this.button(canvas, look, right, y, label, skipPreset ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, "g:next", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                MenuGuide.this.go(1, System.currentTimeMillis());
            }
        }, true);
    }

    private void welcome(HudCanvas canvas, MenuLook look, float x, float y, float width) {
        float logo = look.u(52.0f);
        Brand.draw(canvas, Brand.status(), x, y, logo);
        float size = look.u(22.0f);
        Type.draw(canvas, Lang.tr("guide.hello"), x + logo + look.u(14.0f), y + (logo - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        float py = y + logo + look.u(18.0f);
        int modules = 0;
        Hud hud = this.menu.hud();
        for (HudModule module : hud.registry().modules()) {
            if (!hud.listed(module)) continue;
            ++modules;
        }
        py = this.point(canvas, look, x, py, width, "sparkle", Lang.tr("guide.welcome.modules"), Lang.tr("guide.welcome.modules_hint", modules)) + look.u(10.0f);
        py = this.point(canvas, look, x, py, width, "ws-looks", Lang.tr("guide.welcome.cosmetics"), Lang.tr("guide.welcome.cosmetics_hint")) + look.u(10.0f);
        this.point(canvas, look, x, py, width, "mic", Lang.tr("guide.welcome.social"), Lang.tr("guide.welcome.social_hint"));
    }

    private float point(HudCanvas canvas, MenuLook look, float x, float y, float width, String icon, String title, String hint) {
        float h = look.u(60.0f);
        look.tile(canvas, x, y, width, h, false, 0.0f);
        float iconSize = look.u(24.0f);
        PxArt.icon(canvas, icon, x + look.u(16.0f), y + (h - iconSize) / 2.0f, iconSize, true, MenuLook.ACCENT);
        float tx = x + look.u(16.0f) + iconSize + look.u(14.0f);
        Type.draw(canvas, title, tx, y + look.u(11.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
        Type.draw(canvas, Type.fit(canvas, hint, Type.Face.REGULAR, look.u(13.0f), x + width - tx - look.u(16.0f)), tx, y + look.u(32.0f), Type.Face.REGULAR, look.u(13.0f), -1460801554);
        return y + h;
    }

    private float title(HudCanvas canvas, MenuLook look, String text, float x, float y) {
        float size = look.u(22.0f);
        Type.draw(canvas, text, x, y, Type.Face.BOLD, size, -1183762);
        return y + size * 1.2f + look.u(16.0f);
    }

    private void presets(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
        float top = this.title(canvas, look, Lang.tr("guide.preset.title"), x, y);
        float gap = look.u(10.0f);
        float cw = (width - gap) / 2.0f;
        int rows = (PRESETS.length + 1) / 2;
        float room = look.u(280.0f) - (top - y);
        float ch = Math.min(look.u(100.0f), (room - gap * (float)(rows - 1)) / (float)rows);
        boolean compact = ch < look.u(96.0f);
        float iconSize = compact ? look.u(28.0f) : look.u(40.0f);
        float chipSize = compact ? look.u(18.0f) : look.u(24.0f);
        float chipTop = compact ? ch - chipSize - look.u(8.0f) : look.u(60.0f);
        for (int i = 0; i < PRESETS.length; ++i) {
            final Preset each = PRESETS[i];
            float cx = x + (float)(i % 2) * (cw + gap);
            float cy = top + (float)(i / 2) * (ch + gap);
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(cw), Math.round(ch));
            float lit = this.menu.hover("g:preset:" + each.id, over, now);
            boolean on = each == this.preset;
            look.tile(canvas, cx, cy, cw, ch, on, lit);
            int ink = look.tileText(on);
            PxArt.icon(canvas, each.icon, cx + look.u(20.0f), cy + (compact ? look.u(10.0f) : look.u(16.0f)), iconSize, true, on && !look.modern ? ink : MenuLook.ACCENT);
            float tx = cx + look.u(20.0f) + iconSize + look.u(16.0f);
            float textTop = compact ? look.u(8.0f) : look.u(14.0f);
            Type.draw(canvas, each.title(), tx, cy + textTop, Type.Face.BOLD, look.u(15.0f), ink);
            String count = each.modules.isEmpty() ? Lang.tr("guide.preset.none") : Lang.tr("guide.preset.count", each.modules.size());
            Type.draw(canvas, count, tx, cy + textTop + look.u(20.0f), Type.Face.REGULAR, look.u(12.0f), on && !look.modern ? -1291444210 : -1460801554);
            float mx = tx;
            float my = cy + chipTop;
            float chipStep = chipSize + look.u(4.0f);
            int fits = Math.max(0, (int)((cx + cw - look.u(10.0f) - tx) / chipStep));
            for (int m = 0; m < Math.min(Math.min(6, fits), each.modules.size()); ++m) {
                PxArt.module(canvas, each.modules.get(m), mx, my, chipSize);
                mx += chipStep;
            }
            this.menu.hits().add(Math.round(cx), Math.round(cy), Math.round(cw), Math.round(ch), new Runnable(){

                @Override
                public void run() {
                    MenuGuide.this.choose(each);
                    UiSounds.toggle(true);
                }
            });
        }
    }

    private void voice(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
        final VoiceSettings voice = VoiceHooks.settings();
        float top = this.title(canvas, look, Lang.tr("guide.voice.title"), x, y);
        if (voice == null) {
            return;
        }
        look.caption(canvas, Lang.tr("voice.mic"), x, top);
        top += look.u(25.0f);
        if (this.inputs == null) {
            this.inputs = VoicePage.deviceLabels(VoiceHooks.inputDevices());
        }
        final List<String> labels = this.inputs;
        final int chosen = VoicePage.deviceIndex(labels, voice.inputDevice());
        final float bh = look.u(38.0f);
        final float by = top;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(by), Math.round(width), Math.round(bh));
        look.button(canvas, x, by, width, bh, "", MenuLook.Kind.DARK, this.menu.hover("g:mic", over, now), false, look.u(13.0f));
        float size = look.u(13.0f);
        float chev = look.u(14.0f);
        Type.draw(canvas, Type.fit(canvas, labels.get(chosen), Type.Face.REGULAR, size, width - look.u(28.0f) - chev), x + look.u(14.0f), by + (bh - size * 1.2f) / 2.0f - look.u(1.0f), Type.Face.REGULAR, size, -1183762);
        PxArt.icon(canvas, "chev-d", x + width - look.u(14.0f) - chev, by + (bh - chev) / 2.0f - look.u(1.0f), chev, true, -1460801554);
        final float bx = x;
        final float bw = width;
        this.menu.hits().add(Math.round(x), Math.round(by), Math.round(width), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                MenuGuide.this.menu.pickList(Math.round(bx), Math.round(by), Math.round(by + bh), Math.round(bw), labels, chosen, new HudMenu.Pick(){

                    @Override
                    public void pick(int index) {
                        voice.inputDevice(index == 0 ? "" : (String)labels.get(index));
                        VoiceHooks.settingsChanged();
                    }
                });
            }
        });
        look.caption(canvas, Lang.tr("guide.voice.say"), x, top += bh + look.u(16.0f));
        top += look.u(25.0f);
        float mh = look.u(24.0f);
        float gap = look.u(3.0f);
        float block = (width - gap * 27.0f) / 28.0f;
        int lit = Math.round(VoicePage.fraction(VoiceHooks.microphoneLevelDb()) * 28.0f);
        for (int i = 0; i < 28; ++i) {
            int colour = i >= lit ? -15790063 : (i >= 24 ? -1750963 : (i >= 19 ? -10179 : MenuLook.ACCENT));
            Gfx.rect(canvas, x + (float)i * (block + gap), top, block, mh, colour);
        }
        look.caption(canvas, Lang.tr("guide.voice.how"), x, top += mh + look.u(16.0f));
        top += look.u(25.0f);
        String[] modes = new String[]{Lang.tr("guide.voice.ptt", VoicePage.key("key.millida.voice_talk", "V")), Lang.tr("voice.mode.voice"), Lang.tr("voice.mode.off")};
        int mode = !voice.enabled() ? 2 : (voice.pushToTalk() ? 0 : 1);
        float cgap = look.u(6.0f);
        float cw = (width - cgap * (float)(modes.length - 1)) / (float)modes.length;
        for (int i = 0; i < modes.length; ++i) {
            final int index = i;
            float cx = x + (float)i * (cw + cgap);
            boolean chipOver = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(top), Math.round(cw), look.ui(34.0f));
            look.button(canvas, cx, top, cw, look.u(34.0f), modes[i], i == mode ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, this.menu.hover("g:mode:" + i, chipOver, now), false, look.u(13.0f));
            this.menu.hits().add(Math.round(cx), Math.round(top), Math.round(cw), look.ui(34.0f), new Runnable(){

                @Override
                public void run() {
                    if (index == 2) {
                        voice.enabled(false);
                    } else {
                        voice.enabled(true);
                        voice.mode(index == 0 ? "ptt" : "vad");
                    }
                    MenuGuide.voiceDone();
                    VoiceHooks.settingsChanged();
                    UiSounds.tab();
                }
            });
        }
    }

    private void ready(HudCanvas canvas, MenuLook look, float x, float y, float width) {
        float top = this.title(canvas, look, Lang.tr("guide.ready.title"), x, y);
        String[][] keys = new String[][]{{SettingsPage.menuKeyName(), Lang.tr("guide.key.menu")}, {VoicePage.key("key.millida.wardrobe", "M"), Lang.tr("guide.key.cosmetics")}, {VoicePage.key("key.millida.voice_settings", "J"), Lang.tr("guide.key.voice")}, {VoicePage.key("key.millida.emotes", "G"), Lang.tr("guide.key.emotes")}, {VoicePage.key("key.millida.voice_talk", "V"), Lang.tr("guide.key.talk")}, {VoicePage.key("key.millida.zoom", "C"), Lang.tr("guide.key.zoom")}};
        float colW = (width - look.u(18.0f)) / 2.0f;
        float rowH = look.u(30.0f);
        float capW = look.u(110.0f);
        for (int i = 0; i < keys.length; ++i) {
            float kx = x + (float)(i % 2) * (colW + look.u(18.0f));
            float ky = top + (float)(i / 2) * (rowH + look.u(8.0f));
            look.button(canvas, kx, ky, capW, rowH, Type.fit(canvas, keys[i][0], Type.Face.BOLD, look.u(13.0f), capW - look.u(16.0f)), MenuLook.Kind.DARK, 0.0f, false, look.u(13.0f));
            float size = look.u(15.0f);
            Type.draw(canvas, keys[i][1], kx + capW + look.u(12.0f), ky + (rowH - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        }
        float py = top + 3.0f * (rowH + look.u(8.0f)) + look.u(6.0f);
        this.point(canvas, look, x, py, width, "settings", Lang.tr("guide.ready.again"), Lang.tr("guide.ready.again_hint"));
    }

    private void tour(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        float[] fArray;
        float[] drawn;
        float[] fArray2;
        MenuLook look = this.menu.look();
        Stop at = TOUR[this.stop];
        float[] spot = this.menu.spotOf(at.spot);
        if (spot == null && at.spot.startsWith(SPOT_MODULE)) {
            spot = this.menu.spotOf(SPOT_BODY);
        }
        float pad = look.u(8.0f);
        if (spot == null) {
            fArray2 = this.hole;
        } else {
            float[] fArray3 = new float[4];
            fArray3[0] = spot[0] - pad;
            fArray3[1] = spot[1] - pad;
            fArray3[2] = spot[2] + pad * 2.0f;
            fArray2 = fArray3;
            fArray3[3] = spot[3] + pad * 2.0f;
        }
        float[] target = fArray2;
        float move = Curves.easeOut(Curves.clamp01((float)(now - this.movedAt) / 320.0f));
        this.hole = drawn = target == null ? null : (this.holeFrom == null ? target : MenuGuide.lerp(this.holeFrom, target, move));
        if (drawn != null) {
            this.dimAround(canvas, look, drawn, width, height);
        } else {
            Gfx.rect(canvas, 0.0f, 0.0f, width, height, -1644167168);
            this.block(0.0f, 0.0f, width, height);
        }
        float cw = look.u(340.0f);
        float inner = cw - look.u(44.0f);
        List<String> lines = HudMenu.wrapFace(canvas, Lang.tr("guide.tour." + at.text), inner, look.u(14.0f), Type.Face.REGULAR);
        float ch = look.u(20.0f) + look.u(4.0f) + look.u(14.0f) + look.u(17.0f) * 1.2f + look.u(6.0f) + (float)lines.size() * look.u(21.0f) + look.u(16.0f) + look.u(34.0f) + look.u(18.0f);
        if (at.inside && drawn != null) {
            float[] fArray4 = new float[2];
            fArray4[0] = drawn[0] + drawn[2] - cw - look.u(24.0f);
            fArray = fArray4;
            fArray4[1] = drawn[1] + drawn[3] - ch - look.u(24.0f);
        } else {
            fArray = MenuGuide.cardPlace(look, drawn, cw, ch, width, height);
        }
        float[] place = fArray;
        float[] cardAt = this.cardFrom == null ? place : MenuGuide.lerp(this.cardFrom, place, move);
        this.card = cardAt;
        float x = Math.round(cardAt[0]);
        float y = Math.round(cardAt[1]);
        this.menu.hits().add(Math.round(x), Math.round(y), Math.round(cw), Math.round(ch), new Runnable(){

            @Override
            public void run() {
            }
        });
        look.window(canvas, x, y, cw, ch);
        float ix = x + look.u(22.0f);
        this.bar(canvas, look, ix, y + look.u(20.0f), inner, TOUR.length, this.stop);
        float swap = Curves.easeOut(Curves.clamp01((float)(now - this.changedAt) / 220.0f));
        Gfx.pushAlpha(swap);
        float ty = y + look.u(38.0f);
        Type.draw(canvas, Lang.tr("guide.tour." + at.text + "_title"), ix, ty, Type.Face.BOLD, look.u(17.0f), -1183762);
        ty += look.u(17.0f) * 1.2f + look.u(6.0f);
        for (String line : lines) {
            Type.draw(canvas, line, ix, ty + (look.u(21.0f) - look.u(14.0f) * 1.2f) / 2.0f, Type.Face.REGULAR, look.u(14.0f), -1192366098);
            ty += look.u(21.0f);
        }
        Gfx.popAlpha();
        float by = y + ch - look.u(18.0f) - look.u(34.0f);
        this.ghost(canvas, look, ix, by, Lang.tr("guide.skip"), "g:tskip", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                MenuGuide.this.stopTour();
            }
        });
        boolean last = this.stop == TOUR.length - 1;
        float right = ix + inner;
        right -= this.smallButton(canvas, look, right, by, Lang.tr(last ? "guide.done" : "guide.next"), MenuLook.Kind.GREEN, "g:tnext", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                MenuGuide.this.tourGo(1, System.currentTimeMillis());
            }
        }) + look.u(8.0f);
        if (this.stop > 0) {
            this.smallButton(canvas, look, right, by, Lang.tr("guide.back"), MenuLook.Kind.DARK, "g:tback", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    MenuGuide.this.tourGo(-1, System.currentTimeMillis());
                }
            });
        }
    }

    private void dimAround(HudCanvas canvas, MenuLook look, float[] r, int width, int height) {
        float left = Math.max(0.0f, r[0]);
        float top = Math.max(0.0f, r[1]);
        float right = Math.min((float)width, r[0] + r[2]);
        float bottom = Math.min((float)height, r[1] + r[3]);
        Gfx.rect(canvas, 0.0f, 0.0f, width, top, -1644167168);
        Gfx.rect(canvas, 0.0f, bottom, width, (float)height - bottom, -1644167168);
        Gfx.rect(canvas, 0.0f, top, left, bottom - top, -1644167168);
        Gfx.rect(canvas, right, top, (float)width - right, bottom - top, -1644167168);
        this.block(0.0f, 0.0f, width, top);
        this.block(0.0f, bottom, width, (float)height - bottom);
        this.block(0.0f, top, left, bottom - top);
        this.block(right, top, (float)width - right, bottom - top);
        Gfx.outline(canvas, r[0], r[1], r[2], r[3], look.modern ? look.u(16.0f) : 0.0f, look.u(3.0f), MenuLook.ACCENT);
    }

    private void block(float x, float y, float width, float height) {
        if (width <= 0.0f || height <= 0.0f) {
            return;
        }
        this.menu.hits().add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), new Runnable(){

            @Override
            public void run() {
            }
        });
    }

    static float[] cardPlace(MenuLook look, float[] box, float cw, float ch, int width, int height) {
        float gap = look.u(16.0f);
        if (box == null) {
            return new float[]{Math.max(gap, ((float)width - cw) / 2.0f), Math.max(gap, ((float)height - ch) / 2.0f)};
        }
        float maxTop = (float)height - ch - gap;
        float right = box[0] + box[2] + gap;
        if (right + cw + gap <= (float)width) {
            return new float[]{right, MenuGuide.clamp(box[1], gap, maxTop)};
        }
        float left = MenuGuide.clamp(box[0], gap, (float)width - cw - gap);
        float below = box[1] + box[3] + gap;
        if (below <= maxTop) {
            return new float[]{left, below};
        }
        float above = box[1] - gap - ch;
        if (above >= gap) {
            return new float[]{left, above};
        }
        float beside = box[0] - gap - cw;
        if (beside >= gap) {
            return new float[]{beside, MenuGuide.clamp(box[1], gap, maxTop)};
        }
        return new float[]{left, MenuGuide.clamp(below, gap, maxTop)};
    }

    private static float clamp(float value, float min, float max) {
        return Math.min(Math.max(min, value), Math.max(min, max));
    }

    private static float[] lerp(float[] from, float[] to, float t) {
        float[] out = new float[to.length];
        for (int i = 0; i < to.length; ++i) {
            float a = i < from.length ? from[i] : to[i];
            out[i] = a + (to[i] - a) * t;
        }
        return out;
    }

    private void bar(HudCanvas canvas, MenuLook look, float x, float y, float width, int count, int at) {
        float gap = look.u(6.0f);
        float seg = (width - gap * (float)(count - 1)) / (float)count;
        for (int i = 0; i < count; ++i) {
            Gfx.rect(canvas, x + (float)i * (seg + gap), y, seg, look.u(4.0f), i <= at ? MenuLook.ACCENT : -15790063);
        }
    }

    private float button(HudCanvas canvas, MenuLook look, float x, float y, String label, MenuLook.Kind kind, String key, int mouseX, int mouseY, long now, Runnable action) {
        return this.button(canvas, look, x, y, label, kind, key, mouseX, mouseY, now, action, false);
    }

    private float button(HudCanvas canvas, MenuLook look, float x, float y, String label, MenuLook.Kind kind, String key, int mouseX, int mouseY, long now, Runnable action, boolean fromRight) {
        float size = look.u(13.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(32.0f);
        float h = look.u(38.0f);
        float bx = fromRight ? x - w : x;
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(y), Math.round(w), Math.round(h));
        look.button(canvas, bx, y, w, h, label, kind, this.menu.hover(key, over, now), false, size);
        this.menu.hits().add(Math.round(bx), Math.round(y), Math.round(w), Math.round(h), action);
        return w;
    }

    private float smallButton(HudCanvas canvas, MenuLook look, float right, float y, String label, MenuLook.Kind kind, String key, int mouseX, int mouseY, long now, Runnable action) {
        float size = look.u(13.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(24.0f);
        float h = look.u(34.0f);
        float bx = right - w;
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(y), Math.round(w), Math.round(h));
        look.button(canvas, bx, y, w, h, label, kind, this.menu.hover(key, over, now), false, size);
        this.menu.hits().add(Math.round(bx), Math.round(y), Math.round(w), Math.round(h), action);
        return w;
    }

    private void ghost(HudCanvas canvas, MenuLook look, float x, float y, String label, String key, int mouseX, int mouseY, long now, Runnable action) {
        float size = look.u(13.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(32.0f);
        float h = look.u(38.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover(key, over, now);
        Type.draw(canvas, label, x + look.u(16.0f), y + (h - size * 1.2f) / 2.0f - look.u(1.0f), Type.Face.BOLD, size, MenuLook.mix(-1460801554, -1183762, lit));
        this.menu.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
    }

    private void ghostRight(HudCanvas canvas, MenuLook look, float right, float y, String label, String key, int mouseX, int mouseY, long now, Runnable action) {
        float w = Type.width(canvas, label, Type.Face.BOLD, look.u(13.0f)) + look.u(32.0f);
        this.ghost(canvas, look, right - w, y, label, key, mouseX, mouseY, now, action);
    }

    static enum Step {
        WELCOME,
        PRESET,
        VOICE,
        READY;

    }

    static final class Preset {
        final String id;
        final String icon;
        final List<String> modules;

        Preset(String id, String icon, String ... modules) {
            this.id = id;
            this.icon = icon;
            this.modules = Arrays.asList(modules);
        }

        String title() {
            return Lang.tr("guide.preset." + this.id);
        }
    }

    private static final class Stop {
        final HudMenu.Tab tab;
        final String drawer;
        final String spot;
        final boolean inside;
        final String text;

        Stop(HudMenu.Tab tab, String drawer, String spot, boolean inside, String text) {
            this.tab = tab;
            this.drawer = drawer;
            this.spot = spot;
            this.inside = inside;
            this.text = text;
        }
    }
}

