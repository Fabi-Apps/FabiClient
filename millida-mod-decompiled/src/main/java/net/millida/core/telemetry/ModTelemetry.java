/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.telemetry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Pattern;
import net.millida.core.hud.media.PerfReport;
import net.millida.core.hud.play.IdleWindow;
import net.millida.core.json.Json;
import net.millida.core.selftest.SelfTest;
import net.millida.core.telemetry.FpsStats;
import net.millida.core.telemetry.LoaderInfo;
import net.millida.core.telemetry.SessionFacts;

public final class ModTelemetry {
    public static final String MODEL = "model";
    public static final String TEXTURE = "texture";
    public static final String RENDER = "render";
    public static final String NETWORK = "network";
    public static final String SKIN = "skin";
    public static final String WARDROBE = "wardrobe";
    public static final String FIGURE = "figure";
    public static final String OTHER = "other";
    static final int MAX_SUBSYSTEMS = 16;
    static final int MAX_STACKS = 8;
    static final int MAX_FRAMES = 5;
    static final int MAX_FACTS = 24;
    static final int MAX_ITEMS = 512;
    static final int MAX_FAILED_IDS = 10;
    static final int MAX_FIGURES = 6;
    static final int MAX_FEATURED = 24;
    private static final Pattern SERVER_ID = Pattern.compile("[A-Za-z0-9_-]{1,64}");
    private static final Pattern NAME = Pattern.compile("[a-z0-9_.-]{1,24}");
    private static final Pattern HOME = Pattern.compile("(?i)([a-z]:\\\\users\\\\|/users/|/home/)[^\\\\/\\s]+");
    private static final Pattern QUERY = Pattern.compile("\\?[^\\s\"']*");
    private static final Pattern UUID_LIKE = Pattern.compile("[0-9a-fA-F]{8}-?[0-9a-fA-F]{4}-?[0-9a-fA-F]{4}-?[0-9a-fA-F]{4}-?[0-9a-fA-F]{12}");
    private static final Pattern BEARER = Pattern.compile("(?i)(bearer|token)[=: ]+[^\\s,;]+");
    private static volatile ModTelemetry current = new ModTelemetry();
    private final long startedAt = System.currentTimeMillis();
    private final Map<String, AtomicInteger> errors = new ConcurrentHashMap<String, AtomicInteger>();
    private final Map<String, StackHead> stacks = new ConcurrentHashMap<String, StackHead>();
    private final Map<String, String> facts = new ConcurrentHashMap<String, String>();
    private final Set<String> worn = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Set<String> failed = Collections.newSetFromMap(new ConcurrentHashMap());
    private final Map<String, Figure> figures = new ConcurrentHashMap<String, Figure>();
    private final Map<String, AtomicInteger> featured = new ConcurrentHashMap<String, AtomicInteger>();
    private final AtomicInteger changes = new AtomicInteger();
    private final FpsStats fps = new FpsStats();
    private volatile Map<String, String> environment = Collections.emptyMap();

    ModTelemetry() {
    }

    public static ModTelemetry get() {
        return current;
    }

    static ModTelemetry reset() {
        current = new ModTelemetry();
        return current;
    }

