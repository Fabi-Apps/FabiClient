/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11677
 *  net.minecraft.class_5601
 *  net.minecraft.class_5602
 *  net.minecraft.class_6880
 */
package net.millida.mod.actions.mob.groups;

import java.util.List;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.mob.AnimatedMob;
import net.minecraft.class_11677;
import net.minecraft.class_5601;
import net.minecraft.class_5602;
import net.minecraft.class_6880;

public final class UndeadMobs {
    private static final List<String> PROFESSIONS = List.of("none", "farmer", "fisherman", "shepherd", "fletcher", "librarian", "cartographer", "cleric", "armorer", "weaponsmith", "toolsmith", "butcher", "leatherworker", "mason", "nitwit");
    private static final List<String> TYPES = List.of("plains", "desert", "jungle", "savanna", "snow", "swamp", "taiga");

    private UndeadMobs() {
    }

    public static void register() {
        MobEquipment.humanoid(EntityTypes.ZOMBIE, (class_11677<class_5601>)class_5602.field_61714, (class_11677<class_5601>)class_5602.field_61713);
        MobEquipment.humanoid(EntityTypes.HUSK, (class_11677<class_5601>)class_5602.field_61695, (class_11677<class_5601>)class_5602.field_61694);
        MobEquipment.humanoid(EntityTypes.DROWNED, (class_11677<class_5601>)class_5602.field_61687, (class_11677<class_5601>)class_5602.field_61686);
        MobEquipment.humanoid(EntityTypes.ZOMBIE_VILLAGER, (class_11677<class_5601>)class_5602.field_61718, (class_11677<class_5601>)class_5602.field_61717);
        AnimatedMob.builder(EntityTypes.ZOMBIE).register();
        AnimatedMob.builder(EntityTypes.HUSK).register();
        AnimatedMob.builder(EntityTypes.DROWNED).register();
        AnimatedMob.builder(EntityTypes.ZOMBIE_VILLAGER, "zombie_villager_v2").query("variant", e -> UndeadMobs.index(PROFESSIONS, e.method_7231().comp_3521())).query("mark_variant", e -> UndeadMobs.index(TYPES, e.method_7231().comp_3520())).register();
        MobEquipment.humanoid(EntityTypes.SKELETON, (class_11677<class_5601>)class_5602.field_61708, null);
        MobEquipment.humanoid(EntityTypes.STRAY, (class_11677<class_5601>)class_5602.field_61709, null);
        MobEquipment.humanoid(EntityTypes.BOGGED, (class_11677<class_5601>)class_5602.field_61684, null);
        AnimatedMob.builder(EntityTypes.SKELETON).register();
        AnimatedMob.builder(EntityTypes.STRAY).register();
        AnimatedMob.builder(EntityTypes.BOGGED).register();
        MobEquipment.humanoid(EntityTypes.WITHER_SKELETON, (class_11677<class_5601>)class_5602.field_61712, null);
        AnimatedMob.builder(EntityTypes.WITHER_SKELETON).actorScale(e -> 1.2).register();
    }

    private static int index(List<String> order, class_6880<?> holder) {
        int i = holder.method_40230().map(k -> order.indexOf(k.method_29177().method_12832())).orElse(0);
        return Math.max(0, i);
    }
}

