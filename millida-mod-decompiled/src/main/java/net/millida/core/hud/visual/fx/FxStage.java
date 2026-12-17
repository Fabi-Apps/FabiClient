/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx;

import java.util.Random;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.fx.FxAura;
import net.millida.core.hud.visual.fx.FxBursts;
import net.millida.core.hud.visual.fx.FxEase;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.fx.FxRaster;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.FxTrail;
import net.millida.core.hud.visual.fx.kill.KillProps;
import net.millida.core.hud.visual.fx.totem.TotemScenes;

public final class FxStage {
    public static final int KILL = 0;
    public static final int TOTEM = 1;
    public static final int TRAIL = 2;
    public static final int AURA = 3;
    public static final int NONE = -1;
    static final int PIECES = 420;
    static final float BODY = 1.8f;
    private static final int STEP_MS = 50;
    private static final long START = 10000L;
    private static final long LIMIT_MS = 250L;
    private static final int TOP = -13354684;
    private static final int BOTTOM = -14934235;
    private static final int FLOOR = -12170153;
    private static final int SKIN = -1841170;
    private static final int SHIRT = -4931888;
    private static final int LEGS = -8418656;
    private static final float CARD_ZOOM = 2.9f;
    private static final float AURA_ZOOM = 2.45f;
    private static final float LAYER_BACK = 6.0f;
    private static final float LAYER_ZOOM = 4.6153846f;
    private static final float TRAIL_RADIUS = 1.15f;
    private static final float TRAIL_SPEED = 2.2f;
    private static final FxMesh MESH = new FxMesh(3584);
    private static final FxRibbon RIBBON = new FxRibbon(160);
    private final int kind;
    private final FxRaster raster;
    private final FxLook look = new FxLook();
    private final Random random = new Random(7L);
    private final FxPool pool = new FxPool(420);
    private final FxBursts bursts = new FxBursts(this.random);
    private final TotemScenes totems = new TotemScenes();
    private final FxTrail trail = new FxTrail();
    private final FxAura aura = new FxAura();
    private final KillProps props = KillProps.apart();
    private final float[] corners = new float[12];
    private String height = "full";
    private long clock = 10000L;
    private long lastWall;
    private long nextStep = 10000L;
    private long playedAt = -4611686018427387904L;
    private double figureX;
    private double figureZ;
    private float turn;
    private float fallen;

    public FxStage(int kind, int width, int height) {
        this.kind = kind;
        this.raster = new FxRaster(width, height);
    }

    public static int kind(String moduleId, String optionId) {
        if ("kill_effect".equals(moduleId)) {
            return "style".equals(optionId) ? 0 : -1;
        }
        if ("totem_animation".equals(moduleId)) {
            return "burstStyle".equals(optionId) ? 1 : -1;
        }
        if ("trails".equals(moduleId)) {
            return "style".equals(optionId) ? 2 : -1;
        }
        if ("aura".equals(moduleId)) {
            return "style".equals(optionId) ? 3 : -1;
        }
        return -1;
    }

    public static boolean onSelf(int kind) {
        return kind == 3 || kind == 1;
    }

    public void read(ModuleState state, String style) {
        if (!this.look.is(style)) {
            this.pool.clear();
            this.props.clear();
            this.trail.reset();
            this.aura.reset();
            this.playedAt = -4611686018427387904L;
        }
        this.look.set(style, state.text("colorMode"), state.integer("color"), state.integer("color2"));
        this.look.glow = (float)state.integer("glow") / 100.0f;
        if (this.kind == 2) {
            this.look.size = state.integer("width");
            this.look.length = Math.max(9, state.integer("length"));
            this.look.count = state.integer("density");
            this.look.opacity = (float)state.integer("opacity") / 100.0f;
            this.look.sparks = state.bool("sparks");
            this.height = state.text("height");
        } else {
            this.look.size = state.integer("size");
        }
        if (this.kind == 3) {
            this.look.count = state.integer("count");
            this.look.speed = state.integer("speed");
        }
    }

