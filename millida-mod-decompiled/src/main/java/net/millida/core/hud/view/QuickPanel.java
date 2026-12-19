package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.visuals.Audience;
import net.millida.core.hud.visuals.VisualPresets;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

public final class QuickPanel {
   public static final String OPTION_KEY = "key";
   static final int SLOTS = 6;

   private QuickPanel() {
   }

   static List<HudModule> items(Hud hud) {
      List<HudModule> out = new ArrayList<>();
      HudSettings settings = hud.settings();
      if (settings != null) {
         for (String id : settings.favourites()) {
            add(hud, out, id);
         }
      }

      if (out.size() < 6) {
         Audience audience = settings == null ? null : Audience.of(settings.audience());
         VisualPresets.Preset preset = VisualPresets.builtIn().get((audience == null ? Audience.ANARCHY : audience).id);
         if (preset != null) {
            for (String id : preset.modules()) {
               add(hud, out, id);
            }
         }
      }

      return (List<HudModule>)(out.size() > 6 ? new ArrayList<>(out.subList(0, 6)) : out);
   }

   private static void add(Hud hud, List<HudModule> out, String id) {
      HudModule module = hud.registry().get(id);
      if (module != null && hud.listed(module) && !out.contains(module) && !"quick_panel".equals(id) && out.size() < 6) {
         out.add(module);
      }
   }

   static void pick(int slot) {
      Hud hud = HudHooks.hud();
      if (hud != null) {
         List<HudModule> items = items(hud);
         if (slot >= 0 && slot < items.size()) {
            HudModule module = items.get(slot);
            if (!hud.locked(module) && hud.available(module) && !hud.blockedByServer(module)) {
               ModuleState state = hud.state(module.id());
               state.enabled(!state.enabled());
               UiSounds.toggle(state.enabled());
               hud.save();
            } else {
               hud.feed().post(57778, Lang.tr(hud.locked(module) ? "quick.panel.plus" : "menu.module.blocked"), ModuleText.name(module), false);
               UiSounds.error();
            }
         }
      }
   }

   static void draw(HudCanvas canvas, MenuLook look, float cx, float cy, float scale, int selected, int width, int height) {
      Hud hud = HudHooks.hud();
      if (hud != null) {
         List<HudModule> items = items(hud);

         for (int i = 0; i < 6; i++) {
            double a = Math.toRadians(i * 60.0);
            float lx = cx + (float)Math.sin(a) * 184.0F * scale;
            float ly = cy - (float)Math.cos(a) * 184.0F * scale;
            if (i >= items.size()) {
               centred(canvas, "—", lx, ly - 6.0F * scale, 16.0F * scale, false, -2131890194);
            } else {
               HudModule module = items.get(i);
               boolean on = hud.state(module.id()).enabled() && !hud.blockedByServer(module) && !hud.locked(module);
               float icon = 28.0F * scale;
               int side = PxArt.moduleSide(module.id());
               int screen = Math.max(1, canvas.guiScale());
               if (side > 0) {
                  icon = (float)(Math.max(1, Math.round(icon * screen / side)) * side) / screen;
               }

               PxArt.moduleMono(
                  canvas, module.id(), MenuPixels.snap(canvas, lx - icon / 2.0F), MenuPixels.snap(canvas, ly - 30.0F * scale), icon, on ? -10566067 : -1
               );
               centred(
                  canvas,
                  Type.fit(canvas, ModuleText.name(module), Type.Face.BOLD, 15.0F * scale, 150.0F * scale),
                  lx,
                  ly + 5.0F * scale,
                  15.0F * scale,
                  true,
                  on ? -1183762 : -1460801554
               );
            }
         }

         if (selected >= 0 && selected < items.size()) {
            HudModule module = items.get(selected);
            boolean on = hud.state(module.id()).enabled();
            centred(
               canvas,
               Type.fit(canvas, ModuleText.name(module), Type.Face.BOLD, 17.0F * scale, 170.0F * scale),
               cx,
               cy - 14.0F * scale,
               17.0F * scale,
               true,
               -1
            );
            centred(canvas, Lang.tr(on ? "quick.panel.off" : "quick.panel.on"), cx, cy + 10.0F * scale, 12.0F * scale, false, on ? -2131890194 : -10566067);
         } else {
            centred(canvas, Lang.tr("hub.wheel.cancel"), cx, cy - 12.0F * scale, 17.0F * scale, true, -1);
            centred(canvas, Lang.tr(items.isEmpty() ? "quick.panel.empty" : "quick.panel.aim"), cx, cy + 12.0F * scale, 12.0F * scale, false, -2131890194);
         }
      }
   }

   static String keyName() {
      Hud hud = HudHooks.hud();
      ModuleState state = HudHooks.state("quick_panel");
      String name = hud != null && state != null ? hud.keyName(state.text("key")) : null;
      return name == null ? "" : name;
   }

   private static void centred(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int argb) {
      Type.Face face = bold ? Type.Face.BOLD : Type.Face.REGULAR;
      Type.draw(canvas, text, x - Type.width(canvas, text, face, size) / 2.0F, y, face, size, argb);
   }
}
