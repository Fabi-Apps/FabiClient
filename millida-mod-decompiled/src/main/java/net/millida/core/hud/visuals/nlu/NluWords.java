package net.millida.core.hud.visuals.nlu;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

final class NluWords {
   private static final String RU = "йцукенгшщзхъфывапролджэячсмитьбю";
   private static final String EN = "qwertyuiop[]asdfghjkl;'zxcvbnm,.";
   private static final String[] ENDS;
   private static final Pattern NOT_WORD = Pattern.compile("[^a-zа-я0-9%.]+");
   private static final Pattern CYRILLIC = Pattern.compile("[а-я]");
   private static final Pattern LATIN = Pattern.compile("[a-z]");
   private static final Pattern DIGIT = Pattern.compile("\\d");

   private NluWords() {
   }

   static String lower(String text) {
      return text == null ? "" : text.toLowerCase(Locale.ROOT).replace('ё', 'е');
   }

   static boolean cyrillic(String text) {
      return CYRILLIC.matcher(text).find();
   }

   static boolean latin(String text) {
      return LATIN.matcher(text).find();
   }

   static boolean digit(String text) {
      return DIGIT.matcher(text).find();
   }

   static String swapToRussian(String text) {
      StringBuilder out = new StringBuilder(text.length());

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         int at = "qwertyuiop[]asdfghjkl;'zxcvbnm,.".indexOf(c);
         out.append(at < 0 || (c < 'a' || c > 'z') && "[];',.".indexOf(c) < 0 ? c : "йцукенгшщзхъфывапролджэячсмитьбю".charAt(at));
      }

      return out.toString();
   }

   static String swapToEnglish(String text) {
      StringBuilder out = new StringBuilder(text.length());

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         int at = "йцукенгшщзхъфывапролджэячсмитьбю".indexOf(c);
         out.append(at >= 0 ? "qwertyuiop[]asdfghjkl;'zxcvbnm,.".charAt(at) : c);
      }

      return out.toString();
   }

   static String stemRu(String w) {
      if (w.length() <= 3) {
         return w;
      } else {
         for (String end : ENDS) {
            if (w.length() - end.length() >= 3 && w.endsWith(end)) {
               return w.substring(0, w.length() - end.length());
            }
         }

         return w;
      }
   }

   static String stemEn(String w) {
      if (w.length() > 4) {
         if (w.endsWith("ing")) {
            w = w.substring(0, w.length() - 3);
         } else if (w.endsWith("ed")) {
            w = w.substring(0, w.length() - 2);
         } else if (w.endsWith("es") && w.length() > 5) {
            w = w.substring(0, w.length() - 2);
         } else if (w.endsWith("s") && !w.endsWith("ss")) {
            w = w.substring(0, w.length() - 1);
         }
      }

      if (w.length() > 4 && w.endsWith("e")) {
         w = w.substring(0, w.length() - 1);
      }

      return w;
   }

   static String stem(String w) {
      if (digit(w)) {
         return w;
      } else {
         return cyrillic(w) ? stemRu(w) : stemEn(w);
      }
   }

   static List<String> splitClean(String raw) {
      List<String> out = new ArrayList<>();

      for (String part : NOT_WORD.matcher(raw).replaceAll(" ").split(" ")) {
         String w = part;
         int a = 0;
         int b = part.length();

         while (a < b && w.charAt(a) == '.') {
            a++;
         }

         while (b > a && w.charAt(b - 1) == '.') {
            b--;
         }

         w = w.substring(a, b);
         if (!w.isEmpty()) {
            out.add(w);
         }
      }

      return out;
   }

   static List<String> phraseStems(String alt) {
      List<String> out = new ArrayList<>();

      for (String x : alt.split("_", -1)) {
         String s = stem(lower(x));
         if (!s.isEmpty()) {
            out.add(s);
         }
      }

      return out;
   }

   static int distance(String a, String b) {
      int n = a.length();
      int m = b.length();
      if (n == 0) {
         return m;
      } else if (m == 0) {
         return n;
      } else {
         int[][] d = new int[n + 1][m + 1];
         int i = 0;

         while (i <= n) {
            d[i][0] = i++;
         }

         i = 1;

         while (i <= m) {
            d[0][i] = i++;
         }

         for (int ix = 1; ix <= n; ix++) {
            for (int j = 1; j <= m; j++) {
               int c = a.charAt(ix - 1) == b.charAt(j - 1) ? 0 : 1;
               d[ix][j] = Math.min(Math.min(d[ix - 1][j] + 1, d[ix][j - 1] + 1), d[ix - 1][j - 1] + c);
               if (ix > 1 && j > 1 && a.charAt(ix - 1) == b.charAt(j - 2) && a.charAt(ix - 2) == b.charAt(j - 1)) {
                  d[ix][j] = Math.min(d[ix][j], d[ix - 2][j - 2] + 1);
               }
            }
         }

         return d[n][m];
      }
   }

   static int tolerance(int length) {
      return length <= 3 ? 0 : (length <= 5 ? 1 : 2);
   }

   static double similarity(String a, String b, NluWords.Known known) {
      if (a.equals(b)) {
         return 1.0;
      } else if (!digit(a) && !digit(b)) {
         int m = Math.min(a.length(), b.length());
         int tol = tolerance(m);
         if (tol == 0 || Math.abs(a.length() - b.length()) > tol) {
            return 0.0;
         } else if (known.has(a)) {
            return 0.0;
         } else {
            int d = distance(a, b);
            return d <= tol ? 1.0 - 0.12 * d : 0.0;
         }
      } else {
         return 0.0;
      }
   }

   static String number(double value) {
      if (value == Math.rint(value) && !Double.isInfinite(value) && Math.abs(value) < 1.0E15) {
         return String.valueOf((long)value);
      } else {
         String text = String.valueOf(value);
         return text.contains("E") ? new BigDecimal(value).stripTrailingZeros().toPlainString() : text;
      }
   }

   static double round3(double x) {
      return Math.round(x * 1000.0) / 1000.0;
   }

   static {
      String[] ends = new String[]{
         "ировать",
         "ироваться",
         "ется",
         "ются",
         "ости",
         "ость",
         "ение",
         "ения",
         "ением",
         "ами",
         "ями",
         "ого",
         "его",
         "ому",
         "ему",
         "ыми",
         "ими",
         "ать",
         "ять",
         "ить",
         "еть",
         "уть",
         "ует",
         "уют",
         "ают",
         "яют",
         "ите",
         "ете",
         "ишь",
         "ешь",
         "ем",
         "им",
         "ой",
         "ей",
         "ий",
         "ый",
         "ая",
         "яя",
         "ое",
         "ее",
         "ые",
         "ие",
         "ом",
         "ах",
         "ях",
         "ов",
         "ев",
         "ам",
         "ям",
         "ую",
         "юю",
         "ою",
         "ею",
         "ай",
         "яй",
         "ил",
         "ал",
         "ял",
         "ла",
         "ли",
         "ут",
         "ют",
         "ат",
         "ят",
         "ет",
         "ит",
         "ть",
         "ся",
         "сь",
         "у",
         "ю",
         "а",
         "я",
         "ы",
         "и",
         "е",
         "о",
         "ь",
         "й"
      };
      List<String> sorted = new ArrayList<>(Arrays.asList(ends));
      Collections.sort(sorted, new Comparator<String>() {
         public int compare(String a, String b) {
            return b.length() - a.length();
         }
      });
      ENDS = sorted.toArray(new String[0]);
   }

   interface Known {
      boolean has(String var1);
   }
}
