package net.millida.core.hud.visuals.nlu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.regex.Pattern;

final class NluMatch {
   private static final Pattern NUM = Pattern.compile("^\\d+([.,]\\d+)?%?$");
   private final Nlu nlu;
   private static final Map<String, String> SLOTMAP = new HashMap<>();

   NluMatch(Nlu nlu) {
      this.nlu = nlu;
   }

   private static double seqSim(List<String> win, List<String> arr, NluWords.Known known) {
      double sum = 0.0;

      for (int k = 0; k < arr.size(); k++) {
         double q = NluWords.similarity(win.get(k), arr.get(k), known);
         if (q == 0.0) {
            return 0.0;
         }

         sum += q;
      }

      return sum / arr.size();
   }

   List<Nlu.Span> findSpans(List<Nlu.Token> tokens, List<Nlu.Alias> entries, NluWords.Known known, boolean weak, Map<String, Set<String>> wordMods) {
      int count = tokens.size();
      List<Nlu.Span> cands = new ArrayList<>();

      for (int n = 1; n <= Math.min(4, count); n++) {
         for (int i = 0; i + n <= count; i++) {
            if (n <= 1 || !tokens.get(i).stop && !tokens.get(i + n - 1).stop) {
               List<String> win = new ArrayList<>();
               StringBuilder joined = new StringBuilder();

               for (int k = 0; k < n; k++) {
                  win.add(tokens.get(i + k).s);
                  joined.append(tokens.get(i + k).s);
               }

               String concat = n > 1 && n <= 3 ? joined.toString() : null;

               for (Nlu.Alias en : entries) {
                  double sc = 0.0;
                  int len = en.arr.size();
                  if (len == n) {
                     sc = seqSim(win, en.arr, known);
                  } else if (concat != null && len == 1) {
                     sc = NluWords.similarity(concat, en.arr.get(0), known) * 0.97;
                  } else if (weak && len > n) {
                     for (int s0 = 0; s0 + n <= len && sc == 0.0; s0++) {
                        double q = seqSim(win, en.arr.subList(s0, s0 + n), known);
                        if (q != 0.0) {
                           if (n == 1) {
                              String w0 = win.get(0);
                              if (w0.length() < 5 || this.nlu.commands.contains(w0) || this.nlu.stop.contains(w0)) {
                                 continue;
                              }

                              Set<String> ws = wordMods == null ? null : wordMods.get(w0);
                              if (ws == null || ws.size() > 1) {
                                 continue;
                              }
                           }

                           sc = q * 0.7;
                        }
                     }
                  }

                  double min = len > n && concat == null ? 0.6 : 0.74;
                  if (sc >= min) {
                     cands.add(new Nlu.Span(i, n, en.key, sc, en.extra, false));
                  }
               }
            }
         }
      }

      Collections.sort(cands, new Comparator<Nlu.Span>() {
         public int compare(Nlu.Span a, Nlu.Span b) {
            return Double.compare(b.score + 0.05 * b.n, a.score + 0.05 * a.n);
         }
      });
      boolean[] used = new boolean[count];
      List<Nlu.Span> res = new ArrayList<>();

      for (Nlu.Span c : cands) {
         boolean taken = false;

         for (int k = c.i; k < c.i + c.n; k++) {
            if (used[k]) {
               taken = true;
               break;
            }
         }

         if (!taken) {
            for (int kx = c.i; kx < c.i + c.n; kx++) {
               used[kx] = true;
            }

            res.add(c);
         }
      }

      Collections.sort(res, new Comparator<Nlu.Span>() {
         public int compare(Nlu.Span a, Nlu.Span b) {
            return a.i - b.i;
         }
      });
      return res;
   }

