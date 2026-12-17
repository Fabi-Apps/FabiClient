/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.fight.DeathMessage;
import net.millida.core.hud.fight.HitFeed;

public final class KillLog {
    public static final long CONFIRM_MS = 1500L;
    public static final long DEDUPE_MS = 5000L;
    public static final long LINE_MEMORY_MS = 2000L;
    public static final long KEEP_MS = 30000L;
    public static final float UNCONFIRMED_HEALTH = 6.0f;
    public static final long DEFAULT_STREAK_MS = 8000L;
    static final int MAX_ENTRIES = 12;
    static final int MAX_LINES = 8;
    private static final KillLog CLIENT = new KillLog();
    private final List<Entry> entries = new ArrayList<Entry>();
    private final List<Line> lines = new ArrayList<Line>();
    private String self = "";
    private HudSnapshot.Item weapon;
    private Pending pending;
    private boolean primed;
    private long seenKillAt = Long.MIN_VALUE;
    private int streak;
    private long lastKillAt = Long.MIN_VALUE;
    private long streakWindow = 8000L;
    private boolean mobs;

    public static KillLog client() {
        return CLIENT;
    }

    public static Entry sample(String killer, String victim, int streak, long at) {
        return new Entry(killer, victim, null, true, streak, at);
    }

    public synchronized void configure(long streakWindowMs, boolean withMobs) {
        this.streakWindow = Math.max(0L, streakWindowMs);
        this.mobs = withMobs;
    }

    public synchronized void self(String name) {
        if (name != null && !name.trim().isEmpty()) {
            this.self = name.trim();
        }
    }

    public synchronized String self() {
        return this.self;
    }

    public synchronized void observe(HudSnapshot game, HitFeed.Kill kill, long now) {
        if (!game.inWorld) {
            this.reset();
            return;
        }
        this.weapon = game.mainHand;
        if (!this.primed) {
            this.primed = true;
            this.seenKillAt = kill == null ? Long.MIN_VALUE : kill.at;
        } else if (kill != null && kill.at != this.seenKillAt) {
            this.seenKillAt = kill.at;
            this.vanished(kill, now);
        }
        this.settle(now);
        this.expire(now);
    }

    private void vanished(HitFeed.Kill kill, long now) {
        if (kill.name.isEmpty()) {
            return;
        }
        if (!kill.player) {
            if (this.mobs) {
                this.add(kill.name, this.weapon, false, now);
            }
            return;
        }
        if (this.recentlyLogged(kill.name, now)) {
            return;
        }
        this.resolveUnconfirmed();
        Pending next = new Pending(kill.name, this.weapon, kill.health, now);
        for (Line line : this.lines) {
            if (now - line.at > 2000L || !DeathMessage.credits(line.text, next.name, this.self)) continue;
            this.add(next.name, next.weapon, true, now);
            return;
        }
        this.pending = next;
    }

    private void settle(long now) {
        if (this.pending != null && now - this.pending.at > 1500L) {
            Pending stale = this.pending;
            this.pending = null;
            if (stale.health <= 6.0f) {
                this.add(stale.name, stale.weapon, true, now);
            }
        }
    }

    private void resolveUnconfirmed() {
        if (this.pending == null) {
            return;
        }
        Pending earlier = this.pending;
        this.pending = null;
        if (earlier.health <= 6.0f) {
            this.add(earlier.name, earlier.weapon, true, earlier.at);
        }
    }

    public synchronized void chat(String key, String[] args, String line, String name, long now) {
        this.self(name);
        if (this.self.isEmpty()) {
            return;
        }
        DeathMessage death = DeathMessage.structured(key, args);
        if (death != null) {
            boolean ours = death.creditedTo(this.self);
            if (this.pending != null && death.about(this.pending.name)) {
                Pending matched = this.pending;
                this.pending = null;
                if (ours) {
                    this.add(matched.name, matched.weapon, true, now);
                }
                return;
            }
            if (ours) {
                this.add(death.victim, this.weapon, true, now);
            }
            return;
        }
        if (line == null || line.length() > 256) {
            return;
        }
        if (this.pending != null && DeathMessage.credits(line, this.pending.name, this.self)) {
            Pending matched = this.pending;
            this.pending = null;
            this.add(matched.name, matched.weapon, true, now);
            return;
        }
        this.remember(line, now);
    }

    private void remember(String line, long now) {
        Iterator<Line> it = this.lines.iterator();
        while (it.hasNext()) {
            if (now - it.next().at <= 2000L) continue;
            it.remove();
        }
        this.lines.add(new Line(line, now));
        while (this.lines.size() > 8) {
            this.lines.remove(0);
        }
    }

    private boolean recentlyLogged(String victim, long now) {
        for (Entry entry : this.entries) {
            if (now - entry.at > 5000L || !DeathMessage.named(entry.victim, victim) && !DeathMessage.named(victim, entry.victim)) continue;
            return true;
        }
        return false;
    }

    private void add(String victim, HudSnapshot.Item held, boolean player, long now) {
        if (this.recentlyLogged(victim, now)) {
            return;
        }
        this.streak = this.lastKillAt != Long.MIN_VALUE && now - this.lastKillAt <= this.streakWindow ? this.streak + 1 : 1;
        this.lastKillAt = now;
        this.entries.add(new Entry(this.self, victim, held, player, this.streak, now));
        while (this.entries.size() > 12) {
            this.entries.remove(0);
        }
    }

    private void expire(long now) {
        Iterator<Entry> it = this.entries.iterator();
        while (it.hasNext()) {
            if (now - it.next().at <= 30000L) continue;
            it.remove();
        }
    }

    public synchronized List<Entry> recent(long now, long keepMs, int rows) {
        ArrayList<Entry> out = new ArrayList<Entry>();
        for (int i = this.entries.size() - 1; i >= 0 && out.size() < rows; --i) {
            Entry entry = this.entries.get(i);
            if (now - entry.at > keepMs) continue;
            out.add(entry);
        }
        return out;
    }

    public synchronized Entry newest() {
        return this.entries.isEmpty() ? null : this.entries.get(this.entries.size() - 1);
    }

    public synchronized int streak(long now) {
        return this.lastKillAt != Long.MIN_VALUE && now - this.lastKillAt <= this.streakWindow ? this.streak : 0;
    }

    public synchronized void reset() {
        this.entries.clear();
        this.lines.clear();
        this.pending = null;
        this.primed = false;
        this.seenKillAt = Long.MIN_VALUE;
        this.streak = 0;
        this.lastKillAt = Long.MIN_VALUE;
        this.weapon = null;
    }

    public static final class Entry {
        public final String killer;
        public final String victim;
        public final HudSnapshot.Item weapon;
        public final boolean player;
        public final int streak;
        public final long at;

        Entry(String killer, String victim, HudSnapshot.Item weapon, boolean player, int streak, long at) {
            this.killer = killer;
            this.victim = victim;
            this.weapon = weapon;
            this.player = player;
            this.streak = streak;
            this.at = at;
        }
    }

    private static final class Pending {
        final String name;
        final HudSnapshot.Item weapon;
        final float health;
        final long at;

        Pending(String name, HudSnapshot.Item weapon, float health, long at) {
            this.name = name;
            this.weapon = weapon;
            this.health = health;
            this.at = at;
        }
    }

    private static final class Line {
        final String text;
        final long at;

        Line(String text, long at) {
            this.text = text;
            this.at = at;
        }
    }
}

