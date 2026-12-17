/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubAutomation;
import net.millida.core.hud.view.MilliView;

public final class MilliAutomation {
    static final long SETTLE = 700L;
    static final long APPLY_AFTER = 4000L;
    private static String applied;
    private static Boolean hubWas;
    private static boolean asked;

    private MilliAutomation() {
    }

    public static String place(String spec, Runnable openMenu) {
        String place;
        applied = null;
        asked = false;
        String string = place = spec.contains(":") ? spec.substring(0, spec.indexOf(58)) : spec;
        if ("menu".equals(place)) {
            openMenu.run();
            return null;
        }
        if ("hub".equals(place)) {
            ModuleState hub = HudHooks.state("control_hub");
            if (hub != null && !hub.enabled()) {
                hubWas = Boolean.FALSE;
                hub.enabled(true);
            }
            return HubAutomation.open() ? null : "\u0445\u0430\u0431 \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b\u0441\u044f";
        }
        if ("game".equals(place)) {
            Hub.openMilli();
            return Hub.shown() ? null : "\u041c\u0438\u043b\u043b\u0438 \u043d\u0435 \u043e\u0442\u043a\u0440\u044b\u043b\u0430\u0441\u044c \u043f\u043e \u043a\u043b\u0430\u0432\u0438\u0448\u0435";
        }
        return "\u043d\u0435\u0442 \u0442\u0430\u043a\u043e\u0433\u043e \u043c\u0435\u0441\u0442\u0430: " + place;
    }

    public static void step(String spec, long since) {
        String step;
        int colon = spec.indexOf(58);
        String string = step = colon < 0 ? "" : spec.substring(colon + 1);
        if (step.isEmpty() || since < 700L) {
            return;
        }
        MilliView view = MilliView.shared();
        if (step.startsWith("ask:") && step.endsWith(":apply")) {
            if (!asked) {
                asked = true;
                view.automate(step.substring(0, step.length() - ":apply".length()));
            } else if (applied == null && since >= 4700L) {
                applied = step;
                view.automate("apply");
            }
            return;
        }
        if (!asked) {
            asked = true;
            view.automate(step);
        }
    }

    public static String state() {
        return MilliView.shared().automationState();
    }

    public static void reset() {
        MilliView.shared().automate("close");
        if (Hub.shown()) {
            HubAutomation.close();
        }
        if (hubWas != null) {
            ModuleState hub = HudHooks.state("control_hub");
            if (hub != null) {
                hub.enabled(hubWas);
            }
            hubWas = null;
        }
    }
}

