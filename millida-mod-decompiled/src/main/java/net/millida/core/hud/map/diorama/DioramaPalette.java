/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.map.diorama;

import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.millida.core.hud.map.diorama.DioramaProbe;

final class DioramaPalette {
    static final int AIR = 0;
    static final int STONE = 1;
    static final String AIR_NAME = "minecraft:air";
    static final String STONE_NAME = "minecraft:stone";
    static final int MAX = 8192;
    static final int MAX_NAME = 512;
    private final Map<Object, Integer> ids = new IdentityHashMap<Object, Integer>();
    private final Map<String, Integer> named = new HashMap<String, Integer>();
    private String[] names = new String[64];
    private boolean[] opaque = new boolean[64];
    private int size;

    DioramaPalette() {
        this.add(AIR_NAME, false);
        this.add(STONE_NAME, true);
    }

    int id(DioramaProbe probe, Object state) {
        if (state == null || probe.air(state)) {
            return 0;
        }
        Integer known = this.ids.get(state);
        if (known != null) {
            return known;
        }
        String name = probe.name(state);
        int id = DioramaPalette.valid(name) ? this.id(name, probe.opaque(state)) : 0;
        this.ids.put(state, id);
        return id;
    }

    int id(String name, boolean solid) {
        Integer plain;
        if (!DioramaPalette.valid(name)) {
            return 0;
        }
        Integer known = this.named.get(name);
        if (known != null) {
            return known;
        }
        if (this.size < 8192) {
            return this.add(name, solid);
        }
        int bracket = name.indexOf(91);
        Integer n = plain = bracket < 0 ? null : this.named.get(name.substring(0, bracket));
        if (plain != null) {
            return plain;
        }
        return solid ? 1 : 0;
    }

    private int add(String name, boolean solid) {
        if (this.size == this.names.length) {
            this.names = Arrays.copyOf(this.names, this.size * 2);
            this.opaque = Arrays.copyOf(this.opaque, this.size * 2);
        }
        this.names[this.size] = name;
        this.opaque[this.size] = solid;
        this.named.put(name, this.size);
        return this.size++;
    }

    static boolean valid(String name) {
        return name != null && !name.isEmpty() && name.length() <= 512;
    }

    boolean opaque(int id) {
        return id > 0 && id < this.size && this.opaque[id];
    }

    int size() {
        return this.size;
    }

    String[] names() {
        return Arrays.copyOf(this.names, this.size);
    }

    boolean[] opaque() {
        return Arrays.copyOf(this.opaque, this.size);
    }
}

