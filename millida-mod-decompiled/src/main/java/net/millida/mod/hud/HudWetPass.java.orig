/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_243
 *  net.minecraft.class_276
 *  net.minecraft.class_279
 *  net.minecraft.class_279$class_9961
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_757
 *  net.minecraft.class_9909
 *  net.minecraft.class_9922
 *  net.minecraft.class_9925
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4fc
 */
package net.millida.mod.hud;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.WetWorld;
import net.millida.mod.hud.HudPostAccess;
import net.millida.mod.hud.HudWetTargets;
import net.millida.mod.mixin.HudResourcePoolAccessor;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_243;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_757;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import net.minecraft.class_9925;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4fc;

public final class HudWetPass {
    static final class_2960 MAIN = class_2960.method_60656((String)"main");
    static final class_2960 BEFORE = class_2960.method_60655((String)"millida", (String)"wet_before");
    static final class_2960 AFTER = class_2960.method_60655((String)"millida", (String)"wet_after");
    static final Set<class_2960> TARGETS = new HashSet<class_2960>(Arrays.asList(MAIN, BEFORE, AFTER));
    static final class_2960 CHAIN = class_2960.method_60655((String)"millida", (String)"wet_world");
    static final class_2960 DATA = class_2960.method_60655((String)"millida", (String)"textures/effect/wet_world_data.png");
    private static final Matrix4f PROJECTION = new Matrix4f();
    private static final Matrix4f INVERSE_PROJECTION = new Matrix4f();
    private static final Matrix4f WORLD_FROM_VIEW = new Matrix4f();
    private static final float[] VALUES = new float[52];
    private static final int[] TEXELS = new int[64];
    private static final float[] HORIZON = new float[3];
    private static boolean captured;
    private static boolean snapping;
    private static boolean snappedBefore;
    private static boolean snapped;
    private static class_276 before;
    private static class_276 after;
    private static boolean tried;
    private static boolean broken;
    private static class_1043 data;
    private static boolean irisLooked;
    private static Object iris;
    private static Method irisPackInUse;

    private HudWetPass() {
    }

    public static void capture(Matrix4fc view, Matrix4fc projection, Vector4fc fogColor) {
        PROJECTION.set(projection);
        WORLD_FROM_VIEW.set(view).invert();
        HudWetPass.HORIZON[0] = fogColor.x();
        HudWetPass.HORIZON[1] = fogColor.y();
        HudWetPass.HORIZON[2] = fogColor.z();
        captured = true;
        snappedBefore = false;
        snapped = false;
        snapping = !broken && HudHooks.started() && (!tried || WetWorld.amount() > 0.0f || WetWorld.waterAmount() > 0.0f);
    }

    public static void beforeTranslucent() {
        if (!snapping) {
            return;
        }
        class_276 source = HudWetPass.translucentDepth();
        if (source == null) {
            snapping = false;
            return;
        }
        HudWetPass.fit(source);
        if (before == null || after == null) {
            snapping = false;
            return;
        }
        before.method_29329(source);
        snappedBefore = true;
    }

    public static void afterTranslucent() {
        if (!snapping || !snappedBefore) {
            return;
        }
        snapping = false;
        class_276 source = HudWetPass.translucentDepth();
        if (source == null || source.field_1482 != HudWetPass.after.field_1482 || source.field_1481 != HudWetPass.after.field_1481) {
            return;
        }
        after.method_29329(source);
        snapped = true;
    }

    public static void frame() {
        boolean fresh = captured && snapped;
        captured = false;
        snapped = false;
        snapping = false;
        class_310 client = class_310.method_1551();
        if (!fresh || broken || client.field_1687 == null || !HudHooks.started()) {
            return;
        }
        if (!tried) {
            tried = true;
            if (!HudWetPass.register(client) || HudWetPass.chain(client) == null || HudPostAccess.mainTarget(client) == null) {
                broken = true;
                HudWetPass.release(client);
                return;
            }
            HudHooks.provide("visual.wet_world");
        }
        float amount = WetWorld.amount();
        float water = WetWorld.waterAmount();
        if (amount <= 0.0f && water <= 0.0f) {
            HudWetPass.releaseDepth();
            return;
        }
        if (HudWetPass.shaderPackInUse()) {
            return;
        }
        class_276 main = HudPostAccess.mainTarget(client);
        class_279 chain = HudWetPass.chain(client);
        if (main == null || chain == null || before == null || main.field_1482 != HudWetPass.before.field_1482 || main.field_1481 != HudWetPass.before.field_1481 || !HudWetPass.upload(client, amount, water)) {
            return;
        }
        class_9909 frame = new class_9909();
        Targets targets = new Targets((class_9925<class_276>)frame.method_61914("main", (Object)main), (class_9925<class_276>)frame.method_61914("millida_wet_before", (Object)before), (class_9925<class_276>)frame.method_61914("millida_wet_after", (Object)after));
        chain.method_62234(frame, main.field_1482, main.field_1481, (class_279.class_9961)targets);
        class_757 renderer = client.field_1773;
        frame.method_61909((class_9922)((HudResourcePoolAccessor)renderer).millida$resourcePool());
    }

