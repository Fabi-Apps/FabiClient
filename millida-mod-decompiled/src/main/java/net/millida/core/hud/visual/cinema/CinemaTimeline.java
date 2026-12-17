/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.cinema;

import net.millida.core.hud.visual.cinema.Ramp;

public final class CinemaTimeline {
    public static final String FLASH = "flash";
    public static final String FADE = "fade";
    public static final long DEATH_DESATURATE_MS = 1400L;
    public static final long DEATH_DARKEN_MS = 2200L;
    public static final long RESPAWN_MS = 1100L;
    public static final long RESPAWN_COLOR_MS = 1500L;
    public static final long SLEEP_MS = 1800L;
    public static final long WAKE_MS = 900L;
    public static final long FLASH_MS = 500L;
    public static final long FADE_MS = 700L;
    public static final long JOIN_MS = 1600L;
    public static final long JOIN_ZOOM_MS = 1800L;
    public static final long QUIET_MS = 2000L;
    public static final long REJOIN_MS = 5000L;
    public static final long JOIN_WAIT_MS = 10000L;
    public static final double TELEPORT_BLOCKS = 24.0;
    public static final float DEATH_BLACK = 0.45f;
    public static final float DEATH_VIGNETTE = 0.85f;
    public static final float RESPAWN_BLACK = 0.9f;
    public static final float SLEEP_BLACK = 0.8f;
    public static final float SLEEP_VIGNETTE = 0.6f;
    public static final float FLASH_WHITE = 0.85f;
    public static final float FLASH_VIGNETTE = 0.7f;
    public static final float JOIN_ZOOM = 0.08f;
    public static final float MIN_SCALE = 0.4f;
    private final Ramp black = new Ramp();
    private final Ramp white = new Ramp();
    private final Ramp vignette = new Ramp();
    private final Ramp desaturation = new Ramp();
    private final Ramp zoom = new Ramp();
    private boolean inWorld;
    private boolean known;
    private boolean alive = true;
    private boolean sleeping;
    private String dimension;
    private String server;
    private double x;
    private double y;
    private double z;
    private long leftAt = Long.MIN_VALUE;
    private String leftServer;
    private boolean joinPending;
    private boolean travelPending;
    private long pendingSince;
    private long quietUntil = Long.MIN_VALUE;

    public void observe(Sample sample, Settings settings, long now) {
        boolean changedWorld;
        if (!sample.inWorld) {
            if (this.inWorld) {
                this.leftAt = now;
                this.leftServer = this.server;
            }
            this.inWorld = false;
            this.known = false;
            this.joinPending = false;
            this.travelPending = false;
            return;
        }
        if (!this.inWorld) {
            this.enter(sample, now);
            return;
        }
        if (this.joinPending || this.travelPending) {
            if (!sample.screenOpen || now - this.pendingSince >= 10000L) {
                if (this.joinPending) {
                    this.joined(settings, now);
                } else if (settings.travel) {
                    this.travelled(settings, now);
                }
                this.joinPending = false;
                this.travelPending = false;
                this.quietUntil = now + 2000L;
            }
            this.remember(sample);
            return;
        }
        this.life(sample, settings, now);
        this.rest(sample, settings, now);
        boolean moved = this.moved(sample);
        boolean bl = changedWorld = this.dimension != null && sample.dimension != null && !this.dimension.equals(sample.dimension);
        if (this.alive && now >= this.quietUntil && (changedWorld || moved)) {
            if (settings.travel) {
                this.travelled(settings, now);
            }
            this.quietUntil = now + 1000L;
        }
        this.remember(sample);
    }

    private void enter(Sample sample, long now) {
        this.inWorld = true;
        boolean rejoin = this.leftAt != Long.MIN_VALUE && now - this.leftAt <= 5000L && (this.leftServer == null ? sample.server == null : this.leftServer.equals(sample.server));
        this.joinPending = !rejoin;
        this.travelPending = rejoin;
        this.pendingSince = now;
        this.alive = !(sample.health > -0.5f) || !(sample.health <= 0.0f);
        this.known = true;
        this.sleeping = sample.sleeping;
        this.remember(sample);
    }

    private void life(Sample sample, Settings settings, long now) {
        if (sample.health <= -0.5f) {
            return;
        }
        if (this.alive && sample.health <= 0.0f) {
            this.alive = false;
            if (settings.death) {
                float i = settings.intensity;
                this.desaturation.to(1.0f, now, CinemaTimeline.scaled(1400L, settings), 1);
                this.vignette.to(0.85f * i, now, CinemaTimeline.scaled(1400L, settings), 1);
                this.black.to(0.45f * i, now, CinemaTimeline.scaled(2200L, settings), 0);
            }
        } else if (!this.alive && sample.health > 0.0f) {
            this.alive = true;
            this.quietUntil = now + 2000L;
            if (settings.death) {
                this.black.lift(0.9f * settings.intensity, now);
                this.black.to(0.0f, now, CinemaTimeline.scaled(1100L, settings), 0);
            }
            this.desaturation.to(0.0f, now, CinemaTimeline.scaled(1500L, settings), 0);
            this.vignette.to(0.0f, now, CinemaTimeline.scaled(1500L, settings), 0);
        }
    }

