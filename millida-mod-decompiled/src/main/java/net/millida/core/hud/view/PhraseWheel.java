/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.play.QuickPhrases;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.HubWheel;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.i18n.Lang;
import net.millida.core.social.VoicePhrases;
import net.millida.core.voice.VoiceHooks;

public final class PhraseWheel {
    public static final String OPTION = "wheel";
    public static final String OPTION_KEY = "wheelKey";
    public static final String OPTION_CHAT = "wheelChat";
    public static final long HOLD_MILLIS = 220L;
    static final String[] ICONS = new String[]{"x", "alert", "heart", "flag", "user", "check"};
    private static final PhraseWheel SHARED = new PhraseWheel();
    private static volatile Runnable opener;
    private boolean down;
    private boolean spent;
    private boolean warned;
    private long pressedAt;
    private boolean open;
    private boolean pinned;
    private int selected = -1;
    private float angle;

    public static PhraseWheel shared() {
        return SHARED;
    }

    public static void opener(Runnable value) {
        opener = value;
    }

    public static boolean available() {
        return opener != null;
    }

    public static boolean shares(String binding) {
        ModuleState state = HudHooks.state("autotext");
        return opener != null && binding != null && !binding.isEmpty() && state != null && HudHooks.active("autotext") && state.bool(OPTION) && binding.equals(state.text(OPTION_KEY));
    }

    public synchronized void press(long now) {
        this.down = true;
        this.spent = false;
        this.pressedAt = now;
    }

