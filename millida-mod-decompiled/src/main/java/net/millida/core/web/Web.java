/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import net.millida.core.web.WebEngine;

public final class Web {
    private static volatile WebEngine engine;

    private Web() {
    }

    public static void use(WebEngine value) {
        engine = value;
    }

    public static WebEngine engine() {
        return engine;
    }

    public static void warm() {
        WebEngine current = engine;
        if (current != null) {
            current.warm();
        }
    }

    public static void cool() {
        WebEngine current = engine;
        if (current != null) {
            current.cool();
        }
    }

    public static String normalize(String raw) {
        String text;
        String string = text = raw == null ? "" : raw.trim();
        if (text.isEmpty() || text.length() > 2048 || text.indexOf(32) >= 0) {
            return null;
        }
        String candidate = text.matches("(?i)^[a-z][a-z0-9+.-]*://.*") ? text : "https://" + text;
        try {
            URI uri = new URI(candidate);
            String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase(Locale.ROOT);
            String host = uri.getHost();
            if (!"https".equals(scheme) && !"http".equals(scheme) || host == null || host.indexOf(46) < 0) {
                return null;
            }
            String path = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
            return scheme + "://" + host.toLowerCase(Locale.ROOT) + (uri.getPort() > 0 ? ":" + uri.getPort() : "") + path + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery()) + (uri.getRawFragment() == null ? "" : "#" + uri.getRawFragment());
        }
        catch (URISyntaxException malformed) {
            return null;
        }
    }

    public static String host(String url) {
        if (url == null) {
            return "";
        }
        try {
            String host = new URI(url).getHost();
            if (host == null) {
                return "";
            }
            return host.startsWith("www.") ? host.substring(4) : host;
        }
        catch (URISyntaxException malformed) {
            return "";
        }
    }

    public static boolean messenger(String url) {
        String host = Web.host(url).toLowerCase(Locale.ROOT);
        return Web.secure(url) && ("t.me".equals(host) || "telegram.me".equals(host));
    }

    public static boolean millida(String url) {
        String host = Web.host(url).toLowerCase(Locale.ROOT);
        return Web.secure(url) && ("fabiapps.us.ci".equals(host) || host.endsWith(".fabiapps.us.ci"));
    }

    public static boolean secure(String url) {
        return url != null && url.toLowerCase(Locale.ROOT).startsWith("https://");
    }
}

