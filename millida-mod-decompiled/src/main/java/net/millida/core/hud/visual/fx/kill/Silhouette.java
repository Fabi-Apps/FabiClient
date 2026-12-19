package net.millida.core.hud.visual.fx.kill;

import java.util.Random;
import net.millida.core.hud.visual.fx.FxColor;
import net.millida.core.hud.visual.fx.FxLook;
import net.millida.core.hud.visual.fx.FxPool;

final class Silhouette extends KillScene {
   static final String[] FIGURE = new String[]{
      "..####..",
      "..####..",
      "..####..",
      "..####..",
      "########",
      "########",
      "########",
      "########",
      "########",
      "########",
      "..####..",
      "..####..",
      "..####..",
      "..####..",
      "..####..",
      "..####.."
   };
   static final int HOLD_MS = 650;
   static final int OUTLINE_SHIMMER_MS = 90;
   static final float FILL_ALPHA = 0.3F;
   static final float SPLASH_SPEED = 2.6F;

   static boolean filled(int row, int column) {
      return row >= 0 && row < FIGURE.length && column >= 0 && column < FIGURE[row].length() && FIGURE[row].charAt(column) == '#';
   }

   static boolean edge(int row, int column) {
      return filled(row, column) && (!filled(row - 1, column) || !filled(row + 1, column) || !filled(row, column - 1) || !filled(row, column + 1));
   }

   @Override
   public void play(FxPool pool, int limit, FxLook look, KillSpot spot, Random random) {
      int rows = FIGURE.length;
      int columns = FIGURE[0].length();
      float cell = spot.height / rows;
      long burst = spot.now + 650L;
      double centreY = spot.middle();

      for (int row = 0; row < rows; row++) {
         float up = (rows - row - 0.5F) / rows;

         for (int column = 0; column < columns; column++) {
            if (filled(row, column)) {
               float side = (column + 0.5F - columns * 0.5F) * cell;
               double px = spot.x + spot.sideX * side;
               double pz = spot.z + spot.sideZ * side;
               double py = spot.y + spot.height * up;
               int color = look.pick(up, spot.now);
               boolean rim = edge(row, column);
               this.spec
                  .reset(0, 6, spot.now, 650 + random.nextInt(90))
                  .at(px, py, pz)
                  .velocity(0.0F, 0.0F, 0.0F)
                  .size(cell * 0.92F, cell * 0.92F)
                  .colors(rim ? FxColor.hot(color, 0.35F) : color, color);
               this.spec.alpha = rim ? 1.0F : 0.3F;
               this.spec.glow = rim ? look.glow * 0.6F : 0.0F;
               this.spec.fadeFrom = 0.85F;
               pool.spawn(this.spec, limit);
               float outY = (float)(py - centreY);
               float length = (float)Math.sqrt(side * side + outY * outY) + 0.05F;
               float speed = 2.6F * (0.6F + 0.8F * random.nextFloat()) * spot.grow;
               this.spec
                  .reset(0, 6, burst + random.nextInt(60), 700 + random.nextInt(450))
                  .at(px, py, pz)
                  .velocity(
                     spot.sideX * side / length * speed + spot.towardX * spread(random) * 0.8F,
                     outY / length * speed + 1.2F * random.nextFloat(),
                     spot.sideZ * side / length * speed + spot.towardZ * spread(random) * 0.8F
                  )
                  .size(cell * (rim ? 0.8F : 0.6F) * spot.grow, cell * 0.15F)
                  .colors(FxColor.hot(color, 0.3F * random.nextFloat()), color);
               this.spec.gravity = 7.0F;
               this.spec.drag = 0.7F;
               this.spec.spin = spread(random) * 4.0F;
               this.spec.glow = look.glow * 0.3F;
               this.spec.fadeFrom = 0.5F;
               pool.spawn(this.spec, limit);
            }
         }
      }

      this.flash(pool, limit, look.pick(0.5F, burst), spot.x, centreY, spot.z, 1.3F * spot.grow, burst);
      this.shock(pool, limit, look, spot.x, spot.y + 0.02, spot.z, 2.2F * spot.grow, burst);
   }
}
