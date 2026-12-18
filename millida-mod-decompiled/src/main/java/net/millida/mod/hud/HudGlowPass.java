/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  com.mojang.blaze3d.textures.GpuTextureView
 *  net.minecraft.class_10055
 *  net.minecraft.class_1011
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_1657
 *  net.minecraft.class_1921
 *  net.minecraft.class_276
 *  net.minecraft.class_279
 *  net.minecraft.class_279$class_9961
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_4588
 *  net.minecraft.class_4597
 *  net.minecraft.class_4597$class_4598
 *  net.minecraft.class_6367
 *  net.minecraft.class_757
 *  net.minecraft.class_9799
 *  net.minecraft.class_9909
 *  net.minecraft.class_9922
 *  net.minecraft.class_9925
 */
package net.millida.mod.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.BodyGlowLook;
import net.millida.mod.hud.HudPostAccess;
import net.millida.mod.hud.HudVersion;
import net.millida.mod.mixin.HudResourcePoolAccessor;
import net.minecraft.class_10055;
import net.minecraft.class_1011;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_1657;
import net.minecraft.class_1921;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_4588;
import net.minecraft.class_4597;
import net.minecraft.class_6367;
import net.minecraft.class_757;
import net.minecraft.class_9799;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import net.minecraft.class_9925;

public final class HudGlowPass {
    public static final boolean SUPPORTED = true;
    public static final int MARK = 0x1FFFFFF;
    static final class_2960 MAIN = class_2960.method_60656((String)"main");
    static final class_2960 CHAIN = class_2960.method_60655((String)"millida", (String)"body_glow");
    static final class_2960 MASK = class_2960.method_60655((String)"millida", (String)"glow_mask");
    static final class_2960 TINT = class_2960.method_60655((String)"millida", (String)"textures/effect/body_glow_tint.png");
    static final Set<class_2960> TARGETS = new HashSet<class_2960>(Arrays.asList(MAIN, MASK));
    private static final int BUFFER_BYTES = 1536;
    private static final int[] PIXELS = new int[4];
    private static final class_4588 DROP = new Dropped();
    private static class_276 mask;
    private static class_1043 tint;
    private static class_4597.class_4598 source;
    private static GpuTextureView savedColor;
    private static GpuTextureView savedDepth;
    private static boolean marked;
    private static boolean capturing;
    private static boolean drawn;
    private static boolean broken;

    private HudGlowPass() {
    }

    public static void mark(Object entity, Object rendered) {
        class_310 client;
        if (broken || !(entity instanceof class_1657) || !(rendered instanceof class_10055) || !HudHooks.started()) {
            return;
        }
        class_10055 state = (class_10055)rendered;
        if (state.field_53333 || state.field_61821 != 0) {
            return;
        }
        class_1657 player = (class_1657)entity;
        client = class_310.method_1551();
        if (BodyGlowLook.wanted(player == client.field_1724, HudVersion.thirdPerson(client), player.method_5820())) {
            state.field_61821 = 0x1FFFFFF;
            marked = true;
        }
    }

    public static void begin() {
        capturing = false;
        boolean wanted = marked;
        marked = false;
        if (broken || !BodyGlowLook.tint(System.currentTimeMillis(), PIXELS)) {
            HudGlowPass.release();
            return;
        }
        if (!wanted) {
            return;
        }
        class_276 main = HudPostAccess.mainTarget(class_310.method_1551());
        if (main == null) {
            return;
        }
        if (mask == null || HudGlowPass.mask.field_1482 != main.field_1482 || HudGlowPass.mask.field_1481 != main.field_1481) {
            HudGlowPass.release();
            mask = new class_6367("millida body glow", main.field_1482, main.field_1481, true);
        }
        RenderSystem.getDevice().createCommandEncoder().clearColorTexture(mask.method_30277(), 0);
        mask.method_29329(main);
        capturing = true;
    }

    public static Object buffer(Object type) {
        if (!capturing) {
            return DROP;
        }
        if (source == null) {
            source = class_4597.method_22991((class_9799)new class_9799(1536));
        }
        drawn = true;
        HudGlowPass.redirect();
        try {
            class_4588 class_45882 = source.method_73477((class_1921)type);
            return class_45882;
        }
        finally {
            HudGlowPass.restore();
        }
    }

