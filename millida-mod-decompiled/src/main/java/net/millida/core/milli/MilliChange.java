/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.milli;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public final class MilliChange {
    public static final String MARK = "mark";
    public static final String TIMER = "timer";
    public static final String CLIP = "clip";
    public static final String PARTY = "party";
    public static final String INVITE = "invite";
    public static final String LEAVE = "leave";
    public final Type type;
    public final String id;
    public final String option;
    public final Object to;
    public final String kind;
    public final Map<String, Object> args;
    public final String label;

    private MilliChange(Type type, String id, String option, Object to, String kind, Map<String, Object> args, String label) {
        this.type = type;
        this.id = id;
        this.option = option;
        this.to = to;
        this.kind = kind;
        this.args = args == null ? Collections.emptyMap() : Collections.unmodifiableMap(new LinkedHashMap<String, Object>(args));
        this.label = label;
    }

    static MilliChange module(String id, boolean on) {
        return new MilliChange(Type.MOD, id, null, on, null, null, null);
    }

    static MilliChange option(String id, String option, Object to) {
        return new MilliChange(Type.OPT, id, option, to, null, null, null);
    }

    static MilliChange bind(String id, String key) {
        return new MilliChange(Type.BIND, id, null, key, null, null, null);
    }

    static MilliChange act(String kind, Map<String, Object> args, String label) {
        return new MilliChange(Type.ACT, null, null, null, kind, args, label);
    }

    public String target() {
        switch (this.type.ordinal()) {
            case 0: {
                return "mod:" + this.id;
            }
            case 1: {
                return "opt:" + this.id + "/" + this.option;
            }
            case 2: {
                return "bind:" + this.id;
            }
        }
        return "act:" + this.kind + ":" + this.args;
    }

    public boolean lasting() {
        return this.type == Type.ACT && (PARTY.equals(this.kind) || CLIP.equals(this.kind));
    }

    public Object arg(String name) {
        return this.args.get(name);
    }

    public String toString() {
        return this.type == Type.ACT ? this.target() : this.target() + "=" + this.to;
    }

    public static enum Type {
        MOD,
        OPT,
        BIND,
        ACT;

    }
}

