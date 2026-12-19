/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  net.minecraft.class_1297
 *  net.minecraft.class_238
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 */
package net.millida.mod.fg;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import net.millida.mod.fg.Encoder;
import net.millida.mod.fg.FgPipelines;
import net.millida.mod.fg.GpuCompat;
import net.millida.mod.fg.GpuTimer;
import net.millida.mod.fg.MappedBuffer;
import net.millida.mod.fg.Pass;
import net.millida.mod.fg.Std140;
import net.millida.mod.fg.Tex;
import net.millida.mod.fg.TexFmt;
import net.millida.mod.fg.TexView;
import net.millida.mod.fg.UboRing;
import net.minecraft.class_1297;
import net.minecraft.class_238;
import net.minecraft.class_310;
import net.minecraft.class_638;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class EntityVelocity {
    private static final int MAX_ENTITIES = 192;
    private static final int ENTITY_INFO_BYTES = 6160;
    public static final float MV_RANGE = 0.25f;
    private static final float MIN_MV_UV = 1.0E-4f;
    private static Tex texture;
    private static TexView view;
    private static UboRing infoBuffer;
    private static int width;
    private static int height;
    private static Int2ObjectOpenHashMap<double[]> prevCentres;
    private static Int2ObjectOpenHashMap<double[]> nextCentres;
    private static final ArrayDeque<double[]> spareCentres;
    private static final ArrayList<Splat> splatPool;
    private static int splatsUsed;
    private static final ArrayList<Splat> splats;
    private static final Comparator<Splat> NEAR_TO_FAR;
    private static final Matrix4f vpCurr;
    private static final Matrix4f vpPrev;
    private static final Vector4f scratch;

    private EntityVelocity() {
    }

    public static TexView capture(int lowWidth, int lowHeight, Matrix4f projCurr, Matrix4f viewCurr, Matrix4f projPrev, Matrix4f viewPrev, double camX, double camY, double camZ, double camPrevX, double camPrevY, double camPrevZ, float partialTick, boolean hasPrev) {
        class_310 mc = class_310.method_1551();
        class_638 level = mc.field_1687;
        if (level == null) {
            EntityVelocity.reset();
            EntityVelocity.release();
            return null;
        }
        vpCurr.set((Matrix4fc)projCurr).mul((Matrix4fc)viewCurr);
        vpPrev.set((Matrix4fc)projPrev).mul((Matrix4fc)viewPrev);
        splats.clear();
        splatsUsed = 0;
        EntityVelocity.recycle(nextCentres);
        for (class_1297 entity : level.method_18112()) {
            Splat splat;
            float uNow;
            class_238 bb = entity.method_5829();
            double shiftX = entity.field_6038 + (entity.method_23317() - entity.field_6038) * (double)partialTick - entity.method_23317();
            double shiftY = entity.field_5971 + (entity.method_23318() - entity.field_5971) * (double)partialTick - entity.method_23318();
            double shiftZ = entity.field_5989 + (entity.method_23321() - entity.field_5989) * (double)partialTick - entity.method_23321();
            double minX = bb.field_1323 + shiftX;
            double minY = bb.field_1322 + shiftY;
            double minZ = bb.field_1321 + shiftZ;
            double maxX = bb.field_1320 + shiftX;
            double maxY = bb.field_1325 + shiftY;
            double maxZ = bb.field_1324 + shiftZ;
            double cx = (minX + maxX) * 0.5;
            double cy = (minY + maxY) * 0.5;
            double cz = (minZ + maxZ) * 0.5;
            int id = entity.method_5628();
            double[] centre = spareCentres.isEmpty() ? new double[3] : spareCentres.pop();
            centre[0] = cx;
            centre[1] = cy;
            centre[2] = cz;
            double[] previous = (double[])prevCentres.get(id);
            nextCentres.put(id, centre);
            if (!hasPrev || previous == null || splats.size() >= 384 || Float.isNaN(uNow = EntityVelocity.project(vpCurr, scratch, cx - camX, cy - camY, cz - camZ))) continue;
            float vNow = EntityVelocity.scratch.y;
            float uPrev = EntityVelocity.project(vpPrev, scratch, previous[0] - camPrevX, previous[1] - camPrevY, previous[2] - camPrevZ);
            if (Float.isNaN(uPrev)) continue;
            float vPrev = EntityVelocity.scratch.y;
            float mvX = uNow - uPrev;
            float mvY = vNow - vPrev;
            if (Math.abs(mvX) < 1.0E-4f && Math.abs(mvY) < 1.0E-4f || Math.abs(mvX) >= 0.25f || Math.abs(mvY) >= 0.25f || (splat = EntityVelocity.projectBox(vpCurr, scratch, minX, minY, minZ, maxX, maxY, maxZ, camX, camY, camZ)) == null) continue;
            splat.mvX = mvX;
            splat.mvY = mvY;
            double dx = cx - camX;
            double dy = cy - camY;
            double dz = cz - camZ;
            splat.distance = dx * dx + dy * dy + dz * dz;
            splats.add(splat);
        }
        Int2ObjectOpenHashMap<double[]> swap = prevCentres;
        prevCentres = nextCentres;
        nextCentres = swap;
        if (splats.isEmpty()) {
            return null;
        }
        splats.sort(NEAR_TO_FAR);
        int count = Math.min(splats.size(), 192);
        EntityVelocity.ensure(lowWidth, lowHeight);
        EntityVelocity.ensureBuffer();
        Encoder encoder = GpuCompat.encoder();
        try (MappedBuffer mapped = GpuCompat.map(encoder, infoBuffer.next());){
            Std140 builder = GpuCompat.std140(mapped.data());
            builder.putVec4(count, 0.25f, 0.0f, 0.0f);
            for (int i = count - 1; i >= 0; --i) {
                Splat splat = splats.get(i);
                builder.putVec4(splat.minX, splat.minY, splat.maxX, splat.maxY);
                builder.putVec4(splat.mvX, splat.mvY, 0.0f, 0.0f);
            }
        }
        GpuTimer.begin(4);
        try (Pass pass = GpuCompat.passClearedToZero(encoder, () -> "FabiClient FG entity velocity", view);){
            pass.setPipeline(FgPipelines.ENTITY_VEL);
            pass.setUniform("EntityInfo", infoBuffer.current());
            GpuCompat.draw(pass, count * 6);
        }
        GpuTimer.end(4);
        return view;
    }

    private static void recycle(Int2ObjectOpenHashMap<double[]> map) {
        for (double[] centre : map.values()) {
            spareCentres.push(centre);
        }
        map.clear();
    }

    private static Splat nextSplat() {
        if (splatsUsed == splatPool.size()) {
            splatPool.add(new Splat());
        }
        return splatPool.get(splatsUsed++);
    }

    private static float project(Matrix4f vp, Vector4f out, double x, double y, double z) {
        float v;
        out.set((float)x, (float)y, (float)z, 1.0f);
        vp.transform(out);
        if (out.w <= 1.0E-6f) {
            return Float.NaN;
        }
        float inv = 1.0f / out.w;
        float u = out.x * inv * 0.5f + 0.5f;
        out.y = v = out.y * inv * 0.5f + 0.5f;
        return u;
    }

    private static Splat projectBox(Matrix4f vp, Vector4f scratch, double boxMinX, double boxMinY, double boxMinZ, double boxMaxX, double boxMaxY, double boxMaxZ, double camX, double camY, double camZ) {
        float minX = Float.MAX_VALUE;
        float minY = Float.MAX_VALUE;
        float maxX = -3.4028235E38f;
        float maxY = -3.4028235E38f;
        for (int corner = 0; corner < 8; ++corner) {
            double x = ((corner & 1) == 0 ? boxMinX : boxMaxX) - camX;
            double y = ((corner & 2) == 0 ? boxMinY : boxMaxY) - camY;
            double z = ((corner & 4) == 0 ? boxMinZ : boxMaxZ) - camZ;
            scratch.set((float)x, (float)y, (float)z, 1.0f);
            vp.transform(scratch);
            if (scratch.w <= 1.0E-6f) {
                return null;
            }
            float inv = 1.0f / scratch.w;
            float ndcX = scratch.x * inv;
            float ndcY = scratch.y * inv;
            minX = Math.min(minX, ndcX);
            minY = Math.min(minY, ndcY);
            maxX = Math.max(maxX, ndcX);
            maxY = Math.max(maxY, ndcY);
        }
        if (!(maxX < -1.0f || minX > 1.0f || maxY < -1.0f || minY > 1.0f)) {
            Splat splat = EntityVelocity.nextSplat();
            splat.minX = Math.max(minX, -1.0f);
            splat.minY = Math.max(minY, -1.0f);
            splat.maxX = Math.min(maxX, 1.0f);
            splat.maxY = Math.min(maxY, 1.0f);
            return splat;
        }
        return null;
    }

    public static void release() {
        if (texture != null) {
            view.close();
            texture.close();
            texture = null;
            view = null;
            width = -1;
            height = -1;
        }
    }

    public static void reset() {
        prevCentres.clear();
        nextCentres.clear();
    }

    private static void ensure(int w, int h) {
        if (texture == null || width != w || height != h) {
            if (texture != null) {
                view.close();
                texture.close();
            }
            texture = GpuCompat.createTexture(() -> "millida_fg_entity_vel", TexFmt.RGBA8, w, h);
            view = GpuCompat.view(texture);
            width = w;
            height = h;
        }
    }

    private static void ensureBuffer() {
        if (infoBuffer == null) {
            infoBuffer = new UboRing(() -> "millida_fg_entity_info", 6160);
        }
    }

    static {
        width = -1;
        height = -1;
        prevCentres = new Int2ObjectOpenHashMap();
        nextCentres = new Int2ObjectOpenHashMap();
        spareCentres = new ArrayDeque();
        splatPool = new ArrayList();
        splats = new ArrayList();
        NEAR_TO_FAR = (a, b) -> Double.compare(a.distance, b.distance);
        vpCurr = new Matrix4f();
        vpPrev = new Matrix4f();
        scratch = new Vector4f();
    }

    private static final class Splat {
        float minX;
        float minY;
        float maxX;
        float maxY;
        float mvX;
        float mvY;
        double distance;

        private Splat() {
        }
    }
}

