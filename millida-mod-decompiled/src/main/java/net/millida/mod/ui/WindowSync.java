/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1041
 *  net.minecraft.class_310
 *  org.lwjgl.glfw.GLFW
 *  org.slf4j.LoggerFactory
 */
package net.millida.mod.ui;

import net.minecraft.class_1041;
import net.minecraft.class_310;
import org.lwjgl.glfw.GLFW;
import org.slf4j.LoggerFactory;

final class WindowSync {
    private static boolean logged;

    private WindowSync() {
    }

    static boolean check(class_310 client) {
        boolean gui;
        if (System.getProperty("fabric.client.gametest") != null) {
            return false;
        }
        long handle = GLFW.glfwGetCurrentContext();
        if (handle == 0L) {
            return false;
        }
        int[] fw = new int[1];
        int[] fh = new int[1];
        GLFW.glfwGetFramebufferSize((long)handle, (int[])fw, (int[])fh);
        class_1041 window = client.method_22683();
        if (fw[0] <= 0 || fh[0] <= 0) {
            return false;
        }
        int scale = Math.max(1, window.method_4495());
        boolean framebuffer = fw[0] != window.method_4489() || fh[0] != window.method_4506();
        boolean bl = gui = Math.abs(window.method_4486() * scale - fw[0]) >= scale || Math.abs(window.method_4502() * scale - fh[0]) >= scale;
        if (!framebuffer && !gui) {
            return false;
        }
        if (!logged) {
            logged = true;
            LoggerFactory.getLogger((String)"millida/menu").warn("Window out of step: GLFW framebuffer {}x{}, game {}x{}, GUI {}x{} at scale {}; laying out again", new Object[]{fw[0], fh[0], window.method_4489(), window.method_4506(), window.method_4486(), window.method_4502(), scale});
        }
        if (framebuffer) {
            window.method_35642(fw[0]);
            window.method_35643(fh[0]);
        }
        client.method_15993();
        return true;
    }

    static int ratio(class_310 client) {
        long handle = GLFW.glfwGetCurrentContext();
        if (handle != 0L && System.getProperty("fabric.client.gametest") == null) {
            int[] fw = new int[1];
            int[] fh = new int[1];
            int[] ww = new int[1];
            int[] wh = new int[1];
            GLFW.glfwGetFramebufferSize((long)handle, (int[])fw, (int[])fh);
            GLFW.glfwGetWindowSize((long)handle, (int[])ww, (int[])wh);
            if (fw[0] > 0 && ww[0] > 0) {
                return Math.max(1, Math.min(3, Math.round((float)fw[0] / (float)ww[0])));
            }
        }
        int fb = client.method_22683().method_4489();
        int screen = client.method_22683().method_4480();
        return Math.max(1, Math.min(2, Math.round((float)fb / (float)Math.max(1, screen))));
    }
}

