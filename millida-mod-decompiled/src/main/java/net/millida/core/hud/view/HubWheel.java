package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.visual.ping.PingAim;
import net.millida.core.hud.visual.ping.Pings;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

public final class HubWheel {
   static final float SIZE = 520.0F;
   static final float OUTER = 250.0F;
   static final float INNER = 118.0F;
   static final float CENTRE = 98.0F;
   static final float LABEL = 184.0F;
   static final float STROKE = 3.0F;
   static final float DEAD_ZONE = 60.0F;
   static final int PIXELS = 256;
   static final int SEGMENT_FILL = -535094241;
   static final int CENTRE_FILL = -15461097;
   static final String[] IDS = new String[]{"enemy", "danger", "help", "attack", "retreat", "loot"};
   static final String[] ICONS = new String[]{"zap", "alert", "heart", "flag", "arrow-l", "box"};
   static final int[] COLOURS = new int[]{-1750963, -18432, -34136, -30148, -11563521, -10566067};
   private static final HubWheel SHARED = new HubWheel();
   private static volatile boolean overGame;
   private static final int[][] RINGS = new int[IDS.length + 1][];
   private static final int[][] ACCENT_RINGS = new int[IDS.length + 1][];
   private boolean open;
   private boolean hold;
   private int selected = -1;
   private float angle;

   public static HubWheel shared() {
      return SHARED;
   }

   public static void overGame(boolean value) {
      overGame = value;
   }

   public static boolean overGame() {
      return overGame;
   }

   public synchronized void open(boolean holdToPlace) {
      this.open = true;
      this.hold = holdToPlace;
      this.selected = -1;
   }

   public synchronized boolean isOpen() {
      return this.open;
   }

   public synchronized boolean holding() {
      return this.open && this.hold;
   }

   public synchronized void cancel() {
      this.open = false;
      this.selected = -1;
   }

   public void commit(long now) {
      int chosen;
      synchronized (this) {
         if (!this.open) {
            return;
         }

         this.open = false;
         chosen = this.selected;
         this.selected = -1;
      }

      if (chosen >= 0) {
         place(chosen, now);
      }
   }

   static void place(int index, long now) {
      Hud hud = HudHooks.hud();
      WaypointService service = WaypointHooks.service();
      String scope = service == null ? null : service.scope();
      double[] at = hud == null ? null : PingAim.far(hud.game());
      if (scope != null && at != null) {
         if (Pings.client().add(scope, at[0], at[1], at[2], COLOURS[index], now) != null) {
            UiSounds.equip();
         }
      } else {
         if (hud != null) {
            hud.feed().post(57778, Lang.tr("hub.wheel.nowhere"), "", false);
         }
      }
   }

