/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.actions;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import net.millida.core.http.FallbackTls;

public final class ActionsPackStore {
    static final String URL = "https://cdn.fabiapps.us.ci/mod/actions/millida-actions-13d8ff26.zip";
    static final String SHA256 = "13d8ff263eaeba36cda365f7dee1d0343b57519333eedd5c562bdc191286ebb6";
    static final long SIZE = 42598977L;
    private static final String PREFIX = "millida-actions-";
    private static final String HOST_SUFFIX = ".fabiapps.us.ci";
    private final File folder;
    private final String userAgent;
    private final String url;
    private final String sha256;
    private final long size;
    private volatile State state;
    private volatile float progress;

    public ActionsPackStore(File folder, String userAgent) {
        this(folder, userAgent, URL, SHA256, 42598977L);
    }

    ActionsPackStore(File folder, String userAgent, String url, String sha256, long size) {
        this.folder = folder;
        this.userAgent = userAgent;
        this.url = url;
        this.sha256 = sha256;
        this.size = size;
        this.state = this.file().length() == size ? State.READY : State.MISSING;
    }

    public File file() {
        return new File(this.folder, PREFIX + this.sha256.substring(0, 8) + ".zip");
    }

    public State state() {
        return this.state;
    }

    public float progress() {
        return this.progress;
    }

    public boolean ready() {
        return this.state == State.READY && this.file().length() == this.size;
    }

    public synchronized void request() {
        if (this.state == State.DOWNLOADING || this.ready()) {
            return;
        }
        this.state = State.DOWNLOADING;
        this.progress = 0.0f;
        Thread worker = new Thread(new Runnable(){

            @Override
            public void run() {
                try {
                    ActionsPackStore.this.fetch();
                    ActionsPackStore.this.removeOthers();
                    ActionsPackStore.this.progress = 1.0f;
                    ActionsPackStore.this.state = State.READY;
                }
                catch (Throwable failed) {
                    ActionsPackStore.this.state = State.FAILED;
                }
            }
        }, "millida-actions-pack");
        worker.setDaemon(true);
        worker.start();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void fetch() throws IOException, NoSuchAlgorithmException {
        if (!this.folder.isDirectory() && !this.folder.mkdirs()) {
            throw new IOException("cannot create " + this.folder);
        }
        File part = new File(this.folder, this.file().getName() + ".part");
        HttpURLConnection connection = (HttpURLConnection)new URL(this.url).openConnection();
        FallbackTls.apply(connection);
        try {
            connection.setConnectTimeout(15000);
            connection.setReadTimeout(30000);
            connection.setRequestProperty("User-Agent", this.userAgent);
            if (connection.getResponseCode() != 200) {
                throw new IOException("HTTP " + connection.getResponseCode());
            }
            if (!ActionsPackStore.trusted(connection.getURL())) {
                throw new IOException("redirected away from FabiClient: " + connection.getURL().getHost());
            }
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            long read = 0L;
            InputStream in = connection.getInputStream();
            FileOutputStream out = new FileOutputStream(part);
            try {
                int n;
                byte[] buffer = new byte[65536];
                while ((n = in.read(buffer)) > 0) {
                    if ((read += (long)n) > this.size) {
                        throw new IOException("the pack is larger than expected");
                    }
                    digest.update(buffer, 0, n);
                    ((OutputStream)out).write(buffer, 0, n);
                    this.progress = (float)read / (float)this.size;
                }
            }
            finally {
                ((OutputStream)out).close();
                in.close();
            }
            if (read != this.size || !ActionsPackStore.hex(digest.digest()).equals(this.sha256)) {
                throw new IOException("the pack does not match its sum");
            }
            File target = this.file();
            if (target.exists() && !target.delete() || !part.renameTo(target)) {
                throw new IOException("cannot place " + target);
            }
        }
        finally {
            connection.disconnect();
            if (part.exists() && !part.delete()) {
                part.deleteOnExit();
            }
        }
    }

    static boolean trusted(URL at) {
        String host = at.getHost().toLowerCase(Locale.ROOT);
        return "https".equals(at.getProtocol()) && (host.endsWith(HOST_SUFFIX) || host.equals("fabiapps.us.ci"));
    }

    private void removeOthers() {
        File[] files = this.folder.listFiles();
        if (files == null) {
            return;
        }
        String keep = this.file().getName();
        for (File each : files) {
            if (!each.getName().startsWith(PREFIX) || each.getName().equals(keep) || each.delete()) continue;
            each.deleteOnExit();
        }
    }

    private static String hex(byte[] bytes) {
        StringBuilder out = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            out.append(Character.forDigit(b >> 4 & 0xF, 16)).append(Character.forDigit(b & 0xF, 16));
        }
        return out.toString();
    }

    public static enum State {
        MISSING,
        DOWNLOADING,
        READY,
        FAILED;

    }
}

