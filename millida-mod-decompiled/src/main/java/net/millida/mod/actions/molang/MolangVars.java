/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap
 */
package net.millida.mod.actions.molang;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;

public final class MolangVars {
    private static final Object2IntOpenHashMap<String> IDS = new Object2IntOpenHashMap();
    private static final List<String> NAMES = new ArrayList<String>();

    private MolangVars() {
    }

    public static synchronized int id(String name) {
        int id = IDS.getInt((Object)name);
        if (id < 0) {
            id = NAMES.size();
            NAMES.add(name);
            IDS.put((Object)name, id);
        }
        return id;
    }

    public static synchronized String name(int id) {
        return id >= 0 && id < NAMES.size() ? NAMES.get(id) : "?";
    }

    public static synchronized int size() {
        return NAMES.size();
    }

    public static synchronized int[] memberPairs(int src, int dst) {
        String s = MolangVars.name(src) + ".";
        String d = MolangVars.name(dst) + ".";
        ArrayList<String> paths = new ArrayList<String>();
        for (String n : NAMES) {
            if (!n.startsWith(s)) continue;
            paths.add(n.substring(s.length()));
        }
        int[] out = new int[paths.size() * 2];
        for (int i = 0; i < paths.size(); ++i) {
            out[2 * i] = MolangVars.id(s + (String)paths.get(i));
            out[2 * i + 1] = MolangVars.id(d + (String)paths.get(i));
        }
        return out;
    }

    static {
        IDS.defaultReturnValue(-1);
    }
}

