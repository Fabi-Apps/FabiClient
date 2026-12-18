/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_1937
 *  net.minecraft.class_276
 *  net.minecraft.class_279
 *  net.minecraft.class_279$class_9961
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_757
 *  net.minecraft.class_9909
 *  net.minecraft.class_9922
 *  net.minecraft.class_9925
 *  org.joml.Matrix4fc
 */
package net.millida.mod.hud;

import java.util.Collections;
import java.util.Set;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.WetWorld;
import net.millida.core.hud.visual.air.AirEffects;
import net.millida.mod.hud.HudPostAccess;
import net.millida.mod.mixin.HudResourcePoolAccessor;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_1937;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_757;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import net.minecraft.class_9925;
import org.joml.Matrix4fc;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HudSunRays {
    static final class_2960 MAIN = class_2960.method_60656((String)"main");
    static final Set<class_2960> TARGETS = Collections.singleton(MAIN);
    static final class_2960 CHAIN = class_2960.method_60655((String)"millida", (String)"sun_rays");
    static final class_2960 DATA = class_2960.method_60655((String)"millida", (String)"textures/effect/sun_rays_data.png");
    private static final float[] VIEW = new float[16];
    private static final float[] PROJECTION = new float[16];
    private static final float[] VALUES = new float[13];
    private static final int[] TEXELS = new int[16];
    private static boolean captured;
    private static boolean tried;
    private static boolean broken;
    private static class_1043 data;

    private HudSunRays() {
    }

    public static void capture(Matrix4fc view, Matrix4fc projection) {
        view.get(VIEW);
        projection.get(PROJECTION);
        captured = true;
    }

    public static void frame() {
        boolean overworld;
        class_276 main;
        boolean fresh = captured;
        captured = false;
        class_310 client = class_310.method_1551();
        if (!fresh || broken || client.field_1687 == null || !HudHooks.started()) {
            return;
        }
        if (!tried) {
            tried = true;
            if (!HudSunRays.register(client) || HudSunRays.chain(client) == null || HudPostAccess.mainTarget(client) == null) {
                broken = true;
                HudSunRays.release(client);
                return;
            }
            HudHooks.provide("visual.sun_rays");
        }
        if ((main = HudPostAccess.mainTarget(client)) == null || main.field_1481 <= 0) {
            return;
        }
        boolean bl = overworld = client.field_1687.method_27983() == class_1937.field_25179;
        if (!AirEffects.client().rays(VIEW, PROJECTION, (float)main.field_1482 / (float)main.field_1481, overworld, System.currentTimeMillis(), VALUES)) {
            return;
        }
        class_279 chain = HudSunRays.chain(client);
        if (chain == null || !HudSunRays.upload()) {
            return;
        }
        class_9909 frame = new class_9909();
        chain.method_62234(frame, main.field_1482, main.field_1481, (class_279.class_9961)new Targets((class_9925<class_276>)((class_9925<class_276>)((class_9925<class_276>)frame.method_61914("main", main)))));
        class_757 renderer = client.field_1773;
        frame.method_61909((class_9922)((HudResourcePoolAccessor)renderer).millida$resourcePool());
    }

    private static class_279 chain(class_310 client) {
        return HudPostAccess.shaders(client).method_62941(CHAIN, TARGETS);
    }

    private static boolean register(class_310 client) {
        if (data != null) {
            return true;
        }
        class_1011 image = new class_1011(16, 1, false);
        try {
            data = new class_1043(() -> ((class_2960)DATA).toString(), image);
        }
        catch (RuntimeException failed) {
            image.close();
            HudHooks.logger().warn("Sun ray data texture could not be made: " + String.valueOf(failed));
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
        for (int x = 0; x < 16; ++x) {
            image.method_61941(x, 0, TEXELS[x]);
        }
        data.method_4524();
        return true;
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

        Targets(class_9925<class_276> main) {
            this.main = main;
        }

        public void method_62225(class_2960 id, class_9925<class_276> handle) {
            if (MAIN.equals((Object)id)) {
                this.main = handle;
            }
        }

        public class_9925<class_276> method_62224(class_2960 id) {
            return MAIN.equals((Object)id) ? this.main : null;
        }
    }
}

