/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_10017
 *  net.minecraft.class_10055
 */
package net.millida.mod.hud;

import net.millida.core.hud.play.PlayTweaks;
import net.minecraft.class_10017;
import net.minecraft.class_10055;

public final class HudFarLayers {
    private HudFarLayers() {
    }

    public static boolean skipped(class_10017 state) {
        return state instanceof class_10055 ? PlayTweaks.farPlayerSimplified(state.field_53332) : PlayTweaks.farMobSimplified(state.field_53332);
    }
}

