/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1531
 *  net.minecraft.class_1542
 *  net.minecraft.class_1657
 *  net.minecraft.class_1676
 *  net.minecraft.class_238
 *  net.minecraft.class_239
 *  net.minecraft.class_310
 *  net.minecraft.class_3966
 *  net.minecraft.class_638
 *  net.minecraft.class_746
 */
package net.millida.mod.hud;

import net.millida.core.hud.overlay.EntityBoxes;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1531;
import net.minecraft.class_1542;
import net.minecraft.class_1657;
import net.minecraft.class_1676;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_310;
import net.minecraft.class_3966;
import net.minecraft.class_638;
import net.minecraft.class_746;

public final class HudEntityBoxes
implements EntityBoxes {
    private double cameraX;
    private double cameraY;
    private double cameraZ;

    public HudEntityBoxes at(double x, double y, double z) {
        this.cameraX = x;
        this.cameraY = y;
        this.cameraZ = z;
        return this;
    }

    @Override
    public void each(float partial, EntityBoxes.Visitor visitor) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return;
        }
        for (class_1297 entity : level.method_18112()) {
            if (!entity.method_5805() || !entity.method_5727(this.cameraX, this.cameraY, this.cameraZ)) continue;
            double dx = entity.field_6014 + (entity.method_23317() - entity.field_6014) * (double)partial - entity.method_23317();
            double dy = entity.field_6036 + (entity.method_23318() - entity.field_6036) * (double)partial - entity.method_23318();
            double dz = entity.field_5969 + (entity.method_23321() - entity.field_5969) * (double)partial - entity.method_23321();
            class_238 box = entity.method_5829();
            visitor.box(HudEntityBoxes.kind(entity), entity == player, entity.method_7325() || entity.method_5756((class_1657)player), box.field_1323 + dx, box.field_1322 + dy, box.field_1321 + dz, box.field_1320 + dx, box.field_1325 + dy, box.field_1324 + dz);
        }
    }

    @Override
    public void eachLiving(float partial, EntityBoxes.LivingVisitor visitor) {
        class_310 client = class_310.method_1551();
        class_638 level = client.field_1687;
        class_746 player = client.field_1724;
        if (level == null || player == null) {
            return;
        }
        class_239 hit = client.field_1765;
        class_1297 aimed = hit instanceof class_3966 ? ((class_3966)hit).method_17782() : null;
        for (class_1297 entity : level.method_18112()) {
            if (!(entity instanceof class_1309) || entity instanceof class_1531 || !entity.method_5805() || !entity.method_5727(this.cameraX, this.cameraY, this.cameraZ)) continue;
            class_1309 living = (class_1309)entity;
            double x = entity.field_6014 + (entity.method_23317() - entity.field_6014) * (double)partial;
            double z = entity.field_5969 + (entity.method_23321() - entity.field_5969) * (double)partial;
            double top = entity.method_5829().field_1325 + (entity.field_6036 + (entity.method_23318() - entity.field_6036) * (double)partial - entity.method_23318());
            visitor.living(entity.method_5628(), entity instanceof class_1657, entity == player, entity.method_7325() || entity.method_5756((class_1657)player), entity == aimed, living.method_6032(), living.method_6063(), living.method_6067(), x, top, z, entity.method_17681());
        }
    }

    private static int kind(class_1297 entity) {
        if (entity instanceof class_1657) {
            return 0;
        }
        if (entity instanceof class_1542) {
            return 2;
        }
        if (entity instanceof class_1676) {
            return 3;
        }
        return entity instanceof class_1309 && !(entity instanceof class_1531) ? 1 : 4;
    }
}

