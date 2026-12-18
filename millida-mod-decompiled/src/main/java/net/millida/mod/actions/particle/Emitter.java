/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1297
 *  net.minecraft.class_1309
 *  net.minecraft.class_1937
 *  net.minecraft.class_2338
 *  net.minecraft.class_238
 *  net.minecraft.class_243
 *  net.minecraft.class_2680
 *  net.minecraft.class_7923
 *  org.joml.Matrix3f
 *  org.joml.Quaternionf
 *  org.joml.Quaternionfc
 *  org.joml.Vector3d
 *  org.joml.Vector3dc
 *  org.joml.Vector3f
 */
package net.millida.mod.actions.particle;

import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import net.millida.mod.actions.bedrock.EntityRuntime;
import net.millida.mod.actions.compat.Client;
import net.millida.mod.actions.molang.MolangContext;
import net.millida.mod.actions.molang.MolangExpr;
import net.millida.mod.actions.molang.MolangScope;
import net.millida.mod.actions.molang.MolangVars;
import net.millida.mod.actions.particle.BedrockParticles;
import net.millida.mod.actions.particle.ParticleDef;
import net.millida.mod.actions.particle.RuntimeEffects;
import net.minecraft.class_1297;
import net.minecraft.class_1309;
import net.minecraft.class_1937;
import net.minecraft.class_2338;
import net.minecraft.class_238;
import net.minecraft.class_243;
import net.minecraft.class_2680;
import net.minecraft.class_7923;
import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3d;
import org.joml.Vector3dc;
import org.joml.Vector3f;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

public final class Emitter {
    static final int V_EMITTER_AGE = MolangVars.id("emitter_age");
    static final int V_EMITTER_LIFETIME = MolangVars.id("emitter_lifetime");
    static final int[] V_EMITTER_RANDOM = new int[]{MolangVars.id("emitter_random_1"), MolangVars.id("emitter_random_2"), MolangVars.id("emitter_random_3"), MolangVars.id("emitter_random_4")};
    static final int V_PARTICLE_AGE = MolangVars.id("particle_age");
    static final int V_PARTICLE_LIFETIME = MolangVars.id("particle_lifetime");
    static final int[] V_PARTICLE_RANDOM = new int[]{MolangVars.id("particle_random_1"), MolangVars.id("particle_random_2"), MolangVars.id("particle_random_3"), MolangVars.id("particle_random_4")};
    private static final SplittableRandom RANDOM = new SplittableRandom();
    final ParticleDef def;
    final MolangContext ctx;
    final MolangScope vars;
    final class_1297 actor;
    final RuntimeEffects owner;
    final String locator;
    boolean bound;
    final Vector3d pos = new Vector3d();
    final Matrix3f rot = new Matrix3f();
    boolean placed;
    double age;
    boolean started;
    boolean expired;
    boolean active;
    boolean suspended;
    boolean begun;
    private boolean expirationFired;
    double activeTime;
    double sleepTime;
    double loopStart;
    double spawnAccum;
    int burst;
    Vector3d inheritVelocity;
    private int timelineIndex;
    private double suspendedSince = -1.0;
    final float[] rand = new float[4];
    final List<P> particles = new ArrayList<P>();

    Emitter(ParticleDef def, MolangContext ctx, class_1297 actor, RuntimeEffects owner, String locator, boolean bound) {
        this.def = def;
        this.ctx = ctx;
        this.vars = ctx.vars;
        this.actor = actor;
        this.owner = owner;
        this.locator = locator;
        this.bound = bound;
        for (int i = 0; i < 4; ++i) {
            this.rand[i] = (float)RANDOM.nextDouble();
            this.vars.set(V_EMITTER_RANDOM[i], this.rand[i]);
        }
        this.vars.set(V_EMITTER_AGE, 0.0);
    }

    public void expire() {
        this.expired = true;
    }

    boolean finished() {
        return this.expired && this.particles.isEmpty();
    }

    void setup(float partialTick, double dt, long frame) {
        class_1309 l;
        MolangContext c = this.ctx;
        c.actor = this.actor;
        class_1297 class_12972 = this.actor;
        c.entity = class_12972 instanceof class_1309 ? (l = (class_1309)class_12972) : null;
        c.partialTick = partialTick;
        c.deltaTime = dt;
        c.frame = frame;
        c.owner = this.owner != null ? this.owner.runtime : null;
        c.frameCache.clear();
    }

