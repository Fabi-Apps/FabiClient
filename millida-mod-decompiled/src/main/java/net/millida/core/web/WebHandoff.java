/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.util.concurrent.Executor;

/**
 * El handoff de cuenta web entre FabiClient y el navegador del hub quedo
 * retirado junto con el login web de Fabi. Se conserva la API como no-op
 * para los llamadores existentes del hub MCEF.
 */
public final class WebHandoff {
    private WebHandoff() {
    }

    public static void use(Issuer value, Executor runner, String modVersion) {
    }

    public static String markUserAgent(String url, String current) {
        return null;
    }

    public static boolean available() {
        return false;
    }

    public static boolean covers(String url) {
        return false;
    }

    public static boolean hides(String url) {
        return false;
    }

    public static boolean claim(String load) {
        return false;
    }

    public static boolean launches(String requestUrl) {
        return false;
    }

    public static boolean spends(String url) {
        return false;
    }

    public static void request(final String url, final Done done) {
        if (done != null) {
            done.done(url);
        }
    }

    public static interface Issuer {
        public String issue();
    }

    public static interface Done {
        public void done(String var1);
    }
}
