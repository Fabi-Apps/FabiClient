/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.util.ArrayDeque;
import java.util.List;
import javax.imageio.ImageIO;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.media.Rewind;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.i18n.Lang;
import net.millida.core.packs.PackCatalog;
import net.millida.core.rewind.FrameLook;
import net.millida.core.rewind.Markers;
import net.millida.core.rewind.Mov;
import net.millida.core.rewind.Project;
import net.millida.core.rewind.ProjectExport;
import net.millida.core.rewind.sound.MusicBank;
import net.millida.core.rewind.sound.ProjectSound;
import net.millida.core.rewind.sound.Speaker;
import net.millida.core.rewind.sound.Waves;
import net.millida.core.sound.UiSounds;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

final class StudioView {
    static final int TAB_PROPS = 0;
    static final int TAB_MEDIA = 1;
    static final int TAB_EXPORT = 2;
    static final int GRAB_NONE = 0;
    static final int GRAB_HEAD = 1;
    static final int GRAB_PIECE_LEFT = 2;
    static final int GRAB_PIECE_RIGHT = 3;
    static final int GRAB_PIECE_MOVE = 4;
    static final int GRAB_CAPTION_LEFT = 5;
    static final int GRAB_CAPTION_RIGHT = 6;
    static final int GRAB_CAPTION = 7;
    static final int GRAB_MUSIC_LEFT = 8;
    static final int GRAB_MUSIC_RIGHT = 9;
    static final int GRAB_MUSIC = 10;
    static final int GRAB_SLIDER = 11;
    static final int LANE_VIDEO = 0;
    static final int LANE_TEXT = 1;
    static final int LANE_GAME = 2;
    static final int LANE_VOICE = 3;
    static final int LANE_MUSIC = 4;
    static final float[] SPEEDS = new float[]{0.25f, 0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f, 3.0f, 4.0f};
    static final int[] CAPTION_COLOURS = new int[]{-1, -10179, -10566067, -38050, -11756801, -4883201, -15658735};
    static final int GREEN_WAVE = -10566067;
    static final int VOICE_WAVE = -11744784;
    static final int MUSIC_WAVE = -20163;
    final RewindPage page;
    final HudMenu menu;
    final Hits hits;
    Project project;
    final ArrayDeque<Project> undo = new ArrayDeque();
    final ArrayDeque<Project> redo = new ArrayDeque();
    long playhead;
    boolean playing;
    boolean loop;
    long lastTick;
    int selectedPiece = -1;
    int selectedCaption = -1;
    int selectedMusic = -1;
    int tab = 1;
    boolean renaming;
    boolean editingCaption;
    final StringBuilder text = new StringBuilder();
    float zoom = 1.0f;
    float offset;
    int grab;
    int grabIndex;
    float grabX;
    float grabMouseX;
    float grabMouseY;
    Project grabBefore;
    Slider slider;
    float laneX;
    float laneW;
    float rulerY;
    float timelineBottom;
    final float[] laneY = new float[5];
    final float[] laneH = new float[5];
    float panelX;
    float panelY;
    float panelW;
    float panelH;
    int panelScroll;
    int panelMax;
    final Speaker speaker = new Speaker();
    ProjectSound sound;
    boolean soundStale = true;
    volatile PackCatalog.Picture picture;
    volatile String pictureKey = "";
    volatile File wantFile;
    volatile int wantFrame = -1;
    volatile Project.Piece wantLook;
    volatile long wantLocal;
    volatile boolean wantTall;
    volatile boolean closed;
    volatile float exportProgress = -1.0f;
    volatile File exported;
    volatile String exportProblem;
    private File songOnTheWay;
    private long unsavedSaidAt;

    StudioView(RewindPage page, Project project) {
        this.page = page;
        this.menu = page.menu;
        this.hits = page.hits;
        this.project = project;
        if (!project.pieces.isEmpty()) {
            this.tab = 0;
        }
        Thread thread = new Thread(new Runnable(){

            @Override
            public void run() {
                StudioView.this.decode();
            }
        }, "millida-studio-picture");
        thread.setDaemon(true);
        thread.start();
    }

    private void decode() {
        String done = "";
        BufferedImage canvas = null;
        while (!this.closed) {
            String key;
            File file = this.wantFile;
            int index = this.wantFrame;
            Project.Piece look = this.wantLook;
            long local = this.wantLocal;
            boolean tall = this.wantTall;
            String string = key = file == null ? "" : file.getPath() + "#" + index + "#" + StudioView.style(look, local) + "#" + tall;
            if (file != null && !key.equals(done)) {
                try {
                    BufferedImage image;
                    Mov.Info info = Project.info(file);
                    byte[] jpeg = Mov.frame(file, info, index);
                    BufferedImage bufferedImage = image = jpeg == null ? null : ImageIO.read(new ByteArrayInputStream(jpeg));
                    if (image != null) {
                        int w = PackCatalog.Shape.LARGE.width;
                        int h = PackCatalog.Shape.LARGE.height;
                        int drawW = tall ? Math.round((float)h * 9.0f / 16.0f) : w;
                        canvas = FrameLook.draw(image, look, local, drawW, h, tall, canvas);
                        int[] argb = new int[w * h];
                        int[] row = canvas.getRGB(0, 0, drawW, h, null, 0, drawW);
                        for (int y = 0; y < h; ++y) {
                            for (int x = 0; x < drawW; ++x) {
                                argb[y * w + x] = 0xFF000000 | row[y * drawW + x];
                            }
                        }
                        this.picture = new PackCatalog.Picture(w, h, argb);
                        this.pictureKey = key;
                    }
                }
                catch (Exception unreadable) {
                    this.picture = null;
                }
                done = key;
            }
            try {
                Thread.sleep(4L);
            }
            catch (InterruptedException stop) {
                return;
            }
        }
    }

    private static String style(Project.Piece look, long local) {
        if (look == null || !look.styled()) {
            return "";
        }
        return look.zoom + "," + look.bright + "," + look.contrast + "," + look.saturation + "," + (look.shake > 0.0f ? local / 33L : 0L);
    }

    void change() {
        this.undo.push(this.project.copy());
        while (this.undo.size() > 60) {
            this.undo.removeLast();
        }
        this.redo.clear();
    }

    void changed() {
        this.saveOrSay();
        this.page.projectsAt = 0L;
        this.soundStale = true;
        if (this.playing) {
            this.restartSound();
        }
    }

    void undo() {
        if (!this.undo.isEmpty()) {
            this.redo.push(this.project.copy());
            this.project = this.undo.pop();
            this.unselect();
            this.changed();
        }
    }

    void redo() {
        if (!this.redo.isEmpty()) {
            this.undo.push(this.project.copy());
            this.project = this.redo.pop();
            this.unselect();
            this.changed();
        }
    }

    void unselect() {
        this.selectedPiece = -1;
        this.selectedCaption = -1;
        this.selectedMusic = -1;
        this.editingCaption = false;
    }

    private void restartSound() {
        this.sound = new ProjectSound(this.project);
        this.soundStale = false;
        this.speaker.play(this.sound, this.playhead);
    }

    void togglePlay() {
        if (this.project.pieces.isEmpty()) {
            return;
        }
        if (!this.playing && this.playhead >= this.project.duration() - 30L) {
            this.playhead = 0L;
        }
        boolean bl = this.playing = !this.playing;
        if (this.playing) {
            this.restartSound();
        } else {
            this.speaker.stop();
        }
    }

    void seek(long at) {
        this.playhead = Math.max(0L, Math.min(this.project.duration(), at));
        if (this.playing) {
            if (this.soundStale) {
                this.restartSound();
            } else {
                this.speaker.play(this.sound, this.playhead);
            }
        }
    }

    void tick(long now) {
        File song = this.songOnTheWay;
        if (song != null && MusicBank.knownMillis(song) != 0L) {
            this.addMusic(song);
        }
        long duration = this.project.duration();
        if (this.playing) {
            this.playhead = Math.round(this.speaker.position());
            if (this.playhead >= duration) {
                if (this.loop && duration > 0L) {
                    this.playhead = 0L;
                    this.speaker.play(this.sound, 0.0);
                } else {
                    this.playhead = duration;
                    this.playing = false;
                    this.speaker.stop();
                }
            }
        }
        this.lastTick = now;
        this.playhead = Math.max(0L, Math.min(this.playhead, duration));
        Project.Spot spot = this.project.at(this.playhead);
        if (spot != null) {
            Project.Piece piece = this.project.pieces.get(spot.piece);
            this.wantLook = piece.copy();
            this.wantLocal = this.playhead - spot.pieceStart;
            this.wantTall = this.project.tall;
            this.wantFrame = spot.frame;
            this.wantFile = piece.file;
        } else {
            this.wantFile = null;
        }
    }

    void split() {
        this.change();
        if (this.project.split(this.playhead)) {
            this.changed();
        } else {
            this.undo.pop();
        }
    }

    void deleteSelected() {
        if (this.selectedPiece >= 0 && this.selectedPiece < this.project.pieces.size()) {
            this.change();
            this.project.pieces.remove(this.selectedPiece);
            this.selectedPiece = -1;
            this.changed();
        } else if (this.selectedCaption >= 0 && this.selectedCaption < this.project.captions.size()) {
            this.change();
            this.project.captions.remove(this.selectedCaption);
            this.selectedCaption = -1;
            this.editingCaption = false;
            this.changed();
        } else if (this.selectedMusic >= 0 && this.selectedMusic < this.project.music.size()) {
            this.change();
            this.project.music.remove(this.selectedMusic);
            this.selectedMusic = -1;
            this.changed();
        }
    }

    void addCaption() {
        this.change();
        long end = Math.min(Math.max(this.project.duration(), 3000L), this.playhead + 3000L);
        long start = Math.max(0L, Math.min(this.playhead, end - 500L));
        this.project.captions.add(new Project.Caption(Lang.tr("rewind.studio.text"), start, end));
        this.unselect();
        this.selectedCaption = this.project.captions.size() - 1;
        this.editingCaption = true;
        this.text.setLength(0);
        this.tab = 0;
        this.changed();
    }

    void addClip(RewindPage.Item item) {
        if (item.replay) {
            this.page.filmIntoMontage(item);
            return;
        }
        Mov.Info info = Project.info(item.file);
        if (info == null || info.frames() < 2) {
            return;
        }
        this.change();
        this.project.pieces.add(new Project.Piece(item.file, 0, info.frames() - 1));
        this.unselect();
        this.selectedPiece = this.project.pieces.size() - 1;
        this.changed();
        UiSounds.equip();
    }

    void addMusic(File song) {
        long length = MusicBank.knownMillis(song);
        if (length == 0L) {
            this.songOnTheWay = song;
            MusicBank.load(song);
            return;
        }
        this.songOnTheWay = null;
        if (length < 0L) {
            this.say(Lang.tr("rewind.studio.music_bad"));
            return;
        }
        this.change();
        long room = Math.max(1000L, this.project.duration() - this.playhead);
        this.project.music.add(new Project.Music(song, this.playhead, 0L, Math.min(length, room)));
        this.unselect();
        this.selectedMusic = this.project.music.size() - 1;
        this.tab = 0;
        this.changed();
        UiSounds.equip();
    }

    void shift(int step) {
        int to = this.selectedPiece + step;
        if (this.selectedPiece < 0 || to < 0 || to >= this.project.pieces.size()) {
            return;
        }
        this.change();
        Project.Piece piece = this.project.pieces.remove(this.selectedPiece);
        this.project.pieces.add(to, piece);
        this.selectedPiece = to;
        this.changed();
    }

    private void saveOrSay() {
        long now;
        if (!this.project.save() && (now = System.currentTimeMillis()) - this.unsavedSaidAt > 10000L) {
            this.unsavedSaidAt = now;
            this.say(Lang.tr("rewind.studio.not_saved"));
        }
    }

    void say(String words) {
        this.page.say(words, System.currentTimeMillis());
    }

    MenuLook look() {
        return this.menu.look();
    }

