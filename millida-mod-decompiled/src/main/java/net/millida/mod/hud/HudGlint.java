/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1043
 *  net.minecraft.class_1044
 *  net.minecraft.class_1060
 *  net.minecraft.class_2960
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.glint.GlintEffects;
import net.millida.mod.compat.Compat;
import net.millida.mod.hud.HudTextures;
import net.minecraft.class_1043;
import net.minecraft.class_1044;
import net.minecraft.class_1060;
import net.minecraft.class_2960;
import net.minecraft.class_310;

public final class HudGlint {
    private static final class_2960[] TARGETS = new class_2960[]{Compat.id("minecraft", "textures/misc/enchanted_glint_item.png"), Compat.id("minecraft", "textures/misc/enchanted_glint_armor.png")};
    private static class_2960 own;

    private HudGlint() {
    }

    public static void tick() {
        int[] pixels = GlintEffects.pixels(System.currentTimeMillis());
        class_1060 textures = class_310.method_1551().method_1531();
        if (!GlintEffects.active()) {
            if (own != null) {
                for (class_2960 target : TARGETS) {
                    textures.method_4615(target);
                }
                HudTextures.forget(own);
                own = null;
            }
            return;
        }
        if (own == null) {
            if (pixels == null) {
                return;
            }
            own = HudTextures.upload(128, 128, pixels);
        } else if (pixels != null) {
            HudTextures.update(own, 128, 128, pixels);
        }
        class_1043 texture = HudTextures.texture(own);
        for (class_2960 target : TARGETS) {
            if (texture == null || textures.method_4619(target) == texture) continue;
            textures.method_4616(target, (class_1044)texture);
        }
    }
}

