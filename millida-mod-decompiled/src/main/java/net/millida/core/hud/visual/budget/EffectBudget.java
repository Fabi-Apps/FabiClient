/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.budget;

import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.play.IdleWindow;
import net.millida.core.hud.visual.fx.FxScene;

public final class EffectBudget {
    public static final float LOW_FPS = 45.0f;
    public static final float HIGH_FPS = 55.0f;
    public static final long LOW_HOLD_MS = 5000L;
    public static final long HIGH_HOLD_MS = 3000L;
    public static final long MAX_HIGH_HOLD_MS = 60000L;
    public static final long RELAPSE_MS = 30000L;
    public static final long SAMPLE_MS = 250L;
    public static final float SMOOTHING = 0.3f;
    public static final long WINDOW_MS = 2000L;
    public static final long HELD_GRACE_MS = 2000L;
    public static final long DEFAULT_BUDGET_NANOS = 300000L;
    public static final String CAMERA_EFFECTS = "camera_effects";
    public static final int OFF = 0;
    public static final int LOW = 1;
    public static final int MEDIUM = 2;
    public static final int FULL = 3;
    private static final float[] SHARE = new float[]{0.0f, 0.35f, 0.65f, 1.0f};
    private static final EffectBudget CLIENT = new EffectBudget();
    private final Map<String, Slot> slots = new LinkedHashMap<String, Slot>();
    private float smoothed = -1.0f;
    private long lastSample = Long.MIN_VALUE;
    private long belowSince = -1L;
    private long aboveSince = -1L;
    private boolean decorativeOff;
    private long highHold = 3000L;
    private long backOnAt = Long.MIN_VALUE;
    private long heldUntil = Long.MIN_VALUE;
    private boolean lowQuality;
    private boolean lowQualityKnown;

    public static EffectBudget client() {
        return CLIENT;
    }

    public Slot slot(String id) {
        return this.slot(id, 300000L);
    }

    public synchronized Slot slot(String id, long budgetNanos) {
        Slot slot = this.slots.get(id);
        if (slot == null) {
            slot = new Slot(id, budgetNanos);
            this.slots.put(id, slot);
        }
        return slot;
    }

    public void lowQuality(boolean value) {
        this.lowQuality = value;
        this.lowQualityKnown = true;
    }

    private boolean low() {
        return this.lowQualityKnown ? this.lowQuality : FxScene.lowQuality();
    }

    public void sample(float fps, long now) {
        this.sample(fps, now, false);
    }

    public void sample(float fps, long now, boolean held) {
        if (held) {
            this.heldUntil = now + 2000L;
            this.belowSince = -1L;
            this.aboveSince = -1L;
            this.lastSample = now;
            return;
        }
        if (this.heldUntil != Long.MIN_VALUE && now < this.heldUntil) {
            this.lastSample = now;
            return;
        }
        if (fps <= 0.0f) {
            return;
        }
        this.smoothed = this.smoothed < 0.0f ? fps : this.smoothed + (fps - this.smoothed) * 0.3f;
        this.lastSample = now;
        if (this.decorativeOff) {
            this.belowSince = -1L;
            if (this.smoothed > 55.0f) {
                if (this.aboveSince < 0L) {
                    this.aboveSince = now;
                } else if (now - this.aboveSince >= this.highHold) {
                    this.decorativeOff = false;
                    this.aboveSince = -1L;
                    this.backOnAt = now;
                }
            } else {
                this.aboveSince = -1L;
            }
            return;
        }
        this.aboveSince = -1L;
        if (this.smoothed < 45.0f) {
            if (this.belowSince < 0L) {
                this.belowSince = now;
            } else if (now - this.belowSince >= 5000L) {
                this.decorativeOff = true;
                this.belowSince = -1L;
                boolean relapse = this.backOnAt != Long.MIN_VALUE && now - this.backOnAt <= 30000L;
                this.highHold = relapse ? Math.min(60000L, this.highHold * 2L) : 3000L;
            }
        } else {
            this.belowSince = -1L;
        }
    }

    public void poll(long now) {
        if (this.lastSample != Long.MIN_VALUE && now >= this.lastSample && now - this.lastSample < 250L) {
            return;
        }
        Hud hud = HudHooks.hud();
        int fps = hud == null ? -1 : hud.fps();
        boolean held = IdleWindow.held();
        if (fps > 0 || held) {
            this.sample(fps, now, held);
        } else {
            this.lastSample = now;
        }
    }

    public float smoothedFps() {
        return this.smoothed;
    }

    public boolean decorative(long now) {
        this.poll(now);
        return !this.decorativeOff;
    }

    boolean decorativeOff() {
        return this.decorativeOff;
    }

    public int quality(Slot slot, long now) {
        if (!this.decorative(now)) {
            return 0;
        }
        int quality = slot.ownQuality();
        return this.low() ? Math.min(1, quality) : quality;
    }

    public float share(Slot slot, long now) {
        return SHARE[this.quality(slot, now)];
    }

    public static float share(int quality) {
        return SHARE[Math.max(0, Math.min(3, quality))];
    }

    public static boolean cameraAllowed(String moduleId) {
        Hud hud = HudHooks.hud();
        return hud != null && hud.active(moduleId) && !hud.policy().blocks(CAMERA_EFFECTS);
    }

    public synchronized void reset() {
        this.smoothed = -1.0f;
        this.lastSample = Long.MIN_VALUE;
        this.belowSince = -1L;
        this.aboveSince = -1L;
        this.decorativeOff = false;
        this.highHold = 3000L;
        this.backOnAt = Long.MIN_VALUE;
        this.heldUntil = Long.MIN_VALUE;
        for (Slot slot : this.slots.values()) {
            slot.reset();
        }
    }

    public static final class Slot {
        private final String id;
        private final long budgetNanos;
        private long windowStart = Long.MIN_VALUE;
        private long spent;
        private int frames;
        private int quality = 3;

        Slot(String id, long budgetNanos) {
            this.id = id;
            this.budgetNanos = Math.max(1L, budgetNanos);
        }

        public String id() {
            return this.id;
        }

        public long budgetNanos() {
            return this.budgetNanos;
        }

        public void spent(long nanos, long now) {
            if (this.windowStart == Long.MIN_VALUE || now < this.windowStart) {
                this.windowStart = now;
                this.spent = 0L;
                this.frames = 0;
            }
            this.spent += Math.max(0L, nanos);
            ++this.frames;
            if (now - this.windowStart < 2000L) {
                return;
            }
            long average = this.spent / (long)Math.max(1, this.frames);
            if (average > this.budgetNanos && this.quality > 1) {
                --this.quality;
            } else if (average * 3L < this.budgetNanos && this.quality < 3) {
                ++this.quality;
            }
            this.windowStart = now;
            this.spent = 0L;
            this.frames = 0;
        }

        int ownQuality() {
            return this.quality;
        }

        void reset() {
            this.windowStart = Long.MIN_VALUE;
            this.spent = 0L;
            this.frames = 0;
            this.quality = 3;
        }
    }
}

