package net.millida.core.hud.view;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.millida.core.hud.AnarchyProfile;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.StateSnapshot;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.visuals.AssemblyStep;
import net.millida.core.hud.visuals.Audience;
import net.millida.core.i18n.Lang;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.platform.Resources;
import net.millida.core.sound.UiSounds;

final class VwPresets {
   static final String RESOURCE = "/assets/millida/menu/presets-menu.json";
   static final float GAP = 12.0F;
   private static volatile VwPresets.Book book;
   private final VisualsWindow w;
   private final VwKit kit;
   int scroll;
   int scrollMax;
   static final String[] SCOPE = new String[]{"visuals", "hud", "utilities", "optimization"};
   static final String[] ROWS = new String[]{"mine", "modes", "styles", "servers"};
   private int scrollTo = -1;
   private final float[] rowAt = new float[ROWS.length];

   VwPresets(VisualsWindow window) {
      this.w = window;
      this.kit = window.kit;
   }

   static VwPresets.Book book() {
      VwPresets.Book read = book;
      if (read == null) {
         read = parse(text());
         book = read;
      }

      return read;
   }

   private static String text() {
      InputStream in = Resources.open("/assets/millida/menu/presets-menu.json");
      if (in == null) {
         return "{}";
      } else {
         String buffer;
         try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] bufferx = new byte[8192];

            int read;
            while ((read = in.read(bufferx)) != -1) {
               bytes.write(bufferx, 0, read);
            }

            return new String(bytes.toByteArray(), "UTF-8");
         } catch (Exception var14) {
            buffer = "{}";
         } finally {
            try {
               in.close();
            } catch (Exception var13) {
            }
         }

