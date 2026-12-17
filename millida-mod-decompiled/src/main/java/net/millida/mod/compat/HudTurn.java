/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_4587
 *  net.minecraft.class_7833
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Quaternionfc
 */
package net.millida.mod.compat;

import net.minecraft.class_4587;
import net.minecraft.class_7833;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionfc;

public final class HudTurn {
    private HudTurn() {
    }

    public static void x(class_4587 pose, float degrees) {
        if (degrees != 0.0f) {
            pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)class_7833.field_40714.rotationDegrees(degrees)));
        }
    }

    public static void y(class_4587 pose, float degrees) {
        if (degrees != 0.0f) {
            pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)class_7833.field_40716.rotationDegrees(degrees)));
        }
    }

    public static void z(class_4587 pose, float degrees) {
        if (degrees != 0.0f) {
            pose.method_34425((Matrix4fc)new Matrix4f().rotation((Quaternionfc)class_7833.field_40718.rotationDegrees(degrees)));
        }
    }
}

