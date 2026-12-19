package net.millida.core.events;

import net.millida.core.hud.AnarchyProfile;
import net.millida.core.waypoints.Waypoint;
import net.millida.core.waypoints.WaypointHooks;
import net.millida.core.waypoints.WaypointService;

public final class EventMarks {
   public static final int COLOR = 16762967;

   private EventMarks() {
   }

   public static boolean allowed(String address, EventData data) {
      return address != null && AnarchyProfile.covers(address) ? data != null && data.markApproved(address) : true;
   }

   public static boolean place(EventBoard.Entry entry, String address, double playerY) {
      WaypointService service = WaypointHooks.service();
      if (service != null && entry != null && entry.hasCoords && allowed(address, EventHooks.data())) {
         for (Waypoint each : service.current()) {
            if (each.name.equals(entry.name)) {
               service.remove(each.id);
            }
         }

         double y = entry.hasY ? entry.y : playerY;
         return service.add(entry.name, entry.x + 0.5, y, entry.z + 0.5, 16762967) != null;
      } else {
         return false;
      }
   }
}
