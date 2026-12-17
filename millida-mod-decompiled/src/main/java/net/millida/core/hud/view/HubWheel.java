/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.visual.ping.PingAim;
import net.millida.core.hud.visual.ping.Pings;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

public final class HubWheel {
    static final float SIZE = 520.0f;
    static final float OUTER = 250.0f;
    static final float INNER = 118.0f;
    static final float CENTRE = 98.0f;
    static final float LABEL = 184.0f;
    static final float STROKE = 3.0f;
    static final float DEAD_ZONE = 60.0f;
    static final int PIXELS = 256;
    static final int SEGMENT_FILL = -535094241;
    static final int CENTRE_FILL = -15461097;
    static final String[] IDS = new String[]{"enemy", "danger", "help", "attack", "retreat", "loot"};
    static final String[] ICONS = new String[]{"zap", "alert", "heart", "flag", "arrow-l", "box"};
    static final int[] COLOURS = new int[]{-1750963, -18432, -34136, -30148, -11563521, -10566067};
    private static final HubWheel SHARED = new HubWheel();
    private static volatile boolean overGame;
    private static final int[][] RINGS;
    private boolean open;
    private boolean hold;
    private int selected = -1;
    private float angle;

    public static HubWheel shared() {
        return SHARED;
    }

    public static void overGame(boolean value) {
        overGame = value;
    }

    public static boolean overGame() {
        return overGame;
    }

    public synchronized void open(boolean holdToPlace) {
        this.open = true;
        this.hold = holdToPlace;
        this.selected = -1;
    }

    public synchronized boolean isOpen() {
        return this.open;
    }

    public synchronized boolean holding() {
        return this.open && this.hold;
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
        HubWheel hubWheel = this;
        synchronized (hubWheel) {
            if (!this.open) {
                return;
            }
            this.open = false;
            chosen = this.selected;
            this.selected = -1;
        }
        if (chosen >= 0) {
            HubWheel.place(chosen, now);
        }
    }

    static void place(int index, long now) {
        double[] at;
        Hud hud = HudHooks.hud();
        WaypointService service = WaypointHooks.service();
        String scope = service == null ? null : service.scope();
        double[] dArray = at = hud == null ? null : PingAim.far(hud.game());
        if (scope == null || at == null) {
            if (hud != null) {
                hud.feed().post(57778, Lang.tr("hub.wheel.nowhere"), "", false);
            }
            return;
        }
        if (Pings.client().add(scope, at[0], at[1], at[2], COLOURS[index], now) != null) {
            UiSounds.equip();
        }
    }

