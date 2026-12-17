/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Vector4f
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.VisualEffects;
import org.joml.Vector4f;

public final class HudFogTint {
    private HudFogTint() {
    }

    public static void tint(Vector4f color) {
        if (color == null) {
            return;
        }
        int rgb = HudFogTint.channel(color.x()) << 16 | HudFogTint.channel(color.y()) << 8 | HudFogTint.channel(color.z());
        int tinted = VisualEffects.fog(rgb);
        if (tinted != rgb) {
            color.set((float)(tinted >> 16 & 0xFF) / 255.0f, (float)(tinted >> 8 & 0xFF) / 255.0f, (float)(tinted & 0xFF) / 255.0f, color.w());
        }
    }

    private static int channel(float value) {
        return Math.max(0, Math.min(255, Math.round(value * 255.0f)));
    }
}

