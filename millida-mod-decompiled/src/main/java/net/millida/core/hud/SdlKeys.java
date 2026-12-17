/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

public final class SdlKeys {
    private static volatile Boolean forced;
    private static volatile Boolean detected;
    private static final int[] PAIRS;

    private SdlKeys() {
    }

    public static void use(boolean sdl) {
        forced = sdl;
    }

    public static boolean active() {
        Boolean f = forced;
        if (f != null) {
            return f;
        }
        Boolean d = detected;
        if (d == null) {
            boolean found;
            try {
                Class.forName("org.lwjgl.sdl.SDLKeyboard", false, SdlKeys.class.getClassLoader());
                found = true;
            }
            catch (Throwable missing) {
                found = false;
            }
            detected = d = Boolean.valueOf(found);
        }
        return d;
    }

    public static int fromGame(int code) {
        return SdlKeys.active() ? SdlKeys.toGlfw(code) : code;
    }

    public static int toGame(int code) {
        return SdlKeys.active() ? SdlKeys.toSdl(code) : code;
    }

    static int toGlfw(int sdl) {
        if (sdl >= 4 && sdl <= 29) {
            return 65 + (sdl - 4);
        }
        if (sdl >= 30 && sdl <= 38) {
            return 49 + (sdl - 30);
        }
        if (sdl == 39) {
            return 48;
        }
        if (sdl >= 58 && sdl <= 69) {
            return 290 + (sdl - 58);
        }
        if (sdl >= 104 && sdl <= 115) {
            return 302 + (sdl - 104);
        }
        if (sdl >= 89 && sdl <= 97) {
            return 321 + (sdl - 89);
        }
        for (int i = 0; i < PAIRS.length; i += 2) {
            if (PAIRS[i] != sdl) continue;
            return PAIRS[i + 1];
        }
        return sdl;
    }

    static int toSdl(int glfw) {
        if (glfw >= 65 && glfw <= 90) {
            return 4 + (glfw - 65);
        }
        if (glfw >= 49 && glfw <= 57) {
            return 30 + (glfw - 49);
        }
        if (glfw == 48) {
            return 39;
        }
        if (glfw >= 290 && glfw <= 301) {
            return 58 + (glfw - 290);
        }
        if (glfw >= 302 && glfw <= 313) {
            return 104 + (glfw - 302);
        }
        if (glfw >= 321 && glfw <= 329) {
            return 89 + (glfw - 321);
        }
        for (int i = 1; i < PAIRS.length; i += 2) {
            if (PAIRS[i] != glfw) continue;
            return PAIRS[i - 1];
        }
        return glfw;
    }

    static {
        PAIRS = new int[]{40, 257, 41, 256, 42, 259, 43, 258, 44, 32, 45, 45, 46, 61, 47, 91, 48, 93, 49, 92, 51, 59, 52, 39, 53, 96, 54, 44, 55, 46, 56, 47, 57, 280, 70, 283, 71, 281, 72, 284, 73, 260, 74, 268, 75, 266, 76, 261, 77, 269, 78, 267, 79, 262, 80, 263, 81, 264, 82, 265, 83, 282, 84, 331, 85, 332, 86, 333, 87, 334, 88, 335, 98, 320, 99, 330, 224, 341, 225, 340, 226, 342, 227, 343, 228, 345, 229, 344, 230, 346, 231, 347};
    }
}

