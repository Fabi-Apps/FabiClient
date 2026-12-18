/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.visual.scene;

import net.millida.core.hud.visual.scene.BlockStage;
import net.millida.core.hud.visual.scene.Lobby;
import net.millida.core.hud.visual.scene.SceneSupport;

public final class BlockScene {
    public static final int AIR = 0;
    public static final int WARM_LIGHT = 16763024;
    public static final int SHADER_INFO_FLOATS = 28;
    public static final int GRASS_TINT = 0;
    public static final int FOLIAGE_TINT = 1;
    public static final int WATER_TINT = 2;
    public static final int DRY_FOLIAGE_TINT = 3;
    public static final int TINT_KINDS = 4;
    public static final int SWAY_STEP = 256;
    public static final int SWAY_LEVELS = 100;
    public static final float SWAY_SCALE = 50.0f;
    public static final float SWAY_MAX = 2.4f;
    static final int ROOTED = 0;
    static final int HANGING = 1;
    static final int WHOLE = 2;
    private static final int STACK_LIMIT = 63;
    private static final int HEIGHT_LIMIT = 1023;
    public final int width;
    public final int height;
    public final int depth;
    public final float[] ambient;
    public final boolean openSky;
    public final float[] skyLight;
    public final int fogColor;
    public final float fogStart;
    public final float fogEnd;
    public final float flicker;
    public final float bloomThreshold;
    public final float bloomStrength;
    public final float vignette;
    public final boolean skyGradient;
    public final int skyTop;
    public final int skyHorizon;
    public final float[] sun;
    public final float sunStrength;
    public final float underwater;
    public final float caustics;
    public final float clouds;
    public final float stars;
    public final float wind;
    public final float far;
    public final float surface;
    private final String[] palette;
    private final int[] lightColors;
    private final float[] lightGains;
    private final int[] glowLevels;
    private final float[] sways;
    private final short[] cells;
    private volatile int[] tints;
    private volatile boolean[] wet;

    BlockScene(int width, int height, int depth, String[] palette, int[] lightColors, float[] lightGains, int[] glowLevels, float[] sways, short[] cells, Look look) {
        this.width = width;
        this.height = height;
        this.depth = depth;
        this.palette = palette;
        this.lightColors = lightColors;
        this.lightGains = lightGains;
        this.glowLevels = glowLevels;
        this.sways = sways;
        this.cells = cells;
        this.ambient = (float[])look.ambient.clone();
        this.openSky = look.openSky;
        this.skyLight = (float[])look.skyLight.clone();
        this.fogColor = look.fogColor;
        this.fogStart = look.fogStart;
        this.fogEnd = look.fogEnd;
        this.flicker = look.flicker;
        this.bloomThreshold = look.bloomThreshold;
        this.bloomStrength = look.bloomStrength;
        this.vignette = look.vignette;
        this.skyGradient = look.skyGradient;
        this.skyTop = look.skyTop;
        this.skyHorizon = look.skyHorizon;
        this.sun = BlockScene.normalize(look.sun);
        this.sunStrength = look.sunStrength;
        this.underwater = look.underwater;
        this.caustics = look.caustics;
        this.clouds = look.clouds;
        this.stars = look.stars;
        this.wind = look.wind;
        this.far = look.far;
        this.surface = look.surface;
    }

    public int paletteSize() {
        return this.palette.length;
    }

    public String state(int index) {
        return this.palette[index];
    }

    public int lightColor(int index) {
        return this.lightColors[index];
    }

    public float lightGain(int index) {
        return this.lightGains[index];
    }

    public int glowLevel(int index) {
        return this.glowLevels[index];
    }

    public float sway(int index) {
        return this.sways[index];
    }

    public int swayKey(int index, int x, int y, int z) {
        int stack = 0;
        int amount = Math.round(Math.max(0.0f, Math.min(1.0f, this.sways[index])) * 100.0f);
        if (amount == 0) {
            return 0;
        }
        int mode = BlockScene.swayMode(this.palette[index]);
        if (mode != 2) {
            int step = mode == 0 ? -1 : 1;
            String family = BlockScene.family(this.palette[index]);
            for (stack = 0; stack < 63 && this.inside(x, y + (stack + 1) * step, z) && family.equals(BlockScene.family(this.palette[this.cell(x, y + (stack + 1) * step, z)])); ++stack) {
            }
        }
        return amount | mode << 7 | stack << 9 | Math.max(0, Math.min(1023, y)) << 15;
    }

