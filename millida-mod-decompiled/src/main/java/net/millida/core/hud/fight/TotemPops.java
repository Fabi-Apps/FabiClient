package net.millida.core.hud.fight;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class TotemPops {
   public static final double HEARD = 16.0;
   public static final long DEFAULT_RESET_MS = 60000L;
   public static final long MIN_RESET_MS = 5000L;
   static final int MAX_PLAYERS = 64;
   static final int MAX_LOG = 16;
   private static final TotemPops CLIENT = new TotemPops();
   private final Map<String, TotemPops.Count> byUuid = new HashMap<>();
   private final Map<Integer, TotemPops.Count> byEntity = new HashMap<>();
   private final List<TotemPops.Entry> log = new ArrayList<>();
   private long resetMs = 60000L;
   private boolean countSelf = true;
   private long serial;

   public static TotemPops client() {
      return CLIENT;
   }

   public static TotemPops.Entry sample(String name, boolean self, int count, boolean death, long at) {
      return new TotemPops.Entry(name, self, count, death, at);
   }

   public synchronized void configure(long resetMillis, boolean self) {
      this.resetMs = resetMillis <= 0L ? 0L : Math.max(5000L, resetMillis);
      this.countSelf = self;
      if (!self) {
         Iterator<TotemPops.Count> it = this.byUuid.values().iterator();

         while (it.hasNext()) {
            TotemPops.Count count = it.next();
            if (count.self) {
               it.remove();
               this.byEntity.remove(count.entity);
            }
         }
      }
   }

   public synchronized int pop(int entity, String uuid, String name, boolean self, double distance, long now) {
      if (uuid != null && !uuid.isEmpty() && (self || distance <= 16.0) && (!self || this.countSelf)) {
         this.expire(now);
         TotemPops.Count count = this.byUuid.get(uuid);
         if (count == null || count.entity != entity) {
            if (count != null) {
               this.byEntity.remove(count.entity);
            }

            int pops = count == null ? 0 : count.pops;
            count = new TotemPops.Count(entity, uuid);
            count.pops = pops;
            if (this.byUuid.size() >= 64 && !this.byUuid.containsKey(uuid)) {
               this.dropOldest();
            }

            this.byUuid.put(uuid, count);
            this.byEntity.put(entity, count);
         }

         count.name = name == null ? "" : name;
         count.self = self;
         count.pops++;
         count.lastAt = now;
         this.add(new TotemPops.Entry(count.name, self, count.pops, false, now));
         return count.pops;
      } else {
         return 0;
      }
   }

   public synchronized void died(int entity, String uuid, long now) {
      TotemPops.Count count = uuid == null ? this.byEntity.get(entity) : this.byUuid.get(uuid);
      if (count == null) {
         count = this.byEntity.get(entity);
      }

      if (count != null) {
         this.byUuid.remove(count.uuid);
         this.byEntity.remove(count.entity);
         if (count.pops > 0 && (this.resetMs <= 0L || now - count.lastAt < this.resetMs)) {
            this.add(new TotemPops.Entry(count.name, count.self, count.pops, true, now));
         }
      }
   }

   public synchronized int count(int entity, long now) {
      TotemPops.Count count = this.byEntity.get(entity);
      return count != null && !this.stale(count, now) ? count.pops : 0;
   }

   public synchronized int count(String uuid, long now) {
      TotemPops.Count count = uuid == null ? null : this.byUuid.get(uuid);
      return count != null && !this.stale(count, now) ? count.pops : 0;
   }

   public synchronized long lastPop(int entity, long now) {
      TotemPops.Count count = this.byEntity.get(entity);
      return count != null && !this.stale(count, now) ? count.lastAt : Long.MIN_VALUE;
   }

   public synchronized List<TotemPops.Entry> recent(long now, long keepMillis, int rows) {
      List<TotemPops.Entry> out = new ArrayList<>();

      for (int i = this.log.size() - 1; i >= 0 && out.size() < rows; i--) {
         TotemPops.Entry entry = this.log.get(i);
         if (now - entry.at <= keepMillis && now >= entry.at) {
            out.add(entry);
         }
      }

      return out;
   }

   public synchronized long serial() {
      return this.serial;
   }

   public synchronized void leave() {
      this.byUuid.clear();
      this.byEntity.clear();
      this.log.clear();
   }

   private boolean stale(TotemPops.Count count, long now) {
      return this.resetMs > 0L && now - count.lastAt >= this.resetMs;
   }

   private void expire(long now) {
      Iterator<TotemPops.Count> it = this.byUuid.values().iterator();

      while (it.hasNext()) {
         TotemPops.Count count = it.next();
         if (this.stale(count, now)) {
            it.remove();
            this.byEntity.remove(count.entity);
         }
      }
   }

   private void dropOldest() {
      TotemPops.Count oldest = null;

      for (TotemPops.Count count : this.byUuid.values()) {
         if (oldest == null || count.lastAt < oldest.lastAt) {
            oldest = count;
         }
      }

      if (oldest != null) {
         this.byUuid.remove(oldest.uuid);
         this.byEntity.remove(oldest.entity);
      }
   }

   private void add(TotemPops.Entry entry) {
      this.log.add(entry);
      this.serial++;

      while (this.log.size() > 16) {
         this.log.remove(0);
      }
   }

   private static final class Count {
      final int entity;
      final String uuid;
      String name;
      boolean self;
      int pops;
      long lastAt;

      Count(int entity, String uuid) {
         this.entity = entity;
         this.uuid = uuid;
      }
   }

   public static final class Entry {
      public final String name;
      public final boolean self;
      public final int count;
      public final boolean death;
      public final long at;

      Entry(String name, boolean self, int count, boolean death, long at) {
         this.name = name;
         this.self = self;
         this.count = count;
         this.death = death;
         this.at = at;
      }
   }
}
