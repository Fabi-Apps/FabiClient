package net.millida.core.hud.modules.impl.hud;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;
import net.millida.core.hud.theme.Theme;

@ModuleInfo(
   id = "watermark",
   name = "Плашка Millida",
   description = "Логотип, FPS, пинг и время в углу",
   category = HudCategory.INFO,
   group = HudGroup.HUD,
   enabled = false,
   at = {Anchor.TOP_LEFT},
   x = 2,
   y = 2
)
public final class Watermark extends HudModule {
   static final String BRAND = "Millida";
   static final float TEXT = 9.0F;
   static final int PAD = 6;
   static final int EDGE = 2;
   static final int MARK = 12;
   static final int HEIGHT = 20;
   static final int ICON = 8;
   static final int ICON_GAP = 3;
   static final int GAP = 5;
   static final int BAR = 9;
   static final int ROW = 11;
   static final int LINE_MARK = 8;
   static final int LINE_GAP = 4;
   static final int MAX_WIDTH = 190;
   static final int SERVER_MIN = 24;
   static final String ELLIPSIS = "…";
   private final ModeSetting<Watermark.Look> look = this.mode("look", "Вид", Watermark.Look.class, Watermark.Look.LINE);
   private final BoolSetting logo = this.bool("logo", "Логотип", true);
   private final BoolSetting fps = this.bool("fps", "FPS", true);
   private final BoolSetting ping = this.bool("ping", "Пинг", true);
   private final BoolSetting clock = this.bool("clock", "Время", true);
   private final BoolSetting server = this.bool("server", "Сервер", false);
   private final SimpleDateFormat minutes = new SimpleDateFormat("HH:mm", Locale.ROOT);
   private long clockMinute = Long.MIN_VALUE;
   private String clockText = "";

   List<Watermark.Part> items(HudContext context) {
      List<Watermark.Part> parts = this.all(context);
      if (context.canvas == null) {
         return parts;
      } else {
         float base = this.brandWidth(context);
         float used = base;

         for (Watermark.Part part : parts) {
            used += this.partWidth(context, part);
         }

         int room = 190 - this.frame(context);

         while (used > room && !parts.isEmpty()) {
            Watermark.Part last = parts.get(parts.size() - 1);
            float without = used - this.partWidth(context, last);
            if (last.icon == 57621) {
               float left = room - without - this.partWidth(context, new Watermark.Part(last.icon, "", ""));
               if (left >= 24.0F) {
                  parts.set(parts.size() - 1, new Watermark.Part(last.icon, this.fit(context, last.value, left), ""));
                  break;
               }
            }

            parts.remove(parts.size() - 1);
            used = without;
         }

         return parts;
      }
   }

   List<Watermark.Part> all(HudContext context) {
      List<Watermark.Part> parts = new ArrayList<>();
      if (this.fps.get(context)) {
         int frames = context.hud.fps();
         if (frames > 0 || context.preview) {
            parts.add(new Watermark.Part(57633, String.valueOf(frames > 0 ? frames : 144), " FPS"));
         }
      }

      if (this.ping.get(context)) {
         int delay = context.game.ping;
         if (delay != Integer.MIN_VALUE && context.game.server != null) {
            parts.add(new Watermark.Part(57400, String.valueOf(delay), " ms"));
         } else if (context.preview) {
            parts.add(new Watermark.Part(57400, "32", " ms"));
         }
      }

      if (this.clock.get(context)) {
         parts.add(new Watermark.Part(57824, this.time(context.now), ""));
      }

      if (this.server.get(context)) {
         String address = context.game.server != null ? context.game.server : (context.preview ? "mcru.me" : null);
         if (address != null) {
            parts.add(new Watermark.Part(57621, address, ""));
         }
      }

      return parts;
   }

   List<String> parts(HudContext context) {
      List<String> texts = new ArrayList<>();

      for (Watermark.Part part : this.items(context)) {
         texts.add(part.text());
      }

      return texts;
   }

   String time(long now) {
      long minute = Math.floorDiv(now, 60000L);
      if (minute != this.clockMinute) {
         this.clockMinute = minute;
         this.clockText = this.minutes.format(new Date(now));
      }

      return this.clockText;
   }

   boolean compact(HudContext context) {
      return this.look.get(context) == Watermark.Look.LINE;
   }

   float partWidth(HudContext context, Watermark.Part part) {
      return this.compact(context)
         ? 9 + context.width(part.value + part.unit)
         : 22.0F + Plates.labelWidth(context, part.value, 9.0F, true) + Plates.labelWidth(context, part.unit, 9.0F, false);
   }

   float brandWidth(HudContext context) {
      return this.compact(context)
         ? (this.logo.get(context) ? 11 : 0) + context.width("Millida")
         : this.markRoom(context) + Plates.labelWidth(context, "Millida", 9.0F, true);
   }

   int frame(HudContext context) {
      return this.compact(context) ? 8 : this.left(context) + 6;
   }

