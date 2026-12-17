/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.social.graffiti;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.millida.core.social.graffiti.Spray;
import net.millida.core.social.graffiti.SprayArt;
import net.millida.core.social.graffiti.SprayCodec;

public final class SprayBoard {
    public static final int MAX_SPRAYS = 64;
    public static final long LIFE_MILLIS = 1800000L;
    public static final long COOLDOWN_MILLIS = 5000L;
    private static final SprayBoard CLIENT = new SprayBoard();
    private final List<Spray> sprays = new ArrayList<Spray>();
    private final Map<String, SprayArt> arts = new HashMap<String, SprayArt>();
    private volatile Link link;
    private long lastOwn = -4611686018427387904L;

    public static SprayBoard client() {
        return CLIENT;
    }

    public void link(Link value) {
        this.link = value;
    }

    public synchronized void art(SprayArt art) {
        if (art != null) {
            this.arts.put(art.id(), art);
        }
    }

    public synchronized List<SprayArt> known() {
        return new ArrayList<SprayArt>(this.arts.values());
    }

    public synchronized SprayArt artOf(String id) {
        SprayArt known = SprayArt.builtIn(id);
        return known != null ? known : this.arts.get(id);
    }

    public synchronized boolean placeOwn(Spray spray, long now) {
        if (spray == null || now - this.lastOwn < 5000L || this.artOf(spray.art) == null) {
            return false;
        }
        this.lastOwn = now;
        this.put(spray);
        Link out = this.link;
        if (out != null) {
            out.publish(SprayCodec.write(spray));
        }
        return true;
    }

    public synchronized boolean accept(String json, long now) {
        Spray spray = SprayCodec.read(json, now);
        if (spray == null || this.artOf(spray.art) == null) {
            return false;
        }
        this.put(spray);
        return true;
    }

    synchronized void put(Spray spray) {
        Iterator<Spray> each = this.sprays.iterator();
        while (each.hasNext()) {
            Spray known = each.next();
            if (known.owner == null || !known.owner.equals(spray.owner)) continue;
            each.remove();
        }
        this.sprays.add(spray);
        while (this.sprays.size() > 64) {
            this.sprays.remove(0);
        }
    }

    public synchronized int size() {
        return this.sprays.size();
    }

    public synchronized List<Spray> alive(long now) {
        Iterator<Spray> each = this.sprays.iterator();
        while (each.hasNext()) {
            if (now - each.next().placedAt <= 1800000L) continue;
            each.remove();
        }
        return new ArrayList<Spray>(this.sprays);
    }

    public synchronized void clear() {
        this.sprays.clear();
    }

    public static interface Link {
        public void publish(String var1);
    }
}

