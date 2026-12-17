/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.packs;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UnsupportedEncodingException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.security.MessageDigest;
import java.util.Locale;
import net.millida.core.http.FallbackTls;
import net.millida.core.json.JsonValue;
import net.millida.core.packs.PackCatalog;

public final class CatalogFiles {
    public static final String[] HOSTS = new String[]{"millida.net", "millida.trade", "cdn.modrinth.com", "forgecdn.net"};
    public static final int MAX_REDIRECTS = 5;
    public static final String CURSEFORGE = "https://api.millida.net/v2/launcher/cf/v1/mods/";

    private CatalogFiles() {
    }

    public static boolean allowed(URL url) {
        if (!"https".equals(url.getProtocol())) {
            return false;
        }
        String host = url.getHost().toLowerCase(Locale.ROOT);
        for (String ok : HOSTS) {
            if (!host.equals(ok) && !host.endsWith("." + ok)) continue;
            return true;
        }
        return false;
    }

    public static String json(String url, String userAgent) throws Exception {
        Exception last = null;
        for (int attempt = 0; attempt < 3; ++attempt) {
            try {
                byte[] body = PackCatalog.download(url, 0x200000, userAgent);
                if (body == null) continue;
                return new String(body, "UTF-8");
            }
            catch (Exception failed) {
                last = failed;
            }
        }
        throw last != null ? last : new IllegalStateException("no answer");
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static Fetched fetch(String url, String sha1, long size, long maxBytes, String userAgent, Progress progress) throws Exception {
        if (sha1 == null || !sha1.matches("[0-9a-fA-F]{40}")) {
            throw new IllegalStateException("no sum");
        }
        HttpURLConnection connection = CatalogFiles.open(url, userAgent);
        File part = File.createTempFile("millida-download", ".part");
        boolean kept = false;
        try {
            long total;
            long l = total = connection.getContentLengthLong() > 0L ? connection.getContentLengthLong() : size;
            if (total > maxBytes) {
                throw new IllegalStateException("too big");
            }
            MessageDigest digest = MessageDigest.getInstance("SHA-1");
            long read = 0L;
            try (InputStream in = connection.getInputStream();
                 FileOutputStream out = new FileOutputStream(part);){
                int n;
                byte[] buffer = new byte[65536];
                while ((n = in.read(buffer)) != -1) {
                    if ((read += (long)n) > maxBytes) {
                        throw new IllegalStateException("too big");
                    }
                    ((OutputStream)out).write(buffer, 0, n);
                    digest.update(buffer, 0, n);
                    if (total <= 0L) continue;
                    progress.at(Math.min(0.99f, (float)read / (float)total));
                }
            }
            String sum = CatalogFiles.hex(digest.digest());
            if (!sha1.equalsIgnoreCase(sum)) {
                throw new IllegalStateException("sum");
            }
            kept = true;
            Fetched fetched = new Fetched(part, sum, read);
            return fetched;
        }
        finally {
            connection.disconnect();
            if (!kept) {
                part.delete();
            }
        }
    }

    public static HttpURLConnection open(String address, String userAgent) throws IOException {
        URL url = new URL(address);
        for (int hop = 0; hop <= 5; ++hop) {
            int code;
            if (!CatalogFiles.allowed(url)) {
                throw new IllegalStateException("refused");
            }
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            FallbackTls.apply(connection);
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(20000);
            connection.setInstanceFollowRedirects(false);
            connection.setRequestProperty("User-Agent", userAgent);
            try {
                code = connection.getResponseCode();
            }
            catch (IOException unreachable) {
                connection.disconnect();
                throw unreachable;
            }
            if (code == 200) {
                return connection;
            }
            String next = connection.getHeaderField("Location");
            connection.disconnect();
            if (code < 300 || code > 399 || next == null) {
                throw new IllegalStateException("refused");
            }
            url = new URL(url, next);
        }
        throw new IllegalStateException("refused");
    }

    public static String curseforgeUrl(long id, String name, String direct) throws IOException {
        if (direct != null && direct.startsWith("https://") && CatalogFiles.allowed(new URL(direct))) {
            return direct;
        }
        return "https://edge.forgecdn.net/files/" + id / 1000L + "/" + id % 1000L + "/" + CatalogFiles.encode(name);
    }

    public static String curseforgeSha1(JsonValue hashes) {
        if (!hashes.isArray()) {
            return null;
        }
        for (JsonValue hash : hashes.items()) {
            if ((int)hash.get("algo").asDouble(0.0) != 1) continue;
            return hash.get("value").asString(null);
        }
        return null;
    }

    public static boolean has(JsonValue list, String value) {
        if (!list.isArray()) {
            return false;
        }
        for (JsonValue each : list.items()) {
            if (!value.equals(each.asString(""))) continue;
            return true;
        }
        return false;
    }

    public static String sha1Of(File file) {
        String string;
        FileInputStream in = new FileInputStream(file);
        try {
            int n;
            MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
            byte[] buffer = new byte[65536];
            while ((n = ((InputStream)in).read(buffer)) != -1) {
                sha1.update(buffer, 0, n);
            }
            string = CatalogFiles.hex(sha1.digest());
        }
        catch (Throwable throwable) {
            try {
                try {
                    ((InputStream)in).close();
                }
                catch (Throwable throwable2) {
                    throwable.addSuppressed(throwable2);
                }
                throw throwable;
            }
            catch (Exception unreadable) {
                return "";
            }
        }
        ((InputStream)in).close();
        return string;
    }

    public static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder();
        for (byte b : bytes) {
            out.append(String.format("%02x", b & 0xFF));
        }
        return out.toString();
    }

    private static String encode(String value) throws UnsupportedEncodingException {
        return URLEncoder.encode(value, "UTF-8").replace("+", "%20");
    }

    public static interface Progress {
        public void at(float var1);
    }

    public static final class Fetched {
        public final File part;
        public final String sha1;
        public final long length;

        Fetched(File part, String sha1, long length) {
            this.part = part;
            this.sha1 = sha1;
            this.length = length;
        }
    }
}

