/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.particle;

import java.util.Random;
import net.millida.core.particle.EmitterSpace;
import net.millida.core.particle.Molang;
import net.millida.core.particle.ParticleEffect;
import net.millida.core.particle.ParticleTint;

public final class ParticleSystem {
    public static final int VERTEX_STRIDE = 9;
    public static final int QUAD_STRIDE = 36;
    private final ParticleEffect effect;
    private final Random random = new Random();
    private final double[] x;
    private final double[] y;
    private final double[] z;
    private final float[] velocityX;
    private final float[] velocityY;
    private final float[] velocityZ;
    private final float[] age;
    private final float[] life;
    private final float[] spin;
    private final float[] spinRate;
    private final double[] bornX;
    private final double[] bornY;
    private final double[] bornZ;
    private final float[][] randoms;
    private int alive;
    private final float[] vertices;
    private int quads;
    private float emitterAge;
    private float spawnCredit;
    private boolean finished;
    private final float[] window = new float[4];
    private final float[] color = new float[4];
    private final float[] place = new float[3];

    public ParticleSystem(ParticleEffect effect) {
        this.effect = effect;
        int room = effect.maxParticles();
        this.x = new double[room];
        this.y = new double[room];
        this.z = new double[room];
        this.velocityX = new float[room];
        this.velocityY = new float[room];
        this.velocityZ = new float[room];
        this.age = new float[room];
        this.life = new float[room];
        this.spin = new float[room];
        this.spinRate = new float[room];
        this.bornX = new double[room];
        this.bornY = new double[room];
        this.bornZ = new double[room];
        this.randoms = new float[room][4];
        this.vertices = new float[room * 36];
        if (effect.instantCount() > 0) {
            this.spawnCredit = effect.instantCount();
        }
    }

    public ParticleEffect effect() {
        return this.effect;
    }

    public boolean finished() {
        return this.finished && this.alive == 0;
    }

    public int quadCount() {
        return this.quads;
    }

    public float[] vertices() {
        return this.vertices;
    }

    public void update(float seconds, double originX, double originY, double originZ) {
        float step = seconds <= 0.0f ? 0.0f : Math.min(0.1f, seconds);
        this.emitterAge += step;
        this.spawn(step, originX, originY, originZ);
        this.move(step);
    }

    private void spawn(float step, double originX, double originY, double originZ) {
        float cycle = this.effect.activeSeconds() + this.effect.sleepSeconds();
        boolean sleeping = false;
        if (this.effect.looping() && cycle > 0.0f) {
            float at = this.emitterAge % cycle;
            sleeping = at > this.effect.activeSeconds();
        } else if (this.emitterAge > this.effect.activeSeconds()) {
            this.finished = true;
            if (this.effect.instantCount() <= 0 || this.emitterAge > this.effect.activeSeconds() + 0.001f) {
                return;
            }
        }
        if (sleeping) {
            return;
        }
        if (this.effect.instantCount() > 0 && this.spawnCredit > 0.0f) {
            int count = (int)this.spawnCredit;
            this.spawnCredit = 0.0f;
            for (int i = 0; i < count; ++i) {
                this.born(originX, originY, originZ);
            }
            return;
        }
        this.spawnCredit += this.effect.spawnRate(this.emitterVars()) * step;
        while (this.spawnCredit >= 1.0f) {
            this.spawnCredit -= 1.0f;
            this.born(originX, originY, originZ);
        }
    }

