/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.Scroller;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;
import net.millida.core.voice.MicCheck;
import net.millida.core.voice.VoiceGroup;
import net.millida.core.voice.VoiceHooks;
import net.millida.core.voice.VoicePeers;
import net.millida.core.voice.VoiceSettings;
import net.millida.core.voice.VoiceState;

final class VoicePage
extends MenuPage {
    private static final int SECTION_NEAR = 0;
    private static final int SECTION_MUTED = 1;
    private static final int SECTION_GROUPS = 2;
    private static final float CARD_WIDTH = 400.0f;
    private static final float CARD_GAP = 14.0f;
    private static final float PAD = 16.0f;
    private static final float GAP = 14.0f;
    private static final float ROW_HEIGHT = 68.0f;
    private static final float CONTROL = 38.0f;
    private static final int METER_BLOCKS = 28;
    private static final int METER_LIT = -9649335;
    private static final int METER_LOUD = 19;
    private static final int METER_CLIP = 24;
    private static final int SUB = -1930563602;
    private static final int SEPARATOR = 0xFFFFFFF;
    private static final float LEAST_DB = -100.0f;
    private static final int WARN = -1743012;
    private static final int PASSWORD_MAX = 24;
    private static final int FIELD_NONE = 0;
    private static final int FIELD_NAME = 1;
    private static final int FIELD_PASSWORD = 2;
    private static final int[] GROUP_TYPE_CODES = new int[]{0, 1, 2};
    private final MicCheck check = new MicCheck();
    private final Scroller listScroller = new Scroller();
    private int section;
    private int listScroll;
    private int listScrollMax;
    private float listLeft;
    private float listTop;
    private float listRight;
    private float listBottom;
    private List<String> inputDevices;
    private List<String> outputDevices;
    private String capturing;
    private int focus = 0;
    private String groupName = "";
    private String groupPassword = "";
    private int groupType = 0;
    private boolean passwordNeeded;

    private static List<String> groupTypes() {
        return Arrays.asList(Lang.tr("voice.group.normal"), Lang.tr("voice.group.open"), Lang.tr("voice.group.isolated"));
    }

    VoicePage(HudMenu menu) {
        super(menu);
    }

    @Override
    void render(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        VoiceSettings voice = VoiceHooks.settings();
        if (voice == null) {
            this.scrollMax = 0;
            this.listScrollMax = 0;
            String hint = VoiceHooks.yieldedToSimpleVoiceChat() ? Lang.tr("voice.unavailable_svc") : Lang.tr("voice.unavailable_hint");
            this.empty(canvas, theme, x, top, width, bottom, Lang.tr("voice.unavailable"), hint);
            return;
        }
        if (this.section == 2 && !VoiceHooks.groupsAvailable()) {
            this.section = 0;
            this.focus = 0;
        }
        this.sampleCheck(now);
        MenuLook look = this.menu.look();
        float cardW = look.u(400.0f);
        float height = bottom - headerY;
        look.panel(canvas, x, headerY, cardW, height);
        this.mine(canvas, theme, look, voice, x, headerY, cardW, bottom, mouseX, mouseY, now);
        float rx = (float)x + cardW + look.u(14.0f);
        float rw = (float)(x + width) - rx;
        look.panel(canvas, rx, headerY, rw, height);
        this.others(canvas, theme, look, voice, rx, headerY, rw, bottom, mouseX, mouseY, now);
    }

    private void mine(HudCanvas canvas, Theme theme, MenuLook look, final VoiceSettings voice, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        float clipTop = top + look.u(2.0f);
        float clipBottom = bottom - look.u(7.0f);
        Area area = new Area(clipTop, clipBottom, x, x + width, mouseX, mouseY);
        float ix = x + look.u(16.0f);
        float iw = width - look.u(32.0f);
        canvas.clip(Math.round(x + look.u(2.0f)), Math.round(clipTop), Math.round(x + width - look.u(2.0f)), Math.round(clipBottom));
        float y = top + look.u(16.0f) - (float)this.scroll;
        this.captionWithState(canvas, look, Lang.tr("voice.my_mic"), ix, y, iw);
        y += look.u(33.0f);
        y += this.modes(canvas, look, area, voice, ix, y, iw, now) + look.u(14.0f);
        String modeHint = !voice.enabled() ? Lang.tr("voice.mode.off_hint") : (voice.pushToTalk() ? Lang.tr("voice.mode.ptt_hint") : Lang.tr("voice.mode.vad_hint"));
        y += this.paragraph(canvas, look, modeHint, ix, y, iw, -1930563602) + look.u(14.0f);
        float problems = this.problems(canvas, look, ix, y, iw);
        if (problems > 0.0f) {
            y += problems + look.u(14.0f);
        }
        if (voice.enabled() && voice.pushToTalk()) {
            y += this.keyRow(canvas, look, area, Lang.tr("voice.radio_key"), "key.millida.voice_talk", "V", ix, y, iw, now) + look.u(14.0f);
        }
        if (voice.enabled()) {
            y += this.level(canvas, look, area, voice, ix, y, iw, now) + look.u(14.0f);
            y += this.range(canvas, look, area, Lang.tr("voice.mic_volume"), VoicePage.percent(voice.micGain()), voice.micGain() / 4.0f, ix, y, iw, now, new HudMenu.Slider("v:gain"){

                @Override
                void set(float fraction) {
                    voice.micGain((float)Math.round(fraction * 4.0f * 20.0f) / 20.0f);
                    VoiceHooks.settingsChanged();
                }
            }) + look.u(14.0f);
        }
        look.caption(canvas, Lang.tr("voice.others"), ix, y += look.u(6.0f));
        y += look.u(15.0f) + look.u(18.0f);
        y += this.range(canvas, look, area, Lang.tr("voice.players_volume"), VoicePage.percent(voice.masterVolume()), voice.masterVolume() / 2.0f, ix, y, iw, now, new HudMenu.Slider("v:master"){

            @Override
            void set(float fraction) {
                voice.masterVolume((float)Math.round(fraction * 2.0f * 20.0f) / 20.0f);
                VoiceHooks.settingsChanged();
            }
        }) + look.u(14.0f);
        y = this.extras(canvas, look, area, voice, ix, y, iw, now);
        canvas.unclip();
        float content = y + (float)this.scroll - top + look.u(2.0f);
        this.scrollMax = Math.max(0, Math.round(content - (bottom - top)));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        this.menu.scrollbarAt(canvas, theme, Math.round(x + width - look.u(8.0f)), Math.round(clipTop), Math.round(clipBottom - clipTop), Math.round(content), this.scroll);
    }

    private float extras(HudCanvas canvas, MenuLook look, Area area, final VoiceSettings voice, float ix, float y, float iw, long now) {
        look.caption(canvas, Lang.tr("voice.controls"), ix, y += look.u(6.0f));
        y += look.u(15.0f) + look.u(14.0f);
        y += this.toggleRow(canvas, look, area, Lang.tr("voice.mic"), Lang.tr("voice.mic_hint", VoicePage.key("key.millida.voice_mute", "K")), !VoiceHooks.isMicMuted(), "v:mic", ix, y, iw, now, new Runnable(){

            @Override
            public void run() {
                VoiceHooks.toggleMute();
            }
        }) + look.u(14.0f);
        y += this.toggleRow(canvas, look, area, Lang.tr("voice.sound"), Lang.tr("voice.sound_hint", VoicePage.key("key.millida.voice_deafen", "H")), !VoiceHooks.isDeafened(), "v:sound", ix, y, iw, now, new Runnable(){

            @Override
            public void run() {
                VoiceHooks.toggleDeafen();
            }
        }) + look.u(14.0f);
        y += this.keyRow(canvas, look, area, Lang.tr("voice.whisper"), "key.millida.voice_whisper", "Z", ix, y, iw, now) + look.u(14.0f);
        if (VoiceHooks.partyAvailable()) {
            y += this.toggleRow(canvas, look, area, Lang.tr("voice.party"), Lang.tr("voice.party_hint"), voice.partyChannel(), "v:party", ix, y, iw, now, new Runnable(){

                @Override
                public void run() {
                    voice.partyChannel(!voice.partyChannel());
                    VoiceHooks.settingsChanged();
                }
            }) + look.u(14.0f);
        }
        look.caption(canvas, Lang.tr("voice.tab.devices"), ix, y += look.u(6.0f));
        y += look.u(15.0f) + look.u(14.0f);
        if (this.inputDevices == null || this.outputDevices == null) {
            this.inputDevices = VoicePage.deviceLabels(VoiceHooks.inputDevices());
            this.outputDevices = VoicePage.deviceLabels(VoiceHooks.outputDevices());
        }
        final List<String> inputs = this.inputDevices;
        final List<String> outputs = this.outputDevices;
        y += this.deviceRow(canvas, look, area, Lang.tr("voice.mic"), inputs, VoicePage.deviceIndex(inputs, voice.inputDevice()), "v:in", ix, y, iw, now, new HudMenu.Pick(){

            @Override
            public void pick(int index) {
                voice.inputDevice(index == 0 ? "" : (String)inputs.get(index));
                VoiceHooks.settingsChanged();
            }
        }) + look.u(14.0f);
        y += this.deviceRow(canvas, look, area, Lang.tr("voice.sound"), outputs, VoicePage.deviceIndex(outputs, voice.outputDevice()), "v:out", ix, y, iw, now, new HudMenu.Pick(){

            @Override
            public void pick(int index) {
                voice.outputDevice(index == 0 ? "" : (String)outputs.get(index));
                VoiceHooks.settingsChanged();
            }
        }) + look.u(14.0f);
        y += this.toggleRow(canvas, look, area, Lang.tr("voice.denoise"), Lang.tr("voice.denoise_hint"), voice.denoise(), "v:denoise", ix, y, iw, now, new Runnable(){

            @Override
            public void run() {
                voice.denoise(!voice.denoise());
                VoiceHooks.settingsChanged();
            }
        }) + look.u(14.0f);
        y += this.toggleRow(canvas, look, area, Lang.tr("voice.agc"), Lang.tr("voice.agc_hint"), voice.agc(), "v:agc", ix, y, iw, now, new Runnable(){

            @Override
            public void run() {
                voice.agc(!voice.agc());
                VoiceHooks.settingsChanged();
            }
        }) + look.u(14.0f);
        look.caption(canvas, Lang.tr("voice.check_title"), ix, y += look.u(6.0f));
        y += look.u(15.0f) + look.u(14.0f);
        y += this.checkRow(canvas, look, area, voice, ix, y, iw, now) + look.u(14.0f);
        return y;
    }

    private void captionWithState(HudCanvas canvas, MenuLook look, String caption, float x, float y, float width) {
        look.caption(canvas, caption, x, y);
        VoiceState state = VoiceHooks.state();
        String text = VoicePage.stateWord(state);
        long ping = VoiceHooks.pingMillis();
        if (state == VoiceState.MILLIDA && ping >= 0L) {
            text = text + " \u00b7 " + Lang.tr("voice.ms", ping);
        }
        float size = look.u(12.0f);
        float w = Type.width(canvas, text, Type.Face.REGULAR, size);
        Type.draw(canvas, text, x + width - w, y, Type.Face.REGULAR, size, -2131890194);
        float dot = look.u(6.0f);
        Gfx.rect(canvas, x + width - w - dot - look.u(6.0f), y + (size * 1.2f - dot) / 2.0f, dot, dot, VoicePage.stateColor(state));
    }

    private float modes(HudCanvas canvas, MenuLook look, Area area, final VoiceSettings voice, float x, float y, float width, long now) {
        String[] labels = new String[]{Lang.tr("voice.mode.ptt"), Lang.tr("voice.mode.voice"), Lang.tr("voice.mode.off")};
        final int current = !voice.enabled() ? 2 : (voice.pushToTalk() ? 0 : 1);
        float gap = look.u(6.0f);
        float w = (width - gap * (float)(labels.length - 1)) / (float)labels.length;
        for (int i = 0; i < labels.length; ++i) {
            final int index = i;
            float cx = x + (float)i * (w + gap);
            this.chip(canvas, look, area, cx, y, w, labels[i], null, i == current, "v:mode:" + i, now, new Runnable(){

                @Override
                public void run() {
                    if (index == current) {
                        return;
                    }
                    UiSounds.tab();
                    if (index == 2) {
                        voice.enabled(false);
                    } else {
                        voice.enabled(true);
                        voice.mode(index == 0 ? "ptt" : "vad");
                    }
                    voice.onboarded(true);
                    VoiceHooks.settingsChanged();
                }
            });
        }
        return look.u(34.0f);
    }

    private void chip(HudCanvas canvas, MenuLook look, Area area, float x, float y, float w, String label, String count, boolean on, String key, long now, Runnable action) {
        float h = look.u(34.0f);
        float lit = this.menu.hover(key, area.over(x, y, w, h), now);
        if (on) {
            Px.bevel(canvas, x, y, w, h, look.u(4.0f), MenuLook.mix(MenuLook.ACCENT, -9382561, lit), MenuLook.ACCENT_HI, look.u(3.0f), MenuLook.ACCENT_LO, look.u(5.0f));
        } else {
            Px.bevel(canvas, x, y, w, h, look.u(4.0f), MenuLook.mix(-14013392, -13355461, lit), 0x1FFFFFFF, look.u(2.0f), 0x66000000, look.u(4.0f));
        }
        float size = look.u(13.0f);
        float lw = Type.width(canvas, label, Type.Face.BOLD, size);
        float cw = count == null ? 0.0f : Type.width(canvas, count, Type.Face.REGULAR, size) + look.u(10.0f);
        float tx = x + (w - lw - cw) / 2.0f;
        float ty = y + (h - size * 1.2f) / 2.0f - look.u(1.0f);
        Type.draw(canvas, label, tx, ty, Type.Face.BOLD, size, on ? MenuLook.ON_ACCENT : -1183762);
        if (count != null) {
            Type.draw(canvas, count, tx + lw + look.u(10.0f), ty, Type.Face.REGULAR, size, on ? -1727651826 : -1460801554);
        }
        if (area.shows(y, h)) {
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        }
    }

    private float paragraph(HudCanvas canvas, MenuLook look, String text, float x, float y, float width, int colour) {
        if (text == null || text.trim().isEmpty()) {
            return 0.0f;
        }
        float size = look.u(12.0f);
        float line = look.u(16.8f);
        List<String> lines = VoicePage.wrap(canvas, text.trim(), Type.Face.REGULAR, size, width);
        for (int i = 0; i < lines.size(); ++i) {
            Type.draw(canvas, lines.get(i), x, y + (float)i * line + (line - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, colour);
        }
        return (float)lines.size() * line;
    }

    static List<String> wrap(HudCanvas canvas, String text, Type.Face face, float size, float width) {
        ArrayList<String> out = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" +")) {
            String next;
            String string = next = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && Type.width(canvas, next, face, size) > width) {
                out.add(line.toString());
                line.setLength(0);
                line.append(word);
                continue;
            }
            line.setLength(0);
            line.append(next);
        }
        if (line.length() > 0) {
            out.add(line.toString());
        }
        return out;
    }

    static boolean repeats(String fix, String reason) {
        if (fix == null || reason == null || reason.trim().isEmpty()) {
            return false;
        }
        return fix.toLowerCase(Locale.ROOT).contains(reason.trim().toLowerCase(Locale.ROOT));
    }

    private float problems(HudCanvas canvas, MenuLook look, float x, float y, float width) {
        VoiceState state = VoiceHooks.state();
        VoiceHooks.Screen screen = VoiceHooks.screen();
        ArrayList<String> texts = new ArrayList<String>();
        ArrayList<Integer> colours = new ArrayList<Integer>();
        if (!VoicePage.up()) {
            VoicePage.add(texts, colours, state == VoiceState.CONNECTING ? VoicePage.stateTitle(state) + " " + Lang.tr("voice.connecting_hint") : VoicePage.stateTitle(state), state == VoiceState.CONNECTING ? -1460801554 : -1743012);
            if ((state == VoiceState.DISABLED || state == VoiceState.FAILED) && screen != null) {
                String reason = screen.reason();
                String fix = screen.fix();
                if (!VoicePage.repeats(fix, reason)) {
                    VoicePage.add(texts, colours, reason, -1743012);
                }
                VoicePage.add(texts, colours, fix, -1930563602);
            }
        } else if (VoiceHooks.isDeafened()) {
            VoicePage.add(texts, colours, Lang.tr("voice.note.deafened"), -1743012);
        } else if (VoiceHooks.isMicMuted()) {
            VoicePage.add(texts, colours, Lang.tr("voice.note.muted"), -1743012);
        }
        if (VoiceHooks.microphoneFailed()) {
            VoicePage.add(texts, colours, Lang.tr("voice.note.no_mic"), -1743012);
        }
        if (VoiceHooks.speakerFailed()) {
            VoicePage.add(texts, colours, Lang.tr("voice.note.no_speakers"), -1743012);
        }
        if (VoiceHooks.microphoneSilent()) {
            VoicePage.add(texts, colours, Lang.tr("voice.note.silent_mic"), -1743012);
            if (screen != null) {
                VoicePage.add(texts, colours, screen.micSilentHint(), -1930563602);
            }
        }
        float used = 0.0f;
        for (int i = 0; i < texts.size(); ++i) {
            used += this.paragraph(canvas, look, (String)texts.get(i), x, y + used, width, (Integer)colours.get(i));
        }
        return used;
    }

    private static void add(List<String> texts, List<Integer> colours, String text, int colour) {
        if (text != null && !text.trim().isEmpty()) {
            texts.add(text.trim());
            colours.add(colour);
        }
    }

    private void label(HudCanvas canvas, MenuLook look, String text, float x, float y, float width) {
        Type.draw(canvas, Type.fit(canvas, text, Type.Face.REGULAR, look.u(14.0f), width), x, y, Type.Face.REGULAR, look.u(14.0f), -1183762);
    }

    private float keyRow(HudCanvas canvas, MenuLook look, Area area, String title, final String id, String fallback, float x, float y, float width, long now) {
        boolean waiting = id.equals(this.capturing);
        String name = waiting ? Lang.tr("voice.press_key") : VoicePage.key(id, fallback);
        float size = look.u(13.0f);
        float h = look.u(38.0f);
        float bw = Math.max(look.u(41.0f), Type.width(canvas, name, Type.Face.BOLD, size) + look.u(28.0f));
        float bx = x + width - bw;
        float ly = y + (h - look.u(14.0f) * 1.2f) / 2.0f;
        if (waiting) {
            Type.draw(canvas, Type.fit(canvas, Lang.tr("voice.press_key_hint"), Type.Face.REGULAR, look.u(12.0f), width - bw - look.u(10.0f)), x, y + (h - look.u(12.0f) * 1.2f) / 2.0f, Type.Face.REGULAR, look.u(12.0f), -1460801554);
        } else {
            this.label(canvas, look, title, x, ly, width - bw - look.u(10.0f));
        }
        boolean over = area.over(bx, y, bw, h);
        look.button(canvas, bx, y, bw, h, name, waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, this.menu.hover("v:key:" + id, over, now), false, size);
        if (area.shows(y, h)) {
            this.hits.add(Math.round(bx), Math.round(y), Math.round(bw), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    if (VoiceHooks.screen() == null) {
                        VoicePage.this.say(Lang.tr("voice.keys_in_controls"), System.currentTimeMillis());
                        return;
                    }
                    VoicePage.this.capturing = id;
                }
            });
        }
        return h;
    }

    private float toggleRow(HudCanvas canvas, MenuLook look, Area area, String title, String hint, final boolean on, String key, float x, float y, float width, long now, final Runnable action) {
        float h = look.u(38.0f);
        float tw = look.u(42.0f);
        float room = width - tw - look.u(12.0f);
        this.label(canvas, look, title, x, y + look.u(1.0f), room);
        Type.draw(canvas, Type.fit(canvas, hint, Type.Face.REGULAR, look.u(12.0f), room), x, y + look.u(21.0f), Type.Face.REGULAR, look.u(12.0f), -1930563602);
        look.toggle(canvas, x + width - tw, y + (h - look.u(22.0f)) / 2.0f, this.menu.motion().to(key, on ? 1.0f : 0.0f, now));
        if (area.shows(y, h)) {
            this.hits.add(Math.round(x), Math.round(y), Math.round(width), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    action.run();
                    UiSounds.toggle(!on);
                }
            });
        }
        return h;
    }

    private float level(HudCanvas canvas, MenuLook look, Area area, final VoiceSettings voice, float x, float y, float width, long now) {
        boolean vad = !voice.pushToTalk();
        this.label(canvas, look, Lang.tr("voice.level"), x, y, width / 2.0f);
        float threshold = VoicePage.fraction(voice.vadThreshold());
        if (vad) {
            this.value(canvas, look, Lang.tr("voice.threshold_value", Math.round(threshold * 100.0f)), x, y, width);
        }
        float my = y + look.u(27.0f);
        float mh = look.u(24.0f);
        double db = VoiceHooks.microphoneLevelDb();
        int lit = Math.round(VoicePage.fraction(db) * 28.0f);
        boolean quiet = vad && VoicePage.fraction(db) < threshold;
        float gap = look.u(3.0f);
        float bw = (width - gap * 27.0f) / 28.0f;
        for (int i = 0; i < 28; ++i) {
            int colour;
            int n = i >= lit ? -15790063 : (i >= 24 ? -1750963 : (colour = i >= 19 ? -10179 : -9649335));
            if (i < lit && quiet) {
                colour = Px.blend(-15197924, colour & 0xFFFFFF | 0x59000000);
            }
            Gfx.rect(canvas, x + (float)i * (bw + gap), my, bw, mh, colour);
        }
        float used = look.u(27.0f) + mh;
        if (!vad) {
            return used;
        }
        Gfx.rect(canvas, x + width * threshold - look.u(1.0f), my - look.u(4.0f), look.u(2.0f), mh + look.u(8.0f), -1);
        float ty = my + mh + look.u(14.0f) + look.u(7.0f);
        this.menu.track(canvas, x, ty, width, threshold, new HudMenu.Slider("v:threshold"){

            @Override
            void set(float fraction) {
                voice.vadThreshold(Math.round(-100.0f - -100.0f * fraction));
                VoiceHooks.settingsChanged();
            }
        }, area.shows(ty - look.u(12.0f), look.u(30.0f)), now);
        return ty + look.u(6.0f) - y;
    }

    private void value(HudCanvas canvas, MenuLook look, String text, float x, float y, float width) {
        float size = look.u(13.0f);
        float w = Type.width(canvas, text, Type.Face.REGULAR, size);
        Type.draw(canvas, text, x + width - w, y + look.u(1.0f), Type.Face.REGULAR, size, -1460801554);
    }

    private float range(HudCanvas canvas, MenuLook look, Area area, String title, String text, float fraction, float x, float y, float width, long now, HudMenu.Slider slider) {
        float vw = Type.width(canvas, text, Type.Face.REGULAR, look.u(13.0f));
        this.label(canvas, look, title, x, y, width - vw - look.u(10.0f));
        this.value(canvas, look, text, x, y, width);
        float ty = y + look.u(27.0f);
        this.menu.track(canvas, x, ty, width, fraction, slider, area.shows(ty - look.u(12.0f), look.u(30.0f)), now);
        return look.u(33.0f);
    }

    private float deviceRow(HudCanvas canvas, MenuLook look, Area area, String title, final List<String> labels, final int selected, String key, float x, float y, float width, long now, final HudMenu.Pick pick) {
        this.label(canvas, look, title, x, y, width);
        final float by = y + look.u(27.0f);
        final float bh = look.u(38.0f);
        boolean over = area.over(x, by, width, bh);
        look.button(canvas, x, by, width, bh, "", MenuLook.Kind.DARK, this.menu.hover(key, over, now), false, look.u(13.0f));
        String current = labels.get(Math.max(0, Math.min(selected, labels.size() - 1)));
        float size = look.u(13.0f);
        float icon = look.u(14.0f);
        Type.draw(canvas, Type.fit(canvas, current, Type.Face.REGULAR, size, width - look.u(28.0f) - icon - look.u(8.0f)), x + look.u(14.0f), by + (bh - size * 1.2f) / 2.0f - look.u(1.0f), Type.Face.REGULAR, size, -1183762);
        PxArt.icon(canvas, "chev-d", x + width - look.u(14.0f) - icon, by + (bh - icon) / 2.0f - look.u(1.0f), icon, true, -1460801554);
        final float bx = x;
        final float bw = width;
        if (area.shows(by, bh)) {
            this.hits.add(Math.round(x), Math.round(by), Math.round(width), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    VoicePage.this.menu.pickList(Math.round(bx), Math.round(by), Math.round(by + bh), Math.round(bw), labels, selected, pick);
                }
            });
        }
        return look.u(27.0f) + bh;
    }

    private float checkRow(HudCanvas canvas, MenuLook look, Area area, VoiceSettings voice, float x, float y, float width, long now) {
        boolean running = this.check.running();
        MicCheck.Verdict verdict = this.check.verdict(!voice.pushToTalk(), voice.vadThreshold(), VoiceHooks.isMicMuted());
        String label = running ? Lang.tr("voice.check_listening", this.check.secondsLeft(now)) : Lang.tr("voice.check");
        float size = look.u(13.0f);
        float h = look.u(38.0f);
        float bw = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(32.0f);
        float bx = x + width - bw;
        String hint = VoicePage.verdictText(verdict);
        if (hint.isEmpty()) {
            String string = hint = running ? Lang.tr("voice.check_running_hint") : Lang.tr("voice.check_hint");
        }
        int colour = verdict == MicCheck.Verdict.OK ? MenuLook.ACCENT : (verdict == MicCheck.Verdict.NONE || verdict == MicCheck.Verdict.RUNNING || verdict == MicCheck.Verdict.OFFLINE ? -1930563602 : -1743012);
        boolean over = area.over(bx, y, bw, h);
        look.button(canvas, bx, y, bw, h, label, MenuLook.Kind.DARK, running ? 0.0f : this.menu.hover("v:check", over, now), running, size);
        float text = this.paragraph(canvas, look, hint, x, y, width - bw - look.u(12.0f), colour);
        if (!running && area.shows(y, h)) {
            this.hits.add(Math.round(bx), Math.round(y), Math.round(bw), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    VoicePage.this.check.start(System.currentTimeMillis());
                }
            });
        }
        return Math.max(h, text);
    }

    private void others(HudCanvas canvas, Theme theme, MenuLook look, VoiceSettings voice, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        float start;
        VoiceHooks.Screen screen = VoiceHooks.screen();
        List<? extends VoicePeers.Peer> loaded = screen == null ? null : screen.nearby();
        ArrayList<VoicePeers.Peer> near = new ArrayList<VoicePeers.Peer>();
        HashMap<UUID, String> names = new HashMap<UUID, String>();
        boolean renamed = false;
        if (loaded != null) {
            for (VoicePeers.Peer peer : loaded) {
                names.put(peer.id(), peer.name());
                if (voice.muted(peer.id())) {
                    renamed |= voice.mutedName(peer.id(), peer.name());
                    continue;
                }
                near.add(peer);
            }
        }
        ArrayList<VoicePeers.Peer> party = new ArrayList<VoicePeers.Peer>();
        for (VoicePeers.Peer peer : VoiceHooks.partyMembers()) {
            names.put(peer.id(), peer.name());
            if (voice.muted(peer.id())) {
                renamed |= voice.mutedName(peer.id(), peer.name());
                continue;
            }
            party.add(peer);
        }
        if (renamed) {
            VoiceHooks.settingsChanged();
        }
        ArrayList<UUID> arrayList = new ArrayList<UUID>(voice.mutedPlayers());
        boolean groups = VoiceHooks.groupsAvailable();
        float ix = x + look.u(16.0f);
        float iw = width - look.u(32.0f);
        int tabs = groups ? 3 : 2;
        float gap = look.u(6.0f);
        float cw = (iw - gap * (float)(tabs - 1)) / (float)tabs;
        Area chips = new Area(top, bottom, x, x + width, mouseX, mouseY);
        String[] labels = new String[]{Lang.tr("voice.nearby"), Lang.tr("voice.muted_tab"), Lang.tr("voice.tab.groups")};
        String[] counts = new String[]{String.valueOf(near.size() + party.size()), String.valueOf(arrayList.size()), null};
        for (int i = 0; i < tabs; ++i) {
            final int index = i;
            this.chip(canvas, look, chips, ix + (float)i * (cw + gap), top + look.u(16.0f), cw, labels[i], counts[i], i == this.section, "v:tab:" + i, now, new Runnable(){

                @Override
                public void run() {
                    if (index != VoicePage.this.section) {
                        UiSounds.tab();
                        VoicePage.this.section = index;
                        VoicePage.this.listScroll = 0;
                        VoicePage.this.focus = 0;
                    }
                }
            });
        }
        this.listLeft = x;
        this.listRight = x + width;
        this.listTop = top + look.u(56.0f);
        this.listBottom = bottom - look.u(8.0f);
        this.listScroll = this.listScroller.frame(this.listScroll, now, false);
        Area area = new Area(this.listTop, this.listBottom, this.listLeft, this.listRight, mouseX, mouseY);
        float rowX = ix;
        float rowW = width - look.u(16.0f) - look.u(10.0f);
        canvas.clip(Math.round(x + look.u(2.0f)), Math.round(this.listTop), Math.round(x + width - look.u(2.0f)), Math.round(this.listBottom));
        float y = start = top + look.u(60.0f) - (float)this.listScroll;
        if (this.section == 2) {
            y = this.groups(canvas, look, area, rowX, y, rowW, now);
        } else if (this.section == 1) {
            if (arrayList.isEmpty()) {
                canvas.unclip();
                this.emptyList(canvas, theme, x, width, bottom, Lang.tr("voice.muted_none"), Lang.tr("voice.muted_none_hint"));
                return;
            }
            List<UUID> sorted = VoicePage.sortedMuted(voice, arrayList, names);
            for (int i = 0; i < sorted.size(); ++i) {
                UUID id = sorted.get(i);
                String name = VoicePage.nameOf(voice, names, id);
                this.peerRow(canvas, look, area, voice, id, name, names.containsKey(id), true, rowX, y, rowW, i < sorted.size() - 1, now);
                y += look.u(68.0f);
            }
        } else {
            VoicePeers.Peer peer;
            int i;
            if (near.isEmpty() && party.isEmpty()) {
                canvas.unclip();
                this.emptyList(canvas, theme, x, width, bottom, Lang.tr("voice.near_none"), VoicePage.up() ? Lang.tr("voice.nearby_empty") : Lang.tr("voice.nearby_offline"));
                return;
            }
            for (i = 0; i < near.size(); ++i) {
                peer = (VoicePeers.Peer)near.get(i);
                this.peerRow(canvas, look, area, voice, peer.id(), peer.name(), true, false, rowX, y, rowW, i < near.size() - 1, now);
                y += look.u(68.0f);
            }
            if (!party.isEmpty()) {
                look.caption(canvas, Lang.tr("voice.party_caption"), rowX, y += look.u(14.0f));
                y += look.u(15.0f) + look.u(4.0f);
                for (i = 0; i < party.size(); ++i) {
                    peer = (VoicePeers.Peer)party.get(i);
                    this.peerRow(canvas, look, area, voice, peer.id(), peer.name(), true, false, rowX, y, rowW, i < party.size() - 1, now);
                    y += look.u(68.0f);
                }
            }
            y += look.u(14.0f);
            y += this.paragraph(canvas, look, Lang.tr("voice.players_note", VoicePage.key("key.millida.voice_mute_player", "U")), rowX, y, rowW, -1930563602);
        }
        canvas.unclip();
        float content = y - start + look.u(4.0f);
        this.listScrollMax = Math.max(0, Math.round(content - (this.listBottom - (top + look.u(60.0f)))));
        this.listScroll = Math.max(0, Math.min(this.listScroll, this.listScrollMax));
        this.listScroller.drew(this.listScroll, this.listScrollMax);
        int barTop = Math.round(top + look.u(60.0f));
        this.menu.scrollbarAt(canvas, theme, Math.round(x + width - look.u(8.0f)), barTop, Math.round(this.listBottom - (float)barTop), Math.round(content), this.listScroll);
    }

    private void emptyList(HudCanvas canvas, Theme theme, float x, float width, float bottom, String title, String hint) {
        this.listScrollMax = 0;
        this.listScroll = 0;
        this.listScroller.drew(0, 0);
        this.empty(canvas, theme, Math.round(x), Math.round(this.listTop), Math.round(width), Math.round(bottom), title, hint);
    }

    private static List<UUID> sortedMuted(final VoiceSettings voice, List<UUID> muted, final Map<UUID, String> names) {
        ArrayList<UUID> out = new ArrayList<UUID>(muted);
        Collections.sort(out, new Comparator<UUID>(){

            @Override
            public int compare(UUID a, UUID b) {
                return VoicePage.nameOf(voice, names, a).toLowerCase(Locale.ROOT).compareTo(VoicePage.nameOf(voice, names, b).toLowerCase(Locale.ROOT));
            }
        });
        return out;
    }

    private static String nameOf(VoiceSettings voice, Map<UUID, String> names, UUID id) {
        String name = names.get(id);
        if (name == null || name.isEmpty()) {
            name = voice.mutedName(id);
        }
        return name == null || name.isEmpty() ? id.toString().substring(0, 8) : name;
    }

    private void peerRow(HudCanvas canvas, MenuLook look, Area area, final VoiceSettings voice, final UUID id, final String name, boolean here, final boolean mutedTab, float x, float y, float width, boolean separator, long now) {
        Heads.draw(canvas, name, x, y + look.u(14.0f), look.u(40.0f));
        boolean speaking = !mutedTab && VoiceHooks.isSpeaking(id);
        boolean off = VoiceHooks.isVoiceDisabled(id);
        String sub = mutedTab ? (here ? Lang.tr("voice.peer.near") : Lang.tr("voice.peer.away")) : (off ? Lang.tr("voice.peer.off") : (speaking ? Lang.tr("voice.peer.speaking") : Lang.tr("voice.peer.near")));
        String action = mutedTab ? Lang.tr("voice.unmute_full") : Lang.tr("voice.mute");
        float bh = look.u(38.0f);
        float icon = look.u(16.0f);
        float size = look.u(12.0f);
        float bw = look.u(16.0f) + icon + look.u(8.0f) + Type.width(canvas, action, Type.Face.BOLD, size) + look.u(16.0f);
        float bx = x + width - bw;
        float by = y + look.u(15.0f);
        float textRoom = width - look.u(54.0f) - bw - look.u(14.0f) - (mutedTab ? 0.0f : look.u(110.0f) + look.u(14.0f));
        Type.draw(canvas, HudMenu.fitBold(canvas, name, textRoom, look.u(15.0f)), x + look.u(54.0f), y + look.u(16.0f), Type.Face.BOLD, look.u(15.0f), off && !mutedTab ? -1460801554 : -1183762);
        Type.draw(canvas, sub, x + look.u(54.0f), y + look.u(38.0f), Type.Face.REGULAR, size, speaking ? MenuLook.ACCENT : -1930563602);
        if (!mutedTab) {
            float tw = look.u(110.0f);
            float tx = bx - look.u(14.0f) - tw;
            float ty = y + look.u(31.0f);
            this.menu.track(canvas, tx, ty, tw, voice.playerVolume(id) / 2.0f, new HudMenu.Slider("v:vol:" + id){

                @Override
                void set(float fraction) {
                    voice.playerVolume(id, (float)Math.round(fraction * 2.0f * 20.0f) / 20.0f);
                    VoiceHooks.settingsChanged();
                }
            }, area.shows(ty - look.u(12.0f), look.u(30.0f)), now);
        }
        boolean over = area.over(bx, by, bw, bh);
        MenuLook.Kind kind = mutedTab ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK;
        look.button(canvas, bx, by, bw, bh, "", kind, this.menu.hover("v:m:" + id, over, now), false, size);
        int ink = mutedTab ? MenuLook.ON_ACCENT : -1183762;
        PxArt.icon(canvas, mutedTab ? "volume" : "mute", bx + look.u(16.0f), by + (bh - icon) / 2.0f - look.u(1.0f), icon, true, ink);
        Type.draw(canvas, action, bx + look.u(16.0f) + icon + look.u(8.0f), by + (bh - size * 1.2f) / 2.0f - look.u(1.0f), Type.Face.BOLD, size, ink);
        if (area.shows(by, bh)) {
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    voice.muted(id, !mutedTab, name);
                    VoiceHooks.settingsChanged();
                    UiSounds.voiceMuted(!mutedTab);
                }
            });
        }
        if (separator) {
            Gfx.rect(canvas, x, y + look.u(68.0f) - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
        }
    }

    private float groups(HudCanvas canvas, MenuLook look, Area area, float x, float y, float width, long now) {
        boolean over;
        y += this.paragraph(canvas, look, Lang.tr("voice.groups_note"), x, y, width, -1930563602) + look.u(14.0f);
        VoiceGroup current = VoiceHooks.currentGroup();
        if (current == null) {
            y += this.paragraph(canvas, look, Lang.tr("voice.no_group"), x, y, width, -1460801554) + look.u(14.0f);
        } else {
            List<String> members = VoiceHooks.groupMembers(current.id);
            this.groupRow(canvas, look, area, Lang.tr("voice.group_named", current.name), members.isEmpty() ? Lang.tr("voice.group_empty") : Lang.tr("voice.group_members", VoicePage.join(members)), Lang.tr("voice.leave"), MenuLook.Kind.DARK, "v:g:leave", x, y, width, true, now, new Runnable(){

                @Override
                public void run() {
                    VoiceHooks.leaveGroup();
                }
            });
            y += look.u(68.0f) + look.u(14.0f);
        }
        if (VoiceHooks.groupPasswordWrong()) {
            y += this.paragraph(canvas, look, Lang.tr("voice.wrong_password"), x, y, width, -1743012) + look.u(14.0f);
        } else if (this.passwordNeeded) {
            y += this.paragraph(canvas, look, Lang.tr("voice.password_needed"), x, y, width, -1460801554) + look.u(14.0f);
        }
        look.caption(canvas, Lang.tr("voice.server_groups"), x, y);
        y += look.u(15.0f) + look.u(4.0f);
        ArrayList<VoiceGroup> others = new ArrayList<VoiceGroup>();
        for (final VoiceGroup group : VoiceHooks.groups()) {
            if (current != null && group.id.equals(current.id)) continue;
            others.add(group);
        }
        if (others.isEmpty()) {
            y += look.u(8.0f);
            y += this.paragraph(canvas, look, Lang.tr("voice.no_groups"), x, y, width, -1930563602) + look.u(14.0f);
        }
        for (int i = 0; i < others.size(); ++i) {
            VoiceGroup group;
            group = (VoiceGroup)others.get(i);
            int count = VoiceHooks.groupMembers(group.id).size();
            String detail = Lang.tr("voice.group_detail", VoicePage.groupType(group.type), count) + (group.hasPassword ? " \u00b7 " + Lang.tr("voice.group_locked") : "");
            this.groupRow(canvas, look, area, group.name, detail, Lang.tr("voice.join"), MenuLook.Kind.GREEN, "v:g:" + group.id, x, y, width, i < others.size() - 1, now, new Runnable(){

                @Override
                public void run() {
                    VoicePage.this.joinGroup(group);
                }
            });
            y += look.u(68.0f);
        }
        look.caption(canvas, Lang.tr("voice.new_group"), x, y += look.u(20.0f));
        y += look.u(15.0f) + look.u(14.0f);
        y += this.fieldRow(canvas, look, area, Lang.tr("voice.group_name"), this.groupName, Lang.tr("voice.group_name_hint", 24), false, 1, x, y, width, now) + look.u(14.0f);
        y += this.fieldRow(canvas, look, area, Lang.tr("voice.group_password"), this.groupPassword, Lang.tr("voice.optional"), true, 2, x, y, width, now) + look.u(14.0f);
        this.label(canvas, look, Lang.tr("voice.group_type"), x, y + look.u(8.0f), width / 2.0f);
        float half = Math.min(look.u(360.0f), width / 2.0f);
        float gap = look.u(6.0f);
        List<String> types = VoicePage.groupTypes();
        float cw = (half - gap * (float)(types.size() - 1)) / (float)types.size();
        for (int i = 0; i < types.size(); ++i) {
            final int code = GROUP_TYPE_CODES[i];
            this.chip(canvas, look, area, x + width - half + (float)i * (cw + gap), y, cw, types.get(i), null, this.groupType == code, "v:gt:" + i, now, new Runnable(){

                @Override
                public void run() {
                    VoicePage.this.groupType = code;
                }
            });
        }
        y += look.u(34.0f) + look.u(8.0f);
        y += this.paragraph(canvas, look, VoicePage.groupTypeHint(this.groupType), x + width - half, y, half, -1930563602) + look.u(14.0f);
        boolean ready = VoiceGroup.validName(this.groupName) && VoiceGroup.validPassword(this.groupPassword);
        String create = Lang.tr("voice.create");
        float size = look.u(13.0f);
        float bh = look.u(38.0f);
        float bw = Type.width(canvas, create, Type.Face.BOLD, size) + look.u(32.0f);
        float bx = x + width - bw;
        this.paragraph(canvas, look, ready ? Lang.tr("voice.create_ready") : Lang.tr("voice.create_need_name"), x, y + (bh - look.u(16.8f)) / 2.0f, width - bw - look.u(12.0f), -1930563602);
        boolean bl = over = ready && area.over(bx, y, bw, bh);
        if (ready) {
            look.button(canvas, bx, y, bw, bh, create, MenuLook.Kind.GREEN, this.menu.hover("v:g:create", over, now), false, size);
        } else {
            Gfx.pushAlpha(0.5f);
            look.button(canvas, bx, y, bw, bh, create, MenuLook.Kind.DARK, 0.0f, false, size);
            Gfx.popAlpha();
        }
        if (ready && area.shows(y, bh)) {
            this.hits.add(Math.round(bx), Math.round(y), Math.round(bw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    VoicePage.this.createGroup();
                }
            });
        }
        return y + bh;
    }

    private void groupRow(HudCanvas canvas, MenuLook look, Area area, String title, String detail, String action, MenuLook.Kind kind, String key, float x, float y, float width, boolean separator, long now, Runnable run) {
        float size = look.u(13.0f);
        float bh = look.u(38.0f);
        float bw = Type.width(canvas, action, Type.Face.BOLD, size) + look.u(32.0f);
        float bx = x + width - bw;
        float by = y + look.u(15.0f);
        float box = look.u(40.0f);
        Gfx.notch(canvas, x, y + look.u(14.0f), box, box, look.u(4.0f), -14013392);
        PxArt.icon(canvas, "users", x + look.u(8.0f), y + look.u(22.0f), box - look.u(16.0f), true, -1460801554);
        float room = width - look.u(54.0f) - bw - look.u(14.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, title, room, look.u(15.0f)), x + look.u(54.0f), y + look.u(16.0f), Type.Face.BOLD, look.u(15.0f), -1183762);
        Type.draw(canvas, Type.fit(canvas, detail, Type.Face.REGULAR, look.u(12.0f), room), x + look.u(54.0f), y + look.u(38.0f), Type.Face.REGULAR, look.u(12.0f), -1930563602);
        look.button(canvas, bx, by, bw, bh, action, kind, this.menu.hover(key, area.over(bx, by, bw, bh), now), false, size);
        if (area.shows(by, bh)) {
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), run);
        }
        if (separator) {
            Gfx.rect(canvas, x, y + look.u(68.0f) - look.u(1.0f), width, look.u(1.0f), 0xFFFFFFF);
        }
    }

    private float fieldRow(HudCanvas canvas, MenuLook look, Area area, String title, String value, String placeholder, boolean secret, final int which, float x, float y, float width, long now) {
        float h = look.u(38.0f);
        float fw = Math.min(look.u(360.0f), width / 2.0f);
        float fx = x + width - fw;
        this.label(canvas, look, title, x, y + (h - look.u(14.0f) * 1.2f) / 2.0f, width - fw - look.u(12.0f));
        look.field(canvas, fx, y, fw, h, secret ? VoicePage.mask(value.length()) : value, placeholder, this.focus == which, now);
        if (area.shows(y, h)) {
            this.hits.add(Math.round(fx), Math.round(y), Math.round(fw), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    VoicePage.this.focus = which;
                }
            });
        }
        return h;
    }

    private static String stateWord(VoiceState state) {
        switch (state) {
            case SVC: {
                return Lang.tr("voice.state.server");
            }
            case MILLIDA: {
                return Lang.tr("voice.state.millida");
            }
            case CONNECTING: {
                return Lang.tr("voice.state.connecting");
            }
            case FAILED: {
                return Lang.tr("voice.state.failed");
            }
        }
        return Lang.tr("voice.state.off");
    }

    private static String stateTitle(VoiceState state) {
        switch (state) {
            case SVC: {
                return Lang.tr("voice.state.server_long");
            }
            case MILLIDA: {
                return Lang.tr("voice.state.millida_long");
            }
            case CONNECTING: {
                return Lang.tr("voice.state.connecting_long");
            }
            case FAILED: {
                return Lang.tr("voice.state.failed_long");
            }
        }
        return Lang.tr("voice.state.off_long");
    }

    private static int stateColor(VoiceState state) {
        if (state == VoiceState.SVC || state == VoiceState.MILLIDA) {
            return MenuLook.ACCENT;
        }
        return state == VoiceState.FAILED ? -1743012 : -2131890194;
    }

    private static boolean up() {
        VoiceState state = VoiceHooks.state();
        return state == VoiceState.SVC || state == VoiceState.MILLIDA;
    }

    static String key(String id, String fallback) {
        VoiceHooks.Screen screen = VoiceHooks.screen();
        String name = screen == null ? null : screen.keyName(id, fallback);
        return name == null || name.isEmpty() ? fallback : name;
    }

    static float fraction(double db) {
        double clamped = Math.max(-100.0, Math.min(0.0, db));
        return (float)((clamped - -100.0) / 100.0);
    }

    private static String percent(float value) {
        return Math.round(value * 100.0f) + "%";
    }

    private void sampleCheck(long now) {
        if (!this.check.running()) {
            return;
        }
        boolean connected = VoicePage.up() && !VoiceHooks.microphoneFailed();
        this.check.sample(VoiceHooks.microphoneLevelDb(), connected, now);
    }

    private static String verdictText(MicCheck.Verdict verdict) {
        VoiceHooks.Screen screen = VoiceHooks.screen();
        if (screen == null || verdict == MicCheck.Verdict.NONE) {
            return "";
        }
        String text = screen.checkVerdict(verdict);
        return text == null ? "" : text;
    }

    static List<String> deviceLabels(List<String> devices) {
        ArrayList<String> out = new ArrayList<String>();
        out.add(Lang.tr("voice.system_device"));
        if (devices != null) {
            for (String device : devices) {
                if (device == null || device.isEmpty() || out.contains(device)) continue;
                out.add(device);
            }
        }
        return out;
    }

    static int deviceIndex(List<String> labels, String device) {
        if (device == null || device.isEmpty()) {
            return 0;
        }
        int at = labels.indexOf(device);
        return at < 0 ? 0 : at;
    }

    private static String mask(int length) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < length; ++i) {
            out.append('*');
        }
        return out.toString();
    }

    private static String join(List<String> names) {
        StringBuilder out = new StringBuilder();
        for (String name : names) {
            if (out.length() > 0) {
                out.append(", ");
            }
            out.append(name);
        }
        return out.toString();
    }

    private static int typeIndex(int type) {
        for (int i = 0; i < GROUP_TYPE_CODES.length; ++i) {
            if (GROUP_TYPE_CODES[i] != type) continue;
            return i;
        }
        return 0;
    }

    private static String groupType(int type) {
        return VoicePage.groupTypes().get(VoicePage.typeIndex(type));
    }

    private static String groupTypeHint(int type) {
        if (type == 1) {
            return Lang.tr("voice.group_open_hint");
        }
        if (type == 2) {
            return Lang.tr("voice.group_isolated_hint");
        }
        return Lang.tr("voice.group_normal_hint");
    }

    private void joinGroup(VoiceGroup group) {
        if (group.hasPassword && this.groupPassword.isEmpty()) {
            this.passwordNeeded = true;
            this.focus = 2;
            return;
        }
        this.passwordNeeded = false;
        VoiceHooks.joinGroup(group.id, group.hasPassword ? this.groupPassword : null);
    }

    private void createGroup() {
        if (!VoiceGroup.validName(this.groupName) || !VoiceGroup.validPassword(this.groupPassword)) {
            return;
        }
        this.passwordNeeded = false;
        if (VoiceHooks.createGroup(this.groupName, this.groupPassword, this.groupType)) {
            this.groupName = "";
            this.groupPassword = "";
            this.focus = 0;
        }
    }

    private boolean overList(int x, int y) {
        return (float)x >= this.listLeft && (float)x < this.listRight && (float)y >= this.listTop - this.menu.look().u(56.0f) && (float)y < this.listBottom;
    }

    @Override
    int wheelStep(int x, int y) {
        if (!this.overList(x, y)) {
            return -1;
        }
        return this.listScrollMax > 0 ? 24 : 0;
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        if (!this.overList(x, y)) {
            return false;
        }
        this.listScroller.wheel(amount > 0.0 ? -24 : 24, this.listScrollMax);
        return true;
    }

    @Override
    boolean type(char character) {
        if (this.capturing != null) {
            return true;
        }
        if (this.focus == 0 || character < ' ' || character == '\u007f') {
            return false;
        }
        if (this.focus == 1 && this.groupName.length() < 24) {
            this.groupName = this.groupName + character;
        } else if (this.focus == 2 && this.groupPassword.length() < 24) {
            this.groupPassword = this.groupPassword + character;
        }
        return true;
    }

    @Override
    boolean backspace() {
        if (this.capturing != null) {
            this.bind(0);
            return true;
        }
        if (this.focus == 1 && !this.groupName.isEmpty()) {
            this.groupName = this.groupName.substring(0, this.groupName.length() - 1);
        } else if (this.focus == 2 && !this.groupPassword.isEmpty()) {
            this.groupPassword = this.groupPassword.substring(0, this.groupPassword.length() - 1);
        }
        return this.focus != 0;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (this.capturing != null) {
            this.bind(code);
            return true;
        }
        if (this.focus != 0 && enter) {
            this.createGroup();
            return true;
        }
        return false;
    }

    private void bind(int code) {
        String id = this.capturing;
        this.capturing = null;
        VoiceHooks.Screen screen = VoiceHooks.screen();
        if (screen == null || !screen.rebind(id, code)) {
            this.say(Lang.tr("voice.key_controls_only"), System.currentTimeMillis());
        }
    }

    @Override
    boolean back() {
        if (this.capturing != null) {
            this.capturing = null;
            return true;
        }
        if (this.focus != 0) {
            this.focus = 0;
            return true;
        }
        return false;
    }

    @Override
    void entered() {
        super.entered();
        this.listScroll = 0;
        this.inputDevices = null;
        this.outputDevices = null;
        this.capturing = null;
        this.focus = 0;
        VoiceHooks.setupHintSeen();
    }

    @Override
    boolean typing() {
        return this.capturing != null || this.focus != 0;
    }

    @Override
    void left() {
        this.capturing = null;
        this.focus = 0;
    }

    @Override
    void closed() {
        this.capturing = null;
        this.focus = 0;
    }

    @Override
    String memory() {
        return String.valueOf(this.section);
    }

    @Override
    void recall(String value) {
        int saved = HudMenu.number(value);
        this.section = saved >= 0 && saved <= 2 ? saved : 0;
    }

    private static final class Area {
        final float top;
        final float bottom;
        final int mouseX;
        final int mouseY;

        Area(float top, float bottom, float left, float right, int mouseX, int mouseY) {
            this.top = top;
            this.bottom = bottom;
            boolean inside = (float)mouseX >= left && (float)mouseX < right && (float)mouseY >= top && (float)mouseY < bottom;
            this.mouseX = inside ? mouseX : -100000;
            this.mouseY = inside ? mouseY : -100000;
        }

        boolean shows(float y, float height) {
            return y >= this.top - 1.0f && y + height <= this.bottom + 1.0f;
        }

        boolean over(float x, float y, float width, float height) {
            return Hits.over(this.mouseX, this.mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
        }
    }
}

