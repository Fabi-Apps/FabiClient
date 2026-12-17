/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_11677
 *  net.minecraft.class_5601
 *  net.minecraft.class_5602
 */
package net.millida.mod.actions.mob.groups;

import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.bedrock.RelativeBones;
import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.equipment.MobEquipment;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.player.PlayerQueries;
import net.millida.mod.actions.mob.player.PlayerRenderer;
import net.millida.mod.actions.mob.player.PlayerRendering;
import net.minecraft.class_11677;
import net.minecraft.class_5601;
import net.minecraft.class_5602;

public final class PlayerMobs {
    private PlayerMobs() {
    }

    public static void register() {
        PlayerQueries.install();
        PlayerRendering.install();
        RelativeBones.enable("player");
        EntityRuntime.clampNegativeWeights("player");
        MobEquipment.builder().armor((class_11677<class_5601>)class_5602.field_61701, null).mainHandAlwaysRight().register(EntityTypes.PLAYER);
        AnimatedMob.builder(EntityTypes.PLAYER).renderer((context, mob, var2) -> new PlayerRenderer(context, mob)).register();
    }
}

