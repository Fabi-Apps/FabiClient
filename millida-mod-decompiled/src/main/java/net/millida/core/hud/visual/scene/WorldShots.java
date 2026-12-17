/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.visual.scene.SceneCamera;
import net.millida.core.hud.visual.scene.WorldSnapshot;

final class WorldShots {
    static final float EYE_HEIGHT = 1.6f;
    static final int ANGLES = 16;
    static final float[] DISTANCES = new float[]{12.0f, 10.0f, 8.0f, 6.5f, 5.0f, 4.0f};
    static final float[] LIFTS = new float[]{3.0f, 4.5f, 2.0f, 6.0f, 1.2f};
    static final float CLEARANCE = 0.6f;
    static final float RAY_STEP = 0.25f;
    static final float NEAR_TARGET = 0.8f;
    static final float[] DRIFTS = new float[]{0.2f, 0.09f};
    static final int DRIFT_SAMPLES = 12;
    static final int PATH_SAMPLES = 24;
    static final float MIN_SPREAD = (float)Math.toRadians(50.0);
    static final float[] HUB_LIFTS = new float[]{6.0f, 5.0f, 4.0f, 3.0f, 2.0f};
    static final float INTRO_BACK = 5.0f;
    static final float INTRO_UP = 3.0f;
    static final float TITLE_FOV = 64.0f;
    static final float SHOT_FOV = 56.0f;
    final float[] target;
    final float[] title;
    final float drift;
    final float[][] shots;
    final float[] hub;
    final float[] intro;

    private WorldShots(float[] target, float[] title, float drift, float[][] shots, float[] hub, float[] intro) {
        this.target = target;
        this.title = title;
        this.drift = drift;
        this.shots = shots;
        this.hub = hub;
        this.intro = intro;
    }

    static WorldShots find(WorldSnapshot world) {
        float[] target = new float[]{world.feetX, world.feetY + 1.6f, world.feetZ};
        List<float[]> found = WorldShots.candidates(world, target);
        if (found.isEmpty()) {
            return null;
        }
        float[] hub = WorldShots.hub(world, target, found.get(0));
        float[] title = found.get(0);
        float drift = 0.0f;
        for (float each : DRIFTS) {
            if (!WorldShots.arcClear(world, target, title, each)) continue;
            drift = each;
            break;
        }
        ArrayList<float[]> chosen = new ArrayList<float[]>();
        chosen.add(title);
        for (float[] each : found) {
            if (chosen.size() == 4) break;
            if (WorldShots.spread(target, each, chosen) < MIN_SPREAD) continue;
            boolean reachable = true;
            for (float[] other : chosen) {
                if (WorldShots.pathClear(world, WorldShots.frame(other, target, 56.0f), WorldShots.frame(each, target, 56.0f), hub)) continue;
                reachable = false;
                break;
            }
            if (!reachable) continue;
            chosen.add(each);
        }
        float[][] shots = new float[3][];
        for (int i = 0; i < shots.length; ++i) {
            shots[i] = (float[])chosen.get(Math.min(chosen.size() - 1, i + 1));
        }
        return new WorldShots(target, title, drift, shots, hub, WorldShots.intro(world, target, title, hub));
    }

    static List<float[]> candidates(WorldSnapshot world, float[] target) {
        ArrayList<float[]> found = new ArrayList<float[]>();
        float behind = world.yaw + (float)Math.PI;
        for (int step = 0; step < 16; ++step) {
            int turn = (step + 1) / 2 * (step % 2 == 0 ? 1 : -1);
            float angle = behind + (float)turn * 0.3926991f;
            float[] best = null;
            for (float distance : DISTANCES) {
                for (float lift : LIFTS) {
                    float[] eye = new float[]{target[0] + (float)Math.sin(angle) * distance, target[1] + lift, target[2] + (float)Math.cos(angle) * distance};
                    if (!WorldShots.clear(world, eye) || !WorldShots.sees(world, eye, target)) continue;
                    best = eye;
                    break;
                }
                if (best != null) break;
            }
            if (best == null) continue;
            found.add(best);
        }
        return found;
    }

