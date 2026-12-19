package net.millida.core.hud.view;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Remix;
import net.millida.core.hud.gfx.Type;

final class VwKit {
   static final int GREEN = -10566067;
   static final int PANEL = -233828075;
   static final int CARD = -15263715;
   static final int POP = -15197921;
   static final int MILLI_BG = -15658474;
   static final int CTL = 251658239;
   static final int CTL_H = 402653183;
   static final int ROW = 134217727;
   static final int ROW_H = 234881023;
   static final int ROW_ON = 301989887;
   static final int CARD_BG = 167772159;
   static final int CARD_H = 251658239;
   static final int WELL = 1191182336;
   static final int LINE = 301989887;
   static final int DIVIDER = 352321535;
   static final int T1 = -855051;
   static final int T2 = -1275923467;
   static final int T3 = 1894970357;
   static final int T4 = 1173550069;
   static final int BAD = -42406;
   static final int BAD_TEXT = -30070;
   static final int RISK = -20434;
   static final int BLUE = -11688961;
   static final int BTN2 = -14473940;
   static final int BTN2_H = -13947595;
   static final int BTN2_RING = -13881802;
   static final int BTN2_SOLE = -15461094;
   static final int EDGE = -13355457;
   static final int SELECTED = -14276560;
   static final int DIM = -1643837943;
   static final int SOLE = 1929379840;
   static final int SHADOW = 1711276032;
   static final int FOCUS = -1;
   static final float CUT_SMALL = 3.0F;
   static final float CUT = 5.0F;
   static final float CUT_PANEL = 10.0F;
   static final int ACCENT = 0;
   static final int SECOND = 1;
   static final int QUIET = 2;
   static volatile Runnable overlayHook;
   final HudMenu menu;
   HudCanvas c;
   MenuLook look;
   int mx;
   int my;
   long now;
   int acc = -10566067;
   int accHi;
   int accLo;
   int accInk;
   private static final Map<String, String> FALLBACK = new HashMap<>();

   VwKit(HudMenu menu) {
      this.menu = menu;
      this.accent(-10566067);
   }

   void begin(HudCanvas canvas, MenuLook look, int mouseX, int mouseY, long now) {
      this.c = canvas;
      this.look = look;
      this.mx = mouseX;
      this.my = mouseY;
      this.now = now;
      this.accent(MenuLook.ACCENT);
   }

   void accent(int argb) {
      this.acc = argb | 0xFF000000;
      this.accHi = MenuLook.mix(this.acc, -1, 0.16F);
      this.accLo = MenuLook.mix(this.acc, -16777216, 0.22F);
      this.accInk = this.acc == -10566067 ? -16050167 : ink(this.acc);
   }

   static int ink(int argb) {
      double l = luminance(argb);
      double dark = (l + 0.05) / (luminance(-16053232) + 0.05);
      double light = 1.05 / (l + 0.05);
      return dark >= light ? -16053232 : -1;
   }

   static double luminance(int argb) {
      return 0.2126 * channel(argb >> 16 & 0xFF) + 0.7152 * channel(argb >> 8 & 0xFF) + 0.0722 * channel(argb & 0xFF);
   }

   private static double channel(int value) {
      double v = value / 255.0;
      return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
   }

   int accA(float alpha) {
      return Math.round(Math.max(0.0F, Math.min(1.0F, alpha)) * 255.0F) << 24 | this.acc & 16777215;
   }

   float u(float px) {
      return this.look.u(px);
   }

   float k() {
      return this.look.k;
   }

   float snap(float value) {
      int scale = Math.max(1, this.c.guiScale());
      return (float)Math.round(value * scale) / scale;
   }

   float line(float px) {
      return Math.max(1.0F / Math.max(1, this.c.guiScale()), this.u(px));
   }

   boolean over(float x, float y, float w, float h) {
      return Hits.over(this.mx, this.my, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
   }

   float lit(String key, float x, float y, float w, float h) {
      return this.menu.hover(key, this.over(x, y, w, h), this.now);
   }

   float lit(String key, boolean over) {
      return this.menu.hover(key, over, this.now);
   }

   float to(String key, float target) {
      return this.menu.motion().to(key, target, this.now);
   }

   float to(String key, float target, long millis) {
      return this.menu.motion().to(key, target, this.now, millis);
   }

   void hit(String name, float x, float y, float w, float h, Runnable action) {
      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
      this.menu.hits().name(name);
   }

   void hit(String name, float x, float y, float w, float h, Hits.Action action) {
      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
      this.menu.hits().name(name);
   }

   void hitUnder(int mark, String name, float x, float y, float w, float h, Hits.Action action) {
      this.menu.hits().addAt(mark, Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
      this.menu.hits().nameAt(mark, name);
   }

   int mark() {
      return this.menu.hits().size();
   }

   void block(float x, float y, float w, float h) {
      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), () -> {});
   }

