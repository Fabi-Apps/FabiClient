/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1113
 *  net.minecraft.class_1113$class_1114
 *  net.minecraft.class_310
 *  net.minecraft.class_746
 *  org.lwjgl.openal.AL
 *  org.lwjgl.openal.AL10
 *  org.lwjgl.openal.AL11
 *  org.lwjgl.openal.ALC10
 *  org.lwjgl.openal.EXTEfx
 */
package net.millida.mod.hud;

import net.millida.core.hud.HudHooks;
import net.millida.core.sound.SoundField;
import net.millida.mod.hud.HudWorldProbe;
import net.minecraft.class_1113;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL11;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.EXTEfx;

public final class HudAcoustics {
    private static final int RECHECK_TICKS = 40;
    private static final HudWorldProbe WORLD = new HudWorldProbe();
    private static boolean offered;
    private static int sinceCheck;
    private static long context;
    private static boolean unusable;
    private static int slot;
    private static int effect;
    private static int direct;
    private static int send;
    private static int echoSerial;

    private HudAcoustics() {
    }

    static void tick(class_310 client) {
        if (!offered && ++sinceCheck >= 40) {
            sinceCheck = 0;
            if (HudAcoustics.supported()) {
                HudHooks.provide("sound_physics");
                offered = true;
            }
        }
        SoundField field = SoundField.client();
        class_746 player = client.field_1724;
        long now = System.currentTimeMillis();
        if (player == null || client.field_1687 == null) {
            SoundField.frame(WORLD, false, 0.0, 0.0, 0.0, false, now);
        } else if (!client.method_1493()) {
            SoundField.frame(WORLD, true, player.method_23317(), player.method_23320(), player.method_23321(), player.method_5869(), now);
        }
        if (!field.on() && field.voices() == 0) {
            HudAcoustics.release();
        }
    }

    public static void heard(class_1113 sound) {
        SoundField field = SoundField.client();
        if (!field.on() || sound.method_4787() || sound.method_4777() == class_1113.class_1114.field_5478 || !class_310.method_1551().method_18854()) {
            return;
        }
        field.heard(sound.method_4784(), sound.method_4779(), sound.method_4778(), System.currentTimeMillis());
    }

    public static SoundField.Voice placed(SoundField.Voice voice, int source, double x, double y, double z) {
        SoundField field = SoundField.client();
        if (voice == null && !field.on()) {
            return null;
        }
        SoundField.Voice kept = field.place(voice, x, y, z, System.currentTimeMillis());
        return kept == null ? null : HudAcoustics.refresh(kept, source);
    }

    public static synchronized SoundField.Voice refresh(SoundField.Voice voice, int source) {
        SoundField field = SoundField.client();
        try {
            if (!field.on()) {
                if (voice.applied >= 0 && HudAcoustics.ready()) {
                    AL10.alSourcei((int)source, (int)131077, (int)0);
                    AL11.alSource3i((int)source, (int)131078, (int)0, (int)0, (int)0);
                    AL10.alGetError();
                }
                field.close(voice);
                return null;
            }
            if (!HudAcoustics.ready()) {
                return voice;
            }
            HudAcoustics.echo(field.echo());
            int wanted = field.signature(voice);
            if (wanted != voice.applied) {
                float gain = field.gain(voice);
                float highs = field.highs(voice);
                EXTEfx.alFilterf((int)direct, (int)1, (float)gain);
                EXTEfx.alFilterf((int)direct, (int)2, (float)highs);
                AL10.alSourcei((int)source, (int)131077, (int)direct);
                EXTEfx.alFilterf((int)send, (int)1, (float)gain);
                EXTEfx.alFilterf((int)send, (int)2, (float)highs);
                AL11.alSource3i((int)source, (int)131078, (int)slot, (int)0, (int)send);
                voice.applied = wanted;
                AL10.alGetError();
            }
        }
        catch (LinkageError | RuntimeException noEffects) {
            unusable = true;
        }
        return voice;
    }

