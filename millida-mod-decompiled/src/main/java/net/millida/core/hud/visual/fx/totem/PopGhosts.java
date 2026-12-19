package net.millida.core.hud.visual.fx.totem;

import net.millida.core.hud.visual.fx.FxDebris;

public final class PopGhosts {
   public static final int SLOTS = 6;
   public static final int PARTS = 6;
   public static final int FLOATS = 1296;
   public static final int MIN_LIFE_MS = 400;
   public static final int MAX_LIFE_MS = 2000;
   static final float SKIN = 64.0F;
   static final float MODEL_PIXELS = 32.0F;
   static final float SPREAD = 0.7F;
   static final float RISE = 0.25F;
   static final float FADE_POWER = 1.6F;
   static final float[][] SIZE = new float[][]{
      {8.0F, 12.0F, 4.0F}, {8.0F, 8.0F, 8.0F}, {4.0F, 12.0F, 4.0F}, {4.0F, 12.0F, 4.0F}, {4.0F, 12.0F, 4.0F}, {4.0F, 12.0F, 4.0F}
   };
   static final float[][] CENTRE = new float[][]{
      {0.0F, 18.0F, 0.0F}, {0.0F, 28.0F, 0.0F}, {-6.0F, 18.0F, 0.0F}, {6.0F, 18.0F, 0.0F}, {-2.0F, 6.0F, 0.0F}, {2.0F, 6.0F, 0.0F}
   };
   static final int[][] UV = new int[][]{{16, 16}, {0, 0}, {40, 16}, {32, 48}, {0, 16}, {16, 48}};
   static final float[][] DRIFT = new float[][]{
      {0.0F, 0.15F, -0.6F}, {0.0F, 1.0F, 0.0F}, {-1.0F, 0.3F, 0.0F}, {1.0F, 0.3F, 0.0F}, {-0.6F, -0.3F, 0.0F}, {0.6F, -0.3F, 0.0F}
   };
   static final int[][] FACE = new int[][]{
      {-1, 1, 1, 1, 1, 1, 1, -1, 1, -1, -1, 1},
      {1, 1, -1, -1, 1, -1, -1, -1, -1, 1, -1, -1},
      {1, 1, 1, 1, 1, -1, 1, -1, -1, 1, -1, 1},
      {-1, 1, -1, -1, 1, 1, -1, -1, 1, -1, -1, -1},
      {-1, 1, -1, 1, 1, -1, 1, 1, 1, -1, 1, 1},
      {-1, -1, 1, 1, -1, 1, 1, -1, -1, -1, -1, -1}
   };
   static final int[] WINDING = new int[]{0, 3, 2, 1};
   static final float[][] FACE_NORMAL = new float[][]{
      {0.0F, 0.0F, 1.0F}, {0.0F, 0.0F, -1.0F}, {1.0F, 0.0F, 0.0F}, {-1.0F, 0.0F, 0.0F}, {0.0F, 1.0F, 0.0F}, {0.0F, -1.0F, 0.0F}
   };
   private static final PopGhosts CLIENT = new PopGhosts();
   private final boolean[] active = new boolean[6];
   private final boolean[] self = new boolean[6];
   private final boolean[] scatter = new boolean[6];
   private final double[] x = new double[6];
   private final double[] y = new double[6];
   private final double[] z = new double[6];
   private final float[] yaw = new float[6];
   private final float[] height = new float[6];
   private final int[] color = new int[6];
   private final float[] opacity = new float[6];
   private final long[] born = new long[6];
   private final int[] life = new int[6];
   private final Object[] skin = new Object[6];
   private final float[][] vertices = new float[6][1296];
   private final float[] rect = new float[4];

   public static PopGhosts client() {
      return CLIENT;
   }

   public synchronized int spawn(
      boolean own,
      double atX,
      double atY,
      double atZ,
      float bodyYaw,
      float bodyHeight,
      Object texture,
      int argb,
      float alpha,
      int lifeMs,
      boolean disperse,
      long now
   ) {
      if (texture == null) {
         return -1;
      } else {
         int slot = 0;

         for (int i = 0; i < 6; i++) {
            if (!this.live(i, now)) {
               slot = i;
               break;
            }

            if (this.born[i] < this.born[slot]) {
               slot = i;
            }
         }

         this.active[slot] = true;
         this.self[slot] = own;
         this.x[slot] = atX;
         this.y[slot] = atY;
         this.z[slot] = atZ;
         this.yaw[slot] = bodyYaw;
         this.height[slot] = bodyHeight > 0.0F ? bodyHeight : 1.8F;
         this.color[slot] = argb;
         this.opacity[slot] = Math.max(0.0F, Math.min(1.0F, alpha));
         this.born[slot] = now;
         this.life[slot] = Math.max(400, Math.min(2000, lifeMs));
         this.scatter[slot] = disperse;
         this.skin[slot] = texture;
         return slot;
      }
   }

