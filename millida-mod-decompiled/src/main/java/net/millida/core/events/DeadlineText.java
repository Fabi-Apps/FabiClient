package net.millida.core.events;

final class DeadlineText implements CharSequence {
   private final CharSequence text;
   private final long deadline;
   private int reads;

   DeadlineText(CharSequence text, long budgetNanos) {
      this.text = text;
      this.deadline = System.nanoTime() + budgetNanos;
   }

   @Override
   public int length() {
      return this.text.length();
   }

   @Override
   public char charAt(int index) {
      if ((++this.reads & 0xFF) == 0 && System.nanoTime() > this.deadline) {
         throw new DeadlineText.Timeout();
      } else {
         return this.text.charAt(index);
      }
   }

   @Override
   public CharSequence subSequence(int start, int end) {
      return new DeadlineText(this.text.subSequence(start, end), Math.max(1L, this.deadline - System.nanoTime()));
   }

   @Override
   public String toString() {
      return this.text.toString();
   }

   static final class Timeout extends RuntimeException {
      Timeout() {
         super("pattern took too long", null, false, false);
      }
   }
}
