/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.Locale;
import net.millida.core.i18n.Lang;

public final class KeyBinding {
    public static final String GLFW = "glfw";
    public static final String LWJGL = "lwjgl";
    private static final int[][] GLFW_TO_LWJGL = new int[][]{{340, 42}, {341, 29}, {342, 56}, {344, 54}, {345, 157}, {346, 184}, {71, 34}};

    private KeyBinding() {
    }

    public static String of(String space, int code) {
        return space + ":" + code;
    }

    public static String in(String value, String space) {
        if (!KeyBinding.valid(value) || KeyBinding.space(value).equals(space)) {
            return value;
        }
        if (GLFW.equals(KeyBinding.space(value)) && LWJGL.equals(space)) {
            for (int[] pair : GLFW_TO_LWJGL) {
                if (pair[0] != KeyBinding.code(value)) continue;
                return KeyBinding.of(LWJGL, pair[1]);
            }
        }
        return value;
    }

    public static boolean valid(String value) {
        return KeyBinding.code(value) > 0 && (value.startsWith("glfw:") || value.startsWith("lwjgl:"));
    }

    public static String space(String value) {
        int colon = value == null ? -1 : value.indexOf(58);
        return colon < 0 ? "" : value.substring(0, colon);
    }

    public static int code(String value) {
        int colon;
        int n = colon = value == null ? -1 : value.indexOf(58);
        if (colon < 0) {
            return -1;
        }
        try {
            return Integer.parseInt(value.substring(colon + 1));
        }
        catch (NumberFormatException notNumber) {
            return -1;
        }
    }

    public static String glfwName(int code) {
        if (code >= 65 && code <= 90 || code >= 48 && code <= 57) {
            return String.valueOf((char)code);
        }
        if (code >= 290 && code <= 314) {
            return "F" + (code - 289);
        }
        if (code >= 320 && code <= 329) {
            return "Num " + (code - 320);
        }
        switch (code) {
            case 32: {
                return Lang.tr("key.space");
            }
            case 258: {
                return "Tab";
            }
            case 280: {
                return "Caps Lock";
            }
            case 340: {
                return Lang.tr("key.left_shift");
            }
            case 341: {
                return Lang.tr("key.left_ctrl");
            }
            case 342: {
                return Lang.tr("key.left_alt");
            }
            case 344: {
                return Lang.tr("key.right_shift");
            }
            case 345: {
                return Lang.tr("key.right_ctrl");
            }
            case 346: {
                return Lang.tr("key.right_alt");
            }
            case 260: {
                return "Insert";
            }
            case 261: {
                return "Delete";
            }
            case 268: {
                return "Home";
            }
            case 269: {
                return "End";
            }
            case 266: {
                return "Page Up";
            }
            case 267: {
                return "Page Down";
            }
            case 96: {
                return "`";
            }
            case 45: {
                return "-";
            }
            case 61: {
                return "=";
            }
            case 91: {
                return "[";
            }
            case 93: {
                return "]";
            }
            case 59: {
                return ";";
            }
            case 39: {
                return "'";
            }
            case 44: {
                return ",";
            }
            case 46: {
                return ".";
            }
            case 47: {
                return "/";
            }
            case 92: {
                return "\\";
            }
        }
        return String.format(Locale.ROOT, "#%d", code);
    }
}