   void plate(float x, float y, float w, float h, float cut, int argb) {
      Gfx.notch(this.c, x, y, w, h, this.u(cut), argb);
   }

   void plate(float x, float y, float w, float h, float cut, int argb, int square) {
      Gfx.notch(this.c, x, y, w, h, this.u(cut), argb, square);
   }

   void ring(float x, float y, float w, float h, float cut, float thickness, int argb) {
      Gfx.notchRing(this.c, x, y, w, h, this.u(cut), Math.max(this.u(thickness), 1.0F / Math.max(1, this.c.guiScale())), argb);
   }

   void rect(float x, float y, float w, float h, int argb) {
      Gfx.rect(this.c, x, y, w, h, argb);
   }

   void panel(float x, float y, float w, float h, int argb) {
      this.plate(x, y + this.u(6.0F), w, h, 10.0F, 1711276032);
      this.plate(x, y, w, h, 10.0F, argb);
   }

   static Type.Face face(boolean bold) {
      return bold ? Type.Face.BOLD : Type.Face.REGULAR;
   }

   float width(String text, float px, boolean bold) {
      return Type.width(this.c, text, face(bold), this.u(px));
   }

   String fit(String text, float px, boolean bold, float room) {
      return Type.fit(this.c, text, face(bold), this.u(px), Math.max(0.0F, room));
   }

   float text(String text, float x, float y, float px, boolean bold, int argb) {
      return Type.draw(this.c, text, this.snap(x), this.snap(y), face(bold), this.u(px), argb);
   }

   float spacedWidth(String text, float px, float spacing) {
      float w = 0.0F;

      for (int i = 0; i < text.length(); i++) {
         w += this.width(String.valueOf(text.charAt(i)), px, true) + (i < text.length() - 1 ? this.u(px * spacing) : 0.0F);
      }

      return w;
   }

   float spacedMid(String text, float x, float boxY, float boxH, float px, float spacing, int argb) {
      float cx = x;
      float y = MenuPixels.mid(this.c, boxY, boxH, this.u(px));

      for (int i = 0; i < text.length(); i++) {
         String ch = String.valueOf(text.charAt(i));
         Type.draw(this.c, ch, this.snap(cx), y, face(true), this.u(px), argb);
         cx += this.width(ch, px, true) + this.u(px * spacing);
      }

      return cx - x;
   }

   float textMid(String text, float x, float boxY, float boxH, float px, boolean bold, int argb) {
      return Type.draw(this.c, text, this.snap(x), MenuPixels.mid(this.c, boxY, boxH, this.u(px)), face(bold), this.u(px), argb);
   }

   float fitMid(String text, float x, float boxY, float boxH, float px, boolean bold, int argb, float room) {
      return this.textMid(this.fit(text, px, bold, room), x, boxY, boxH, px, bold, argb);
   }

   float textCentre(String text, float centreX, float y, float px, boolean bold, int argb) {
      return this.text(text, centreX - this.width(text, px, bold) / 2.0F, y, px, bold, argb);
   }

   float caption(String text, float x, float y) {
      return this.text(text.toUpperCase(Locale.ROOT), x, y, 11.5F, true, 1173550069);
   }

   void icon(String name, float x, float y, float box, int argb) {
      float size = this.u(box);
      if (Remix.has(name) && Type.smooth(this.c)) {
         Remix.draw(this.c, name, this.snap(x), this.snap(y), size, argb);
      } else {
         String own = FALLBACK.get(name);
         MenuPixels.icon(this.c, own != null ? own : name, x, y, size, argb);
      }
   }

   float button(String name, float x, float y, float h, String icon, String label, int kind, Runnable action) {
      float size = h >= 32.0F ? 14.0F : (h >= 30.0F ? 13.0F : 12.5F);
      float pad = h >= 32.0F ? 14.0F : 12.0F;
      float is = h >= 32.0F ? 16.0F : 15.0F;
      float tw = label == null ? 0.0F : this.width(label, size, true);
      float w = this.u(pad * 2.0F) + tw + (icon == null ? 0.0F : this.u(is) + (label == null ? 0.0F : this.u(8.0F)));
      if (label == null) {
         w = this.u(h);
      }

      return this.button(name, x, y, w, h, icon, label, kind, action);
   }

