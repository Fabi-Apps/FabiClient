package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.visuals.Audience;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class VwPopovers {
   static final float ROW_H = 36.0F;
   private final VisualsWindow w;
   private final VwKit kit;

   VwPopovers(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   void render(int width, int height) {
      this.kit.hit("vw:pop:outside", 0.0F, 0.0F, (float)width, (float)height, () -> {
         this.w.pop = VisualsWindow.Pop.NONE;
         UiSounds.close();
      });
      switch (this.w.pop) {
         case FILTERS:
            this.filters();
            break;
         case SORT:
            this.sort();
            break;
         case MODE:
            this.mode();
      }
   }

   private float frame(float x, float y, float width, float h, String title) {
      this.kit.plate(x, y + this.kit.u(6.0F), width, h, 10.0F, 1711276032);
      this.kit.plate(x, y, width, h, 10.0F, -15197921);
      this.kit.ring(x, y, width, h, 10.0F, 1.0F, -13355457);
      this.kit.block(x, y, width, h);
      this.kit.text(title, x + this.kit.u(16.0F), y + this.kit.u(16.0F), 15.0F, true, -855051);
      this.kit.cross("vw:pop:close", x + width - this.kit.u(40.0F), y + this.kit.u(8.0F), () -> {
         this.w.pop = VisualsWindow.Pop.NONE;
         UiSounds.close();
      });
      return y + this.kit.u(52.0F);
   }

   private float left(float width) {
      return this.w.popX - width;
   }

   private void filters() {
      VwFilter filter = this.w.filter;
      List<String> titles = new ArrayList<>();
      List<List<VwPopovers.Chip>> groups = new ArrayList<>();
      List<VwPopovers.Chip> states = new ArrayList<>();

      for (VwFilter.State state : VwFilter.State.values()) {
         states.add(
            new VwPopovers.Chip("vw:f:state:" + state.name().toLowerCase(Locale.ROOT), state.title(), filter.state == state, () -> filter.state = state)
         );
      }

      titles.add(Lang.tr("vw.filters.state"));
      groups.add(states);
      List<VwPopovers.Chip> flags = new ArrayList<>();
      flags.add(new VwPopovers.Chip("vw:f:clip", Lang.tr("vw.filters.clip"), filter.clip, () -> filter.clip = !filter.clip));
      titles.add(Lang.tr("vw.filters.flags"));
      groups.add(flags);
      List<VwPopovers.Chip> who = new ArrayList<>();

      for (Audience audience : Audience.values()) {
         who.add(
            new VwPopovers.Chip(
               "vw:f:for:" + audience.id,
               Lang.tr("vw.mode." + audience.id),
               filter.audience == audience,
               () -> filter.audience = filter.audience == audience ? null : audience
            )
         );
      }

      titles.add(Lang.tr("vw.filters.for"));
      groups.add(who);
      List<VwPopovers.Chip> loads = new ArrayList<>();

      for (VwFilter.Load load : VwFilter.Load.values()) {
         loads.add(
            new VwPopovers.Chip(
               "vw:f:load:" + load.name().toLowerCase(Locale.ROOT), load.title(), filter.load == load, () -> filter.load = filter.load == load ? null : load
            )
         );
      }

      titles.add(Lang.tr("vw.filters.load"));
      groups.add(loads);
      float width = this.kit.u(380.0F);
      float room = width - this.kit.u(32.0F);
      float body = 0.0F;

      for (List<VwPopovers.Chip> group : groups) {
         body += this.kit.u(26.0F) + this.lines(group, room) * this.kit.u(36.0F) + this.kit.u(8.0F);
      }

      float h = this.kit.u(52.0F) + body + this.kit.u(48.0F);
      float x = this.left(width);
      float y = this.w.popY;
      float cy = this.frame(x, y, width, h, Lang.tr("vw.filters"));
      float cx = x + this.kit.u(16.0F);

      for (int g = 0; g < groups.size(); g++) {
         cy = this.group(titles.get(g), cx, cy);
         cy = this.flow(groups.get(g), cx, cy, room) + this.kit.u(8.0F);
      }

      float fy = y + h - this.kit.u(44.0F);
      this.kit.rect(cx, fy, room, this.kit.line(1.0F), 301989887);
      VisualsWindow.Section section = this.w.section == null ? VisualsWindow.Section.VISUALS : this.w.section;
      int count = this.w.modules.shown(section).size();
      this.kit.textMid(VwPresets.plural(count, "vw.n.modules"), cx, fy + this.kit.u(4.0F), this.kit.u(40.0F), 13.0F, false, -1275923467);
      String reset = Lang.tr("vw.filters.reset_all");
      float rw = this.kit.width(reset, 12.5F, true) + this.kit.u(47.0F);
      this.kit.button("vw:f:reset", cx + room - rw, fy + this.kit.u(9.0F), rw, 28.0F, "restart", reset, 2, () -> {
         filter.reset();
         this.w.modules.scroll = 0;
         UiSounds.close();
      });
   }

   private float chipWidth(VwPopovers.Chip chip) {
      return this.kit.width(chip.label, 13.0F, true) + this.kit.u(20.0F);
   }

   private int lines(List<VwPopovers.Chip> chips, float room) {
      int lines = 1;
      float used = 0.0F;

      for (VwPopovers.Chip chip : chips) {
         float cw = this.chipWidth(chip);
         if (used > 0.0F && used + cw > room) {
            lines++;
            used = 0.0F;
         }

         used += cw + this.kit.u(6.0F);
      }

      return lines;
   }

   private float flow(List<VwPopovers.Chip> chips, float x, float y, float room) {
      float cx = x;

      for (VwPopovers.Chip chip : chips) {
         float cw = this.chipWidth(chip);
         if (cx > x && cx + cw > x + room) {
            cx = x;
            y += this.kit.u(36.0F);
         }

         this.kit.chip(chip.name, cx, y, 30.0F, chip.label, chip.on, () -> {
            chip.action.run();
            this.w.modules.scroll = 0;
            UiSounds.tab();
         });
         cx += cw + this.kit.u(6.0F);
      }

      return y + this.kit.u(36.0F);
   }

   private float group(String title, float x, float y) {
      this.kit.caption(title, x, y + this.kit.u(2.0F));
      return y + this.kit.u(26.0F);
   }

   private void sort() {
      VisualsWindow.Sort[] all = VisualsWindow.Sort.values();
      float width = this.kit.u(260.0F);
      float x = this.left(width);
      float y = this.w.popY;
      float cy = this.frame(x, y, width, this.kit.u(52.0F + all.length * 36.0F + 10.0F), Lang.tr("vw.sort"));

      for (VisualsWindow.Sort each : all) {
         this.row(
            "vw:sort:" + each.name().toLowerCase(Locale.ROOT),
            null,
            each.title(),
            this.w.sort == each,
            x + this.kit.u(6.0F),
            cy,
            width - this.kit.u(12.0F),
            () -> {
               this.w.sort = each;
               this.w.modules.scroll = 0;
               this.w.pop = VisualsWindow.Pop.NONE;
               UiSounds.tab();
            }
         );
         cy += this.kit.u(36.0F);
      }
   }

   private void mode() {
      Audience[] all = Audience.values();
      float width = this.kit.u(260.0F);
      float x = this.left(width);
      float y = this.w.popY;
      float cy = this.frame(x, y, width, this.kit.u(52.0F + (all.length + 1) * 36.0F + 10.0F), Lang.tr("vw.mode.title"));
      Audience current = this.w.mode();

      for (Audience each : all) {
         this.row("vw:mode:" + each.id, null, Lang.tr("vw.mode." + each.id), current == each, x + this.kit.u(6.0F), cy, width - this.kit.u(12.0F), () -> {
            this.w.mode(each);
            this.w.pop = VisualsWindow.Pop.NONE;
            UiSounds.tab();
         });
         cy += this.kit.u(36.0F);
      }

      this.row("vw:mode:server", null, Lang.tr("vw.mode.server"), this.w.modeOverride == null, x + this.kit.u(6.0F), cy, width - this.kit.u(12.0F), () -> {
         this.w.modeOverride = null;
         this.w.pop = VisualsWindow.Pop.NONE;
         UiSounds.tab();
      });
   }

   private void row(String name, String icon, String label, boolean on, float x, float y, float width, Runnable action) {
      float h = this.kit.u(36.0F);
      float lit = this.kit.lit(name, x, y, width, h);
      if (lit > 0.01F) {
         this.kit.plate(x, y, width, h, 5.0F, MenuLook.mix(16777215, 251658239, lit));
      }

      float tx = x + this.kit.u(10.0F);
      if (icon != null) {
         this.kit.icon(icon, tx, y + (h - this.kit.u(16.0F)) / 2.0F, 16.0F, on ? this.kit.acc : -1275923467);
         tx += this.kit.u(26.0F);
      }

      this.kit.fitMid(label, tx, y, h, 14.0F, on, on ? -855051 : -1275923467, width - (tx - x) - this.kit.u(32.0F));
      if (on) {
         this.kit.icon("check", x + width - this.kit.u(26.0F), y + (h - this.kit.u(16.0F)) / 2.0F, 16.0F, this.kit.acc);
      }

      this.kit.hit(name, x, y, width, h, action);
   }

   private static final class Chip {
      final String name;
      final String label;
      final boolean on;
      final Runnable action;

      Chip(String name, String label, boolean on, Runnable action) {
         this.name = name;
         this.label = label;
         this.on = on;
         this.action = action;
      }
   }
}
