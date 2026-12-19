package net.millida.core.hud.visuals.nlu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.millida.core.json.JsonValue;

final class NluActions {
   private static final String[] PRIMARY = new String[]{
      "size", "scale", "strength", "power", "level", "opacity", "alpha", "radius", "length", "speed", "density", "dist", "divisor", "glow"
   };
   private static final Map<String, String> COLOUR_NAME = new HashMap<>();
   private final Nlu nlu;
   private final Nlu.Intent intent;
   private final Nlu.Slots slots;
   private final Nlu.Index ix;
   private final NluContext ctx;
   private final List<Nlu.Token> tokens;

   private NluActions(Nlu nlu, Nlu.Intent intent, Nlu.Slots slots, Nlu.Index ix, NluContext ctx, List<Nlu.Token> tokens) {
      this.nlu = nlu;
      this.intent = intent;
      this.slots = slots;
      this.ix = ix;
      this.ctx = ctx;
      this.tokens = tokens;
   }

   static NluResult respond(Nlu nlu, NluMatch.Win win, List<Nlu.Token> tokens, Nlu.Index ix, NluContext ctx) {
      NluActions c = new NluActions(nlu, win.intent, win.slots, ix, ctx, tokens);
      NluActions.Reply h = c.handle(win.intent.kind);
      if (h == null) {
         return null;
      } else {
         String say = h.say;
         JsonValue template = win.intent.json.get("say");
         if (say == null) {
            say = fill(template.isString() ? template.asString("") : "", h.v);
         }

         if ((say == null || say.isEmpty()) && template.isString()) {
            say = fill(template.asString("").replaceAll("\\{[a-z]+\\}", ""), new HashMap<>());
         }

         List<NluResult.Action> actions = new ArrayList<>();
         if (h.action != null) {
            actions.add(h.action);
         }

         return new NluResult(win.intent.id, NluWords.round3(win.score), say, h.action, actions, h.suggestions);
      }
   }

   static String fill(String template, Map<String, String> v) {
      StringBuffer out = new StringBuffer();
      Matcher m = Pattern.compile("\\{(\\w+)\\}").matcher(template == null ? "" : template);

      while (m.find()) {
         String value = v.get(m.group(1));
         m.appendReplacement(out, Matcher.quoteReplacement(value == null ? "" : value));
      }

      m.appendTail(out);
      return out.toString().replaceAll("\\s+", " ").replaceAll("\\s+([.,!?])", "$1").trim();
   }

   private NluActions.Reply handle(String kind) {
      switch (kind) {
         case "toggle_on":
            return this.toggle(true, "Что включить?", "Включить: ");
         case "toggle_off":
            return this.toggle(false, "Что выключить?", "Выключить: ");
         case "toggle_flip":
            return this.flip();
         case "module_bare":
            return this.bare();
         case "ask":
            return this.ask();
         case "preset":
            return action(new NluResult.Action("preset", null, null, this.intent.text("preset"), null, null));
         case "steps":
            return this.steps();
         case "undo":
            return action(NluResult.Action.of("undo"));
         case "reset":
            return action(NluResult.Action.of("reset"));
         case "status":
            return this.status();
         case "open":
            return action(new NluResult.Action("open", null, null, null, this.intent.text("section"), null));
         case "help":
            return action(NluResult.Action.of("help"));
         case "talk":
            return new NluActions.Reply();
         case "repeat":
            return this.repeat();
         case "all_off":
            return this.allOff();
         case "find":
            return this.find();
         case "brighter":
            return this.brightness(1);
         case "darker":
            return this.brightness(-1);
         case "adj_up":
            return this.adjust(1);
         case "adj_down":
            return this.adjust(-1);
         case "adj_max":
            return this.extreme(true);
         case "adj_min":
            return this.extreme(false);
         case "adj_set":
            return this.set();
         case "color_set":
            return this.colour();
         default:
            return null;
      }
   }

   private static NluActions.Reply action(NluResult.Action action) {
      NluActions.Reply r = new NluActions.Reply();
      r.action = action;
      return r;
   }

   private static NluActions.Reply say(String text) {
      NluActions.Reply r = new NluActions.Reply();
      r.say = text;
      return r;
   }