         return buffer;
      }
   }

   static VwPresets.Book parse(String json) {
      VwPresets.Book out = new VwPresets.Book();

      JsonValue root;
      try {
         root = Json.parse(json);
      } catch (RuntimeException var10) {
         return out;
      }

      JsonValue sets = root.get("sets");
      if (sets.isObject()) {
         for (String key : sets.keys()) {
            List<String> ids = new ArrayList<>();

            for (JsonValue id : sets.get(key).items()) {
               String text = id.asString(null);
               if (text != null) {
                  ids.add(text);
               }
            }

            out.sets.put(key, ids);
         }
      }

      for (JsonValue idx : root.get("hvhExtra").items()) {
         String text = idx.asString(null);
         if (text != null) {
            out.hvhExtra.add(text);
         }
      }

      read(root.get("modes"), out.modes, false);
      read(root.get("styles"), out.styles, false);
      read(root.get("servers"), out.servers, true);
      return out;
   }

   private static void read(JsonValue list, List<VwPresets.Preset> into, boolean servers) {
      for (JsonValue item : list.items()) {
         String id = item.get("id").asString(null);
         if (id != null) {
            List<Object[]> steps = new ArrayList<>();

            for (JsonValue step : item.get("steps").items()) {
               List<JsonValue> parts = step.items();
               if (parts.size() == 2) {
                  steps.add(new Object[]{parts.get(0).asString(""), parts.get(1)});
               } else if (parts.size() == 3) {
                  steps.add(new Object[]{parts.get(0).asString(""), parts.get(1).asString(""), parts.get(2)});
               }
            }

            VwPresets.Preset preset = new VwPresets.Preset(
               id, item.get("icon").asString(null), item.get("category").asString(null), item.get("name").asString(servers ? id : null), steps
            );
            preset.isServer = servers;
            preset.host = item.get("host").asString(null);
            JsonValue accent = item.get("accent");
            if (accent.isArray() && accent.items().size() >= 3) {
               preset.accent = new int[3];

               for (int i = 0; i < 3; i++) {
                  preset.accent[i] = colour(accent.items().get(i).asString(null), -10566067);
               }

               preset.tone = colour(item.get("tone").asString(null), -14868442);
            }

            into.add(preset);
         }
      }
   }

   static String title(String id) {
      VwPresets.Preset preset = book().get(id);
      if (preset != null && preset.server()) {
         return preset.name;
      } else if (preset != null && preset.name != null && Lang.russian()) {
         return preset.name;
      } else {
         String key = "vw.preset." + id;
         String named = Lang.tr(key);
         return named.equals(key) && preset != null && preset.name != null ? preset.name : named;
      }
   }

   static int colour(String hex, int fallback) {
      return hex != null && hex.matches("#[0-9a-fA-F]{6}") ? 0xFF000000 | Integer.parseInt(hex.substring(1), 16) : fallback;
   }

   static List<Object[]> raw(VwPresets.Book book, VwPresets.Preset preset) {
      if (preset.server() && preset.steps.isEmpty()) {
         String set = "hvh".equals(preset.category) ? "anarchy" : preset.category;
         List<Object[]> out = new ArrayList<>();
         List<String> ids = book.sets.get(set);
         if (ids != null) {
            for (String id : ids) {
               out.add(new Object[]{id, Json.parse("true")});
            }
         }

         if ("hvh".equals(preset.category)) {
            for (String id : book.hvhExtra) {
               out.add(new Object[]{id, Json.parse("true")});
            }
         }

         return out;
      } else {
         return preset.steps;
      }
   }

   static Set<String> scope(Hud hud) {
      Set<String> out = new LinkedHashSet<>();
      VisualsSections map = VisualsSections.get();

      for (HudModule module : hud.registry().modules()) {
         String section = map.section(module.id());
         if (section != null && Arrays.asList(SCOPE).contains(section)) {
            out.add(module.id());
         }
      }

      return out;
   }

   static List<AssemblyStep> plan(Hud hud, VwPresets.Book book, VwPresets.Preset preset, boolean onAnarchy, Set<String> scope) {
      boolean anarchy = "anarchy".equals(preset.category) || onAnarchy && !"hvh".equals(preset.category);
      Map<String, Boolean> want = new LinkedHashMap<>();
      Map<String, Map<String, Object>> values = new HashMap<>();

      for (Object[] step : raw(book, preset)) {
         String id = (String)step[0];
         HudModule module = hud.registry().get(id);
         if (module != null) {
            if (step.length == 2) {
               want.put(id, ((JsonValue)step[1]).asBoolean(false));
            } else {
               HudOption option = module.option((String)step[1]);
               Object value = option == null ? null : option.read((JsonValue)step[2]);
               if (value != null) {
                  Map<String, Object> own = values.get(id);
                  if (own == null) {
                     own = new HashMap<>();
                     values.put(id, own);
                  }

                  own.put(option.id, value);
               }
            }
         }
      }

      List<AssemblyStep> out = new ArrayList<>();

      for (Entry<String, Boolean> each : want.entrySet()) {
         String id = each.getKey();
         HudModule module = hud.registry().get(id);
         if (each.getValue() && usable(hud, module) && (!anarchy || !AnarchyProfile.MODULES.contains(id))) {
            ModuleState state = hud.state(id);
            if (!state.enabled()) {
               out.add(AssemblyStep.turn(id, true));
            }

            Map<String, Object> own = values.get(id);

            for (HudOption option : module.allOptions()) {
               if (look(option)) {
                  Object target = own != null && own.containsKey(option.id) ? own.get(option.id) : option.defaultValue();
                  if (target != null && !target.equals(state.stored(option.id))) {
                     out.add(AssemblyStep.set(id, option.id, target));
                  }
               }
            }
         }
      }

      Set<String> off = new LinkedHashSet<>(scope);

      for (Entry<String, Boolean> eachx : want.entrySet()) {
         if (eachx.getValue() && (!anarchy || !AnarchyProfile.MODULES.contains(eachx.getKey()))) {
            off.remove(eachx.getKey());
         }
      }

      if (anarchy) {
         off.addAll(AnarchyProfile.MODULES);
      }

      for (String id : off) {
         HudModule module = hud.registry().get(id);
         if (module != null && hud.state(id) != null && hud.state(id).enabled() && !hud.locked(module)) {
            out.add(AssemblyStep.turn(id, false));
         }
      }

      return out;
   }

   private static boolean usable(Hud hud, HudModule module) {
      return module != null && hud.listed(module) && hud.available(module) && !hud.locked(module);
   }

   private static boolean look(HudOption option) {
      return option instanceof HudOption.Toggle || option instanceof HudOption.Range || option instanceof HudOption.Choice || option instanceof HudOption.Color;
   }

   static String plural(int n, String key) {
      if (!Lang.russian()) {
         return Lang.tr(key + (n == 1 ? ".one" : ".many"), n);
      } else {
         int tens = n % 100;
         int units = n % 10;
         String form = tens >= 11 && tens <= 14 ? "many" : (units == 1 ? "one" : (units >= 2 && units <= 4 ? "few" : "many"));
         return Lang.tr(key + "." + form, n);
      }
   }

   void apply(VwPresets.Preset preset) {
      boolean onAnarchy = Audience.forServer(this.w.server()) == Audience.ANARCHY;
      Set<String> scope = scope(this.w.hud);
      List<AssemblyStep> steps = plan(this.w.hud, book(), preset, onAnarchy, scope);
      HudSettings settings = this.w.hud.settings();
      String before = settings == null ? "" : settings.activePreset();
      if (steps.isEmpty()) {
         if (settings != null && !preset.id.equals(settings.activePreset())) {
            settings.activePreset(preset.id);
            this.w.hud.save();
         }
      } else {
         if (settings != null && settings.presetBase().isEmpty()) {
            settings.presetBase(StateSnapshot.take(this.w.hud, scope));
         }

         this.w.presetKept = true;
         if (this.w.milli.playSteps(title(preset.id), steps, System.currentTimeMillis())) {
            if (settings != null) {
               settings.activePreset(preset.id);
               this.w.hud.save();
            }

            this.w.presetBefore = before;
         } else {
            this.w.presetKept = false;
         }
      }
   }

   static boolean off(Hud hud) {
      HudSettings settings = hud.settings();
      if (settings != null && !settings.presetBase().isEmpty()) {
         StateSnapshot.put(hud, settings.presetBase());
         settings.presetBase("");
         settings.activePreset("");
         hud.save();
         return true;
      } else {
         return false;
      }
   }

   void render(float x, float y, float width, float h) {
      float left = x + this.kit.u(24.0F);
      float room = width - this.kit.u(48.0F);
      VwPresets.Book book = book();
      HudSettings settings = this.w.hud.settings();
      List<String> mine = settings == null ? Collections.emptyList() : settings.profileNames();
      float gap = this.kit.u(10.0F);
      float minW = this.kit.u(190.0F);
      int cols = Math.max(1, (int)((room + gap) / (minW + gap)));
      float cw = (room - gap * (cols - 1)) / cols;
      float ch = this.kit.u(160.0F);
      boolean base = settings != null && !settings.presetBase().isEmpty();
      int[] counts = new int[]{mine.size() + (base ? 1 : 0), book.modes.size(), book.styles.size(), book.servers.size()};
      float content = 0.0F;

      for (int r = 0; r < ROWS.length; r++) {
         this.rowAt[r] = content;
         int rows = Math.max(1, (counts[r] + cols - 1) / cols);
         content += this.kit.u(36.0F) + rows * (ch + gap) + this.kit.u(8.0F);
      }

      float top = y + this.kit.u(111.0F);
      float bottom = y + h - this.kit.u(16.0F);
      this.scrollMax = Math.max(0, Math.round(content - (bottom - top)));
      if (this.scrollTo >= 0) {
         int target = Math.min(this.scrollTo, this.scrollMax);
         int step = Math.max(1, Math.round(Math.abs(target - this.scroll) * 0.35F));
         this.scroll = this.scroll < target ? Math.min(target, this.scroll + step) : Math.max(target, this.scroll - step);
         if (this.scroll == target) {
            this.scrollTo = -1;
         }
      }

      this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
      this.chips(left, y + this.kit.u(61.0F), room);
      this.kit.c.clip(Math.round(left - this.kit.u(4.0F)), Math.round(top), Math.round(left + room + this.kit.u(4.0F)), Math.round(bottom));
      int mark = this.kit.mark();
      int saveX = this.kit.mx;
      int saveY = this.kit.my;
      if (this.kit.my < top || this.kit.my >= bottom) {
         this.kit.mx = -100000;
         this.kit.my = -100000;
      }

      try {
         String active = settings == null ? "" : settings.activePreset();
         String[] titles = new String[]{Lang.tr("vw.presets.mine"), Lang.tr("vw.presets.modes"), Lang.tr("vw.presets.styles"), Lang.tr("vw.presets.servers")};

         for (int r = 0; r < ROWS.length; r++) {
            float cy = top - this.scroll + this.rowAt[r];
            this.kit.caption(titles[r], left, cy + this.kit.u(10.0F));
            if (r == 0) {
               this.save(left + room, cy + this.kit.u(2.0F));
            }

            cy += this.kit.u(36.0F);
            if (r == 0 && counts[0] == 0) {
               this.kit.text(Lang.tr("vw.presets.mine_empty"), left, cy + this.kit.u(6.0F), 13.0F, false, 1894970357);
            } else {
               for (int i = 0; i < counts[r]; i++) {
                  float tx = left + i % cols * (cw + gap);
                  float ty = cy + i / cols * (ch + gap);
                  if (!(ty + ch < top) && !(ty > bottom)) {
                     if (r == 0) {
                        if (base && i == 0) {
                           this.base(tx, ty, cw, ch, active.isEmpty());
                        } else {
                           this.mine(settings, mine.get(i - (base ? 1 : 0)), tx, ty, cw, ch);
                        }
                     } else {
                        List<VwPresets.Preset> presets = r == 1 ? book.modes : (r == 2 ? book.styles : book.servers);
                        this.tile(book, presets.get(i), tx, ty, cw, ch, presets.get(i).id.equals(active));
                     }
                  }
               }
            }
         }
      } finally {
         this.kit.mx = saveX;
         this.kit.my = saveY;
      }

      this.w.menu.hits().clip(mark, Math.round(top), Math.round(bottom));
      this.kit.c.unclip();
      this.kit.scrollBar(left + room + this.kit.u(10.0F), top, bottom - top, this.scroll, this.scrollMax, content);
   }

   private void chips(float x, float y, float room) {
      String[] labels = new String[]{
         Lang.tr("vw.presets.chip.mine"), Lang.tr("vw.presets.chip.modes"), Lang.tr("vw.presets.chip.styles"), Lang.tr("vw.presets.chip.servers")
      };
      int current = 0;

      for (int r = 0; r < ROWS.length; r++) {
         if (this.rowAt[r] <= this.scroll + this.kit.u(40.0F)) {
            current = r;
         }
      }

      float cx = x;

      for (int rx = 0; rx < ROWS.length; rx++) {
         int row = rx;
         cx += this.w.modules.chip("vw:presets:chip:" + ROWS[rx], cx, y, labels[rx], rx == current, () -> {
            this.scrollTo = Math.round(this.rowAt[row]);
            UiSounds.tab();
         }) + this.kit.u(6.0F);
      }
   }

   private void save(float right, float y) {
      String label = Lang.tr("vw.presets.save");
      float bw = this.kit.width(label, 13.0F, true) + this.kit.u(44.0F);
      this.kit.button("vw:presets:create", right - bw, y, bw, 28.0F, "add", label, 2, () -> {
         HudSettings settings = this.w.hud.settings();
         String made = settings == null ? null : settings.addProfile();
         if (made == null) {
            this.w.say(Lang.tr("mods.profiles_full"));
            UiSounds.error();
         } else {
            this.w.hud.save();
            this.w.say(Lang.tr("vw.presets.saved", HudSettings.shown(made)));
            UiSounds.toggle(true);
         }
      });
   }

   private void card(String key, float x, float y, float tw, float th, boolean active, int frame, String name, Runnable art, Runnable click) {
      int mark = this.kit.mark();
      float lit = this.kit.lit(key, x, y, tw, th);
      float shown = this.kit.to("vw:pt:" + key, active ? 1.0F : 0.0F, 120L);
      if (art == null) {
         this.kit.plate(x, y, tw, th, 10.0F, MenuLook.mix(234881023, 402653183, lit));
      }

      List<String> lines = HudMenu.wrapFace(this.kit.c, name, tw - this.kit.u(20.0F), this.kit.u(14.0F), VwKit.face(true));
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

         this.kit.textCentre(this.kit.fit(line, 14.0F, true, tw - this.kit.u(20.0F)), x + tw / 2.0F, ny + this.kit.u(18.0F) * i, 14.0F, true, -855051);
      }

      this.kit.toggleBig(x + (tw - this.kit.u(40.0F)) / 2.0F, y + th - this.kit.u(34.0F), shown);
      if (shown > 0.01F) {
         this.kit.ring(x, y, tw, th, 10.0F, 2.0F, MenuLook.mix(frame & 16777215, frame, 0.35F + 0.65F * shown));
      }

      this.kit.hitUnder(mark, key, x, y, tw, th, button -> click.run());
   }

   private void base(float x, float y, float tw, float th, boolean active) {
      this.card("vw:presets:base", x, y, tw, th, active, this.kit.acc, Lang.tr("vw.presets.base"), null, this.w::presetOff);
      this.kit.icon("user", x + (tw - this.kit.u(48.0F)) / 2.0F, y + this.kit.u(16.0F), 48.0F, active ? -1 : 1946157055);
   }

   private void mine(HudSettings settings, String name, float x, float y, float tw, float th) {
      boolean active = name.equals(settings.activeProfile());
      this.card("vw:presets:mine:" + name, x, y, tw, th, active, this.kit.acc, HudSettings.shown(name), null, () -> {
         if (!active) {
            String before = settings.activeProfile();
            if (settings.selectProfile(name)) {
               this.w.hud.save();
               this.w.toast(Lang.tr("vw.presets.picked", HudSettings.shown(name)), Lang.tr("vw.give_back"), () -> {
                  if (settings.selectProfile(before)) {
                     this.w.hud.save();
                  }
               });
               UiSounds.toggle(true);
            }
         }
      });
      this.kit.icon("folder", x + (tw - this.kit.u(48.0F)) / 2.0F, y + this.kit.u(16.0F), 48.0F, active ? -1 : 1946157055);
   }

   private void tile(VwPresets.Book book, VwPresets.Preset preset, float x, float y, float tw, float th, boolean active) {
      String key = "vw:preset:" + preset.id;
      if (this.kit.over(x, y, tw, th) && this.w.canPeek()) {
         List<Object[]> raw = raw(book, preset);
         if (!raw.isEmpty()) {
            this.w.peek = (String)raw.get(0)[0];
            this.w.peekAt = this.kit.now;
         }
      }

      boolean server = preset.server() && preset.accent != null;
      Runnable art = null;
      if (server) {
         float lit = this.kit.lit(key, x, y, tw, th);
         art = () -> this.wave(preset, x, y, tw, th, active ? 1.0F : 0.55F + 0.45F * lit);
         art.run();
      }

      this.card(key, x, y, tw, th, active, server ? preset.accent[0] : this.kit.acc, title(preset.id), server ? art : null, () -> {
         if (active) {
            this.w.presetOff();
         } else {
            this.apply(preset);
         }
      });
      float is = this.kit.u(48.0F);
      float ix = x + (tw - is) / 2.0F;
      float iy = y + this.kit.u(16.0F);
      int ink = active ? -1 : -1056964609;
      if (preset.server()) {
         String letter = preset.name.substring(0, 1);
         float ls = this.kit.u(34.0F);
         float lw = Type.width(this.kit.c, letter, Type.Face.BRAND, ls);
         Type.draw(this.kit.c, letter, this.kit.snap(ix + (is - lw) / 2.0F), MenuPixels.mid(this.kit.c, iy, is, ls), Type.Face.BRAND, ls, ink);
      } else {
         this.kit.icon(preset.icon == null ? "star" : preset.icon, ix, iy, 48.0F, ink);
      }
   }

   private void wave(VwPresets.Preset preset, float x, float y, float tw, float th, float strength) {
      this.kit.plate(x, y, tw, th, 10.0F, preset.tone);
      this.kit.c.clip(Math.round(x), Math.round(y), Math.round(x + tw), Math.round(y + th));

      try {
         double t = this.kit.now / 1000.0;
         float[] periods = new float[]{7.0F, 9.0F, 11.0F};

         for (int i = 0; i < 3; i++) {
            double phase = t * 2.0 * Math.PI / periods[i] + i * 2.1;
            float cx = x + tw * (0.5F + 0.38F * (float)Math.sin(phase));
            float cy = y + th * (0.45F + 0.3F * (float)Math.cos(phase * 1.3));
            int rgb = preset.accent[i] & 16777215;

            for (int ring = 5; ring >= 1; ring--) {
               float r = tw * 0.16F * ring;
               int alpha = Math.round(14.0F * strength);
               this.kit.rect(cx - r, cy - r * 0.7F, r * 2.0F, r * 1.4F, alpha << 24 | rgb);
            }
         }
      } finally {
         this.kit.c.unclip();
      }
   }

   static List<String> ids(List<VwPresets.Preset> presets) {
      List<String> out = new ArrayList<>();

      for (VwPresets.Preset preset : presets) {
         out.add(preset.id);
      }

      return Collections.unmodifiableList(out);
   }

   static final class Book {
      final List<VwPresets.Preset> modes = new ArrayList<>();
      final List<VwPresets.Preset> styles = new ArrayList<>();
      final List<VwPresets.Preset> servers = new ArrayList<>();
      final Map<String, List<String>> sets = new LinkedHashMap<>();
      final List<String> hvhExtra = new ArrayList<>();

      VwPresets.Preset get(String id) {
         for (List<VwPresets.Preset> each : Arrays.asList(this.modes, this.styles, this.servers)) {
            for (VwPresets.Preset preset : each) {
               if (preset.id.equals(id)) {
                  return preset;
               }
            }
         }

         return null;
      }
   }

   static final class Preset {
      final String id;
      final String icon;
      final String category;
      final String name;
      final List<Object[]> steps;
      boolean isServer;
      String host;
      int[] accent;
      int tone;

      Preset(String id, String icon, String category, String name, List<Object[]> steps) {
         this.id = id;
         this.icon = icon;
         this.category = category;
         this.name = name;
         this.steps = steps;
         this.isServer = name != null;
      }

      boolean server() {
         return this.isServer;
      }
   }
}
