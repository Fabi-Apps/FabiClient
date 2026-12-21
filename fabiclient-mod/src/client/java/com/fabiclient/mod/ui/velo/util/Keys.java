/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

/**
 * Key codes, mouse buttons and raw input polling that work on every supported version.
 *
 * <p>Up to 26.2 the game used GLFW: keys are GLFW key codes (A = 65), mouse buttons are 0-based
 * (left 0, right 1). 26.3 replaced GLFW with SDL3: keys are SDL scancodes (A = 4), mouse buttons
 * are 1-based in SDL order (left 1, middle 2, right 3) and the modifier bits differ too. Never
 * write a raw number or a {@code GLFW.*} constant for a key or button - use these.
 *
 * <p>Velo's own settings stored GLFW codes before 26.3; {@link #fromStored} converts those
 * (see {@code ModuleStateStore} / {@code CommandKeybindStore}, which mark migrated files).
 */
public final class Keys {

	public static final int UNKNOWN = -1;
	public static final boolean SDL = false;
	public static final int ESCAPE = GLFW.GLFW_KEY_ESCAPE;
	public static final int ENTER = GLFW.GLFW_KEY_ENTER;
	public static final int KP_ENTER = GLFW.GLFW_KEY_KP_ENTER;
	public static final int LEFT_SHIFT = GLFW.GLFW_KEY_LEFT_SHIFT;
	public static final int RIGHT_SHIFT = GLFW.GLFW_KEY_RIGHT_SHIFT;
	public static final int LEFT_CONTROL = GLFW.GLFW_KEY_LEFT_CONTROL;
	public static final int RIGHT_CONTROL = GLFW.GLFW_KEY_RIGHT_CONTROL;
	public static final int SPACE = GLFW.GLFW_KEY_SPACE;
	public static final int BACKSPACE = GLFW.GLFW_KEY_BACKSPACE;
	public static final int DELETE = GLFW.GLFW_KEY_DELETE;
	public static final int TAB = GLFW.GLFW_KEY_TAB;
	public static final int UP = GLFW.GLFW_KEY_UP;
	public static final int DOWN = GLFW.GLFW_KEY_DOWN;
	public static final int LEFT = GLFW.GLFW_KEY_LEFT;
	public static final int LEFT_BRACKET = GLFW.GLFW_KEY_LEFT_BRACKET;
	public static final int RIGHT_BRACKET = GLFW.GLFW_KEY_RIGHT_BRACKET;
	public static final int RIGHT = GLFW.GLFW_KEY_RIGHT;
	public static final int F3 = GLFW.GLFW_KEY_F3;
	public static final int F10 = GLFW.GLFW_KEY_F10;
	public static final int F8 = GLFW.GLFW_KEY_F8;
	public static final int LEFT_ALT = GLFW.GLFW_KEY_LEFT_ALT;
	public static final int F4 = GLFW.GLFW_KEY_F4;
	public static final int F6 = GLFW.GLFW_KEY_F6;
	public static final int F7 = GLFW.GLFW_KEY_F7;
	public static final int F9 = GLFW.GLFW_KEY_F9;
	public static final int END = GLFW.GLFW_KEY_END;
	public static final int HOME = GLFW.GLFW_KEY_HOME;
	public static final int PAGE_UP = GLFW.GLFW_KEY_PAGE_UP;
	public static final int PAGE_DOWN = GLFW.GLFW_KEY_PAGE_DOWN;
	public static final int SLASH = GLFW.GLFW_KEY_SLASH;
	public static final int K = GLFW.GLFW_KEY_K;
	public static final int V = GLFW.GLFW_KEY_V;
	public static final int B = GLFW.GLFW_KEY_B;
	public static final int C = GLFW.GLFW_KEY_C;
	public static final int E = GLFW.GLFW_KEY_E;
	public static final int G = GLFW.GLFW_KEY_G;
	public static final int I = GLFW.GLFW_KEY_I;
	public static final int J = GLFW.GLFW_KEY_J;
	public static final int M = GLFW.GLFW_KEY_M;
	public static final int N = GLFW.GLFW_KEY_N;
	public static final int O = GLFW.GLFW_KEY_O;
	public static final int U = GLFW.GLFW_KEY_U;
	public static final int F = GLFW.GLFW_KEY_F;
	public static final int P = GLFW.GLFW_KEY_P;
	public static final int R = GLFW.GLFW_KEY_R;
	public static final int Y = GLFW.GLFW_KEY_Y;
	public static final int Z = GLFW.GLFW_KEY_Z;
	public static final int MOUSE_LEFT = GLFW.GLFW_MOUSE_BUTTON_LEFT;
	public static final int MOUSE_RIGHT = GLFW.GLFW_MOUSE_BUTTON_RIGHT;
	public static final int MOUSE_MIDDLE = GLFW.GLFW_MOUSE_BUTTON_MIDDLE;
	public static final int MOD_SHIFT = GLFW.GLFW_MOD_SHIFT;
	public static final int MOD_CONTROL = GLFW.GLFW_MOD_CONTROL;
	public static final int PRESS = GLFW.GLFW_PRESS;

