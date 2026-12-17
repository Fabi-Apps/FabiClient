/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.account;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.millida.core.account.AccountEntry;
import net.millida.core.account.AccountKind;
import net.millida.core.account.AccountSource;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class LauncherAccountSource
implements AccountSource {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static final int MAX_BYTES = 262144;
    private final String base;
    private final String key;

    public LauncherAccountSource(String base, String key) {
        this.base = base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
        this.key = key;
    }

    public static boolean loopback(String url) {
        try {
            URL u = new URL(url);
            String h = u.getHost();
            return "http".equals(u.getProtocol()) && u.getPort() > 0 && ("127.0.0.1".equals(h) || "localhost".equals(h));
        }
        catch (IOException e) {
            return false;
        }
    }

    public static List<AccountEntry> parse(String body) {
        ArrayList<AccountEntry> out = new ArrayList<AccountEntry>();
        JsonValue root = Json.parse(body);
        if (root == null || !root.isObject()) {
            return out;
        }
        JsonValue rows = root.get("accounts");
        if (rows == null || !rows.isArray()) {
            return out;
        }
        for (JsonValue row : rows.items()) {
            String id = row.get("id").asString("");
            String nick = row.get("nick").asString("");
            if (id.isEmpty() || nick.isEmpty()) continue;
            out.add(new AccountEntry(id, nick, AccountKind.fromWire(row.get("kind").asString("")), row.get("current").asBoolean(false)));
        }
        return out;
    }

    static String errorKey(String body) {
        try {
            String e;
            JsonValue root = Json.parse(body);
            String string = e = root == null ? "" : root.get("error").asString("");
            if ("expired".equals(e)) {
                return "account.err.expired";
            }
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        return "account.err.failed";
    }

    @Override
    public List<AccountEntry> list() {
        try {
            String[] r = this.call("GET", "/v1/accounts", null);
            return "200".equals(r[0]) ? LauncherAccountSource.parse(r[1]) : Collections.emptyList();
        }
        catch (IOException e) {
            return Collections.emptyList();
        }
    }

    @Override
    public boolean managed() {
        return true;
    }

    @Override
    public AccountSource.Result switchTo(String id) {
        return this.post("/v1/accounts/switch", id);
    }

    @Override
    public AccountSource.Result add() {
        return this.post("/v1/accounts/add", null);
    }

    @Override
    public AccountSource.Result remove(String id) {
        return this.post("/v1/accounts/remove", id);
    }

    private AccountSource.Result post(String path, String id) {
        try {
            String body = id == null ? "{}" : "{\"id\":\"" + Json.escape(id) + "\"}";
            String[] r = this.call("POST", path, body);
            return "200".equals(r[0]) || "202".equals(r[0]) ? AccountSource.Result.OK : AccountSource.Result.fail(LauncherAccountSource.errorKey(r[1]));
        }
        catch (IOException e) {
            return AccountSource.Result.fail("account.err.no_launcher");
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private String[] call(String method, String path, String body) throws IOException {
        HttpURLConnection c = (HttpURLConnection)new URL(this.base + path).openConnection();
        try {
            int code;
            c.setRequestMethod(method);
            c.setConnectTimeout(1500);
            c.setReadTimeout(6000);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("X-Millida-Key", this.key);
            if (body != null) {
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                OutputStream out = c.getOutputStream();
                out.write(body.getBytes(UTF8));
                out.close();
            }
            InputStream in = (code = c.getResponseCode()) >= 400 ? c.getErrorStream() : c.getInputStream();
            String[] stringArray = new String[]{String.valueOf(code), in == null ? "" : LauncherAccountSource.read(in)};
            return stringArray;
        }
        finally {
            c.disconnect();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static String read(InputStream in) throws IOException {
        try {
            int n;
            ByteArrayOutputStream buf = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            while ((n = in.read(chunk)) > 0 && buf.size() < 262144) {
                buf.write(chunk, 0, n);
            }
            String string = new String(buf.toByteArray(), UTF8);
            return string;
        }
        finally {
            in.close();
        }
    }
}

