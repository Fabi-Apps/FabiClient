package net.millida.core.hud.view;

import java.util.HashMap;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.LineIcons;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Remix;
import net.millida.core.hud.gfx.Type;

final class MenuPixels {
   static final int ACC = -10566067;
   private static final Map<String, String> PX = new HashMap<>();

   private MenuPixels() {
   }

   static void icon(HudCanvas canvas, String name, float x, float y, float box, int tint) {
      int scale = Math.max(1, canvas.guiScale());
      String px = PX.get(name);
      int side = px == null ? 0 : PxArt.side(px);
      if (side > 0) {
         int dots = Math.max(1, Math.round(box * scale / side));
         float size = (float)(dots * side) / scale;
         PxArt.icon(canvas, px, snap(canvas, x + (box - size) / 2.0F), snap(canvas, y + (box - size) / 2.0F), size, true, tint);
      } else {
         float size = (float)Math.max(1, Math.round(box * scale)) / scale;
         LineIcons.draw(canvas, name, snap(canvas, x + (box - size) / 2.0F), snap(canvas, y + (box - size) / 2.0F), size, tint);
      }
   }

   static void moduleIcon(HudCanvas canvas, String moduleId, float x, float y, float box, int tint) {
      String remix = Remix.module(moduleId);
      if (remix != null && Remix.has(remix) && Type.smooth(canvas)) {
         Remix.draw(canvas, remix, snap(canvas, x), snap(canvas, y), box, tint);
      } else {
         int scale = Math.max(1, canvas.guiScale());
         int side = PxArt.moduleSide(moduleId);
         float size = side > 0 ? (float)(Math.max(1, Math.round(box * scale / side)) * side) / scale : (float)Math.round(box * scale) / scale;
         PxArt.moduleMono(canvas, moduleId, snap(canvas, x + (box - size) / 2.0F), snap(canvas, y + (box - size) / 2.0F), size, tint);
      }
   }

   static float mid(HudCanvas canvas, float top, float height, float size) {
      return snap(canvas, top + height / 2.0F - Type.figureMiddle(canvas, Type.Face.REGULAR, size));
   }

   static float snap(HudCanvas canvas, float value) {
      int scale = Math.max(1, canvas.guiScale());
      return (float)Math.round(value * scale) / scale;
   }

   static {
      String[] pairs = new String[]{
         "grid",
         "grid",
         "sparkle",
         "sparkle",
         "hud",
         "monitor",
         "wrench",
         "hammer",
         "zap",
         "zap",
         "star",
         "star",
         "star-fill",
         "star",
         "shirt",
         "shirt",
         "replay",
         "rewind",
         "pin",
         "map",
         "users",
         "users",
         "mic",
         "mic",
         "music",
         "music",
         "gear",
         "settings",
         "sliders",
         "list",
         "layers",
         "folder",
         "swords",
         "sword",
         "lock",
         "lock",
         "undo",
         "restart",
         "share",
         "link",
         "edit",
         "edit",
         "paste",
         "copy",
         "download",
         "download",
         "plus",
         "plus",
         "gauge",
         "zap",
         "snow",
         "moon",
         "palette",
         "brush",
         "play",
         "play",
         "pause",
         "pause",
         "next",
         "skip-fwd",
         "prev",
         "skip-back",
         "dots",
         "dots",
         "move",
         "maximize",
         "image",
         "image",
         "list",
         "list"
      };

      for (int i = 0; i < pairs.length; i += 2) {
         PX.put(pairs[i], pairs[i + 1]);
      }
   }
}
