package net.millida.core.hud.view;

import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.play.QuickPhrases;
import net.millida.core.i18n.Lang;
import net.millida.core.social.VoicePhrases;
import net.millida.core.voice.VoiceHooks;

public final class PhraseWheel {
   public static final String OPTION = "wheel";
   public static final String OPTION_KEY = "wheelKey";
   public static final String OPTION_CHAT = "wheelChat";
   public static final long HOLD_MILLIS = 220L;
   static final String[] ICONS = new String[]{"x", "alert", "heart", "flag", "user", "check"};
   private static final PhraseWheel SHARED = new PhraseWheel();
   private static volatile Runnable opener;
   private boolean down;
   private boolean spent;
   private boolean warned;
   private long pressedAt;
   private boolean open;
   private boolean pinned;
   private int selected = -1;
   private float angle;
   private boolean quick;

   public static PhraseWheel shared() {
      return SHARED;
   }

   public static void opener(Runnable value) {
      opener = value;
   }

   public static boolean available() {
      return opener != null;
   }

   public static boolean shares(String binding) {
      ModuleState state = HudHooks.state("autotext");
      return opener != null
         && binding != null
         && !binding.isEmpty()
         && state != null
         && HudHooks.active("autotext")
         && state.bool("wheel")
         && binding.equals(state.text("wheelKey"));
   }

   public synchronized void press(long now) {
      if (!this.open) {
         this.quick = false;
         this.down = true;
         this.spent = false;
         this.pressedAt = now;
      }
   }

   public synchronized void pressQuick(long now) {
      if (!this.open) {
         this.quick = true;
         this.down = true;
         this.spent = false;
         this.pressedAt = now;
      }
   }

   public synchronized boolean quick() {
      return this.quick;
   }

   public synchronized void release() {
      this.down = false;
   }

   public void tick(boolean free, long now) {
      Runnable show = opener;
      boolean busy;
      synchronized (this) {
         if (!this.down || this.spent || this.open || now - this.pressedAt < 220L) {
            return;
         }

         this.spent = true;
         if (!free || show == null) {
            return;
         }

         busy = !this.quick && VoiceHooks.pushToTalkHeld();
         if (!busy) {
            this.open = true;
            this.pinned = false;
            this.selected = -1;
         }
      }

      if (!busy) {
         show.run();
      } else if (!this.warned) {
         this.warned = true;
         Hud hud = HudHooks.hud();
         if (hud != null) {
            hud.feed().post(57778, Lang.tr("phrase.wheel.talking"), Lang.tr("phrase.wheel.talking_hint"), false);
         }
      }
   }

   public synchronized boolean isOpen() {
      return this.open;
   }

   public synchronized boolean held() {
      return this.open && (this.down || this.pinned);
   }

   public boolean show() {
      Runnable show = opener;
      if (show == null) {
         return false;
      } else {
         synchronized (this) {
            this.open = true;
            this.pinned = true;
            this.quick = false;
            this.selected = -1;
         }

         show.run();
         return true;
      }
   }

   public synchronized void cancel() {
      this.open = false;
      this.selected = -1;
   }

   public void commit(long now) {
      int chosen;
      boolean panel;
      synchronized (this) {
         if (!this.open) {
            return;
         }

         this.open = false;
         chosen = this.selected;
         panel = this.quick;
         this.selected = -1;
      }

      if (chosen >= 0) {
         if (panel) {
            QuickPanel.pick(chosen);
         } else {
            say(chosen, now);
         }
      }
   }

   static void say(int phrase, long now) {
      ModuleState state = HudHooks.state("autotext");
      Hud hud = HudHooks.hud();
      if (state != null && hud != null) {
         long pause = state.integer("pause") * 1000L;
         if (state.bool("wheelChat") && !QuickPhrases.client().press(VoicePhrases.text(phrase), now, pause)) {
            hud.feed().post(57778, Lang.tr("phrase.wheel.wait"), "", false);
         } else {
            VoicePhrases.own(phrase, now);
         }
      }
   }

