/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.browser.CefBrowser
 *  org.cef.browser.CefBrowser_N
 *  org.cef.callback.CefDragData
 */
package org.cef.browser;

import java.awt.Component;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefBrowser_N;
import org.cef.callback.CefDragData;

public final class MillidaCefInput {
    private MillidaCefInput() {
    }

    public static boolean mouse(CefBrowser browser, int id, int x, int y, int modifiers, int clicks, int button) {
        Component source = MillidaCefInput.source(browser);
        if (source == null) {
            return false;
        }
        ((CefBrowser_N)browser).sendMouseEvent(new MouseEvent(source, id, System.currentTimeMillis(), modifiers, x, y, clicks, false, button));
        return true;
    }

    public static void dragEnter(CefBrowser browser, CefDragData data, int x, int y, int modifiers, int allowed) {
        if (MillidaCefInput.source(browser) != null) {
            ((CefBrowser_N)browser).dragTargetDragEnter(data, new Point(x, y), modifiers, allowed);
        }
    }

    public static void dragOver(CefBrowser browser, int x, int y, int modifiers, int allowed) {
        if (MillidaCefInput.source(browser) != null) {
            ((CefBrowser_N)browser).dragTargetDragOver(new Point(x, y), modifiers, allowed);
        }
    }

    public static void dragFinish(CefBrowser browser, int x, int y, int modifiers, int operation, boolean drop) {
        if (MillidaCefInput.source(browser) == null) {
            return;
        }
        CefBrowser_N target = (CefBrowser_N)browser;
        Point at = new Point(x, y);
        if (drop) {
            target.dragTargetDrop(at, modifiers);
        } else {
            target.dragTargetDragLeave();
        }
        target.dragSourceEndedAt(at, operation);
        target.dragSourceSystemDragEnded();
    }

    public static boolean key(CefBrowser browser, int id, int modifiers, int keyCode, char keyChar, int scancode) {
        Component source = MillidaCefInput.source(browser);
        if (source == null) {
            return false;
        }
        ((CefBrowser_N)browser).sendKeyEvent((KeyEvent)new ScannedKeyEvent(source, id, modifiers, keyCode, keyChar, scancode));
        return true;
    }

    private static Component source(CefBrowser browser) {
        return browser instanceof CefBrowser_N ? browser.getUIComponent() : null;
    }

    private static final class ScannedKeyEvent
    extends KeyEvent {
        private final long scancode;

        ScannedKeyEvent(Component source, int id, int modifiers, int keyCode, char keyChar, int scancode) {
            super(source, id, System.currentTimeMillis(), modifiers, keyCode, keyChar, id == 400 ? 0 : 1);
            this.scancode = scancode;
        }
    }
}

