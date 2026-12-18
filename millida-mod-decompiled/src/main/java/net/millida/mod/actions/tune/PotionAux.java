/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1309
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1844
 *  net.minecraft.class_6880
 *  net.minecraft.class_9334
 */
package net.millida.mod.actions.tune;

import java.util.HashMap;
import java.util.Map;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.molang.MolangVars;
import net.minecraft.class_1309;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1844;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9334;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PotionAux {
    private static final String[] IDS = new String[]{"water", "mundane", "long_mundane", "thick", "awkward", "night_vision", "long_night_vision", "invisibility", "long_invisibility", "leaping", "long_leaping", "strong_leaping", "fire_resistance", "long_fire_resistance", "swiftness", "long_swiftness", "strong_swiftness", "slowness", "long_slowness", "water_breathing", "long_water_breathing", "healing", "strong_healing", "harming", "strong_harming", "poison", "long_poison", "strong_poison", "regeneration", "long_regeneration", "strong_regeneration", "strength", "long_strength", "strong_strength", "weakness", "long_weakness", "wither", "turtle_master", "long_turtle_master", "strong_turtle_master", "slow_falling", "long_slow_falling", "strong_slowness", "wind_charged", "weaving", "oozing", "infested"};
    private static final Map<String, Integer> MAP = new HashMap<String, Integer>();
    private static boolean installed;

    private PotionAux() {
    }

    public static synchronized void install() {
        if (!installed && !"false".equals(System.getProperty("ans.potionAux", "true"))) {
            installed = true;
            int var0 = MolangVars.id("ggcegi");
            EntityRuntime.addPreAnimationHook((var1, var2, var3) -> {
                class_1309 var4;
                class_1799 var5;
                if (var1 instanceof class_1309 && ((var5 = (var4 = (class_1309)var1).method_6047()).method_31574(class_1802.field_8574) || var5.method_31574(class_1802.field_8436) || var5.method_31574(class_1802.field_8150))) {
                    class_1844 var6 = (class_1844)var5.method_58694(class_9334.field_49651);
                    int var7 = 0;
                    if (var6 != null && var6.comp_2378().isPresent()) {
                        String var8 = ((class_6880<?>)var6.comp_2378().get()).method_40230().map(var0xx -> ((class_5321<?>)var0xx).method_29177().method_12832()).orElse("water");
                        var7 = MAP.getOrDefault(var8, 0);
                    }
                    var2.variables().set(var0, var7);
                }
            });
        }
    }

    static {
        for (int var0 = 0; var0 < IDS.length; ++var0) {
            MAP.put(IDS[var0], var0);
        }
    }
}

