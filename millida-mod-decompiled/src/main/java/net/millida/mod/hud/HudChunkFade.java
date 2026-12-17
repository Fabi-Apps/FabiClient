/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 *  net.minecraft.class_7172
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.world.ChunkFade;
import net.minecraft.class_310;
import net.minecraft.class_7172;

public final class HudChunkFade {
    public static final boolean SUPPORTED = true;
    private static Double before;
    private static double applied;

    private HudChunkFade() {
    }

    public static void tick(class_310 client) {
        if (client.field_1690 == null) {
            return;
        }
        class_7172 fade = client.field_1690.method_76253();
        if (ChunkFade.refresh()) {
            double wanted = ChunkFade.seconds();
            if (before == null) {
                before = (Double)fade.method_41753();
            }
            if (wanted != applied) {
                fade.method_41748((Object)wanted);
                applied = wanted;
            }
        } else if (before != null) {
            fade.method_41748((Object)before);
            before = null;
            applied = -1.0;
        }
    }

    public static void rebuild(class_310 client) {
        client.field_1769.method_3279();
    }

    static {
        applied = -1.0;
    }
}

