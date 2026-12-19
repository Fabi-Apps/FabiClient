package net.millida.core.events;

public final class EventAnnouncement {
   public static final long NO_DELAY = -1L;
   public final EventRule rule;
   public final String name;
   public final boolean hasCoords;
   public final int x;
   public final boolean hasY;
   public final int y;
   public final int z;
   public final long delaySeconds;
   public final String line;

   EventAnnouncement(EventRule rule, String name, boolean hasCoords, int x, boolean hasY, int y, int z, long delaySeconds, String line) {
      this.rule = rule;
      this.name = name;
      this.hasCoords = hasCoords;
      this.x = x;
      this.hasY = hasY;
      this.y = y;
      this.z = z;
      this.delaySeconds = delaySeconds;
      this.line = line;
   }

   public EventRule.Kind kind() {
      return this.rule.kind;
   }
}