   float button(String name, float x, float y, float w, float h, String icon, String label, int kind, Runnable action) {
      float bh = this.u(h);
      float lit = this.lit(name, x, y, w, bh);
      boolean down = lit > 0.5F && this.menu.mouseDown();
      float press = down ? this.u(1.0F) : 0.0F;
      int ink;
      if (kind == 0) {
         this.plate(x, y + this.u(3.0F), w, bh, 5.0F, 1929379840);
         this.plate(x, y + press, w, bh, 5.0F, MenuLook.mix(this.acc, this.accHi, lit));
         ink = this.accInk;
      } else if (kind == 1) {
         this.plate(x, y + this.u(3.0F), w, bh, 5.0F, -15461094);
         this.plate(x, y + press, w, bh, 5.0F, MenuLook.mix(-14473940, -13947595, lit));
         this.ring(x, y + press, w, bh, 5.0F, 1.0F, -13881802);
         ink = -855051;
      } else {
         this.plate(x, y + press, w, bh, 5.0F, MenuLook.mix(251658239, 402653183, lit));
         ink = MenuLook.mix(-1275923467, -855051, lit);
      }

      float size = h >= 32.0F ? 14.0F : (h >= 30.0F ? 13.0F : 12.5F);
      float is = h >= 32.0F ? 16.0F : 15.0F;
      float gap = icon != null && label != null ? this.u(8.0F) : 0.0F;
      float iconW = icon == null ? 0.0F : this.u(is);
      String shown = label == null ? null : this.fit(label, size, true, w - this.u(20.0F) - iconW - gap);
      float tw = shown == null ? 0.0F : this.width(shown, size, true);
      float content = tw + gap + iconW;
      float cx = x + (w - content) / 2.0F;
      if (icon != null) {
         this.icon(icon, cx, y + press + (bh - this.u(is)) / 2.0F, is, ink);
         cx += iconW + gap;
      }

      if (shown != null) {
         this.textMid(shown, cx, y + press, bh, size, true, ink);
      }

      this.hit(name, x, y, w, bh, action);
      return w;
   }

   void iconButton(String name, float x, float y, float s, String icon, float glyph, boolean on, Runnable action) {
      float bs = this.u(s);
      float lit = this.lit(name, x, y, bs, bs);
      if (lit > 0.01F) {
         this.plate(x, y, bs, bs, 5.0F, MenuLook.mix(16777215, 251658239, lit));
      }

      this.icon(icon, x + (bs - this.u(glyph)) / 2.0F, y + (bs - this.u(glyph)) / 2.0F, glyph, on ? this.acc : MenuLook.mix(1894970357, -855051, lit));
      this.hit(name, x, y, bs, bs, action);
   }

   void cross(String name, float x, float y, Runnable action) {
      this.iconButton(name, x, y, 32.0F, "close", 16.0F, false, action);
   }

   void toggle(float x, float y, float on) {
      float w = this.u(34.0F);
      float h = this.u(20.0F);
      this.plate(x, y, w, h, 2.0F, MenuLook.mix(-14473940, this.acc, on));
      this.ring(x, y, w, h, 2.0F, 1.0F, MenuLook.mix(-13355457, this.accLo, on));
      float k = this.u(14.0F);
      float kx = x + this.u(3.0F) + this.u(14.0F) * on;
      this.plate(kx, y + this.u(3.0F), k, k, 2.0F, MenuLook.mix(-10657944, -1, on));
   }

   void toggleBig(float x, float y, float on) {
      this.plate(x, y, this.u(40.0F), this.u(22.0F), 2.0F, MenuLook.mix(-13420993, this.acc, on));
      float k = this.u(16.0F);
      float kx = x + this.u(3.0F) + this.u(18.0F) * on;
      float ky = y + this.u(3.0F);
      this.rect(kx, ky, k, k, MenuLook.mix(-6643541, -1, on));
      this.rect(kx, ky + k - this.u(2.0F), k, this.u(2.0F), 1073741824);
   }

   void toggleBigLocked(float x, float y) {
      this.plate(x, y, this.u(40.0F), this.u(22.0F), 2.0F, -2144127425);
      this.rect(x + this.u(3.0F), y + this.u(3.0F), this.u(16.0F), this.u(16.0F), 1939513515);
   }

   void toggleLocked(float x, float y) {
      this.plate(x, y, this.u(34.0F), this.u(20.0F), 2.0F, -2145180368);
      this.ring(x, y, this.u(34.0F), this.u(20.0F), 2.0F, 1.0F, -2144061889);
      this.plate(x + this.u(3.0F), y + this.u(3.0F), this.u(14.0F), this.u(14.0F), 2.0F, 1935499112);
   }

   float tab(String name, float x, float y, float h, String label, boolean on, Runnable action) {
      float size = 14.0F;
      float w = this.width(label, size, true) + this.u(24.0F);
      float bh = this.u(h);
      float lit = this.lit(name, x, y, w, bh);
      if (on) {
         this.plate(x, y, w, bh, 5.0F, 402653183);
      } else if (lit > 0.01F) {
         this.plate(x, y, w, bh, 5.0F, MenuLook.mix(16777215, 251658239, lit));
      }

      this.textMid(label, x + this.u(12.0F), y, bh, size, true, on ? -855051 : MenuLook.mix(1894970357, -1275923467, lit));
      this.hit(name, x, y, w, bh, action);
      return w;
   }