   public synchronized boolean live(int slot, long now) {
      if (!this.active[slot]) {
         return false;
      } else if (now - this.born[slot] < this.life[slot] && now >= this.born[slot]) {
         return true;
      } else {
         this.active[slot] = false;
         this.skin[slot] = null;
         return false;
      }
   }

   public synchronized Object skin(int slot) {
      return this.skin[slot];
   }

   public synchronized float alpha(int slot, long now) {
      if (!this.live(slot, now)) {
         return 0.0F;
      } else {
         float t = (float)(now - this.born[slot]) / this.life[slot];
         return this.opacity[slot] * (float)Math.pow(1.0F - t, 1.6F);
      }
   }

   public synchronized int build(int slot, double cameraX, double cameraY, double cameraZ, long now, boolean firstPerson) {
      if (this.live(slot, now) && (!this.self[slot] || !firstPerson)) {
         float t = (float)(now - this.born[slot]) / this.life[slot];
         float alpha = this.alpha(slot, now);
         if (alpha <= 0.004F) {
            return 0;
         } else {
            float eased = 1.0F - (1.0F - t) * (1.0F - t);
            float scale = this.height[slot] / 32.0F;
            float red = (this.color[slot] >> 16 & 0xFF) / 255.0F;
            float green = (this.color[slot] >> 8 & 0xFF) / 255.0F;
            float blue = (this.color[slot] & 0xFF) / 255.0F;
            double angle = Math.toRadians(-this.yaw[slot]);
            float cos = (float)Math.cos(angle);
            float sin = (float)Math.sin(angle);
            float rise = 0.25F * eased;
            float spread = this.scatter[slot] ? 0.7F * eased : 0.0F;
            float[] out = this.vertices[slot];
            int at = 0;

            for (int p = 0; p < 6; p++) {
               float hx = SIZE[p][0] * 0.5F * scale;
               float hy = SIZE[p][1] * 0.5F * scale;
               float hz = SIZE[p][2] * 0.5F * scale;
               float cx = CENTRE[p][0] * scale + DRIFT[p][0] * spread;
               float cy = CENTRE[p][1] * scale + DRIFT[p][1] * spread + rise;
               float cz = CENTRE[p][2] * scale + DRIFT[p][2] * spread;
               float ox = (float)(this.x[slot] - cameraX) + cx * cos + cz * sin;
               float oy = (float)(this.y[slot] - cameraY) + cy;
               float oz = (float)(this.z[slot] - cameraZ) - cx * sin + cz * cos;

               for (int face = 0; face < 6; face++) {
                  float[] n = FACE_NORMAL[face];
                  float nx = n[0] * cos + n[2] * sin;
                  float nz = -n[0] * sin + n[2] * cos;
                  float shade = FxDebris.shade(nx, n[1], nz);
                  float[] uv = this.rect(p, face);
                  int[] signs = FACE[face];

                  for (int k = 0; k < 4; k++) {
                     int v = WINDING[k];
                     float lx = signs[v * 3] * hx;
                     float ly = signs[v * 3 + 1] * hy;
                     float lz = signs[v * 3 + 2] * hz;
                     out[at] = ox + lx * cos + lz * sin;
                     out[at + 1] = oy + ly;
                     out[at + 2] = oz - lx * sin + lz * cos;
                     out[at + 3] = v != 0 && v != 3 ? uv[2] : uv[0];
                     out[at + 4] = v < 2 ? uv[1] : uv[3];
                     out[at + 5] = shade * red;
                     out[at + 6] = shade * green;
                     out[at + 7] = shade * blue;
                     out[at + 8] = alpha;
                     at += 9;
                  }
               }
            }

            return 6;
         }
      } else {
         return 0;
      }
   }

   public synchronized float[] vertices(int slot) {
      return this.vertices[slot];
   }

   public synchronized void drop(int slot) {
      this.active[slot] = false;
      this.skin[slot] = null;
   }

   public synchronized void reset() {
      for (int i = 0; i < 6; i++) {
         this.drop(i);
      }
   }

   private float[] rect(int part, int face) {
      float u = UV[part][0];
      float v = UV[part][1];
      float w = SIZE[part][0];
      float h = SIZE[part][1];
      float d = SIZE[part][2];
      float width = w;
      float tall = h;
      float u0;
      float v0;
      switch (face) {
         case 0:
            u0 = u + d;
            v0 = v + d;
            break;
         case 1:
            u0 = u + d + w + d;
            v0 = v + d;
            break;
         case 2:
            u0 = u + d + w;
            v0 = v + d;
            width = d;
            break;
         case 3:
            u0 = u;
            v0 = v + d;
            width = d;
            break;
         case 4:
            u0 = u + d;
            v0 = v;
            tall = d;
            break;
         default:
            u0 = u + d + w;
            v0 = v;
            tall = d;
      }

      this.rect[0] = u0 / 64.0F;
      this.rect[1] = v0 / 64.0F;
      this.rect[2] = (u0 + width) / 64.0F;
      this.rect[3] = (v0 + tall) / 64.0F;
      return this.rect;
   }
}
