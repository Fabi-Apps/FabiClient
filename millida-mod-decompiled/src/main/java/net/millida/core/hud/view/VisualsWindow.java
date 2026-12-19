package net.millida.core.hud.view;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.HudSnapshot;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.visuals.Assembly;
import net.millida.core.hud.visuals.Audience;
import net.millida.core.i18n.Lang;
import net.millida.core.selftest.FpsProbe;
import net.millida.core.sound.UiSounds;

final class VisualsWindow {
   static final float FRAME_W = 1280.0F;
   static final float FRAME_H = 720.0F;
   static final float HEAD_Y = 16.0F;
   static final float HEAD_H = 44.0F;
   static final float BODY_Y = 14.0F;
   static final float BODY_H = 620.0F;
   static final float SIDE_W = 216.0F;
   static final float COL_W = 320.0F;
   static final float GAP = 16.0F;
   static final float DOCK_H = 44.0F;
   static final long PEEK_BACK_MS = 300L;
   static final long TOAST_MS = 5000L;
   static final long PRESET_TOAST_MS = 2000L;
   static final String ALL = "all";
   final HudMenu menu;
   final Hud hud;
   final Assembly assembly;
   final MilliPanel milli;
   final VwKit kit;
   final VwChrome chrome;
   final VwModules modules;
   final VwPresets presets;
   final VwColumn column;
   final VwMilli milliColumn;
   final VwPages pages;
   final VwPopovers popovers;
   final VwSpeed speed;
   final VwCursor cursor;
   VisualsWindow.Section section;
   VisualsWindow.View view = VisualsWindow.View.PRESETS;
   HudMenu.Page page;
   String tab = "all";
   final VwFilter filter = new VwFilter();
   VisualsWindow.Sort sort = VisualsWindow.Sort.GROUPS;
   VisualsWindow.Pop pop = VisualsWindow.Pop.NONE;
   float popX;
   float popY;
   String pinned;
   boolean classic;
   String presetBefore = "";
   String peek;
   long peekAt;
   boolean milliOpen;
   String preview;
   Audience modeOverride;
   final LinkedList<String> recent = new LinkedList<>();
   String toast;
   String toastAction;
   Runnable toastUndo;
   long toastAt;
   long toastFor = 5000L;
   boolean presetKept;
   float ox;
   float oy;
   float k;
   private MenuLook frameLook;
   private long changedAt;
   private long frameAt;
   private boolean demoChecked;
   private long demoAt;
   static final int PREFETCH = 20;
   private boolean prefetchAsked;
   private final Map<String, String> lastPeek = new HashMap<>();
   String keyFocus;
   boolean keyFocusShown;
   private int focusMouseX = Integer.MIN_VALUE;
   private int focusMouseY = Integer.MIN_VALUE;

   VisualsWindow(HudMenu menu, Hud hud, Assembly assembly, MilliPanel milli) {
      this.menu = menu;
      this.hud = hud;
      this.assembly = assembly;
      this.milli = milli;
      this.kit = new VwKit(menu);
      this.chrome = new VwChrome(this);
      this.modules = new VwModules(this);
      this.presets = new VwPresets(this);
      this.column = new VwColumn(this);
      this.milliColumn = new VwMilli(this);
      this.pages = new VwPages(this);
      this.popovers = new VwPopovers(this);
      this.speed = new VwSpeed(this);
      this.cursor = new VwCursor(this);
      HudSettings settings = hud.settings();
      String last = settings == null ? "" : settings.visualsSection();
      this.open(last);
      milli.brain(new VwBrain(this));
      milli.keepAtOnce(new MilliPanel.Kept() {
         @Override
         public boolean active() {
            return VisualsWindow.this.menu.modsWindowActive();
         }

         @Override
         public void kept(String title, int changes) {
            boolean preset = VisualsWindow.this.presetKept;
            VisualsWindow.this.presetKept = false;
            if (changes > 0) {
               String text = title + (preset ? " · " : ": ") + VwPresets.plural(changes, "vw.n.changes");
               VisualsWindow.this.toast(text, Lang.tr("vw.give_back"), new Runnable() {
                  @Override
                  public void run() {
                     VisualsWindow.this.milli.backSet(System.currentTimeMillis());
                     HudSettings now = VisualsWindow.this.hud.settings();
                     if (now != null) {
                        now.activePreset(VisualsWindow.this.presetBefore);
                        VisualsWindow.this.hud.save();
                     }

                     VisualsWindow.this.say(Lang.tr("vw.given_back"));
                  }
               }, preset ? 2000L : 5000L);
            }
         }
      });
   }

