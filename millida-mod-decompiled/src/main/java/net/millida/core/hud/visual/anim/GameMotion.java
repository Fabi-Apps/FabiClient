/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.anim;

import java.lang.ref.WeakReference;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.OverlayCover;
import net.millida.core.hud.modules.impl.visuals.Animations;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.visual.anim.Appear;
import net.millida.core.hud.visual.anim.Hops;
import net.millida.core.hud.visual.anim.Perspective;
import net.millida.core.hud.visual.anim.Poses;
import net.millida.core.hud.visual.anim.ScreenShards;
import net.millida.core.hud.visual.anim.Tween;
import net.millida.core.hud.visual.fx.FxScene;

public final class GameMotion {
    public static final String ID = "animations";
    static final long PERSPECTIVE_MS = 260L;
    static final long HOTBAR_MS = 120L;
    static final long BOB_MS = 220L;
    static final long SCREEN_MS = 180L;
    static final long SCREEN_CINEMA_MS = 380L;
    static final long SCREEN_SHARDS_MS = 460L;
    static final long CHAT_MS = 200L;
    static final long CHAT_OPEN_MS = 160L;
    static final long TAB_MS = 180L;
    static final long TITLE_MS = 260L;
    static final long BOSS_MS = 220L;
    static final long SCOREBOARD_MS = 240L;
    private static final Perspective PERSPECTIVE = new Perspective();
    private static final Tween SLOT = new Tween(0.0f, true);
    private static final Appear BOB = new Appear();
    private static final Appear SCREEN = new Appear();
    private static final Tween CHAT = new Tween(0.0f, false);
    private static final Appear CHAT_OPEN = new Appear();
    private static final Appear TAB = new Appear();
    private static final Appear TITLE = new Appear();
    private static final Appear BOSS = new Appear();
    private static final Appear SCOREBOARD = new Appear();
    private static int slot = -1;
    private static WeakReference<Object> screen = new WeakReference<Object>(null);
    private static WeakReference<Object> chatScreen = new WeakReference<Object>(null);
    private static WeakReference<Object> objective = new WeakReference<Object>(null);
    private static int bosses;

    private GameMotion() {
    }

    public static long now() {
        return System.nanoTime() / 1000000L;
    }

    static Animations module() {
        Hud hud = HudHooks.hud();
        if (hud == null || !hud.active(ID) || FxScene.lowQuality()) {
            return null;
        }
        HudModule module = hud.registry().get(ID);
        return module instanceof Animations ? (Animations)module : null;
    }

    private static boolean on(Animations module, BoolSetting part) {
        return module != null && (Boolean)part.get() != false;
    }

    public static long scaled(long base, int percent) {
        return base * 100L / (long)Math.max(1, percent);
    }

    private static long length(long base, IntSetting speed) {
        return GameMotion.scaled(base, (Integer)speed.get());
    }

    public static void cameraView(int view) {
        Animations module;
        if (!GameMotion.on(module, (module = GameMotion.module()) == null ? null : module.perspective)) {
            PERSPECTIVE.reset();
            return;
        }
        PERSPECTIVE.update(view, GameMotion.now(), GameMotion.length(260L, module.perspectiveSpeed));
    }

    public static boolean cameraDetached(boolean detached) {
        return detached || PERSPECTIVE.detached(GameMotion.now());
    }

    public static boolean cameraMirrored(boolean mirrored) {
        return !PERSPECTIVE.moving(GameMotion.now()) && mirrored;
    }

    public static boolean cameraMoving() {
        return PERSPECTIVE.moving(GameMotion.now());
    }

    public static boolean handHidden() {
        return PERSPECTIVE.detached(GameMotion.now());
    }

    public static float cameraYaw(float yaw) {
        return Perspective.yaw(yaw, PERSPECTIVE.orbit(GameMotion.now()));
    }

    public static float cameraPitch(float pitch) {
        return Perspective.pitch(pitch, PERSPECTIVE.orbit(GameMotion.now()));
    }

    public static float cameraDistance(float full) {
        return full * PERSPECTIVE.distance(GameMotion.now());
    }

    public static float hotbarSlot(int selected) {
        Animations module = GameMotion.module();
        long now = GameMotion.now();
        if (!GameMotion.on(module, module == null ? null : module.hotbar)) {
            slot = -1;
            SLOT.jump(selected);
            BOB.finish();
            return selected;
        }
        if (slot == -1) {
            SLOT.jump(selected);
        } else if (selected != slot) {
            SLOT.to(selected, now, GameMotion.length(120L, module.hotbarSpeed));
            if (((Boolean)module.hotbarBob.get()).booleanValue()) {
                BOB.start(now, GameMotion.length(220L, module.hotbarSpeed));
            }
        }
        slot = selected;
        return SLOT.value(now);
    }

    public static float itemLift(int index) {
        if (index != slot) {
            return 0.0f;
        }
        return Hops.lift(BOB.running(GameMotion.now()) ? BOB.progress(GameMotion.now()) : 1.0f);
    }

