package net.millida.core.hud.visual.impact;

public final class ImpactFrames {
   public static final int CRIT = 0;
   public static final int SHIELD = 1;
   public static final int POP = 2;
   public static final int KILL = 3;
   public static final String FLASH = "flash";
   public static final String NEGATIVE = "negative";
   public static final String LINES = "lines";
   public static final int MIN_MS = 80;
   public static final int MAX_MS = 250;
   public static final long MIN_GAP_MS = 400L;
   static final float BRIGHT = 0.35F;
   static final float DARK = 0.7F;
   static final float DARK_SHARE = 0.85F;
   static final int PUNCH_MS = 160;
   private static final ImpactFrames CLIENT = new ImpactFrames();
   private final HitStop punch = new HitStop();
   private long startedAt = Long.MIN_VALUE;
   private long duration = 140L;
   private float strength = 1.0F;
   private int kind = -1;

   public static ImpactFrames client() {
      return CLIENT;
   }

   public synchronized boolean trigger(int what, long now, int durationMs, float strength, float punch) {
      if (this.startedAt != Long.MIN_VALUE && now >= this.startedAt && now - this.startedAt < 400L) {
         return false;
      } else {
         this.startedAt = now;
         this.duration = Math.max(80, Math.min(250, durationMs));
         this.strength = clamp(strength);
         this.kind = what;
         if (punch > 0.0F) {
            this.punch.trigger(now, 160, punch, 0.0F);
         }

         return true;
      }
   }

   public synchronized int kind(long now) {
      return this.progress(now) < 0.0F ? -1 : this.kind;
   }

   public synchronized float progress(long now) {
      return this.startedAt != Long.MIN_VALUE && now >= this.startedAt && now - this.startedAt < this.duration
         ? (float)(now - this.startedAt) / (float)this.duration
         : -1.0F;
   }

   public synchronized float bright(long now, String look) {
      float t = this.progress(now);
      if (t < 0.0F) {
         return 0.0F;
      } else if (t < 0.35F) {
         return this.strength;
      } else if ("negative".equals(look) && t < 0.7F) {
         return 0.0F;
      } else {
         float from = "negative".equals(look) ? 0.7F : 0.35F;
         float left = 1.0F - (t - from) / (1.0F - from);
         return this.strength * left * left;
      }
   }

   public synchronized float dark(long now, String look) {
      float t = this.progress(now);
      return !(t < 0.35F) && !(t >= 0.7F) && "negative".equals(look) ? this.strength * 0.85F : 0.0F;
   }

   public synchronized float lines(long now, String look) {
      float t = this.progress(now);
      return !(t < 0.0F) && "lines".equals(look) ? this.strength * (1.0F - t) : 0.0F;
   }

   public HitStop punch() {
      return this.punch;
   }

   public synchronized void reset() {
      this.startedAt = Long.MIN_VALUE;
      this.kind = -1;
      this.punch.reset();
   }

   private static float clamp(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }
}