    public static boolean fits(HudOption.Choice choice, String moduleId) {
        return FxStage.kind(moduleId, choice.id) != -1;
    }

    private int cycleMs() {
        return 2400;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void advance(long wall) {
        long step = this.lastWall == 0L ? 0L : Math.max(0L, Math.min(250L, wall - this.lastWall));
        this.lastWall = wall;
        this.clock += step;
        this.pool.expire(this.clock);
        if (this.kind == 2) {
            while (this.nextStep <= this.clock) {
                this.walk(this.nextStep);
                this.nextStep += 50L;
            }
            return;
        }
        if (this.kind == 3 || this.clock - this.playedAt < (long)this.cycleMs()) {
            return;
        }
        this.playedAt = this.clock;
        this.pool.clear();
        this.props.clear();
        KillProps.into(this.props);
        try {
            if (this.kind == 0) {
                this.bursts.facing(0.0f, 0.0f, 1.0f);
                this.bursts.kill(this.pool, 420, this.look, 0.0, 0.0, 0.0, 1.8f, this.clock);
            } else {
                this.totems.view(true);
                if (!this.totems.play(this.pool, 420, this.look, 0.0, 0.0, 0.0, 1.8f, this.turn, this.random, this.clock)) {
                    this.bursts.totem(this.pool, 420, this.look, 0.0, 0.0, 0.0, 1.8f, this.clock);
                }
            }
        }
        finally {
            KillProps.into(null);
        }
    }

    private void walk(long at) {
        double angle = (double)(at - 10000L) / 1000.0 * (double)2.2f;
        double fromX = this.figureX;
        double fromZ = this.figureZ;
        this.figureX = Math.cos(angle) * (double)1.15f;
        this.figureZ = Math.sin(angle) * (double)1.15f * 0.5;
        if (this.look.is("dash")) {
            this.bursts.dash(this.pool, 420, this.look, fromX, 0.0, fromZ, this.figureX, 0.0, this.figureZ, 1.8f, "feet".equals(this.height), at);
        } else {
            this.trail.tick(this.figureX, 0.0, this.figureZ, 1.8f, at);
        }
    }

    public int[] card(long wall) {
        this.advance(wall);
        this.camera(0.0f, this.kind == 2 ? 1.55f : (this.kind == 3 ? 1.3f : 1.05f), this.kind == 2 ? 4.4f : 3.9f, this.kind == 2 ? 14.0f : 4.0f);
        this.raster.begin(MESH, this.kind == 3 ? 2.45f : 2.9f);
        this.raster.backdrop(-13354684, -14934235);
        this.floor();
        this.figure();
        this.effect();
        this.raster.models(this.props, this.props.build(MESH.cameraX(), MESH.cameraY(), MESH.cameraZ(), this.clock));
        this.raster.light(MESH.vertices(), MESH.quads(), 0, 0.0f);
        return this.raster.pixels();
    }

    public void pose(long wall, float yaw) {
        this.turn = 180.0f - yaw;
        this.aura.facing(this.turn);
        this.advance(wall);
    }

    public int[] layer(boolean front) {
        this.camera(0.0f, 0.95f, 6.0f, 0.0f);
        this.raster.begin(MESH, 4.6153846f);
        if (this.kind != 3 || front) {
            this.aura.facing(this.turn);
        }
        this.effect();
        this.raster.light(MESH.vertices(), MESH.quads(), front ? 1 : -1, 6.0f);
        return this.raster.pixels();
    }

    private void camera(float x, float y, float back, float pitch) {
        MESH.begin(x, y, -back, 0.0f, pitch, 3584);
    }

    private void effect() {
        if (this.kind == 2 && !this.look.is("dash")) {
            this.trail.draw(MESH, RIBBON, this.look, this.height, this.clock, -1.0f, true);
        } else if (this.kind == 3) {
            this.aura.draw(MESH, RIBBON, this.look, 0.0, 0.0, 0.0, 1.8f, this.clock, true);
        }
        this.pool.draw(MESH, this.clock, true, 40.0f);
    }

    private void floor() {
        float reach = 1.6f;
        this.quad(-reach, 0.0f, -reach, reach, 0.0f, -reach, reach, 0.0f, reach, -reach, 0.0f, reach, 0.0f, 0.0f, 0.0f);
        this.raster.face(this.corners, -12170153);
    }

    private void figure() {
        this.fallen = 0.0f;
        if (this.kind == 0) {
            boolean stays;
            long age = this.clock - this.playedAt;
            boolean bl = stays = this.look.is("ragdoll") || this.look.is("prison");
            if (age > 700L && age < 1500L && !stays) {
                return;
            }
            this.fallen = age >= 1500L ? 0.0f : FxEase.clamp(((float)age - 60.0f) / 420.0f);
            this.fallen = this.fallen * this.fallen * 1.5f;
            if (this.look.is("prison")) {
                this.fallen = 0.0f;
            }
        }
        float x = this.kind == 2 ? (float)this.figureX : 0.0f;
        float z = this.kind == 2 ? (float)this.figureZ : 0.0f;
        this.box(x, z, -0.22f, 0.0f, -0.11f, 0.0f, 0.68f, 0.11f, -8418656);
        this.box(x, z, 0.0f, 0.0f, -0.11f, 0.22f, 0.68f, 0.11f, -8418656);
        this.box(x, z, -0.22f, 0.68f, -0.11f, 0.22f, 1.35f, 0.11f, -4931888);
        this.box(x, z, -0.44f, 0.68f, -0.11f, -0.22f, 1.35f, 0.11f, -1841170);
        this.box(x, z, 0.22f, 0.68f, -0.11f, 0.44f, 1.35f, 0.11f, -1841170);
        this.box(x, z, -0.22f, 1.35f, -0.22f, 0.22f, 1.8f, 0.22f, -1841170);
    }

    private void box(float x, float z, float x0, float y0, float z0, float x1, float y1, float z1, int tone) {
        this.quad(x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, x, z, this.fallen);
        this.raster.face(this.corners, tone);
        this.quad(x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, x, z, this.fallen);
        this.raster.face(this.corners, FxStage.shade(tone, 0.8f));
        this.quad(x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, x, z, this.fallen);
        this.raster.face(this.corners, FxStage.shade(tone, 0.62f));
        this.quad(x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, x, z, this.fallen);
        this.raster.face(this.corners, FxStage.shade(tone, 0.7f));
        this.quad(x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, x, z, this.fallen);
        this.raster.face(this.corners, FxStage.shade(tone, 1.15f));
    }

    private static int shade(int tone, float by) {
        int r = Math.min(255, Math.round((float)(tone >> 16 & 0xFF) * by));
        int g = Math.min(255, Math.round((float)(tone >> 8 & 0xFF) * by));
        int b = Math.min(255, Math.round((float)(tone & 0xFF) * by));
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    private void quad(float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float offX, float offZ, float lean) {
        this.corner(0, ax, ay, az, offX, offZ, lean);
        this.corner(1, bx, by, bz, offX, offZ, lean);
        this.corner(2, cx, cy, cz, offX, offZ, lean);
        this.corner(3, dx, dy, dz, offX, offZ, lean);
    }

    private void corner(int slot, float x, float y, float z, float offX, float offZ, float lean) {
        float c = (float)Math.cos(lean);
        float s = (float)Math.sin(lean);
        this.corners[slot * 3] = (float)((double)(x * c + y * s + offX) - MESH.cameraX());
        this.corners[slot * 3 + 1] = (float)((double)(y * c - x * s * 0.2f) - MESH.cameraY());
        this.corners[slot * 3 + 2] = (float)((double)(z + offZ) - MESH.cameraZ());
    }
}

