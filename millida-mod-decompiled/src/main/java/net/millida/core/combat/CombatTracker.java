/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.combat;

import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class CombatTracker {
    public static final long HOLD_MILLIS = 10000L;
    static final long SWING_MEMORY_MILLIS = 1000L;
    static final double ATTACKER_REACH = 6.0;
    static final long ATTACKER_MEMORY_MILLIS = 400L;
    private final Map<UUID, Long> lastHit = new HashMap<UUID, Long>();
    private final Map<UUID, Long> swungAt = new HashMap<UUID, Long>();
    private Map<UUID, Body> previous = new HashMap<UUID, Body>();
    private UUID self;
    private UUID attacker;
    private long attackerAt;

    public boolean observe(long now, Body me, UUID aimed, List<Body> others) {
        UUID uUID;
        if (me == null || me.id == null) {
            return false;
        }
        if (this.self != null && !this.self.equals(me.id)) {
            this.reset();
        }
        this.self = me.id;
        HashMap<UUID, Body> seen = new HashMap<UUID, Body>();
        List<Body> around = others == null ? Collections.<Body>emptyList() : others;
        for (Object bodyIter : around) {
            Body body = (Body)bodyIter;
            if (body == null || body.id == null || body.id.equals(this.self)) continue;
            if (this.swingStarted(body)) {
                this.swungAt.put(body.id, now);
            }
            seen.put(body.id, body);
        }
        boolean exchanged = false;
        if (aimed != null && seen.containsKey(aimed) && this.swingStarted(me)) {
            this.lastHit.put(aimed, now);
            exchanged = true;
        }
        if (this.hurtStarted(me) && (uUID = this.closestSwinger(seen, now)) != null) {
            this.lastHit.put(uUID, now);
            this.attacker = uUID;
            this.attackerAt = now;
            exchanged = true;
        }
        seen.put(me.id, me);
        this.previous = seen;
        this.expire(now);
        return exchanged;
    }

    private UUID closestSwinger(Map<UUID, Body> seen, long now) {
        UUID best = null;
        double bestDistance = Double.MAX_VALUE;
        for (Body other : seen.values()) {
            Long swung = this.swungAt.get(other.id);
            if (swung == null || now - swung > 1000L || !(other.distance <= 6.0) || !(other.distance < bestDistance)) continue;
            bestDistance = other.distance;
            best = other.id;
        }
        return best;
    }

    private boolean swingStarted(Body body) {
        if (!body.swinging) {
            return false;
        }
        Body before = this.previous.get(body.id);
        return before == null || !before.swinging || body.swingTime < before.swingTime;
    }

    private boolean hurtStarted(Body body) {
        Body before = this.previous.get(body.id);
        return before != null && body.hurtTime > before.hurtTime;
    }

    private void expire(long now) {
        Iterator<Map.Entry<UUID, Long>> it = this.lastHit.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue() <= 10000L) continue;
            it.remove();
        }
        it = this.swungAt.entrySet().iterator();
        while (it.hasNext()) {
            if (now - it.next().getValue() <= 1000L) continue;
            it.remove();
        }
    }

    public UUID attacker(long now) {
        return this.attacker != null && now - this.attackerAt <= 400L ? this.attacker : null;
    }

    public UUID self() {
        return this.self;
    }

    public boolean fighting(long now) {
        for (Long at : this.lastHit.values()) {
            if (now - at > 10000L) continue;
            return true;
        }
        return false;
    }

    public boolean opponent(UUID id, long now) {
        Long at = id == null ? null : this.lastHit.get(id);
        return at != null && now - at <= 10000L;
    }

    public boolean involved(UUID id, long now) {
        if (id == null) {
            return false;
        }
        return id.equals(this.self) ? this.fighting(now) : this.opponent(id, now);
    }

    public void reset() {
        this.lastHit.clear();
        this.swungAt.clear();
        this.previous = new HashMap<UUID, Body>();
        this.self = null;
        this.attacker = null;
    }

    public static final class Body {
        final UUID id;
        final double distance;
        final boolean swinging;
        final int swingTime;
        final int hurtTime;

        public Body(UUID id, double distance, boolean swinging, int swingTime, int hurtTime) {
            this.id = id;
            this.distance = distance;
            this.swinging = swinging;
            this.swingTime = swingTime;
            this.hurtTime = hurtTime;
        }
    }
}

