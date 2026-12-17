/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social.graffiti;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fx.FxAtlas;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.social.graffiti.Spray;
import net.millida.core.social.graffiti.SprayArt;
import net.millida.core.social.graffiti.SprayBoard;

public final class SprayScene {
    public static final int QUADS = 2048;
    public static final int DRAWN = 8;
    public static final long FADE_IN_MILLIS = 350L;
    public static final long FADE_OUT_MILLIS = 10000L;
    public static final double DRAW_RANGE = 48.0;
    public static final double DETAIL_RANGE = 20.0;
    static final float OPACITY = 0.95f;
    static final float DARKEST = 0.22f;
    static final double FRONT = 0.5;
    static final int QUAD_FLOATS = 36;
    private static final SprayScene CLIENT = new SprayScene();
    private final float[] vertices = new float[73728];
    private int quads;

    public static SprayScene client() {
        return CLIENT;
    }

    public float[] vertices() {
        return this.vertices;
    }

    public int quads() {
        return this.quads;
    }

    public int build(final double cameraX, final double cameraY, final double cameraZ, long now) {
        this.quads = 0;
        if (!HudHooks.active("graffiti")) {
            return 0;
        }
        List<Spray> alive = SprayBoard.client().alive(now);
        if (alive.isEmpty()) {
            return 0;
        }
        ModuleState state = HudHooks.state("graffiti");
        boolean others = state == null || state.bool("others");
        Hud hud = HudHooks.hud();
        String dimension = hud == null ? null : hud.game().dimension;
        UUID self = CosmeticVisibility.get().self();
        ArrayList<Spray> near = new ArrayList<Spray>();
        for (Spray spray : alive) {
            boolean own;
            boolean bl = own = self != null && self.equals(spray.owner);
            if (!own && !others || dimension != null && !spray.dimension.isEmpty() && !spray.dimension.equals(dimension) || !(spray.distanceSq(cameraX, cameraY, cameraZ) <= 2304.0)) continue;
            near.add(spray);
        }
        Collections.sort(near, new Comparator<Spray>(){

            @Override
            public int compare(Spray a, Spray b) {
                return Double.compare(a.distanceSq(cameraX, cameraY, cameraZ), b.distanceSq(cameraX, cameraY, cameraZ));
            }
        });
        WorldProbe probe = VisualEffects.client().probe();
        int drawn = 0;
        for (Spray spray : near) {
            if (drawn >= 8 || this.quads >= 2048) break;
            SprayArt art = SprayBoard.client().artOf(spray.art);
            float fade = SprayScene.fade(now - spray.placedAt);
            if (art == null || fade <= 0.0f) continue;
            double distance = Math.sqrt(spray.distanceSq(cameraX, cameraY, cameraZ));
            this.paint(spray, art, distance > 20.0 ? 2 : 1, fade * 0.95f, SprayScene.light(probe, spray), cameraX, cameraY, cameraZ);
            ++drawn;
        }
        return this.quads;
    }

    static float light(WorldProbe probe, Spray spray) {
        if (probe == null) {
            return 1.0f;
        }
        try {
            float normalX = spray.rightY * spray.upZ - spray.rightZ * spray.upY;
            float normalY = spray.rightZ * spray.upX - spray.rightX * spray.upZ;
            float normalZ = spray.rightX * spray.upY - spray.rightY * spray.upX;
            int x = (int)Math.floor(spray.x + (double)normalX * 0.5);
            int y = (int)Math.floor(spray.y + (double)normalY * 0.5);
            int z = (int)Math.floor(spray.z + (double)normalZ * 0.5);
            int level = Math.max(probe.skyLight(x, y, z), probe.blockLight(x, y, z));
            float share = (float)Math.max(0, Math.min(15, level)) / 15.0f;
            return 0.22f + 0.78f * share;
        }
        catch (RuntimeException unknown) {
            return 1.0f;
        }
    }

    static float fade(long age) {
        if (age < 0L) {
            return 0.0f;
        }
        if (age < 350L) {
            return (float)age / 350.0f;
        }
        long left = 1800000L - age;
        if (left <= 0L) {
            return 0.0f;
        }
        return left < 10000L ? (float)left / 10000.0f : 1.0f;
    }

    void paint(Spray spray, SprayArt art, int block, float opacity, float shade, double cameraX, double cameraY, double cameraZ) {
        int size = art.size();
        double pixel = 1.0 / (double)size;
        float normalX = spray.rightY * spray.upZ - spray.rightZ * spray.upY;
        float cx = (float)(spray.x - cameraX);
        float normalY = spray.rightZ * spray.upX - spray.rightX * spray.upZ;
        float cy = (float)(spray.y - cameraY);
        float normalZ = spray.rightX * spray.upY - spray.rightY * spray.upX;
        float cz = (float)(spray.z - cameraZ);
        boolean flip = normalX * cx + normalY * cy + normalZ * cz > 0.0f;
        float u = (FxAtlas.u0(0) + FxAtlas.u1(0)) * 0.5f;
        float v = (FxAtlas.v0(0) + FxAtlas.v1(0)) * 0.5f;
        for (int row = 0; row < size; row += block) {
            for (int column = 0; column < size; column += block) {
                if (this.quads >= 2048) {
                    return;
                }
                int argb = art.pixel(column, row);
                float alpha = (float)(argb >>> 24 & 0xFF) / 255.0f * opacity;
                if (alpha <= 0.01f) continue;
                float r = (float)(argb >> 16 & 0xFF) / 255.0f * shade;
                float g = (float)(argb >> 8 & 0xFF) / 255.0f * shade;
                float b = (float)(argb & 0xFF) / 255.0f * shade;
                float u0 = (float)(((double)column - (double)size / 2.0) * pixel);
                float u1 = (float)(((double)(column + block) - (double)size / 2.0) * pixel);
                float v0 = (float)(((double)size / 2.0 - (double)row) * pixel);
                float v1 = (float)(((double)size / 2.0 - (double)row - (double)block) * pixel);
                int at = this.quads * 36;
                at = this.corner(at, spray, cx, cy, cz, u0, v0, u, v, r, g, b, alpha);
                at = this.corner(at, spray, cx, cy, cz, flip ? u0 : u1, flip ? v1 : v0, u, v, r, g, b, alpha);
                at = this.corner(at, spray, cx, cy, cz, u1, v1, u, v, r, g, b, alpha);
                this.corner(at, spray, cx, cy, cz, flip ? u1 : u0, flip ? v0 : v1, u, v, r, g, b, alpha);
                ++this.quads;
            }
        }
    }

    private int corner(int at, Spray spray, float cx, float cy, float cz, float across, float up, float u, float v, float r, float g, float b, float alpha) {
        this.vertices[at] = cx + spray.rightX * across + spray.upX * up;
        this.vertices[at + 1] = cy + spray.rightY * across + spray.upY * up;
        this.vertices[at + 2] = cz + spray.rightZ * across + spray.upZ * up;
        this.vertices[at + 3] = u;
        this.vertices[at + 4] = v;
        this.vertices[at + 5] = r;
        this.vertices[at + 6] = g;
        this.vertices[at + 7] = b;
        this.vertices[at + 8] = alpha;
        return at + 9;
    }
}

