/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.attachable;

import java.util.ArrayList;
import java.util.List;
import net.millida.mod.actions.render.BedrockTextures;
import net.minecraft.class_2960;

public final class VanillaItemTextures {
    public static final class_2960 SPYGLASS = class_2960.method_60656((String)"textures/item/spyglass_model.png");
    public static final class_2960 ZOMBIE_SKULL = class_2960.method_60656((String)"textures/entity/zombie/zombie_skull_bedrock.png");

    private VanillaItemTextures() {
    }

    public static void register() {
        int b;
        int a;
        int j;
        int i;
        BedrockTextures.composite(ZOMBIE_SKULL, 64, 32, BedrockTextures.crop(class_2960.method_60656((String)"textures/entity/zombie/zombie.png"), 0, 0, 64, 32, 0, 0, true));
        ArrayList<BedrockTextures.Part> p = new ArrayList<BedrockTextures.Part>();
        for (i = 0; i < 6; ++i) {
            for (j = 0; j < 2; ++j) {
                VanillaItemTextures.px(p, j, 12 - i, 2 + i, j);
                VanillaItemTextures.px(p, j, 12 - i, 8 + i, j);
                VanillaItemTextures.px(p, j, 12 - i, 2 + i, 2 + j);
                VanillaItemTextures.px(p, j, 7 + i, 10 + i, 2 + j);
            }
        }
        for (a = 0; a < 2; ++a) {
            for (b = 0; b < 2; ++b) {
                VanillaItemTextures.px(p, a, 13 + b, a, 2 + b);
                VanillaItemTextures.px(p, a, 5 + b, 8 + a, 2 + b);
            }
        }
        for (i = 0; i < 5; ++i) {
            for (j = 0; j < 2; ++j) {
                VanillaItemTextures.px(p, j, 6 - i, 2 + i, 4 + j);
                VanillaItemTextures.px(p, j, 6 - i, 7 + i, 4 + j);
                VanillaItemTextures.px(p, j, 6 - i, 2 + i, 6 + j);
                VanillaItemTextures.px(p, j, 2 + i, 9 + i, 6 + j);
            }
        }
        for (a = 0; a < 2; ++a) {
            for (b = 0; b < 2; ++b) {
                VanillaItemTextures.px(p, a, 5 + b, a, 6 + b);
                VanillaItemTextures.px(p, a, b, 7 + a, 6 + b);
            }
        }
        BedrockTextures.composite(SPYGLASS, 16, 16, (BedrockTextures.Part[])p.toArray(BedrockTextures.Part[]::new));
    }

    private static void px(List<BedrockTextures.Part> parts, int srcX, int srcY, int dstX, int dstY) {
        parts.add(BedrockTextures.crop(SPYGLASS, srcX, srcY, 1, 1, dstX, dstY, true));
    }
}

