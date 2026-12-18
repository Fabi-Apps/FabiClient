/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_276
 *  net.minecraft.class_279
 *  net.minecraft.class_279$class_9961
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_757
 *  net.minecraft.class_9909
 *  net.minecraft.class_9922
 *  net.minecraft.class_9925
 */
package net.millida.mod.hud;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.WetWorld;
import net.millida.core.hud.visual.post.PostFx;
import net.millida.mod.hud.HudPostAccess;
import net.millida.mod.mixin.HudResourcePoolAccessor;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_757;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import net.minecraft.class_9925;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudPostFx {
    static final class_2960 MAIN = class_2960.method_60656((String)"main");
    static final class_2960 WORLD = class_2960.method_60655((String)"millida", (String)"world_depth");
    static final Set<class_2960> TARGETS = new HashSet<class_2960>(Arrays.asList(MAIN, WORLD));
    static final class_2960 FULL = class_2960.method_60655((String)"millida", (String)"post_fx");
    static final class_2960 LITE = class_2960.method_60655((String)"millida", (String)"post_fx_lite");
    static final class_2960 DATA = class_2960.method_60655((String)"millida", (String)"textures/effect/post_fx_data.png");
    private static final float[] VALUES = new float[30];
    private static final int[] TEXELS = new int[32];
    private static boolean tried;
    private static boolean broken;
    private static class_1043 data;
    private static class_276 world;
    private static boolean worldFresh;

    private HudPostFx() {
    }

    public static void worldDrawn() {
        worldFresh = false;
        class_310 client = class_310.method_1551();
        if (broken || client.field_1687 == null || !HudHooks.started() || !PostFx.client().wantsDepth()) {
            return;
        }
        class_276 main = HudPostAccess.mainTarget(client);
        if (main == null || main.field_1482 <= 0 || main.field_1481 <= 0) {
            return;
        }
        if (world == null || HudPostFx.world.field_1482 != main.field_1482 || HudPostFx.world.field_1481 != main.field_1481) {
            HudPostFx.releaseWorld();
            world = HudPostAccess.createDepthTarget(main);
            if (world == null) {
                return;
            }
        }
        world.method_29329(main);
        worldFresh = true;
    }

    public static void frame() {
        class_276 main;
        boolean fresh = worldFresh;
        worldFresh = false;
        class_310 client = class_310.method_1551();
        if (broken || client.field_1687 == null || !HudHooks.started()) {
            return;
        }
        if (!tried) {
            tried = true;
            if (!HudPostFx.register(client) || HudPostFx.chain(client, LITE) == null || HudPostFx.chain(client, FULL) == null || HudPostAccess.mainTarget(client) == null) {
                broken = true;
                HudPostFx.release(client);
                return;
            }
            HudHooks.provide("visual.post_fx");
        }
        if ((main = HudPostAccess.mainTarget(client)) == null || main.field_1481 <= 0) {
            return;
        }
        if (!PostFx.client().prepare((float)main.field_1482 / (float)main.field_1481, System.currentTimeMillis(), System.nanoTime(), VALUES)) {
            return;
        }
        class_279 chain = HudPostFx.chain(client, PostFx.bloom(VALUES) ? FULL : LITE);
        if (chain == null || !HudPostFx.upload()) {
            return;
        }
        class_9909 frame = new class_9909();
        class_276 depth = fresh && world != null && HudPostFx.world.field_1482 == main.field_1482 && HudPostFx.world.field_1481 == main.field_1481 ? world : main;
        Targets targets = new Targets((class_9925<class_276>)((class_9925<class_276>)((class_9925<class_276>)frame.method_61914("main", main))), depth == main ? null : frame.method_61914("millida_world_depth", depth));
        chain.method_62234(frame, main.field_1482, main.field_1481, (class_279.class_9961)targets);
        class_757 renderer = client.field_1773;
        frame.method_61909((class_9922)((HudResourcePoolAccessor)renderer).millida$resourcePool());
    }

    private static class_279 chain(class_310 client, class_2960 id) {
        return HudPostAccess.shaders(client).method_62941(id, TARGETS);
    }

    private static boolean register(class_310 client) {
        if (data != null) {
            return true;
        }
        class_1011 image = new class_1011(32, 1, false);
        try {
            data = new class_1043(() -> ((class_2960)DATA).toString(), image);
        }
        catch (RuntimeException failed) {
            image.close();
            HudHooks.logger().warn("Graphics data texture could not be made: " + String.valueOf(failed));
            return false;
        }
        client.method_1531().method_4616(DATA, (class_1044)data);
        return true;
    }

    private static boolean upload() {
        class_1011 image;
        class_1011 class_10112 = image = data == null ? null : data.method_4525();
        if (image == null) {
            return false;
        }
        WetWorld.pack(VALUES, TEXELS);
        for (int x = 0; x < 32; ++x) {
            image.method_61941(x, 0, TEXELS[x]);
        }
        data.method_4524();
        return true;
    }

    private static void releaseWorld() {
        if (world != null) {
            world.method_1238();
            world = null;
        }
    }

    private static void release(class_310 client) {
        if (data != null) {
            client.method_1531().method_4615(DATA);
            data = null;
        }
    }

    static final class Targets
    implements class_279.class_9961 {
        private class_9925<class_276> main;
        private class_9925<class_276> world;

        Targets(class_9925<class_276> main, class_9925<class_276> world) {
            this.main = main;
            this.world = world;
        }

        public void method_62225(class_2960 id, class_9925<class_276> handle) {
            if (MAIN.equals((Object)id)) {
                this.main = handle;
            } else if (WORLD.equals((Object)id)) {
                this.world = handle;
            }
        }

        public class_9925<class_276> method_62224(class_2960 id) {
            if (MAIN.equals((Object)id)) {
                return this.main;
            }
            return WORLD.equals((Object)id) ? (this.world == null ? this.main : this.world) : null;
        }
    }
}

