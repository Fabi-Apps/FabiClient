/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.fx.marker;

import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxMesh;
import net.millida.core.hud.visual.fx.FxRibbon;
import net.millida.core.hud.visual.fx.marker.MarkerPose;

public abstract class MarkerMode {
    static final double TAU = Math.PI * 2;
    static final double GOLDEN = 2.399963229728653;
    static final int LINK_STEPS = 8;
    static final int HIT_RED = -52686;

    public abstract void draw(FxMesh var1, FxRibbon var2, FxLook var3, MarkerPose var4);

    static int tone(FxLook look, MarkerPose pose, float t) {
        return MarkerMode.heat(look, look.pick(t, pose.now), pose.hot);
    }

    public static int heat(FxLook look, int argb, float hot) {
        return look.redHit ? FxColor.lerp(argb, -52686, Math.min(1.0f, hot * 1.25f)) : FxColor.hot(argb, hot);
    }

    static float relX(FxMesh mesh, double x) {
        return (float)(x - mesh.cameraX());
    }

    static float relY(FxMesh mesh, double y) {
        return (float)(y - mesh.cameraY());
    }

    static float relZ(FxMesh mesh, double z) {
        return (float)(z - mesh.cameraZ());
    }

    static void triangle(FxMesh mesh, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, int color, float alpha) {
        float cxr = MarkerMode.relX(mesh, cx);
        float cyr = MarkerMode.relY(mesh, cy);
        float czr = MarkerMode.relZ(mesh, cz);
        mesh.patch(MarkerMode.relX(mesh, ax), MarkerMode.relY(mesh, ay), MarkerMode.relZ(mesh, az), color, alpha, MarkerMode.relX(mesh, bx), MarkerMode.relY(mesh, by), MarkerMode.relZ(mesh, bz), color, alpha, cxr, cyr, czr, color, alpha, cxr, cyr, czr, color, alpha);
    }

    static void panel(FxMesh mesh, double cx, double cy, double cz, double rx, double ry, double rz, double ux, double uy, double uz, int color, float alpha) {
        mesh.patch(MarkerMode.relX(mesh, cx - rx - ux), MarkerMode.relY(mesh, cy - ry - uy), MarkerMode.relZ(mesh, cz - rz - uz), color, alpha, MarkerMode.relX(mesh, cx + rx - ux), MarkerMode.relY(mesh, cy + ry - uy), MarkerMode.relZ(mesh, cz + rz - uz), color, alpha, MarkerMode.relX(mesh, cx + rx + ux), MarkerMode.relY(mesh, cy + ry + uy), MarkerMode.relZ(mesh, cz + rz + uz), color, alpha, MarkerMode.relX(mesh, cx - rx + ux), MarkerMode.relY(mesh, cy - ry + uy), MarkerMode.relZ(mesh, cz - rz + uz), color, alpha);
    }

    static void glow(FxMesh mesh, FxLook look, MarkerPose pose, double x, double y, double z, float half, int color, float alpha) {
        float r = FxColor.red(color);
        float g = FxColor.green(color);
        float b = FxColor.blue(color);
        if (pose.halos && look.glow > 0.0f) {
            mesh.sprite(x, y, z, half * 3.0f, 0.0f, 0, r, g, b, alpha * look.glow * 0.5f);
        }
        mesh.sprite(x, y, z, half, 0.0f, 0, r, g, b, alpha);
    }

    static void sprite(FxMesh mesh, double x, double y, double z, float half, float angle, int cell, int color, float alpha) {
        mesh.sprite(x, y, z, half, angle, cell, FxColor.red(color), FxColor.green(color), FxColor.blue(color), alpha);
    }

    static void band(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose, float haloWidth) {
        if (pose.halos && look.glow > 0.0f) {
            ribbon.flush(mesh, haloWidth, look.glow * 0.5f, false);
        }
        ribbon.flush(mesh, 1.0f, 1.0f, false);
    }

    static void line(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose, double ax, double ay, double az, double bx, double by, double bz, float half, int colorA, int colorB, float alphaA, float alphaB) {
        ribbon.begin();
        ribbon.add(mesh, ax, ay, az, half, colorA, alphaA);
        ribbon.add(mesh, bx, by, bz, half, colorB, alphaB);
        MarkerMode.band(mesh, ribbon, look, pose, 3.2f);
    }

    static void stroke(FxMesh mesh, FxRibbon ribbon, double ax, double ay, double az, double bx, double by, double bz, float half, int colorA, int colorB, float alpha) {
        ribbon.begin();
        ribbon.add(mesh, ax, ay, az, half, colorA, alpha);
        ribbon.add(mesh, bx, by, bz, half, colorB, alpha);
        ribbon.flush(mesh, 1.0f, 1.0f, false);
    }

    static void link(FxMesh mesh, FxRibbon ribbon, FxLook look, MarkerPose pose, double cx, double cy, double cz, double tx, double ty, double tz, double nx, double ny, double nz, double length, double breadth, float half, int color, float alpha) {
        ribbon.begin();
        for (int i = 0; i <= 8; ++i) {
            double a = Math.PI * 2 * (double)i / 8.0;
            double along = Math.cos(a) * length;
            double across = Math.sin(a) * breadth;
            float shine = 0.65f + 0.35f * (float)Math.cos(a - pose.phase * 2.0);
            ribbon.add(mesh, cx + tx * along + nx * across, cy + ty * along + ny * across, cz + tz * along + nz * across, half, color, alpha * shine);
        }
        MarkerMode.band(mesh, ribbon, look, pose, 2.6f);
    }

    static void front(FxMesh mesh, MarkerPose pose, double y, double[] out) {
        double towardZ;
        double towardY;
        double towardX = mesh.cameraX() - pose.x;
        double distance = Math.sqrt(towardX * towardX + (towardY = mesh.cameraY() - y) * towardY + (towardZ = mesh.cameraZ() - pose.z) * towardZ);
        double shift = distance > 0.001 ? Math.min(distance * 0.5, (double)pose.width * 0.75 + 0.05) / distance : 0.0;
        out[0] = pose.x + towardX * shift;
        out[1] = y + towardY * shift;
        out[2] = pose.z + towardZ * shift;
    }

    static float hash(int index, int salt) {
        int h = index * -1640531535 ^ salt * -2048144789;
        h ^= h >>> 16;
        h *= 2146121005;
        h ^= h >>> 15;
        h *= -2073254261;
        h ^= h >>> 16;
        return (float)(h & 0xFFFFFF) / 1.6777216E7f;
    }

    static double fraction(double value) {
        return value - Math.floor(value);
    }
}

