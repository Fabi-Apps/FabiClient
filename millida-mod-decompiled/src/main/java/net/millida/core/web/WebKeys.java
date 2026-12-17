/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

public final class WebKeys {
    private static final int KEY_0 = 48;
    private static final int KEY_9 = 57;
    private static final int KEY_A = 65;
    private static final int KEY_Z = 90;
    private static final int KEY_APOSTROPHE = 39;
    private static final int KEY_BACKSLASH = 92;
    private static final int KEY_BACKSPACE = 259;
    private static final int KEY_CAPS_LOCK = 280;
    private static final int KEY_COMMA = 44;
    private static final int KEY_DELETE = 261;
    private static final int KEY_DOWN = 264;
    private static final int KEY_END = 269;
    private static final int KEY_ENTER = 257;
    private static final int KEY_EQUAL = 61;
    private static final int KEY_ESCAPE = 256;
    private static final int KEY_F1 = 290;
    private static final int KEY_F12 = 301;
    private static final int KEY_GRAVE_ACCENT = 96;
    private static final int KEY_HOME = 268;
    private static final int KEY_INSERT = 260;
    private static final int KEY_KP_0 = 320;
    private static final int KEY_KP_9 = 329;
    private static final int KEY_KP_ADD = 334;
    private static final int KEY_KP_DECIMAL = 330;
    private static final int KEY_KP_DIVIDE = 331;
    private static final int KEY_KP_ENTER = 335;
    private static final int KEY_KP_EQUAL = 336;
    private static final int KEY_KP_MULTIPLY = 332;
    private static final int KEY_KP_SUBTRACT = 333;
    private static final int KEY_LAST = 348;
    private static final int KEY_LEFT = 263;
    private static final int KEY_LEFT_ALT = 342;
    private static final int KEY_LEFT_BRACKET = 91;
    private static final int KEY_LEFT_CONTROL = 341;
    private static final int KEY_LEFT_SHIFT = 340;
    private static final int KEY_LEFT_SUPER = 343;
    private static final int KEY_MINUS = 45;
    private static final int KEY_NUM_LOCK = 282;
    private static final int KEY_PAGE_DOWN = 267;
    private static final int KEY_PAGE_UP = 266;
    private static final int KEY_PAUSE = 284;
    private static final int KEY_PERIOD = 46;
    private static final int KEY_PRINT_SCREEN = 283;
    private static final int KEY_RIGHT = 262;
    private static final int KEY_RIGHT_ALT = 346;
    private static final int KEY_RIGHT_BRACKET = 93;
    private static final int KEY_RIGHT_CONTROL = 345;
    private static final int KEY_RIGHT_SHIFT = 344;
    private static final int KEY_RIGHT_SUPER = 347;
    private static final int KEY_SCROLL_LOCK = 281;
    private static final int KEY_SEMICOLON = 59;
    private static final int KEY_SLASH = 47;
    private static final int KEY_SPACE = 32;
    private static final int KEY_TAB = 258;
    private static final int KEY_UP = 265;
    private static final char ESCAPE_CHAR = '\u001b';
    private static final char DELETE_CHAR = '\u007f';
    private static final int[] PAD_NAVIGATION = new int[]{155, 35, 40, 34, 37, 12, 39, 36, 38, 33, 127};
    private static final int[] PC_SCANCODES = new int[]{65, 30, 66, 48, 67, 46, 68, 32, 69, 18, 70, 33, 71, 34, 72, 35, 73, 23, 74, 36, 75, 37, 76, 38, 77, 50, 78, 49, 79, 24, 80, 25, 81, 16, 82, 19, 83, 31, 84, 20, 85, 22, 86, 47, 87, 17, 88, 45, 89, 21, 90, 44, 48, 11, 49, 2, 50, 3, 51, 4, 52, 5, 53, 6, 54, 7, 55, 8, 56, 9, 57, 10, 32, 57, 39, 40, 44, 51, 45, 12, 46, 52, 47, 53, 59, 39, 61, 13, 91, 26, 92, 43, 93, 27, 96, 41, 256, 1, 257, 28, 258, 15, 259, 14, 260, 82, 261, 83, 262, 77, 263, 75, 264, 80, 265, 72, 266, 73, 267, 81, 268, 71, 269, 79, 280, 58, 281, 70, 282, 69, 290, 59, 291, 60, 292, 61, 293, 62, 294, 63, 295, 64, 296, 65, 297, 66, 298, 67, 299, 68, 300, 87, 301, 88, 320, 82, 321, 79, 322, 80, 323, 81, 324, 75, 325, 76, 326, 77, 327, 71, 328, 72, 329, 73, 330, 83, 331, 53, 332, 55, 333, 74, 334, 78, 335, 28, 340, 42, 341, 29, 342, 56, 343, 91, 344, 54, 345, 29, 346, 56, 347, 92};

