/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.fight.HitFeed;

public final class KillStreak {
    public static final int MAX_LEVEL = 5;
    static final int[] SEMITONES = new int[]{0, 2, 4, 5, 7, 9, 11, 12};
    public static final long DEFAULT_WINDOW_MS = 8000L;
    private static final KillStreak SOUND = new KillStreak();
    private int streak;
    private long lastKillAt = Long.MIN_VALUE;
    private long seenKillAt = Long.MIN_VALUE;
    private boolean primed;

    public static KillStreak sound() {
        return SOUND;
    }

    public synchronized int kill(long now, long windowMs) {
        this.streak = this.lastKillAt != Long.MIN_VALUE && now >= this.lastKillAt && now - this.lastKillAt <= windowMs ? this.streak + 1 : 1;
        this.lastKillAt = now;
        return this.streak;
    }

    public synchronized int streak(long now, long windowMs) {
        return this.lastKillAt != Long.MIN_VALUE && now >= this.lastKillAt && now - this.lastKillAt <= windowMs ? this.streak : 0;
    }

    public synchronized int observe(HudSnapshot game, HitFeed.Kill kill, boolean mobs, long windowMs, long now) {
        if (!game.inWorld || KillStreak.dead(game)) {
            this.reset();
            return 0;
        }
        if (!this.primed) {
            this.primed = true;
            this.seenKillAt = kill == null ? Long.MIN_VALUE : kill.at;
            return 0;
        }
        if (kill == null || kill.at == this.seenKillAt) {
            return 0;
        }
        this.seenKillAt = kill.at;
        if (kill.name.isEmpty() || !kill.player && !mobs) {
            return 0;
        }
        return this.kill(now, windowMs);
    }

    public synchronized void reset() {
        this.streak = 0;
        this.lastKillAt = Long.MIN_VALUE;
        this.primed = false;
    }

    static boolean dead(HudSnapshot game) {
        return game.health > -0.5f && game.health <= 0.0f;
    }

    public static int level(int streak) {
        return streak < 2 ? 0 : Math.min(5, streak - 1);
    }

    public static float pitch(int step) {
        int index = Math.max(0, Math.min(SEMITONES.length - 1, step - 1));
        return (float)Math.pow(2.0, (double)SEMITONES[index] / 12.0);
    }
}