    public static float[] screenPose(Object current) {
        Animations module = GameMotion.module();
        long now = GameMotion.now();
        if (!GameMotion.on(module, module == null ? null : module.screens) || current == null) {
            return null;
        }
        Animations.ScreenStyle style = (Animations.ScreenStyle)module.screenStyle.get();
        if (screen.get() != current) {
            screen = new WeakReference<Object>(current);
            SCREEN.start(now, GameMotion.length(GameMotion.screenLength(style), module.screenSpeed));
        }
        if (!SCREEN.running(now)) {
            return null;
        }
        return Poses.screen(SCREEN.progress(now), style);
    }

    static long screenLength(Animations.ScreenStyle style) {
        if (style == Animations.ScreenStyle.CINEMA) {
            return 380L;
        }
        return style == Animations.ScreenStyle.SHARDS ? 460L : 180L;
    }

    public static void screenOverlay(Object current, HudCanvas canvas, int width, int height) {
        Animations module = GameMotion.module();
        long now = GameMotion.now();
        if (!GameMotion.on(module, module == null ? null : module.screens) || current == null || canvas == null || screen.get() != current || !SCREEN.running(now)) {
            return;
        }
        Animations.ScreenStyle style = (Animations.ScreenStyle)module.screenStyle.get();
        if (style == Animations.ScreenStyle.SHARDS) {
            ScreenShards.shatter(canvas, width, height, SCREEN.linear(now));
        } else if (style == Animations.ScreenStyle.CINEMA) {
            ScreenShards.letterbox(canvas, width, height, SCREEN.progress(now));
        }
    }

    public static void chatLines(int added, float lineHeight) {
        Animations module;
        if (!GameMotion.on(module, (module = GameMotion.module()) == null ? null : module.chat) || added <= 0) {
            return;
        }
        long now = GameMotion.now();
        float from = CHAT.value(now) + (float)added * lineHeight;
        CHAT.jump(from);
        CHAT.to(0.0f, now, GameMotion.length(200L, module.chatSpeed));
    }

    public static float chatOffset() {
        return GameMotion.module() == null ? 0.0f : CHAT.value(GameMotion.now());
    }

    public static float chatOpenOffset(Object current) {
        Animations module = GameMotion.module();
        long now = GameMotion.now();
        if (!GameMotion.on(module, module == null ? null : module.chat)) {
            return 0.0f;
        }
        if (chatScreen.get() != current) {
            chatScreen = new WeakReference<Object>(current);
            CHAT_OPEN.start(now, GameMotion.length(160L, module.chatSpeed));
        }
        return 14.0f * (1.0f - CHAT_OPEN.progress(now));
    }

    public static void tabShown(boolean visible, boolean was) {
        Animations module = GameMotion.module();
        if (visible && !was && GameMotion.on(module, module == null ? null : module.tab)) {
            TAB.start(GameMotion.now(), GameMotion.length(180L, module.overlaySpeed));
        }
    }

    public static float[] tabPose() {
        return GameMotion.pose(TAB, GameMotion.module() == null ? null : GameMotion.module().tab, 1.0f, 0.0f);
    }

    public static void titleShown() {
        OverlayCover.title(OverlayCover.now());
        Animations module = GameMotion.module();
        if (GameMotion.on(module, module == null ? null : module.titles)) {
            TITLE.start(GameMotion.now(), GameMotion.length(260L, module.overlaySpeed));
        }
    }

    public static float titleScale() {
        float[] pose = GameMotion.pose(TITLE, GameMotion.module() == null ? null : GameMotion.module().titles, 1.0f, 0.0f);
        return pose == null ? 1.0f : pose[0];
    }

    public static float bossOffset(int count) {
        OverlayCover.reportBossBars(count, OverlayCover.now());
        Animations module = GameMotion.module();
        if (!GameMotion.on(module, module == null ? null : module.bossBar)) {
            bosses = count;
            return 0.0f;
        }
        if (count > bosses) {
            BOSS.start(GameMotion.now(), GameMotion.length(220L, module.overlaySpeed));
        }
        bosses = count;
        return BOSS.running(GameMotion.now()) ? -14.0f * (1.0f - BOSS.progress(GameMotion.now())) : 0.0f;
    }

    public static float scoreboardOffset(Object current) {
        Animations module;
        if (!GameMotion.on(module, (module = GameMotion.module()) == null ? null : module.scoreboard)) {
            objective = new WeakReference<Object>(current);
            return 0.0f;
        }
        if (objective.get() != current) {
            objective = new WeakReference<Object>(current);
            SCOREBOARD.start(GameMotion.now(), GameMotion.length(240L, module.overlaySpeed));
        }
        return SCOREBOARD.running(GameMotion.now()) ? 40.0f * (1.0f - SCOREBOARD.progress(GameMotion.now())) : 0.0f;
    }

    private static float[] pose(Appear appear, BoolSetting part, float scaleFrom, float dropFrom) {
        long now = GameMotion.now();
        if (part == null || !((Boolean)part.get()).booleanValue() || !appear.running(now)) {
            return null;
        }
        float p = appear.progress(now);
        return new float[]{scaleFrom + (1.0f - scaleFrom) * p, dropFrom * (1.0f - p)};
    }
}

