package net.millida.core.hud.modules.impl.hud;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.millida.core.hud.Anchor;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudContext;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleInfo;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.setting.BoolSetting;
import net.millida.core.hud.setting.Labeled;
import net.millida.core.hud.setting.ModeSetting;

@ModuleInfo(
   id = "module_list",
   name = "Список модулей",
   description = "Что включено, с подсветкой при переключении",
   category = HudCategory.INFO,
   group = HudGroup.HUD,
   enabled = false,
   at = {Anchor.TOP_RIGHT},
   x = -2,
   y = 2
)
public final class ModuleList extends HudModule {
   static final int ROW = 11;
   static final int PAD = 3;
   static final int EDGE = 2;
   static final long SLIDE_MILLIS = 220L;
   static final long GLOW_MILLIS = 900L;
   static final String[] SAMPLE = new String[]{"aura", "block_outline", "kill_effect", "trails", "target_marker"};
   private final ModeSetting<ModuleList.Order> order = this.mode("order", "Порядок", ModuleList.Order.class, ModuleList.Order.LENGTH);
   private final ModeSetting<ModuleList.Scope> scope = this.mode("scope", "Что показывать", ModuleList.Scope.class, ModuleList.Scope.VISUALS);
   private final BoolSetting plate = this.bool("plate", "Подложка", true);
   private final BoolSetting glow = this.bool("glow", "Подсветка при переключении", true);
   private final Map<String, Long> since = new LinkedHashMap<>();
   private final Map<String, Long> leaving = new HashMap<>();
   private final Map<String, String> names = new HashMap<>();
   private boolean seeded;

   boolean listed(HudModule module, ModuleList.Scope chosen) {
      return module != this && module.group() != HudGroup.HUD ? chosen == ModuleList.Scope.ALL || module.group() == HudGroup.VISUALS : false;
   }

   void track(List<HudModule> active, long now) {
      Map<String, Boolean> on = new HashMap<>();

      for (HudModule module : active) {
         on.put(module.id(), Boolean.TRUE);
         this.names.put(module.id(), ModuleText.name(module));
         if (!this.since.containsKey(module.id())) {
            this.since.put(module.id(), this.seeded ? now : -4611686018427387904L);
            this.leaving.remove(module.id());
         }
      }

      for (String id : new ArrayList<>(this.since.keySet())) {
         if (!on.containsKey(id)) {
            this.since.remove(id);
            this.leaving.put(id, now);
         }
      }

      for (String idx : new ArrayList<>(this.leaving.keySet())) {
         if (now - this.leaving.get(idx) >= 220L) {
            this.leaving.remove(idx);
         }
      }

      this.seeded = true;
   }

   List<ModuleList.Row> rows(long now, boolean glowing) {
      List<ModuleList.Row> rows = new ArrayList<>();

      for (Entry<String, Long> entry : this.since.entrySet()) {
         long age = now - entry.getValue();
         float shown = ease((float)age / 220.0F);
         float light = glowing && age < 900L ? 1.0F - (float)age / 900.0F : 0.0F;
         rows.add(new ModuleList.Row(entry.getKey(), this.names.get(entry.getKey()), shown, light));
      }

      for (Entry<String, Long> entry : this.leaving.entrySet()) {
         float shown = 1.0F - ease((float)(now - entry.getValue()) / 220.0F);
         rows.add(new ModuleList.Row(entry.getKey(), this.names.get(entry.getKey()), shown, 0.0F));
      }

      return rows;
   }

   static float ease(float t) {
      float k = Math.max(0.0F, Math.min(1.0F, t));
      return 1.0F - (1.0F - k) * (1.0F - k) * (1.0F - k);
   }

   private List<ModuleList.Row> current(HudContext context) {
      if (context.preview) {
         List<ModuleList.Row> sample = new ArrayList<>();

         for (String id : SAMPLE) {
            HudModule module = context.hud.registry().get(id);
            if (module != null) {
               sample.add(new ModuleList.Row(id, ModuleText.name(module), 1.0F, 0.0F));
            }
         }

         return this.sorted(context, sample);
      } else {
         ModuleList.Scope chosen = this.scope.get(context);
         List<HudModule> active = new ArrayList<>();

         for (HudModule module : context.hud.registry().modules()) {
            if (this.listed(module, chosen) && context.hud.listed(module) && context.hud.active(module)) {
               active.add(module);
            }
         }

         this.track(active, context.now);
         return this.sorted(context, this.rows(context.now, this.glow.get(context)));
      }
   }

