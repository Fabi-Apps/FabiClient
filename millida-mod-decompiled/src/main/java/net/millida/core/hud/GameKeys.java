/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;

public final class GameKeys {
    public static final String MINECRAFT = "Minecraft";
    static final long REFRESH_MILLIS = 2000L;
    private static final long NEVER = Long.MIN_VALUE;
    private static final String[] VANILLA_GROUPS = new String[]{"hotbar", "debug", "categories"};
    private static volatile Callable<List<Key>> source;
    private static volatile List<Key> cached;
    private static volatile long cachedAt;
    private static final int MOUSE_BASE = -1000;

    private GameKeys() {
    }

    public static int mouse(int button) {
        return -1000 - button;
    }

    public static void source(Callable<List<Key>> value) {
        source = value;
        cachedAt = Long.MIN_VALUE;
    }

    public static List<Key> current(long now) {
        Callable<List<Key>> from = source;
        if (from == null) {
            return Collections.emptyList();
        }
        if (cachedAt == Long.MIN_VALUE || now - cachedAt >= 2000L) {
            cachedAt = now;
            try {
                List<Key> read = from.call();
                cached = read == null ? Collections.emptyList() : Collections.unmodifiableList(new ArrayList<Key>(read));
            }
            catch (Exception unreadable) {
                cached = Collections.emptyList();
            }
        }
        return cached;
    }

    public static String taken(int code, long now) {
        for (Key key : GameKeys.current(now)) {
            if (key.code != code) continue;
            return key.action + " (" + key.owner + ")";
        }
        return null;
    }

    public static String owner(String translationKey) {
        if (translationKey == null || translationKey.isEmpty()) {
            return MINECRAFT;
        }
        String[] parts = translationKey.split("\\.");
        if (!"key".equals(parts[0])) {
            return GameKeys.pretty(parts[0]);
        }
        if (parts.length < 3) {
            return MINECRAFT;
        }
        for (String group : VANILLA_GROUPS) {
            if (!group.equals(parts[1])) continue;
            return MINECRAFT;
        }
        return GameKeys.pretty(parts[1]);
    }

    private static String pretty(String id) {
        if ("minecraft".equals(id) || id.isEmpty()) {
            return MINECRAFT;
        }
        if ("millida".equals(id)) {
            return "FabiClient";
        }
        return id.toLowerCase(Locale.ROOT);
    }

    static {
        cached = Collections.emptyList();
        cachedAt = Long.MIN_VALUE;
    }

    public static final class Key {
        public final String action;
        public final String owner;
        public final int code;
        public final boolean chord;

        public Key(String action, String owner, int code) {
            this(action, owner, code, false);
        }

        public Key(String action, String owner, int code, boolean chord) {
            this.chord = chord;
            this.action = action;
            this.owner = owner;
            this.code = code;
        }
    }
}

