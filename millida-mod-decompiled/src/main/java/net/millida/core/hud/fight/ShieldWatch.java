package net.millida.core.hud.fight;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;

public final class ShieldWatch {
   public static final long DISABLE_MS = 5000L;
   static final long RAISE_GRACE_MS = 250L;
   static final long FORGET_MS = 10000L;
   public static final long EASE_MS = 180L;
   static final int MAX_TRACKED = 64;
   public static final int NONE = 0;
   public static final int RAISED = 1;
   public static final int DISABLED = 2;
   public static final int READY = -10566067;
   public static final int BROKEN = -41378;
   public static final int NO_TINT = -1;
   private static final ShieldWatch CLIENT = new ShieldWatch();
   private final Map<Integer, ShieldWatch.Shield> shields = new HashMap<>();
   private int self = Integer.MIN_VALUE;

   public static ShieldWatch client() {
      return CLIENT;
   }

   public synchronized void self(int id, boolean raised, float cooldown, long now) {
      if (id != this.self && this.self != Integer.MIN_VALUE) {
         this.shields.remove(this.self);
      }

      this.self = id;
      ShieldWatch.Shield shield = this.shield(id, now);
      shield.raised = raised;
      if (cooldown > 0.0F) {
         float total = Math.max(1.0F, (float)shield.disableMs);
         shield.brokenAt = now - (long)((1.0F - Math.min(1.0F, cooldown)) * total);
      } else if (shield.brokenAt != Long.MIN_VALUE && now - shield.brokenAt > 250L) {
         shield.brokenAt = Long.MIN_VALUE;
      }
   }

   public synchronized void observe(int id, boolean raised, long now) {
      if (id != this.self) {
         ShieldWatch.Shield shield = this.shield(id, now);
         shield.raised = raised;
         if (raised && shield.brokenAt != Long.MIN_VALUE && now - shield.brokenAt > 250L) {
            shield.brokenAt = Long.MIN_VALUE;
         }
      }
   }

   public synchronized void broken(int id, long now) {
      ShieldWatch.Shield shield = this.shield(id, now);
      shield.brokenAt = now;
      shield.raised = false;
   }

   public synchronized int state(int id, long now) {
      ShieldWatch.Shield shield = this.shields.get(id);
      if (shield == null) {
         return 0;
      } else if (down(shield, now)) {
         return 2;
      } else {
         return shield.raised ? 1 : 0;
      }
   }

   public synchronized float left(int id, long now) {
      ShieldWatch.Shield shield = this.shields.get(id);
      return shield != null && down(shield, now) ? 1.0F - (float)(now - shield.brokenAt) / (float)shield.disableMs : 0.0F;
   }

   public synchronized long remaining(int id, long now) {
      ShieldWatch.Shield shield = this.shields.get(id);
      return shield != null && down(shield, now) ? Math.max(0L, shield.disableMs - (now - shield.brokenAt)) : 0L;
   }

   public synchronized int tint(int id, long now, int ready, int broken, boolean smooth, float strength) {
      ShieldWatch.Shield shield = this.shields.get(id);
      if (shield == null) {
         return -1;
      } else {
         float targetStrength;
         int target;
         if (down(shield, now)) {
            float back = 1.0F - (float)(now - shield.brokenAt) / (float)shield.disableMs;
            target = smooth ? mix(ready, broken, back) : broken;
            targetStrength = strength;
         } else if (shield.raised) {
            target = ready;
            targetStrength = strength;
         } else {
            target = shield.strength > 0.0F ? rgb(shield) : ready;
            targetStrength = 0.0F;
         }

         float step = 1.0F;
         if (smooth && shield.easedAt != Long.MIN_VALUE) {
            step = Math.max(0.0F, Math.min(1.0F, (float)(now - shield.easedAt) / 180.0F));
         }

         shield.easedAt = now;
         shield.red = shield.red + ((target >> 16 & 0xFF) / 255.0F - shield.red) * step;
         shield.green = shield.green + ((target >> 8 & 0xFF) / 255.0F - shield.green) * step;
         shield.blue = shield.blue + ((target & 0xFF) / 255.0F - shield.blue) * step;
         shield.strength = shield.strength + (targetStrength - shield.strength) * step;
         if (shield.strength < 0.01F) {
            shield.strength = 0.0F;
            return -1;
         } else {
            float keep = 1.0F - shield.strength;
            int r = Math.round((keep + shield.red * shield.strength) * 255.0F);
            int g = Math.round((keep + shield.green * shield.strength) * 255.0F);
            int b = Math.round((keep + shield.blue * shield.strength) * 255.0F);
            return 0xFF000000 | clamp(r) << 16 | clamp(g) << 8 | clamp(b);
         }
      }
   }

   public synchronized boolean isSelf(int id) {
      return id == this.self && this.self != Integer.MIN_VALUE;
   }

   public synchronized int selfId() {
      return this.self;
   }

   public synchronized void forget(long now) {
      Iterator<Entry<Integer, ShieldWatch.Shield>> it = this.shields.entrySet().iterator();

      while (it.hasNext()) {
         Entry<Integer, ShieldWatch.Shield> entry = it.next();
         if (entry.getKey() != this.self && now - entry.getValue().seenAt > 10000L) {
            it.remove();
         }
      }
   }

   public synchronized void reset() {
      this.shields.clear();
      this.self = Integer.MIN_VALUE;
   }

   static int mix(int from, int to, float share) {
      float t = Math.max(0.0F, Math.min(1.0F, share));
      int r = Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
      int g = Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
      int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   private static int rgb(ShieldWatch.Shield shield) {
      return 0xFF000000
         | clamp(Math.round(shield.red * 255.0F)) << 16
         | clamp(Math.round(shield.green * 255.0F)) << 8
         | clamp(Math.round(shield.blue * 255.0F));
   }

   private static int clamp(int value) {
      return Math.max(0, Math.min(255, value));
   }

   private static boolean down(ShieldWatch.Shield shield, long now) {
      return shield.brokenAt != Long.MIN_VALUE && now >= shield.brokenAt && now - shield.brokenAt < shield.disableMs;
   }

   private ShieldWatch.Shield shield(int id, long now) {
      ShieldWatch.Shield shield = this.shields.get(id);
      if (shield == null) {
         if (this.shields.size() >= 64) {
            this.forget(now);
            if (this.shields.size() >= 64) {
               Integer oldest = null;
               long at = Long.MAX_VALUE;

               for (Entry<Integer, ShieldWatch.Shield> entry : this.shields.entrySet()) {
                  if (entry.getKey() != this.self && entry.getValue().seenAt < at) {
                     at = entry.getValue().seenAt;
                     oldest = entry.getKey();
                  }
               }

               if (oldest != null) {
                  this.shields.remove(oldest);
               }
            }
         }

         shield = new ShieldWatch.Shield();
         this.shields.put(id, shield);
      }

      shield.seenAt = now;
      return shield;
   }

   private static final class Shield {
      boolean raised;
      long brokenAt = Long.MIN_VALUE;
      long disableMs = 5000L;
      long seenAt;
      float red = 1.0F;
      float green = 1.0F;
      float blue = 1.0F;
      float strength;
      long easedAt = Long.MIN_VALUE;

      private Shield() {
      }
   }
}
