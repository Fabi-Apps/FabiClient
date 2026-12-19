package net.millida.core.hud.visuals;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.milli.MilliChange;

public final class MilliSteps {
   public final List<AssemblyStep> steps;
   public final List<MilliChange> actions;

   private MilliSteps(List<AssemblyStep> steps, List<MilliChange> actions) {
      this.steps = steps;
      this.actions = actions;
   }

   public static MilliSteps of(List<MilliChange> changes) {
      List<AssemblyStep> steps = new ArrayList<>();
      List<MilliChange> actions = new ArrayList<>();
      if (changes != null) {
         for (MilliChange change : changes) {
            if (change != null) {
               switch (change.type) {
                  case MOD:
                     steps.add(AssemblyStep.turn(change.id, Boolean.TRUE.equals(change.to)));
                     break;
                  case OPT:
                     steps.add(AssemblyStep.set(change.id, change.option, change.to));
                     break;
                  case BIND:
                     steps.add(AssemblyStep.set(change.id, "#key", change.to == null ? "" : change.to));
                     break;
                  default:
                     actions.add(change);
               }
            }
         }
      }

      return new MilliSteps(steps, actions);
   }
}