    public static void closed(SoundField.Voice voice) {
        SoundField.client().close(voice);
    }

    public static synchronized void release() {
        if (slot == 0 && effect == 0 && direct == 0 && send == 0) {
            return;
        }
        try {
            if (context != 0L && ALC10.alcGetCurrentContext() == context) {
                if (slot != 0) {
                    EXTEfx.alAuxiliaryEffectSloti((int)slot, (int)1, (int)0);
                    EXTEfx.alDeleteAuxiliaryEffectSlots((int)slot);
                }
                if (effect != 0) {
                    EXTEfx.alDeleteEffects((int)effect);
                }
                if (direct != 0) {
                    EXTEfx.alDeleteFilters((int)direct);
                }
                if (send != 0) {
                    EXTEfx.alDeleteFilters((int)send);
                }
                AL10.alGetError();
            }
        }
        catch (LinkageError | RuntimeException deviceGone) {
            unusable = true;
        }
        HudAcoustics.dropIds();
    }

    private static void dropIds() {
        slot = 0;
        effect = 0;
        direct = 0;
        send = 0;
        echoSerial = -1;
    }

    private static void echo(SoundField.Echo echo) {
        if (echo.serial == echoSerial) {
            return;
        }
        echoSerial = echo.serial;
        EXTEfx.alEffectf((int)effect, (int)5, (float)echo.decay);
        EXTEfx.alEffectf((int)effect, (int)4, (float)echo.highs);
        EXTEfx.alEffectf((int)effect, (int)6, (float)echo.decayHighsRatio);
        EXTEfx.alEffectf((int)effect, (int)8, (float)echo.reflectionsDelay);
        EXTEfx.alEffectf((int)effect, (int)10, (float)echo.lateDelay);
        EXTEfx.alAuxiliaryEffectSloti((int)slot, (int)1, (int)effect);
        EXTEfx.alAuxiliaryEffectSlotf((int)slot, (int)2, (float)echo.send);
        AL10.alGetError();
    }

    private static boolean ready() {
        boolean made;
        long current = ALC10.alcGetCurrentContext();
        if (current == 0L) {
            return false;
        }
        if (current != context) {
            HudAcoustics.dropIds();
            context = current;
            unusable = false;
        }
        if (unusable) {
            return false;
        }
        if (slot != 0) {
            return true;
        }
        if (!HudAcoustics.effects(current)) {
            unusable = true;
            return false;
        }
        AL10.alGetError();
        slot = EXTEfx.alGenAuxiliaryEffectSlots();
        effect = EXTEfx.alGenEffects();
        direct = EXTEfx.alGenFilters();
        send = EXTEfx.alGenFilters();
        boolean bl = made = AL10.alGetError() == 0 && slot != 0 && effect != 0 && direct != 0 && send != 0;
        if (made) {
            EXTEfx.alEffecti((int)effect, (int)32769, (int)1);
            EXTEfx.alFilteri((int)direct, (int)32769, (int)1);
            EXTEfx.alFilteri((int)send, (int)32769, (int)1);
            boolean bl2 = made = AL10.alGetError() == 0;
        }
        if (!made) {
            HudAcoustics.release();
            unusable = true;
            return false;
        }
        return true;
    }

    private static boolean effects(long current) {
        long device = ALC10.alcGetContextsDevice((long)current);
        return device != 0L && ALC10.alcIsExtensionPresent((long)device, (CharSequence)"ALC_EXT_EFX") && ALC10.alcGetInteger((long)device, (int)131075) >= 1;
    }

    private static synchronized boolean supported() {
        try {
            AL.getCapabilities();
            long current = ALC10.alcGetCurrentContext();
            return current != 0L && HudAcoustics.effects(current);
        }
        catch (LinkageError | RuntimeException noSoundDevice) {
            return false;
        }
    }

    static {
        sinceCheck = 40;
        echoSerial = -1;
    }
}

