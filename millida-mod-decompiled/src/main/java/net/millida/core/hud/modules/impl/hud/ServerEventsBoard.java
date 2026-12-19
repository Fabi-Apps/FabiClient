package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.events.EventBoard;
import net.millida.core.events.EventHooks;
import net.millida.core.events.EventMarks;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.KeySetting;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "server_events",
   name = "Ивенты сервера",
   description = "Что сервер объявил в чате: ивенты, время и координаты",
   category = HudCategory.INFO,
   group = HudGroup.HUD,
   at = {Anchor.MIDDLE_LEFT},
   x = 2,
   y = 40
)
public final class ServerEventsBoard extends HudModule {
   static final String MARKS = "marks";
   static final String MARK_KEY = "markKey";
   static final String HINTS = "hints";
   private static final int ROW = 11;
   private static final int MIN_WIDTH = 124;
   private static final int MAX_TEXT = 190;
   private static final int SOON = -14249;
   private static final int LIVE = -10566067;
   private static final int DIM = -5723992;
   private final BoolSetting hints = this.bool("hints", "Напоминания без времени", true);
   private final BoolSetting marks = this.bool("marks", "Метка на координатах", false);
   private final KeySetting markKey = this.key("markKey", "Поставить метку");
   private volatile int[] tops = new int[0];
   private volatile List<EventBoard.Entry> shown = new ArrayList<>();

   private List<EventBoard.Entry> entries(HudContext context) {
      long now = System.currentTimeMillis();
      List<EventBoard.Entry> all = EventHooks.entries(now);
      if (all.isEmpty() && context.preview) {
         all = EventBoard.demo(now);
      }

      boolean withHints = this.hints.get(context);
      List<EventBoard.Entry> out = new ArrayList<>();

      for (EventBoard.Entry each : all) {
         if ((withHints || each.state != EventBoard.State.HINT) && out.size() < 5) {
            out.add(each);
         }
      }

      return out;
   }

   @Override
   public boolean visible(HudContext context) {
      return !this.entries(context).isEmpty();
   }

   @Override
   public boolean interactive() {
      return true;
   }

   private static boolean twoRows(EventBoard.Entry entry) {
      return entry.hasCoords || !entry.text.isEmpty();
   }

   @Override
   public int[] measure(HudContext context) {
      int pad = context.theme.padding();
      List<EventBoard.Entry> list = this.entries(context);
      int width = Math.max(124, context.width(Lang.tr("hud.events.title")) + 16);
      int rows = 1;

      for (EventBoard.Entry each : list) {
         rows += twoRows(each) ? 2 : 1;
         width = Math.max(width, context.width(each.name) + 8 + context.width(clock(each, System.currentTimeMillis())));
         width = Math.max(width, context.width(this.second(context, each)));
      }

      return new int[]{Math.min(width, 190) + pad * 2, pad * 2 + rows * 11};
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      context.theme.modulePlate(context.canvas, 0, 0, width, height, context.style);
      int pad = context.theme.padding();
      long now = System.currentTimeMillis();
      context.text(Lang.tr("hud.events.title"), pad, pad + 1, -5723992);
      List<EventBoard.Entry> list = this.entries(context);
      int[] rowTops = new int[list.size()];
      int y = pad + 11;

      for (int i = 0; i < list.size(); i++) {
         EventBoard.Entry each = list.get(i);
         rowTops[i] = y;
         int color = each.state == EventBoard.State.ACTIVE ? -10566067 : (each.state == EventBoard.State.UPCOMING ? -14249 : -5723992);
         context.text(each.name, pad, y + 1, context.style.textColor);
         String time = clock(each, now);
         if (!time.isEmpty()) {
            context.text(time, width - pad - context.width(time), y + 1, color);
         }

         y += 11;
         if (twoRows(each)) {
            context.text(this.second(context, each), pad, y + 1, -5723992);
            y += 11;
         }
      }

      this.tops = rowTops;
      this.shown = list;
   }

   static String clock(EventBoard.Entry entry, long now) {
      long left = entry.remaining(now);
      if (left == -1L) {
         return entry.state == EventBoard.State.ACTIVE ? Lang.tr("hud.events.live") : "";
      } else {
         return format(left);
      }
   }

   static String format(long millis) {
      long seconds = (millis + 999L) / 1000L;
      long hours = seconds / 3600L;
      long minutes = seconds / 60L % 60L;
      long rest = seconds % 60L;
      return hours > 0L ? hours + ":" + two(minutes) + ":" + two(rest) : minutes + ":" + two(rest);
   }

   private static String two(long value) {
      return value < 10L ? "0" + value : String.valueOf(value);
   }

   private String second(HudContext context, EventBoard.Entry entry) {
      if (entry.hasCoords) {
         String where = entry.x + " " + (entry.hasY ? entry.y + " " : "") + entry.z;
         double dx = entry.x + 0.5 - context.game.x;
         double dz = entry.z + 0.5 - context.game.z;
         return context.game.inWorld ? where + "  " + Lang.tr("hud.blocks", Math.round(Math.sqrt(dx * dx + dz * dz))) : where;
      } else {
         String text = entry.text;

         while (text.length() > 8 && context.width(text) > 190) {
            text = text.substring(0, text.length() - 2);
         }

         return text.length() < entry.text.length() ? text + "…" : text;
      }
   }

   private boolean markable(String address, boolean on) {
      return on && EventMarks.allowed(address, EventHooks.data());
   }

   @Override
   public boolean click(HudContext context, int x, int y, int button) {
      if (button == 0 && this.markable(context.game.server, this.marks.get(context))) {
         int[] rowTops = this.tops;
         List<EventBoard.Entry> list = this.shown;

         for (int i = 0; i < rowTops.length && i < list.size(); i++) {
            int bottom = rowTops[i] + (twoRows(list.get(i)) ? 2 : 1) * 11;
            if (y >= rowTops[i] && y < bottom) {
               return list.get(i).hasCoords && EventMarks.place(list.get(i), context.game.server, context.game.y);
            }
         }

         return false;
      } else {
         return false;
      }
   }

   @Override
   public void keyPressed(String optionId) {
      Hud hud = HudHooks.hud();
      if ("markKey".equals(optionId)
         && hud != null
         && HudHooks.active("server_events")
         && this.markable(hud.game().server, HudHooks.bool("server_events", "marks"))) {
         for (EventBoard.Entry each : EventHooks.entries(System.currentTimeMillis())) {
            if (each.hasCoords) {
               EventMarks.place(each, hud.game().server, hud.game().y);
               return;
            }
         }
      }
   }
}
