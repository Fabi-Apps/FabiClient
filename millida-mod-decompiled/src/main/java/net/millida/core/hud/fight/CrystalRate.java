package net.millida.core.hud.fight;

import java.util.Arrays;

public final class CrystalRate {
   public static final double SCAN = 32.0;
   public static final double MAX_RADIUS = 16.0;
   public static final long MIN_WINDOW_MS = 1000L;
   public static final long MAX_WINDOW_MS = 5000L;
   static final int MAX_TRACKED = 256;
   static final int MAX_EVENTS = 512;
   static final double KEEP_MOVING = 8.0;
   private static final CrystalRate CLIENT = new CrystalRate();
   private int[] ids = new int[256];
   private double[] distances = new double[256];
   private int size;
   private int[] nextIds = new int[256];
   private double[] nextDistances = new double[256];
   private int nextSize;
   private final long[] placedAt = new long[512];
   private final long[] brokenAt = new long[512];
   private int placedHead;
   private int placedCount;
   private int brokenHead;
   private int brokenCount;
   private boolean primed;
   private double radius = 8.0;
   private double lastX = Double.NaN;
   private double lastY = Double.NaN;
   private double lastZ = Double.NaN;

   public static CrystalRate client() {
      return CLIENT;
   }

   public synchronized void radius(double blocks) {
      this.radius = Math.max(1.0, Math.min(16.0, blocks));
   }

   public synchronized void begin(double x, double y, double z) {
      this.nextSize = 0;
      double dx = x - this.lastX;
      double dy = y - this.lastY;
      double dz = z - this.lastZ;
      if (!Double.isNaN(this.lastX) && dx * dx + dy * dy + dz * dz > 64.0) {
         this.primed = false;
      }

      this.lastX = x;
      this.lastY = y;
      this.lastZ = z;
   }

   public synchronized void seen(int id, double distance) {
      if (this.nextSize < 256 && distance <= 32.0) {
         this.nextIds[this.nextSize] = id;
         this.nextDistances[this.nextSize] = distance;
         this.nextSize++;
      }
   }

   public synchronized void end(long now) {
      if (this.primed) {
         for (int i = 0; i < this.nextSize; i++) {
            if (this.nextDistances[i] <= this.radius && indexOf(this.ids, this.size, this.nextIds[i]) < 0) {
               this.placed(now);
            }
         }

         for (int ix = 0; ix < this.size; ix++) {
            if (this.distances[ix] <= this.radius && indexOf(this.nextIds, this.nextSize, this.ids[ix]) < 0) {
               this.broken(now);
            }
         }
      }

      int[] swapIds = this.ids;
      this.ids = this.nextIds;
      this.nextIds = swapIds;
      double[] swapDistances = this.distances;
      this.distances = this.nextDistances;
      this.nextDistances = swapDistances;
      this.size = this.nextSize;
      this.nextSize = 0;
      this.primed = true;
   }

   public synchronized float placedPerSecond(long now, long windowMillis) {
      return rate(this.placedAt, this.placedHead, this.placedCount, now, windowMillis);
   }

   public synchronized float brokenPerSecond(long now, long windowMillis) {
      return rate(this.brokenAt, this.brokenHead, this.brokenCount, now, windowMillis);
   }

   public synchronized void reset() {
      this.size = 0;
      this.nextSize = 0;
      this.primed = false;
      this.placedCount = 0;
      this.brokenCount = 0;
      this.placedHead = 0;
      this.brokenHead = 0;
      this.lastX = Double.NaN;
      this.lastY = Double.NaN;
      this.lastZ = Double.NaN;
      Arrays.fill(this.placedAt, 0L);
      Arrays.fill(this.brokenAt, 0L);
   }

   private void placed(long now) {
      this.placedAt[this.placedHead] = now;
      this.placedHead = (this.placedHead + 1) % 512;
      this.placedCount = Math.min(512, this.placedCount + 1);
   }

   private void broken(long now) {
      this.brokenAt[this.brokenHead] = now;
      this.brokenHead = (this.brokenHead + 1) % 512;
      this.brokenCount = Math.min(512, this.brokenCount + 1);
   }

   private static float rate(long[] at, int head, int count, long now, long windowMillis) {
      long window = Math.max(1000L, Math.min(5000L, windowMillis));
      int inside = 0;

      for (int i = 0; i < count; i++) {
         long when = at[(head - 1 - i + 512) % 512];
         if (now - when >= window || when > now) {
            break;
         }

         inside++;
      }

      return inside * 1000.0F / (float)window;
   }

   private static int indexOf(int[] list, int length, int id) {
      for (int i = 0; i < length; i++) {
         if (list[i] == id) {
            return i;
         }
      }

      return -1;
   }
}
