package net.millida.core.hud.visuals.nlu;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;
import net.millida.core.platform.Resources;

public final class Nlu {
   static final String RESOURCE = "/assets/millida/menu/milli-intents.json";
   static final double THRESHOLD = 0.6;
   private static final Pattern SPLIT = Pattern.compile(
      "\\s*(?:,|;|\\+|\\s+и\\s+|\\s+а потом\\s+|\\s+потом\\s+|\\s+затем\\s+|\\s+также\\s+|\\s+а еще\\s+|\\s+а ещё\\s+|\\s+and then\\s+|\\s+then\\s+|\\s+and\\s+|\\s+плюс\\s+)\\s*",
      66
   );
   private static final Set<String> CARRY_OK = new HashSet<>(Arrays.asList("toggle_on", "toggle_off", "toggle_flip", "color_set"));
   private static volatile Nlu shared;
   final JsonValue raw;
   final Set<String> vocab = new HashSet<>();
   final Set<String> commands = new HashSet<>();
   final Map<Integer, List<String>> vocabByLength = new HashMap<>();
   final Set<String> stop = new HashSet<>();
   final Map<String, String> colourOf = new LinkedHashMap<>();
   final Map<String, String> groupWord = new LinkedHashMap<>();
   final Map<String, List<String>> moduleAliases = new HashMap<>();
   final List<Nlu.Intent> intents = new ArrayList<>();
   final Map<String, Nlu.Intent> byId = new HashMap<>();
   final List<NluContext.Mod> defaultMods = new ArrayList<>();
   private Nlu.Index defaultIndex;
   private Nlu.Index lastIndex;
   private NluContext lastContext;
   private final NluMatch match = new NluMatch(this);

   private Nlu(JsonValue json) {
      this.raw = json;
      this.compile(json);
   }

   public static Nlu get() {
      Nlu read = shared;
      if (read == null) {
         read = parse(text());
         shared = read;
      }

      return read;
   }

   public static Nlu parse(String json) {
      JsonValue root;
      try {
         root = Json.parse(json);
      } catch (RuntimeException var3) {
         root = Json.parse("{}");
      }

      return new Nlu(root);
   }