    public static int swayAt(int key, float vertexY) {
        if (key == 0) {
            return 0;
        }
        float amount = (float)(key & 0x7F) / 100.0f;
        int mode = key >> 7 & 3;
        int stack = key >> 9 & 0x3F;
        float local = Math.max(0.0f, Math.min(1.0f, vertexY - (float)(key >> 15 & 0x3FF)));
        float weight = mode == 2 ? 1.0f : (mode == 1 ? (float)stack + 1.0f - local : (float)stack + local);
        return Math.round(Math.min(2.4f, amount * weight) * 50.0f);
    }

    static int swayMode(String state) {
        String name = SceneSupport.name(state);
        if (name.endsWith("leaves") || name.endsWith("_wart_block")) {
            return 2;
        }
        if (name.startsWith("weeping_vines") || name.startsWith("cave_vines") || name.equals("hanging_roots") || name.equals("spore_blossom")) {
            return 1;
        }
        return 0;
    }

    private static String family(String state) {
        String name = SceneSupport.name(state);
        return name.endsWith("_plant") ? name.substring(0, name.length() - "_plant".length()) : name;
    }

    void wet(boolean[] perPalette) {
        this.wet = perPalette;
    }

    public boolean wet(int index) {
        boolean[] known = this.wet;
        return known != null && index >= 0 && index < known.length && known[index];
    }

    void tints(int[] perColumn) {
        this.tints = perColumn;
    }

    public int tint(int kind, int x, int z, int fallback) {
        int[] known = this.tints;
        if (known == null || kind < 0 || kind >= 4) {
            return fallback;
        }
        int cx = Math.max(0, Math.min(this.width - 1, x));
        int cz = Math.max(0, Math.min(this.depth - 1, z));
        int value = known[(cz * this.width + cx) * 4 + kind];
        return value < 0 ? fallback : value;
    }

    public boolean inside(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < this.width && y < this.height && z < this.depth;
    }

    public int cell(int x, int y, int z) {
        return this.inside(x, y, z) ? this.cells[this.index(x, y, z)] : 0;
    }

    public int count(String state) {
        int found = 0;
        for (short each : this.cells) {
            if (!this.palette[each].equals(state)) continue;
            ++found;
        }
        return found;
    }

    public float[] shaderInfo(BlockStage.BlockView view, float aspect) {
        float cosPitch = (float)Math.cos(view.pitch);
        float fx = (float)Math.sin(view.yaw) * cosPitch;
        float fy = (float)Math.sin(view.pitch);
        float fz = (float)Math.cos(view.yaw) * cosPitch;
        float[] right = BlockScene.normalize(new float[]{-fz, 0.0f, fx});
        float ux = right[1] * fz - right[2] * fy;
        float uy = right[2] * fx - right[0] * fz;
        float uz = right[0] * fy - right[1] * fx;
        float[] top = Lobby.rgb(this.skyTop);
        float[] horizon = Lobby.rgb(this.skyHorizon);
        return new float[]{top[0], top[1], top[2], this.skyGradient ? 1.0f : 0.0f, horizon[0], horizon[1], horizon[2], this.underwater, this.sun[0], this.sun[1], this.sun[2], this.sunStrength, fx, fy, fz, (float)Math.tan(Math.toRadians(view.fov) * 0.5), right[0], right[1], right[2], aspect, ux, uy, uz, this.caustics, this.clouds, this.stars, this.wind, this.underwater > 0.0f ? this.surface : 0.0f};
    }

    int index(int x, int y, int z) {
        return (y * this.depth + z) * this.width + x;
    }

    static float[] normalize(float[] v) {
        float length = (float)Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        if (length < 1.0E-6f) {
            return new float[]{0.0f, 1.0f, 0.0f};
        }
        return new float[]{v[0] / length, v[1] / length, v[2] / length};
    }

    static final class Look {
        float[] ambient = new float[]{0.05f, 0.05f, 0.07f};
        boolean openSky;
        float[] skyLight = new float[]{0.0f, 0.0f, 0.0f};
        int fogColor = 723472;
        float fogStart = 16.0f;
        float fogEnd = 64.0f;
        float flicker = 0.06f;
        float bloomThreshold = 0.62f;
        float bloomStrength = 0.85f;
        float vignette = 0.38f;
        boolean skyGradient;
        int skyTop = 723472;
        int skyHorizon = 723472;
        float[] sun = new float[]{0.0f, 1.0f, 0.0f};
        float sunStrength;
        float underwater;
        float caustics;
        float clouds;
        float stars;
        float wind = 1.0f;
        float far = 160.0f;
        float surface;

        Look() {
        }
    }
}

