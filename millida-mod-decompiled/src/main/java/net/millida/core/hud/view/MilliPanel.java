package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.millida.core.friends.ChatDraft;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.visuals.Assembly;
import net.millida.core.hud.visuals.AssemblyStep;
import net.millida.core.hud.visuals.Audience;
import net.millida.core.hud.visuals.ClientImport;
import net.millida.core.hud.visuals.LocalIntents;
import net.millida.core.hud.visuals.MilliSteps;
import net.millida.core.hud.visuals.VisualPresets;
import net.millida.core.i18n.Lang;
import net.millida.core.milli.MilliApi;
import net.millida.core.milli.MilliApply;
import net.millida.core.milli.MilliChange;
import net.millida.core.milli.MilliGame;
import net.millida.core.milli.MilliHooks;
import net.millida.core.sound.UiSounds;

final class MilliPanel {
   static final float WIDTH = 340.0F;
   static final long THINK_MILLIS = 800L;
   static final long SAID_MILLIS = 2600L;
   static final int MAX_ROWS = 9;
   private final HudMenu menu;
   private final Hud hud;
   private final Assembly assembly;
   private final ChatDraft draft = new ChatDraft(500);
   private final List<String[]> history = new ArrayList<>();
   private boolean focused;
   private MilliPanel.Mood mood = MilliPanel.Mood.IDLE;
   private long moodAt;
   private String said;
   private String question = "";
   private String note;
   private MilliHooks.Pending pending;
   private long askedAt;
   private MilliPanel.Brain brain;
   private List<String[]> asks = new ArrayList<>();
   private MilliPanel.Kept onKept;
   private String setTitle;
   boolean showPvpButton = true;

   MilliPanel(HudMenu menu, Hud hud, Assembly assembly) {
      this.menu = menu;
      this.hud = hud;
      this.assembly = assembly;
   }

   boolean typing() {
      return this.focused;
   }

   boolean type(char character) {
      if (this.focused && character >= ' ' && character != 127) {
         this.draft.type(character);
         return true;
      } else {
         return this.focused;
      }
   }

   boolean backspace() {
      if (!this.focused) {
         return false;
      } else {
         this.draft.backspace();
         return true;
      }
   }

   boolean enter(long now) {
      if (!this.focused) {
         return false;
      } else {
         String text = this.draft.text().trim();
         if (!text.isEmpty()) {
            this.ask(text, now);
         }

         return true;
      }
   }

   boolean escape(long now) {
      if (this.focused) {
         this.focused = false;
         return true;
      } else if (this.mood == MilliPanel.Mood.PICKING) {
         this.setMood(MilliPanel.Mood.IDLE, now);
         return true;
      } else if (this.mine() && this.assembly.pending()) {
         this.back(now);
         return true;
      } else {
         return false;
      }
   }

   private boolean mine() {
      Assembly.Source source = this.assembly.source();
      return source == Assembly.Source.MILLI || source == Assembly.Source.PRESET || source == Assembly.Source.IMPORT;
   }

   void ask(String text, long now) {
      if (this.mood != MilliPanel.Mood.THINKING) {
         this.question = text;
         this.draft.clear();
         this.focused = false;
         if (this.brain == null || !this.brain.active() || !this.brain.ask(text, now)) {
            String local = LocalIntents.match(text);
            if ("#undo".equals(local)) {
               if (!this.back(now)) {
                  this.say(MilliPanel.Mood.SAID, Lang.tr("visuals.milli.nothing_back"), now);
               }
            } else if (local != null) {
               this.play(local, now);
            } else if (!MilliHooks.askable()) {
               this.say(MilliPanel.Mood.FAILED, Lang.tr("visuals.milli.offline"), now);
            } else {
               this.pending = MilliHooks.ask(text, new ArrayList<>(this.history));
               this.askedAt = now;
               this.setMood(MilliPanel.Mood.THINKING, now);
               UiSounds.tab();
            }
         }
      }
   }

