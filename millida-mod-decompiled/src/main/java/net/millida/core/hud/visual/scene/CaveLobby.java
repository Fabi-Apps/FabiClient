/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.CaveScene;
import net.millida.core.hud.visual.scene.Lobby;
import net.millida.core.hud.visual.scene.SceneBackdrop;
import net.millida.core.hud.visual.scene.SceneShot;

final class CaveLobby
extends Lobby {
    static final float TURN_SECONDS = 80.0f;
    static final float EYE = 4.2f;
    static final float LOOK_DOWN = 0.32f;
    private static final float SWAY = 0.3f;
    private static final float TWO_PI = (float)Math.PI * 2;
    private float angle = 0.6f;
    private float lastSeconds = Float.NaN;

    CaveLobby(BlockScene scene) {
        super(scene);
    }

    @Override
    boolean still() {
        return SceneBackdrop.turning();
    }

    @Override
    float[] frame(SceneShot shot, float seconds) {
        if (this.still()) {
            return this.turn(seconds);
        }
        switch (shot) {
            case WORLDS: {
                return CaveLobby.sway(CaveLobby.shot(20.5f, 11.2f, 25.5f, (float)CaveScene.CAMP[0] + 0.5f, 8.6f, (float)CaveScene.CAMP[1] + 0.5f, 56.0f), seconds, 0.3f);
            }
            case SERVERS: {
                return CaveLobby.sway(CaveLobby.shot(40.5f, 10.4f, 31.5f, 62.0f, 9.9f, 31.5f, 54.0f), seconds, 0.18f);
            }
            case OPTIONS: {
                return CaveLobby.sway(CaveLobby.shot(CaveScene.GEODE[0] + CaveScene.MOUTH[0] * 14.0f, 12.4f, CaveScene.GEODE[2] + CaveScene.MOUTH[1] * 14.0f, CaveScene.GEODE[0], CaveScene.GEODE[1] + 0.2f, CaveScene.GEODE[2], 60.0f), seconds, 0.3f);
            }
        }
        return CaveLobby.orbit(CaveScene.LAVA[0] + 0.5f, 10.0f, CaveScene.LAVA[1] + 0.5f, 12.0f, 4.0f + (float)Math.sin(seconds * 0.15f) * 0.4f, 0.6f + seconds * 0.035f, 2.2f, 66.0f);
    }

    private synchronized float[] turn(float seconds) {
        float step;
        if (!Float.isNaN(this.lastSeconds) && SceneBackdrop.motion() && (step = seconds - this.lastSeconds) > 0.0f && step < 5.0f) {
            this.angle = (this.angle + step * ((float)Math.PI * 2) / 80.0f) % ((float)Math.PI * 2);
        }
        this.lastSeconds = seconds;
        float x = CaveScene.LAVA[0] + 0.5f;
        float z = CaveScene.LAVA[1] + 0.5f;
        float y = 12.2f;
        float cosDown = (float)Math.cos(0.32f);
        return CaveLobby.shot(x, y, z, x + (float)Math.sin(this.angle) * cosDown * 10.0f, y - (float)Math.sin(0.32f) * 10.0f, z + (float)Math.cos(this.angle) * cosDown * 10.0f, 70.0f);
    }

    @Override
    float[] intro() {
        if (this.still()) {
            return this.turn(Float.NaN);
        }
        return CaveLobby.shot(CaveScene.LAVA[0] + 0.5f, 15.0f, 33.0f, CaveScene.LAVA[0] + 0.5f, 9.0f, CaveScene.LAVA[1] + 0.5f, 72.0f);
    }

    @Override
    float[] hub() {
        if (this.still()) {
            return new float[]{CaveScene.LAVA[0] + 0.5f, 12.2f, CaveScene.LAVA[1] + 0.5f};
        }
        return new float[]{CaveScene.LAVA[0] + 0.5f, 13.5f, CaveScene.LAVA[1] + 2.5f};
    }
}

