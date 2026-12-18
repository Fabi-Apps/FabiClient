package net.millida.core.chat;

/*
 * Editor de texto mínimo (single-line / multi-line) usado por OptionText y MilliView.
 * Sustituye a la clase perdida del paquete friends; API compatible con sus usos.
 */
public final class ChatDraft {
    private final StringBuilder buf = new StringBuilder();
    private final int max;
    private final boolean multiline;
    private int caret;
    private int anchor = -1;

    public ChatDraft(int max) {
        this.max = max;
        this.multiline = false;
    }

    public ChatDraft(int max, boolean multiline) {
        this.max = max;
        this.multiline = multiline;
    }

    public String text() {
        return this.buf.toString();
    }

    public String toString() {
        return this.buf.toString();
    }

    public int caret() {
        return this.caret;
    }

    public void clear() {
        this.buf.setLength(0);
        this.caret = 0;
        this.anchor = -1;
    }

    public boolean hasSelection() {
        return this.anchor >= 0 && this.anchor != this.caret;
    }

    public void selectAll() {
        if (this.buf.length() > 0) {
            this.anchor = 0;
            this.caret = this.buf.length();
        }
    }

    public String copied() {
        if (!this.hasSelection()) {
            return null;
        }
        int from = Math.min(this.anchor, this.caret);
        int to = Math.max(this.anchor, this.caret);
        return this.buf.substring(from, to);
    }

    private void killSelection() {
        if (this.hasSelection()) {
            int from = Math.min(this.anchor, this.caret);
            int to = Math.max(this.anchor, this.caret);
            this.buf.delete(from, to);
            this.caret = from;
            this.anchor = -1;
        }
    }

    public boolean type(char c) {
        this.killSelection();
        if (c == '\n' && !this.multiline) {
            return false;
        }
        if (this.buf.length() >= this.max) {
            return false;
        }
        this.buf.insert(this.caret, c);
        ++this.caret;
        this.anchor = -1;
        return true;
    }

    public boolean backspace() {
        if (this.hasSelection()) {
            this.killSelection();
            return true;
        }
        if (this.caret > 0) {
            this.buf.deleteCharAt(this.caret - 1);
            --this.caret;
            return true;
        }
        return false;
    }

    public boolean delete() {
        if (this.hasSelection()) {
            this.killSelection();
            return true;
        }
        if (this.caret < this.buf.length()) {
            this.buf.deleteCharAt(this.caret);
            return true;
        }
        return false;
    }

    public void left() {
        if (this.caret > 0) {
            --this.caret;
        }
        this.anchor = -1;
    }

    public void right() {
        if (this.caret < this.buf.length()) {
            ++this.caret;
        }
        this.anchor = -1;
    }

    public void lineHome() {
        this.caret = this.lineStart(this.caret);
        this.anchor = -1;
    }

    public void lineEnd() {
        this.caret = this.lineEndOf(this.caret);
        this.anchor = -1;
    }

    public void up() {
        if (!this.multiline) {
            this.lineHome();
            return;
        }
        int start = this.lineStart(this.caret);
        if (start == 0) {
            this.caret = 0;
            return;
        }
        int col = this.caret - start;
        int prevEnd = start - 1;
        int prevStart = this.lineStart(prevEnd);
        this.caret = Math.min(prevStart + col, prevEnd);
        this.anchor = -1;
    }

    public void down() {
        if (!this.multiline) {
            this.lineEnd();
            return;
        }
        int end = this.lineEndOf(this.caret);
        if (end >= this.buf.length()) {
            this.caret = this.buf.length();
            return;
        }
        int col = this.caret - this.lineStart(this.caret);
        int nextStart = end + 1;
        int nextEnd = this.lineEndOf(nextStart);
        this.caret = Math.min(nextStart + col, nextEnd);
        this.anchor = -1;
    }

    private int lineStart(int at) {
        int i = Math.max(0, Math.min(at, this.buf.length()));
        while (i > 0 && this.buf.charAt(i - 1) != '\n') {
            --i;
        }
        return i;
    }

    private int lineEndOf(int at) {
        int i = Math.max(0, Math.min(at, this.buf.length()));
        while (i < this.buf.length() && this.buf.charAt(i) != '\n') {
            ++i;
        }
        return i;
    }
}