    private WebKeys() {
    }

    public static boolean padDigit(int key) {
        return key >= 320 && key <= 330;
    }

    public static boolean padCharacter(char character) {
        return character >= '0' && character <= '9' || character == '.' || character == ',';
    }

    public static int awtCode(int key, boolean character) {
        return WebKeys.padDigit(key) && !character ? PAD_NAVIGATION[key - 320] : WebKeys.awtCode(key);
    }

    public static int pcScancode(int key) {
        for (int i = 0; i < PC_SCANCODES.length; i += 2) {
            if (PC_SCANCODES[i] != key) continue;
            return PC_SCANCODES[i + 1];
        }
        return 0;
    }

    public static boolean known(int key) {
        return key >= 32 && key <= 348;
    }

    public static boolean enter(int key) {
        return key == 257 || key == 335;
    }

    public static char character(int key) {
        if (key >= 65 && key <= 90 || key >= 48 && key <= 57 || key == 32) {
            return (char)key;
        }
        switch (key) {
            case 259: {
                return '\b';
            }
            case 257: 
            case 335: {
                return '\n';
            }
            case 258: {
                return '\t';
            }
            case 256: {
                return '\u001b';
            }
            case 261: {
                return '\u007f';
            }
        }
        return '\uffff';
    }

    public static int awtCode(int key) {
        if (key >= 65 && key <= 90 || key >= 48 && key <= 57) {
            return key;
        }
        if (key >= 290 && key <= 301) {
            return 112 + key - 290;
        }
        if (key >= 320 && key <= 329) {
            return 96 + key - 320;
        }
        switch (key) {
            case 32: {
                return 32;
            }
            case 39: {
                return 222;
            }
            case 44: {
                return 44;
            }
            case 45: {
                return 45;
            }
            case 46: {
                return 46;
            }
            case 47: {
                return 47;
            }
            case 59: {
                return 59;
            }
            case 61: 
            case 336: {
                return 61;
            }
            case 91: {
                return 91;
            }
            case 93: {
                return 93;
            }
            case 92: {
                return 92;
            }
            case 96: {
                return 192;
            }
            case 256: {
                return 27;
            }
            case 257: 
            case 335: {
                return 10;
            }
            case 258: {
                return 9;
            }
            case 259: {
                return 8;
            }
            case 260: {
                return 155;
            }
            case 261: {
                return 127;
            }
            case 262: {
                return 39;
            }
            case 263: {
                return 37;
            }
            case 264: {
                return 40;
            }
            case 265: {
                return 38;
            }
            case 266: {
                return 33;
            }
            case 267: {
                return 34;
            }
            case 268: {
                return 36;
            }
            case 269: {
                return 35;
            }
            case 280: {
                return 20;
            }
            case 281: {
                return 145;
            }
            case 282: {
                return 144;
            }
            case 283: {
                return 154;
            }
            case 284: {
                return 19;
            }
            case 340: 
            case 344: {
                return 16;
            }
            case 341: 
            case 345: {
                return 17;
            }
            case 342: 
            case 346: {
                return 18;
            }
            case 343: 
            case 347: {
                return 157;
            }
            case 330: {
                return 110;
            }
            case 331: {
                return 111;
            }
            case 332: {
                return 106;
            }
            case 333: {
                return 109;
            }
            case 334: {
                return 107;
            }
        }
        return 0;
    }
}

