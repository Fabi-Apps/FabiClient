/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.view.HubApps;
import net.millida.core.hud.view.HubView;
import net.millida.core.i18n.Lang;
import net.millida.core.platform.Links;

public final class Hub {
    public static final String OPTION_KEY = "key";
    public static final String OPTION_MODIFIER = "modifier";
    public static final String OPTION_DIM = "dim";
    public static final String OPTION_PIN_OPACITY = "pin_opacity";
    public static final String OPTION_WHEEL = "wheel";
    public static final String DEFAULT_KEY = KeyBinding.of("glfw", 258);
    public static final String SHIFT = "shift";
    public static final String CTRL = "ctrl";
    public static final String ALT = "alt";
    public static final String NONE = "none";
    static final int[] SHIFT_GLFW = new int[]{340, 344};
    static final int[] CTRL_GLFW = new int[]{341, 345};
    static final int[] ALT_GLFW = new int[]{342, 346};
    static final int[] SHIFT_LWJGL = new int[]{42, 54};
    static final int[] CTRL_LWJGL = new int[]{29, 157};
    static final int[] ALT_LWJGL = new int[]{56, 184};
    private static volatile Runnable opener;
    private static volatile Consumer<File> files;
    private static volatile Consumer<String> links;
    private static volatile boolean shown;
    private static volatile boolean keyLatched;
    private static volatile long sessionStart;
    private static volatile boolean inWorld;
    private static HubView view;
    private static volatile boolean milliOnly;

    private Hub() {
    }

    public static void opener(Runnable value) {
        opener = value;
    }

    public static boolean available() {
        return opener != null;
    }

    public static void files(Consumer<File> value) {
        files = value;
    }

    public static void links(Consumer<String> value) {
        links = value;
    }

    static void openLink(String url) {
        if (!Links.allowed(url)) {
            return;
        }
        Consumer<String> open = links;
        if (open != null) {
            open.accept(url);
        } else {
            Links.open(url);
        }
    }

    static boolean openFile(File file) {
        Consumer<File> open = files;
        if (open == null || file == null) {
            return false;
        }
        open.accept(file);
        return true;
    }

