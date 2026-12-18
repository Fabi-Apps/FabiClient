/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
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
import net.millida.core.hud.visual.MotionBlur;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.mod.hud.HudPostAccess;
import net.millida.mod.mixin.HudResourcePoolAccessor;
import net.minecraft.class_276;
import net.minecraft.class_279;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_757;
import net.minecraft.class_9909;
import net.minecraft.class_9922;
import net.minecraft.class_9925;

public final class HudMotionBlur {
    static final class_2960 MAIN = class_2960.method_60656((String)"main");
    static final class_2960 PREVIOUS = class_2960.method_60655((String)"millida", (String)"previous");
    static final Set<class_2960> TARGETS = new HashSet<class_2960>(Arrays.asList(MAIN, PREVIOUS));
    static final int PROBE_LEVEL = 5;
    private static boolean tried;
    private static class_276 previous;
    private static boolean fresh;

    private HudMotionBlur() {
    }

    public static void frame() {
        class_279 chain;
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null || client.field_1724 == null || !HudHooks.started()) {
            return;
        }
        if (!tried) {
            tried = true;
            if (HudMotionBlur.chain(client, 5) != null && HudPostAccess.mainTarget(client) != null) {
                HudHooks.provide("motion_blur");
            }
        }
        if (!HudHooks.active("motion_blur")) {
            HudMotionBlur.release();
            return;
        }
        float keep = VisualEffects.blurKeep(client.field_1724.method_5705(1.0f), client.field_1724.method_5695(1.0f));
        class_276 main = HudPostAccess.mainTarget(client);
        if (main == null) {
            return;
        }
        if (previous == null || HudMotionBlur.previous.field_1482 != main.field_1482 || HudMotionBlur.previous.field_1481 != main.field_1481) {
            HudMotionBlur.release();
            previous = HudPostAccess.createTarget(main);
            fresh = true;
            if (previous == null) {
                return;
            }
        }
        if ((chain = HudMotionBlur.chain(client, fresh ? 0 : MotionBlur.level(keep))) == null) {
            return;
        }
        fresh = false;
        class_9909 frame = new class_9909();
        Targets targets = new Targets((class_9925<class_276>)frame.method_61914("main", (Object)main), (class_9925<class_276>)frame.method_61914("millida_previous", (Object)previous));
        chain.method_62234(frame, main.field_1482, main.field_1481, (class_279.class_9961)targets);
        class_757 renderer = client.field_1773;
        frame.method_61909((class_9922)((HudResourcePoolAccessor)renderer).millida$resourcePool());
    }

    private static class_279 chain(class_310 client, int level) {
        return HudPostAccess.shaders(client).method_62941(class_2960.method_60655((String)"millida", (String)("motion_blur_" + level)), TARGETS);
    }

    private static void release() {
        if (previous != null) {
            previous.method_1238();
            previous = null;
        }
    }

    static final class Targets
    implements class_279.class_9961 {
        private class_9925<class_276> main;
        private class_9925<class_276> previous;

        Targets(class_9925<class_276> main, class_9925<class_276> previous) {
            this.main = main;
            this.previous = previous;
        }

        public void method_62225(class_2960 id, class_9925<class_276> handle) {
            if (MAIN.equals((Object)id)) {
                this.main = handle;
            } else if (PREVIOUS.equals((Object)id)) {
                this.previous = handle;
            }
        }

        public class_9925<class_276> method_62224(class_2960 id) {
            if (MAIN.equals((Object)id)) {
                return this.main;
            }
            return PREVIOUS.equals((Object)id) ? this.previous : null;
        }
    }
}

