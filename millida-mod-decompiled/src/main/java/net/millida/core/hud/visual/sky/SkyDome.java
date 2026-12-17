/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.sky;

import java.util.Random;
import net.millida.core.hud.visual.sky.SkyField;
import net.millida.core.hud.visual.sky.SkyFigures;
import net.millida.core.hud.visual.sky.SkyLook;
import net.millida.core.hud.visual.sky.SkyMesh;
import net.millida.core.hud.visual.sky.SkyNoise;
import net.millida.core.hud.visual.sky.SkyPresets;
import net.millida.core.hud.visual.sky.SkyTone;

public final class SkyDome {
    public static final float RADIUS = 8.0f;
    public static final int QUADS = 4608;
    static final int LON = 96;
    static final int LAT = 28;
    static final int LON_LOW = 56;
    static final int LAT_LOW = 16;
    static final float LOWEST = -0.13f;
    static final float STAR_LOWEST = -0.05f;
    static final int MAX_STARS = 900;
    static final int AURORA_BANDS = 3;
    static final int AURORA_SEGMENTS = 64;
    static final int AURORA_SEGMENTS_LOW = 32;
    static final int METEORS = 2;
    static final double METEOR_LIFE = 0.9;
    static final double METEOR_GAP = 3.0;
    static final double METEOR_GAP_SPREAD = 7.0;
    static final float METEOR_ARC = 0.55f;
    static final float METEOR_TAIL = 0.22f;
    static final float KEY_SPAN = 0.15f;
    static final float STYLE_PER_SECOND = 0.1f;
    static final float SPIN_PER_SECOND = 0.0052359877f;
    static final double MAX_STEP = 0.25;
    private static final float[] AURORA_CENTER = new float[]{0.7f, 2.75f, 4.8f};
    private static final float[] AURORA_BASE = new float[]{0.32f, 0.45f, 0.26f};
    private static final float[] AURORA_TALL = new float[]{0.3f, 0.22f, 0.26f};
    static final float AURORA_SPAN = 2.3f;
    static final float CLOUD_VEIL = 0.95f;
    static final float NEBULA_VEIL = 0.45f;
    static final float FIGURE_LINE = 0.0035f;
    static final float FIGURE_STAR = 0.022f;
    static final float FIGURE_FLASH_MS = 6000.0f;
    static final float FRIEND_METEOR_LIGHT = 0.6f;
    private final SkyMesh mesh = new SkyMesh(4608);
    private final Random random = new Random(0x5EED5EEDL);
    private final int vertexCapacity = 2813;
    private final float[] gridX = new float[2813];
    private final float[] gridY = new float[2813];
    private final float[] gridZ = new float[2813];
    private float[] keyA = new float[8439];
    private float[] keyB = new float[8439];
    private final float[] frameX = new float[2813];
    private final float[] frameY = new float[2813];
    private final float[] frameZ = new float[2813];
    private final float[] frameColor = new float[8439];
    private final float[] starX = new float[900];
    private final float[] starY = new float[900];
    private final float[] starZ = new float[900];
    private final float[] starSize = new float[900];
    private final float[] starBright = new float[900];
    private final float[] starPhase = new float[900];
    private final float[] starRate = new float[900];
    private final int[] starTint = new int[900];
    private final float[] meteorX = new float[2];
    private final float[] meteorY = new float[2];
    private final float[] meteorZ = new float[2];
    private final float[] meteorTx = new float[2];
    private final float[] meteorTy = new float[2];
    private final float[] meteorTz = new float[2];
    private final double[] meteorBorn = new double[2];
    private final boolean[] meteorLive = new boolean[2];
    private final boolean[] meteorFriend = new boolean[2];
    private final float[] row = new float[12];
    private final float[] rowNext = new float[12];
    private final float[] curtain = new float[12];
    private final float[] curtainNext = new float[12];
    private final float[] tint = new float[3];
    private final float[] levels = new float[4];
    private int lon;
    private int lat;
    private String style;
    private int base;
    private int accent;
    private boolean keyed;
    private float keyTime;
    private float styleClock;
    private float spin;
    private float domeBright;
    private double seconds;
    private double nextMeteor = 3.0;
    private long lastWall;
    private float figureCos = 1.0f;
    private float figureSin;

