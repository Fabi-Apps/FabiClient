/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.actions;

import net.millida.mod.actions.attachable.AttachableQueries;
import net.millida.mod.actions.attachable.Attachables;
import net.millida.mod.actions.gecko.ActionsGeckoLoader;
import net.millida.mod.actions.mob.ActionsMobs;
import net.millida.mod.actions.mob.AnimatedMobs;
import net.millida.mod.actions.molang.BedrockQueries;
import net.millida.mod.actions.particle.BedrockParticles;
import net.millida.mod.actions.sound.PackSounds;
import net.millida.mod.actions.tune.PotionAux;

final class ActionsClient {
    private ActionsClient() {
    }

    static void start() {
        BedrockQueries.install();
        AttachableQueries.install();
        Attachables.installHook();
        ActionsGeckoLoader.install();
        ActionsMobs.registerAll();
        AnimatedMobs.registerRenderers();
        PackSounds.init();
        BedrockParticles.init();
        PotionAux.install();
    }
}

