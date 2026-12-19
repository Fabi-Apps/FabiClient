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
      boolean lineBreak = this.lines && character == '\n';
      if (lineBreak || character >= ' ' && character != 127 && (character < 128 || character >= 160)) {
         int start = this.selectionStart();
         int end = this.selectionEnd();
         if (this.text.length() - (end - start) >= this.max && !Character.isLowSurrogate(character)) {
            return false;
         } else {
            this.text = this.text.substring(0, start) + character + this.text.substring(end);
            this.caret = start + 1;
            this.anchor = this.caret;
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean backspace() {
      if (this.hasSelection()) {
         return this.cut();
      } else if (this.caret == 0) {
         return false;
      } else {
         int from = this.text.offsetByCodePoints(this.caret, -1);
         this.text = this.text.substring(0, from) + this.text.substring(this.caret);
         this.caret = from;
         this.anchor = this.caret;
         return true;
      }
   }

   public boolean delete() {
      if (this.hasSelection()) {
         return this.cut();
      } else if (this.caret >= this.text.length()) {
         return false;
      } else {
         int to = this.text.offsetByCodePoints(this.caret, 1);
         this.text = this.text.substring(0, this.caret) + this.text.substring(to);
         return true;
      }
   }

   public void left() {
      this.caret = this.hasSelection() ? this.selectionStart() : (this.caret == 0 ? 0 : this.text.offsetByCodePoints(this.caret, -1));
      this.anchor = this.caret;
   }

   public void right() {
      this.caret = this.hasSelection()
         ? this.selectionEnd()
         : (this.caret >= this.text.length() ? this.text.length() : this.text.offsetByCodePoints(this.caret, 1));
      this.anchor = this.caret;
   }

   public void home() {
      this.caret = 0;
      this.anchor = 0;
   }

   public void end() {
      this.caret = this.text.length();
      this.anchor = this.caret;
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
      this.caret = this.lineStart(this.caret);
      this.anchor = this.caret;
   }

   public void lineEnd() {
      int end = this.text.indexOf(10, this.caret);
      this.caret = end < 0 ? this.text.length() : end;
      this.anchor = this.caret;
   }

   private int lineStart(int position) {
      return this.text.lastIndexOf(10, position - 1) + 1;
   }

   public void selectAll() {
      this.anchor = 0;
      this.caret = this.text.length();
   }

   public void caretAt(int index) {
      this.caret = this.boundary(Math.max(0, Math.min(index, this.text.length())));
      this.anchor = this.caret;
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
      return index > 0
            && index < this.text.length()
            && Character.isLowSurrogate(this.text.charAt(index))
            && Character.isHighSurrogate(this.text.charAt(index - 1))
         ? index - 1
         : index;
   }
}
