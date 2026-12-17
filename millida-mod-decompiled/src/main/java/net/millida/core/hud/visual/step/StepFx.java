/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.step;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxPool;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.hud.visual.step.StepMaterial;

public final class StepFx {
    public static final float STRIDE_WALK = 1.35f;
    public static final float STRIDE_SPRINT = 0.95f;
    public static final int MAX_AMOUNT = 10;
    static final double TELEPORT = 3.0;
    static final double GROUND_PROBE = 0.05;
    static final double FLOOR_LIFT = 0.03;
    static final int MAX_PER_STEP = 14;
    private final Random random;
    private final FxPool.Spec spec = new FxPool.Spec();
    private boolean primed;
    private double lastX;
    private double lastZ;
    private double walked;
    private boolean wasGrounded;

    public StepFx(Random random) {
        this.random = random;
    }

    public void reset() {
        this.primed = false;
        this.walked = 0.0;
        this.wasGrounded = false;
    }

    public int tick(FxPool pool, int limit, WorldProbe probe, Look look, double x, double y, double z, boolean onGround, boolean sprinting, boolean swimming, long now) {
        float stride;
        if (probe == null || !look.own) {
            this.reset();
            return 0;
        }
        double dx = x - this.lastX;
        double dz = z - this.lastZ;
        double moved = Math.sqrt(dx * dx + dz * dz);
        this.lastX = x;
        this.lastZ = z;
        if (!this.primed || moved > 3.0 || swimming) {
            this.primed = true;
            this.walked = 0.0;
            this.wasGrounded = onGround;
            return 0;
        }
        boolean landed = onGround && !this.wasGrounded;
        this.wasGrounded = onGround;
        if (!onGround || moved < 0.001 || !sprinting && !look.walking) {
            return landed ? this.thrown(pool, limit, probe, look, x, y, z, sprinting, true, now) : 0;
        }
        this.walked += moved;
        float f = stride = sprinting ? 0.95f : 1.35f;
        if (this.walked < (double)stride) {
            return landed ? this.thrown(pool, limit, probe, look, x, y, z, sprinting, true, now) : 0;
        }
        this.walked -= (double)stride;
        if (this.walked > (double)stride) {
            this.walked = 0.0;
        }
        return this.thrown(pool, limit, probe, look, x, y, z, sprinting, false, now);
    }

    private int thrown(FxPool pool, int limit, WorldProbe probe, Look look, double x, double y, double z, boolean sprinting, boolean landing, long now) {
        int bx = (int)Math.floor(x);
        int bz = (int)Math.floor(z);
        int feet = (int)Math.floor(y + 0.001);
        int under = (int)Math.floor(y - 0.05);
        if (look.splashes && probe.kind(bx, feet, bz) == 2) {
            return this.splash(pool, limit, look, x, y, z, sprinting, landing, now);
        }
        int material = StepMaterial.of(probe.stepSound(bx, under, bz));
        if (material == 0) {
            return 0;
        }
        float power = (0.4f + 0.12f * (float)look.amount) * (sprinting ? 1.5f : 1.0f) * (landing ? 1.3f : 1.0f);
        int pieces = Math.min(14, Math.max(1, Math.round(power * 3.0f)));
        int base = StepMaterial.color(material) | 0xFF000000;
        int made = 0;
        for (int n = 0; n < pieces; ++n) {
            boolean puff = StepMaterial.puffs(material) && n < (pieces + 1) / 2;
            float angle = this.random.nextFloat() * 6.2832f;
            float out = (puff ? 0.25f : 0.5f) + this.random.nextFloat() * 0.5f;
            int tint = FxColor.lerp(base, -14671840, this.random.nextFloat() * 0.35f);
            if (puff) {
                this.spec.reset(0, 0, now, 380 + this.random.nextInt(260)).at(x + (double)(this.random.nextFloat() - 0.5f) * 0.3, y + 0.03, z + (double)(this.random.nextFloat() - 0.5f) * 0.3).velocity((float)Math.cos(angle) * out * 0.5f, 0.35f + this.random.nextFloat() * 0.3f, (float)Math.sin(angle) * out * 0.5f).size(0.12f * power, 0.34f * power).colors(tint, tint);
                this.spec.alpha = 0.55f;
                this.spec.drag = 2.5f;
                this.spec.fadeFrom = 0.2f;
            } else {
                this.spec.reset(0, 6, now, 320 + this.random.nextInt(220)).at(x, y + 0.03, z).velocity((float)Math.cos(angle) * out, 1.0f + this.random.nextFloat() * 0.9f * power, (float)Math.sin(angle) * out).size(0.045f + this.random.nextFloat() * 0.03f, 0.03f).colors(tint, tint);
                this.spec.gravity = -9.0f;
                this.spec.drag = 0.8f;
                this.spec.angle = this.random.nextFloat() * 6.2832f;
                this.spec.spin = (this.random.nextFloat() - 0.5f) * 8.0f;
                this.spec.fadeFrom = 0.6f;
            }
            if (!pool.spawn(this.spec, limit)) continue;
            ++made;
        }
        if (look.sparks && (sprinting || landing) && StepMaterial.sparks(material)) {
            made += this.sparks(pool, limit, x, y, z, now);
        }
        return made;
    }

    private int sparks(FxPool pool, int limit, double x, double y, double z, long now) {
        int made = 0;
        int count = 2 + this.random.nextInt(3);
        for (int n = 0; n < count; ++n) {
            float angle = this.random.nextFloat() * 6.2832f;
            float speed = 0.8f + this.random.nextFloat() * 0.9f;
            this.spec.reset(2, 5, now, 160 + this.random.nextInt(140)).at(x, y + 0.03, z).velocity((float)Math.cos(angle) * speed, 0.7f + this.random.nextFloat() * 0.8f, (float)Math.sin(angle) * speed).size(0.03f, 0.01f).colors(-5720, -26052);
            this.spec.gravity = -7.0f;
            this.spec.glow = 0.8f;
            this.spec.fadeFrom = 0.4f;
            if (!pool.spawn(this.spec, limit)) continue;
            ++made;
        }
        return made;
    }

    private int splash(FxPool pool, int limit, Look look, double x, double y, double z, boolean sprinting, boolean landing, long now) {
        int count = 4 + look.amount / 2 + (sprinting ? 3 : 0) + (landing ? 2 : 0);
        int made = 0;
        for (int n = 0; n < count; ++n) {
            float angle = this.random.nextFloat() * 6.2832f;
            float out = 0.3f + this.random.nextFloat() * 0.6f;
            this.spec.reset(0, 4, now, 330 + this.random.nextInt(200)).at(x, y + 0.1, z).velocity((float)Math.cos(angle) * out, 1.1f + this.random.nextFloat() * 0.9f, (float)Math.sin(angle) * out).size(0.07f, 0.04f).colors(-4201473, -8405009);
            this.spec.gravity = -9.0f;
            this.spec.fadeFrom = 0.55f;
            if (!pool.spawn(this.spec, limit)) continue;
            ++made;
        }
        this.spec.reset(1, 1, now, 420).at(x, y + 0.02, z).size(0.1f, 0.7f).colors(-2100737, -4201473);
        this.spec.alpha = 0.7f;
        this.spec.fadeFrom = 0.2f;
        if (pool.spawn(this.spec, limit)) {
            ++made;
        }
        return made;
    }

    public static final class Look {
        public int amount = 5;
        public boolean walking = true;
        public boolean sparks = true;
        public boolean splashes = true;
        public boolean own = true;
    }
}

