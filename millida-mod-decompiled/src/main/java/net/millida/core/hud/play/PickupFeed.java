/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudSnapshot;

public final class PickupFeed {
    static final long MERGE_MILLIS = 1500L;
    static final long KEEP_MILLIS = 15000L;
    static final int KEPT = 20;
    private final Map<String, Integer> last = new HashMap<String, Integer>();
    private final List<Entry> entries = new ArrayList<Entry>();
    private boolean primed;
    private long gains;
    private String lastId = "";
    private String dimension;

    public synchronized void tick(HudSnapshot game, long now) {
        boolean steady = game.inWorld && game.health != 0.0f && !game.screenOpen && (this.dimension == null || this.dimension.equals(game.dimension));
        String string = this.dimension = game.inWorld ? game.dimension : null;
        if (!steady) {
            this.primed = false;
            if (!game.inWorld) {
                this.entries.clear();
            }
            return;
        }
        if (this.primed) {
            for (Map.Entry<String, Integer> count : game.inventory.entrySet()) {
                Integer before = this.last.get(count.getKey());
                int gained = count.getValue() - (before == null ? 0 : before);
                if (gained <= 0) continue;
                this.add(game, count.getKey(), gained, now);
            }
        }
        this.last.clear();
        this.last.putAll(game.inventory);
        this.primed = true;
        this.prune(now);
    }

    public synchronized long gains() {
        return this.gains;
    }

    public synchronized String lastId() {
        return this.lastId;
    }

    private void add(HudSnapshot game, String id, int gained, long now) {
        ++this.gains;
        this.lastId = id;
        for (int i = this.entries.size() - 1; i >= 0; --i) {
            Entry entry = this.entries.get(i);
            if (!entry.id.equals(id) || now - entry.at > 1500L) continue;
            this.entries.set(i, new Entry(id, entry.name, entry.stack, entry.amount + gained, now));
            return;
        }
        HudSnapshot.Item kind = game.kinds.get(id);
        String name = kind == null || kind.name.isEmpty() ? PickupFeed.readable(id) : kind.name;
        this.entries.add(new Entry(id, name, kind == null ? null : kind.stack, gained, now));
        while (this.entries.size() > 20) {
            this.entries.remove(0);
        }
    }

    private void prune(long now) {
        Iterator<Entry> each = this.entries.iterator();
        while (each.hasNext()) {
            if (now - each.next().at <= 15000L) continue;
            each.remove();
        }
    }

    public synchronized List<Entry> recent(long now, long showMillis, int max) {
        ArrayList<Entry> out = new ArrayList<Entry>();
        for (int i = this.entries.size() - 1; i >= 0 && out.size() < max; --i) {
            Entry entry = this.entries.get(i);
            if (now - entry.at > showMillis) continue;
            out.add(entry);
        }
        return out;
    }

    public static Entry sample(String id, String name, int amount, long now) {
        return new Entry(id, name, null, amount, now);
    }

    static String readable(String id) {
        String text = id.replace('_', ' ').trim();
        return text.isEmpty() ? "?" : Character.toUpperCase(text.charAt(0)) + text.substring(1);
    }

    public static final class Entry {
        public final String id;
        public final String name;
        public final Object stack;
        public final int amount;
        public final long at;

        Entry(String id, String name, Object stack, int amount, long at) {
            this.id = id;
            this.name = name;
            this.stack = stack;
            this.amount = amount;
            this.at = at;
        }
    }
}

