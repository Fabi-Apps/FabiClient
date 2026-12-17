/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.AutumnLobby;
import net.millida.core.hud.visual.scene.BlockScene;
import net.millida.core.hud.visual.scene.CaveLobby;
import net.millida.core.hud.visual.scene.CaveScene;
import net.millida.core.hud.visual.scene.EndLobby;
import net.millida.core.hud.visual.scene.HalloweenLobby;
import net.millida.core.hud.visual.scene.MountainLobby;
import net.millida.core.hud.visual.scene.NetherLobby;
import net.millida.core.hud.visual.scene.NewYearLobby;
import net.millida.core.hud.visual.scene.NightForestLobby;
import net.millida.core.hud.visual.scene.OceanLobby;
import net.millida.core.hud.visual.scene.SakuraLobby;
import net.millida.core.hud.visual.scene.SceneShot;
import net.millida.core.hud.visual.scene.SceneStyle;
import net.millida.core.hud.visual.scene.SpringLobby;
import net.millida.core.hud.visual.scene.WinterLobby;
import net.millida.core.hud.visual.scene.WorldLobby;
import net.millida.core.hud.visual.scene.WorldMemory;

abstract class Lobby {
    final BlockScene scene;

    Lobby(BlockScene scene) {
        this.scene = scene;
    }

    abstract float[] frame(SceneShot var1, float var2);

    abstract float[] intro();

    boolean still() {
        return false;
    }

    abstract float[] hub();

    static Lobby create(SceneStyle style) {
        switch (style) {
            case MOUNTAINS: {
                return new MountainLobby();
            }
            case OCEAN: {
                return new OceanLobby();
            }
            case SAKURA: {
                return new SakuraLobby();
            }
            case NETHER: {
                return new NetherLobby();
            }
            case WINTER: {
                return new WinterLobby();
            }
            case NIGHT_FOREST: {
                return new NightForestLobby();
            }
            case END: {
                return new EndLobby();
            }
            case NEW_YEAR: {
                return new NewYearLobby();
            }
            case HALLOWEEN: {
                return new HalloweenLobby();
            }
            case AUTUMN: {
                return new AutumnLobby();
            }
            case SPRING: {
                return new SpringLobby();
            }
            case WORLD: {
                Lobby remembered = WorldLobby.of(WorldMemory.latest());
                return remembered != null ? remembered : new CaveLobby(CaveScene.build());
            }
        }
        return new CaveLobby(CaveScene.build());
    }

    static float[] shot(float ex, float ey, float ez, float tx, float ty, float tz, float fov) {
        return new float[]{ex, ey, ez, tx, ty, tz, fov};
    }

    static float[] sway(float[] frame, float seconds, float amount) {
        frame[0] = frame[0] + (float)Math.sin(seconds * 0.21f) * amount;
        frame[1] = frame[1] + (float)Math.sin(seconds * 0.17f) * amount * 0.5f;
        frame[2] = frame[2] + (float)Math.cos(seconds * 0.19f) * amount;
        return frame;
    }

    static float[] orbit(float cx, float cy, float cz, float radius, float height, float angle, float lookDown, float fov) {
        return Lobby.shot(cx + (float)Math.sin(angle) * radius, cy + height, cz + (float)Math.cos(angle) * radius, cx, cy - lookDown, cz, fov);
    }

    static float[] rgb(int color) {
        return new float[]{(float)(color >> 16 & 0xFF) / 255.0f, (float)(color >> 8 & 0xFF) / 255.0f, (float)(color & 0xFF) / 255.0f};
    }
}

