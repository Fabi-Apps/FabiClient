package net.millida.core.social;

import net.millida.core.hud.visual.scan.WorldProbe;

public final class Sight {
   public static final int MAX_BLOCKS = 96;

   private Sight() {
   }

   public static boolean blocks(int kind) {
      return kind == 1 || kind == 7 || kind == 5 || kind == 4;
   }

   public static boolean clear(WorldProbe probe, double fromX, double fromY, double fromZ, double toX, double toY, double toZ) {
      if (probe == null) {
         return false;
      } else {
         int x = floor(fromX);
         int y = floor(fromY);
         int z = floor(fromZ);
         int endX = floor(toX);
         int endY = floor(toY);
         int endZ = floor(toZ);
         double dx = toX - fromX;
         double dy = toY - fromY;
         double dz = toZ - fromZ;
         int stepX = dx > 0.0 ? 1 : -1;
         int stepY = dy > 0.0 ? 1 : -1;
         int stepZ = dz > 0.0 ? 1 : -1;
         double deltaX = dx == 0.0 ? Double.MAX_VALUE : Math.abs(1.0 / dx);
         double deltaY = dy == 0.0 ? Double.MAX_VALUE : Math.abs(1.0 / dy);
         double deltaZ = dz == 0.0 ? Double.MAX_VALUE : Math.abs(1.0 / dz);
         double nextX = dx == 0.0 ? Double.MAX_VALUE : deltaX * (dx > 0.0 ? x + 1 - fromX : fromX - x);
         double nextY = dy == 0.0 ? Double.MAX_VALUE : deltaY * (dy > 0.0 ? y + 1 - fromY : fromY - y);
         double nextZ = dz == 0.0 ? Double.MAX_VALUE : deltaZ * (dz > 0.0 ? z + 1 - fromZ : fromZ - z);

         for (int visited = 0; visited < 96; visited++) {
            if (nextX <= nextY && nextX <= nextZ) {
               if (nextX > 1.0) {
                  return true;
               }

               x += stepX;
               nextX += deltaX;
            } else if (nextY <= nextZ) {
               if (nextY > 1.0) {
                  return true;
               }

               y += stepY;
               nextY += deltaY;
            } else {
               if (nextZ > 1.0) {
                  return true;
               }

               z += stepZ;
               nextZ += deltaZ;
            }

            if (x == endX && y == endY && z == endZ) {
               return true;
            }

            int kind;
            try {
               kind = probe.kind(x, y, z);
            } catch (RuntimeException var43) {
               return false;
            }

            if (blocks(kind)) {
               return false;
            }
         }

         return false;
      }
   }

   static int floor(double value) {
      return (int)Math.floor(value);
   }
}
