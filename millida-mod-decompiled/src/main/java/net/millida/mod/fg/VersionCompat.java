/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_2561
 *  net.minecraft.class_276
 *  net.minecraft.class_310
 *  net.minecraft.class_313
 *  net.minecraft.class_319
 *  net.minecraft.class_746
 *  org.lwjgl.glfw.GLFW
 */
package net.millida.mod.fg;

import net.millida.mod.fg.ApiCompat;
import net.millida.mod.mixin.FgMinecraftAccessor;
import net.minecraft.class_1041;
import net.minecraft.class_2561;
import net.minecraft.class_276;
import net.minecraft.class_310;
import net.minecraft.class_313;
import net.minecraft.class_319;
import net.minecraft.class_746;
import org.lwjgl.glfw.GLFW;

public final class VersionCompat {
    private VersionCompat() {
    }

    public static boolean upscalingSupported() {
        return true;
    }

    public static boolean isReversedDepth() {
        return false;
    }

    public static boolean isZeroToOneDepth() {
        return false;
    }

    public static boolean isShaderModLoaded() {
        try {
            Class.forName("net.irisshaders.iris.api.v0.IrisApi", false, VersionCompat.class.getClassLoader());
            return true;
        }
        catch (ClassNotFoundException | LinkageError var1) {
            return false;
        }
    }

    public static void sendText(class_746 player, String text) {
        VersionCompat.sendChat(player, (class_2561)class_2561.method_43470((String)text));
    }

    public static void sendChat(class_746 player, class_2561 message) {
        ApiCompat.sendChat(player, message);
    }

    public static float partialTick(class_310 mc) {
        return mc.method_61966().method_60637(false);
    }

    public static class_276 mainTarget(class_310 mc) {
        return mc.method_1522();
    }

    public static boolean isScreenOpen(class_310 mc) {
        return mc.field_1755 != null;
    }

    public static void setMainTarget(class_310 mc, class_276 target) {
        ((FgMinecraftAccessor)mc).millida$fgSetMainRenderTarget(target);
    }

    public static void syncSkyRenderTarget(class_310 mc) {
    }

    public static void blitToScreen(class_276 frame) {
        frame.method_1237();
    }

    public static boolean canPresentMidFrame() {
        return class_310.method_1551() != null;
    }

    public static void swapBuffers(class_310 mc) {
        GLFW.glfwSwapBuffers((long)GLFW.glfwGetCurrentContext());
    }

    public static int[] primaryDisplayMode() {
        class_319 mode;
        class_310 mc = class_310.method_1551();
        class_1041 window = mc == null ? null : mc.method_22683();
        class_313 monitor = window == null ? null : window.method_20831();
        class_319 class_3192 = mode = monitor == null ? null : monitor.method_1617();
        if (mode == null) {
            return null;
        }
        int refresh = window.method_22092() > 0 ? window.method_22092() : mode.method_1671();
        return new int[]{mode.method_1668(), mode.method_1669(), refresh};
    }

    public static boolean isFullscreenInBackground(class_310 mc) {
        return mc != null && mc.method_22683() != null && mc.method_22683().method_4498() && (!mc.method_1569() || mc.method_22683().method_61946());
    }
}

