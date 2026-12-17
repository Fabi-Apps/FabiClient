/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11659
 *  net.minecraft.class_1922
 *  net.minecraft.class_2269
 *  net.minecraft.class_2323
 *  net.minecraft.class_2338
 *  net.minecraft.class_2338$class_2339
 *  net.minecraft.class_2349
 *  net.minecraft.class_2350
 *  net.minecraft.class_2350$class_2351
 *  net.minecraft.class_238
 *  net.minecraft.class_2401
 *  net.minecraft.class_243
 *  net.minecraft.class_2464
 *  net.minecraft.class_2533
 *  net.minecraft.class_265
 *  net.minecraft.class_2680
 *  net.minecraft.class_2741
 *  net.minecraft.class_2746
 *  net.minecraft.class_2769
 *  net.minecraft.class_310
 *  net.minecraft.class_3708
 *  net.minecraft.class_3749
 *  net.minecraft.class_4076
 *  net.minecraft.class_4184
 *  net.minecraft.class_4587
 *  net.minecraft.class_5172
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.blocks.BlockAnimSettings;
import net.millida.core.hud.visual.blocks.BlockAnimations;
import net.millida.core.hud.visual.blocks.BlockBox;
import net.millida.core.hud.visual.blocks.BlockKind;
import net.millida.core.hud.visual.blocks.BlockMotion;
import net.millida.core.hud.visual.blocks.BlockSplit;
import net.millida.core.hud.visual.blocks.BlockSway;
import net.millida.mod.hud.HudBlockAnimDraw;
import net.millida.mod.mixin.HudBlockAnimPredictAccessor;
import net.minecraft.class_11659;
import net.minecraft.class_1922;
import net.minecraft.class_2269;
import net.minecraft.class_2323;
import net.minecraft.class_2338;
import net.minecraft.class_2349;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_2401;
import net.minecraft.class_243;
import net.minecraft.class_2464;
import net.minecraft.class_2533;
import net.minecraft.class_265;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2746;
import net.minecraft.class_2769;
import net.minecraft.class_310;
import net.minecraft.class_3708;
import net.minecraft.class_3749;
import net.minecraft.class_4076;
import net.minecraft.class_4184;
import net.minecraft.class_4587;
import net.minecraft.class_5172;
import net.minecraft.class_638;
import net.minecraft.class_746;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public final class HudBlockAnims {
    private static final long SCAN_MILLIS = 500L;
    private static final int SCAN_SLICES = 5;
    private static final int COLUMN_LIMIT = 6;
    private static final int SCAN_RADIUS = 12;
    private static final double VIEW_MARGIN_DEGREES = 25.0;
    private static final BlockAnimations ANIMATIONS = BlockAnimations.client();
    private static final BlockAnimations.Sections SECTIONS = new BlockAnimations.Sections(){

        @Override
        public void dirty(int x, int y, int z) {
            class_638 level = class_310.method_1551().field_1687;
            if (level != null) {
                int sx = class_4076.method_18675((int)x);
                int sy = class_4076.method_18675((int)y);
                int sz = class_4076.method_18675((int)z);
                level.method_62146(sx, sy, sz, sx, sy, sz);
            }
        }
    };
    private static class_638 lastLevel;
    private static long nextSlice;
    private static int slice;

    private HudBlockAnims() {
    }

    public static boolean hidden(class_2338 pos) {
        return ANIMATIONS.hidden(pos.method_10263(), pos.method_10264(), pos.method_10260());
    }

    public static float shulker(float progress) {
        return BlockAnimations.shulker(progress);
    }

    public static void changed(class_638 level, class_2338 pos, class_2680 from, class_2680 to) {
        BlockKind kind;
        boolean tracked;
        class_310 client = class_310.method_1551();
        class_746 player = client.field_1724;
        if (level != client.field_1687 || player == null || from == to) {
            return;
        }
        BlockAnimSettings settings = BlockAnimSettings.current();
        boolean bl = tracked = ANIMATIONS.motion(pos.method_10263(), pos.method_10264(), pos.method_10260()) != null;
        if (settings == null && !tracked) {
            return;
        }
        boolean own = ((HudBlockAnimPredictAccessor)level).millida$prediction().method_41943();
        BlockKind blockKind = kind = settings == null ? null : HudBlockAnims.kind(from, to, own);
        if (kind == null && !tracked) {
            return;
        }
        class_2338 at = pos.method_10062();
        BlockBox fromBox = kind == null ? null : HudBlockAnims.box(from, level, at);
        BlockBox toBox = kind == null ? null : HudBlockAnims.box(to, level, at);
        BlockSplit split = kind == null ? null : HudBlockAnims.split(kind, fromBox, from, to, at);
        ANIMATIONS.start(kind == null ? null : settings, kind, at.method_10263(), at.method_10264(), at.method_10260(), fromBox, toBox, split, from, to, player.method_23317(), player.method_23318(), player.method_23321(), System.currentTimeMillis(), SECTIONS);
    }

    static BlockKind kind(class_2680 from, class_2680 to, boolean own) {
        if (from.method_26204() == to.method_26204()) {
            if (from.method_26204() instanceof class_2323) {
                return HudBlockAnims.flipped(from, to, class_2741.field_12537) ? BlockKind.DOOR : null;
            }
            if (from.method_26204() instanceof class_2533) {
                return HudBlockAnims.flipped(from, to, class_2741.field_12537) ? BlockKind.TRAPDOOR : null;
            }
            if (from.method_26204() instanceof class_2349) {
                return HudBlockAnims.flipped(from, to, class_2741.field_12537) ? BlockKind.GATE : null;
            }
            if (from.method_26204() instanceof class_2401) {
                return HudBlockAnims.flipped(from, to, class_2741.field_12484) ? BlockKind.LEVER : null;
            }
            if (from.method_26204() instanceof class_2269) {
                return HudBlockAnims.flipped(from, to, class_2741.field_12484) ? BlockKind.BUTTON : null;
            }
            if (from.method_26204() instanceof class_3708) {
                return HudBlockAnims.flipped(from, to, class_2741.field_12537) ? BlockKind.BARREL : null;
            }
            return null;
        }
        if (!own) {
            return null;
        }
        if ((from.method_26215() || from.method_45474()) && !to.method_26215() && to.method_26217() == class_2464.field_11458) {
            return BlockKind.PLACE;
        }
        if (to.method_26215() && !from.method_26215() && from.method_26217() == class_2464.field_11458) {
            return BlockKind.BREAK;
        }
        return null;
    }

    private static boolean flipped(class_2680 from, class_2680 to, class_2746 property) {
        return from.method_28498((class_2769)property) && to.method_28498((class_2769)property) && !((Boolean)from.method_11654((class_2769)property)).equals(to.method_11654((class_2769)property));
    }

    private static BlockBox box(class_2680 state, class_638 level, class_2338 pos) {
        class_265 shape = state.method_26218((class_1922)level, pos);
        if (shape.method_1110()) {
            return null;
        }
        class_238 bounds = shape.method_1107();
        return new BlockBox(bounds.field_1323, bounds.field_1322, bounds.field_1321, bounds.field_1320, bounds.field_1325, bounds.field_1324);
    }

    private static BlockSplit split(BlockKind kind, BlockBox outline, class_2680 from, class_2680 to, class_2338 pos) {
        if (!kind.split()) {
            return null;
        }
        float[] before = HudBlockAnimDraw.centroids(from, pos);
        float[] after = HudBlockAnimDraw.centroids(to, pos);
        return kind == BlockKind.LEVER ? BlockSplit.lever(outline, before, after) : BlockSplit.gate(outline, before, after);
    }

    public static void submit(class_4587 pose, class_11659 collector) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level != lastLevel) {
            ANIMATIONS.forget();
            lastLevel = level;
        }
        if (level == null || player == null) {
            return;
        }
        long now = System.currentTimeMillis();
        BlockAnimSettings settings = BlockAnimSettings.current();
        if (settings == null) {
            if (!ANIMATIONS.idle()) {
                ANIMATIONS.clear(SECTIONS);
            }
            return;
        }
        long started = System.nanoTime();
        ANIMATIONS.update(now, SECTIONS);
        HudBlockAnims.sways(level, player, settings, now);
        HudBlockAnims.draw(client, level, pose, collector, now);
        ANIMATIONS.slot().spent(System.nanoTime() - started, now);
    }

    private static void sways(class_638 level, class_746 player, BlockAnimSettings settings, long now) {
        if (now >= nextSlice) {
            nextSlice = now + 100L;
            if (settings.lanterns() && ANIMATIONS.meshHookSeen()) {
                HudBlockAnims.scan(level, player.method_24515(), Math.min(12, settings.radius()), slice);
            }
            if ((slice = (slice + 1) % 5) == 0) {
                ANIMATIONS.settleSways(settings, player.method_23317(), player.method_23318(), player.method_23321(), now, SECTIONS);
            }
        }
        class_243 move = player.method_18798();
        ANIMATIONS.stepSways(settings, now, level.method_8419(), player.method_23317(), player.method_23318(), player.method_23321(), move.field_1352, move.field_1350, player.method_17682());
    }

    private static void scan(class_638 level, class_2338 center, int radius, int part) {
        class_2338.class_2339 cursor = new class_2338.class_2339();
        int rows = radius * 2 + 1;
        int from = -radius + rows * part / 5;
        int to = -radius + rows * (part + 1) / 5;
        for (int dx = from; dx < to; ++dx) {
            for (int dz = -radius; dz <= radius; ++dz) {
                for (int dy = -radius; dy <= radius; ++dy) {
                    cursor.method_10103(center.method_10263() + dx, center.method_10264() + dy, center.method_10260() + dz);
                    class_2680 state = level.method_8320((class_2338)cursor);
                    if (!(state.method_26204() instanceof class_3749) && !HudBlockAnims.column(state)) continue;
                    HudBlockAnims.offer(level, (class_2338)cursor, state);
                }
            }
        }
    }

    private static boolean column(class_2680 state) {
        return state.method_26204() instanceof class_5172 && state.method_28498((class_2769)class_2741.field_12496) && state.method_11654((class_2769)class_2741.field_12496) == class_2350.class_2351.field_11052;
    }

    private static boolean hanging(class_2680 state) {
        return state.method_26204() instanceof class_3749 && state.method_28498((class_2769)class_2741.field_16561) && (Boolean)state.method_11654((class_2769)class_2741.field_16561) != false;
    }

    private static void offer(class_638 level, class_2338 pos, class_2680 state) {
        boolean lantern = state.method_26204() instanceof class_3749;
        if (lantern && !HudBlockAnims.hanging(state)) {
            ANIMATIONS.offer(new BlockSway(pos.method_10263(), pos.method_10264(), pos.method_10260(), pos.method_10264(), false));
            return;
        }
        class_2680 below = level.method_8320(pos.method_10074());
        if (!lantern && (HudBlockAnims.column(below) || HudBlockAnims.hanging(below))) {
            return;
        }
        int top = pos.method_10264();
        class_2338.class_2339 up = pos.method_25503();
        for (int i = 0; i < 6; ++i) {
            up.method_10098(class_2350.field_11036);
            if (!HudBlockAnims.column(level.method_8320((class_2338)up))) break;
            top = up.method_10264();
        }
        ANIMATIONS.offer(new BlockSway(pos.method_10263(), pos.method_10264(), pos.method_10260(), top, true));
    }

    private static void draw(class_310 client, class_638 level, class_4587 pose, class_11659 collector, long now) {
        class_2338 at;
        class_2680 state;
        class_4184 camera = client.method_1561().field_4686;
        if (camera == null) {
            return;
        }
        class_243 eye = camera.method_71156();
        float[] look = HudBlockAnimDraw.look(camera);
        double aspect = client.method_22683().method_4506() <= 0 ? 1.0 : (double)client.method_22683().method_4489() / (double)client.method_22683().method_4506();
        double cos = BlockAnimations.cosHalfView((double)((Integer)client.field_1690.method_41808().method_41753()).intValue() + 25.0, aspect);
        float[] matrix = new float[16];
        class_2338.class_2339 cursor = new class_2338.class_2339();
        for (BlockMotion motion : ANIMATIONS.motions()) {
            Object drawn = motion.drawn(now);
            if (!(drawn instanceof class_2680) || !HudBlockAnims.visible(eye, look, cos, motion.x(), motion.y(), motion.z())) continue;
            state = (class_2680)drawn;
            at = new class_2338(motion.x(), motion.y(), motion.z());
            if (motion.kind().split() && motion.split() != null && !motion.released()) {
                for (int group = 0; group < 3; ++group) {
                    motion.pose(group, now, matrix);
                    HudBlockAnims.place(pose, eye, at, matrix);
                    HudBlockAnimDraw.part(pose, collector, level, at, state, motion.split(), group);
                    pose.method_22909();
                }
                continue;
            }
            motion.pose(0, now, matrix);
            HudBlockAnims.place(pose, eye, at, matrix);
            HudBlockAnimDraw.whole(pose, collector, level, at, state);
            pose.method_22909();
        }
        for (BlockSway sway : ANIMATIONS.sways()) {
            for (int y = sway.bottom(); y <= sway.top(); ++y) {
                if (ANIMATIONS.motion(sway.x(), y, sway.z()) != null || !HudBlockAnims.visible(eye, look, cos, sway.x(), y, sway.z())) continue;
                cursor.method_10103(sway.x(), y, sway.z());
                state = level.method_8320((class_2338)cursor);
                if (state.method_26215()) continue;
                at = cursor.method_10062();
                sway.pose(y, matrix);
                HudBlockAnims.place(pose, eye, at, matrix);
                HudBlockAnimDraw.whole(pose, collector, level, at, state);
                pose.method_22909();
            }
        }
    }

    private static boolean visible(class_243 eye, float[] look, double cos, int x, int y, int z) {
        return BlockAnimations.inView((double)x + 0.5 - eye.field_1352, (double)y + 0.5 - eye.field_1351, (double)z + 0.5 - eye.field_1350, look[0], look[1], look[2], cos);
    }

    private static void place(class_4587 pose, class_243 eye, class_2338 at, float[] matrix) {
        pose.method_22903();
        pose.method_22904((double)at.method_10263() - eye.field_1352, (double)at.method_10264() - eye.field_1351, (double)at.method_10260() - eye.field_1350);
        pose.method_34425((Matrix4fc)new Matrix4f().set(matrix));
    }
}