    boolean place(float partialTick) {
        if (this.owner != null && this.actor != null && (this.bound || !this.placed)) {
            int r = this.owner.resolve(this.actor, this.locator, partialTick, this.pos, this.rot, !this.placed);
            if (r == 2) {
                this.expire();
                this.bound = false;
            } else if (r == 0) {
                this.placed = true;
                this.suspended = false;
            } else {
                this.suspended = true;
            }
            return this.placed;
        }
        return this.placed;
    }

    void update(double dt, BedrockParticles.Frame f) {
        if (!this.place(f.partialTick)) {
            if (this.suspendedSince < 0.0) {
                this.suspendedSince = f.time;
            }
            if (f.time - this.suspendedSince > 1.0) {
                this.expire();
            }
            if (this.expired) {
                this.particles.clear();
            }
        } else {
            MolangScope v = this.vars;
            MolangContext c = this.ctx;
            c.temps.clear();
            if (!this.started) {
                this.started = true;
                for (String string : this.def.emitterCreationEvents) {
                    BedrockParticles.event(this, string, null);
                }
            } else if (!this.suspended) {
                this.age += dt;
            }
            v.set(V_EMITTER_AGE, this.age);
            v.set(V_EMITTER_LIFETIME, this.activeTime);
            for (int i = 0; i < 4; ++i) {
                v.set(V_EMITTER_RANDOM[i], this.rand[i]);
            }
            this.curves();
            if (this.def.emitterPerUpdate != null) {
                this.def.emitterPerUpdate.exec(c);
            }
            if (!this.expired && !this.suspended) {
                this.lifetime(dt, f);
            }
            if (this.expired && !this.expirationFired) {
                this.expirationFired = true;
                for (String string : this.def.emitterExpirationEvents) {
                    BedrockParticles.event(this, string, null);
                }
            }
            List<ParticleDef.TimedEvents> tl = this.def.emitterTimeline;
            while (this.timelineIndex < tl.size() && tl.get(this.timelineIndex).time() <= this.age) {
                for (String e : tl.get(this.timelineIndex).events()) {
                    BedrockParticles.event(this, e, null);
                }
                ++this.timelineIndex;
            }
            for (int i = 0; i < this.particles.size(); ++i) {
                P p = this.particles.get(i);
                if (!p.dead) {
                    this.updateParticle(p, dt, f);
                }
                if (p.dead) continue;
                f.draw(this, p);
            }
            this.particles.removeIf(px -> px.dead);
        }
    }

    private void lifetime(double dt, BedrockParticles.Frame f) {
        ParticleDef d = this.def;
        MolangContext c = this.ctx;
        if (this.burst > 0) {
            for (int i = 0; i < this.burst; ++i) {
                this.spawn(f);
            }
            this.burst = 0;
            this.expire();
        } else {
            boolean begin = false;
            switch (d.life) {
                case ONCE: {
                    if (!this.begun) {
                        this.begun = true;
                        this.activeTime = d.activeTime.eval(c);
                        this.vars.set(V_EMITTER_LIFETIME, this.activeTime);
                        this.active = true;
                        begin = true;
                        break;
                    }
                    if (!(this.age > this.activeTime)) break;
                    this.active = false;
                    this.expire();
                    return;
                }
                case LOOPING: {
                    if (!this.begun || this.age - this.loopStart >= Math.max(this.activeTime + this.sleepTime, 0.05)) {
                        if (this.begun) {
                            this.loopStart = this.age;
                        }
                        this.begun = true;
                        this.activeTime = d.activeTime.eval(c);
                        this.sleepTime = d.sleepTime.eval(c);
                        this.vars.set(V_EMITTER_LIFETIME, this.activeTime);
                        begin = true;
                    }
                    this.active = this.age - this.loopStart < this.activeTime || begin;
                    break;
                }
                case EXPRESSION: {
                    boolean act = d.activation.test(c);
                    begin = act && !this.active;
                    this.active = act;
                }
            }
            if (this.active) {
                if (begin && d.rate == ParticleDef.Rate.INSTANT) {
                    int n = (int)Math.round(d.numParticles.eval(c));
                    for (int i = 0; i < n && f.budget(); ++i) {
                        this.spawn(f);
                    }
                } else if (d.rate == ParticleDef.Rate.STEADY) {
                    double rate = d.spawnRate.eval(c) * dt;
                    double max = d.maxParticles.eval(c);
                    double room = Double.isFinite(max) ? Math.max(0.0, max - (double)this.particles.size()) : 0.0;
                    this.spawnAccum = Math.min(Double.isFinite(rate) ? this.spawnAccum + rate : 0.0, room + 1.0);
                    while (this.spawnAccum >= 1.0 && (double)this.particles.size() < max && f.budget()) {
                        this.spawnAccum -= 1.0;
                        this.spawn(f);
                    }
                    if (this.spawnAccum > 1.0) {
                        this.spawnAccum = 1.0;
                    }
                }
            }
            if (d.life == ParticleDef.Life.EXPRESSION && d.expiration.test(c)) {
                this.expire();
            }
        }
    }