    public void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return;
        }
        Theme theme = hud.theme();
        MenuLook.paint(theme);
        MenuLook look = HubView.look(width, height, hud);
        this.draw(canvas, look, width, height, mouseX, mouseY);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void draw(HudCanvas canvas, MenuLook look, int width, int height, int mouseX, int mouseY) {
        boolean holdNow;
        float pointer;
        int sel;
        float side = Math.min(look.u(520.0f), (float)Math.min(width, height) * 0.8f);
        float scale = side / 520.0f;
        float cx = (float)width / 2.0f;
        float cy = (float)height / 2.0f - look.u(10.0f);
        HubWheel hubWheel = this;
        synchronized (hubWheel) {
            float dx = (float)mouseX - cx;
            float dy = (float)mouseY - cy;
            if (Math.sqrt(dx * dx + dy * dy) < (double)(60.0f * scale)) {
                this.selected = -1;
            } else {
                this.angle = (float)((Math.toDegrees(Math.atan2(dx, -dy)) + 360.0) % 360.0);
                this.selected = Math.round(this.angle / 60.0f) % IDS.length;
            }
            sel = this.selected;
            pointer = this.angle;
            holdNow = this.hold;
        }
        Gfx.rect(canvas, 0.0f, 0.0f, width, height, 1493567241);
        int[] ring = HubWheel.ring(sel);
        if (!Gfx.image(canvas, "hub.wheel." + sel, ring, 256, 256, cx - side / 2.0f, cy - side / 2.0f, side, side)) {
            Gfx.circle(canvas, cx, cy, 98.0f * scale, -15461097);
        }
        if (sel >= 0) {
            for (int i = -4; i <= 4; ++i) {
                double a = Math.toRadians(pointer + (float)i * 4.0f);
                float px = cx + (float)Math.sin(a) * 106.0f * scale;
                float py = cy - (float)Math.cos(a) * 106.0f * scale;
                float dot = Math.max(1.0f, 4.0f * scale);
                Gfx.rect(canvas, px - dot / 2.0f, py - dot / 2.0f, dot, dot, -1);
            }
        }
        for (int i = 0; i < IDS.length; ++i) {
            double a = Math.toRadians((double)i * 60.0);
            float lx = cx + (float)Math.sin(a) * 184.0f * scale;
            float ly = cy - (float)Math.cos(a) * 184.0f * scale;
            float icon = 26.0f * scale;
            PxArt.icon(canvas, ICONS[i], lx - icon / 2.0f, ly - 34.0f * scale, icon, true, -1);
            HubWheel.centred(canvas, Lang.tr("hub.wheel." + IDS[i]), lx, ly - 2.0f * scale, 15.0f * scale, true, -1183762);
            HubWheel.centred(canvas, Lang.tr("hub.wheel.mark"), lx, ly + 17.0f * scale, 11.0f * scale, false, -2131890194);
        }
        if (sel >= 0) {
            float icon = 32.0f * scale;
            PxArt.icon(canvas, ICONS[sel], cx - icon / 2.0f, cy - 44.0f * scale, icon, true, COLOURS[sel]);
            HubWheel.centred(canvas, Lang.tr("hub.wheel." + IDS[sel]), cx, cy - 4.0f * scale, 17.0f * scale, true, -1);
            HubWheel.centred(canvas, Lang.tr("hub.wheel.seen"), cx, cy + 20.0f * scale, 12.0f * scale, false, -2131890194);
        } else {
            HubWheel.centred(canvas, Lang.tr("hub.wheel.cancel"), cx, cy - 12.0f * scale, 17.0f * scale, true, -1);
            HubWheel.centred(canvas, Lang.tr("hub.wheel.aim"), cx, cy + 12.0f * scale, 12.0f * scale, false, -2131890194);
        }
        HubWheel.centred(canvas, Lang.tr(holdNow ? "hub.wheel.release" : "hub.wheel.click"), cx, cy + side / 2.0f + look.u(22.0f), look.u(13.0f), false, -1460801554);
    }

    private static void centred(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int argb) {
        Type.Face face = bold ? Type.Face.BOLD : Type.Face.REGULAR;
        Type.draw(canvas, text, x - Type.width(canvas, text, face, size) / 2.0f, y, face, size, argb);
    }

    static synchronized int[] ring(int selected) {
        int slot = selected + 1;
        if (RINGS[slot] == null) {
            HubWheel.RINGS[slot] = HubWheel.rasterize(selected);
        }
        return RINGS[slot];
    }

    static int[] rasterize(int selected) {
        int[] out = new int[65536];
        float unit = 2.03125f;
        for (int py = 0; py < 256; ++py) {
            for (int px = 0; px < 256; ++px) {
                float x = ((float)px + 0.5f) * unit - 260.0f;
                float y = ((float)py + 0.5f) * unit - 260.0f;
                float d = (float)Math.sqrt(x * x + y * y);
                out[py * 256 + px] = HubWheel.colour(x, y, d, selected);
            }
        }
        return out;
    }

    private static int colour(float x, float y, float d, int selected) {
        if (d <= 98.0f) {
            return d >= 95.0f ? -16777216 : -15461097;
        }
        if (d < 118.0f || d > 250.0f) {
            return 0;
        }
        float a = (float)((Math.toDegrees(Math.atan2(x, -y)) + 360.0) % 360.0);
        int index = Math.round(a / 60.0f) % IDS.length;
        float off = Math.abs(a - (float)index * 60.0f);
        if ((off = Math.min(off, 360.0f - off)) > 29.0f) {
            return 0;
        }
        float edge = (float)Math.toRadians(29.0f - off) * d;
        if (d - 118.0f < 3.0f || 250.0f - d < 3.0f || edge < 3.0f) {
            return -16777216;
        }
        return index == selected ? COLOURS[index] : -535094241;
    }

    static {
        RINGS = new int[IDS.length + 1][];
    }
}

