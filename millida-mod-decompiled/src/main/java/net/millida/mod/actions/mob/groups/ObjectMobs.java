/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11677
 *  net.minecraft.class_1299
 *  net.minecraft.class_1688
 *  net.minecraft.class_1842
 *  net.minecraft.class_1844
 *  net.minecraft.class_2960
 *  net.minecraft.class_3532
 *  net.minecraft.class_3857
 *  net.minecraft.class_5601
 *  net.minecraft.class_5602
 *  net.minecraft.class_6880
 *  net.minecraft.class_9334
 */
package net.millida.mod.actions.mob.groups;

import java.util.HashMap;
import java.util.Map;
import net.millida.mod.actions.ActionsCommon;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.molang.BedrockProperties;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.render.BedrockTextures;
import net.minecraft.class_11677;
import net.minecraft.class_1299;
import net.minecraft.class_1688;
import net.minecraft.class_1842;
import net.minecraft.class_1844;
import net.minecraft.class_2960;
import net.minecraft.class_3532;
import net.minecraft.class_3857;
import net.minecraft.class_5601;
import net.minecraft.class_5602;
import net.minecraft.class_6880;
import net.minecraft.class_9334;

public final class ObjectMobs {
    private static final Map<String, Integer> POTION_IDS = new HashMap<String, Integer>();

    private ObjectMobs() {
    }

    public static void register() {
        ObjectMobs.projectiles();
        ObjectMobs.potions();
        ObjectMobs.minecarts();
        AnimatedMob.builder(EntityTypes.EXPERIENCE_ORB, "xp_orb").shadow(0.5f).register();
        AnimatedMob.builder(EntityTypes.EVOKER_FANGS, "evocation_fang").register();
        AnimatedMob.builder(EntityTypes.FIREWORK_ROCKET, "fireworks_rocket").register();
        AnimatedMob.builder(EntityTypes.END_CRYSTAL, "ender_crystal").register();
        ObjectMobs.armorStand();
    }

    private static void projectiles() {
        AnimatedMob.builder(EntityTypes.ARROW).register();
        AnimatedMob.builder(EntityTypes.SNOWBALL).register();
        AnimatedMob.builder(EntityTypes.ENDER_PEARL).register();
        AnimatedMob.builder(EntityTypes.EYE_OF_ENDER, "eye_of_ender_signal").register();
        AnimatedMob.builder(EntityTypes.EXPERIENCE_BOTTLE, "xp_bottle").register();
        AnimatedMob.builder(EntityTypes.FIREBALL).register();
        AnimatedMob.builder(EntityTypes.SMALL_FIREBALL).register();
        AnimatedMob.builder(EntityTypes.DRAGON_FIREBALL).register();
        AnimatedMob.builder(EntityTypes.SHULKER_BULLET).register();
        AnimatedMob.builder(EntityTypes.WIND_CHARGE, "wind_charge_projectile").register();
        AnimatedMob.builder(EntityTypes.BREEZE_WIND_CHARGE, "wind_charge_projectile").register();
        class_2960 dangerous = ActionsCommon.id("entity/wither_skull_dangerous.json");
        AnimatedMob.builder(EntityTypes.WITHER_SKULL).bundleFor(s -> s.method_7503() ? dangerous : null).register();
        AnimatedMob.builder(EntityTypes.EGG).property("minecraft:climate_variant", e -> {
            String v = BedrockProperties.keyPath(Mc.chickenVariant(e.method_7495()));
            return v != null ? v : "temperate";
        }).register();
    }

    private static double potionId(class_3857 e) {
        class_1844 contents = (class_1844)e.method_7495().method_58694(class_9334.field_49651);
        if (contents == null) {
            return 0.0;
        }
        String key = contents.comp_2378().map(ObjectMobs::potionKey).orElse(null);
        return key == null ? 0.0 : (double)POTION_IDS.getOrDefault(key, 0).intValue();
    }

    private static String potionKey(class_6880<class_1842> p) {
        String k = BedrockProperties.keyPath(p);
        return k == null ? "" : k;
    }

    private static void potions() {
        AnimatedMob.builder(EntityTypes.SPLASH_POTION).query("variant", ObjectMobs::potionId).register();
        AnimatedMob.builder(EntityTypes.LINGERING_POTION).query("variant", ObjectMobs::potionId).register();
    }

    private static void minecarts() {
        BedrockTextures.composite(class_2960.method_60656((String)"textures/block/repeating_command_block_front_frame0.png"), 16, 16, BedrockTextures.crop(class_2960.method_60656((String)"textures/block/repeating_command_block_front.png"), 0, 0, 16, 16, 0, 0, false));
        BedrockTextures.composite(class_2960.method_60656((String)"textures/block/repeating_command_block_back_frame0.png"), 16, 16, BedrockTextures.crop(class_2960.method_60656((String)"textures/block/repeating_command_block_back.png"), 0, 0, 16, 16, 0, 0, false));
        ObjectMobs.minecart(EntityTypes.MINECART, "minecart");
        ObjectMobs.minecart(EntityTypes.CHEST_MINECART, "chest_minecart");
        ObjectMobs.minecart(EntityTypes.COMMAND_BLOCK_MINECART, "command_block_minecart");
        ObjectMobs.minecart(EntityTypes.HOPPER_MINECART, "hopper_minecart");
        ObjectMobs.minecart(EntityTypes.TNT_MINECART, "tnt_minecart");
    }

    private static <E extends class_1688> void minecart(class_1299<E> type, String id) {
        EngineVariables.registerForPartial(type, "rail_rotation.z", (e, pt) -> e.method_61414(pt));
        AnimatedMob.builder(type, id).yaw((e, pt) -> class_3532.method_15393((float)e.method_61415(pt.floatValue()))).register();
    }

    private static void armorStand() {
        MobEquipment.humanoid(EntityTypes.ARMOR_STAND, (class_11677<class_5601>)class_5602.field_61719, (class_11677<class_5601>)class_5602.field_61720);
        AnimatedMob.builder(EntityTypes.ARMOR_STAND).query("hurt_direction", e -> e.method_73183().method_75260() - e.field_7112 < 5L ? -1.0 : 0.0).register();
    }

    static {
        String[] ids = new String[]{"water", "mundane", "long_mundane", "thick", "awkward", "night_vision", "long_night_vision", "invisibility", "long_invisibility", "leaping", "long_leaping", "strong_leaping", "fire_resistance", "long_fire_resistance", "swiftness", "long_swiftness", "strong_swiftness", "slowness", "long_slowness", "water_breathing", "long_water_breathing", "healing", "strong_healing", "harming", "strong_harming", "poison", "long_poison", "strong_poison", "regeneration", "long_regeneration", "strong_regeneration", "strength", "long_strength", "strong_strength", "weakness", "long_weakness", "wither", "turtle_master", "long_turtle_master", "strong_turtle_master", "slow_falling", "long_slow_falling", "strong_slowness", "wind_charged", "weaving", "oozing", "infested"};
        for (int i = 0; i < ids.length; ++i) {
            POTION_IDS.put(ids[i], i);
        }
    }
}

