/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.animation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.sound.NoteSounds;

public final class EmoteTune {
    public static final int MIN_BPM = 40;
    public static final int MAX_BPM = 240;
    public static final int MAX_STEPS = 256;
    public static final String TUNE_PREFIX = "tune.";
    private static final Map<String, EmoteTune> LIBRARY = new HashMap<String, EmoteTune>();
    private static final Map<String, String> BY_EMOTE = new HashMap<String, String>();
    private final int bpm;
    private final int steps;
    private final List<Note> notes;

    private EmoteTune(int bpm, int steps, List<Note> notes) {
        this.bpm = bpm;
        this.steps = steps;
        this.notes = Collections.unmodifiableList(notes);
    }

    public static EmoteTune named(String name) {
        if (name == null) {
            return null;
        }
        String key = name.trim().toLowerCase(Locale.ROOT);
        if (key.startsWith(TUNE_PREFIX)) {
            key = key.substring(TUNE_PREFIX.length());
        }
        return LIBRARY.get(key);
    }

    public static EmoteTune forEmote(String itemId) {
        if (itemId == null) {
            return null;
        }
        String tune = BY_EMOTE.get(itemId.trim().toUpperCase(Locale.ROOT));
        return tune == null ? null : LIBRARY.get(tune);
    }

    public static EmoteTune parse(String text) {
        int bpm;
        if (text == null) {
            return null;
        }
        String[] tokens = text.trim().split("\\s+");
        if (tokens.length < 2) {
            return null;
        }
        try {
            bpm = Integer.parseInt(tokens[0]);
        }
        catch (NumberFormatException broken) {
            return null;
        }
        if (bpm < 40 || bpm > 240) {
            return null;
        }
        ArrayList<Note> notes = new ArrayList<Note>();
        int steps = Math.min(256, tokens.length - 1);
        for (int step = 0; step < steps; ++step) {
            String token = tokens[step + 1];
            if (token.equals(".")) continue;
            for (String part : token.split("\\+")) {
                Note note = EmoteTune.note(step, part);
                if (note == null) continue;
                notes.add(note);
            }
        }
        return notes.isEmpty() ? null : new EmoteTune(bpm, steps, notes);
    }

    static Note note(int step, String part) {
        if (part.isEmpty()) {
            return null;
        }
        char instrument = Character.toLowerCase(part.charAt(0));
        if (NoteSounds.event(instrument) == null) {
            return null;
        }
        int semitone = 12;
        if (part.length() > 1) {
            try {
                semitone = Integer.parseInt(part.substring(1));
            }
            catch (NumberFormatException broken) {
                return null;
            }
        }
        if (semitone < 0 || semitone > 24) {
            return null;
        }
        return new Note(step, instrument, semitone);
    }

    public int bpm() {
        return this.bpm;
    }

    public int steps() {
        return this.steps;
    }

    public List<Note> notes() {
        return this.notes;
    }

    public float stepSeconds() {
        return 30.0f / (float)this.bpm;
    }

    public float lengthSeconds() {
        return (float)this.steps * this.stepSeconds();
    }

    public int stepAt(float seconds) {
        return seconds < 0.0f ? -1 : (int)Math.floor(seconds / this.stepSeconds());
    }

    static {
        LIBRARY.put("dance", EmoteTune.parse("128 h12+b0 . h16 t h19+b7 . h16 t h12+b5 . h14 t h16+b7 s h19 t h21+b9 . h19 t h16+b7 . h14 t h12+b5 . h16 t h14+b7 s . t"));
        LIBRARY.put("waltz", EmoteTune.parse("96 b0 h12 h16 b7 h19 h16 b5 h17 h21 b7 h19 h14 b0 h12 h16 b7 h19 h24 b5 h21 h17 b7 h19 h14 b0 h16 h12 b0 . ."));
        LIBRARY.put("fanfare", EmoteTune.parse("140 p12 p12 p12 p16 . p19 . . p16 p19+h12 . . p24+h19 . . ."));
        LIBRARY.put("party", EmoteTune.parse("118 b0+s h12 t h15 b3+s h17 t h15 b5+s h19 t h17 b3+s h15 t h12"));
        BY_EMOTE.put("DUO_DANCE", "dance");
        BY_EMOTE.put("DUO_WALTZ", "waltz");
        BY_EMOTE.put("DUO_TWIRL", "waltz");
        BY_EMOTE.put("DUO_HIGH_FIVE", "fanfare");
        BY_EMOTE.put("DUO_BOW", "fanfare");
        BY_EMOTE.put("DUO_FIST_BUMP", "fanfare");
    }

    public static final class Note {
        public final int step;
        public final char instrument;
        public final int semitone;

        Note(int step, char instrument, int semitone) {
            this.step = step;
            this.instrument = instrument;
            this.semitone = semitone;
        }
    }
}

