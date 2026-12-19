package net.millida.core.hud;

import java.util.Collection;
import net.millida.core.json.Json;
import net.millida.core.json.JsonValue;

public final class StateSnapshot {
   private StateSnapshot() {
   }

   public static String take(Hud hud, Collection<String> ids) {
      StringBuilder out = new StringBuilder("{");
      boolean first = true;

      for (String id : ids) {
         ModuleState state = hud.state(id);
         if (state != null) {
            out.append(first ? "" : ",").append('"').append(Json.escape(id)).append("\":").append(state.toJson());
            first = false;
         }
      }

      return out.append('}').toString();
   }

   public static int put(Hud hud, String json) {
      if (json != null && !json.isEmpty()) {
         JsonValue root;
         try {
            root = Json.parse(json);
         } catch (RuntimeException var7) {
            return 0;
         }

         if (root != null && root.isObject()) {
            int touched = 0;

            for (String id : root.keys()) {
               ModuleState state = hud.state(id);
               if (state != null) {
                  state.read(root.get(id));
                  touched++;
               }
            }

            return touched;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }
}
