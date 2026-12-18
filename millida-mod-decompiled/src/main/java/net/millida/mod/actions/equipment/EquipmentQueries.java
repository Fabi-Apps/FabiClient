/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1304
 *  net.minecraft.class_1308
 *  net.minecraft.class_1309
 *  net.minecraft.class_1792
 *  net.minecraft.class_1799
 *  net.minecraft.class_1802
 *  net.minecraft.class_1811
 *  net.minecraft.class_3489
 *  net.minecraft.class_6862
 *  net.minecraft.class_7923
 *  net.minecraft.class_9334
 */
package net.millida.mod.actions.equipment;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Predicate;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.molang.Node;
import net.minecraft.class_1304;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1811;
import net.minecraft.class_3489;
import net.minecraft.class_6862;
import net.minecraft.class_7923;
import net.minecraft.class_9334;

public final class EquipmentQueries {
    private static final Map<String, Predicate<class_1799>> TAGS = new HashMap<String, Predicate<class_1799>>();

    private EquipmentQueries() {
    }

    public static void install() {
        MolangQueries.registerString("get_equipped_item_name", a -> new MolangQueries.Bound(){

            @Override
            public double eval(MolangContext c) {
                return 0.0;
            }

            @Override
            public Object value(MolangContext c) {
                class_1799 s = EquipmentQueries.stack(c, a, 0);
                return s.method_7960() ? "" : class_7923.field_41178.method_10221((class_1792)((Object)s.method_7909())).method_12832();
            }
        });
        MolangQueries.register("is_item_name_any", a -> c -> {
            class_1799 s = EquipmentQueries.stack(c, a, 0);
            int from = a.length > 2 && !(a[1].value(c) instanceof String) ? 2 : 1;
            String id = s.method_7960() ? "" : class_7923.field_41178.method_10221((class_1792)((Object)s.method_7909())).toString();
            for (int i = from; i < a.length; ++i) {
                String n = MolangQueries.string(a[i], c);
                if (!(!n.isEmpty() && !n.equals("minecraft:air") && !n.equals("air") ? !s.method_7960() && ((String)(n.contains(":") ? n : "minecraft:" + n)).equals(id) : s.method_7960())) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("is_item_equipped", a -> c -> EquipmentQueries.stack(c, a, 0).method_7960() ? 0.0 : 1.0);
        MolangQueries.register("equipped_item_any_tag", a -> c -> {
            class_1799 s = EquipmentQueries.stack(c, a, 0);
            if (s.method_7960()) {
                return 0.0;
            }
            for (int i = 1; i < a.length; ++i) {
                if (!EquipmentQueries.hasTag(s, MolangQueries.string(a[i], c))) continue;
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.register("equipped_item_all_tags", a -> c -> {
            class_1799 s = EquipmentQueries.stack(c, a, 0);
            if (!s.method_7960() && a.length >= 2) {
                for (int i = 1; i < a.length; ++i) {
                    if (EquipmentQueries.hasTag(s, MolangQueries.string(a[i], c))) continue;
                    return 0.0;
                }
                return 1.0;
            }
            return 0.0;
        });
        MolangQueries.simple("main_hand_item_use_duration", c -> c.entity != null && c.entity.method_6115() ? (double)c.entity.method_75120(c.partialTick) / 20.0 : 0.0);
        MolangQueries.simple("item_in_use_duration", c -> c.entity != null && c.entity.method_6115() ? (double)c.entity.method_75120(c.partialTick) / 20.0 : 0.0);
        MolangQueries.simple("main_hand_item_max_duration", c -> c.entity == null ? 0.0 : (double)c.entity.method_6047().method_7935(c.entity) / 20.0);
        MolangQueries.register("has_armor_slot", a -> c -> {
            if (c.entity != null && a.length != 0) {
                class_1304 s = switch ((int)a[0].eval(c)) {
                    case 0 -> class_1304.field_6169;
                    case 1 -> class_1304.field_6174;
                    case 2 -> class_1304.field_6172;
                    case 3 -> class_1304.field_6166;
                    default -> class_1304.field_48824;
                };
                return c.entity.method_6118(s).method_7960() ? 0.0 : 1.0;
            }
            return 0.0;
        });
        MolangQueries.flag("facing_target_to_range_attack", e -> {
            class_1308 m;
            return e instanceof class_1308 && (m = (class_1308)e).method_6510() && EquipmentQueries.isRangedWeapon(m.method_6047());
        });
        MolangQueries.simple("is_avoiding_mobs", var0 -> 0.0);
        MolangQueries.simple("ticks_since_last_kinetic_weapon_hit", var0 -> -1.0);
    }

    public static class_1304 slot(String bedrock) {
        String var1;
        return switch (var1 = bedrock.toLowerCase(Locale.ROOT)) {
            case "slot.weapon.mainhand", "main_hand", "mainhand" -> class_1304.field_6173;
            case "slot.weapon.offhand", "off_hand", "offhand" -> class_1304.field_6171;
            case "slot.armor.head" -> class_1304.field_6169;
            case "slot.armor.chest" -> class_1304.field_6174;
            case "slot.armor.legs" -> class_1304.field_6172;
            case "slot.armor.feet" -> class_1304.field_6166;
            case "slot.armor.body", "slot.armor" -> class_1304.field_48824;
            case "slot.saddle" -> class_1304.field_55946;
            default -> null;
        };
    }

    private static class_1799 stack(MolangContext c, Node[] a, int slotArg) {
        class_1309 e = c.entity;
        if (e == null) {
            return class_1799.field_8037;
        }
        class_1304 s = class_1304.field_6173;
        if (a.length > slotArg) {
            Double d;
            Object v = a[slotArg].value(c);
            if (v instanceof String) {
                String str = (String)v;
                s = EquipmentQueries.slot(str);
            } else if (v instanceof Double && (d = (Double)v) == 1.0) {
                s = class_1304.field_6171;
            }
        }
        return s == null ? class_1799.field_8037 : e.method_6118(s);
    }

    private static void tag(String bedrock, class_6862<class_1792> java) {
        TAGS.put(bedrock, s -> s.method_31573(java));
    }

    private static void tier(String bedrock, String prefix) {
        TAGS.put(bedrock, s -> EquipmentQueries.isTool(s) && class_7923.field_41178.method_10221((class_1792)((Object)s.method_7909())).method_12832().startsWith(prefix));
    }

    private static boolean isTool(class_1799 s) {
        return s.method_31573(class_3489.field_42611) || s.method_31573(class_3489.field_42612) || s.method_31573(class_3489.field_42614) || s.method_31573(class_3489.field_42615) || s.method_31573(class_3489.field_42613) || s.method_31573(class_3489.field_63257);
    }

    public static boolean hasTag(class_1799 stack, String tag) {
        Predicate<class_1799> p = TAGS.get(tag.contains(":") ? tag : "minecraft:" + tag);
        return p != null && p.test(stack);
    }

    public static boolean isRangedWeapon(class_1799 stack) {
        return stack.method_7909() instanceof class_1811 || stack.method_31574(class_1802.field_8547);
    }

    static {
        EquipmentQueries.tag("minecraft:is_sword", (class_6862<class_1792>)class_3489.field_42611);
        EquipmentQueries.tag("minecraft:is_axe", (class_6862<class_1792>)class_3489.field_42612);
        EquipmentQueries.tag("minecraft:is_pickaxe", (class_6862<class_1792>)class_3489.field_42614);
        EquipmentQueries.tag("minecraft:is_shovel", (class_6862<class_1792>)class_3489.field_42615);
        EquipmentQueries.tag("minecraft:is_hoe", (class_6862<class_1792>)class_3489.field_42613);
        EquipmentQueries.tag("minecraft:is_spear", (class_6862<class_1792>)class_3489.field_63257);
        EquipmentQueries.tag("minecraft:is_fish", (class_6862<class_1792>)class_3489.field_15527);
        EquipmentQueries.tag("minecraft:is_meat", (class_6862<class_1792>)class_3489.field_49932);
        EquipmentQueries.tag("minecraft:boats", (class_6862<class_1792>)class_3489.field_15536);
        EquipmentQueries.tag("minecraft:boat", (class_6862<class_1792>)class_3489.field_15536);
        EquipmentQueries.tag("minecraft:arrow", (class_6862<class_1792>)class_3489.field_18317);
        TAGS.put("minecraft:is_trident", s -> s.method_31574(class_1802.field_8547));
        TAGS.put("minecraft:is_tool", EquipmentQueries::isTool);
        TAGS.put("minecraft:is_food", s -> s.method_57826(class_9334.field_50075));
        TAGS.put("minecraft:is_armor", s -> s.method_31573(class_3489.field_48297) || s.method_31573(class_3489.field_48296) || s.method_31573(class_3489.field_48295) || s.method_31573(class_3489.field_48294));
        TAGS.put("minecraft:nautilus_armor", s -> class_7923.field_41178.method_10221((class_1792)((Object)s.method_7909())).method_12832().endsWith("_nautilus_armor"));
        EquipmentQueries.tier("minecraft:wooden_tier", "wooden_");
        EquipmentQueries.tier("minecraft:stone_tier", "stone_");
        EquipmentQueries.tier("minecraft:copper_tier", "copper_");
        EquipmentQueries.tier("minecraft:iron_tier", "iron_");
        EquipmentQueries.tier("minecraft:golden_tier", "golden_");
        EquipmentQueries.tier("minecraft:diamond_tier", "diamond_");
        EquipmentQueries.tier("minecraft:netherite_tier", "netherite_");
    }
}

