package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.modules.impl.Plates;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.IntSetting;
import net.millida.core.hud.view.HubNotes;
import net.millida.core.i18n.Lang;

@ModuleInfo(
   id = "sticky_notes",
   name = "Заметки на экране",
   description = "Заметка из приложения «Заметки» с галочками: строка «[ ] дело» — пустая, «[x] дело» — отмечена",
   category = HudCategory.INFO,
   group = HudGroup.HUD,
   at = {Anchor.TOP_LEFT},
   x = 2,
   y = 40
)
public final class StickyNotes extends HudModule {
   static final String TITLE = "hud.notes.title";
   static final String SAMPLE_TITLE = "hud.notes.sample.title";
   static final String[] SAMPLE = new String[]{"hud.notes.sample.1", "hud.notes.sample.2", "hud.notes.sample.3"};
   static final int MAX_TEXT = 200;
   static final int BOX = 7;
   static final int BOX_GAP = 4;
   final BoolSetting header = this.bool("header", "Заголовок", true);
   final BoolSetting sameServer = this.bool("server", "Заметка этого сервера", true);
   final BoolSetting hideDone = this.bool("hide_done", "Прятать отмеченное", false);
   final IntSetting rows = this.slider("rows", "Строк", 3, 20, 1, 8, "");

   static List<StickyNotes.Row> parse(String body, boolean hideDone, int limit) {
      List<StickyNotes.Row> out = new ArrayList<>();
      if (body == null) {
         return out;
      } else {
         for (String raw : body.split("\r?\n")) {
            if (out.size() >= limit) {
               break;
            }

            String line = raw.trim();
            if (line.startsWith("- ") || line.startsWith("* ")) {
               line = line.substring(2).trim();
            }

            if (!line.isEmpty()) {
               StickyNotes.Row row;
               if (!line.startsWith("[ ]") && !line.startsWith("[]")) {
                  if (line.length() >= 3 && line.charAt(0) == '[' && line.charAt(2) == ']' && "xXvVхХ+".indexOf(line.charAt(1)) >= 0) {
                     row = new StickyNotes.Row(line.substring(3).trim(), true, true);
                  } else {
                     row = new StickyNotes.Row(line, false, false);
                  }
               } else {
                  row = new StickyNotes.Row(line.substring(line.indexOf(93) + 1).trim(), true, false);
               }

               if (!row.done || !hideDone) {
                  out.add(row);
               }
            }
         }

         return out;
      }
   }

   private HubNotes.Entry note(HudContext context) {
      return HubNotes.pick(HubNotes.all(), context.game == null ? null : context.game.server, this.sameServer.get(context));
   }

   private String title(HudContext context, HubNotes.Entry note) {
      if (note == null) {
         return Lang.tr("hud.notes.sample.title");
      } else {
         return note.title.trim().isEmpty() ? Lang.tr("hud.notes.title") : note.title.trim();
      }
   }

   private List<StickyNotes.Row> rows(HudContext context, HubNotes.Entry note) {
      int limit = this.rows.get(context);
      if (note != null) {
         return parse(note.body, this.hideDone.get(context), limit);
      } else {
         List<StickyNotes.Row> sample = new ArrayList<>();

         for (int i = 0; i < SAMPLE.length && i < limit; i++) {
            sample.add(new StickyNotes.Row(Lang.tr(SAMPLE[i]), true, i == 0));
         }

         return sample;
      }
   }

   @Override
   public boolean visible(HudContext context) {
      return context.preview || this.note(context) != null;
   }

   private static String fit(HudContext context, String text, int max) {
      if (context.width(text) <= max) {
         return text;
      } else {
         String cut = text;

         while (cut.length() > 1 && context.width(cut + "...") > max) {
            cut = cut.substring(0, cut.length() - 1);
         }

         return cut + "...";
      }
   }

   @Override
   public int[] measure(HudContext context) {
      HubNotes.Entry note = this.note(context);
      List<StickyNotes.Row> list = this.rows(context, note);
      int content = 0;

      for (StickyNotes.Row row : list) {
         int indent = row.box ? 11 : 0;
         content = Math.max(content, Math.min(200, context.width(row.text)) + indent);
      }

      String title = fit(context, this.title(context, note), 200);
      return new int[]{Plates.width(context, title, content), Plates.height(context, list.size())};
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      HubNotes.Entry note = this.note(context);
      Plates.plate(context, width, height, 57456, fit(context, this.title(context, note), 200));
      int muted = Plates.muted(context);
      int accent = context.theme.accentColor() | 0xFF000000;
      List<StickyNotes.Row> list = this.rows(context, note);

      for (int i = 0; i < list.size(); i++) {
         StickyNotes.Row row = list.get(i);
         int y = Plates.rowY(context, i);
         int x = 5;
         if (row.box) {
            int top = y + 2;
            context.canvas.fill(x, top, x + 7, top + 1, muted);
            context.canvas.fill(x, top + 7 - 1, x + 7, top + 7, muted);
            context.canvas.fill(x, top, x + 1, top + 7, muted);
            context.canvas.fill(x + 7 - 1, top, x + 7, top + 7, muted);
            if (row.done) {
               context.canvas.fill(x + 2, top + 2, x + 7 - 2, top + 7 - 2, accent);
            }

            x += 11;
         }

         String text = fit(context, row.text, width - x - 5);
         if (row.done) {
            context.text(text, x, Plates.textY(y), muted);
            int mid = Plates.textY(y) + 4;
            context.canvas.fill(x, mid, x + context.width(text), mid + 1, muted);
         } else {
            context.text(text, x, Plates.textY(y));
         }
      }
   }

   static final class Row {
      final String text;
      final boolean box;
      final boolean done;

      Row(String text, boolean box, boolean done) {
         this.text = text;
         this.box = box;
         this.done = done;
      }
   }
}