    public static void flush() {
        if (!capturing) {
            return;
        }
        capturing = false;
        if (source == null) {
            return;
        }
        HudGlowPass.redirect();
        try {
            source.method_22993();
        }
        finally {
            HudGlowPass.restore();
        }
    }

    public static void composite() {
        if (!drawn || mask == null) {
            return;
        }
        drawn = false;
        class_310 client = class_310.method_1551();
        class_276 main = HudPostAccess.mainTarget(client);
        if (main == null || main.field_1482 != HudGlowPass.mask.field_1482 || main.field_1481 != HudGlowPass.mask.field_1481 || !HudGlowPass.uploadTint(client)) {
            return;
        }
        class_279 chain = HudPostAccess.shaders(client).method_62941(CHAIN, TARGETS);
        if (chain == null) {
            broken = true;
            HudGlowPass.release();
            return;
        }
        class_9909 frame = new class_9909();
        Targets targets = new Targets((class_9925<class_276>)frame.method_61914("main", main), (class_9925<class_276>)frame.method_61914("millida_glow_mask", mask));
        chain.method_62234(frame, main.field_1482, main.field_1481, (class_279.class_9961)targets);
        class_757 renderer = client.field_1773;
        frame.method_61909((class_9922)((HudResourcePoolAccessor)renderer).millida$resourcePool());
    }

    private static boolean uploadTint(class_310 client) {
        class_1011 image;
        if (!BodyGlowLook.tint(System.currentTimeMillis(), PIXELS)) {
            return false;
        }
        if (tint == null) {
            tint = new class_1043(() -> ((class_2960)TINT).toString(), new class_1011(4, 1, false));
            client.method_1531().method_4616(TINT, (class_1044)tint);
        }
        if ((image = tint.method_4525()) == null) {
            return false;
        }
        for (int x = 0; x < 4; ++x) {
            image.method_61941(x, 0, PIXELS[x]);
        }
        tint.method_4524();
        return true;
    }

    private static void redirect() {
        savedColor = RenderSystem.outputColorTextureOverride;
        savedDepth = RenderSystem.outputDepthTextureOverride;
        RenderSystem.outputColorTextureOverride = mask.method_71639();
        RenderSystem.outputDepthTextureOverride = mask.method_71640();
    }

    private static void restore() {
        RenderSystem.outputColorTextureOverride = savedColor;
        RenderSystem.outputDepthTextureOverride = savedDepth;
        savedColor = null;
        savedDepth = null;
    }

    private static void release() {
        drawn = false;
        if (mask != null) {
            mask.method_1238();
            mask = null;
        }
    }

    static final class Targets
    implements class_279.class_9961 {
        private class_9925<class_276> main;
        private class_9925<class_276> mask;

        Targets(class_9925<class_276> main, class_9925<class_276> mask) {
            this.main = main;
            this.mask = mask;
        }

        public void method_62225(class_2960 id, class_9925<class_276> handle) {
            if (MAIN.equals((Object)id)) {
                this.main = handle;
            } else if (MASK.equals((Object)id)) {
                this.mask = handle;
            }
        }

        public class_9925<class_276> method_62224(class_2960 id) {
            if (MAIN.equals((Object)id)) {
                return this.main;
            }
            return MASK.equals((Object)id) ? this.mask : null;
        }
    }

    static final class Dropped
    implements class_4588 {
        Dropped() {
        }

        public class_4588 method_22912(float x, float y, float z) {
            return this;
        }

        public class_4588 method_1336(int red, int green, int blue, int alpha) {
            return this;
        }

        public class_4588 method_39415(int argb) {
            return this;
        }

        public class_4588 method_22913(float u, float v) {
            return this;
        }

        public class_4588 method_60796(int u, int v) {
            return this;
        }

        public class_4588 method_22921(int u, int v) {
            return this;
        }

        public class_4588 method_22914(float x, float y, float z) {
            return this;
        }

        public class_4588 method_75298(float width) {
            return this;
        }
    }
}