   void imported(ClientImport.Found found, long now) {
      if (this.mood != MilliPanel.Mood.THINKING) {
         this.focused = false;
         if (found == null) {
            this.say(MilliPanel.Mood.SAID, Lang.tr("visuals.import.none"), now);
            UiSounds.error();
         } else {
            this.question = Lang.tr("visuals.import.ask", found.client.title);
            if (!this.assembly.start(found.steps, Assembly.Source.IMPORT, now)) {
               this.say(MilliPanel.Mood.SAID, Lang.tr("visuals.import.same", found.client.title), now);
            } else {
               StringBuilder line = new StringBuilder(Lang.tr("visuals.import.found", found.client.title, found.profile, found.modules()));
               if (!found.skipped.isEmpty()) {
                  int shown = Math.min(3, found.skipped.size());
                  StringBuilder names = new StringBuilder();

                  for (int i = 0; i < shown; i++) {
                     names.append(i > 0 ? ", " : "").append(found.skipped.get(i));
                  }

                  if (found.skipped.size() > shown) {
                     names.append(' ').append(Lang.tr("visuals.import.more", found.skipped.size() - shown));
                  }

                  line.append(' ').append(Lang.tr("visuals.import.skipped", names.toString()));
               }

               this.note = line.toString();
               this.setMood(MilliPanel.Mood.BUILDING, now);
               UiSounds.tab();
            }
         }
      }
   }

   void brain(MilliPanel.Brain value) {
      this.brain = value;
   }

   void answer(String text, List<String[]> chips, long now) {
      this.asks = chips == null ? new ArrayList<>() : new ArrayList<>(chips);
      this.say(MilliPanel.Mood.SAID, text, now);
   }

   List<String[]> asks() {
      return (List<String[]>)(this.mood == MilliPanel.Mood.SAID ? this.asks : new ArrayList<>());
   }

   void keepAtOnce(MilliPanel.Kept listener) {
      this.onKept = listener;
   }

   String building() {
      return this.setTitle == null ? Lang.tr("vw.milli.title") : this.setTitle;
   }

   boolean playSteps(String title, List<AssemblyStep> steps, long now) {
      if (steps.isEmpty()) {
         return false;
      } else {
         this.setTitle = title;
         if (this.assembly.start(steps, Assembly.Source.PRESET, now)) {
            this.setMood(MilliPanel.Mood.BUILDING, now);
            UiSounds.tab();
            return true;
         } else {
            this.say(MilliPanel.Mood.SAID, Lang.tr("visuals.milli.already"), now);
            return false;
         }
      }
   }

   void play(String preset, long now) {
      this.setTitle = null;
      List<AssemblyStep> steps = VisualPresets.plan(this.hud, VisualPresets.builtIn().get(preset));
      if (this.assembly.start(steps, Assembly.Source.PRESET, now)) {
         this.setMood(MilliPanel.Mood.BUILDING, now);
         UiSounds.tab();
      } else {
         this.say(MilliPanel.Mood.SAID, Lang.tr("visuals.milli.already"), now);
      }
   }

   void choosePvp(long now) {
      if (this.mood != MilliPanel.Mood.THINKING && this.assembly.phase() != Assembly.Phase.BUILDING) {
         this.focused = false;
         this.setMood(MilliPanel.Mood.PICKING, now);
         UiSounds.open();
      }
   }

   void pickPvp(Audience which, long now) {
      HudSettings settings = this.hud.settings();
      if (settings != null) {
         settings.audience(which.id);
      }

      this.question = Lang.tr("visuals.audience." + which.id);
      this.play(which.id, now);
   }

   void fromLauncher(String preset, long now) {
      String title = Audience.of(preset) != null ? Lang.tr("visuals.audience." + preset) : preset;
      this.say(MilliPanel.Mood.SAID, Lang.tr("visuals.milli.from_launcher", title), now);
   }

   private boolean back(long now) {
      if (this.assembly.revert(now)) {
         this.setMood(MilliPanel.Mood.BACK, now);
         UiSounds.tab();
         return true;
      } else {
         return false;
      }
   }

   private void keep(long now) {
      this.assembly.commit(now);
      this.setMood(MilliPanel.Mood.KEPT, now);
      UiSounds.toggle(true);
   }

   private void say(MilliPanel.Mood which, String text, long now) {
      this.said = text;
      this.setMood(which, now);
   }

   private void setMood(MilliPanel.Mood which, long now) {
      if (which != MilliPanel.Mood.BUILDING && which != MilliPanel.Mood.READY) {
         this.note = null;
      }

      this.mood = which;
      this.moodAt = now;
   }