    public SkyDome() {
        for (int i = 0; i < 900; ++i) {
            float y = -0.05f + 1.05f * this.random.nextFloat();
            double around = this.random.nextDouble() * Math.PI * 2.0;
            float ring = (float)Math.sqrt(Math.max(0.0f, 1.0f - y * y));
            this.starX[i] = ring * (float)Math.cos(around);
            this.starY[i] = y;
            this.starZ[i] = ring * (float)Math.sin(around);
            float size = this.random.nextFloat();
            this.starSize[i] = 0.01f + 0.022f * size * size * size;
            float bright = this.random.nextFloat();
            this.starBright[i] = 0.35f + 0.65f * bright * bright;
            this.starPhase[i] = this.random.nextFloat() * ((float)Math.PI * 2);
            this.starRate[i] = 1.2f + 2.5f * this.random.nextFloat();
            float pick = this.random.nextFloat();
            this.starTint[i] = pick < 0.12f ? 2 : (pick < 0.22f ? 1 : 0);
        }
    }

    public float[] vertices() {
        return this.mesh.vertices();
    }

    public int quads() {
        return this.mesh.quads();
    }

    float[] frameColors() {
        return this.frameColor;
    }

    int gridVertices() {
        return (this.lon + 1) * (this.lat + 1);
    }

    public void reset() {
        this.keyed = false;
        this.lastWall = 0L;
        for (int i = 0; i < 2; ++i) {
            this.meteorLive[i] = false;
        }
        this.mesh.begin();
    }

    public int build(SkyLook look, long wall, boolean low) {
        double step = this.lastWall == 0L ? 0.0 : Math.max(0.0, Math.min(0.25, (double)(wall - this.lastWall) / 1000.0));
        this.lastWall = wall;
        this.seconds += step;
        this.styleClock += (float)step * 0.1f * look.speed;
        this.spin = (float)(((double)this.spin + step * 0.005235987715423107 * (double)look.speed) % (Math.PI * 2));
        this.grid(low ? 56 : 96, low ? 16 : 28);
        this.key(look);
        this.mesh.begin();
        this.domeBright = 0.0f;
        float bright = look.brightness();
        if (bright > 0.0f) {
            this.dome(look, bright);
            if ("aurora".equals(look.style)) {
                this.aurora(look, bright, low ? 32 : 64);
            }
        }
        float night = SkyTone.clamp(look.night);
        float starLight = (float)Math.pow(night, 1.5) * (0.6f + 0.4f * look.strength) + look.dayKeep * 0.15f * (1.0f - night);
        this.stars(look, low ? look.stars / 2 : look.stars, starLight);
        this.figures(look, starLight, wall);
        this.meteors(look, starLight);
        return this.mesh.quads();
    }

    private void grid(int columns, int rows) {
        if (columns == this.lon && rows == this.lat) {
            return;
        }
        this.lon = columns;
        this.lat = rows;
        this.keyed = false;
        for (int j = 0; j <= this.lat; ++j) {
            double elevation = (double)-0.13f + 1.700796322026525 * (double)j / (double)this.lat;
            float y = (float)Math.sin(elevation);
            float ring = (float)Math.cos(elevation);
            for (int i = 0; i <= this.lon; ++i) {
                double around = Math.PI * 2 * (double)i / (double)this.lon;
                int v = j * (this.lon + 1) + i;
                this.gridX[v] = ring * (float)Math.cos(around);
                this.gridY[v] = j == this.lat ? 1.0f : y;
                this.gridZ[v] = ring * (float)Math.sin(around);
            }
        }
    }

