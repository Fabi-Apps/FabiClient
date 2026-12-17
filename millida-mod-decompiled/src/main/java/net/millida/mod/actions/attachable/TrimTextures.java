/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  com.google.gson.JsonObject
 *  com.google.gson.JsonParser
 *  net.minecraft.class_1011
 *  net.minecraft.class_10537
 *  net.minecraft.class_10539
 *  net.minecraft.class_1304
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_3300
 *  net.minecraft.class_8053
 *  net.minecraft.class_8054
 *  net.minecraft.class_8056
 *  net.minecraft.class_9334
 */
package net.millida.mod.actions.attachable;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsSwitch;
import net.millida.mod.actions.bedrock.AnimationLookup;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.settings.Experience;
import net.minecraft.class_1011;
import net.minecraft.class_10537;
import net.minecraft.class_10539;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_3300;
import net.minecraft.class_8053;
import net.minecraft.class_8054;
import net.minecraft.class_8056;
import net.minecraft.class_9334;

public final class TrimTextures {
    public static final String PREFIX = "ans:derived/trim/";
    private static final class_2960 INDEX = ActionsCommon.id("attachable/_trims.json");
    private static final class_2960 KEY_PALETTE = class_2960.method_60656((String)"textures/trims/color_palettes/trim_palette.png");
    private static final Map<class_2960, Index> INDEXES = new HashMap<class_2960, Index>();
    private static final Map<class_2960, class_2960> COMPOSED = new HashMap<class_2960, class_2960>();
    private static final Map<class_2960, Boolean> EXISTS = new HashMap<class_2960, Boolean>();
    private static int seenGeneration = -1;

    private TrimTextures() {
    }

    public static synchronized class_2960 texture(class_1799 var0, class_1304 var1) {
        return TrimTextures.texture(var0, var1, null);
    }

    public static synchronized class_2960 texture(class_1799 var0, class_1304 var1, class_2960 var2) {
        Index var5;
        class_2960 var6;
        class_8053 var3 = (class_8053)var0.method_58694(class_9334.field_49607);
        if (var3 == null) {
            return null;
        }
        int var4 = AnimationLookup.generation();
        if (var4 != seenGeneration) {
            seenGeneration = var4;
            INDEXES.clear();
            EXISTS.clear();
        }
        if ((var6 = TrimTextures.pattern(var5 = INDEXES.computeIfAbsent(Experience.resolve(INDEX), TrimTextures::load), ((class_8056)var3.comp_3180().comp_349()).comp_1213(), var1 == class_1304.field_6172)) == null) {
            return null;
        }
        String var7 = Gfx.trimPalettePath((class_8054)var3.comp_3179().comp_349());
        class_2960 var8 = TrimTextures.palette(var5, var7);
        if (var8 == null) {
            return null;
        }
        class_2960 var9 = class_2960.method_60654((String)(PREFIX + var6.method_12836() + "/" + TrimTextures.strip(var6.method_12832()) + "/" + var8.method_12836() + "/" + TrimTextures.strip(var8.method_12832()) + (String)(var2 != null ? "/on/" + var2.method_12836() + "/" + TrimTextures.strip(var2.method_12832()) : "") + ".png"));
        return COMPOSED.computeIfAbsent(var9, var3x -> {
            class_310.method_1551().method_1531().method_65876(var3x, (class_10537)new Composed((class_2960)var3x, var6, var8, var2));
            return var3x;
        });
    }

    private static String strip(String var0) {
        return var0.replaceAll("\\.png$", "");
    }

    private static class_2960 pattern(Index var0, class_2960 var1, boolean var2) {
        String var3 = var1.method_12832() + (var2 ? "_leggings" : "");
        if ("minecraft".equals(var1.method_12836()) && var0.patterns().containsKey(var3)) {
            return var0.patterns().get(var3);
        }
        if (!var0.javaPatterns()) {
            return null;
        }
        class_2960 var4 = var1.method_45136("textures/trims/entity/" + (var2 ? "humanoid_leggings/" : "humanoid/") + var1.method_12832() + ".png");
        return TrimTextures.exists(var4) ? var4 : null;
    }

    private static class_2960 palette(Index var0, String var1) {
        if (var0.palettes().containsKey(var1)) {
            return var0.palettes().get(var1);
        }
        class_2960 var2 = class_2960.method_12829((String)("minecraft:textures/trims/color_palettes/" + var1 + ".png"));
        return var2 != null && TrimTextures.exists(var2) ? var2 : null;
    }

    private static boolean exists(class_2960 var0) {
        return EXISTS.computeIfAbsent(var0, var0x -> class_310.method_1551().method_1478().method_14486(var0x).isPresent());
    }