    void bindParticle(P p) {
        MolangScope v = this.vars;
        v.set(V_PARTICLE_AGE, p.age);
        v.set(V_PARTICLE_LIFETIME, p.lifetime);
        for (int i = 0; i < 4; ++i) {
            v.set(V_PARTICLE_RANDOM[i], p.rand[i]);
        }
        this.curves();
    }

    private void curves() {
        List<ParticleDef.Curve> cs = this.def.curves;
        for (int i = 0; i < cs.size(); ++i) {
            ParticleDef.Curve cv = cs.get(i);
            this.vars.set(cv.slot(), this.curve(cv));
        }
    }

    private double curve(ParticleDef.Curve cv) {
        String s;
        MolangContext c = this.ctx;
        double range = cv.range().eval(c);
        double t = range == 0.0 ? 0.0 : cv.input().eval(c) / range;
        MolangExpr[] n = cv.nodes();
        if (n.length == 0) {
            return 0.0;
        }
        if (n.length == 1) {
            return n[0].eval(c);
        }
        switch (s = cv.type()) {
            case "bezier": {
                if (n.length < 4) break;
                t = Emitter.clamp01(t);
                double a = n[0].eval(c);
                double b = n[1].eval(c);
                double cc = n[2].eval(c);
                double d = n[3].eval(c);
                double u = 1.0 - t;
                return u * u * u * a + 3.0 * u * u * t * b + 3.0 * u * t * t * cc + t * t * t * d;
            }
            case "catmull_rom": {
                if (n.length < 4) break;
                t = Emitter.clamp01(t);
                double sx = t * (double)(n.length - 3);
                int i = Math.min((int)Math.floor(sx), n.length - 4);
                double f = sx - (double)i;
                double p0 = n[i].eval(c);
                double p1 = n[i + 1].eval(c);
                double p2 = n[i + 2].eval(c);
                double p3 = n[i + 3].eval(c);
                return 0.5 * (2.0 * p1 + (-p0 + p2) * f + (2.0 * p0 - 5.0 * p1 + 4.0 * p2 - p3) * f * f + (-p0 + 3.0 * p1 - 3.0 * p2 + p3) * f * f * f);
            }
        }
        t = Emitter.clamp01(t);
        double scaled = t * (double)(n.length - 1);
        int i = Math.min((int)Math.floor(scaled), n.length - 2);
        double f = scaled - (double)i;
        double a = n[i].eval(c);
        double b = n[i + 1].eval(c);
        return a + (b - a) * f;
    }

    private static double clamp01(double t) {
        return !Double.isFinite(t) ? 0.0 : (t < 0.0 ? 0.0 : (t > 1.0 ? 1.0 : t));
    }

