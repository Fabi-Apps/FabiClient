/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.play;

public final class QuickPhrases {
    public static final int SLOTS = 4;
    public static final int MAX_LENGTH = 256;
    public static final long MIN_PAUSE_MILLIS = 1000L;
    public static final long AFTER_SCREEN_WAIT_MILLIS = 30000L;
    static final String KEY = "key";
    static final String TEXT = "text";
    static final char FORMAT_MARK = '\u00a7';
    private static final QuickPhrases CLIENT = new QuickPhrases();
    private boolean sentOnce;
    private long sentAt;
    private String pending;
    private String afterScreen;
    private long afterScreenAt;

    public static QuickPhrases client() {
        return CLIENT;
    }

    public static String keyOption(int slot) {
        return KEY + (slot + 1);
    }

    public static String textOption(int slot) {
        return TEXT + (slot + 1);
    }

    public static int slotOf(String keyOption) {
        for (int slot = 0; slot < 4; ++slot) {
            if (!QuickPhrases.keyOption(slot).equals(keyOption)) continue;
            return slot;
        }
        return -1;
    }

    public static String line(String raw) {
        String line;
        if (raw == null) {
            return null;
        }
        StringBuilder out = new StringBuilder();
        boolean gap = false;
        for (int i = 0; i < raw.length(); ++i) {
            char character = raw.charAt(i);
            if (character == '\u00a7' || character == '\u007f') continue;
            if (character <= ' ') {
                gap = out.length() > 0;
                continue;
            }
            if (gap) {
                out.append(' ');
                gap = false;
            }
            out.append(character);
        }
        if (out.length() > 256) {
            int cut = Character.isHighSurrogate(out.charAt(255)) ? 255 : 256;
            out.setLength(cut);
        }
        return (line = out.toString().trim()).isEmpty() || line.equals("/") ? null : line;
    }

    public synchronized boolean press(String phrase, long now, long pauseMillis) {
        String line = QuickPhrases.line(phrase);
        long pause = Math.max(1000L, pauseMillis);
        if (line == null || this.pending != null || this.sentOnce && now - this.sentAt < pause && now >= this.sentAt) {
            return false;
        }
        this.pending = line;
        this.sentOnce = true;
        this.sentAt = now;
        return true;
    }

    public synchronized boolean afterScreen(String phrase, long now) {
        String line = QuickPhrases.line(phrase);
        if (line == null || this.afterScreen != null && now - this.afterScreenAt <= 30000L) {
            return false;
        }
        this.afterScreen = line;
        this.afterScreenAt = now;
        return true;
    }

    public String take(boolean screenOpen) {
        return this.take(screenOpen, System.currentTimeMillis());
    }

    synchronized String take(boolean screenOpen, long now) {
        String line = this.pending;
        this.pending = null;
        if (screenOpen) {
            return null;
        }
        if (line != null) {
            return line;
        }
        String waiting = this.afterScreen;
        this.afterScreen = null;
        return waiting != null && now - this.afterScreenAt <= 30000L ? waiting : null;
    }
}

