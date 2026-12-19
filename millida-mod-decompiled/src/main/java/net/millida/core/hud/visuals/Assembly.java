package net.millida.core.hud.visuals;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class Assembly {
   public static final long STEP_MILLIS = 350L;
   public static final long BACK_MILLIS = 260L;
   public static final long MOVE_MILLIS = 240L;
   public static final long SETTLE_MILLIS = 300L;
   private final Assembly.Target target;
   private List<AssemblyStep> steps = Collections.emptyList();
   private Assembly.Source source;
   private Assembly.Phase phase = Assembly.Phase.IDLE;
   private long startedAt;
   private int applied;
   private long backAt;
   private int restored;
   private boolean revertingCommitted;
   private List<AssemblyStep> committed = Collections.emptyList();
   private Runnable afterCommit;

   public Assembly(Assembly.Target target) {
      this.target = target;
   }

   public boolean start(List<AssemblyStep> raw, Assembly.Source from, long now) {
      this.cancel();
      Map<String, AssemblyStep> byTarget = new LinkedHashMap<>();

      for (AssemblyStep step : raw) {
         if (step != null && step.module != null) {
            byTarget.remove(step.target());
            byTarget.put(step.target(), step);
         }
      }

      List<AssemblyStep> kept = new ArrayList<>();

      for (AssemblyStep stepx : byTarget.values()) {
         AssemblyStep read = stepx.from(this.target.read(stepx.module, stepx.option));
         if (!read.idle()) {
            kept.add(read);
         }
      }

      if (kept.isEmpty()) {
         return false;
      } else {
         this.steps = Collections.unmodifiableList(kept);
         this.source = from;
         this.phase = Assembly.Phase.BUILDING;
         this.startedAt = now;
         this.applied = 0;
         this.restored = 0;
         this.revertingCommitted = false;
         this.afterCommit = null;
         return true;
      }
   }

   public void afterCommit(Runnable run) {
      this.afterCommit = run;
   }

   public void frame(long now) {
      if (this.phase == Assembly.Phase.BUILDING) {
         int due = (int)Math.min((long)this.steps.size(), Math.max(0L, (now - this.startedAt) / 350L));

         while (this.applied < due) {
            AssemblyStep step = this.steps.get(this.applied++);
            this.target.write(step.module, step.option, step.to);
         }

         if (this.applied == this.steps.size() && now - this.startedAt >= 350L * this.steps.size() + 300L) {
            this.phase = Assembly.Phase.READY;
         }
      } else if (this.phase == Assembly.Phase.REVERTING) {
         int due = (int)Math.min((long)this.applied, Math.max(0L, (now - this.backAt) / 260L + 1L));

         while (this.restored < due) {
            AssemblyStep step = this.steps.get(this.applied - 1 - this.restored++);
            this.target.write(step.module, step.option, step.from);
         }

         if (this.restored == this.applied && now - this.backAt >= 260L * this.applied) {
            this.finishRevert();
         }
      }
   }

   public void finish(long now) {
      if (this.phase == Assembly.Phase.BUILDING) {
         while (this.applied < this.steps.size()) {
            AssemblyStep step = this.steps.get(this.applied++);
            this.target.write(step.module, step.option, step.to);
         }

         this.startedAt = now - 350L * this.steps.size() - 300L;
         this.phase = Assembly.Phase.READY;
      }
   }

   public void commit(long now) {
      if (this.phase == Assembly.Phase.BUILDING || this.phase == Assembly.Phase.READY) {
         this.finish(now);
         this.committed = this.steps;
         this.phase = Assembly.Phase.IDLE;
         this.target.released();
         this.target.saved();
         Runnable run = this.afterCommit;
         this.afterCommit = null;
         if (run != null) {
            run.run();
         }
      }
   }

   public boolean revert(long now) {
      if (this.phase != Assembly.Phase.BUILDING && this.phase != Assembly.Phase.READY) {
         if (this.phase == Assembly.Phase.IDLE && !this.committed.isEmpty()) {
            List<AssemblyStep> back = new ArrayList<>();

            for (AssemblyStep step : this.committed) {
               Object now0 = this.target.read(step.module, step.option);
               if (step.to.equals(now0)) {
                  back.add(step);
               }
            }

            this.committed = Collections.emptyList();
            if (back.isEmpty()) {
               return false;
            } else {
               this.steps = Collections.unmodifiableList(back);
               this.applied = back.size();
               this.restored = 0;
               this.phase = Assembly.Phase.REVERTING;
               this.backAt = now;
               this.revertingCommitted = true;
               return true;
            }
         } else {
            return false;
         }
      } else {
         this.phase = Assembly.Phase.REVERTING;
         this.backAt = now;
         this.restored = 0;
         this.revertingCommitted = false;
         return true;
      }
   }

   public void remember(List<AssemblyStep> kept) {
      if (this.phase == Assembly.Phase.IDLE && kept != null && !kept.isEmpty()) {
         this.committed = Collections.unmodifiableList(new ArrayList<>(kept));
      }
   }

   public void cancel() {
      if (this.phase == Assembly.Phase.BUILDING || this.phase == Assembly.Phase.READY || this.phase == Assembly.Phase.REVERTING) {
         while (this.restored < this.applied) {
            AssemblyStep step = this.steps.get(this.applied - 1 - this.restored++);
            this.target.write(step.module, step.option, step.from);
         }

         boolean save = this.phase == Assembly.Phase.REVERTING && this.revertingCommitted;
         this.reset();
         this.target.released();
         if (save) {
            this.target.saved();
         }
      }
   }

   private void finishRevert() {
      boolean save = this.revertingCommitted;
      this.reset();
      this.target.released();
      if (save) {
         this.target.saved();
      }
   }

   private void reset() {
      this.phase = Assembly.Phase.IDLE;
      this.steps = Collections.emptyList();
      this.applied = 0;
      this.restored = 0;
      this.afterCommit = null;
      this.revertingCommitted = false;
   }

   public Assembly.Phase phase() {
      return this.phase;
   }

   public Assembly.Source source() {
      return this.source;
   }

   public boolean showing() {
      return this.phase != Assembly.Phase.IDLE;
   }

   public boolean pending() {
      return this.phase == Assembly.Phase.BUILDING || this.phase == Assembly.Phase.READY;
   }

   public boolean canUndoKept() {
      return this.phase == Assembly.Phase.IDLE && !this.committed.isEmpty();
   }

   public List<AssemblyStep> steps() {
      return this.steps;
   }

   public int written() {
      return this.phase == Assembly.Phase.REVERTING ? this.applied - this.restored : this.applied;
   }

   public boolean isWritten(int index) {
      return this.phase == Assembly.Phase.REVERTING ? index < this.applied - this.restored : index < this.applied;
   }

   public float progress(int index, long now) {
      if (index < 0 || index >= this.steps.size()) {
         return 0.0F;
      } else if (this.phase == Assembly.Phase.REVERTING) {
         int order = this.applied - 1 - index;
         if (order < 0) {
            return 0.0F;
         } else {
            long at = this.backAt + 260L * order;
            return 1.0F - ease((float)(now - at) / 240.0F);
         }
      } else if (this.phase == Assembly.Phase.IDLE) {
         return 0.0F;
      } else {
         long at = this.startedAt + 350L * (index + 1);
         return ease((float)(now - at) / 240.0F);
      }
   }

   public int stepOf(String module) {
      for (int i = this.steps.size() - 1; i >= 0; i--) {
         if (this.steps.get(i).module.equals(module)) {
            return i;
         }
      }

      return -1;
   }

   public List<String> modules() {
      List<String> out = new ArrayList<>();

      for (AssemblyStep step : this.steps) {
         if (!out.contains(step.module)) {
            out.add(step.module);
         }
      }

      return out;
   }

   public static Object shown(AssemblyStep step, float progress) {
      if (step.from instanceof Integer && step.to instanceof Integer) {
         int from = (Integer)step.from;
         int to = (Integer)step.to;
         return Math.round(from + (to - from) * Math.max(0.0F, Math.min(1.0F, progress)));
      } else {
         return progress >= 0.5F ? step.to : step.from;
      }
   }

   static float ease(float t) {
      if (t <= 0.0F) {
         return 0.0F;
      } else if (t >= 1.0F) {
         return 1.0F;
      } else {
         float u = 1.0F - t;
         return 1.0F - u * u * u;
      }
   }

   public static enum Phase {
      IDLE,
      BUILDING,
      READY,
      REVERTING;
   }

   public static enum Source {
      FIRST_RUN,
      MILLI,
      IMPORT,
      PRESET;
   }

   public interface Target {
      Object read(String var1, String var2);

      void write(String var1, String var2, Object var3);

      void released();

      void saved();
   }
}
