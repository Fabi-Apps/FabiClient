/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.media.Rewind;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.Motion;
import net.millida.core.i18n.Lang;
import net.millida.core.rewind.replay.CameraPath;
import net.millida.core.rewind.replay.ReplayControls;

public final class ReplayView {
    static final int RED = -1750963;
    static final int GOLD = -15043;
    static final int[] HEIGHTS = new int[]{720, 1080};
    static final int[] RATES = new int[]{30, 60};
    private final Hud hud;
    private final ReplayControls controls;
    private final Hits hits = new Hits();
    private final Motion motion = new Motion();
    private MenuLook look = new MenuLook(0.66f);
    private boolean dragging;
    private float lineX;
    private float lineW;
    private int quality;
    private int rate;
    private long shownAt;

    public ReplayView(Hud hud, ReplayControls controls) {
        this.hud = hud;
        this.controls = controls;
    }

    private void fit(int width, int height) {
        HudSettings settings = this.hud == null ? null : this.hud.settings();
        this.look = MenuLook.fit(width, height, settings != null && MenuLook.modern(settings.theme()), (float)(settings == null ? 100 : settings.menuScale()) / 100.0f);
    }

    private float hover(String key, boolean over, long now) {
        return this.motion.to(key, over ? 1.0f : 0.0f, now, 120L);
    }