   void frame(long now) {
      if (this.mood == MilliPanel.Mood.THINKING && this.pending != null && this.pending.done() && now - this.askedAt >= 800L) {
         MilliApi.Outcome outcome = this.pending.outcome();
         this.pending = null;
         this.answered(outcome, now);
      }

      if (this.mine()) {
         this.assembly.frame(now);
      }

      if (this.mood == MilliPanel.Mood.BUILDING && this.assembly.phase() == Assembly.Phase.READY) {
         if (this.onKept != null && this.onKept.active()) {
            int changes = this.assembly.steps().size();
            String title = this.setTitle == null ? Lang.tr("vw.milli.title") : this.setTitle;
            this.setTitle = null;
            this.keep(now);
            this.onKept.kept(title, changes);
         } else {
            this.setMood(MilliPanel.Mood.READY, now);
         }
      }

      if (this.mood == MilliPanel.Mood.BACK && !this.assembly.showing()) {
         this.setMood(MilliPanel.Mood.DONE_BACK, now);
      }

      if ((
            this.mood == MilliPanel.Mood.KEPT
               || this.mood == MilliPanel.Mood.DONE_BACK
               || this.mood == MilliPanel.Mood.SAID
               || this.mood == MilliPanel.Mood.FAILED
         )
         && now - this.moodAt > 2600L * (this.mood == MilliPanel.Mood.SAID ? 4 : 1)) {
         this.setMood(MilliPanel.Mood.IDLE, now);
      }

      if ((this.mood == MilliPanel.Mood.READY || this.mood == MilliPanel.Mood.BUILDING) && !this.assembly.showing()) {
         this.setMood(MilliPanel.Mood.IDLE, now);
      }
   }

   private void answered(MilliApi.Outcome outcome, long now) {
      if (outcome != null && outcome.failure == null && outcome.answer != null) {
         MilliApi.Answer answer = outcome.answer;
         this.history.add(new String[]{this.question, answer.say == null ? "" : answer.say});

         while (this.history.size() > 6) {
            this.history.remove(0);
         }

         MilliSteps steps = MilliSteps.of(answer.changes);
         if (!steps.steps.isEmpty() && this.assembly.start(steps.steps, Assembly.Source.MILLI, now)) {
            final List<MilliChange> actions = steps.actions;
            if (!actions.isEmpty()) {
               this.assembly.afterCommit(new Runnable() {
                  @Override
                  public void run() {
                     MilliApply.apply(actions, new MilliGame(MilliPanel.this.hud));
                  }
               });
            }

            this.said = answer.say;
            this.setMood(MilliPanel.Mood.BUILDING, now);
         } else {
            this.say(MilliPanel.Mood.SAID, answer.say != null && !answer.say.isEmpty() ? answer.say : Lang.tr("visuals.milli.already"), now);
         }
      } else {
         MilliApi.Failure failure = outcome == null ? MilliApi.Failure.FAILED : outcome.failure;
         String key = failure == MilliApi.Failure.LIMIT
            ? "visuals.milli.limit"
            : (failure != MilliApi.Failure.CLOSED && failure != MilliApi.Failure.BLOCKED ? "visuals.milli.failed" : "visuals.milli.closed");
         this.say(MilliPanel.Mood.FAILED, Lang.tr(key), now);
         UiSounds.error();
      }
   }

   String bubble() {
      switch (this.mood) {
         case PICKING:
            return Lang.tr("visuals.milli.which_pvp");
         case THINKING:
            return Lang.tr("visuals.milli.thinking");
         case BUILDING:
            return this.note != null ? this.note : Lang.tr("visuals.milli.building");
         case READY:
            return this.note != null ? this.note : Lang.tr("visuals.milli.ready");
         case KEPT:
            return Lang.tr("visuals.milli.kept");
         case BACK:
            return Lang.tr("visuals.milli.backing");
         case DONE_BACK:
            return Lang.tr("visuals.milli.back_done");
         case FAILED:
         case SAID:
            return this.said == null ? Lang.tr("visuals.milli.ask") : this.said;
         default:
            return Lang.tr("visuals.milli.ask");
      }
   }

   String milliState() {
      switch (this.mood) {
         case PICKING:
            return "wave";
         case THINKING:
            return "think";
         case BUILDING:
         case BACK:
            return "work";
         case READY:
            return "success";
         case KEPT:
            return "happy";
         case DONE_BACK:
         default:
            return "sit";
         case FAILED:
            return "sad";
         case SAID:
            return "talk";
      }
   }

