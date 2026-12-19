/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.scene.BlockStage;
import net.millida.core.hud.visual.scene.ButtonCascade;
import net.millida.core.hud.visual.scene.FlatScene;
import net.millida.core.hud.visual.scene.Lobby;
import net.millida.core.hud.visual.scene.SceneCamera;
import net.millida.core.hud.visual.scene.SceneQuality;
import net.millida.core.hud.visual.scene.SceneShot;
import net.millida.core.hud.visual.scene.SceneStyle;
import net.millida.core.hud.visual.scene.WorldMemory;
import net.millida.core.platform.ModLogger;

public final class SceneBackdrop {
    static final long REAPPEAR_NANOS = 400000000L;
    static final long FADE_NANOS = 450000000L;
    static final int LOADING = -15396822;
    static final int DEFAULT_IDLE_FPS = 15;
    private static final long FRAME_SLACK_NANOS = 2000000L;
    private static final SceneBackdrop SHARED = new SceneBackdrop(System.nanoTime());
    private final long origin;
    private final SceneCamera camera;
    private final ButtonCascade cascade = new ButtonCascade();
    private final Map<SceneStyle, Lobby> lobbies = new EnumMap<SceneStyle, Lobby>(SceneStyle.class);
    private final Set<SceneStyle> laying = EnumSet.noneOf(SceneStyle.class);
    private final Set<SceneStyle> broken = EnumSet.noneOf(SceneStyle.class);
    private volatile SceneQuality quality = SceneQuality.MEDIUM;
    private volatile int idleFps = 15;
    private volatile boolean parallax = true;
    private volatile SceneStyle style = SceneStyle.CAVE;
    private boolean stageFailed;
    private boolean offered;
    private SceneStyle shownStyle;
    private long renderedAt;
    private long lastDrawAt;
    private long shownAt = -1L;
    private int worldRevision = -1;
    private volatile long askedAt;
    private volatile float onScreen;
    private static volatile boolean motion = true;
    private static volatile SceneStyle choice;
    private static volatile boolean turning;
    private static volatile SceneShot menuShot;

    SceneBackdrop(long origin) {
        this.origin = origin;
        this.camera = new SceneCamera(origin);
    }

    public static void choice(SceneStyle style) {
        choice = style;
    }

    public static void motion(boolean on) {
        motion = on;
    }

    public static boolean motion() {
        return motion;
    }

    public static void menuShot(SceneShot shot) {
        menuShot = shot;
    }

    public static void turning(boolean on) {
        turning = on;
    }

    public static boolean turning() {
        return turning;
    }

    public static SceneBackdrop shared() {
        return SHARED;
    }

    public boolean draw(HudCanvas canvas, int guiWidth, int guiHeight, int windowWidth, int windowHeight, SceneShot shot, float mouseX, float mouseY) {
        return this.draw(null, canvas, guiWidth, guiHeight, windowWidth, windowHeight, shot, mouseX, mouseY);
    }

    public float bare() {
        long asked = this.askedAt;
        if (asked == 0L || System.nanoTime() - asked > 400000000L) {
            return 0.0f;
        }
        return 1.0f - this.onScreen;
    }

    public boolean draw(BlockStage stage, HudCanvas canvas, int guiWidth, int guiHeight, int windowWidth, int windowHeight, SceneShot shot, float mouseX, float mouseY) {
        this.onScreen = 0.0f;
        this.askedAt = System.nanoTime();
        return this.drawScene(stage, canvas, guiWidth, guiHeight, windowWidth, windowHeight, shot, mouseX, mouseY);
    }

