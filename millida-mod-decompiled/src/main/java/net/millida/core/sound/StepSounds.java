/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import java.util.Random;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.visual.scan.WorldProbe;
import net.millida.core.sound.Occlusion;
import net.millida.core.sound.SoundMaterial;
import net.millida.core.sound.StepCadence;

public final class StepSounds {
    public static final int STEP = 0;
    public static final int HIT = 1;
    public static final int FALL = 2;
    public static final int SWIM = 3;
    public static final int DIG = 4;
    public static final String VOLUME = "volume";
    public static final String OTHERS = "others";
    static final int WADE = 4;
    static final int LAYER = 3;
    static final int MAX_LAYERS = 2;
    static final float STEP_VOLUME = 0.15f;
    static final float MIN_PITCH = 0.5f;
    static final float MAX_PITCH = 2.0f;
    static final float FOOT_PITCH = 0.02f;
    static final float REVOICE_MAIN = 0.85f;
    static final float REVOICE_LAYER = 0.15f;
    static final double EDGE = 0.3;
    private static final String PLAYER_SWIM = "entity.player.swim";
    private static final String GENERIC_SWIM = "entity.generic.swim";
    private static final float[] SPREAD = new float[]{0.06f, 0.06f, 0.08f, 0.1f, 0.12f, 0.14f, 0.1f, 0.05f, 0.08f, 0.07f, 0.12f, 0.12f, 0.1f};
    private static final float[] LOUDNESS = new float[]{1.0f, 1.0f, 1.0f, 0.95f, 0.95f, 1.05f, 0.9f, 1.1f, 0.8f, 1.0f, 0.95f, 0.85f, 1.0f};
    private static final StepSounds CLIENT = new StepSounds(new Random());
    private final Random random;
    private final StepCadence cadence = new StepCadence();
    private final float[] layers = new float[6];
    private Output output;
    private volatile boolean on;
    private boolean others;
    private boolean driving;
    private boolean wading;
    private boolean emitting;
    private int volume = 100;
    private String groundSound = "";

    StepSounds(Random random) {
        this.random = random;
    }

    public static StepSounds client() {
        return CLIENT;
    }

    public static void output(Output value) {
        CLIENT.sink(value);
    }

    void sink(Output value) {
        this.output = value;
    }

    public static void frame(WorldProbe probe, double x, double y, double z, boolean grounded, boolean inWater, boolean sprinting, boolean sneaking, boolean carried) {
        ModuleState state;
        ModuleState moduleState = state = HudHooks.active("footsteps") ? HudHooks.state("footsteps") : null;
        if (state == null) {
            CLIENT.rest();
            return;
        }
        CLIENT.tick(probe, state.integer(VOLUME), state.bool(OTHERS), x, y, z, grounded, inWater, sprinting, sneaking, carried);
    }

    public boolean on() {
        return this.on;
    }

