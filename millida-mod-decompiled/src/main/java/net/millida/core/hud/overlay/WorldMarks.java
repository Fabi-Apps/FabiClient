/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.overlay;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.overlay.EntityBoxes;
import net.millida.core.hud.overlay.HealthBarLook;
import net.millida.core.hud.overlay.HealthBars;
import net.millida.core.hud.overlay.HitboxLook;
import net.millida.core.hud.overlay.Hitboxes;
import net.millida.core.hud.overlay.LightLook;
import net.millida.core.hud.overlay.LightMarks;
import net.millida.core.hud.overlay.LightProbe;
import net.millida.core.hud.overlay.MarkMesh;
import net.millida.core.hud.overlay.ProjectileTarget;

public final class WorldMarks {
    private static final MarkMesh MESH = new MarkMesh(2724);
    private static final Hitboxes HITBOXES = new Hitboxes();
    private static final HitboxLook HITBOX_LOOK = new HitboxLook();
    private static final HealthBars HEALTH = new HealthBars();
    private static final HealthBarLook HEALTH_LOOK = new HealthBarLook();
    private static final LightMarks LIGHT = new LightMarks();
    private static final LightLook LIGHT_LOOK = new LightLook();
    private static final ProjectileTarget TARGET = new ProjectileTarget();
    private static float[] glow;

    private WorldMarks() {
    }

    public static int build(double cameraX, double cameraY, double cameraZ, float yaw, double playerX, double playerY, double playerZ, boolean thirdPerson, boolean reducedInfo, float partial, long now, EntityBoxes boxes, LightProbe probe) {
        ModuleState health;
        MESH.begin();
        ModuleState light = WorldMarks.active("light_level");
        if (light == null) {
            LIGHT.reset();
        } else {
            LIGHT.build(MESH, WorldMarks.read(LIGHT_LOOK, light), cameraX, cameraY, cameraZ, yaw, playerX, playerY, playerZ, now, probe);
        }
        ModuleState hitboxes = WorldMarks.active("hitboxes");
        if (hitboxes != null) {
            HITBOXES.build(MESH, WorldMarks.read(HITBOX_LOOK, hitboxes), cameraX, cameraY, cameraZ, thirdPerson, reducedInfo, partial, boxes);
        }
        if ((health = WorldMarks.active("health_bars")) == null) {
            HEALTH.reset();
        } else {
            HEALTH.build(MESH, WorldMarks.read(HEALTH_LOOK, health), cameraX, cameraY, cameraZ, partial, now, boxes);
        }
        TARGET.build(MESH, cameraX, cameraY, cameraZ, partial, now, boxes);
        return MESH.quads();
    }

    public static float[] vertices() {
        return MESH.vertices();
    }

    public static float[] glowVertices() {
        if (glow == null) {
            glow = new float[MESH.vertices().length];
        }
        MarkMesh.premultiply(MESH.vertices(), MESH.quads(), glow);
        return glow;
    }

    private static ModuleState active(String id) {
        return HudHooks.active(id) ? HudHooks.state(id) : null;
    }

    static HitboxLook read(HitboxLook look, ModuleState state) {
        look.players = state.bool("players");
        look.mobs = state.bool("mobs");
        look.items = state.bool("items");
        look.projectiles = state.bool("projectiles");
        look.color = state.integer("color");
        look.width = state.integer("width");
        return look;
    }

    static HealthBarLook read(HealthBarLook look, ModuleState state) {
        look.players = state.bool("players");
        look.mobs = state.bool("mobs");
        look.when = state.text("when");
        look.range = state.integer("range");
        look.size = state.integer("size");
        look.gradient = state.bool("gradient");
        look.color = state.integer("color");
        look.chip = state.bool("chip");
        look.absorption = state.bool("absorption");
        return look;
    }

    static LightLook read(LightLook look, ModuleState state) {
        look.numbers = "numbers".equals(state.text("mode"));
        look.radius = state.integer("radius");
        look.threshold = state.integer("threshold");
        look.danger = state.integer("danger");
        look.safe = state.bool("safe");
        look.safeColor = state.integer("safeColor");
        return look;
    }
}