   Nlu.Slots detectSlots(List<Nlu.Token> tokens, Nlu.Index ix) {
      NluWords.Known known = this.nlu.known(ix);
      Nlu.Slots slots = new Nlu.Slots();
      slots.mod = this.findSpans(tokens, ix.aliases, known, true, ix.wordMods);
      boolean[] inMod = new boolean[tokens.size()];

      for (Nlu.Span m : slots.mod) {
         for (int k = m.i; k < m.i + m.n; k++) {
            inMod[k] = true;
         }
      }

      for (int k = 0; k < tokens.size(); k++) {
         if (!inMod[k]) {
            Nlu.Token t = tokens.get(k);
            if (NUM.matcher(t.w).matches()) {
               String digits = t.w.replace(',', '.').replace("%", "");

               double value;
               try {
                  value = Double.parseDouble(digits);
               } catch (NumberFormatException var20) {
                  continue;
               }

               slots.value.add(new Nlu.Span(k, 1, value, 1.0, null, t.w.endsWith("%")));
            } else {
               String ck = this.nlu.colourOf.get(t.s);
               if (ck == null && t.s.length() >= 5) {
                  for (Entry<String, String> c : this.nlu.colourOf.entrySet()) {
                     if (c.getKey().length() >= 5 && NluWords.similarity(t.s, c.getKey(), known) > 0.0) {
                        ck = c.getValue();
                        break;
                     }
                  }
               }

               if (ck != null) {
                  slots.colour.add(new Nlu.Span(k, 1, ck, 1.0, null, false));
               } else {
                  String g = this.nlu.groupWord.get(t.s);
                  if (g == null && t.s.length() >= 5) {
                     for (Entry<String, String> w : this.nlu.groupWord.entrySet()) {
                        if (w.getKey().length() >= 5 && NluWords.similarity(t.s, w.getKey(), known) > 0.0) {
                           g = w.getValue();
                           break;
                        }
                     }
                  }

                  if (g != null) {
                     slots.setting.add(new Nlu.Span(k, 1, g, 1.0, new String[]{t.s}, false));
                  }
               }
            }
         }
      }

      List<Nlu.Alias> entries = new ArrayList<>();

      for (Nlu.Span m : slots.mod) {
         NluContext.Mod mod = ix.byId.get(m.key);
         if (mod != null) {
            for (NluContext.Setting s : mod.settings) {
               if ("select".equals(s.type) && s.options != null) {
                  for (String o : s.options) {
                     List<String> arr = new ArrayList<>();

                     for (String wx : NluWords.lower(o).replaceAll("[^a-zа-я0-9 ]+", " ").trim().split("\\s+")) {
                        String st = NluWords.stem(wx);
                        if (!st.isEmpty()) {
                           arr.add(st);
                        }
                     }

                     if (!arr.isEmpty()) {
                        entries.add(new Nlu.Alias((String)m.key, arr, new String[]{s.key, o}));
                     }
                  }
               }
            }
         }
      }

      if (!entries.isEmpty()) {
         List<Nlu.Span> options = new ArrayList<>();

         for (Nlu.Span o : this.findSpans(tokens, entries, known, false, null)) {
            boolean clash = false;

            for (int kx = o.i; kx < o.i + o.n; kx++) {
               if (inMod[kx]) {
                  clash = true;
                  break;
               }
            }

            if (!clash) {
               options.add(o);
            }
         }

         slots.option = options;
      }

      return slots;
   }

   NluMatch.Match matchPattern(Nlu.Pat pat, List<Nlu.Token> tokens, Nlu.Slots found, NluWords.Known known) {
      int count = tokens.size();
      boolean[] used = new boolean[count];
      double qs = 0.0;
      int qn = 0;
      int matched = 0;
      Nlu.Slots slots = new Nlu.Slots();

      for (Nlu.Term t : pat.terms) {
         if (t.slot == null) {
            int bi = -1;
            int bn = 0;
            double bq = 0.0;

            for (List<String> alt : t.alts) {
               int n = alt.size();

               for (int i = 0; i + n <= count; i++) {
                  boolean skip = false;
                  double sum = 0.0;

                  for (int k = 0; k < n; k++) {
                     if (used[i + k]) {
                        skip = true;
                        break;
                     }

                     double q = NluWords.similarity(tokens.get(i + k).s, alt.get(k), known);
                     if (q == 0.0) {
                        skip = true;
                        break;
                     }

                     sum += q;
                  }

                  if (!skip) {
                     double avg = sum / n;
                     if (bi < 0 || avg > bq + 1.0E-9 || Math.abs(avg - bq) < 1.0E-9 && n > bn) {
                        bi = i;
                        bn = n;
                        bq = avg;
                     }
                  }
               }
            }

            if (bi >= 0) {
               for (int k = bi; k < bi + bn; k++) {
                  used[k] = true;
               }

               qs += bq;
               qn++;
               matched++;
            } else if (!t.optional) {
               return null;
            }
         }
      }

      for (Nlu.Term tx : pat.terms) {
         if (tx.slot != null) {
            if ("rest".equals(tx.slot)) {
               List<Integer> rest = new ArrayList<>();

               for (int k = 0; k < count; k++) {
                  if (!used[k] && !tokens.get(k).stop) {
                     rest.add(k);
                     used[k] = true;
                  }
               }

               if (rest.isEmpty()) {
                  if (!tx.optional) {
                     return null;
                  }
               } else {
                  slots.rest = rest;
                  matched++;
               }
            } else {
               String key = SLOTMAP.get(tx.slot);
               if (key != null) {
                  List<Nlu.Span> spans = new ArrayList<>();

                  for (Nlu.Span sp : found.of(key)) {
                     boolean over = false;

                     for (int kx = sp.i; kx < sp.i + sp.n; kx++) {
                        if (used[kx]) {
                           over = true;
                           break;
                        }
                     }

                     if (!over) {
                        spans.add(sp);
                     }
                  }

                  if (spans.isEmpty()) {
                     if (!tx.optional) {
                        return null;
                     }
                  } else {
                     for (Nlu.Span sp : spans) {
                        for (int kxx = sp.i; kxx < sp.i + sp.n; kxx++) {
                           used[kxx] = true;
                        }
                     }

                     slots.put(key, spans);
                     matched++;
                  }
               }
            }
         }
      }

      int covered = 0;

      for (int kxx = 0; kxx < count; kxx++) {
         if (used[kxx] || tokens.get(kxx).stop) {
            covered++;
         }
      }

      double s = count > 0 ? (double)covered / count : 0.0;
      double f = qn > 0 ? qs / qn : 1.0;
      double score = (0.35 + 0.65 * s) * (0.85 + 0.15 * f);
      return new NluMatch.Match(score, slots, matched);
   }