    private static class_276 translucentDepth() {
        class_310 client = class_310.method_1551();
        class_276 translucent = HudWetTargets.translucent(client);
        return translucent != null ? translucent : HudPostAccess.mainTarget(client);
    }

    private static void fit(class_276 source) {
        if (before == null || HudWetPass.before.field_1482 != source.field_1482 || HudWetPass.before.field_1481 != source.field_1481) {
            HudWetPass.releaseDepth();
            before = HudWetTargets.depth("millida wet before", source.field_1482, source.field_1481);
            after = HudWetTargets.depth("millida wet after", source.field_1482, source.field_1481);
        }
    }

    private static void releaseDepth() {
        if (before != null) {
            before.method_1238();
            before = null;
        }
        if (after != null) {
            after.method_1238();
            after = null;
        }
    }

    private static class_279 chain(class_310 client) {
        return HudPostAccess.shaders(client).method_62941(CHAIN, TARGETS);
    }

    private static boolean register(class_310 client) {
        if (data != null) {
            return true;
        }
        class_1011 image = new class_1011(64, 1, false);
        try {
            data = new class_1043(() -> ((class_2960)DATA).toString(), image);
        }
        catch (RuntimeException failed) {
            image.close();
            HudHooks.logger().warn("Wet world data texture could not be made: " + String.valueOf(failed));
            return false;
        }
        client.method_1531().method_4616(DATA, (class_1044)data);
        return true;
    }

    private static boolean upload(class_310 client, float amount, float water) {
        class_1011 image;
        class_1011 class_10112 = image = data == null ? null : data.method_4525();
        if (image == null) {
            return false;
        }
        INVERSE_PROJECTION.set((Matrix4fc)PROJECTION).invert();
        INVERSE_PROJECTION.get(VALUES, 0);
        PROJECTION.get(VALUES, 16);
        for (int column = 0; column < 3; ++column) {
            for (int row = 0; row < 3; ++row) {
                HudWetPass.VALUES[32 + column * 3 + row] = WORLD_FROM_VIEW.get(column, row);
            }
        }
        class_243 at = client.method_1561().field_4686.method_71156();
        HudWetPass.VALUES[41] = WetWorld.patternOffset(at.field_1352);
        HudWetPass.VALUES[42] = WetWorld.patternOffset(at.field_1351);
        HudWetPass.VALUES[43] = WetWorld.patternOffset(at.field_1350);
        System.arraycopy(HORIZON, 0, VALUES, 44, HORIZON.length);
        HudWetPass.VALUES[47] = amount;
        HudWetPass.VALUES[48] = WetWorld.coverage();
        HudWetPass.VALUES[49] = water;
        HudWetPass.VALUES[50] = WetWorld.rippleSeconds(System.currentTimeMillis());
        HudWetPass.VALUES[51] = WetWorld.gloss();
        WetWorld.pack(VALUES, TEXELS);
        for (int x = 0; x < 64; ++x) {
            image.method_61941(x, 0, TEXELS[x]);
        }
        data.method_4524();
        return true;
    }

    private static void release(class_310 client) {
        HudWetPass.releaseDepth();
        if (data != null) {
            client.method_1531().method_4615(DATA);
            data = null;
        }
    }

    private static boolean shaderPackInUse() {
        if (!irisLooked) {
            irisLooked = true;
            try {
                Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
                iris = api.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
                irisPackInUse = api.getMethod("isShaderPackInUse", new Class[0]);
            }
            catch (ReflectiveOperationException absent) {
                irisPackInUse = null;
            }
            catch (LinkageError absent) {
                irisPackInUse = null;
            }
        }
        if (irisPackInUse == null || iris == null) {
            return false;
        }
        try {
            return Boolean.TRUE.equals(irisPackInUse.invoke(iris, new Object[0]));
        }
        catch (ReflectiveOperationException failed) {
            HudHooks.logger().warn("Wet world is off: Iris did not say whether a shader pack is active: " + String.valueOf(failed));
            broken = true;
            return true;
        }
    }

    static final class Targets
    implements class_279.class_9961 {
        private class_9925<class_276> main;
        private class_9925<class_276> before;
        private class_9925<class_276> after;

        Targets(class_9925<class_276> main, class_9925<class_276> before, class_9925<class_276> after) {
            this.main = main;
            this.before = before;
            this.after = after;
        }

        public void method_62225(class_2960 id, class_9925<class_276> handle) {
            if (MAIN.equals((Object)id)) {
                this.main = handle;
            } else if (BEFORE.equals((Object)id)) {
                this.before = handle;
            } else if (AFTER.equals((Object)id)) {
                this.after = handle;
            }
        }

        public class_9925<class_276> method_62224(class_2960 id) {
            if (MAIN.equals((Object)id)) {
                return this.main;
            }
            if (BEFORE.equals((Object)id)) {
                return this.before;
            }
            return AFTER.equals((Object)id) ? this.after : null;
        }
    }
}