    private void rest(Sample sample, Settings settings, long now) {
        if (sample.sleeping == this.sleeping) {
            return;
        }
        this.sleeping = sample.sleeping;
        if (!settings.sleep && this.sleeping) {
            return;
        }
        if (this.sleeping) {
            this.black.to(0.8f * settings.intensity, now, CinemaTimeline.scaled(1800L, settings), 0);
            this.vignette.to(0.6f * settings.intensity, now, CinemaTimeline.scaled(1800L, settings), 0);
        } else {
            this.black.to(0.0f, now, CinemaTimeline.scaled(900L, settings), 0);
            this.vignette.to(0.0f, now, CinemaTimeline.scaled(900L, settings), 0);
            this.quietUntil = Math.max(this.quietUntil, now + 1000L);
        }
    }

    private boolean moved(Sample sample) {
        double dx = sample.x - this.x;
        double dy = sample.y - this.y;
        double dz = sample.z - this.z;
        return dx * dx + dy * dy + dz * dz > 576.0;
    }

    private void travelled(Settings settings, long now) {
        float i = settings.intensity;
        if (FADE.equals(settings.travelStyle)) {
            this.black.lift(i, now);
            this.black.to(0.0f, now, CinemaTimeline.scaled(700L, settings), 0);
        } else {
            this.white.lift(0.85f * i, now);
            this.white.to(0.0f, now, CinemaTimeline.scaled(500L, settings), 1);
            this.vignette.lift(0.7f * i, now);
            this.vignette.to(this.alive ? 0.0f : this.vignette.target(), now, CinemaTimeline.scaled(700L, settings), 1);
        }
    }

    private void joined(Settings settings, long now) {
        if (!settings.join) {
            return;
        }
        this.black.lift(settings.intensity, now);
        this.black.to(0.0f, now, CinemaTimeline.scaled(1600L, settings), 0);
        if (settings.joinZoom) {
            this.zoom.jump(0.08f * settings.intensity, now);
            this.zoom.to(0.0f, now, CinemaTimeline.scaled(1800L, settings), 1);
        }
    }

    private void remember(Sample sample) {
        if (sample.dimension != null) {
            this.dimension = sample.dimension;
        }
        this.server = sample.server;
        this.x = sample.x;
        this.y = sample.y;
        this.z = sample.z;
    }

    static long scaled(long base, Settings settings) {
        return Math.round((float)base * Math.max(0.4f, settings.scale));
    }

    public boolean known() {
        return this.known;
    }

    public boolean alive() {
        return this.alive;
    }

    public float black(long now) {
        return CinemaTimeline.clamp(this.black.value(now));
    }

    public float white(long now) {
        return CinemaTimeline.clamp(this.white.value(now));
    }

    public float vignette(long now) {
        return CinemaTimeline.clamp(this.vignette.value(now));
    }

    public float desaturation(long now) {
        return CinemaTimeline.clamp(this.desaturation.value(now));
    }

    public float zoom(long now) {
        return Math.max(0.0f, this.zoom.value(now));
    }

    public boolean showing(long now) {
        return this.black(now) > 0.002f || this.white(now) > 0.002f || this.vignette(now) > 0.002f || this.desaturation(now) > 0.002f || this.zoom(now) > 5.0E-4f;
    }

    public void reset(long now) {
        this.black.jump(0.0f, now);
        this.white.jump(0.0f, now);
        this.vignette.jump(0.0f, now);
        this.desaturation.jump(0.0f, now);
        this.zoom.jump(0.0f, now);
        this.inWorld = false;
        this.known = false;
        this.alive = true;
        this.sleeping = false;
        this.dimension = null;
        this.joinPending = false;
        this.travelPending = false;
        this.leftAt = Long.MIN_VALUE;
        this.quietUntil = Long.MIN_VALUE;
    }

    private static float clamp(float value) {
        return value < 0.0f ? 0.0f : (value > 1.0f ? 1.0f : value);
    }

    public static final class Sample {
        public boolean inWorld;
        public boolean screenOpen;
        public float health = -1.0f;
        public boolean sleeping;
        public String dimension;
        public String server;
        public double x;
        public double y;
        public double z;
    }

    public static final class Settings {
        public boolean death = true;
        public boolean sleep = true;
        public boolean travel = true;
        public boolean join = true;
        public boolean joinZoom = true;
        public String travelStyle = "flash";
        public float intensity = 0.7f;
        public float scale = 1.0f;
    }
}

