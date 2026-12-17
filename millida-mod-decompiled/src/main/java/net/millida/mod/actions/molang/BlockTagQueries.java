/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_2246
 *  net.minecraft.class_2338
 *  net.minecraft.class_2680
 *  net.minecraft.class_3481
 *  net.minecraft.class_3486
 */
package net.millida.mod.actions.molang;

import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.millida.mod.actions.molang.BedrockQueries;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.molang.Node;
import net.minecraft.class_1297;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_3481;
import net.minecraft.class_3486;

public final class BlockTagQueries {
    private static final Map<String, Predicate<class_2680>> TAGS = Map.ofEntries(Map.entry("water", s -> s.method_26227().method_15767(class_3486.field_15517)), Map.entry("lava", s -> s.method_26227().method_15767(class_3486.field_15518)), Map.entry("rail", s -> s.method_26164(class_3481.field_15463)), Map.entry("wood", s -> s.method_26164(class_3481.field_15475) || s.method_26164(class_3481.field_15471) || s.method_26164(class_3481.field_15468) || s.method_26164(class_3481.field_15502) || s.method_26164(class_3481.field_17619) || s.method_26164(class_3481.field_15494) || s.method_26164(class_3481.field_15491)), Map.entry("stone", s -> s.method_26164(class_3481.field_25806) || s.method_26164(class_3481.field_28992) || s.method_27852(class_2246.field_10445)), Map.entry("snow", s -> s.method_27852(class_2246.field_10477)), Map.entry("dirt", s -> s.method_26164(class_3481.field_29822)), Map.entry("grass", s -> s.method_27852(class_2246.field_10219)), Map.entry("sand", s -> s.method_26164(class_3481.field_15466)), Map.entry("trapdoors", s -> s.method_26164(class_3481.field_15487)), Map.entry("one_way_collidable", s -> s.method_26164(class_3481.field_15469) || s.method_26164(class_3481.field_15487)), Map.entry("not_feature_replaceable", s -> s.method_26164(class_3481.field_33757)), Map.entry("is_pickaxe_item_destructible", s -> s.method_26164(class_3481.field_33715)), Map.entry("is_axe_item_destructible", s -> s.method_26164(class_3481.field_33713)), Map.entry("is_shovel_item_destructible", s -> s.method_26164(class_3481.field_33716)), Map.entry("is_hoe_item_destructible", s -> s.method_26164(class_3481.field_33714)));

    private BlockTagQueries() {
    }

    static void install() {
        MolangQueries.register("relative_block_has_any_tag", a -> c -> {
            class_2680 s = BlockTagQueries.block(a, c);
            if (s == null) {
                return 0.0;
            }
            for (String t : MolangQueries.strings(a, 3, c)) {
                if (!BlockTagQueries.has(s, t)) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("block_has_any_tag", a -> c -> {
            class_2680 s = BlockTagQueries.blockAt(a, c);
            if (s == null) {
                return 0.0;
            }
            for (String t : MolangQueries.strings(a, 3, c)) {
                if (!BlockTagQueries.has(s, t)) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("block_has_all_tags", a -> c -> {
            class_2680 s = BlockTagQueries.blockAt(a, c);
            if (s != null && a.length >= 4) {
                for (String t : MolangQueries.strings(a, 3, c)) {
                    if (BlockTagQueries.has(s, t)) continue;
                    return 0.0;
                }
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("relative_block_has_all_tags", a -> c -> {
            class_2680 s = BlockTagQueries.block(a, c);
            if (s != null && a.length >= 4) {
                for (String t : MolangQueries.strings(a, 3, c)) {
                    if (BlockTagQueries.has(s, t)) continue;
                    return 0.0;
                }
                return 1.0;
            }
            return 0.0;
        });
    }

    private static class_2680 block(Node[] a, MolangContext c) {
        class_1297 e = c.actor;
        if (e != null && a.length >= 3) {
            double x = a[0].eval(c);
            double y = a[1].eval(c);
            double z = a[2].eval(c);
            class_2338 pos = class_2338.method_49637((double)(e.method_23317() + x), (double)(e.method_23318() + BedrockQueries.bedrockPositionOffset(e) + y), (double)(e.method_23321() + z));
            return e.method_73183().method_8320(pos);
        }
        return null;
    }

    private static class_2680 blockAt(Node[] a, MolangContext c) {
        class_1297 e = c.actor;
        return e != null && a.length >= 3 ? e.method_73183().method_8320(class_2338.method_49637((double)a[0].eval(c), (double)a[1].eval(c), (double)a[2].eval(c))) : null;
    }

    private static boolean has(class_2680 s, String tag) {
        String t = tag.toLowerCase(Locale.ROOT).replace("minecraft:", "");
        Predicate<class_2680> p = TAGS.get(t);
        return p != null && p.test(s);
    }
}

