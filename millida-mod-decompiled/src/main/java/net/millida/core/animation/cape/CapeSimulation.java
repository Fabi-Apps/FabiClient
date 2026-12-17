/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation.cape;

public abstract class CapeSimulation {
    private static final float TICK_SECONDS = 0.05f;
    protected float[] x = new float[0];
    protected float[] y = new float[0];
    protected float[] z = new float[0];
    private float[] prevX = new float[0];
    private float[] prevY = new float[0];
    private float[] prevZ = new float[0];
    private final int iterations;
    protected float gravityX;
    protected float gravityY = -1.0f;
    protected float gravityZ;
    private float gravity;
    private boolean sneaking;
    private float dirX;
    private float dirY;
    private float dirZ;

    protected CapeSimulation(int iterations) {
        this.iterations = iterations;
    }

    public abstract void simulate();

    public boolean init(int points) {
        if (this.x.length == points) {
            return false;
        }
        this.x = new float[points];
        this.y = new float[points];
        this.z = new float[points];
        this.prevX = new float[points];
        this.prevY = new float[points];
        this.prevZ = new float[points];
        this.layOut();
        return true;
    }

    public void layOut() {
        for (int i = 0; i < this.x.length; ++i) {
            this.x[i] = 0.0f;
            this.y[i] = -i;
            this.z[i] = 0.0f;
        }
        this.copyToPrevious();
    }

    final void copyToPrevious() {
        System.arraycopy(this.x, 0, this.prevX, 0, this.x.length);
        System.arraycopy(this.y, 0, this.prevY, 0, this.y.length);
        System.arraycopy(this.z, 0, this.prevZ, 0, this.z.length);
    }

    public final int points() {
        return this.x.length;
    }

    public final float getGravity() {
        return this.gravity;
    }

    public final void setGravity(float gravity) {
        this.gravity = gravity;
    }

    public final boolean isSneaking() {
        return this.sneaking;
    }

    public final void setSneaking(boolean sneaking) {
        this.sneaking = sneaking;
    }

    public void setGravityDirection(float gx, float gy, float gz) {
        this.gravityX = gx;
        this.gravityY = gy;
        this.gravityZ = gz;
    }

    public void applyMovement(float dx, float dy, float dz) {
        this.move(dx, dy, dz);
    }

    public final float lerpX(int point, float delta) {
        return this.prevX[point] + delta * (this.x[point] - this.prevX[point]);
    }

    public final float lerpY(int point, float delta) {
        return this.prevY[point] + delta * (this.y[point] - this.prevY[point]);
    }

    public final float lerpZ(int point, float delta) {
        return this.prevZ[point] + delta * (this.z[point] - this.prevZ[point]);
    }

    public final void recentre(float limit) {
        if (Math.abs(this.x[0]) <= limit && Math.abs(this.y[0]) <= limit && Math.abs(this.z[0]) <= limit) {
            return;
        }
        float ox = this.x[0];
        float oy = this.y[0];
        float oz = this.z[0];
        int i = 0;
        while (i < this.x.length) {
            int n = i;
            this.x[n] = this.x[n] - ox;
            int n2 = i;
            this.y[n2] = this.y[n2] - oy;
            int n3 = i;
            this.z[n3] = this.z[n3] - oz;
            int n4 = i;
            this.prevX[n4] = this.prevX[n4] - ox;
            int n5 = i;
            this.prevY[n5] = this.prevY[n5] - oy;
            int n6 = i++;
            this.prevZ[n6] = this.prevZ[n6] - oz;
        }
    }

    public final boolean finite() {
        for (int i = 0; i < this.x.length; ++i) {
            if (CapeSimulation.isFinite(this.x[i]) && CapeSimulation.isFinite(this.y[i]) && CapeSimulation.isFinite(this.z[i]) && CapeSimulation.isFinite(this.prevX[i]) && CapeSimulation.isFinite(this.prevY[i]) && CapeSimulation.isFinite(this.prevZ[i])) continue;
            return false;
        }
        return true;
    }

    private static boolean isFinite(float value) {
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }

    protected final void move(float dx, float dy, float dz) {
        this.prevX[0] = this.x[0];
        this.prevY[0] = this.y[0];
        this.prevZ[0] = this.z[0];
        this.x[0] = this.x[0] + dx;
        this.y[0] = this.y[0] + dy;
        this.z[0] = this.z[0] + dz;
    }

