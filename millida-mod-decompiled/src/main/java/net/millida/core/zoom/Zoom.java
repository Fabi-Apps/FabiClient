/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.zoom;

import net.millida.core.hud.visual.cinema.CinemaLook;

public final class Zoom {
    public static final double DEFAULT_DIVISOR = 4.0;
    public static final double MIN_DIVISOR = 1.5;
    public static final double MAX_DIVISOR = 50.0;
    public static final int DEFAULT_CINEMATIC_SPEED = 5;
    public static final int MIN_CINEMATIC_SPEED = 1;
    public static final int MAX_CINEMATIC_SPEED = 10;
    static final double CINEMATIC_RATE_PER_STEP = 3.0;
    static final double FIRST_FRAME_SECONDS = 0.016666666666666666;
    static final double MAX_FRAME_SECONDS = 0.25;
    static final double WHEEL_STEP = 1.25;
    static final double MAX_WHEEL_PER_EVENT = 3.0;
    static final double RATE_PER_SECOND = 14.0;
    static final double SETTLED = 1.0E-4;
    static final float SCOPE_MODIFIER = 0.1f;
    static final float SCOPE_MARGIN = 0.05f;
    private static final double NANOS_PER_SECOND = 1.0E9;
    static final Gate ALWAYS = new Gate(){

        @Override
        public boolean enabled() {
            return true;
        }

        @Override
        public double divisor() {
            return 4.0;
        }

        @Override
        public boolean smooth() {
            return true;
        }

        @Override
        public boolean scroll() {
            return true;
        }
    };
    private static final Zoom CLIENT = new Zoom();
    private volatile Gate gate = ALWAYS;
    private boolean held;
    private double divisor = 4.0;
    private double factor = 1.0;
    private double progress;
    private boolean timed;
    private long lastNanos;
    private boolean ownsSmoothCamera;
    private double pendingX;
    private double pendingY;
    private boolean mouseTimed;
    private long mouseNanos;

    public static Zoom client() {
        return CLIENT;
    }

    public void gate(Gate value) {
        this.gate = value == null ? ALWAYS : value;
    }

    public void input(boolean keyDown, boolean blocked) {
        boolean bl = this.held = keyDown && !blocked && this.gate.enabled();
        if (!this.held) {
            this.divisor = Math.max(1.5, Math.min(50.0, this.gate.divisor()));
        }
    }

    public boolean active() {
        return this.held;
    }

    public boolean smoothCamera(boolean current) {
        boolean wanted;
        boolean bl = wanted = this.held && this.gate.cinematic();
        if (wanted && !current) {
            this.ownsSmoothCamera = true;
            return true;
        }
        if (!wanted && this.ownsSmoothCamera) {
            this.ownsSmoothCamera = false;
            return false;
        }
        return current;
    }

    public void smoothMouse(double[] turn, long nanos) {
        if (!this.held || !this.gate.cinematic()) {
            this.pendingX = 0.0;
            this.pendingY = 0.0;
            this.mouseTimed = false;
            CinemaLook.smooth(turn, nanos);
            return;
        }
        double seconds = this.mouseTimed ? (double)(nanos - this.mouseNanos) / 1.0E9 : 0.016666666666666666;
        this.mouseTimed = true;
        this.mouseNanos = nanos;
        seconds = Math.max(0.0, Math.min(0.25, seconds));
        int speed = Math.max(1, Math.min(10, this.gate.cinematicSpeed()));
        double share = 1.0 - Math.exp((double)(-speed) * 3.0 * seconds);
        this.pendingX += turn[0];
        this.pendingY += turn[1];
        turn[0] = this.pendingX * share;
        turn[1] = this.pendingY * share;
        this.pendingX -= turn[0];
        this.pendingY -= turn[1];
    }

    public boolean scroll(double amount) {
        if (!this.held || !this.gate.scroll()) {
            return false;
        }
        if (amount != 0.0 && !Double.isNaN(amount)) {
            double notches = Math.max(-3.0, Math.min(3.0, amount));
            this.divisor = Math.max(1.5, Math.min(50.0, this.divisor * Math.pow(1.25, notches)));
        }
        return true;
    }

    public double advance(long nanos) {
        double target;
        double d = target = this.held ? 1.0 / this.divisor : 1.0;
        if (!this.timed) {
            this.timed = true;
            this.lastNanos = nanos;
        }
        double seconds = Math.max(0.0, (double)(nanos - this.lastNanos) / 1.0E9);
        this.lastNanos = nanos;
        this.factor += (target - this.factor) * (1.0 - Math.exp(-14.0 * seconds));
        if (!this.gate.smooth() || Math.abs(target - this.factor) < 1.0E-4) {
            this.factor = target;
        }
        double reached = this.held ? 1.0 : 0.0;
        this.progress += (reached - this.progress) * (1.0 - Math.exp(-14.0 * seconds));
        if (!this.gate.smooth() || Math.abs(reached - this.progress) < 1.0E-4) {
            this.progress = reached;
        }
        return this.factor * this.gate.fov();
    }

    public float progress() {
        return (float)Math.max(0.0, Math.min(1.0, this.progress));
    }

    public double factor() {
        return this.factor * this.gate.mouse();
    }

    public float fovEffect(float modifier) {
        if (Float.isNaN(modifier) || Float.isInfinite(modifier) || modifier <= 0.15f) {
            return modifier;
        }
        double kept = this.gate.fovEffects();
        if (Double.isNaN(kept) || kept >= 1.0) {
            return modifier;
        }
        return (float)(1.0 + ((double)modifier - 1.0) * Math.max(0.0, kept));
    }

    public float turn(float delta) {
        double scale = this.factor();
        if (scale == 1.0) {
            return delta;
        }
        return (float)((double)delta * scale);
    }

    public static interface Gate {
        public boolean enabled();

        public double divisor();

        public boolean smooth();

        public boolean scroll();

        default public double fov() {
            return 1.0;
        }

        default public boolean cinematic() {
            return false;
        }

        default public int cinematicSpeed() {
            return 5;
        }

        default public double mouse() {
            return 1.0;
        }

        default public double fovEffects() {
            return 1.0;
        }
    }
}

