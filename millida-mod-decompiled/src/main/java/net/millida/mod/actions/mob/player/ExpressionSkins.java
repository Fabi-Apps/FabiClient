/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1011
 *  net.minecraft.class_12079$class_12080
 *  net.minecraft.class_12079$class_12081
 *  net.minecraft.class_1297
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 *  net.minecraft.class_3298
 *  net.minecraft.class_742
 */
package net.millida.mod.actions.mob.player;

import java.io.InputStream;
import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.mob.player.PlayerRendering;
import net.minecraft.class_1011;
import net.minecraft.class_12079;
import net.minecraft.class_1297;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3298;
import net.minecraft.class_742;

public final class ExpressionSkins {
    public static final String SETTING = "oreville_ans:wzqdjp";
    public static boolean enabled = !"false".equalsIgnoreCase(System.getProperty("ans.expressionSkins", "true"));
    private static final int[][] RECTS = new int[][]{{0, 0, 8, 8}, {24, 0, 16, 8}, {56, 0, 8, 8}, {0, 16, 4, 4}, {12, 16, 8, 4}, {36, 16, 8, 4}, {52, 16, 4, 4}, {0, 32, 4, 4}, {12, 32, 8, 4}, {36, 32, 4, 2}, {40, 32, 2, 1}};
    private static final Map<String, int[]> PENDING = new ConcurrentHashMap<String, int[]>();
    private static final Map<String, Boolean> COMPATIBLE = new ConcurrentHashMap<String, Boolean>();

    private ExpressionSkins() {
    }

    public static void captureOriginal(class_1011 image, String url) {
        if (enabled && url != null) {
            boolean legacy = image.method_4323() == 32;
            int[] px = new int[ExpressionSkins.count()];
            int i = 0;
            for (int[] r : RECTS) {
                for (int y = r[1]; y < r[1] + r[3]; ++y) {
                    int x = r[0];
                    while (x < r[0] + r[2]) {
                        px[i] = x < image.method_4307() && y < image.method_4323() ? image.method_61940(x, y) : 0;
                        ++x;
                        ++i;
                    }
                }
            }
            PENDING.put(url, px);
            boolean compatible = !legacy && ExpressionSkins.classify(px);
            COMPATIBLE.put(url, compatible);
            ActionsCommon.LOGGER.info("[ans] expressions: skin {} is {}expression-compatible", (Object)url, (Object)(compatible ? "" : "not "));
        }
    }

    public static void restore(class_1011 processed, String url) {
        int[] px;
        int[] nArray = px = url == null ? null : PENDING.remove(url);
        if (px != null && processed != null && processed.method_4307() == 64 && processed.method_4323() == 64) {
            int i = 0;
            for (int[] r : RECTS) {
                for (int y = r[1]; y < r[1] + r[3]; ++y) {
                    int x = r[0];
                    while (x < r[0] + r[2]) {
                        processed.method_61941(x, y, px[i]);
                        ++x;
                        ++i;
                    }
                }
            }
        }
    }

    private static int count() {
        int n = 0;
        for (int[] r : RECTS) {
            n += r[2] * r[3];
        }
        return n;
    }

    private static boolean classify(int[] px) {
        HashSet<Integer> colours = new HashSet<Integer>();
        for (int argb : px) {
            if (argb >>> 24 < 128) continue;
            colours.add(argb | 0xFF000000);
        }
        return colours.size() >= 2;
    }

    public static boolean allows(class_1297 actor, String setting) {
        boolean bl;
        if (enabled && SETTING.equals(setting) && actor instanceof class_742) {
            class_742 p = (class_742)actor;
            bl = ExpressionSkins.compatible(PlayerRendering.skinBody(p));
        } else {
            bl = true;
        }
        return bl;
    }

    public static boolean compatible(class_12079.class_12081 skin) {
        if (skin == null) {
            return false;
        }
        if (skin instanceof class_12079.class_12080) {
            class_12079.class_12080 d = (class_12079.class_12080)skin;
            return COMPATIBLE.getOrDefault(d.comp_4939(), false);
        }
        class_2960 path = skin.comp_3627();
        return COMPATIBLE.computeIfAbsent(path.toString(), var1x -> ExpressionSkins.classifyResource(path));
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static boolean classifyResource(class_2960 path) {
        try {
            boolean var17;
            block20: {
                Optional res = class_310.method_1551().method_1478().method_14486(path);
                if (res.isEmpty()) {
                    return false;
                }
                try (InputStream in = ((class_3298)res.get()).method_14482();){
                    boolean var18;
                    try (class_1011 image = class_1011.method_4309((InputStream)in);){
                        if (image.method_4307() != 64 || image.method_4323() != 64) {
                            var17 = false;
                            break block20;
                        }
                        int[] px = new int[ExpressionSkins.count()];
                        int i = 0;
                        for (int[] r : RECTS) {
                            for (int y = r[1]; y < r[1] + r[3]; ++y) {
                                int x = r[0];
                                while (x < r[0] + r[2]) {
                                    px[i] = image.method_61940(x, y);
                                    ++x;
                                    ++i;
                                }
                            }
                        }
                        var18 = ExpressionSkins.classify(px);
                    }
                    boolean bl = var18;
                    return bl;
                }
            }
            return var17;
        }
        catch (Exception var16) {
            ActionsCommon.LOGGER.warn("[ans] expressions: could not read skin {}: {}", (Object)path, (Object)var16.toString());
            return false;
        }
    }
}