    private void key(SkyLook look) {
        boolean changed;
        boolean bl = changed = !this.keyed || !look.style.equals(this.style) || look.base != this.base || look.accent != this.accent;
        if (changed || this.styleClock >= this.keyTime + 0.3f) {
            this.style = look.style;
            this.base = look.base;
            this.accent = look.accent;
            this.keyTime = (float)Math.floor(this.styleClock / 0.15f) * 0.15f;
            this.field(look, this.keyA, this.keyTime);
            this.field(look, this.keyB, this.keyTime + 0.15f);
            this.keyed = true;
            return;
        }
        if (this.styleClock >= this.keyTime + 0.15f) {
            float[] keep = this.keyA;
            this.keyA = this.keyB;
            this.keyB = keep;
            this.keyTime += 0.15f;
            this.field(look, this.keyB, this.keyTime + 0.15f);
        }
    }

    private void field(SkyLook look, float[] out, float time) {
        int count = (this.lon + 1) * (this.lat + 1);
        for (int v = 0; v < count; ++v) {
            SkyField.sample(look, this.gridX[v], this.gridY[v], this.gridZ[v], time, out, v * 3);
        }
    }

    private void dome(SkyLook look, float bright) {
        float share = SkyTone.clamp((this.styleClock - this.keyTime) / 0.15f);
        this.domeBright = bright;
        boolean turning = SkyDome.turning(look);
        float cos = turning ? (float)Math.cos(this.spin) : 1.0f;
        float sin = turning ? (float)Math.sin(this.spin) : 0.0f;
        int count = (this.lon + 1) * (this.lat + 1);
        for (int v = 0; v < count; ++v) {
            this.frameX[v] = (this.gridX[v] * cos - this.gridZ[v] * sin) * 8.0f;
            this.frameY[v] = this.gridY[v] * 8.0f;
            this.frameZ[v] = (this.gridX[v] * sin + this.gridZ[v] * cos) * 8.0f;
            int c = v * 3;
            for (int k = 0; k < 3; ++k) {
                this.frameColor[c + k] = (this.keyA[c + k] + (this.keyB[c + k] - this.keyA[c + k]) * share) * bright;
            }
        }
        for (int j = 0; j < this.lat; ++j) {
            for (int i = 0; i < this.lon; ++i) {
                int a = j * (this.lon + 1) + i;
                int b = a + 1;
                int c = b + this.lon + 1;
                int d = a + this.lon + 1;
                this.gridCorner(a);
                this.gridCorner(b);
                this.gridCorner(c);
                this.gridCorner(d);
            }
        }
    }

    static boolean turning(SkyLook look) {
        return "nebula".equals(look.style) || "galaxy".equals(look.style) || SkyPresets.turning(look.style);
    }

    static float veil(SkyLook look) {
        if (SkyPresets.has(look.style)) {
            return SkyPresets.veil(look.style);
        }
        if ("clouds".equals(look.style)) {
            return 0.95f;
        }
        return "nebula".equals(look.style) ? 0.45f : 0.0f;
    }

    private float cover(float x, float y, float z) {
        if (this.domeBright <= 0.0f) {
            return 0.0f;
        }
        double elevation = Math.asin(Math.max(-1.0f, Math.min(1.0f, y)));
        int j = (int)Math.round((elevation - (double)-0.13f) / 1.700796322026525 * (double)this.lat);
        double around = Math.atan2(z, x);
        if (around < 0.0) {
            around += Math.PI * 2;
        }
        int i = (int)Math.round(around / (Math.PI * 2) * (double)this.lon) % this.lon;
        int v = Math.max(0, Math.min(this.lat, j)) * (this.lon + 1) + i;
        int c = v * 3;
        float shown = 0.2126f * this.frameColor[c] + 0.7152f * this.frameColor[c + 1] + 0.0722f * this.frameColor[c + 2];
        return SkyTone.clamp(shown / this.domeBright);
    }

