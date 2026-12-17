/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import net.millida.core.http.HttpTransport;

public interface MenuApi {
    public HttpTransport.Reply get(String var1);

    public HttpTransport.Reply post(String var1, String var2);

    default public HttpTransport.Reply delete(String path) {
        return null;
    }

    public void adopt(String var1);

    public boolean signedIn();
}

