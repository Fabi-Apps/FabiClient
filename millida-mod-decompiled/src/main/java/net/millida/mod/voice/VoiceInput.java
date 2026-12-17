/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_310
 */
package net.millida.mod.voice;

import net.millida.core.voice.VoiceHooks;
import net.minecraft.class_310;

public final class VoiceInput {
    private static boolean talking;
    private static boolean whispering;

    private VoiceInput() {
    }

    public static void held(boolean screenOpen, boolean talkDown, boolean whisperDown) {
        boolean whisper;
        boolean released = screenOpen || !class_310.method_1551().method_1569();
        boolean talk = !released && talkDown;
        boolean bl = whisper = !released && whisperDown;
        if (talk != talking) {
            talking = talk;
            VoiceHooks.pushToTalk(talk);
        }
        if (whisper != whispering) {
            whispering = whisper;
            VoiceHooks.whisper(whisper);
        }
    }
}

