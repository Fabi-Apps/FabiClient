/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_12249
 *  net.minecraft.class_1921
 *  net.minecraft.class_2960
 */
package net.millida.mod.actions.bedrock;

import java.util.Locale;
import net.millida.mod.actions.compat.Gfx;
import net.millida.mod.actions.compat.Mc;
import net.millida.mod.actions.render.ShaderCompat;
import net.minecraft.class_12249;
import net.minecraft.class_1921;
import net.minecraft.class_2960;

public enum RenderKind {
    SOLID,
    CUTOUT,
    CUTOUT_CULL,
    TRANSLUCENT,
    TRANSLUCENT_CULL,
    TRANSLUCENT_EMISSIVE,
    EYES,
    ENERGY_SWIRL,
    STENCIL_OUTLINE,
    EMISSIVE_ALPHA,
    EMISSIVE_ALPHA_CULL,
    EMISSIVE_OPAQUE,
    EMISSIVE_OPAQUE_CULL,
    BREEZE_WIND,
    ADDITIVE,
    ADDITIVE_ONE,
    STENCIL_OUTLINE_ADDITIVE,
    INVISIBLE,
    CUTOUT_STENCIL_CLIP;


    public boolean fadesByAlpha() {
        return this == EYES || this == STENCIL_OUTLINE;
    }

    public boolean textureMatrixOffset() {
        return this == ENERGY_SWIRL || this == BREEZE_WIND || this == ADDITIVE || this == ADDITIVE_ONE || this == STENCIL_OUTLINE_ADDITIVE;
    }

    public static int fadeToAlpha(int argb) {
        int a = argb >>> 24;
        int r = argb >> 16 & 0xFF;
        int g = argb >> 8 & 0xFF;
        int b = argb & 0xFF;
        int max = Math.max(r, Math.max(g, b));
        if (max >= 255) {
            return argb;
        }
        return max == 0 ? 0 : a * max / 255 << 24 | r * 255 / max << 16 | g * 255 / max << 8 | b * 255 / max;
    }

    public static RenderKind parse(String s) {
        String var1;
        return switch (var1 = s.toLowerCase(Locale.ROOT)) {
            case "solid" -> SOLID;
            case "cutout_cull" -> CUTOUT_CULL;
            case "translucent" -> TRANSLUCENT;
            case "translucent_cull" -> TRANSLUCENT_CULL;
            case "translucent_emissive" -> TRANSLUCENT_EMISSIVE;
            case "eyes", "emissive" -> EYES;
            case "energy_swirl" -> ENERGY_SWIRL;
            case "stencil_outline" -> STENCIL_OUTLINE;
            case "emissive_alpha" -> EMISSIVE_ALPHA;
            case "emissive_alpha_cull" -> EMISSIVE_ALPHA_CULL;
            case "emissive_opaque" -> EMISSIVE_OPAQUE;
            case "emissive_opaque_cull" -> EMISSIVE_OPAQUE_CULL;
            case "breeze_wind" -> BREEZE_WIND;
            case "additive" -> ADDITIVE;
            case "additive_one" -> ADDITIVE_ONE;
            case "stencil_outline_additive" -> STENCIL_OUTLINE_ADDITIVE;
            case "invisible" -> INVISIBLE;
            case "cutout_stencil_clip" -> CUTOUT_STENCIL_CLIP;
            default -> CUTOUT;
        };
    }

    public class_1921 renderType(class_2960 texture, float uOffset, float vOffset) {
        if (this == BREEZE_WIND) {
            return class_12249.method_75967((class_2960)texture, (float)uOffset, (float)vOffset);
        }
        if (this != ADDITIVE && this != ADDITIVE_ONE && this != STENCIL_OUTLINE_ADDITIVE) {
            return this == ENERGY_SWIRL ? class_12249.method_75974((class_2960)texture, (float)uOffset, (float)vOffset) : this.renderType(texture);
        }
        return ShaderCompat.additive(texture, uOffset, vOffset, this != ADDITIVE);
    }

    public class_1921 renderType(class_2960 texture) {
        return switch (this.ordinal()) {
            default -> throw new MatchException(null, null);
            case 0 -> class_12249.method_75982((class_2960)texture);
            case 1, 9, 11, 18 -> class_12249.method_75990((class_2960)texture);
            case 2, 12 -> Mc.cutoutCull(texture);
            case 3 -> class_12249.method_76000((class_2960)texture);
            case 4 -> Gfx.translucentCull(texture);
            case 5 -> class_12249.method_76002((class_2960)texture);
            case 6, 8 -> class_12249.method_76014((class_2960)texture);
            case 7 -> class_12249.method_75974((class_2960)texture, (float)0.0f, (float)0.0f);
            case 10 -> class_12249.method_76002((class_2960)texture);
            case 13 -> class_12249.method_75967((class_2960)texture, (float)0.0f, (float)0.0f);
            case 14, 15, 16 -> ShaderCompat.additive(texture, 0.0f, 0.0f, this != ADDITIVE);
            case 17 -> class_12249.method_75990((class_2960)texture);
        };
    }
}

