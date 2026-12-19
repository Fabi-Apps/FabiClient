package net.millida.core.hud.fight;

public final class JumpResetJudge {
   public static final int WINDOW = 6;
   public static final int SETTLE = 2;
   public static final double GROUND_MOTION = -0.0784;
   private static final double GROUND_TOLERANCE = 1.0E-4;
   public static final int PERFECT = 0;
   public static final int EARLY = 1;
   public static final int LATE = 2;
   public static final int MISSED = 3;
   public static final int HELD = 4;
   private long tick;
   private boolean prevJump;
   private boolean prevGrounded;
   private int prevHurt;
   private long lastPress = -4611686018427387904L;
   private long hitAt = -1L;
   private long pressBefore;
   private long pressAfter = -1L;
   private boolean groundedAtHit;
   private boolean heldAtHit;
   private boolean byPlayer;

   public static boolean grounded(boolean onGround, double motionY) {
      return onGround || Math.abs(motionY - -0.0784) < 1.0E-4;
   }

   public JumpResetJudge.Result tick(boolean grounded, boolean jumpKey, int hurtTime, boolean attackerKnown) {
      this.tick++;
      boolean press = jumpKey && !this.prevJump;
      if (press) {
         this.lastPress = this.tick;
      }

      if (this.hitAt < 0L && hurtTime > 0 && hurtTime > this.prevHurt) {
         this.hitAt = this.tick;
         this.pressBefore = this.lastPress;
         this.pressAfter = -1L;
         this.groundedAtHit = this.prevGrounded;
         this.heldAtHit = jumpKey && !press;
         this.byPlayer = false;
      }

      JumpResetJudge.Result result = null;
      if (this.hitAt >= 0L) {
         this.byPlayer |= attackerKnown;
         if (press && this.tick > this.hitAt && this.pressAfter < 0L) {
            this.pressAfter = this.tick;
         }

         result = this.settle();
      }

      this.prevJump = jumpKey;
      this.prevGrounded = grounded;
      this.prevHurt = hurtTime;
      return result;
   }

   private JumpResetJudge.Result settle() {
      long age = this.tick - this.hitAt;
      boolean pressedBefore = this.hitAt - this.pressBefore <= 6L;
      if (pressedBefore && age >= 2L) {
         int early = (int)(this.hitAt - this.pressBefore);
         return this.finish(early == 0 ? new JumpResetJudge.Result(0, 0) : new JumpResetJudge.Result(1, early));
      } else if (pressedBefore) {
         return null;
      } else if (this.pressAfter > 0L && age >= 2L) {
         return this.finish(new JumpResetJudge.Result(2, (int)(this.pressAfter - this.hitAt)));
      } else {
         return age > 6L ? this.finish(new JumpResetJudge.Result(this.heldAtHit ? 4 : 3, 0)) : null;
      }
   }

   private JumpResetJudge.Result finish(JumpResetJudge.Result result) {
      boolean counts = this.byPlayer && (this.groundedAtHit || result.kind == 1);
      this.hitAt = -1L;
      return counts ? result : null;
   }

   public void reset() {
      this.hitAt = -1L;
      this.prevJump = false;
      this.prevGrounded = false;
      this.prevHurt = 0;
      this.lastPress = -4611686018427387904L;
   }

   public static final class Result {
      public final int kind;
      public final int ticks;

      public Result(int kind, int ticks) {
         this.kind = kind;
         this.ticks = ticks;
      }

      public boolean perfect() {
         return this.kind == 0;
      }
   }
}