   private void open(String last) {
      for (VisualsWindow.Section each : VisualsWindow.Section.values()) {
         if (each.name().equalsIgnoreCase(last)) {
            this.section(each);
            return;
         }
      }

      for (HudMenu.Page eachx : HudMenu.Page.values()) {
         if (("page:" + eachx.name()).equalsIgnoreCase(last)) {
            this.section = null;
            this.view = VisualsWindow.View.PAGE;
            this.page = eachx;
            return;
         }
      }

      if ("music".equals(last)) {
         this.section = null;
         this.view = VisualsWindow.View.MUSIC;
      } else {
         this.section(VisualsWindow.Section.PRESETS);
      }
   }

   VisualsWindow.Section section() {
      return this.section;
   }

   void section(VisualsWindow.Section which) {
      this.leavePage();
      this.section = which;
      this.view = which == VisualsWindow.Section.PRESETS ? VisualsWindow.View.PRESETS : VisualsWindow.View.MODULES;
      this.tab = "all";
      this.pop = VisualsWindow.Pop.NONE;
      this.modules.scroll = 0;
      this.remember(which.name().toLowerCase(Locale.ROOT));
   }

   VisualsWindow.View view() {
      return this.view;
   }

   HudMenu.Page page() {
      return this.view == VisualsWindow.View.PAGE ? this.page : null;
   }

   void page(HudMenu.Page which) {
      this.unpin();
      this.section = null;
      this.pop = VisualsWindow.Pop.NONE;
      this.view = VisualsWindow.View.PAGE;
      this.page = which;
      this.menu.openPage(which);
      this.remember("page:" + which.name().toLowerCase(Locale.ROOT));
   }

   void music() {
      this.leavePage();
      this.unpin();
      this.section = null;
      this.pop = VisualsWindow.Pop.NONE;
      this.view = VisualsWindow.View.MUSIC;
      this.remember("music");
   }

   void profiles() {
      this.changed();
      this.leavePage();
      this.unpin();
      this.section = null;
      this.pop = VisualsWindow.Pop.NONE;
      this.view = VisualsWindow.View.PROFILES;
   }

   private void leavePage() {
      if (this.view == VisualsWindow.View.PAGE) {
         this.page = null;
         this.menu.openPage(HudMenu.Page.MODULES);
      }
   }

   private void changed() {
      this.changedAt = this.frameAt;
   }

   private void remember(String where) {
      this.changed();
      HudSettings settings = this.hud.settings();
      if (settings != null && !where.equals(settings.visualsSection())) {
         settings.visualsSection(where);
         this.hud.save();
      }
   }

   void tab(String which) {
      this.tab = which == null ? "all" : which;
      this.modules.scroll = 0;
   }

   String pinned() {
      return this.pinned;
   }

   void pin(String moduleId) {
      this.pinned = moduleId;
      this.peek = null;
      this.column.scroll = 0;
      this.menu.select(moduleId);
   }

   void unpin() {
      this.classic = false;
      if (this.pinned != null) {
         this.pinned = null;
         this.menu.select(null);
      }
   }

   String peeked(long now) {
      return this.peek != null && now - this.peekAt <= 300L ? this.peek : null;
   }

   void peek(String moduleId, long now) {
      if (this.canPeek()) {
         this.peek = moduleId;
         this.peekAt = now;
      }
   }

   boolean canPeek() {
      return this.pinned == null
         && !this.milliBuilds()
         && (this.view == VisualsWindow.View.MODULES || this.view == VisualsWindow.View.PRESETS)
         && this.pop == VisualsWindow.Pop.NONE;
   }

   void milli(boolean open) {
      this.milliOpen = open;
   }

   boolean panelShown() {
      return this.view != VisualsWindow.View.PAGE || this.page != HudMenu.Page.COSMETICS;
   }

   String preview() {
      String key = (this.section == null ? "" : this.section.name()) + "/" + this.tab;
      String now = this.peeked(this.frameAt);
      if (now != null) {
         this.preview = now;
         this.lastPeek.put(key, now);
         return now;
      } else {
         List<HudModule> shown = this.modules
            .shown(this.section != null && this.section != VisualsWindow.Section.PRESETS ? this.section : VisualsWindow.Section.VISUALS);
         String last = this.lastPeek.get(key);
         if (last != null) {
            for (HudModule each : shown) {
               if (each.id().equals(last)) {
                  this.preview = last;
                  return last;
               }
            }

            if (this.section == VisualsWindow.Section.PRESETS) {
               this.preview = last;
               return last;
            }
         }

         this.preview = shown.isEmpty() ? null : shown.get(0).id();
         return this.preview;
      }
   }