   public void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY) {
      Hud hud = HudHooks.hud();
      if (hud != null) {
         MenuLook.paint(hud.theme());
         this.draw(canvas, HubView.look(width, height, hud), width, height, mouseX, mouseY);
      }
   }

   void draw(HudCanvas canvas, MenuLook look, int width, int height, int mouseX, int mouseY) {
      float side = Math.min(look.u(520.0F), Math.min(width, height) * 0.8F);
      float scale = side / 520.0F;
      float cx = width / 2.0F;
      float cy = height / 2.0F - look.u(10.0F);
      int sel;
      float pointer;
      boolean panel;
      synchronized (this) {
         panel = this.quick;
         float dx = mouseX - cx;
         float dy = mouseY - cy;
         if (Math.sqrt(dx * dx + dy * dy) < 60.0F * scale) {
            this.selected = -1;
         } else {
            this.angle = (float)((Math.toDegrees(Math.atan2(dx, -dy)) + 360.0) % 360.0);
            this.selected = Math.round(this.angle / 60.0F) % VoicePhrases.IDS.length;
         }

         sel = this.selected;
         pointer = this.angle;
      }

      Gfx.rect(canvas, 0.0F, 0.0F, width, height, 1493567241);
      if (!Gfx.image(
         canvas,
         (panel ? "hub.wheel.quick." : "hub.wheel.") + sel,
         panel ? HubWheel.accentRing(sel) : HubWheel.ring(sel),
         256,
         256,
         cx - side / 2.0F,
         cy - side / 2.0F,
         side,
         side
      )) {
         Gfx.circle(canvas, cx, cy, 98.0F * scale, -15461097);
      }

      if (sel >= 0) {
         for (int i = -4; i <= 4; i++) {
            double a = Math.toRadians(pointer + i * 4.0F);
            float dot = Math.max(1.0F, 4.0F * scale);
            Gfx.rect(canvas, cx + (float)Math.sin(a) * 106.0F * scale - dot / 2.0F, cy - (float)Math.cos(a) * 106.0F * scale - dot / 2.0F, dot, dot, -1);
         }
      }

      if (panel) {
         QuickPanel.draw(canvas, look, cx, cy, scale, sel, width, height);
         centred(canvas, Lang.tr("quick.panel.release", QuickPanel.keyName()), cx, cy + side / 2.0F + look.u(22.0F), look.u(13.0F), false, -1460801554);
      } else {
         for (int i = 0; i < VoicePhrases.IDS.length; i++) {
            double a = Math.toRadians(i * 60.0);
            float lx = cx + (float)Math.sin(a) * 184.0F * scale;
            float ly = cy - (float)Math.cos(a) * 184.0F * scale;
            float icon = 28.0F * scale;
            PxArt.icon(canvas, ICONS[i], lx - icon / 2.0F, ly - 30.0F * scale, icon, true, -1);
            centred(canvas, VoicePhrases.text(i), lx, ly + 5.0F * scale, 16.0F * scale, true, -1183762);
         }

         if (sel >= 0) {
            float icon = 32.0F * scale;
            PxArt.icon(canvas, ICONS[sel], cx - icon / 2.0F, cy - 44.0F * scale, icon, true, HubWheel.COLOURS[sel]);
            centred(canvas, VoicePhrases.text(sel), cx, cy - 4.0F * scale, 17.0F * scale, true, -1);
            boolean chat = HudHooks.bool("autotext", "wheelChat");
            centred(canvas, Lang.tr(chat ? "phrase.wheel.chat" : "phrase.wheel.local"), cx, cy + 20.0F * scale, 12.0F * scale, false, -2131890194);
         } else {
            centred(canvas, Lang.tr("hub.wheel.cancel"), cx, cy - 12.0F * scale, 17.0F * scale, true, -1);
            centred(canvas, Lang.tr("phrase.wheel.aim"), cx, cy + 12.0F * scale, 12.0F * scale, false, -2131890194);
         }

         centred(canvas, Lang.tr("phrase.wheel.release", keyName()), cx, cy + side / 2.0F + look.u(22.0F), look.u(13.0F), false, -1460801554);
      }
   }

   private static String keyName() {
      Hud hud = HudHooks.hud();
      ModuleState state = HudHooks.state("autotext");
      String name = hud != null && state != null ? hud.keyName(state.text("wheelKey")) : null;
      return name == null ? "" : name;
   }

   private static void centred(HudCanvas canvas, String text, float x, float y, float size, boolean bold, int argb) {
      Type.Face face = bold ? Type.Face.BOLD : Type.Face.REGULAR;
      Type.draw(canvas, text, x - Type.width(canvas, text, face, size) / 2.0F, y, face, size, argb);
   }
}