    public static void error(String subsystem, Throwable error) {
        try {
            current.recordError(subsystem, error);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static void count(String subsystem) {
        try {
            current.bump(subsystem);
        }
        catch (RuntimeException runtimeException) {
            // empty catch block
        }
    }

    public static void fact(String key, String value) {
        ModTelemetry t = current;
        if (key == null || value == null || value.isEmpty()) {
            return;
        }
        String name = key.toLowerCase(Locale.ROOT);
        if (!NAME.matcher(name).matches()) {
            return;
        }
        if (!t.facts.containsKey(name) && t.facts.size() >= 24) {
            return;
        }
        String clean = ModTelemetry.scrub(value, 80);
        String old = t.facts.put(name, clean);
        if (old == null || !old.equals(clean)) {
            t.changes.incrementAndGet();
        }
    }

    public static void fps(int value, boolean inWorld, long now) {
        SessionFacts.gpuOnRenderThread();
        ModTelemetry.current.fps.sample(value, inWorld, now);
        PerfReport.frame(value, inWorld, IdleWindow.throttled(), now);
    }

    static void environment(Map<String, String> facts) {
        ModTelemetry.current.environment = Collections.unmodifiableMap(new LinkedHashMap<String, String>(facts));
    }

    public static void renderer(String loaderName) {
        ModTelemetry t = current;
        if (t.facts.containsKey(RENDER) || t.facts.size() >= 24) {
            return;
        }
        String found = LoaderInfo.renderer(loaderName);
        if (!found.isEmpty()) {
            t.facts.put(RENDER, found);
        }
    }

    public static void worn(String itemId) {
        ModTelemetry t = current;
        if (itemId != null && t.worn.size() < 512 && t.worn.add(itemId)) {
            t.changes.incrementAndGet();
        }
    }

    public static void featured(String event, int slot, String serverId) {
        ModTelemetry t = current;
        if (!"featured_view".equals(event) && !"featured_click".equals(event) && !"featured_join".equals(event) || slot < 1 || slot > 3 || serverId == null || !SERVER_ID.matcher(serverId).matches()) {
            return;
        }
        String key = event + "|" + slot + "|" + serverId;
        AtomicInteger count = t.featured.get(key);
        if (count == null) {
            if (t.featured.size() >= 24) {
                return;
            }
            AtomicInteger fresh = new AtomicInteger();
            count = t.featured.putIfAbsent(key, fresh);
            if (count == null) {
                count = fresh;
            }
        }
        count.incrementAndGet();
        t.changes.incrementAndGet();
    }

    public static void failed(String itemId) {
        ModTelemetry t = current;
        if (itemId != null && t.failed.size() < 512 && t.failed.add(itemId)) {
            t.changes.incrementAndGet();
        }
    }

    public static void figure(String where, float fill, float entityScale) {
        SelfTest.figure(where, fill, entityScale);
        ModTelemetry t = current;
        if (where == null || Float.isNaN(fill) || Float.isInfinite(fill)) {
            return;
        }
        String name = where.toLowerCase(Locale.ROOT);
        if (!NAME.matcher(name).matches()) {
            return;
        }
        Figure figure = t.figures.get(name);
        if (figure == null) {
            if (t.figures.size() >= 6) {
                return;
            }
            figure = new Figure();
            Figure raced = t.figures.putIfAbsent(name, figure);
            if (raced != null) {
                figure = raced;
            }
        }
        if (figure.add(fill, entityScale)) {
            t.changes.incrementAndGet();
        }
    }

    private void recordError(String subsystem, Throwable error) {
        String sub = this.bump(subsystem);
        if (error == null) {
            return;
        }
        String hash = ModTelemetry.hashOf(error);
        StackHead known = this.stacks.get(hash);
        if (known != null) {
            known.count.incrementAndGet();
            return;
        }
        if (this.stacks.size() >= 8) {
            return;
        }
        StackHead head = new StackHead(hash, sub, ModTelemetry.headOf(error));
        if (this.stacks.putIfAbsent(hash, head) != null) {
            this.stacks.get((Object)hash).count.incrementAndGet();
        }
    }

    private String bump(String subsystem) {
        AtomicInteger counter;
        String sub;
        String string = sub = subsystem == null ? OTHER : subsystem.toLowerCase(Locale.ROOT);
        if (!NAME.matcher(sub).matches()) {
            sub = OTHER;
        }
        if ((counter = this.errors.get(sub)) == null) {
            AtomicInteger fresh;
            AtomicInteger raced;
            if (this.errors.size() >= 16) {
                sub = OTHER;
            }
            counter = (raced = this.errors.putIfAbsent(sub, fresh = new AtomicInteger())) != null ? raced : fresh;
        }
        counter.incrementAndGet();
        this.changes.incrementAndGet();
        return sub;
    }

    static String hashOf(Throwable error) {
        Throwable root = ModTelemetry.rootOf(error);
        StringBuilder key = new StringBuilder(root.getClass().getName());
        StackTraceElement[] trace = root.getStackTrace();
        for (int i = 0; i < trace.length && i < 5; ++i) {
            key.append('|').append(trace[i].getClassName()).append('.').append(trace[i].getMethodName()).append(':').append(trace[i].getLineNumber());
        }
        int h = -2128831035;
        for (int i = 0; i < key.length(); ++i) {
            h ^= key.charAt(i);
            h *= 16777619;
        }
        return String.format(Locale.ROOT, "%08x", h);
    }

    static String headOf(Throwable error) {
        String message;
        Throwable root = ModTelemetry.rootOf(error);
        StringBuilder out = new StringBuilder();
        out.append(root.getClass().getName());
        if (root != error) {
            out.append(" (in ").append(error.getClass().getSimpleName()).append(')');
        }
        if ((message = root.getMessage()) != null && !message.isEmpty()) {
            out.append(": ").append(ModTelemetry.scrub(message, 160));
        }
        StackTraceElement[] trace = root.getStackTrace();
        int shown = 0;
        boolean ours = false;
        for (int i = 0; i < trace.length && shown < 5; ++i, ++shown) {
            out.append("\n at ").append(ModTelemetry.frame(trace[i]));
            ours |= trace[i].getClassName().startsWith("net.millida.");
        }
        if (!ours) {
            for (StackTraceElement element : trace) {
                if (!element.getClassName().startsWith("net.millida.")) continue;
                out.append("\n ... ").append(ModTelemetry.frame(element));
                break;
            }
        }
        return out.length() > 700 ? out.substring(0, 700) : out.toString();
    }

    private static String frame(StackTraceElement element) {
        return element.getClassName() + "." + element.getMethodName() + ":" + element.getLineNumber();
    }

    private static Throwable rootOf(Throwable error) {
        Throwable at = error;
        for (int depth = 0; depth < 8 && at.getCause() != null && at.getCause() != at; at = at.getCause(), ++depth) {
        }
        return at;
    }

    static String scrub(String text, int max) {
        String s = text.length() > 2000 ? text.substring(0, 2000) : text;
        s = s.replaceAll("[\\u0000-\\u001F\\u007F]", " ");
        s = HOME.matcher(s).replaceAll("$1~");
        s = BEARER.matcher(s).replaceAll("$1 ***");
        s = QUERY.matcher(s).replaceAll("?\u2026");
        s = UUID_LIKE.matcher(s).replaceAll("<uuid>");
        s = s.trim();
        return s.length() > max ? s.substring(0, max) : s;
    }

    public int changes() {
        return this.changes.get();
    }

    public boolean wasWorn(String itemId) {
        return itemId != null && this.worn.contains(itemId);
    }

    public boolean hasFailed(String itemId) {
        return itemId != null && this.failed.contains(itemId);
    }

    public int errorsIn(String subsystem) {
        AtomicInteger counter = this.errors.get(subsystem);
        return counter == null ? 0 : counter.get();
    }

    public long startedAt() {
        return this.startedAt;
    }

    /*
     * WARNING - void declaration
     */
    public String toJson(Map<String, Object> session, long now) {
        void var10_23;
        void var9_15;
        StringBuilder out = new StringBuilder(1024);
        out.append('{');
        boolean first = true;
        for (Map.Entry<String, Object> entry : session.entrySet()) {
            first = ModTelemetry.field(out, first, entry.getKey());
            ModTelemetry.value(out, entry.getValue());
        }
        first = ModTelemetry.field(out, first, "uptimeSec");
        out.append(Math.max(0L, (now - this.startedAt) / 1000L));
        first = ModTelemetry.field(out, first, "facts");
        out.append('{');
        boolean inner = true;
        TreeMap<String, String> listed = new TreeMap<String, String>(this.facts);
        listed.putAll(this.fps.facts());
        for (Map.Entry<String, String> entry : this.environment.entrySet()) {
            if (listed.size() >= 24 && !listed.containsKey(entry.getKey())) continue;
            listed.put(entry.getKey(), ModTelemetry.scrub(entry.getValue(), 80));
        }
        for (Map.Entry<String, String> entry : listed.entrySet()) {
            inner = ModTelemetry.field(out, inner, entry.getKey());
            ModTelemetry.value(out, entry.getValue());
        }
        out.append('}');
        first = ModTelemetry.field(out, first, "errors");
        out.append('{');
        inner = true;
        for (Map.Entry<String, Object> entry : new TreeMap<String, AtomicInteger>(this.errors).entrySet()) {
            inner = ModTelemetry.field(out, inner, entry.getKey());
            out.append(((AtomicInteger)entry.getValue()).get());
        }
        out.append('}');
        first = ModTelemetry.field(out, first, "cosmetics");
        out.append("{\"worn\":").append(this.worn.size()).append(",\"failed\":").append(this.failed.size()).append(",\"failedIds\":[");
        ArrayList<String> ids = new ArrayList<String>(this.failed);
        Collections.sort(ids);
        boolean bl = false;
        while (var9_15 < ids.size() && var9_15 < 10) {
            if (var9_15 > 0) {
                out.append(',');
            }
            ModTelemetry.value(out, ModTelemetry.scrub((String)ids.get((int)var9_15), 64));
            ++var9_15;
        }
        out.append("]}");
        first = ModTelemetry.field(out, first, "figures");
        out.append('{');
        inner = true;
        for (Map.Entry<String, Figure> entry : new TreeMap<String, Figure>(this.figures).entrySet()) {
            inner = ModTelemetry.field(out, inner, entry.getKey());
            entry.getValue().json(out);
        }
        out.append('}');
        first = ModTelemetry.field(out, first, "featured");
        out.append('[');
        inner = true;
        for (Map.Entry<String, AtomicInteger> entry : new TreeMap<String, AtomicInteger>(this.featured).entrySet()) {
            String[] part = entry.getKey().split("\\|");
            if (!inner) {
                out.append(',');
            }
            inner = false;
            out.append("{\"event\":\"").append(part[0]).append("\",\"slot\":").append(part[1]).append(",\"serverId\":\"").append(part[2]).append("\",\"count\":").append(entry.getValue().get()).append('}');
        }
        out.append(']');
        first = ModTelemetry.field(out, first, "stacks");
        out.append('[');
        ArrayList<StackHead> arrayList = new ArrayList<StackHead>(this.stacks.values());
        Collections.sort(arrayList, new Comparator<StackHead>(){

            @Override
            public int compare(StackHead a, StackHead b) {
                return b.count.get() - a.count.get();
            }
        });
        boolean bl2 = false;
        while (var10_23 < arrayList.size()) {
            if (var10_23 > 0) {
                out.append(',');
            }
            StackHead head = (StackHead)arrayList.get((int)var10_23);
            out.append("{\"hash\":\"").append(head.hash).append("\",\"sub\":\"").append(head.subsystem).append("\",\"count\":").append(head.count.get()).append(",\"head\":");
            ModTelemetry.value(out, head.head);
            out.append('}');
            ++var10_23;
        }
        out.append(']');
        return out.append('}').toString();
    }

    private static boolean field(StringBuilder out, boolean first, String name) {
        if (!first) {
            out.append(',');
        }
        out.append('\"').append(Json.escape(name)).append("\":");
        return false;
    }

    private static void value(StringBuilder out, Object value) {
        if (value == null) {
            out.append("null");
        } else if (value instanceof Boolean) {
            out.append(value.toString());
        } else if (value instanceof Number) {
            double d = ((Number)value).doubleValue();
            if (Double.isNaN(d) || Double.isInfinite(d)) {
                out.append("null");
            } else if (value instanceof Float || value instanceof Double) {
                out.append(String.format(Locale.ROOT, "%.4f", d));
            } else {
                out.append(((Number)value).longValue());
            }
        } else {
            out.append('\"').append(Json.escape(value.toString())).append('\"');
        }
    }

    static final class Figure {
        private int frames;
        private float min = Float.MAX_VALUE;
        private float max = -3.4028235E38f;
        private float last;
        private float minEntityScale = Float.MAX_VALUE;
        private float maxEntityScale = -3.4028235E38f;

        Figure() {
        }

        synchronized boolean add(float fill, float entityScale) {
            if (this.frames < Integer.MAX_VALUE) {
                ++this.frames;
            }
            this.last = fill;
            boolean moved = false;
            if (fill < this.min) {
                this.min = fill;
                moved = true;
            }
            if (fill > this.max) {
                this.max = fill;
                moved = true;
            }
            if (!Float.isNaN(entityScale) && entityScale > 0.0f) {
                if (entityScale < this.minEntityScale) {
                    this.minEntityScale = entityScale;
                    moved = true;
                }
                if (entityScale > this.maxEntityScale) {
                    this.maxEntityScale = entityScale;
                    moved = true;
                }
            }
            return moved;
        }

        synchronized void json(StringBuilder out) {
            LinkedHashMap<String, Number> fields = new LinkedHashMap<String, Number>();
            fields.put("frames", this.frames);
            fields.put("min", this.min == Float.MAX_VALUE ? null : Float.valueOf(this.min));
            fields.put("max", this.max == -3.4028235E38f ? null : Float.valueOf(this.max));
            fields.put("last", Float.valueOf(this.last));
            fields.put("entityScaleMin", this.minEntityScale == Float.MAX_VALUE ? null : Float.valueOf(this.minEntityScale));
            fields.put("entityScaleMax", this.maxEntityScale == -3.4028235E38f ? null : Float.valueOf(this.maxEntityScale));
            out.append('{');
            boolean first = true;
            for (Map.Entry entry : fields.entrySet()) {
                first = ModTelemetry.field(out, first, (String)entry.getKey());
                ModTelemetry.value(out, entry.getValue());
            }
            out.append('}');
        }
    }

    static final class StackHead {
        final String hash;
        final String subsystem;
        final String head;
        final AtomicInteger count = new AtomicInteger(1);

        StackHead(String hash, String subsystem, String head) {
            this.hash = hash;
            this.subsystem = subsystem;
            this.head = head;
        }
    }
}

