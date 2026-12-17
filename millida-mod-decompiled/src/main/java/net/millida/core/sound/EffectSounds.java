/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.millida.core.sound.GameSounds;

public final class EffectSounds {
    public static final String NONE = "none";
    public static final String CLICK = "click";
    public static final String POP = "pop";
    public static final String PUNCH = "punch";
    public static final String COIN = "coin";
    public static final String LASER = "laser";
    public static final String BELL = "bell";
    public static final String CHIME = "chime";
    public static final String BOOM = "boom";
    static final float PITCH_SPREAD = 0.04f;
    private static final Map<String, String> HIT = new HashMap<String, String>();
    private static final Map<String, String> KILL = new HashMap<String, String>();
    private static final Random SPREAD;

    private EffectSounds() {
    }

    public static String[] hitChoices() {
        return new String[]{NONE, "\u0411\u0435\u0437 \u0437\u0432\u0443\u043a\u0430", CLICK, "\u0429\u0435\u043b\u0447\u043e\u043a", POP, "\u0425\u043b\u043e\u043f\u043e\u043a", PUNCH, "\u0423\u0434\u0430\u0440", COIN, "\u041c\u043e\u043d\u0435\u0442\u043a\u0430", LASER, "\u041b\u0430\u0437\u0435\u0440"};
    }

    public static String[] killChoices() {
        return new String[]{NONE, "\u0411\u0435\u0437 \u0437\u0432\u0443\u043a\u0430", BELL, "\u041a\u043e\u043b\u043e\u043a\u043e\u043b", CHIME, "\u041f\u0435\u0440\u0435\u0437\u0432\u043e\u043d", BOOM, "\u0412\u0437\u0440\u044b\u0432", COIN, "\u041c\u043e\u043d\u0435\u0442\u043a\u0430"};
    }

    public static String hitEvent(String choice) {
        return choice == null ? null : HIT.get(choice);
    }

    public static String killEvent(String choice) {
        return choice == null ? null : KILL.get(choice);
    }

    public static void hit(String choice, float volume) {
        EffectSounds.play(EffectSounds.hitEvent(choice), volume);
    }

    public static void kill(String choice, float volume) {
        EffectSounds.play(EffectSounds.killEvent(choice), volume);
    }

    public static void hit(String choice, float volume, float pitchFactor) {
        EffectSounds.play(EffectSounds.hitEvent(choice), volume, pitchFactor);
    }

    public static void kill(String choice, float volume, float pitchFactor) {
        EffectSounds.play(EffectSounds.killEvent(choice), volume, pitchFactor);
    }

    public static void heartbeat(float volume, float pitch) {
        GameSounds.play("low_health.heartbeat", volume, pitch, System.currentTimeMillis());
    }

    private static void play(String event, float volume) {
        EffectSounds.play(event, volume, 1.0f);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private static void play(String event, float volume, float factor) {
        float pitch;
        if (event == null) {
            return;
        }
        Random random = SPREAD;
        synchronized (random) {
            pitch = 1.0f + (SPREAD.nextFloat() * 2.0f - 1.0f) * 0.04f;
        }
        pitch = Math.max(0.5f, Math.min(2.0f, pitch * factor));
        GameSounds.play(event, volume, pitch, System.currentTimeMillis());
    }

    static {
        HIT.put(CLICK, "hit.click");
        HIT.put(POP, "hit.pop");
        HIT.put(PUNCH, "hit.punch");
        HIT.put(COIN, "hit.coin");
        HIT.put(LASER, "hit.laser");
        KILL.put(BELL, "kill.bell");
        KILL.put(CHIME, "kill.chime");
        KILL.put(BOOM, "kill.boom");
        KILL.put(COIN, "hit.coin");
        SPREAD = new Random();
    }
}

