/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1799
 *  net.minecraft.class_7923
 *  org.slf4j.Logger
 *  org.slf4j.LoggerFactory
 */
package net.millida.mod.actions.tune;

import java.util.Arrays;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.molang.MolangVars;
import net.minecraft.class_1799;
import net.minecraft.class_7923;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HeldArmorForce {
    private static final Logger LOG = LoggerFactory.getLogger((String)"ans_held");
    private static final boolean LOG_ON = "true".equalsIgnoreCase(System.getProperty("ans.heldLog", "false"));
    private static final boolean ON = !"false".equalsIgnoreCase(System.getProperty("ans.heldArmorForce", "true"));
    private static final String[] TIERS = new String[]{"leather", "chainmail", "copper", "iron", "golden", "diamond", "netherite"};
    private static final String[] TIER_VAL = new String[]{"leather", "haiscg", "khmlti", "xfmoki", "qouyjp", "diamond", "anchlp"};
    private static final String[] PIECES = new String[]{"helmet", "chestplate", "leggings", "boots"};
    private static final String[] PIECE_VAL = new String[]{"uyjuxl", "nwuegn", "vgggpu", "bpzmfy"};
    private static final String[] HARNESS = new String[]{"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan", "purple", "blue", "brown", "green", "red", "black"};
    private static long lastLog;

    private HeldArmorForce() {
    }

    private static int id(String var0) {
        return MolangVars.id(var0);
    }

    public static void apply(MolangScope var0, class_1799 var1, boolean var2) {
        if (ON && !var1.method_7960()) {
            int var11;
            String var3 = class_7923.field_41178.method_10221((class_1792)((Object)var1.method_7909())).method_12832();
            boolean var4 = var0.getNum(HeldArmorForce.id("apeeop")) != 0.0;
            boolean var5 = false;
            int var6 = -1;
            int var7 = -1;
            for (int var8 = 0; var8 < TIERS.length; ++var8) {
                if (!var3.startsWith(TIERS[var8] + "_")) continue;
                var6 = var8;
            }
            for (int var10 = 0; var10 < PIECES.length; ++var10) {
                if (!var3.endsWith("_" + PIECES[var10])) continue;
                var7 = var10;
            }
            if (var6 >= 0 && var7 >= 0) {
                if (!var4) {
                    var0.set(HeldArmorForce.id("fnxeeb"), TIER_VAL[var6]);
                    var0.set(HeldArmorForce.id("ncniti"), var6);
                    var0.set(HeldArmorForce.id("unnioh"), PIECE_VAL[var7]);
                }
                var5 = true;
            } else if (var3.equals("elytra")) {
                if (!var4) {
                    var0.set(HeldArmorForce.id("aizveh"), 1.0);
                }
                var5 = true;
            } else if (var3.equals("turtle_helmet")) {
                if (!var4) {
                    var0.set(HeldArmorForce.id("safcey"), 1.0);
                }
                var5 = true;
            } else if (var3.equals("wolf_armor")) {
                if (!var4) {
                    var0.set(HeldArmorForce.id("nzmpof"), 1.0);
                    HeldArmorForce.pos(var0, -3.0, 0.0, -5.942, 3.0, 6.0, 7.0);
                }
                var5 = true;
            } else if (var3.endsWith("_harness") && (var11 = Arrays.asList(HARNESS).indexOf(var3.substring(0, var3.length() - "_harness".length()))) >= 0) {
                if (!var4) {
                    var0.set(HeldArmorForce.id("iuymts"), var11);
                    var0.set(HeldArmorForce.id("fhzlqv"), 1.0);
                    HeldArmorForce.pos(var0, -5.0, 0.5, -5.0, 5.0, 10.5, 5.0);
                }
                var5 = true;
            }
            if (var5) {
                long var12 = System.currentTimeMillis();
                if (LOG_ON && var12 - lastLog > 5000L) {
                    lastLog = var12;
                    LOG.info("[ans_held] {} en la mano ({}): el pack {} la armadura 3D (evlypi={}, is_paperdoll={})", new Object[]{var3, var2 ? "1a persona" : "3a persona", var4 ? "ya activo" : "NO activo; se fuerza", var0.getOrNull(HeldArmorForce.id("evlypi")), var0.getOrNull(HeldArmorForce.id("is_paperdoll"))});
                }
                if (!var4) {
                    var0.set(HeldArmorForce.id("apeeop"), 1.0);
                    var0.set(HeldArmorForce.id("oreville_mainhand_custom_pos"), 1.0);
                    var0.set(HeldArmorForce.id("oreville_mainhand_visible"), 1.0);
                }
            }
        }
    }

    private static void pos(MolangScope var0, double var1, double var3, double var5, double var7, double var9, double var11) {
        var0.set(HeldArmorForce.id("swzcuz"), var1);
        var0.set(HeldArmorForce.id("kectga"), var3);
        var0.set(HeldArmorForce.id("ixazbz"), var5);
        var0.set(HeldArmorForce.id("nkvphb"), var7);
        var0.set(HeldArmorForce.id("jufwfp"), var9);
        var0.set(HeldArmorForce.id("hcvyam"), var11);
    }
}