    public synchronized void release() {
        this.down = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void tick(boolean free, long now) {
        boolean busy;
        Runnable show = opener;
        PhraseWheel phraseWheel = this;
        synchronized (phraseWheel) {
            if (!this.down || this.spent || this.open || now - this.pressedAt < 220L) {
                return;
            }
            this.spent = true;
            if (!free || show == null) {
                return;
            }
            busy = VoiceHooks.pushToTalkHeld();
            if (!busy) {
                this.open = true;
                this.pinned = false;
                this.selected = -1;
            }
        }
        if (!busy) {
            show.run();
        } else if (!this.warned) {
            this.warned = true;
            Hud hud = HudHooks.hud();
            if (hud != null) {
                hud.feed().post(57778, Lang.tr("phrase.wheel.talking"), Lang.tr("phrase.wheel.talking_hint"), false);
            }
        }
    }

    public synchronized boolean isOpen() {
        return this.open;
    }

    public synchronized boolean held() {
        return this.open && (this.down || this.pinned);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean show() {
        Runnable show = opener;
        if (show == null) {
            return false;
        }
        PhraseWheel phraseWheel = this;
        synchronized (phraseWheel) {
            this.open = true;
            this.pinned = true;
            this.selected = -1;
        }
        show.run();
        return true;
    }

    public synchronized void cancel() {
        this.open = false;
        this.selected = -1;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void commit(long now) {
        int chosen;
        PhraseWheel phraseWheel = this;
        synchronized (phraseWheel) {
            if (!this.open) {
                return;
            }
            this.open = false;
            chosen = this.selected;
            this.selected = -1;
        }
        if (chosen >= 0) {
            PhraseWheel.say(chosen, now);
        }
    }

    static void say(int phrase, long now) {
        ModuleState state = HudHooks.state("autotext");
        Hud hud = HudHooks.hud();
        if (state == null || hud == null) {
            return;
        }
        long pause = (long)state.integer("pause") * 1000L;
        if (state.bool(OPTION_CHAT) && !QuickPhrases.client().press(VoicePhrases.text(phrase), now, pause)) {
            hud.feed().post(57778, Lang.tr("phrase.wheel.wait"), "", false);
            return;
        }
        VoicePhrases.own(phrase, now);
    }

    public void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY) {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return;
        }
        MenuLook.paint(hud.theme());
        this.draw(canvas, HubView.look(width, height, hud), width, height, mouseX, mouseY);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void draw(HudCanvas canvas, MenuLook look, int width, int height, int mouseX, int mouseY) {
        float pointer;
        int sel;
        float side = Math.min(look.u(520.0f), (float)Math.min(width, height) * 0.8f);
        float scale = side / 520.0f;
        float cx = (float)width / 2.0f;
        float cy = (float)height / 2.0f - look.u(10.0f);
        PhraseWheel phraseWheel = this;
        synchronized (phraseWheel) {
            float dx = (float)mouseX - cx;
            float dy = (float)mouseY - cy;
            if (Math.sqrt(dx * dx + dy * dy) < (double)(60.0f * scale)) {
                this.selected = -1;
            } else {
                this.angle = (float)((Math.toDegrees(Math.atan2(dx, -dy)) + 360.0) % 360.0);
                this.selected = Math.round(this.angle / 60.0f) % VoicePhrases.IDS.length;
            }
            sel = this.selected;
            pointer = this.angle;
        }
        Gfx.rect(canvas, 0.0f, 0.0f, width, height, 1493567241);
        if (!Gfx.image(canvas, "hub.wheel." + sel, HubWheel.ring(sel), 256, 256, cx - side / 2.0f, cy - side / 2.0f, side, side)) {
            Gfx.circle(canvas, cx, cy, 98.0f * scale, -15461097);
        }
        if (sel >= 0) {
            for (int i = -4; i <= 4; ++i) {
                double a = Math.toRadians(pointer + (float)i * 4.0f);
                float dot = Math.max(1.0f, 4.0f * scale);
                Gfx.rect(canvas, cx + (float)Math.sin(a) * 106.0f * scale - dot / 2.0f, cy - (float)Math.cos(a) * 106.0f * scale - dot / 2.0f, dot, dot, -1);
            }
        }
        for (int i = 0; i < VoicePhrases.IDS.length; ++i) {
            double a = Math.toRadians((double)i * 60.0);
            float lx = cx + (float)Math.sin(a) * 184.0f * scale;
            float ly = cy - (float)Math.cos(a) * 184.0f * scale;
            float icon = 28.0f * scale;
            PxArt.icon(canvas, ICONS[i], lx - icon / 2.0f, ly - 30.0f * scale, icon, true, -1);
            PhraseWheel.centred(canvas, VoicePhrases.text(i), lx, ly + 5.0f * scale, 16.0f * scale, true, -1183762);
        }
        if (sel >= 0) {
            float icon = 32.0f * scale;
            PxArt.icon(canvas, ICONS[sel], cx - icon / 2.0f, cy - 44.0f * scale, icon, true, HubWheel.COLOURS[sel]);
            PhraseWheel.centred(canvas, VoicePhrases.text(sel), cx, cy - 4.0f * scale, 17.0f * scale, true, -1);
            boolean chat = HudHooks.bool("autotext", OPTION_CHAT);
            PhraseWheel.centred(canvas, Lang.tr(chat ? "phrase.wheel.chat" : "phrase.wheel.local"), cx, cy + 20.0f * scale, 12.0f * scale, false, -2131890194);
        } else {
            PhraseWheel.centred(canvas, Lang.tr("hub.wheel.cancel"), cx, cy - 12.0f * scale, 17.0f * scale, true, -1);
            PhraseWheel.centred(canvas, Lang.tr("phrase.wheel.aim"), cx, cy + 12.0f * scale, 12.0f * scale, false, -2131890194);
        }
        PhraseWheel.centred(canvas, Lang.tr("phrase.wheel.release", PhraseWheel.keyName()), cx, cy + side / 2.0f + look.u(22.0f), look.u(13.0f), false, -1460801554);
    }

    private static String keyName() {
        Hud hud = HudHooks.hud();
        ModuleState state = HudHooks.state("autotext");
        String name = hud == null || state == null ? null : hud.keyName(state.text(OPTION_KEY));
        return name == null ? "" : name;
    }

    private static void centred(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int argb) {
        Type.Face face = bold ? Type.Face.BOLD : Type.Face.REGULAR;
        Type.draw(canvas, text, x - Type.width(canvas, text, face, size) / 2.0f, y, face, size, argb);
    }
}