	/** Pairs of {GLFW key code, SDL scancode} from Mojang's own 26.2 vs 26.3 InputConstants (matched by name). */
	private static final int[] LEGACY_GLFW = {32, 39, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 59, 61, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 96, 256, 257, 258, 259, 260, 261, 262, 263, 264, 265, 266, 267, 268, 269, 280, 281, 282, 283, 284, 290, 291, 292, 293, 294, 295, 296, 297, 298, 299, 300, 301, 302, 303, 304, 305, 306, 307, 308, 309, 310, 311, 312, 313, 320, 321, 322, 323, 324, 325, 326, 327, 328, 329, 330, 332, 334, 335, 336, 340, 341, 342, 343, 344, 345, 346, 347};
	private static final int[] LEGACY_SDL = {44, 52, 54, 45, 55, 56, 39, 30, 31, 32, 33, 34, 35, 36, 37, 38, 51, 46, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 47, 49, 48, 53, 41, 40, 43, 42, 73, 76, 79, 80, 81, 82, 75, 78, 74, 77, 57, 71, 83, 70, 72, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 98, 89, 90, 91, 92, 93, 94, 95, 96, 97, 220, 85, 87, 88, 103, 225, 224, 226, 227, 229, 228, 230, 231};

	private Keys() {
	}

	/** Key code of the letter key {@code c} (A-Z) on this version: ASCII before 26.3, SDL scancodes 4-29 after. */
	public static int letter(char c) {
		int index = Character.toUpperCase(c) - 'A';
		return SDL ? 4 + index : 'A' + index;
	}

	/** Key code of the number key {@code d} (0-9) on the main keyboard: ASCII before 26.3, SDL scancodes after (1-9 = 30-38, 0 = 39). */
	public static int digit(int d) {
		if (SDL) {
			return d == 0 ? 39 : 29 + d;
		}
		return '0' + d;
	}

	/** A key code Velo saved before 26.3 (GLFW) in this version's codes; unchanged before 26.3, -1 (unbound) becomes {@link #UNKNOWN}. */
	public static int fromStored(int glfwCode) {
		if (glfwCode < 0) {
			return UNKNOWN;
		}
		if (!SDL) {
			return glfwCode;
		}
		int i = java.util.Arrays.binarySearch(LEGACY_GLFW, glfwCode);
		return i >= 0 ? LEGACY_SDL[i] : UNKNOWN;
	}

	/** This version's key code as a GLFW code (26.3: SDL scancode looked up; before: unchanged) - -1 when it has none. */
	public static int toGlfw(int code) {
		if (!SDL) {
			return code;
		}
		for (int i = 0; i < LEGACY_SDL.length; i++) {
			if (LEGACY_SDL[i] == code) {
				return LEGACY_GLFW[i];
			}
		}
		return -1;
	}

	/** "glfw" or "sdl" - the kind of key code this version uses (stored next to saved bindings). */
	public static String format() {
		return SDL ? "sdl" : "glfw";
	}

	/** A key code saved in {@code storedFormat} ("glfw"/"sdl") as this version's code; -1 when the key doesn't exist here. */
	public static int convert(String storedFormat, int code) {
		if (code < 0) {
			return UNKNOWN; // unbound, whichever version saved it
		}
		if (format().equals(storedFormat)) {
			return code;
		}
		if (SDL) {
			return fromStored(code);
		}
		for (int i = 0; i < LEGACY_SDL.length; i++) {
			if (LEGACY_SDL[i] == code) {
				return LEGACY_GLFW[i];
			}
		}
		return UNKNOWN;
	}

	public static boolean isKeyDown(int key) {
		if (key < 0) {
			return false;
		}
		return GLFW.glfwGetKey(Minecraft.getInstance().getWindow().handle(), key) == GLFW.GLFW_PRESS;
	}

	/** Live state of a mouse button ({@link #MOUSE_LEFT} etc.) - also safe from a background thread. */
	public static boolean isMouseDown(int button) {
		return GLFW.glfwGetMouseButton(Minecraft.getInstance().getWindow().handle(), button) == GLFW.GLFW_PRESS;
	}

	/** Processes pending window/input events now (what the render loop does once per frame). Main thread only. */
	public static void pollEvents() {
		GLFW.glfwPollEvents();
	}

	/**
	 * 0 = off, 1 = on, -1 = adaptive. A no-op from 26.3 (SDL + the new renderer pick the present mode from the VSync
	 * option), and on 26.2's Vulkan backend: there's no OpenGL context to set it on (GLFW logged a GL error every
	 * start), and the present mode follows the VSync option there too.
	 */
	public static void setSwapInterval(int interval) {
		if (GLFW.glfwGetCurrentContext() != 0L) {
			GLFW.glfwSwapInterval(interval);
		}
	}
}