   private void keepPreview() {
      HudSettings settings = this.hud.settings();
      if (this.preview != null && settings != null && !this.preview.equals(settings.visualsPreview())) {
         settings.visualsPreview(this.preview);
         this.hud.save();
      }
   }

   void openSearch() {
      this.menu.searchBar().open(null);
   }

   void popover(VisualsWindow.Pop which, float x, float y) {
      this.pop = this.pop == which ? VisualsWindow.Pop.NONE : which;
      this.popX = x;
      this.popY = y;
      UiSounds.tab();
   }

   boolean milliBuilds() {
      return this.milli.busy() && this.assembly.showing();
   }

   boolean picking() {
      return this.milli.mood() == MilliPanel.Mood.PICKING;
   }

   boolean enabled(HudModule module) {
      return this.hud.state(module.id()).enabled() && this.usable(module);
   }

   boolean usable(HudModule module) {
      return this.hud.available(module) && !this.hud.blockedByServer(module) && !this.hud.locked(module);
   }

   void flip(HudModule module) {
      if (this.hud.locked(module)) {
         this.menu.offerPlus(module);
      } else if (!this.hud.available(module) || this.hud.blockedByServer(module)) {
         this.say(Lang.tr(!this.hud.available(module) ? "menu.module.unavailable" : "menu.module.blocked"));
         UiSounds.error();
      } else if (!this.milliBuilds()) {
         ModuleState state = this.hud.state(module.id());
         state.toggleByPlayer();
         this.touched(module.id());
         UiSounds.toggle(state.enabled());
         this.hud.save();
         MilliView.reactTile(state.enabled());
      }
   }

   void touched(String moduleId) {
      this.recent.remove(moduleId);
      this.recent.addFirst(moduleId);

      while (this.recent.size() > 40) {
         this.recent.removeLast();
      }
   }

   void open(HudModule module) {
      if (!this.milliBuilds()) {
         if (module.id().equals(this.pinned)) {
            this.unpin();
         } else {
            this.pin(module.id());
         }

         UiSounds.tab();
      }
   }

   void found(MenuSearch.Item item) {
      if (item.moduleId != null) {
         HudModule module = this.hud.registry().get(item.moduleId);
         if (module != null && this.hud.listed(module)) {
            this.section(VisualsWindow.Section.of(module));
            this.pin(module.id());
            this.modules.reveal(module.id());
         }
      } else {
         if (item.tab != null && item.tab.page != null && item.tab.page != HudMenu.Page.MODULES) {
            this.page(item.tab.page);
         }
      }
   }

   Audience mode() {
      if (this.modeOverride != null) {
         return this.modeOverride;
      } else {
         Audience known = Audience.forServer(this.server());
         if (known != null) {
            return known;
         } else {
            HudSettings settings = this.hud.settings();
            Audience saved = settings == null ? null : Audience.of(settings.audience());
            if (saved != null) {
               return saved;
            } else {
               HudHooks.Sources sources = HudHooks.sources();
               return Audience.guess(sources == null ? null : sources.gameVersion(), this.server());
            }
         }
      }
   }

   void mode(Audience which) {
      this.modeOverride = which;
      this.modules.scroll = 0;
      HudSettings settings = this.hud.settings();
      if (settings != null && which != null) {
         settings.audience(which.id);
         this.hud.save();
      }
   }

   String server() {
      HudSnapshot game = this.hud.game();
      return game == null ? null : game.server;
   }

