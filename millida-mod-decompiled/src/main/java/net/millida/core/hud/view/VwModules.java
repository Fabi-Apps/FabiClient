package net.millida.core.hud.view;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.visuals.Assembly;
import net.millida.core.hud.visuals.AssemblyStep;
import net.millida.core.i18n.Lang;
import net.millida.core.platform.Resources;
import net.millida.core.sound.UiSounds;

final class VwModules {
   static final float PAD = 24.0F;
   static final float TILE_W = 190.0F;
   static final float TILE_H = 160.0F;
   static final float GAP = 10.0F;
   static final float CHIPS_Y = 61.0F;
   static final float CAPTION_H = 36.0F;
   private static volatile Map<String, Integer> popular;
   private final VisualsWindow w;
   private final VwKit kit;
   int scroll;
   int scrollMax;
   int cols = 1;
   private String reveal;
   private static volatile Map<String, Set<String>> audiences;

   VwModules(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   void reveal(String moduleId) {
      this.reveal = moduleId;
   }

   void render(float x, float y, float width, float h) {
      VisualsWindow.Section section = this.w.section == null ? VisualsWindow.Section.VISUALS : this.w.section;
      float left = x + this.kit.u(24.0F);
      float room = width - this.kit.u(48.0F);
      float ty = y + this.kit.u(61.0F);
      float sortW = this.kit.u(38.0F);
      this.tabs(section, left, ty, room - sortW);
      this.head(section, left, ty, room);
      float top = ty + this.kit.u(50.0F);
      this.list(section, left, top, room, y + h - this.kit.u(16.0F));
   }

   private void head(VisualsWindow.Section section, float x, float y, float width) {
      float bs = this.kit.u(30.0F);
      float sx = x + width - bs;
      float popY = y + bs + this.kit.u(6.0F);
      this.kit
         .iconButton(
            "vw:list:sort",
            sx,
            y,
            30.0F,
            "arrow-up-down",
            17.0F,
            this.w.sort != VisualsWindow.Sort.GROUPS || this.w.pop == VisualsWindow.Pop.SORT,
            () -> this.w.popover(VisualsWindow.Pop.SORT, sx + bs, popY)
         );
   }

   private void tabs(VisualsWindow.Section section, float x, float y, float width) {
      float tx = x + (this.chip("vw:tab:all", x, y, Lang.tr("vw.tab.all"), "all".equals(this.w.tab), () -> {
         this.w.tab("all");
         UiSounds.tab();
      }) + this.kit.u(6.0F));
      if (section.map != null) {
         for (String id : VisualsSections.get().tabs(section.map)) {
            if (!"all".equals(id)) {
               String label = tabTitle(id).toUpperCase(Locale.ROOT);
               if (tx + this.kit.spacedWidth(label, 12.0F, 0.1F) + this.kit.u(24.0F) > x + width) {
                  break;
               }

               tx += this.chip("vw:tab:" + id, tx, y, label, id.equals(this.w.tab), () -> {
                  this.w.tab(id);
                  UiSounds.tab();
               }) + this.kit.u(6.0F);
            }
         }
      }
   }

   float chip(String name, float x, float y, String label, boolean on, Runnable action) {
      String text = label.toUpperCase(Locale.ROOT);
      float cw = this.kit.spacedWidth(text, 12.0F, 0.1F) + this.kit.u(24.0F);
      float ch = this.kit.u(30.0F);
      float lit = this.kit.lit(name, x, y, cw, ch);
      this.kit.plate(x, y, cw, ch, 5.0F, on ? this.kit.acc : MenuLook.mix(318767103, 536870911, lit));
      this.kit.spacedMid(text, x + this.kit.u(12.0F), y, ch, 12.0F, 0.1F, on ? this.kit.accInk : MenuLook.mix(-1275923467, -855051, lit));
      this.kit.hit(name, x, y, cw, ch, action);
      return cw;
   }

   static String tabTitle(String id) {
      return Lang.tr("vw.tab." + id);
   }

   List<HudModule> shown(VisualsWindow.Section section) {
      List<HudModule> out = new ArrayList<>();
      VisualsSections map = VisualsSections.get();

      for (HudModule module : this.w.inSection(section)) {
         if (("all".equals(this.w.tab) || this.w.tab.equals(map.tab(module.id()))) && this.w.filter.passes(this.w, module)) {
            out.add(module);
         }
      }

      this.sort(out, section);
      return out;
   }

   private void sort(List<HudModule> modules, VisualsWindow.Section section) {
      final VisualsSections map = VisualsSections.get();
      final List<String> tabs = section.map == null ? Collections.emptyList() : map.tabs(section.map);
      final Map<String, Integer> rank = popular();
      final List<String> recent = this.w.recent;
      final boolean audienceFirst = section == VisualsWindow.Section.VISUALS || section == VisualsWindow.Section.HUD;
      final String audience = this.w.mode() == null ? null : this.w.mode().id;
      Collections.sort(modules, new Comparator<HudModule>() {
         public int compare(HudModule a, HudModule b) {
            int by = 0;
            switch (VwModules.this.w.sort) {
               case GROUPS:
                  by = VwModules.tabIndex(tabs, map.tab(a.id())) - VwModules.tabIndex(tabs, map.tab(b.id()));
                  if (by == 0 && audienceFirst && audience != null) {
                     by = (VwModules.forAudience(b.id(), audience) ? 1 : 0) - (VwModules.forAudience(a.id(), audience) ? 1 : 0);
                  }

                  if (by == 0) {
                     by = map.order(a.id()) - map.order(b.id());
                  }
                  break;
               case POPULAR:
                  by = VwModules.rankOf(rank, a.id()) - VwModules.rankOf(rank, b.id());
                  break;
               case RECENT:
                  by = VwModules.recentIndex(recent, a.id()) - VwModules.recentIndex(recent, b.id());
            }

            return by != 0 ? by : ModuleText.name(a).compareToIgnoreCase(ModuleText.name(b));
         }
      });
   }

   static boolean forAudience(String moduleId, String audience) {
      Map<String, Set<String>> read = audiences;
      if (read == null) {
         read = new HashMap<>();
         InputStream in = Resources.open("/assets/millida/menu/module-audience.txt");
         if (in != null) {
            try {
               BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

               String line;
               try {
                  while ((line = reader.readLine()) != null) {
                     line = line.trim();
                     if (!line.isEmpty() && !line.startsWith("#")) {
                        String[] parts = line.split("\\s+");
                        if (parts.length >= 2) {
                           read.put(parts[0], new HashSet<>(Arrays.asList(parts[1].split(","))));
                        }
                     }
                  }
               } catch (Throwable var8) {
                  try {
                     reader.close();
                  } catch (Throwable var7) {
                     var8.addSuppressed(var7);
                  }

                  throw var8;
               }

               reader.close();
            } catch (Exception var9) {
               read.clear();
            }
         }

         audiences = read;
      }

      Set<String> of = read.get(moduleId);
      return of != null && of.contains(audience);
   }

   private static int tabIndex(List<String> tabs, String tab) {
      int at = tab == null ? -1 : tabs.indexOf(tab);
      return at < 0 ? tabs.size() : at;
   }

   private static int rankOf(Map<String, Integer> rank, String id) {
      Integer at = rank.get(id);
      return at == null ? 1073741823 : at;
   }

   private static int recentIndex(List<String> recent, String id) {
      int at = recent.indexOf(id);
      return at < 0 ? 1073741823 : at;
   }

   static List<String> top(int n) {
      final Map<String, Integer> rank = popular();
      List<String> ids = new ArrayList<>(rank.keySet());
      Collections.sort(ids, new Comparator<String>() {
         public int compare(String a, String b) {
            return rank.get(a).compareTo(rank.get(b));
         }
      });
      return new ArrayList<>(ids.subList(0, Math.min(n, ids.size())));
   }

   static Map<String, Integer> popular() {
      Map<String, Integer> read = popular;
      if (read != null) {
         return read;
      } else {
         Map<String, Integer> out = new HashMap<>();
         InputStream in = Resources.open("/assets/millida/menu/popular.txt");
         if (in != null) {
            try {
               BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));

               String line;
               try {
                  while ((line = reader.readLine()) != null) {
                     line = line.trim();
                     if (!line.isEmpty() && !line.startsWith("#") && !out.containsKey(line)) {
                        out.put(line, out.size());
                     }
                  }
               } catch (Throwable var7) {
                  try {
                     reader.close();
                  } catch (Throwable var6) {
                     var7.addSuppressed(var6);
                  }

                  throw var7;
               }

               reader.close();
            } catch (Exception var8) {
               out.clear();
            }
         }

         popular = out;
         return out;
      }
   }

   private void list(VisualsWindow.Section section, float x, float top, float width, float bottom) {
      String focus = this.milliRow();
      List<HudModule> modules = this.shown(section);
      if (focus != null && !contains(modules, focus)) {
         HudModule target = this.w.hud.registry().get(focus);
         if (target != null) {
            this.w.section(VisualsWindow.Section.of(target));
            this.w.filter.reset();
            modules = this.shown(this.w.section);
         }
      }

      if (modules.isEmpty()) {
         this.empty(x, top, width);
         this.dropPeek();
      } else {
         float gap = this.kit.u(10.0F);
         float cell = this.kit.u(190.0F);
         int cols = Math.max(1, (int)((width + gap) / (cell + gap)));
         this.cols = cols;
         float cw = (width - gap * (cols - 1)) / cols;
         float pic = 0.0F;
         float ch = this.kit.u(160.0F);
         boolean captions = this.w.sort == VisualsWindow.Sort.GROUPS && "all".equals(this.w.tab) && section.map != null && !"all".equals(firstTab(section));
         List<VwSpeed.Change> changes = section == VisualsWindow.Section.OPTIMIZATION ? this.w.speed.changes(this.w.hud.fps()) : null;
         float lead = changes == null ? 0.0F : this.w.speed.height(changes) + this.kit.u(16.0F);
         List<Object[]> laid = new ArrayList<>();
         float cy = lead;
         int col = 0;
         String group = null;
         VisualsSections map = VisualsSections.get();

         for (int i = 0; i < modules.size(); i++) {
            HudModule module = modules.get(i);
            String tabOf = map.tab(module.id());
            if (captions && (i == 0 || !same(tabOf, group))) {
               if (col > 0) {
                  cy += ch + gap;
                  col = 0;
               }

               group = tabOf;
               int[] counts = this.counts(modules, tabOf);
               laid.add(new Object[]{tabOf == null ? Lang.tr("vw.tab.other") : tabTitle(tabOf), cy, counts[0], counts[1]});
               cy += this.kit.u(36.0F);
            }

            laid.add(new Object[]{module, cy, col});
            if (++col == cols) {
               col = 0;
               cy += ch + gap;
            }
         }

         if (col > 0) {
            cy += ch + gap;
         }

         float content = cy - gap;
         float view = bottom - top;
         this.scrollMax = Math.max(0, Math.round(content - view));
         String target = this.reveal != null ? this.reveal : focus;
         if (target != null) {
            for (Object[] item : laid) {
               if (item[0] instanceof HudModule && ((HudModule)item[0]).id().equals(target)) {
                  float fy = (Float)item[1];
                  if (fy < this.scroll || fy + ch > this.scroll + view) {
                     this.scroll = Math.round(fy - (view - ch) / 2.0F);
                  }
                  break;
               }
            }

            this.reveal = null;
         }

         this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
         this.kit.c.clip(Math.round(x - this.kit.u(8.0F)), Math.round(top), Math.round(x + width + this.kit.u(8.0F)), Math.round(bottom));
         int mark = this.kit.mark();
         boolean inside = this.kit.my >= top && this.kit.my < bottom;
         int saveX = this.kit.mx;
         int saveY = this.kit.my;
         if (!inside) {
            this.kit.mx = -100000;
            this.kit.my = -100000;
         }

         boolean hovering = false;

         try {
            if (changes != null && top - this.scroll + lead > top) {
               this.w.speed.render(changes, x, top - this.scroll, width);
            }

            for (Object[] itemx : laid) {
               float iy = top + (Float)itemx[1] - this.scroll;
               if (itemx[0] instanceof String) {
                  if (!(iy + this.kit.u(36.0F) < top) && !(iy > bottom)) {
                     float cw2 = this.kit.caption((String)itemx[0], x, iy + this.kit.u(8.0F));
                     this.kit.text(Lang.tr("vw.of", itemx[2], itemx[3]), x + cw2 + this.kit.u(8.0F), iy + this.kit.u(8.0F), 11.5F, false, 1173550069);
                  }
               } else if (!(iy + ch < top) && !(iy > bottom)) {
                  HudModule modulex = (HudModule)itemx[0];
                  float ix = x + ((Integer)itemx[2]).intValue() * (cw + gap);
                  boolean over = this.kit.over(ix, iy, cw, ch);
                  if (over) {
                     hovering = true;
                     if (this.w.canPeek()) {
                        this.w.peek = modulex.id();
                        this.w.peekAt = this.kit.now;
                     }
                  }

                  boolean here = modulex.id().equals(focus);
                  this.tile(modulex, ix, iy, cw, pic, ch, over, here);
               }
            }
         } finally {
            this.kit.mx = saveX;
            this.kit.my = saveY;
         }

         this.w.menu.hits().clip(mark, Math.round(top), Math.round(bottom));
         this.kit.c.unclip();
         if (!hovering) {
            this.dropPeek();
         }

         this.kit.scrollBar(x + width + this.kit.u(10.0F), top, view, this.scroll, this.scrollMax, content);
      }
   }

   private void dropPeek() {
      if (this.w.peek != null && (this.kit.now - this.w.peekAt > 300L || !this.w.canPeek())) {
         this.w.peek = null;
      }
   }

   private static String firstTab(VisualsWindow.Section section) {
      List<String> tabs = VisualsSections.get().tabs(section.map);
      return tabs.isEmpty() ? "all" : tabs.get(0);
   }

   private static boolean same(String a, String b) {
      return a == null ? b == null : a.equals(b);
   }

   private int[] counts(List<HudModule> modules, String tab) {
      int on = 0;
      int all = 0;
      VisualsSections map = VisualsSections.get();

      for (HudModule module : modules) {
         if (same(map.tab(module.id()), tab)) {
            all++;
            if (this.w.enabled(module)) {
               on++;
            }
         }
      }

      return new int[]{on, all};
   }

   private static boolean contains(List<HudModule> modules, String id) {
      for (HudModule module : modules) {
         if (module.id().equals(id)) {
            return true;
         }
      }

      return false;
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

   private void empty(float x, float top, float width) {
      boolean favourites = this.w.filter.state == VwFilter.State.FAVOURITES && this.w.filter.count() == 1;
      float cy = top + this.kit.u(48.0F);
      this.kit.icon(favourites ? "star" : "filter-3", x + (width - this.kit.u(28.0F)) / 2.0F, cy, 28.0F, 1894970357);
      cy += this.kit.u(40.0F);
      this.kit.textCentre(Lang.tr(favourites ? "vw.empty.favourites" : "vw.empty.filters"), x + width / 2.0F, cy, 16.0F, true, -855051);
      cy += this.kit.u(26.0F);
      this.kit.textCentre(Lang.tr(favourites ? "vw.empty.favourites_line" : "vw.empty.filters_line"), x + width / 2.0F, cy, 13.0F, false, 1894970357);
      if (!favourites) {
         cy += this.kit.u(32.0F);
         String reset = Lang.tr("vw.filters.reset");
         String ask = Lang.tr("vw.ask_milli");
         float rw = this.kit.width(reset, 13.0F, true) + this.kit.u(24.0F);
         float aw = this.kit.width(ask, 13.0F, true) + this.kit.u(24.0F);
         float bx = x + (width - rw - aw - this.kit.u(8.0F)) / 2.0F;
         this.kit.button("vw:empty:reset", bx, cy, rw, 30.0F, null, reset, 1, () -> {
            this.w.filter.reset();
            UiSounds.tab();
         });
         this.kit.button("vw:empty:milli", bx + rw + this.kit.u(8.0F), cy, aw, 30.0F, null, ask, 2, () -> {
            this.w.milli(true);
            this.w.milli.focus(true);
         });
      }
   }

   private void tile(HudModule module, float x, float y, float tw, float pic, float th, boolean over, boolean milliHere) {
      String id = module.id();
      ModuleState state = this.w.hud.state(id);
      boolean on = state.enabled() && this.w.usable(module);
      boolean open = id.equals(this.w.pinned);
      boolean locked = this.w.hud.locked(module);
      boolean barred = this.w.hud.blockedByServer(module) || !this.w.hud.available(module);
      float lit = this.kit.lit("vw:tile:" + id, over);
      int mark = this.kit.mark();
      this.kit.plate(x, y, tw, th, 10.0F, milliHere ? this.kit.accA(0.14F) : MenuLook.mix(234881023, 402653183, lit));
      float shown = this.kit.to("vw:tg:" + id, on ? 1.0F : 0.0F, 120L);
      float is = this.kit.u(48.0F);
      MenuPixels.moduleIcon(this.kit.c, id, x + (tw - is) / 2.0F, y + this.kit.u(16.0F), is, barred ? 1173550069 : MenuLook.mix(1946157055, -1, shown));
      int ink = barred ? 1173550069 : -855051;
      List<String> lines = HudMenu.wrapFace(this.kit.c, ModuleText.name(module), tw - this.kit.u(20.0F), this.kit.u(14.0F), VwKit.face(true));
      float ny = y + this.kit.u(72.0F);

      for (int i = 0; i < Math.min(2, lines.size()); i++) {
         String line = lines.get(i);
         if (i == 1 && lines.size() > 2) {
            StringBuilder rest = new StringBuilder(line);

            for (int j = 2; j < lines.size(); j++) {
               rest.append(' ').append(lines.get(j));
            }

            line = rest.toString();
         }

         line = this.kit.fit(line, 14.0F, true, tw - this.kit.u(20.0F));
         this.kit.textCentre(line, x + tw / 2.0F, ny + this.kit.u(18.0F) * i, 14.0F, true, ink);
      }

      float gs = 22.0F;
      float lockW = locked ? this.kit.u(22.0F) : 0.0F;
      float row = lockW + this.kit.u(gs + 8.0F + 40.0F);
      float fx = x + (tw - row) / 2.0F;
      float fy = y + th - this.kit.u(34.0F);
      if (locked) {
         this.kit.icon("lock", fx, fy + this.kit.u(4.0F), 14.0F, 1894970357);
         fx += lockW;
      }

      String gear = "vw:tile:" + id + ":gear";
      float glit = this.kit.lit(gear, fx, fy, this.kit.u(gs), this.kit.u(gs));
      this.kit.icon("settings-3", fx + this.kit.u(2.5F), fy + this.kit.u(2.5F), 17.0F, open ? this.kit.acc : MenuLook.mix(1894970357, -855051, glit));
      this.kit.hit(gear, fx, fy, this.kit.u(gs), this.kit.u(gs), () -> this.w.open(module));
      fx += this.kit.u(gs + 8.0F);
      if (barred) {
         this.kit.toggleBigLocked(fx, fy);
      } else {
         this.kit.toggleBig(fx, fy, locked ? 0.0F : shown);
      }

      if (this.w.keyFocusShown && id.equals(this.w.keyFocus)) {
         this.kit.ring(x, y, tw, th, 10.0F, 2.0F, -1);
      } else if (open) {
         this.kit.ring(x, y, tw, th, 10.0F, 2.0F, this.kit.accHi);
      } else if (shown > 0.01F && !barred) {
         this.kit.ring(x, y, tw, th, 10.0F, 2.0F, this.kit.accA(0.35F + 0.65F * shown));
      }

      this.kit.hitUnder(mark, "vw:tile:" + id, x, y, tw, th, button -> {
         if (button == 1) {
            this.w.open(module);
         } else {
            this.w.flip(module);
         }
      });
   }

   private void favourite(String id) {
      HudSettings settings = this.w.hud.settings();
      if (settings != null) {
         settings.favourite(id, !settings.favourite(id));
         this.w.hud.save();
         UiSounds.tab();
      }
   }

   void picture(HudModule module, float x, float y, float width, float h, float cut, boolean live) {
      String id = module.id();
      if (!live || !ModuleClips.get().draw(this.kit.c, id, x, y, width, h, cut, this.kit.now)) {
         if (!ModuleClips.get().poster(this.kit.c, id, x, y, width, h, cut)) {
            if (!ModuleClips.get().stillCover(this.kit.c, id, x, y, width, h, cut)) {
               if (EffectPreview.supports(id)) {
                  EffectPreview.draw(this.kit.c, this.w.hud, id, x, y, width, h, cut, this.kit.now);
               } else {
                  this.kit.plate(x, y, width, h, 10.0F, -15395044);
                  float is = Math.min(width, h) * 0.28F;
                  MenuPixels.moduleIcon(this.kit.c, id, x + (width - is) / 2.0F, y + (h - is) / 2.0F - this.kit.u(10.0F), is, 1894970357);
               }
            }
         }
      }
   }
}