    public void rest() {
        if (this.on) {
            this.on = false;
            this.driving = false;
            this.cadence.reset();
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    void tick(WorldProbe probe, int volumePercent, boolean otherPlayers, double x, double y, double z, boolean grounded, boolean inWater, boolean sprinting, boolean sneaking, boolean carried) {
        boolean wet;
        this.on = true;
        this.volume = volumePercent;
        this.others = otherPlayers;
        if (carried) {
            this.driving = false;
            this.cadence.reset();
            return;
        }
        this.driving = grounded;
        this.wading = grounded && inWater;
        int event = this.cadence.advance(x, y, z, grounded, sprinting, sneaking);
        if (!grounded) {
            return;
        }
        int blockX = Occlusion.floor(x);
        int blockY = Occlusion.floor(y + 0.01);
        int blockZ = Occlusion.floor(z);
        int material = SoundMaterial.at(probe, blockX, blockY, blockZ);
        boolean bl = wet = inWater || material == 12;
        if (material == 0 || material == 12) {
            material = StepSounds.solid(probe, blockX, --blockY, blockZ);
            for (int corner = 0; corner < 4 && material == 0; ++corner) {
                blockX = Occlusion.floor(x + (corner < 2 ? -0.3 : 0.3));
                blockZ = Occlusion.floor(z + (corner % 2 == 0 ? -0.3 : 0.3));
                material = StepSounds.solid(probe, blockX, blockY, blockZ);
            }
        }
        if (material == 0) {
            this.groundSound = "";
            return;
        }
        this.groundSound = probe.stepSound(blockX, blockY, blockZ);
        if (event == 0 || this.output == null || this.volume <= 0) {
            return;
        }
        if (wet && event != 3) {
            event = 4;
        }
        int count = StepSounds.recipe(event, material, this.cadence.strength(), this.cadence.left(), this.random, this.layers);
        this.emitting = true;
        try {
            for (int i = 0; i < count; ++i) {
                this.output.step((int)this.layers[i * 3], blockX, blockY, blockZ, x, y, z, this.layers[i * 3 + 1] * (float)this.volume / 100.0f, this.layers[i * 3 + 2], true);
            }
        }
        finally {
            this.emitting = false;
        }
    }

    private static int solid(WorldProbe probe, int x, int y, int z) {
        int material = SoundMaterial.at(probe, x, y, z);
        return material == 12 ? 0 : material;
    }

    public boolean silences(String sound) {
        if (!this.on || !this.driving || sound == null) {
            return false;
        }
        if (SoundMaterial.isStep(sound) || !this.groundSound.isEmpty() && this.groundSound.equals(sound)) {
            return true;
        }
        return this.wading && (sound.endsWith(PLAYER_SWIM) || sound.endsWith(GENERIC_SWIM));
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public boolean revoice(WorldProbe probe, String sound, double x, double y, double z, float gameVolume, float gamePitch) {
        int blockZ;
        int blockY;
        if (!this.on || !this.others || this.emitting || this.output == null || probe == null || !SoundMaterial.isStep(sound)) {
            return false;
        }
        int blockX = Occlusion.floor(x);
        if (!sound.equals(probe.stepSound(blockX, blockY = Occlusion.floor(y + 0.01), blockZ = Occlusion.floor(z))) && !sound.equals(probe.stepSound(blockX, --blockY, blockZ))) {
            return false;
        }
        int material = SoundMaterial.of(sound);
        float share = Math.min(1.0f, (float)this.volume / 100.0f);
        float pitch = StepSounds.pitch(gamePitch * (1.0f + StepSounds.wander(material, this.random)));
        this.emitting = true;
        try {
            this.output.step(0, blockX, blockY, blockZ, x, y, z, gameVolume * 0.85f * share, pitch, false);
            this.output.step(StepSounds.hard(material) ? 1 : 0, blockX, blockY, blockZ, x, y, z, gameVolume * 0.15f * share, StepSounds.pitch(gamePitch * 0.8f), false);
        }
        finally {
            this.emitting = false;
        }
        return true;
    }

    static int recipe(int event, int material, float strength, boolean left, Random random, float[] out) {
        float loud = LOUDNESS[StepSounds.index(material)];
        float foot = left ? -0.02f : 0.02f;
        float wander = StepSounds.wander(material, random);
        if (event == 1) {
            StepSounds.layer(out, 0, 0, 0.15f * loud, 1.0f + foot + wander);
            if (StepSounds.hard(material)) {
                StepSounds.layer(out, 1, 1, 0.075f * loud, 0.7f + wander);
            } else {
                StepSounds.layer(out, 1, 4, 0.0675f * loud, 1.2f + wander);
            }
            return 2;
        }
        if (event == 2) {
            StepSounds.layer(out, 0, 0, 0.22500001f * loud, 1.06f + foot + wander);
            if (StepSounds.hard(material)) {
                StepSounds.layer(out, 1, 1, 0.105000004f * loud, 0.75f + wander);
            } else {
                StepSounds.layer(out, 1, 4, 0.105000004f * loud, 0.95f + wander);
            }
            return 2;
        }
        if (event == 3) {
            float hardness = Math.max(0.0f, Math.min(1.0f, strength));
            StepSounds.layer(out, 0, 2, (0.25f + 0.35f * hardness) * loud, 0.95f - 0.1f * hardness + wander);
            StepSounds.layer(out, 1, 4, 0.15f * (1.2f + 1.5f * hardness) * loud, 0.75f + wander);
            return 2;
        }
        if (event == 4) {
            StepSounds.layer(out, 0, 3, 0.12f, 1.3f + wander * 1.5f);
            StepSounds.layer(out, 1, 0, 0.060000002f * loud, 0.75f + wander);
            return 2;
        }
        return 0;
    }

    static boolean hard(int material) {
        return material == 1 || material == 2 || material == 7 || material == 9;
    }

    static float spread(int material) {
        return SPREAD[StepSounds.index(material)];
    }

    private static float wander(int material, Random random) {
        return (random.nextFloat() * 2.0f - 1.0f) * SPREAD[StepSounds.index(material)];
    }

    private static void layer(float[] out, int at, int part, float volume, float pitch) {
        out[at * 3] = part;
        out[at * 3 + 1] = volume;
        out[at * 3 + 2] = StepSounds.pitch(pitch);
    }

    private static float pitch(float value) {
        return Math.max(0.5f, Math.min(2.0f, value));
    }

    private static int index(int material) {
        return material >= 0 && material < 13 ? material : 0;
    }

    public static interface Output {
        public void step(int var1, int var2, int var3, int var4, double var5, double var7, double var9, float var11, float var12, boolean var13);
    }
}