   private List<String> ids() {
      Set<String> out = new LinkedHashSet<>();

      for (Nlu.Span m : this.slots.mod) {
         out.add((String)m.key);
      }

      return new ArrayList<>(out);
   }

   private String names(List<String> ids) {
      List<String> names = new ArrayList<>();

      for (String id : ids) {
         NluContext.Mod m = this.ix.byId.get(id);
         names.add(m != null ? m.name : id);
      }

      if (names.size() <= 1) {
         return names.isEmpty() ? "" : names.get(0);
      } else {
         return names.size() == 2 ? names.get(0) + " и " + names.get(1) : names.get(0) + ", " + names.get(1) + " и ещё " + (names.size() - 2);
      }
   }

   private static Object[] step(String id, String key, Object value) {
      return new Object[]{id, key, value};
   }

   private NluActions.Reply askModule(String question) {
      NluActions.Reply r = new NluActions.Reply();
      r.say = question + " Назови модуль.";
      r.suggestions = new ArrayList<>();

      for (String x : new String[]{"Включи зум", "Выключи прицел", "Включи координаты"}) {
         r.suggestions.add(new String[]{x, x});
      }

      return r;
   }

   private NluActions.Reply toggle(boolean on, String question, String title) {
      List<String> ids = this.ids();
      if (ids.isEmpty()) {
         return this.askModule(question);
      } else {
         List<Object[]> steps = new ArrayList<>();

         for (String id : ids) {
            steps.add(step(id, "on", on));
         }

         NluActions.Reply r = action(NluResult.Action.steps(title + this.names(ids), steps));
         r.v.put("module", this.names(ids));
         return r;
      }
   }

   private NluActions.Reply flip() {
      List<String> ids = this.ids();
      if (ids.isEmpty()) {
         return this.askModule("Что переключить?");
      } else {
         List<Object[]> steps = new ArrayList<>();

         for (String id : ids) {
            NluContext.Mod m = this.ix.byId.get(id);
            steps.add(step(id, "on", m.on == null || !m.on));
         }

         NluActions.Reply r = action(NluResult.Action.steps("Переключить: " + this.names(ids), steps));
         r.v.put("module", this.names(ids));
         return r;
      }
   }

   private NluActions.Reply bare() {
      List<String> ids = this.ids();
      if (ids.isEmpty()) {
         return null;
      } else {
         List<String> off = new ArrayList<>();

         for (String id : ids) {
            NluContext.Mod m = this.ix.byId.get(id);
            if (m.on == null || !m.on) {
               off.add(id);
            }
         }

         if (off.isEmpty()) {
            return say(this.names(ids) + " уже включён.");
         } else {
            List<Object[]> steps = new ArrayList<>();

            for (String idx : off) {
               steps.add(step(idx, "on", Boolean.TRUE));
            }

            NluActions.Reply r = action(NluResult.Action.steps("Включить: " + this.names(off), steps));
            r.say = "Включаю " + this.names(off) + ".";
            return r;
         }
      }
   }

   private NluActions.Reply ask() {
      String what = this.intent.text("ask");
      if ("toggle".equals(what)) {
         return this.askModule("Что именно?");
      } else if (!"servers".equals(what)) {
         return null;
      } else {
         NluActions.Reply r = new NluActions.Reply();
         r.suggestions = new ArrayList<>();

         for (String x : new String[]{"FunTime", "HolyWorld", "Hypixel"}) {
            r.suggestions.add(new String[]{x, "Настрой под " + x});
         }

         return r;
      }
   }

   private NluActions.Reply steps() {
      List<Object[]> out = new ArrayList<>();
      Iterator var2 = this.intent.json.get("steps").items().iterator();

      while (true) {
         List<JsonValue> p;
         String id;
         String key;
         while (true) {
            if (!var2.hasNext()) {
               if (out.isEmpty()) {
                  return say("Таких модулей нет в меню.");
               }

               return action(NluResult.Action.steps(this.intent.text("title"), out));
            }

            JsonValue st = (JsonValue)var2.next();
            p = st.items();
            if (p.size() >= 3) {
               id = p.get(0).asString("");
               key = p.get(1).asString("");
               NluContext.Mod m = this.ix.byId.get(id);
               if (m != null) {
                  if ("on".equals(key)) {
                     break;
                  }

                  boolean has = false;

                  for (NluContext.Setting s : m.settings) {
                     if (s.key.equals(key)) {
                        has = true;
                        break;
                     }
                  }

                  if (has) {
                     break;
                  }
               }
            }
         }

         out.add(step(id, key, value(p.get(2))));
      }
   }

