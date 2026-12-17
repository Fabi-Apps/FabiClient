/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.joml.Matrix4f
 *  org.joml.Matrix4fc
 *  org.joml.Vector4f
 */
package net.millida.mod.fg;

import net.millida.mod.fg.FgConfig;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;

public final class HandMotion {
    public static final float TAN_HALF_FOV = (float)Math.tan(Math.toRadians(35.0));
    public static final float HAND_DISTANCE = 0.75f;
    private static final float MAX_SHIFT_NDC = 0.4f;
    private static final Matrix4f current = new Matrix4f();
    private static final Matrix4f previous = new Matrix4f();
    private static final Matrix4f delta = new Matrix4f();
    private static final Vector4f probe = new Vector4f();
    private static boolean capturedThisFrame;
    private static boolean havePrevious;
    private static float lastShift;

    private HandMotion() {
    }

    public static void capture(Matrix4f pose) {
        if (!capturedThisFrame) {
            current.set((Matrix4fc)pose);
            capturedThisFrame = true;
        }
    }

    public static void capture(Matrix4fc modelView, Matrix4f pose) {
        if (!capturedThisFrame) {
            modelView.mul((Matrix4fc)pose, current);
            capturedThisFrame = true;
        }
    }

    public static void endFrame() {
        if (capturedThisFrame) {
            previous.set((Matrix4fc)current);
        }
        havePrevious = capturedThisFrame;
        capturedThisFrame = false;
    }

    public static boolean delta(Matrix4f out, float aspect) {
        if (FgConfig.get().isFrameGenSmoothHand() && capturedThisFrame && havePrevious) {
            current.invert(delta);
            previous.mul((Matrix4fc)delta, delta);
            float f = lastShift = Float.isFinite(delta.m00()) ? HandMotion.shiftAtCentre(aspect) : Float.NaN;
            if (Float.isFinite(delta.m00()) && !(lastShift > 0.4f)) {
                out.set((Matrix4fc)delta);
                return true;
            }
            return false;
        }
        return false;
    }

    public static float lastShiftNdc() {
        return Float.isFinite(lastShift) ? lastShift : 0.0f;
    }

    private static float shiftAtCentre(float aspect) {
        probe.set(0.0f, 0.0f, -0.75f, 1.0f);
        delta.transform(probe);
        float w = Math.max(-HandMotion.probe.z, 0.001f);
        float x = HandMotion.probe.x / (w * TAN_HALF_FOV * aspect);
        float y = HandMotion.probe.y / (w * TAN_HALF_FOV);
        return (float)Math.sqrt(x * x + y * y);
    }
}

