/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.lwjgl.glfw.GLFW
 */
package net.millida.mod.hub;

import org.lwjgl.glfw.GLFW;

final class McefScancodes {
    private static final int SCANCODE_BYTE = 255;

    private McefScancodes() {
    }

    static int of(int glfwKey) {
        int scancode = GLFW.glfwGetKeyScancode((int)glfwKey);
        return scancode <= 0 ? 0 : scancode & 0xFF;
    }
}

