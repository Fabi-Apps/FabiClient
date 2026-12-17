/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.nio.file.attribute.FileAttribute;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.web.WebBundle;
import net.millida.core.web.WebEngine;

public final class WebInstaller
implements WebEngine {
    static final String[] HOSTS = new String[]{"millida.net", "millida.trade", "cdn.modrinth.com"};
    static final int MAX_REDIRECTS = 5;
    static final int MAX_PLAN_BYTES = 0x100000;
    static final long MAX_FILE_BYTES = 0x800000L;
    static final String FAIL_NETWORK = "hub.web.fail_network";
    static final String FAIL_HASH = "hub.web.fail_hash";
    static final String FAIL_DISK = "hub.web.fail_disk";
    private final File gameDir;
    private final File modsDir;
    private final String apiRoot;
    private final String userAgent;
    private final WebBundle.Build build;
    private volatile WebEngine.Stage stage;
    private volatile float progress;
    private volatile String failure;

    public WebInstaller(File gameDir, String apiRoot, String userAgent) {
        this(gameDir, apiRoot, userAgent, WebBundle.MODERN);
    }

    public WebInstaller(File gameDir, String apiRoot, String userAgent, WebBundle.Build build) {
        this.build = build;
        this.gameDir = gameDir;
        this.modsDir = new File(gameDir, "mods");
        this.apiRoot = apiRoot == null ? "" : apiRoot.replaceAll("/+$", "");
        this.userAgent = userAgent;
        this.stage = this.placed() ? WebEngine.Stage.RESTART : WebEngine.Stage.MISSING;
    }

    @Override
    public WebEngine.Stage stage() {
        return this.stage;
    }

    @Override
    public float progress() {
        return this.progress;
    }

    @Override
    public long downloadBytes() {
        return this.build.totalBytes();
    }

    @Override
    public String failure() {
        return this.stage == WebEngine.Stage.FAILED ? this.failure : null;
    }

    @Override
    public synchronized void install() {
        if (this.stage == WebEngine.Stage.INSTALLING || this.stage == WebEngine.Stage.RESTART) {
            return;
        }
        this.stage = WebEngine.Stage.INSTALLING;
        this.progress = 0.0f;
        this.failure = null;
        Thread worker = new Thread(new Runnable(){

            @Override
            public void run() {
                WebInstaller.this.fetch();
            }
        }, "Millida web install");
        worker.setDaemon(true);
        worker.start();
    }

    @Override
    public WebEngine.Page open(String url) {
        return null;
    }

    List<Source> sources() {
        ArrayList<Source> out = new ArrayList<Source>();
        out.add(new Source(){

            @Override
            public String url() throws Exception {
                return WebInstaller.this.fromCatalog();
            }
        });
        out.add(new Source(){

            @Override
            public String url() throws Exception {
                return WebInstaller.this.apiRoot + "/launcher/dl?url=" + URLEncoder.encode(((WebInstaller)WebInstaller.this).build.url, "UTF-8");
            }
        });
        out.add(new Source(){

            @Override
            public String url() {
                return ((WebInstaller)WebInstaller.this).build.url;
            }
        });
        return out;
    }

    private void fetch() {
        String reason = FAIL_NETWORK;
        for (Source source : this.sources()) {
            this.progress = 0.0f;
            try {
                String url = source.url();
                if (url == null) continue;
                this.place(url);
                this.progress = 100.0f;
                this.stage = WebEngine.Stage.RESTART;
                return;
            }
            catch (Corrupt corrupt) {
                System.err.println("Millida: browser file came corrupt, trying the next source: " + corrupt);
                reason = FAIL_HASH;
            }
            catch (Unwritable unwritable) {
                System.err.println("Millida: browser file not written to mods: " + unwritable.getCause());
                this.failure = FAIL_DISK;
                this.stage = WebEngine.Stage.FAILED;
                return;
            }
            catch (Exception unreachable) {
                System.err.println("Millida: browser source unreachable, trying the next one: " + unreachable);
            }
        }
        this.failure = reason;
        this.stage = WebEngine.Stage.FAILED;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private String fromCatalog() throws Exception {
        byte[] body;
        String plan = this.apiRoot + "/catalog/items/" + this.build.catalogSlug + "/resolve?gameVersion=" + this.build.gameVersion + "&loader=" + this.build.loader;
        HttpURLConnection connection = this.connect(plan);
        try {
            body = WebInstaller.read(connection, 0x100000);
        }
        finally {
            connection.disconnect();
        }
        return WebInstaller.pick(Json.parse(new String(body, StandardCharsets.UTF_8)), new URL(plan), this.build.sha512);
    }

    static String pick(JsonValue plan, URL base) throws IOException {
        return WebInstaller.pick(plan, base, "cab8ad974e729c7084c8c5e9a1215ad73e140b10a9e920710cb56f215b9ec0b462ab92adb30793877d8dfd2262afa909b9e42a69f372c4b4dffbf40bb580da69");
    }

    static String pick(JsonValue plan, URL base, String sha512) throws IOException {
        for (JsonValue item : plan.get("files").items()) {
            String sum = item.get("file").get("sha512").asString("");
            String link = item.get("download").get("url").asString("");
            if (!sha512.equalsIgnoreCase(sum) || link.isEmpty()) continue;
            URL resolved = new URL(base, link);
            return WebInstaller.allowed(resolved) ? resolved.toString() : null;
        }
        return null;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void place(String url) throws Exception {
        File part;
        HttpURLConnection connection = this.connect(url);
        try {
            part = File.createTempFile("millida-web", ".part", this.gameDir);
        }
        catch (IOException denied) {
            connection.disconnect();
            throw new Unwritable(denied);
        }
        try {
            long total;
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            long l = total = connection.getContentLengthLong() > 0L ? connection.getContentLengthLong() : this.build.fileBytes;
            if (total > 0x800000L) {
                throw new Corrupt();
            }
            long done = 0L;
            try (InputStream in = connection.getInputStream();){
                FileOutputStream out;
                try {
                    out = new FileOutputStream(part);
                }
                catch (IOException denied) {
                    throw new Unwritable(denied);
                }
                try {
                    int n;
                    byte[] buffer = new byte[65536];
                    while ((n = in.read(buffer)) != -1) {
                        if ((done += (long)n) > 0x800000L) {
                            throw new Corrupt();
                        }
                        digest.update(buffer, 0, n);
                        WebInstaller.write(out, buffer, n);
                        this.progress = Math.min(99.0f, (float)done * 100.0f / (float)total);
                    }
                }
                finally {
                    WebInstaller.close(out);
                }
            }
            if (!this.build.sha512.equalsIgnoreCase(WebInstaller.hex(digest.digest()))) {
                throw new Corrupt();
            }
            this.settle(part);
        }
        finally {
            connection.disconnect();
            if (part.exists() && !part.delete()) {
                part.deleteOnExit();
            }
        }
    }

    private void settle(File part) throws Unwritable {
        File target = new File(this.modsDir, this.build.fileName);
        try {
            Files.createDirectories(this.modsDir.toPath(), new FileAttribute[0]);
            try {
                Files.move(part.toPath(), target.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
            catch (AtomicMoveNotSupportedException crossDevice) {
                Files.move(part.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        catch (IOException denied) {
            throw new Unwritable(denied);
        }
    }

    private static void write(OutputStream out, byte[] buffer, int n) throws Unwritable {
        try {
            out.write(buffer, 0, n);
        }
        catch (IOException denied) {
            throw new Unwritable(denied);
        }
    }

    private static void close(OutputStream out) throws Unwritable {
        try {
            out.close();
        }
        catch (IOException denied) {
            throw new Unwritable(denied);
        }
    }

    boolean placed() {
        File target = new File(this.modsDir, this.build.fileName);
        return target.isFile() && target.length() == this.build.fileBytes && this.build.sha512.equalsIgnoreCase(WebInstaller.sha512(target));
    }

    private HttpURLConnection connect(String address) throws IOException {
        URL url = new URL(address);
        for (int hop = 0; hop <= 5; ++hop) {
            int code;
            if (!WebInstaller.allowed(url)) {
                throw new IOException("refused host " + url.getHost());
            }
            HttpURLConnection connection = (HttpURLConnection)url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(20000);
            connection.setInstanceFollowRedirects(false);
            if (this.userAgent != null) {
                connection.setRequestProperty("User-Agent", this.userAgent);
            }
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
                throw new IOException("answer " + code + " from " + url.getHost());
            }
            url = new URL(url, next);
        }
        throw new IOException("too many redirects");
    }

    static boolean allowed(URL url) {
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

    private static byte[] read(HttpURLConnection connection, int limit) throws IOException {
        try (InputStream in = connection.getInputStream();){
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            while ((n = in.read(buffer)) != -1) {
                if (out.size() + n > limit) {
                    throw new IOException("answer too large");
                }
                out.write(buffer, 0, n);
            }
            byte[] byArray = out.toByteArray();
            return byArray;
        }
    }

    private static String sha512(File file) {
        String string;
        FileInputStream in = new FileInputStream(file);
        try {
            int n;
            MessageDigest digest = MessageDigest.getInstance("SHA-512");
            byte[] buffer = new byte[65536];
            while ((n = ((InputStream)in).read(buffer)) != -1) {
                digest.update(buffer, 0, n);
            }
            string = WebInstaller.hex(digest.digest());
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

    static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            out.append(Character.forDigit(b >> 4 & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return out.toString();
    }

    static interface Source {
        public String url() throws Exception;
    }

    static final class Corrupt
    extends Exception {
        Corrupt() {
            super("sha512 mismatch");
        }
    }

    static final class Unwritable
    extends Exception {
        Unwritable(Throwable cause) {
            super(cause);
        }
    }
}

