/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.util.ArrayList;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HubApp;
import net.millida.core.hud.view.HubStore;
import net.millida.core.hud.view.HubView;
import net.millida.core.hud.view.HubWebApp;
import net.millida.core.hud.view.HubWindow;

public final class HubAutomation {
    private HubAutomation() {
    }

    public static boolean available() {
        return Hub.available();
    }

    public static boolean shown() {
        return Hub.shown();
    }

    public static boolean open() {
        if (!Hub.shown()) {
            Hub.toggle();
        }
        return Hub.shown();
    }

    public static void close() {
        if (Hub.shown()) {
            Hub.toggle();
        }
    }

    public static boolean known(String id) {
        HubView view = Hub.view();
        return view != null && view.apps().find(id) != null;
    }

    public static boolean show(String id) {
        HubView view = Hub.view();
        if (view == null || view.apps().find(id) == null) {
            return false;
        }
        HubAutomation.closeWindows(view);
        view.open(id);
        return view.window((String)id).open;
    }

    public static boolean pin(String id) {
        HubView view = Hub.view();
        if (!HubAutomation.show(id) || view == null) {
            return false;
        }
        view.pin(id, true);
        return view.window((String)id).pinned;
    }

    public static boolean browse(String url) {
        HubView view = Hub.view();
        if (view == null || !HubAutomation.show("web")) {
            return false;
        }
        HubApp app = view.apps().find("web");
        if (!(app instanceof HubWebApp)) {
            return false;
        }
        ((HubWebApp)app).visit(url);
        return true;
    }

    public static boolean pinnedOpen(String id) {
        HubView view = Hub.view();
        if (view == null || id == null) {
            return false;
        }
        HubWindow window = view.window(id);
        return window.open && window.pinned;
    }

    public static boolean wheel() {
        HubView view = Hub.view();
        if (view == null || !Hub.shown()) {
            return false;
        }
        HubAutomation.closeWindows(view);
        view.openWheel();
        return view.wheelShown();
    }

    public static void reset() {
        HubView view = Hub.view();
        if (view == null) {
            return;
        }
        HubAutomation.closeWindows(view);
        for (HubWindow window : HubStore.get().windows()) {
            window.reset();
        }
    }

    public static String state() {
        HubView view = Hub.view();
        if (view == null) {
            return "no-view";
        }
        ArrayList<String> open = new ArrayList<String>();
        ArrayList<String> pinned = new ArrayList<String>();
        for (HubWindow window : HubStore.get().windows()) {
            if (window.open) {
                open.add(window.id);
            }
            if (!window.open || !window.pinned) continue;
            pinned.add(window.id);
        }
        return "shown=" + Hub.shown() + " wheel=" + view.wheelShown() + " open=" + open + " pinned=" + pinned;
    }

    private static void closeWindows(HubView view) {
        for (HubWindow window : HubStore.get().windows()) {
            if (!window.open) continue;
            view.closeWindow(window.id);
        }
    }
}

