package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.visuals.ModuleCost;
import net.millida.core.hud.visuals.ProfileCode;
import net.millida.core.i18n.Lang;
import net.millida.core.sound.UiSounds;

final class VwColumn {
   static final float PAD = 12.0F;
   static final float HEAD = 40.0F;
   static final float PICTURE = 150.0F;
   static final float FOOT = 44.0F;
   private final VisualsWindow w;
   private final VwKit kit;
   float x;
   int scroll;
   int scrollMax;
   private String colours;

   VwColumn(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   void render(float x, float y, float width, float h) {
      this.x = x;
      HudModule pinned = this.w.pinned != null && this.w.view == VisualsWindow.View.MODULES ? this.w.hud.registry().get(this.w.pinned) : null;
      this.kit.panel(x, y, width, h, -233828075);
      if (pinned != null) {
         this.kit.ring(x, y, width, h, 10.0F, 1.0F, 536870911);
         this.settings(pinned, x, y, width, h);
      } else {
         String id = this.w.preview();
         HudModule shown = id == null ? null : this.w.hud.registry().get(id);
         if (shown != null) {
            this.preview(shown, x, y, width, h);
         }
      }

      if (this.w.milliOpen) {
         this.w.milliColumn.render(x, y, width, h);
      }
   }

   private void preview(HudModule module, float x, float y, float width, float h) {
      float pad = this.kit.u(10.0F);
      float textH = this.kit.u(70.0F);
      float pw = width - pad * 2.0F;
      float ph = h - pad - textH;
      this.w.modules.picture(module, x + pad, y + pad, pw, ph, this.kit.u(10.0F), true);
      float ty = y + pad + ph + this.kit.u(14.0F);
      this.kit.text(this.kit.fit(ModuleText.name(module), 16.0F, true, pw), x + pad, ty, 16.0F, true, -855051);
      this.kit.text(this.kit.fit(ModuleText.description(module), 13.0F, false, pw), x + pad, ty + this.kit.u(24.0F), 13.0F, false, 1894970357);
      float tx = x + pad;
      float tagY = ty + this.kit.u(46.0F);
      ModuleState state = this.w.hud.state(module.id());
      int tags = 0;

      for (HudOption option : module.allOptions()) {
         if (tags < 2 && option instanceof HudOption.Choice && option.visible() && state != null) {
            HudOption.Choice choice = (HudOption.Choice)option;
            int at = choice.values.indexOf(state.text(option.id));
            if (at >= 0) {
               String tag = ModuleText.option(module, option) + ": " + ModuleText.choice(module, choice, at);
               float tw = this.kit.width(tag, 11.5F, true) + this.kit.u(16.0F);
               if (tx + tw > x + pad + pw) {
                  break;
               }

               this.kit.plate(tx, tagY, tw, this.kit.u(22.0F), 3.0F, 352321535);
               this.kit.textMid(tag, tx + this.kit.u(8.0F), tagY, this.kit.u(22.0F), 11.5F, true, -1275923467);
               tx += tw + this.kit.u(6.0F);
               tags++;
            }
         }
      }
   }

   private float head(HudModule module, float x, float y, float width, boolean pinned) {
      float s = this.kit.u(32.0F);
      this.kit.plate(x, y, s, s, 5.0F, this.kit.accA(0.14F));
      float is = this.kit.u(20.0F);
      MenuPixels.moduleIcon(this.kit.c, module.id(), x + (s - is) / 2.0F, y + (s - is) / 2.0F, is, this.kit.acc);
      float right = x + width;
      if (pinned) {
         this.kit.cross("vw:set:close", right - this.kit.u(32.0F), y, () -> {
            this.w.unpin();
            UiSounds.close();
         });
         right -= this.kit.u(38.0F);
      }

      float tg = this.kit.u(34.0F);
      float tx = right - tg;
      boolean barred = this.w.hud.locked(module) || this.w.hud.blockedByServer(module) || !this.w.hud.available(module);
      if (barred) {
         this.kit.toggleLocked(tx, y + (s - this.kit.u(20.0F)) / 2.0F);
      } else {
         this.kit.toggle(tx, y + (s - this.kit.u(20.0F)) / 2.0F, this.kit.to("vw:tg:" + module.id(), this.w.enabled(module) ? 1.0F : 0.0F, 120L));
      }

      if (pinned) {
         this.kit.hit("vw:set:switch", tx - this.kit.u(4.0F), y, tg + this.kit.u(8.0F), s, () -> this.w.flip(module));
      }

      float ss = 28.0F;
      float sx = tx - this.kit.u(8.0F + ss);
      String id = module.id();
      HudSettings settings = this.w.hud.settings();
      boolean star = settings != null && settings.favourite(id);
      this.kit.iconButton("vw:set:star", sx, y + (s - this.kit.u(ss)) / 2.0F, ss, "star", 16.0F, star, () -> {
         HudSettings now = this.w.hud.settings();
         if (now != null) {
            now.favourite(id, !star);
            this.w.hud.save();
            UiSounds.tab();
         }
      });
      float nx = x + s + this.kit.u(10.0F);
      float room = sx - this.kit.u(8.0F) - nx;
      this.kit.text(this.kit.fit(ModuleText.name(module), 15.0F, true, room), nx, y - this.kit.u(1.0F), 15.0F, true, -855051);
      ModuleCost cost = ModuleCost.of(module);
      String sub = subLine(module);
      if (cost != ModuleCost.LOW) {
         String price = "−" + cost.percent + " % FPS";
         float pw = this.kit.width(price, 12.0F, true);
         this.kit.text(price, nx, y + this.kit.u(18.0F), 12.0F, true, -30070);
         this.kit
            .text(this.kit.fit(sub, 12.0F, false, room - pw - this.kit.u(8.0F)), nx + pw + this.kit.u(8.0F), y + this.kit.u(18.0F), 12.0F, false, 1894970357);
      } else {
         this.kit.text(this.kit.fit(sub, 12.0F, false, room), nx, y + this.kit.u(18.0F), 12.0F, false, 1894970357);
      }

      return y + s;
   }

   static String subLine(HudModule module) {
      String kind = module.category().title();
      if (!Lang.russian()) {
         return kind;
      } else {
         Map<String, String> english = Lang.table("en_us");
         String name = english == null ? null : english.get(ModuleText.nameKey(module.id()));
         return name != null && !name.isEmpty() ? name + " · " + kind : kind;
      }
   }

   private void settings(HudModule module, float x, float y, float width, float h) {
      ModuleState state = this.w.hud.state(module.id());
      float pad = this.kit.u(12.0F);
      float cx = x + pad;
      float cw = width - pad * 2.0F;
      float cy = this.head(module, cx, y + pad, cw, true) + this.kit.u(12.0F);
      float ph = this.kit.u(135.0F);
      this.w.modules.picture(module, cx, cy, cw, ph, this.kit.u(10.0F), true);
      cy += ph + this.kit.u(8.0F);

      for (String line : limit(HudMenu.wrapFace(this.kit.c, ModuleText.description(module), cw, this.kit.u(12.0F), VwKit.face(false)), 2)) {
         this.kit.text(line, cx, cy, 12.0F, false, 1894970357);
         cy += this.kit.u(16.0F);
      }

      cy += this.kit.u(8.0F);
      float top = cy;
      float bottom = y + h - this.kit.u(44.0F) - this.kit.u(8.0F);
      List<HudOption> rows = new ArrayList<>();

      for (HudOption option : module.allOptions()) {
         if (option.visible()) {
            rows.add(option);
         }
      }

      boolean keyRow = module.bindable() && !this.w.hud.keySpace().isEmpty();
      float gap = this.kit.u(12.0F);
      float content = keyRow ? this.kit.u(28.0F) + gap : 0.0F;

      for (HudOption optionx : rows) {
         content += this.height(module, optionx, cw) + gap;
      }

      String section = VisualsSections.get().section(module.id());
      boolean whenRow = section != null && !"optimization".equals(section);
      boolean widget = "hud".equals(section);
      content += (whenRow ? this.kit.u(60.0F) + gap : 0.0F) + (widget ? this.kit.u(46.0F) + gap + this.kit.u(28.0F) + gap : 0.0F);
      this.scrollMax = Math.max(0, Math.round(content - (bottom - cy)));
      this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
      this.kit.c.clip(Math.round(cx - this.kit.u(4.0F)), Math.round(cy), Math.round(cx + cw + this.kit.u(4.0F)), Math.round(bottom));
      int mark = this.kit.mark();
      int saveX = this.kit.mx;
      int saveY = this.kit.my;
      if (this.kit.my < cy || this.kit.my >= bottom) {
         this.kit.mx = -100000;
         this.kit.my = -100000;
      }

      try {
         float ry = top - this.scroll;
         if (keyRow) {
            String id = module.id();
            boolean waiting = this.w.menu.capturingKey(id, null);
            String keyName = this.w.hud.keyName(state.toggleKey());
            String taken = !waiting && keyName != null ? this.w.menu.keyConflict(module, null, state.toggleKey()) : null;
            this.label(
               taken == null ? Lang.tr("vw.key") : Lang.tr("vw.key_taken", taken), cx, ry, this.kit.u(28.0F), cw * 0.6F, taken == null ? -855051 : -20434
            );
            this.kit
               .key(
                  "vw:set:key",
                  cx + cw,
                  ry + this.kit.u(2.0F),
                  24.0F,
                  waiting ? Lang.tr("menu.module.press_key") : (keyName == null ? Lang.tr("vw.none") : keyName),
                  waiting,
                  taken != null,
                  () -> this.w.menu.captureKey(id, null)
               );
            ry += this.kit.u(28.0F) + gap;
         }

         for (HudOption optionx : rows) {
            float rh = this.height(module, optionx, cw);
            if (ry + rh >= top && ry <= bottom) {
               this.control(module, state, optionx, cx, ry, cw, rh);
            }

            ry += rh + gap;
         }

         if (widget) {
            this.scale(module, state, cx, ry, cw);
            ry += this.kit.u(46.0F) + gap;
            this.label(Lang.tr("vw.place"), cx, ry, this.kit.u(28.0F), cw * 0.5F, -855051);
            String move = Lang.tr("vw.place.move");
            float bw = this.kit.width(move, 13.0F, true) + this.kit.u(48.0F);
            this.kit.button("vw:set:place", cx + cw - bw, ry, bw, 28.0F, "drag-move-2", move, 1, () -> this.w.menu.host().showEditor());
            ry += this.kit.u(28.0F) + gap;
         }

         if (whenRow) {
            this.when(module, state, cx, ry, cw);
            ry += this.kit.u(60.0F) + gap;
         }
      } finally {
         this.kit.mx = saveX;
         this.kit.my = saveY;
      }

      this.w.menu.hits().clip(mark, Math.round(top), Math.round(bottom));
      this.kit.c.unclip();
      this.kit.scrollBar(x + width - this.kit.u(6.0F), top, bottom - top, this.scroll, this.scrollMax, content);
      float var43 = y + h - this.kit.u(44.0F);
      this.kit.rect(cx, var43, cw, this.kit.line(1.0F), 301989887);
      float var46 = (cw - this.kit.u(8.0F)) / 2.0F;
      this.kit.button("vw:set:copy", cx, var43 + this.kit.u(8.0F), var46, 28.0F, "file-copy", Lang.tr("vw.copy_settings"), 1, () -> this.copy(module));
      this.kit.button("vw:set:reset", cx + var46 + this.kit.u(8.0F), var43 + this.kit.u(8.0F), var46, 28.0F, "restart", Lang.tr("vw.reset"), 1, () -> {
         boolean wasOn = state.enabled();
         state.reset();
         state.enabled(wasOn);
         this.w.hud.save();
         this.w.touched(module.id());
         UiSounds.close();
      });
   }

   private void copy(HudModule module) {
      HudSettings settings = this.w.hud.settings();
      if (settings != null) {
         String code = ProfileCode.encode(settings, settings.activeProfile());
         if (code != null && code.length() <= 4096) {
            Clipboard.set(code);
            this.w.say(Lang.tr("vw.copied"));
            UiSounds.toggle(true);
         } else {
            this.w.say(Lang.tr("mods.share_too_big"));
            UiSounds.error();
         }
      }
   }

   private float height(HudModule module, HudOption option, float width) {
      if (option instanceof HudOption.Range) {
         return this.kit.u(46.0F);
      } else if (option instanceof HudOption.Choice && this.segmented(module, (HudOption.Choice)option, width)) {
         return this.kit.u(60.0F);
      } else {
         return option instanceof HudOption.Color && option.id.equals(this.colours) ? this.kit.u(64.0F) : this.kit.u(28.0F);
      }
   }

   private boolean segmented(HudModule module, HudOption.Choice choice, float width) {
      int n = choice.values.size();
      if (n >= 2 && n <= 4) {
         float each = (width - this.kit.u(6.0F) * (n - 1)) / n;

         for (int i = 0; i < n; i++) {
            if (this.kit.width(ModuleText.choice(module, choice, i), 13.0F, true) > each - this.kit.u(16.0F)) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private void label(String text, float x, float y, float h, float room, int ink) {
      this.kit.fitMid(text, x, y, h, 14.0F, false, ink, room);
   }

   private void control(HudModule module, ModuleState state, HudOption option, float rx, float ry, float rw, float rh) {
      String id = option.id;
      String name = ModuleText.option(module, option);
      String key = "vw:set:" + id;
      float lineH = this.kit.u(28.0F);
      float right = rx + rw;
      if (option instanceof HudOption.Toggle) {
         boolean value = state.bool(id);
         this.label(name, rx, ry, lineH, rw * 0.72F, -855051);
         this.kit
            .toggle(
               right - this.kit.u(34.0F), ry + (lineH - this.kit.u(20.0F)) / 2.0F, this.kit.to("vw:opt:" + module.id() + ":" + id, value ? 1.0F : 0.0F, 120L)
            );
         this.kit.hit(key, rx, ry, rw, rh, () -> {
            state.set(id, !value);
            this.w.hud.save();
            this.w.touched(module.id());
            UiSounds.toggle(!value);
         });
      } else if (option instanceof HudOption.Range) {
         this.slider(module, state, (HudOption.Range)option, name, rx, ry, rw);
      } else if (option instanceof HudOption.Choice) {
         HudOption.Choice choice = (HudOption.Choice)option;
         int index = Math.max(0, choice.values.indexOf(state.text(id)));
         int count = choice.values.size();
         if (this.segmented(module, choice, rw)) {
            this.label(name, rx, ry, this.kit.u(20.0F), rw, -855051);
            float each = (rw - this.kit.u(6.0F) * (count - 1)) / count;
            float cy = ry + this.kit.u(28.0F);
            float ch = this.kit.u(32.0F);

            for (int i = 0; i < count; i++) {
               int pick = i;
               float cx = rx + i * (each + this.kit.u(6.0F));
               boolean on = i == index;
               String seg = key + ":" + i;
               float lit = this.kit.lit(seg, cx, cy, each, ch);
               this.kit.plate(cx, cy, each, ch, 5.0F, on ? this.kit.accA(0.12F) : MenuLook.mix(251658239, 402653183, lit));
               if (on) {
                  this.kit.ring(cx, cy, each, ch, 5.0F, 2.0F, this.kit.acc);
               }

               String value = ModuleText.choice(module, choice, i);
               this.kit.textMid(value, cx + (each - this.kit.width(value, 13.0F, true)) / 2.0F, cy, ch, 13.0F, true, on ? -855051 : -1275923467);
               this.kit.hit(seg, cx, cy, each, ch, () -> {
                  state.set(id, choice.values.get(pick));
                  this.w.hud.save();
                  this.w.touched(module.id());
               });
            }
         } else {
            this.label(name, rx, ry, lineH, rw * 0.5F, -855051);
            String shown = index < count ? ModuleText.choice(module, choice, index) : "";
            float cw = Math.min(this.kit.u(160.0F), rw * 0.5F);
            float cx = right - cw;
            float lit = this.kit.lit(key, cx, ry, cw, lineH);
            this.kit.plate(cx, ry, cw, lineH, 5.0F, MenuLook.mix(251658239, 402653183, lit));
            this.kit.fitMid(shown, cx + this.kit.u(10.0F), ry, lineH, 13.0F, false, -855051, cw - this.kit.u(34.0F));
            this.kit.icon("arrow-down-s", cx + cw - this.kit.u(22.0F), ry + (lineH - this.kit.u(16.0F)) / 2.0F, 16.0F, 1894970357);
            this.kit.hit(key, cx, ry, cw, lineH, button -> {
               int next = button == 1 ? (index - 1 + count) % count : (index + 1) % count;
               state.set(id, choice.values.get(next));
               this.w.hud.save();
               this.w.touched(module.id());
            });
         }
      } else if (option instanceof HudOption.Color) {
         this.colour(module, state, (HudOption.Color)option, name, rx, ry, rw);
      } else if (!(option instanceof HudOption.Key)) {
         this.label(name, rx, ry, lineH, rw * 0.6F, -855051);
         String edit = Lang.tr("vw.edit");
         float bw = this.kit.width(edit, 13.0F, true) + this.kit.u(24.0F);
         this.kit.button(key, right - bw, ry, bw, 28.0F, null, edit, 1, () -> this.w.classic = true);
      } else {
         boolean waiting = this.w.menu.capturingKey(module.id(), id);
         String keyName = this.w.hud.keyName(state.text(id));
         String taken = !waiting && keyName != null ? this.w.menu.keyConflict(module, id, state.text(id)) : null;
         this.label(taken == null ? name : Lang.tr("vw.key_taken", taken), rx, ry, lineH, rw * 0.6F, taken == null ? -855051 : -20434);
         this.kit
            .key(
               key,
               right,
               ry + this.kit.u(2.0F),
               24.0F,
               waiting ? Lang.tr("menu.module.press_key") : (keyName == null ? Lang.tr("vw.none") : keyName),
               waiting,
               taken != null,
               () -> this.w.menu.captureKey(module.id(), id)
            );
      }
   }

   private void slider(HudModule module, ModuleState state, HudOption.Range range, String name, float rx, float ry, float rw) {
      final String id = range.id;
      int value = state.integer(id);
      this.kit.fitMid(name, rx, ry, this.kit.u(20.0F), 14.0F, false, -855051, rw * 0.7F);
      String shown = value + ModuleText.unit(module, range);
      this.kit.textMid(shown, rx + rw - this.kit.width(shown, 14.0F, true), ry, this.kit.u(20.0F), 14.0F, true, this.kit.accHi);
      float trackX = rx + this.kit.u(6.0F);
      float trackW = rw - this.kit.u(12.0F);
      float trackY = ry + this.kit.u(28.0F);
      HudMenu.Slider slider = new HudMenu.Slider("vw:sl:" + module.id() + ":" + id) {
         @Override
         void set(float fraction) {
            int steps = Math.max(1, (range.max - range.min) / Math.max(1, range.step));
            int picked = range.min + Math.round(fraction * steps) * range.step;
            state.set(id, Math.max(range.min, Math.min(range.max, picked)));
         }
      };
      slider.x = Math.round(trackX);
      slider.width = Math.round(trackW);
      float stored = range.max == range.min ? 0.0F : (float)(value - range.min) / (range.max - range.min);
      boolean held = this.w.menu.holding(slider);
      float f = held ? Math.max(0.0F, Math.min(1.0F, (this.w.menu.lastMouseX() - trackX) / Math.max(1.0F, trackW))) : stored;
      float railY = trackY + this.kit.u(6.0F);
      this.kit.rect(trackX, railY, trackW, this.kit.u(6.0F), 452984831);
      this.kit.rect(trackX, railY, trackW * f, this.kit.u(6.0F), this.kit.acc);
      float kw = this.kit.u(12.0F);
      float kh = this.kit.u(18.0F);
      float kx = trackX + trackW * f - kw / 2.0F;
      float ky = railY + this.kit.u(3.0F) - kh / 2.0F;
      this.kit.plate(kx, ky + this.kit.u(3.0F), kw, kh, 3.0F, 1929379840);
      this.kit
         .plate(kx, ky, kw, kh, 3.0F, !held && !this.kit.over(trackX - this.kit.u(6.0F), trackY, trackW + this.kit.u(12.0F), this.kit.u(18.0F)) ? -1644566 : -1);
      this.kit.hit("vw:set:" + id, trackX - this.kit.u(6.0F), trackY - this.kit.u(4.0F), trackW + this.kit.u(12.0F), this.kit.u(26.0F), () -> {
         this.w.menu.holdSlider(slider);
         slider.at(this.w.menu.lastMouseX());
         this.w.hud.save();
         this.w.touched(module.id());
      });
   }

   private void when(HudModule module, ModuleState state, float rx, float ry, float rw) {
      this.label(Lang.tr("vw.when"), rx, ry, this.kit.u(20.0F), rw, -855051);
      ModuleState.When[] all = ModuleState.When.values();
      float each = (rw - this.kit.u(6.0F) * (all.length - 1)) / all.length;
      float cy = ry + this.kit.u(28.0F);
      float ch = this.kit.u(32.0F);

      for (int i = 0; i < all.length; i++) {
         ModuleState.When pick = all[i];
         float cx = rx + i * (each + this.kit.u(6.0F));
         boolean on = state.when() == pick;
         String seg = "vw:set:when:" + pick.name().toLowerCase(Locale.ROOT);
         float lit = this.kit.lit(seg, cx, cy, each, ch);
         this.kit.plate(cx, cy, each, ch, 5.0F, on ? this.kit.accA(0.12F) : MenuLook.mix(251658239, 402653183, lit));
         if (on) {
            this.kit.ring(cx, cy, each, ch, 5.0F, 2.0F, this.kit.acc);
         }

         String value = this.kit.fit(Lang.tr("vw.when." + pick.name().toLowerCase(Locale.ROOT)), 13.0F, true, each - this.kit.u(12.0F));
         this.kit.textMid(value, cx + (each - this.kit.width(value, 13.0F, true)) / 2.0F, cy, ch, 13.0F, true, on ? -855051 : -1275923467);
         this.kit.hit(seg, cx, cy, each, ch, () -> {
            state.when(pick);
            this.w.hud.save();
            this.w.touched(module.id());
            UiSounds.tab();
         });
      }
   }

   private void scale(HudModule module, ModuleState state, float rx, float ry, float rw) {
      int percent = Math.round(state.scale() * 100.0F);
      this.kit.fitMid(Lang.tr("vw.size"), rx, ry, this.kit.u(20.0F), 14.0F, false, -855051, rw * 0.7F);
      String shown = percent + " %";
      this.kit.textMid(shown, rx + rw - this.kit.width(shown, 14.0F, true), ry, this.kit.u(20.0F), 14.0F, true, this.kit.accHi);
      float trackX = rx + this.kit.u(6.0F);
      float trackW = rw - this.kit.u(12.0F);
      float trackY = ry + this.kit.u(28.0F);
      float min = 0.5F;
      float max = 3.0F;
      HudMenu.Slider slider = new HudMenu.Slider("vw:sl:" + module.id() + ":scale") {
         @Override
         void set(float fraction) {
            state.scale(0.5F + fraction * 2.5F);
         }
      };
      slider.x = Math.round(trackX);
      slider.width = Math.round(trackW);
      float stored = (state.scale() - 0.5F) / 2.5F;
      boolean held = this.w.menu.holding(slider);
      float f = held ? Math.max(0.0F, Math.min(1.0F, (this.w.menu.lastMouseX() - trackX) / Math.max(1.0F, trackW))) : stored;
      float railY = trackY + this.kit.u(6.0F);
      this.kit.rect(trackX, railY, trackW, this.kit.u(6.0F), 452984831);
      this.kit.rect(trackX, railY, trackW * f, this.kit.u(6.0F), this.kit.acc);
      float kw = this.kit.u(12.0F);
      float kh = this.kit.u(18.0F);
      float kx = trackX + trackW * f - kw / 2.0F;
      float ky = railY + this.kit.u(3.0F) - kh / 2.0F;
      this.kit.plate(kx, ky + this.kit.u(3.0F), kw, kh, 3.0F, 1929379840);
      this.kit
         .plate(kx, ky, kw, kh, 3.0F, !held && !this.kit.over(trackX - this.kit.u(6.0F), trackY, trackW + this.kit.u(12.0F), this.kit.u(18.0F)) ? -1644566 : -1);
      this.kit.hit("vw:set:scale", trackX - this.kit.u(6.0F), trackY - this.kit.u(4.0F), trackW + this.kit.u(12.0F), this.kit.u(26.0F), () -> {
         this.w.menu.holdSlider(slider);
         slider.at(this.w.menu.lastMouseX());
         this.w.hud.save();
         this.w.touched(module.id());
      });
   }

   private void colour(HudModule module, ModuleState state, HudOption.Color colour, String name, float rx, float ry, float rw) {
      String id = colour.id;
      Object raw = state.get(id);
      int argb = raw instanceof Integer ? (Integer)raw : -1;
      float lineH = this.kit.u(28.0F);
      this.label(name, rx, ry, lineH, rw * 0.6F, -855051);
      float sw = this.kit.u(34.0F);
      float sh = this.kit.u(22.0F);
      float sx = rx + rw - sw;
      float sy = ry + (lineH - sh) / 2.0F;
      this.kit.plate(sx, sy, sw, sh, 3.0F, argb | 0xFF000000);
      boolean open = id.equals(this.colours);
      if (open) {
         this.kit.ring(sx, sy, sw, sh, 3.0F, 2.0F, -1);
      }

      this.kit.hit("vw:set:" + id, sx - this.kit.u(4.0F), ry, sw + this.kit.u(8.0F), lineH, () -> {
         this.colours = id.equals(this.colours) ? null : id;
         UiSounds.tab();
      });
      if (open) {
         List<Integer> presets = colour.presets;
         float py = ry + lineH + this.kit.u(8.0F);
         float cs = this.kit.u(28.0F);
         float cx = rx;
         float chipRoom = this.kit.width(Lang.tr("vw.chroma"), 12.0F, true) + this.kit.u(24.0F);
         int fits = Math.max(1, (int)((rw - chipRoom + this.kit.u(8.0F)) / (cs + this.kit.u(8.0F))));

         for (int i = 0; i < Math.min(Math.min(8, fits), presets.size()); i++) {
            int pick = presets.get(i);
            boolean on = (pick | 0xFF000000) == (argb | 0xFF000000);
            this.kit.plate(cx, py, cs, cs, 3.0F, pick | 0xFF000000);
            if (on) {
               this.kit.ring(cx, py, cs, cs, 3.0F, 2.0F, -1);
               this.kit.icon("check", cx + this.kit.u(6.0F), py + this.kit.u(6.0F), 16.0F, VwKit.ink(pick | 0xFF000000));
            }

            this.kit.hit("vw:set:" + id + ":" + i, cx, py, cs, cs, () -> {
               state.set(id, pick);
               this.w.hud.save();
               this.w.touched(module.id());
            });
            cx += cs + this.kit.u(8.0F);
         }

         boolean rainbow = state.chroma(id);
         String word = Lang.tr("vw.chroma");
         float chipW = this.kit.width(word, 12.0F, true) + this.kit.u(16.0F);
         if (cx + chipW <= rx + rw) {
            String chip = "vw:set:" + id + ":chroma";
            float lit = this.kit.lit(chip, cx, py, chipW, cs);
            this.kit.plate(cx, py, chipW, cs, 3.0F, rainbow ? this.kit.accA(0.14F) : MenuLook.mix(251658239, 402653183, lit));
            if (rainbow) {
               this.kit.ring(cx, py, chipW, cs, 3.0F, 2.0F, this.kit.acc);
            }

            this.kit.textMid(word, cx + this.kit.u(8.0F), py, cs, 12.0F, true, rainbow ? -855051 : -1275923467);
            this.kit.hit(chip, cx, py, chipW, cs, () -> {
               state.chroma(id, !rainbow);
               this.w.hud.save();
               this.w.touched(module.id());
               UiSounds.toggle(!rainbow);
            });
         }
      }
   }

   private static List<String> limit(List<String> lines, int max) {
      return lines.size() <= max ? lines : lines.subList(0, max);
   }
}