    private void gridCorner(int v) {
        int c = v * 3;
        this.mesh.corner(this.frameX[v], this.frameY[v], this.frameZ[v], 0.25f, 0.5f, this.frameColor[c], this.frameColor[c + 1], this.frameColor[c + 2]);
    }

    private void aurora(SkyLook look, float bright, int segments) {
        float wave = (float)(this.seconds * (double)look.speed);
        for (int band = 0; band < 3; ++band) {
            this.curtainRow(look, band, 0, segments, wave, bright, this.row, this.curtain);
            for (int i = 1; i <= segments; ++i) {
                this.curtainRow(look, band, i, segments, wave, bright, this.rowNext, this.curtainNext);
                for (int level = 0; level < 3; ++level) {
                    this.curtainCorner(this.row, this.curtain, level);
                    this.curtainCorner(this.rowNext, this.curtainNext, level);
                    this.curtainCorner(this.rowNext, this.curtainNext, level + 1);
                    this.curtainCorner(this.row, this.curtain, level + 1);
                }
                System.arraycopy(this.rowNext, 0, this.row, 0, this.row.length);
                System.arraycopy(this.curtainNext, 0, this.curtain, 0, this.curtain.length);
            }
        }
    }

    private void curtainRow(SkyLook look, int band, int i, int segments, float wave, float bright, float[] points, float[] colors) {
        float along = (float)i / (float)segments;
        float around = AURORA_CENTER[band] - 1.15f + 2.3f * along;
        float ends = (float)Math.pow(Math.sin(Math.PI * (double)along), 0.8);
        float base = AURORA_BASE[band] + 0.05f * (float)Math.sin(around * 2.6f + wave * 0.35f + (float)band * 1.7f) + 0.06f * (SkyNoise.value(around * 1.3f, wave * 0.08f, (float)band * 3.1f) - 0.5f);
        float tall = AURORA_TALL[band] * (0.7f + 0.6f * SkyNoise.value(around * 2.1f + 4.0f, wave * 0.12f, band));
        float ray = 0.5f + 0.5f * (float)Math.sin(around * 23.0f + wave * 1.1f + 6.0f * SkyNoise.value(around * 4.0f, wave * 0.2f, (float)band + 7.0f));
        float light = ends * (0.3f + 0.7f * ray * ray) * bright * 1.1f;
        this.levels[0] = base - 0.03f;
        this.levels[1] = base;
        this.levels[2] = base + tall * 0.45f;
        this.levels[3] = base + tall;
        float cos = (float)Math.cos(around);
        float sin = (float)Math.sin(around);
        for (int level = 0; level < 4; ++level) {
            float elevation = this.levels[level];
            float ring = (float)Math.cos(elevation) * 8.0f * 0.97f;
            points[level * 3] = ring * cos;
            points[level * 3 + 1] = (float)Math.sin(elevation) * 8.0f * 0.97f;
            points[level * 3 + 2] = ring * sin;
            for (int k = 0; k < 3; ++k) {
                float color = level == 1 ? look.accentRgb[k] * light : (level == 2 ? (look.accentRgb[k] + (look.baseRgb[k] - look.accentRgb[k]) * 0.7f) * light * 0.55f : 0.0f);
                colors[level * 3 + k] = color;
            }
        }
    }

    private void curtainCorner(float[] points, float[] colors, int level) {
        int at = level * 3;
        this.mesh.corner(points[at], points[at + 1], points[at + 2], 0.25f, 0.5f, colors[at], colors[at + 1], colors[at + 2]);
    }

