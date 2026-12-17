/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.FreeLook;
import net.millida.mod.hud.HudScreens;
import net.millida.mod.hud.HudShutter;
import net.minecraft.class_1297;
import net.minecraft.class_310;
import net.minecraft.class_746;

public final class HudFreeLook {
    private static Object perspective;

    private HudFreeLook() {
    }

    public static float yaw(class_1297 entity, float partial) {
        float yaw = entity.method_5705(partial);
        if (entity != class_310.method_1551().field_1724) {
            return yaw;
        }
        float[] camera = FreeLook.camera(yaw, entity.method_5695(partial));
        return camera == null ? yaw : camera[0];
    }

    public static float pitch(class_1297 entity, float partial) {
        float pitch = entity.method_5695(partial);
        if (entity != class_310.method_1551().field_1724) {
            return pitch;
        }
        float[] camera = FreeLook.camera(entity.method_5705(partial), pitch);
        return camera == null ? pitch : camera[1];
    }

    static void tick(class_310 client) {
        HudShutter.tick();
        class_746 player = client.field_1724;
        if (player == null) {
            HudFreeLook.restore(client);
            return;
        }
        FreeLook.tick(player.method_5705(1.0f), player.method_5695(1.0f));
        if (FreeLook.looking() && FreeLook.thirdPerson()) {
            if (perspective == null) {
                perspective = HudScreens.camera(client);
                HudScreens.camera(client, HudScreens.behind());
            }
        } else if (!FreeLook.on()) {
            HudFreeLook.restore(client);
        }
    }

    private static void restore(class_310 client) {
        if (perspective != null) {
            HudScreens.camera(client, perspective);
            perspective = null;
        }
    }
}

