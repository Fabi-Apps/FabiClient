package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.sound.UiSounds;

final class Hits {
   private final List<Hits.Hit> hits = new ArrayList<>();

   void clear() {
      this.hits.clear();
   }

   void add(int x, int y, int width, int height, Hits.Action action) {
      this.hits.add(new Hits.Hit(x, y, width, height, action));
   }

   void add(int x, int y, int width, int height, Runnable action) {
      this.add(x, y, width, height, new Hits.Action() {
         @Override
         public void run(int button) {
            action.run();
         }
      });
   }

   int size() {
      return this.hits.size();
   }

   void truncate(int size) {
      while (this.hits.size() > Math.max(0, size)) {
         this.hits.remove(this.hits.size() - 1);
      }
   }

   void clip(int from, int top, int bottom) {
      for (int i = this.hits.size() - 1; i >= Math.max(0, from); i--) {
         Hits.Hit hit = this.hits.get(i);
         int y = Math.max(hit.y, top);
         int end = Math.min(hit.y + hit.height, bottom);
         if (end <= y) {
            this.hits.remove(i);
         } else if (y != hit.y || end != hit.y + hit.height) {
            Hits.Hit cut = new Hits.Hit(hit.x, y, hit.width, end - y, hit.action);
            cut.name = hit.name;
            this.hits.set(i, cut);
         }
      }
   }

   void addAt(int index, int x, int y, int width, int height, Hits.Action action) {
      this.hits.add(Math.max(0, Math.min(index, this.hits.size())), new Hits.Hit(x, y, width, height, action));
   }

   void name(String name) {
      if (!this.hits.isEmpty()) {
         this.hits.get(this.hits.size() - 1).name = name;
      }
   }

   void nameAt(int index, String name) {
      int at = Math.max(0, Math.min(index, this.hits.size() - 1));
      if (at < this.hits.size()) {
         this.hits.get(at).name = name;
      }
   }

   List<Object[]> named() {
      List<Object[]> out = new ArrayList<>();

      for (Hits.Hit hit : this.hits) {
         if (hit.name != null) {
            out.add(new Object[]{hit.name, hit.x, hit.y, hit.width, hit.height});
         }
      }

      return out;
   }

   List<Object[]> all() {
      List<Object[]> out = new ArrayList<>();

      for (Hits.Hit hit : this.hits) {
         String name = hit.name != null ? hit.name : "anon@" + hit.x + "," + hit.y + "," + hit.width + "," + hit.height;
         out.add(new Object[]{name, hit.x, hit.y, hit.width, hit.height});
      }

      return out;
   }

   boolean click(int px, int py, int button) {
      for (int i = this.hits.size() - 1; i >= 0; i--) {
         Hits.Hit hit = this.hits.get(i);
         if (px >= hit.x && px < hit.x + hit.width && py >= hit.y && py < hit.y + hit.height) {
            boolean sounds = hit.action.sounds(px, py);
            int mark = UiSounds.mark();
            hit.action.run(button);
            if (sounds) {
               UiSounds.clickUnlessPlayed(mark);
            }

            return true;
         }
      }

      return false;
   }

   static boolean over(int px, int py, int x, int y, int width, int height) {
      return px >= x && px < x + width && py >= y && py < y + height;
   }

   interface Action {
      void run(int var1);

      default boolean sounds(int x, int y) {
         return true;
      }
   }

   private static final class Hit {
      final int x;
      final int y;
      final int width;
      final int height;
      final Hits.Action action;
      String name;

      Hit(int x, int y, int width, int height, Hits.Action action) {
         this.x = x;
         this.y = y;
         this.width = width;
         this.height = height;
         this.action = action;
      }
   }
}
