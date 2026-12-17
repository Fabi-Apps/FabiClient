/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.media.RecIndicator;
import net.millida.core.hud.media.Rewind;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.PackBrowser;
import net.millida.core.hud.view.StudioView;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackCatalog;
import net.millida.core.rewind.ClipEdit;
import net.millida.core.rewind.ClipRecorder;
import net.millida.core.rewind.MomentPublisher;
import net.millida.core.rewind.MontageInbox;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.Project;
import net.millida.core.rewind.replay.ReplayFile;
import net.millida.core.rewind.replay.ReplayMeta;
import net.millida.core.rewind.replay.Replays;
import net.millida.core.rewind.sound.ProjectSound;
import net.millida.core.rewind.sound.SoundLog;
import net.millida.core.rewind.sound.Speaker;
import net.millida.core.rewind.sound.Voice;
import net.millida.core.sound.UiSounds;

final class RewindPage
extends MenuPage {
    static final int COLOUR = -1750963;
    static final int AMBER = -15043;
    static final int GREY = -7498852;
    static final int BLUE = -11756801;
    static final long NEW_MILLIS = 600000L;
    static final String SITE = "https://millida.net/clips";
    private int tab;
    StudioView studio;
    private List<Project> projects = Collections.emptyList();
    long projectsAt;
    final PackBrowser.Slots thumbs = new PackBrowser.Slots(PackCatalog.Shape.COVER, 24);
    final PackBrowser.Slots frames = new PackBrowser.Slots(PackCatalog.Shape.LARGE, 2);
    private final Map<String, PackCatalog.Picture> covers = new HashMap<String, PackCatalog.Picture>();
    private final Map<String, Boolean> coverLoading = new HashMap<String, Boolean>();
    private final ExecutorService decoder = Executors.newSingleThreadExecutor(new ThreadFactory(){

        @Override
        public Thread newThread(Runnable task) {
            Thread thread = new Thread(task, "millida-rewind-thumbs");
            thread.setDaemon(true);
            thread.setPriority(1);
            return thread;
        }
    });
    private Editor editor;
    long frame;
    private volatile List<Item> replays = Collections.emptyList();
    private long replaysAt;
    private final AtomicBoolean listingReplays = new AtomicBoolean();
    private final Map<String, ReplayMeta> metas = new HashMap<String, ReplayMeta>();
    private boolean settingsOpen;
    private Item confirming;
    private boolean confirmFilm;
    private Item confirmShown;
    private boolean shownFilm;
    private String deleting;
    private long deletingAt;
    Project creating;
    private Project creatingShown;
    final StringBuilder creatingName = new StringBuilder();
    boolean naming;
    final PackBrowser.Slots stripTextures = new PackBrowser.Slots(PackCatalog.Shape.COVER, 24);

    RewindPage(HudMenu menu) {
        super(menu);
    }

    @Override
    void render(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        ++this.frame;
        MenuLook look = this.menu.look();
        if (this.studio != null) {
            boolean asking = this.confirming != null;
            this.studio.render(canvas, look, x, headerY, width, bottom, asking ? -100000 : mouseX, asking ? -100000 : mouseY, now);
            this.confirmLayer(canvas, look, x, top, width, bottom, mouseX, mouseY, now);
            return;
        }
        if (this.editor != null) {
            this.editor.render(canvas, look, x, headerY, width, bottom, mouseX, mouseY, now);
            return;
        }
        if (now - this.projectsAt > 3000L) {
            this.projectsAt = now;
            this.projects = Project.list();
        }
        this.listReplays(now);
        Rewind.State state = Rewind.state();
        List<Item> items = this.items(state);
        boolean modal = this.settingsOpen || this.confirming != null || this.creating != null;
        int mx = modal ? -100000 : mouseX;
        int my = modal ? -100000 : mouseY;
        float cx = x;
        cx += this.chip(canvas, look, cx, (float)headerY + look.u(2.0f), Lang.tr("rewind.tab.mine"), String.valueOf(items.size()), this.tab == 0, mx, my, now, 0) + look.u(6.0f);
        cx += this.chip(canvas, look, cx, (float)headerY + look.u(2.0f), Lang.tr("rewind.tab.projects"), String.valueOf(this.projects.size()), this.tab == 1, mx, my, now, 1) + look.u(6.0f);
        this.chip(canvas, look, cx, (float)headerY + look.u(2.0f), Lang.tr("rewind.tab.top"), null, this.tab == 2, mx, my, now, 2);
        float right = x + width;
        right -= this.headerButton(canvas, look, right, headerY, Lang.tr("rewind.folder"), "folder", mx, my, now, "folder", new Runnable(){

            @Override
            public void run() {
                if (Rewind.folder()) {
                    RewindPage.this.say(Lang.tr("rewind.folder_opened"), System.currentTimeMillis());
                }
            }
        }) + look.u(8.0f);
        float statusRight = right;
        this.statusButton(canvas, look, statusRight, headerY, mx, my, now);
        float listTop = (float)headerY + look.u(52.0f);
        if (this.tab == 2) {
            this.topClips(canvas, theme, look, x, listTop, width, bottom, mx, my, now);
        } else if (this.tab == 1) {
            this.projectGrid(canvas, theme, look, x, listTop, width, bottom, state == null ? Collections.emptyList() : state.clips, mx, my, now);
        } else {
            this.myClips(canvas, theme, look, x, listTop, width, bottom, items, mx, my, now);
        }
        if (this.settingsOpen) {
            this.settings(canvas, look, statusRight, (float)headerY + look.u(44.0f), mouseX, mouseY, now);
        }
        this.confirmLayer(canvas, look, x, top, width, bottom, mouseX, mouseY, now);
        this.createLayer(canvas, look, x, top, width, bottom, mouseX, mouseY, now);
    }

    void create() {
        Project made = this.creating;
        if (made == null) {
            return;
        }
        String name = this.creatingName.toString().trim();
        if (!name.isEmpty()) {
            made.name = name;
        }
        this.creating = null;
        this.naming = false;
        made.save();
        this.openStudio(made, true);
    }

    private void createLayer(HudCanvas canvas, MenuLook look, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        float shown = this.menu.motion().to("rw:create", this.creating != null ? 1.0f : 0.0f, now);
        if (this.creating != null) {
            this.creatingShown = this.creating;
        }
        final Project draft = this.creatingShown;
        if (shown < 0.01f || draft == null) {
            return;
        }
        boolean live = this.creating != null;
        int mx = live ? mouseX : -100000;
        int my = live ? mouseY : -100000;
        int first = this.hits.size();
        Gfx.pushAlpha(shown);
        Gfx.rect(canvas, x - look.u(30.0f), top - look.u(80.0f), width + look.u(60.0f), bottom - top + look.u(110.0f), -1945433075);
        canvas.push();
        canvas.translate(0.0f, (1.0f - shown) * look.u(16.0f));
        this.hits.add(-100000, -100000, 200000, 200000, new Runnable(){

            @Override
            public void run() {
                RewindPage.this.creating = null;
                RewindPage.this.naming = false;
            }
        });
        float w = look.u(460.0f);
        float pad = look.u(22.0f);
        float h = look.u(468.0f);
        float px = x + (width - w) / 2.0f;
        float py = top + Math.max(look.u(4.0f), (bottom - top - h) / 2.0f);
        look.popup(canvas, px, py, w, h);
        this.hits.add(Math.round(px), Math.round(py), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.naming = false;
            }
        });
        float iw = w - pad * 2.0f;
        float ix = px + pad;
        float cy = py + pad;
        Type.draw(canvas, Lang.tr("rewind.create.title"), ix, cy, Type.Face.BOLD, look.u(17.0f), -1183762);
        float cb = look.u(28.0f);
        boolean closeOver = Hits.over(mx, my, Math.round(px + w - pad - cb), Math.round(cy - look.u(4.0f)), Math.round(cb), Math.round(cb));
        look.iconButton(canvas, px + w - pad - cb, cy - look.u(4.0f), cb, cb, "x", this.menu.hover("rw:createx", closeOver, now), false);
        this.hits.add(Math.round(px + w - pad - cb), Math.round(cy - look.u(4.0f)), Math.round(cb), Math.round(cb), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.creating = null;
                RewindPage.this.naming = false;
            }
        });
        Type.draw(canvas, Lang.tr("rewind.create.name"), ix, cy += look.u(40.0f), Type.Face.BOLD, look.u(12.0f), -1460801554);
        float fh = look.u(34.0f);
        look.field(canvas, ix, cy += look.u(20.0f), iw, fh, this.creatingName.toString(), Lang.tr("rewind.studio.name"), this.naming, now);
        this.hits.add(Math.round(ix), Math.round(cy), Math.round(iw), Math.round(fh), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.naming = true;
            }
        });
        Type.draw(canvas, Lang.tr("rewind.create.size"), ix, cy += fh + look.u(14.0f), Type.Face.BOLD, look.u(12.0f), -1460801554);
        this.segmented(canvas, look, ix, cy += look.u(20.0f), iw, look.u(30.0f), new String[]{Lang.tr("rewind.studio.q_orig"), "1080p", "720p"}, draft.height == 0 ? 0 : (draft.height >= 1080 ? 1 : 2), "rw:cr:size", mx, my, now, new Pick(){

            @Override
            public void pick(int index) {
                draft.height = index == 0 ? 0 : (index == 1 ? 1080 : 720);
            }
        });
        Type.draw(canvas, Lang.tr("rewind.create.shape"), ix, cy += look.u(44.0f), Type.Face.BOLD, look.u(12.0f), -1460801554);
        this.segmented(canvas, look, ix, cy += look.u(20.0f), iw, look.u(30.0f), new String[]{Lang.tr("rewind.create.wide"), Lang.tr("rewind.create.tall")}, draft.tall ? 1 : 0, "rw:cr:shape", mx, my, now, new Pick(){

            @Override
            public void pick(int index) {
                draft.tall = index == 1;
            }
        });
        Type.draw(canvas, Lang.tr("rewind.studio.fps"), ix, cy += look.u(44.0f), Type.Face.BOLD, look.u(12.0f), -1460801554);
        this.segmented(canvas, look, ix, cy += look.u(20.0f), iw, look.u(30.0f), new String[]{"30 FPS", "60 FPS"}, draft.fps >= 60 ? 1 : 0, "rw:cr:fps", mx, my, now, new Pick(){

            @Override
            public void pick(int index) {
                draft.fps = index == 1 ? 60 : 30;
            }
        });
        Type.draw(canvas, Lang.tr("rewind.studio.sound_kind"), ix, cy += look.u(44.0f), Type.Face.BOLD, look.u(12.0f), -1460801554);
        this.segmented(canvas, look, ix, cy += look.u(20.0f), iw, look.u(30.0f), new String[]{Lang.tr("rewind.studio.stereo"), Lang.tr("rewind.studio.mono"), Lang.tr("rewind.studio.silent")}, draft.sound, "rw:cr:sound", mx, my, now, new Pick(){

            @Override
            public void pick(int index) {
                draft.sound = index;
            }
        });
        float bh = look.u(40.0f);
        boolean over = Hits.over(mx, my, Math.round(ix), Math.round(cy += look.u(48.0f)), Math.round(iw), Math.round(bh));
        look.button(canvas, ix, cy, iw, bh, Lang.tr("rewind.create.go"), MenuLook.Kind.GREEN, this.menu.hover("rw:create:go", over, now), false, look.u(14.0f));
        this.hits.add(Math.round(ix), Math.round(cy), Math.round(iw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.create();
            }
        });
        canvas.pop();
        Gfx.popAlpha();
        if (!live) {
            this.hits.truncate(first);
        } else {
            this.hits.clip(first, -100000, 100000);
        }
    }

    private float chip(HudCanvas canvas, MenuLook look, float x, float y, String label, String count, boolean on, int mouseX, int mouseY, long now, final int target) {
        float w = look.chip(canvas, x, y, label, count, on, 0.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), look.ui(34.0f));
        float lit = this.menu.hover("rw:chip:" + target, over, now);
        if (lit > 0.01f) {
            Gfx.pushAlpha(lit);
            look.chip(canvas, x, y, label, count, on, 1.0f);
            Gfx.popAlpha();
        }
        if (mouseX != -100000) {
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), look.ui(34.0f), new Runnable(){

                @Override
                public void run() {
                    if (RewindPage.this.tab != target) {
                        UiSounds.tab();
                    }
                    RewindPage.this.tab = target;
                    RewindPage.this.scroll = 0;
                }
            });
        }
        return w;
    }

    private float headerButton(HudCanvas canvas, MenuLook look, float right, float y, String label, String icon, int mouseX, int mouseY, long now, String key, Runnable action) {
        float size = look.u(13.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(54.0f);
        float h = look.u(38.0f);
        float x = right - w;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, this.menu.hover("rw:" + key, over, now), false);
        float lift = look.modern ? 0.0f : look.u(1.0f);
        PxArt.icon(canvas, icon, x + look.u(15.0f), y + (h - look.u(16.0f)) / 2.0f - lift, look.u(16.0f), "ext".equals(icon), -1183762);
        Type.draw(canvas, label, x + look.u(39.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, -1183762);
        if (mouseX != -100000 || action == null) {
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        }
        return w;
    }

    private boolean replaysHere() {
        return Replays.supported();
    }

    private boolean backgroundOn(long now) {
        if (this.replaysHere()) {
            return Replays.enabled();
        }
        Rewind.State state = Rewind.state();
        return state != null && state.supported && Rewind.on(now);
    }

    private int backgroundSeconds() {
        if (this.replaysHere()) {
            return Replays.seconds();
        }
        Rewind.State state = Rewind.state();
        return state == null || state.seconds <= 0 ? 30 : state.seconds;
    }

    private float statusButton(HudCanvas canvas, MenuLook look, float right, float y, int mouseX, int mouseY, long now) {
        float lift;
        int colour;
        String label;
        Replays.Recorder recorder = Replays.recorder();
        boolean full = this.replaysHere() ? recorder != null && recorder.fullOn() : ClipRecorder.get().fullRecording();
        boolean on = this.backgroundOn(now);
        if (full) {
            long millis = this.replaysHere() ? recorder.fullMillis() : ClipRecorder.get().fullMillis();
            label = Lang.tr("rewind.status.recording", RewindPage.clock(millis));
            colour = -1750963;
        } else if (on) {
            label = Lang.tr("rewind.status.on", RewindPage.seconds(this.backgroundSeconds()));
            colour = MenuLook.ACCENT;
        } else if (this.replaysHere() || Rewind.state() != null) {
            label = Lang.tr("rewind.status.off");
            colour = -7498852;
        } else {
            label = Lang.tr("rewind.status.none");
            colour = -7498852;
        }
        float size = look.u(13.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(62.0f);
        float h = look.u(38.0f);
        float x = right - w;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, this.menu.hover("rw:status", over || this.settingsOpen, now), this.settingsOpen);
        float f = lift = look.modern ? 0.0f : look.u(1.0f);
        float blink = full ? (now / 600L % 2L == 0L ? 1.0f : 0.35f) : 1.0f;
        this.dot(canvas, look, x + look.u(20.0f), y + h / 2.0f - lift, look.u(5.0f), Math.round(255.0f * blink) << 24 | colour & 0xFFFFFF);
        Type.draw(canvas, label, x + look.u(34.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, -1183762);
        PxArt.icon(canvas, this.settingsOpen ? "chev-u" : "chev-d", x + w - look.u(24.0f), y + (h - look.u(12.0f)) / 2.0f - lift, look.u(12.0f), true, -1460801554);
        if (mouseX != -100000) {
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    RewindPage.this.settingsOpen = !RewindPage.this.settingsOpen;
                }
            });
        }
        return w;
    }

    private void settings(HudCanvas canvas, MenuLook look, float right, float y, int mouseX, int mouseY, long now) {
        final boolean replay = this.replaysHere();
        int[] lengths = replay ? Replays.LENGTHS : ClipRecorder.LENGTHS;
        boolean usable = replay || Rewind.state() != null && Rewind.state().supported;
        float w = usable ? look.u(720.0f) : look.u(400.0f);
        float x = right - w;
        float pad = look.u(20.0f);
        float h = usable ? look.u(replay ? 412.0f : 316.0f) : look.u(150.0f);
        float column = (w - pad * 3.0f) / 2.0f;
        int first = this.hits.size();
        this.hits.add(-100000, -100000, 200000, 200000, new Runnable(){

            @Override
            public void run() {
                RewindPage.this.settingsOpen = false;
            }
        });
        look.popup(canvas, x, y, w, h);
        float ty = y + pad;
        look.caption(canvas, Lang.tr("rewind.settings.title"), x + pad, ty);
        ty += look.u(28.0f);
        if (!usable) {
            for (String line : RewindPage.wrap(canvas, Lang.tr("rewind.deck.none_hint"), w - pad * 2.0f, look.u(12.5f), 5)) {
                Type.draw(canvas, line, x + pad, ty, Type.Face.REGULAR, look.u(12.5f), -1460801554);
                ty += look.u(18.0f);
            }
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                }
            });
            return;
        }
        final boolean on = this.backgroundOn(now);
        float progress = this.menu.motion().to("rw:bg", on ? 1.0f : 0.0f, now);
        look.toggle(canvas, x + pad, ty + look.u(2.0f), progress);
        Type.draw(canvas, Lang.tr("rewind.settings.keep"), x + pad + look.u(54.0f), ty, Type.Face.BOLD, look.u(13.5f), -1183762);
        String sub = replay ? Lang.tr("rewind.settings.keep_replay") : Lang.tr("rewind.settings.keep_video");
        float sy = ty + look.u(20.0f);
        for (String line : RewindPage.wrap(canvas, sub, column - look.u(54.0f), look.u(11.5f), 3)) {
            Type.draw(canvas, line, x + pad + look.u(54.0f), sy, Type.Face.REGULAR, look.u(11.5f), -2131890194);
            sy += look.u(16.0f);
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
            }
        });
        this.hits.add(Math.round(x + pad), Math.round(ty - look.u(4.0f)), Math.round(column), look.ui(52.0f), new Runnable(){

            @Override
            public void run() {
                boolean next;
                boolean bl = next = !on;
                if (replay) {
                    Replays.enabled(next);
                } else {
                    Rewind.set(next);
                }
                UiSounds.toggle(next);
            }
        });
        ty += look.u(82.0f);
        String[] labels = new String[lengths.length];
        int current = 0;
        for (int i = 0; i < lengths.length; ++i) {
            labels[i] = RewindPage.seconds(lengths[i]);
            if (lengths[i] != this.backgroundSeconds()) continue;
            current = i;
        }
        final int[] picked = lengths;
        this.segmented(canvas, look, x + pad, ty, column, look.u(32.0f), labels, current, "rw:len", mouseX, mouseY, now, new Pick(){

            @Override
            public void pick(int index) {
                if (replay) {
                    Replays.seconds(picked[index]);
                } else {
                    Rewind.seconds(picked[index]);
                }
            }
        });
        ty += look.u(46.0f);
        if (replay) {
            ty = this.autoRow(canvas, look, x + pad, ty, column, now);
            ty = this.soundRow(canvas, look, x + pad, ty, column, Lang.tr("rewind.settings.game_sound"), SoundLog.get().enabled(), "rw:gamesound", now, new Runnable(){

                @Override
                public void run() {
                    boolean next = !SoundLog.get().enabled();
                    SoundLog.get().enabled(next);
                    UiSounds.toggle(next);
                }
            });
            ty = this.soundRow(canvas, look, x + pad, ty, column, Lang.tr("rewind.settings.voice"), Voice.get().enabled(), "rw:voice", now, new Runnable(){

                @Override
                public void run() {
                    boolean next = !Voice.get().enabled();
                    Voice.get().enabled(next);
                    UiSounds.toggle(next);
                }
            });
        }
        Gfx.rect(canvas, x + pad, ty, column, Math.max(look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), look.modern ? 0x14FFFFFF : -14013392);
        float kx = x + pad + column / 2.0f;
        this.keyHint(canvas, look, x + pad, ty += look.u(14.0f), "F10", replay ? Lang.tr("rewind.key.moment") : Lang.tr("rewind.key.save"));
        this.keyHint(canvas, look, kx, ty, "F9", Lang.tr("rewind.key.whole"));
        this.keyHint(canvas, look, x + pad, ty += look.u(34.0f), "F7", Lang.tr("rewind.key.pause"));
        this.keyHint(canvas, look, kx, ty, "F8", Lang.tr("rewind.key.mark"));
        float rx = x + pad * 2.0f + column;
        Gfx.rect(canvas, rx - pad / 2.0f, y + pad, Math.max(look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), h - pad * 2.0f, look.modern ? 0x14FFFFFF : -14013392);
        this.signColumn(canvas, look, rx, y + pad, column, mouseX, mouseY, now);
        this.hits.clip(first, -100000, 100000);
    }

    private void signColumn(HudCanvas canvas, MenuLook look, float x, float y, float w, int mouseX, int mouseY, long now) {
        final int[] order = new int[]{0, 1, 3, 2};
        int style = RecIndicator.style();
        int at = 0;
        for (int i = 0; i < order.length; ++i) {
            if (order[i] != style) continue;
            at = i;
        }
        look.caption(canvas, Lang.tr("rewind.settings.sign"), x, y);
        float ty = y + look.u(28.0f);
        String[] looks = new String[]{Lang.tr("rewind.settings.sign_timer"), Lang.tr("rewind.settings.sign_dot"), Lang.tr("rewind.settings.sign_rec"), Lang.tr("rewind.settings.sign_off")};
        this.segmented(canvas, look, x, ty, w, look.u(32.0f), looks, at, "rw:sign", mouseX, mouseY, now, new Pick(){

            @Override
            public void pick(int index) {
                RecIndicator.style(order[index]);
            }
        });
        String[] sizes = new String[]{Lang.tr("rewind.settings.size_s"), Lang.tr("rewind.settings.size_m"), Lang.tr("rewind.settings.size_l")};
        this.segmented(canvas, look, x, ty += look.u(42.0f), w, look.u(32.0f), sizes, RecIndicator.size(), "rw:signsize", mouseX, mouseY, now, new Pick(){

            @Override
            public void pick(int index) {
                RecIndicator.size(index);
            }
        });
        float screenH = look.u(118.0f);
        this.block(canvas, look, x, ty += look.u(44.0f), w, screenH, look.modern ? -14013133 : -15855856);
        float inner = look.u(3.0f);
        Gfx.rect(canvas, x + inner, ty + inner, w - inner * 2.0f, (screenH - inner * 2.0f) * 0.55f, 860658431);
        Gfx.rect(canvas, x + inner, ty + inner + (screenH - inner * 2.0f) * 0.55f, w - inner * 2.0f, (screenH - inner * 2.0f) * 0.45f, 710854221);
        int corner = RecIndicator.corner();
        int sign = style == 2 ? 0 : style;
        float[] size = RecIndicator.measure(canvas, sign, RecIndicator.size(), "0:42");
        float inset = look.u(8.0f);
        float gx = this.menu.motion().to("rw:sign:x", corner == 0 || corner == 2 ? 0.0f : 1.0f, now);
        float gy = this.menu.motion().to("rw:sign:y", corner >= 2 ? 1.0f : 0.0f, now);
        canvas.clip(Math.round(x), Math.round(ty), Math.round(x + w), Math.round(ty + screenH));
        for (int i = 0; i < 4; ++i) {
            final int pick = i;
            float hx = x + (float)(i % 2) * w / 2.0f;
            float hy = ty + (float)(i / 2) * screenH / 2.0f;
            boolean over = Hits.over(mouseX, mouseY, Math.round(hx), Math.round(hy), Math.round(w / 2.0f), Math.round(screenH / 2.0f));
            float lit = this.menu.hover("rw:corner:" + i, over && i != corner, now);
            if (lit > 0.01f) {
                Gfx.pushAlpha(lit * 0.35f);
                RewindPage.placeSign(canvas, x + inset + (w - inset * 2.0f - size[0]) * (float)(i % 2), ty + inset + (screenH - inset * 2.0f - size[1]) * (float)(i / 2), sign, now);
                Gfx.popAlpha();
            }
            this.hits.add(Math.round(hx), Math.round(hy), Math.round(w / 2.0f), Math.round(screenH / 2.0f), new Runnable(){

                @Override
                public void run() {
                    RecIndicator.corner(pick);
                    UiSounds.click();
                }
            });
        }
        float shown = this.menu.motion().to("rw:sign:on", style == 2 ? 0.25f : 1.0f, now);
        Gfx.pushAlpha(shown);
        RewindPage.placeSign(canvas, x + inset + (w - inset * 2.0f - size[0]) * gx, ty + inset + (screenH - inset * 2.0f - size[1]) * gy, sign, now);
        Gfx.popAlpha();
        canvas.unclip();
        final boolean panel = RecIndicator.panel();
        look.toggle(canvas, x, ty += screenH + look.u(14.0f), this.menu.motion().to("rw:panel", panel ? 1.0f : 0.0f, now));
        Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("rewind.settings.panel"), w - look.u(54.0f), look.u(13.5f)), x + look.u(54.0f), ty + look.u(2.0f), Type.Face.BOLD, look.u(13.5f), -1183762);
        this.hits.add(Math.round(x), Math.round(ty - look.u(4.0f)), Math.round(w), look.ui(32.0f), new Runnable(){

            @Override
            public void run() {
                RecIndicator.panel(!panel);
                UiSounds.toggle(!panel);
            }
        });
    }

    private static void placeSign(HudCanvas canvas, float x, float y, int sign, long now) {
        canvas.push();
        canvas.translate(x - 5.0f, y - 5.0f);
        RecIndicator.sign(canvas, 100000, 100000, sign, 0, RecIndicator.size(), "0:42", false, 1.0f, now);
        canvas.pop();
    }

    private float soundRow(HudCanvas canvas, MenuLook look, float x, float y, float w, String label, boolean on, String key, long now, Runnable action) {
        look.toggle(canvas, x, y, this.menu.motion().to(key, on ? 1.0f : 0.0f, now));
        Type.draw(canvas, HudMenu.fitBold(canvas, label, w - look.u(54.0f), look.u(13.0f)), x + look.u(54.0f), y + look.u(11.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(13.0f)), Type.Face.BOLD, look.u(13.0f), -1183762);
        this.hits.add(Math.round(x), Math.round(y - look.u(4.0f)), Math.round(w), look.ui(30.0f), action);
        return y + look.u(34.0f);
    }

    private float autoRow(HudCanvas canvas, MenuLook look, float x, float y, float w, long now) {
        final boolean on = Rewind.autoRecord();
        look.toggle(canvas, x, y + look.u(2.0f), this.menu.motion().to("rw:auto", on ? 1.0f : 0.0f, now));
        Type.draw(canvas, Lang.tr("rewind.settings.auto"), x + look.u(54.0f), y, Type.Face.BOLD, look.u(13.5f), -1183762);
        float ly = y + look.u(20.0f);
        for (String line : RewindPage.wrap(canvas, Lang.tr("rewind.settings.auto_hint"), w - look.u(54.0f), look.u(11.5f), 2)) {
            Type.draw(canvas, line, x + look.u(54.0f), ly, Type.Face.REGULAR, look.u(11.5f), -2131890194);
            ly += look.u(16.0f);
        }
        this.hits.add(Math.round(x), Math.round(y - look.u(4.0f)), Math.round(w), look.ui(52.0f), new Runnable(){

            @Override
            public void run() {
                Rewind.autoRecord(!on);
                UiSounds.toggle(!on);
            }
        });
        return y + look.u(62.0f);
    }

    private float keyRow(HudCanvas canvas, MenuLook look, float x, float y, String combo, String meaning) {
        this.keyHint(canvas, look, x, y, combo, meaning);
        return y + look.u(34.0f);
    }

    private float keyHint(HudCanvas canvas, MenuLook look, float x, float y, String combo, String meaning) {
        String[] keys = combo.split("\\+");
        float size = look.u(11.5f);
        float h = look.u(26.0f);
        float cx = x;
        for (int i = 0; i < keys.length; ++i) {
            String key = keys[i].trim();
            float w = Math.max(h, Type.width(canvas, key, Type.Face.BOLD, size) + look.u(16.0f));
            look.keyCap(canvas, cx, y, w, h, key, size);
            cx += w;
            if (i >= keys.length - 1) continue;
            float pw = Type.width(canvas, "+", Type.Face.BOLD, size);
            Type.draw(canvas, "+", cx + look.u(5.0f), y + (h - look.u(3.0f)) / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -2131890194);
            cx += pw + look.u(10.0f);
        }
        float size2 = look.u(12.0f);
        Type.draw(canvas, meaning, cx += look.u(10.0f), y + (h - look.u(3.0f) - size2 * 1.2f) / 2.0f, Type.Face.REGULAR, size2, -1460801554);
        return cx + Type.width(canvas, meaning, Type.Face.REGULAR, size2);
    }

    private void listReplays(long now) {
        if (now - this.replaysAt < 2500L || !this.listingReplays.compareAndSet(false, true)) {
            return;
        }
        this.replaysAt = now;
        this.decoder.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                try {
                    ArrayList<Item> out = new ArrayList<Item>();
                    for (File file : Replays.files()) {
                        ReplayMeta meta;
                        String key = file.getPath() + "@" + file.lastModified();
                        Map map = RewindPage.this.metas;
                        synchronized (map) {
                            meta = (ReplayMeta)RewindPage.this.metas.get(key);
                        }
                        if (meta == null) {
                            meta = ReplayFile.meta(file);
                            if (meta == null) continue;
                            map = RewindPage.this.metas;
                            synchronized (map) {
                                RewindPage.this.metas.put(key, meta);
                            }
                        }
                        long created = meta.created > 0L ? meta.created / 1000L : file.lastModified() / 1000L;
                        Item made = new Item(file, true, RewindPage.shortTitle(Replays.title(file)), created, meta.duration(), file.length(), meta.server, null);
                        made.game = meta.game == null ? "" : meta.game;
                        made.full = meta.full;
                        out.add(made);
                    }
                    RewindPage.this.replays = Collections.unmodifiableList(out);
                }
                catch (RuntimeException unreadable) {
                    RewindPage.this.replays = Collections.emptyList();
                }
                finally {
                    RewindPage.this.listingReplays.set(false);
                }
            }
        });
    }

    List<Item> items(Rewind.State state) {
        HashMap<String, Item> byName = new HashMap<String, Item>();
        for (Item replay : this.replays) {
            if (replay.file == null) continue;
            byName.put(replay.file.getName().replaceAll("(?i)\\.mrp$", ""), replay);
        }
        ArrayList<Item> out = new ArrayList<Item>();
        if (state != null) {
            for (Rewind.Clip clip : state.clips) {
                Item item = new Item(clip.file, false, RewindPage.shortTitle(clip.name.replaceAll("(?i)\\.(mp4|mov)$", "")), clip.createdAt, clip.durationMillis, clip.sizeBytes, null, clip);
                if (clip.file != null) {
                    item.twin = (Item)byName.remove(clip.file.getName().replaceAll("(?i)\\.(mp4|mov)$", ""));
                    if (item.twin != null) {
                        item.game = item.twin.game;
                        item.full = item.twin.full;
                    }
                }
                out.add(item);
            }
        }
        out.addAll(byName.values());
        Collections.sort(out, new Comparator<Item>(){

            @Override
            public int compare(Item a, Item b) {
                return Long.compare(b.createdAt, a.createdAt);
            }
        });
        return out;
    }

    static String shortTitle(String name) {
        String cut = name.replaceAll("( \\d{4}-\\d{2}-\\d{2} \\d{2}-\\d{2}-\\d{2})+( \\(\\d+\\))?", " \u00b7").trim();
        while (cut.endsWith("\u00b7")) {
            cut = cut.substring(0, cut.length() - 1).trim();
        }
        return cut.isEmpty() ? name : cut;
    }

    private boolean fresh(Item item) {
        long at;
        if (item.file == null) {
            return false;
        }
        File newest = item.replay ? Replays.lastSaved() : Rewind.lastFilmed();
        long l = at = item.replay ? Replays.lastSavedAt() : 0L;
        if (newest != null && newest.getPath().equals(item.file.getPath())) {
            return !item.replay || System.currentTimeMillis() - at < 600000L;
        }
        return false;
    }

    private void myClips(HudCanvas canvas, Theme theme, MenuLook look, float x, float top, float width, float bottom, List<Item> items, int mouseX, int mouseY, long now) {
        if (items.isEmpty()) {
            this.emptyClips(canvas, look, x, top, width, bottom);
            return;
        }
        int columns = 3;
        float gap = look.u(14.0f);
        float w = (width - gap * (float)(columns - 1)) / (float)columns;
        float thumbH = (w - look.u(12.0f)) * 9.0f / 16.0f;
        float h = thumbH + look.u(62.0f);
        int rows = (items.size() + columns - 1) / columns;
        int content = Math.round((float)rows * h + (float)(rows - 1) * gap + look.u(6.0f));
        int visible = Math.round(bottom - top);
        this.scrollMax = Math.max(0, content - visible);
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(Math.round(x - look.u(4.0f)), Math.round(top - look.u(4.0f)), Math.round(x + width + look.u(14.0f)), Math.round(bottom));
        int first = this.hits.size();
        boolean live = (float)mouseY >= top && (float)mouseY < bottom;
        for (int i = 0; i < items.size(); ++i) {
            float cx = x + (float)(i % columns) * (w + gap);
            float cy = top - (float)this.scroll + (float)(i / columns) * (h + gap);
            if (cy + h < top - look.u(4.0f) || cy > bottom) continue;
            this.card(canvas, look, items.get(i), cx, cy, w, h, thumbH, live ? mouseX : -100000, live ? mouseY : -100000, now);
        }
        this.hits.clip(first, Math.round(top - look.u(4.0f)), Math.round(bottom));
        canvas.unclip();
        this.scrollbar(canvas, theme, Math.round(x + width + look.u(6.0f)), Math.round(top), visible, content);
    }

    private void emptyClips(HudCanvas canvas, MenuLook look, float x, float top, float width, float bottom) {
        float panelW = width + look.u(6.0f);
        look.panel(canvas, x, top, panelW, bottom - top);
        float mid = (top + bottom) / 2.0f;
        float icon = look.u(56.0f);
        PxArt.icon(canvas, "rewind", x + panelW / 2.0f - icon / 2.0f, mid - look.u(120.0f), icon, true, MenuLook.ACCENT);
        String title = Lang.tr("rewind.clips_empty");
        float tw = Type.width(canvas, title, Type.Face.BOLD, look.u(19.0f));
        Type.draw(canvas, title, x + (panelW - tw) / 2.0f, mid - look.u(48.0f), Type.Face.BOLD, look.u(19.0f), -1183762);
        String hint = this.replaysHere() ? Lang.tr("rewind.clips_empty_replay", RewindPage.seconds(Replays.seconds())) : Lang.tr("rewind.clips_empty_hint", "F10");
        float ly = mid - look.u(14.0f);
        for (String line : RewindPage.wrap(canvas, hint, look.u(560.0f), look.u(13.0f), 3)) {
            float lw = Type.width(canvas, line, Type.Face.REGULAR, look.u(13.0f));
            Type.draw(canvas, line, x + (panelW - lw) / 2.0f, ly, Type.Face.REGULAR, look.u(13.0f), -1460801554);
            ly += look.u(19.0f);
        }
        String meaning = this.replaysHere() ? Lang.tr("rewind.key.moment") : Lang.tr("rewind.key.save");
        float keysW = this.keyHint(canvas, look, -100000.0f, ly, "F10", meaning) + 100000.0f;
        this.keyHint(canvas, look, x + (panelW - keysW) / 2.0f, ly + look.u(18.0f), "F10", meaning);
    }

    private void card(HudCanvas canvas, MenuLook look, final Item item, float x, float y, float w, float h, float thumbH, int mouseX, int mouseY, long now) {
        Item twin;
        boolean drawn;
        float radius;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("rw:item:" + item.key(), over, now);
        this.plate(canvas, look, x, y, w, h, lit);
        float tx = x + look.u(6.0f);
        float ty = y + look.u(6.0f);
        float tw = w - look.u(12.0f);
        float f = radius = look.modern ? look.u(10.0f) : look.u(3.0f);
        PackCatalog.Picture picture = item.replay ? this.replayCover(item.file) : (item.clip == null ? null : this.cover(item.clip));
        boolean bl = drawn = picture != null && this.draw(canvas, look, this.thumbs, item.key(), picture, tx, ty, tw, thumbH, radius);
        if (!drawn) {
            this.block(canvas, look, tx, ty, tw, thumbH, -14934751);
            PxArt.icon(canvas, item.replay ? "rewind" : "cam", tx + tw / 2.0f - look.u(18.0f), ty + thumbH / 2.0f - look.u(18.0f), look.u(36.0f), true, 0x33FFFFFF);
        }
        int shade = Math.round(48.0f * (1.0f - lit));
        if (drawn && shade > 0) {
            this.block(canvas, look, tx, ty, tw, thumbH, shade << 24);
        }
        float badgeX = tx + look.u(8.0f);
        int kind = RewindPage.kind(item);
        String[] kinds = new String[]{Lang.tr("rewind.badge.moment"), Lang.tr("rewind.badge.recording"), Lang.tr("rewind.badge.montage"), Lang.tr("rewind.badge.replay"), Lang.tr("rewind.badge.video")};
        int[] colours = new int[]{-6591489, -1750963, -11756801, MenuLook.ACCENT, -11756801};
        String[] icons = new String[]{"rewind", null, "cut", "rewind", "cam"};
        badgeX += this.badge(canvas, look, badgeX, ty + look.u(8.0f), kinds[kind], colours[kind], icons[kind]) + look.u(6.0f);
        if (this.fresh(item)) {
            badgeX += this.badge(canvas, look, badgeX, ty + look.u(8.0f), Lang.tr("rewind.badge.new"), -15043, null) + look.u(6.0f);
        }
        if (!item.game.isEmpty()) {
            float size = look.u(10.0f);
            float vw = Type.width(canvas, item.game, Type.Face.BOLD, size) + look.u(12.0f);
            this.pill(canvas, look, tx + look.u(8.0f), ty + thumbH - look.u(28.0f), vw, look.u(20.0f), -872415232);
            Type.draw(canvas, item.game, tx + look.u(14.0f), ty + thumbH - look.u(18.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1513238);
        }
        if (item.duration > 0L) {
            String time = RewindPage.clock(item.duration);
            float size = look.u(10.5f);
            float bw = Type.width(canvas, time, Type.Face.BOLD, size) + look.u(12.0f);
            float bh = look.u(20.0f);
            this.pill(canvas, look, tx + tw - look.u(8.0f) - bw, ty + thumbH - look.u(8.0f) - bh, bw, bh, -872415232);
            Type.draw(canvas, time, tx + tw - look.u(8.0f) - bw + look.u(6.0f), ty + thumbH - look.u(8.0f) - bh / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1);
        }
        if (lit > 0.01f) {
            this.playButton(canvas, look, tx + tw / 2.0f, ty + thumbH / 2.0f, look.u(22.0f), lit, item.replay || item.clip != null && item.clip.playable);
        }
        float textY = ty + thumbH + look.u(9.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, item.title, tw - look.u(4.0f), look.u(13.5f)), tx + look.u(2.0f), textY, Type.Face.BOLD, look.u(13.5f), -1183762);
        String meta = RewindPage.ago(item.createdAt) + " \u00b7 " + (item.replay ? Lang.tr("rewind.meta.replay") : RewindPage.size(item.size));
        Type.draw(canvas, HudMenu.fitBold(canvas, meta, tw - look.u(4.0f), look.u(11.5f)), tx + look.u(2.0f), textY + look.u(21.0f), Type.Face.REGULAR, look.u(11.5f), -2131890194);
        if (mouseX == -100000) {
            return;
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.open(item);
            }
        });
        if (item.replay && lit > 0.01f) {
            float bs = look.u(28.0f);
            float bx = tx + tw - bs - look.u(6.0f);
            float by = ty + look.u(6.0f);
            boolean trashOver = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bs), Math.round(bs));
            final boolean armed = item.key().equals(this.deleting) && now - this.deletingAt < 3000L;
            Gfx.pushAlpha(lit);
            this.pill(canvas, look, bx, by, bs, bs, armed ? -1750963 : MenuLook.mix(-872415232, -436207616, trashOver ? 1.0f : 0.0f));
            PxArt.icon(canvas, look.modern ? "mo-trash" : "trash", bx + look.u(7.0f), by + look.u(7.0f), bs - look.u(14.0f), true, -1);
            Gfx.popAlpha();
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bs), Math.round(bs), new Runnable(){

                @Override
                public void run() {
                    if (armed) {
                        if (item.file.delete()) {
                            RewindPage.this.replaysAt = 0L;
                            RewindPage.this.say(Lang.tr("rewind.edit.deleted"), System.currentTimeMillis());
                        }
                        RewindPage.this.deleting = null;
                    } else {
                        RewindPage.this.deleting = item.key();
                        RewindPage.this.deletingAt = System.currentTimeMillis();
                        RewindPage.this.say(Lang.tr("rewind.delete_confirm"), System.currentTimeMillis());
                    }
                }
            });
        }
        if ((twin = item.twin) != null && lit > 0.01f) {
            String label = Lang.tr("rewind.card.any_side");
            float size = look.u(10.5f);
            float bh = look.u(24.0f);
            float iconSize = look.u(11.0f);
            float bw = Type.width(canvas, label, Type.Face.BOLD, size) + iconSize + look.u(20.0f);
            float bx = tx + tw - bw - look.u(6.0f);
            float by = ty + look.u(6.0f);
            boolean on = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
            float hot = this.menu.hover("rw:twin:" + item.key(), on, now);
            int ink = MenuLook.mix(-1, MenuLook.ON_ACCENT, hot);
            Gfx.pushAlpha(lit);
            this.pill(canvas, look, bx, by, bw, bh, MenuLook.mix(-872415232, MenuLook.ACCENT, hot));
            PxArt.icon(canvas, "rewind", bx + look.u(8.0f), by + (bh - iconSize) / 2.0f, iconSize, true, ink);
            Type.draw(canvas, label, bx + look.u(12.0f) + iconSize, by + bh / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, ink);
            Gfx.popAlpha();
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    RewindPage.this.open(twin);
                }
            });
        }
    }

    float badge(HudCanvas canvas, MenuLook look, float x, float y, String label, int colour, String icon) {
        int ink;
        float size = look.u(10.0f);
        float h = look.u(20.0f);
        float iconW = icon == null ? 0.0f : look.u(14.0f);
        float w = Type.width(canvas, label, Type.Face.BOLD, size) + look.u(14.0f) + iconW;
        this.pill(canvas, look, x, y, w, h, colour);
        int n = ink = colour == -11756801 ? -1 : MenuLook.ON_ACCENT;
        if (icon != null) {
            PxArt.icon(canvas, icon, x + look.u(6.0f), y + (h - look.u(11.0f)) / 2.0f, look.u(11.0f), true, ink);
        }
        Type.draw(canvas, label, x + look.u(7.0f) + iconW, y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, ink);
        return w;
    }

    private void publishMoment(File file, Rewind.Clip clip, int from, int to, float pace, long millis) {
        if (file == null || !MomentPublisher.ready()) {
            return;
        }
        String server = HudHooks.sources() == null ? null : HudHooks.sources().serverAddress();
        this.say(Lang.tr("moment.publishing"), System.currentTimeMillis());
        MomentPublisher.publish(file, from, to, pace, (int)Math.max(1L, (millis + 999L) / 1000L), MomentPublisher.modeOf(server), MomentPublisher.kindOf(clip == null ? file.getName() : clip.name), new MomentPublisher.Done(){

            @Override
            public void done(MomentPublisher.Result result) {
                RewindPage.this.say(Lang.tr("moment.result." + result.name().toLowerCase(Locale.ROOT)), System.currentTimeMillis());
            }
        });
    }

    private void open(Item item) {
        if (item.replay) {
            Replays.Recorder recorder = Replays.recorder();
            if (recorder != null && recorder.inWorld()) {
                this.confirming = item;
                this.confirmFilm = false;
                return;
            }
            this.openReplay(item);
            return;
        }
        Rewind.Clip clip = item.clip;
        if (clip != null && clip.playable && clip.file != null) {
            this.editor = new Editor(clip);
            UiSounds.tab();
        } else if (clip != null && Rewind.open(clip)) {
            this.say(Lang.tr("rewind.opened"), System.currentTimeMillis());
        }
    }

    void filmIntoMontage(Item item) {
        Replays.Recorder recorder = Replays.recorder();
        if (recorder != null && recorder.inWorld()) {
            this.confirming = item;
            this.confirmFilm = true;
            return;
        }
        this.filmReplay(item);
    }

    private void filmReplay(Item item) {
        StudioView table = this.studio;
        Replays.Viewer viewer = Replays.viewer();
        if (table == null || viewer == null) {
            return;
        }
        table.project.save();
        if (table.project.file == null) {
            this.say(Lang.tr("replay.notice.broken"), System.currentTimeMillis());
            return;
        }
        MontageInbox.waitFor(table.project.file);
        if (viewer.film(item.file)) {
            UiSounds.equip();
        } else {
            MontageInbox.back();
            MontageInbox.takeReady();
            this.say(Lang.tr("replay.notice.broken"), System.currentTimeMillis());
        }
    }

    private void openReplay(Item item) {
        Replays.Viewer viewer = Replays.viewer();
        if (viewer != null && viewer.open(item.file)) {
            UiSounds.equip();
        } else {
            this.say(Lang.tr("replay.notice.broken"), System.currentTimeMillis());
        }
    }

    private void confirmLayer(HudCanvas canvas, MenuLook look, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        float ask = this.menu.motion().to("rw:confirm", this.confirming != null ? 1.0f : 0.0f, now);
        if (this.confirming != null) {
            this.confirmShown = this.confirming;
            this.shownFilm = this.confirmFilm;
        }
        if (ask < 0.01f || this.confirmShown == null) {
            return;
        }
        boolean live = this.confirming != null;
        int mark = this.hits.size();
        Gfx.pushAlpha(ask);
        Gfx.rect(canvas, x - look.u(30.0f), top - look.u(80.0f), width + look.u(60.0f), bottom - top + look.u(110.0f), -1945433075);
        canvas.push();
        canvas.translate(0.0f, (1.0f - ask) * look.u(16.0f));
        this.confirm(canvas, look, x, top, width, bottom, live ? mouseX : -100000, live ? mouseY : -100000, now);
        canvas.pop();
        Gfx.popAlpha();
        if (!live) {
            this.hits.truncate(mark);
        }
    }

    private void confirm(HudCanvas canvas, MenuLook look, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        final Item item = this.confirmShown;
        final boolean film = this.shownFilm;
        int first = this.hits.size();
        this.hits.add(-100000, -100000, 200000, 200000, new Runnable(){

            @Override
            public void run() {
                RewindPage.this.confirming = null;
            }
        });
        float w = look.u(440.0f);
        float h = look.u(178.0f);
        float px = x + (width - w) / 2.0f;
        float py = top + (bottom - top - h) / 2.0f;
        look.popup(canvas, px, py, w, h);
        float pad = look.u(24.0f);
        Type.draw(canvas, Lang.tr(film ? "rewind.film.title" : "rewind.confirm.title"), px + pad, py + pad, Type.Face.BOLD, look.u(17.0f), -1183762);
        float ly = py + pad + look.u(32.0f);
        for (String line : RewindPage.wrap(canvas, Lang.tr(film ? "rewind.film.text" : "rewind.confirm.text"), w - pad * 2.0f, look.u(12.5f), 3)) {
            Type.draw(canvas, line, px + pad, ly, Type.Face.REGULAR, look.u(12.5f), -1460801554);
            ly += look.u(18.0f);
        }
        this.hits.add(Math.round(px), Math.round(py), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
            }
        });
        float bh = look.u(40.0f);
        float by = py + h - pad - bh;
        String yes = Lang.tr(film ? "rewind.film.go" : "rewind.confirm.open");
        float yw = Type.width(canvas, yes, Type.Face.BOLD, look.u(14.0f)) + look.u(40.0f);
        float yx = px + w - pad - yw;
        boolean yesOver = Hits.over(mouseX, mouseY, Math.round(yx), Math.round(by), Math.round(yw), Math.round(bh));
        look.button(canvas, yx, by, yw, bh, yes, MenuLook.Kind.GREEN, this.menu.hover("rw:yes", yesOver, now), false, look.u(14.0f));
        this.hits.add(Math.round(yx), Math.round(by), Math.round(yw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.confirming = null;
                if (film) {
                    RewindPage.this.filmReplay(item);
                } else {
                    RewindPage.this.openReplay(item);
                }
            }
        });
        String no = Lang.tr("rewind.confirm.cancel");
        float nw = Type.width(canvas, no, Type.Face.BOLD, look.u(14.0f)) + look.u(40.0f);
        float nx = yx - look.u(10.0f) - nw;
        boolean noOver = Hits.over(mouseX, mouseY, Math.round(nx), Math.round(by), Math.round(nw), Math.round(bh));
        look.button(canvas, nx, by, nw, bh, no, MenuLook.Kind.DARK, this.menu.hover("rw:no", noOver, now), false, look.u(14.0f));
        this.hits.add(Math.round(nx), Math.round(by), Math.round(nw), Math.round(bh), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.confirming = null;
            }
        });
        this.hits.clip(first, -100000, 100000);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    PackCatalog.Picture replayCover(final File file) {
        final String key = file.getPath() + "@" + file.lastModified();
        Map<String, PackCatalog.Picture> map = this.covers;
        synchronized (map) {
            PackCatalog.Picture known = this.covers.get(key);
            if (known != null || this.coverLoading.containsKey(key)) {
                return known;
            }
            this.coverLoading.put(key, Boolean.TRUE);
        }
        this.decoder.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                PackCatalog.Picture made = null;
                try {
                    BufferedImage image;
                    byte[] jpeg = ReplayFile.thumb(file);
                    BufferedImage bufferedImage = image = jpeg == null ? null : ImageIO.read(new ByteArrayInputStream(jpeg));
                    if (image != null) {
                        made = PackCatalog.fill(image, PackCatalog.Shape.COVER.width, PackCatalog.Shape.COVER.height);
                    }
                }
                catch (Exception unreadable) {
                    made = null;
                }
                Map map = RewindPage.this.covers;
                synchronized (map) {
                    if (made != null) {
                        RewindPage.this.covers.put(key, made);
                    }
                }
            }
        });
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    PackCatalog.Picture cover(final Rewind.Clip clip) {
        if (!clip.playable || clip.file == null) {
            return null;
        }
        final String key = clip.file.getPath() + "@" + clip.sizeBytes;
        Map<String, PackCatalog.Picture> map = this.covers;
        synchronized (map) {
            PackCatalog.Picture known = this.covers.get(key);
            if (known != null || this.coverLoading.containsKey(key)) {
                return known;
            }
            this.coverLoading.put(key, Boolean.TRUE);
        }
        this.decoder.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                PackCatalog.Picture made = null;
                try {
                    BufferedImage image;
                    Mov.Info info = Mov.read(clip.file);
                    int middle = info == null ? 0 : Math.min(info.frames() - 1, info.frames() / 3);
                    byte[] jpeg = Mov.frame(clip.file, info, Math.max(0, middle));
                    BufferedImage bufferedImage = image = jpeg == null ? null : ImageIO.read(new ByteArrayInputStream(jpeg));
                    if (image != null) {
                        made = PackCatalog.fill(image, PackCatalog.Shape.COVER.width, PackCatalog.Shape.COVER.height);
                    }
                }
                catch (Exception unreadable) {
                    made = null;
                }
                Map map = RewindPage.this.covers;
                synchronized (map) {
                    if (made != null) {
                        RewindPage.this.covers.put(key, made);
                    }
                }
            }
        });
        return null;
    }

    private void topClips(HudCanvas canvas, Theme theme, MenuLook look, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        float panelW = width + look.u(6.0f);
        look.panel(canvas, x, top, panelW, bottom - top);
        float pad = look.u(28.0f);
        float ty = top + pad;
        float title = look.u(21.0f);
        Type.draw(canvas, Lang.tr("rewind.top.title"), x + pad, ty, Type.Face.BOLD, title, -1183762);
        float tw = Type.width(canvas, Lang.tr("rewind.top.title"), Type.Face.BOLD, title);
        this.badge(canvas, look, x + pad + tw + look.u(12.0f), ty + look.u(3.0f), Lang.tr("rewind.top.soon"), -15043, null);
        float ly = ty + look.u(34.0f);
        for (String line : RewindPage.wrap(canvas, Lang.tr("rewind.top.hint"), panelW - pad * 2.0f, look.u(13.0f), 2)) {
            Type.draw(canvas, line, x + pad, ly, Type.Face.REGULAR, look.u(13.0f), -1460801554);
            ly += look.u(19.0f);
        }
        float podiumTop = ly + look.u(22.0f);
        float gap = look.u(16.0f);
        float cardW = (panelW - pad * 2.0f - gap * 2.0f) / 3.0f;
        float available = bottom - pad - podiumTop - look.u(64.0f);
        float cardH = Math.min(available, cardW * 0.82f);
        int[] place = new int[]{2, 1, 3};
        int[] colours = new int[]{-3617325, -15043, -3110322};
        float[] lift = new float[]{look.u(18.0f), 0.0f, look.u(30.0f)};
        for (int i = 0; i < 3; ++i) {
            float cx = x + pad + (float)i * (cardW + gap);
            float cy = podiumTop + lift[i];
            this.podium(canvas, look, cx, cy, cardW, cardH - lift[i], place[i], colours[i], now);
        }
        String label = Lang.tr("rewind.top.open");
        float bw = Type.width(canvas, label, Type.Face.BOLD, look.u(14.0f)) + look.u(64.0f);
        float bh = look.u(44.0f);
        float bx = x + pad;
        float by = bottom - pad - bh;
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
        look.plate(canvas, bx, by, bw, bh, MenuLook.Kind.GREEN, this.menu.hover("rw:top", over, now), false);
        float liftText = look.modern ? 0.0f : look.u(1.0f);
        PxArt.icon(canvas, "ext", bx + look.u(20.0f), by + (bh - look.u(16.0f)) / 2.0f - liftText, look.u(16.0f), true, MenuLook.ON_ACCENT);
        Type.draw(canvas, label, bx + look.u(46.0f), by + (bh - look.u(14.0f) * 1.2f) / 2.0f - liftText, Type.Face.BOLD, look.u(14.0f), MenuLook.ON_ACCENT);
        if (mouseX != -100000) {
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    RewindPage.this.host.open(RewindPage.SITE);
                    RewindPage.this.say(Lang.tr("rewind.site_opened"), System.currentTimeMillis());
                }
            });
        }
        String steps = Lang.tr("rewind.top.steps");
        float sx = bx + bw + look.u(20.0f);
        float stepsSize = look.u(12.0f);
        for (String line : RewindPage.wrap(canvas, steps, x + panelW - pad - sx, stepsSize, 2)) {
            Type.draw(canvas, line, sx, by + look.u(4.0f), Type.Face.REGULAR, stepsSize, -2131890194);
            by += look.u(18.0f);
        }
    }

    private void podium(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int place, int colour, long now) {
        this.plate(canvas, look, x, y, w, h, 0.0f);
        float tx = x + look.u(8.0f);
        float ty = y + look.u(8.0f);
        float tw = w - look.u(16.0f);
        float th = Math.max(look.u(30.0f), h - look.u(64.0f));
        this.block(canvas, look, tx, ty, tw, th, -15395302);
        float shimmer = (float)(0.5 + 0.5 * Math.sin((double)now / 900.0 + (double)place));
        this.block(canvas, look, tx, ty, tw, th, Math.round(16.0f * shimmer) << 24 | colour & 0xFFFFFF);
        float icon = Math.min(look.u(48.0f), th * 0.5f);
        PxArt.icon(canvas, "trophy", tx + (tw - icon) / 2.0f, ty + (th - icon) / 2.0f, icon, true, 0xCC000000 | colour & 0xFFFFFF);
        String number = "#" + place;
        float size = look.u(13.0f);
        float nw = Type.width(canvas, number, Type.Face.BOLD, size) + look.u(14.0f);
        this.pill(canvas, look, tx + look.u(8.0f), ty + look.u(8.0f), nw, look.u(22.0f), colour);
        Type.draw(canvas, number, tx + look.u(15.0f), ty + look.u(8.0f) + look.u(11.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -15724268);
        float rowY = ty + th + look.u(12.0f);
        this.block(canvas, look, tx, rowY + look.u(4.0f), tw * 0.55f, look.u(10.0f), 0x1FFFFFFF);
        this.block(canvas, look, tx, rowY + look.u(22.0f), tw * 0.35f, look.u(8.0f), 0x14FFFFFF);
        String likes = "\u2014";
        float lw = Type.width(canvas, likes, Type.Face.BOLD, look.u(12.0f));
        Type.draw(canvas, likes, tx + tw - lw, rowY + look.u(4.0f), Type.Face.BOLD, look.u(12.0f), -1711314047);
        PxArt.icon(canvas, "heart", tx + tw - lw - look.u(18.0f), rowY + look.u(3.0f), look.u(14.0f), true, -1711314047);
    }

    void segmented(HudCanvas canvas, MenuLook look, float x, float y, float width, float h, String[] labels, int current, String key, int mouseX, int mouseY, long now, final Pick pick) {
        float each = width / (float)labels.length;
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, width, h, look.u(9.0f), -15855856);
        } else {
            Px.well(canvas, x, y, width, h, look.u(3.0f), -15855856, 0x1AFFFFFF, look.u(2.0f));
        }
        for (int i = 0; i < labels.length; ++i) {
            final int index = i;
            float sx = x + (float)i * each;
            boolean on = i == current;
            boolean over = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(y), Math.round(each), Math.round(h));
            float lit = this.menu.hover(key + ":" + i, over, now);
            float inset = look.u(3.0f);
            if (on) {
                if (look.modern) {
                    Gfx.roundRect(canvas, sx + inset, y + inset, each - inset * 2.0f, h - inset * 2.0f, look.u(7.0f), MenuLook.ACCENT);
                } else {
                    Px.bevel(canvas, sx + inset, y + inset, each - inset * 2.0f, h - inset * 2.0f, look.u(2.0f), MenuLook.ACCENT, MenuLook.ACCENT_HI, look.u(1.0f), MenuLook.ACCENT_LO, look.u(2.0f));
                }
            } else if (lit > 0.01f) {
                this.block(canvas, look, sx + inset, y + inset, each - inset * 2.0f, h - inset * 2.0f, Math.round(20.0f * lit) << 24 | 0xFFFFFF);
            }
            float size = look.u(12.0f);
            Type.draw(canvas, labels[i], sx + (each - Type.width(canvas, labels[i], Type.Face.BOLD, size)) / 2.0f, y + (h - size * 1.2f) / 2.0f - (on && !look.modern ? look.u(1.0f) : 0.0f), Type.Face.BOLD, size, on ? MenuLook.ON_ACCENT : MenuLook.mix(-1460801554, -1183762, lit));
            this.hits.add(Math.round(sx), Math.round(y), Math.round(each), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    pick.pick(index);
                }
            });
        }
    }

    static String speedLabel(int index) {
        float value = ClipEdit.SPEEDS[index];
        return (value == (float)Math.round(value) ? String.valueOf(Math.round(value)) : String.valueOf(value).replace('.', ',')) + "\u00d7";
    }

    private void work(Runnable task) {
        Thread thread = new Thread(task, "millida-rewind-edit");
        thread.setDaemon(true);
        thread.start();
    }

    private void projectGrid(HudCanvas canvas, Theme theme, MenuLook look, float x, float top, float width, float bottom, List<Rewind.Clip> clips, int mouseX, int mouseY, long now) {
        int columns = 3;
        float gap = look.u(14.0f);
        float w = (width - gap * (float)(columns - 1)) / (float)columns;
        float thumbH = (w - look.u(12.0f)) * 9.0f / 16.0f;
        float h = thumbH + look.u(62.0f);
        int count = this.projects.size() + 1;
        int rows = (count + columns - 1) / columns;
        int content = Math.round((float)rows * h + (float)(rows - 1) * gap + look.u(6.0f));
        int visible = Math.round(bottom - top);
        this.scrollMax = Math.max(0, content - visible);
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(Math.round(x - look.u(4.0f)), Math.round(top - look.u(4.0f)), Math.round(x + width + look.u(14.0f)), Math.round(bottom));
        int first = this.hits.size();
        boolean live = (float)mouseY >= top && (float)mouseY < bottom;
        for (int i = 0; i < count; ++i) {
            int my;
            float cx = x + (float)(i % columns) * (w + gap);
            float cy = top - (float)this.scroll + (float)(i / columns) * (h + gap);
            if (cy + h < top - look.u(4.0f) || cy > bottom) continue;
            int mx = live ? mouseX : -100000;
            int n = my = live ? mouseY : -100000;
            if (i == 0) {
                this.newProjectCard(canvas, look, cx, cy, w, h, thumbH, clips, mx, my, now);
                continue;
            }
            this.projectCard(canvas, look, this.projects.get(i - 1), cx, cy, w, h, thumbH, mx, my, now);
        }
        this.hits.clip(first, Math.round(top - look.u(4.0f)), Math.round(bottom));
        canvas.unclip();
        this.scrollbar(canvas, theme, Math.round(x + width + look.u(6.0f)), Math.round(top), visible, content);
    }

    private void newProjectCard(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, float thumbH, List<Rewind.Clip> clips, int mouseX, int mouseY, long now) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("rw:newproj", over, now);
        this.plate(canvas, look, x, y, w, h, lit);
        float tx = x + look.u(6.0f);
        float ty = y + look.u(6.0f);
        float tw = w - look.u(12.0f);
        this.block(canvas, look, tx, ty, tw, thumbH, Math.round(34.0f + 24.0f * lit) << 24 | 0x5EC64D);
        float icon = look.u(34.0f);
        PxArt.icon(canvas, "plus", tx + (tw - icon) / 2.0f, ty + (thumbH - icon) / 2.0f, icon, true, MenuLook.ACCENT);
        Type.draw(canvas, Lang.tr("rewind.project.new"), tx + look.u(2.0f), ty + thumbH + look.u(9.0f), Type.Face.BOLD, look.u(13.5f), -1183762);
        Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("rewind.project.new_hint"), tw, look.u(11.5f)), tx + look.u(2.0f), ty + thumbH + look.u(30.0f), Type.Face.REGULAR, look.u(11.5f), -2131890194);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.creating = new Project(Lang.tr("rewind.project.default", RewindPage.this.projects.size() + 1));
                RewindPage.this.creatingName.setLength(0);
                RewindPage.this.creatingName.append(RewindPage.this.creating.name);
                RewindPage.this.naming = false;
            }
        });
    }

    private void projectCard(HudCanvas canvas, MenuLook look, final Project project, float x, float y, float w, float h, float thumbH, int mouseX, int mouseY, long now) {
        PackCatalog.Picture cover;
        String key = project.file == null ? project.name : project.file.getPath();
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("rw:proj:" + key, over, now);
        this.plate(canvas, look, x, y, w, h, lit);
        float tx = x + look.u(6.0f);
        float ty = y + look.u(6.0f);
        float tw = w - look.u(12.0f);
        float radius = look.modern ? look.u(10.0f) : look.u(3.0f);
        PackCatalog.Picture picture = cover = project.pieces.isEmpty() ? null : this.frameThumb(project.pieces.get((int)0).file, project.pieces.get((int)0).from);
        if (cover == null || !this.draw(canvas, look, this.thumbs, "proj:" + key, cover, tx, ty, tw, thumbH, radius)) {
            this.block(canvas, look, tx, ty, tw, thumbH, -14934751);
        }
        String time = RewindPage.clock(project.duration());
        float size = look.u(10.5f);
        float bw = Type.width(canvas, time, Type.Face.BOLD, size) + look.u(12.0f);
        float bh = look.u(20.0f);
        this.pill(canvas, look, tx + tw - look.u(8.0f) - bw, ty + thumbH - look.u(8.0f) - bh, bw, bh, -872415232);
        Type.draw(canvas, time, tx + tw - look.u(8.0f) - bw + look.u(6.0f), ty + thumbH - look.u(8.0f) - bh / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1);
        Type.draw(canvas, HudMenu.fitBold(canvas, project.name, tw - look.u(4.0f), look.u(13.5f)), tx + look.u(2.0f), ty + thumbH + look.u(9.0f), Type.Face.BOLD, look.u(13.5f), -1183762);
        Type.draw(canvas, Lang.tr("rewind.project.pieces", project.pieces.size()), tx + look.u(2.0f), ty + thumbH + look.u(30.0f), Type.Face.REGULAR, look.u(11.5f), -2131890194);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                RewindPage.this.openStudio(project, false);
            }
        });
    }

    void openStudio(Project project, boolean pick) {
        this.studio = new StudioView(this, project);
        if (pick || project.pieces.isEmpty()) {
            this.studio.tab = 1;
        }
        UiSounds.tab();
    }

    void closeStudio() {
        StudioView open = this.studio;
        this.studio = null;
        if (open != null) {
            open.close();
        }
        this.projectsAt = 0L;
    }

    @Override
    boolean immersive() {
        return this.studio != null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    PackCatalog.Picture frameThumb(final File file, final int index) {
        final String key = file.getPath() + "#" + index + "@" + file.length();
        Map<String, PackCatalog.Picture> map = this.covers;
        synchronized (map) {
            PackCatalog.Picture known = this.covers.get(key);
            if (known != null || this.coverLoading.containsKey(key)) {
                return known;
            }
            this.coverLoading.put(key, Boolean.TRUE);
        }
        this.decoder.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                PackCatalog.Picture made = null;
                try {
                    BufferedImage image;
                    Mov.Info info = Project.info(file);
                    byte[] jpeg = Mov.frame(file, info, Math.max(0, Math.min(info.frames() - 1, index)));
                    BufferedImage bufferedImage = image = jpeg == null ? null : ImageIO.read(new ByteArrayInputStream(jpeg));
                    if (image != null) {
                        made = PackCatalog.fill(image, PackCatalog.Shape.COVER.width, PackCatalog.Shape.COVER.height);
                    }
                }
                catch (Exception unreadable) {
                    made = null;
                }
                Map map = RewindPage.this.covers;
                synchronized (map) {
                    if (made != null) {
                        RewindPage.this.covers.put(key, made);
                    }
                }
            }
        });
        return null;
    }

    static int speedIndex(float speed) {
        float[] speeds = ClipEdit.SPEEDS;
        for (int i = 0; i < speeds.length; ++i) {
            if (!(Math.abs(speeds[i] - speed) < 0.01f)) continue;
            return i;
        }
        return 1;
    }

    void plate(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, float lit) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, look.u(14.0f), MenuLook.mix(-15066339, -14671580, lit));
            Gfx.outline(canvas, x, y, w, h, look.u(14.0f), RewindPage.hairline(canvas, look), MenuLook.mix(0xFFFFFFF, 0x24FFFFFF, lit));
            return;
        }
        int fill = Px.blend(-15000545, Math.round(20.0f * lit) << 24 | 0xFFFFFF);
        Px.framed(canvas, x, y, w, h, look.u(5.0f), MenuLook.mix(-13947599, -11907756, lit), look.u(2.0f), look.u(4.0f), fill, 0xFFFFFFF, look.u(2.0f), 0x59000000, look.u(4.0f));
    }

    void block(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int argb) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, Math.min(h / 2.0f, look.u(10.0f)), argb);
        } else {
            Gfx.notch(canvas, x, y, w, h, Math.min(h / 3.0f, look.u(3.0f)), argb);
        }
    }

    void pill(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int fill) {
        if (look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, Math.min(h / 2.0f, look.u(7.0f)), fill);
        } else {
            Gfx.notch(canvas, x, y, w, h, look.u(2.0f), fill);
        }
    }

    void dot(HudCanvas canvas, MenuLook look, float cx, float cy, float r, int colour) {
        if (look.modern) {
            Gfx.circle(canvas, cx, cy, r, colour);
            return;
        }
        Gfx.notch(canvas, cx - r, cy - r, r * 2.0f, r * 2.0f, Math.max(look.u(1.0f), r * 0.42f), colour);
    }

    void playButton(HudCanvas canvas, MenuLook look, float cx, float cy, float r, float alpha, boolean playable) {
        Gfx.pushAlpha(alpha);
        if (look.modern) {
            Gfx.circle(canvas, cx, cy, r, -1291845632);
        } else {
            Px.framed(canvas, cx - r, cy - r, r * 2.0f, r * 2.0f, r * 0.4f, -872415232, look.u(2.0f), r * 0.32f, -1725947611, 0x26FFFFFF, look.u(2.0f), 0x40000000, look.u(3.0f));
        }
        float icon = r * 1.05f;
        PxArt.icon(canvas, playable ? "play" : "ext", cx - icon / 2.0f + (playable ? r * 0.08f : 0.0f), cy - icon / 2.0f, icon, true, -1);
        Gfx.popAlpha();
    }

    boolean draw(HudCanvas canvas, MenuLook look, PackBrowser.Slots slots, String key, PackCatalog.Picture picture, float x, float y, float w, float h, float radius) {
        Object texture = slots.texture(canvas, key, picture, this.frame, look.modern, Math.round(radius / Math.max(1.0f, w) * (float)picture.width));
        if (texture == null) {
            return false;
        }
        int scale = Math.max(1, canvas.guiScale());
        canvas.push();
        canvas.scale(1.0f / (float)scale);
        boolean drawn = canvas.image(texture, Math.round(x * (float)scale), Math.round(y * (float)scale), Math.round(w * (float)scale), Math.round(h * (float)scale), Gfx.fade(-1));
        canvas.pop();
        return drawn;
    }

    static float hairline(HudCanvas canvas, MenuLook look) {
        return Math.max(look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale()));
    }

    static String seconds(int value) {
        int known = value <= 0 ? 30 : value;
        return known < 60 ? Lang.tr("rewind.seconds", known) : Lang.tr("rewind.minutes", known / 60);
    }

    static String clock(long millis) {
        long seconds = Math.round((double)millis / 1000.0);
        return seconds / 60L + ":" + (seconds % 60L < 10L ? "0" : "") + seconds % 60L;
    }

    static String size(long bytes) {
        double mb = (double)bytes / 1048576.0;
        return Lang.tr("rewind.mb", mb >= 10.0 ? String.valueOf(Math.round(mb)) : String.format(Locale.ROOT, "%.1f", mb));
    }

    static int kind(Item item) {
        if (item.replay) {
            return 3;
        }
        if (item.file != null && item.file.getName().contains("(\u043c\u043e\u043d\u0442\u0430\u0436")) {
            return 2;
        }
        if (item.twin != null) {
            return item.full ? 1 : 0;
        }
        return 4;
    }

    static String ago(long epochSeconds) {
        long seconds = System.currentTimeMillis() / 1000L - epochSeconds;
        if (epochSeconds <= 0L || seconds < 0L) {
            return RewindPage.when(epochSeconds);
        }
        if (seconds < 60L) {
            return Lang.tr("rewind.ago.now");
        }
        if (seconds < 3600L) {
            return Lang.tr("rewind.ago.minutes", seconds / 60L);
        }
        if (seconds < 21600L) {
            return Lang.tr("rewind.ago.hours", seconds / 3600L);
        }
        return RewindPage.when(epochSeconds);
    }

    static String when(long epochSeconds) {
        if (epochSeconds <= 0L) {
            return "\u2014";
        }
        Date date = new Date(epochSeconds * 1000L);
        String time = new SimpleDateFormat("HH:mm", Locale.ROOT).format(date);
        Calendar then = Calendar.getInstance();
        then.setTime(date);
        Calendar day = Calendar.getInstance();
        if (RewindPage.sameDay(then, day)) {
            return Lang.tr("rewind.today", time);
        }
        day.add(6, -1);
        if (RewindPage.sameDay(then, day)) {
            return Lang.tr("rewind.yesterday", time);
        }
        return new SimpleDateFormat("dd.MM", Locale.ROOT).format(date) + ", " + time;
    }

    private static boolean sameDay(Calendar a, Calendar b) {
        return a.get(1) == b.get(1) && a.get(6) == b.get(6);
    }

    static String[] wrap(HudCanvas canvas, String text, float width, float size, int max) {
        ArrayList<String> out = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String tried;
            String string = tried = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && Type.width(canvas, tried, Type.Face.REGULAR, size) > width) {
                out.add(line.toString());
                line.setLength(0);
                line.append(word);
                if (out.size() != max) continue;
                break;
            }
            line.setLength(0);
            line.append(tried);
        }
        if (out.size() < max && line.length() > 0) {
            out.add(line.toString());
        }
        return out.toArray(new String[0]);
    }

    @Override
    boolean click(int x, int y, int button) {
        StudioView table = this.studio;
        if (table != null) {
            return table.press(x, y);
        }
        Editor current = this.editor;
        if (current == null) {
            return false;
        }
        if (current.renaming) {
            current.finishRename(true);
        }
        return current.press(x, y);
    }

    @Override
    boolean drag(int x, int y) {
        StudioView table = this.studio;
        if (table != null) {
            return table.move(x, y);
        }
        Editor current = this.editor;
        return current != null && current.move(x);
    }

    @Override
    void release() {
        StudioView table = this.studio;
        if (table != null) {
            table.release();
            return;
        }
        Editor current = this.editor;
        if (current != null) {
            current.release();
        }
    }

    @Override
    boolean typing() {
        if (this.creating != null) {
            return this.naming;
        }
        StudioView table = this.studio;
        if (table != null) {
            return table.typing();
        }
        Editor current = this.editor;
        return current != null && current.renaming;
    }

    @Override
    boolean type(char character) {
        if (this.creating != null) {
            if (this.naming && character >= ' ' && this.creatingName.length() < 40 && "/\\:*?\"<>|".indexOf(character) < 0) {
                this.creatingName.append(character);
            }
            return this.naming;
        }
        StudioView table = this.studio;
        if (table != null) {
            return table.type(character);
        }
        Editor current = this.editor;
        if (current == null || !current.renaming) {
            return false;
        }
        if (character >= ' ' && current.name.length() < 40 && "/\\:*?\"<>|".indexOf(character) < 0) {
            current.name.append(character);
        }
        return true;
    }

    @Override
    boolean backspace() {
        if (this.creating != null) {
            if (this.naming && this.creatingName.length() > 0) {
                this.creatingName.setLength(this.creatingName.length() - 1);
            }
            return this.naming;
        }
        StudioView table = this.studio;
        if (table != null) {
            return table.backspace();
        }
        Editor current = this.editor;
        if (current == null || !current.renaming) {
            return false;
        }
        if (current.name.length() > 0) {
            current.name.setLength(current.name.length() - 1);
        }
        return true;
    }

    @Override
    boolean key(int code, boolean enter) {
        if (this.creating != null) {
            if (enter) {
                if (this.naming) {
                    this.naming = false;
                } else {
                    this.create();
                }
            }
            return true;
        }
        StudioView table = this.studio;
        if (table != null) {
            return table.key(code, enter);
        }
        Editor current = this.editor;
        if (current == null) {
            return false;
        }
        if (current.renaming) {
            if (enter) {
                current.finishRename(true);
            }
            return true;
        }
        if (code == 32 || code == 57) {
            current.togglePlay();
            return true;
        }
        if (code == 263 || code == 203) {
            current.step(-1);
            return true;
        }
        if (code == 262 || code == 205) {
            current.step(1);
            return true;
        }
        return false;
    }

    @Override
    boolean back() {
        if (this.creating != null) {
            if (this.naming) {
                this.naming = false;
            } else {
                this.creating = null;
            }
            return true;
        }
        StudioView table = this.studio;
        if (table != null) {
            return table.back();
        }
        Editor current = this.editor;
        if (current == null) {
            return false;
        }
        if (current.renaming) {
            current.finishRename(false);
            return true;
        }
        current.close();
        return true;
    }

    @Override
    void left() {
        this.closeStudio();
        Editor current = this.editor;
        if (current != null) {
            current.close();
        }
    }

    @Override
    boolean scroll(int x, int y, double amount) {
        StudioView table = this.studio;
        return table != null && table.scroll(x, y, amount);
    }

    @Override
    int wheelStep(int x, int y) {
        StudioView table = this.studio;
        return table != null ? table.wheelStep(x, y) : -1;
    }

    @Override
    void entered() {
        Project project;
        super.entered();
        Rewind.refreshClips(true);
        File back = MontageInbox.takeReady();
        Project project2 = project = back == null ? null : Project.load(back);
        if (project != null) {
            this.tab = 1;
            this.editor = null;
            this.openStudio(project, false);
            if (!project.pieces.isEmpty()) {
                this.studio.selectedPiece = project.pieces.size() - 1;
                this.studio.playhead = project.start(this.studio.selectedPiece);
            }
        }
    }

    @Override
    String memory() {
        return this.tab == 2 ? "top" : (this.tab == 1 ? "projects" : "mine");
    }

    @Override
    void recall(String value) {
        this.tab = "top".equals(value) ? 2 : ("projects".equals(value) ? 1 : 0);
    }

    private final class Editor {
        static final int STRIP = 12;
        static final int GRAB_NONE = 0;
        static final int GRAB_IN = 1;
        static final int GRAB_OUT = 2;
        static final int GRAB_HEAD = 3;
        Rewind.Clip clip;
        File file;
        volatile Mov.Info info;
        volatile PackCatalog.Picture picture;
        volatile int shownIndex = -1;
        volatile boolean playing = true;
        volatile int target;
        volatile boolean closed;
        volatile boolean busy;
        final PackCatalog.Picture[] strip = new PackCatalog.Picture[12];
        final PackBrowser.Slots stripSlots = new PackBrowser.Slots(PackCatalog.Shape.COVER, 12);
        int in;
        int out = -1;
        int speed = 1;
        int grab;
        boolean trimmed;
        boolean renaming;
        final StringBuilder name = new StringBuilder();
        long deletingAt;
        long frameStarted;
        String key = "";
        float stripX;
        float stripY;
        float stripW;
        float stripH;
        final Speaker speaker = new Speaker();
        int heardTarget = -1;
        String heardShape = "";

        Editor(Rewind.Clip clip) {
            this.clip = clip;
            this.file = clip.file;
            Thread thread = new Thread(new Runnable(){

                @Override
                public void run() {
                    Editor.this.loop();
                }
            }, "millida-rewind-editor");
            thread.setDaemon(true);
            thread.start();
        }

        private void loop() {
            Mov.Info read = Mov.read(this.file);
            if (read == null || !read.playable()) {
                return;
            }
            this.out = read.frames() - 1;
            this.info = read;
            this.fillStrip(read);
            int decoded = -1;
            while (!this.closed) {
                int want = this.target;
                if (want != decoded) {
                    try {
                        BufferedImage image;
                        byte[] jpeg = Mov.frame(this.file, read, want);
                        BufferedImage bufferedImage = image = jpeg == null ? null : ImageIO.read(new ByteArrayInputStream(jpeg));
                        if (image != null) {
                            this.picture = PackCatalog.fill(image, PackCatalog.Shape.LARGE.width, PackCatalog.Shape.LARGE.height);
                            this.shownIndex = want;
                        }
                    }
                    catch (Exception unreadable) {
                        return;
                    }
                    decoded = want;
                }
                try {
                    Thread.sleep(4L);
                }
                catch (InterruptedException stop) {
                    return;
                }
            }
        }

        private void fillStrip(final Mov.Info read) {
            final File source = this.file;
            RewindPage.this.decoder.execute(new Runnable(){

                @Override
                public void run() {
                    for (int i = 0; i < 12 && !Editor.this.closed; ++i) {
                        int index = Math.round((float)(i * (read.frames() - 1)) / 11.0f);
                        try {
                            BufferedImage image;
                            byte[] jpeg = Mov.frame(source, read, index);
                            BufferedImage bufferedImage = image = jpeg == null ? null : ImageIO.read(new ByteArrayInputStream(jpeg));
                            if (image == null) continue;
                            Editor.this.strip[i] = PackCatalog.fill(Editor.this.squeeze(image), PackCatalog.Shape.COVER.width, PackCatalog.Shape.COVER.height);
                            continue;
                        }
                        catch (Exception unreadable) {
                            return;
                        }
                    }
                }
            });
        }

        private BufferedImage squeeze(BufferedImage image) {
            int w = image.getWidth();
            int h = image.getHeight();
            int cw = Math.min(w, Math.round((float)h * 4.0f / 3.0f));
            BufferedImage crop = image.getSubimage((w - cw) / 2, 0, cw, h);
            BufferedImage out = new BufferedImage(PackCatalog.Shape.COVER.width, PackCatalog.Shape.COVER.height, 1);
            Graphics2D g = out.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(crop, 0, 0, out.getWidth(), out.getHeight(), null);
            g.dispose();
            return out;
        }

        float pace() {
            return ClipEdit.SPEEDS[this.speed];
        }

        void advance(long now) {
            int index;
            Mov.Info known = this.info;
            if (known == null || !this.playing || this.grab != 0) {
                this.frameStarted = now;
                if (this.speaker.playing()) {
                    this.speaker.stop();
                }
                this.heardTarget = -1;
                return;
            }
            String shape = this.in + ":" + this.out + ":" + this.speed;
            if (!this.speaker.playing() || this.target != this.heardTarget || !shape.equals(this.heardShape)) {
                Project single = new Project("");
                Project.Piece piece = new Project.Piece(this.file, this.in, Math.max(this.in + 1, this.out));
                piece.speed = this.pace();
                single.pieces.add(piece);
                this.speaker.play(new ProjectSound(single), (float)(this.millisAt(this.target) - this.millisAt(this.in)) / this.pace());
                this.heardShape = shape;
            }
            double heard = this.speaker.position() * (double)this.pace();
            long from = this.millisAt(this.in);
            long sum = from;
            for (index = this.in; index < this.out && (double)(sum + (long)known.frameMillis(index)) <= (double)from + heard; ++index) {
                sum += (long)known.frameMillis(index);
            }
            if ((double)from + heard >= (double)(this.millisAt(this.out) + (long)known.frameMillis(this.out))) {
                index = this.in;
                this.heardTarget = -1;
                this.target = this.in;
                return;
            }
            this.target = index;
            this.heardTarget = index;
            this.frameStarted = now;
        }

        long millisAt(int index) {
            Mov.Info known = this.info;
            if (known == null) {
                return 0L;
            }
            long at = 0L;
            for (int i = 0; i < index && i < known.frames(); ++i) {
                at += (long)known.frameMillis(i);
            }
            return at;
        }

        void render(HudCanvas canvas, MenuLook look, float x, float headerY, float width, float bottom, int mouseX, int mouseY, long now) {
            this.advance(now);
            this.header(canvas, look, x, headerY, width, mouseX, mouseY, now);
            float top = headerY + look.u(54.0f);
            float toolH = look.u(60.0f);
            float timelineH = look.u(112.0f);
            float gap = look.u(12.0f);
            float areaH = bottom - top - timelineH - toolH - gap * 2.0f;
            float vw = Math.min(width, areaH * 16.0f / 9.0f);
            float vh = vw * 9.0f / 16.0f;
            float vx = x + (width - vw) / 2.0f;
            this.preview(canvas, look, vx, top, vw, vh, mouseX, mouseY, now);
            float ty = top + vh + gap;
            this.timeline(canvas, look, x, ty, width + look.u(6.0f), timelineH, mouseX, mouseY, now);
            this.toolbar(canvas, look, x, ty + timelineH + gap, width + look.u(6.0f), toolH, mouseX, mouseY, now);
        }

        private void header(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
            float bw = look.u(46.0f);
            float bh = look.u(38.0f);
            boolean backOver = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(bw), Math.round(bh));
            look.iconButton(canvas, x, y, bw, bh, "arrow-l", RewindPage.this.menu.hover("rw:eback", backOver, now), false);
            RewindPage.this.hits.add(Math.round(x), Math.round(y), Math.round(bw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    Editor.this.close();
                }
            });
            float right = x + width;
            float extW = RewindPage.this.headerButton(canvas, look, right, y, Lang.tr("rewind.player.external"), "ext", mouseX, mouseY, now, "eext", new Runnable(){

                @Override
                public void run() {
                    if (Rewind.open(Editor.this.clip)) {
                        RewindPage.this.say(Lang.tr("rewind.opened"), System.currentTimeMillis());
                    }
                }
            });
            float studioW = RewindPage.this.headerButton(canvas, look, right - extW - look.u(8.0f), y, Lang.tr("rewind.edit.to_studio"), "cut", mouseX, mouseY, now, "estudio", new Runnable(){

                @Override
                public void run() {
                    Mov.Info known = Editor.this.info;
                    if (known == null) {
                        return;
                    }
                    Project project = new Project(Editor.this.file.getName().replaceAll("(?i)\\.(mp4|mov)$", ""));
                    project.pieces.add(new Project.Piece(Editor.this.file, Editor.this.in, Math.max(Editor.this.in + 1, Editor.this.out)));
                    Editor.this.close();
                    RewindPage.this.openStudio(project, false);
                    RewindPage.this.studio.changed();
                }
            });
            float publishW = RewindPage.this.headerButton(canvas, look, right - extW - studioW - look.u(16.0f), y, Lang.tr("moment.publish"), "upload", mouseX, mouseY, now, "epublish", new Runnable(){

                @Override
                public void run() {
                    Mov.Info known = Editor.this.info;
                    if (known == null) {
                        return;
                    }
                    boolean whole = Editor.this.pace() == 1.0f && Editor.this.in <= 0 && Editor.this.out >= known.frames() - 1;
                    long millis = whole ? known.durationMillis : (long)Math.round((float)(Editor.this.millisAt(Editor.this.out + 1) - Editor.this.millisAt(Editor.this.in)) / Editor.this.pace());
                    RewindPage.this.publishMoment(Editor.this.file, Editor.this.clip, whole ? -1 : Editor.this.in, Editor.this.out, Editor.this.pace(), millis);
                }
            });
            float nx = x + bw + look.u(14.0f);
            float nw = right - extW - studioW - publishW - look.u(36.0f) - nx;
            if (this.renaming) {
                look.field(canvas, nx, y, Math.min(nw, look.u(420.0f)), bh, this.name.toString(), Lang.tr("rewind.edit.rename_hint"), true, now);
                return;
            }
            String title = this.file.getName().replaceAll("(?i)\\.(mp4|mov)$", "");
            float size = look.u(15.0f);
            String shown = HudMenu.fitBold(canvas, title, nw - look.u(30.0f), size);
            float tw = Type.width(canvas, shown, Type.Face.BOLD, size);
            boolean over = Hits.over(mouseX, mouseY, Math.round(nx), Math.round(y), Math.round(tw + look.u(30.0f)), Math.round(bh));
            Type.draw(canvas, shown, nx, y + look.u(1.0f), Type.Face.BOLD, size, -1183762);
            float lit = RewindPage.this.menu.hover("rw:ename", over, now);
            Gfx.pushAlpha(0.35f + 0.65f * lit);
            PxArt.icon(canvas, look.modern ? "mo-pencil" : "edit", nx + tw + look.u(10.0f), y + look.u(2.0f), look.u(14.0f), look.modern, -1460801554);
            Gfx.popAlpha();
            Type.draw(canvas, RewindPage.when(this.clip.createdAt) + " \u00b7 " + RewindPage.size(this.file.length()), nx, y + look.u(22.0f), Type.Face.REGULAR, look.u(11.5f), -2131890194);
            RewindPage.this.hits.add(Math.round(nx), Math.round(y), Math.round(tw + look.u(30.0f)), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    Editor.this.renaming = true;
                    Editor.this.name.setLength(0);
                    Editor.this.name.append(Editor.this.file.getName().replaceAll("(?i)\\.(mp4|mov)$", ""));
                }
            });
        }

        private void preview(HudCanvas canvas, MenuLook look, float vx, float vy, float vw, float vh, int mouseX, int mouseY, long now) {
            float size;
            String text;
            float radius = look.modern ? look.u(14.0f) : look.u(4.0f);
            PackCatalog.Picture shown = this.picture;
            if (shown != null) {
                if (this.shownIndex >= 0) {
                    this.key = this.file.getPath() + "#" + this.shownIndex;
                }
                RewindPage.this.draw(canvas, look, RewindPage.this.frames, this.key, shown, vx, vy, vw, vh, radius);
            } else {
                RewindPage.this.block(canvas, look, vx, vy, vw, vh, -15724268);
            }
            boolean overVideo = Hits.over(mouseX, mouseY, Math.round(vx), Math.round(vy), Math.round(vw), Math.round(vh));
            float bigPlay = RewindPage.this.menu.motion().to("rw:bigplay", this.playing ? 0.0f : 1.0f, now);
            if (bigPlay > 0.01f) {
                RewindPage.this.playButton(canvas, look, vx + vw / 2.0f, vy + vh / 2.0f, look.u(34.0f), bigPlay * (overVideo ? 1.0f : 0.85f), true);
            }
            if (this.speed != 1) {
                text = RewindPage.speedLabel(this.speed);
                size = look.u(12.0f);
                float pw = Type.width(canvas, text, Type.Face.BOLD, size) + look.u(16.0f);
                RewindPage.this.pill(canvas, look, vx + look.u(12.0f), vy + look.u(12.0f), pw, look.u(24.0f), -872415232);
                Type.draw(canvas, text, vx + look.u(20.0f), vy + look.u(12.0f) + look.u(12.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1);
            }
            if (this.busy) {
                RewindPage.this.block(canvas, look, vx, vy, vw, vh, -1946157056);
                text = Lang.tr("rewind.edit.saving");
                size = look.u(16.0f);
                float tw = Type.width(canvas, text, Type.Face.BOLD, size);
                Type.draw(canvas, text, vx + (vw - tw) / 2.0f, vy + vh / 2.0f - size * 0.6f, Type.Face.BOLD, size, -1183762);
            }
            RewindPage.this.hits.add(Math.round(vx), Math.round(vy), Math.round(vw), Math.round(vh), new Runnable(){

                @Override
                public void run() {
                    Editor.this.togglePlay();
                }
            });
        }

        private void timeline(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
            look.panel(canvas, x, y, w, h);
            Mov.Info known = this.info;
            int count = known == null ? 1 : Math.max(1, known.frames());
            int last = Math.max(0, count - 1);
            if (this.out < 0) {
                this.out = last;
            }
            float pad = look.u(16.0f);
            float edge = look.u(12.0f);
            this.stripX = x + pad + edge;
            this.stripW = w - (pad + edge) * 2.0f;
            this.stripY = y + look.u(40.0f);
            this.stripH = Math.min(look.u(48.0f), this.stripW / 12.0f * 0.75f);
            long total = known == null ? 0L : known.durationMillis;
            long piece = this.millisAt(this.out + 1) - this.millisAt(this.in);
            String caption = this.trimmed ? Lang.tr("rewind.edit.piece", RewindPage.clock(Math.round((float)piece / this.pace())), RewindPage.clock(total)) : Lang.tr("rewind.edit.hint");
            Type.draw(canvas, caption, x + pad, y + look.u(12.0f), Type.Face.BOLD, look.u(12.0f), this.trimmed ? -1183762 : -1460801554);
            String now2 = RewindPage.clock(Math.round((float)(this.millisAt(this.target) - this.millisAt(this.in)) / this.pace())) + " / " + RewindPage.clock(Math.round((float)piece / this.pace()));
            float nw = Type.width(canvas, now2, Type.Face.BOLD, look.u(12.0f));
            Type.draw(canvas, now2, x + w - pad - nw, y + look.u(12.0f), Type.Face.BOLD, look.u(12.0f), -1460801554);
            float cell = this.stripW / 12.0f;
            float radius = look.modern ? look.u(8.0f) : look.u(2.0f);
            RewindPage.this.block(canvas, look, this.stripX, this.stripY, this.stripW, this.stripH, -15855856);
            for (int i = 0; i < 12; ++i) {
                Object texture;
                PackCatalog.Picture frame = this.strip[i];
                if (frame == null || (texture = this.stripSlots.texture(canvas, this.file.getPath() + "~" + i, frame, RewindPage.this.frame, false, 0)) == null) continue;
                int scale = Math.max(1, canvas.guiScale());
                float sx = this.stripX + (float)i * cell;
                canvas.push();
                canvas.scale(1.0f / (float)scale);
                canvas.image(texture, Math.round(sx * (float)scale), Math.round(this.stripY * (float)scale), Math.round((sx + cell) * (float)scale) - Math.round(sx * (float)scale), Math.round(this.stripH * (float)scale), Gfx.fade(-1));
                canvas.pop();
            }
            float inX = this.xOf(this.in, last);
            float outX = this.xOf(this.out + 1, last + 1);
            if (inX > this.stripX) {
                Gfx.rect(canvas, this.stripX, this.stripY, inX - this.stripX, this.stripH, -1207959552);
            }
            if (outX < this.stripX + this.stripW) {
                Gfx.rect(canvas, outX, this.stripY, this.stripX + this.stripW - outX, this.stripH, -1207959552);
            }
            int green = MenuLook.ACCENT;
            float line = look.u(3.0f);
            Gfx.rect(canvas, inX, this.stripY - line, outX - inX, line, green);
            Gfx.rect(canvas, inX, this.stripY + this.stripH, outX - inX, line, green);
            this.handle(canvas, look, inX - edge, this.stripY - line, edge, this.stripH + line * 2.0f, true, this.grab == 1 || this.near(mouseX, mouseY, inX), radius);
            this.handle(canvas, look, outX, this.stripY - line, edge, this.stripH + line * 2.0f, false, this.grab == 2 || this.near(mouseX, mouseY, outX), radius);
            float headX = this.xOf(this.target, last);
            Gfx.rect(canvas, headX - look.u(1.0f), this.stripY - look.u(8.0f), look.u(2.0f), this.stripH + look.u(16.0f), -1);
            RewindPage.this.dot(canvas, look, headX, this.stripY - look.u(8.0f), look.u(5.0f), -1);
            float labelY = this.stripY + this.stripH + look.u(8.0f);
            String start = RewindPage.clock(this.millisAt(this.in));
            String end = RewindPage.clock(this.millisAt(this.out + 1));
            float size = look.u(11.0f);
            Type.draw(canvas, start, Math.max(x + pad, inX - Type.width(canvas, start, Type.Face.BOLD, size) / 2.0f), labelY, Type.Face.BOLD, size, MenuLook.ACCENT);
            float ew = Type.width(canvas, end, Type.Face.BOLD, size);
            Type.draw(canvas, end, Math.min(x + w - pad - ew, outX - ew / 2.0f), labelY, Type.Face.BOLD, size, MenuLook.ACCENT);
        }

        private boolean near(int mouseX, int mouseY, float handleX) {
            return (float)mouseY >= this.stripY - this.look().u(10.0f) && (float)mouseY <= this.stripY + this.stripH + this.look().u(10.0f) && Math.abs((float)mouseX - handleX) <= this.look().u(14.0f);
        }

        private MenuLook look() {
            return RewindPage.this.menu.look();
        }

        private void handle(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, boolean left, boolean active, float radius) {
            int fill;
            int n = fill = active ? -8658070 : MenuLook.ACCENT;
            if (look.modern) {
                Gfx.roundRect(canvas, x, y, w, h, look.u(4.0f), fill);
            } else {
                Gfx.notch(canvas, x, y, w, h, look.u(2.0f), fill);
            }
            float gx = x + w / 2.0f - look.u(2.5f);
            float gy = y + h / 2.0f - look.u(8.0f);
            Gfx.rect(canvas, gx, gy, look.u(1.5f), look.u(16.0f), -1727651840);
            Gfx.rect(canvas, gx + look.u(3.5f), gy, look.u(1.5f), look.u(16.0f), -1727651840);
        }

        private float xOf(int index, int last) {
            return this.stripX + this.stripW * (last <= 0 ? 0.0f : (float)Math.max(0, Math.min(last, index)) / (float)last);
        }

        private int frameAt(int mouseX) {
            Mov.Info known = this.info;
            int last = known == null ? 0 : known.frames() - 1;
            float t = Math.max(0.0f, Math.min(1.0f, ((float)mouseX - this.stripX) / Math.max(1.0f, this.stripW)));
            return Math.round(t * (float)last);
        }

        private void toolbar(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
            look.panel(canvas, x, y, w, h);
            float b = look.u(42.0f);
            float bx = x + look.u(9.0f);
            float by = y + (h - b) / 2.0f;
            boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(b), Math.round(b));
            look.iconButton(canvas, bx, by, b, b, this.playing ? "pause" : "play", RewindPage.this.menu.hover("rw:epp", over, now), false);
            RewindPage.this.hits.add(Math.round(bx), Math.round(by), Math.round(b), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    Editor.this.togglePlay();
                }
            });
            float sx = bx + b + look.u(14.0f);
            float sw = look.u(170.0f);
            String[] labels = new String[ClipEdit.SPEEDS.length];
            for (int i = 0; i < labels.length; ++i) {
                labels[i] = RewindPage.speedLabel(i);
            }
            RewindPage.this.segmented(canvas, look, sx, y + (h - look.u(32.0f)) / 2.0f, sw, look.u(32.0f), labels, this.speed, "rw:speed", mouseX, mouseY, now, new Pick(){

                @Override
                public void pick(int index) {
                    Editor.this.speed = index;
                }
            });
            float stillX = sx + sw + look.u(10.0f);
            float stillW = this.tool(canvas, look, stillX, by, b, Lang.tr("rewind.edit.still"), "cam", MenuLook.Kind.DARK, mouseX, mouseY, now, "estill", new Runnable(){

                @Override
                public void run() {
                    Editor.this.still();
                }
            });
            float right = x + w - look.u(9.0f);
            String saveLabel = this.busy ? Lang.tr("rewind.edit.saving") : Lang.tr("rewind.edit.save");
            float saveW = Math.max(look.u(210.0f), Type.width(canvas, saveLabel, Type.Face.BOLD, look.u(14.0f)) + look.u(70.0f));
            this.tool(canvas, look, right - saveW, by, b, saveLabel, "download", MenuLook.Kind.GREEN, mouseX, mouseY, now, "esave", new Runnable(){

                @Override
                public void run() {
                    Editor.this.save();
                }
            }, saveW);
            boolean confirm = System.currentTimeMillis() - this.deletingAt < 3000L;
            float delX = right - saveW - look.u(10.0f) - b;
            boolean delOver = Hits.over(mouseX, mouseY, Math.round(delX), Math.round(by), Math.round(b), Math.round(b));
            if (confirm) {
                look.plate(canvas, delX, by, b, b, MenuLook.Kind.DANGER, RewindPage.this.menu.hover("rw:edel", delOver, now), false);
            } else {
                look.iconPlate(canvas, delX, by, b, b, RewindPage.this.menu.hover("rw:edel", delOver, now), false);
            }
            float icon = look.u(18.0f);
            PxArt.icon(canvas, look.modern ? "mo-trash" : "trash", delX + (b - icon) / 2.0f, by + (b - icon) / 2.0f, icon, look.modern, confirm ? -29553 : -1183762);
            RewindPage.this.hits.add(Math.round(delX), Math.round(by), Math.round(b), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    Editor.this.delete();
                }
            });
        }

        private float tool(HudCanvas canvas, MenuLook look, float x, float y, float h, String label, String icon, MenuLook.Kind kind, int mouseX, int mouseY, long now, String key, Runnable action) {
            return this.tool(canvas, look, x, y, h, label, icon, kind, mouseX, mouseY, now, key, action, 0.0f);
        }

        private float tool(HudCanvas canvas, MenuLook look, float x, float y, float h, String label, String icon, MenuLook.Kind kind, int mouseX, int mouseY, long now, String key, Runnable action, float fixed) {
            float size = look.u(kind == MenuLook.Kind.GREEN ? 14.0f : 13.0f);
            float iconSize = look.u(17.0f);
            float textW = Type.width(canvas, label, Type.Face.BOLD, size);
            float w = fixed > 0.0f ? fixed : textW + iconSize + look.u(42.0f);
            boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
            float lit = RewindPage.this.menu.hover("rw:" + key, over, now);
            if (kind == MenuLook.Kind.GREEN && this.busy) {
                Gfx.pushAlpha(0.55f);
            }
            look.plate(canvas, x, y, w, h, kind, lit, false);
            int ink = MenuLook.ink(kind);
            float lift = look.modern ? 0.0f : look.u(1.0f);
            float lx = x + (w - textW - iconSize - look.u(10.0f)) / 2.0f;
            boolean mono = !"cam".equals(icon);
            PxArt.icon(canvas, icon, lx, y + (h - iconSize) / 2.0f - lift, iconSize, mono, mono ? ink : -1);
            Type.draw(canvas, label, lx + iconSize + look.u(10.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
            if (kind == MenuLook.Kind.GREEN && this.busy) {
                Gfx.popAlpha();
            }
            RewindPage.this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
            return w;
        }

        private void save() {
            Mov.Info known = this.info;
            if (this.busy || known == null) {
                return;
            }
            this.busy = true;
            final File source = this.file;
            final int from = this.in;
            final int to = this.out;
            final float pace = this.pace();
            UiSounds.equip();
            RewindPage.this.work(new Runnable(){

                @Override
                public void run() {
                    try {
                        File made = ClipEdit.cut(source, from, to, pace);
                        RewindPage.this.say(Lang.tr("rewind.edit.saved", made.getName().replaceAll("(?i)\\.mov$", "")), System.currentTimeMillis());
                        Rewind.refreshClips(true);
                    }
                    catch (Exception failed) {
                        RewindPage.this.say(Lang.tr("rewind.edit.failed"), System.currentTimeMillis());
                    }
                    finally {
                        Editor.this.busy = false;
                    }
                }
            });
        }

        private void still() {
            final File source = this.file;
            final int index = this.target;
            RewindPage.this.work(new Runnable(){

                @Override
                public void run() {
                    try {
                        ClipEdit.still(source, index);
                        RewindPage.this.say(Lang.tr("rewind.edit.still_saved"), System.currentTimeMillis());
                    }
                    catch (Exception failed) {
                        RewindPage.this.say(Lang.tr("rewind.edit.failed"), System.currentTimeMillis());
                    }
                }
            });
            UiSounds.click();
        }

        private void delete() {
            long at = System.currentTimeMillis();
            if (at - this.deletingAt >= 3000L) {
                this.deletingAt = at;
                RewindPage.this.say(Lang.tr("rewind.edit.delete_confirm"), at);
                return;
            }
            this.closed = true;
            File twin = Replays.replayOf(this.file);
            if (ClipEdit.delete(this.file)) {
                if (twin != null && twin.delete()) {
                    RewindPage.this.replaysAt = 0L;
                }
                RewindPage.this.say(Lang.tr("rewind.edit.deleted"), at);
            }
            this.close();
            Rewind.refreshClips(true);
        }

        void finishRename(boolean keep) {
            if (!this.renaming) {
                return;
            }
            this.renaming = false;
            String wanted = this.name.toString().trim();
            String old = this.file.getName().replaceAll("(?i)\\.(mp4|mov)$", "");
            if (!keep || wanted.isEmpty() || wanted.equals(old)) {
                return;
            }
            try {
                File moved;
                File twin = Replays.replayOf(this.file);
                this.file = ClipEdit.rename(this.file, wanted);
                if (twin != null && !(moved = new File(twin.getParentFile(), this.file.getName().replaceAll("(?i)\\.(mp4|mov)$", "") + ".mrp")).exists() && twin.renameTo(moved)) {
                    RewindPage.this.replaysAt = 0L;
                }
                RewindPage.this.say(Lang.tr("rewind.edit.renamed"), System.currentTimeMillis());
                Rewind.refreshClips(true);
            }
            catch (Exception taken) {
                RewindPage.this.say(Lang.tr("rewind.edit.rename_failed"), System.currentTimeMillis());
            }
        }

        boolean press(int mx, int my) {
            if (this.info == null || (float)my < this.stripY - this.look().u(14.0f) || (float)my > this.stripY + this.stripH + this.look().u(14.0f) || (float)mx < this.stripX - this.look().u(26.0f) || (float)mx > this.stripX + this.stripW + this.look().u(26.0f)) {
                return false;
            }
            int last = this.info.frames() - 1;
            float inX = this.xOf(this.in, last);
            float outX = this.xOf(this.out + 1, last + 1);
            this.grab = Math.abs((float)mx - inX) <= this.look().u(14.0f) && Math.abs((float)mx - inX) <= Math.abs((float)mx - outX) ? 1 : (Math.abs((float)mx - outX) <= this.look().u(14.0f) ? 2 : 3);
            this.move(mx);
            return true;
        }

        boolean move(int mx) {
            Mov.Info known = this.info;
            if (known == null || this.grab == 0) {
                return false;
            }
            int last = known.frames() - 1;
            int gap = Math.min(last, 5);
            int at = this.frameAt(mx);
            if (this.grab == 1) {
                this.target = this.in = Math.max(0, Math.min(at, this.out - gap));
                this.trimmed = true;
            } else if (this.grab == 2) {
                float t = Math.max(0.0f, Math.min(1.0f, ((float)mx - this.stripX) / Math.max(1.0f, this.stripW)));
                this.target = this.out = Math.min(last, Math.max(Math.round(t * (float)(last + 1)) - 1, this.in + gap));
                this.trimmed = true;
            } else {
                this.target = Math.max(this.in, Math.min(this.out, at));
            }
            return true;
        }

        void release() {
            if (this.grab == 1 || this.grab == 2) {
                this.target = this.in;
                this.playing = true;
            }
            this.grab = 0;
        }

        void step(int frames) {
            this.playing = false;
            this.target = Math.max(this.in, Math.min(this.out, this.target + frames));
        }

        void togglePlay() {
            this.playing = !this.playing;
        }

        void close() {
            this.closed = true;
            this.speaker.close();
            RewindPage.this.editor = null;
        }
    }

    static final class Item {
        final File file;
        final boolean replay;
        final String title;
        final long createdAt;
        final long duration;
        final long size;
        final String server;
        final Rewind.Clip clip;
        Item twin;
        String game = "";
        boolean full;

        Item(File file, boolean replay, String title, long createdAt, long duration, long size, String server, Rewind.Clip clip) {
            this.file = file;
            this.replay = replay;
            this.title = title;
            this.createdAt = createdAt;
            this.duration = duration;
            this.size = size;
            this.server = server;
            this.clip = clip;
        }

        String key() {
            return this.file == null ? this.title : this.file.getPath();
        }
    }

    static interface Pick {
        public void pick(int var1);
    }
}