   String fit(HudContext context, String text, float width) {
      if (!this.compact(context)) {
         return Plates.fit(context, text, 9.0F, true, width);
      } else if (context.width(text) <= width) {
         return text;
      } else {
         String cut = text;

         while (cut.length() > 1 && context.width(cut + "…") > width) {
            cut = cut.substring(0, cut.length() - 1);
         }

         return cut + "…";
      }
   }

   int markRoom(HudContext context) {
      return this.logo.get(context) ? 16 : 0;
   }

   int left(HudContext context) {
      Watermark.Look shown = this.look.get(context);
      return shown == Watermark.Look.LINE ? 0 : 6 + (shown == Watermark.Look.PIXEL ? 2 : 0);
   }

   @Override
   public int[] measure(HudContext context) {
      float content = this.brandWidth(context);

      for (Watermark.Part part : this.items(context)) {
         content += this.partWidth(context, part);
      }

      int width = Math.min(190, this.frame(context) + (int)Math.ceil(content));
      if (this.compact(context)) {
         return new int[]{width, 11};
      } else {
         int height = 20 + (this.look.get(context) == Watermark.Look.STRIP ? 2 : 0);
         return new int[]{width, height};
      }
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      if (this.compact(context)) {
         this.drawLine(context, width, height);
      } else {
         Watermark.Look shown = this.look.get(context);
         int accent = context.theme.accentColor() | 0xFF000000;
         int muted = Plates.muted(context);
         int top = 0;
         if (shown != Watermark.Look.LINE) {
            context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
            int cut = Math.round(Theme.plateCut(width, height));
            if (shown == Watermark.Look.PIXEL) {
               Gfx.rect(context.canvas, 1.0F, cut, 2.0F, height - cut * 2, accent);
            } else {
               Gfx.rect(context.canvas, cut, 1.0F, width - cut * 2, 2.0F, accent);
               top = 2;
            }
         }

         float x = this.left(context);
         float middle = top + (height - top) / 2.0F;
         float textY = middle - 5.4F;
         if (this.logo.get(context)) {
            Brand.draw(context.canvas, Brand.of(context.hud.plus() && !context.hud.promo()), x, middle - 6.0F, 12.0F);
            x += 16.0F;
         }

         context.theme.label(context.canvas, "Millida", x, textY, 9.0F, true, accent);
         x += Plates.labelWidth(context, "Millida", 9.0F, true);

         for (Watermark.Part part : this.items(context)) {
            Gfx.rect(context.canvas, Math.round(x + 5.0F), Math.round(middle - 4.5F), 1.0F, 9.0F, muted);
            x += 11.0F;
            context.theme.icon(context.canvas, part.icon, x, middle - 4.0F, 8.0F, accent);
            x += 11.0F;
            context.theme.label(context.canvas, part.value, x, textY, 9.0F, true, context.style.textColor);
            x += Plates.labelWidth(context, part.value, 9.0F, true);
            if (!part.unit.isEmpty()) {
               context.theme.label(context.canvas, part.unit, x, textY, 9.0F, false, muted);
               x += Plates.labelWidth(context, part.unit, 9.0F, false);
            }
         }
      }
   }

   private void drawLine(HudContext context, int width, int height) {
      int accent = context.theme.accentColor() | 0xFF000000;
      int muted = Plates.muted(context);
      if (context.style.background) {
         Gfx.rect(context.canvas, 0.0F, 0.0F, width, height, context.style.backgroundColor);
      }

      Gfx.rect(context.canvas, 0.0F, 0.0F, 2.0F, height, accent);
      float x = 5.0F;
      if (this.logo.get(context)) {
         Brand.draw(context.canvas, Brand.of(context.hud.plus() && !context.hud.promo()), x, (height - 8) / 2.0F, 8.0F);
         x += 11.0F;
      }

      context.text("Millida", Math.round(x), 2, accent);
      x += context.width("Millida");

      for (Watermark.Part part : this.items(context)) {
         Gfx.rect(context.canvas, Math.round(x + 4.0F), 2.0F, 1.0F, height - 4, muted);
         x += 9.0F;
         context.text(part.value, Math.round(x), 2);
         x += context.width(part.value);
         if (!part.unit.isEmpty()) {
            context.text(part.unit, Math.round(x), 2, muted);
            x += context.width(part.unit);
         }
      }
   }

   static enum Look implements Labeled {
      LINE("Строка"),
      PIXEL("Пиксель"),
      STRIP("Полоса");

      private final String label;

      private Look(String label) {
         this.label = label;
      }

      @Override
      public String label() {
         return this.label;
      }
   }

   static final class Part {
      final int icon;
      final String value;
      final String unit;

      Part(int icon, String value, String unit) {
         this.icon = icon;
         this.value = value;
         this.unit = unit;
      }

      String text() {
         return this.value + this.unit;
      }
   }
}