    private void stars(SkyLook look, int count, float light) {
        if (light <= 0.01f || count <= 0) {
            return;
        }
        float cos = (float)Math.cos(this.spin);
        float sin = (float)Math.sin(this.spin);
        float veil = SkyDome.veil(look);
        boolean turning = SkyDome.turning(look);
        int shown = Math.min(900, count);
        for (int i = 0; i < shown && !this.mesh.full(); ++i) {
            float hidden;
            float fade = SkyTone.smooth(-0.02f, 0.2f, this.starY[i]);
            float twinkle = 0.6f + 0.4f * (float)Math.sin(this.seconds * (double)this.starRate[i] + (double)this.starPhase[i]);
            float shine = this.starBright[i] * twinkle * fade * light;
            if (shine <= 0.01f) continue;
            float x = this.starX[i] * cos - this.starZ[i] * sin;
            float z = this.starX[i] * sin + this.starZ[i] * cos;
            if (veil > 0.0f && (shine *= 1.0f - veil * SkyTone.smooth(0.12f, 0.55f, hidden = turning ? this.cover(this.starX[i], this.starY[i], this.starZ[i]) : this.cover(x, this.starY[i], z))) <= 0.01f) continue;
            this.starTone(look, this.starTint[i]);
            this.sprite(x, this.starY[i], z, this.starSize[i] * 8.0f, this.tint[0] * shine, this.tint[1] * shine, this.tint[2] * shine, 7.92f);
        }
    }

    private void starTone(SkyLook look, int which) {
        float[] source = which == 2 ? look.accentRgb : look.baseRgb;
        float share = which == 0 ? 0.0f : 0.35f;
        for (int k = 0; k < 3; ++k) {
            this.tint[k] = 1.0f + (source[k] - 1.0f) * share;
        }
    }

    private void sprite(float dx, float dy, float dz, float half, float r, float g, float b, float distance) {
        float az;
        float ax;
        float ring = (float)Math.sqrt(dx * dx + dz * dz);
        if (ring < 0.001f) {
            ax = 1.0f;
            az = 0.0f;
        } else {
            ax = -dz / ring;
            az = dx / ring;
        }
        float bx = dy * az;
        float by = dz * ax - dx * az;
        float bz = -dy * ax;
        float cx = dx * distance;
        float cy = dy * distance;
        float cz = dz * distance;
        this.mesh.corner(cx - (ax + bx) * half, cy - by * half, cz - (az + bz) * half, 0.5078125f, 0.984375f, r, g, b);
        this.mesh.corner(cx + (ax - bx) * half, cy - by * half, cz + (az - bz) * half, 0.9921875f, 0.984375f, r, g, b);
        this.mesh.corner(cx + (ax + bx) * half, cy + by * half, cz + (az + bz) * half, 0.9921875f, 0.015625f, r, g, b);
        this.mesh.corner(cx - (ax - bx) * half, cy + by * half, cz - (az - bz) * half, 0.5078125f, 0.015625f, r, g, b);
    }

    private void figures(SkyLook look, float light, long wall) {
        SkyFigures figures = look.figures;
        if (figures == null || figures.count() == 0 || light <= 0.01f) {
            return;
        }
        boolean turning = SkyDome.turning(look);
        float cos = turning ? (float)Math.cos(this.spin) : 1.0f;
        float sin = turning ? (float)Math.sin(this.spin) : 0.0f;
        this.figureCos = cos;
        this.figureSin = sin;
        float distance = 7.88f;
        for (int f = 0; f < figures.count() && !this.mesh.full(); ++f) {
            float flash = SkyTone.clamp(1.0f - (float)(wall - figures.flashAt[f]) / 6000.0f);
            float shine = Math.min(1.6f, figures.shine[f] * light + flash * 1.2f);
            if (shine <= 0.01f) continue;
            float[] tone = figures.accent[f] ? look.accentRgb : look.baseRgb;
            float r = 0.55f + 0.45f * tone[0];
            float g = 0.55f + 0.45f * tone[1];
            float b = 0.55f + 0.45f * tone[2];
            int first = f * 8;
            for (int e = 0; e < figures.edgeCount[f]; ++e) {
                int a = first + figures.edges[(f * 10 + e) * 2];
                int c = first + figures.edges[(f * 10 + e) * 2 + 1];
                this.line(figures.x[a] * cos - figures.z[a] * sin, figures.y[a], figures.x[a] * sin + figures.z[a] * cos, figures.x[c] * cos - figures.z[c] * sin, figures.y[c], figures.x[c] * sin + figures.z[c] * cos, distance, r * shine * 0.35f, g * shine * 0.35f, b * shine * 0.35f);
            }
            for (int p = 0; p < figures.points[f]; ++p) {
                int at = first + p;
                float twinkle = 0.8f + 0.2f * (float)Math.sin(this.seconds * 2.0 + (double)at * 1.7);
                float glow = shine * twinkle;
                this.sprite(figures.x[at] * cos - figures.z[at] * sin, figures.y[at], figures.x[at] * sin + figures.z[at] * cos, 0.176f * (1.0f + flash * 0.6f), r * glow, g * glow, b * glow, distance);
            }
        }
    }