    private void born(double originX, double originY, double originZ) {
        if (this.alive >= this.x.length) {
            return;
        }
        int at = this.alive++;
        for (int i = 0; i < 4; ++i) {
            this.randoms[at][i] = this.random.nextFloat();
        }
        Molang.Vars vars = this.particleVars(at, 0.0f, 1.0f);
        float dirX = 0.0f;
        float dirY = 1.0f;
        float dirZ = 0.0f;
        float placeX = this.effect.offset(0, vars);
        float placeY = this.effect.offset(1, vars);
        float placeZ = this.effect.offset(2, vars);
        switch (this.effect.shape()) {
            case BOX: {
                placeX += this.spread(this.effect.halfSize(0, vars));
                placeY += this.spread(this.effect.halfSize(1, vars));
                placeZ += this.spread(this.effect.halfSize(2, vars));
                break;
            }
            case SPHERE: {
                float radius = this.effect.radius(vars);
                float length = this.effect.surfaceOnly() ? 1.0f : this.random.nextFloat();
                float theta = (float)((double)this.random.nextFloat() * Math.PI * 2.0);
                float phi = (float)Math.acos(2.0f * this.random.nextFloat() - 1.0f);
                dirX = (float)(Math.sin(phi) * Math.cos(theta));
                dirY = (float)Math.cos(phi);
                dirZ = (float)(Math.sin(phi) * Math.sin(theta));
                placeX += dirX * radius * length;
                placeY += dirY * radius * length;
                placeZ += dirZ * radius * length;
                break;
            }
            case DISC: {
                float radius = this.effect.radius(vars) * (float)Math.sqrt(this.random.nextFloat());
                float theta = (float)((double)this.random.nextFloat() * Math.PI * 2.0);
                dirX = (float)Math.cos(theta);
                dirY = 0.0f;
                dirZ = (float)Math.sin(theta);
                placeX += dirX * radius;
                placeZ += dirZ * radius;
                break;
            }
        }
        float speed = this.effect.speed(vars);
        this.bornX[at] = originX;
        this.bornY[at] = originY;
        this.bornZ[at] = originZ;
        this.x[at] = originX + (double)placeX;
        this.y[at] = originY + (double)placeY;
        this.z[at] = originZ + (double)placeZ;
        this.velocityX[at] = dirX * speed;
        this.velocityY[at] = dirY * speed;
        this.velocityZ[at] = dirZ * speed;
        this.age[at] = 0.0f;
        this.life[at] = this.effect.lifetime(vars);
        this.spin[at] = this.effect.spin(vars);
        this.spinRate[at] = this.effect.spinRate(vars);
    }

    private float spread(float half) {
        return (this.random.nextFloat() * 2.0f - 1.0f) * half;
    }

    private void move(float step) {
        int at = 0;
        while (at < this.alive) {
            int n = at;
            this.age[n] = this.age[n] + step;
            if (this.age[at] >= this.life[at]) {
                this.remove(at);
                continue;
            }
            Molang.Expr[] parametric = this.effect.parametric();
            if (parametric != null) {
                Molang.Vars vars = this.particleVars(at, this.age[at], this.life[at]);
                this.x[at] = this.bornX[at] + (double)parametric[0].eval(vars);
                this.y[at] = this.bornY[at] + (double)parametric[1].eval(vars);
                this.z[at] = this.bornZ[at] + (double)parametric[2].eval(vars);
                int n2 = at;
                this.spin[n2] = this.spin[n2] + this.spinRate[at] * step;
                ++at;
                continue;
            }
            float drag = 1.0f - Math.min(1.0f, this.effect.drag() * step);
            this.velocityX[at] = this.velocityX[at] * drag + this.effect.acceleration(0) * step;
            this.velocityY[at] = this.velocityY[at] * drag + this.effect.acceleration(1) * step;
            this.velocityZ[at] = this.velocityZ[at] * drag + this.effect.acceleration(2) * step;
            int n3 = at;
            this.x[n3] = this.x[n3] + (double)(this.velocityX[at] * step);
            int n4 = at;
            this.y[n4] = this.y[n4] + (double)(this.velocityY[at] * step);
            int n5 = at;
            this.z[n5] = this.z[n5] + (double)(this.velocityZ[at] * step);
            int n6 = at;
            this.spin[n6] = this.spin[n6] + this.spinRate[at] * step;
            ++at;
        }
    }

    private void remove(int at) {
        int last;
        if (at != (last = --this.alive)) {
            this.x[at] = this.x[last];
            this.y[at] = this.y[last];
            this.z[at] = this.z[last];
            this.velocityX[at] = this.velocityX[last];
            this.velocityY[at] = this.velocityY[last];
            this.velocityZ[at] = this.velocityZ[last];
            this.age[at] = this.age[last];
            this.life[at] = this.life[last];
            this.spin[at] = this.spin[last];
            this.spinRate[at] = this.spinRate[last];
            this.bornX[at] = this.bornX[last];
            this.bornY[at] = this.bornY[last];
            this.bornZ[at] = this.bornZ[last];
            float[] swap = this.randoms[at];
            this.randoms[at] = this.randoms[last];
            this.randoms[last] = swap;
        }
    }

