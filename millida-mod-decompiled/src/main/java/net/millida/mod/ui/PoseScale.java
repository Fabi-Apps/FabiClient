/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_332
 *  net.minecraft.class_4587
 *  org.joml.Matrix3x2fStack
 *  org.joml.Matrix4f
 */
package net.millida.mod.ui;

import net.minecraft.class_332;
import net.minecraft.class_4587;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix4f;

public final class PoseScale {
    private PoseScale() {
    }

    public static void push(class_332 graphics) {
        Object stack = graphics.method_51448();
        if (stack instanceof Matrix3x2fStack) {
            Matrix3x2fStack matrix = (Matrix3x2fStack)stack;
            matrix.pushMatrix();
        } else if (stack instanceof class_4587) {
            class_4587 pose = (class_4587)stack;
            pose.method_22903();
        }
    }

    public static void pop(class_332 graphics) {
        Object stack = graphics.method_51448();
        if (stack instanceof Matrix3x2fStack) {
            Matrix3x2fStack matrix = (Matrix3x2fStack)stack;
            matrix.popMatrix();
        } else if (stack instanceof class_4587) {
            class_4587 pose = (class_4587)stack;
            pose.method_22909();
        }
    }

    public static void scale(class_332 graphics, float factor) {
        Object stack = graphics.method_51448();
        if (stack instanceof Matrix3x2fStack) {
            Matrix3x2fStack matrix = (Matrix3x2fStack)stack;
            matrix.scale(factor, factor);
        } else if (stack instanceof class_4587) {
            class_4587 pose = (class_4587)stack;
            pose.method_22905(factor, factor, 1.0f);
        }
    }

    public static void lift(class_332 graphics, float depth) {
        Object stack = graphics.method_51448();
        if (stack instanceof class_4587) {
            class_4587 pose = (class_4587)stack;
            pose.method_46416(0.0f, 0.0f, depth);
        }
    }

    public static void translate(class_332 graphics, float x, float y) {
        Object stack = graphics.method_51448();
        if (stack instanceof Matrix3x2fStack) {
            Matrix3x2fStack matrix = (Matrix3x2fStack)stack;
            matrix.translate(x, y);
        } else if (stack instanceof class_4587) {
            class_4587 pose = (class_4587)stack;
            pose.method_46416(x, y, 0.0f);
        }
    }

    public static int[] screen(class_332 graphics, float left, float top, float right, float bottom) {
        float moveY;
        float moveX;
        float scaleY;
        float scaleX;
        Object stack = graphics.method_51448();
        if (stack instanceof Matrix3x2fStack) {
            Matrix3x2fStack matrix = (Matrix3x2fStack)stack;
            scaleX = matrix.m00();
            scaleY = matrix.m11();
            moveX = matrix.m20();
            moveY = matrix.m21();
        } else if (stack instanceof class_4587) {
            class_4587 pose = (class_4587)stack;
            Matrix4f matrix = pose.method_23760().method_23761();
            scaleX = matrix.m00();
            scaleY = matrix.m11();
            moveX = matrix.m30();
            moveY = matrix.m31();
        } else {
            return null;
        }
        return new int[]{Math.round(moveX + left * scaleX), Math.round(moveY + top * scaleY), Math.round(moveX + right * scaleX), Math.round(moveY + bottom * scaleY)};
    }

    public static void flatten(class_332 graphics) {
        Object stack = graphics.method_51448();
        if (stack instanceof Matrix3x2fStack) {
            Matrix3x2fStack matrix = (Matrix3x2fStack)stack;
            matrix.identity();
        } else if (stack instanceof class_4587) {
            class_4587 pose = (class_4587)stack;
            Matrix4f matrix = pose.method_23760().method_23761();
            matrix.translation(0.0f, 0.0f, matrix.m32());
            pose.method_23760().method_23762().identity();
        }
    }
}