    private void line(float ax, float ay, float az, float bx, float by, float bz, float distance, float r, float g, float b) {
        float sx = ay * bz - az * by;
        float sy = az * bx - ax * bz;
        float sz = ax * by - ay * bx;
        float length = (float)Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (length < 1.0E-5f) {
            return;
        }
        float w = 0.028f / length;
        this.mesh.corner(ax * distance - (sx *= w), ay * distance - (sy *= w), az * distance - (sz *= w), 0.25f, 0.5f, r, g, b);
        this.mesh.corner(ax * distance + sx, ay * distance + sy, az * distance + sz, 0.25f, 0.5f, r, g, b);
        this.mesh.corner(bx * distance + sx, by * distance + sy, bz * distance + sz, 0.25f, 0.5f, r, g, b);
        this.mesh.corner(bx * distance - sx, by * distance - sy, bz * distance - sz, 0.25f, 0.5f, r, g, b);
    }

    public boolean meteorToward(float figureX, float y, float figureZ) {
        float x = figureX * this.figureCos - figureZ * this.figureSin;
        float z = figureX * this.figureSin + figureZ * this.figureCos;
        for (int i = 0; i < 2; ++i) {
            float along;
            float length;
            if (this.meteorLive[i]) continue;
            float tx = -z;
            float ty = 0.6f;
            float tz = x;
            if ((length = (float)Math.sqrt((tx -= x * (along = tx * x + ty * y + tz * z)) * tx + (ty -= y * along) * ty + (tz -= z * along) * tz)) < 1.0E-4f) {
                return false;
            }
            float c = (float)Math.cos(0.55f);
            float s = (float)Math.sin(0.55f);
            this.meteorX[i] = x * c + (tx /= length) * s;
            this.meteorY[i] = y * c + (ty /= length) * s;
            this.meteorZ[i] = z * c + (tz /= length) * s;
            this.meteorTx[i] = -x * s + tx * c;
            this.meteorTy[i] = -y * s + ty * c;
            this.meteorTz[i] = -z * s + tz * c;
            this.meteorTx[i] = -this.meteorTx[i];
            this.meteorTy[i] = -this.meteorTy[i];
            this.meteorTz[i] = -this.meteorTz[i];
            this.meteorBorn[i] = this.seconds;
            this.meteorLive[i] = true;
            this.meteorFriend[i] = true;
            return true;
        }
        return false;
    }

