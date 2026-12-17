/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_243
 *  net.minecraft.class_310
 */
package net.millida.mod.hud;

import net.millida.core.hud.visual.photo.PhotoCamera;
import net.millida.core.hud.visual.photo.PhotoSession;
import net.minecraft.class_1297;
import net.minecraft.class_243;
import net.minecraft.class_310;

public final class HudPhotoCamera {
    private static class_243 last;

    private HudPhotoCamera() {
    }

    public static class_243 position() {
        if (!PhotoSession.orbiting()) {
            return null;
        }
        class_310 client = class_310.method_1551();
        class_1297 entity = client.method_1560();
        if (entity == null || entity != client.field_1724) {
            return null;
        }
        class_243 eye = entity.method_5836(client.method_61966().method_60637(false));
        PhotoCamera.eye(eye.field_1352, eye.field_1351, eye.field_1350);
        PhotoCamera.hooked();
        double[] at = PhotoCamera.position(System.nanoTime());
        if (at == null) {
            return null;
        }
        class_243 known = last;
        if (known == null || known.field_1352 != at[0] || known.field_1351 != at[1] || known.field_1350 != at[2]) {
            last = known = new class_243(at[0], at[1], at[2]);
        }
        return known;
    }
}