   MilliPanel.Mood mood() {
      return this.mood;
   }

   String question() {
      return this.question;
   }

   String draftText() {
      return this.draft.text();
   }

   void focus(boolean on) {
      this.focused = on;
   }

   boolean deciding() {
      return this.mood == MilliPanel.Mood.READY && this.mine() && this.assembly.phase() == Assembly.Phase.READY;
   }

   boolean busy() {
      return this.mood == MilliPanel.Mood.PICKING || this.mood == MilliPanel.Mood.BACK || this.mine() && this.assembly.showing();
   }

   boolean thinking() {
      return this.mood == MilliPanel.Mood.THINKING;
   }

   void keepSet(long now) {
      this.keep(now);
   }

   boolean backSet(long now) {
      return this.back(now);
   }

   String rowLabel(AssemblyStep step) {
      return this.rowName(step);
   }

   void send(long now) {
      String text = this.draft.text().trim();
      if (!text.isEmpty()) {
         this.ask(text, now);
      }
   }

   List<String[]> chips() {
      List<String[]> out = new ArrayList<>();
      HudSettings settings = this.hud.settings();
      Audience audience = settings == null ? null : Audience.of(settings.audience());
      if (audience == Audience.PVP_189) {
         out.add(new String[]{"classic", Lang.tr("visuals.chip.classic")});
      } else if (audience == Audience.CRYSTALS) {
         out.add(new String[]{"crystal_pvp", Lang.tr("visuals.chip.crystal_pvp")});
      } else {
         out.add(new String[]{"funtime_pvp", Lang.tr("visuals.chip.funtime_pvp")});
      }

      out.add(new String[]{"fps", Lang.tr("visuals.chip.fps")});
      out.add(new String[]{"stream", Lang.tr("visuals.chip.stream")});
      return out;
   }

   void render(HudCanvas canvas, MenuLook look, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
      if (look.modern) {
         Gfx.roundRect(canvas, x, y, width, height, look.u(6.0F), -149218532);
         Gfx.outline(canvas, x, y, width, height, look.u(6.0F), 1.0F / Math.max(1, canvas.guiScale()), 704643071);
      } else {
         Px.framed(
            canvas, x, y, width, height, look.u(10.0F), -13947599, look.u(2.0F), look.u(8.0F), -15263717, 184549375, look.u(2.0F), 1493172224, look.u(4.0F)
         );
      }

      float pad = look.u(16.0F);
      float ix = x + pad;
      float iw = width - pad * 2.0F;
      float cy = y + pad;
      cy = this.head(canvas, look, ix, cy, iw, now) + look.u(14.0F);
      boolean busy = this.mood == MilliPanel.Mood.PICKING || this.mood == MilliPanel.Mood.BACK || this.mine() && this.assembly.showing();
      if (!busy) {
         if (this.showPvpButton) {
            cy = this.pvpButton(canvas, look, ix, cy, iw, mouseX, mouseY, now) + look.u(10.0F);
         }

         cy = this.field(canvas, look, ix, cy, iw, mouseX, mouseY, now) + look.u(10.0F);
         cy = this.chipRow(canvas, look, ix, cy, iw, mouseX, mouseY, now) + look.u(16.0F);
      }

      float buttonsH = look.u(40.0F);
      float bottom = y + height - pad;
      boolean decide = this.mood == MilliPanel.Mood.READY && this.mine() && this.assembly.phase() == Assembly.Phase.READY;
      boolean undo = !decide && this.mood != MilliPanel.Mood.PICKING && this.assembly.canUndoKept();
      float listBottom = !decide && !undo ? bottom : bottom - buttonsH - look.u(12.0F);
      if (this.mood == MilliPanel.Mood.PICKING) {
         this.picker(canvas, look, ix, cy, iw, mouseX, mouseY, now);
      } else {
         this.list(canvas, look, ix, cy, iw, listBottom, now);
      }

      if (decide) {
         this.buttons(canvas, look, ix, bottom - buttonsH, iw, buttonsH, mouseX, mouseY, now);
      } else if (undo) {
         this.undoButton(canvas, look, ix, bottom - buttonsH, iw, buttonsH, mouseX, mouseY, now);
      }
   }