   private static Object value(JsonValue v) {
      if (v.isBoolean()) {
         return v.asBoolean(false);
      } else if (v.isNumber()) {
         return v.asDouble(0.0);
      } else if (v.isString()) {
         return v.asString("");
      } else if (!v.isObject()) {
         return null;
      } else {
         Map<String, Object> out = new LinkedHashMap<>();

         for (String k : v.keys()) {
            out.put(k, value(v.get(k)));
         }

         return out;
      }
   }

   private NluActions.Reply status() {
      int n = 0;
      boolean any = false;

      for (NluContext.Mod m : this.ix.mods) {
         if (m.on != null) {
            any = true;
            if (m.on) {
               n++;
            }
         }
      }

      NluActions.Reply r = action(NluResult.Action.of("status"));
      r.say = !any ? null : (n > 0 ? "Включено: " + n + ". Показываю." : "Пока ничего не включено.");
      return r;
   }

   private NluActions.Reply repeat() {
      String id = this.ctx == null ? null : this.ctx.lastPreset;
      return id != null && !id.isEmpty() ? action(new NluResult.Action("preset", null, null, id, null, null)) : say("Пока нечего повторять.");
   }

   private NluActions.Reply allOff() {
      List<Object[]> steps = new ArrayList<>();

      for (NluContext.Mod m : this.ix.mods) {
         if (Boolean.TRUE.equals(m.on)) {
            steps.add(step(m.id, "on", Boolean.FALSE));
         }
      }

      return steps.isEmpty() ? say("Ничего не включено.") : action(NluResult.Action.steps("Выключить всё", steps));
   }

   private NluActions.Reply find() {
      StringBuilder q = new StringBuilder();

      for (Integer k : this.slots.rest) {
         if (q.length() > 0) {
            q.append(' ');
         }

         q.append(this.tokens.get(k).w);
      }

      String query = q.toString().trim();
      if (query.isEmpty()) {
         return say("Что искать?");
      } else {
         NluActions.Reply r = action(new NluResult.Action("find", null, null, null, null, query));
         r.v.put("query", query);
         return r;
      }
   }

   private static double[] range(NluContext.Setting s) {
      return new double[]{s.min != null ? s.min : 0.0, s.max != null ? s.max : 100.0};
   }

   private static Double current(NluContext.Setting s) {
      return s.value instanceof Number ? ((Number)s.value).doubleValue() : null;
   }

   static double snap(double v, NluContext.Setting s) {
      double step = s.step != null && s.step > 0.0 ? s.step : (s.max != null && s.max - (s.min != null ? s.min : 0.0) <= 3.0 ? 0.05 : 1.0);
      double min = s.min != null ? s.min : 0.0;
      double max = s.max != null ? s.max : 100.0;
      v = Math.min(max, Math.max(min, v));
      v = Math.round((v - min) / step) * step + min;
      String text = NluWords.number(step);
      int dot = text.indexOf(46);
      int dec = dot < 0 ? 0 : text.length() - dot - 1;
      double scale = Math.pow(10.0, dec);
      double clamped = Math.min(max, Math.max(min, v));
      return Math.round(clamped * scale) / scale;
   }

   private static NluContext.Setting primary(NluContext.Mod mod) {
      List<NluContext.Setting> sliders = new ArrayList<>();

      for (NluContext.Setting s : mod.settings) {
         if ("slider".equals(s.type)) {
            sliders.add(s);
         }
      }

      if (sliders.isEmpty()) {
         return null;
      } else {
         for (String p : PRIMARY) {
            for (NluContext.Setting sx : sliders) {
               if (sx.key.equals(p)) {
                  return sx;
               }
            }
         }

         return sliders.get(0);
      }
   }

   private static List<String> labelStems(String label) {
      List<String> out = new ArrayList<>();

      for (String w : NluWords.lower(label).split("[^a-zа-я0-9]+")) {
         if (!w.isEmpty()) {
            out.add(NluWords.stem(w));
         }
      }

      return out;
   }