    P spawn(BedrockParticles.Frame f) {
        ParticleDef d = this.def;
        MolangContext c = this.ctx;
        P p = new P();
        c.temps.clear();
        for (int i = 0; i < 4; ++i) {
            p.rand[i] = (float)RANDOM.nextDouble();
        }
        p.lifetime = 0.0;
        this.bindParticle(p);
        double d2 = p.lifetime = d.maxLifetime == null ? Double.POSITIVE_INFINITY : d.maxLifetime.eval(c);
        if (!Double.isFinite(p.lifetime) && d.maxLifetime != null) {
            p.lifetime = 0.0;
        }
        this.vars.set(V_PARTICLE_LIFETIME, Double.isFinite(p.lifetime) ? p.lifetime : 0.0);
        Vector3d off = new Vector3d(d.offset[0].eval(c), d.offset[1].eval(c), d.offset[2].eval(c));
        Vector3d local = new Vector3d();
        Vector3d dir = new Vector3d();
        boolean world = false;
        switch (d.shape) {
            case SPHERE: {
                double r = d.radius.eval(c);
                Emitter.randomUnit(local);
                dir.set((Vector3dc)local);
                local.mul(d.surfaceOnly ? r : r * Math.cbrt(RANDOM.nextDouble()));
                break;
            }
            case BOX: {
                double hx = d.halfDims[0].eval(c);
                double hy = d.halfDims[1].eval(c);
                double hz = d.halfDims[2].eval(c);
                local.set(Emitter.rnd(-hx, hx), Emitter.rnd(-hy, hy), Emitter.rnd(-hz, hz));
                if (d.surfaceOnly) {
                    double sign;
                    int axis = RANDOM.nextInt(3);
                    double d3 = sign = RANDOM.nextBoolean() ? 1.0 : -1.0;
                    if (axis == 0) {
                        local.x = hx * sign;
                    } else if (axis == 1) {
                        local.y = hy * sign;
                    } else {
                        local.z = hz * sign;
                    }
                }
                dir.set((Vector3dc)local);
                break;
            }
            case DISC: {
                Vector3f nrm;
                double radius = d.radius.eval(c);
                double ang = RANDOM.nextDouble() * Math.PI * 2.0;
                double dist = d.surfaceOnly ? radius : radius * Math.sqrt(RANDOM.nextDouble());
                local.set(dist * Math.cos(ang), 0.0, dist * Math.sin(ang));
                if (d.planeNormal != null && (nrm = new Vector3f((float)d.planeNormal[0].eval(c), (float)d.planeNormal[1].eval(c), (float)d.planeNormal[2].eval(c))).lengthSquared() > 1.0E-8f) {
                    nrm.normalize();
                    Quaternionf q = new Quaternionf().rotationTo(0.0f, 1.0f, 0.0f, nrm.x, nrm.y, nrm.z);
                    Vector3f l = new Vector3f((float)local.x, (float)local.y, (float)local.z).rotate((Quaternionfc)q);
                    local.set((double)l.x, (double)l.y, (double)l.z);
                }
                dir.set((Vector3dc)local);
                break;
            }
            case ENTITY_AABB: {
                if (this.actor == null) break;
                class_238 bb = this.actor.method_5829();
                double x = Emitter.rnd(bb.field_1323, bb.field_1320);
                double y = Emitter.rnd(bb.field_1322, bb.field_1325);
                double z = Emitter.rnd(bb.field_1321, bb.field_1324);
                if (d.surfaceOnly) {
                    int axis = RANDOM.nextInt(3);
                    boolean hi = RANDOM.nextBoolean();
                    if (axis == 0) {
                        x = hi ? bb.field_1320 : bb.field_1323;
                    } else if (axis == 1) {
                        y = hi ? bb.field_1325 : bb.field_1322;
                    } else {
                        z = hi ? bb.field_1324 : bb.field_1321;
                    }
                }
                class_243 center = bb.method_1005();
                local.set(x, y, z);
                dir.set(x - center.field_1352, y - center.field_1351, z - center.field_1350);
                world = true;
            }
        }
        if (d.directionMode == 2 && d.direction != null) {
            dir.set(d.direction[0].eval(c), d.direction[1].eval(c), d.direction[2].eval(c));
        } else if (d.shape == ParticleDef.Shape.POINT || d.shape == ParticleDef.Shape.CUSTOM) {
            Emitter.randomUnit(dir);
        }
        if (d.directionMode == 1) {
            dir.negate();
        }
        if (dir.lengthSquared() > 1.0E-12) {
            dir.normalize();
        }
        Vector3d speed = new Vector3d((Vector3dc)dir);
        if (d.speedVector != null) {
            speed.mul(d.speedVector[0].eval(c), d.speedVector[1].eval(c), d.speedVector[2].eval(c));
        } else if (d.speedScalar != null) {
            speed.mul(d.speedScalar.eval(c));
        }
        if (world) {
            if (d.localPosition) {
                Vector3f l = this.rot.transformTranspose(Emitter.toF(local.sub((Vector3dc)this.pos)));
                p.pos.set((double)l.x, (double)l.y, (double)l.z);
            } else {
                p.pos.set((Vector3dc)local);
            }
            p.vel.set((Vector3dc)speed);
        } else {
            local.add((Vector3dc)off);
            if (d.localPosition) {
                p.pos.set((Vector3dc)local);
                p.vel.set((Vector3dc)speed);
                if (!d.localRotation) {
                    this.transform(p.pos);
                    this.transform(p.vel);
                }
            } else {
                p.pos.set((Vector3dc)local);
                this.transform(p.pos);
                p.pos.add((Vector3dc)this.pos);
                p.vel.set((Vector3dc)speed);
                this.transform(p.vel);
            }
        }
        if (this.inheritVelocity != null && !d.localPosition) {
            p.vel.add((Vector3dc)this.inheritVelocity);
        }
        p.dir.set((Vector3dc)p.vel);
        p.rotation = d.spinRotation.eval(c);
        p.rotationRate = d.spinRate.eval(c);
        this.particles.add(p);
        ++f.spawned;
        for (String e : d.particleCreationEvents) {
            BedrockParticles.event(this, e, p);
        }
        return p;
    }