    private void meteors(SkyLook look, float light) {
        if (!look.meteors && !look.friendStars || light <= 0.01f && !this.anyFriendMeteor()) {
            for (int i = 0; i < 2; ++i) {
                this.meteorLive[i] = false;
            }
            return;
        }
        if (look.meteors && light > 0.01f && this.seconds >= this.nextMeteor) {
            this.spawn();
            this.nextMeteor = this.seconds + 3.0 + 7.0 * this.random.nextDouble();
        }
        for (int i = 0; i < 2 && !this.mesh.full(); ++i) {
            if (!this.meteorLive[i]) continue;
            float age = (float)((this.seconds - this.meteorBorn[i]) / 0.9);
            if (age >= 1.0f || age < 0.0f) {
                this.meteorLive[i] = false;
                continue;
            }
            float shine = (float)Math.sin(Math.PI * (double)age) * (this.meteorFriend[i] ? Math.max(light, 0.6f) : light);
            float head = 0.55f * age;
            float tail = Math.max(0.0f, head - 0.22f);
            float hc = (float)Math.cos(head);
            float hs = (float)Math.sin(head);
            float hx = this.meteorX[i] * hc + this.meteorTx[i] * hs;
            float hy = this.meteorY[i] * hc + this.meteorTy[i] * hs;
            float hz = this.meteorZ[i] * hc + this.meteorTz[i] * hs;
            float tx = -this.meteorX[i] * hs + this.meteorTx[i] * hc;
            float ty = -this.meteorY[i] * hs + this.meteorTy[i] * hc;
            float tz = -this.meteorZ[i] * hs + this.meteorTz[i] * hc;
            float lc = (float)Math.cos(tail);
            float ls = (float)Math.sin(tail);
            float lx = (this.meteorX[i] * lc + this.meteorTx[i] * ls) * 8.0f * 0.98f;
            float ly = (this.meteorY[i] * lc + this.meteorTy[i] * ls) * 8.0f * 0.98f;
            float lz = (this.meteorZ[i] * lc + this.meteorTz[i] * ls) * 8.0f * 0.98f;
            float sx = hy * tz - hz * ty;
            float sy = hz * tx - hx * tz;
            float sz = hx * ty - hy * tx;
            float width = 0.036f;
            float r = (1.0f + (look.accentRgb[0] - 1.0f) * 0.3f) * shine;
            float g = (1.0f + (look.accentRgb[1] - 1.0f) * 0.3f) * shine;
            float b = (1.0f + (look.accentRgb[2] - 1.0f) * 0.3f) * shine;
            float px = hx * 8.0f * 0.98f;
            float py = hy * 8.0f * 0.98f;
            float pz = hz * 8.0f * 0.98f;
            this.mesh.corner(px - sx * width, py - sy * width, pz - sz * width, 0.25f, 0.5f, r, g, b);
            this.mesh.corner(px + sx * width, py + sy * width, pz + sz * width, 0.25f, 0.5f, r, g, b);
            this.mesh.corner(lx, ly, lz, 0.25f, 0.5f, 0.0f, 0.0f, 0.0f);
            this.mesh.corner(lx, ly, lz, 0.25f, 0.5f, 0.0f, 0.0f, 0.0f);
            this.sprite(hx, hy, hz, 0.16f, r, g, b, 7.84f);
        }
    }

    private void spawn() {
        for (int i = 0; i < 2; ++i) {
            float along;
            float length;
            if (this.meteorLive[i]) continue;
            double elevation = 0.4 + 0.7 * this.random.nextDouble();
            double around = this.random.nextDouble() * Math.PI * 2.0;
            float ring = (float)Math.cos(elevation);
            float x = ring * (float)Math.cos(around);
            float y = (float)Math.sin(elevation);
            float z = ring * (float)Math.sin(around);
            double heading = this.random.nextDouble() * Math.PI * 2.0;
            float vx = (float)Math.cos(heading);
            float vy = -0.5f;
            float vz = (float)Math.sin(heading);
            if ((length = (float)Math.sqrt((vx -= x * (along = vx * x + vy * y + vz * z)) * vx + (vy -= y * along) * vy + (vz -= z * along) * vz)) < 1.0E-4f) {
                return;
            }
            this.meteorX[i] = x;
            this.meteorY[i] = y;
            this.meteorZ[i] = z;
            this.meteorTx[i] = vx / length;
            this.meteorTy[i] = vy / length;
            this.meteorTz[i] = vz / length;
            this.meteorBorn[i] = this.seconds;
            this.meteorLive[i] = true;
            this.meteorFriend[i] = false;
            return;
        }
    }

    private boolean anyFriendMeteor() {
        for (int i = 0; i < 2; ++i) {
            if (!this.meteorLive[i] || !this.meteorFriend[i]) continue;
            return true;
        }
        return false;
    }
}

