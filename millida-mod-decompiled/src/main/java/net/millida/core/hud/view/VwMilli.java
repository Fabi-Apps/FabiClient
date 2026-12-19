package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.visuals.Assembly;
import net.millida.core.hud.visuals.AssemblyStep;
import net.millida.core.hud.visuals.Audience;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class VwMilli {
   private final VisualsWindow w;
   private final VwKit kit;

   VwMilli(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   void render(float x, float y, float width, float h) {
      this.kit.panel(x, y, width, h, -15658474);
      this.kit.ring(x, y, width, h, 10.0F, 1.0F, 536870911);
      this.kit.block(x, y, width, h);
      MilliPanel milli = this.w.milli;
      float cy = y;
      String focus = this.milliRow();
      if (focus != null) {
         cy = this.focusCard(focus, x + this.kit.u(12.0F), y + this.kit.u(12.0F), width - this.kit.u(24.0F)) + this.kit.u(4.0F);
      }

      float hx = x + this.kit.u(16.0F);
      float hy = cy + this.kit.u(focus != null ? 8.0F : 16.0F);
      MilliFlame flame = MilliFlame.get();
      float cell = this.kit.u(24.0F) / Math.max(1, flame.height);
      this.kit.c.clip(Math.round(hx), Math.round(hy), Math.round(hx + flame.width * cell), Math.round(hy + this.kit.u(24.0F)));
      flame.draw(this.kit.c, milli.milliState(), hx, hy, cell, this.kit.now);
      this.kit.c.unclip();
      float tx = hx + flame.width * cell + this.kit.u(10.0F);
      this.kit.text(Lang.tr("vw.milli.title"), tx, hy - this.kit.u(2.0F), 15.0F, true, -855051);
      boolean working = milli.thinking() || this.w.milliBuilds() && this.w.assembly.phase() == Assembly.Phase.BUILDING;
      String status = milli.deciding()
         ? Lang.tr("vw.milli.waiting")
         : (milli.thinking() ? Lang.tr("vw.milli.thinking") : (working ? Lang.tr("vw.milli.working") : Lang.tr("vw.milli.online")));
      this.kit.text(status, tx, hy + this.kit.u(15.0F), 11.5F, false, working ? this.kit.accHi : 1894970357);
      float right = x + width - this.kit.u(10.0F);
      this.kit.cross("vw:milli:close", right - this.kit.u(32.0F), hy - this.kit.u(4.0F), () -> {
         this.w.milli(false);
         this.w.milli.focus(false);
         UiSounds.close();
      });
      this.kit.iconButton("vw:milli:new", right - this.kit.u(68.0F), hy - this.kit.u(4.0F), 32.0F, "add", 16.0F, false, () -> {
         if (!milli.busy()) {
            milli.escape(System.currentTimeMillis());
         }

         milli.focus(true);
      });
      float fieldH = this.kit.u(44.0F);
      float fieldY = y + h - this.kit.u(12.0F) - fieldH;
      float bodyTop = hy + this.kit.u(40.0F);
      float bodyBottom = fieldY - this.kit.u(10.0F);
      float bx = x + this.kit.u(16.0F);
      float bw = width - this.kit.u(32.0F);
      if (!milli.busy() && !milli.thinking() && !milli.deciding() && !this.conversationLeft()) {
         this.hello(bx, bodyTop, bw, bodyBottom);
      } else {
         this.conversation(bx, bodyTop, bw, bodyBottom);
      }

      this.field(x + this.kit.u(12.0F), fieldY, width - this.kit.u(24.0F), fieldH);
   }

   private boolean conversationLeft() {
      MilliPanel.Mood mood = this.w.milli.mood();
      return mood != MilliPanel.Mood.IDLE && mood != MilliPanel.Mood.PICKING;
   }

   private String milliRow() {
      Assembly assembly = this.w.assembly;
      if (this.w.milliBuilds() && assembly.phase() == Assembly.Phase.BUILDING && assembly.written() != 0) {
         List<AssemblyStep> steps = assembly.steps();
         return steps.isEmpty() ? null : steps.get(Math.min(steps.size() - 1, assembly.written() - 1)).module;
      } else {
         return null;
      }
   }

   private float focusCard(String moduleId, float x, float y, float width) {
      HudModule module = this.w.hud.registry().get(moduleId);
      List<AssemblyStep> steps = this.w.assembly.steps();
      if (module != null && !steps.isEmpty()) {
         int at = Math.max(0, Math.min(steps.size() - 1, this.w.assembly.written() - 1));
         AssemblyStep step = steps.get(at);
         float ph = this.kit.u(108.0F);
         this.w.modules.picture(module, x, y, width, ph, this.kit.u(10.0F), true);
         float ry = y + ph;
         float rh = this.kit.u(46.0F);
         float s = this.kit.u(28.0F);
         this.kit.plate(x, ry + (rh - s) / 2.0F, s, s, 5.0F, this.kit.accA(0.14F));
         MenuPixels.moduleIcon(this.kit.c, module.id(), x + this.kit.u(5.0F), ry + (rh - s) / 2.0F + this.kit.u(5.0F), s - this.kit.u(10.0F), this.kit.acc);
         float nx = x + s + this.kit.u(9.0F);
         float progress = this.w.assembly.progress(at, this.kit.now);
         Object value = Assembly.shown(step, progress);
         float vx = x + width;
         String sub;
         if (step.isSwitch()) {
            boolean to = Boolean.TRUE.equals(step.to);
            sub = Lang.tr(to ? "vw.turning_on" : "vw.turning_off");
            this.kit.toggle(vx - this.kit.u(34.0F), ry + (rh - this.kit.u(20.0F)) / 2.0F, to ? progress : 1.0F - progress);
            vx -= this.kit.u(42.0F);
         } else {
            HudOption option = !step.isKey() && !step.isPlace() ? module.option(step.option) : null;
            sub = option == null ? this.w.milli.rowLabel(step) : ModuleText.option(module, option);
            String shown = this.w.milli.value(step, value);
            float vw = this.kit.width(shown, 13.0F, true);
            this.kit.textMid(shown, vx - vw, ry, rh, 13.0F, true, this.kit.accHi);
            vx -= vw + this.kit.u(8.0F);
         }

         float room = vx - nx;
         this.kit.text(this.kit.fit(ModuleText.name(module), 14.0F, true, room), nx, ry + this.kit.u(7.0F), 14.0F, true, -855051);
         this.kit.text(this.kit.fit(sub, 12.0F, false, room), nx, ry + this.kit.u(25.0F), 12.0F, false, 1894970357);
         return ry + rh;
      } else {
         return y - this.kit.u(12.0F);
      }
   }

   private void hello(float x, float top, float width, float bottom) {
      MilliFlame flame = MilliFlame.get();
      List<String[]> asks = new ArrayList<>();
      asks.add(new String[]{"#pvp", Lang.tr("vw.milli.pvp"), "sword"});

      for (String[] chip : this.w.milli.chips()) {
         asks.add(new String[]{chip[0], chip[1], chipIcon(chip[0])});
      }

      float big = this.kit.u(80.0F);
      float cell = big / Math.max(1, flame.height);
      float rowH = this.kit.u(36.0F);
      float block = big + this.kit.u(72.0F) + asks.size() * (rowH + this.kit.u(2.0F));
      float y = top + Math.max(0.0F, (bottom - top - block) / 2.0F);
      flame.draw(this.kit.c, this.w.milli.milliState(), x + (width - flame.width * cell) / 2.0F, y, cell, this.kit.now);
      y += big + this.kit.u(12.0F);
      this.kit.textCentre(Lang.tr("vw.milli.hello"), x + width / 2.0F, y, 16.0F, true, -855051);
      y += this.kit.u(26.0F);
      this.kit.textCentre(Lang.tr("vw.milli.sub"), x + width / 2.0F, y, 12.0F, false, 1894970357);
      y += this.kit.u(34.0F);

      for (String[] ask : asks) {
         String name = "vw:milli:ask:" + ask[0];
         float lit = this.kit.lit(name, x - this.kit.u(6.0F), y, width + this.kit.u(12.0F), rowH);
         if (lit > 0.01F) {
            this.kit.plate(x - this.kit.u(6.0F), y, width + this.kit.u(12.0F), rowH, 5.0F, MenuLook.mix(16777215, 234881023, lit));
         }

         this.kit.icon(ask[2], x + this.kit.u(4.0F), y + (rowH - this.kit.u(18.0F)) / 2.0F, 18.0F, MenuLook.mix(1894970357, this.kit.acc, lit));
         this.kit.fitMid(ask[1], x + this.kit.u(32.0F), y, rowH, 14.0F, false, MenuLook.mix(-1275923467, -855051, lit), width - this.kit.u(40.0F));
         this.kit.hit(name, x - this.kit.u(6.0F), y, width + this.kit.u(12.0F), rowH, () -> {
            if ("#pvp".equals(ask[0])) {
               this.w.unpin();
               this.w.peek = null;
               this.w.milli.choosePvp(System.currentTimeMillis());
            } else {
               this.w.milli.play(ask[0], System.currentTimeMillis());
            }
         });
         y += rowH + this.kit.u(2.0F);
      }
   }

   private static String chipIcon(String preset) {
      String id = preset.toLowerCase(Locale.ROOT);
      if (id.contains("fps") || id.contains("perf")) {
         return "speed-up";
      } else if (id.contains("winter") || id.contains("snow") || id.contains("frost")) {
         return "snowflake";
      } else if (id.contains("stream")) {
         return "live";
      } else {
         return !id.contains("green") && !id.contains("colour") && !id.contains("color") ? "magic" : "palette";
      }
   }

   private void conversation(float x, float y, float width, float bottom) {
      MilliPanel milli = this.w.milli;
      Assembly assembly = this.w.assembly;
      float cy = y;
      List<AssemblyStep> steps = assembly.steps();
      boolean showing = this.w.milliBuilds() && !steps.isEmpty();
      boolean deciding = milli.deciding();
      boolean undo = !deciding && !milli.busy() && assembly.canUndoKept();
      String asked = milli.question();
      if (asked != null && !asked.isEmpty() && !showing) {
         String q = this.kit.fit(asked, 13.0F, true, width * 0.86F - this.kit.u(24.0F));
         float qw = this.kit.width(q, 13.0F, true) + this.kit.u(24.0F);
         float qh = this.kit.u(34.0F);
         this.kit.plate(x + width - qw, y, qw, qh, 5.0F, this.kit.acc);
         this.kit.textMid(q, x + width - qw + this.kit.u(12.0F), y, qh, 13.0F, true, this.kit.accInk);
         cy = y + (qh + this.kit.u(12.0F));
      }

      int maxLines = showing ? 2 : 6;
      List<String> lines = HudMenu.wrapFace(this.kit.c, milli.bubble(), width, this.kit.u(13.0F), VwKit.face(false));

      for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
         this.kit.text(lines.get(i), x, cy, 13.0F, false, -855051);
         cy += this.kit.u(19.0F);
      }

      for (String[] ask : milli.asks()) {
         float rowH = this.kit.u(32.0F);
         String name = "vw:milli:hint:" + ask[0];
         float lit = this.kit.lit(name, x, cy, width, rowH);
         this.kit.plate(x, cy, width, rowH, 5.0F, MenuLook.mix(251658239, 402653183, lit));
         this.kit.icon("corner-down-left", x + this.kit.u(10.0F), cy + (rowH - this.kit.u(14.0F)) / 2.0F, 14.0F, this.kit.acc);
         this.kit.fitMid(ask[0], x + this.kit.u(32.0F), cy, rowH, 13.0F, false, -855051, width - this.kit.u(40.0F));
         this.kit.hit(name, x, cy, width, rowH, () -> milli.ask(ask[1], System.currentTimeMillis()));
         cy += rowH + this.kit.u(4.0F);
      }

      if (milli.thinking()) {
         for (int i = 0; i < 3; i++) {
            float a = 0.35F + 0.65F * (float)Math.abs(Math.sin((this.kit.now / 1000.0 - i * 0.15) * Math.PI));
            this.kit.rect(x + this.kit.u(2 + i * 10), cy + this.kit.u(6.0F), this.kit.u(5.0F), this.kit.u(5.0F), Math.round(112.0F * a) << 24 | 15922165);
         }

         cy += this.kit.u(20.0F);
      }

      float footer = deciding ? this.kit.u(62.0F) : (undo ? this.kit.u(34.0F) : 0.0F);
      if (showing) {
         cy += this.kit.u(10.0F);
         if (!deciding) {
            String of = Lang.tr("vw.of", assembly.written(), steps.size());
            float ow = this.kit.width(of, 11.5F, false);
            float pw = width - ow - this.kit.u(10.0F);
            this.kit.rect(x, cy + this.kit.u(5.0F), pw, this.kit.u(4.0F), 452984831);
            this.kit.rect(x, cy + this.kit.u(5.0F), pw * assembly.written() / Math.max(1, steps.size()), this.kit.u(4.0F), this.kit.acc);
            this.kit.text(of, x + width - ow, cy, 11.5F, false, 1894970357);
            cy += this.kit.u(25.0F);
         }

         this.changes(steps, x, cy, width, bottom - footer - (footer > 0.0F ? this.kit.u(12.0F) : 0.0F));
      }

      if (deciding) {
         float fy = bottom - this.kit.u(34.0F);
         this.kit.text(this.kit.fit(Lang.tr("vw.done_n", steps.size()), 12.0F, false, width), x, fy - this.kit.u(26.0F), 12.0F, false, -1275923467);
         float aw = width - this.kit.u(96.0F);
         this.kit.button("vw:milli:keep", x, fy, aw, 34.0F, null, Lang.tr("vw.apply"), 0, () -> milli.keepSet(System.currentTimeMillis()));
         this.kit
            .button(
               "vw:milli:back",
               x + aw + this.kit.u(8.0F),
               fy,
               width - aw - this.kit.u(8.0F),
               34.0F,
               null,
               Lang.tr("vw.cancel"),
               1,
               () -> milli.backSet(System.currentTimeMillis())
            );
      } else if (undo) {
         this.kit
            .button(
               "vw:milli:undo",
               x,
               bottom - this.kit.u(34.0F),
               width,
               34.0F,
               "arrow-go-back",
               Lang.tr("vw.undo"),
               1,
               () -> milli.backSet(System.currentTimeMillis())
            );
      }
   }

   private void changes(List<AssemblyStep> steps, float x, float y, float width, float bottom) {
      float rh = this.kit.u(25.0F);
      int fit = Math.max(1, (int)((bottom - y - this.kit.u(38.0F)) / rh));
      int count = Math.min(steps.size(), fit);
      int first = Math.max(0, Math.min(steps.size() - count, this.w.assembly.written() - count));
      float h = this.kit.u(38.0F) + count * rh;
      this.kit.plate(x, y, width, h, 10.0F, 167772159);
      this.kit.icon("magic", x + this.kit.u(12.0F), y + this.kit.u(10.0F), 14.0F, this.kit.acc);
      this.kit.text(Lang.tr("vw.changes"), x + this.kit.u(32.0F), y + this.kit.u(10.0F), 11.5F, false, 1894970357);
      float ry = y + this.kit.u(30.0F);

      for (int i = first; i < first + count; i++) {
         AssemblyStep step = steps.get(i);
         boolean done = this.w.assembly.isWritten(i);
         String after = this.w.milli.value(step, step.to);
         String before = this.w.milli.value(step, step.from);
         float right = x + width - this.kit.u(12.0F);
         float aw = this.kit.width(after, 12.0F, true);
         this.kit.textMid(after, right - aw, ry, rh, 12.0F, true, done ? -855051 : 1173550069);
         float chev = this.kit.u(12.0F);
         this.kit.icon("arrow-right-s", right - aw - this.kit.u(4.0F) - chev, ry + (rh - chev) / 2.0F, 12.0F, 1173550069);
         float bw = this.kit.width(before, 12.0F, false);
         float bx = right - aw - this.kit.u(8.0F) - chev - bw;
         this.kit.textMid(before, bx, ry, rh, 12.0F, false, done ? 1894970357 : 1173550069);
         this.kit
            .fitMid(
               this.w.milli.rowLabel(step),
               x + this.kit.u(12.0F),
               ry,
               rh,
               12.0F,
               false,
               done ? -1275923467 : 1173550069,
               bx - this.kit.u(10.0F) - (x + this.kit.u(12.0F))
            );
         ry += rh;
      }
   }

   private void field(float x, float y, float width, float h) {
      MilliPanel milli = this.w.milli;
      boolean focused = milli.typing();
      this.kit.plate(x, y, width, h, 5.0F, 1191182336);
      if (focused) {
         this.kit.ring(x, y, width, h, 5.0F, 1.0F, this.kit.accA(0.6F));
      }

      String text = milli.draftText();
      float send = this.kit.u(32.0F);
      float tx = x + this.kit.u(14.0F);
      String shown = text.isEmpty() ? Lang.tr("vw.milli.placeholder") : this.kit.tail(text, width - send - this.kit.u(34.0F), 13.0F);
      float drawn = this.kit.textMid(shown, tx, y, h, 13.0F, false, text.isEmpty() ? 1173550069 : -855051);
      if (focused) {
         this.kit.caret(tx + (text.isEmpty() ? 0.0F : drawn), y, h, 13.0F);
      }

      this.kit.hit("vw:milli:field", x, y, width - send - this.kit.u(8.0F), h, () -> milli.focus(true));
      float sx = x + width - this.kit.u(6.0F) - send;
      float sy = y + (h - send) / 2.0F;
      this.kit.button("vw:milli:send", sx, sy, send, 32.0F, "arrow-up-s", null, 1, () -> milli.send(System.currentTimeMillis()));
   }

   void pvp(int width, int height) {
      this.kit.rect(0.0F, 0.0F, width, height, -1643837943);
      this.kit.hit("vw:pvp:outside", 0.0F, 0.0F, (float)width, (float)height, () -> this.w.milli.escape(System.currentTimeMillis()));
      Audience[] all = Audience.values();
      float pad = this.kit.u(24.0F);
      float cw = this.kit.u(236.0F);
      float gap = this.kit.u(12.0F);
      float bw = pad * 2.0F + cw * all.length + gap * (all.length - 1);
      float pic = this.kit.u(124.0F);
      float cardH = pic + this.kit.u(78.0F);
      float bh = this.kit.u(86.0F) + cardH + pad;
      float x = Math.round((width - bw) / 2.0F);
      float y = Math.round((height - bh) / 2.0F);
      this.kit.panel(x, y, bw, bh, -15197921);
      this.kit.ring(x, y, bw, bh, 10.0F, 1.0F, -13355457);
      this.kit.block(x, y, bw, bh);
      this.kit.text(Lang.tr("vw.pvp.title"), x + pad, y + this.kit.u(22.0F), 20.0F, true, -855051);
      this.kit.text(Lang.tr("vw.pvp.sub"), x + pad, y + this.kit.u(50.0F), 12.5F, false, 1894970357);
      this.kit.cross("vw:pvp:close", x + bw - this.kit.u(40.0F), y + this.kit.u(8.0F), () -> this.w.milli.escape(System.currentTimeMillis()));
      float cx = x + pad;
      float cy = y + this.kit.u(86.0F);

      for (Audience which : all) {
         String name = "vw:pvp:" + which.id;
         float lit = this.kit.lit(name, cx, cy, cw, cardH);
         this.kit.plate(cx, cy - this.kit.u(2.0F) * lit, cw, cardH, 10.0F, MenuLook.mix(167772159, 251658239, lit));
         if (lit > 0.01F) {
            this.kit.ring(cx, cy - this.kit.u(2.0F) * lit, cw, cardH, 10.0F, 2.0F, this.kit.accA(lit));
         }

         float py = cy - this.kit.u(2.0F) * lit;
         this.kit.c.clip(Math.round(cx), Math.round(py), Math.round(cx + cw), Math.round(py + pic));
         HudModule scene = this.w.hud.registry().get(scene(which));
         if (scene != null) {
            this.w.modules.picture(scene, cx, py, cw, pic + this.kit.u(20.0F), this.kit.u(10.0F), true);
         }

         this.kit.c.unclip();
         float is = this.kit.u(28.0F);
         this.kit.plate(cx + this.kit.u(10.0F), py + this.kit.u(10.0F), is, is, 5.0F, -653258475);
         PxArt.icon(this.kit.c, which.icon, cx + this.kit.u(15.0F), py + this.kit.u(15.0F), is - this.kit.u(10.0F), true, this.kit.acc);
         float ty = py + pic + this.kit.u(14.0F);
         this.kit.text(Lang.tr("visuals.audience." + which.id), cx + this.kit.u(14.0F), ty, 15.0F, true, -855051);
         ty += this.kit.u(24.0F);
         List<String> lines = HudMenu.wrapFace(this.kit.c, this.w.milli.setLine(which), cw - this.kit.u(28.0F), this.kit.u(12.0F), VwKit.face(false));

         for (int i = 0; i < Math.min(2, lines.size()); i++) {
            this.kit.text(lines.get(i), cx + this.kit.u(14.0F), ty, 12.0F, false, 1894970357);
            ty += this.kit.u(16.0F);
         }

         this.kit.hit(name, cx, cy, cw, cardH, () -> this.w.milli.pickPvp(which, System.currentTimeMillis()));
         cx += cw + gap;
      }
   }

   private static String scene(Audience which) {
      switch (which) {
         case PVP_189:
            return "hit_particles";
         case CRYSTALS:
            return "kill_effect";
         default:
            return "trails";
      }
   }
}