   boolean navigate(int dx, int dy, boolean press) {
      if (this.view == VisualsWindow.View.MODULES
         && this.section != null
         && this.section != VisualsWindow.Section.PRESETS
         && this.pop == VisualsWindow.Pop.NONE
         && this.pinned == null) {
         List<HudModule> shown = this.modules.shown(this.section);
         if (shown.isEmpty()) {
            return false;
         } else {
            int at = -1;

            for (int i = 0; i < shown.size(); i++) {
               if (shown.get(i).id().equals(this.keyFocus)) {
                  at = i;
                  break;
               }
            }

            if (!press) {
               int cols = Math.max(1, this.modules.cols);
               int next = at >= 0 && this.keyFocusShown ? Math.max(0, Math.min(shown.size() - 1, at + dx + dy * cols)) : 0;
               this.keyFocus = shown.get(next).id();
               this.keyFocusShown = true;
               this.focusMouseX = Integer.MIN_VALUE;
               this.modules.reveal(this.keyFocus);
               this.peek = this.keyFocus;
               this.peekAt = System.currentTimeMillis();
               UiSounds.tab();
               return true;
            } else if (at >= 0 && this.keyFocusShown) {
               this.flip(shown.get(at));
               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private void mouseMoved(int mouseX, int mouseY) {
      if (this.focusMouseX == Integer.MIN_VALUE) {
         this.focusMouseX = mouseX;
         this.focusMouseY = mouseY;
      } else if (this.keyFocusShown && (Math.abs(mouseX - this.focusMouseX) > 2 || Math.abs(mouseY - this.focusMouseY) > 2)) {
         this.keyFocusShown = false;
      }
   }

   void presetOff() {
      if (VwPresets.off(this.hud)) {
         this.say(Lang.tr("vw.preset.off_done"));
         UiSounds.toggle(false);
      } else {
         HudSettings settings = this.hud.settings();
         if (settings != null && !settings.activePreset().isEmpty()) {
            settings.activePreset("");
            this.hud.save();
         }
      }
   }

   void say(String text) {
      this.toast(text, null, null);
   }

   void toast(String text, String action, Runnable undo) {
      this.toast(text, action, undo, 5000L);
   }

   void toast(String text, String action, Runnable undo, long millis) {
      this.toast = text;
      this.toastAction = action;
      this.toastUndo = undo;
      this.toastAt = System.currentTimeMillis();
      this.toastFor = millis;
   }

   boolean typing() {
      return this.pages.typing() || this.milli.typing();
   }

   boolean type(char character) {
      return this.milli.typing() ? this.milli.type(character) : this.pages.type(character);
   }

   boolean backspace() {
      return this.milli.typing() ? this.milli.backspace() : this.pages.backspace();
   }

   boolean enter(long now) {
      return this.milli.typing() ? this.milli.enter(now) : this.pages.enter();
   }

   boolean escape(long now) {
      if (this.pages.escape()) {
         return true;
      } else if (this.pop != VisualsWindow.Pop.NONE) {
         this.pop = VisualsWindow.Pop.NONE;
         UiSounds.close();
         return true;
      } else if (this.classic) {
         this.classic = false;
         return true;
      } else if (this.milliOpen) {
         this.milliOpen = false;
         this.milli.focus(false);
         UiSounds.close();
         return true;
      } else if (this.pinned != null) {
         this.unpin();
         UiSounds.close();
         return true;
      } else {
         return this.milli.escape(now);
      }
   }

   boolean wheel(int mouseX, int mouseY, double amount) {
      int step = Math.round((amount > 0.0 ? -1 : 1) * this.kit.u(64.0F));
      if (this.pop != VisualsWindow.Pop.NONE) {
         return true;
      } else if (this.pinned != null && this.panelShown() && mouseX >= this.column.x) {
         this.column.scroll = Math.max(0, Math.min(this.column.scrollMax, this.column.scroll + step));
         return true;
      } else if (this.view == VisualsWindow.View.MODULES) {
         this.modules.scroll = Math.max(0, Math.min(this.modules.scrollMax, this.modules.scroll + step));
         return true;
      } else if (this.view == VisualsWindow.View.PRESETS) {
         this.presets.scroll = Math.max(0, Math.min(this.presets.scrollMax, this.presets.scroll + step));
         return true;
      } else {
         return false;
      }
   }

   static float scale(int width, int height, float menuScale) {
      float room = Math.min(width / 1280.0F, height / 720.0F);
      return Math.max(0.3F, room * Math.max(0.5F, Math.min(1.0F, menuScale)));
   }

   MenuLook look() {
      return this.frameLook;
   }

   float x(float px) {
      return this.ox + px * this.k;
   }

   float y(float px) {
      return this.oy + px * this.k;
   }

   void render(HudCanvas canvas, Theme theme, int width, int height, int mouseX, int mouseY, long now) {
      if (!this.prefetchAsked) {
         this.prefetchAsked = true;
         ModuleClips.get().prefetch(VwModules.top(20));
      }

      this.frameAt = now;
      this.mouseMoved(mouseX, mouseY);
      this.demo(now);
      this.milli.frame(now);
      if (this.milliBuilds() && this.pinned != null) {
         this.unpin();
      }

      HudSettings settings = this.hud.settings();
      float menuScale = (settings == null ? 100 : settings.menuScale()) / 100.0F;
      float scaled = scale(width, height, menuScale);
      if (this.frameLook == null || this.frameLook.k != scaled) {
         this.frameLook = new MenuLook(scaled, true);
      }

      this.k = scaled;
      this.ox = Math.round((width - 1280.0F * this.k) / 2.0F);
      this.oy = Math.round((height - 720.0F * this.k) / 2.0F);
      boolean modal = this.picking() || this.menu.searchBar().isOpen();
      int mx = !modal && this.pop == VisualsWindow.Pop.NONE ? mouseX : -100000;
      int my = !modal && this.pop == VisualsWindow.Pop.NONE ? mouseY : -100000;
      this.kit.begin(canvas, this.frameLook, mx, my, now);
      boolean preset = this.assembly.source() == Assembly.Source.PRESET;
      if (this.milli.typing() || this.milli.thinking() || this.milli.busy() && !preset) {
         this.milliOpen = true;
      }

      float right = this.panelShown() ? this.x(928.0F) : this.x(1264.0F);
      float winX = this.x(16.0F);
      float winY = this.y(14.0F);
      float winH = this.kit.u(620.0F);
      this.kit.panel(winX, winY, right - winX, winH, -233828075);
      this.chrome.side(winX, winY, this.kit.u(216.0F), winH);
      float bodyX = winX + this.kit.u(216.0F);
      float bodyW = right - bodyX;
      this.body(canvas, theme, bodyX, winY, bodyW, winH, mx, my, now);
      if (this.view == VisualsWindow.View.MODULES || this.view == VisualsWindow.View.PRESETS) {
         this.chrome.icons(bodyX + bodyW - this.kit.u(16.0F), winY + this.kit.u(12.0F));
      }

      if (this.panelShown()) {
         this.column.render(this.x(944.0F), winY, this.kit.u(320.0F), winH);
      }

      this.keepPreview();
      this.chrome.dock(this.x(640.0F), this.y(660.0F));
      this.chrome.toast(this.x(640.0F), this.y(648.0F), now);
      Runnable hook = VwKit.overlayHook;
      if (hook != null && (this.pop != VisualsWindow.Pop.NONE || this.picking() || this.menu.searchBar().isOpen())) {
         hook.run();
      }

      if (this.pop != VisualsWindow.Pop.NONE) {
         this.kit.begin(canvas, this.frameLook, mouseX, mouseY, now);
         this.popovers.render(width, height);
      }

      if (this.picking()) {
         this.kit.begin(canvas, this.frameLook, mouseX, mouseY, now);
         this.milliColumn.pvp(width, height);
      }

      this.kit.begin(canvas, this.frameLook, mouseX, mouseY, now);
      this.cursor.render(width, height);
      if (this.menu.searchBar().isOpen()) {
         this.kit.begin(canvas, this.frameLook, mouseX, mouseY, now);
         this.menu.searchBar().palette(this.kit, width, height);
      }

      VwHitMap.write(this.menu.hits(), canvas.guiScale(), now);
      this.cursor.places(this.menu.hits().named());
      FpsProbe.menuFrame(System.currentTimeMillis());
   }

   private float settingsLinks(float x, float y, float width) {
      float bx = x + (this.kit.button("vw:set:music", x, y, 32.0F, "music-2", Lang.tr("vw.music"), 1, () -> {
         this.music();
         UiSounds.tab();
      }) + this.kit.u(8.0F));
      if (this.menu.pages().contains(HudMenu.Page.VOICE)) {
         this.kit.button("vw:set:voice", bx, y, 32.0F, "mic", Lang.tr("vw.page.voice"), 1, () -> {
            this.page(HudMenu.Page.VOICE);
            UiSounds.tab();
         });
      }

      return y + this.kit.u(32.0F);
   }

   private void body(HudCanvas canvas, Theme theme, float x, float y, float w, float h, int mx, int my, long now) {
      float in = Math.max(0.0F, Math.min(1.0F, (float)(now - this.changedAt) / 150.0F));
      Gfx.pushAlpha(1.0F - (1.0F - in) * (1.0F - in) * (1.0F - in) * (1.0F - in) * 0.9F);

      try {
         this.bodyOf(canvas, theme, x, y, w, h, mx, my, now);
      } finally {
         Gfx.popAlpha();
      }
   }

   private void bodyOf(HudCanvas canvas, Theme theme, float x, float y, float w, float h, int mx, int my, long now) {
      switch (this.view) {
         case PRESETS:
            this.presets.render(x, y, w, h);
            break;
         case MODULES:
         default:
            HudModule module = this.classic && this.pinned != null ? this.hud.registry().get(this.pinned) : null;
            if (module != null) {
               this.menu
                  .modulePage(canvas, theme, module, x + this.kit.u(16.0F), y + this.kit.u(16.0F), w - this.kit.u(28.0F), h - this.kit.u(30.0F), mx, my, now);
            } else {
               this.modules.render(x, y, w, h);
            }
            break;
         case PAGE:
            this.kit.rect(x, y + this.kit.u(16.0F), this.kit.line(1.0F), h - this.kit.u(32.0F), 301989887);
            float top = y + this.kit.u(16.0F);
            if (this.page == HudMenu.Page.SETTINGS) {
               top = this.settingsLinks(x + this.kit.u(16.0F), top, w - this.kit.u(28.0F)) + this.kit.u(8.0F);
            }

            this.menu
               .renderPageAt(
                  this.page,
                  canvas,
                  theme,
                  Math.round(x + this.kit.u(16.0F)),
                  Math.round(top),
                  Math.round(w - this.kit.u(28.0F)),
                  Math.round(y + h - this.kit.u(14.0F)),
                  mx,
                  my,
                  now
               );
            break;
         case MUSIC:
            this.pages.music(x, y, w, h);
            break;
         case PROFILES:
            this.pages.profiles(x, y, w, h);
      }
   }

   private void demo(long now) {
      if (!this.demoChecked) {
         this.demoChecked = true;
         String demo = System.getProperty("millida.mods.demo", "");
         if (demo.equals("pvp") || demo.startsWith("pvp:")) {
            long wait = 1500L;

            try {
               wait = demo.length() > 4 ? Long.parseLong(demo.substring(4)) : wait;
            } catch (NumberFormatException var7) {
            }

            this.demoAt = now + Math.max(0L, wait);
         }
      }

      if (this.demoAt > 0L && now >= this.demoAt) {
         this.demoAt = 0L;
         this.milli.pickPvp(Audience.ANARCHY, now);
      }
   }

   List<HudModule> inSection(VisualsWindow.Section which) {
      List<HudModule> out = new ArrayList<>();

      for (HudModule module : this.hud.registry().modules()) {
         if (this.hud.listed(module) && VisualsWindow.Section.of(module) == which) {
            out.add(module);
         }
      }

      return out;
   }

   static enum Pop {
      NONE,
      FILTERS,
      SORT,
      MODE;
   }

   static enum Section {
      PRESETS("magic", null),
      VISUALS("sparkling-2", "visuals"),
      HUD("computer", "hud"),
      UTILITIES("tools", "utilities"),
      OPTIMIZATION("speed-up", "optimization");

      final String icon;
      final String map;

      private Section(String icon, String map) {
         this.icon = icon;
         this.map = map;
      }

      String title() {
         return Lang.tr("vw.section." + this.name().toLowerCase(Locale.ROOT));
      }

      String line() {
         return Lang.tr("vw.line." + this.name().toLowerCase(Locale.ROOT));
      }

      HudGroup group() {
         switch (this) {
            case VISUALS:
               return HudGroup.VISUALS;
            case HUD:
               return HudGroup.HUD;
            case UTILITIES:
               return HudGroup.UTILITIES;
            case OPTIMIZATION:
               return HudGroup.OPTIMIZATION;
            default:
               return null;
         }
      }

      static VisualsWindow.Section of(HudModule module) {
         String mapped = VisualsSections.get().section(module.id());

         for (VisualsWindow.Section each : values()) {
            if (each.map != null && each.map.equals(mapped)) {
               return each;
            }
         }

         for (VisualsWindow.Section eachx : values()) {
            if (eachx.group() == module.group()) {
               return eachx;
            }
         }

         return VISUALS;
      }
   }

   static enum Sort {
      GROUPS,
      NAME,
      POPULAR,
      RECENT;

      String title() {
         return Lang.tr("vw.sort." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   static enum View {
      PRESETS,
      MODULES,
      PAGE,
      MUSIC,
      PROFILES;
   }
}
