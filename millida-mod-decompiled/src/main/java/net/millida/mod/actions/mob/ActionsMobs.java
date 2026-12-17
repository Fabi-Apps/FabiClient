/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions.mob;

import net.millida.mod.actions.compat.EntityTypes;
import net.millida.mod.actions.mob.AnimatedMob;
import net.millida.mod.actions.mob.VersionMobs;
import net.millida.mod.actions.mob.groups.AquaticMobs;
import net.millida.mod.actions.mob.groups.CritterMobs;
import net.millida.mod.actions.mob.groups.MiscMobs;
import net.millida.mod.actions.mob.groups.MonsterMobs;
import net.millida.mod.actions.mob.groups.NetherMobs;
import net.millida.mod.actions.mob.groups.ObjectMobs;
import net.millida.mod.actions.mob.groups.PetMobs;
import net.millida.mod.actions.mob.groups.PlayerMobs;
import net.millida.mod.actions.mob.groups.UndeadMobs;
import net.millida.mod.actions.mob.groups.VillageMobs;

public final class ActionsMobs {
    private ActionsMobs() {
    }

    public static void registerAll() {
        AnimatedMob.builder(EntityTypes.COW).register();
        AnimatedMob.builder(EntityTypes.PIG).register();
        UndeadMobs.register();
        MonsterMobs.register();
        CritterMobs.register();
        VillageMobs.register();
        NetherMobs.register();
        MiscMobs.register();
        AquaticMobs.register();
        PetMobs.register();
        ObjectMobs.register();
        PlayerMobs.register();
        VersionMobs.register();
    }
}

