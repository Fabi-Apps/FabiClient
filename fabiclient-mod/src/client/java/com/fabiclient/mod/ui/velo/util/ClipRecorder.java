/***************************************************************************
 * Ported from Velo Client (https://github.com/velo345/velo-client)
 * Copyright (c) 2026 Velo Client Contributors - MIT License.
 * Modifications for FabiClient (c) Fabi-Apps. See THIRD_PARTY_NOTICES.md.
 **************************************************************************/
package com.fabiclient.mod.ui.velo.util;

import com.fabiclient.mod.FabiClientMod;

/** FabiClient shim over its own RewindManager where Velo's ClipRecorder sits in the pause menu. */
public final class ClipRecorder {

    private ClipRecorder() {
    }

    /** Whether a rewind clip is being recorded (the pause menu adds a hint row for it). */
    public static boolean active() {
        try {
            return FabiClientMod.rewind() != null && FabiClientMod.rewind().isRecording();
        } catch (Throwable t) {
            return false;
        }
    }

    /** Seconds of clip material currently buffered. */
    public static double bufferedSeconds() {
        return 0;
    }

    /** Saves the last {@code seconds} of gameplay; FabiClient's rewind keeps ring buffers in memory only. */
    public static void save(String label, String icon, int seconds, java.util.function.Consumer<String> onSaved) {
        onSaved.accept(null);
    }
}