    void render(HudCanvas canvas, MenuLook look, float x, float y, float width, float bottom, int mouseX, int mouseY, long now) {
        this.tick(now);
        float gap = look.u(10.0f);
        float topH = look.u(34.0f);
        float timelineH = look.u(196.0f);
        float controlsH = look.u(34.0f);
        this.panelW = look.u(300.0f);
        float bodyTop = y + topH + gap;
        float timelineTop = bottom - timelineH;
        float previewW = width - this.panelW - gap;
        float previewH = timelineTop - gap - controlsH - gap / 2.0f - bodyTop;
        this.topBar(canvas, look, x, y, width, topH, mouseX, mouseY, now);
        this.stage(canvas, look, x, bodyTop, previewW, previewH, mouseX, mouseY, now);
        this.controls(canvas, look, x, bodyTop + previewH + gap / 2.0f, previewW, controlsH, mouseX, mouseY, now);
        this.panelX = x + previewW + gap;
        this.panelY = bodyTop;
        this.panelH = timelineTop - gap - bodyTop;
        this.panel(canvas, look, this.panelX, this.panelY, this.panelW, this.panelH, mouseX, mouseY, now);
        this.timeline(canvas, look, x, timelineTop, width, timelineH, mouseX, mouseY, now);
    }

    private void topBar(HudCanvas canvas, MenuLook look, float x, float y, float width, float h, int mouseX, int mouseY, long now) {
        boolean exOver;
        float b = look.u(30.0f);
        float by = y + (h - b) / 2.0f;
        this.iconTool(canvas, look, x, by, b, "arrow-l", "st:back", true, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.page.closeStudio();
            }
        });
        float nx = x + b + look.u(12.0f);
        float size = look.u(14.0f);
        if (this.renaming) {
            look.field(canvas, nx, by, look.u(320.0f), b, this.text.toString(), Lang.tr("rewind.studio.name"), true, now);
        } else {
            String shown = HudMenu.fitBold(canvas, this.project.name, look.u(360.0f), size);
            float tw = Type.width(canvas, shown, Type.Face.BOLD, size);
            float ty = y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size);
            Type.draw(canvas, shown, nx, ty, Type.Face.BOLD, size, -1183762);
            boolean over = Hits.over(mouseX, mouseY, Math.round(nx), Math.round(by), Math.round(tw + look.u(24.0f)), Math.round(b));
            float lit = this.menu.hover("st:name", over, now);
            Gfx.pushAlpha(0.35f + 0.65f * lit);
            PxArt.icon(canvas, look.modern ? "mo-pencil" : "edit", nx + tw + look.u(8.0f), y + (h - look.u(12.0f)) / 2.0f, look.u(12.0f), look.modern, -1460801554);
            Gfx.popAlpha();
            this.hits.add(Math.round(nx), Math.round(by), Math.round(tw + look.u(24.0f)), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    StudioView.this.renaming = true;
                    StudioView.this.editingCaption = false;
                    StudioView.this.text.setLength(0);
                    StudioView.this.text.append(StudioView.this.project.name);
                }
            });
            String sub = RewindPage.clock(this.project.duration()) + "  \u00b7  " + Lang.tr("rewind.studio.pieces_short", this.project.pieces.size()) + "  \u00b7  " + this.shape();
            Type.draw(canvas, sub, nx + tw + look.u(30.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, look.u(11.0f)), Type.Face.REGULAR, look.u(11.0f), -2131890194);
        }
        float right = x + width;
        float ew = look.u(130.0f);
        boolean can = !this.project.pieces.isEmpty();
        float ex = right - ew;
        boolean bl = exOver = can && Hits.over(mouseX, mouseY, Math.round(ex), Math.round(by), Math.round(ew), Math.round(b));
        if (!can) {
            Gfx.pushAlpha(0.45f);
        }
        look.plate(canvas, ex, by, ew, b, can ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, this.menu.hover("st:exportbtn", exOver, now), false);
        String label = Lang.tr("rewind.studio.export");
        float icon = look.u(13.0f);
        float total = icon + look.u(6.0f) + Type.width(canvas, label, Type.Face.BOLD, look.u(12.0f));
        int ink = can ? MenuLook.ON_ACCENT : -1183762;
        float lift = look.modern ? 0.0f : look.u(1.0f);
        PxArt.icon(canvas, "upload", ex + (ew - total) / 2.0f, by + (b - icon) / 2.0f - lift, icon, true, ink);
        Type.draw(canvas, label, ex + (ew - total) / 2.0f + icon + look.u(6.0f), by + b / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(12.0f)) - lift, Type.Face.BOLD, look.u(12.0f), ink);
        if (!can) {
            Gfx.popAlpha();
        } else {
            this.hits.add(Math.round(ex), Math.round(by), Math.round(ew), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    StudioView.this.tab = 2;
                    StudioView.this.panelScroll = 0;
                }
            });
        }
        float tx = ex - look.u(10.0f) - b;
        this.iconTool(canvas, look, tx, by, b, "restart", "st:redo", !this.redo.isEmpty(), mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.redo();
            }
        });
        this.iconTool(canvas, look, tx -= b + look.u(6.0f), by, b, "reply", "st:undo", !this.undo.isEmpty(), mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.undo();
            }
        });
    }

    private String shape() {
        String size = this.project.height == 0 ? Lang.tr("rewind.studio.q_full") : this.project.height + "p";
        return size + " \u00b7 " + (this.project.tall ? "9:16" : "16:9") + " \u00b7 " + this.project.fps + " FPS";
    }

    private void stage(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        Project.Spot spot;
        Object texture;
        this.page.block(canvas, look, x, y, w, h, look.modern ? -16119027 : -16053235);
        float ratio = this.project.tall ? 0.5625f : 1.7777778f;
        float vh = Math.min(h - look.u(12.0f), (w - look.u(12.0f)) / ratio);
        float vw = vh * ratio;
        float vx = x + (w - vw) / 2.0f;
        float vy = y + (h - vh) / 2.0f;
        if (this.project.pieces.isEmpty()) {
            this.emptyStage(canvas, look, vx, vy, vw, vh, mouseX, mouseY, now);
            return;
        }
        PackCatalog.Picture shown = this.picture;
        boolean drawn = false;
        if (shown != null && this.wantFile != null && (texture = this.page.frames.texture(canvas, this.pictureKey, shown, this.page.frame, false, 0)) != null) {
            int scale = Math.max(1, canvas.guiScale());
            int srcW = this.project.tall ? Math.round((float)PackCatalog.Shape.LARGE.height * 9.0f / 16.0f) : PackCatalog.Shape.LARGE.width;
            canvas.push();
            canvas.scale(1.0f / (float)scale);
            canvas.imageRegion(texture, Math.round(vx * (float)scale), Math.round(vy * (float)scale), Math.round(vw * (float)scale), Math.round(vh * (float)scale), PackCatalog.Shape.LARGE.width, PackCatalog.Shape.LARGE.height, 0, 0, srcW, PackCatalog.Shape.LARGE.height, Gfx.fade(-1));
            canvas.pop();
            drawn = true;
        }
        if (!drawn) {
            Gfx.rect(canvas, vx, vy, vw, vh, -15724268);
        }
        if ((spot = this.project.at(this.playhead)) != null) {
            Project.Piece piece = this.project.pieces.get(spot.piece);
            long local = this.playhead - spot.pieceStart;
            long length = Project.millis(piece);
            float shade = 0.0f;
            if (piece.fadeIn && local < 600L) {
                shade = Math.max(shade, 1.0f - (float)local / 600.0f);
            }
            if (piece.fadeOut && length - local < 600L) {
                shade = Math.max(shade, 1.0f - (float)(length - local) / 600.0f);
            }
            if (shade > 0.01f) {
                Gfx.rect(canvas, vx, vy, vw, vh, Math.round(255.0f * Math.min(1.0f, shade)) << 24);
            }
        }
        for (Project.Caption caption : this.project.captionsAt(this.playhead)) {
            this.captionOver(canvas, look, caption, vx, vy, vw, vh);
        }
        boolean over = Hits.over(mouseX, mouseY, Math.round(vx), Math.round(vy), Math.round(vw), Math.round(vh));
        float shownButton = this.menu.motion().to("st:bigplay", !this.playing ? 1.0f : (over ? 0.0f : 0.0f), now);
        if (shownButton > 0.01f) {
            this.page.playButton(canvas, look, vx + vw / 2.0f, vy + vh / 2.0f, look.u(26.0f), shownButton * (over ? 1.0f : 0.85f), true);
        }
        this.hits.add(Math.round(vx), Math.round(vy), Math.round(vw), Math.round(vh), new Runnable(){

            @Override
            public void run() {
                StudioView.this.togglePlay();
            }
        });
    }

    private void captionOver(HudCanvas canvas, MenuLook look, Project.Caption caption, float vx, float vy, float vw, float vh) {
        float scale = caption.size == 0 ? 0.7f : (caption.size == 2 ? 1.45f : 1.0f);
        float size = Math.max(look.u(10.0f), Math.min(vh, vw * 1.2f) / 13.0f * scale);
        String words = caption.text.isEmpty() ? " " : caption.text;
        float tw = Type.width(canvas, words, Type.Face.BOLD, size);
        if (tw > vw * 0.9f) {
            size *= vw * 0.9f / tw;
            tw = Type.width(canvas, words, Type.Face.BOLD, size);
        }
        float cy = caption.place == 0 ? vy + vh * 0.06f : (caption.place == 1 ? vy + (vh - size) / 2.0f : vy + vh * 0.92f - size * 1.2f);
        float cx = vx + (vw - tw) / 2.0f;
        float edge = Math.max(look.u(1.0f), size / 14.0f);
        for (int dx = -1; dx <= 1; ++dx) {
            for (int dy = -1; dy <= 1; ++dy) {
                if (dx == 0 && dy == 0) continue;
                Type.draw(canvas, words, cx + (float)dx * edge, cy + (float)dy * edge, Type.Face.BOLD, size, -939524096);
            }
        }
        Type.draw(canvas, words, cx, cy, Type.Face.BOLD, size, caption.colour);
    }

    private void emptyStage(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        Gfx.rect(canvas, x, y, w, h, -15592682);
        float cx = x + w / 2.0f;
        float cy = y + h / 2.0f - look.u(14.0f);
        float pulse = 0.5f + 0.5f * (float)Math.sin((double)now / 520.0);
        float r = look.u(28.0f);
        Gfx.circle(canvas, cx, cy, r + look.u(6.0f) + pulse * look.u(5.0f), Math.round(34.0f * (1.0f - pulse * 0.6f)) << 24 | MenuLook.ACCENT & 0xFFFFFF);
        Gfx.circle(canvas, cx, cy, r, MenuLook.ACCENT);
        float icon = look.u(22.0f);
        PxArt.icon(canvas, "plus", cx - icon / 2.0f, cy - icon / 2.0f, icon, true, MenuLook.ON_ACCENT);
        String title = Lang.tr("rewind.studio.empty");
        float tw = Type.width(canvas, title, Type.Face.BOLD, look.u(14.0f));
        Type.draw(canvas, title, cx - tw / 2.0f, cy + r + look.u(14.0f), Type.Face.BOLD, look.u(14.0f), -1183762);
        String hint = Lang.tr("rewind.studio.empty_hint");
        float hw = Type.width(canvas, hint, Type.Face.REGULAR, look.u(11.0f));
        Type.draw(canvas, hint, cx - hw / 2.0f, cy + r + look.u(36.0f), Type.Face.REGULAR, look.u(11.0f), -2131890194);
        boolean over = Hits.over(mouseX, mouseY, Math.round(cx - r), Math.round(cy - r), Math.round(r * 2.0f), Math.round(r * 2.0f));
        float lit = this.menu.hover("st:emptyadd", over, now);
        if (lit > 0.01f) {
            Gfx.circle(canvas, cx, cy, r, Math.round(48.0f * lit) << 24 | 0xFFFFFF);
        }
        this.hits.add(Math.round(cx - r), Math.round(cy - r), Math.round(r * 2.0f), Math.round(r * 2.0f), new Runnable(){

            @Override
            public void run() {
                StudioView.this.tab = 1;
                StudioView.this.panelScroll = 0;
            }
        });
    }

    private void controls(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        String hint;
        float b = look.u(28.0f);
        float by = y + (h - b) / 2.0f;
        boolean any = !this.project.pieces.isEmpty();
        float bx = x;
        bx = this.tool(canvas, look, bx, by, b, "cut", Lang.tr("rewind.studio.cut"), "st:cut", any, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.split();
            }
        });
        boolean chosen = this.selectedPiece >= 0 || this.selectedCaption >= 0 || this.selectedMusic >= 0;
        bx = this.tool(canvas, look, bx, by, b, look.modern ? "mo-trash" : "trash", Lang.tr("rewind.studio.delete"), "st:delete", chosen, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.deleteSelected();
            }
        });
        bx = this.tool(canvas, look, bx, by, b, "msg", Lang.tr("rewind.studio.add_text"), "st:text", any, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.addCaption();
            }
        });
        float cx = x + w / 2.0f;
        String time = RewindPage.clock(this.playhead) + " / " + RewindPage.clock(this.project.duration());
        float size = look.u(12.0f);
        float timeW = Type.width(canvas, "00:00 / 00:00", Type.Face.BOLD, size);
        float playX = cx - b / 2.0f;
        Type.draw(canvas, time, playX - b - look.u(16.0f) - timeW, y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1460801554);
        this.iconTool(canvas, look, playX - b - look.u(6.0f), by, b, "skip-back", "st:back5", any, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.seek(StudioView.this.playhead - 5000L);
            }
        });
        float pl = this.menu.hover("st:play", Hits.over(mouseX, mouseY, Math.round(playX), Math.round(by), Math.round(b), Math.round(b)), now);
        if (any) {
            Gfx.circle(canvas, playX + b / 2.0f, by + b / 2.0f, b / 2.0f, MenuLook.mix(MenuLook.ACCENT, MenuLook.ACCENT_HI, pl));
            float icon = look.u(14.0f);
            PxArt.icon(canvas, this.playing ? "pause" : "play", playX + (b - icon) / 2.0f + (this.playing ? 0.0f : look.u(1.0f)), by + (b - icon) / 2.0f, icon, true, MenuLook.ON_ACCENT);
            this.hits.add(Math.round(playX), Math.round(by), Math.round(b), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    StudioView.this.togglePlay();
                }
            });
        }
        this.iconTool(canvas, look, playX + b + look.u(6.0f), by, b, "skip-fwd", "st:fwd5", any, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.seek(StudioView.this.playhead + 5000L);
            }
        });
        float rx = x + w - b;
        boolean loopOn = this.loop;
        this.iconToggle(canvas, look, rx, by, b, "restart", "st:loop", loopOn, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.loop = !StudioView.this.loop;
            }
        });
        String string = hint = this.loop ? Lang.tr("rewind.studio.loop_on") : null;
        if (hint != null) {
            float hw = Type.width(canvas, hint, Type.Face.REGULAR, look.u(10.5f));
            Type.draw(canvas, hint, rx - look.u(8.0f) - hw, y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, look.u(10.5f)), Type.Face.REGULAR, look.u(10.5f), -2131890194);
        }
    }

    void iconTool(HudCanvas canvas, MenuLook look, float x, float y, float b, String icon, String key, boolean enabled, int mouseX, int mouseY, long now, Runnable action) {
        boolean over;
        boolean bl = over = enabled && Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(b), Math.round(b));
        if (!enabled) {
            Gfx.pushAlpha(0.35f);
        }
        look.iconPlate(canvas, x, y, b, b, this.menu.hover(key, over, now), false);
        float i = b * 0.5f;
        PxArt.icon(canvas, icon, x + (b - i) / 2.0f, y + (b - i) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), i, StudioView.mono(icon), -1183762);
        if (!enabled) {
            Gfx.popAlpha();
        } else {
            this.hits.add(Math.round(x), Math.round(y), Math.round(b), Math.round(b), action);
        }
    }

    void iconToggle(HudCanvas canvas, MenuLook look, float x, float y, float b, String icon, String key, boolean on, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(b), Math.round(b));
        float lit = this.menu.motion().to(key + ":on", on ? 1.0f : 0.0f, now);
        look.iconPlate(canvas, x, y, b, b, this.menu.hover(key, over, now), false);
        if (lit > 0.01f) {
            Gfx.pushAlpha(lit);
            this.page.block(canvas, look, x, y, b, b, 1079952973);
            Gfx.popAlpha();
        }
        float i = b * 0.5f;
        PxArt.icon(canvas, icon, x + (b - i) / 2.0f, y + (b - i) / 2.0f - (look.modern ? 0.0f : look.u(1.0f)), i, true, MenuLook.mix(-1183762, MenuLook.ACCENT, lit));
        this.hits.add(Math.round(x), Math.round(y), Math.round(b), Math.round(b), action);
    }

    float tool(HudCanvas canvas, MenuLook look, float x, float y, float b, String icon, String label, String key, boolean enabled, int mouseX, int mouseY, long now, Runnable action) {
        boolean over;
        float size = look.u(11.0f);
        float w = b + Type.width(canvas, label, Type.Face.BOLD, size) + look.u(8.0f);
        boolean bl = over = enabled && Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(b));
        if (!enabled) {
            Gfx.pushAlpha(0.35f);
        }
        look.iconPlate(canvas, x, y, w, b, this.menu.hover(key, over, now), false);
        float i = b * 0.48f;
        float lift = look.modern ? 0.0f : look.u(1.0f);
        PxArt.icon(canvas, icon, x + (b - i) / 2.0f, y + (b - i) / 2.0f - lift, i, StudioView.mono(icon), -1183762);
        Type.draw(canvas, label, x + b - look.u(3.0f), y + b / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) - lift, Type.Face.BOLD, size, -1183762);
        if (!enabled) {
            Gfx.popAlpha();
        } else {
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(b), action);
        }
        return x + w + look.u(6.0f);
    }

    private static boolean mono(String icon) {
        return !"msg".equals(icon) && !"trash".equals(icon) && !"cut".equals(icon);
    }

    float miniToggle(HudCanvas canvas, MenuLook look, float x, float y, boolean on, String key, long now) {
        float w = look.u(28.0f);
        float h = look.u(15.0f);
        float progress = this.menu.motion().to(key, on ? 1.0f : 0.0f, now);
        int track = MenuLook.mix(look.modern ? 0x24FFFFFF : -15790063, MenuLook.ACCENT, progress);
        this.page.block(canvas, look, x, y, w, h, track);
        float knob = h - look.u(5.0f);
        float kx = x + look.u(2.5f) + (w - look.u(5.0f) - knob) * progress;
        if (look.modern) {
            Gfx.circle(canvas, kx + knob / 2.0f, y + h / 2.0f, knob / 2.0f, -1);
        } else {
            Gfx.notch(canvas, kx, y + look.u(2.5f), knob, knob, look.u(1.5f), -1);
        }
        return w;
    }

    float slider(HudCanvas canvas, MenuLook look, float x, float y, float w, String label, float value, float min, float max, String shown, final String key, int mouseX, int mouseY, long now, final Setter setter) {
        float size = look.u(11.0f);
        Type.draw(canvas, label, x, y, Type.Face.REGULAR, size, -1460801554);
        float vw = Type.width(canvas, shown, Type.Face.BOLD, size);
        Type.draw(canvas, shown, x + w - vw, y, Type.Face.BOLD, size, -1183762);
        float ty = y + look.u(18.0f);
        float th = look.u(4.0f);
        final float tx = x + look.u(6.0f);
        final float tw = w - look.u(12.0f);
        float t = Math.max(0.0f, Math.min(1.0f, (value - min) / (max - min)));
        boolean active = this.slider != null && this.slider.key.equals(key);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(ty - look.u(8.0f)), Math.round(w), Math.round(look.u(20.0f)));
        float lit = this.menu.hover(key, over || active, now);
        this.page.block(canvas, look, tx, ty, tw, th, look.modern ? 0x24FFFFFF : -15790063);
        float zero = min < 0.0f ? tx + tw * (-min / (max - min)) : tx;
        float knobX = tx + tw * t;
        this.page.block(canvas, look, Math.min(zero, knobX), ty, Math.max(look.u(1.0f), Math.abs(knobX - zero)), th, MenuLook.ACCENT);
        float r = look.u(6.0f) + look.u(1.5f) * lit;
        if (look.modern) {
            Gfx.circle(canvas, knobX, ty + th / 2.0f, r, -1);
        } else {
            Gfx.notch(canvas, knobX - r, ty + th / 2.0f - r, r * 2.0f, r * 2.0f, look.u(2.0f), -1);
        }
        final float minValue = min;
        final float maxValue = max;
        this.hits.add(Math.round(x), Math.round(ty - look.u(8.0f)), Math.round(w), Math.round(look.u(20.0f)), new Runnable(){

            @Override
            public void run() {
                StudioView.this.change();
                StudioView.this.slider = new Slider(key, tx, tw, minValue, maxValue, setter);
                StudioView.this.grab = 11;
                StudioView.this.moveSlider(StudioView.this.grabMouseX);
            }
        });
        return y + look.u(32.0f);
    }

    void moveSlider(float mx) {
        Slider active = this.slider;
        if (active == null) {
            return;
        }
        float t = Math.max(0.0f, Math.min(1.0f, (mx - active.x) / Math.max(1.0f, active.w)));
        active.setter.set(active.min + (active.max - active.min) * t);
        this.soundStale = true;
    }

    private void panel(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        this.page.block(canvas, look, x, y, w, h, look.modern ? -15461096 : -15461098);
        float pad = look.u(12.0f);
        String[] tabs = new String[]{Lang.tr("rewind.studio.tab_props"), Lang.tr("rewind.studio.tab_media"), Lang.tr("rewind.studio.tab_export")};
        this.page.segmented(canvas, look, x + pad, y + pad, w - pad * 2.0f, look.u(28.0f), tabs, this.tab, "st:tab", mouseX, mouseY, now, new RewindPage.Pick(){

            @Override
            public void pick(int index) {
                if (StudioView.this.tab != index) {
                    StudioView.this.panelScroll = 0;
                }
                StudioView.this.tab = index;
            }
        });
        float top = y + pad + look.u(28.0f) + look.u(10.0f);
        float bottom = y + h - pad;
        boolean live = (float)mouseY >= top && (float)mouseY < bottom;
        int mx = live ? mouseX : -100000;
        int my = live ? mouseY : -100000;
        canvas.clip(Math.round(x), Math.round(top), Math.round(x + w), Math.round(bottom));
        int first = this.hits.size();
        float cy = top - (float)this.panelScroll;
        float end = this.tab == 1 ? this.media(canvas, look, x + pad, cy, w - pad * 2.0f, mx, my, now) : (this.tab == 2 ? this.exportTab(canvas, look, x + pad, cy, w - pad * 2.0f, mx, my, now) : this.properties(canvas, look, x + pad, cy, w - pad * 2.0f, mx, my, now));
        this.hits.clip(first, Math.round(top), Math.round(bottom));
        canvas.unclip();
        this.panelMax = Math.max(0, Math.round(end + (float)this.panelScroll - bottom + look.u(10.0f)));
        this.panelScroll = Math.max(0, Math.min(this.panelScroll, this.panelMax));
        if (this.panelMax > 0) {
            float trackH = bottom - top;
            float thumb = Math.max(look.u(20.0f), trackH * trackH / (trackH + (float)this.panelMax));
            float thumbY = top + (trackH - thumb) * (float)this.panelScroll / (float)this.panelMax;
            this.page.block(canvas, look, x + w - look.u(5.0f), thumbY, look.u(3.0f), thumb, 0x40FFFFFF);
        }
    }

    private float heading(HudCanvas canvas, MenuLook look, float x, float y, String label) {
        look.caption(canvas, label, x, y);
        return y + look.u(20.0f);
    }

    private float properties(HudCanvas canvas, MenuLook look, float x, float y, float w, int mouseX, int mouseY, long now) {
        String[] tips;
        if (this.selectedPiece >= 0 && this.selectedPiece < this.project.pieces.size()) {
            return this.pieceProps(canvas, look, x, y, w, this.project.pieces.get(this.selectedPiece), mouseX, mouseY, now);
        }
        if (this.selectedCaption >= 0 && this.selectedCaption < this.project.captions.size()) {
            return this.captionProps(canvas, look, x, y, w, this.project.captions.get(this.selectedCaption), mouseX, mouseY, now);
        }
        if (this.selectedMusic >= 0 && this.selectedMusic < this.project.music.size()) {
            return this.musicProps(canvas, look, x, y, w, this.project.music.get(this.selectedMusic), mouseX, mouseY, now);
        }
        float cy = this.heading(canvas, look, x, y, Lang.tr("rewind.studio.howto"));
        for (String tip : tips = new String[]{Lang.tr("rewind.studio.tip1"), Lang.tr("rewind.studio.tip2"), Lang.tr("rewind.studio.tip3"), Lang.tr("rewind.studio.tip4"), Lang.tr("rewind.studio.tip5")}) {
            Gfx.circle(canvas, x + look.u(4.0f), cy + look.u(7.0f), look.u(2.5f), MenuLook.ACCENT);
            for (String part : RewindPage.wrap(canvas, tip, w - look.u(14.0f), look.u(11.0f), 3)) {
                Type.draw(canvas, part, x + look.u(12.0f), cy, Type.Face.REGULAR, look.u(11.0f), -1460801554);
                cy += look.u(16.0f);
            }
            cy += look.u(6.0f);
        }
        return cy;
    }

    private static String percent(float value) {
        return Math.round(value * 100.0f) + "%";
    }

    private static String signed(float value) {
        int v = Math.round(value * 100.0f);
        return (v > 0 ? "+" : "") + v;
    }

    private float pieceProps(HudCanvas canvas, MenuLook look, float x, float y, float w, final Project.Piece piece, int mouseX, int mouseY, long now) {
        float cy = this.heading(canvas, look, x, y, Lang.tr("rewind.studio.piece_n", this.selectedPiece + 1));
        String name = RewindPage.shortTitle(piece.file.getName().replaceAll("(?i)\\.(mp4|mov)$", ""));
        Type.draw(canvas, HudMenu.fitBold(canvas, name, w, look.u(12.0f)), x, cy, Type.Face.BOLD, look.u(12.0f), -1183762);
        Type.draw(canvas, Lang.tr("rewind.studio.length", RewindPage.clock(Project.millis(piece))), x, cy += look.u(18.0f), Type.Face.REGULAR, look.u(10.5f), -2131890194);
        cy += look.u(22.0f);
        int speedAt = 3;
        for (int i = 0; i < SPEEDS.length; ++i) {
            if (!(Math.abs(SPEEDS[i] - piece.speed) < 0.01f)) continue;
            speedAt = i;
        }
        cy = this.heading(canvas, look, x, cy, Lang.tr("rewind.studio.sec_time"));
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.speed"), speedAt, 0.0f, SPEEDS.length - 1, StudioView.speedLabel(piece.speed), "st:sl:speed", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                piece.speed = SPEEDS[Math.round(value)];
            }
        });
        cy = this.switchLine(canvas, look, x, cy, w, Lang.tr("rewind.studio.fade_in"), piece.fadeIn, "st:fin", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.change();
                piece.fadeIn = !piece.fadeIn;
                StudioView.this.changed();
            }
        });
        cy = this.switchLine(canvas, look, x, cy, w, Lang.tr("rewind.studio.fade_out"), piece.fadeOut, "st:fout", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.change();
                piece.fadeOut = !piece.fadeOut;
                StudioView.this.changed();
            }
        });
        cy += look.u(6.0f);
        cy = this.heading(canvas, look, x, cy, Lang.tr("rewind.studio.sec_sound"));
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.game_volume"), piece.volume, 0.0f, 2.0f, StudioView.percent(piece.volume), "st:sl:vol", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                piece.volume = StudioView.snap(value, 1.0f, 0.05f);
            }
        });
        if (Waves.has(piece.file, "voice")) {
            cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.voice_volume"), piece.voice, 0.0f, 2.0f, StudioView.percent(piece.voice), "st:sl:voice", mouseX, mouseY, now, new Setter(){

                @Override
                public void set(float value) {
                    piece.voice = StudioView.snap(value, 1.0f, 0.05f);
                }
            });
        }
        if (!Waves.has(piece.file, "game")) {
            Type.draw(canvas, Lang.tr("rewind.studio.no_sound"), x, cy, Type.Face.REGULAR, look.u(10.5f), -2131890194);
            cy += look.u(18.0f);
        }
        cy += look.u(6.0f);
        cy = this.heading(canvas, look, x, cy, Lang.tr("rewind.studio.sec_camera"));
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.zoom"), piece.zoom, 1.0f, 2.5f, StudioView.percent(piece.zoom), "st:sl:zoom", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                piece.zoom = StudioView.snap(value, 1.0f, 0.03f);
            }
        });
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.shake"), piece.shake, 0.0f, 1.0f, StudioView.percent(piece.shake), "st:sl:shake", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                piece.shake = StudioView.snap(value, 0.0f, 0.03f);
            }
        });
        cy += look.u(6.0f);
        cy = this.heading(canvas, look, x, cy, Lang.tr("rewind.studio.sec_colour"));
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.bright"), piece.bright, -1.0f, 1.0f, StudioView.signed(piece.bright), "st:sl:bright", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                piece.bright = StudioView.snap(value, 0.0f, 0.05f);
            }
        });
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.contrast"), piece.contrast, -1.0f, 1.0f, StudioView.signed(piece.contrast), "st:sl:contrast", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                piece.contrast = StudioView.snap(value, 0.0f, 0.05f);
            }
        });
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.saturation"), piece.saturation, -1.0f, 1.0f, StudioView.signed(piece.saturation), "st:sl:sat", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                piece.saturation = StudioView.snap(value, 0.0f, 0.05f);
            }
        });
        float bw = (w - look.u(8.0f)) / 3.0f;
        float bh = look.u(28.0f);
        this.smallButton(canvas, look, x, cy += look.u(8.0f), bw, bh, Lang.tr("rewind.studio.earlier"), "arrow-l", this.selectedPiece > 0, "st:earlier", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.shift(-1);
            }
        });
        this.smallButton(canvas, look, x + bw + look.u(4.0f), cy, bw, bh, Lang.tr("rewind.studio.later"), "arrow-r", this.selectedPiece < this.project.pieces.size() - 1, "st:later", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.shift(1);
            }
        });
        this.smallButton(canvas, look, x + (bw + look.u(4.0f)) * 2.0f, cy, bw, bh, Lang.tr("rewind.studio.reset"), "restart", piece.styled() || piece.speed != 1.0f || piece.volume != 1.0f, "st:reset", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.change();
                piece.speed = 1.0f;
                piece.volume = 1.0f;
                piece.voice = 1.0f;
                piece.zoom = 1.0f;
                piece.shake = 0.0f;
                piece.bright = 0.0f;
                piece.contrast = 0.0f;
                piece.saturation = 0.0f;
                StudioView.this.changed();
            }
        });
        return cy + bh + look.u(8.0f);
    }

    private static float snap(float value, float home, float reach) {
        return Math.abs(value - home) < reach ? home : value;
    }

    static String speedLabel(float speed) {
        if (Math.abs(speed - (float)Math.round(speed)) < 0.01f) {
            return Math.round(speed) + "\u00d7";
        }
        return String.valueOf(speed).replace('.', ',') + "\u00d7";
    }

    private float switchLine(HudCanvas canvas, MenuLook look, float x, float y, float w, String label, boolean on, String key, int mouseX, int mouseY, long now, Runnable action) {
        float h = look.u(24.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover(key + ":row", over, now);
        float tw = this.miniToggle(canvas, look, x, y + (h - look.u(15.0f)) / 2.0f, on, key, now);
        Type.draw(canvas, HudMenu.fitBold(canvas, label, w - tw - look.u(10.0f), look.u(11.0f)), x + tw + look.u(8.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, look.u(11.0f)), Type.Face.REGULAR, look.u(11.0f), MenuLook.mix(-1460801554, -1183762, lit));
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        return y + h + look.u(2.0f);
    }

    private void smallButton(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, String label, String icon, boolean enabled, String key, int mouseX, int mouseY, long now, Runnable action) {
        boolean over;
        boolean bl = over = enabled && Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        if (!enabled) {
            Gfx.pushAlpha(0.4f);
        }
        look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, this.menu.hover(key, over, now), false);
        float lift = look.modern ? 0.0f : look.u(1.0f);
        float size = look.u(10.5f);
        float i = look.u(11.0f);
        String shown = HudMenu.fitBold(canvas, label, w - i - look.u(14.0f), size);
        float total = i + look.u(4.0f) + Type.width(canvas, shown, Type.Face.BOLD, size);
        PxArt.icon(canvas, icon, x + (w - total) / 2.0f, y + (h - i) / 2.0f - lift, i, true, -1183762);
        Type.draw(canvas, shown, x + (w - total) / 2.0f + i + look.u(4.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) - lift, Type.Face.BOLD, size, -1183762);
        if (!enabled) {
            Gfx.popAlpha();
        } else {
            this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
        }
    }

    private float captionProps(HudCanvas canvas, MenuLook look, float x, float y, float w, final Project.Caption caption, int mouseX, int mouseY, long now) {
        float cy = this.heading(canvas, look, x, y, Lang.tr("rewind.studio.caption"));
        float fh = look.u(30.0f);
        look.field(canvas, x, cy, w, fh, this.editingCaption ? this.text.toString() : caption.text, Lang.tr("rewind.studio.caption_hint"), this.editingCaption, now);
        this.hits.add(Math.round(x), Math.round(cy), Math.round(w), Math.round(fh), new Runnable(){

            @Override
            public void run() {
                StudioView.this.editingCaption = true;
                StudioView.this.renaming = false;
                StudioView.this.text.setLength(0);
                StudioView.this.text.append(caption.text);
            }
        });
        Type.draw(canvas, Lang.tr("rewind.studio.place"), x, cy += fh + look.u(12.0f), Type.Face.REGULAR, look.u(11.0f), -1460801554);
        String[] places = new String[]{Lang.tr("rewind.studio.top"), Lang.tr("rewind.studio.middle"), Lang.tr("rewind.studio.bottom")};
        this.page.segmented(canvas, look, x, cy += look.u(16.0f), w, look.u(26.0f), places, caption.place, "st:place", mouseX, mouseY, now, new RewindPage.Pick(){

            @Override
            public void pick(int index) {
                StudioView.this.change();
                caption.place = index;
                StudioView.this.changed();
            }
        });
        Type.draw(canvas, Lang.tr("rewind.studio.text_size"), x, cy += look.u(36.0f), Type.Face.REGULAR, look.u(11.0f), -1460801554);
        String[] sizes = new String[]{Lang.tr("rewind.settings.size_s"), Lang.tr("rewind.settings.size_m"), Lang.tr("rewind.settings.size_l")};
        this.page.segmented(canvas, look, x, cy += look.u(16.0f), w, look.u(26.0f), sizes, caption.size, "st:tsize", mouseX, mouseY, now, new RewindPage.Pick(){

            @Override
            public void pick(int index) {
                StudioView.this.change();
                caption.size = index;
                StudioView.this.changed();
            }
        });
        Type.draw(canvas, Lang.tr("rewind.studio.text_colour"), x, cy += look.u(36.0f), Type.Face.REGULAR, look.u(11.0f), -1460801554);
        cy += look.u(16.0f);
        float sw = look.u(24.0f);
        float gap = (w - sw * (float)CAPTION_COLOURS.length) / (float)Math.max(1, CAPTION_COLOURS.length - 1);
        for (int i = 0; i < CAPTION_COLOURS.length; ++i) {
            final int colour = CAPTION_COLOURS[i];
            float sx = x + (float)i * (sw + gap);
            boolean on = (caption.colour | 0xFF000000) == colour;
            boolean over = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(cy), Math.round(sw), Math.round(sw));
            float lit = this.menu.hover("st:col:" + i, over, now);
            if (on || lit > 0.01f) {
                this.page.block(canvas, look, sx - look.u(2.0f), cy - look.u(2.0f), sw + look.u(4.0f), sw + look.u(4.0f), on ? MenuLook.ACCENT : Math.round(80.0f * lit) << 24 | 0xFFFFFF);
            }
            this.page.block(canvas, look, sx, cy, sw, sw, colour);
            this.hits.add(Math.round(sx), Math.round(cy), Math.round(sw), Math.round(sw), new Runnable(){

                @Override
                public void run() {
                    StudioView.this.change();
                    caption.colour = colour;
                    StudioView.this.changed();
                }
            });
        }
        Type.draw(canvas, Lang.tr("rewind.studio.caption_time", RewindPage.clock(caption.start), RewindPage.clock(caption.end)), x, cy += sw + look.u(14.0f), Type.Face.REGULAR, look.u(10.5f), -2131890194);
        return cy + look.u(20.0f);
    }

    private float musicProps(HudCanvas canvas, MenuLook look, float x, float y, float w, final Project.Music each, int mouseX, int mouseY, long now) {
        float cy = this.heading(canvas, look, x, y, Lang.tr("rewind.studio.music"));
        Type.draw(canvas, HudMenu.fitBold(canvas, each.file.getName(), w, look.u(12.0f)), x, cy, Type.Face.BOLD, look.u(12.0f), -1183762);
        Type.draw(canvas, Lang.tr("rewind.studio.music_at", RewindPage.clock(each.start), RewindPage.clock(each.length)), x, cy += look.u(18.0f), Type.Face.REGULAR, look.u(10.5f), -2131890194);
        cy += look.u(24.0f);
        cy = this.slider(canvas, look, x, cy, w, Lang.tr("rewind.studio.music_volume"), each.volume, 0.0f, 1.5f, StudioView.percent(each.volume), "st:sl:music", mouseX, mouseY, now, new Setter(){

            @Override
            public void set(float value) {
                each.volume = StudioView.snap(value, 1.0f, 0.05f);
            }
        });
        cy = this.switchLine(canvas, look, x, cy, w, Lang.tr("rewind.studio.fade_in"), each.fadeIn, "st:mfin", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.change();
                each.fadeIn = !each.fadeIn;
                StudioView.this.changed();
            }
        });
        cy = this.switchLine(canvas, look, x, cy, w, Lang.tr("rewind.studio.fade_out"), each.fadeOut, "st:mfout", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.change();
                each.fadeOut = !each.fadeOut;
                StudioView.this.changed();
            }
        });
        return cy + look.u(8.0f);
    }

    private float media(HudCanvas canvas, MenuLook look, float x, float y, float w, int mouseX, int mouseY, long now) {
        float cy = this.heading(canvas, look, x, y, Lang.tr("rewind.studio.media_clips"));
        List<RewindPage.Item> items = this.page.items(Rewind.state());
        if (items.isEmpty()) {
            for (String line : RewindPage.wrap(canvas, Lang.tr("rewind.studio.pick_empty"), w, look.u(11.0f), 3)) {
                Type.draw(canvas, line, x, cy, Type.Face.REGULAR, look.u(11.0f), -2131890194);
                cy += look.u(16.0f);
            }
        }
        int columns = 2;
        float gap = look.u(8.0f);
        float cw = (w - gap) / (float)columns;
        float th = cw * 9.0f / 16.0f;
        float ch = th + look.u(34.0f);
        for (int i = 0; i < items.size(); ++i) {
            RewindPage.Item item = items.get(i);
            float cx = x + (float)(i % columns) * (cw + gap);
            float ty = cy + (float)(i / columns) * (ch + gap);
            this.mediaCard(canvas, look, item, cx, ty, cw, th, ch, mouseX, mouseY, now);
        }
        cy += (float)((items.size() + columns - 1) / columns) * (ch + gap) + look.u(10.0f);
        cy = this.heading(canvas, look, x, cy, Lang.tr("rewind.studio.media_music"));
        List<File> songs = MusicBank.list();
        if (songs.isEmpty()) {
            for (String line : RewindPage.wrap(canvas, Lang.tr("rewind.studio.music_empty"), w, look.u(11.0f), 4)) {
                Type.draw(canvas, line, x, cy, Type.Face.REGULAR, look.u(11.0f), -2131890194);
                cy += look.u(16.0f);
            }
            cy += look.u(6.0f);
        }
        for (int i = 0; i < songs.size(); ++i) {
            final File song = songs.get(i);
            float rh = look.u(30.0f);
            boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(cy), Math.round(w), Math.round(rh));
            float lit = this.menu.hover("st:song:" + i, over, now);
            this.page.block(canvas, look, x, cy, w, rh, MenuLook.mix(look.modern ? -14934751 : -15066338, look.modern ? -14342613 : -14474200, lit));
            PxArt.icon(canvas, "music", x + look.u(8.0f), cy + (rh - look.u(13.0f)) / 2.0f, look.u(13.0f), true, -20163);
            Type.draw(canvas, HudMenu.fitBold(canvas, song.getName(), w - look.u(60.0f), look.u(11.0f)), x + look.u(28.0f), cy + rh / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(11.0f)), Type.Face.BOLD, look.u(11.0f), -1183762);
            float pb = look.u(20.0f);
            this.page.block(canvas, look, x + w - pb - look.u(6.0f), cy + (rh - pb) / 2.0f, pb, pb, MenuLook.mix(0x30FFFFFF, MenuLook.ACCENT, lit));
            PxArt.icon(canvas, "plus", x + w - pb - look.u(6.0f) + look.u(5.0f), cy + (rh - pb) / 2.0f + look.u(5.0f), look.u(10.0f), true, MenuLook.mix(-1183762, MenuLook.ON_ACCENT, lit));
            this.hits.add(Math.round(x), Math.round(cy), Math.round(w), Math.round(rh), new Runnable(){

                @Override
                public void run() {
                    StudioView.this.addMusic(song);
                }
            });
            cy += rh + look.u(4.0f);
        }
        float bh = look.u(28.0f);
        this.smallButton(canvas, look, x, cy + look.u(4.0f), w, bh, Lang.tr("rewind.studio.music_folder"), look.modern ? "mo-folder" : "folder", true, "st:musicdir", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                if (Rewind.openFile(MusicBank.folder())) {
                    StudioView.this.say(Lang.tr("rewind.studio.music_opened"));
                }
            }
        });
        return cy + bh + look.u(14.0f);
    }

    private void mediaCard(HudCanvas canvas, MenuLook look, final RewindPage.Item item, float x, float y, float w, float th, float h, int mouseX, int mouseY, long now) {
        PackCatalog.Picture picture;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("st:media:" + item.key(), over, now);
        this.page.block(canvas, look, x, y, w, h, MenuLook.mix(look.modern ? -14934751 : -15066338, look.modern ? -14342613 : -14474200, lit));
        float inset = look.u(4.0f);
        float tw = w - inset * 2.0f;
        float tth = th - inset;
        PackCatalog.Picture picture2 = item.replay ? this.page.replayCover(item.file) : (picture = item.clip == null ? null : this.page.cover(item.clip));
        if (picture == null || !this.page.draw(canvas, look, this.page.thumbs, "st:" + item.key(), picture, x + inset, y + inset, tw, tth, look.modern ? look.u(6.0f) : look.u(2.0f))) {
            this.page.block(canvas, look, x + inset, y + inset, tw, tth, -15724268);
        }
        if (item.duration > 0L) {
            String time = RewindPage.clock(item.duration);
            float size = look.u(9.5f);
            float bw = Type.width(canvas, time, Type.Face.BOLD, size) + look.u(8.0f);
            this.page.pill(canvas, look, x + inset + tw - bw - look.u(3.0f), y + inset + tth - look.u(17.0f), bw, look.u(14.0f), -872415232);
            Type.draw(canvas, time, x + inset + tw - bw - look.u(3.0f) + look.u(4.0f), y + inset + tth - look.u(10.0f) - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1);
        }
        if (item.replay) {
            this.page.badge(canvas, look, x + inset + look.u(3.0f), y + inset + look.u(3.0f), Lang.tr("rewind.badge.replay"), MenuLook.ACCENT, "rewind");
        }
        if (lit > 0.01f) {
            Gfx.pushAlpha(lit);
            float pb = look.u(26.0f);
            Gfx.circle(canvas, x + inset + tw / 2.0f, y + inset + tth / 2.0f, pb / 2.0f, -429996467);
            PxArt.icon(canvas, "plus", x + inset + tw / 2.0f - look.u(7.0f), y + inset + tth / 2.0f - look.u(7.0f), look.u(14.0f), true, MenuLook.ON_ACCENT);
            Gfx.popAlpha();
        }
        Type.draw(canvas, HudMenu.fitBold(canvas, item.title, w - look.u(10.0f), look.u(10.5f)), x + look.u(5.0f), y + th + look.u(6.0f), Type.Face.BOLD, look.u(10.5f), -1183762);
        String meta = item.replay ? Lang.tr("rewind.studio.pick_replay") : RewindPage.when(item.createdAt);
        Type.draw(canvas, HudMenu.fitBold(canvas, meta, w - look.u(10.0f), look.u(9.5f)), x + look.u(5.0f), y + th + look.u(20.0f), Type.Face.REGULAR, look.u(9.5f), item.replay ? MenuLook.ACCENT : -2131890194);
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                StudioView.this.addClip(item);
            }
        });
    }

    private float exportTab(HudCanvas canvas, MenuLook look, float x, float y, float w, int mouseX, int mouseY, long now) {
        boolean over;
        boolean running;
        float cy = this.heading(canvas, look, x, y, Lang.tr("rewind.studio.export_title"));
        cy = this.choice(canvas, look, x, cy, w, Lang.tr("rewind.studio.quality"), new String[]{Lang.tr("rewind.studio.q_orig"), "1080p", "720p", "480p"}, this.project.height == 0 ? 0 : (this.project.height >= 1080 ? 1 : (this.project.height >= 720 ? 2 : 3)), "st:x:size", mouseX, mouseY, now, new RewindPage.Pick(){

            @Override
            public void pick(int index) {
                StudioView.this.change();
                StudioView.this.project.height = index == 0 ? 0 : (index == 1 ? 1080 : (index == 2 ? 720 : 480));
                StudioView.this.changed();
            }
        });
        cy = this.choice(canvas, look, x, cy, w, Lang.tr("rewind.studio.shape"), new String[]{Lang.tr("rewind.studio.wide"), Lang.tr("rewind.studio.tall")}, this.project.tall ? 1 : 0, "st:x:shape", mouseX, mouseY, now, new RewindPage.Pick(){

            @Override
            public void pick(int index) {
                StudioView.this.change();
                StudioView.this.project.tall = index == 1;
                StudioView.this.changed();
            }
        });
        cy = this.choice(canvas, look, x, cy, w, Lang.tr("rewind.studio.fps"), new String[]{"30 FPS", "60 FPS"}, this.project.fps >= 60 ? 1 : 0, "st:x:fps", mouseX, mouseY, now, new RewindPage.Pick(){

            @Override
            public void pick(int index) {
                StudioView.this.change();
                StudioView.this.project.fps = index == 1 ? 60 : 30;
                StudioView.this.changed();
            }
        });
        cy = this.choice(canvas, look, x, cy, w, Lang.tr("rewind.studio.sound_kind"), new String[]{Lang.tr("rewind.studio.stereo"), Lang.tr("rewind.studio.mono"), Lang.tr("rewind.studio.silent")}, this.project.sound, "st:x:sound", mouseX, mouseY, now, new RewindPage.Pick(){

            @Override
            public void pick(int index) {
                StudioView.this.change();
                StudioView.this.project.sound = index;
                StudioView.this.changed();
            }
        });
        cy += look.u(6.0f);
        float bh = look.u(36.0f);
        float progress = this.exportProgress;
        boolean bl = running = progress >= 0.0f && progress < 1.0f && this.exported == null && this.exportProblem == null;
        if (running) {
            this.page.block(canvas, look, x, cy, w, bh, look.modern ? 0x14FFFFFF : -15855856);
            this.page.block(canvas, look, x, cy, Math.max(look.u(8.0f), w * progress), bh, -13665756);
            String label = Lang.tr("rewind.studio.exporting", Math.round(progress * 100.0f));
            float tw = Type.width(canvas, label, Type.Face.BOLD, look.u(12.0f));
            Type.draw(canvas, label, x + (w - tw) / 2.0f, cy + bh / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, look.u(12.0f)), Type.Face.BOLD, look.u(12.0f), -1183762);
            return cy + bh + look.u(10.0f);
        }
        boolean can = !this.project.pieces.isEmpty();
        boolean bl2 = over = can && Hits.over(mouseX, mouseY, Math.round(x), Math.round(cy), Math.round(w), Math.round(bh));
        if (!can) {
            Gfx.pushAlpha(0.45f);
        }
        look.button(canvas, x, cy, w, bh, Lang.tr("rewind.studio.export_go"), MenuLook.Kind.GREEN, this.menu.hover("st:go", over, now), false, look.u(13.0f));
        if (!can) {
            Gfx.popAlpha();
        } else {
            this.hits.add(Math.round(x), Math.round(cy), Math.round(w), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    StudioView.this.startExport();
                }
            });
        }
        cy += bh + look.u(10.0f);
        final File done = this.exported;
        if (done != null) {
            for (String line : RewindPage.wrap(canvas, Lang.tr("rewind.studio.exported", done.getName().replaceAll("(?i)\\.mov$", "")), w, look.u(11.0f), 3)) {
                Type.draw(canvas, line, x, cy, Type.Face.REGULAR, look.u(11.0f), -1460801554);
                cy += look.u(16.0f);
            }
            float hw = (w - look.u(6.0f)) / 2.0f;
            this.smallButton(canvas, look, x, cy += look.u(4.0f), hw, look.u(28.0f), Lang.tr("rewind.studio.export_open"), "play", true, "st:open", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    Rewind.openFile(done);
                }
            });
            this.smallButton(canvas, look, x + hw + look.u(6.0f), cy, hw, look.u(28.0f), Lang.tr("rewind.folder"), look.modern ? "mo-folder" : "folder", true, "st:dir", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    Rewind.folder();
                }
            });
            cy += look.u(36.0f);
        } else if (this.exportProblem != null) {
            Type.draw(canvas, Lang.tr("rewind.edit.failed"), x, cy, Type.Face.REGULAR, look.u(11.0f), -15043);
            cy += look.u(18.0f);
        }
        return cy;
    }

    private float choice(HudCanvas canvas, MenuLook look, float x, float y, float w, String label, String[] options, int current, String key, int mouseX, int mouseY, long now, RewindPage.Pick pick) {
        Type.draw(canvas, label, x, y, Type.Face.REGULAR, look.u(11.0f), -1460801554);
        this.page.segmented(canvas, look, x, y + look.u(16.0f), w, look.u(26.0f), options, current, key, mouseX, mouseY, now, pick);
        return y + look.u(52.0f);
    }

    void startExport() {
        final Project copy = this.project.copy();
        this.exportProgress = 0.0f;
        this.exported = null;
        this.exportProblem = null;
        this.playing = false;
        this.speaker.stop();
        Thread worker = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    StudioView.this.exported = ProjectExport.export(copy, new ProjectExport.Progress(){

                        @Override
                        public void progress(float done) {
                            StudioView.this.exportProgress = Math.min(0.99f, done);
                        }
                    });
                    StudioView.this.exportProgress = 1.0f;
                    Rewind.refreshClips(true);
                }
                catch (Exception failed) {
                    StudioView.this.exportProblem = failed.getMessage() == null ? "export" : failed.getMessage();
                    StudioView.this.exportProgress = -1.0f;
                }
            }
        }, "millida-montage-export");
        worker.setDaemon(true);
        worker.start();
    }

    float pxPerMs() {
        return this.laneW * this.zoom / Math.max(10000.0f, (float)this.project.duration() + 2000.0f);
    }

    float xOf(long millis) {
        return this.laneX + (float)millis * this.pxPerMs() - this.offset;
    }

    long msAt(float x) {
        return Math.max(0L, Math.min(this.project.duration(), (long)Math.round((x - this.laneX + this.offset) / this.pxPerMs())));
    }

    private void timeline(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        int i;
        this.page.block(canvas, look, x, y, w, h, look.modern ? -15461096 : -15461098);
        float headW = look.u(138.0f);
        this.laneX = x + headW;
        this.laneW = w - headW - look.u(10.0f);
        float maxOffset = Math.max(0.0f, this.laneW * this.zoom - this.laneW);
        if (this.playing) {
            float headX = this.xOf(this.playhead);
            if (headX > this.laneX + this.laneW * 0.85f) {
                this.offset = Math.min(maxOffset, this.offset + (headX - this.laneX - this.laneW * 0.4f));
            } else if (headX < this.laneX) {
                this.offset = Math.max(0.0f, this.offset - (this.laneX - headX) - this.laneW * 0.1f);
            }
        }
        this.offset = Math.max(0.0f, Math.min(this.offset, maxOffset));
        float pad = look.u(6.0f);
        this.rulerY = y + pad;
        float rulerH = look.u(20.0f);
        float[] heights = new float[]{look.u(46.0f), look.u(24.0f), look.u(30.0f), look.u(30.0f), look.u(30.0f)};
        float row = this.rulerY + rulerH + look.u(2.0f);
        for (int i2 = 0; i2 < 5; ++i2) {
            this.laneY[i2] = row;
            this.laneH[i2] = heights[i2];
            row += heights[i2] + look.u(3.0f);
        }
        this.timelineBottom = row;
        this.zoomButtons(canvas, look, x + pad, this.rulerY, headW - pad * 2.0f, rulerH, mouseX, mouseY, now);
        String[] names = new String[]{Lang.tr("rewind.studio.track_video"), Lang.tr("rewind.studio.track_text"), Lang.tr("rewind.studio.track_game"), Lang.tr("rewind.studio.track_voice"), Lang.tr("rewind.studio.track_music")};
        String[] icons = new String[]{"cam", "msg", "volume", "mic", "music"};
        for (int i3 = 0; i3 < 5; ++i3) {
            this.laneHead(canvas, look, i3, x + pad, this.laneY[i3], headW - pad * 2.0f, this.laneH[i3], names[i3], icons[i3], mouseX, mouseY, now);
            this.page.block(canvas, look, this.laneX, this.laneY[i3], this.laneW, this.laneH[i3], look.modern ? -15790061 : -15790063);
        }
        canvas.clip(Math.round(this.laneX), Math.round(this.rulerY), Math.round(this.laneX + this.laneW), Math.round(this.timelineBottom));
        this.ruler(canvas, look, rulerH);
        long start = 0L;
        for (i = 0; i < this.project.pieces.size(); ++i) {
            Project.Piece piece = this.project.pieces.get(i);
            long length = Project.millis(piece);
            float px = this.xOf(start);
            float pw = Math.max(look.u(6.0f), (float)length * this.pxPerMs());
            if (this.grab != 4 || this.grabIndex != i) {
                this.pieceBlock(canvas, look, i, piece, px, this.laneY[0], pw, this.laneH[0], mouseX, mouseY, now);
            }
            this.waveBlock(canvas, look, piece, "game", px, this.laneY[2], pw, this.laneH[2], this.project.muteGame ? 1616823885 : -10566067, piece.volume, i == this.selectedPiece);
            this.waveBlock(canvas, look, piece, "voice", px, this.laneY[3], pw, this.laneH[3], -11744784, piece.voice, i == this.selectedPiece);
            this.markers(canvas, look, piece, start);
            start += length;
        }
        for (i = 0; i < this.project.captions.size(); ++i) {
            Project.Caption caption = this.project.captions.get(i);
            this.captionBlock(canvas, look, i, caption, this.xOf(caption.start), this.laneY[1], Math.max(look.u(10.0f), (float)(caption.end - caption.start) * this.pxPerMs()), this.laneH[1]);
        }
        for (i = 0; i < this.project.music.size(); ++i) {
            Project.Music each = this.project.music.get(i);
            this.musicBlock(canvas, look, i, each, this.xOf(each.start), this.laneY[4], Math.max(look.u(10.0f), (float)each.length * this.pxPerMs()), this.laneH[4]);
        }
        if (this.grab == 4 && this.grabIndex >= 0 && this.grabIndex < this.project.pieces.size()) {
            Project.Piece piece = this.project.pieces.get(this.grabIndex);
            float pw = Math.max(look.u(6.0f), (float)Project.millis(piece) * this.pxPerMs());
            int target = this.dropIndex(mouseX);
            float dropX = this.xOf(this.project.start(target)) - (target > this.grabIndex ? pw : 0.0f);
            Gfx.rect(canvas, dropX - look.u(1.0f), this.laneY[0] - look.u(2.0f), look.u(3.0f), this.laneH[0] + look.u(4.0f), MenuLook.ACCENT);
            Gfx.pushAlpha(0.8f);
            this.pieceBlock(canvas, look, this.grabIndex, piece, (float)mouseX - (this.grabMouseX - this.grabX), this.laneY[0] - look.u(4.0f), pw, this.laneH[0], -100000, -100000, now);
            Gfx.popAlpha();
        }
        float headX = this.xOf(this.playhead);
        Gfx.rect(canvas, headX - look.u(1.0f), this.rulerY + look.u(4.0f), look.u(2.0f), this.timelineBottom - this.rulerY - look.u(4.0f), -1750963);
        this.page.dot(canvas, look, headX, this.rulerY + look.u(6.0f), look.u(5.0f), -1750963);
        canvas.unclip();
        if (this.project.pieces.isEmpty()) {
            String hint = Lang.tr("rewind.studio.timeline_empty");
            Type.draw(canvas, hint, this.laneX + look.u(10.0f), this.laneY[0] + this.laneH[0] / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, look.u(11.0f)), Type.Face.REGULAR, look.u(11.0f), -2131890194);
        }
    }

    private void zoomButtons(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        float b = h;
        this.iconTool(canvas, look, x, y, b, "minus", "st:zout", this.zoom > 1.0f, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.zoom = Math.max(1.0f, StudioView.this.zoom / 1.5f);
            }
        });
        this.iconTool(canvas, look, x + b + look.u(4.0f), y, b, "plus", "st:zin", this.zoom < 16.0f, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.zoom = Math.min(16.0f, StudioView.this.zoom * 1.5f);
            }
        });
        this.iconTool(canvas, look, x + (b + look.u(4.0f)) * 2.0f, y, b, "max", "st:zfit", this.zoom != 1.0f, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                StudioView.this.zoom = 1.0f;
                StudioView.this.offset = 0.0f;
            }
        });
    }

    private void laneHead(HudCanvas canvas, MenuLook look, final int lane, float x, float y, float w, float h, String name, String icon, int mouseX, int mouseY, long now) {
        boolean canAdd;
        this.page.block(canvas, look, x, y, w, h, look.modern ? -15066337 : -15132388);
        float i = look.u(12.0f);
        int tint = lane == 0 ? -8408321 : (lane == 1 ? -4883201 : (lane == 2 ? -10566067 : (lane == 3 ? -11744784 : -20163)));
        PxArt.icon(canvas, icon, x + look.u(6.0f), y + (h - i) / 2.0f, i, true, tint);
        float size = look.u(10.5f);
        Type.draw(canvas, HudMenu.fitBold(canvas, name, w - look.u(64.0f), size), x + look.u(22.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1460801554);
        float b = Math.min(h - look.u(6.0f), look.u(18.0f));
        float bx = x + w - b - look.u(3.0f);
        float by = y + (h - b) / 2.0f;
        boolean bl = canAdd = lane == 0 || lane == 4 || lane == 1 && !this.project.pieces.isEmpty();
        if (canAdd) {
            boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(b), Math.round(b));
            float lit = this.menu.hover("st:add:" + lane, over, now);
            this.page.block(canvas, look, bx, by, b, b, MenuLook.mix(-13665756, MenuLook.ACCENT, lit));
            PxArt.icon(canvas, "plus", bx + b * 0.22f, by + b * 0.22f, b * 0.56f, true, MenuLook.ON_ACCENT);
            this.hits.add(Math.round(bx), Math.round(by), Math.round(b), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    if (lane == 1) {
                        StudioView.this.addCaption();
                    } else {
                        StudioView.this.tab = 1;
                        StudioView.this.panelScroll = lane == 4 ? 100000 : 0;
                    }
                }
            });
            bx -= b + look.u(3.0f);
        }
        if (lane == 2 || lane == 3 || lane == 4) {
            boolean muted = lane == 2 ? this.project.muteGame : (lane == 3 ? this.project.muteVoice : this.project.muteMusic);
            boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(b), Math.round(b));
            float lit = this.menu.hover("st:mute:" + lane, over, now);
            this.page.block(canvas, look, bx, by, b, b, MenuLook.mix(muted ? 1357203533 : 0x18FFFFFF, 0x40FFFFFF, lit));
            PxArt.icon(canvas, muted ? "mute" : "volume", bx + b * 0.2f, by + b * 0.2f, b * 0.6f, true, muted ? -29553 : -1183762);
            this.hits.add(Math.round(bx), Math.round(by), Math.round(b), Math.round(b), new Runnable(){

                @Override
                public void run() {
                    StudioView.this.change();
                    if (lane == 2) {
                        StudioView.this.project.muteGame = !StudioView.this.project.muteGame;
                    } else if (lane == 3) {
                        StudioView.this.project.muteVoice = !StudioView.this.project.muteVoice;
                    } else {
                        StudioView.this.project.muteMusic = !StudioView.this.project.muteMusic;
                    }
                    StudioView.this.changed();
                }
            });
        }
    }

    private void ruler(HudCanvas canvas, MenuLook look, float h) {
        long duration = Math.max(10000L, this.project.duration() + 2000L);
        float perSecond = this.pxPerMs() * 1000.0f;
        long step = perSecond > look.u(70.0f) ? 1000L : (perSecond * 5.0f > look.u(70.0f) ? 5000L : (perSecond * 10.0f > look.u(70.0f) ? 10000L : 30000L));
        long minor = step / 5L;
        for (long t = 0L; t <= duration; t += minor) {
            float tx = this.xOf(t);
            if (tx < this.laneX - look.u(40.0f) || tx > this.laneX + this.laneW + look.u(4.0f)) continue;
            boolean major = t % step == 0L;
            Gfx.rect(canvas, tx, this.rulerY + h - (major ? look.u(7.0f) : look.u(4.0f)), look.u(1.0f), major ? look.u(7.0f) : look.u(4.0f), major ? 0x50FFFFFF : 0x24FFFFFF);
            if (!major) continue;
            Type.draw(canvas, RewindPage.clock(t), tx + look.u(3.0f), this.rulerY + look.u(1.0f), Type.Face.REGULAR, look.u(9.5f), -2131890194);
        }
    }

    private void markers(HudCanvas canvas, MenuLook look, Project.Piece piece, long pieceStart) {
        Mov.Info info = Project.info(piece.file);
        if (info == null) {
            return;
        }
        long fromMs = 0L;
        for (int i = 0; i < piece.from; ++i) {
            fromMs += (long)info.frameMillis(i);
        }
        long length = Project.millis(piece);
        for (Long mark : Markers.read(piece.file)) {
            long local = Math.round((double)(mark - fromMs) / (double)piece.speed);
            if (local < 0L || local > length) continue;
            float mx = this.xOf(pieceStart + local);
            Gfx.rect(canvas, mx - look.u(0.5f), this.laneY[0], look.u(1.5f), this.laneH[0], -1711291075);
            PxArt.icon(canvas, "flag", mx - look.u(1.0f), this.rulerY + look.u(10.0f), look.u(9.0f), false, -1);
        }
    }

    private void pieceBlock(HudCanvas canvas, MenuLook look, int index, Project.Piece piece, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        float size;
        boolean selected = index == this.selectedPiece;
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.menu.hover("st:piece:" + index, over, now);
        float pick = this.menu.motion().to("st:piecesel:" + index, selected ? 1.0f : 0.0f, now);
        this.page.block(canvas, look, x + look.u(1.0f), y, w - look.u(2.0f), h, MenuLook.mix(-13935478, -12747848, lit));
        float tile = h * 16.0f / 9.0f;
        int tiles = Math.max(1, (int)Math.ceil((w - look.u(2.0f)) / tile));
        int count = piece.to - piece.from;
        for (int t = 0; t < tiles && t < 32; ++t) {
            Object texture;
            float tx = x + look.u(1.0f) + (float)t * tile;
            if (tx > this.laneX + this.laneW || tx + tile < this.laneX) continue;
            int frameIndex = piece.from + Math.round((float)count * ((float)t / (float)Math.max(1, tiles)));
            PackCatalog.Picture thumb = this.page.frameThumb(piece.file, frameIndex - frameIndex % 15);
            float tw = Math.min(tile, x + w - look.u(1.0f) - tx);
            if (thumb == null || !(tw > look.u(4.0f)) || (texture = this.page.stripTextures.texture(canvas, piece.file.getPath() + "#" + (frameIndex - frameIndex % 15), thumb, this.page.frame, false, 0)) == null) continue;
            int scale = Math.max(1, canvas.guiScale());
            canvas.push();
            canvas.scale(1.0f / (float)scale);
            canvas.imageRegion(texture, Math.round(tx * (float)scale), Math.round(y * (float)scale), Math.round(tw * (float)scale), Math.round(h * (float)scale), PackCatalog.Shape.COVER.width, PackCatalog.Shape.COVER.height, 0, 0, Math.round((float)PackCatalog.Shape.COVER.width * tw / tile), PackCatalog.Shape.COVER.height, Gfx.fade(-637534209));
            canvas.pop();
        }
        String length = RewindPage.clock(Project.millis(piece));
        String tag = piece.speed != 1.0f ? length + "  " + StudioView.speedLabel(piece.speed) : length;
        float lw = Type.width(canvas, tag, Type.Face.BOLD, size = look.u(9.5f)) + look.u(8.0f);
        if (w > lw + look.u(6.0f)) {
            this.page.pill(canvas, look, x + look.u(4.0f), y + h - look.u(16.0f), lw, look.u(13.0f), -872415232);
            Type.draw(canvas, tag, x + look.u(8.0f), y + h - look.u(16.0f) + look.u(6.5f) - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1);
        }
        if (piece.fadeIn) {
            Gfx.rect(canvas, x + look.u(1.0f), y, look.u(3.0f), h, -855638017);
        }
        if (piece.fadeOut) {
            Gfx.rect(canvas, x + w - look.u(4.0f), y, look.u(3.0f), h, -855638017);
        }
        if (piece.styled()) {
            PxArt.icon(canvas, "sparkle", x + w - look.u(14.0f), y + look.u(3.0f), look.u(10.0f), true, -10179);
        }
        if (pick > 0.01f) {
            float radius;
            Gfx.pushAlpha(pick);
            float f = radius = look.modern ? look.u(6.0f) : look.u(2.0f);
            if (look.modern) {
                Gfx.outline(canvas, x, y - look.u(1.0f), w, h + look.u(2.0f), radius, look.u(2.0f), MenuLook.ACCENT);
            } else {
                Gfx.notchRing(canvas, x, y - look.u(1.0f), w, h + look.u(2.0f), radius, look.u(2.0f), MenuLook.ACCENT);
            }
            Gfx.rect(canvas, x, y + h / 2.0f - look.u(8.0f), look.u(4.0f), look.u(16.0f), MenuLook.ACCENT);
            Gfx.rect(canvas, x + w - look.u(4.0f), y + h / 2.0f - look.u(8.0f), look.u(4.0f), look.u(16.0f), MenuLook.ACCENT);
            Gfx.popAlpha();
        }
    }

    private void waveBlock(HudCanvas canvas, MenuLook look, Project.Piece piece, String kind, float x, float y, float w, float h, int colour, float volume, boolean selected) {
        if (!Waves.has(piece.file, kind)) {
            return;
        }
        int tint = colour & 0xFFFFFF;
        this.page.block(canvas, look, x + look.u(1.0f), y, w - look.u(2.0f), h, (selected ? 0x40000000 : 0x2A000000) | tint);
        float[] peaks = Waves.of(piece.file, kind);
        if (peaks == null) {
            return;
        }
        Mov.Info info = Project.info(piece.file);
        if (info == null) {
            return;
        }
        long skip = 0L;
        for (int f = 0; f < piece.from && f < info.frames(); ++f) {
            skip += (long)info.frameMillis(f);
        }
        float step = Math.max(look.u(1.5f), 1.0f / (float)Math.max(1, canvas.guiScale()));
        float left = Math.max(x, this.laneX);
        float right = Math.min(x + w, this.laneX + this.laneW);
        float mid = y + h / 2.0f;
        float gain = Math.min(1.6f, volume);
        int bar = 0xE6000000 | tint;
        for (float bx = left; bx < right; bx += step) {
            long local = Math.round((bx - x) / this.pxPerMs());
            long source = skip + (long)Math.round((float)local * piece.speed);
            int at = (int)(source / 20L);
            int span = Math.max(1, Math.round(step / this.pxPerMs() * piece.speed / 20.0f));
            float peak = 0.0f;
            for (int k = at; k < at + span && k < peaks.length; ++k) {
                if (k < 0) continue;
                peak = Math.max(peak, peaks[k]);
            }
            float bh = Math.max(look.u(1.0f), (h - look.u(4.0f)) * Math.min(1.0f, peak * gain));
            Gfx.rect(canvas, bx, mid - bh / 2.0f, Math.max(step * 0.7f, 1.0f / (float)Math.max(1, canvas.guiScale())), bh, bar);
        }
    }

    private void captionBlock(HudCanvas canvas, MenuLook look, int index, Project.Caption caption, float x, float y, float w, float h) {
        boolean selected = index == this.selectedCaption;
        this.page.block(canvas, look, x, y, w, h, selected ? -7450671 : -9748576);
        float size = look.u(10.0f);
        String words = HudMenu.fitBold(canvas, caption.text.isEmpty() ? "\u2026" : caption.text, w - look.u(10.0f), size);
        Type.draw(canvas, words, x + look.u(5.0f), y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1);
        if (selected) {
            Gfx.rect(canvas, x, y + h / 2.0f - look.u(6.0f), look.u(3.0f), look.u(12.0f), -1);
            Gfx.rect(canvas, x + w - look.u(3.0f), y + h / 2.0f - look.u(6.0f), look.u(3.0f), look.u(12.0f), -1);
        }
    }

    private void musicBlock(HudCanvas canvas, MenuLook look, int index, Project.Music each, float x, float y, float w, float h) {
        boolean selected = index == this.selectedMusic;
        int tint = 16757053;
        this.page.block(canvas, look, x, y, w, h, (selected ? 0x66000000 : 0x40000000) | tint);
        float[] peaks = Waves.music(each.file);
        if (peaks != null) {
            float step = Math.max(look.u(1.5f), 1.0f / (float)Math.max(1, canvas.guiScale()));
            float left = Math.max(x, this.laneX);
            float right = Math.min(x + w, this.laneX + this.laneW);
            float mid = y + h / 2.0f;
            for (float bx = left; bx < right; bx += step) {
                long source = each.from + (long)Math.round((bx - x) / this.pxPerMs());
                int at = (int)(source / 20L);
                float peak = at >= 0 && at < peaks.length ? peaks[at] : 0.0f;
                float bh = Math.max(look.u(1.0f), (h - look.u(4.0f)) * Math.min(1.0f, peak * each.volume));
                Gfx.rect(canvas, bx, mid - bh / 2.0f, Math.max(step * 0.7f, 1.0f / (float)Math.max(1, canvas.guiScale())), bh, 0xE6000000 | tint);
            }
        }
        float size = look.u(9.5f);
        String name = HudMenu.fitBold(canvas, each.file.getName(), w - look.u(10.0f), size);
        Type.draw(canvas, name, x + look.u(5.0f), y + look.u(2.0f), Type.Face.BOLD, size, -1);
        if (selected) {
            Gfx.rect(canvas, x, y + h / 2.0f - look.u(6.0f), look.u(3.0f), look.u(12.0f), -1);
            Gfx.rect(canvas, x + w - look.u(3.0f), y + h / 2.0f - look.u(6.0f), look.u(3.0f), look.u(12.0f), -1);
        }
    }

    int dropIndex(float mx) {
        long at = this.msAt(mx);
        long start = 0L;
        for (int i = 0; i < this.project.pieces.size(); ++i) {
            long length = Project.millis(this.project.pieces.get(i));
            if (at < start + length / 2L) {
                return i;
            }
            start += length;
        }
        return this.project.pieces.size();
    }

    boolean press(int mx, int my) {
        this.grabMouseX = mx;
        this.grabMouseY = my;
        if ((float)my < this.rulerY - this.look().u(2.0f) || (float)my > this.timelineBottom + this.look().u(2.0f) || (float)mx < this.laneX - this.look().u(4.0f) || (float)mx > this.laneX + this.laneW + this.look().u(4.0f)) {
            return false;
        }
        float edge = this.look().u(7.0f);
        if ((float)my < this.laneY[0]) {
            this.grab = 1;
            this.seek(this.msAt(mx));
            return true;
        }
        if ((float)my < this.laneY[1] - this.look().u(1.0f)) {
            long start = 0L;
            for (int i = 0; i < this.project.pieces.size(); ++i) {
                long length = Project.millis(this.project.pieces.get(i));
                float px0 = this.xOf(start);
                float px1 = this.xOf(start + length);
                if ((float)mx >= px0 - edge && (float)mx <= px1 + edge) {
                    this.unselect();
                    this.selectedPiece = i;
                    this.tab = 0;
                    this.grabIndex = i;
                    this.grabX = px0;
                    this.grabBefore = this.project.copy();
                    if (Math.abs((float)mx - px0) <= edge) {
                        this.grab = 2;
                    } else if (Math.abs((float)mx - px1) <= edge) {
                        this.grab = 3;
                    } else {
                        this.grab = 4;
                        this.seek(this.msAt(mx));
                    }
                    this.grabX = this.grab == 4 ? px0 : (float)mx;
                    return true;
                }
                start += length;
            }
            this.unselect();
            this.grab = 1;
            this.seek(this.msAt(mx));
            return true;
        }
        if ((float)my < this.laneY[2] - this.look().u(1.0f)) {
            for (int i = this.project.captions.size() - 1; i >= 0; --i) {
                Project.Caption caption = this.project.captions.get(i);
                float cx0 = this.xOf(caption.start);
                float cx1 = this.xOf(caption.end);
                if (!((float)mx >= cx0 - edge) || !((float)mx <= cx1 + edge)) continue;
                this.unselect();
                this.selectedCaption = i;
                this.tab = 0;
                this.grabIndex = i;
                this.grabX = mx;
                this.grabBefore = this.project.copy();
                this.grab = Math.abs((float)mx - cx0) <= edge ? 5 : (Math.abs((float)mx - cx1) <= edge ? 6 : 7);
                return true;
            }
            this.unselect();
            return true;
        }
        if ((float)my >= this.laneY[4] - this.look().u(1.0f)) {
            for (int i = this.project.music.size() - 1; i >= 0; --i) {
                Project.Music each = this.project.music.get(i);
                float cx0 = this.xOf(each.start);
                float cx1 = this.xOf(each.start + each.length);
                if (!((float)mx >= cx0 - edge) || !((float)mx <= cx1 + edge)) continue;
                this.unselect();
                this.selectedMusic = i;
                this.tab = 0;
                this.grabIndex = i;
                this.grabX = mx;
                this.grabBefore = this.project.copy();
                this.grab = Math.abs((float)mx - cx0) <= edge ? 8 : (Math.abs((float)mx - cx1) <= edge ? 9 : 10);
                return true;
            }
            this.unselect();
            return true;
        }
        long start = 0L;
        for (int i = 0; i < this.project.pieces.size(); ++i) {
            long length = Project.millis(this.project.pieces.get(i));
            if ((float)mx >= this.xOf(start) && (float)mx <= this.xOf(start + length)) {
                this.unselect();
                this.selectedPiece = i;
                this.tab = 0;
            }
            start += length;
        }
        this.grab = 1;
        this.seek(this.msAt(mx));
        return true;
    }

    boolean move(int mx, int my) {
        this.grabMouseX = mx;
        this.grabMouseY = my;
        if (this.grab == 0) {
            return false;
        }
        if (this.grab == 11) {
            this.moveSlider(mx);
            return true;
        }
        if (this.grab == 1) {
            this.seek(this.msAt(mx));
            return true;
        }
        if (this.grab == 4) {
            return true;
        }
        if (this.grab == 2 || this.grab == 3) {
            Project.Piece piece = this.project.pieces.get(this.grabIndex);
            Mov.Info info = Project.info(piece.file);
            if (info == null) {
                return true;
            }
            float msPerFrame = (float)info.durationMillis / (float)Math.max(1, info.frames());
            int frames = Math.round(((float)mx - this.grabX) / this.pxPerMs() * piece.speed / Math.max(1.0f, msPerFrame));
            Project.Piece before = this.grabBefore.pieces.get(this.grabIndex);
            if (this.grab == 2) {
                piece.from = Math.max(0, Math.min(before.from + frames, piece.to - 5));
            } else {
                piece.to = Math.min(info.frames() - 1, Math.max(before.to + frames, piece.from + 5));
            }
            this.soundStale = true;
            return true;
        }
        long delta = Math.round(((float)mx - this.grabX) / this.pxPerMs());
        if (this.grab == 10 || this.grab == 8 || this.grab == 9) {
            Project.Music each = this.project.music.get(this.grabIndex);
            Project.Music before = this.grabBefore.music.get(this.grabIndex);
            long total = Math.max(before.from + before.length, MusicBank.knownMillis(each.file));
            if (this.grab == 10) {
                each.start = Math.max(0L, before.start + delta);
            } else if (this.grab == 8) {
                long shift = Math.max(-before.from, Math.min(delta, before.length - 500L));
                each.start = Math.max(0L, before.start + shift);
                each.from = before.from + shift;
                each.length = before.length - shift;
            } else {
                each.length = Math.max(500L, Math.min(total - before.from, before.length + delta));
            }
            this.soundStale = true;
            return true;
        }
        Project.Caption caption = this.project.captions.get(this.grabIndex);
        Project.Caption before = this.grabBefore.captions.get(this.grabIndex);
        long duration = Math.max(this.project.duration(), 1000L);
        if (this.grab == 5) {
            caption.start = Math.max(0L, Math.min(before.start + delta, caption.end - 300L));
        } else if (this.grab == 6) {
            caption.end = Math.min(duration, Math.max(before.end + delta, caption.start + 300L));
        } else {
            long start;
            long length = before.end - before.start;
            caption.start = start = Math.max(0L, Math.min(before.start + delta, duration - length));
            caption.end = start + length;
        }
        return true;
    }

    void release() {
        if (this.grab == 11) {
            this.slider = null;
            this.grab = 0;
            this.changed();
            return;
        }
        if (this.grab == 4 && this.grabBefore != null) {
            int from;
            int to;
            int target = this.dropIndex(this.grabMouseX);
            int n = to = target > (from = this.grabIndex) ? target - 1 : target;
            if (to != from && Math.abs(this.grabMouseY - this.laneY[0]) < this.look().u(120.0f)) {
                Project.Piece piece = this.project.pieces.remove(from);
                this.project.pieces.add(Math.max(0, Math.min(this.project.pieces.size(), to)), piece);
                this.selectedPiece = Math.max(0, Math.min(this.project.pieces.size() - 1, to));
                this.undo.push(this.grabBefore);
                this.redo.clear();
                this.changed();
            }
            this.grab = 0;
            this.grabBefore = null;
            return;
        }
        if (this.grab != 0 && this.grab != 1 && this.grabBefore != null) {
            this.undo.push(this.grabBefore);
            this.redo.clear();
            this.changed();
        }
        this.grab = 0;
        this.grabBefore = null;
    }

    private boolean overPanel(int mx, int my) {
        return (float)mx >= this.panelX && (float)mx <= this.panelX + this.panelW && (float)my >= this.panelY && (float)my <= this.panelY + this.panelH;
    }

    private boolean overTimeline(int my) {
        return (float)my >= this.rulerY && (float)my <= this.timelineBottom;
    }

    private int panelNotch() {
        return this.look().ui(48.0f);
    }

    int wheelStep(int mx, int my) {
        if (this.overPanel(mx, my)) {
            return this.panelMax > 0 ? this.panelNotch() : 0;
        }
        return this.overTimeline(my) ? 0 : -1;
    }

    boolean scroll(int mx, int my, double amount) {
        if (this.overPanel(mx, my)) {
            this.panelScroll = Math.max(0, Math.min(this.panelMax, this.panelScroll + (amount > 0.0 ? -1 : 1) * this.panelNotch()));
            return true;
        }
        if (this.overTimeline(my)) {
            this.offset += (float)(amount > 0.0 ? -1 : 1) * this.look().u(90.0f);
            return true;
        }
        return false;
    }

    boolean typing() {
        return this.renaming || this.editingCaption;
    }

    boolean type(char character) {
        if (!this.typing() || character < ' ' || this.text.length() >= 80) {
            return this.typing();
        }
        this.text.append(character);
        this.applyText();
        return true;
    }

    boolean backspace() {
        if (!this.typing()) {
            return false;
        }
        if (this.text.length() > 0) {
            this.text.setLength(this.text.length() - 1);
        }
        this.applyText();
        return true;
    }

    private void applyText() {
        if (this.editingCaption && this.selectedCaption >= 0 && this.selectedCaption < this.project.captions.size()) {
            this.project.captions.get((int)this.selectedCaption).text = this.text.toString();
        }
    }

    boolean key(int code, boolean enter) {
        if (this.typing()) {
            if (enter) {
                this.finishText();
            }
            return true;
        }
        if (code == 32 || code == 57) {
            this.togglePlay();
            return true;
        }
        if (code == 261 || code == 211) {
            this.deleteSelected();
            return true;
        }
        if (code == 263 || code == 203) {
            this.seek(this.playhead - 1000L);
            return true;
        }
        if (code == 262 || code == 205) {
            this.seek(this.playhead + 1000L);
            return true;
        }
        return false;
    }

    void finishText() {
        String wanted;
        if (this.renaming && !(wanted = this.text.toString().trim()).isEmpty()) {
            this.project.name = wanted;
        }
        this.renaming = false;
        this.editingCaption = false;
        this.changed();
    }

    boolean back() {
        if (this.typing()) {
            this.finishText();
            return true;
        }
        if (this.selectedPiece >= 0 || this.selectedCaption >= 0 || this.selectedMusic >= 0) {
            this.unselect();
            return true;
        }
        this.page.closeStudio();
        return true;
    }

    void close() {
        if (!this.project.pieces.isEmpty() || this.project.file != null) {
            this.saveOrSay();
        }
        this.closed = true;
        this.speaker.close();
        this.page.projectsAt = 0L;
    }

    static final class Slider {
        final String key;
        final float x;
        final float w;
        final float min;
        final float max;
        final Setter setter;

        Slider(String key, float x, float w, float min, float max, Setter setter) {
            this.key = key;
            this.x = x;
            this.w = w;
            this.min = min;
            this.max = max;
            this.setter = setter;
        }
    }

    static interface Setter {
        public void set(float var1);
    }
}

