/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.sound;

public final class AmbientSounds {
    private static volatile Output output;

    private AmbientSounds() {
    }

    public static void output(Output value) {
        output = value;
    }

    public static boolean available() {
        return output != null;
    }

    public static boolean play(String id, double x, double y, double z, float volume, float pitch) {
        Output current = output;
        if (current == null || id == null || !(volume > 0.0f)) {
            return false;
        }
        try {
            current.play(id, x, y, z, Math.min(1.0f, volume), Math.max(0.5f, Math.min(2.0f, pitch)));
            return true;
        }
        catch (LinkageError | RuntimeException refused) {
            output = null;
            return false;
        }
    }

    public static interface Output {
        public void play(String var1, double var2, double var4, double var6, float var8, float var9);
    }
}

