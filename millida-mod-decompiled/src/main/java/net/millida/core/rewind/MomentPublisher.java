/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.rewind;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.Locale;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import net.millida.core.http.HttpTransport;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.rewind.ClipEdit;

public final class MomentPublisher {
    public static final int MAX_SECONDS = 60;
    public static final long MAX_BYTES = 0x3200000L;
    public static final int WHOLE = -1;
    private static volatile Api api;
    private static volatile Executor background;
    private static final AtomicBoolean BUSY;

    private MomentPublisher() {
    }

    public static void install(Api network, Executor executor) {
        api = network;
        background = executor;
    }

    public static boolean ready() {
        return api != null && background != null;
    }

    public static String modeOf(String serverAddress) {
        String host;
        String string = host = serverAddress == null ? "" : serverAddress.toLowerCase(Locale.ROOT);
        if (host.contains("bedwars") || host.contains("bw.")) {
            return "bedwars";
        }
        if (host.contains("skywars") || host.contains("sw.")) {
            return "skywars";
        }
        return "pvp";
    }

    public static String kindOf(String clipName) {
        String name;
        String string = name = clipName == null ? "" : clipName.toLowerCase(Locale.ROOT);
        if (name.contains("\u0443\u0431\u0438\u0439\u0441\u0442\u0432") || name.contains("kill")) {
            return "kill";
        }
        if (name.contains("\u0441\u043c\u0435\u0440\u0442") || name.contains("death")) {
            return "death";
        }
        return "manual";
    }

    public static String titleOf(File clip) {
        String name = clip.getName().replaceAll("(?i)\\.(mov|mp4)$", "").trim();
        return name.length() > 80 ? name.substring(0, 80) : (name.isEmpty() ? "Moment" : name);
    }

    public static String uploadBody(String title, String mode, String kind, int seconds, long bytes, String sha256, String contentType) {
        return "{\"title\":\"" + Json.escape(title) + "\",\"mode\":\"" + mode + "\",\"kind\":\"" + kind + "\",\"seconds\":" + seconds + ",\"bytes\":" + bytes + ",\"sha256\":\"" + sha256 + "\",\"contentType\":\"" + contentType + "\"}";
    }