   private static String text() {
      InputStream in = Resources.open("/assets/millida/menu/milli-intents.json");
      if (in == null) {
         return "{}";
      } else {
         String buffer;
         try {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] bufferx = new byte[16384];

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

   public List<String> intentIds() {
      List<String> out = new ArrayList<>();

      for (Nlu.Intent intent : this.intents) {
         out.add(intent.id);
      }

      return out;
   }

   private void addVocab(String s, boolean command) {
      if (s != null && !s.isEmpty()) {
         this.vocab.add(s);
         if (command) {
            this.commands.add(s);
         }
      }
   }

   boolean knownBase(String s) {
      return this.vocab.contains(s);
   }

   static List<Nlu.Term> parsePattern(String text) {
      List<Nlu.Term> terms = new ArrayList<>();

      for (String part : text.trim().split("\\s+")) {
         if (!part.isEmpty()) {
            String t = part;
            boolean optional = false;
            if (part.charAt(0) == '?') {
               optional = true;
               t = part.substring(1);
            }

            if (t.length() > 2 && t.charAt(0) == '{' && t.charAt(t.length() - 1) == '}' && t.substring(1, t.length() - 1).matches("\\w+")) {
               terms.add(new Nlu.Term(optional, t.substring(1, t.length() - 1), null));
            } else {
               List<List<String>> alts = new ArrayList<>();

               for (String alt : t.split("\\|")) {
                  if (!alt.isEmpty()) {
                     List<String> stems = NluWords.phraseStems(alt);
                     if (!stems.isEmpty()) {
                        alts.add(stems);
                     }
                  }
               }

               if (!alts.isEmpty()) {
                  terms.add(new Nlu.Term(optional, null, alts));
               }
            }
         }
      }

      return terms;
   }

   private void compile(JsonValue json) {
      for (JsonValue w : json.get("stop").items()) {
         for (String x : w.asString("").split("_", -1)) {
            this.stop.add(NluWords.stem(NluWords.lower(x)));
         }
      }

      for (JsonValue item : json.get("intents").items()) {
         Nlu.Intent intent = new Nlu.Intent(item);

         for (JsonValue p : item.get("patterns").items()) {
            List<Nlu.Term> terms = parsePattern(p.asString(""));
            int required = 0;

            for (Nlu.Term term : terms) {
               if (term.alts != null) {
                  for (List<String> alt : term.alts) {
                     for (String s : alt) {
                        this.addVocab(s, true);
                     }
                  }
               }

               if (!term.optional) {
                  required++;
               }
            }

            if (required > 0) {
               intent.pats.add(new Nlu.Pat(terms));
            }
         }

         this.intents.add(intent);
         this.byId.put(intent.id, intent);
      }

      JsonValue colours = json.get("colors");

      for (String key : colours.keys()) {
         for (JsonValue w : colours.get(key).get("ru").items()) {
            List<String> st = NluWords.phraseStems(w.asString(""));
            if (st.size() == 1) {
               this.colourOf.put(st.get(0), key);
               this.addVocab(st.get(0), false);
            }
         }
      }

      JsonValue groups = json.get("settingGroups");

      for (String g : groups.keys()) {
         for (JsonValue wx : groups.get(g).get("w").items()) {
            String st = NluWords.stem(NluWords.lower(wx.asString("")));
            this.groupWord.put(st, g);
            this.addVocab(st, false);
         }
      }

      for (JsonValue m : json.get("modules").items()) {
         String id = m.get("id").asString("");
         List<String> aliases = new ArrayList<>();

         for (JsonValue a : m.get("a").items()) {
            String al = a.asString("");
            aliases.add(al);
            String norm = NluWords.lower(al).replaceAll("[^a-zа-я0-9_ ]+", " ").trim().replaceAll("\\s+", "_");

            for (String s : NluWords.phraseStems(norm)) {
               this.addVocab(s, false);
            }
         }

         this.moduleAliases.put(id, aliases);
         this.defaultMods.add(new NluContext.Mod(id, m.get("name").asString(id), null, null));
      }

      for (String wx : this.vocab) {
         List<String> list = this.vocabByLength.get(wx.length());
         if (list == null) {
            list = new ArrayList<>();
            this.vocabByLength.put(wx.length(), list);
         }

         list.add(wx);
      }

      for (List<String> list : this.vocabByLength.values()) {
         Collections.sort(list);
      }
   }

   private Nlu.Index buildIndex(List<NluContext.Mod> mods) {
      Nlu.Index ix = new Nlu.Index(mods);

      for (NluContext.Mod m : mods) {
         ix.byId.put(m.id, m);
         List<String> list = new ArrayList<>();
         list.add(m.name);
         List<String> known = this.moduleAliases.get(m.id);
         if (known != null) {
            list.addAll(known);
         }

         list.add(m.id.replace('_', ' '));
         Set<String> seen = new HashSet<>();

         for (String al : list) {
            if (al != null && !al.isEmpty()) {
               String norm = NluWords.lower(al).replaceAll("[^a-zа-я0-9 ]+", " ").trim().replaceAll("\\s+", " ");
               if (!norm.isEmpty() && seen.add(norm)) {
                  List<String> arr = new ArrayList<>();

                  for (String w : norm.split(" ")) {
                     String s = NluWords.stem(w);
                     if (!s.isEmpty()) {
                        arr.add(s);
                     }
                  }

                  if (!arr.isEmpty()) {
                     for (String s : arr) {
                        Set<String> ids = ix.wordMods.get(s);
                        if (ids == null) {
                           ids = new LinkedHashSet<>();
                           ix.wordMods.put(s, ids);
                        }

                        ids.add(m.id);
                        ix.vocab.add(s);
                     }

                     ix.aliases.add(new Nlu.Alias(m.id, arr, null));
                     if (arr.size() > 1) {
                        StringBuilder joined = new StringBuilder();

                        for (String s : arr) {
                           joined.append(s);
                        }

                        List<String> one = new ArrayList<>();
                        one.add(joined.toString());
                        ix.aliases.add(new Nlu.Alias(m.id, one, null));
                     }
                  }
               }
            }
         }
      }

      return ix;
   }

   private synchronized Nlu.Index index(NluContext ctx) {
      if (ctx != null && !ctx.mods.isEmpty()) {
         if (this.lastContext != ctx || this.lastIndex == null) {
            this.lastIndex = this.buildIndex(ctx.mods);
            this.lastContext = ctx;
         }

         return this.lastIndex;
      } else {
         if (this.defaultIndex == null) {
            this.defaultIndex = this.buildIndex(this.defaultMods);
         }

         return this.defaultIndex;
      }
   }

   NluWords.Known known(Nlu.Index ix) {
      return new NluWords.Known() {
         @Override
         public boolean has(String s) {
            return Nlu.this.vocab.contains(s) || ix != null && ix.vocab.contains(s);
         }
      };
   }

   private double knownScore(List<String> list, NluWords.Known known) {
      if (list.isEmpty()) {
         return 0.0;
      } else {
         double sum = 0.0;

         for (String w : list) {
            String s = NluWords.stem(w);
            if (known.has(s)) {
               sum += 2.0;
            } else if (s.length() >= 4) {
               int tol = NluWords.tolerance(s.length());
               boolean near = false;

               for (int len = s.length() - tol; len <= s.length() + tol && !near; len++) {
                  List<String> arr = this.vocabByLength.get(len);
                  if (arr != null) {
                     for (String word : arr) {
                        if (NluWords.distance(s, word) <= tol) {
                           near = true;
                           break;
                        }
                     }
                  }
               }

               if (near) {
                  sum++;
               }
            }
         }

         return sum / list.size();
      }
   }

   List<Nlu.Token> tokenize(String text, Nlu.Index ix) {
      String t = NluWords.lower(text).replaceAll("([a-zа-я])-([a-zа-я])", "$1$2").replace("+", " плюс ").replaceAll("(^|\\s)-(?=\\s|$)", " минус ");
      NluWords.Known known = this.known(ix);
      List<String> words = new ArrayList<>();

      for (String r : t.trim().split("\\s+")) {
         if (!r.isEmpty()) {
            List<String> a = NluWords.splitClean(r);
            List<String> pick = a;
            boolean lat = NluWords.latin(r);
            boolean cyr = NluWords.cyrillic(r);
            List<String> b = null;
            if (lat && !cyr) {
               b = NluWords.splitClean(NluWords.swapToRussian(r));
            } else if (cyr && !lat) {
               b = NluWords.splitClean(NluWords.swapToEnglish(r));
            }

            if (b != null && !b.isEmpty() && this.knownScore(b, known) > this.knownScore(a, known)) {
               pick = b;
            }

            words.addAll(pick);
         }
      }

      List<Nlu.Token> out = new ArrayList<>();

      for (String w : words) {
         String s = NluWords.stem(w);
         out.add(new Nlu.Token(w, s, this.stop.contains(s)));
      }

      return out;
   }

   private Nlu.One parseOne(String text, NluContext ctx, String carry) {
      Nlu.Index ix = this.index(ctx);
      List<Nlu.Token> tokens = this.tokenize(text, ix);
      if (tokens.isEmpty()) {
         return null;
      } else {
         Nlu.Slots found = this.match.detectSlots(tokens, ix);
         NluMatch.Win win = this.match.best(tokens, found, ix);
         if (carry != null && (win == null || win.score < 0.6) && !found.mod.isEmpty()) {
            int words = 0;

            for (Nlu.Token t : tokens) {
               if (!t.stop) {
                  words++;
               }
            }

            int inMods = 0;

            for (Nlu.Span m : found.mod) {
               inMods += m.n;
            }

            Nlu.Intent ci = this.byId.get(carry);
            if (ci != null && words <= inMods + 1) {
               Nlu.Slots slots = new Nlu.Slots();
               slots.mod = found.mod;
               slots.colour = found.colour;
               slots.value = found.value;
               slots.setting = found.setting;
               slots.option = found.option;
               win = new NluMatch.Win(0.72, 0.72, ci, slots);
            }
         }

         if (win != null && !(win.score < 0.6)) {
            NluResult r = NluActions.respond(this, win, tokens, ix, ctx);
            return r == null ? new Nlu.One(null, null, null, tokens) : new Nlu.One(r, win.intent.kind, win.intent.id, tokens);
         } else {
            return new Nlu.One(null, null, null, tokens);
         }
      }
   }

   public NluResult parse(String text, NluContext ctx) {
      text = text == null ? "" : text.trim();
      Nlu.Index ix0 = this.index(ctx);
      Nlu.One r0 = text.isEmpty() ? null : this.parseOne(text, ctx, null);
      NluResult best0 = r0 != null && r0.result != null ? r0.result : null;
      String[] parts = SPLIT.split(text);
      List<String> pieces = new ArrayList<>();

      for (String p : parts) {
         if (!p.trim().isEmpty()) {
            pieces.add(p.trim());
         }
      }

      if (pieces.size() > 1 && (best0 == null || best0.score < 0.97)) {
         List<NluResult> rs = new ArrayList<>();
         String carry = null;
         boolean ok = true;
         double sum = 0.0;

         for (String piece : pieces) {
            Nlu.One r = this.parseOne(piece, ctx, carry);
            if (r == null || r.result == null) {
               ok = false;
               break;
            }

            rs.add(r.result);
            sum += r.result.score;
            carry = CARRY_OK.contains(r.kind) ? r.id : null;
         }

         if (ok && (best0 == null || sum / rs.size() > best0.score + 0.03)) {
            List<Object[]> steps = new ArrayList<>();
            List<NluResult.Action> actions = new ArrayList<>();
            List<String> titles = new ArrayList<>();
            List<String> says = new ArrayList<>();
            StringBuilder ids = new StringBuilder();

            for (NluResult r : rs) {
               if (r.action != null && "steps".equals(r.action.type)) {
                  steps.addAll(r.action.steps);
                  titles.add(r.action.title);
               } else if (r.action != null) {
                  actions.add(r.action);
               }

               if (!r.say.isEmpty()) {
                  says.add(r.say);
               }

               if (ids.length() > 0) {
                  ids.append('+');
               }

               ids.append(r.intent);
            }

            if (!steps.isEmpty()) {
               actions.add(0, NluResult.Action.steps(join(titles, ", "), steps));
            }

            String say = join(says, " ");
            if (say.trim().split("\\s+").length > 9) {
               say = "Делаю всё по порядку.";
            }

            return new NluResult(ids.toString(), NluWords.round3(sum / rs.size()), say, actions.isEmpty() ? null : actions.get(0), actions, null);
         }
      }

      if (best0 != null) {
         return best0;
      } else if (text.isEmpty()) {
         return new NluResult(null, 0.0, "Скажи, что настроить.", null, null, this.match.suggestions(new ArrayList<>(), ix0));
      } else {
         List<Nlu.Token> tokens = r0 != null ? r0.tokens : this.tokenize(text, ix0);
         return new NluResult(null, 0.0, "Не понял. Может, так:", null, null, this.match.suggestions(tokens, ix0));
      }
   }

   static String join(List<String> parts, String by) {
      StringBuilder out = new StringBuilder();

      for (String p : parts) {
         if (out.length() > 0) {
            out.append(by);
         }

         out.append(p);
      }

      return out.toString();
   }

   static final class Alias {
      final String key;
      final List<String> arr;
      final String[] extra;

      Alias(String key, List<String> arr, String[] extra) {
         this.key = key;
         this.arr = arr;
         this.extra = extra;
      }
   }

   static final class Index {
      final List<Nlu.Alias> aliases = new ArrayList<>();
      final Map<String, Set<String>> wordMods = new HashMap<>();
      final Set<String> vocab = new HashSet<>();
      final Map<String, NluContext.Mod> byId = new LinkedHashMap<>();
      final List<NluContext.Mod> mods;

      Index(List<NluContext.Mod> mods) {
         this.mods = mods;
      }
   }

   static final class Intent {
      final JsonValue json;
      final String id;
      final String kind;
      final List<Nlu.Pat> pats = new ArrayList<>();

      Intent(JsonValue json) {
         this.json = json;
         this.id = json.get("id").asString("");
         this.kind = json.get("kind").asString("");
      }

      String text(String key) {
         JsonValue value = this.json.get(key);
         return value.isString() ? value.asString(null) : null;
      }

      double number(String key) {
         return this.json.get(key).asDouble(0.0);
      }
   }

   static final class One {
      final NluResult result;
      final String kind;
      final String id;
      final List<Nlu.Token> tokens;

      One(NluResult result, String kind, String id, List<Nlu.Token> tokens) {
         this.result = result;
         this.kind = kind;
         this.id = id;
         this.tokens = tokens;
      }
   }

   static final class Pat {
      final List<Nlu.Term> terms;

      Pat(List<Nlu.Term> terms) {
         this.terms = terms;
      }
   }

   static final class Slots {
      List<Nlu.Span> mod = new ArrayList<>();
      List<Nlu.Span> colour = new ArrayList<>();
      List<Nlu.Span> value = new ArrayList<>();
      List<Nlu.Span> setting = new ArrayList<>();
      List<Nlu.Span> option = new ArrayList<>();
      List<Integer> rest = new ArrayList<>();

      List<Nlu.Span> of(String key) {
         if ("mod".equals(key)) {
            return this.mod;
         } else if ("color".equals(key)) {
            return this.colour;
         } else if ("value".equals(key)) {
            return this.value;
         } else {
            return "setting".equals(key) ? this.setting : this.option;
         }
      }

      void put(String key, List<Nlu.Span> spans) {
         if ("mod".equals(key)) {
            this.mod = spans;
         } else if ("color".equals(key)) {
            this.colour = spans;
         } else if ("value".equals(key)) {
            this.value = spans;
         } else if ("setting".equals(key)) {
            this.setting = spans;
         } else {
            this.option = spans;
         }
      }
   }

   static final class Span {
      final int i;
      final int n;
      final Object key;
      final double score;
      final String[] extra;
      final boolean pct;

      Span(int i, int n, Object key, double score, String[] extra, boolean pct) {
         this.i = i;
         this.n = n;
         this.key = key;
         this.score = score;
         this.extra = extra;
         this.pct = pct;
      }
   }

   static final class Term {
      final boolean optional;
      final String slot;
      final List<List<String>> alts;

      Term(boolean optional, String slot, List<List<String>> alts) {
         this.optional = optional;
         this.slot = slot;
         this.alts = alts;
      }
   }

   static final class Token {
      final String w;
      final String s;
      final boolean stop;

      Token(String w, String s, boolean stop) {
         this.w = w;
         this.s = s;
         this.stop = stop;
      }
   }
}
