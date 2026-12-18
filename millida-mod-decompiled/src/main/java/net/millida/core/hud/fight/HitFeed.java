/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.fight.CritWatch;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class HitFeed {
    public static final long KEEP_MILLIS = 2000L;
    static final long KILL_WINDOW_MILLIS = 3000L;
    static final long FRESH_HIT_MILLIS = 1000L;
    static final long KILL_JOINS_HIT_MILLIS = 400L;
    static final float LEAST_DAMAGE = 0.05f;
    static final int MAX_MARKS = 6;
    static final int MAX_NUMBERS = 12;
    private final CritWatch crits;
    private Kill lastKill;
    private final List<Mark> marks = new ArrayList<Mark>();
    private final List<Damage> damage = new ArrayList<Damage>();
    private long seenHitAt = -1L;
    private long hitAt = -1L;
    private boolean present;
    private int targetId = -1;
    private String targetName = "";
    private float targetHealth;
    private boolean targetPlayer;
    private double targetX = Double.NaN;
    private double targetY;
    private double targetZ;
    private float targetHeight;
    private int seeds;

    public HitFeed() {
        this(CritWatch.client());
    }

    HitFeed(CritWatch crits) {
        this.crits = crits;
    }

    public void observe(HudSnapshot game, long lastHitAt, long now) {
        HudSnapshot.Target target;
        if (!game.inWorld) {
            this.reset();
            return;
        }
        this.expire(now);
        if (lastHitAt > 0L && lastHitAt != this.seenHitAt) {
            this.seenHitAt = lastHitAt;
            if (now - lastHitAt <= 1000L) {
                this.hitAt = now;
                this.add(new Mark(now, game.aimPlayer, false, this.crits.crit(lastHitAt)));
            }
        }
        if ((target = game.target) != null && this.present && this.same(target)) {
            float drop = this.targetHealth - target.health;
            if (drop >= 0.05f) {
                this.number(drop, now, target);
            }
        } else if (target == null && this.present && this.targetHealth > 0.0f && this.hitAt >= 0L && now - this.hitAt <= 3000L) {
            this.killed(now);
        }
        this.remember(target);
    }

    private void killed(long now) {
        Mark last;
        Mark mark = last = this.marks.isEmpty() ? null : this.marks.get(this.marks.size() - 1);
        if (last != null && now - last.at <= 400L) {
            last.kill = true;
        } else {
            this.add(new Mark(now, this.targetPlayer, true));
        }
        if (!Double.isNaN(this.targetX)) {
            this.damage(new Damage(this.targetHealth, now, this.targetPlayer, true, this.targetX, this.targetY + (double)this.targetHeight, this.targetZ, this.seeds++));
        }
        this.lastKill = new Kill(this.targetName, this.targetPlayer, this.targetHealth, now);
        this.hitAt = -1L;
    }

    private void number(float amount, long now, HudSnapshot.Target target) {
        if (target.placed()) {
            this.damage(new Damage(amount, now, target.player, false, target.x, target.y + (double)target.height, target.z, this.seeds++));
        }
    }

    private boolean same(HudSnapshot.Target target) {
        return target.id >= 0 || this.targetId >= 0 ? target.id == this.targetId : target.name.equals(this.targetName);
    }

    private void remember(HudSnapshot.Target target) {
        boolean bl = this.present = target != null;
        if (target == null) {
            return;
        }
        this.targetId = target.id;
        this.targetName = target.name;
        this.targetHealth = target.health;
        this.targetPlayer = target.player;
        this.targetX = target.x;
        this.targetY = target.y;
        this.targetZ = target.z;
        this.targetHeight = target.height;
    }

    private void add(Mark mark) {
        this.marks.add(mark);
        while (this.marks.size() > 6) {
            this.marks.remove(0);
        }
    }

    private void damage(Damage value) {
        this.damage.add(value);
        while (this.damage.size() > 12) {
            this.damage.remove(0);
        }
    }

    private void expire(long now) {
        Iterator it = this.marks.iterator();
        while (it.hasNext()) {
            if (now - ((Mark)it.next()).at <= 2000L) continue;
            it.remove();
        }
        it = this.damage.iterator();
        while (it.hasNext()) {
            if (now - ((Damage)it.next()).at <= 2000L) continue;
            it.remove();
        }
    }

    public List<Mark> marks() {
        return Collections.unmodifiableList(this.marks);
    }

    public List<Damage> damage() {
        return Collections.unmodifiableList(this.damage);
    }

    public Kill lastKill() {
        return this.lastKill;
    }

    public void reset() {
        this.marks.clear();
        this.damage.clear();
        this.seenHitAt = -1L;
        this.hitAt = -1L;
        this.present = false;
        this.targetId = -1;
        this.targetName = "";
        this.targetX = Double.NaN;
        this.lastKill = null;
    }

    public static String amount(float value) {
        float tenths = (float)Math.round(value * 10.0f) / 10.0f;
        if (tenths == (float)Math.round(tenths)) {
            return String.valueOf(Math.round(tenths));
        }
        return String.valueOf(tenths);
    }

    public static final class Mark {
        public final long at;
        public final boolean player;
        public final boolean crit;
        boolean kill;

        Mark(long at, boolean player, boolean kill) {
            this(at, player, kill, false);
        }

        Mark(long at, boolean player, boolean kill, boolean crit) {
            this.at = at;
            this.player = player;
            this.kill = kill;
            this.crit = crit;
        }

        public boolean kill() {
            return this.kill;
        }
    }

    public static final class Damage {
        public final float amount;
        public final long at;
        public final boolean player;
        public final boolean kill;
        public final double x;
        public final double y;
        public final double z;
        public final int seed;

        Damage(float amount, long at, boolean player, boolean kill, double x, double y, double z, int seed) {
            this.amount = amount;
            this.at = at;
            this.player = player;
            this.kill = kill;
            this.x = x;
            this.y = y;
            this.z = z;
            this.seed = seed;
        }
    }

    public static final class Kill {
        public final String name;
        public final boolean player;
        public final float health;
        public final long at;

        Kill(String name, boolean player, float health, long at) {
            this.name = name == null ? "" : name;
            this.player = player;
            this.health = health;
            this.at = at;
        }
    }
}

