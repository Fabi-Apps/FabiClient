/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11187
 *  net.minecraft.class_11677
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1528
 *  net.minecraft.class_1545
 *  net.minecraft.class_1674
 *  net.minecraft.class_1677
 *  net.minecraft.class_1764
 *  net.minecraft.class_4837
 *  net.minecraft.class_5601
 *  net.minecraft.class_5602
 *  net.minecraft.class_7923
 *  net.minecraft.class_9817
 */
package net.millida.mod.actions.mob.groups;

import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.nether.HappyGhastHarnessLayer;
import net.millida.mod.actions.mob.nether.ShotTracker;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_11187;
import net.minecraft.class_11677;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1528;
import net.minecraft.class_1545;
import net.minecraft.class_1674;
import net.minecraft.class_1677;
import net.minecraft.class_1764;
import net.minecraft.class_4837;
import net.minecraft.class_5601;
import net.minecraft.class_5602;
import net.minecraft.class_7923;
import net.minecraft.class_9817;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class NetherMobs {
    private static final int BLAZE_ENGAGED_TICKS = 100;
    private static final int GHAST_SHOT_TICKS = 20;
    private static final float WITHER_INVULNERABLE_TICKS = 220.0f;

    private NetherMobs() {
    }

    public static void register() {
        NetherMobs.blaze();
        NetherMobs.ghasts();
        NetherMobs.hoglins();
        AnimatedMob.builder(EntityTypes.MAGMA_CUBE).query("variant", c -> c.method_7152()).register();
        NetherMobs.piglins();
        AnimatedMob.builder(EntityTypes.STRIDER).query("is_shaking", s -> s.method_26348() ? 1.0 : 0.0).register();
        NetherMobs.wither();
    }

    private static void blaze() {
        AnimatedMob.builder(EntityTypes.BLAZE).query("is_charged", b -> {
            ShotTracker.State s = NetherMobs.blazeState(b);
            return s.charged && !s.shotThisCharge ? 1.0 : 0.0;
        }).query("has_target", b -> NetherMobs.blazeEngaged(b) ? 1.0 : 0.0).query("facing_target_to_range_attack", b -> NetherMobs.blazeEngaged(b) ? 1.0 : 0.0).register();
    }

    private static ShotTracker.State blazeState(class_1545 b) {
        return ShotTracker.update((class_1309)b, b.method_5809(), class_1677.class, 4.0);
    }

    private static boolean blazeEngaged(class_1545 b) {
        ShotTracker.State s = NetherMobs.blazeState(b);
        return s.charged || s.sinceChargeEnd((class_1309)b) < 100 || s.sinceShot((class_1309)b) < 100;
    }

    private static void ghasts() {
        EngineVariables.registerFor(EntityTypes.GHAST, "ischarging", g -> g.method_7050() ? 1.0 : 0.0);
        AnimatedMob.builder(EntityTypes.GHAST).query("has_target", g -> {
            ShotTracker.State s = ShotTracker.update((class_1309)g, g.method_7050(), class_1674.class, 8.0);
            return !s.charged && s.sinceShot((class_1309)g) > 20 ? 0.0 : 1.0;
        }).register();
        AnimatedMob.builder(EntityTypes.HAPPY_GHAST).property("minecraft:can_move", g -> !g.method_71617()).register();
        MolangQueries.registerFactoryFor(EntityTypes.HAPPY_GHAST, "has_any_leashed_entity_of_type", a -> c -> {
            class_11187 g;
            class_1309 patt0$temp = c.entity;
            if (patt0$temp instanceof class_11187 && (g = (class_11187)patt0$temp).method_71010()) {
                String[] types = MolangQueries.strings(a, 0, c);
                for (class_1297 e : g.method_73183().method_8333((class_1297)g, g.method_5829().method_1014(16.0), ex -> {
                    class_9817 l;
                    return ex instanceof class_9817 && (l = (class_9817)ex).method_60952() == g;
                })) {
                    for (String t : types) {
                        if (!NetherMobs.typeMatches(e, t)) continue;
                        return 1.0;
                    }
                }
                return 0.0;
            }
            return 0.0;
        });
        HappyGhastHarnessLayer.install();
    }

    private static boolean typeMatches(class_1297 e, String bedrockId) {
        Object id = bedrockId.contains(":") ? bedrockId : "minecraft:" + bedrockId;
        String key = class_7923.field_41177.method_10221((class_1299<?>)((Object)e.method_5864())).toString();
        String path = key.substring(key.indexOf(58) + 1);
        return switch ((String)id) {
            case "minecraft:boat" -> {
                if ((path.endsWith("_boat") || path.endsWith("_raft")) && !path.contains("chest")) {
                    yield true;
                }
                yield false;
            }
            case "minecraft:chest_boat" -> {
                if (path.endsWith("_chest_boat") || path.endsWith("_chest_raft")) {
                    yield true;
                }
                yield false;
            }
            default -> key.equals(id);
        };
    }

    private static void hoglins() {
        AnimatedMob.builder(EntityTypes.HOGLIN).query("is_avoiding_block", var0 -> 0.0).register();
        EngineVariables.registerFor(EntityTypes.HOGLIN, "attack_time", h -> NetherMobs.attackProgress(h.method_24657()));
        AnimatedMob.builder(EntityTypes.ZOGLIN).register();
        EngineVariables.registerFor(EntityTypes.ZOGLIN, "attack_time", z -> NetherMobs.attackProgress(z.method_24657()));
    }

    private static double attackProgress(int remainingTicks) {
        return remainingTicks > 0 ? (double)(11 - Math.min(10, remainingTicks)) / 10.0 : 0.0;
    }

    private static void piglins() {
        MobEquipment.humanoid(EntityTypes.PIGLIN, (class_11677<class_5601>)class_5602.field_61700, (class_11677<class_5601>)class_5602.field_61698);
        AnimatedMob.builder(EntityTypes.PIGLIN).query("variant", p -> p.method_6047().method_7909() instanceof class_1764 ? 0.0 : 1.0).query("is_admiring", p -> p.method_24705() == class_4837.field_22385 ? 1.0 : 0.0).register();
        MobEquipment.humanoid(EntityTypes.PIGLIN_BRUTE, (class_11677<class_5601>)class_5602.field_61699, null);
        AnimatedMob.builder(EntityTypes.PIGLIN_BRUTE).register();
        MobEquipment.humanoid(EntityTypes.ZOMBIFIED_PIGLIN, (class_11677<class_5601>)class_5602.field_61711, (class_11677<class_5601>)class_5602.field_61710);
        AnimatedMob.builder(EntityTypes.ZOMBIFIED_PIGLIN, "zombie_pigman").register();
    }

    private static void wither() {
        AnimatedMob.builder(EntityTypes.WITHER).actorScale(var0 -> 2.0).shadow(0.5f).query("is_shield_powered", w -> w.method_6872() ? 1.0 : 0.0).query("has_target", w -> w.method_6882(0) > 0 ? 1.0 : 0.0).query("invulnerable_ticks", class_1528::method_6884).register();
        MolangQueries.registerFactoryFor(EntityTypes.WITHER, "swell_amount", var0 -> c -> {
            class_1309 patt0$temp = c.entity;
            if (patt0$temp instanceof class_1528) {
                class_1528 w = (class_1528)patt0$temp;
                int t = w.method_6884();
                return t > 0 ? (double)Math.clamp(1.0f - ((float)t - c.partialTick) / 220.0f, 0.0f, 1.0f) : 0.0;
            }
            return 0.0;
        });
    }
}

