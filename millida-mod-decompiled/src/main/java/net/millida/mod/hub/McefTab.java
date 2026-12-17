/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.cef.browser.CefBrowser
 *  org.cef.browser.CefFrame
 *  org.cef.callback.CefDragData
 */
package net.millida.mod.hub;

import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.callback.CefDragData;

interface McefTab {
    public CefBrowser cef();

    public void resize(int var1, int var2);

    public void focus(boolean var1);

    public void frameRate(int var1);

    public Object frame();

    public void move(int var1, int var2, int var3, boolean var4);

    public void button(int var1, int var2, int var3, boolean var4, int var5);

    public void wheel(int var1, int var2, double var3);

    public void key(int var1, boolean var2, boolean var3);

    public void character(char var1);

    public void selectAll(CefFrame var1);

    public void dragEnter(CefDragData var1, int var2, int var3, int var4);

    public void dragOver(int var1, int var2, int var3);

    public void dragFinish(int var1, int var2, int var3, boolean var4);

    public void close();
}