   private Object[] findSetting(List<NluContext.Mod> mods, List<String[]> words, String[] types) {
      Object[] best = null;
      JsonValue groups = this.nlu.raw.get("settingGroups");

      for (NluContext.Mod mod : mods) {
         for (NluContext.Setting s : mod.settings) {
            if (types == null || Arrays.asList(types).indexOf(s.type) >= 0) {
               double sc = 0.0;
               List<String> lab = labelStems(s.label);

               for (String[] w : words) {
                  if (lab.contains(w[0])) {
                     sc = Math.max(sc, 3.0);
                  }

                  if (w[1] != null && !w[1].isEmpty() && groups.has(w[1])) {
                     JsonValue g = groups.get(w[1]);

                     for (JsonValue key : g.get("keys").items()) {
                        if (key.asString("").equals(s.key)) {
                           sc = Math.max(sc, 2.5);
                        }
                     }

                     for (JsonValue gw : g.get("w").items()) {
                        if (lab.contains(NluWords.stem(NluWords.lower(gw.asString(""))))) {
                           sc = Math.max(sc, 2.4);
                        }
                     }
                  }
               }

               if (sc > 0.0 && (best == null || sc > (Double)best[2])) {
                  best = new Object[]{mod, s, sc};
               }
            }
         }
      }

      return best;
   }

   private List<String[]> settingWords() {
      List<String[]> out = new ArrayList<>();

      for (Nlu.Span sp : this.slots.setting) {
         out.add(new String[]{sp.extra != null ? sp.extra[0] : "", (String)sp.key});
      }

      return out;
   }

   private NluActions.Reply brightness(int dir) {
      List<String> ids = this.ids();
      if (ids.isEmpty() && this.ix.byId.containsKey("fullbright")) {
         ids.add("fullbright");
      }

      if (ids.isEmpty()) {
         return say("Не нашла, что менять.");
      } else {
         List<Object[]> steps = new ArrayList<>();
         Nlu.Span val = this.slots.value.isEmpty() ? null : this.slots.value.get(0);

         for (String id : ids) {
            NluContext.Mod mod = this.ix.byId.get(id);
            List<String[]> bright = new ArrayList<>();
            bright.add(new String[]{"ярк", "strength"});
            List<NluContext.Mod> one = new ArrayList<>();
            one.add(mod);
            Object[] cand = this.findSetting(one, bright, new String[]{"slider"});
            NluContext.Setting s = cand != null ? (NluContext.Setting)cand[1] : primary(mod);
            if (s != null) {
               double[] r = range(s);
               Double cur = current(s);
               double now = cur != null ? cur : (r[0] + r[1]) / 2.0;
               double delta = val != null && !val.pct ? (Double)val.key : Math.max(s.step != null && s.step > 0.0 ? s.step : 1.0, (r[1] - r[0]) * 0.25);
               double nv = snap(now + dir * delta, s);
               if (dir > 0 && !Boolean.TRUE.equals(mod.on)) {
                  steps.add(step(id, "on", Boolean.TRUE));
               }

               if (dir < 0 && nv <= r[0]) {
                  steps.add(step(id, "on", Boolean.FALSE));
               } else {
                  steps.add(step(id, s.key, nv));
               }
            } else {
               steps.add(step(id, "on", dir > 0));
            }
         }

         return action(NluResult.Action.steps(dir > 0 ? "Ярче" : "Темнее", steps));
      }
   }

   private List<Object[]> targets() {
      List<String> ids = this.ids();
      List<NluContext.Mod> mods = new ArrayList<>();

      for (String id : ids) {
         mods.add(this.ix.byId.get(id));
      }

      List<String[]> words = this.settingWords();
      List<Object[]> out = new ArrayList<>();
      if (mods.isEmpty() && !words.isEmpty()) {
         List<NluContext.Mod> on = new ArrayList<>();

         for (NluContext.Mod m : this.ix.mods) {
            if (Boolean.TRUE.equals(m.on)) {
               on.add(m);
            }
         }

         Object[] f = this.findSetting(on, words, null);
         if (f == null) {
            f = this.findSetting(this.ix.mods, words, null);
         }

         if (f != null) {
            out.add(new Object[]{f[0], f[1]});
         }

         return out;
      } else {
         for (NluContext.Mod mod : mods) {
            List<NluContext.Mod> one = new ArrayList<>();
            one.add(mod);
            Object[] fx = words.isEmpty() ? null : this.findSetting(one, words, null);
            if (fx != null) {
               out.add(new Object[]{mod, fx[1]});
            } else if (words.isEmpty()) {
               NluContext.Setting p = primary(mod);
               if (p != null) {
                  out.add(new Object[]{mod, p});
               }
            }
         }

         return out;
      }
   }

