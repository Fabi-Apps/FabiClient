/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.music;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;
import net.millida.core.music.Track;

public final class MusicStore {
    public static final String DEFAULT_BASE = "https://cdn.fabiapps.us.ci/music/";
    public static final String BASE_PROPERTY = "millida.music.base";
    static final int MAX_FILE_BYTES = 0x2800000;
    static final int MAX_CATALOG_BYTES = 524288;
    private final File folder;
    private final String base;

    public MusicStore(File folder, String base) {
        this.folder = folder;
        this.base = base.endsWith("/") ? base : base + "/";
    }

    public static MusicStore at(File dataDir) {
        String custom = System.getProperty(BASE_PROPERTY);
        return new MusicStore(new File(dataDir, "music"), custom == null || custom.isEmpty() ? DEFAULT_BASE : custom);
    }

    public File folder() {
        return this.folder;
    }

    public String catalogText() {
        File saved = new File(this.folder, "catalog.json");
        try {
            byte[] fresh = MusicStore.read(this.base + "catalog.json", 524288);
            this.folder.mkdirs();
            MusicStore.write(saved, fresh);
            return new String(fresh, "UTF-8");
        }
        catch (IOException offline) {
            try {
                return saved.isFile() ? new String(MusicStore.readFile(saved, 524288), "UTF-8") : "";
            }
            catch (IOException unreadable) {
                return "";
            }
        }
    }

    public File fileOf(Track track) {
        return new File(this.folder, track.file.replace('/', File.separatorChar));
    }

    public boolean has(Track track) {
        return this.fileOf(track).isFile();
    }

    public File ensure(Track track) throws IOException {
        File target = this.fileOf(track);
        if (target.isFile()) {
            return target;
        }
        byte[] data = MusicStore.read(this.base + track.file, 0x2800000);
        if (!track.sha.isEmpty() && !MusicStore.sha(data).startsWith(track.sha.toLowerCase(Locale.ROOT))) {
            throw new IOException("checksum differs: " + track.file);
        }
        target.getParentFile().mkdirs();
        MusicStore.write(target, data);
        return target;
    }

    static String sha(byte[] data) throws IOException {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(data);
            StringBuilder out = new StringBuilder();
            for (byte each : digest) {
                out.append(String.format("%02x", each & 0xFF));
            }
            return out.toString();
        }
        catch (NoSuchAlgorithmException impossible) {
            throw new IOException(impossible);
        }
    }

    private static void write(File target, byte[] data) throws IOException {
        File part = new File(target.getPath() + ".part");
        try (FileOutputStream out = new FileOutputStream(part);){
            out.write(data);
        }
        if (!part.renameTo(target)) {
            target.delete();
            if (!part.renameTo(target)) {
                throw new IOException("cannot save " + target);
            }
        }
    }

    private static byte[] readFile(File file, int limit) throws IOException {
        try (FileInputStream in = new FileInputStream(file);){
            byte[] byArray = MusicStore.drain(in, limit);
            return byArray;
        }
    }

    private static byte[] read(String address, int limit) throws IOException {
        if (address.startsWith("file:")) {
            try {
                return MusicStore.readFile(new File(new URI(address)), limit);
            }
            catch (URISyntaxException bad) {
                throw new IOException(bad);
            }
        }
        if (!address.startsWith("https://") && !address.startsWith("http://127.0.0.1")) {
            throw new IOException("not allowed: " + address);
        }
        HttpURLConnection link = (HttpURLConnection)new URL(address).openConnection();
        link.setConnectTimeout(8000);
        link.setReadTimeout(15000);
        link.setRequestProperty("User-Agent", "FabiClientMod/music");
        try {
            byte[] byArray;
            block14: {
                if (link.getResponseCode() != 200) {
                    throw new IOException("status " + link.getResponseCode() + " for " + address);
                }
                InputStream in = link.getInputStream();
                try {
                    byArray = MusicStore.drain(in, limit);
                    if (in == null) break block14;
                }
                catch (Throwable throwable) {
                    if (in != null) {
                        try {
                            in.close();
                        }
                        catch (Throwable throwable2) {
                            throwable.addSuppressed(throwable2);
                        }
                    }
                    throw throwable;
                }
                in.close();
            }
            return byArray;
        }
        finally {
            link.disconnect();
        }
    }

    private static byte[] drain(InputStream in, int limit) throws IOException {
        int count;
        ByteArrayOutputStream out = new ByteArrayOutputStream(65536);
        byte[] chunk = new byte[16384];
        while ((count = in.read(chunk)) > 0) {
            out.write(chunk, 0, count);
            if (out.size() <= limit) continue;
            throw new IOException("too large");
        }
        return out.toByteArray();
    }
}

