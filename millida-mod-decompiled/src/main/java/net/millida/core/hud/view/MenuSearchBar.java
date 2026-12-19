package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.i18n.Lang;

final class MenuSearchBar {
   static final long OPEN_MILLIS = 160L;
   static final long LIST_MILLIS = 120L;
   static final float FIELD_WIDTH = 380.0F;
   static final float ROW_HEIGHT = 36.0F;
   static final float LIST_PAD = 4.0F;
   static final int VISIBLE_ROWS = 7;
   static final int RESULT_LIMIT = 40;
   static final int QUERY_LIMIT = 40;
   static final int RECENT_LIMIT = 5;
   private static final String[] POPULAR = new String[]{"crosshair", "fps", "weather", "own_nametag"};
   private static final LinkedList<String> RECENT = new LinkedList<>();
   private final HudMenu menu;
   private final StringBuilder query = new StringBuilder();
   private boolean open;
   private boolean shown;
   private List<MenuSearch.Item> index = Collections.emptyList();
   private List<MenuSearchBar.Row> rows = Collections.emptyList();
   private int active;
   private int top;
   private float fieldX;
   private float fieldY;
   private float fieldW;
   private float fieldH;
   private float listX;
   private float listY;
   private float listW;
   private float listH;
   private int mouseX = -100000;
   private int mouseY = -100000;
   private int rowStep;

   MenuSearchBar(HudMenu menu) {
      this.menu = menu;
   }

   boolean isOpen() {
      return this.open;
   }

   String query() {
      return this.query.toString();
   }

   void frame() {
      if (this.open && !this.shown) {
         this.close();
      }

      this.shown = false;
   }

   boolean available() {
      return this.shown;
   }

   boolean covers(int x, int y) {
      return (this.open || this.listH > 0.0F)
         && (inside(x, y, this.fieldX, this.fieldY, this.fieldW, this.fieldH) || inside(x, y, this.listX, this.listY, this.listW, this.listH));
   }

   private static boolean inside(int x, int y, float rx, float ry, float rw, float rh) {
      return rw > 0.0F && x >= rx && x < rx + rw && y >= ry && y < ry + rh;
   }

   void open(String typed) {
      if (!this.open) {
         this.open = true;
         this.shown = true;
         this.query.setLength(0);
         this.index = MenuSearch.index(this.menu.hud(), this.menu.tabs());
      }

      if (typed != null && this.query.length() + typed.length() <= 40) {
         this.query.append(typed);
      }

      this.refresh();
   }

   boolean close() {
      if (!this.open) {
         return false;
      } else {
         this.open = false;
         this.query.setLength(0);
         this.rows = Collections.emptyList();
         this.index = Collections.emptyList();
         return true;
      }
   }

   boolean type(char character) {
      if (character >= ' ' && character != 127 && this.query.length() < 40) {
         this.query.append(character);
         this.refresh();
      }

      return true;
   }

   boolean backspace() {
      if (this.query.length() > 0) {
         this.query.setLength(this.query.length() - 1);
         this.refresh();
      }

      return true;
   }

   boolean key(boolean enter, int vertical) {
      if (enter) {
         this.activate(this.active);
         return true;
      } else if (vertical != 0 && !this.rows.isEmpty()) {
         this.active = (this.active + vertical + this.rows.size()) % this.rows.size();
         this.keepVisible();
         return true;
      } else {
         return false;
      }
   }

   int wheelStep(int x, int y) {
      if (this.open && inside(x, y, this.listX, this.listY, this.listW, this.listH)) {
         return this.rows.size() > 7 ? this.rowStep : 0;
      } else {
         return -1;
      }
   }

   boolean scroll(int x, int y, double amount) {
      if (this.open && inside(x, y, this.listX, this.listY, this.listW, this.listH)) {
         int most = Math.max(0, this.rows.size() - 7);
         this.top = Math.max(0, Math.min(most, this.top + (amount > 0.0 ? -1 : 1)));
         return true;
      } else {
         return false;
      }
   }

   private void refresh() {
      List<MenuSearchBar.Row> out = new ArrayList<>();
      String text = this.query.toString();
      if (text.trim().isEmpty()) {
         for (String each : RECENT) {
            out.add(new MenuSearchBar.Row(null, each, true));
         }

         for (String id : POPULAR) {
            HudModule module = this.menu.hud().registry().get(id);
            if (module != null && this.menu.hud().listed(module) && out.size() < 7) {
               String name = ModuleText.name(module);
               if (!RECENT.contains(name)) {
                  out.add(new MenuSearchBar.Row(null, name, false));
               }
            }
         }
      } else {
         for (MenuSearch.Hit hit : MenuSearch.find(this.index, text, 40)) {
            out.add(new MenuSearchBar.Row(hit, null, false));
         }
      }

      this.rows = out;
      this.active = 0;
      this.top = 0;
   }

