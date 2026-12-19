package net.millida.core.hud.fight;

import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.visual.VisualFrame;

public final class JumpResetWatch {
   public static final int KEEP = 20;
   private static final JumpResetWatch CLIENT = new JumpResetWatch();
   private final JumpResetJudge judge = new JumpResetJudge();
   private final JumpResetJudge.Result[] recent = new JumpResetJudge.Result[20];
   private int count;
   private int next;
   private int streak;
   private int best;
   private long lastAt = Long.MIN_VALUE;
   private static final boolean TRACE = Boolean.getBoolean("millida.debug.jumpreset");
   private boolean tracedJump;
   private int tracedHurt;
   private long traceTick;

   public static JumpResetWatch client() {
      return CLIENT;
   }

   public void observe(VisualFrame frame, int hurtTime, long now) {
      if (frame.inWorld && !frame.paused) {
         boolean attacker = CosmeticVisibility.get().attacker(now) != null;
         boolean grounded = JumpResetJudge.grounded(frame.onGround, frame.motionY);
         synchronized (this) {
            JumpResetJudge.Result result = this.judge.tick(grounded, frame.jumpKey, hurtTime, attacker);
            if (result != null) {
               this.record(result, now);
            }

            this.trace(grounded, frame.jumpKey, hurtTime, attacker, result, now);
         }
      } else {
         synchronized (this) {
            this.judge.reset();
         }
      }
   }

   private void trace(boolean grounded, boolean jump, int hurt, boolean attacker, JumpResetJudge.Result result, long now) {
      this.traceTick++;
      if (TRACE && (jump != this.tracedJump || hurt > this.tracedHurt || result != null)) {
         HudHooks.logger()
            .info(
               "jump reset t="
                  + this.traceTick
                  + " ms="
                  + now
                  + " jump="
                  + jump
                  + " hurt="
                  + hurt
                  + " ground="
                  + grounded
                  + " attacker="
                  + attacker
                  + (result == null ? "" : " -> kind=" + result.kind + " ticks=" + result.ticks)
            );
         this.tracedJump = jump;
         this.tracedHurt = hurt;
      } else {
         this.tracedJump = jump;
         this.tracedHurt = hurt;
      }
   }

   synchronized void record(JumpResetJudge.Result result, long now) {
      this.recent[this.next] = result;
      this.next = (this.next + 1) % 20;
      this.count = Math.min(20, this.count + 1);
      this.streak = result.perfect() ? this.streak + 1 : 0;
      this.best = Math.max(this.best, this.streak);
      this.lastAt = now;
   }

   public synchronized JumpResetJudge.Result last() {
      return this.count == 0 ? null : this.recent[(this.next - 1 + 20) % 20];
   }

   public synchronized JumpResetJudge.Result[] recent(int limit) {
      int n = Math.min(Math.max(0, limit), this.count);
      JumpResetJudge.Result[] out = new JumpResetJudge.Result[n];

      for (int i = 0; i < n; i++) {
         out[i] = this.recent[(this.next - n + i + 40) % 20];
      }

      return out;
   }

   public synchronized float accuracy() {
      if (this.count == 0) {
         return 0.0F;
      } else {
         int good = 0;

         for (int i = 0; i < this.count; i++) {
            if (this.recent[i].perfect()) {
               good++;
            }
         }

         return (float)good / this.count;
      }
   }

   public synchronized int hits() {
      return this.count;
   }

   public synchronized int streak() {
      return this.streak;
   }

   public synchronized int best() {
      return this.best;
   }

   public synchronized long lastAt() {
      return this.lastAt;
   }

   public synchronized void clear() {
      this.count = 0;
      this.next = 0;
      this.streak = 0;
      this.best = 0;
      this.lastAt = Long.MIN_VALUE;
      this.judge.reset();
   }
}
