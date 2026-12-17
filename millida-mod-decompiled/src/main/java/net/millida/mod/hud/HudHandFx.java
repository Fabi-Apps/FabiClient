/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_276
 *  net.minecraft.class_279
 *  net.minecraft.class_279$class_9961
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_746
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
import net.millida.core.hud.visual.hand.HandFxLook;
import net.millida.mod.hud.HudLayerCaps;
import net.millida.mod.hud.HudPostAccess;
import net.millida.mod.hud.HudTextures;
import net.millida.mod.mixin.HudResourcePoolAccessor;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_746;
import net.minecraft.class_757;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import net.minecraft.class_9925;

public final class HudHandFx {
    static final class_2960 MAIN = class_2960.method_60656((String)"main");
    static final class_2960 BEFORE = class_2960.method_60655((String)"millida", (String)"hand_before");
    static final class_2960 CHAIN = class_2960.method_60655((String)"millida", (String)"hand_fx");
    static final class_2960 CAPTURE = class_2960.method_60655((String)"millida", (String)"hand_fx_before");
    static final class_2960 TINT = class_2960.method_60655((String)"millida", (String)"textures/effect/hand_fx_tint.png");
    static final Set<class_2960> TARGETS = new HashSet<class_2960>(Arrays.asList(MAIN, BEFORE));
    private static final int[] PIXELS = new int[4];
    private static class_276 before;
    private static class_2960 tint;
    private static boolean tried;
    private static boolean captured;
    private static boolean broken;

    private HudHandFx() {
    }

    public static void before() {
        class_279 copy;
        captured = false;
        class_310 client = class_310.method_1551();
        if (broken || client.field_1687 == null || !HudHooks.started() || HudLayerCaps.handsInRenderState()) {
            return;
        }
        HudHandFx.probe(client);
        if (!HudHandFx.wanted(client)) {
            HudHandFx.release();
            return;
        }
        class_276 main = HudPostAccess.mainTarget(client);
        if (main == null || !HudHandFx.uploadTint(client)) {
            return;
        }
        if (before == null || HudHandFx.before.field_1482 != main.field_1482 || HudHandFx.before.field_1481 != main.field_1481) {
            HudHandFx.release();
            before = HudPostAccess.createTarget(main);
            if (before == null) {
                broken = true;
                return;
            }
        }
        if ((copy = HudPostAccess.shaders(client).method_62941(CAPTURE, TARGETS)) == null) {
            broken = true;
            return;
        }
        HudHandFx.run(client, copy, main);
        captured = true;
    }

    public static void after() {
        if (!captured) {
            return;
        }
        captured = false;
        class_310 client = class_310.method_1551();
        class_276 main = HudPostAccess.mainTarget(client);
        if (main == null || before == null || main.field_1482 != HudHandFx.before.field_1482 || main.field_1481 != HudHandFx.before.field_1481 || !HudHandFx.uploadTint(client)) {
            return;
        }
        class_279 chain = HudPostAccess.shaders(client).method_62941(CHAIN, TARGETS);
        if (chain == null) {
            broken = true;
            return;
        }
        HudHandFx.run(client, chain, main);
    }

    private static void probe(class_310 client) {
        if (tried) {
            return;
        }
        tried = true;
        if (tint == null) {
            HudHandFx.seedTint(client);
        }
        if (HudPostAccess.shaders(client).method_62941(CHAIN, TARGETS) != null && HudPostAccess.shaders(client).method_62941(CAPTURE, TARGETS) != null) {
            HudHooks.provide("visual.hand_fx");
        }
    }

    private static void run(class_310 client, class_279 chain, class_276 main) {
        class_9909 frame = new class_9909();
        Targets targets = new Targets((class_9925<class_276>)frame.method_61914("main", (Object)main), (class_9925<class_276>)frame.method_61914("millida_hand_before", (Object)before));
        chain.method_62234(frame, main.field_1482, main.field_1481, (class_279.class_9961)targets);
        class_757 renderer = client.field_1773;
        frame.method_61909((class_9922)((HudResourcePoolAccessor)renderer).millida$resourcePool());
    }

    private static boolean wanted(class_310 client) {
        class_746 player = client.field_1724;
        if (!HandFxLook.wanted() || player == null) {
            return false;
        }
        return !HandFxLook.itemsOnly() || !player.method_6047().method_7960() || !player.method_6079().method_7960();
    }

    private static boolean uploadTint(class_310 client) {
        if (!HandFxLook.tint(System.currentTimeMillis(), PIXELS)) {
            return false;
        }
        if (tint == null) {
            HudHandFx.seedTint(client);
        } else {
            HudTextures.update(tint, 4, 1, PIXELS);
        }
        return tint != null;
    }

    private static void seedTint(class_310 client) {
        tint = HudTextures.upload(4, 1, PIXELS);
        class_1043 texture = HudTextures.texture(tint);
        if (texture != null) {
            client.method_1531().method_4616(TINT, (class_1044)texture);
        }
    }

    private static void release() {
        if (before != null) {
            before.method_1238();
            before = null;
        }
    }

    static final class Targets
    implements class_279.class_9961 {
        private class_9925<class_276> main;
        private class_9925<class_276> before;

        Targets(class_9925<class_276> main, class_9925<class_276> before) {
            this.main = main;
            this.before = before;
        }

        public void method_62225(class_2960 id, class_9925<class_276> handle) {
            if (MAIN.equals((Object)id)) {
                this.main = handle;
            } else if (BEFORE.equals((Object)id)) {
                this.before = handle;
            }
        }

        public class_9925<class_276> method_62224(class_2960 id) {
            if (MAIN.equals((Object)id)) {
                return this.main;
            }
            return BEFORE.equals((Object)id) ? this.before : null;
        }
    }
}

