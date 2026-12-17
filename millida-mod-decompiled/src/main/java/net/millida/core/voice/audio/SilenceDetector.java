/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.voice.audio;

public final class SilenceDetector {
    public static final int SILENT_FRAMES = 250;
    private final int limit;
    private int zeroFrames;

    public SilenceDetector() {
        this(250);
    }

    SilenceDetector(int limit) {
        this.limit = Math.max(1, limit);
    }

    public boolean update(short[] frame) {
        if (SilenceDetector.allZero(frame)) {
            if (this.zeroFrames < this.limit) {
                ++this.zeroFrames;
            }
        } else {
            this.zeroFrames = 0;
        }
        return this.silent();
    }

    public boolean silent() {
        return this.zeroFrames >= this.limit;
    }

    public void reset() {
        this.zeroFrames = 0;
    }

    static boolean allZero(short[] frame) {
        if (frame == null || frame.length == 0) {
            return false;
        }
        for (short sample : frame) {
            if (sample == 0) continue;
            return false;
        }
        return true;
    }
}