    static boolean clear(WorldSnapshot world, float[] eye) {
        for (int corner = 0; corner < 8; ++corner) {
            float x = eye[0] + ((corner & 1) == 0 ? -0.6f : 0.6f);
            float y = eye[1] + ((corner & 2) == 0 ? -0.6f : 0.6f);
            float z = eye[2] + ((corner & 4) == 0 ? -0.6f : 0.6f);
            int cx = (int)Math.floor(x);
            int cy = (int)Math.floor(y);
            int cz = (int)Math.floor(z);
            if (cx >= 1 && cz >= 1 && cy >= 0 && cx < world.width - 1 && cz < world.depth - 1 && cy < world.height && world.air(cx, cy, cz)) continue;
            return false;
        }
        return world.air((int)Math.floor(eye[0]), (int)Math.floor(eye[1]), (int)Math.floor(eye[2]));
    }

    static boolean sees(WorldSnapshot world, float[] eye, float[] target) {
        float dx = target[0] - eye[0];
        float dy = target[1] - eye[1];
        float dz = target[2] - eye[2];
        float length = (float)Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 0.001f) {
            return true;
        }
        for (float travelled = 0.0f; travelled < length - 0.8f; travelled += 0.25f) {
            int z;
            int y;
            int x = (int)Math.floor(eye[0] + dx / length * travelled);
            if (world.passable(x, y = (int)Math.floor(eye[1] + dy / length * travelled), z = (int)Math.floor(eye[2] + dz / length * travelled))) continue;
            return false;
        }
        return true;
    }

    static boolean arcClear(WorldSnapshot world, float[] target, float[] eye, float drift) {
        for (int i = 0; i <= 12; ++i) {
            float[] at = WorldShots.orbit(target, eye, drift * (2.0f * (float)i / 12.0f - 1.0f));
            if (WorldShots.clear(world, at) && WorldShots.sees(world, at, target)) continue;
            return false;
        }
        return true;
    }

    static float[] orbit(float[] target, float[] eye, float angle) {
        float dx = eye[0] - target[0];
        float dz = eye[2] - target[2];
        float cos = (float)Math.cos(angle);
        float sin = (float)Math.sin(angle);
        return new float[]{target[0] + dx * cos + dz * sin, eye[1], target[2] - dx * sin + dz * cos};
    }

    static boolean pathClear(WorldSnapshot world, float[] from, float[] to, float[] hub) {
        for (int i = 0; i <= 24; ++i) {
            int z;
            int y;
            float[] at = SceneCamera.blend(from, to, (float)i / 24.0f, hub);
            int x = (int)Math.floor(at[0]);
            if (world.inside(x, y = (int)Math.floor(at[1]), z = (int)Math.floor(at[2])) && world.air(x, y, z)) continue;
            return false;
        }
        return true;
    }

    static float[] frame(float[] eye, float[] target, float fov) {
        return new float[]{eye[0], eye[1], eye[2], target[0], target[1], target[2], fov};
    }

    private static float[] hub(WorldSnapshot world, float[] target, float[] fallback) {
        for (float lift : HUB_LIFTS) {
            float[] at = new float[]{target[0], target[1] + lift, target[2]};
            if (!WorldShots.clear(world, at)) continue;
            return at;
        }
        return (float[])fallback.clone();
    }

    private static float[] intro(WorldSnapshot world, float[] target, float[] title, float[] hub) {
        float[] eye;
        float dx = title[0] - target[0];
        float dz = title[2] - target[2];
        float flat = (float)Math.sqrt(dx * dx + dz * dz);
        if (flat > 0.001f && WorldShots.clear(world, eye = new float[]{title[0] + dx / flat * 5.0f, title[1] + 3.0f, title[2] + dz / flat * 5.0f}) && WorldShots.sees(world, eye, target) && WorldShots.pathClear(world, WorldShots.frame(eye, target, 64.0f), WorldShots.frame(title, target, 64.0f), hub)) {
            return eye;
        }
        return (float[])title.clone();
    }

    private static float spread(float[] target, float[] eye, List<float[]> chosen) {
        float angle = (float)Math.atan2(eye[0] - target[0], eye[2] - target[2]);
        float nearest = (float)Math.PI;
        for (float[] other : chosen) {
            float otherAngle = (float)Math.atan2(other[0] - target[0], other[2] - target[2]);
            nearest = Math.min(nearest, Math.abs(SceneCamera.shortest(angle - otherAngle)));
        }
        return nearest;
    }
}