    private boolean drawScene(BlockStage stage, HudCanvas canvas, int guiWidth, int guiHeight, int windowWidth, int windowHeight, SceneShot shot, float mouseX, float mouseY) {
        boolean drawn;
        int state;
        this.offer();
        if (canvas == null || guiWidth <= 0 || guiHeight <= 0 || !HudHooks.active("menu_scene")) {
            return false;
        }
        this.settings();
        SceneStyle wanted = this.style;
        if (!wanted.flat() && (stage == null || this.stageFailed)) {
            return false;
        }
        long now = System.nanoTime();
        if (now - this.lastDrawAt > 400000000L) {
            this.shownAt = -1L;
        }
        this.lastDrawAt = now;
        if (wanted == SceneStyle.WORLD) {
            this.forgetOldWorld();
        }
        if (wanted != this.shownStyle) {
            this.shownStyle = wanted;
            this.shownAt = -1L;
        }
        if (wanted.flat()) {
            if (this.shownAt < 0L) {
                this.shownAt = now;
            }
            float shown = Math.min(1.0f, (float)(now - this.shownAt) / 4.5E8f);
            FlatScene.draw(wanted, canvas, guiWidth, guiHeight, (float)(now - this.origin) / 1.0E9f, this.parallax ? mouseX : 0.0f, this.parallax ? mouseY : 0.0f, mouseX, mouseY, shown, this.quality);
            this.onScreen = shown;
            return true;
        }
        Lobby lobby = this.lobby(wanted);
        if (lobby == null) {
            if (this.isBroken(wanted)) {
                return false;
            }
            canvas.fill(0, 0, guiWidth, guiHeight, -15396822);
            return true;
        }
        try {
            state = stage.prepare(lobby.scene);
        }
        catch (RuntimeException failure) {
            state = 2;
            SceneBackdrop.warn("Menu block scene could not be built, the game's menu background is back: " + failure);
        }
        if (state == 2) {
            this.stageFailed = true;
            return false;
        }
        if (state == 1) {
            canvas.fill(0, 0, guiWidth, guiHeight, -15396822);
            return true;
        }
        this.camera.use(lobby, now);
        if (shot == null) {
            shot = menuShot;
        }
        this.camera.aim(shot == null && this.camera.shot() == null ? SceneShot.TITLE : shot, now);
        this.camera.mouse(-mouseX, mouseY, this.parallax && !turning);
        boolean spinning = lobby.still() && motion;
        int fps = spinning || this.camera.moving(now) ? this.quality.movingFps : this.idleFps;
        boolean fresh = this.renderedAt == 0L || this.shownAt < 0L || now - this.renderedAt >= 1000000000L / (long)Math.max(1, fps) - 2000000L;
        float fade = this.shownAt < 0L ? 0.0f : Math.min(1.0f, (float)(now - this.shownAt) / 4.5E8f);
        BlockStage.BlockView view = new BlockStage.BlockView(this.camera.pose(now), (float)(now - this.origin) / 1.0E9f, this.quality.scaleFor(windowWidth, windowHeight), fade, fresh, windowWidth, windowHeight);
        try {
            drawn = stage.render(lobby.scene, view);
        }
        catch (RuntimeException failure) {
            drawn = false;
            SceneBackdrop.warn("Menu block scene stopped, the game's menu background is back: " + failure);
        }
        if (!drawn) {
            this.stageFailed = true;
            return false;
        }
        if (fresh) {
            this.renderedAt = now;
        }
        if (this.shownAt < 0L) {
            this.shownAt = now;
        }
        this.onScreen = fade;
        return true;
    }

    public boolean cascading(Object screen, int buttons) {
        long now = System.nanoTime();
        this.cascade.enter(screen, now);
        if (this.shownAt >= 0L) {
            this.cascade.ready(now);
        }
        return this.cascade.running(buttons, now);
    }

    public boolean releaseButtons(Object screen) {
        return this.cascade.abandon(screen);
    }

    public float buttonAlpha(int rank) {
        return this.cascade.alpha(rank, System.nanoTime());
    }

    private synchronized void forgetOldWorld() {
        int now = WorldMemory.revision();
        if (now != this.worldRevision && !this.laying.contains(SceneStyle.WORLD)) {
            this.worldRevision = now;
            this.lobbies.remove(SceneStyle.WORLD);
            this.broken.remove(SceneStyle.WORLD);
        }
    }

    private synchronized boolean isBroken(SceneStyle wanted) {
        return this.broken.contains(wanted);
    }

    private synchronized Lobby lobby(final SceneStyle wanted) {
        Lobby found = this.lobbies.get(wanted);
        if (found != null || this.broken.contains(wanted) || this.laying.contains(wanted)) {
            return found;
        }
        this.laying.add(wanted);
        Thread thread = new Thread(new Runnable(){

            @Override
            public void run() {
                SceneBackdrop.this.lay(wanted);
            }
        }, "FabiClient menu scene layout");
        thread.setDaemon(true);
        thread.setPriority(Math.max(1, 3));
        thread.start();
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void lay(SceneStyle wanted) {
        try {
            Lobby laid = Lobby.create(wanted);
            SceneBackdrop sceneBackdrop = this;
            synchronized (sceneBackdrop) {
                this.lobbies.put(wanted, laid);
                this.laying.remove(wanted);
            }
        }
        catch (RuntimeException failure) {
            SceneBackdrop sceneBackdrop = this;
            synchronized (sceneBackdrop) {
                this.broken.add(wanted);
                this.laying.remove(wanted);
            }
            SceneBackdrop.warn("Menu block scene " + wanted + " layout failed: " + failure);
        }
    }

    private static void warn(String message) {
        ModLogger log = HudHooks.logger();
        if (log != null) {
            log.warn(message);
        }
    }

    private void offer() {
        if (!this.offered && HudHooks.started()) {
            HudHooks.provide("menu_scene");
            this.offered = true;
        }
    }

    private void settings() {
        ModuleState state = HudHooks.state("menu_scene");
        if (state == null) {
            return;
        }
        this.quality = SceneQuality.of(state.text("quality"));
        SceneStyle picked = choice;
        this.style = picked != null ? picked : SceneStyle.of(state.text("style"));
        int fps = state.integer("idle_fps");
        this.idleFps = fps <= 0 ? 15 : Math.max(5, Math.min(60, fps));
        this.parallax = state.bool("parallax");
    }
}