    public void bake(EmitterSpace space) {
        float rightX = space.rightX();
        float rightY = space.rightY();
        float rightZ = space.rightZ();
        float upX = space.upX();
        float upY = space.upY();
        float upZ = space.upZ();
        this.quads = 0;
        int out = 0;
        for (int at = 0; at < this.alive; ++at) {
            Molang.Vars vars = this.particleVars(at, this.age[at], this.life[at]);
            float progress = this.life[at] <= 0.0f ? 0.0f : this.age[at] / this.life[at];
            float halfX = this.effect.sizeX(vars);
            float halfY = this.effect.sizeY(vars);
            if (halfX <= 0.0f || halfY <= 0.0f) continue;
            this.effect.uv().window(vars, this.age[at], this.life[at], this.window);
            (this.effect.tint() == null ? ParticleTint.WHITE : this.effect.tint()).color(progress, this.color);
            if (this.color[3] <= 0.01f) continue;
            float turn = this.spin[at];
            float cos = (float)Math.cos(Math.toRadians(turn));
            float sin = (float)Math.sin(Math.toRadians(turn));
            float ax = (rightX * cos + upX * sin) * halfX;
            float ay = (rightY * cos + upY * sin) * halfX;
            float az = (rightZ * cos + upZ * sin) * halfX;
            float bx = (upX * cos - rightX * sin) * halfY;
            float by = (upY * cos - rightY * sin) * halfY;
            float bz = (upZ * cos - rightZ * sin) * halfY;
            space.toPose(this.x[at], this.y[at], this.z[at], this.place);
            float atX = this.place[0];
            float atY = this.place[1];
            float atZ = this.place[2];
            out = this.corner(out, atX - ax - bx, atY - ay - by, atZ - az - bz, this.window[0], this.window[3]);
            out = this.corner(out, atX + ax - bx, atY + ay - by, atZ + az - bz, this.window[2], this.window[3]);
            out = this.corner(out, atX + ax + bx, atY + ay + by, atZ + az + bz, this.window[2], this.window[1]);
            out = this.corner(out, atX - ax + bx, atY - ay + by, atZ - az + bz, this.window[0], this.window[1]);
            ++this.quads;
        }
    }

    private int corner(int at, float px, float py, float pz, float u, float v) {
        this.vertices[at] = px;
        this.vertices[at + 1] = py;
        this.vertices[at + 2] = pz;
        this.vertices[at + 3] = u;
        this.vertices[at + 4] = v;
        this.vertices[at + 5] = this.color[0];
        this.vertices[at + 6] = this.color[1];
        this.vertices[at + 7] = this.color[2];
        this.vertices[at + 8] = this.color[3];
        return at + 9;
    }

    private Molang.Vars emitterVars() {
        return new Molang.Vars(){

            @Override
            public float value(String name) {
                if (name.equals("emitter_age")) {
                    return ParticleSystem.this.emitterAge;
                }
                if (name.equals("emitter_lifetime")) {
                    return ParticleSystem.this.effect.activeSeconds();
                }
                return 0.0f;
            }
        };
    }

    private Molang.Vars particleVars(final int at, final float particleAge, final float particleLife) {
        return new Molang.Vars(){

            @Override
            public float value(String name) {
                if (name.equals("particle_age")) {
                    return particleAge;
                }
                if (name.equals("particle_lifetime")) {
                    return particleLife;
                }
                if (name.equals("emitter_age")) {
                    return ParticleSystem.this.emitterAge;
                }
                if (name.startsWith("particle_random_")) {
                    int index = name.charAt(name.length() - 1) - 49;
                    return index >= 0 && index < 4 ? ParticleSystem.this.randoms[at][index] : 0.0f;
                }
                return 0.0f;
            }
        };
    }
}

