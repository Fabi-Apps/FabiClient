/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11573
 *  net.minecraft.class_11577
 *  net.minecraft.class_1299
 *  net.minecraft.class_1564
 *  net.minecraft.class_1604
 *  net.minecraft.class_1646
 *  net.minecraft.class_1764
 *  net.minecraft.class_1799
 *  net.minecraft.class_3532
 *  net.minecraft.class_5955$class_5811
 *  net.minecraft.class_6880
 */
package net.millida.mod.actions.mob.groups;

import java.util.List;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.ActionsLoader;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.render.EffectsOnlyRuntimes;
import net.minecraft.class_11573;
import net.minecraft.class_11577;
import net.minecraft.class_1299;
import net.minecraft.class_1564;
import net.minecraft.class_1604;
import net.minecraft.class_1646;
import net.minecraft.class_1764;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_5955;
import net.minecraft.class_6880;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class VillageMobs {
    private static final List<String> PROFESSIONS = List.of("none", "farmer", "fisherman", "shepherd", "fletcher", "librarian", "cartographer", "cleric", "armorer", "weaponsmith", "toolsmith", "butcher", "leatherworker", "mason", "nitwit");
    private static final List<String> TYPES = List.of("plains", "desert", "jungle", "savanna", "snow", "swamp", "taiga");

    private VillageMobs() {
    }

    public static void register() {
        VillageMobs.villagers();
        VillageMobs.illagers();
        AnimatedMob.builder(EntityTypes.VEX).query("is_charging", v -> v.method_7176() ? 1.0 : 0.0).register();
        AnimatedMob.builder(EntityTypes.WITCH).register();
        AnimatedMob.builder(EntityTypes.RAVAGER).query("is_delayed_attacking", r -> r.method_7070() > 0 ? 1.0 : 0.0).query("is_stunned", r -> r.method_7074() > 0 ? 1.0 : 0.0).query("is_roaring", r -> r.method_7072() > 0 ? 1.0 : 0.0).register();
        AnimatedMob.builder(EntityTypes.ALLAY).query("is_dancing", a -> a.method_44359() ? 1.0 : 0.0).register();
        AnimatedMob.builder(EntityTypes.SNOW_GOLEM).query("is_sheared", g -> g.method_6643() ? 0.0 : 1.0).shadow(50.0f).register();
        VillageMobs.copperGolem();
    }

    private static void villagers() {
        boolean villagerNews = ActionsLoader.isLoaded("villagernews");
        AnimatedMob.Builder<class_1646> villager = AnimatedMob.builder(EntityTypes.VILLAGER, "villager_v2").query("variant", e -> VillageMobs.index(PROFESSIONS, e.method_7231().comp_3521())).query("mark_variant", e -> VillageMobs.index(TYPES, e.method_7231().comp_3520())).query("trade_tier", e -> class_3532.method_15340((int)(e.method_7231().comp_3522() - 1), (int)0, (int)4)).query("skin_id", e -> Math.floorMod(e.method_5667().hashCode(), 6));
        if (villagerNews) {
            ActionsCommon.LOGGER.info("[ans] Villager News is installed: leaving the villager and wandering trader renderers to it (villager: pack sounds/particles only)");
            if (EffectsOnlyRuntimes.ENABLED) {
                villager.effectsOnly("body", "head", "root_leftleg", "root_rightleg").register();
            }
        } else {
            MobEquipment.builder().headItems(true).register(EntityTypes.VILLAGER);
            MobEquipment.builder().headItems(true).register(EntityTypes.WANDERING_TRADER);
            villager.register();
            AnimatedMob.builder(EntityTypes.WANDERING_TRADER).register();
        }
    }

    private static void illagers() {
        for (Object typeIter : (List.of(EntityTypes.PILLAGER, EntityTypes.VINDICATOR, EntityTypes.EVOKER))) {
            class_1299<class_1564> type = (class_1299<class_1564>)typeIter;
            MobEquipment.builder().headItems(true).register(type);
        }
        EngineVariables.registerFor(EntityTypes.VINDICATOR, "has_target", m -> m.method_6510() ? 1.0 : 0.0);
        EngineVariables.registerFor(EntityTypes.PILLAGER, "has_target", VillageMobs::pillagerHasTarget);
        EngineVariables.registerFor(EntityTypes.EVOKER, "has_target", e -> !e.method_6510() && !e.method_7137() ? 0.0 : 1.0);
        AnimatedMob.builder(EntityTypes.PILLAGER).query("has_target", VillageMobs::pillagerHasTarget).register();
        AnimatedMob.builder(EntityTypes.VINDICATOR).register();
        AnimatedMob.builder(EntityTypes.EVOKER, "evocation_illager").query("is_casting", e -> e.method_7137() ? 1.0 : 0.0).query("has_target", e -> !e.method_6510() && !e.method_7137() ? 0.0 : 1.0).register();
    }

    private static double pillagerHasTarget(class_1604 p) {
        return !p.method_6510() && !p.method_7108() && !class_1764.method_7781((class_1799)p.method_6047()) ? 0.0 : 1.0;
    }

    private static void copperGolem() {
        EngineVariables.registerFor(EntityTypes.COPPER_GOLEM, "is_holding_right", g -> g.method_6047().method_7960() ? 0.0 : 1.0);
        AnimatedMob.builder(EntityTypes.COPPER_GOLEM).property("minecraft:oxidation_level", g -> switch (g.method_72477()) {
            case class_5955.class_5811.field_28704 -> "unoxidized";
            case class_5955.class_5811.field_28705 -> "exposed";
            case class_5955.class_5811.field_28706 -> "weathered";
            case class_5955.class_5811.field_28707 -> "oxidized";
            default -> throw new MatchException(null, null);
        }).property("minecraft:chest_interaction", g -> switch (g.method_72476()) {
            case class_11577.field_61292 -> "none";
            case class_11577.field_61293 -> "take";
            case class_11577.field_61294 -> "take_fail";
            case class_11577.field_61295 -> "put";
            case class_11577.field_61296 -> "put_fail";
            default -> throw new MatchException(null, null);
        }).property("minecraft:has_flower", g -> !g.method_6118(class_11573.field_62430).method_7960()).register();
    }

    private static int index(List<String> order, class_6880<?> holder) {
        int i = holder.method_40230().map(k -> order.indexOf(k.method_29177().method_12832())).orElse(0);
        return Math.max(0, i);
    }
}