    private void transform(Vector3d v) {
        Vector3f t = Emitter.toF(v);
        this.rot.transform(t);
        v.set((double)t.x, (double)t.y, (double)t.z);
    }

    private static Vector3f toF(Vector3d v) {
        return new Vector3f((float)v.x, (float)v.y, (float)v.z);
    }

    private static double rnd(double a, double b) {
        return a == b ? a : a + RANDOM.nextDouble() * (b - a);
    }

    private static void randomUnit(Vector3d out) {
        double z = RANDOM.nextDouble() * 2.0 - 1.0;
        double a = RANDOM.nextDouble() * Math.PI * 2.0;
        double r = Math.sqrt(1.0 - z * z);
        out.set(r * Math.cos(a), z, r * Math.sin(a));
    }

    Vector3d worldPos(P p, Vector3d out) {
        out.set((Vector3dc)p.pos);
        if (this.def.localPosition) {
            if (this.def.localRotation) {
                this.transform(out);
            }
            out.add((Vector3dc)this.pos);
        }
        return out;
    }

    private void updateParticle(P p, double dt, BedrockParticles.Frame f) {
        ParticleDef d = this.def;
        MolangContext c = this.ctx;
        if (p.fresh) {
            p.fresh = false;
            dt = 0.0;
        }
        p.age += dt;
        c.temps.clear();
        this.bindParticle(p);
        if (d.particlePerUpdate != null) {
            d.particlePerUpdate.exec(c);
        }
        if (!(d.particleExpiration != null && d.particleExpiration.test(c) || p.age >= p.lifetime)) {
            if (d.parametricPosition != null) {
                p.pos.set(d.parametricPosition[0].eval(c), d.parametricPosition[1].eval(c), d.parametricPosition[2].eval(c));
                if (!d.localPosition && this.actor == null) {
                    this.transform(p.pos);
                    p.pos.add((Vector3dc)this.pos);
                }
            } else if (d.dynamic || d.speedScalar != null || d.speedVector != null) {
                if (d.dynamic) {
                    double ax = d.linearAcceleration[0].eval(c);
                    double ay = d.linearAcceleration[1].eval(c);
                    double az = d.linearAcceleration[2].eval(c);
                    double drag = d.linearDrag.eval(c);
                    p.vel.x += (ax - drag * p.vel.x) * dt;
                    p.vel.y += (ay - drag * p.vel.y) * dt;
                    p.vel.z += (az - drag * p.vel.z) * dt;
                    double racc = d.rotationAcceleration.eval(c);
                    double rdrag = d.rotationDrag.eval(c);
                    p.rotationRate += (racc - rdrag * p.rotationRate) * dt;
                }
                this.move(p, dt, f);
                if (p.dead) {
                    return;
                }
            }
            p.rotation = d.parametricRotation != null ? d.parametricRotation.eval(c) : (p.rotation += p.rotationRate * dt);
            if (d.parametricDirection != null) {
                p.dir.set(d.parametricDirection[0].eval(c), d.parametricDirection[1].eval(c), d.parametricDirection[2].eval(c));
            } else if (p.vel.lengthSquared() > d.minSpeedThreshold * d.minSpeedThreshold) {
                p.dir.set((Vector3dc)p.vel);
            }
            if (d.killPlane != null) {
                Vector3d w = this.worldPos(p, new Vector3d()).sub((Vector3dc)this.pos);
                double[] k = d.killPlane;
                double side = k[0] * w.x + k[1] * w.y + k[2] * w.z + k[3];
                if (!Double.isNaN(p.killSide) && Math.signum(side) != Math.signum(p.killSide) && side != 0.0) {
                    this.kill(p);
                    return;
                }
                p.killSide = side;
            }
            if ((d.expireInBlocks != null || d.expireNotInBlocks != null) && f.level != null) {
                String id;
                Vector3d w = this.worldPos(p, new Vector3d());
                class_2680 bs = f.level.method_8320(class_2338.method_49637((double)w.x, (double)w.y, (double)w.z));
                String string = id = bs.method_26215() ? "minecraft:air" : class_7923.field_41175.method_10221((class_2248)((Object)bs.method_26204())).toString();
                if (d.expireInBlocks != null && d.expireInBlocks.contains(id)) {
                    this.kill(p);
                    return;
                }
                if (d.expireNotInBlocks != null && !d.expireNotInBlocks.contains(id)) {
                    this.kill(p);
                    return;
                }
            }
            List<ParticleDef.TimedEvents> tl = d.particleTimeline;
            while (p.timelineIndex < tl.size() && tl.get(p.timelineIndex).time() <= p.age) {
                for (String e : tl.get(p.timelineIndex).events()) {
                    BedrockParticles.event(this, e, p);
                }
                ++p.timelineIndex;
            }
        } else {
            this.kill(p);
        }
    }

