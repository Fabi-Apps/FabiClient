/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10537
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_7923
 *  net.minecraft.class_8053
 *  net.minecraft.class_8054
 *  net.minecraft.class_8056
 *  net.minecraft.class_9334
 */
package net.millida.mod.actions.tune;

import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Map;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.compat.Gfx;
import net.minecraft.class_10537;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_7923;
import net.minecraft.class_8053;
import net.minecraft.class_8054;
import net.minecraft.class_8056;
import net.minecraft.class_9334;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class TrimCompat {
    private static final Map<class_2960, class_2960> COMPOSED = new HashMap<class_2960, class_2960>();
    private static final Map<class_2960, Boolean> EXISTS = new HashMap<class_2960, Boolean>();
    private static int seen = -1;
    private static Constructor<?> ctor;

    private TrimCompat() {
    }

    public static synchronized class_2960 texture(class_1799 var0, class_1304 var1, class_2960 var2) {
        class_8053 var3 = (class_8053)var0.method_58694(class_9334.field_49607);
        if (var3 == null) {
            return null;
        }
        int var4 = AnimationLookup.generation();
        if (var4 != seen) {
            seen = var4;
            EXISTS.clear();
        }
        boolean var5 = var1 == class_1304.field_6172;
        class_2960 var6 = ((class_8056)var3.comp_3180().comp_349()).comp_1213();
        String var7 = var6.method_12832() + (var5 ? "_leggings" : "");
        class_2960 var8 = class_2960.method_60655((String)"ans", (String)("textures/attachable/trim_patterns/" + var7 + ".png"));
        if (!TrimCompat.exists(var8) && !TrimCompat.exists(var8 = var6.method_45136("textures/trims/entity/" + (var5 ? "humanoid_leggings/" : "humanoid/") + var6.method_12832() + ".png"))) {
            return null;
        }
        String var9 = Gfx.trimPalettePath((class_8054)var3.comp_3179().comp_349());
        var9 = var9.substring(var9.lastIndexOf(47) + 1);
        String var10 = class_7923.field_41178.method_10221((class_1792)((Object)var0.method_7909())).method_12832();
        String var11 = var10.startsWith("golden_") ? "gold" : var10.substring(0, Math.max(0, var10.indexOf(95)));
        class_2960 var12 = null;
        if (var9.equals(var11)) {
            var12 = TrimCompat.palette(var9 + "_darker");
        }
        if (var12 == null) {
            var12 = TrimCompat.palette(var9);
        }
        if (var12 == null) {
            return null;
        }
        class_2960 var13 = class_2960.method_60654((String)("ans:derived/trim/" + var8.method_12836() + "/" + TrimCompat.strip(var8.method_12832()) + "/" + var12.method_12836() + "/" + TrimCompat.strip(var12.method_12832()) + (String)(var2 != null ? "/on/" + var2.method_12836() + "/" + TrimCompat.strip(var2.method_12832()) : "") + ".png"));
        class_2960 var14 = var8;
        class_2960 var15 = var12;
        class_2960 var16 = COMPOSED.get(var13);
        if (var16 != null) {
            return var16;
        }
        try {
            if (ctor == null) {
                ctor = Class.forName("net.millida.mod.actions.attachable.TrimTextures$Composed").getDeclaredConstructor(class_2960.class, class_2960.class, class_2960.class, class_2960.class);
                ctor.setAccessible(true);
            }
            class_310.method_1551().method_1531().method_65876(var13, (class_10537)ctor.newInstance(var13, var14, var15, var2));
            COMPOSED.put(var13, var13);
            return var13;
        }
        catch (ReflectiveOperationException | RuntimeException var18) {
            COMPOSED.put(var13, null);
            return null;
        }
    }

    private static class_2960 palette(String var0) {
        class_2960 var1 = class_2960.method_60655((String)"ans", (String)("textures/attachable/trims_color_palettes_" + var0 + ".png"));
        if (TrimCompat.exists(var1)) {
            return var1;
        }
        class_2960 var2 = class_2960.method_60656((String)("textures/palettes/trim/" + var0 + ".png"));
        return TrimCompat.exists(var2) ? var2 : null;
    }

    private static String strip(String var0) {
        return var0.replaceAll("\\.png$", "");
    }

    private static boolean exists(class_2960 var0) {
        return EXISTS.computeIfAbsent(var0, var0x -> class_310.method_1551().method_1478().method_14486(var0x).isPresent());
    }
}

