/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import net.millida.core.friends.ChatDraft;
import net.millida.core.hud.EntryList;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleState;

final class OptionText {
    private static final int NO_ROW = -1;
    private String moduleId;
    private String optionId;
    private int row = -1;
    private int field = -1;
    private boolean lines;
    private ChatDraft draft;

    OptionText() {
    }

    boolean active() {
        return this.draft != null;
    }

    boolean on(String module, String option) {
        return this.draft != null && this.row == -1 && this.moduleId.equals(module) && this.optionId.equals(option);
    }

    boolean on(String module, String option, int entry, int entryField) {
        return this.draft != null && this.row == entry && this.field == entryField && this.moduleId.equals(module) && this.optionId.equals(option);
    }

    boolean multiline() {
        return this.draft != null && this.lines;
    }

    boolean allSelected() {
        return this.draft != null && this.draft.hasSelection();
    }

    String moduleId() {
        return this.moduleId;
    }

    void begin(ModuleState state, HudOption.Text option) {
        this.start(state, option.id, -1, -1, false, option.max, state.text(option.id));
    }

    void begin(ModuleState state, HudOption.Entries option, int entry, int entryField) {
        HudOption.Field shape = option.fields.get(entryField);
        this.start(state, option.id, entry, entryField, shape.multiline(), shape.max, state.entries(option.id).get(entry, entryField));
    }

    private void start(ModuleState state, String option, int entry, int entryField, boolean multiline, int max, String stored) {
        this.moduleId = state.module().id();
        this.optionId = option;
        this.row = entry;
        this.field = entryField;
        this.lines = multiline;
        this.draft = new ChatDraft(max, multiline);
        for (int i = 0; i < stored.length(); ++i) {
            this.draft.type(stored.charAt(i));
        }
    }

    boolean type(ModuleState state, char character) {
        if (this.draft == null || state == null) {
            return false;
        }
        if (this.draft.type(character)) {
            this.store(state);
        }
        return true;
    }

    boolean backspace(ModuleState state) {
        if (this.draft == null || state == null) {
            return false;
        }
        if (this.draft.backspace()) {
            this.store(state);
        }
        return true;
    }

    void paste(ModuleState state, String text) {
        if (this.draft == null || state == null || text == null) {
            return;
        }
        boolean changed = false;
        for (int i = 0; i < text.length(); ++i) {
            char character = text.charAt(i);
            if (character == '\t' || character == '\n' && !this.lines) {
                character = ' ';
            }
            changed |= this.draft.type(character);
        }
        if (changed) {
            this.store(state);
        }
    }

    boolean move(Move how) {
        if (this.draft == null || !this.lines) {
            return false;
        }
        switch (how.ordinal()) {
            case 0: {
                this.draft.left();
                break;
            }
            case 1: {
                this.draft.right();
                break;
            }
            case 2: {
                this.draft.up();
                break;
            }
            case 3: {
                this.draft.down();
                break;
            }
            case 4: {
                this.draft.lineHome();
                break;
            }
            default: {
                this.draft.lineEnd();
            }
        }
        return true;
    }

    boolean delete(ModuleState state) {
        if (this.draft == null || state == null || !this.lines) {
            return false;
        }
        if (this.draft.delete()) {
            this.store(state);
        }
        return true;
    }

    int caret() {
        return this.draft == null ? -1 : this.draft.caret();
    }

    void selectAll() {
        if (this.draft != null) {
            this.draft.selectAll();
        }
    }

    String copied() {
        return this.draft == null ? null : this.draft.copied();
    }

    private void store(ModuleState state) {
        if (this.row == -1) {
            state.set(this.optionId, this.draft.text());
            return;
        }
        EntryList list = state.entries(this.optionId);
        state.set(this.optionId, list.with(this.row, this.field, this.draft.text()));
    }

    void end() {
        this.moduleId = null;
        this.optionId = null;
        this.row = -1;
        this.field = -1;
        this.lines = false;
        this.draft = null;
    }

    static String tail(String text, float room, Measure measure) {
        int from = 0;
        while (from < text.length() && measure.width(text.substring(from)) > room) {
            from = text.offsetByCodePoints(from, 1);
        }
        return text.substring(from);
    }

    static enum Move {
        LEFT,
        RIGHT,
        UP,
        DOWN,
        HOME,
        END;

    }

    static interface Measure {
        public float width(String var1);
    }
}

