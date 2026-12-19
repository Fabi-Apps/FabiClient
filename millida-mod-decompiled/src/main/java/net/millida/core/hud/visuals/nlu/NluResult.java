package net.millida.core.hud.visuals.nlu;

import java.util.ArrayList;
import java.util.List;

public final class NluResult {
   public final String intent;
   public final double score;
   public final String say;
   public final NluResult.Action action;
   public final List<NluResult.Action> actions;
   public final List<String[]> suggestions;

   NluResult(String intent, double score, String say, NluResult.Action action, List<NluResult.Action> actions, List<String[]> suggestions) {
      this.intent = intent;
      this.score = score;
      this.say = say == null ? "" : say;
      this.action = action;
      this.actions = (List<NluResult.Action>)(actions == null ? new ArrayList<>() : actions);
      this.suggestions = (List<String[]>)(suggestions == null ? new ArrayList<>() : suggestions);
   }

   public boolean understood() {
      return this.intent != null;
   }

   public static final class Action {
      public final String type;
      public final String title;
      public final List<Object[]> steps;
      public final String id;
      public final String section;
      public final String query;

      Action(String type, String title, List<Object[]> steps, String id, String section, String query) {
         this.type = type;
         this.title = title;
         this.steps = (List<Object[]>)(steps == null ? new ArrayList<>() : steps);
         this.id = id;
         this.section = section;
         this.query = query;
      }

      static NluResult.Action steps(String title, List<Object[]> steps) {
         return new NluResult.Action("steps", title, steps, null, null, null);
      }

      static NluResult.Action of(String type) {
         return new NluResult.Action(type, null, null, null, null, null);
      }
   }
}
