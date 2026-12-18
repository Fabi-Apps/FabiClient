/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap
 *  it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap
 *  net.minecraft.class_1297
 *  net.minecraft.class_2281
 *  net.minecraft.class_2338
 *  net.minecraft.class_2350
 *  net.minecraft.class_238
 *  net.minecraft.class_2573
 *  net.minecraft.class_2580
 *  net.minecraft.class_2586
 *  net.minecraft.class_2595
 *  net.minecraft.class_2643
 *  net.minecraft.class_2680
 *  net.minecraft.class_2745
 *  net.minecraft.class_2769
 *  net.minecraft.class_2806
 *  net.minecraft.class_2818
 *  net.minecraft.class_2826
 *  net.minecraft.class_310
 *  net.minecraft.class_638
 */
package net.millida.mod.speed;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import net.minecraft.class_1297;
import net.minecraft.class_2281;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2573;
import net.minecraft.class_2580;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2643;
import net.minecraft.class_2680;
import net.minecraft.class_2745;
import net.minecraft.class_2769;
import net.minecraft.class_2806;
import net.minecraft.class_2818;
import net.minecraft.class_2826;
import net.minecraft.class_310;
import net.minecraft.class_638;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class Occlusion {
    private static final int SEEN_FRAMES = 240;
    private static final int HIDDEN_FRAMES = 60;
    private static final int LOOKS_PER_FRAME = 400;
    private static final double ALWAYS_NEAR = 16.0;
    private static final int MAX_STEPS = 320;
    private static final Int2ObjectOpenHashMap<Look> ENTITIES = new Int2ObjectOpenHashMap();
    private static final Long2ObjectOpenHashMap<Look> BLOCKS = new Long2ObjectOpenHashMap();
    private static final double[] POINTS = new double[81];
    private static long frame;
    private static int looks;
    private static class_638 level;
    private static class_2818 chunk;
    private static int chunkX;
    private static int chunkZ;
    private static boolean chunkKnown;
    private static int hiddenNow;
    private static int hiddenLast;
    private static int checkedNow;
    private static int checkedLast;
    private static int lookedNow;
    private static int lookedLast;

    private Occlusion() {
    }

    public static void frame() {
        ++frame;
        looks = 400;
        chunkKnown = false;
        hiddenLast = hiddenNow;
        checkedLast = checkedNow;
        lookedLast = lookedNow;
        hiddenNow = 0;
        checkedNow = 0;
        lookedNow = 0;
        class_638 now = class_310.method_1551().field_1687;
        if (now != level) {
            level = now;
            ENTITIES.clear();
            BLOCKS.clear();
        } else if ((frame & 0xFFFL) == 0L) {
            ENTITIES.clear();
            BLOCKS.clear();
        }
    }

    public static String explain(class_1297 entity, double cx, double cy, double cz) {
        class_638 world = level;
        if (world == null) {
            return "\u043d\u0435\u0442 \u043c\u0438\u0440\u0430";
        }
        int count = Occlusion.entityPoints(entity.method_5829());
        int free = 0;
        int inWall = 0;
        for (int i = 0; i < count; ++i) {
            double tx = POINTS[i * 3];
            double ty = POINTS[i * 3 + 1];
            double tz = POINTS[i * 3 + 2];
            if (Occlusion.solid(world, Occlusion.floor(tx), Occlusion.floor(ty), Occlusion.floor(tz))) {
                ++inWall;
                continue;
            }
            if (!Occlusion.clear(world, cx, cy, cz, tx, ty, tz)) continue;
            ++free;
        }
        Look look = (Look)ENTITIES.get(entity.method_5628());
        return "\u0442\u043e\u0447\u0435\u043a " + count + ", \u0432 \u0441\u0442\u0435\u043d\u0435 " + inWall + ", \u0432\u0438\u0434\u043d\u043e " + free + ", \u043f\u0430\u043c\u044f\u0442\u044c " + (String)(look == null ? "-" : (look.seen ? "\u0432\u0438\u0434\u043d\u043e" : "\u0441\u043a\u0440\u044b\u0442\u043e") + " " + (frame - look.frame));
    }

    public static String stats() {
        return "\u043f\u0440\u043e\u0432\u0435\u0440\u0435\u043d\u043e " + checkedLast + ", \u0437\u0430\u043d\u043e\u0432\u043e " + lookedLast + ", \u0441\u043a\u0440\u044b\u0442\u043e " + hiddenLast;
    }

    public static boolean entityHidden(class_1297 entity, double cx, double cy, double cz) {
        boolean hidden = Occlusion.entityHiddenNow(entity, cx, cy, cz);
        Occlusion.count(hidden);
        return hidden;
    }

    public static boolean blockHidden(class_2586 entity, double cx, double cy, double cz) {
        boolean hidden = Occlusion.blockHiddenNow(entity, cx, cy, cz);
        Occlusion.count(hidden);
        return hidden;
    }

    private static void count(boolean hidden) {
        ++checkedNow;
        if (hidden) {
            ++hiddenNow;
        }
    }

    private static boolean entityHiddenNow(class_1297 entity, double cx, double cy, double cz) {
        class_638 world = level;
        if (world == null) {
            return false;
        }
        class_238 box = entity.method_5829();
        double mx = (box.field_1323 + box.field_1320) * 0.5;
        double my = (box.field_1322 + box.field_1325) * 0.5;
        double mz = (box.field_1321 + box.field_1324) * 0.5;
        if (Occlusion.square(mx - cx) + Occlusion.square(my - cy) + Occlusion.square(mz - cz) < 16.0) {
            return false;
        }
        long camera = class_2338.method_10064((int)Occlusion.floor(cx), (int)Occlusion.floor(cy), (int)Occlusion.floor(cz));
        long at = class_2338.method_10064((int)Occlusion.floor(mx), (int)Occlusion.floor(my), (int)Occlusion.floor(mz));
        Look look = (Look)ENTITIES.get(entity.method_5628());
        if (look != null && Occlusion.fresh(look, camera, at)) {
            return !look.seen;
        }
        if (looks <= 0) {
            return look != null && !look.seen;
        }
        --looks;
        ++lookedNow;
        boolean seen = Occlusion.seen(world, cx, cy, cz, Occlusion.entityPoints(box));
        if (look == null) {
            look = new Look();
            ENTITIES.put(entity.method_5628(), look);
        }
        Occlusion.remember(look, camera, at, seen);
        return !seen;
    }

    private static boolean blockHiddenNow(class_2586 entity, double cx, double cy, double cz) {
        class_2680 state;
        class_638 world = level;
        if (world == null || entity instanceof class_2580 || entity instanceof class_2643) {
            return false;
        }
        class_2338 pos = entity.method_11016();
        if (pos.method_10268(cx, cy, cz) < 16.0) {
            return false;
        }
        long camera = class_2338.method_10064((int)Occlusion.floor(cx), (int)Occlusion.floor(cy), (int)Occlusion.floor(cz));
        long key = pos.method_10063();
        Look look = (Look)BLOCKS.get(key);
        if (look != null && Occlusion.fresh(look, camera, key)) {
            return !look.seen;
        }
        if (looks <= 0) {
            return look != null && !look.seen;
        }
        --looks;
        ++lookedNow;
        int count = Occlusion.cellPoints(0, pos.method_10263(), pos.method_10264(), pos.method_10260());
        if (entity instanceof class_2573) {
            count = Occlusion.cellPoints(count, pos.method_10263(), pos.method_10264() + 1, pos.method_10260());
            count = Occlusion.cellPoints(count, pos.method_10263(), pos.method_10264() - 1, pos.method_10260());
        } else if (entity instanceof class_2595 && (state = entity.method_11010()).method_26204() instanceof class_2281 && state.method_11654((class_2769)class_2281.field_10770) != class_2745.field_12569) {
            class_2350 other = class_2281.method_9758((class_2680)state);
            count = Occlusion.cellPoints(count, pos.method_10263() + other.method_10148(), pos.method_10264(), pos.method_10260() + other.method_10165());
        }
        boolean seen = Occlusion.seen(world, cx, cy, cz, count);
        if (look == null) {
            look = new Look();
            BLOCKS.put(key, look);
        }
        Occlusion.remember(look, camera, key, seen);
        return !seen;
    }

    private static boolean fresh(Look look, long camera, long at) {
        return look.camera == camera && look.at == at && frame - look.frame < (long)(look.seen ? 240 : 60);
    }

    private static void remember(Look look, long camera, long at, boolean seen) {
        look.camera = camera;
        look.at = at;
        look.frame = frame;
        look.seen = seen;
    }

    private static int entityPoints(class_238 box) {
        double ix = (box.field_1320 - box.field_1323) * 0.1;
        double iy = (box.field_1325 - box.field_1322) * 0.1;
        double iz = (box.field_1324 - box.field_1321) * 0.1;
        return Occlusion.boxPoints(0, box.field_1323 + ix, box.field_1322 + iy, box.field_1321 + iz, box.field_1320 - ix, box.field_1325 - iy, box.field_1324 - iz, true);
    }

    private static int cellPoints(int at, int x, int y, int z) {
        if (at > POINTS.length / 3 - 9) {
            return at;
        }
        return Occlusion.boxPoints(at, (double)x + 0.1, (double)y + 0.1, (double)z + 0.1, (double)x + 0.9, (double)y + 0.9, (double)z + 0.9, false);
    }

    private static int boxPoints(int at, double x0, double y0, double z0, double x1, double y1, double z1, boolean sides) {
        int n = at;
        n = Occlusion.put(n, (x0 + x1) * 0.5, (y0 + y1) * 0.5, (z0 + z1) * 0.5);
        for (int i = 0; i < 8; ++i) {
            n = Occlusion.put(n, (i & 1) == 0 ? x0 : x1, (i & 2) == 0 ? y0 : y1, (i & 4) == 0 ? z0 : z1);
        }
        if (sides) {
            double mx = (x0 + x1) * 0.5;
            double my = (y0 + y1) * 0.5;
            double mz = (z0 + z1) * 0.5;
            n = Occlusion.put(n, x0, my, mz);
            n = Occlusion.put(n, x1, my, mz);
            n = Occlusion.put(n, mx, y0, mz);
            n = Occlusion.put(n, mx, y1, mz);
            n = Occlusion.put(n, mx, my, z0);
            n = Occlusion.put(n, mx, my, z1);
        }
        return n;
    }

    private static int put(int n, double x, double y, double z) {
        if (n * 3 + 2 >= POINTS.length) {
            return n;
        }
        Occlusion.POINTS[n * 3] = x;
        Occlusion.POINTS[n * 3 + 1] = y;
        Occlusion.POINTS[n * 3 + 2] = z;
        return n + 1;
    }

    private static boolean seen(class_638 world, double cx, double cy, double cz, int count) {
        boolean tried = false;
        for (int i = 0; i < count; ++i) {
            double tx = POINTS[i * 3];
            double ty = POINTS[i * 3 + 1];
            double tz = POINTS[i * 3 + 2];
            if (Occlusion.solid(world, Occlusion.floor(tx), Occlusion.floor(ty), Occlusion.floor(tz))) continue;
            tried = true;
            if (!Occlusion.clear(world, cx, cy, cz, tx, ty, tz)) continue;
            return true;
        }
        return !tried;
    }

    private static boolean clear(class_638 world, double x0, double y0, double z0, double x1, double y1, double z1) {
        double ty;
        double tx;
        double tdz;
        int sy;
        int sx;
        int x = Occlusion.floor(x0);
        int y = Occlusion.floor(y0);
        int z = Occlusion.floor(z0);
        int ex = Occlusion.floor(x1);
        int ey = Occlusion.floor(y1);
        int ez = Occlusion.floor(z1);
        double dx = x1 - x0;
        double dy = y1 - y0;
        double dz = z1 - z0;
        int n = dx > 0.0 ? 1 : (sx = dx < 0.0 ? -1 : 0);
        int n2 = dy > 0.0 ? 1 : (sy = dy < 0.0 ? -1 : 0);
        int sz = dz > 0.0 ? 1 : (dz < 0.0 ? -1 : 0);
        double tdx = sx == 0 ? Double.MAX_VALUE : Math.abs(1.0 / dx);
        double tdy = sy == 0 ? Double.MAX_VALUE : Math.abs(1.0 / dy);
        double d = tdz = sz == 0 ? Double.MAX_VALUE : Math.abs(1.0 / dz);
        double d2 = sx > 0 ? ((double)(x + 1) - x0) * tdx : (tx = sx < 0 ? (x0 - (double)x) * tdx : Double.MAX_VALUE);
        double d3 = sy > 0 ? ((double)(y + 1) - y0) * tdy : (ty = sy < 0 ? (y0 - (double)y) * tdy : Double.MAX_VALUE);
        double tz = sz > 0 ? ((double)(z + 1) - z0) * tdz : (sz < 0 ? (z0 - (double)z) * tdz : Double.MAX_VALUE);
        for (int step = 0; step < 320; ++step) {
            double t;
            if (x == ex && y == ey && z == ez) {
                return true;
            }
            if (tx < ty && tx < tz) {
                t = tx;
                x += sx;
                tx += tdx;
            } else if (ty < tz) {
                t = ty;
                y += sy;
                ty += tdy;
            } else {
                t = tz;
                z += sz;
                tz += tdz;
            }
            if (t > 1.0 || x == ex && y == ey && z == ez) {
                return true;
            }
            if (!Occlusion.solid(world, x, y, z)) continue;
            return false;
        }
        return true;
    }

    private static boolean solid(class_638 world, int x, int y, int z) {
        if (world.method_31601(y)) {
            return false;
        }
        int cx = x >> 4;
        int cz = z >> 4;
        if (!chunkKnown || cx != chunkX || cz != chunkZ) {
            chunk = world.method_2935().method_2857(cx, cz, class_2806.field_12803, false);
            chunkX = cx;
            chunkZ = cz;
            chunkKnown = true;
        }
        if (chunk == null) {
            return false;
        }
        class_2826 section = chunk.method_38259(world.method_31602(y));
        return !section.method_38292() && section.method_12254(x & 0xF, y & 0xF, z & 0xF).method_26216();
    }

    private static int floor(double value) {
        int i = (int)value;
        return value < (double)i ? i - 1 : i;
    }

    private static double square(double value) {
        return value * value;
    }

    private static final class Look {
        long camera;
        long at;
        long frame;
        boolean seen;

        private Look() {
        }
    }
}

