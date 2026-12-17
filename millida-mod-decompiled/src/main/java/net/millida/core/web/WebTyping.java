/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.web;

import java.util.LinkedHashMap;
import java.util.Map;
import net.millida.core.web.WebKeys;

public final class WebTyping {
    private static final int NONE = -1;
    private final Sink sink;
    private final Map<Integer, Boolean> held = new LinkedHashMap<Integer, Boolean>();
    private int undecided = -1;

    public WebTyping(Sink sink) {
        this.sink = sink;
    }

    public void down(int key) {
        this.settle();
        if (!WebKeys.padDigit(key)) {
            this.press(key, false);
            return;
        }
        Boolean known = this.held.get(key);
        if (known != null && !known.booleanValue()) {
            this.press(key, false);
            return;
        }
        this.undecided = key;
    }

    public void character(char character) {
        if (this.undecided != -1) {
            int key = this.undecided;
            this.undecided = -1;
            this.press(key, WebKeys.padCharacter(character));
        }
        this.sink.character(character);
    }

    public void up(int key) {
        this.settle();
        Boolean character = this.held.remove(key);
        if (character != null) {
            this.sink.release(key, character);
        }
    }

    public void settle() {
        if (this.undecided == -1) {
            return;
        }
        int key = this.undecided;
        this.undecided = -1;
        this.press(key, false);
    }

    public void releaseAll() {
        this.undecided = -1;
        for (Map.Entry<Integer, Boolean> key : this.held.entrySet()) {
            this.sink.release(key.getKey(), key.getValue());
        }
        this.held.clear();
    }

    private void press(int key, boolean character) {
        this.held.put(key, character);
        this.sink.press(key, character);
    }

    public static interface Sink {
        public void press(int var1, boolean var2);

        public void release(int var1, boolean var2);

        public void character(char var1);
    }
}