    public synchronized void bar(HudCanvas canvas, int width, int height, long now) {
        this.fit(width, height);
        if (this.hud != null) {
            this.motion.frame(this.hud.theme(), false, now);
        }
        if (this.controls.exporting()) {
            this.filming(canvas, width, height);
            return;
        }
        float w = Math.min((float)width - this.look.u(40.0f), this.look.u(720.0f));
        float h = this.look.u(44.0f);
        float x = ((float)width - w) / 2.0f;
        float y = (float)height - h - this.look.u(40.0f);
        Gfx.roundRect(canvas, x, y, w, h, h / 2.0f, -1290792685);
        float icon = this.look.u(18.0f);
        PxArt.icon(canvas, this.controls.playing() ? "pause" : "play", x + this.look.u(16.0f), y + (h - icon) / 2.0f, icon, true, -1);
        String clock = Rewind.clock(this.controls.time() - this.controls.start()) + " / " + Rewind.clock(this.controls.end() - this.controls.start());
        float size = this.look.u(12.0f);
        float clockW = Type.width(canvas, clock, Type.Face.BOLD, size);
        String pace = ReplayView.pace(this.controls.speed());
        float paceW = Type.width(canvas, pace, Type.Face.BOLD, size);
        float right = x + w - this.look.u(18.0f);
        Type.draw(canvas, pace, right - paceW, y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, this.controls.speed() == 1.0f ? -2131890194 : -15043);
        Type.draw(canvas, clock, (right -= paceW + this.look.u(14.0f)) - clockW, y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        float lx = x + this.look.u(46.0f);
        this.line(canvas, lx, y + h / 2.0f - this.look.u(3.0f), (right -= clockW + this.look.u(16.0f)) - lx, this.look.u(6.0f), false);
        String hint = Lang.tr("replay.bar.keys");
        float hs = this.look.u(11.0f);
        float hw = Type.width(canvas, hint, Type.Face.REGULAR, hs);
        Type.draw(canvas, hint, ((float)width - hw) / 2.0f, y + h + this.look.u(10.0f), Type.Face.REGULAR, hs, -1711276033);
        this.tag(canvas, now);
        this.note(canvas, width, now);
    }

    private void tag(HudCanvas canvas, long now) {
        String label = Lang.tr("replay.tag");
        float size = this.look.u(11.0f);
        float pad = this.look.u(10.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + pad * 2.0f + this.look.u(14.0f);
        float h = this.look.u(26.0f);
        float x = this.look.u(20.0f);
        float y = this.look.u(20.0f);
        Gfx.roundRect(canvas, x, y, w, h, h / 2.0f, -1290792685);
        float blink = this.controls.playing() ? 1.0f : (now / 600L % 2L == 0L ? 1.0f : 0.4f);
        Gfx.circle(canvas, x + pad + this.look.u(4.0f), y + h / 2.0f, this.look.u(4.0f), Math.round(255.0f * blink) << 24 | MenuLook.ACCENT & 0xFFFFFF);
        Type.draw(canvas, label, x + pad + this.look.u(14.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        String who = this.controls.followed();
        if (who != null) {
            String line = Lang.tr("replay.following", who);
            Type.draw(canvas, line, x + w + this.look.u(10.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -855638017);
        }
    }

    private void note(HudCanvas canvas, int width, long now) {
        String note = this.controls.note(now);
        if (note == null) {
            return;
        }
        float size = this.look.u(13.0f);
        float w = Type.width(canvas, note, Type.Face.BOLD, size) + this.look.u(32.0f);
        float h = this.look.u(34.0f);
        float x = ((float)width - w) / 2.0f;
        float y = this.look.u(20.0f);
        Gfx.roundRect(canvas, x, y, w, h, h / 2.0f, -871362285);
        Type.draw(canvas, note, x + this.look.u(16.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
    }

    private void filming(HudCanvas canvas, int width, int height) {
        float w = Math.min((float)width - this.look.u(40.0f), this.look.u(420.0f));
        float h = this.look.u(96.0f);
        float x = ((float)width - w) / 2.0f;
        float y = ((float)height - h) / 2.0f;
        Gfx.roundRect(canvas, x, y, w, h, this.look.u(16.0f), -435154669);
        float progress = this.controls.exportProgress();
        String title = Lang.tr("replay.export.running", Math.round(progress * 100.0f));
        float size = this.look.u(15.0f);
        Type.draw(canvas, title, x + this.look.u(20.0f), y + this.look.u(18.0f), Type.Face.BOLD, size, -1183762);
        float bx = x + this.look.u(20.0f);
        float bw = w - this.look.u(40.0f);
        float by = y + this.look.u(50.0f);
        Gfx.roundRect(canvas, bx, by, bw, this.look.u(8.0f), this.look.u(4.0f), 0x26FFFFFF);
        Gfx.roundRect(canvas, bx, by, Math.max(this.look.u(8.0f), bw * progress), this.look.u(8.0f), this.look.u(4.0f), MenuLook.ACCENT);
        String hint = Lang.tr("replay.export.cancel_hint");
        Type.draw(canvas, hint, bx, by + this.look.u(18.0f), Type.Face.REGULAR, this.look.u(11.0f), -2131890194);
    }

    private void line(HudCanvas canvas, float x, float y, float w, float h, boolean big) {
        long start = this.controls.start();
        long length = Math.max(1L, this.controls.end() - start);
        Gfx.roundRect(canvas, x, y, w, h, h / 2.0f, 0x33FFFFFF);
        long in = this.controls.markIn();
        long out = this.controls.markOut();
        if (in >= 0L || out >= 0L) {
            float a = x + w * (float)((in >= 0L ? in : start) - start) / (float)length;
            float b = x + w * (float)((out >= 0L ? out : this.controls.end()) - start) / (float)length;
            Gfx.roundRect(canvas, a, y - this.look.u(big ? 3.0f : 2.0f), Math.max(h, b - a), h + this.look.u(big ? 6.0f : 4.0f), this.look.u(4.0f), 1298056781);
        }
        float played = w * (float)(this.controls.time() - start) / (float)length;
        Gfx.roundRect(canvas, x, y, Math.max(h, played), h, h / 2.0f, MenuLook.ACCENT);
        for (Long l : this.controls.markers()) {
            float mx = x + w * (float)(l - start) / (float)length;
            Gfx.rect(canvas, mx - this.look.u(1.0f), y - this.look.u(big ? 6.0f : 4.0f), this.look.u(2.0f), h + this.look.u(big ? 12.0f : 8.0f), -15043);
        }
        List<CameraPath.Key> keys = this.controls.path().keys();
        for (CameraPath.Key key : keys) {
            float kx = x + w * (float)(key.time - start) / (float)length;
            float d = this.look.u(big ? 6.0f : 4.0f);
            Gfx.roundRect(canvas, kx - d / 2.0f, y + h / 2.0f - d / 2.0f, d, d, this.look.u(1.0f), -8599553);
        }
        float f = x + played;
        float r = this.look.u(big ? 9.0f : 6.0f);
        Gfx.circle(canvas, f, y + h / 2.0f, r, -1);
    }

    public synchronized void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        this.hits.clear();
        this.fit(width, height);
        if (this.hud != null) {
            this.motion.frame(this.hud.theme(), false, now);
        }
        if (this.shownAt == 0L) {
            this.shownAt = now;
        }
        if (this.controls.exporting()) {
            this.filming(canvas, width, height);
            return;
        }
        float pw = Math.min((float)width - this.look.u(32.0f), this.look.u(1100.0f));
        float ph = this.look.u(214.0f);
        float px = ((float)width - pw) / 2.0f;
        float py = (float)height - ph - this.look.u(16.0f);
        if (this.look.modern) {
            Gfx.dropShadow(canvas, px, py + this.look.u(10.0f), pw, ph, this.look.u(18.0f), this.look.u(40.0f), -1728053248);
            Gfx.roundRect(canvas, px, py, pw, ph, this.look.u(18.0f), -233696492);
        } else {
            this.look.window(canvas, px, py, pw, ph);
        }
        float pad = this.look.u(20.0f);
        float x = px + pad;
        float w = pw - pad * 2.0f;
        this.header(canvas, x, py + this.look.u(16.0f), w, mouseX, mouseY, now);
        this.timeline(canvas, x, py + this.look.u(62.0f), w, mouseX, mouseY, now);
        this.mainRow(canvas, x, py + this.look.u(112.0f), w, mouseX, mouseY, now);
        this.secondRow(canvas, x, py + this.look.u(168.0f), w, mouseX, mouseY, now);
        this.tag(canvas, now);
        this.note(canvas, width, now);
    }

    private void header(HudCanvas canvas, float x, float y, float w, int mouseX, int mouseY, long now) {
        String title = this.controls.title();
        float size = this.look.u(15.0f);
        String exit = Lang.tr("replay.exit");
        float ew = Type.width(canvas, exit, Type.Face.BOLD, this.look.u(12.5f)) + this.look.u(48.0f);
        float eh = this.look.u(32.0f);
        float ex = x + w - ew;
        boolean overExit = Hits.over(mouseX, mouseY, Math.round(ex), Math.round(y), Math.round(ew), Math.round(eh));
        this.look.plate(canvas, ex, y, ew, eh, MenuLook.Kind.DARK, this.hover("rv:exit", overExit, now), false);
        PxArt.icon(canvas, "logout", ex + this.look.u(13.0f), y + (eh - this.look.u(14.0f)) / 2.0f, this.look.u(14.0f), true, -1183762);
        Type.draw(canvas, exit, ex + this.look.u(34.0f), y + (eh - this.look.u(12.5f) * 1.2f) / 2.0f, Type.Face.BOLD, this.look.u(12.5f), -1183762);
        this.hits.add(Math.round(ex), Math.round(y), Math.round(ew), Math.round(eh), new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.exit();
            }
        });
        float room = ex - x - this.look.u(20.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, title, room, size), x, y - this.look.u(2.0f), Type.Face.BOLD, size, -1183762);
        String sub = this.controls.server() + " \u00b7 " + Rewind.clock(this.controls.end() - this.controls.start());
        Type.draw(canvas, HudMenu.fitBold(canvas, sub, room, this.look.u(11.5f)), x, y + this.look.u(20.0f), Type.Face.REGULAR, this.look.u(11.5f), -2131890194);
    }

    private void timeline(HudCanvas canvas, float x, float y, float w, int mouseX, int mouseY, long now) {
        String left = Rewind.clock(this.controls.time() - this.controls.start());
        String right = Rewind.clock(this.controls.end() - this.controls.start());
        float size = this.look.u(12.0f);
        float lw = Type.width(canvas, left, Type.Face.BOLD, size);
        float rw = Type.width(canvas, right, Type.Face.BOLD, size);
        float labelW = Math.max(lw, rw) + this.look.u(14.0f);
        float h = this.look.u(36.0f);
        Type.draw(canvas, left, x, y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        Type.draw(canvas, right, x + w - rw, y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1460801554);
        this.lineX = x + labelW;
        this.lineW = w - labelW * 2.0f;
        float track = this.look.u(10.0f);
        this.line(canvas, this.lineX, y + (h - track) / 2.0f, this.lineW, track, true);
        boolean over = Hits.over(mouseX, mouseY, Math.round(this.lineX - this.look.u(8.0f)), Math.round(y), Math.round(this.lineW + this.look.u(16.0f)), Math.round(h));
        if (over || this.dragging) {
            long at = this.timeAt(mouseX);
            String tip = Rewind.clock(at - this.controls.start());
            float tw = Type.width(canvas, tip, Type.Face.BOLD, this.look.u(11.0f)) + this.look.u(14.0f);
            float tx = Math.max(this.lineX - tw / 2.0f, Math.min(this.lineX + this.lineW - tw / 2.0f, (float)mouseX - tw / 2.0f));
            Gfx.roundRect(canvas, tx, y - this.look.u(20.0f), tw, this.look.u(20.0f), this.look.u(6.0f), -436207616);
            Type.draw(canvas, tip, tx + this.look.u(7.0f), y - this.look.u(20.0f) + (this.look.u(20.0f) - this.look.u(11.0f) * 1.2f) / 2.0f, Type.Face.BOLD, this.look.u(11.0f), -1183762);
        }
        this.hits.add(Math.round(this.lineX - this.look.u(8.0f)), Math.round(y), Math.round(this.lineW + this.look.u(16.0f)), Math.round(h), new Hits.Action(){

            @Override
            public void run(int button) {
                ReplayView.this.dragging = true;
            }
        });
    }

    private long timeAt(int mouseX) {
        float t = this.lineW <= 0.0f ? 0.0f : Math.max(0.0f, Math.min(1.0f, ((float)mouseX - this.lineX) / this.lineW));
        return this.controls.start() + (long)Math.round(t * (float)(this.controls.end() - this.controls.start()));
    }

    private void mainRow(HudCanvas canvas, float x, float y, float w, int mouseX, int mouseY, long now) {
        float h = this.look.u(44.0f);
        float cx = x;
        cx += this.iconButton(canvas, cx, y, h, h, "skip-back", "rv:back", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.seek(ReplayView.this.controls.time() - 5000L);
            }
        }) + this.look.u(8.0f);
        float playW = this.look.u(64.0f);
        boolean overPlay = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(playW), Math.round(h));
        this.look.plate(canvas, cx, y, playW, h, MenuLook.Kind.GREEN, this.hover("rv:play", overPlay, now), false);
        float icon = this.look.u(20.0f);
        PxArt.icon(canvas, this.controls.playing() ? "pause" : "play", cx + (playW - icon) / 2.0f, y + (h - icon) / 2.0f - (this.look.modern ? 0.0f : this.look.u(1.0f)), icon, true, MenuLook.ON_ACCENT);
        this.hits.add(Math.round(cx), Math.round(y), Math.round(playW), Math.round(h), new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.play(!ReplayView.this.controls.playing());
            }
        });
        cx += playW + this.look.u(8.0f);
        cx += this.iconButton(canvas, cx, y, h, h, "skip-fwd", "rv:fwd", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.seek(ReplayView.this.controls.time() + 5000L);
            }
        }) + this.look.u(18.0f);
        float[] speeds = this.controls.speeds();
        String[] labels = new String[speeds.length];
        int chosen = 0;
        for (int i = 0; i < speeds.length; ++i) {
            labels[i] = ReplayView.pace(speeds[i]);
            if (!(Math.abs(speeds[i] - this.controls.speed()) < 0.01f)) continue;
            chosen = i;
        }
        final float[] pick = speeds;
        float speedW = this.look.u(52.0f) * (float)speeds.length;
        this.segmented(canvas, cx, y + this.look.u(4.0f), speedW, h - this.look.u(8.0f), labels, chosen, "rv:speed", mouseX, mouseY, now, new Choice(){

            @Override
            public void pick(int index) {
                ReplayView.this.controls.speed(pick[index]);
            }
        });
        cx += speedW + this.look.u(18.0f);
        String film = Lang.tr("replay.export.go");
        float fw = Type.width(canvas, film, Type.Face.BOLD, this.look.u(14.0f)) + this.look.u(62.0f);
        float fx = x + w - fw;
        boolean overFilm = Hits.over(mouseX, mouseY, Math.round(fx), Math.round(y), Math.round(fw), Math.round(h));
        this.look.plate(canvas, fx, y, fw, h, MenuLook.Kind.GREEN, this.hover("rv:film", overFilm, now), false);
        PxArt.icon(canvas, "cam", fx + this.look.u(18.0f), y + (h - this.look.u(18.0f)) / 2.0f - (this.look.modern ? 0.0f : this.look.u(1.0f)), this.look.u(18.0f), true, MenuLook.ON_ACCENT);
        Type.draw(canvas, film, fx + this.look.u(44.0f), y + (h - this.look.u(14.0f) * 1.2f) / 2.0f - (this.look.modern ? 0.0f : this.look.u(1.0f)), Type.Face.BOLD, this.look.u(14.0f), MenuLook.ON_ACCENT);
        this.hits.add(Math.round(fx), Math.round(y), Math.round(fw), Math.round(h), new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.export(HEIGHTS[ReplayView.this.quality], RATES[ReplayView.this.rate]);
            }
        });
        String[] cams = new String[]{Lang.tr("replay.camera.free"), Lang.tr("replay.camera.eyes"), Lang.tr("replay.camera.behind")};
        float camRoom = fx - this.look.u(18.0f) - cx;
        float camW = Math.min(camRoom, this.look.u(330.0f));
        if (camW > this.look.u(180.0f)) {
            this.segmented(canvas, cx, y + this.look.u(4.0f), camW, h - this.look.u(8.0f), cams, this.controls.camera(), "rv:cam", mouseX, mouseY, now, new Choice(){

                @Override
                public void pick(int index) {
                    ReplayView.this.controls.camera(index);
                }
            });
        }
    }

    private void secondRow(HudCanvas canvas, float x, float y, float w, int mouseX, int mouseY, long now) {
        boolean marked;
        float h = this.look.u(30.0f);
        float cx = x;
        cx += this.small(canvas, cx, y, h, Lang.tr("replay.path.add"), "plus", "rv:kadd", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.addKey();
            }
        }) + this.look.u(6.0f);
        if (this.controls.path().size() > 0) {
            cx += this.small(canvas, cx, y, h, Lang.tr("replay.path.remove"), "minus", "rv:kdel", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    ReplayView.this.controls.removeKey();
                }
            }) + this.look.u(10.0f);
            float toggle = this.motion.to("rv:pathon", this.controls.pathOn() ? 1.0f : 0.0f, now);
            this.look.toggle(canvas, cx, y + (h - this.look.u(22.0f)) / 2.0f, toggle);
            String label = Lang.tr("replay.path.on", this.controls.path().size());
            Type.draw(canvas, label, cx + this.look.u(50.0f), y + (h - this.look.u(12.0f) * 1.2f) / 2.0f, Type.Face.BOLD, this.look.u(12.0f), this.controls.pathOn() ? -1183762 : -1460801554);
            float tw = this.look.u(50.0f) + Type.width(canvas, label, Type.Face.BOLD, this.look.u(12.0f));
            this.hits.add(Math.round(cx), Math.round(y), Math.round(tw), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    ReplayView.this.controls.pathOn(!ReplayView.this.controls.pathOn());
                }
            });
            cx += tw + this.look.u(10.0f);
        } else {
            boolean marked2 = this.controls.markIn() >= 0L || this.controls.markOut() >= 0L;
            float rightW = this.look.u(318.0f) + this.smallWidth(canvas, Lang.tr("replay.mark.in"), "flag") + this.smallWidth(canvas, Lang.tr("replay.mark.out"), "flag") + (marked2 ? h + this.look.u(16.0f) : 0.0f);
            float room = x + w - rightW - this.look.u(16.0f) - (cx + this.look.u(4.0f));
            if (room > this.look.u(60.0f)) {
                String hint = Type.fit(canvas, Lang.tr("replay.path.hint"), Type.Face.REGULAR, this.look.u(11.5f), room);
                Type.draw(canvas, hint, cx + this.look.u(4.0f), y + (h - this.look.u(11.5f) * 1.2f) / 2.0f, Type.Face.REGULAR, this.look.u(11.5f), -2131890194);
            }
        }
        float right = x + w;
        String[] fps = new String[]{"30 FPS", "60 FPS"};
        float fpsW = this.look.u(150.0f);
        this.segmented(canvas, right - fpsW, y, fpsW, h, fps, this.rate, "rv:fps", mouseX, mouseY, now, new Choice(){

            @Override
            public void pick(int index) {
                ReplayView.this.rate = index;
            }
        });
        String[] sizes = new String[]{"720p", "1080p"};
        float sizeW = this.look.u(140.0f);
        this.segmented(canvas, (right -= fpsW + this.look.u(8.0f)) - sizeW, y, sizeW, h, sizes, this.quality, "rv:q", mouseX, mouseY, now, new Choice(){

            @Override
            public void pick(int index) {
                ReplayView.this.quality = index;
            }
        });
        right -= sizeW + this.look.u(14.0f);
        boolean bl = marked = this.controls.markIn() >= 0L || this.controls.markOut() >= 0L;
        if (marked) {
            float cw = h + this.look.u(10.0f);
            this.small(canvas, right - cw, y, h, null, "x", "rv:mclear", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    ReplayView.this.controls.marks(-1L, -1L);
                }
            });
            right -= cw + this.look.u(6.0f);
        }
        String outLabel = Lang.tr("replay.mark.out");
        float ow = this.smallWidth(canvas, outLabel, "flag");
        this.small(canvas, right - ow, y, h, outLabel, "flag", "rv:mout", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.marks(ReplayView.this.controls.markIn(), ReplayView.this.controls.time());
            }
        });
        String inLabel = Lang.tr("replay.mark.in");
        float iw = this.smallWidth(canvas, inLabel, "flag");
        this.small(canvas, (right -= ow + this.look.u(6.0f)) - iw, y, h, inLabel, "flag", "rv:min", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                ReplayView.this.controls.marks(ReplayView.this.controls.time(), ReplayView.this.controls.markOut());
            }
        });
    }

    private float iconButton(HudCanvas canvas, float x, float y, float w, float h, String icon, String key, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        this.look.iconButton(canvas, x, y, w, h, icon, this.hover(key, over, now), false);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        return w;
    }

    private float smallWidth(HudCanvas canvas, String label, String icon) {
        float size = this.look.u(12.0f);
        return (label == null ? 0.0f : Type.width(canvas, label, Type.Face.BOLD, size) + this.look.u(8.0f)) + (icon == null ? 0.0f : this.look.u(14.0f)) + this.look.u(24.0f);
    }

    private float small(HudCanvas canvas, float x, float y, float h, String label, String icon, String key, int mouseX, int mouseY, long now, Runnable action) {
        float w = label == null ? h + this.look.u(10.0f) : this.smallWidth(canvas, label, icon);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        this.look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, this.hover(key, over, now), false);
        float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
        float ix = label == null ? x + (w - this.look.u(14.0f)) / 2.0f : x + this.look.u(12.0f);
        PxArt.icon(canvas, icon, ix, y + (h - this.look.u(14.0f)) / 2.0f - lift, this.look.u(14.0f), true, -1183762);
        if (label != null) {
            Type.draw(canvas, label, x + this.look.u(34.0f), y + (h - this.look.u(12.0f) * 1.2f) / 2.0f - lift, Type.Face.BOLD, this.look.u(12.0f), -1183762);
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        return w;
    }

    private void segmented(HudCanvas canvas, float x, float y, float width, float h, String[] labels, int chosen, String key, int mouseX, int mouseY, long now, final Choice choice) {
        float each = width / (float)labels.length;
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, width, h, this.look.u(9.0f), -15855856);
        } else {
            Px.well(canvas, x, y, width, h, this.look.u(3.0f), -15855856, 0x1AFFFFFF, this.look.u(2.0f));
        }
        for (int i = 0; i < labels.length; ++i) {
            final int index = i;
            float sx = x + (float)i * each;
            boolean on = i == chosen;
            boolean over = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(y), Math.round(each), Math.round(h));
            float lit = this.hover(key + i, over, now);
            float inset = this.look.u(3.0f);
            if (on) {
                if (this.look.modern) {
                    Gfx.roundRect(canvas, sx + inset, y + inset, each - inset * 2.0f, h - inset * 2.0f, this.look.u(7.0f), MenuLook.ACCENT);
                } else {
                    Px.bevel(canvas, sx + inset, y + inset, each - inset * 2.0f, h - inset * 2.0f, this.look.u(2.0f), MenuLook.ACCENT, MenuLook.ACCENT_HI, this.look.u(1.0f), MenuLook.ACCENT_LO, this.look.u(2.0f));
                }
            } else if (lit > 0.01f) {
                Gfx.roundRect(canvas, sx + inset, y + inset, each - inset * 2.0f, h - inset * 2.0f, this.look.u(7.0f), Math.round(20.0f * lit) << 24 | 0xFFFFFF);
            }
            float size = this.look.u(12.0f);
            String label = HudMenu.fitBold(canvas, labels[i], each - this.look.u(10.0f), size);
            Type.draw(canvas, label, sx + (each - Type.width(canvas, label, Type.Face.BOLD, size)) / 2.0f, y + (h - size * 1.2f) / 2.0f - (on && !this.look.modern ? this.look.u(1.0f) : 0.0f), Type.Face.BOLD, size, on ? MenuLook.ON_ACCENT : MenuLook.mix(-1460801554, -1183762, lit));
            this.hits.add(Math.round(sx), Math.round(y), Math.round(each), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    choice.pick(index);
                }
            });
        }
    }

    static String pace(float speed) {
        if (Math.abs(speed - (float)Math.round(speed)) < 0.01f) {
            return Math.round(speed) + "\u00d7";
        }
        return String.valueOf(speed).replace('.', ',') + "\u00d7";
    }

    public synchronized boolean click(int x, int y, int button) {
        boolean hit = this.hits.click(x, y, button);
        if (this.dragging) {
            this.controls.seek(this.timeAt(x));
        }
        return hit;
    }

    public synchronized boolean drag(int x, int y) {
        if (this.dragging) {
            this.controls.seek(this.timeAt(x));
            return true;
        }
        return false;
    }

    public synchronized boolean release(int x, int y) {
        boolean was = this.dragging;
        this.dragging = false;
        return was;
    }

    public synchronized boolean key(int key) {
        switch (key) {
            case 32: 
            case 80: {
                this.controls.play(!this.controls.playing());
                return true;
            }
            case 263: {
                this.controls.seek(this.controls.time() - 5000L);
                return true;
            }
            case 262: {
                this.controls.seek(this.controls.time() + 5000L);
                return true;
            }
            case 75: {
                this.controls.addKey();
                return true;
            }
        }
        return false;
    }

    static interface Choice {
        public void pick(int var1);
    }
}