   private NluActions.Reply noTarget() {
      List<String> ids = this.ids();
      return !ids.isEmpty() ? say("У " + this.names(ids) + " нет такой настройки.") : say("Какую настройку? Назови модуль.");
   }

   private NluActions.Reply adjust(int dir) {
      List<Object[]> tg = this.targets();
      if (tg.isEmpty()) {
         return this.noTarget();
      } else {
         List<Object[]> steps = new ArrayList<>();
         Nlu.Span val = this.slots.value.isEmpty() ? null : this.slots.value.get(0);
         String lastValue = null;
         String lastLabel = "";

         for (Object[] t : tg) {
            NluContext.Mod mod = (NluContext.Mod)t[0];
            NluContext.Setting s = (NluContext.Setting)t[1];
            if ("slider".equals(s.type)) {
               double[] r = range(s);
               Double cur = current(s);
               double now = cur != null ? cur : (r[0] + r[1]) / 2.0;
               double delta = val != null && !val.pct ? (Double)val.key : Math.max(s.step != null && s.step > 0.0 ? s.step : 1.0, (r[1] - r[0]) * 0.25);
               if (val != null && val.pct) {
                  delta = (r[1] - r[0]) * (Double)val.key / 100.0;
               }

               double nv = snap(now + dir * delta, s);
               steps.add(step(mod.id, s.key, nv));
               lastValue = NluWords.number(nv);
               lastLabel = s.label;
            } else if ("select".equals(s.type) && s.options != null && !s.options.isEmpty()) {
               int idx = s.options.indexOf(s.value instanceof String ? (String)s.value : "");
               if (idx < 0) {
                  idx = 0;
               }

               int ni = Math.max(0, Math.min(s.options.size() - 1, idx + dir));
               steps.add(step(mod.id, s.key, s.options.get(ni)));
               lastValue = s.options.get(ni);
               lastLabel = s.label;
            } else if ("toggle".equals(s.type)) {
               steps.add(step(mod.id, s.key, dir > 0));
               lastValue = dir > 0 ? "вкл" : "выкл";
               lastLabel = s.label;
            }
         }

         if (steps.isEmpty()) {
            return this.noTarget();
         } else {
            NluActions.Reply r = action(NluResult.Action.steps(dir > 0 ? "Больше" : "Меньше", steps));
            r.v.put("setting", lastLabel);
            r.v.put("value", lastValue);
            return r;
         }
      }
   }

   private NluActions.Reply extreme(boolean high) {
      List<Object[]> tg = this.targets();
      if (tg.isEmpty()) {
         return this.noTarget();
      } else {
         List<Object[]> steps = new ArrayList<>();
         String lastLabel = "";

         for (Object[] t : tg) {
            NluContext.Mod mod = (NluContext.Mod)t[0];
            NluContext.Setting s = (NluContext.Setting)t[1];
            if ("slider".equals(s.type)) {
               double[] r = range(s);
               steps.add(step(mod.id, s.key, snap(high ? r[1] : r[0], s)));
               lastLabel = s.label;
            } else if ("toggle".equals(s.type)) {
               steps.add(step(mod.id, s.key, high));
               lastLabel = s.label;
            }
         }

         if (steps.isEmpty()) {
            return this.noTarget();
         } else {
            NluActions.Reply r = action(NluResult.Action.steps(high ? "Максимум" : "Минимум", steps));
            r.v.put("setting", lastLabel);
            return r;
         }
      }
   }