   NluMatch.Win best(List<Nlu.Token> tokens, Nlu.Slots found, Nlu.Index ix) {
      NluWords.Known known = this.nlu.known(ix);
      NluMatch.Win win = null;

      for (Nlu.Intent it : this.nlu.intents) {
         for (Nlu.Pat pat : it.pats) {
            NluMatch.Match r = this.matchPattern(pat, tokens, found, known);
            if (r != null) {
               double sc = r.score;
               double cap = it.number("cap");
               if (cap > 0.0 && sc > cap) {
                  sc = cap;
               }

               double key = sc + it.number("prio") * 0.004 + r.matched * 0.003;
               if (win == null || key > win.key) {
                  win = new NluMatch.Win(key, sc, it, r.slots);
               }
            }
         }
      }

      return win;
   }

   private static Set<String> trigrams(String s) {
      Set<String> g = new LinkedHashSet<>();
      String p = "  " + s + " ";

      for (int k = 0; k + 3 <= p.length(); k++) {
         g.add(p.substring(k, k + 3));
      }

      return g;
   }

   private static double triSim(String a, String b) {
      Set<String> sa = trigrams(a);
      Set<String> sb = trigrams(b);
      int inter = 0;

      for (String x : sa) {
         if (sb.contains(x)) {
            inter++;
         }
      }

      int union = sa.size() + sb.size() - inter;
      return union > 0 ? (double)inter / union : 0.0;
   }

   List<String[]> suggestions(List<Nlu.Token> tokens, Nlu.Index ix) {
      NluWords.Known known = this.nlu.known(ix);
      StringBuilder norm = new StringBuilder();

      for (Nlu.Token t : tokens) {
         if (norm.length() > 0) {
            norm.append(' ');
         }

         norm.append(t.w);
      }

      List<Object[]> scored = new ArrayList<>();

      for (Nlu.Intent it : this.nlu.intents) {
         String label = it.text("label");
         if (it.json.get("suggest").asBoolean(false) && label != null && !label.isEmpty()) {
            double frac = 0.0;

            for (Nlu.Pat pat : it.pats) {
               int tot = 0;
               int hit = 0;

               for (Nlu.Term tm : pat.terms) {
                  if (!tm.optional && tm.slot == null) {
                     tot++;
                     boolean ok = false;

                     for (List<String> alt : tm.alts) {
                        if (alt.size() == 1) {
                           for (Nlu.Token t : tokens) {
                              if (NluWords.similarity(t.s, alt.get(0), known) > 0.0) {
                                 ok = true;
                                 break;
                              }
                           }

                           if (ok) {
                              break;
                           }
                        }
                     }

                     if (ok) {
                        hit++;
                     }
                  }
               }

               if (tot > 0) {
                  frac = Math.max(frac, (double)hit / tot);
               }
            }

            String example = it.text("example");
            double tri = triSim(norm.toString(), NluWords.lower(example != null ? example : label));
            scored.add(new Object[]{it, Math.max(frac * 0.9, tri) + it.number("pop") * 0.002});
         }
      }

      Collections.sort(scored, new Comparator<Object[]>() {
         public int compare(Object[] a, Object[] b) {
            return Double.compare((Double)b[1], (Double)a[1]);
         }
      });
      List<String[]> out = new ArrayList<>();
      Set<String> seen = new HashSet<>();

      for (Object[] s : scored) {
         Nlu.Intent itx = (Nlu.Intent)s[0];
         String label = itx.text("label");
         if (out.size() < 3 && seen.add(label)) {
            String example = itx.text("example");
            out.add(new String[]{label, example != null ? example : label});
         }
      }

      return out;
   }

   static {
      SLOTMAP.put("module", "mod");
      SLOTMAP.put("color", "color");
      SLOTMAP.put("value", "value");
      SLOTMAP.put("setting", "setting");
      SLOTMAP.put("option", "option");
   }

   static final class Match {
      final double score;
      final Nlu.Slots slots;
      final int matched;

      Match(double score, Nlu.Slots slots, int matched) {
         this.score = score;
         this.slots = slots;
         this.matched = matched;
      }
   }

   static final class Win {
      final double key;
      final double score;
      final Nlu.Intent intent;
      final Nlu.Slots slots;

      Win(double key, double score, Nlu.Intent intent, Nlu.Slots slots) {
         this.key = key;
         this.score = score;
         this.intent = intent;
         this.slots = slots;
      }
   }
}
