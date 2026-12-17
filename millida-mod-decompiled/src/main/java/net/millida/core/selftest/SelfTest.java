/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.selftest;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.millida.core.json.Json;

public final class SelfTest {
    private static final Charset UTF8 = Charset.forName("UTF-8");
    private static volatile File dir = SelfTest.resolve();
    private static volatile boolean hideFigure;
    private static volatile int[] stage;
    private static volatile Runnable beforeQuit;
    private static final Map<String, AtomicInteger> hits;
    private static final Map<String, Map<String, Object>> previews;

    private SelfTest() {
    }

    static File resolve() {
        String raw = System.getProperty("millida.selftest");
        if (raw == null || raw.trim().isEmpty()) {
            raw = System.getenv("MILLIDA_SELFTEST");
        }
        if (raw == null || raw.trim().isEmpty()) {
            return null;
        }
        File folder = new File(raw.trim());
        if (!folder.isDirectory() && !folder.mkdirs()) {
            return null;
        }
        return folder;
    }

    static void activate(File folder) {
        dir = folder;
        hits.clear();
        previews.clear();
        stage = null;
        hideFigure = false;
    }

    public static boolean active() {
        return dir != null;
    }

    public static File dir() {
        return dir;
    }

    public static boolean figureHidden() {
        return hideFigure;
    }

    static void hideFigure(boolean hidden) {
        hideFigure = hidden;
    }

    public static void stage(int[] rect) {
        if (dir == null || rect == null || rect.length < 4) {
            return;
        }
        int[] known = stage;
        if (known == null || known[0] != rect[0] || known[1] != rect[1] || known[2] != rect[2] || known[3] != rect[3]) {
            stage = new int[]{rect[0], rect[1], rect[2], rect[3]};
        }
    }

    static int[] stage() {
        int[] known = stage;
        return known == null ? null : (int[])known.clone();
    }

    public static void hit(String probe) {
        AtomicInteger fresh;
        if (dir == null || probe == null) {
            return;
        }
        AtomicInteger counter = hits.get(probe);
        if (counter == null && (counter = hits.putIfAbsent(probe, fresh = new AtomicInteger())) == null) {
            counter = fresh;
        }
        counter.incrementAndGet();
    }

    static int hits(String probe) {
        AtomicInteger counter = hits.get(probe);
        return counter == null ? 0 : counter.get();
    }

    static Map<String, Integer> hitsSnapshot() {
        TreeMap<String, Integer> out = new TreeMap<String, Integer>();
        for (Map.Entry<String, AtomicInteger> entry : hits.entrySet()) {
            out.put(entry.getKey(), entry.getValue().get());
        }
        return out;
    }

    private static Map<String, Object> previewOf(String where) {
        Map<String, Object> raced;
        Map<String, Object> state = previews.get(where);
        if (state == null && (raced = previews.putIfAbsent(where, state = new ConcurrentHashMap<String, Object>())) != null) {
            state = raced;
        }
        return state;
    }

    private static void put(Map<String, Object> state, String key, Object value) {
        if (value == null) {
            state.remove(key);
        } else {
            state.put(key, value);
        }
    }

    public static void figure(String where, float fill, float entityScale) {
        if (dir == null || where == null) {
            return;
        }
        Map<String, Object> state = SelfTest.previewOf(where);
        SelfTest.put(state, "fill", Float.valueOf(fill));
        SelfTest.put(state, "entityScale", Float.isNaN(entityScale) ? null : Float.valueOf(entityScale));
    }

    public static void view(float yaw, float pitch, float zoom) {
        if (dir == null) {
            return;
        }
        Map<String, Object> state = SelfTest.previewOf("view");
        state.put("yaw", Float.valueOf(yaw));
        state.put("pitch", Float.valueOf(pitch));
        state.put("zoom", Float.valueOf(zoom));
    }

    public static void cursor(String where, float dx, float dy) {
        if (dir == null || where == null) {
            return;
        }
        Map<String, Object> state = SelfTest.previewOf(where);
        state.put("cursorDx", Float.valueOf(dx));
        state.put("cursorDy", Float.valueOf(dy));
        state.put("gameTiltDeg", Float.valueOf((float)Math.atan(dy / 40.0f) * 20.0f));
        state.put("gameTurnDeg", Float.valueOf((float)Math.atan(dx / 40.0f) * 20.0f));
    }

    public static void value(String where, String key, float value) {
        if (dir == null || where == null || key == null) {
            return;
        }
        SelfTest.previewOf(where).put(key, Float.valueOf(value));
    }

    static Map<String, Map<String, Object>> previewsSnapshot() {
        TreeMap<String, Map<String, Object>> out = new TreeMap<String, Map<String, Object>>();
        for (Map.Entry<String, Map<String, Object>> entry : previews.entrySet()) {
            out.put(entry.getKey(), new TreeMap<String, Object>(entry.getValue()));
        }
        return out;
    }

    public static void beforeQuit(Runnable action) {
        beforeQuit = action;
    }

    static void runBeforeQuit() {
        Runnable action = beforeQuit;
        if (action != null) {
            try {
                action.run();
            }
            catch (RuntimeException runtimeException) {
                // empty catch block
            }
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void log(String message) {
        File folder = dir;
        if (folder == null || message == null) {
            return;
        }
        String line = new SimpleDateFormat("HH:mm:ss.SSS", Locale.ROOT).format(new Date()) + " " + message + "\n";
        Class<SelfTest> clazz = SelfTest.class;
        synchronized (SelfTest.class) {
            OutputStream out = null;
            try {
                out = new FileOutputStream(new File(folder, "selftest.log"), true);
                out.write(line.getBytes(UTF8));
            }
            catch (Exception exception) {
            }
            finally {
                if (out != null) {
                    try {
                        out.close();
                    }
                    catch (Exception exception) {}
                }
            }
            // ** MonitorExit[var3_3] (shouldn't be in output)
            return;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static void write(String name, String text) {
        File folder = dir;
        if (folder == null) {
            return;
        }
        OutputStream out = null;
        try {
            out = new FileOutputStream(new File(folder, name));
            out.write(text.getBytes(UTF8));
        }
        catch (Exception e) {
            SelfTest.log("\u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b\u0441\u044f " + name + ": " + e);
        }
        finally {
            if (out != null) {
                try {
                    out.close();
                }
                catch (Exception exception) {}
            }
        }
    }

    static String quote(String value) {
        return value == null ? "null" : "\"" + Json.escape(value) + "\"";
    }

    static {
        hits = new ConcurrentHashMap<String, AtomicInteger>();
        previews = new ConcurrentHashMap<String, Map<String, Object>>();
    }
}

