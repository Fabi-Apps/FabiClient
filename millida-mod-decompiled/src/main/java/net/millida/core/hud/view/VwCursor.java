package net.millida.core.hud.view;

import java.util.Collections;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.visuals.Assembly;
import net.millida.core.hud.visuals.AssemblyStep;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class VwCursor {
   static final String[] ARROW = new String[]{
      "+           ",
      "++          ",
      "+#+         ",
      "+##+        ",
      "+###+       ",
      "+####+      ",
      "+#####+     ",
      "+######+    ",
      "+#######+   ",
      "+########+  ",
      "+#####+++++ ",
      "+##+##+     ",
      "+#+ +##+    ",
      "++  +##+    ",
      "+    +##+   ",
      "     +##+   ",
      "      ++    "
   };
   private final VisualsWindow w;
   private final VwKit kit;
   private List<Object[]> places = Collections.emptyList();
   private boolean shown;
   private float x;
   private float y;
   private float fromX;
   private float fromY;
   private float toX;
   private float toY;
   private float bend;
   private long flyAt;
   private long flyMs;
   private String target;
   private boolean pressed;
   private long pressAt;

   VwCursor(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   void places(List<Object[]> named) {
      this.places = named;
   }

   boolean active() {
      return this.w.milliBuilds() && this.w.assembly.phase() == Assembly.Phase.BUILDING;
   }

   void render(int width, int height) {
      if (!this.active()) {
         this.shown = false;
         this.target = null;
      } else {
         List<AssemblyStep> steps = this.w.assembly.steps();
         int at = Math.min(steps.size() - 1, this.w.assembly.written());
         String module = steps.isEmpty() ? null : steps.get(Math.max(0, at)).module;
         HudModule next = module == null ? null : this.w.hud.registry().get(module);
         String want = null;
         VisualsWindow.Section section = next == null ? null : VisualsWindow.Section.of(next);
         if (section == null || this.w.section == section && this.w.view == VisualsWindow.View.MODULES) {
            if (module != null) {
               want = "vw:tile:" + module;
            }
         } else {
            want = "vw:nav:" + section.name().toLowerCase(Locale.ROOT);
         }

         long now = this.kit.now;
         if (want != null && !want.equals(this.target)) {
            float[] place = this.centre(want);
            if (place != null) {
               if (!this.shown) {
                  this.x = place[0] - this.kit.u(80.0F);
                  this.y = place[1] + this.kit.u(60.0F);
                  this.shown = true;
               }

               this.fromX = this.x;
               this.fromY = this.y;
               this.toX = place[0];
               this.toY = place[1];
               float distance = (float)Math.hypot(this.toX - this.fromX, this.toY - this.fromY) / Math.max(0.01F, this.kit.k());
               this.flyMs = (long)Math.max(120.0F, Math.min(180.0F, distance / 3.4F));
               this.bend = Math.min(this.kit.u(40.0F), (float)Math.hypot(this.toX - this.fromX, this.toY - this.fromY) * 0.14F)
                  * (want.hashCode() % 2 == 0 ? 1.0F : -1.0F);
               this.flyAt = now;
               this.target = want;
               this.pressed = false;
            }
         }

         if (this.shown) {
            float t = Math.min(1.0F, (float)(now - this.flyAt) / (float)Math.max(1L, this.flyMs));
            float k = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
            float dx = this.toX - this.fromX;
            float dy = this.toY - this.fromY;
            float len = (float)Math.max(1.0, Math.hypot(dx, dy));
            float c1x = this.fromX + dx * 0.3F - dy / len * this.bend;
            float c1y = this.fromY + dy * 0.3F + dx / len * this.bend;
            float c2x = this.toX - dx * 0.12F;
            float c2y = this.toY - dy * 0.12F;
            float u = 1.0F - k;
            this.x = u * u * u * this.fromX + 3.0F * u * u * k * c1x + 3.0F * u * k * k * c2x + k * k * k * this.toX;
            this.y = u * u * u * this.fromY + 3.0F * u * u * k * c1y + 3.0F * u * k * k * c2y + k * k * k * this.toY;
            if (t >= 1.0F && !this.pressed) {
               this.pressed = true;
               this.pressAt = now;
               if (this.target != null && this.target.startsWith("vw:nav:") && section != null) {
                  this.w.section(section);
                  UiSounds.tab();
               }
            }

            this.arrow(this.x, this.y, this.pressed && now - this.pressAt < 60L, Math.min(steps.size(), this.w.assembly.written() + 1) + " / " + steps.size());
         }

         this.bar(width, steps.size());
      }
   }

   private float[] centre(String name) {
      for (int i = this.places.size() - 1; i >= 0; i--) {
         Object[] hit = this.places.get(i);
         if (name.equals(hit[0])) {
            return new float[]{
               ((Integer)hit[1]).intValue() + ((Integer)hit[3]).intValue() / 2.0F, ((Integer)hit[2]).intValue() + ((Integer)hit[4]).intValue() / 2.0F
            };
         }
      }

      return null;
   }

   private void arrow(float px, float py, boolean down, String count) {
      float dot = this.kit.u(2.0F) * (down ? 0.86F : 1.0F);

      for (int row = 0; row < ARROW.length; row++) {
         String line = ARROW[row];

         for (int col = 0; col < line.length(); col++) {
            char c = line.charAt(col);
            if (c != ' ') {
               this.kit.rect(px + col * dot, py + row * dot, dot, dot, c == '#' ? -10566067 : -16050167);
            }
         }
      }

      float lw = this.kit.width(count, 11.0F, true) + this.kit.u(12.0F);
      float lx = px + this.kit.u(18.0F);
      float ly = py + this.kit.u(26.0F);
      this.kit.plate(lx, ly, lw, this.kit.u(18.0F), 4.0F, -10566067);
      this.kit.textMid(count, lx + this.kit.u(6.0F), ly, this.kit.u(18.0F), 11.0F, true, -16050167);
   }

   private void bar(int width, int total) {
      String title = Lang.tr("vw.cursor.title", this.w.milli.building());
      float h = this.kit.u(44.0F);
      String skip = Lang.tr("vw.cursor.skip");
      String stop = Lang.tr("vw.cursor.stop");
      float sw = this.kit.width(skip, 12.5F, true) + this.kit.u(24.0F);
      float tw = this.kit.width(stop, 12.5F, true) + this.kit.u(24.0F);
      float bw = this.kit.u(14.0F) + this.kit.width(title, 13.0F, true) + this.kit.u(16.0F) + sw + this.kit.u(6.0F) + tw + this.kit.u(8.0F);
      float bx = (width - bw) / 2.0F;
      float by = this.w.y(648.0F) - h;
      this.kit.plate(bx, by + this.kit.u(4.0F), bw, h, 5.0F, 1711276032);
      this.kit.plate(bx, by, bw, h, 5.0F, -15263715);
      this.kit.ring(bx, by, bw, h, 5.0F, 1.0F, -13355457);
      this.kit.block(bx, by, bw, h);
      this.kit.textMid(title, bx + this.kit.u(14.0F), by, h, 13.0F, true, -855051);
      float cx = bx + bw - this.kit.u(8.0F) - tw;
      this.kit.button("vw:cursor:stop", cx, by + (h - this.kit.u(28.0F)) / 2.0F, tw, 28.0F, null, stop, 2, () -> {
         this.w.assembly.cancel();
         HudSettings settings = this.w.hud.settings();
         if (settings != null) {
            settings.activePreset(this.w.presetBefore);
            this.w.hud.save();
         }

         UiSounds.close();
      });
      this.kit
         .button(
            "vw:cursor:skip",
            cx - this.kit.u(6.0F) - sw,
            by + (h - this.kit.u(28.0F)) / 2.0F,
            sw,
            28.0F,
            null,
            skip,
            1,
            () -> this.w.assembly.finish(System.currentTimeMillis())
         );
   }
}
