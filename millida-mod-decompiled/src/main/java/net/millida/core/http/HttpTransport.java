/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.http;

import java.io.ByteArrayOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.charset.Charset;
import java.util.Locale;
import java.util.zip.GZIPInputStream;
import java.util.zip.ZipException;
import net.millida.core.http.FallbackTls;
import net.millida.core.http.UrlGuard;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HttpTransport {
    public static final int MAX_TEXTURE_BYTES = 0x400000;
    public static final int MAX_JSON_BYTES = 0x800000;
    static final int MAX_ERROR_BYTES = 65536;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private final UrlGuard guard;
    private final String userAgent;
    private Tokens tokens;
    private final int timeoutMillis;
    private final int attempts;

    public HttpTransport(UrlGuard guard, String userAgent) {
        this(guard, userAgent, 10000, 3);
    }

    public HttpTransport(UrlGuard guard, String userAgent, int timeoutMillis, int attempts) {
        this.guard = guard;
        this.userAgent = userAgent;
        this.timeoutMillis = timeoutMillis;
        this.attempts = Math.max(1, attempts);
    }

    public UrlGuard guard() {
        return this.guard;
    }

    public void tokens(Tokens source) {
        this.tokens = source;
    }

    public String getTextSigned(String url) {
        byte[] body = this.getBytes(url, 0x800000, true);
        return body == null ? null : brandText(new String(body, UTF8));
    }

    public Reply getTextSignedReply(String url) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return new Reply(0, null);
        }
        return branded(this.exchange(target, "GET", null, 0x800000, true, true, null));
    }

    public String getText(String url) {
        byte[] body = this.getBytes(url, 0x800000);
        return body == null ? null : brandText(new String(body, UTF8));
    }

    public Reply getTextReply(String url) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return new Reply(0, null);
        }
        Reply reply = branded(this.exchange(target, "GET", null, 0x800000, false, false, null));
        return reply.success() ? reply : new Reply(reply.status(), null);
    }

    public Reply getTextConditional(String url, String ifNoneMatch) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return new Reply(0, null);
        }
        return branded(this.exchange(target, "GET", null, 0x800000, false, false, ifNoneMatch, null, true));
    }

    public byte[] getBytes(String url, int limit) {
        return this.getBytes(url, limit, false);
    }

    public byte[] getBytes(String url, int limit, boolean signed) {
        URI target = this.guard.accept(url);
        return target == null ? null : this.send(target, "GET", null, limit, signed);
    }

    public String postJson(String url, String body) {
        return this.postJson(url, body, false);
    }

    public String postJson(String url, String body, boolean signed) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return null;
        }
        byte[] answer = this.send(target, "POST", body == null ? "" : body, 0x800000, signed);
        return answer == null ? null : brandText(new String(answer, UTF8));
    }

    public Reply postJsonReply(String url, String body, boolean signed) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return new Reply(0, null);
        }
        return branded(this.exchange(target, "POST", body == null ? "" : body, 0x800000, signed, true, null));
    }

    public Reply postJsonOnce(String url, String body) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return new Reply(0, null);
        }
        return branded(this.exchange(target, "POST", body == null ? "" : body, 0x800000, false, true, null, null, false, 1));
    }

    public Reply postJsonConditional(String url, String body, String ifNoneMatch) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return new Reply(0, null);
        }
        return branded(this.exchange(target, "POST", body == null ? "" : body, 0x800000, false, false, ifNoneMatch));
    }

    public Reply sendJsonReply(String method, String url, String body, String ifMatch) {
        URI target = this.guard.accept(url);
        if (target == null) {
            return new Reply(0, null);
        }
        return branded(this.exchange(target, method, body, 0x800000, true, true, null, ifMatch));
    }

    private byte[] send(URI target, String method, String body, int limit) {
        return this.send(target, method, body, limit, false);
    }

    private byte[] send(URI target, String method, String body, int limit, boolean signed) {
        Reply reply = this.exchange(target, method, body, limit, signed, false, null);
        return reply.success() ? reply.bytes : null;
    }

    /** Rewrites Millida asset/API links in server answers to the FabiClient ones. */
    public static String brandText(String text) {
        if (text == null) {
            return null;
        }
        return text
            .replace("https://cdn.millida.net", "https://cdn.fabiapps.us.ci")
            .replace("http://cdn.millida.net", "https://cdn.fabiapps.us.ci")
            .replace("https://cdn.millida.trade", "https://cdn.fabiapps.us.ci")
            .replace("http://cdn.millida.trade", "https://cdn.fabiapps.us.ci")
            .replace("https://api.millida.net", "https://api.fabiapps.us.ci")
            .replace("http://api.millida.net", "https://api.fabiapps.us.ci")
            .replace("https://www.millida.net", "https://fabiapps.us.ci")
            .replace("https://millida.net", "https://fabiapps.us.ci")
            .replace("http://millida.net", "https://fabiapps.us.ci")
            .replace("cdn.millida.net", "cdn.fabiapps.us.ci")
            .replace("cdn.millida.trade", "cdn.fabiapps.us.ci")
            .replace("api.millida.net", "api.fabiapps.us.ci")
            .replace("millida.trade", "fabiapps.us.ci")
            .replace("millida.net", "fabiapps.us.ci");
    }

    private static Reply branded(Reply reply) {
        if (reply == null || reply.bytes == null) {
            return reply;
        }
        String body = brandText(new String(reply.bytes, UTF8));
        Reply out = new Reply(reply.status, body.getBytes(UTF8), reply.etag);
        out.serverDate = reply.serverDate;
        out.retryAfterMillis = reply.retryAfterMillis;
        return out;
    }

    static boolean ownHost(URI target) {
        String host;
        String string = host = target.getHost() == null ? "" : target.getHost().toLowerCase(Locale.ROOT);
        if (UrlGuard.selfTestLoopback(target)) {
            return true;
        }
        return "https".equalsIgnoreCase(target.getScheme()) && (host.equals("fabiapps.us.ci") || host.endsWith(".fabiapps.us.ci"));
    }

    private Reply exchange(URI target, String method, String body, int limit, boolean signed, boolean detailed, String ifNoneMatch) {
        return this.exchange(target, method, body, limit, signed, detailed, ifNoneMatch, null);
    }

    private Reply exchange(URI target, String method, String body, int limit, boolean signed, boolean detailed, String ifNoneMatch, String ifMatch) {
        return this.exchange(target, method, body, limit, signed, detailed, ifNoneMatch, ifMatch, false);
    }

    private Reply exchange(URI target, String method, String body, int limit, boolean signed, boolean detailed, String ifNoneMatch, String ifMatch, boolean gzip) {
        return this.exchange(target, method, body, limit, signed, detailed, ifNoneMatch, ifMatch, gzip, this.attempts);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private Reply exchange(URI target, String method, String body, int limit, boolean signed, boolean detailed, String ifNoneMatch, String ifMatch, boolean gzip, int tries) {
        boolean compressed = gzip;
        Reply last = new Reply(0, null);
        for (int attempt = 0; attempt < tries; ++attempt) {
            HttpURLConnection connection = null;
            try {
                Object answer;
                int status;
                URL url = target.toURL();
                connection = (HttpURLConnection)url.openConnection();
                FallbackTls.apply(connection);
                connection.setRequestMethod(method);
                connection.setConnectTimeout(this.timeoutMillis);
                connection.setReadTimeout(this.timeoutMillis);
                connection.setInstanceFollowRedirects(false);
                connection.setRequestProperty("user-agent", this.userAgent);
                connection.setRequestProperty("accept-encoding", compressed ? "gzip" : "identity");
                if (signed && HttpTransport.ownHost(target)) {
                    String token;
                    String string = token = this.tokens == null ? null : this.tokens.token();
                    if (token != null && !token.isEmpty()) {
                        connection.setRequestProperty("authorization", "Bearer " + token);
                    }
                }
                if (ifNoneMatch != null && !ifNoneMatch.isEmpty()) {
                    connection.setRequestProperty("if-none-match", ifNoneMatch);
                }
                if (ifMatch != null && !ifMatch.isEmpty()) {
                    connection.setRequestProperty("if-match", ifMatch);
                }
                if (body != null) {
                    connection.setDoOutput(true);
                    connection.setRequestProperty("content-type", "application/json");
                    try (OutputStream out = connection.getOutputStream();){
                        out.write(body.getBytes(UTF8));
                    }
                }
                if ((status = connection.getResponseCode()) == 204) {
                    Reply reply = new Reply(status, null);
                    return reply;
                }
                if (status >= 200 && status < 300) {
                    try {
                        answer = HttpTransport.readLimited(compressed && HttpTransport.gzipped(connection) ? new GZIPInputStream(connection.getInputStream()) : connection.getInputStream(), limit);
                    }
                    catch (ZipException undecodable) {
                        compressed = false;
                        throw undecodable;
                    }
                    catch (EOFException cut) {
                        compressed = false;
                        throw cut;
                    }
                    Reply reply = new Reply(status, (byte[])answer, connection.getHeaderField("etag")).dated(connection.getDate());
                    return reply;
                }
                if (status == 304) {
                    answer = new Reply(status, null, connection.getHeaderField("etag"));
                    return (Reply)answer;
                }
                Reply failed = new Reply(status, detailed ? HttpTransport.errorBody(connection) : null, connection.getHeaderField("etag")).retryAfter(HttpTransport.retryAfterMillis(connection.getHeaderField("retry-after"), connection.getHeaderFieldDate("retry-after", 0L), System.currentTimeMillis()));
                if (status < 500 && (status != 429 || detailed)) {
                    Reply reply = failed;
                    return reply;
                }
                last = failed;
            }
            catch (IOException e) {
                if (attempt + 1 >= tries) {
                    Reply reply = new Reply(0, null);
                    return reply;
                }
            }
            finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
            if (attempt + 1 >= tries) continue;
            this.sleepBackoff(attempt);
        }
        return last;
    }

    static long retryAfterMillis(String raw, long dateMillis, long now) {
        String value;
        String string = value = raw == null ? "" : raw.trim();
        if (value.isEmpty()) {
            return -1L;
        }
        if (value.matches("\\d{1,9}")) {
            return Long.parseLong(value) * 1000L;
        }
        return dateMillis > 0L ? Math.max(0L, dateMillis - now) : -1L;
    }

    private static boolean gzipped(HttpURLConnection connection) {
        String encoding = connection.getHeaderField("content-encoding");
        return encoding != null && "gzip".equalsIgnoreCase(encoding.trim());
    }

    private static byte[] errorBody(HttpURLConnection connection) {
        InputStream stream = connection.getErrorStream();
        if (stream == null) {
            return null;
        }
        try {
            return HttpTransport.readLimited(stream, 65536);
        }
        catch (IOException unreadable) {
            return null;
        }
    }

    private void sleepBackoff(int attempt) {
        try {
            Thread.sleep(Math.min(2000L, 250L << attempt));
        }
        catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static byte[] readLimited(InputStream stream, int limit) throws IOException {
        try {
            int read;
            ByteArrayOutputStream sink = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            while ((read = stream.read(buffer)) >= 0) {
                if (sink.size() + read > limit) {
                    byte[] byArray = null;
                    return byArray;
                }
                sink.write(buffer, 0, read);
            }
            byte[] byArray = sink.size() == 0 ? null : sink.toByteArray();
            return byArray;
        }
        finally {
            stream.close();
        }
    }

    public static interface Tokens {
        public String token();
    }

    public static final class Reply {
        public static final int NO_ANSWER = 0;
        public static final int NOT_MODIFIED = 304;
        private final int status;
        private final byte[] bytes;
        private final String etag;
        private long serverDate;
        private long retryAfterMillis = -1L;

        Reply(int status, byte[] bytes) {
            this(status, bytes, null);
        }

        Reply(int status, byte[] bytes, String etag) {
            this.status = status;
            this.bytes = bytes;
            this.etag = etag;
        }

        public static Reply of(int status, String body) {
            return Reply.of(status, body, null);
        }

        public static Reply of(int status, String body, String etag) {
            return new Reply(status, body == null ? null : body.getBytes(UTF8), etag);
        }

        public static Reply refused(int status, long retryAfterMillis) {
            return new Reply(status, null).retryAfter(retryAfterMillis);
        }

        public String etag() {
            return this.etag;
        }

        public long retryAfterMillis() {
            return this.retryAfterMillis;
        }

        Reply retryAfter(long millis) {
            this.retryAfterMillis = millis;
            return this;
        }

        public long serverDate() {
            return this.serverDate;
        }

        Reply dated(long millis) {
            this.serverDate = millis;
            return this;
        }

        public int status() {
            return this.status;
        }

        public boolean success() {
            return this.status >= 200 && this.status < 300;
        }

        public String body() {
            return this.bytes == null ? null : new String(this.bytes, UTF8);
        }
    }
}

