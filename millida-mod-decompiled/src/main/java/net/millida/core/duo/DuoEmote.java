package net.millida.core.duo;

public final class DuoEmote {
   public final String code;
   public final String clipA;
   public final String clipB;
   public final double distance;
   public final float turnA;
   public final float turnB;
   public final boolean free;
   public final float spinB;
   public final float spinFrom;
   public final float spinTo;

   DuoEmote(String code, String clip, double distance, float turnA, float turnB, boolean free) {
      this(code, clip, distance, turnA, turnB, free, 0.0F, 0.0F, 0.0F);
   }

   DuoEmote(String code, String clip, double distance, float turnA, float turnB, boolean free, float spinB, float spinFrom, float spinTo) {
      this.code = code;
      this.clipA = "animation.duo." + clip + ".a";
      this.clipB = "animation.duo." + clip + ".b";
      this.distance = distance;
      this.turnA = turnA;
      this.turnB = turnB;
      this.free = free;
      this.spinB = spinB;
      this.spinFrom = spinFrom;
      this.spinTo = spinTo;
   }

   public float spinAt(DuoRole role, float seconds) {
      if (role == DuoRole.B && this.spinB != 0.0F && !(seconds <= this.spinFrom)) {
         float progress = Math.min(1.0F, (seconds - this.spinFrom) / (this.spinTo - this.spinFrom));
         return this.spinB * progress;
      } else {
         return 0.0F;
      }
   }

   public boolean spins(DuoRole role) {
      return role == DuoRole.B && this.spinB != 0.0F;
   }

   public String clip(DuoRole role) {
      return role == DuoRole.A ? this.clipA : this.clipB;
   }

   public float turn(DuoRole role) {
      return role == DuoRole.A ? this.turnA : this.turnB;
   }
}
