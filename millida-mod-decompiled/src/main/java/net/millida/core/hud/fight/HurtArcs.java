/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.fight;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.millida.core.hud.HudSnapshot;

public final class HurtArcs {
    public static final long KEEP_MILLIS = 5000L;
    static final int HURT_START = 9;
    static final long SOURCE_WAIT_MILLIS = 100L;
    static final int MAX_ARCS = 8;
    private final List<Arc> arcs = new ArrayList<Arc>();
    private int lastHurt;
    private float lastDir = Float.NaN;
    private boolean pending;
    private long pendingAt;
    private float pendingBearing = Float.NaN;

    public void tick(HudSnapshot game, long now) {
        float chosen;
        boolean settled;
        if (!game.inWorld) {
            this.reset();
            return;
        }
        boolean freshDir = !Float.isNaN(game.hurtDir) && (Float.isNaN(this.lastDir) || game.hurtDir != this.lastDir);
        this.lastDir = game.hurtDir;
        if (game.hurtTime >= 9 && this.lastHurt < 9) {
            this.pending = true;
            this.pendingAt = now;
            this.pendingBearing = Float.NaN;
        }
        this.lastHurt = game.hurtTime;
        this.expire(now);
        if (!this.pending) {
            return;
        }
        if (freshDir) {
            this.pendingBearing = HurtArcs.wrap(game.hurtDir + game.yaw);
        }
        float attacker = Double.isNaN(game.attackerX) || Double.isNaN(game.attackerZ) ? Float.NaN : HurtArcs.bearing(game.x, game.z, game.attackerX, game.attackerZ);
        boolean fromPlayer = !Float.isNaN(attacker);
        boolean bl = settled = fromPlayer || now - this.pendingAt >= 100L;
        if (!settled) {
            return;
        }
        float f = chosen = !Float.isNaN(this.pendingBearing) ? this.pendingBearing : attacker;
        if (!Float.isNaN(chosen)) {
            this.arcs.add(new Arc(chosen, this.pendingAt, fromPlayer));
            while (this.arcs.size() > 8) {
                this.arcs.remove(0);
            }
        }
        this.pending = false;
    }

    public List<Arc> arcs() {
        return Collections.unmodifiableList(this.arcs);
    }

    public void reset() {
        this.arcs.clear();
        this.lastHurt = 0;
        this.lastDir = Float.NaN;
        this.pending = false;
        this.pendingBearing = Float.NaN;
    }

    private void expire(long now) {
        Iterator<Arc> it = this.arcs.iterator();
        while (it.hasNext()) {
            if (now - it.next().at <= 5000L) continue;
            it.remove();
        }
    }

    public static float bearing(double fromX, double fromZ, double toX, double toZ) {
        return HurtArcs.wrap((float)Math.toDegrees(Math.atan2(toZ - fromZ, toX - fromX)));
    }

    public static float screenAngle(float bearing, float yaw) {
        return HurtArcs.wrap(bearing - yaw - 90.0f);
    }

    public static float fade(long age, long duration) {
        if (duration <= 0L || age < 0L || age >= duration) {
            return 0.0f;
        }
        float t = (float)age / (float)duration;
        if (t < 0.08f) {
            return t / 0.08f;
        }
        if (t < 0.55f) {
            return 1.0f - 0.1f * (t - 0.08f) / 0.47f;
        }
        return 0.9f * (1.0f - (t - 0.55f) / 0.45f);
    }

    static float wrap(float degrees) {
        float turned = degrees % 360.0f;
        if (turned >= 180.0f) {
            turned -= 360.0f;
        }
        if (turned < -180.0f) {
            turned += 360.0f;
        }
        return turned;
    }

    public static final class Arc {
        public final float bearing;
        public final long at;
        public final boolean fromPlayer;

        Arc(float bearing, long at, boolean fromPlayer) {
            this.bearing = bearing;
            this.at = at;
            this.fromPlayer = fromPlayer;
        }
    }
}

