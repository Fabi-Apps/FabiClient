/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.friends;

public final class ChatDraft {
    private final int max;
    private final boolean lines;
    private String text = "";
    private int caret;
    private int anchor;

    public ChatDraft(int max) {
        this(max, false);
    }

    public ChatDraft(int max, boolean lines) {
        this.max = max;
        this.lines = lines;
    }

    public String text() {
        return this.text;
    }

    public int caret() {
        return this.caret;
    }

    public int selectionStart() {
        return Math.min(this.caret, this.anchor);
    }

    public int selectionEnd() {
        return Math.max(this.caret, this.anchor);
    }

    public boolean hasSelection() {
        return this.caret != this.anchor;
    }

    public String copied() {
        return this.hasSelection() ? this.text.substring(this.selectionStart(), this.selectionEnd()) : this.text;
    }

    public boolean isBlank() {
        return this.text.trim().isEmpty();
    }

    public boolean type(char character) {
        boolean lineBreak;
        boolean bl = lineBreak = this.lines && character == '\n';
        if (!lineBreak && (character < ' ' || character == '\u007f' || character >= '\u0080' && character < '\u00a0')) {
            return false;
        }
        int start = this.selectionStart();
        int end = this.selectionEnd();
        if (this.text.length() - (end - start) >= this.max && !Character.isLowSurrogate(character)) {
            return false;
        }
        this.text = this.text.substring(0, start) + character + this.text.substring(end);
        this.anchor = this.caret = start + 1;
        return true;
    }

    public boolean backspace() {
        if (this.hasSelection()) {
            return this.cut();
        }
        if (this.caret == 0) {
            return false;
        }
        int from = this.text.offsetByCodePoints(this.caret, -1);
        this.text = this.text.substring(0, from) + this.text.substring(this.caret);
        this.anchor = this.caret = from;
        return true;
    }

    public boolean delete() {
        if (this.hasSelection()) {
            return this.cut();
        }
        if (this.caret >= this.text.length()) {
            return false;
        }
        int to = this.text.offsetByCodePoints(this.caret, 1);
        this.text = this.text.substring(0, this.caret) + this.text.substring(to);
        return true;
    }

    public void left() {
        this.anchor = this.caret = this.hasSelection() ? this.selectionStart() : (this.caret == 0 ? 0 : this.text.offsetByCodePoints(this.caret, -1));
    }

    public void right() {
        this.anchor = this.caret = this.hasSelection() ? this.selectionEnd() : (this.caret >= this.text.length() ? this.text.length() : this.text.offsetByCodePoints(this.caret, 1));
    }

    public void home() {
        this.caret = 0;
        this.anchor = 0;
    }

    public void end() {
        this.anchor = this.caret = this.text.length();
    }

    public void up() {
        int start = this.lineStart(this.caret);
        if (start == 0) {
            this.caret = 0;
        } else {
            int above = this.lineStart(start - 1);
            this.caret = this.boundary(above + Math.min(this.caret - start, start - 1 - above));
        }
        this.anchor = this.caret;
    }

    public void down() {
        int lineEnd = this.text.indexOf(10, this.caret);
        if (lineEnd < 0) {
            this.caret = this.text.length();
        } else {
            int below = lineEnd + 1;
            int belowEnd = this.text.indexOf(10, below);
            int length = (belowEnd < 0 ? this.text.length() : belowEnd) - below;
            this.caret = this.boundary(below + Math.min(this.caret - this.lineStart(this.caret), length));
        }
        this.anchor = this.caret;
    }

    public void lineHome() {
        this.anchor = this.caret = this.lineStart(this.caret);
    }

    public void lineEnd() {
        int end = this.text.indexOf(10, this.caret);
        this.anchor = this.caret = end < 0 ? this.text.length() : end;
    }

    private int lineStart(int position) {
        return this.text.lastIndexOf(10, position - 1) + 1;
    }

    public void selectAll() {
        this.anchor = 0;
        this.caret = this.text.length();
    }

    public void caretAt(int index) {
        this.anchor = this.caret = this.boundary(Math.max(0, Math.min(index, this.text.length())));
    }

    public String take() {
        String out = this.text.trim();
        this.clear();
        return out;
    }

    public void clear() {
        this.text = "";
        this.caret = 0;
        this.anchor = 0;
    }

    private boolean cut() {
        int start = this.selectionStart();
        this.text = this.text.substring(0, start) + this.text.substring(this.selectionEnd());
        this.caret = start;
        this.anchor = start;
        return true;
    }

    private int boundary(int index) {
        if (index > 0 && index < this.text.length() && Character.isLowSurrogate(this.text.charAt(index)) && Character.isHighSurrogate(this.text.charAt(index - 1))) {
            return index - 1;
        }
        return index;
    }
}