   public void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
      Hud hud = HudHooks.hud();
      if (hud != null) {
         Theme theme = hud.theme();
         MenuLook.paint(theme);
         MenuLook look = HubView.look(width, height, hud);
         this.draw(canvas, look, width, height, mouseX, mouseY);
      }
   }

   void draw(HudCanvas canvas, MenuLook look, int width, int height, int mouseX, int mouseY) {
      float side = Math.min(look.u(520.0F), Math.min(width, height) * 0.8F);
      float scale = side / 520.0F;
      float cx = width / 2.0F;
      float cy = height / 2.0F - look.u(10.0F);
      int sel;
      float pointer;
      boolean holdNow;
      synchronized (this) {
         float dx = mouseX - cx;
         float dy = mouseY - cy;
         if (Math.sqrt(dx * dx + dy * dy) < 60.0F * scale) {
            this.selected = -1;
         } else {
            this.angle = (float)((Math.toDegrees(Math.atan2(dx, -dy)) + 360.0) % 360.0);
            this.selected = Math.round(this.angle / 60.0F) % IDS.length;
         }

         sel = this.selected;
         pointer = this.angle;
         holdNow = this.hold;
      }

      Gfx.rect(canvas, 0.0F, 0.0F, width, height, 1493567241);
      int[] ring = ring(sel);
      if (!Gfx.image(canvas, "hub.wheel." + sel, ring, 256, 256, cx - side / 2.0F, cy - side / 2.0F, side, side)) {
         Gfx.circle(canvas, cx, cy, 98.0F * scale, -15461097);
      }

      if (sel >= 0) {
         for (int i = -4; i <= 4; i++) {
            double a = Math.toRadians(pointer + i * 4.0F);
            float px = cx + (float)Math.sin(a) * 106.0F * scale;
            float py = cy - (float)Math.cos(a) * 106.0F * scale;
            float dot = Math.max(1.0F, 4.0F * scale);
            Gfx.rect(canvas, px - dot / 2.0F, py - dot / 2.0F, dot, dot, -1);
         }
      }

      for (int i = 0; i < IDS.length; i++) {
         double a = Math.toRadians(i * 60.0);
         float lx = cx + (float)Math.sin(a) * 184.0F * scale;
         float ly = cy - (float)Math.cos(a) * 184.0F * scale;
         float icon = 26.0F * scale;
         PxArt.icon(canvas, ICONS[i], lx - icon / 2.0F, ly - 34.0F * scale, icon, true, -1);
         centred(canvas, Lang.tr("hub.wheel." + IDS[i]), lx, ly - 2.0F * scale, 15.0F * scale, true, -1183762);
         centred(canvas, Lang.tr("hub.wheel.mark"), lx, ly + 17.0F * scale, 11.0F * scale, false, -2131890194);
      }

      if (sel >= 0) {
         float icon = 32.0F * scale;
         PxArt.icon(canvas, ICONS[sel], cx - icon / 2.0F, cy - 44.0F * scale, icon, true, COLOURS[sel]);
         centred(canvas, Lang.tr("hub.wheel." + IDS[sel]), cx, cy - 4.0F * scale, 17.0F * scale, true, -1);
         centred(canvas, Lang.tr("hub.wheel.seen"), cx, cy + 20.0F * scale, 12.0F * scale, false, -2131890194);
      } else {
         centred(canvas, Lang.tr("hub.wheel.cancel"), cx, cy - 12.0F * scale, 17.0F * scale, true, -1);
         centred(canvas, Lang.tr("hub.wheel.aim"), cx, cy + 12.0F * scale, 12.0F * scale, false, -2131890194);
      }

      centred(canvas, Lang.tr(holdNow ? "hub.wheel.release" : "hub.wheel.click"), cx, cy + side / 2.0F + look.u(22.0F), look.u(13.0F), false, -1460801554);
   }

   private static void centred(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int argb) {
      Type.Face face = bold ? Type.Face.BOLD : Type.Face.REGULAR;
      Type.draw(canvas, text, x - Type.width(canvas, text, face, size) / 2.0F, y, face, size, argb);
   }

   static synchronized int[] ring(int selected) {
      int slot = selected + 1;
      if (RINGS[slot] == null) {
         RINGS[slot] = rasterize(selected, 0);
      }

      return RINGS[slot];
   }

   static synchronized int[] accentRing(int selected) {
      int slot = selected + 1;
      if (ACCENT_RINGS[slot] == null) {
         ACCENT_RINGS[slot] = rasterize(selected, -10566067);
      }

      return ACCENT_RINGS[slot];
   }

   static int[] rasterize(int selected) {
      return rasterize(selected, 0);
   }

   static int[] rasterize(int selected, int accent) {
      int[] out = new int[65536];
      float unit = 2.03125F;

      for (int py = 0; py < 256; py++) {
         for (int px = 0; px < 256; px++) {
            float x = (px + 0.5F) * unit - 260.0F;
            float y = (py + 0.5F) * unit - 260.0F;
            float d = (float)Math.sqrt(x * x + y * y);
            out[py * 256 + px] = colour(x, y, d, selected, accent);
         }
      }

      return out;
   }

   private static int colour(float x, float y, float d, int selected, int accent) {
      if (d <= 98.0F) {
         return d >= 95.0F ? -16777216 : -15461097;
      } else if (!(d < 118.0F) && !(d > 250.0F)) {
         float a = (float)((Math.toDegrees(Math.atan2(x, -y)) + 360.0) % 360.0);
         int index = Math.round(a / 60.0F) % IDS.length;
         float off = Math.abs(a - index * 60.0F);
         off = Math.min(off, 360.0F - off);
         if (off > 29.0F) {
            return 0;
         } else {
            float edge = (float)Math.toRadians(29.0F - off) * d;
            if (!(d - 118.0F < 3.0F) && !(250.0F - d < 3.0F) && !(edge < 3.0F)) {
               return index == selected ? (accent != 0 ? accent : COLOURS[index]) : -535094241;
            } else {
               return -16777216;
            }
         }
      } else {
         return 0;
      }
   }
}
