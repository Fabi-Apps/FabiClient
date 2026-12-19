/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class PowerState {
    static final long REFRESH_MILLIS = 30000L;
    private static final long NEVER = Long.MIN_VALUE;
    static final long PMSET_TIMEOUT_MILLIS = 3000L;
    private static final PowerState CLIENT = new PowerState();
    private final AtomicBoolean reading = new AtomicBoolean();
    private volatile Supply supply = Supply.UNKNOWN;
    private volatile long readAt = Long.MIN_VALUE;
    private volatile boolean oshiMissing;

    PowerState() {
    }

    public static PowerState client() {
        return CLIENT;
    }

    public boolean onBattery(long now) {
        if ((this.readAt == Long.MIN_VALUE || now - this.readAt >= 30000L) && this.reading.compareAndSet(false, true)) {
            this.readAt = now;
            Thread worker = new Thread(new Runnable(){

                @Override
                public void run() {
                    try {
                        PowerState.this.supply = PowerState.this.read();
                    }
                    finally {
                        PowerState.this.reading.set(false);
                    }
                }
            }, "FabiClient power state");
            worker.setDaemon(true);
            worker.start();
        }
        return this.supply == Supply.BATTERY;
    }

    Supply read() {
        Supply viaOshi;
        Supply supply = viaOshi = this.oshiMissing ? Supply.UNKNOWN : this.oshi();
        if (viaOshi != Supply.UNKNOWN) {
            return viaOshi;
        }
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        if (os.contains("linux")) {
            return PowerState.linux(new File("/sys/class/power_supply"));
        }
        if (os.contains("mac")) {
            return PowerState.pmset();
        }
        return Supply.UNKNOWN;
    }

    private Supply oshi() {
        try {
            Class<?> info = Class.forName("oshi.SystemInfo");
            Object hardware = info.getMethod("getHardware", new Class[0]).invoke(info.getConstructor(new Class[0]).newInstance(new Object[0]), new Object[0]);
            Object sources = hardware.getClass().getMethod("getPowerSources", new Class[0]).invoke(hardware, new Object[0]);
            Object[] all = sources instanceof List ? ((List)sources).toArray() : (sources instanceof Object[] ? (Object[])sources : new Object[]{});
            return PowerState.fromSources(all);
        }
        catch (ClassNotFoundException absent) {
            this.oshiMissing = true;
            return Supply.UNKNOWN;
        }
        catch (LinkageError | ReflectiveOperationException | RuntimeException unreadable) {
            return Supply.UNKNOWN;
        }
    }

    private static Supply fromSources(Object[] sources) throws ReflectiveOperationException {
        boolean anyBattery = false;
        for (Object source : sources) {
            Boolean online = PowerState.flag(source, "isPowerOnLine");
            if (online != null && online.booleanValue()) {
                return Supply.MAINS;
            }
            Boolean discharging = PowerState.flag(source, "isDischarging");
            anyBattery |= discharging != null && discharging != false;
        }
        return anyBattery ? Supply.BATTERY : (sources.length == 0 ? Supply.UNKNOWN : Supply.MAINS);
    }

    private static Boolean flag(Object source, String name) throws ReflectiveOperationException {
        Method method;
        try {
            method = source.getClass().getMethod(name, new Class[0]);
        }
        catch (NoSuchMethodException olderOshi) {
            return null;
        }
        Object value = method.invoke(source, new Object[0]);
        return value instanceof Boolean ? (Boolean)value : null;
    }

    static Supply linux(File root) {
        File[] supplies = root.listFiles();
        if (supplies == null || supplies.length == 0) {
            return Supply.UNKNOWN;
        }
        boolean adapterOffline = false;
        boolean batterySeen = false;
        boolean discharging = false;
        for (File each : supplies) {
            String type = PowerState.line(new File(each, "type"));
            if ("Mains".equalsIgnoreCase(type) || "USB".equalsIgnoreCase(type)) {
                if ("1".equals(PowerState.line(new File(each, "online")))) {
                    return Supply.MAINS;
                }
                adapterOffline = true;
                continue;
            }
            if (!"Battery".equalsIgnoreCase(type)) continue;
            batterySeen = true;
            discharging |= "Discharging".equalsIgnoreCase(PowerState.line(new File(each, "status")));
        }
        if (discharging || adapterOffline && batterySeen) {
            return Supply.BATTERY;
        }
        return batterySeen ? Supply.MAINS : Supply.UNKNOWN;
    }

    private static String line(File file) {
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            return new String(bytes, StandardCharsets.UTF_8).trim();
        }
        catch (IOException | RuntimeException unreadable) {
            return null;
        }
    }

    private static Supply pmset() {
        Process process = null;
        try {
            process = new ProcessBuilder("pmset", "-g", "batt").redirectErrorStream(true).start();
            String first = PowerState.firstLine(process.getInputStream());
            if (!process.waitFor(3000L, TimeUnit.MILLISECONDS)) {
                Supply supply = Supply.UNKNOWN;
                return supply;
            }
            Supply supply = PowerState.pmsetLine(first);
            return supply;
        }
        catch (IOException unreadable) {
            Supply supply = Supply.UNKNOWN;
            return supply;
        }
        catch (InterruptedException stopped) {
            Thread.currentThread().interrupt();
            Supply supply = Supply.UNKNOWN;
            return supply;
        }
        finally {
            if (process != null) {
                process.destroy();
            }
        }
    }

    static Supply pmsetLine(String line) {
        if (line == null) {
            return Supply.UNKNOWN;
        }
        if (line.contains("'Battery Power'")) {
            return Supply.BATTERY;
        }
        return line.contains("'AC Power'") ? Supply.MAINS : Supply.UNKNOWN;
    }

    private static String firstLine(InputStream in) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        return reader.readLine();
    }

    public static enum Supply {
        MAINS,
        BATTERY,
        UNKNOWN;

    }
}

