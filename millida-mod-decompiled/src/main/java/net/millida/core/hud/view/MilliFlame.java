package net.millida.core.hud.view;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;

final class MilliFlame {
   static final String RESOURCE = "/assets/millida/menu/milli-flame.txt";
   static final String SIT = "sit";
   static final String WAVE = "wave";
   static final String THINK = "think";
   static final String WORK = "work";
   static final String SUCCESS = "success";
   static final String HAPPY = "happy";
   static final String SAD = "sad";
   static final String ERROR = "error";
   static final String TALK = "talk";
   private static volatile MilliFlame loaded;
   final int width;
   final int height;
   private final Map<String, MilliFlame.State> states;

   private MilliFlame(int width, int height, Map<String, MilliFlame.State> states) {
      this.width = width;
      this.height = height;
      this.states = states;
   }

   static MilliFlame get() {
      MilliFlame read = loaded;
      if (read == null) {
         read = load();
         loaded = read;
      }

      return read;
   }

   boolean has(String state) {
      return this.states.containsKey(state);
   }

   int states() {
      return this.states.size();
   }

   void draw(HudCanvas canvas, String state, float x, float y, float cell, long now) {
      MilliFlame.State shown = this.states.get(state);
      if (shown == null) {
         shown = this.states.get("sit");
      }

      if (shown != null && !shown.frames.isEmpty()) {
         int index = (int)(now / Math.max(1L, shown.frameMillis) % shown.frames.size());

         for (int[] run : shown.frames.get(index).runs) {
            Gfx.rect(canvas, x + run[0] * cell, y + run[1] * cell, run[2] * cell, cell, run[3]);
         }
      }
   }

   private static MilliFlame load() {
      InputStream in = MilliFlame.class.getResourceAsStream("/assets/millida/menu/milli-flame.txt");
      if (in == null) {
         return new MilliFlame(39, 48, Collections.emptyMap());
      } else {
         try {
            BufferedReader reader = new BufferedReader(new InputStreamReader(in, "UTF-8"));

            MilliFlame var2;
            try {
               var2 = parse(reader);
            } finally {
               reader.close();
            }

            return var2;
         } catch (Exception var7) {
            return new MilliFlame(39, 48, Collections.emptyMap());
         }
      }
   }

   static MilliFlame parse(BufferedReader reader) throws IOException {
      int width = 39;
      int height = 48;
      Map<Character, Integer> palette = new HashMap<>();
      Map<String, MilliFlame.State> states = new HashMap<>();

      String line;
      while ((line = reader.readLine()) != null) {
         if (!line.startsWith("#") && !line.isEmpty()) {
            String[] parts = line.split(" ");
            if (parts[0].equals("size")) {
               width = Integer.parseInt(parts[1]);
               height = Integer.parseInt(parts[2]);
            } else if (parts[0].equals("palette")) {
               for (int i = 1; i + 1 < parts.length; i += 2) {
                  palette.put(parts[i].charAt(0), (int)(4278190080L | Long.parseLong(parts[i + 1].substring(1), 16)));
               }
            } else if (parts[0].equals("state")) {
               long millis = Long.parseLong(parts[2]);
               int count = Integer.parseInt(parts[3]);
               List<MilliFlame.Frame> frames = new ArrayList<>();

               for (int f = 0; f < count; f++) {
                  List<int[]> runs = new ArrayList<>();

                  for (int y = 0; y < height; y++) {
                     String row = reader.readLine();
                     if (row == null) {
                        break;
                     }

                     int x = 0;

                     while (x < row.length()) {
                        char c = row.charAt(x);
                        int start = x;

                        while (x < row.length() && row.charAt(x) == c) {
                           x++;
                        }

                        Integer argb = palette.get(c);
                        if (c != '.' && argb != null) {
                           runs.add(new int[]{start, y, x - start, argb});
                        }
                     }
                  }

                  frames.add(new MilliFlame.Frame(runs.toArray(new int[0][])));
               }

               states.put(parts[1], new MilliFlame.State(millis, Collections.unmodifiableList(frames)));
            }
         }
      }

      return new MilliFlame(width, height, Collections.unmodifiableMap(states));
   }

   static final class Frame {
      final int[][] runs;

      Frame(int[][] runs) {
         this.runs = runs;
      }
   }

   static final class State {
      final long frameMillis;
      final List<MilliFlame.Frame> frames;

      State(long frameMillis, List<MilliFlame.Frame> frames) {
         this.frameMillis = frameMillis;
         this.frames = frames;
      }
   }
}