    public static synchronized HubView view() {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return null;
        }
        if (view == null || view.hud() != hud) {
            view = new HubView(hud, HubApps.defaults());
        }
        return view;
    }

    public static void keyDown() {
        if (keyLatched) {
            return;
        }
        keyLatched = true;
        Hub.toggle();
    }

    public static void keyUp() {
        keyLatched = false;
    }

    public static void toggle() {
        if (shown) {
            HubView current = Hub.view();
            if (current != null) {
                current.close();
            }
            return;
        }
        Runnable open = opener;
        if (open != null && HudHooks.started() && HudHooks.active("control_hub")) {
            open.run();
        }
    }

    static void shown(boolean value) {
        shown = value;
        if (!value) {
            milliOnly = false;
        }
    }

    public static void openMilli() {
        Runnable open = opener;
        if (shown || open == null || !HudHooks.started() || !HudHooks.active("milli")) {
            return;
        }
        milliOnly = true;
        open.run();
        if (!shown) {
            milliOnly = false;
        }
    }

    static boolean milliOnly() {
        return milliOnly;
    }

    public static boolean shown() {
        return shown;
    }

    public static void drawHud(HudCanvas canvas, int width, int height, long now) {
        if (shown) {
            return;
        }
        HubView current = Hub.view();
        if (current != null) {
            current.drawPinned(canvas, width, height, now);
        }
    }

    public static void session(boolean nowInWorld, long now) {
        if (nowInWorld && !inWorld) {
            sessionStart = now;
        }
        inWorld = nowInWorld;
    }

    static long sessionStart(long now) {
        long start = sessionStart;
        return start == 0L ? now : start;
    }

    public static boolean wheelOnMiddle() {
        return HudHooks.active("control_hub") && HudHooks.bool("control_hub", OPTION_WHEEL);
    }

    static ModuleState state() {
        return HudHooks.state("control_hub");
    }

    static String binding() {
        ModuleState state = Hub.state();
        String stored = state == null ? DEFAULT_KEY : state.text(OPTION_KEY);
        return KeyBinding.valid(stored) ? stored : DEFAULT_KEY;
    }

    static String modifier() {
        ModuleState state = Hub.state();
        String stored = state == null ? SHIFT : state.text(OPTION_MODIFIER);
        return SHIFT.equals(stored) || CTRL.equals(stored) || ALT.equals(stored) || NONE.equals(stored) ? stored : SHIFT;
    }

    static boolean chordKey() {
        return !NONE.equals(Hub.modifier());
    }

    public static boolean modifierHeld() {
        int[] codes;
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return false;
        }
        String wanted = Hub.modifier();
        if (NONE.equals(wanted)) {
            return true;
        }
        boolean glfw = "glfw".equals(hud.keySpace());
        for (int code : codes = SHIFT.equals(wanted) ? (glfw ? SHIFT_GLFW : SHIFT_LWJGL) : (CTRL.equals(wanted) ? (glfw ? CTRL_GLFW : CTRL_LWJGL) : (glfw ? ALT_GLFW : ALT_LWJGL))) {
            if (!hud.keyHeld(code)) continue;
            return true;
        }
        return false;
    }

    static boolean hubKey(int code) {
        Hud hud = HudHooks.hud();
        if (hud == null) {
            return false;
        }
        String bound = KeyBinding.in(Hub.binding(), hud.keySpace());
        return hud.keySpace().equals(KeyBinding.space(bound)) && KeyBinding.code(bound) == code && Hub.modifierHeld();
    }

    static boolean modifierKey(int code, String space) {
        int[][] nArrayArray;
        boolean glfw = "glfw".equals(space);
        if (glfw) {
            int[][] nArrayArray2 = new int[4][];
            nArrayArray2[0] = SHIFT_GLFW;
            nArrayArray2[1] = CTRL_GLFW;
            nArrayArray2[2] = ALT_GLFW;
            nArrayArray = nArrayArray2;
            nArrayArray2[3] = new int[]{343, 347};
        } else {
            int[][] nArrayArray3 = new int[4][];
            nArrayArray3[0] = SHIFT_LWJGL;
            nArrayArray3[1] = CTRL_LWJGL;
            nArrayArray3[2] = ALT_LWJGL;
            nArrayArray = nArrayArray3;
            nArrayArray3[3] = new int[]{219, 220};
        }
        int[][] nArrayArray4 = nArrayArray;
        int n = nArrayArray4.length;
        for (int i = 0; i < n; ++i) {
            int[] group;
            for (int each : group = nArrayArray4[i]) {
                if (each != code) continue;
                return true;
            }
        }
        return false;
    }

    static void capture(int code) {
        Hud hud = HudHooks.hud();
        ModuleState state = Hub.state();
        if (hud == null || state == null) {
            return;
        }
        boolean glfw = "glfw".equals(hud.keySpace());
        String held = NONE;
        if (Hub.anyHeld(hud, glfw ? CTRL_GLFW : CTRL_LWJGL)) {
            held = CTRL;
        } else if (Hub.anyHeld(hud, glfw ? ALT_GLFW : ALT_LWJGL)) {
            held = ALT;
        } else if (Hub.anyHeld(hud, glfw ? SHIFT_GLFW : SHIFT_LWJGL)) {
            held = SHIFT;
        }
        state.set(OPTION_KEY, KeyBinding.of(hud.keySpace(), code));
        state.set(OPTION_MODIFIER, held);
        hud.save();
    }

    private static boolean anyHeld(Hud hud, int[] codes) {
        for (int code : codes) {
            if (!hud.keyHeld(code)) continue;
            return true;
        }
        return false;
    }

    static List<String> keyLabels() {
        String name;
        ArrayList<String> out = new ArrayList<String>();
        String held = Hub.modifier();
        if (CTRL.equals(held)) {
            out.add("Ctrl");
        } else if (ALT.equals(held)) {
            out.add("Alt");
        } else if (SHIFT.equals(held)) {
            out.add("Shift");
        }
        Hud hud = HudHooks.hud();
        String bound = Hub.binding();
        String string = name = hud == null ? null : hud.keyName(bound);
        if (name == null) {
            name = "glfw".equals(KeyBinding.space(bound)) ? KeyBinding.glfwName(KeyBinding.code(bound)) : Lang.tr("hub.key.unknown");
        }
        out.add(name);
        return out;
    }
}

