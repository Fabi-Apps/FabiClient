/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12119
 *  net.minecraft.class_1299
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1454
 *  net.minecraft.class_1462
 *  net.minecraft.class_1474
 *  net.minecraft.class_1474$class_7991
 *  net.minecraft.class_1477
 *  net.minecraft.class_1550
 *  net.minecraft.class_1799
 *  net.minecraft.class_3532
 *  net.minecraft.class_4050
 *  net.minecraft.class_5762$class_5767
 *  net.minecraft.class_5776
 *  net.minecraft.class_6880
 *  net.minecraft.class_7923
 *  net.minecraft.class_9848
 */
package net.millida.mod.actions.mob.groups;

import java.util.List;
import java.util.function.BiFunction;
import java.util.function.ToDoubleFunction;
import net.millida.mod.actions.bedrock.ChangeColors;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.aquatic.DolphinItemLayer;
import net.millida.mod.actions.mob.aquatic.GuardianBeamLayer;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_12119;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1454;
import net.minecraft.class_1462;
import net.minecraft.class_1474;
import net.minecraft.class_1477;
import net.minecraft.class_1550;
import net.minecraft.class_1799;
import net.minecraft.class_3532;
import net.minecraft.class_4050;
import net.minecraft.class_5762;
import net.minecraft.class_5776;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_9848;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;
import java.util.function.ToDoubleBiFunction;

public final class AquaticMobs {
    private static final List<class_5762.class_5767> AXOLOTLS = List.of(class_5762.class_5767.field_28341, class_5762.class_5767.field_28344, class_5762.class_5767.field_28343, class_5762.class_5767.field_28342, class_5762.class_5767.field_28345);
    private static final List<String> FROGS = List.of("temperate", "cold", "warm");

    private AquaticMobs() {
    }

    public static void register() {
        AquaticMobs.fish();
        AquaticMobs.squids();
        AquaticMobs.axolotl();
        AquaticMobs.dolphin();
        AquaticMobs.turtle();
        AquaticMobs.guardians();
        AquaticMobs.frog();
        AquaticMobs.nautiluses();
    }

    private static void fish() {
        AnimatedMob.builder(EntityTypes.COD).register();
        AnimatedMob.builder(EntityTypes.SALMON).actorScale(class_1462::method_63008).register();
        AnimatedMob.builder(EntityTypes.PUFFERFISH).query("variant", class_1454::method_6594).actorScale(var0 -> 1.2).register();
        AnimatedMob.builder(EntityTypes.TROPICAL_FISH, "tropicalfish").actorScale(var0 -> 1.3).register();
        EngineVariables.registerFor(EntityTypes.TROPICAL_FISH, "TropicalFish.Base", f -> f.method_66681().method_47867() == class_1474.class_7991.field_41574 ? 0.0 : 1.0);
        EngineVariables.registerFor(EntityTypes.TROPICAL_FISH, "TropicalFish.Pattern", f -> f.method_66681().ordinal());
        ChangeColors.registerTextureTints(EntityTypes.TROPICAL_FISH, (f, var1x, i) -> class_9848.method_61334((int)(i == 0 ? f.method_6658() : f.method_6655()).method_7787()));
        for (Object class_12992Iter : (List.of(EntityTypes.COD, EntityTypes.SALMON, EntityTypes.TROPICAL_FISH))) {
            class_1299<class_1474> class_12992 = (class_1299<class_1474>)class_12992Iter;
            EngineVariables.registerFor(class_12992, "AnimationAmount", e -> e.field_6012);
            EngineVariables.registerFor(class_12992, "AnimationAmountPrev", e -> e.field_6012 - 1);
        }
        for (Object class_12993Iter : (List.of(EntityTypes.COD, EntityTypes.SALMON, EntityTypes.TROPICAL_FISH, EntityTypes.PUFFERFISH))) {
            class_1299<class_1474> class_12993 = (class_1299<class_1474>)class_12993Iter;
            AquaticMobs.pitchQuery(class_12993);
        }
    }

    private static <E extends class_1309> void pitchQuery(class_1299<E> type) {
        AquaticMobs.partialTickQuery(type, "body_x_rotation", (e, pt) -> ((class_5776)e).method_61414(pt.floatValue()));
    }

    private static void squids() {
        AnimatedMob.builder(EntityTypes.SQUID).register();
        AnimatedMob.builder(EntityTypes.GLOW_SQUID).register();
        for (Object typeIter : (List.of(EntityTypes.SQUID, EntityTypes.GLOW_SQUID))) {
            class_1299<class_5776> type = (class_1299<class_5776>)typeIter;
            AquaticMobs.squid(type);
        }
        EngineVariables.registerFor(EntityTypes.GLOW_SQUID, "glow_alpha", s -> class_3532.method_15350((double)((double)s.method_33334() / 10.0), (double)0.0, (double)1.0));
    }

