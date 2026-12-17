/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.telemetry;

import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.attribute.FileAttribute;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import net.millida.core.MillidaSettings;
import net.millida.core.http.FallbackTls;
import net.millida.core.platform.ExitHooks;
import net.millida.core.platform.Platform;
import net.millida.core.selftest.SelfTest;
import net.millida.core.telemetry.BridgeInfo;
import net.millida.core.telemetry.LoaderInfo;
import net.millida.core.telemetry.ModTelemetry;
import net.millida.core.telemetry.SessionFacts;

public final class TelemetrySender {
    static final long FIRST_AFTER_MILLIS = 180000L;
    static final long INTERVAL_MILLIS = 900000L;
    static final int MAX_SENDS = 24;
    static final int MAX_BODY = 16384;
    private static final int TIMEOUT_MILLIS = 4000;
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private final Platform platform;
    private final MillidaSettings settings;
    private final String sessionId = UUID.randomUUID().toString();
    private final String installId;
    private final AtomicBoolean busy = new AtomicBoolean();
    private final long createdAt;
    private long nextAt;
    private int sent;
    private int sentChanges = -1;
    private boolean closed;

    public TelemetrySender(Platform platform, MillidaSettings settings) {
        this.platform = platform;
        this.settings = settings;
        this.createdAt = System.currentTimeMillis();
        this.nextAt = this.createdAt + 180000L;
        this.installId = TelemetrySender.enabled(settings) ? TelemetrySender.installId(platform.dataDir()) : null;
    }

    public static boolean enabled(MillidaSettings settings) {
        if (settings != null && !settings.telemetryEnabled()) {
            return false;
        }
        String property = System.getProperty("millida.telemetry");
        if (property != null && TelemetrySender.isOff(property)) {
            return false;
        }
        String env = System.getenv("MILLIDA_TELEMETRY");
        return env == null || !TelemetrySender.isOff(env);
    }

    static boolean isOff(String value) {
        String v = value.trim().toLowerCase(Locale.ROOT);
        return v.equals("0") || v.equals("false") || v.equals("off") || v.equals("no");
    }

    static String installId(Path dataDir) {
        if (dataDir == null) {
            return null;
        }
        Path file = dataDir.resolve("telemetry-id");
        try {
            String known;
            if (Files.isRegularFile(file, new LinkOption[0]) && (known = new String(Files.readAllBytes(file), UTF8).trim()).matches("[0-9a-f-]{36}")) {
                return known;
            }
            String fresh = UUID.randomUUID().toString();
            Files.createDirectories(dataDir, new FileAttribute[0]);
            Files.write(file, fresh.getBytes(UTF8), new OpenOption[0]);
            return fresh;
        }
        catch (Exception e) {
            return null;
        }
    }

    public void tick(long now) {
        if (this.closed || now < this.nextAt) {
            return;
        }
        this.nextAt = now + 900000L;
        if (!TelemetrySender.enabled(this.settings) || this.sent >= 24) {
            return;
        }
        int changes = ModTelemetry.get().changes();
        if (changes == this.sentChanges && this.sent > 0) {
            return;
        }
        final int at = changes;
        final long takenAt = now;
        final int seq = this.sent + 1;
        if (!this.busy.compareAndSet(false, true)) {
            return;
        }
        try {
            this.platform.scheduler().runOffThread(new Runnable(){

                @Override
                public void run() {
                    try {
                        String body = TelemetrySender.this.body(takenAt, false, seq);
                        if (body != null && TelemetrySender.this.post(body)) {
                            TelemetrySender.this.sentChanges = at;
                        }
                    }
                    finally {
                        TelemetrySender.this.busy.set(false);
                    }
                }
            });
            ++this.sent;
        }
        catch (RuntimeException e) {
            this.busy.set(false);
        }
    }

    public void close() {
        if (this.closed) {
            return;
        }
        this.closed = true;
        if (!TelemetrySender.enabled(this.settings) || this.sent >= 25) {
            return;
        }
        long now = System.currentTimeMillis();
        if (this.sent == 0 && now - this.createdAt < 30000L && ModTelemetry.get().changes() == 0) {
            return;
        }
        String body = this.body(now, true, this.sent + 1);
        if (body != null) {
            this.post(body);
        }
    }

    public void closeOnShutdown() {
        ExitHooks.add("millida-telemetry-exit", new Runnable(){

            @Override
            public void run() {
                TelemetrySender.this.close();
            }
        });
    }

    String body(long now, boolean last, int seq) {
        LinkedHashMap<String, Object> session = new LinkedHashMap<String, Object>();
        session.put("v", 1);
        session.put("sessionId", this.sessionId);
        session.put("installId", this.installId);
        session.put("seq", seq);
        session.put("final", last);
        session.put("mod", this.platform.modVersion());
        session.put("mc", this.platform.gameVersion());
        session.put("loader", this.platform.loaderName());
        session.put("loaderVersion", LoaderInfo.version(this.platform.loaderName()));
        session.put("bridge", BridgeInfo.id(this.platform.loaderName(), this.platform.gameVersion()));
        session.put("java", System.getProperty("java.version"));
        session.put("os", LoaderInfo.os());
        session.put("launcher", this.settings.hasToken());
        ModTelemetry.renderer(this.platform.loaderName());
        ModTelemetry.environment(SessionFacts.collect(this.gameDir(), this.platform.loaderName()));
        String json = ModTelemetry.get().toJson(session, now);
        return json.length() > 16384 ? null : json;
    }

    private Path gameDir() {
        Path config = this.platform.configFile();
        Path configDir = config == null ? null : config.getParent();
        return configDir == null ? null : configDir.getParent();
    }

    String endpoint() {
        boolean local;
        String root = this.settings.apiRoot();
        if (root == null) {
            return null;
        }
        boolean bl = local = SelfTest.active() && root.startsWith("http://127.0.0.1:");
        if (!root.startsWith("https://") && !local) {
            return null;
        }
        return (root.endsWith("/") ? root.substring(0, root.length() - 1) : root) + "/launcher/mod-telemetry";
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private boolean post(String body) {
        String target = this.endpoint();
        if (target == null) {
            return false;
        }
        HttpURLConnection connection = null;
        try {
            InputStream answer;
            connection = (HttpURLConnection)new URL(target).openConnection();
            FallbackTls.apply(connection);
            connection.setRequestMethod("POST");
            connection.setConnectTimeout(4000);
            connection.setReadTimeout(4000);
            connection.setInstanceFollowRedirects(false);
            connection.setDoOutput(true);
            connection.setRequestProperty("content-type", "application/json");
            connection.setRequestProperty("user-agent", "MillidaMod/" + this.platform.modVersion());
            try (OutputStream out = connection.getOutputStream();){
                out.write(body.getBytes(UTF8));
            }
            int status = connection.getResponseCode();
            InputStream inputStream = answer = status < 400 ? connection.getInputStream() : connection.getErrorStream();
            if (answer != null) {
                answer.close();
            }
            boolean bl = status >= 200 && status < 300;
            return bl;
        }
        catch (Exception e) {
            boolean bl = false;
            return bl;
        }
        finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}