    protected final void applyGravity() {
        float fall = this.gravity * 0.05f;
        int i = 1;
        while (i < this.x.length) {
            this.prevX[i] = this.x[i];
            this.prevY[i] = this.y[i];
            this.prevZ[i] = this.z[i];
            int n = i;
            this.x[n] = this.x[n] + this.gravityX * fall;
            int n2 = i;
            this.y[n2] = this.y[n2] + this.gravityY * fall;
            int n3 = i++;
            this.z[n3] = this.z[n3] + this.gravityZ * fall;
        }
    }

    protected final void preventClipping() {
        for (int i = 1; i < this.x.length; ++i) {
            float share;
            float maxZ;
            float offset;
            if (this.x[i] - this.x[0] > 0.0f) {
                this.x[i] = this.x[0];
            }
            if ((offset = this.z[0] - this.z[i]) > (maxZ = (share = (float)i / (float)this.x.length) * share * 5.0f)) {
                this.z[i] = this.z[0] - maxZ;
            }
            if (!(offset < -maxZ)) continue;
            this.z[i] = this.z[0] + maxZ;
        }
    }

    protected final void applyMotion() {
        for (int i = 0; i < this.iterations; ++i) {
            for (int a = this.x.length - 2; a >= 0; --a) {
                this.direction(a, a + 1);
                this.separate(a, a + 1);
            }
        }
    }

    protected final void limitLength() {
        for (int a = 0; a < this.x.length - 1; ++a) {
            this.direction(a, a + 1);
            this.x[a + 1] = this.x[a] - this.dirX;
            this.y[a + 1] = this.y[a] - this.dirY;
            this.z[a + 1] = this.z[a] - this.dirZ;
        }
    }

    protected final void preventSelfClipping(int maxRuns) {
        boolean clipped;
        int runs = 0;
        do {
            clipped = false;
            for (int a = 0; a < this.x.length; ++a) {
                for (int b = a + 1; b < this.x.length; ++b) {
                    float dx = this.x[a] - this.x[b];
                    float dy = this.y[a] - this.y[b];
                    float dz = this.z[a] - this.z[b];
                    if (!(dx * dx + dy * dy + dz * dz < 0.99f)) continue;
                    clipped = true;
                    ++runs;
                    this.direction(a, b);
                    this.separate(a, b);
                }
            }
        } while (clipped && runs < maxRuns);
    }

    protected final void preventHardBend(int i, float maxBend) {
        float abx = this.x[i - 1] - this.x[i];
        float cby = this.y[i - 1] - this.y[i + 1];
        float aby = this.y[i - 1] - this.y[i];
        float cbx = this.x[i - 1] - this.x[i + 1];
        float cross = abx * cby - aby * cbx;
        float dot = abx * cbx + aby * cby;
        double angle = Math.atan2(cross, dot) * 180.0 / Math.PI;
        if (angle < (double)(-maxBend)) {
            this.swing(i, -maxBend * 2.0f);
        }
        if (angle > (double)maxBend) {
            this.swing(i, maxBend * 2.0f);
        }
    }

    private void swing(int i, float degrees) {
        float ox = this.x[i] - this.x[i - 1];
        float oy = this.y[i] - this.y[i - 1];
        float oz = this.z[i] - this.z[i - 1];
        double radians = Math.toRadians(degrees);
        float cos = (float)Math.cos(radians);
        float sin = (float)Math.sin(radians);
        this.x[i + 1] = cos * ox - sin * oy + this.x[i];
        this.y[i + 1] = sin * ox + cos * oy + this.y[i];
        this.z[i + 1] = oz + this.z[i];
    }

    private void separate(int a, int b) {
        float centreX = (this.x[a] + this.x[b]) / 2.0f;
        float centreY = (this.y[a] + this.y[b]) / 2.0f;
        float centreZ = (this.z[a] + this.z[b]) / 2.0f;
        if (a != 0) {
            this.x[a] = centreX + this.dirX / 2.0f;
            this.y[a] = centreY + this.dirY / 2.0f;
            this.z[a] = centreZ + this.dirZ / 2.0f;
        }
        this.x[b] = centreX - this.dirX / 2.0f;
        this.y[b] = centreY - this.dirY / 2.0f;
        this.z[b] = centreZ - this.dirZ / 2.0f;
    }

    private void direction(int a, int b) {
        this.dirX = this.x[a] - this.x[b];
        this.dirY = this.y[a] - this.y[b];
        this.dirZ = this.z[a] - this.z[b];
        float length = (float)Math.sqrt(this.dirX * this.dirX + this.dirY * this.dirY + this.dirZ * this.dirZ);
        if (length < 1.0E-4f) {
            this.dirX = 0.0f;
            this.dirY = 0.0f;
            this.dirZ = 0.0f;
        } else {
            this.dirX /= length;
            this.dirY /= length;
            this.dirZ /= length;
        }
    }
}

