/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1299
 *  net.minecraft.class_1304
 *  net.minecraft.class_1309
 *  net.minecraft.class_1493
 *  net.minecraft.class_1507
 *  net.minecraft.class_1767
 *  net.minecraft.class_1799
 *  net.minecraft.class_2960
 *  net.minecraft.class_6880
 *  net.minecraft.class_7923
 *  net.minecraft.class_9069$class_9070
 *  net.minecraft.class_9334
 */
package net.millida.mod.actions.mob.groups;

import java.util.List;
import java.util.function.BiFunction;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.pets.FoxHeldItemLayer;
import net.millida.mod.actions.mob.pets.WolfArmorLayer;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.molang.MolangQueries;
import net.millida.mod.actions.render.BedrockTextures;
import net.minecraft.class_1299;
import net.minecraft.class_1304;
import net.minecraft.class_1309;
import net.minecraft.class_1440;
import net.minecraft.class_1456;
import net.minecraft.class_1493;
import net.minecraft.class_1507;
import net.minecraft.class_1767;
import net.minecraft.class_1799;
import net.minecraft.class_2960;
import net.minecraft.class_6880;
import net.minecraft.class_7923;
import net.minecraft.class_9069;
import net.minecraft.class_9334;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class PetMobs {
    private static final List<String> WOLF_VARIANTS = List.of("pale", "ashen", "black", "chestnut", "rusty", "snowy", "spotted", "striped", "woods");
    private static final List<String> CAT_VARIANTS = List.of("white", "black", "red", "siamese", "british_shorthair", "calico", "persian", "ragdoll", "tabby", "all_black", "jellie");

    private PetMobs() {
    }

    public static void register() {
        PetMobs.wolf();
        PetMobs.cat();
        AnimatedMob.builder(EntityTypes.OCELOT).register();
        PetMobs.parrot();
        PetMobs.fox();
        PetMobs.horses();
        PetMobs.camels();
        PetMobs.traderLlama();
        PetMobs.panda();
        PetMobs.polarBear();
        AnimatedMob.builder(EntityTypes.MOOSHROOM).query("variant", m -> m.method_47847().ordinal()).register();
        PetMobs.armadillo();
        PetMobs.bee();
    }

    private static void wolf() {
        AnimatedMob.builder(EntityTypes.WOLF).query("variant", w -> PetMobs.index(WOLF_VARIANTS, (class_6880)w.method_58694(class_9334.field_56146))).query("is_interested", w -> w.method_6710() ? 1.0 : 0.0).query("is_shaking_wetness", w -> w.method_61477(1.0f) > 0.0f ? 1.0 : 0.0).query("tail_angle", class_1493::method_6714).changeColor((w, pt) -> w.method_6181() ? PetMobs.collar(w.method_6713()) : -1).register();
        WolfArmorLayer.install();
    }

    private static void cat() {
        AnimatedMob.builder(EntityTypes.CAT).query("variant", c -> PetMobs.index(CAT_VARIANTS, c.method_47843())).query("is_sleeping", c -> c.method_16086() ? 1.0 : 0.0).changeColor((c, pt) -> c.method_6181() ? PetMobs.collar(c.method_16096()) : -1).actorScale(c -> c.method_6109() ? 0.4 : 0.8).register();
        EngineVariables.registerForPartial(EntityTypes.CAT, "liedownamount", (c, pt) -> c.method_16082(pt));
        EngineVariables.registerFor(EntityTypes.CAT, "lieonplayer", c -> c.method_61467() ? 1.0 : 0.0);
        for (String v : CAT_VARIANTS) {
            BedrockTextures.composite(PetMobs.vanilla("cat/cat_" + v + "_tame_baby"), 32, 32, BedrockTextures.part(PetMobs.vanilla("cat/cat_" + v + "_baby"), 0, 0, false), BedrockTextures.part(PetMobs.vanilla("cat/cat_collar_baby"), 0, 0, true));
        }
    }

    private static void parrot() {
        AnimatedMob.builder(EntityTypes.PARROT).query("variant", p -> p.method_6584().ordinal()).query("is_dancing", p -> p.method_6582() ? 1.0 : 0.0).register();
    }

    private static void fox() {
        AnimatedMob.builder(EntityTypes.FOX).query("variant", f -> f.method_47845().ordinal()).query("is_sitting", f -> f.method_18272() ? 1.0 : 0.0).query("is_stalking", f -> f.method_18276() ? 1.0 : 0.0).query("has_target", f -> !f.method_6510() && !f.method_18274() ? 0.0 : 1.0).register();
        FoxHeldItemLayer.install();
    }

    private static void horses() {
        AnimatedMob.builder(EntityTypes.HORSE).query("variant", h -> h.method_27077().ordinal()).query("mark_variant", h -> h.method_27078().ordinal()).register();
        AnimatedMob.builder(EntityTypes.DONKEY).register();
        AnimatedMob.builder(EntityTypes.MULE).register();
        AnimatedMob.builder(EntityTypes.SKELETON_HORSE).register();
        AnimatedMob.builder(EntityTypes.ZOMBIE_HORSE).register();
        for (Object typeIter : (List.of(EntityTypes.HORSE, EntityTypes.DONKEY, EntityTypes.MULE, EntityTypes.SKELETON_HORSE, EntityTypes.ZOMBIE_HORSE))) {
            class_1299<class_1507> type = (class_1299<class_1507>)typeIter;
            EngineVariables.registerFor(type, "armor_texture_slot", PetMobs::horseArmorSlot);
            EngineVariables.registerForPartial(type, "stand_anim", (h, pt) -> h.method_6767(pt));
            EngineVariables.registerFor(type, "shake_tail", h -> h.field_6957 > 0 ? 1.0 : 0.0);
        }
        for (String coat : List.of("horse_white", "horse_creamy", "horse_chestnut", "horse_brown", "horse_black", "horse_gray", "horse_darkbrown")) {
            PetMobs.saddled("horse/" + coat, 64, "horse_saddle");
        }
        PetMobs.saddled("horse/donkey", 64, "donkey_saddle");
        PetMobs.saddled("horse/mule", 64, "mule_saddle");
        PetMobs.saddled("horse/horse_skeleton", 64, "skeleton_horse_saddle");
        PetMobs.saddled("horse/horse_zombie", 64, "zombie_horse_saddle");
        PetMobs.saddled("camel/camel", 128, "camel_saddle");
        PetMobs.saddled("camel/camel_husk", 128, "camel_husk_saddle");
    }

    private static void camels() {
        AnimatedMob.builder(EntityTypes.CAMEL).actorScale(c -> c.method_6109() ? 0.45 : 1.0).register();
        AnimatedMob.builder(EntityTypes.CAMEL_HUSK).register();
    }

    private static void traderLlama() {
        EngineVariables.registerFor(EntityTypes.TRADER_LLAMA, "DecorTextureIndex", PetMobs::carpetIndex);
        AnimatedMob.builder(EntityTypes.TRADER_LLAMA).query("variant", l -> l.method_6809().ordinal()).query("mark_variant", var0 -> 1.0).register();
    }

    private static void panda() {
        AnimatedMob.builder(EntityTypes.PANDA).query("variant", p -> p.method_6554().ordinal()).query("is_eating", p -> p.method_6527() ? 1.0 : 0.0).query("roll_counter", p -> p.field_6767).query("sneeze_counter", p -> p.method_6532()).register();
        MolangQueries.registerFactoryFor(EntityTypes.PANDA, "sit_amount", PetMobs.partial((p, pt) -> (double)((class_1440)p).method_6534(pt.floatValue())));
        MolangQueries.registerFactoryFor(EntityTypes.PANDA, "lie_amount", PetMobs.partial((p, pt) -> (double)((class_1440)p).method_6555(pt.floatValue())));
    }

    private static void polarBear() {
        AnimatedMob.builder(EntityTypes.POLAR_BEAR).register();
        MolangQueries.registerFactoryFor(EntityTypes.POLAR_BEAR, "standing_scale", PetMobs.partial((b, pt) -> (double)((class_1456)b).method_6601(pt.floatValue())));
    }

    private static void armadillo() {
        AnimatedMob.builder(EntityTypes.ARMADILLO).property("minecraft:armadillo_state", a -> switch (a.method_55718()) {
            case class_9069.class_9070.field_47790 -> "unrolled";
            case class_9069.class_9070.field_47791 -> "rolled_up";
            case class_9069.class_9070.field_47792 -> {
                if (a.field_49082.method_41327()) {
                    yield "rolled_up_peeking";
                }
                yield "rolled_up";
            }
            case class_9069.class_9070.field_49084 -> "rolled_up_unrolling";
            default -> throw new MatchException(null, null);
        }).register();
    }

    private static void bee() {
        AnimatedMob.builder(EntityTypes.BEE).property("minecraft:has_nectar", b -> b.method_21784()).query("mark_variant", b -> b.method_21785() ? 1.0 : 0.0).register();
    }

    private static int collar(class_1767 color) {
        return 0xFF000000 | color.method_7787() & 0xFFFFFF;
    }

    private static int index(List<String> order, class_6880<?> holder) {
        if (holder == null) {
            return 0;
        }
        int i = holder.method_40230().map(k -> order.indexOf(k.method_29177().method_12832())).orElse(0);
        return Math.max(0, i);
    }

    private static double horseArmorSlot(class_1309 entity) {
        String var2;
        class_1799 body = entity.method_6118(class_1304.field_48824);
        if (body.method_7960()) {
            return 0.0;
        }
        return switch (var2 = class_7923.field_41178.method_10221((class_1792)((Object)body.method_7909())).method_12832()) {
            case "leather_horse_armor" -> 1;
            case "iron_horse_armor" -> 2;
            case "golden_horse_armor" -> 3;
            case "diamond_horse_armor" -> 4;
            case "copper_horse_armor" -> 5;
            case "netherite_horse_armor" -> 6;
            default -> 0;
        };
    }

    private static double carpetIndex(class_1309 entity) {
        class_1799 body = entity.method_6118(class_1304.field_48824);
        if (body.method_7960()) {
            return 0.0;
        }
        String path = class_7923.field_41178.method_10221((class_1792)((Object)body.method_7909())).method_12832();
        if (!path.endsWith("_carpet")) {
            return 0.0;
        }
        class_1767 color = class_1767.method_7793((String)path.substring(0, path.length() - "_carpet".length()), null);
        return color == null ? 0 : color.method_7789() + 1;
    }

    private static <E extends class_1309> MolangQueries.Factory partial(BiFunction<E, Float, Double> fn) {
        return var1 -> c -> c.entity == null ? 0.0 : (Double)fn.apply((E)c.entity, Float.valueOf(c.partialTick));
    }

    private static void saddled(String coat, int size, String saddleAsset) {
        BedrockTextures.composite(PetMobs.vanilla(coat), size, size, BedrockTextures.part(PetMobs.vanilla(coat), 0, 0, false), BedrockTextures.part(PetMobs.vanilla("equipment/" + saddleAsset + "/saddle"), 0, 0, false));
    }

    private static class_2960 vanilla(String entityTexture) {
        return class_2960.method_60656((String)("textures/entity/" + entityTexture + ".png"));
    }
}

