/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1299
 *  net.minecraft.class_1657
 *  net.minecraft.class_238
 *  net.minecraft.class_7923
 */
package net.millida.mod.actions.tune;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.millida.mod.actions.molang.MolangContext;
import net.minecraft.class_1297;
import net.minecraft.class_1299;
import net.minecraft.class_1657;
import net.minecraft.class_238;
import net.minecraft.class_7923;

public final class AvoidMobs {
    private static final boolean ON = !"false".equalsIgnoreCase(System.getProperty("ans.avoidMobs", "true"));
    private static final Set<String> VILLAGER_FEARS = Set.of("zombie", "zombie_villager", "husk", "drowned", "vindicator", "evoker", "pillager", "illusioner", "vex", "ravager", "zoglin");
    private static final Set<String> SKELETON_FEARS = Set.of("wolf");
    private static final Set<String> PIGLIN_FEARS = Set.of("zombified_piglin", "zoglin");
    private static final Set<String> FOX_FEARS = Set.of("wolf", "polar_bear", "player");
    private static final Map<class_1297, long[]> CACHE = new WeakHashMap<class_1297, long[]>();

    private AvoidMobs() {
    }

    private static String id(class_1299<?> var0) {
        return class_7923.field_41177.method_10221(var0).method_12832();
    }

    private static Set<String> fears(String var0) {
        return switch (var0) {
            case "villager", "wandering_trader" -> VILLAGER_FEARS;
            case "skeleton", "stray", "bogged", "parched" -> SKELETON_FEARS;
            case "piglin" -> PIGLIN_FEARS;
            case "fox" -> FOX_FEARS;
            default -> Set.of();
        };
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static double query(MolangContext var0) {
        class_1297 var1 = var0.actor;
        if (ON && var1 != null && var1.method_73183() != null) {
            Set<String> var2 = AvoidMobs.fears(AvoidMobs.id(var1.method_5864()));
            if (var2.isEmpty()) {
                return 0.0;
            }
            Map<class_1297, long[]> map = CACHE;
            synchronized (map) {
                long[] var4 = CACHE.get(var1);
                if (var4 != null && var4[0] == (long)var1.field_6012) {
                    return var4[1];
                }
            }
            double var9 = AvoidMobs.compute(var1, var2) ? 1.0 : 0.0;
            Map<class_1297, long[]> map2 = CACHE;
            synchronized (map2) {
                CACHE.put(var1, new long[]{var1.field_6012, (long)var9});
                return var9;
            }
        }
        return 0.0;
    }

    private static boolean compute(class_1297 var0, Set<String> var1) {
        double var4;
        double var2 = var0.method_23317() - var0.field_6014;
        double var6 = Math.sqrt(var2 * var2 + (var4 = var0.method_23321() - var0.field_5969) * var4);
        if (var6 < 0.06) {
            return false;
        }
        class_238 var8 = var0.method_5829().method_1009(8.0, 4.0, 8.0);
        for (class_1297 var10 : var0.method_73183().method_8333(var0, var8, var1x -> var1x.method_5805() && var1.contains(AvoidMobs.id(var1x.method_5864())))) {
            double var13;
            double var15;
            class_1657 var11;
            if (var10 instanceof class_1657 && ((var11 = (class_1657)var10).method_18276() || var11.method_7325() || var11.method_68878()) || !((var15 = var10.method_23317() - var0.method_23317()) * var2 + (var13 = var10.method_23321() - var0.method_23321()) * var4 < 0.0)) continue;
            return true;
        }
        return false;
    }
}