   private void keepVisible() {
      if (this.active < this.top) {
         this.top = this.active;
      } else if (this.active >= this.top + 7) {
         this.top = this.active - 7 + 1;
      }
   }

   private void activate(int which) {
      if (which >= 0 && which < this.rows.size()) {
         MenuSearchBar.Row row = this.rows.get(which);
         if (row.fill != null) {
            this.query.setLength(0);
            this.query.append(row.fill);
            this.refresh();
         } else {
            remember(this.query.toString().trim());
            MenuSearch.Item item = row.hit.item;
            this.close();
            this.menu.openFound(item);
         }
      }
   }

   private static void remember(String text) {
      if (!text.isEmpty()) {
         RECENT.remove(text);
         RECENT.addFirst(text);

         while (RECENT.size() > 5) {
            RECENT.removeLast();
         }
      }
   }

   void header(HudCanvas canvas, MenuLook look, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
      this.shown = true;
      float progress = 1.0F;
      this.fieldX = x;
      this.fieldY = y;
      this.fieldW = width;
      this.fieldH = height;
      look.well(canvas, x, y, width, height);
      boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
      float lit = this.menu.hover("search:icon", over, now);
      float icon = look.u(16.0F);
      float pad = (height - icon) / 2.0F;
      PxArt.icon(canvas, "search", x + pad, y + pad, icon, true, this.open ? -1183762 : MenuLook.mix(-1460801554, -1183762, lit));
      this.text(canvas, look, x + pad + icon + look.u(8.0F), y, x + width - look.u(10.0F), height, progress, now);
      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), new Runnable() {
         @Override
         public void run() {
            if (!MenuSearchBar.this.open) {
               MenuSearchBar.this.open(null);
            }
         }
      });
   }

   private void text(HudCanvas canvas, MenuLook look, float left, float y, float right, float height, float alpha, long now) {
      float size = look.u(14.0F);
      float ty = y + (height - size * 1.2F) / 2.0F;
      String typed = this.query.toString();
      boolean empty = typed.isEmpty();
      float room = right - left;
      float typedW = empty ? 0.0F : Type.width(canvas, typed, Type.Face.BOLD, size);
      float shift = Math.min(0.0F, room - typedW - look.u(4.0F));
      canvas.clip(Math.round(left), Math.round(y), Math.round(right), Math.round(y + height));
      Gfx.pushAlpha(alpha);
      if (empty) {
         Type.draw(canvas, Lang.tr("menu.search"), left, ty, Type.Face.REGULAR, size, -2131890194);
      } else {
         Type.draw(canvas, typed, left + shift, ty, Type.Face.BOLD, size, -1183762);
      }

      if (this.open && now / 500L % 2L == 0L) {
         Gfx.rect(canvas, left + shift + typedW + look.u(1.0F), ty, look.u(2.0F), size * 1.2F, -1183762);
      }

      Gfx.popAlpha();
      canvas.unclip();
   }

   void dropdown(HudCanvas canvas, MenuLook look, int mouseX, int mouseY, long now) {
      float alpha = this.menu.motion().to("search:list", this.open ? 1.0F : 0.0F, now, 120L);
      boolean moved = mouseX != this.mouseX || mouseY != this.mouseY;
      this.mouseX = mouseX;
      this.mouseY = mouseY;
      this.listH = 0.0F;
      boolean nothing = this.rows.isEmpty() && this.query.toString().trim().length() > 0;
      if (this.open && !(alpha <= 0.01F) && (!this.rows.isEmpty() || nothing)) {
         float rowH = look.u(36.0F);
         this.rowStep = Math.round(rowH);
         float pad = look.u(4.0F);
         int visible = Math.max(1, Math.min(7, this.rows.size()));
         this.listX = this.fieldX;
         this.listY = this.fieldY + this.fieldH + look.u(6.0F);
         this.listW = this.fieldW;
         this.listH = pad * 2.0F + rowH * visible;
         Gfx.pushAlpha(alpha);
         look.well(canvas, this.listX, this.listY, this.listW, this.listH);
         this.menu.hits().add(Math.round(this.listX), Math.round(this.listY), Math.round(this.listW), Math.round(this.listH), new Runnable() {
            @Override
            public void run() {
            }
         });
         if (nothing) {
            float size = look.u(13.0F);
            Type.draw(
               canvas,
               Lang.tr("menu.modules.not_found"),
               this.listX + pad + look.u(10.0F),
               this.listY + pad + (rowH - size * 1.2F) / 2.0F,
               Type.Face.REGULAR,
               size,
               -2131890194
            );
            Gfx.popAlpha();
         } else {
            float rowX = this.listX + pad;
            float rowW = this.listW - pad * 2.0F - (this.rows.size() > 7 ? look.u(8.0F) : 0.0F);

            for (int i = this.top; i < Math.min(this.rows.size(), this.top + 7); i++) {
               float rowY = this.listY + pad + (i - this.top) * rowH;
               boolean over = Hits.over(mouseX, mouseY, Math.round(rowX), Math.round(rowY), Math.round(rowW), Math.round(rowH));
               if (over && moved) {
                  this.active = i;
               }

               if (i == this.active) {
                  look.tile(canvas, rowX, rowY, rowW, rowH, false, 1.0F);
               }

               this.row(canvas, look, this.rows.get(i), rowX, rowY, rowW, rowH);
               final int capRow = i;
               this.menu.hits().add(Math.round(rowX), Math.round(rowY), Math.round(rowW), Math.round(rowH), new Runnable() {
                  @Override
                  public void run() {
                     MenuSearchBar.this.activate(capRow);
                  }
               });
            }

            if (this.rows.size() > 7) {
               float trackTop = this.listY + pad;
               float trackH = this.listH - pad * 2.0F;
               float thumbH = Math.max(look.u(24.0F), trackH * 7.0F / this.rows.size());
               float thumbY = trackTop + (trackH - thumbH) * this.top / Math.max(1, this.rows.size() - 7);
               look.scrollbar(canvas, this.listX + this.listW - pad - look.u(6.0F), trackTop, trackH, thumbY, thumbH);
            }

            Gfx.popAlpha();
         }
      }
   }

   private void row(HudCanvas canvas, MenuLook look, MenuSearchBar.Row row, float x, float y, float width, float height) {
      float icon = look.u(24.0F);
      float ix = x + look.u(8.0F);
      float iy = y + (height - icon) / 2.0F;
      float size = look.u(13.0F);
      float metaSize = look.u(12.0F);
      float ty = y + (height - size * 1.2F) / 2.0F;
      float tx = ix + icon + look.u(10.0F);
      float right = x + width - look.u(10.0F);
      if (row.hit == null) {
         if (!PxArt.icon(canvas, row.recent ? "restart" : "search", ix + look.u(4.0F), iy + look.u(4.0F), icon - look.u(8.0F), true, -2131890194)) {
            PxArt.icon(canvas, "search", ix + look.u(4.0F), iy + look.u(4.0F), icon - look.u(8.0F), true, -2131890194);
         }

         String meta = row.recent ? Lang.tr("menu.search.recent") : Lang.tr("menu.search.popular");
         String text = HudMenu.fitBold(canvas, row.fill, (right - tx) * 0.7F, size);
         float drawn = Type.draw(canvas, text, tx, ty, Type.Face.BOLD, size, -1183762);
         float mx = tx + drawn + look.u(8.0F);
         Type.draw(
            canvas,
            HudMenu.fitFace(canvas, meta, right - mx, metaSize, Type.Face.REGULAR),
            mx,
            y + (height - metaSize * 1.2F) / 2.0F,
            Type.Face.REGULAR,
            metaSize,
            -2131890194
         );
      } else {
         MenuSearch.Item item = row.hit.item;
         if (item.moduleId != null) {
            PxArt.module(canvas, item.moduleId, ix, iy, icon);
         } else if (item.tab != null) {
            PxArt.icon(canvas, item.tab.icon, ix, iy, icon, false, -1);
         }

         String meta = item.tab == null ? "" : item.tab.title();
         float room = right - tx;
         float metaW = Math.min(Type.width(canvas, meta, Type.Face.REGULAR, metaSize), room * 0.3F);
         float nameRoom = room - metaW - look.u(8.0F);
         String title = HudMenu.fitBold(canvas, item.title, nameRoom, size);
         float titleW = Type.width(canvas, title, Type.Face.BOLD, size);
         float cx = tx;
         if (item.crumb != null) {
            String separator = " › ";
            float sepW = Type.width(canvas, separator, Type.Face.REGULAR, size);
            float crumbRoom = nameRoom - titleW - sepW;
            if (crumbRoom > look.u(30.0F)) {
               String crumb = HudMenu.fitFace(canvas, item.crumb, crumbRoom, size, Type.Face.REGULAR);
               cx = tx + marked(canvas, crumb, item.crumb, row.hit.tokens, tx, ty, Type.Face.REGULAR, size, -1460801554);
               cx += Type.draw(canvas, separator, cx, ty, Type.Face.REGULAR, size, -2131890194);
            }
         }

         cx += marked(canvas, title, item.title, row.hit.tokens, cx, ty, Type.Face.BOLD, size, -1183762);
         float mx = cx + look.u(8.0F);
         Type.draw(
            canvas,
            HudMenu.fitFace(canvas, meta, right - mx, metaSize, Type.Face.REGULAR),
            mx,
            y + (height - metaSize * 1.2F) / 2.0F,
            Type.Face.REGULAR,
            metaSize,
            -2131890194
         );
      }
   }

   void palette(VwKit kit, int width, int height) {
      this.shown = true;
      float frameTop = (height - 720.0F * kit.k()) / 2.0F;
      float w = Math.min(kit.u(640.0F), width - kit.u(32.0F));
      float x = (width - w) / 2.0F;
      float y = frameTop + kit.u(70.0F);
      float lineH = kit.u(54.0F);
      float rowH = kit.u(44.0F);
      int visible = Math.max(1, Math.min(10, this.rows.size()));
      boolean nothing = this.rows.isEmpty();
      float listHeight = nothing ? kit.u(64.0F) : rowH * visible + kit.u(8.0F);
      float footH = kit.u(40.0F);
      float h = Math.min(kit.u(548.0F), lineH + listHeight + footH);
      kit.rect(0.0F, 0.0F, width, height, -1643837943);
      kit.hit("vw:palette:outside", 0.0F, 0.0F, (float)width, (float)height, this::close);
      kit.plate(x, y + kit.u(6.0F), w, h, 10.0F, 1711276032);
      kit.plate(x, y, w, h, 10.0F, -15263715);
      kit.ring(x, y, w, h, 10.0F, 1.0F, -13355457);
      kit.block(x, y, w, h);
      this.fieldX = x;
      this.fieldY = y;
      this.fieldW = w;
      this.fieldH = h;
      kit.icon("search", x + kit.u(18.0F), y + (lineH - kit.u(20.0F)) / 2.0F, 20.0F, -1275923467);
      String typed = this.query.toString();
      float tx = x + kit.u(50.0F);
      float drawn = kit.textMid(
         typed.isEmpty() ? Lang.tr("vw.search_hint") : kit.tail(typed, w - kit.u(110.0F), 16.0F),
         tx,
         y,
         lineH,
         16.0F,
         !typed.isEmpty(),
         typed.isEmpty() ? 1173550069 : -855051
      );
      kit.caret(tx + (typed.isEmpty() ? 0.0F : drawn), y, lineH, 16.0F);
      kit.cross("vw:palette:close", x + w - kit.u(40.0F), y + (lineH - kit.u(32.0F)) / 2.0F, this::close);
      kit.rect(x, y + lineH, w, kit.line(1.0F), -13355457);
      this.listX = x;
      this.listY = y + lineH;
      this.listW = w;
      this.listH = h - lineH - footH;
      this.rowStep = Math.round(rowH);
      if (nothing) {
         kit.textCentre(Lang.tr("vw.nothing"), x + w / 2.0F, y + lineH + kit.u(22.0F), 14.0F, false, 1894970357);
      } else {
         boolean moved = kit.mx != this.mouseX || kit.my != this.mouseY;
         this.mouseX = kit.mx;
         this.mouseY = kit.my;
         float ry = y + lineH + kit.u(4.0F);
         int shownRows = Math.max(1, (int)((this.listH - kit.u(8.0F)) / rowH));
         if (this.active >= this.top + shownRows) {
            this.top = this.active - shownRows + 1;
         }

         for (int i = this.top; i < Math.min(this.rows.size(), this.top + shownRows); i++) {
            float rx = x + kit.u(4.0F);
            float rw = w - kit.u(8.0F);
            if (kit.over(rx, ry, rw, rowH) && moved) {
               this.active = i;
            }

            boolean on = i == this.active;
            if (on) {
               kit.plate(rx, ry, rw, rowH, 5.0F, -14276560);
               kit.rect(rx, ry + kit.u(8.0F), kit.u(3.0F), rowH - kit.u(16.0F), kit.acc);
            }

            this.paletteRow(kit, this.rows.get(i), rx + kit.u(10.0F), ry, rw - kit.u(20.0F), rowH, on);
            int which = i;
            kit.hit("vw:palette:row:" + i, rx, ry, rw, rowH, () -> this.activate(which));
            ry += rowH;
         }
      }

      float fy = y + h - footH;
      kit.rect(x, fy, w, kit.line(1.0F), -13355457);
      kit.icon("corner-down-left", x + kit.u(16.0F), fy + (footH - kit.u(14.0F)) / 2.0F, 14.0F, 1894970357);
      kit.textMid(Lang.tr("vw.palette.open"), x + kit.u(36.0F), fy, footH, 12.0F, false, 1894970357);
      String esc = Lang.tr("vw.close_esc");
      kit.textMid(esc, x + w - kit.u(16.0F) - kit.width(esc, 12.0F, false), fy, footH, 12.0F, false, 1894970357);
   }

   private void paletteRow(VwKit kit, MenuSearchBar.Row row, float x, float y, float width, float h, boolean on) {
      float is = kit.u(28.0F);
      float iy = y + (h - is) / 2.0F;
      kit.plate(x, iy, is, is, 3.0F, on ? kit.acc : -14473940);
      if (row.hit == null) {
         kit.icon(row.recent ? "restart" : "search", x + kit.u(6.0F), iy + kit.u(6.0F), 16.0F, on ? kit.accInk : -1275923467);
         float drawn = kit.fitMid(row.fill, x + is + kit.u(12.0F), y, h, 14.0F, true, -855051, width * 0.6F);
         kit.textMid(Lang.tr(row.recent ? "menu.search.recent" : "menu.search.popular"), x + is + kit.u(20.0F) + drawn, y, h, 12.0F, false, 1894970357);
      } else {
         MenuSearch.Item item = row.hit.item;
         if (item.moduleId != null) {
            MenuPixels.moduleIcon(kit.c, item.moduleId, x + kit.u(5.0F), iy + kit.u(5.0F), is - kit.u(10.0F), on ? kit.accInk : -855051);
         } else {
            kit.icon("arrow-right-s", x + kit.u(6.0F), iy + kit.u(6.0F), 16.0F, on ? kit.accInk : -1275923467);
         }

         String meta = item.tab == null ? "" : item.tab.title();
         float metaW = Math.min(kit.width(meta, 12.0F, false), width * 0.3F);
         float tx = x + is + kit.u(12.0F);
         float room = width - (tx - x) - metaW - kit.u(12.0F);
         String title = kit.fit(item.crumb == null ? item.title : item.crumb + " › " + item.title, 14.0F, true, room);
         float ty = MenuPixels.mid(kit.c, y, h, kit.u(14.0F));
         marked(
            kit.c,
            title,
            item.crumb == null ? item.title : item.crumb + " › " + item.title,
            row.hit.tokens,
            kit.snap(tx),
            ty,
            Type.Face.BOLD,
            kit.u(14.0F),
            -855051
         );
         kit.textMid(kit.fit(meta, 12.0F, false, metaW), x + width - metaW, y, h, 12.0F, false, 1894970357);
      }
   }

   private static float marked(HudCanvas canvas, String shown, String full, List<String> tokens, float x, float y, Type.Face face, float size, int colour) {
      boolean[] marks = MenuSearch.marks(full, tokens);
      boolean cut = !shown.equals(full);
      float drawn = 0.0F;
      int start = 0;

      while (start < shown.length()) {
         boolean lit = start < marks.length && (!cut || start != shown.length() - 1) && marks[start];

         int end;
         for (end = start + 1; end < shown.length(); end++) {
            boolean next = end < marks.length && (!cut || end != shown.length() - 1) && marks[end];
            if (next != lit) {
               break;
            }
         }

         drawn += Type.draw(canvas, shown.substring(start, end), x + drawn, y, face, size, lit ? MenuLook.ACCENT : colour);
         start = end;
      }

      return drawn;
   }

   private static final class Row {
      final MenuSearch.Hit hit;
      final String fill;
      final boolean recent;

      Row(MenuSearch.Hit hit, String fill, boolean recent) {
         this.hit = hit;
         this.fill = fill;
         this.recent = recent;
      }
   }
}