    private static <E extends class_1477> void squid(class_1299<E> type) {
        AquaticMobs.partialTickQuery(type, "body_x_rotation", (s, pt) -> class_3532.method_16439((float)pt.floatValue(), (float)s.field_6905, (float)s.field_6907));
        EngineVariables.registerForPartial(type, "squid.swim_rotation", (s, pt) -> class_3532.method_16439((float)pt, (float)s.field_6906, (float)s.field_6903));
    }

    private static void axolotl() {
        AnimatedMob.builder(EntityTypes.AXOLOTL).query("variant", a -> Math.max(0, AXOLOTLS.indexOf(a.method_33225()))).query("is_playing_dead", a -> a.method_33226() ? 1.0 : 0.0).register();
        AquaticMobs.pitchQuery(EntityTypes.AXOLOTL);
    }

    private static void dolphin() {
        AnimatedMob.builder(EntityTypes.DOLPHIN).register();
        AquaticMobs.pitchQuery(EntityTypes.DOLPHIN);
        DolphinItemLayer.install();
    }

    private static void turtle() {
        AnimatedMob.builder(EntityTypes.TURTLE).actorScale(t -> t.method_6109() ? 0.16 : 1.0).register();
    }

    private static void guardians() {
        for (Object typeIter : (List.of(EntityTypes.GUARDIAN, EntityTypes.ELDER_GUARDIAN))) {
            class_1299<class_1550> type = (class_1299<class_1550>)typeIter;
            AnimatedMob.builder(type).register();
            AquaticMobs.perType(type, "has_target", g -> !g.method_7063() && !g.method_6510() ? 0.0 : 1.0);
        }
        GuardianBeamLayer.install();
    }

    private static void frog() {
        AnimatedMob.builder(EntityTypes.FROG).query("variant", f -> AquaticMobs.index(FROGS, f.method_41354())).query("is_croaking", f -> f.method_18376() == class_4050.field_37422 ? 1.0 : 0.0).query("is_eating_mob", f -> f.method_18376() == class_4050.field_37423 ? 1.0 : 0.0).register();
    }

    private static void nautiluses() {
        AnimatedMob.builder(EntityTypes.NAUTILUS).actorScale(var0 -> 1.0).register();
        AnimatedMob.builder(EntityTypes.ZOMBIE_NAUTILUS).actorScale(var0 -> 1.0).property("minecraft:variant", z -> z.method_76453().method_40230().map(k -> k.method_29177().method_12832()).orElse("").equals("warm") ? "coral" : "default").register();
        for (Object typeIter : (List.of(EntityTypes.NAUTILUS, EntityTypes.ZOMBIE_NAUTILUS))) {
            class_1299<class_12119> type = (class_1299<class_12119>)typeIter;
            AquaticMobs.perType(type, "has_dash_cooldown", n -> n.method_45327() > 0 ? 1.0 : 0.0);
            MolangQueries.registerFactoryFor(type, "armor_texture_slot", var0 -> c -> c.entity == null ? 0.0 : (double)AquaticMobs.nautilusArmor(c.entity.method_6118(class_1304.field_48824)));
        }
    }

    private static int nautilusArmor(class_1799 body) {
        String var2;
        if (body.method_7960()) {
            return 0;
        }
        String path = class_7923.field_41178.method_10221((class_1792)((Object)body.method_7909())).method_12832();
        if (!path.endsWith("_nautilus_armor")) {
            return 0;
        }
        return switch (var2 = path.substring(0, path.length() - "_nautilus_armor".length())) {
            case "copper" -> 1;
            case "iron" -> 2;
            case "golden", "gold" -> 3;
            case "diamond" -> 4;
            case "netherite" -> 5;
            default -> 0;
        };
    }

    private static int index(List<String> order, class_6880<?> holder) {
        int i = holder.method_40230().map(k -> order.indexOf(k.method_29177().method_12832())).orElse(0);
        return Math.max(0, i);
    }

    private static <E extends class_1309> void perType(class_1299<E> type, String name, ToDoubleFunction<E> fn) {
        MolangQueries.registerFor(type, name, fn);
    }

    private static <E extends class_1309> void partialTickQuery(class_1299<E> type, String name, ToDoubleBiFunction<E, Float> fn) {
        MolangQueries.registerFactoryFor(type, name, var1x -> c -> c.entity == null ? 0.0 : (Double)fn.applyAsDouble((E)c.entity, Float.valueOf(c.partialTick)));
    }
}

