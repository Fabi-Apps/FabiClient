/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.browser.CefBrowser
 *  org.cef.callback.CefDragData
 */
package net.millida.mod.hub;

import org.cef.browser.CefBrowser;
import org.cef.callback.CefDragData;

public final class McefDrags {
    private static volatile Target target;

    private McefDrags() {
    }

    static void use(Target next) {
        target = next;
    }

    public static boolean started(CefBrowser browser, CefDragData data, int allowed) {
        Target current = target;
        return current != null && current.started(browser, data, allowed);
    }

    public static void operation(CefBrowser browser, int operation) {
        Target current = target;
        if (current != null) {
            current.operation(browser, operation);
        }
    }

    public static interface Target {
        public boolean started(CefBrowser var1, CefDragData var2, int var3);

        public void operation(CefBrowser var1, int var2);
    }
}

