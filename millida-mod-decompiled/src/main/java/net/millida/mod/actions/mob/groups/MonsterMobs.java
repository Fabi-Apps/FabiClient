/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1299
 *  net.minecraft.class_1309
 *  net.minecraft.class_1548
 */
package net.millida.mod.actions.mob.groups;

import java.util.function.BiFunction;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.monster.EndermanCarriedBlockLayer;
import net.millida.mod.actions.molang.EngineVariables;
import net.millida.mod.actions.molang.MolangQueries;
import net.minecraft.class_1299;
import net.minecraft.class_1309;
import net.minecraft.class_1548;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;
import java.util.function.ToDoubleBiFunction;

public final class MonsterMobs {
    private MonsterMobs() {
    }

    public static void register() {
        AnimatedMob.builder(EntityTypes.CREEPER).query("swelling_dir", class_1548::method_7007).query("is_powered", c -> c.method_61492() ? 1.0 : 0.0).register();
        MonsterMobs.partialTickQuery(EntityTypes.CREEPER, "swell_amount", (c, pt) -> ((class_1548)c).method_7003(pt.floatValue()));
        AnimatedMob.builder(EntityTypes.SPIDER).deathRotation(180.0f).register();
        AnimatedMob.builder(EntityTypes.CAVE_SPIDER).deathRotation(180.0f).register();
        AnimatedMob.builder(EntityTypes.ENDERMAN).query("is_carrying_block", e -> e.method_7027() != null ? 1.0 : 0.0).query("is_angry", e -> e.method_7028() ? 1.0 : 0.0).register();
        EndermanCarriedBlockLayer.install();
        AnimatedMob.builder(EntityTypes.IRON_GOLEM).register();
        EngineVariables.registerFor(EntityTypes.IRON_GOLEM, "attack_animation_tick", g -> g.method_6501());
        EngineVariables.registerFor(EntityTypes.IRON_GOLEM, "offer_flower_tick", g -> g.method_6502());
    }

    private static <E extends class_1309> void partialTickQuery(class_1299<E> type, String name, ToDoubleBiFunction<E, Float> fn) {
        MolangQueries.registerFactoryFor(type, name, var1x -> c -> c.entity == null ? 0.0 : (Double)fn.applyAsDouble((E)c.entity, Float.valueOf(c.partialTick)));
    }
}

