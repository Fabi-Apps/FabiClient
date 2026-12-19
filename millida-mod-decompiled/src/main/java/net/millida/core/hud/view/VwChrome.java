package net.millida.core.hud.view;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Heads;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.media.Media;
import net.millida.core.hud.media.MediaState;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class VwChrome {
   static final float NAV_H = 36.0F;
   static final float CAPTION_H = 32.0F;
   static final float DIVIDER_H = 16.0F;
   private final VisualsWindow w;
   private final VwKit kit;
   static final float ACCOUNT_H = 52.0F;
   static final float PLAYER_W = 240.0F;

   VwChrome(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   float logo(float x, float y) {
      float mark = this.kit.u(24.0F);
      Brand.draw(this.kit.c, Brand.status(), x, y, mark);
      float ns = this.kit.u(16.0F);
      Type.draw(this.kit.c, "FABICLIENT", this.kit.snap(x + mark + this.kit.u(8.0F)), MenuPixels.mid(this.kit.c, y, mark, ns), Type.Face.BRAND, ns, -855051);
      return y + mark;
   }

   void icons(float right, float y) {
      float bs = this.kit.u(32.0F);
      boolean sound = this.soundOn();
      this.kit.iconButton("vw:head:sound", right - bs, y, 32.0F, sound ? "volume-up" : "volume-mute", 18.0F, false, () -> this.sound(!sound));
      this.kit.iconButton("vw:head:search", right - bs * 2.0F - this.kit.u(4.0F), y, 32.0F, "search", 18.0F, false, this.w::openSearch);
   }

   private boolean soundOn() {
      ModuleState state = this.w.hud.state("ui_sounds");
      return state.enabled() && state.bool("menu");
   }

   private void sound(boolean on) {
      ModuleState state = this.w.hud.state("ui_sounds");
      if (on && !state.enabled()) {
         state.enabled(true);
      }

      state.set("menu", on);
      this.w.hud.save();
      if (on) {
         UiSounds.tab();
      }
   }

   void side(float x, float y, float width, float h) {
      this.kit.rect(x + width - this.kit.line(1.0F), y + this.kit.u(10.0F), this.kit.line(1.0F), h - this.kit.u(20.0F), 301989887);
      float ix = x + this.kit.u(8.0F);
      float iw = width - this.kit.u(16.0F);
      float iy = this.logo(x + this.kit.u(20.0F), y + this.kit.u(14.0F)) + this.kit.u(14.0F);
      iy = this.divider(ix, iy, iw);
      iy = this.sectionItem(VisualsWindow.Section.PRESETS, ix, iy, iw);
      iy = this.divider(ix, iy, iw);
      iy = this.sectionItem(VisualsWindow.Section.VISUALS, ix, iy, iw);
      iy = this.sectionItem(VisualsWindow.Section.HUD, ix, iy, iw);
      iy = this.sectionItem(VisualsWindow.Section.UTILITIES, ix, iy, iw);
      iy = this.sectionItem(VisualsWindow.Section.OPTIMIZATION, ix, iy, iw);
      List<HudMenu.Page> pages = this.w.menu.pages();
      iy = this.pageItem(HudMenu.Page.COSMETICS, pages, ix, iy, iw);
      iy = this.divider(ix, iy, iw);
      iy = this.pageItem(HudMenu.Page.REWIND, pages, ix, iy, iw);
      iy = this.pageItem(HudMenu.Page.WAYPOINTS, pages, ix, iy, iw);
      this.account(ix, y + h - this.kit.u(60.0F), iw);
   }

   private void account(float x, float y, float width) {
      float h = this.kit.u(52.0F);
      String name0 = "vw:side:account";
      float lit = this.kit.lit(name0, x, y, width, h);
      boolean open = this.w.view == VisualsWindow.View.PAGE && this.w.page == HudMenu.Page.SETTINGS;
      this.kit.plate(x, y, width, h, 5.0F, open ? this.kit.accA(0.14F) : MenuLook.mix(167772159, 251658239, lit));
      String nick = ""; // RoomInvites (social) eliminado del fork: sin apodo social, el panel usa el avatar genérico.
      float face = this.kit.u(32.0F);
      float fx = x + this.kit.u(10.0F);
      float fy = y + (h - face) / 2.0F;
      if (nick.isEmpty() || !Heads.draw(this.kit.c, nick, fx, fy, face)) {
         this.kit.plate(fx, fy, face, face, 3.0F, -14013130);
         this.kit.icon("user", fx + this.kit.u(8.0F), fy + this.kit.u(8.0F), 16.0F, 1894970357);
      }

      float ax = x + width - this.kit.u(26.0F);
      float tx = fx + face + this.kit.u(10.0F);
      float room = ax - this.kit.u(6.0F) - tx;
      String name = nick.isEmpty() ? Lang.tr("vw.account") : nick;
      this.kit.text(this.kit.fit(name, 14.0F, true, room), tx, y + this.kit.u(9.0F), 14.0F, true, -855051);
      Brand.Mark mark = Brand.status();
      int days = daysLeft(Brand.paidUntil(), System.currentTimeMillis());
      String line;
      int ink;
      if (mark != Brand.Mark.DIAMOND && mark != Brand.Mark.PLUS) {
         line = Lang.tr("vw.account.free");
         ink = 1894970357;
      } else {
         String tier = mark == Brand.Mark.DIAMOND ? "DIAMOND" : "PLUS";
         line = days < 0 ? tier : tier + " · " + VwPresets.plural(days, "vw.n.days");
         ink = mark == Brand.Mark.DIAMOND ? -8398593 : this.kit.acc;
      }

      this.kit.text(this.kit.fit(line, 12.0F, true, room), tx, y + this.kit.u(29.0F), 12.0F, true, ink);
      this.kit.icon("arrow-right-s", ax, y + (h - this.kit.u(16.0F)) / 2.0F, 16.0F, MenuLook.mix(1894970357, -855051, lit));
      this.kit.hit(name0, x, y, width, h, () -> {
         this.w.page(HudMenu.Page.SETTINGS);
         UiSounds.tab();
      });
   }

   static int daysLeft(String iso, long now) {
      if (iso != null && iso.length() >= 10) {
         try {
            LocalDate end = LocalDate.parse(iso.substring(0, 10));
            LocalDate today = Instant.ofEpochMilli(now).atZone(ZoneId.systemDefault()).toLocalDate();
            return (int)Math.max(0L, ChronoUnit.DAYS.between(today, end));
         } catch (RuntimeException var5) {
            return -1;
         }
      } else {
         return -1;
      }
   }

   private float sectionItem(VisualsWindow.Section which, float x, float y, float width) {
      boolean on = this.w.section == which && (this.w.view == VisualsWindow.View.MODULES || this.w.view == VisualsWindow.View.PRESETS);
      return this.item("vw:nav:" + which.name().toLowerCase(Locale.ROOT), which.icon, which.title(), on, x, y, width, () -> {
         this.w.section(which);
         UiSounds.tab();
      });
   }

   private float pageItem(HudMenu.Page page, List<HudMenu.Page> available, float x, float y, float width) {
      if (!available.contains(page)) {
         return y;
      } else {
         boolean on = this.w.view == VisualsWindow.View.PAGE && this.w.page == page;
         return this.item(
            "vw:nav:" + page.name().toLowerCase(Locale.ROOT),
            pageIcon(page),
            Lang.tr("vw.page." + page.name().toLowerCase(Locale.ROOT)),
            on,
            x,
            y,
            width,
            () -> {
               this.w.page(page);
               UiSounds.tab();
            }
         );
      }
   }

   static String pageIcon(HudMenu.Page page) {
      switch (page) {
         case COSMETICS:
            return "shirt";
         case FRIENDS:
            return "group";
         case VOICE:
            return "mic";
         case REWIND:
            return "movie-2";
         case WAYPOINTS:
            return "map-pin";
         default:
            return "settings-3";
      }
   }

   private float item(String name, String icon, String label, boolean on, float x, float y, float width, Runnable action) {
      float h = this.kit.u(36.0F);
      float lit = this.kit.lit(name, x, y, width, h);
      if (on) {
         this.kit.plate(x, y, width, h, 5.0F, this.kit.accA(0.2F));
      } else if (lit > 0.01F) {
         this.kit.plate(x, y, width, h, 5.0F, MenuLook.mix(16777215, 251658239, lit));
      }

      this.kit.icon(icon, x + this.kit.u(12.0F), y + (h - this.kit.u(20.0F)) / 2.0F, 20.0F, on ? this.kit.acc : MenuLook.mix(1894970357, -855051, lit));
      this.kit.fitMid(label, x + this.kit.u(44.0F), y, h, 14.0F, false, on ? -855051 : MenuLook.mix(-1275923467, -855051, lit), width - this.kit.u(52.0F));
      this.kit.hit(name, x, y, width, h, action);
      return y + h;
   }

   private float divider(float x, float y, float width) {
      this.kit.rect(x + this.kit.u(12.0F), y + this.kit.u(8.0F), width - this.kit.u(24.0F), this.kit.line(1.0F), 352321535);
      return y + this.kit.u(16.0F);
   }

   private float caption(String text, float x, float y) {
      this.kit.caption(text, x + this.kit.u(12.0F), y + this.kit.u(10.0F));
      return y + this.kit.u(32.0F);
   }

   void dock(float centreX, float y) {
      String[][] items = new String[][]{{"apps-2", Lang.tr("vw.dock.modules")}, {"drag-move-2", Lang.tr("vw.dock.hud")}, {"fire", Lang.tr("vw.milli.title")}};
      boolean modules = this.w.view == VisualsWindow.View.MODULES || this.w.view == VisualsWindow.View.PRESETS;
      boolean[] on = new boolean[]{modules, false, this.w.milliOpen};
      Runnable[] actions = new Runnable[]{() -> {
         if (this.w.section == null) {
            this.w.section(VisualsWindow.Section.VISUALS);
         } else {
            this.w.section(this.w.section);
         }

         UiSounds.tab();
      }, () -> this.w.menu.host().showEditor(), () -> {
         this.w.milli(!this.w.milliOpen);
         UiSounds.tab();
      }};
      float pad = this.kit.u(4.0F);
      float bh = this.kit.u(36.0F);
      float[] widths = new float[items.length];
      float total = pad * 2.0F;

      for (int i = 0; i < items.length; i++) {
         widths[i] = this.kit.u(52.0F) + this.kit.width(items[i][1], 14.0F, true);
         total += widths[i] + (i > 0 ? this.kit.u(4.0F) : 0.0F);
      }

      float playerW = this.kit.u(240.0F);
      total += this.kit.u(4.0F) + playerW;
      float x = centreX - total / 2.0F;
      float h = this.kit.u(44.0F);
      this.kit.panel(x, y, total, h, -233828075);
      float bx = x + pad;

      for (int i = 0; i < items.length; i++) {
         String name = "vw:dock:" + i;
         float lit = this.kit.lit(name, bx, y + pad, widths[i], bh);
         if (on[i]) {
            this.kit.plate(bx, y + pad, widths[i], bh, 5.0F, this.kit.accA(0.2F));
         } else if (lit > 0.01F) {
            this.kit.plate(bx, y + pad, widths[i], bh, 5.0F, MenuLook.mix(16777215, 251658239, lit));
         }

         int ink = on[i] ? -855051 : MenuLook.mix(-1275923467, -855051, lit);
         this.kit.icon(items[i][0], bx + this.kit.u(12.0F), y + pad + (bh - this.kit.u(16.0F)) / 2.0F, 16.0F, on[i] ? this.kit.acc : ink);
         this.kit.textMid(items[i][1], bx + this.kit.u(36.0F), y + pad, bh, 14.0F, true, ink);
         this.kit.hit(name, bx, y + pad, widths[i], bh, actions[i]);
         bx += widths[i] + this.kit.u(4.0F);
      }

      this.player(bx, y + pad, playerW, bh);
   }

   private void player(float x, float y, float width, float h) {
      MediaState state = Media.state();
      boolean known = state != null && state.title != null && !state.title.isEmpty();
      String name = "vw:dock:music";
      float bs = this.kit.u(28.0F);
      float textRoom = width - this.kit.u(52.0F) - (known ? bs + this.kit.u(4.0F) : 0.0F);
      float lit = this.kit.lit(name, x, y, width - (known ? bs + this.kit.u(4.0F) : 0.0F), h);
      boolean open = this.w.view == VisualsWindow.View.MUSIC;
      if (open) {
         this.kit.plate(x, y, width, h, 5.0F, this.kit.accA(0.2F));
      } else if (lit > 0.01F) {
         this.kit.plate(x, y, width, h, 5.0F, MenuLook.mix(16777215, 251658239, lit));
      }

      float cs = this.kit.u(24.0F);
      float cx = x + this.kit.u(12.0F);
      float cy = y + (h - cs) / 2.0F;
      int ink = open ? -855051 : MenuLook.mix(-1275923467, -855051, lit);
      if (known && state.hasCover()) {
         Gfx.image(this.kit.c, "vw.dock.cover." + state.coverKey, state.cover, state.coverSize, state.coverSize, cx, cy, cs, cs);
      } else {
         this.kit.icon("music-2", cx + this.kit.u(4.0F), cy + this.kit.u(4.0F), 16.0F, open ? this.kit.acc : ink);
      }

      String text = known ? (state.artist != null && !state.artist.isEmpty() ? state.title + " — " + state.artist : state.title) : Lang.tr("vw.music");
      this.kit.textMid(this.kit.fit(text, 13.0F, true, textRoom), cx + cs + this.kit.u(8.0F), y, h, 13.0F, true, ink);
      this.kit.hit(name, x, y, width - (known ? bs + this.kit.u(4.0F) : 0.0F), h, () -> {
         this.w.music();
         UiSounds.tab();
      });
      if (known) {
         this.kit
            .iconButton(
               "vw:dock:play", x + width - bs - this.kit.u(4.0F), y + (h - bs) / 2.0F, 28.0F, state.playing ? "pause" : "play", 16.0F, false, Media::toggle
            );
      }
   }

   private void milliButton(float x, float y, float s) {
      String name = "vw:head:milli";
      float lit = this.kit.lit(name, x, y, s, s);
      if (this.w.milliOpen || lit > 0.01F) {
         this.kit.plate(x, y, s, s, 5.0F, this.w.milliOpen ? this.kit.accA(0.2F) : MenuLook.mix(16777215, 251658239, lit));
      }

      MilliFlame flame = MilliFlame.get();
      float cell = this.kit.u(22.0F) / Math.max(1, flame.height);
      float fw = flame.width * cell;
      this.kit.c.clip(Math.round(x), Math.round(y), Math.round(x + s), Math.round(y + s));
      flame.draw(this.kit.c, this.w.milli.milliState(), x + (s - fw) / 2.0F, y + (s - this.kit.u(22.0F)) / 2.0F, cell, this.kit.now);
      this.kit.c.unclip();
      this.kit.hit(name, x, y, s, s, () -> {
         this.w.milli(!this.w.milliOpen);
         UiSounds.tab();
      });
   }

   void toast(float centreX, float bottom, long now) {
      if (this.w.toast != null) {
         long age = now - this.w.toastAt;
         if (age > this.w.toastFor + 200L) {
            this.w.toast = null;
            this.w.toastUndo = null;
         } else {
            float alpha = age < 150L ? (float)age / 150.0F : (age > this.w.toastFor ? 1.0F - (float)(age - this.w.toastFor) / 200.0F : 1.0F);
            float lift = this.kit.u(6.0F) * (1.0F - Math.min(1.0F, (float)age / 150.0F));
            Gfx.pushAlpha(Math.max(0.0F, alpha));

            try {
               float ts = 13.0F;
               float tw = this.kit.width(this.w.toast, ts, false);
               float bw = 0.0F;
               if (this.w.toastUndo != null) {
                  bw = this.kit.width(this.w.toastAction, 12.0F, true) + this.kit.u(24.0F);
               }

               float h = this.kit.u(44.0F);
               float width = this.kit.u(14.0F) + tw + (bw > 0.0F ? this.kit.u(12.0F) + bw : 0.0F) + this.kit.u(8 + (bw > 0.0F ? 0 : 6));
               float x = centreX - width / 2.0F;
               float y = bottom - h + lift;
               this.kit.plate(x, y + this.kit.u(4.0F), width, h, 5.0F, 1711276032);
               this.kit.plate(x, y, width, h, 5.0F, -15263715);
               this.kit.ring(x, y, width, h, 5.0F, 1.0F, -13355457);
               this.kit.textMid(this.w.toast, x + this.kit.u(14.0F), y, h, ts, false, -855051);
               if (this.w.toastUndo != null) {
                  Runnable undo = this.w.toastUndo;
                  this.kit
                     .button(
                        "vw:toast:undo", x + width - this.kit.u(8.0F) - bw, y + (h - this.kit.u(28.0F)) / 2.0F, bw, 28.0F, null, this.w.toastAction, 1, () -> {
                           undo.run();
                           this.w.toast = null;
                           this.w.toastUndo = null;
                           UiSounds.close();
                        }
                     );
               }
            } finally {
               Gfx.popAlpha();
            }
         }
      }
   }
}
