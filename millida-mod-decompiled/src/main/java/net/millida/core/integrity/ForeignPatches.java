/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.integrity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

public final class ForeignPatches {
    public static final String PROPERTY = "millida.foreignPatches";
    static final String[] WATCHED = new String[]{"net.millida.core.", "net.millida.mod.cosmetics."};
    static final int MAX_LISTED = 16;
    private static volatile List<String> settled = Collections.emptyList();

    private ForeignPatches() {
    }

    public static void record(Collection<String> otherTargets) {
        List<String> ours = ForeignPatches.ofOurs(otherTargets);
        if (ours.isEmpty()) {
            return;
        }
        TreeSet<String> merged = new TreeSet<String>(ForeignPatches.parse(System.getProperty(PROPERTY)));
        merged.addAll(ours);
        System.setProperty(PROPERTY, ForeignPatches.join(merged));
    }

    public static List<String> touched(Collection<String> targets) {
        return ForeignPatches.ofOurs(targets);
    }

    public static List<String> settle() {
        settled = ForeignPatches.parse(System.getProperty(PROPERTY));
        return settled;
    }

    public static boolean present() {
        return !settled.isEmpty();
    }

    public static List<String> found() {
        return settled;
    }

    static List<String> ofOurs(Collection<String> targets) {
        if (targets == null) {
            return Collections.emptyList();
        }
        TreeSet<String> out = new TreeSet<String>();
        for (String target : targets) {
            String name;
            if (target == null || !ForeignPatches.watched(name = target.trim().replace('/', '.'))) continue;
            out.add(name);
        }
        return ForeignPatches.limited(out);
    }

    static List<String> parse(String raw) {
        if (raw == null || raw.isEmpty()) {
            return Collections.emptyList();
        }
        TreeSet<String> out = new TreeSet<String>();
        for (String part : raw.split(",")) {
            String name = part.trim();
            if (!ForeignPatches.watched(name)) continue;
            out.add(name);
        }
        return ForeignPatches.limited(out);
    }

    private static boolean watched(String name) {
        for (String prefix : WATCHED) {
            if (!name.startsWith(prefix)) continue;
            return true;
        }
        return false;
    }

    private static List<String> limited(Set<String> names) {
        ArrayList<String> out = new ArrayList<String>(names);
        return Collections.unmodifiableList(out.size() > 16 ? out.subList(0, 16) : out);
    }

    private static String join(Set<String> names) {
        StringBuilder out = new StringBuilder();
        for (String name : ForeignPatches.limited(names)) {
            if (out.length() > 0) {
                out.append(',');
            }
            out.append(name);
        }
        return out.toString();
    }
}