   private List<ModuleList.Row> sorted(HudContext context, List<ModuleList.Row> rows) {
      if (this.order.get(context) == ModuleList.Order.NAME) {
         Collections.sort(rows, new Comparator<ModuleList.Row>() {
            public int compare(ModuleList.Row a, ModuleList.Row b) {
               return a.name.compareToIgnoreCase(b.name);
            }
         });
      } else {
         Collections.sort(rows, new Comparator<ModuleList.Row>() {
            public int compare(ModuleList.Row a, ModuleList.Row b) {
               return context.width(b.name) - context.width(a.name);
            }
         });
      }

      return rows;
   }

   @Override
   public boolean visible(HudContext context) {
      return context.preview || !this.since.isEmpty() || !this.leaving.isEmpty() || !this.current(context).isEmpty();
   }

   @Override
   public int[] measure(HudContext context) {
      List<ModuleList.Row> rows = this.current(context);
      int width = 0;
      float height = 0.0F;

      for (ModuleList.Row row : rows) {
         width = Math.max(width, this.rowWidth(context, row));
         height += 11.0F * row.shown;
      }

      return new int[]{Math.max(1, width), Math.max(1, Math.round(height))};
   }

   int rowWidth(HudContext context, ModuleList.Row row) {
      return context.width(row.name) + 6 + 2;
   }

   @Override
   public void draw(HudContext context, int width, int height) {
      Anchor anchor = context.state.placement().anchor;
      boolean right = anchor != Anchor.TOP_LEFT && anchor != Anchor.MIDDLE_LEFT && anchor != Anchor.BOTTOM_LEFT;
      int accent = context.theme.accentColor() | 0xFF000000;
      float y = 0.0F;

      for (ModuleList.Row row : this.current(context)) {
         int rowWidth = this.rowWidth(context, row);
         int slide = Math.round((1.0F - row.shown) * rowWidth);
         int left = right ? width - rowWidth + slide : -slide;
         int top = Math.round(y);
         int alpha = Math.round(255.0F * row.shown);
         if (this.plate.get(context) && context.style.background) {
            Gfx.rect(context.canvas, left, top, rowWidth, 11.0F, scale(context.style.backgroundColor, row.shown));
         }

         int bar = mix(accent, -1, row.glow * 0.6F);
         Gfx.rect(context.canvas, right ? left + rowWidth - 2 : left, top, 2.0F, 11.0F, scale(bar, row.shown));
         if (row.glow > 0.0F) {
            Gfx.rect(context.canvas, left, top, rowWidth, 11.0F, scale(accent & 16777215 | 1610612736, row.glow));
         }

         int textX = right ? left + 3 : left + 2 + 3;
         int color = row.glow > 0.5F ? accent : context.style.textColor;
         context.text(row.name, textX, top + 2, Math.max(0, Math.min(255, alpha)) << 24 | color & 16777215);
         y += 11.0F * row.shown;
      }
   }

   static int scale(int argb, float k) {
      int a = Math.round((argb >>> 24 & 0xFF) * Math.max(0.0F, Math.min(1.0F, k)));
      return a << 24 | argb & 16777215;
   }

   static int mix(int from, int to, float k) {
      float t = Math.max(0.0F, Math.min(1.0F, k));
      int r = Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
      int g = Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
      int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
      return from & 0xFF000000 | r << 16 | g << 8 | b;
   }

   static enum Order implements Labeled {
      LENGTH("По длине"),
      NAME("По алфавиту");

      private final String label;

      private Order(String label) {
         this.label = label;
      }

      @Override
      public String label() {
         return this.label;
      }
   }

   static final class Row {
      final String id;
      final String name;
      final float shown;
      final float glow;

      Row(String id, String name, float shown, float glow) {
         this.id = id;
         this.name = name;
         this.shown = shown;
         this.glow = glow;
      }
   }

   static enum Scope implements Labeled {
      VISUALS("Визуалы"),
      ALL("Все, кроме HUD");

      private final String label;

      private Scope(String label) {
         this.label = label;
      }

      @Override
      public String label() {
         return this.label;
      }
   }
}