   private NluActions.Reply set() {
      Nlu.Span opt = this.slots.option.isEmpty() ? null : this.slots.option.get(0);
      Nlu.Span val = this.slots.value.isEmpty() ? null : this.slots.value.get(0);
      if (opt != null && opt.extra != null) {
         NluContext.Mod mod = this.ix.byId.get(opt.key);
         List<Object[]> steps = new ArrayList<>();
         steps.add(step((String)opt.key, opt.extra[0], opt.extra[1]));
         NluActions.Reply r = action(NluResult.Action.steps("Вид", steps));
         String label = "";

         for (NluContext.Setting s : mod.settings) {
            if (s.key.equals(opt.extra[0])) {
               label = s.label;
               break;
            }
         }

         r.v.put("setting", label);
         r.v.put("value", opt.extra[1]);
         return r;
      } else if (val == null) {
         return this.noTarget();
      } else {
         List<Object[]> tg = new ArrayList<>();

         for (Object[] t : this.targets()) {
            String type = ((NluContext.Setting)t[1]).type;
            if ("slider".equals(type) || "toggle".equals(type)) {
               tg.add(t);
            }
         }

         if (tg.isEmpty()) {
            return this.noTarget();
         } else {
            List<Object[]> steps = new ArrayList<>();
            String lastValue = null;
            String lastLabel = "";
            double number = (Double)val.key;

            for (Object[] tx : tg) {
               NluContext.Mod mod = (NluContext.Mod)tx[0];
               NluContext.Setting sx = (NluContext.Setting)tx[1];
               if ("slider".equals(sx.type)) {
                  double v = snap(number, sx);
                  steps.add(step(mod.id, sx.key, v));
                  lastValue = NluWords.number(v);
               } else {
                  steps.add(step(mod.id, sx.key, number != 0.0));
                  lastValue = number != 0.0 ? "вкл" : "выкл";
               }

               lastLabel = sx.label;
            }

            NluActions.Reply r = action(NluResult.Action.steps("Значение", steps));
            r.v.put("setting", lastLabel);
            r.v.put("value", lastValue);
            return r;
         }
      }
   }

   private NluActions.Reply colour() {
      Nlu.Span col = this.slots.colour.isEmpty() ? null : this.slots.colour.get(0);
      if (col == null) {
         return null;
      } else {
         String key = (String)col.key;
         JsonValue spec = this.nlu.raw.get("colors").get(key);
         Map<String, Object> val = new LinkedHashMap<>();
         val.put("hex", spec.get("hex").asString("#FFFFFF"));
         val.put("a", 1.0);
         val.put("chroma", spec.get("chroma").asBoolean(false));
         val.put("speed", 1.0);
         List<String> ids = this.ids();
         List<NluContext.Mod> mods = new ArrayList<>();
         if (!ids.isEmpty()) {
            for (String id : ids) {
               mods.add(this.ix.byId.get(id));
            }
         } else {
            for (NluContext.Mod m : this.ix.mods) {
               if (Boolean.TRUE.equals(m.on)) {
                  mods.add(m);
               }
            }
         }

         List<Object[]> steps = new ArrayList<>();

         for (NluContext.Mod mx : mods) {
            NluContext.Setting pick = null;

            for (NluContext.Setting s : mx.settings) {
               if ("color".equals(s.type) && (pick == null || "color".equals(s.key) && !"color".equals(pick.key))) {
                  pick = s;
               }
            }

            if (pick != null) {
               steps.add(step(mx.id, pick.key, val));
            }
         }

         String name = COLOUR_NAME.get(key);
         if (steps.isEmpty()) {
            return say(!ids.isEmpty() ? "У " + this.names(ids) + " нет цвета." : "Нет включённых модулей с цветом.");
         } else {
            NluActions.Reply r = action(NluResult.Action.steps("Цвет: " + name, steps));
            r.v.put("module", !ids.isEmpty() ? this.names(ids) : "всё включённое");
            r.v.put("color", "rainbow".equals(key) ? "радугу" : name);
            return r;
         }
      }
   }

   static {
      String[] pairs = new String[]{
         "red",
         "красный",
         "green",
         "зелёный",
         "blue",
         "синий",
         "cyan",
         "голубой",
         "yellow",
         "жёлтый",
         "orange",
         "оранжевый",
         "purple",
         "фиолетовый",
         "pink",
         "розовый",
         "white",
         "белый",
         "black",
         "чёрный",
         "gray",
         "серый",
         "rainbow",
         "радугу"
      };

      for (int i = 0; i < pairs.length; i += 2) {
         COLOUR_NAME.put(pairs[i], pairs[i + 1]);
      }
   }

   static final class Reply {
      NluResult.Action action;
      String say;
      List<String[]> suggestions;
      final Map<String, String> v = new HashMap<>();
   }
}