    private void move(P p, double dt, BedrockParticles.Frame f) {
        ParticleDef d = this.def;
        double dx = p.vel.x * dt;
        double dy = p.vel.y * dt;
        double dz = p.vel.z * dt;
        if (d.collision && !d.localPosition && f.level != null && (dx != 0.0 || dy != 0.0 || dz != 0.0) && d.collisionEnabled.test(this.ctx) && dx * dx + dy * dy + dz * dz < 100.0) {
            double r = Math.max(d.collisionRadius, 0.005);
            class_238 bb = new class_238(p.pos.x - r, p.pos.y - r, p.pos.z - r, p.pos.x + r, p.pos.y + r, p.pos.z + r);
            class_243 m = Client.collide(new class_243(dx, dy, dz), bb, (class_1937)f.level);
            boolean cx = Math.abs(m.field_1352 - dx) > 1.0E-7;
            boolean cy = Math.abs(m.field_1351 - dy) > 1.0E-7;
            boolean cz = Math.abs(m.field_1350 - dz) > 1.0E-7;
            p.pos.add(m.field_1352, m.field_1351, m.field_1350);
            if (cx || cy || cz) {
                double s;
                double speed = p.vel.length();
                if (d.expireOnContact) {
                    this.kill(p);
                    return;
                }
                for (int i = 0; i < d.collisionEvents.size(); ++i) {
                    if (!(speed >= d.collisionEventMinSpeed[i])) continue;
                    BedrockParticles.event(this, d.collisionEvents.get(i), p);
                }
                if (cx) {
                    p.vel.x = -p.vel.x * d.restitution;
                }
                if (cy) {
                    p.vel.y = -p.vel.y * d.restitution;
                }
                if (cz) {
                    p.vel.z = -p.vel.z * d.restitution;
                }
                if (d.collisionDrag > 0.0 && (s = p.vel.length()) > 1.0E-9) {
                    p.vel.mul(Math.max(0.0, s - d.collisionDrag * dt) / s);
                }
            }
        } else {
            p.pos.add(dx, dy, dz);
        }
    }

    private void kill(P p) {
        if (!p.dead) {
            p.dead = true;
            for (String e : this.def.particleExpirationEvents) {
                BedrockParticles.event(this, e, p);
            }
        }
    }

    EntityRuntime runtime() {
        return this.owner == null ? null : this.owner.runtime;
    }

    class_1937 level() {
        return this.actor == null ? null : this.actor.method_73183();
    }

    static final class P {
        final Vector3d pos = new Vector3d();
        final Vector3d vel = new Vector3d();
        final Vector3d dir = new Vector3d();
        double age;
        double lifetime;
        double rotation;
        double rotationRate;
        final float[] rand = new float[4];
        boolean dead;
        boolean fresh = true;
        int timelineIndex;
        double killSide = Double.NaN;

        P() {
        }
    }
}

