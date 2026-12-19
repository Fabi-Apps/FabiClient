package net.millida.core.hud.visuals;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.Placement;

public final class HudTarget implements Assembly.Target {
   private final Hud hud;
   private final boolean hold;
   private Runnable onProfileChange;

   public HudTarget(Hud hud) {
      this(hud, true);
   }

   public HudTarget(Hud hud, boolean hold) {
      this.hud = hud;
      this.hold = hold;
   }

   public HudTarget onProfileChange(Runnable run) {
      this.onProfileChange = run;
      return this;
   }

   @Override
   public Object read(String module, String option) {
      HudModule known = this.hud.registry().get(module);
      if (known == null) {
         return null;
      } else {
         ModuleState state = this.hud.state(module);
         if (option == null) {
            return state.enabled();
         } else if ("#key".equals(option)) {
            return state.toggleKey() == null ? "" : state.toggleKey();
         } else if ("#place".equals(option)) {
            Placement at = state.placement();
            return at == null ? null : at.text();
         } else {
            return state.get(option);
         }
      }
   }

   @Override
   public void write(String module, String option, Object value) {
      HudModule known = this.hud.registry().get(module);
      if (known != null && value != null) {
         if (this.hold && this.hud.settings() != null) {
            this.hud.settings().hold(module, option, this.read(module, option), this.onProfileChange);
         }

         ModuleState state = this.hud.state(module);
         if (option == null) {
            state.enabled(Boolean.TRUE.equals(value));
         } else if ("#key".equals(option)) {
            state.toggleKey(String.valueOf(value));
         } else if ("#place".equals(option)) {
            Placement at = Placement.parse(String.valueOf(value));
            if (at != null) {
               state.placement(at);
            }
         } else {
            state.set(option, value);
         }
      }
   }

   @Override
   public void released() {
      if (this.hud.settings() != null) {
         this.hud.settings().release();
      }
   }

   @Override
   public void saved() {
      this.hud.save();
   }
}
