/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.hud;

import java.util.Arrays;
import net.millida.mod.hud.HudLayerCaps;

public final class HudVisualCaps {
    private HudVisualCaps() {
    }

    public static String[] capabilities() {
        String[] stringArray;
        if (HudLayerCaps.handsInRenderState()) {
            String[] stringArray2 = new String[12];
            stringArray2[0] = "visual.marks";
            stringArray2[1] = "visual.health_bars";
            stringArray2[2] = "visual.fluid";
            stringArray2[3] = "low_fire";
            stringArray2[4] = "visual.aspect";
            stringArray2[5] = "visual.atmosphere";
            stringArray2[6] = "visual.sonar";
            stringArray2[7] = "visual.glint";
            stringArray2[8] = "visual.baby";
            stringArray2[9] = "visual.body_anims";
            stringArray2[10] = "visual.totem";
            stringArray = stringArray2;
            stringArray2[11] = "menu_blur";
        } else {
            String[] stringArray3 = new String[16];
            stringArray3[0] = "visual.marks";
            stringArray3[1] = "visual.health_bars";
            stringArray3[2] = "visual.fluid";
            stringArray3[3] = "low_fire";
            stringArray3[4] = "visual.aspect";
            stringArray3[5] = "visual.atmosphere";
            stringArray3[6] = "visual.hand";
            stringArray3[7] = "visual.eating";
            stringArray3[8] = "low_shield";
            stringArray3[9] = "old_animations";
            stringArray3[10] = "visual.sonar";
            stringArray3[11] = "visual.glint";
            stringArray3[12] = "visual.baby";
            stringArray3[13] = "visual.body_anims";
            stringArray3[14] = "visual.totem";
            stringArray = stringArray3;
            stringArray3[15] = "menu_blur";
        }
        String[] base = stringArray;
        base = HudVisualCaps.with(HudVisualCaps.with(base, "skin_layers_3d"), "wavey_cape");
        base = HudVisualCaps.with(base, "dynamic_light");
        if (!HudLayerCaps.from(HudLayerCaps.version(), 26, 2)) {
            base = HudVisualCaps.with(base, "nametag_style");
        }
        base = HudVisualCaps.with(base, "visual.glow");
        base = HudVisualCaps.with(base, "visual.glint_any");
        base = HudVisualCaps.with(base, "visual.weapon_models");
        base = HudVisualCaps.with(base, "visual.armor_color");
        base = HudVisualCaps.with(base, "block_outline.fill");
        base = HudVisualCaps.with(HudVisualCaps.with(HudVisualCaps.with(base, "visual.cinema"), "visual.glide"), "visual.blast");
        base = HudVisualCaps.with(base, "visual.shoulder");
        base = HudVisualCaps.with(base, "visual.prints");
        base = HudVisualCaps.with(base, "visual.tooltip_frame");
        base = HudVisualCaps.with(HudVisualCaps.with(base, "visual.clouds"), "visual.cloud_shadows");
        base = HudVisualCaps.with(base, "visual.block_anims");
        return HudVisualCaps.with(base, "visual.sky");
    }

    private static String[] with(String[] base, String capability) {
        String[] grown = Arrays.copyOf(base, base.length + 1);
        grown[base.length] = capability;
        return grown;
    }
}

