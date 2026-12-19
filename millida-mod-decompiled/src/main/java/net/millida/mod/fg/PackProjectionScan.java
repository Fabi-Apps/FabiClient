/*
 * Decompiled with CFR 0.152.
 */
package net.millida.mod.fg;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitOption;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.Locale;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.millida.mod.fg.Fg;
import net.millida.mod.fg.IrisCompat;

public final class PackProjectionScan {
    private static final Pattern DIAGONAL_PROJECT = Pattern.compile("vec4\\s*\\(\\s*(\\w+)\\s*\\[\\s*0\\s*\\]\\s*\\.\\s*x\\s*,\\s*\\1\\s*\\[\\s*1\\s*\\]\\s*\\.\\s*y\\s*,\\s*\\1\\s*\\[\\s*2\\s*\\]\\s*\\.\\s*zw\\s*\\)\\s*\\*\\s*\\w+\\s*\\.\\s*xyzz");
    private static final long BYTE_BUDGET = 0x1000000L;
    private static String cachedPack;
    private static boolean cachedResult;

    private PackProjectionScan() {
    }

    public static boolean dropsOffCenterProjection() {
        if (!IrisCompat.isShaderPackInUse()) {
            return false;
        }
        String pack = IrisCompat.getCurrentShaderPackName();
        if (pack == null) {
            return false;
        }
        if (!pack.equals(cachedPack)) {
            cachedPack = pack;
            cachedResult = PackProjectionScan.scan(pack);
            Fg.LOGGER.info(cachedResult ? "FabiClient FG: \u043f\u0430\u043a {} \u0441\u0442\u0430\u0432\u0438\u0442 \u0432\u0435\u0440\u0448\u0438\u043d\u044b \u0443\u0440\u0435\u0437\u0430\u043d\u043d\u043e\u0439 \u043f\u0440\u043e\u0435\u043a\u0446\u0438\u0435\u0439 (m20/m21 \u043e\u0442\u0431\u0440\u043e\u0448\u0435\u043d\u044b) -- \u0434\u0436\u0438\u0442\u0442\u0435\u0440 \u043f\u0435\u0440\u0435\u0434\u0430\u0451\u0442\u0441\u044f \u0442\u043e\u043b\u044c\u043a\u043e \u0441\u0434\u0432\u0438\u0433\u043e\u043c \u043c\u0430\u0442\u0440\u0438\u0446\u044b \u0432\u0438\u0434\u0430, \u043f\u0440\u043e\u0435\u043a\u0446\u0438\u044f \u0431\u0435\u0437 \u043d\u0435\u0433\u043e" : "FabiClient FG: \u043f\u0430\u043a {} \u043f\u0440\u0438\u043c\u0435\u043d\u044f\u0435\u0442 \u043f\u0440\u043e\u0435\u043a\u0446\u0438\u044e \u0446\u0435\u043b\u0438\u043a\u043e\u043c -- \u0434\u0436\u0438\u0442\u0442\u0435\u0440 \u0442\u043e\u043b\u044c\u043a\u043e \u0432 \u043f\u0440\u043e\u0435\u043a\u0446\u0438\u0438", (Object)pack);
        }
        return cachedResult;
    }

    /*
     * Enabled aggressive block sorting
     * Enabled unnecessary exception pruning
     * Enabled aggressive exception aggregation
     */
    private static boolean scan(String pack) {
        try {
            Path dir = IrisCompat.getShaderpacksDirectory();
            if (dir == null) {
                return false;
            }
            Path path = dir.resolve(pack);
            long[] budget = new long[]{0x1000000L};
            if (Files.isDirectory(path, new LinkOption[0])) {
                try (Stream<Path> files = Files.walk(path, new FileVisitOption[0]);){
                    boolean var18 = files.filter(p -> PackProjectionScan.isShaderSource(p.toString())).anyMatch(p -> {
                        try {
                            if (budget[0] <= 0L) {
                                return false;
                            }
                            byte[] bytesx = Files.readAllBytes(p);
                            budget[0] = budget[0] - (long)bytesx.length;
                            return DIAGONAL_PROJECT.matcher(new String(bytesx, StandardCharsets.UTF_8)).find();
                        }
                        catch (Exception var3x) {
                            return false;
                        }
                    });
                    return var18;
                }
            }
            if (!Files.isRegularFile(path, new LinkOption[0])) return false;
            try (ZipFile zip = new ZipFile(path.toFile());){
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    if (budget[0] <= 0L) return false;
                    ZipEntry e = entries.nextElement();
                    if (e.isDirectory() || !PackProjectionScan.isShaderSource(e.getName())) continue;
                    InputStream in = zip.getInputStream(e);
                    try {
                        byte[] bytes = in.readAllBytes();
                        budget[0] = budget[0] - (long)bytes.length;
                        if (!DIAGONAL_PROJECT.matcher(new String(bytes, StandardCharsets.UTF_8)).find()) continue;
                        boolean bl = true;
                        return bl;
                    }
                    finally {
                        if (in == null) continue;
                        in.close();
                    }
                }
                return false;
            }
        }
        catch (Throwable var16) {
            Fg.LOGGER.warn("FabiClient FG: \u043d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043f\u0440\u043e\u0441\u043c\u043e\u0442\u0440\u0435\u0442\u044c \u0438\u0441\u0445\u043e\u0434\u043d\u0438\u043a\u0438 \u043f\u0430\u043a\u0430 {}", (Object)pack, (Object)var16);
        }
        return false;
    }

    private static boolean isShaderSource(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        return n.endsWith(".glsl") || n.endsWith(".vsh") || n.endsWith(".fsh") || n.endsWith(".gsh") || n.endsWith(".csh");
    }
}

