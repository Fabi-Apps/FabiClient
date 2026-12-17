/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scan;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.Glow;
import net.millida.core.hud.visual.scan.SonarLook;
import net.millida.core.hud.visual.scan.SonarWave;
import net.millida.core.hud.visual.scan.SurfaceProbe;

public final class SonarEffects {
    public static final String BOTH = "both";
    public static final String FRAME = "frame";
    public static final String FILL = "fill";
    static final float BASE_SPEED = 8.0f;
    static final float SPEED_PER_STEP = 3.0f;
    static final float FADE_PER_STEP = 0.4f;
    private static final SonarWave WAVE = new SonarWave();
    private static final SonarLook LOOK = new SonarLook();
    private static final float[] OUT = new float[294912];

    private SonarEffects() {
    }

    public static int build(double cameraX, double cameraY, double cameraZ, double playerX, double playerY, double playerZ, long wall, SurfaceProbe probe) {
        ModuleState state = SonarEffects.active();
        if (state == null) {
            WAVE.reset();
            return 0;
        }
        SonarEffects.read(LOOK, state);
        int quads = WAVE.build(LOOK, cameraX, cameraY, cameraZ, playerX, playerY, playerZ, wall, probe);
        Glow.translucent(WAVE.vertices(), quads, OUT);
        return quads;
    }

    public static boolean wantsHits() {
        ModuleState state = SonarEffects.active();
        return state != null && state.bool("onHit");
    }

    public static void hit() {
        if (SonarEffects.wantsHits()) {
            WAVE.pulse();
        }
    }

    public static void menuOpened() {
        ModuleState state = SonarEffects.active();
        if (state != null && state.bool("onMenu")) {
            WAVE.pulse();
        }
    }

    private static ModuleState active() {
        return HudHooks.active("sonar") ? HudHooks.state("sonar") : null;
    }

    public static float[] vertices() {
        return OUT;
    }

    static SonarLook read(SonarLook look, ModuleState state) {
        look.color = state.integer("color");
        look.color2 = state.integer("color2");
        look.radius = state.integer("radius");
        look.speed = 8.0f + (float)state.integer("speed") * 3.0f;
        look.interval = state.integer("interval");
        look.onJump = state.bool("onJump");
        look.strength = (float)state.integer("strength") / 100.0f;
        look.power = (float)state.integer("power") / 100.0f;
        look.size = (float)state.integer("size") / 100.0f;
        look.band = state.integer("band");
        look.fade = (float)state.integer("fade") * 0.4f;
        look.height = state.integer("height");
        look.style = SonarEffects.style(state.text("style"));
        return look;
    }

    static int style(String id) {
        if (FRAME.equals(id)) {
            return 1;
        }
        if (FILL.equals(id)) {
            return 2;
        }
        return 0;
    }
}

