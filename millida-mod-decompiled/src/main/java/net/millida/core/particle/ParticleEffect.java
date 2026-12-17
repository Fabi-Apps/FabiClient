/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

import net.millida.core.particle.Molang;
import net.millida.core.particle.ParticleTint;
import net.millida.core.particle.ParticleUv;

public final class ParticleEffect {
    public static final int MAX_PARTICLES = 256;
    private final String identifier;
    private final boolean looping;
    private final float activeSeconds;
    private final float sleepSeconds;
    private final Molang.Expr spawnRate;
    private final int instantCount;
    private final int maxParticles;
    private final Shape shape;
    private final Molang.Expr[] offset;
    private final Molang.Expr[] halfSize;
    private final Molang.Expr radius;
    private final boolean surfaceOnly;
    private final Molang.Expr lifetime;
    private final Molang.Expr speed;
    private final float[] acceleration;
    private final float drag;
    private final Molang.Expr sizeX;
    private final Molang.Expr sizeY;
    private final ParticleUv uv;
    private final ParticleTint tint;
    private final Molang.Expr spin;
    private final Molang.Expr spinRate;
    private Molang.Expr[] parametric;

    ParticleEffect(String identifier, boolean looping, float activeSeconds, float sleepSeconds, Molang.Expr spawnRate, int instantCount, int maxParticles, Shape shape, Molang.Expr[] offset, Molang.Expr[] halfSize, Molang.Expr radius, boolean surfaceOnly, Molang.Expr lifetime, Molang.Expr speed, float[] acceleration, float drag, Molang.Expr sizeX, Molang.Expr sizeY, ParticleUv uv, ParticleTint tint, Molang.Expr spin, Molang.Expr spinRate) {
        this.identifier = identifier;
        this.looping = looping;
        this.activeSeconds = activeSeconds;
        this.sleepSeconds = sleepSeconds;
        this.spawnRate = spawnRate;
        this.instantCount = instantCount;
        this.maxParticles = Math.max(1, Math.min(256, maxParticles));
        this.shape = shape;
        this.offset = offset;
        this.halfSize = halfSize;
        this.radius = radius;
        this.surfaceOnly = surfaceOnly;
        this.lifetime = lifetime;
        this.speed = speed;
        this.acceleration = acceleration;
        this.drag = drag;
        this.sizeX = sizeX;
        this.sizeY = sizeY;
        this.uv = uv;
        this.tint = tint;
        this.spin = spin;
        this.spinRate = spinRate;
    }

    public Molang.Expr[] parametric() {
        return this.parametric;
    }

    ParticleEffect withParametric(Molang.Expr[] position) {
        this.parametric = position;
        return this;
    }

    public String identifier() {
        return this.identifier;
    }

    public boolean looping() {
        return this.looping;
    }

    public float activeSeconds() {
        return this.activeSeconds;
    }

    public float sleepSeconds() {
        return this.sleepSeconds;
    }

    public float spawnRate(Molang.Vars vars) {
        return this.spawnRate == null ? 0.0f : Math.max(0.0f, this.spawnRate.eval(vars));
    }

    public int instantCount() {
        return this.instantCount;
    }

    public int maxParticles() {
        return this.maxParticles;
    }

    public Shape shape() {
        return this.shape;
    }

    public float offset(int axis, Molang.Vars vars) {
        return this.offset == null || this.offset[axis] == null ? 0.0f : this.offset[axis].eval(vars);
    }

    public float halfSize(int axis, Molang.Vars vars) {
        return this.halfSize == null || this.halfSize[axis] == null ? 0.0f : this.halfSize[axis].eval(vars);
    }

    public float radius(Molang.Vars vars) {
        return this.radius == null ? 0.0f : this.radius.eval(vars);
    }

    public boolean surfaceOnly() {
        return this.surfaceOnly;
    }

    public float lifetime(Molang.Vars vars) {
        return this.lifetime == null ? 1.0f : Math.max(0.02f, this.lifetime.eval(vars));
    }

    public float speed(Molang.Vars vars) {
        return this.speed == null ? 0.0f : this.speed.eval(vars);
    }

    public float acceleration(int axis) {
        return this.acceleration == null ? 0.0f : this.acceleration[axis];
    }

    public float drag() {
        return this.drag;
    }

    public float sizeX(Molang.Vars vars) {
        return this.sizeX == null ? 0.1f : this.sizeX.eval(vars);
    }

    public float sizeY(Molang.Vars vars) {
        return this.sizeY == null ? 0.1f : this.sizeY.eval(vars);
    }

    public ParticleUv uv() {
        return this.uv;
    }

    public ParticleTint tint() {
        return this.tint;
    }

    public float spin(Molang.Vars vars) {
        return this.spin == null ? 0.0f : this.spin.eval(vars);
    }

    public float spinRate(Molang.Vars vars) {
        return this.spinRate == null ? 0.0f : this.spinRate.eval(vars);
    }

    public static enum Shape {
        POINT,
        BOX,
        SPHERE,
        DISC;

    }
}

