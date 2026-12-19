/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice;

import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.millida.core.platform.ModLogger;

public final class VoiceLog {
    private static volatile ModLogger logger;
    private static final Set<String> REPORTED;

    private VoiceLog() {
    }

    static void use(ModLogger value) {
        logger = value;
    }

    public static boolean once(String where, Throwable failure) {
        if (!REPORTED.add(where)) {
            return false;
        }
        String text = "Voice chat failure in " + where + ": " + failure;
        ModLogger current = logger;
        if (current != null) {
            current.warn(text);
        } else {
            System.err.println("FabiClient: " + text);
        }
        return true;
    }

    static {
        REPORTED = Collections.newSetFromMap(new ConcurrentHashMap());
    }
}

