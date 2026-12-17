/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.sky.SkyEffects;
import net.millida.mod.hud.HudCloudDraw;
import net.millida.mod.hud.HudSkyPass;

public final class HudSkyDraw {
    private HudSkyDraw() {
    }

    public static void draw() {
        int quads = SkyEffects.build(System.currentTimeMillis());
        if (quads > 0) {
            HudSkyPass.draw(SkyEffects.vertices(), quads);
        }
        HudCloudDraw.draw();
    }
}

