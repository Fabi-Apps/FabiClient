/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.platform;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLDecoder;
import java.security.CodeSource;
import java.util.Locale;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class Resources {
    private static volatile File ownJar;
    private static volatile boolean jarLooked;

    private Resources() {
    }

    public static InputStream open(String path) {
        if (path == null || path.isEmpty()) {
            return null;
        }
        String absolute = path.startsWith("/") ? path : "/" + path;
        String relative = absolute.substring(1);
        InputStream in = Resources.class.getResourceAsStream(absolute);
        if (in != null) {
            return in;
        }
        ClassLoader context = Thread.currentThread().getContextClassLoader();
        if (context != null && (in = context.getResourceAsStream(relative)) != null) {
            return in;
        }
        in = ClassLoader.getSystemResourceAsStream(relative);
        if (in != null) {
            return in;
        }
        return Resources.fromOwnJar(relative);
    }

    /*
     * Enabled aggressive exception aggregation
     */
    private static InputStream fromOwnJar(String relative) {
        File jar = Resources.ownJar();
        if (jar == null) {
            return null;
        }
        if (jar.isDirectory()) {
            File file = new File(jar, relative);
            try {
                return file.isFile() ? new FileInputStream(file) : null;
            }
            catch (IOException unreadable) {
                return null;
            }
        }
        try (ZipFile zip = new ZipFile(jar);){
            ByteArrayInputStream byteArrayInputStream;
            block20: {
                ZipEntry entry = zip.getEntry(relative);
                if (entry == null) {
                    InputStream inputStream = null;
                    return inputStream;
                }
                InputStream in = zip.getInputStream(entry);
                try {
                    int read;
                    ByteArrayOutputStream out = new ByteArrayOutputStream();
                    byte[] buffer = new byte[8192];
                    while ((read = in.read(buffer)) > 0) {
                        out.write(buffer, 0, read);
                    }
                    byteArrayInputStream = new ByteArrayInputStream(out.toByteArray());
                    if (in == null) break block20;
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
            return byteArrayInputStream;
        }
        catch (IOException unreadable) {
            return null;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static File ownJar() {
        if (jarLooked) {
            return ownJar;
        }
        Class<Resources> clazz = Resources.class;
        synchronized (Resources.class) {
            if (!jarLooked) {
                ownJar = Resources.locate();
                jarLooked = true;
            }
            // ** MonitorExit[var0] (shouldn't be in output)
            return ownJar;
        }
    }

    private static File locate() {
        try {
            URL location;
            CodeSource source = Resources.class.getProtectionDomain().getCodeSource();
            URL uRL = location = source == null ? null : source.getLocation();
            if (location != null) {
                File file;
                String text = URLDecoder.decode(location.getPath(), "UTF-8");
                int bang = text.indexOf("!/");
                if (bang >= 0) {
                    text = text.substring(0, bang);
                }
                if (text.startsWith("file:")) {
                    text = text.substring("file:".length());
                }
                if ((file = new File(text)).exists()) {
                    return file;
                }
            }
        }
        catch (IOException | RuntimeException unknown) {
            return Resources.modsFolderJar();
        }
        return Resources.modsFolderJar();
    }

    private static File modsFolderJar() {
        File[] files = new File(System.getProperty("user.dir", "."), "mods").listFiles();
        if (files == null) {
            return null;
        }
        for (File file : files) {
            String name = file.getName().toLowerCase(Locale.ROOT);
            if (!file.isFile() || !name.startsWith("millida-mod-") || !name.endsWith(".jar")) continue;
            return file;
        }
        return null;
    }
}

