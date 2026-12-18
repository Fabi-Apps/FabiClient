/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.platform.Resources;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class MilliRig {
    public static final String RESOURCE = "/assets/millida/menu/milli-rig.json";
    public static final String IDLE = "idle";
    static final int GAZE_NONE = 0;
    static final int GAZE_PUPIL = 1;
    static final int GAZE_IRIS = 2;
    static final int FILL_NONE = 0;
    static final int FILL_FORWARDS = 1;
    static final int FILL_BACKWARDS = 2;
    private static volatile MilliRig shared;
    private static volatile boolean missing;
    final float viewX;
    final float viewY;
    final float viewSize;
    private final JsonValue root;
    private final int[] palette;
    private final List<String> base;
    private final Map<String, Frames> frames = new HashMap<String, Frames>();
    private final Map<String, Figure> figures = new HashMap<String, Figure>();
    private final List<String> states;

    MilliRig(JsonValue root) {
        this.root = root;
        JsonValue view = root.get("view");
        this.viewX = view.get(0).asFloat(-96.0f);
        this.viewY = view.get(1).asFloat(-96.0f);
        this.viewSize = view.get(2).asFloat(568.0f);
        List<JsonValue> colours = root.get("palette").items();
        this.palette = new int[colours.size()];
        for (int i = 0; i < this.palette.length; ++i) {
            this.palette[i] = (int)Long.parseLong(colours.get(i).asString("FF000000"), 16);
        }
        ArrayList<String> tokens = new ArrayList<String>();
        for (JsonValue token : root.get("base").items()) {
            tokens.add(token.asString(""));
        }
        this.base = tokens;
        JsonValue keyframes = root.get("keyframes");
        for (String name : keyframes.keys()) {
            this.frames.put(name, MilliRig.frames(keyframes.get(name)));
        }
        this.states = Collections.unmodifiableList(new ArrayList<String>(root.get("states").keys()));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static MilliRig get() {
        MilliRig known = shared;
        if (known != null || missing) {
            return known;
        }
        Class<MilliRig> clazz = MilliRig.class;
        synchronized (MilliRig.class) {
            if (shared == null && !missing) {
                JsonValue root = Json.parse(MilliRig.read(RESOURCE));
                if (root.isObject() && root.get("states").isObject()) {
                    shared = new MilliRig(root);
                } else {
                    missing = true;
                }
            }
            // ** MonitorExit[var1_1] (shouldn't be in output)
            return shared;
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    static String read(String path) {
        InputStream in = Resources.open(path);
        if (in == null) {
            return null;
        }
        try {
            int n;
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] chunk = new byte[16384];
            while ((n = in.read(chunk)) > 0) {
                out.write(chunk, 0, n);
            }
            String string = new String(out.toByteArray(), StandardCharsets.UTF_8);
            return string;
        }
        catch (IOException unreadable) {
            String string = null;
            return string;
        }
        finally {
            try {
                in.close();
            }
            catch (IOException iOException) {}
        }
    }

    public List<String> states() {
        return this.states;
    }

    public boolean has(String state) {
        return state != null && this.root.get("states").has(state);
    }

    synchronized Figure figure(String state) {
        String wanted = this.has(state) ? state : IDLE;
        Figure known = this.figures.get(wanted);
        if (known == null) {
            known = this.build(wanted, this.root.get("states").get(wanted));
            this.figures.put(wanted, known);
        }
        return known;
    }

    Frames frames(String name) {
        return this.frames.get(name);
    }

    private Figure build(String state, JsonValue spec) {
        int i;
        int head = spec.get("cut").get(0).asInt(0);
        int tail = spec.get("cut").get(1).asInt(0);
        StringBuilder markup = new StringBuilder();
        for (i = 0; i < Math.min(head, this.base.size()); ++i) {
            markup.append(this.base.get(i));
        }
        markup.append(spec.get("mid").asString(""));
        for (i = Math.max(0, this.base.size() - tail); tail > 0 && i < this.base.size(); ++i) {
            markup.append(this.base.get(i));
        }
        Markup parsed = new Markup(markup.toString());
        int count = parsed.parent.size();
        int[] parent = new int[count];
        float[][] attr = new float[count][];
        float[][][] shapes = new float[count][][];
        int[] fill = new int[count];
        int[] gaze = new int[count];
        String[] key = new String[count];
        List<JsonValue> fills = spec.get("fill").items();
        int leaf = 0;
        HashMap<String, Integer> seen = new HashMap<String, Integer>();
        for (int i2 = 0; i2 < count; ++i2) {
            parent[i2] = parsed.parent.get(i2);
            attr[i2] = parsed.attr.get(i2);
            shapes[i2] = parsed.shape.get(i2);
            String classes = parsed.classes.get(i2);
            gaze[i2] = (" " + classes + " ").contains(" mm-pupil ") ? 1 : ((" " + classes + " ").contains(" mm-iris ") ? 2 : 0);
            Integer before = (Integer)seen.get(classes);
            int ordinal = before == null ? 0 : before + 1;
            seen.put(classes, ordinal);
            key[i2] = classes + "#" + ordinal;
            if (shapes[i2] == null) continue;
            fill[i2] = leaf < fills.size() ? this.palette[Math.max(0, Math.min(this.palette.length - 1, fills.get(leaf).asInt(0)))] : -16777216;
            ++leaf;
        }
        Props[] props = this.props(spec.get("props"), count, null);
        HashMap<Flag, Props[]> flagged = new HashMap<Flag, Props[]>();
        for (Flag flag : Flag.values()) {
            JsonValue list = this.root.get("flags").get(flag.id).get(state);
            if (!list.isArray() || list.size() <= 0) continue;
            flagged.put(flag, this.props(list, count, props));
        }
        return new Figure(state, parent, attr, shapes, fill, gaze, key, props, flagged);
    }

    private Props[] props(JsonValue list, int count, Props[] under) {
        Props[] out = new Props[count];
        if (under != null) {
            System.arraycopy(under, 0, out, 0, count);
        }
        for (JsonValue entry : list.items()) {
            int index = entry.get(0).asInt(-1);
            if (index < 0 || index >= count) continue;
            JsonValue ops = entry.get(1);
            float[] transform = ops.isArray() ? MilliRig.matrix(ops) : null;
            float opacity = entry.get(2).asFloat(1.0f);
            JsonValue a = entry.get(3);
            Anim anim = a.isArray() ? new Anim(a.get(0).asString(""), (long)a.get(1).asDouble(0.0), (long)a.get(2).asDouble(0.0), a.get(3).asDouble(1.0), a.get(4).asInt(0)) : null;
            out[index] = new Props(transform, opacity, anim);
        }
        return out;
    }

    private static Frames frames(JsonValue list) {
        int n = list.size();
        float[] at = new float[n];
        float[][] transform = new float[n][];
        float[] opacity = new float[n];
        for (int i = 0; i < n; ++i) {
            JsonValue frame = list.get(i);
            at[i] = frame.get(0).asFloat(0.0f);
            transform[i] = frame.get(1).isArray() ? MilliRig.matrix(frame.get(1)) : null;
            opacity[i] = frame.get(2).isNumber() ? frame.get(2).asFloat(1.0f) : Float.NaN;
        }
        return new Frames(at, transform, opacity);
    }

    static float[] matrix(JsonValue ops) {
        float[] m = MilliRig.identity();
        for (JsonValue op : ops.items()) {
            String kind = op.get(0).asString("");
            if ("t".equals(kind)) {
                m = MilliRig.multiply(m, new float[]{1.0f, 0.0f, 0.0f, 1.0f, op.get(1).asFloat(0.0f), op.get(2).asFloat(0.0f)});
                continue;
            }
            if ("r".equals(kind)) {
                double radians = Math.toRadians(op.get(1).asDouble(0.0));
                float c = (float)Math.cos(radians);
                float s = (float)Math.sin(radians);
                m = MilliRig.multiply(m, new float[]{c, s, -s, c, 0.0f, 0.0f});
                continue;
            }
            if (!"s".equals(kind)) continue;
            m = MilliRig.multiply(m, new float[]{op.get(1).asFloat(1.0f), 0.0f, 0.0f, op.get(2).asFloat(1.0f), 0.0f, 0.0f});
        }
        return m;
    }

    static float[] identity() {
        return new float[]{1.0f, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f};
    }

    static float[] multiply(float[] m, float[] n) {
        return new float[]{m[0] * n[0] + m[2] * n[1], m[1] * n[0] + m[3] * n[1], m[0] * n[2] + m[2] * n[3], m[1] * n[2] + m[3] * n[3], m[0] * n[4] + m[2] * n[5] + m[4], m[1] * n[4] + m[3] * n[5] + m[5]};
    }

    static final class Frames {
        final float[] at;
        final float[][] transform;
        final float[] opacity;

        Frames(float[] at, float[][] transform, float[] opacity) {
            this.at = at;
            this.transform = transform;
            this.opacity = opacity;
        }
    }

    static final class Figure {
        final String state;
        final int[] parent;
        final float[][] attr;
        final float[][][] shapes;
        final int[] fill;
        final int[] gaze;
        final String[] key;
        final Props[] props;
        final Map<Flag, Props[]> flagged;

        Figure(String state, int[] parent, float[][] attr, float[][][] shapes, int[] fill, int[] gaze, String[] key, Props[] props, Map<Flag, Props[]> flagged) {
            this.state = state;
            this.parent = parent;
            this.attr = attr;
            this.shapes = shapes;
            this.fill = fill;
            this.gaze = gaze;
            this.key = key;
            this.props = props;
            this.flagged = flagged;
        }

        int size() {
            return this.parent.length;
        }
    }

    static final class Markup {
        final List<Integer> parent = new ArrayList<Integer>();
        final List<float[]> attr = new ArrayList<float[]>();
        final List<float[][]> shape = new ArrayList<float[][]>();
        final List<String> classes = new ArrayList<String>();

        Markup(String text) {
            int gt;
            int lt;
            ArrayList<Integer> open = new ArrayList<Integer>();
            int i = 0;
            while (i < text.length() && (lt = text.indexOf(60, i)) >= 0 && (gt = text.indexOf(62, lt)) >= 0) {
                int space;
                String tag = text.substring(lt + 1, gt);
                i = gt + 1;
                if (tag.startsWith("/")) {
                    if (open.isEmpty()) continue;
                    open.remove(open.size() - 1);
                    continue;
                }
                boolean closed = tag.endsWith("/");
                if (closed) {
                    tag = tag.substring(0, tag.length() - 1);
                }
                String name = (space = tag.indexOf(32)) < 0 ? tag : tag.substring(0, space);
                Map<String, String> attrs = Markup.attributes(space < 0 ? "" : tag.substring(space + 1));
                int index = this.parent.size();
                this.parent.add(open.isEmpty() ? -1 : (Integer)open.get(open.size() - 1));
                String transform = attrs.get("transform");
                this.attr.add(transform == null ? null : Markup.transform(transform));
                String cls = attrs.get("class");
                this.classes.add(cls == null ? "" : cls.trim());
                if ("rect".equals(name)) {
                    float x = Markup.number(attrs.get("x"));
                    float y = Markup.number(attrs.get("y"));
                    float w = Markup.number(attrs.get("width"));
                    float h = Markup.number(attrs.get("height"));
                    this.shape.add(new float[][]{{x, y, x + w, y, x + w, y + h, x, y + h}});
                } else if ("path".equals(name)) {
                    this.shape.add(Markup.path(attrs.get("d")));
                } else {
                    this.shape.add(null);
                }
                if (closed) continue;
                open.add(index);
            }
        }

        static Map<String, String> attributes(String text) {
            int eq;
            HashMap<String, String> out = new HashMap<String, String>();
            int i = 0;
            while (i < text.length() && (eq = text.indexOf(61, i)) >= 0) {
                int q2;
                int q1 = text.indexOf(34, eq);
                int n = q2 = q1 < 0 ? -1 : text.indexOf(34, q1 + 1);
                if (q2 < 0) break;
                out.put(text.substring(i, eq).trim(), text.substring(q1 + 1, q2));
                i = q2 + 1;
            }
            return out;
        }

        static float number(String text) {
            if (text == null) {
                return 0.0f;
            }
            try {
                return Float.parseFloat(text.trim());
            }
            catch (NumberFormatException broken) {
                return 0.0f;
            }
        }

        static float[] transform(String text) {
            float[] m = MilliRig.identity();
            int i = 0;
            while (i < text.length()) {
                float b;
                float a;
                int close;
                int open = text.indexOf(40, i);
                int n = close = open < 0 ? -1 : text.indexOf(41, open);
                if (close < 0) break;
                String name = text.substring(i, open).trim();
                String[] args = text.substring(open + 1, close).trim().split("[\\s,]+");
                float f = a = args.length > 0 ? Markup.number(args[0]) : 0.0f;
                float f2 = args.length > 1 ? Markup.number(args[1]) : (b = "scale".equals(name) ? a : 0.0f);
                if ("translate".equals(name)) {
                    m = MilliRig.multiply(m, new float[]{1.0f, 0.0f, 0.0f, 1.0f, a, b});
                } else if ("scale".equals(name)) {
                    m = MilliRig.multiply(m, new float[]{a, 0.0f, 0.0f, b, 0.0f, 0.0f});
                } else if ("rotate".equals(name)) {
                    double radians = Math.toRadians(a);
                    float c = (float)Math.cos(radians);
                    float s = (float)Math.sin(radians);
                    m = MilliRig.multiply(m, new float[]{c, s, -s, c, 0.0f, 0.0f});
                }
                i = close + 1;
            }
            return m;
        }

        static float[][] path(String d) {
            ArrayList<float[]> rings = new ArrayList<float[]>();
            if (d == null) {
                return new float[0][];
            }
            ArrayList<Float> ring = new ArrayList<Float>();
            float x = 0.0f;
            float y = 0.0f;
            float startX = 0.0f;
            float startY = 0.0f;
            int command = 77;
            int i = 0;
            int n = d.length();
            while (i < n) {
                int end;
                char c = d.charAt(i);
                if (Character.isLetter(c)) {
                    command = c;
                    ++i;
                    if (command != 90 && command != 122) continue;
                    Markup.flush(rings, ring);
                    x = startX;
                    y = startY;
                    continue;
                }
                if (c == ' ' || c == ',') {
                    ++i;
                    continue;
                }
                for (end = i + 1; end < n && (Character.isDigit(d.charAt(end)) || d.charAt(end) == '.' || d.charAt(end) == 'e' || d.charAt(end) == 'E'); ++end) {
                }
                float first = Float.parseFloat(d.substring(i, end));
                switch (command) {
                    case 76: 
                    case 77: 
                    case 108: 
                    case 109: {
                        float ny;
                        int e2;
                        for (i = end; i < n && (d.charAt(i) == ' ' || d.charAt(i) == ','); ++i) {
                        }
                        for (e2 = i + 1; e2 < n && (Character.isDigit(d.charAt(e2)) || d.charAt(e2) == '.'); ++e2) {
                        }
                        float second = Float.parseFloat(d.substring(i, e2));
                        i = e2;
                        boolean relative = command == 109 || command == 108;
                        float nx = relative ? x + first : first;
                        float f = ny = relative ? y + second : second;
                        if (command == 77 || command == 109) {
                            Markup.flush(rings, ring);
                            startX = nx;
                            startY = ny;
                            command = command == 77 ? 76 : 108;
                        }
                        x = nx;
                        y = ny;
                        break;
                    }
                    case 72: {
                        x = first;
                        break;
                    }
                    case 104: {
                        x += first;
                        break;
                    }
                    case 86: {
                        y = first;
                        break;
                    }
                    case 118: {
                        y += first;
                        break;
                    }
                }
                ring.add(Float.valueOf(x));
                ring.add(Float.valueOf(y));
            }
            Markup.flush(rings, ring);
            return (float[][])rings.toArray(new float[0][]);
        }

        private static void flush(List<float[]> rings, List<Float> ring) {
            if (ring.size() >= 6) {
                float[] out = new float[ring.size()];
                for (int k = 0; k < out.length; ++k) {
                    out[k] = ring.get(k).floatValue();
                }
                rings.add(out);
            }
            ring.clear();
        }
    }

    static final class Props {
        final float[] transform;
        final float opacity;
        final Anim anim;

        Props(float[] transform, float opacity, Anim anim) {
            this.transform = transform;
            this.opacity = opacity;
            this.anim = anim;
        }
    }

    public static enum Flag {
        BLINK("blink"),
        WALK("walk"),
        HID("hid"),
        FLIP("flip");

        final String id;

        private Flag(String id) {
            this.id = id;
        }
    }

    static final class Anim {
        final String name;
        final long duration;
        final long delay;
        final double iterations;
        final int fill;
        final String key;

        Anim(String name, long duration, long delay, double iterations, int fill) {
            this.name = name;
            this.duration = duration;
            this.delay = delay;
            this.iterations = iterations;
            this.fill = fill;
            this.key = name + "/" + duration + "/" + delay + "/" + iterations + "/" + fill;
        }
    }
}

