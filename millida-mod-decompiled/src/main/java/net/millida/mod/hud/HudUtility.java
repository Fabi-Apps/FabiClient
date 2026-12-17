/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  net.minecraft.class_634
 *  org.lwjgl.PointerBuffer
 *  org.lwjgl.glfw.GLFW
 *  org.lwjgl.glfw.GLFWVidMode
 */
package net.millida.mod.hud;

import net.millida.core.hud.play.Borderless;
import net.minecraft.class_1041;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;

public final class HudUtility {
    static final boolean SAY = true;
    static final boolean FRAME = true;
    private static int[] windowed;
    private static boolean maximized;

    private HudUtility() {
    }

    static void say(class_310 client, String line) {
        class_634 connection = client.method_1562();
        if (connection == null) {
            return;
        }
        if (line.startsWith("/")) {
            connection.method_45730(line.substring(1));
        } else {
            connection.method_45729(line);
        }
    }

    static void frame(class_310 client) {
        class_1041 window = client.method_22683();
        long handle = window.method_4490();
        Borderless.Step step = Borderless.client().step(Borderless.wanted(), window.method_4498(), GLFW.glfwGetWindowMonitor((long)handle) != 0L);
        if (step.covers && !HudUtility.cover(handle)) {
            Borderless.client().coverFailed();
        }
        if (step.uncovers) {
            HudUtility.uncover(handle);
        }
        if (step.toggles) {
            window.method_4500();
        }
    }

    private static boolean cover(long handle) {
        boolean wasMaximized;
        boolean bl = wasMaximized = GLFW.glfwGetWindowAttrib((long)handle, (int)131080) == 1;
        if (wasMaximized) {
            GLFW.glfwRestoreWindow((long)handle);
        }
        int[] x = new int[1];
        int[] y = new int[1];
        int[] width = new int[1];
        int[] height = new int[1];
        GLFW.glfwGetWindowPos((long)handle, (int[])x, (int[])y);
        GLFW.glfwGetWindowSize((long)handle, (int[])width, (int[])height);
        int[] place = new int[]{x[0], y[0], width[0], height[0]};
        int[] screen = Borderless.cover(place, HudUtility.monitors());
        if (screen == null) {
            if (wasMaximized) {
                GLFW.glfwMaximizeWindow((long)handle);
            }
            return false;
        }
        windowed = place;
        maximized = wasMaximized;
        GLFW.glfwSetWindowAttrib((long)handle, (int)131077, (int)0);
        GLFW.glfwSetWindowPos((long)handle, (int)screen[0], (int)screen[1]);
        GLFW.glfwSetWindowSize((long)handle, (int)screen[2], (int)screen[3]);
        return true;
    }

    private static void uncover(long handle) {
        GLFW.glfwSetWindowAttrib((long)handle, (int)131077, (int)1);
        if (windowed != null) {
            GLFW.glfwSetWindowPos((long)handle, (int)windowed[0], (int)windowed[1]);
            GLFW.glfwSetWindowSize((long)handle, (int)windowed[2], (int)windowed[3]);
            if (maximized) {
                GLFW.glfwMaximizeWindow((long)handle);
            }
        }
        windowed = null;
        maximized = false;
    }

    private static int[][] monitors() {
        PointerBuffer list = GLFW.glfwGetMonitors();
        int count = list == null ? 0 : list.remaining();
        int[][] screens = new int[count][];
        int[] left = new int[1];
        int[] top = new int[1];
        for (int i = 0; i < count; ++i) {
            long monitor = list.get(list.position() + i);
            GLFWVidMode mode = GLFW.glfwGetVideoMode((long)monitor);
            GLFW.glfwGetMonitorPos((long)monitor, (int[])left, (int[])top);
            screens[i] = new int[]{left[0], top[0], mode == null ? 0 : mode.width(), mode == null ? 0 : mode.height()};
        }
        return screens;
    }
}