    private static Index load(class_2960 var0) {
        HashMap<String, class_2960> var1 = new HashMap<String, class_2960>();
        HashMap<String, class_2960> var2 = new HashMap<String, class_2960>();
        boolean var3 = true;
        Optional var4 = class_310.method_1551().method_1478().method_14486(var0);
        if (var4.isPresent()) {
            try (BufferedReader var5 = ((class_3298)var4.get()).method_43039();){
                JsonObject var6 = JsonParser.parseReader((Reader)var5).getAsJsonObject();
                var3 = !var6.has("java_patterns") || var6.get("java_patterns").getAsBoolean();
                TrimTextures.read(var6, "patterns", var1);
                TrimTextures.read(var6, "palettes", var2);
            }
            catch (Exception var10) {
                ActionsCommon.LOGGER.error("[ans] Could not read {}", (Object)var0, (Object)var10);
            }
        }
        return new Index(var3, Map.copyOf(var1), Map.copyOf(var2));
    }

    private static void read(JsonObject var0, String var1, Map<String, class_2960> var2) {
        if (var0.has(var1) && var0.get(var1).isJsonObject()) {
            for (Map.Entry var4 : var0.getAsJsonObject(var1).entrySet()) {
                class_2960 var5 = class_2960.method_12829((String)((JsonElement)var4.getValue()).getAsString());
                if (var5 == null) continue;
                var2.put((String)var4.getKey(), var5);
            }
        }
    }

    private record Index(boolean javaPatterns, Map<String, class_2960> patterns, Map<String, class_2960> palettes) {
    }

    private static final class Composed
    extends class_10537 {
        private final class_2960 pattern;
        private final class_2960 palette;
        private final class_2960 base;

        Composed(class_2960 var1, class_2960 var2, class_2960 var3, class_2960 var4) {
            super(var1);
            this.pattern = var2;
            this.palette = var3;
            this.base = var4;
        }

        /*
         * WARNING - Removed try catching itself - possible behaviour change.
         */
        public class_10539 method_65809(class_3300 var1) throws IOException {
            if (!ActionsSwitch.live()) {
                throw new FileNotFoundException(this.method_65859().toString());
            }
            class_1011 var2 = class_10539.method_65871((class_3300)var1, (class_2960)this.pattern).comp_3447();
            class_1011 var3 = null;
            if (this.base != null && var1.method_14486(this.base).isPresent()) {
                class_1011 var4 = class_10539.method_65871((class_3300)var1, (class_2960)this.base).comp_3447();
                if (var4.method_4307() == var2.method_4307() && var4.method_4323() == var2.method_4323()) {
                    var3 = var4;
                } else {
                    var4.close();
                }
            }
            try (class_1011 var25 = class_10539.method_65871((class_3300)var1, (class_2960)KEY_PALETTE).comp_3447();
                 class_1011 var5 = class_10539.method_65871((class_3300)var1, (class_2960)this.palette).comp_3447();){
                int var6 = Math.min(var25.method_4307(), var5.method_4307());
                int[] var7 = new int[var6];
                int[] var8 = new int[var6];
                for (int var9 = 0; var9 < var6; ++var9) {
                    var7[var9] = var25.method_61940(var9, 0) & 0xFFFFFF;
                    var8[var9] = var5.method_61940(var9, 0) & 0xFFFFFF;
                }
                for (int var26 = 0; var26 < var2.method_4323(); ++var26) {
                    for (int var10 = 0; var10 < var2.method_4307(); ++var10) {
                        int var11 = var2.method_61940(var10, var26);
                        if (var11 >>> 24 == 0 && var3 != null) {
                            var2.method_61941(var10, var26, var3.method_61940(var10, var26));
                            continue;
                        }
                        if (var11 >>> 24 < 128) {
                            var2.method_61941(var10, var26, 0);
                            continue;
                        }
                        int var12 = var11 & 0xFFFFFF;
                        for (int var13 = 0; var13 < var6; ++var13) {
                            if (var7[var13] != var12) continue;
                            var12 = var8[var13];
                            break;
                        }
                        var2.method_61941(var10, var26, 0xFF000000 | var12);
                    }
                }
            }
            finally {
                if (var3 != null) {
                    var3.close();
                }
            }
            return new class_10539(var2, null);
        }

        public String toString() {
            return "TrimTextures.Composed[" + String.valueOf(this.pattern) + " + " + String.valueOf(this.palette) + (String)(this.base != null ? " over " + String.valueOf(this.base) : "") + "]";
        }
    }
}