   private float pvpButton(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
      float h = look.u(38.0F);
      boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(h));
      look.plate(canvas, x, y, width, h, MenuLook.Kind.GREEN, this.menu.hover("milli:pvp", over, now), false);
      iconLabel(canvas, look, x, y, width, h, "sword", Lang.tr("visuals.pvp.button"), look.u(13.0F), MenuLook.ON_ACCENT);
      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(width), Math.round(h), new Runnable() {
         @Override
         public void run() {
            MilliPanel.this.choosePvp(System.currentTimeMillis());
         }
      });
      return y + h;
   }

   private void picker(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
      float h = look.u(62.0F);
      float gap = look.u(8.0F);
      float size = look.u(14.0F);
      float small = look.u(11.0F);

      for (final Audience which : Audience.values()) {
         boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(h));
         float lit = this.menu.hover("milli:aud:" + which.id, over, now);
         int ring = MenuLook.mix(-13947599, which.colour, lit);
         Px.framed(canvas, x, y, width, h, look.u(6.0F), ring, look.u(2.0F), look.u(4.0F), -14803166, 184549375, look.u(2.0F), 1493172224, look.u(3.0F));
         float icon = look.u(26.0F);
         PxArt.icon(canvas, which.icon, x + look.u(14.0F), y + (h - icon) / 2.0F, icon, true, which.colour);
         float tx = x + look.u(14.0F) + icon + look.u(12.0F);
         Type.draw(canvas, Lang.tr("visuals.audience." + which.id), tx, y + look.u(12.0F), Type.Face.BOLD, size, -1183762);
         String modules = fit(canvas, this.setLine(which), x + width - tx - look.u(10.0F), small);
         Type.draw(canvas, modules, tx, y + look.u(34.0F), Type.Face.REGULAR, small, -2131890194);
         this.menu.hits().add(Math.round(x), Math.round(y), Math.round(width), Math.round(h), new Runnable() {
            @Override
            public void run() {
               MilliPanel.this.pickPvp(which, System.currentTimeMillis());
            }
         });
         y += h + gap;
      }
   }

   String setLine(Audience which) {
      VisualPresets.Preset preset = VisualPresets.builtIn().get(which.id);
      StringBuilder out = new StringBuilder();
      if (preset == null) {
         return "";
      } else {
         for (String id : preset.chips) {
            HudModule module = this.hud.registry().get(id);
            if (module != null) {
               if (out.length() > 0) {
                  out.append(", ");
               }

               out.append(ModuleText.name(module));
            }
         }

         return out.toString();
      }
   }

   private void undoButton(HudCanvas canvas, MenuLook look, float x, float y, float width, float h, int mouseX, int mouseY, long now) {
      boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(h));
      look.plate(canvas, x, y, width, h, MenuLook.Kind.DARK, this.menu.hover("milli:undo", over, now), false);
      iconLabel(canvas, look, x, y, width, h, "restart", Lang.tr("visuals.milli.undo"), look.u(13.0F), -1183762);
      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(width), Math.round(h), new Runnable() {
         @Override
         public void run() {
            MilliPanel.this.back(System.currentTimeMillis());
         }
      });
   }

   private float head(HudCanvas canvas, MenuLook look, float x, float y, float width, long now) {
      MilliFlame flame = MilliFlame.get();
      float cell = look.u(2.0F);
      flame.draw(canvas, this.milliState(), x, y, cell, now);
      float bx = x + flame.width * cell + look.u(12.0F);
      float bw = x + width - bx;
      float size = look.u(14.0F);
      List<String> lines = HudMenu.wrapFace(canvas, this.bubble(), bw - look.u(28.0F), size, Type.Face.BOLD);
      if (lines.size() > 4) {
         lines = new ArrayList<>(lines.subList(0, 4));
         String last = lines.get(3);
         lines.set(3, last.length() > 1 ? last.substring(0, last.length() - 1) + "…" : last);
      }

      float lineH = size * 1.3F;
      float bh = Math.max(look.u(44.0F), lines.size() * lineH + look.u(20.0F));
      float by = y + look.u(14.0F);
      look.bubble(canvas, bx, by, bw, bh, false);
      float ty = by + (bh - lines.size() * lineH) / 2.0F;

      for (String line : lines) {
         Type.draw(canvas, line, bx + look.u(14.0F), ty, Type.Face.BOLD, size, -1183762);
         ty += lineH;
      }

      return Math.max(y + flame.height * cell, by + bh);
   }

   private float field(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
      float h = look.u(40.0F);
      float fw = width - h - look.u(8.0F);
      String text = this.draft.text();
      look.fieldBox(canvas, x, y, fw, h, this.focused);
      PxArt.icon(canvas, "sparkle", x + look.u(12.0F), y + (h - look.u(14.0F)) / 2.0F, look.u(14.0F), true, -1460801554);
      float size = look.u(13.0F);
      float tx = x + look.u(34.0F);
      float room = fw - look.u(44.0F);
      boolean empty = text.isEmpty();
      String shown = empty ? Lang.tr("visuals.milli.placeholder") : tail(canvas, text, room, size);
      float ty = y + (h - size * 1.2F) / 2.0F;
      float drawn = Type.draw(canvas, shown, tx, ty, Type.Face.REGULAR, size, empty ? -2131890194 : -1183762);
      if (this.focused && now / 500L % 2L == 0L) {
         Gfx.rect(canvas, tx + (empty ? 0.0F : drawn) + look.u(1.0F), ty, look.u(2.0F), size * 1.2F, -1183762);
      }

      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(fw), Math.round(h), new Runnable() {
         @Override
         public void run() {
            MilliPanel.this.focused = true;
         }
      });
      float sx = x + fw + look.u(8.0F);
      boolean over = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(y), Math.round(h), Math.round(h));
      look.accentSquare(canvas, sx, y, h, this.menu.hover("milli:send", over, now));
      PxArt.icon(canvas, "arrow-up", sx + (h - look.u(16.0F)) / 2.0F, y + (h - look.u(16.0F)) / 2.0F, look.u(16.0F), true, MenuLook.ON_ACCENT);
      this.menu.hits().add(Math.round(sx), Math.round(y), Math.round(h), Math.round(h), new Runnable() {
         @Override
         public void run() {
            String typed = MilliPanel.this.draft.text().trim();
            if (!typed.isEmpty()) {
               MilliPanel.this.ask(typed, System.currentTimeMillis());
            } else {
               MilliPanel.this.focused = true;
            }
         }
      });
      return y + h;
   }

   private static String tail(HudCanvas canvas, String text, float room, float size) {
      String shown = text;

      while (shown.length() > 1 && Type.width(canvas, shown, Type.Face.REGULAR, size) > room) {
         shown = shown.substring(1);
      }

      return shown;
   }

   private float chipRow(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
      float size = look.u(12.0F);
      float h = look.u(30.0F);
      float gap = look.u(8.0F);
      float cx = x;
      float cy = y;

      for (final String[] chip : this.chips()) {
         float w = Type.width(canvas, chip[1], Type.Face.BOLD, size) + look.u(24.0F);
         if (cx + w > x + width && cx > x) {
            cx = x;
            cy += h + gap;
         }

         boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(w), Math.round(h));
         look.button(canvas, cx, cy, w, h, chip[1], MenuLook.Kind.DARK, this.menu.hover("milli:chip:" + chip[0], over, now), false, size);
         this.menu.hits().add(Math.round(cx), Math.round(cy), Math.round(w), Math.round(h), new Runnable() {
            @Override
            public void run() {
               MilliPanel.this.question = chip[1];
               MilliPanel.this.play(chip[0], System.currentTimeMillis());
            }
         });
         cx += w + gap;
      }

      return cy + h;
   }

   private void list(HudCanvas canvas, MenuLook look, float x, float y, float width, float bottom, long now) {
      if (this.mine() && this.assembly.showing()) {
         List<AssemblyStep> steps = this.assembly.steps();
         float size = look.u(12.5F);
         float rowH = look.u(26.0F);
         int room = Math.max(2, (int)((bottom - y - look.u(24.0F)) / rowH));
         if (this.assembly.phase() == Assembly.Phase.READY) {
            look.caption(canvas, Lang.tr("visuals.milli.diff"), x, y);
            float ry = y + look.u(24.0F);
            int shown = Math.min(steps.size(), room);

            for (int i = 0; i < shown; i++) {
               AssemblyStep step = steps.get(i);
               if (i == shown - 1 && steps.size() > shown) {
                  Type.draw(canvas, Lang.tr("visuals.milli.more", steps.size() - shown + 1), x, ry, Type.Face.REGULAR, size, -2131890194);
                  break;
               }

               this.diffRow(canvas, look, step, x, ry, width, size);
               ry += rowH;
            }
         } else {
            int written = this.assembly.written();
            int first = Math.max(0, written - room);
            float ry = y;

            for (int i = first; i < written; i++) {
               AssemblyStep step = steps.get(i);
               float t = this.assembly.progress(i, now);
               Gfx.pushAlpha(Math.max(0.15F, t));
               float box = look.u(16.0F);
               Px.bevel(
                  canvas,
                  x,
                  ry + (rowH - box) / 2.0F - look.u(2.0F),
                  box,
                  box,
                  look.u(3.0F),
                  MenuLook.ACCENT,
                  MenuLook.ACCENT_HI,
                  look.u(1.0F),
                  MenuLook.ACCENT_LO,
                  look.u(2.0F)
               );
               PxArt.icon(canvas, "check", x + look.u(2.0F), ry + (rowH - box) / 2.0F, look.u(12.0F), true, MenuLook.ON_ACCENT);
               String line = fit(canvas, this.stepLine(step), width - box - look.u(10.0F), size);
               Type.draw(canvas, line, x + box + look.u(10.0F), ry + (rowH - size * 1.2F) / 2.0F - look.u(2.0F), Type.Face.BOLD, size, -1183762);
               Gfx.popAlpha();
               ry += rowH;
            }
         }
      }
   }

   private void diffRow(HudCanvas canvas, MenuLook look, AssemblyStep step, float x, float y, float width, float size) {
      String before = this.value(step, step.from);
      String after = this.value(step, step.to);
      float aw = Type.width(canvas, after, Type.Face.BOLD, size);
      float arrow = look.u(12.0F);
      float bw = Type.width(canvas, before, Type.Face.REGULAR, size);
      float right = x + width;
      Type.draw(canvas, after, right - aw, y, Type.Face.BOLD, size, MenuLook.ACCENT);
      PxArt.icon(canvas, "arrow-r", right - aw - look.u(8.0F) - arrow, y + (size * 1.2F - arrow) / 2.0F, arrow, true, -2131890194);
      float bx = right - aw - look.u(16.0F) - arrow - bw;
      Type.draw(canvas, before, bx, y, Type.Face.REGULAR, size, -2131890194);
      String name = fit(canvas, this.rowName(step), bx - x - look.u(10.0F), size);
      Type.draw(canvas, name, x, y, Type.Face.REGULAR, size, -1183762);
      Gfx.rect(canvas, x, y + size * 1.2F + look.u(6.0F), width, Math.max(1.0F, look.u(1.0F)), 352321535);
   }

   private void buttons(HudCanvas canvas, MenuLook look, float x, float y, float width, float h, int mouseX, int mouseY, long now) {
      float gap = look.u(10.0F);
      float w = (width - gap) / 2.0F;
      float size = look.u(13.0F);
      boolean overKeep = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
      look.plate(canvas, x, y, w, h, MenuLook.Kind.GREEN, this.menu.hover("milli:keep", overKeep, now), false);
      iconLabel(canvas, look, x, y, w, h, "check", Lang.tr("visuals.milli.keep"), size, MenuLook.ON_ACCENT);
      this.menu.hits().add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable() {
         @Override
         public void run() {
            MilliPanel.this.keep(System.currentTimeMillis());
         }
      });
      float bx = x + w + gap;
      boolean overBack = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(y), Math.round(w), Math.round(h));
      look.plate(canvas, bx, y, w, h, MenuLook.Kind.DARK, this.menu.hover("milli:back", overBack, now), false);
      iconLabel(canvas, look, bx, y, w, h, "restart", Lang.tr("visuals.milli.back"), size, -1183762);
      this.menu.hits().add(Math.round(bx), Math.round(y), Math.round(w), Math.round(h), new Runnable() {
         @Override
         public void run() {
            MilliPanel.this.back(System.currentTimeMillis());
         }
      });
   }

   private static void iconLabel(HudCanvas canvas, MenuLook look, float x, float y, float w, float h, String icon, String label, float size, int colour) {
      float icon16 = look.u(14.0F);
      float lw = Type.width(canvas, label, Type.Face.BOLD, size);
      float total = icon16 + look.u(8.0F) + lw;
      float sx = x + (w - total) / 2.0F;
      PxArt.icon(canvas, icon, sx, y + (h - icon16) / 2.0F, icon16, true, colour);
      Type.draw(canvas, label, sx + icon16 + look.u(8.0F), y + (h - size * 1.2F) / 2.0F - (look.modern ? 0.0F : look.u(1.0F)), Type.Face.BOLD, size, colour);
   }

   private static String fit(HudCanvas canvas, String text, float room, float size) {
      if (Type.width(canvas, text, Type.Face.BOLD, size) <= room) {
         return text;
      } else {
         String cut = text;

         while (cut.length() > 1 && Type.width(canvas, cut + "…", Type.Face.BOLD, size) > room) {
            cut = cut.substring(0, cut.length() - 1);
         }

         return cut + "…";
      }
   }

   String stepLine(AssemblyStep step) {
      HudModule module = this.hud.registry().get(step.module);
      String name = module == null ? step.module : ModuleText.name(module);
      return step.isSwitch()
         ? name + " — " + this.value(step, step.to)
         : name + ": " + this.optionName(module, step) + " " + this.value(step, step.from) + " → " + this.value(step, step.to);
   }

   String cardNote(AssemblyStep step, float progress) {
      HudModule module = this.hud.registry().get(step.module);
      return this.optionName(module, step) + " " + this.value(step, step.from) + " → " + this.value(step, Assembly.shown(step, progress));
   }

   private String rowName(AssemblyStep step) {
      HudModule module = this.hud.registry().get(step.module);
      String name = module == null ? step.module : ModuleText.name(module);
      return step.isSwitch() ? name : name + " · " + this.optionName(module, step);
   }

   private String optionName(HudModule module, AssemblyStep step) {
      if (step.isKey()) {
         return Lang.tr("visuals.milli.key");
      } else if (step.isPlace()) {
         return Lang.tr("visuals.milli.place");
      } else {
         HudOption option = module == null ? null : module.option(step.option);
         return option == null ? step.option : ModuleText.option(module, option).toLowerCase(Locale.ROOT);
      }
   }

   String value(AssemblyStep step, Object value) {
      if (value == null) {
         return "—";
      } else if (!step.isSwitch() && !(value instanceof Boolean)) {
         if (step.isKey()) {
            String key = String.valueOf(value);
            if (key.isEmpty()) {
               return Lang.tr("visuals.milli.no_key");
            } else {
               String name = this.hud.keyName(key);
               if (name == null && "glfw".equals(KeyBinding.space(key))) {
                  name = KeyBinding.glfwName(KeyBinding.code(key));
               }

               return name == null ? key : name;
            }
         } else if (step.isPlace()) {
            String text = String.valueOf(value);
            int colon = text.indexOf(58);
            return Lang.tr("visuals.anchor." + (colon < 0 ? text : text.substring(0, colon)));
         } else {
            HudModule module = this.hud.registry().get(step.module);
            HudOption option = module == null ? null : module.option(step.option);
            if (option instanceof HudOption.Range && value instanceof Integer) {
               String unit = ((HudOption.Range)option).unit;
               return value + unit;
            } else if (option instanceof HudOption.Choice && value instanceof String) {
               HudOption.Choice choice = (HudOption.Choice)option;
               int index = choice.values.indexOf(value);
               return index < 0 ? String.valueOf(value) : ModuleText.choice(module, choice, index);
            } else {
               return option instanceof HudOption.Color && value instanceof Integer ? String.format("#%06X", (Integer)value & 16777215) : String.valueOf(value);
            }
         }
      } else {
         return Boolean.TRUE.equals(value) ? Lang.tr("visuals.on") : Lang.tr("visuals.off");
      }
   }

   interface Brain {
      boolean active();

      boolean ask(String var1, long var2);
   }

   interface Kept {
      boolean active();

      void kept(String var1, int var2);
   }

   static enum Mood {
      IDLE,
      PICKING,
      THINKING,
      BUILDING,
      READY,
      KEPT,
      BACK,
      DONE_BACK,
      FAILED,
      SAID;
   }
}