    public static Result resultOf(int status, String body) {
        if (status == 401) {
            return Result.SIGN_IN;
        }
        String code = "";
        try {
            code = Json.parse(body == null ? "{}" : body).get("code").asString("");
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
        if ("MOMENT_DAILY_LIMIT".equals(code)) {
            return Result.DAILY_LIMIT;
        }
        if ("MOMENT_NO_NICK".equals(code)) {
            return Result.NO_NICK;
        }
        if ("MOMENT_TOO_LARGE".equals(code)) {
            return Result.TOO_BIG;
        }
        return Result.FAILED;
    }

    public static void publish(File clip, int seconds, String mode, String kind, Done done) {
        MomentPublisher.publish(clip, -1, -1, 1.0f, seconds, mode, kind, done);
    }

    public static void publish(final File clip, final int from, final int to, final float speed, final int seconds, final String mode, final String kind, final Done done) {
        boolean whole;
        final Api network = api;
        Executor executor = background;
        if (network == null || executor == null) {
            done.done(Result.FAILED);
            return;
        }
        if (!network.signedIn()) {
            done.done(Result.SIGN_IN);
            return;
        }
        if (seconds > 60) {
            done.done(Result.TOO_LONG);
            return;
        }
        boolean bl = whole = from < 0;
        if (clip == null || !clip.isFile() || whole && clip.length() > 0x3200000L) {
            done.done(clip != null && whole && clip.length() > 0x3200000L ? Result.TOO_BIG : Result.FAILED);
            return;
        }
        if (!BUSY.compareAndSet(false, true)) {
            return;
        }
        try {
            executor.execute(new Runnable(){

                @Override
                public void run() {
                    Result result;
                    try {
                        result = whole ? MomentPublisher.upload(network, clip, MomentPublisher.titleOf(clip), Math.max(1, seconds), mode, kind) : MomentPublisher.uploadPiece(network, clip, from, to, speed, Math.max(1, seconds), mode, kind);
                    }
                    finally {
                        BUSY.set(false);
                    }
                    done.done(result);
                }
            });
        }
        catch (RuntimeException rejected) {
            BUSY.set(false);
            done.done(Result.FAILED);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static Result uploadPiece(Api network, File clip, int from, int to, float speed, int seconds, String mode, String kind) {
        File piece = null;
        try {
            piece = File.createTempFile("millida-moment-", ".mov");
            ClipEdit.cutInto(clip, piece, from, to, speed);
            if (piece.length() > 0x3200000L) {
                Result result = Result.TOO_BIG;
                return result;
            }
            Result result = MomentPublisher.upload(network, piece, MomentPublisher.titleOf(clip), seconds, mode, kind);
            return result;
        }
        catch (IOException | RuntimeException failed) {
            Result result = Result.FAILED;
            return result;
        }
        finally {
            if (piece != null && piece.exists() && !piece.delete()) {
                piece.deleteOnExit();
            }
        }
    }

    static Result upload(Api network, File clip, String title, int seconds, String mode, String kind) {
        try {
            String type = clip.getName().toLowerCase(Locale.ROOT).endsWith(".mp4") ? "video/mp4" : "video/quicktime";
            HttpTransport.Reply start = network.post("/moments/uploads", MomentPublisher.uploadBody(title, mode, kind, seconds, clip.length(), MomentPublisher.sha256(clip), type));
            if (!start.success()) {
                return MomentPublisher.resultOf(start.status(), start.body());
            }
            JsonValue reply = Json.parse(start.body());
            String id = reply.get("id").asString("");
            String url = reply.get("upload").get("url").asString("");
            if (id.isEmpty() || !url.startsWith("https://") || !MomentPublisher.put(url, clip, type)) {
                return Result.FAILED;
            }
            HttpTransport.Reply finish = network.post("/moments/" + id + "/finish", "{}");
            return finish.success() ? Result.OK : Result.FAILED;
        }
        catch (IOException | RuntimeException | GeneralSecurityException failed) {
            return Result.FAILED;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static String sha256(File file) throws IOException, GeneralSecurityException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (FileInputStream in = new FileInputStream(file);){
            int read;
            byte[] buffer = new byte[65536];
            while ((read = ((InputStream)in).read(buffer)) > 0) {
                digest.update(buffer, 0, read);
            }
        }
        StringBuilder hex = new StringBuilder();
        for (byte each : digest.digest()) {
            hex.append(String.format(Locale.ROOT, "%02x", each & 0xFF));
        }
        return hex.toString();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static boolean put(String url, File file, String type) throws IOException {
        HttpURLConnection connection = (HttpURLConnection)new URL(url).openConnection();
        try {
            connection.setRequestMethod("PUT");
            connection.setDoOutput(true);
            connection.setInstanceFollowRedirects(false);
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(120000);
            connection.setRequestProperty("content-type", type);
            connection.setFixedLengthStreamingMode(file.length());
            try (FileInputStream in = new FileInputStream(file);
                 OutputStream out = connection.getOutputStream();){
                int read;
                byte[] buffer = new byte[65536];
                while ((read = ((InputStream)in).read(buffer)) > 0) {
                    out.write(buffer, 0, read);
                }
            }
            int status = connection.getResponseCode();
            boolean bl = status >= 200 && status < 300;
            return bl;
        }
        finally {
            connection.disconnect();
        }
    }

    static {
        BUSY = new AtomicBoolean();
    }

    public static interface Api {
        public HttpTransport.Reply post(String var1, String var2);

        public boolean signedIn();
    }

    public static enum Result {
        OK,
        SIGN_IN,
        TOO_LONG,
        TOO_BIG,
        DAILY_LIMIT,
        NO_NICK,
        FAILED;

    }

    public static interface Done {
        public void done(Result var1);
    }
}

