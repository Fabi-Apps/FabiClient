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

import java.util.Collections;
import java.util.Set;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.ColorGrade;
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

public final class HudColorGrade {
    static final class_2960 MAIN = class_2960.method_60656((String)"main");
    static final Set<class_2960> TARGETS = Collections.singleton(MAIN);
    static final String SATURATION = "color_saturation_";
    static final String CONTRAST = "color_contrast_";
    private static boolean tried;

    private HudColorGrade() {
    }

    public static void frame() {
        class_310 client = class_310.method_1551();
        if (client.field_1687 == null || !HudHooks.started()) {
            return;
        }
        if (!tried) {
            tried = true;
            if (HudColorGrade.chain(client, SATURATION, 11) != null && HudPostAccess.mainTarget(client) != null) {
                HudHooks.provide("color_saturation");
            }
        }
        int contrast = ColorGrade.contrastLevel(VisualEffects.colorContrast());
        int saturation = ColorGrade.saturationLevel(VisualEffects.colorSaturation());
        class_279 contrastChain = contrast == 5 ? null : HudColorGrade.chain(client, CONTRAST, contrast);
        class_279 saturationChain = saturation == 10 ? null : HudColorGrade.chain(client, SATURATION, saturation);
        class_276 main = HudPostAccess.mainTarget(client);
        if (contrastChain == null && saturationChain == null || main == null) {
            return;
        }
        class_9909 frame = new class_9909();
        class_279.class_9961 targets = class_279.class_9961.method_62241((class_2960)MAIN, (class_9925)frame.method_61914("main", (Object)main));
        if (contrastChain != null) {
            contrastChain.method_62234(frame, main.field_1482, main.field_1481, targets);
        }
        if (saturationChain != null) {
            saturationChain.method_62234(frame, main.field_1482, main.field_1481, targets);
        }
        class_757 renderer = client.field_1773;
        frame.method_61909((class_9922)((HudResourcePoolAccessor)renderer).millida$resourcePool());
    }

    private static class_279 chain(class_310 client, String row, int level) {
        return HudPostAccess.shaders(client).method_62941(class_2960.method_60655((String)"millida", (String)(row + level)), TARGETS);
    }
}

