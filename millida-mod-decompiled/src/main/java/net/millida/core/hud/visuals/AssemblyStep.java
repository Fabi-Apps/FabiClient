package net.millida.core.hud.visuals;

public final class AssemblyStep {
   public static final String KEY = "#key";
   public static final String PLACE = "#place";
   public final String module;
   public final String option;
   public final Object from;
   public final Object to;

   public AssemblyStep(String module, String option, Object from, Object to) {
      this.module = module;
      this.option = option;
      this.from = from;
      this.to = to;
   }

   public static AssemblyStep turn(String module, boolean on) {
      return new AssemblyStep(module, null, null, on);
   }

   public static AssemblyStep set(String module, String option, Object to) {
      return new AssemblyStep(module, option, null, to);
   }

   public boolean isSwitch() {
      return this.option == null;
   }

   public boolean isKey() {
      return "#key".equals(this.option);
   }

   public boolean isPlace() {
      return "#place".equals(this.option);
   }

   public String target() {
      return this.option == null ? this.module : this.module + ":" + this.option;
   }

   AssemblyStep from(Object value) {
      return new AssemblyStep(this.module, this.option, value, this.to);
   }

   boolean idle() {
      return this.from == null ? this.to == null : this.from.equals(this.to);
   }

   @Override
   public String toString() {
      return this.target() + " " + this.from + " -> " + this.to;
   }
}
