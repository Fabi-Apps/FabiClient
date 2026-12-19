/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.io.UnsupportedEncodingException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URLEncoder;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicReference;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class WebHandoff {
    public static final String ISSUE_PATH = "/auth/web-handoff";
    static final String SITE_HOST = "fabiapps.us.ci";
    static final String PAGE = "https://fabiapps.us.ci/auth/hub";
    private static final Pattern CODE = Pattern.compile("^[A-Za-z0-9_-]{43}$");
    static final String MARK = "MillidaHub/";
    static final String SPEND_PATH = "/v2/auth/web-handoff/";
    private static final AtomicReference<String> ISSUED = new AtomicReference();
    private static volatile Issuer issuer;
    private static volatile Executor executor;
    private static volatile String version;

    private WebHandoff() {
    }

    public static void use(Issuer value, Executor runner, String modVersion) {
        issuer = value;
        executor = runner;
        version = modVersion == null || modVersion.isEmpty() ? "0" : modVersion;
    }

    public static String markUserAgent(String url, String current) {
        String base;
        URI uri = WebHandoff.parse(url);
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getHost() == null) {
            return null;
        }
        String host = uri.getHost().toLowerCase(Locale.ROOT);
        if (!SITE_HOST.equals(host) && !host.endsWith(".fabiapps.us.ci")) {
            return null;
        }
        String string = base = current == null ? "" : current.trim();
        if (base.contains(MARK)) {
            return null;
        }
        String mark = MARK + version;
        return base.isEmpty() ? mark : base + " " + mark;
    }

    public static boolean available() {
        return issuer != null && executor != null;
    }

    public static boolean covers(String url) {
        URI uri = WebHandoff.parse(url);
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getPort() > 0) {
            return false;
        }
        String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase(Locale.ROOT);
        return (SITE_HOST.equals(host) || "www.fabiapps.us.ci".equals(host)) && !WebHandoff.hides(url);
    }

    public static boolean hides(String url) {
        return url != null && (url.equals(PAGE) || url.startsWith("https://fabiapps.us.ci/auth/hub#") || url.startsWith("https://fabiapps.us.ci/auth/hub?") || url.startsWith("https://fabiapps.us.ci/auth/hub/"));
    }

    static String target(String url) {
        URI uri = WebHandoff.parse(url);
        if (uri == null) {
            return "/";
        }
        String path = uri.getRawPath() == null || uri.getRawPath().isEmpty() ? "/" : uri.getRawPath();
        return path + (uri.getRawQuery() == null ? "" : "?" + uri.getRawQuery()) + (uri.getRawFragment() == null ? "" : "#" + uri.getRawFragment());
    }

    static String page(String url, String code) {
        return "https://fabiapps.us.ci/auth/hub#code=" + code + "&to=" + WebHandoff.encode(WebHandoff.target(url));
    }

    static String code(String body) {
        JsonValue parsed;
        if (body == null || body.isEmpty()) {
            return null;
        }
        try {
            parsed = Json.parse(body);
        }
        catch (RuntimeException malformed) {
            return null;
        }
        if (parsed == null || !parsed.isObject()) {
            return null;
        }
        String code = parsed.get("code").asString(null);
        return code != null && CODE.matcher(code).matches() ? code : null;
    }

    static String resolve(String url, String body) {
        String code = WebHandoff.code(body);
        if (code == null) {
            return url;
        }
        String load = WebHandoff.page(url, code);
        ISSUED.set(load);
        return load;
    }

    public static boolean claim(String load) {
        String issued = ISSUED.get();
        return issued != null && issued.equals(load) && ISSUED.compareAndSet(issued, null);
    }

    public static boolean launches(String requestUrl) {
        if (requestUrl == null) {
            return false;
        }
        int fragment = requestUrl.indexOf(35);
        return PAGE.equals(fragment < 0 ? requestUrl : requestUrl.substring(0, fragment));
    }

    public static boolean spends(String url) {
        URI uri = WebHandoff.parse(url);
        if (uri == null || !"https".equalsIgnoreCase(uri.getScheme()) || uri.getPort() > 0 || uri.getHost() == null) {
            return false;
        }
        String path = uri.getRawPath();
        return SITE_HOST.equalsIgnoreCase(uri.getHost()) && path != null && path.startsWith(SPEND_PATH);
    }

    public static void request(final String url, final Done done) {
        final Issuer source = issuer;
        Executor runner = executor;
        if (source == null || runner == null) {
            done.done(url);
            return;
        }
        runner.execute(new Runnable(){

            @Override
            public void run() {
                String body;
                try {
                    body = source.issue();
                }
                catch (RuntimeException failed) {
                    body = null;
                }
                done.done(WebHandoff.resolve(url, body));
            }
        });
    }

    private static URI parse(String url) {
        if (url == null) {
            return null;
        }
        try {
            return new URI(url);
        }
        catch (URISyntaxException malformed) {
            return null;
        }
    }

    private static String encode(String value) {
        try {
            return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
        }
        catch (UnsupportedEncodingException impossible) {
            throw new IllegalStateException(impossible);
        }
    }

    static {
        version = "0";
    }

    public static interface Issuer {
        public String issue();
    }

    public static interface Done {
        public void done(String var1);
    }
}