   float chip(String name, float x, float y, float h, String label, boolean on, Runnable action) {
      float size = 13.0F;
      float w = this.width(label, size, true) + this.u(20.0F);
      float bh = this.u(h);
      float lit = this.lit(name, x, y, w, bh);
      this.plate(x, y, w, bh, 5.0F, on ? this.accA(0.18F) : MenuLook.mix(251658239, 402653183, lit));
      if (on) {
         this.ring(x, y, w, bh, 5.0F, 1.0F, this.accA(0.6F));
      }

      this.textMid(label, x + this.u(10.0F), y, bh, size, true, on ? this.accHi : MenuLook.mix(-1275923467, -855051, lit));
      this.hit(name, x, y, w, bh, action);
      return w;
   }

   float key(String name, float right, float y, float h, String text, boolean waiting, boolean taken, Runnable action) {
      float size = 12.0F;
      float w = Math.max(this.u(28.0F), this.width(text, size, true) + this.u(16.0F));
      float x = right - w;
      float bh = this.u(h);
      float lit = this.lit(name, x, y, w, bh);
      int fill = waiting ? this.accA(0.2F) : (taken ? -12968158 : MenuLook.mix(-14276560, -13750215, lit));
      this.plate(x, y + this.u(2.0F), w, bh, 3.0F, -15461094);
      this.plate(x, y, w, bh, 3.0F, fill);
      if (taken) {
         this.ring(x, y, w, bh, 3.0F, 1.0F, -42406);
      }

      this.textMid(text, x + (w - this.width(text, size, true)) / 2.0F, y, bh, size, true, waiting ? this.accHi : (taken ? -30070 : -855051));
      this.hit(name, x, y, w, bh, action);
      return w;
   }

   float badge(String text, float x, float y, int fill, int ink) {
      float size = 11.0F;
      float w = this.width(text, size, true) + this.u(12.0F);
      float h = this.u(20.0F);
      this.plate(x, y, w, h, 3.0F, fill);
      this.textMid(text, x + this.u(6.0F), y, h, size, true, ink);
      return w;
   }

   void scrollBar(float x, float top, float height, int scroll, int scrollMax, float content) {
      if (scrollMax > 0) {
         float thumb = Math.max(this.u(24.0F), height * height / Math.max(1.0F, content));
         float y = top + (height - thumb) * scroll / scrollMax;
         this.rect(x, y, this.u(3.0F), thumb, -13355457);
      }
   }

   void caret(float x, float boxY, float boxH, float px) {
      if (this.now / 500L % 2L == 0L) {
         float size = this.u(px);
         this.rect(x + this.u(1.0F), MenuPixels.mid(this.c, boxY, boxH, size), this.u(1.5F), size * 1.2F, -855051);
      }
   }

   String tail(String text, float room, float px) {
      if (this.width(text, px, false) <= room) {
         return text;
      } else {
         String cut = text;

         while (cut.length() > 1 && this.width("…" + cut, px, false) > room) {
            cut = cut.substring(1);
         }

         return "…" + cut;
      }
   }

   static {
      String[] pairs = new String[]{
         "close",
         "x",
         "add",
         "plus",
         "arrow-down-s",
         "chev-d",
         "arrow-right-s",
         "chev-r",
         "arrow-up-s",
         "arrow-up",
         "magic",
         "sparkle",
         "sparkling-2",
         "sparkle",
         "computer",
         "hud",
         "tools",
         "wrench",
         "speed-up",
         "zap",
         "group",
         "users",
         "music-2",
         "music",
         "movie-2",
         "replay",
         "map-pin",
         "pin",
         "settings-3",
         "gear",
         "equalizer",
         "sliders",
         "layout-grid",
         "grid",
         "layout-row",
         "list",
         "layout-masonry",
         "image",
         "arrow-up-down",
         "list",
         "restart",
         "undo",
         "file-copy",
         "copy",
         "folder",
         "folder",
         "apps-2",
         "grid",
         "drag-move-2",
         "move",
         "fire",
         "sparkle",
         "volume-up",
         "music",
         "volume-mute",
         "music",
         "pencil",
         "edit",
         "clipboard",
         "paste",
         "corner-down-left",
         "chev-r",
         "arrow-go-back",
         "undo",
         "skip-back",
         "prev",
         "skip-forward",
         "next",
         "sword",
         "swords",
         "boxing",
         "swords",
         "snowflake",
         "snow",
         "live",
         "palette",
         "layout-2",
         "grid"
      };

      for (int i = 0; i < pairs.length; i += 2) {
         FALLBACK.put(pairs[i], pairs[i + 1]);
      }
   }
}
