package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.millida.core.hud.GameVideo;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.visuals.ModuleCost;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class VwSpeed {
   static final float ROW_H = 40.0F;
   static final long MEASURE_MS = 10000L;
   private final VisualsWindow w;
   private final VwKit kit;
   final Set<String> unticked = new HashSet<>();
   private int before = -1;
   private long measureFrom;
   private long samples;
   private long sum;
   private int after = -1;

   VwSpeed(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   List<VwSpeed.Change> changes(int fps) {
      List<VwSpeed.Change> out = new ArrayList<>();
      int base = Math.max(30, fps);
      Map<String, String> video = GameVideo.read();
      int render = number(video.get("renderDistance"), 0);
      if (render > 10) {
         out.add(
            new VwSpeed.Change(
               "render",
               Lang.tr("vw.speed.render", render, 10),
               Math.round(base * Math.min(0.45F, (render - 10) * 0.035F)),
               one("renderDistance", "10"),
               null,
               false
            )
         );
      }

      String particles = video.get("particles");
      if ("ALL".equals(particles)) {
         out.add(new VwSpeed.Change("particles", Lang.tr("vw.speed.particles"), Math.round(base * 0.04F), one("particles", "DECREASED"), null, false));
      }

      if ("true".equals(video.get("entityShadows"))) {
         out.add(new VwSpeed.Change("shadows", Lang.tr("vw.speed.shadows"), Math.round(base * 0.03F), one("entityShadows", "false"), null, false));
      }

      float entities = decimal(video.get("entityDistance"), 0.0F);
      if (entities > 0.75F) {
         out.add(new VwSpeed.Change("entities", Lang.tr("vw.speed.entities"), Math.round(base * 0.03F), one("entityDistance", "0.75"), null, false));
      }

      String clouds = video.get("clouds");
      if (clouds != null && !"OFF".equals(clouds)) {
         out.add(new VwSpeed.Change("clouds", Lang.tr("vw.speed.clouds"), Math.round(base * 0.03F), one("clouds", "OFF"), null, false));
      }

      if (number(video.get("mipmaps"), 0) > 2) {
         out.add(new VwSpeed.Change("mipmaps", Lang.tr("vw.speed.mipmaps"), Math.round(base * 0.02F), one("mipmaps", "2"), null, false));
      }

      for (String id : SpeedPresets.TUNED) {
         HudModule module = this.w.hud.registry().get(id);
         if (module != null && this.w.hud.listed(module) && this.w.hud.available(module) && !this.w.hud.state(id).enabled()) {
            out.add(
               new VwSpeed.Change(
                  "on:" + id,
                  Lang.tr("vw.speed.module_on", ModuleText.name(module)),
                  Math.round(base * ("optimization".equals(id) ? 0.08F : 0.03F)),
                  null,
                  id,
                  true
               )
            );
         }
      }

      for (String idx : SpeedPresets.HEAVY) {
         HudModule module = this.w.hud.registry().get(idx);
         if (module != null && this.w.hud.state(idx).enabled() && this.w.usable(module)) {
            int percent = Math.max(1, ModuleCost.of(module).percent);
            out.add(
               new VwSpeed.Change("off:" + idx, Lang.tr("vw.speed.module_off", ModuleText.name(module)), Math.round(base * percent / 100.0F), null, idx, false)
            );
         }
      }

      return out;
   }

   private static Map<String, String> one(String key, String value) {
      Map<String, String> out = new LinkedHashMap<>();
      out.put(key, value);
      return out;
   }

   private static int number(String text, int fallback) {
      try {
         return text == null ? fallback : Integer.parseInt(text.trim());
      } catch (NumberFormatException var3) {
         return fallback;
      }
   }

   private static float decimal(String text, float fallback) {
      try {
         return text == null ? fallback : Float.parseFloat(text.trim());
      } catch (NumberFormatException var3) {
         return fallback;
      }
   }

   int gain(List<VwSpeed.Change> changes) {
      int sum = 0;

      for (VwSpeed.Change change : changes) {
         if (!this.unticked.contains(change.id)) {
            sum += change.gain;
         }
      }

      return sum;
   }

   void speedUp(List<VwSpeed.Change> changes) {
      final Map<String, String> kept = SpeedPresets.snapshot(this.w.hud);
      final Map<String, Boolean> switched = new LinkedHashMap<>();
      Map<String, String> video = new LinkedHashMap<>();
      int gain = 0;

      for (VwSpeed.Change change : changes) {
         if (!this.unticked.contains(change.id)) {
            gain += change.gain;
            if (change.video != null) {
               video.putAll(change.video);
            }

            if (change.module != null) {
               ModuleState state = this.w.hud.state(change.module);
               switched.put(change.module, state.enabled());
               state.enabled(change.on);
               this.w.touched(change.module);
            }
         }
      }

      if (gain != 0) {
         GameVideo.apply(video);
         this.w.hud.save();
         this.before = this.w.hud.fps();
         this.after = -1;
         this.measureFrom = System.currentTimeMillis();
         this.samples = 0L;
         this.sum = 0L;
         UiSounds.toggle(true);
         this.w.toast(Lang.tr("vw.speed.done", gain), Lang.tr("vw.give_back"), new Runnable() {
            @Override
            public void run() {
               SpeedPresets.restore(VwSpeed.this.w.hud, kept);

               for (Entry<String, Boolean> entry : switched.entrySet()) {
                  VwSpeed.this.w.hud.state(entry.getKey()).enabled(entry.getValue());
               }

               VwSpeed.this.w.hud.save();
               VwSpeed.this.before = -1;
               VwSpeed.this.after = -1;
               VwSpeed.this.measureFrom = 0L;
               VwSpeed.this.w.say(Lang.tr("vw.given_back"));
            }
         });
      }
   }

   float height(List<VwSpeed.Change> changes) {
      return this.kit.u(112.0F) + changes.size() * this.kit.u(44.0F) + (changes.isEmpty() ? this.kit.u(28.0F) : 0.0F);
   }

   float render(List<VwSpeed.Change> changes, float x, float y, float width) {
      long now = this.kit.now;
      int fps = this.w.hud.fps();
      if (this.measureFrom > 0L) {
         if (now - this.measureFrom < 10000L) {
            if (fps > 0) {
               this.samples++;
               this.sum += fps;
            }
         } else if (this.after < 0) {
            this.after = this.samples == 0L ? fps : (int)(this.sum / this.samples);
         }
      }

      float h = this.kit.u(96.0F);
      this.kit.plate(x, y, width, h, 10.0F, 167772159);
      String value = fps > 0 ? String.valueOf(fps) : "—";
      float vw = this.kit.text(value, x + this.kit.u(20.0F), y + this.kit.u(14.0F), 40.0F, true, this.kit.acc);
      this.kit.text("FPS", x + this.kit.u(20.0F) + vw + this.kit.u(8.0F), y + this.kit.u(34.0F), 14.0F, true, 1894970357);
      String line;
      if (this.measureFrom > 0L && this.after < 0) {
         line = Lang.tr("vw.speed.measuring", Math.max(0L, (10000L - (now - this.measureFrom) + 999L) / 1000L));
      } else if (this.after >= 0 && this.before >= 0) {
         line = Lang.tr("vw.speed.measured", this.before, this.after);
      } else {
         int gain = this.gain(changes);
         line = gain > 0 ? Lang.tr("vw.speed.more", gain) : Lang.tr("vw.speed.nothing");
      }

      this.kit.text(line, x + this.kit.u(20.0F), y + this.kit.u(66.0F), 13.0F, false, -1275923467);
      float bw = this.kit.width(Lang.tr("vw.speed_up"), 14.0F, true) + this.kit.u(56.0F);
      this.kit
         .button(
            "vw:speed:go",
            x + width - this.kit.u(20.0F) - bw,
            y + (h - this.kit.u(40.0F)) / 2.0F,
            bw,
            40.0F,
            "speed-up",
            Lang.tr("vw.speed_up"),
            this.gain(changes) > 0 ? 0 : 1,
            () -> this.speedUp(changes)
         );
      float ry = y + h + this.kit.u(12.0F);

      for (VwSpeed.Change change : changes) {
         this.row(change, x, ry, width);
         ry += this.kit.u(44.0F);
      }

      if (changes.isEmpty()) {
         this.kit.text(Lang.tr("vw.speed.all_set"), x + this.kit.u(4.0F), ry + this.kit.u(4.0F), 13.0F, false, 1894970357);
      }

      return this.height(changes);
   }

   private void row(VwSpeed.Change change, float x, float y, float width) {
      String name = "vw:speed:" + change.id;
      float h = this.kit.u(40.0F);
      boolean on = !this.unticked.contains(change.id);
      float lit = this.kit.lit(name, x, y, width, h);
      this.kit.plate(x, y, width, h, 5.0F, MenuLook.mix(134217727, 234881023, lit));
      float box = this.kit.u(20.0F);
      float bx = x + this.kit.u(12.0F);
      float by = y + (h - box) / 2.0F;
      this.kit.plate(bx, by, box, box, 3.0F, on ? this.kit.acc : 402653183);
      if (on) {
         this.kit.icon("check", bx + this.kit.u(2.0F), by + this.kit.u(2.0F), 16.0F, this.kit.accInk);
      }

      String gain = "+" + change.gain + " FPS";
      float gw = this.kit.width(gain, 13.0F, true);
      this.kit.textMid(gain, x + width - this.kit.u(14.0F) - gw, y, h, 13.0F, true, on ? this.kit.accHi : 1173550069);
      this.kit
         .fitMid(
            change.title,
            bx + box + this.kit.u(12.0F),
            y,
            h,
            14.0F,
            false,
            on ? -855051 : 1894970357,
            width - (bx + box + this.kit.u(12.0F) - x) - gw - this.kit.u(28.0F)
         );
      this.kit.hit(name, x, y, width, h, () -> {
         if (!this.unticked.remove(change.id)) {
            this.unticked.add(change.id);
         }

         UiSounds.tab();
      });
   }

   static final class Change {
      final String id;
      final String title;
      final int gain;
      final Map<String, String> video;
      final String module;
      final boolean on;

      Change(String id, String title, int gain, Map<String, String> video, String module, boolean on) {
         this.id = id;
         this.title = title;
         this.gain = Math.max(1, gain);
         this.video = video;
         this.module = module;
         this.on = on;
      }
   }
}
