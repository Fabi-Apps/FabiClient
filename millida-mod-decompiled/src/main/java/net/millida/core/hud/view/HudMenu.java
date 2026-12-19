package net.millida.core.hud.view;

import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.millida.core.hud.Clipboard;
import net.millida.core.hud.EntryList;
import net.millida.core.hud.GameKeys;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudCategory;
import net.millida.core.hud.HudGroup;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudModule;
import net.millida.core.hud.HudOption;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.KeyBinding;
import net.millida.core.hud.ModuleState;
import net.millida.core.hud.ModuleText;
import net.millida.core.hud.SdlKeys;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PlusMark;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Curves;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.visual.CrosshairPixels;
import net.millida.core.hud.visual.FrameBoost;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fx.FxStage;
import net.millida.core.hud.visuals.Assembly;
import net.millida.core.hud.visuals.AssemblyStep;
import net.millida.core.hud.visuals.HudTarget;
import net.millida.core.hud.visuals.VisualsLaunch;
import net.millida.core.i18n.Lang;
import net.millida.core.platform.Folders;
import net.millida.core.sound.UiSounds;

final class HudMenu {
   static final String BRAND = "Millida";
   static final int MAX_WIDTH = 640;
   static final int MAX_HEIGHT = 380;
   static final int BRAND_HEIGHT = 20;
   static final int BRAND_GAP = 12;
   static final int DOCK_GAP = 10;
   static final int DOCK_BUTTON = 28;
   static final int DOCK_PAD = 6;
   static final int DOCK_SPACING = 8;
   static final int PAD = 18;
   static final int HEADER = 20;
   static final int CARD_HEIGHT = 32;
   static final int GAP = 8;
   static final int ROW = 24;
   static final int SEARCH_WIDTH = 150;
   static final int CONTROL = 18;
   static final int CHIP = 15;
   static final int BODY_TOP = 184;
   static final int CARD_MIN_WIDTH = 160;
   static final int WHEEL_STEP = 24;
   static final float TEXT = 9.0F;
   static final float SMALL = 7.5F;
   static final float TITLE = 11.0F;
   private final Hud hud;
   private final HudInterface host;
   private final Hits hits = new Hits();
   private final Motion motion = new Motion();
   private HudMenu.Page page = HudMenu.Page.MODULES;
   private HudGroup group = HudGroup.VISUALS;
   private String search = "";
   private String selected;
   private String capturing;
   private String capturingOption;
   private int capturingEntry = -1;
   private int capturingField = -1;
   private boolean entriesHelp;
   private float entriesHelpWidth;
   private final OptionText optionText = new OptionText();
   private String notice;
   private long noticeUntil;
   private int scroll;
   private int scrollMax;
   private HudMenu.Slider dragging;
   private final EnumMap<HudMenu.Page, MenuPage> pageObjects = new EnumMap<>(HudMenu.Page.class);
   private final MenuGuide guide = new MenuGuide(this);
   private final Map<String, float[]> spots = new HashMap<>();
   private final MenuSearchBar searchBar = new MenuSearchBar(this);
   private boolean keyTaken;
   private long ctrlAt;
   private String drawerFocus;
   private String drawerFocusModule;
   private long drawerFocusAt;
   private boolean drawerFocusPlaced;
   private final Assembly assembly;
   private final MilliPanel milliPanel;
   private final VisualsWindow modsWindow;
   private static volatile boolean modsWindowOn;
   private int gridColumns = 3;
   private boolean launchChecked;
   private MenuLook look = new MenuLook(0.66F);
   private int windowX;
   private int windowY;
   private int windowWidth;
   private int windowHeight;
   static final char THIN_SPACE = ' ';
   private long walletAskedAt;
   static final long MODS_OPEN_MILLIS = 100L;
   static final long FOCUS_HOLD_MILLIS = 800L;
   static final long FOCUS_FADE_MILLIS = 400L;
   static final long CTRL_WINDOW_MILLIS = 600L;
   static final long OPEN_MILLIS = 220L;
   static final long CLOSE_MILLIS = 160L;
   static final long TOOLTIP_DELAY_MILLIS = 700L;
   static final float INTRO_LIFT = 10.0F;
   static final float SWITCH_SHIFT = 8.0F;
   static final float STAGGER_LIFT = 4.0F;
   static final long STAGGER_STEP = 12L;
   static final int STAGGER_CAP = 8;
   static final long STAGGER_ITEM = 160L;
   static final long SCROLLBAR_AWAKE_MILLIS = 700L;
   static final int OFF = -100000;
   private final Map<MenuPage, Scroller> scrollers = new HashMap<>();
   private final Scroller modulesScroller = new Scroller();
   private long openedAt;
   private long closingAt;
   private long frameNow;
   private long switchedAt;
   private long listAt;
   private long searchedAt;
   private long noticeAt;
   private long wheelAt;
   private long pressAt;
   private int pressX;
   private int pressY;
   private int direction = 1;
   private int staggerIndex;
   private boolean ghosting;
   private HudMenu.Switch switching;
   private HudMenu.View shown;
   private HudMenu.View ghost;
   private HudModule hoverModule;
   static final float PREVIEW_MAX_WIDTH = 240.0F;
   static final float PREVIEW_MAX_HEIGHT = 72.0F;
   private HudModule tooltipModule;
   private HudModule tipModule;
   private float tipX;
   private float tipY;
   private long tooltipSince;
   private static Integer copiedColor;
   private final EnumMap<HudGroup, String> chips = new EnumMap<>(HudGroup.class);
   private final EnumMap<HudGroup, Integer> listScrolls = new EnumMap<>(HudGroup.class);
   static final float CHIP_H = 32.0F;
   static final int MOD_COLUMNS = 3;
   static final float MOD_TILE_HEIGHT = 64.0F;
   static final float MOD_TILE_GAP = 8.0F;
   static final float MOD_CAPTION = 27.0F;
   static final float MOD_GROUP_GAP = 14.0F;
   private boolean speedTouched;
   private long speedTouchedAt;
   private int drawerScroll;
   private int drawerScrollMax;
   private String drawerFor;
   private float[] pageRect;
   static final float FIGURE_HEIGHT = 230.0F;
   static final long FIGURE_TURN_MILLIS = 9000L;
   static final Set<String> FIGURE_MODULES = new HashSet<>(Arrays.asList("armor_color", "weapon_models", "hide_armor"));
   private final EffectCards.Deck effectDeck = new EffectCards.Deck();
   private float drawerTop;
   private float drawerBottom;
   private static final int ENTRY_MIN_LINES = 3;
   private static final int ENTRY_MAX_LINES = 24;
   private static final int ENTRY_HELP_LINES = 40;
   private static final int SELECTION_ALPHA = 89;
   private boolean crosshairMirror = true;
   private boolean crosshairPainting;
   private boolean crosshairErase;
   private boolean crosshairPaint;
   private HudModule plusOffer;
   private long plusOfferAt;
   private int lastMouseX;
   static final int KEY_ENTER_GLFW = 257;
   static final int KEY_ENTER_NUMPAD_GLFW = 335;
   static final int KEY_ENTER_LWJGL = 28;
   static final int KEY_ENTER_NUMPAD_LWJGL = 156;
   private HudMenu.Popup popup;
   private HudMenu.Popup leavingPopup;
   private long leavingAt;
   private HudMenu.Dragger dragger;
   private ScrollPane heldBar;
   private int screenWidth;
   private int screenHeight;
   static final int POPUP_ROW = 18;
   static final int POPUP_MENU_MILLIS = 180;
   static final int PICKER_WIDTH = 150;
   static final int PICKER_SV_HEIGHT = 90;
   static final int PICKER_HUE_HEIGHT = 8;
   static final int GRADIENT_PIXELS = 256;
   static final int HUE_PIXELS = 360;
   private static final int[] WHITE_FADE = whiteFade();
   private static final int[] BLACK_FADE = blackFade();
   private static int[] hueBarPixels;
   private int lastMouseY;
   private boolean mouseDown;
   private final DragScroll dragScroll = new DragScroll(new DragScroll.Area() {
      @Override
      public int step(int x, int y) {
         return HudMenu.this.wheelStep(x, y);
      }

      @Override
      public void turn(int x, int y, double amount) {
         HudMenu.this.scroll(x, y, amount);
      }
   });
   static final String MILLI_TAB = "milli:tab";
   static final float MILLI_BAR_LEFT = 260.0F;
   static final float MILLI_BAR_TOP = 84.0F;
   static final float MILLI_BAR_WIDTH = 700.0F;
   static final float MILLI_BAR_DROP = 84.0F;
   private static final char PASTE = 'V';
   private static final char COPY = 'C';
   private static final char SELECT_ALL = 'A';
   private static final char CTRL_A = '\u0001';
   private static final char CTRL_C = '\u0003';
   private static final char CTRL_V = '\u0016';

   void openSearch(String words) {
      this.searchBar.open(words);
   }

   HudMenu(Hud hud, HudInterface host) {
      this.hud = hud;
      this.host = host;
      HudTarget target = new HudTarget(hud);
      this.assembly = new Assembly(target);
      target.onProfileChange(new Runnable() {
         @Override
         public void run() {
            HudMenu.this.assembly.cancel();
         }
      });
      this.milliPanel = new MilliPanel(this, hud, this.assembly);
      this.modsWindow = new VisualsWindow(this, hud, this.assembly, this.milliPanel);
      this.pageObjects.put(HudMenu.Page.COSMETICS, new CosmeticsPage(this));
      this.pageObjects.put(HudMenu.Page.VOICE, new VoicePage(this));
      this.pageObjects.put(HudMenu.Page.WAYPOINTS, new WaypointsPage(this));
      this.pageObjects.put(HudMenu.Page.REWIND, new RewindPage(this));
      this.pageObjects.put(HudMenu.Page.SETTINGS, new SettingsPage(this));
      this.recall();
   }

   private void recall() {
      HudSettings settings = this.hud.settings();
      if (settings != null) {
         Map<String, String> memory = settings.menuMemory();
         if (!memory.isEmpty()) {
            for (Entry<HudMenu.Page, MenuPage> each : this.pageObjects.entrySet()) {
               String value = memory.get("page:" + each.getKey().name());
               if (value != null) {
                  each.getValue().recall(value);
               }
            }

            HudGroup savedGroup = enumOf(HudGroup.class, memory.get("group"));
            if (savedGroup != null) {
               this.group = savedGroup;
            }

            for (HudGroup eachx : HudGroup.values()) {
               String chip = memory.get("chip:" + eachx.name());
               if (chip != null && knownChip(eachx, chip)) {
                  this.chips.put(eachx, chip);
               }

               String list = memory.get("list:" + eachx.name());
               if (list != null) {
                  this.listScrolls.put(eachx, number(list));
               }
            }

            HudMenu.Page savedPage = enumOf(HudMenu.Page.class, memory.get("page"));
            if (savedPage != null && this.pages().contains(savedPage)) {
               this.page = savedPage;
               int offset = number(memory.get("scroll"));
               MenuPage current = this.pageOf(this.page);
               if (current != null) {
                  current.scroll = offset;
               } else {
                  HudModule module = memory.get("module") == null ? null : this.hud.registry().get(memory.get("module"));
                  this.selected = module != null && this.hud.listed(module) ? module.id() : null;
                  this.scroll = offset;
                  if (this.selected != null) {
                     this.drawerFor = this.selected;
                     this.drawerScroll = number(memory.get("drawer"));
                  }
               }
            }
         }
      }
   }

   private static boolean knownChip(HudGroup which, String chip) {
      return "all".equals(chip) || MenuSections.MODES.contains(chip) || MenuSections.order(which).contains(chip);
   }

   void remember() {
      HudSettings settings = this.hud.settings();
      if (settings != null) {
         Map<String, String> memory = new LinkedHashMap<>();
         memory.put("page", this.page.name());
         memory.put("group", this.group.name());
         if (this.selected != null) {
            memory.put("module", this.selected);
         }

         MenuPage current = this.pageOf(this.page);
         memory.put("scroll", String.valueOf(Math.max(0, current != null ? current.scroll : this.scroll)));
         if (this.selected != null && this.selected.equals(this.drawerFor)) {
            memory.put("drawer", String.valueOf(Math.max(0, this.drawerScroll)));
         }

         for (HudGroup each : HudGroup.values()) {
            Integer list = this.page == HudMenu.Page.MODULES && each == this.group ? this.scroll : this.listScrolls.get(each);
            if (list != null && list > 0) {
               memory.put("list:" + each.name(), String.valueOf(list.intValue()));
            }

            String chip = this.chips.get(each);
            if (chip != null && !"all".equals(chip)) {
               memory.put("chip:" + each.name(), chip);
            }
         }

         for (Entry<HudMenu.Page, MenuPage> each : this.pageObjects.entrySet()) {
            String value = each.getValue().memory();
            if (value != null) {
               memory.put("page:" + each.getKey().name(), value);
            }
         }

         settings.menuMemory(memory);
      }
   }

   private static <E extends Enum<E>> E enumOf(Class<E> type, String name) {
      if (name == null) {
         return null;
      } else {
         for (E each : type.getEnumConstants()) {
            if (each.name().equals(name)) {
               return each;
            }
         }

         return null;
      }
   }

   static int number(String text) {
      if (text == null) {
         return 0;
      } else {
         try {
            return Math.max(0, Math.min(1000000, Integer.parseInt(text.trim())));
         } catch (NumberFormatException var2) {
            return 0;
         }
      }
   }

   void open(String moduleId) {
      HudModule module = moduleId == null ? null : this.hud.registry().get(moduleId);
      if (module != null && this.hud.listed(module)) {
         this.page = HudMenu.Page.MODULES;
         this.group = HudGroup.of(module);
         this.selected = module.id();
         this.scroll = 0;
      } else {
         this.selected = null;
      }
   }

   boolean back() {
      this.dragger = null;
      long now = System.currentTimeMillis();
      if (this.modsWindowActive()) {
         if (this.searchBar.close() || this.popup != null) {
            this.popup(null);
            return true;
         } else if (this.plusOffer != null) {
            this.plusOffer = null;
            return true;
         } else if (this.optionText.active()) {
            this.endOptionText();
            return true;
         } else {
            return this.modsWindow.escape(now);
         }
      } else if (this.milliPanel.escape(now)) {
         return true;
      } else if (this.searchBar.close()) {
         return true;
      } else if (this.plusOffer != null) {
         this.plusOffer = null;
         return true;
      } else if (this.popup != null) {
         this.popup(null);
         return true;
      } else if (this.guide.active()) {
         return this.guide.escape();
      } else if (this.optionText.active()) {
         this.endOptionText();
         return true;
      } else {
         this.capturing = null;
         this.capturingOption = null;
         this.dragging = null;
         MenuPage current = this.pageOf(this.page);
         if (current != null && current.back()) {
            return true;
         } else if (this.selected != null) {
            this.selected = null;
            this.scroll = 0;
            return true;
         } else {
            return false;
         }
      }
   }

   void say(String text, long now) {
      this.notice = text;
      this.noticeAt = now;
      this.noticeUntil = now + 2500L;
   }

   void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
      this.hits.clear();
      this.spots.clear();
      this.frameNow = now;
      this.searchBar.frame();
      this.screenWidth = width;
      this.screenHeight = height;
      // FriendsFeed (social) eliminado del fork.

      Theme theme = this.hud.theme();
      MenuLook.paint(theme);
      boolean lite = this.lite();
      this.motion.frame(theme, lite, now);
      if (this.openedAt == 0L) {
         this.openedAt = now;
         UiSounds.open();
      }

      if (!this.pages().contains(this.page)) {
         this.page = HudMenu.Page.MODULES;
      }

      this.track(now);
      this.hoverModule = null;
      this.staggerIndex = 0;
      float intro = this.intro(theme, now);
      Gfx.pushAlpha(intro);
      if (!this.modsWindowActive() || !this.hud.game().inWorld) {
         theme.backdrop(canvas, width, height);
      }

      VisualEffects.menuBackdrop();
      canvas.push();
      this.moveForIntro(canvas, theme, lite, intro, width, height);
      HudSettings looks = this.hud.settings();
      MenuLook look = MenuLook.fit(
         width, height, this.modsWindowActive() || looks != null && MenuLook.modern(looks.theme()), (looks == null ? 100 : looks.menuScale()) / 100.0F
      );
      this.look = look;
      int ww = look.ui(1200.0F);
      int wh = look.ui(780.0F);
      int wx = (width - ww) / 2;
      int wy = (height - wh) / 2;
      this.windowX = wx;
      this.windowY = wy;
      this.windowWidth = ww;
      this.windowHeight = wh;
      this.launchSet(now);
      if (this.guide.setup()) {
         canvas.pop();
         this.guide.render(canvas, width, height, mouseX, mouseY, now);
         this.renderPopup(canvas, theme, mouseX, mouseY, now);
         this.toast(canvas, theme, width, wy + wh - look.ui(28.0F), now);
         Gfx.popAlpha();
      } else if (this.modsWindowActive()) {
         boolean cut = Gfx.cutCorners;
         Gfx.cutCorners = true;

         try {
            this.modsWindow.render(canvas, theme, width, height, mouseX, mouseY, now);
            canvas.pop();
            this.plusModal(canvas, now, mouseX, mouseY);
            this.renderPopup(canvas, theme, mouseX, mouseY, now);
            this.toast(canvas, theme, width, height - look.ui(36.0F), now);
         } finally {
            Gfx.cutCorners = cut;
         }

         Gfx.popAlpha();
      } else {
         MenuPage open = this.pageOf(this.page);
         if (open != null && open.immersive()) {
            Gfx.rect(canvas, 0.0F, 0.0F, width, height, look.modern ? -99807727 : -99676142);
            int margin = look.ui(14.0F);
            open.render(canvas, theme, margin, margin, width - margin * 2, margin, height - margin, mouseX, mouseY, now);
            canvas.pop();
            this.renderPopup(canvas, theme, mouseX, mouseY, now);
            this.toast(canvas, theme, width, height - look.ui(36.0F), now);
            Gfx.popAlpha();
         } else {
            look.window(canvas, wx, wy, ww, wh);
            boolean underSearch = this.searchBar.covers(mouseX, mouseY);
            int pageX = underSearch ? -100000 : mouseX;
            int pageY = underSearch ? -100000 : mouseY;
            this.titleBar(canvas, look, wx + look.u(24.0F), wy + look.u(10.0F), look.u(1152.0F), mouseX, mouseY, now);
            MenuPanel wardrobe = this.page == HudMenu.Page.COSMETICS ? this.host.embeddedWardrobe() : null;
            String wardrobeQuery = wardrobe == null ? null : wardrobe.query();
            if (wardrobeQuery != null) {
               this.wardrobeSearch(
                  canvas, look, wardrobe, wardrobeQuery, wx + look.u(24.0F), wy + look.u(64.0F), look.u(1152.0F), look.u(36.0F), mouseX, mouseY, now
               );
            } else {
               this.searchBar.header(canvas, look, wx + look.u(24.0F), wy + look.u(64.0F), look.u(1152.0F), look.u(36.0F), mouseX, mouseY, now);
            }

            this.tabs(canvas, look, wx + look.u(24.0F), wy + look.u(108.0F), look.u(1152.0F), look.u(58.0F), pageX, pageY, now);
            int cx = wx + look.ui(24.0F);
            int cw = look.ui(1152.0F);
            int bodyTop = wy + look.ui(184.0F);
            int bodyBottom = wy + look.ui(756.0F);
            this.spot("body", cx, bodyTop, cw, bodyBottom - bodyTop);
            this.body(canvas, theme, cx, bodyTop, cw, bodyTop, bodyBottom, pageX, pageY, now);
            this.searchBar.dropdown(canvas, look, mouseX, mouseY, now);
            canvas.pop();
            this.plusModal(canvas, now, mouseX, mouseY);
            this.renderPopup(canvas, theme, mouseX, mouseY, now);
            this.toast(canvas, theme, width, wy + wh - look.ui(28.0F), now);
            this.guide.render(canvas, width, height, mouseX, mouseY, now);
            Gfx.popAlpha();
            if (this.shown != null) {
               this.shown.scroll = this.scroll;
            }
         }
      }
   }

   MenuLook look() {
      return this.look;
   }

   HudMenu.Tab tab() {
      for (HudMenu.Tab each : HudMenu.Tab.values()) {
         if (each.page == this.page && (each.group == null || each.group == this.group)) {
            return each;
         }
      }

      return HudMenu.Tab.VISUALS;
   }

   void openTab(HudMenu.Tab which) {
      MilliView.reactTab();
      if (which != this.tab()) {
         UiSounds.tab();
      }

      if (this.page == HudMenu.Page.MODULES) {
         this.listScrolls.put(this.group, this.scroll);
      }

      if (which.page == HudMenu.Page.SETTINGS && this.page != HudMenu.Page.SETTINGS) {
         ((SettingsPage)this.pageOf(HudMenu.Page.SETTINGS)).general();
      }

      this.page = which.page;
      if (which.group != null) {
         this.group = which.group;
      }

      this.selected = null;
      this.popup = null;
      Integer kept = this.page == HudMenu.Page.MODULES ? this.listScrolls.get(this.group) : null;
      this.scroll = kept == null ? 0 : kept;
   }

   private void titleBar(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
      this.brand(canvas, look, x, y, true);
      this.wallet(canvas, look, x, y, width, mouseX, mouseY, now);
   }

   private void brand(HudCanvas canvas, MenuLook look, float x, float y, boolean titled) {
      float logo = look.u(32.0F);
      Brand.draw(canvas, Brand.status(), x + look.u(2.0F), y + look.u(8.0F), logo);
      float nameX = x + look.u(2.0F) + logo + look.u(12.0F);
      float nameSize = look.u(20.0F);
      float nameW = Type.draw(canvas, "MILLIDA", nameX, y + (look.u(48.0F) - nameSize * 1.2F) / 2.0F, Type.Face.BRAND, nameSize, -1183762);
      Type.draw(canvas, "®", nameX + nameW + look.u(3.0F), y + look.u(14.0F), Type.Face.BRAND, look.u(10.0F), -1460801554);
      if (titled) {
         Type.draw(canvas, Lang.tr("menu.window.title"), nameX + nameW + look.u(25.0F), y + look.u(16.0F), Type.Face.BOLD, look.u(14.0F), -1460801554);
      }
   }

   private void wallet(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
      final HudHooks.Sources sources = HudHooks.sources();
      int rubies = sources == null ? -1 : sources.rubies();
      int shards = sources == null ? -1 : sources.shards();
      float textSize = look.u(14.0F);
      String shardText = shards < 0 ? "0 000" : grouped(shards);
      String rubyText = rubies < 0 ? "0 000" : grouped(rubies);
      float icon = look.u(24.0F);
      float gap = look.u(6.0F);
      float side = look.u(8.0F);
      float padLeft = look.u(look.modern ? 10.0F : 12.0F);
      float padRight = look.u(look.modern ? 4.0F : 5.0F);
      float add = look.u(look.modern ? 28.0F : 30.0F);
      float wh = look.u(look.modern ? 36.0F : 40.0F);
      float shardW = icon + gap + amountWidth(canvas, shardText, textSize) + side;
      float rubyW = side + icon + gap + amountWidth(canvas, rubyText, textSize) + side;
      float walletW = padLeft + shardW + gap + rubyW + gap + add + padRight;
      float wx = x + width - look.u(2.0F) - walletW;
      float wy = y + (look.u(48.0F) - wh) / 2.0F;
      look.well(canvas, wx, wy, walletW, wh);
      this.spot("wallet", wx, wy, walletW, wh);
      float iconY = wy + (wh - icon) / 2.0F;
      float textY = wy + (wh - textSize * 1.2F) / 2.0F;
      float cx = wx + padLeft;
      PxArt.picture(canvas, "shard-48.png", cx, iconY, icon, icon);
      walletAmount(canvas, shards, shardText, cx + icon + gap, iconY, icon, textY, textSize, now);
      if (this.host.canOpenLinks()) {
         this.hits.add(Math.round(cx), Math.round(wy), Math.round(shardW), Math.round(wh), new Runnable() {
            @Override
            public void run() {
               HudMenu.this.host.open("millida://shop/shards");
            }
         });
      }

      cx += shardW + gap;
      Gfx.rect(canvas, cx, iconY, look.u(1.0F), icon, look.modern ? 268435455 : -14013650);
      cx += side;
      PxArt.picture(canvas, "ruby-48.png", cx, iconY, icon, icon);
      walletAmount(canvas, rubies, rubyText, cx + icon + gap, iconY, icon, textY, textSize, now);
      if (rubies < 0 && sources != null) {
         if (now - this.walletAskedAt > 15000L) {
            this.walletAskedAt = now;
            sources.refreshWallet();
         }

         this.hits.add(Math.round(wx), Math.round(wy), Math.round(walletW - add - padRight), Math.round(wh), new Runnable() {
            @Override
            public void run() {
               HudMenu.this.walletAskedAt = System.currentTimeMillis();
               sources.refreshWallet();
            }
         });
      }

      float ax = wx + walletW - padRight - add;
      float ay = wy + (wh - add) / 2.0F;
      boolean over = Hits.over(mouseX, mouseY, Math.round(ax), Math.round(ay), Math.round(add), Math.round(add));
      float lit = this.hover("wallet:add", over, now);
      look.accentSquare(canvas, ax, ay, add, lit);
      this.walletPlus(canvas, look, ax, ay, add);
      if (this.host.canOpenLinks()) {
         this.hits.add(Math.round(ax), Math.round(ay), Math.round(add), Math.round(add), new Runnable() {
            @Override
            public void run() {
               HudMenu.this.host.open("millida://shop");
            }
         });
      }
   }

   private void walletPlus(HudCanvas canvas, MenuLook look, float x, float y, float size) {
      float pixel = 1.0F / Math.max(1, canvas.guiScale());
      float thick = Math.max(pixel, Math.round(look.u(1.75F) / pixel) * pixel);
      float arm = Math.round(look.u(10.5F) / pixel) * pixel;
      if (Math.round((arm - thick) / pixel) % 2 != 0) {
         arm += pixel;
      }

      float px = Math.round((x + (size - arm) / 2.0F) / pixel) * pixel;
      float py = Math.round((y + (size - arm) / 2.0F) / pixel) * pixel;
      float mid = (arm - thick) / 2.0F;
      Gfx.rect(canvas, px, py + mid, arm, thick, MenuLook.ON_ACCENT);
      Gfx.rect(canvas, px + mid, py, thick, mid, MenuLook.ON_ACCENT);
      Gfx.rect(canvas, px + mid, py + mid + thick, thick, mid, MenuLook.ON_ACCENT);
   }

   static String grouped(int value) {
      String digits = Integer.toString(value);
      StringBuilder out = new StringBuilder();

      for (int i = 0; i < digits.length(); i++) {
         if (i > 0 && (digits.length() - i) % 3 == 0) {
            out.append(' ');
         }

         out.append(digits.charAt(i));
      }

      return out.toString();
   }

   private static float thinGap(float size) {
      return size * 0.2F;
   }

   private static float amountWidth(HudCanvas canvas, String text, float size) {
      String[] parts = text.split(String.valueOf(' '), -1);
      float total = thinGap(size) * (parts.length - 1);

      for (String part : parts) {
         total += Type.width(canvas, part, Type.Face.BOLD, size);
      }

      return total;
   }

   private void wardrobeSearch(
      HudCanvas canvas, MenuLook look, MenuPanel wardrobe, String query, float x, float y, float width, float height, int mouseX, int mouseY, long now
   ) {
      look.well(canvas, x, y, width, height);
      boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
      float lit = this.hover("search:wardrobe", over, now);
      float icon = look.u(16.0F);
      float pad = (height - icon) / 2.0F;
      boolean active = wardrobe.typing();
      PxArt.icon(canvas, "search", x + pad, y + pad, icon, true, active ? -1183762 : MenuLook.mix(-1460801554, -1183762, lit));
      float size = look.u(14.0F);
      float ty = y + (height - size * 1.2F) / 2.0F;
      float left = x + pad + icon + look.u(8.0F);
      if (query.isEmpty()) {
         Type.draw(canvas, Lang.tr("menu.cosmetics.search"), left, ty, Type.Face.REGULAR, size, -2131890194);
      } else {
         float w = Type.draw(canvas, query, left, ty, Type.Face.BOLD, size, -1183762);
         if (active && now / 500L % 2L == 0L) {
            Gfx.rect(canvas, left + w + look.u(2.0F), ty, look.u(1.5F), size * 1.2F, -1183762);
         }
      }

      this.hits.add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), new Runnable() {
         @Override
         public void run() {
            wardrobe.focusSearch();
         }
      });
   }

   private static void walletAmount(HudCanvas canvas, int value, String text, float x, float iconY, float icon, float textY, float size, long now) {
      if (value >= 0) {
         amount(canvas, text, x, textY, size);
      } else {
         float phase = (float)(now % 1200L) / 1200.0F;
         int alpha = 34 + Math.round(34.0F * (float)Math.sin(phase * Math.PI));
         Gfx.rect(canvas, x, iconY + icon * 0.3F, size * 2.2F, icon * 0.4F, alpha << 24 | 16777215);
      }
   }

   private static void amount(HudCanvas canvas, String text, float x, float y, float size) {
      for (String part : text.split(String.valueOf(' '), -1)) {
         x += Type.draw(canvas, part, x, y, Type.Face.BOLD, size, -1183762) + thinGap(size);
      }
   }

   private void tabs(HudCanvas canvas, MenuLook look, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
      List<HudMenu.Tab> all = this.tabs();
      float gap = look.u(10.0F);
      float room = width - gap * (all.size() - 1);
      float size = look.modern ? look.u(13.0F) : look.u(15.0F);
      float[] widths = new float[all.size()];
      float natural = 0.0F;

      for (int i = 0; i < all.size(); i++) {
         widths[i] = Type.width(canvas, all.get(i).title(), Type.Face.BOLD, size) + look.u(look.modern ? 26.0F : 22.0F);
         natural += widths[i];
      }

      float extra = (room - natural) / all.size();

      for (int i = 0; i < all.size(); i++) {
         widths[i] = extra >= 0.0F ? widths[i] + extra : room / all.size();
      }

      HudMenu.Tab current = this.tab();
      this.spot("tabs", x, y, width, height);
      float tx = x;

      for (int i = 0; i < all.size(); i++) {
         final HudMenu.Tab tab = all.get(i);
         float each = widths[i];
         boolean over = Hits.over(mouseX, mouseY, Math.round(tx), Math.round(y), Math.round(each), Math.round(height));
         float lit = this.hover("tab:" + tab.name(), over, now);
         look.tab(canvas, tx, y, each, height, tab.colour, tab.title(), 0, tab.icon, tab == current, lit);
         if (tab == current) {
            this.spot("milli:tab", tx, y, each, height);
         }

         this.hits.add(Math.round(tx), Math.round(y), Math.round(each), Math.round(height), new Runnable() {
            @Override
            public void run() {
               HudMenu.this.openTab(tab);
            }
         });
         tx += each + gap;
      }
   }

   List<HudMenu.Tab> tabs() {
      List<HudMenu.Page> shown = this.pages();
      List<HudMenu.Tab> out = new ArrayList<>();

      for (HudMenu.Tab each : HudMenu.Tab.values()) {
         if (shown.contains(each.page)) {
            out.add(each);
         }
      }

      return out;
   }

   private boolean lite() {
      HudSettings settings = this.hud.settings();
      return settings != null && settings.lowQuality();
   }

   private void moveForIntro(HudCanvas canvas, Theme theme, boolean lite, float intro, int width, int height) {
      if (!this.modsWindowActive()) {
         float grow = lite ? 0.0F : theme.introScale();
         canvas.translate(width / 2.0F, height / 2.0F + (lite ? 0.0F : theme.offset((1.0F - intro) * 10.0F)));
         if (grow > 0.0F) {
            canvas.scale(1.0F - grow + grow * intro);
         }

         canvas.translate(-width / 2.0F, -height / 2.0F);
      }
   }

   void beginMilliIntro(HudCanvas canvas, int width, int height, long now) {
      Theme theme = this.hud.theme();
      Gfx.pushAlpha(this.intro(theme, now));
      canvas.push();
      this.moveForIntro(canvas, theme, this.lite(), this.intro(theme, now), width, height);
   }

   void endMilliIntro(HudCanvas canvas) {
      canvas.pop();
      Gfx.popAlpha();
   }

   private float intro(Theme theme, long now) {
      if (this.modsWindowActive()) {
         float open = clamp01((float)(now - this.openedAt) / 100.0F);
         return this.closingAt == 0L ? open : Math.min(open, 1.0F - clamp01((float)(now - this.closingAt) / 100.0F));
      } else {
         boolean lite = this.lite();
         float open = theme.curve(clamp01((float)(now - this.openedAt) / (float)(lite ? 120L : 220L)));
         if (this.closingAt == 0L) {
            return open;
         } else {
            float closing = clamp01((float)(now - this.closingAt) / (float)(lite ? 120L : 160L));
            return Math.min(open, 1.0F - theme.curve(closing));
         }
      }
   }

   boolean startClosing() {
      if (this.closingAt != 0L) {
         return false;
      } else {
         this.closingAt = Math.max(1L, this.frameNow);
         UiSounds.close();
         this.popup(null);
         return true;
      }
   }

   boolean closing() {
      return this.closingAt != 0L;
   }

   boolean closingDone(long now) {
      return this.modsWindowActive()
         ? this.closingAt != 0L && now - this.closingAt >= 100L
         : this.closingAt != 0L && now - this.closingAt >= (this.lite() ? 120L : 160L);
   }

   private HudMenu.View view() {
      return new HudMenu.View(this.page, this.group, this.selected, this.search, this.scroll);
   }

   private static boolean same(String a, String b) {
      return a == null ? b == null : a.equals(b);
   }

   private void track(long now) {
      if (this.shown == null) {
         this.shown = this.view();
         this.listAt = now;
      } else {
         if (this.shown.page == this.page && this.page == HudMenu.Page.MODULES && !same(this.shown.selected, this.selected)) {
            this.shown = this.view();
         } else if (this.shown.page == this.page && same(this.shown.selected, this.selected)) {
            if (this.page == HudMenu.Page.MODULES && this.selected == null && this.shown.group != this.group) {
               this.direction = this.group.ordinal() > this.shown.group.ordinal() ? 1 : -1;
               this.begin(HudMenu.Switch.SECTION, now);
            } else if (!same(this.shown.search, this.search)) {
               this.shown = this.view();
               this.searchedAt = now;
            }
         } else {
            this.direction = this.shown.page != this.page ? (this.page.ordinal() > this.shown.page.ordinal() ? 1 : -1) : (this.selected != null ? 1 : -1);
            this.begin(HudMenu.Switch.PAGE, now);
         }
      }
   }

   private void begin(HudMenu.Switch kind, long now) {
      this.ghost = this.shown;
      this.switching = kind;
      this.switchedAt = now;
      this.listAt = now;
      this.shown = this.view();
   }

   private float switchProgress(long now) {
      return clamp01((float)(now - this.switchedAt) / (float)(this.lite() ? 120L : 180L));
   }

   private void body(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
      float t = this.switchProgress(now);
      if (this.ghost != null && this.switching == HudMenu.Switch.PAGE && !(t >= 1.0F)) {
         float shift = this.lite() ? 0.0F : 8.0F;
         float out = theme.curve(Math.min(1.0F, t * 1.6F));
         float in = theme.curve(t);
         if (out < 1.0F) {
            Gfx.pushAlpha(1.0F - out);
            canvas.push();
            canvas.translate(theme.offset(-this.direction * shift * out), 0.0F);
            this.ghostPage(canvas, theme, x, headerY, width, top, bottom, now);
            canvas.pop();
            Gfx.popAlpha();
         }

         Gfx.pushAlpha(in);
         canvas.push();
         canvas.translate(theme.offset(this.direction * shift * (1.0F - in)), 0.0F);
         this.renderPage(this.page, canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
         canvas.pop();
         Gfx.popAlpha();
      } else {
         if (this.switching == HudMenu.Switch.PAGE) {
            this.ghost = null;
            this.switching = null;
         }

         this.renderPage(this.page, canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
      }
   }

   private void renderPage(
      HudMenu.Page which, HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now
   ) {
      if (which == HudMenu.Page.MODULES) {
         if (!this.ghosting) {
            this.scroll = this.modulesScroller.frame(this.scroll, now, false);
         }

         this.modulesPage(canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
         if (!this.ghosting) {
            this.modulesScroller.drew(this.scroll, this.scrollMax);
         }
      } else {
         MenuPage current = this.pageOf(which);
         if (current != null) {
            Scroller scroller = this.ghosting ? null : this.scroller(current);
            if (scroller != null) {
               current.scroll = scroller.frame(current.scroll, now, false);
               current.framePanes(now);
            }

            current.render(canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
            if (scroller != null) {
               scroller.drew(current.scroll, current.scrollMax);
            }
         }
      }
   }

   private Scroller scroller(MenuPage which) {
      Scroller scroller = this.scrollers.get(which);
      if (scroller == null) {
         scroller = new Scroller();
         this.scrollers.put(which, scroller);
      }

      return scroller;
   }

   private void ghostPage(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, long now) {
      if (this.ghost.page != HudMenu.Page.COSMETICS || this.host.embeddedWardrobe() == null) {
         HudMenu.Page livePage = this.page;
         HudGroup liveGroup = this.group;
         String liveSelected = this.selected;
         String liveSearch = this.search;
         int liveScroll = this.scroll;
         int liveMax = this.scrollMax;
         this.page = this.ghost.page;
         this.group = this.ghost.group;
         this.selected = this.ghost.selected;
         this.search = this.ghost.search;
         this.scroll = this.ghost.scroll;
         int mark = this.hits.size();
         int items = this.staggerIndex;
         this.ghosting = true;

         try {
            this.renderPage(this.ghost.page, canvas, theme, x, headerY, width, top, bottom, -100000, -100000, now);
         } finally {
            this.ghosting = false;
            this.staggerIndex = items;
            this.hits.truncate(mark);
            this.page = livePage;
            this.group = liveGroup;
            this.selected = liveSelected;
            this.search = liveSearch;
            this.scroll = liveScroll;
            this.scrollMax = liveMax;
            this.hoverModule = null;
         }
      }
   }

   void staggerIn(HudCanvas canvas, Theme theme, long now) {
      float shown = 1.0F;
      if (!this.ghosting && !this.lite()) {
         int index = Math.min(this.staggerIndex, 8);
         float t = (float)(now - this.listAt - index * 12L) / 160.0F;
         shown = theme.curve(clamp01(t));
      }

      this.staggerIndex++;
      Gfx.pushAlpha(shown);
      canvas.push();
      canvas.translate(0.0F, theme.offset((1.0F - shown) * 4.0F));
   }

   void staggerOut(HudCanvas canvas) {
      canvas.pop();
      Gfx.popAlpha();
   }

   float press(Theme theme, int x, int y, int width, int height, long now) {
      if (this.pressAt != 0L && !this.ghosting && !this.lite()) {
         long t = now - this.pressAt;
         if (t >= 0L && t < 200L && Hits.over(this.pressX, this.pressY, x, y, width, height)) {
            return t < 100L ? 1.0F : 1.0F - theme.curve((float)(t - 100L) / 100.0F);
         } else {
            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   void pressIn(HudCanvas canvas, Theme theme, int x, int y, int width, int height, long now) {
      canvas.push();
      float amount = this.press(theme, x, y, width, height, now);
      if (amount > 0.0F) {
         theme.pressed(canvas, x, y, width, height, amount);
      }
   }

   float hover(String key, boolean hover, long now) {
      return this.motion.to(key, hover ? 1.0F : 0.0F, now, 120L);
   }

   static int mix(int from, int to, float t) {
      float k = clamp01(t);
      int a = Math.round((from >>> 24 & 0xFF) * (1.0F - k) + (to >>> 24 & 0xFF) * k);
      int r = Math.round((from >> 16 & 0xFF) * (1.0F - k) + (to >> 16 & 0xFF) * k);
      int g = Math.round((from >> 8 & 0xFF) * (1.0F - k) + (to >> 8 & 0xFF) * k);
      int b = Math.round((from & 0xFF) * (1.0F - k) + (to & 0xFF) * k);
      return a << 24 | r << 16 | g << 8 | b;
   }

   private void toast(HudCanvas canvas, Theme theme, int width, int y, long now) {
      if (this.notice != null && now < this.noticeUntil) {
         float in = theme.curve(clamp01((float)(now - this.noticeAt) / 200.0F));
         float out = theme.curve(clamp01((float)(this.noticeUntil - now) / 200.0F));
         float shown = this.lite() ? 1.0F : Math.min(in, out);
         float size = this.look.u(15.0F);
         float w = Type.width(canvas, this.notice, Type.Face.BOLD, size) + this.look.u(36.0F);
         float h = this.look.u(44.0F);
         float nx = (width - w) / 2.0F;
         float ny = y - h;
         Gfx.pushAlpha(shown);
         canvas.push();
         canvas.translate(0.0F, theme.offset((1.0F - shown) * this.look.u(20.0F)));
         this.look.toast(canvas, nx, ny, w, h);
         Type.draw(canvas, this.notice, nx + this.look.u(18.0F), ny + (h - size * 1.2F) / 2.0F - this.look.u(1.0F), Type.Face.BOLD, size, -1183762);
         canvas.pop();
         Gfx.popAlpha();
      }
   }

   private void dock(HudCanvas canvas, Theme theme, int centreX, int y, int mouseX, int mouseY, long now) {
      List<HudMenu.Page> pages = this.pages();
      int width = pages.size() * 28 + (pages.size() - 1) * 8 + 12;
      int x = centreX - width / 2;
      theme.dock(canvas, x, y, width, 40);
      float glide = this.motion.to("dock", Math.max(0, pages.indexOf(this.page)), now, 180L);
      float indicatorX = theme.offset(x + 6 + glide * 36.0F);
      this.pressIn(canvas, theme, Math.round(indicatorX), y + 6, 28, 28, now);
      theme.dockIndicator(canvas, indicatorX, y + 6, 28);
      canvas.pop();
      int bx = x + 6;

      for (final HudMenu.Page each : pages) {
         boolean over = Hits.over(mouseX, mouseY, bx, y + 6, 28, 28);
         float lit = this.hover("dock:" + each.name(), over, now);
         this.pressIn(canvas, theme, bx, y + 6, 28, 28, now);
         theme.dockSlot(canvas, bx, y + 6, 28, each.icon, each == this.page, false);
         if (lit > 0.01F) {
            Gfx.pushAlpha(lit);
            theme.dockSlot(canvas, bx, y + 6, 28, each.icon, each == this.page, true);
            Gfx.popAlpha();
         }

         canvas.pop();
         this.hits.add(bx, y + 6, 28, 28, new Runnable() {
            @Override
            public void run() {
               MenuPage leaving = HudMenu.this.pageOf(HudMenu.this.page);
               if (leaving != null && HudMenu.this.page != each) {
                  leaving.left();
               }

               if (HudMenu.this.page != each) {
                  UiSounds.tab();
               }

               HudMenu.this.page = each;
               HudMenu.this.popup(null);
               MenuPage entered = HudMenu.this.pageOf(each);
               if (entered != null) {
                  entered.entered();
               }

               HudMenu.this.selected = null;
               HudMenu.this.capturing = null;
               HudMenu.this.capturingOption = null;
               HudMenu.this.scroll = 0;
            }
         });
         if (lit > 0.01F) {
            float w = theme.labelWidth(canvas, each.title(), 7.5F, false) + 12.0F;
            int tx = Math.round(bx + 14.0F - w / 2.0F);
            Gfx.pushAlpha(lit);
            canvas.push();
            canvas.translate(0.0F, theme.offset((1.0F - lit) * 3.0F));
            theme.chip(canvas, tx, y - 15 - 5, Math.round(w), 15, each.title(), false);
            canvas.pop();
            Gfx.popAlpha();
         }

         bx += 36;
      }
   }

   List<HudMenu.Page> pages() {
      List<HudMenu.Page> out = new ArrayList<>();
      HudModule waypoints = this.hud.registry().get("waypoints");

      for (HudMenu.Page each : HudMenu.Page.values()) {
         if (each != HudMenu.Page.WAYPOINTS || waypoints == null || !this.hud.hidden(waypoints)) {
            out.add(each);
         }
      }

      return out;
   }

   int sections(HudCanvas canvas, Theme theme, int x, int y, String[] labels, int current, int mouseX, int mouseY, HudMenu.SectionPick pick) {
      if (labels.length == 1) {
         theme.label(canvas, labels[0], x, y + 3.3999996F, 11.0F, true, theme.textColor());
         return x + Math.round(theme.labelWidth(canvas, labels[0], 11.0F, true));
      } else {
         float[] widths = new float[labels.length];
         float total = 4.0F;

         for (int i = 0; i < labels.length; i++) {
            widths[i] = theme.labelWidth(canvas, labels[i], 9.0F, false) + 24.0F;
            total += widths[i];
         }

         int height = 20;
         theme.segmentTrack(canvas, x, y, Math.round(total), height);
         float targetX = 2.0F;

         for (int i = 0; i < current && i < labels.length; i++) {
            targetX += widths[i];
         }

         String key = "seg:" + this.page.name() + ":" + (this.selected == null ? "" : "s") + labels.length;
         long now = this.frameNow;
         float thumbX = this.motion.to(key + ":x", targetX, now, 180L);
         float thumbW = this.motion.to(key + ":w", widths[Math.max(0, Math.min(current, labels.length - 1))], now, 180L);
         theme.segmentThumb(canvas, x + theme.offset(thumbX), y + 2, theme.offset(thumbW), height - 4);
         float cursor = x + 2.0F;

         for (int i = 0; i < labels.length; i++) {
            boolean over = Hits.over(mouseX, mouseY, Math.round(cursor), y, Math.round(widths[i]), height);
            float w = theme.labelWidth(canvas, labels[i], 9.0F, false);
            float under = clamp01(1.0F - Math.abs(thumbX - (cursor - x)) / Math.max(1.0F, widths[i]));
            float lit = this.hover(key + ":h" + i, over, now);
            int rest = mix(theme.mutedColor(), theme.textColor(), lit);
            int color = mix(rest, theme.onAccentColor(), under);
            theme.label(canvas, labels[i], cursor + (widths[i] - w) / 2.0F, y + (height - 10.8F) / 2.0F, 9.0F, false, color);
            final int capSeg = i;
            this.hits.add(Math.round(cursor), y, Math.round(widths[i]), height, new Runnable() {
               @Override
               public void run() {
                  pick.pick(capSeg);
               }
            });
            cursor += widths[i];
         }

         return Math.round(x + total);
      }
   }

   void tooltip(HudCanvas canvas, Theme theme, int mouseX, int mouseY, long now) {
      if (this.hoverModule != this.tooltipModule) {
         this.tooltipModule = this.hoverModule;
         this.tooltipSince = now;
      }

      boolean wanted = this.tooltipModule != null && this.popup == null && this.closingAt == 0L && now - this.tooltipSince >= 700L;
      if (wanted) {
         this.tipModule = this.tooltipModule;
         this.tipX = mouseX;
         this.tipY = mouseY;
      }

      float fade = this.motion.to("tip", wanted ? 1.0F : 0.0F, now, 120L);
      if (this.tipModule != null && !(fade <= 0.01F)) {
         HudModule module = this.tipModule;
         String description = ModuleText.description(module);
         boolean settings = !module.allOptions().isEmpty();
         String hint = settings ? Lang.tr("menu.tip.settings") : Lang.tr("menu.tip.enable");
         float width = Math.max(
               theme.labelWidth(canvas, ModuleText.name(module), 9.0F, true),
               Math.max(theme.labelWidth(canvas, description, 7.5F, false), theme.labelWidth(canvas, hint, 7.5F, false) + 14.0F)
            )
            + 16.0F;
         int[] previewSize = this.hud.previewSize(canvas, module, now);
         if (previewSize != null) {
            width = Math.max(width, Math.min(240.0F, previewSize[0] * 1.0F) + 16.0F);
         }

         width = Math.min(width, 256.0F);
         List<String> lines = (List<String>)(description.isEmpty() ? new ArrayList<>() : wrap(canvas, theme, description, width - 16.0F, 7.5F));
         float previewScale = previewSize == null ? 0.0F : Math.min(1.0F, Math.min((width - 16.0F) / previewSize[0], 72.0F / previewSize[1]));
         float previewHeight = previewSize == null ? 0.0F : previewSize[1] * previewScale + 8.0F;
         float height = 24.8F + lines.size() * 10.5F + 16.0F + previewHeight;
         float x = Math.min(this.tipX + 10.0F, this.screenWidth - width - 4.0F);
         float y = Math.min(this.tipY + 12.0F, this.screenHeight - height - 4.0F);
         Gfx.pushAlpha(fade);
         canvas.push();
         canvas.translate(0.0F, theme.offset((1.0F - fade) * 4.0F));
         theme.dock(canvas, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
         float ty = y + 7.0F;
         theme.label(canvas, ModuleText.name(module), x + 8.0F, ty, 9.0F, true, theme.textColor());
         ty += 15.8F;

         for (String line : lines) {
            theme.label(canvas, line, x + 8.0F, ty, 7.5F, false, theme.mutedColor());
            ty += 10.5F;
         }

         if (previewSize != null) {
            float shownWidth = previewSize[0] * previewScale;
            this.hud.drawPreview(canvas, module, previewSize, Math.round(x + (width - shownWidth) / 2.0F), Math.round(ty + 3.0F), previewScale, now);
            ty += previewHeight;
         }

         theme.icon(canvas, settings ? '\ue28e' : '\ue124', x + 8.0F, ty + 1.0F, 9.0F, theme.accentColor());
         theme.label(canvas, hint, x + 21.0F, ty + 1.0F, 7.5F, false, theme.textColor());
         canvas.pop();
         Gfx.popAlpha();
      } else {
         if (!wanted) {
            this.tipModule = null;
         }
      }
   }

   private void modulesPage(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
      this.keepTouched();
      HudModule module = this.selected == null ? null : this.hud.registry().get(this.selected);
      boolean drawer = module != null && this.hud.listed(module);
      if (!drawer && this.selected != null) {
         this.selected = null;
      }

      boolean panel = this.milliPanelShown();
      this.gridColumns = panel ? 2 : 3;
      if (panel) {
         this.milliPanel.frame(now);
         int panelW = this.look.ui(340.0F);
         this.milliPanel.render(canvas, this.look, x, top, panelW, bottom - top, drawer ? -100000 : mouseX, drawer ? -100000 : mouseY, now);
         int shift = panelW + this.look.ui(16.0F);
         x += shift;
         width -= shift;
      } else if (this.assembly.showing() && this.assembly.source() != Assembly.Source.FIRST_RUN) {
         this.assembly.frame(now);
      }

      top += this.moduleHeader(canvas, theme, this.group, x, top, width, drawer ? -100000 : mouseX, drawer ? -100000 : mouseY, now);
      List<HudModule> modules = this.shown(this.group);
      List<Object> layout = this.layout(this.group, modules);
      if (panel && this.assembly.showing()) {
         layout = new ArrayList<>();

         for (String id : this.assembly.modules()) {
            HudModule touched = this.hud.registry().get(id);
            if (touched != null) {
               layout.add(touched);
            }
         }
      }

      int content = this.layoutHeight(layout);
      this.scrollMax = Math.max(0, content - (bottom - top));
      this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
      float t = this.switchProgress(now);
      boolean sliding = this.switching == HudMenu.Switch.SECTION && this.ghost != null && t < 1.0F && !this.ghosting;
      if (this.switching == HudMenu.Switch.SECTION && t >= 1.0F) {
         this.switching = null;
         this.ghost = null;
      }

      float shift = this.lite() ? 0.0F : 8.0F;
      if (sliding) {
         float out = theme.curve(Math.min(1.0F, t * 1.6F));
         if (out < 1.0F) {
            List<Object> before = this.layout(this.ghost.group, this.shown(this.ghost.group));
            int mark = this.hits.size();
            int items = this.staggerIndex;
            this.ghosting = true;
            Gfx.pushAlpha(1.0F - out);
            canvas.push();
            canvas.translate(theme.offset(-this.direction * shift * out), 0.0F);

            try {
               this.grid(canvas, theme, before, x, width, top, bottom, this.ghost.scroll, -100000, -100000, now);
            } finally {
               canvas.pop();
               Gfx.popAlpha();
               this.ghosting = false;
               this.staggerIndex = items;
               this.hits.truncate(mark);
               this.hoverModule = null;
            }
         }
      }

      float in = sliding ? theme.curve(t) : 1.0F;
      float dim = this.motion.to("drawer", drawer ? 1.0F : 0.0F, now, 200L);
      Gfx.pushAlpha(in * (1.0F - 0.6F * dim));
      canvas.push();
      canvas.translate(theme.offset(this.direction * shift * (1.0F - in)), 0.0F);
      int mark = this.hits.size();
      if (layout.isEmpty()) {
         this.empty(canvas, theme, x, top, width, bottom, Lang.tr("menu.modules.empty"), Lang.tr("menu.modules.empty_hint"));
      } else {
         this.grid(canvas, theme, layout, x, width, top, bottom, this.scroll, drawer ? -100000 : mouseX, drawer ? -100000 : mouseY, now);
      }

      canvas.pop();
      Gfx.popAlpha();
      if (drawer) {
         this.hits.truncate(mark);
         this.hoverModule = null;
      }

      if (!layout.isEmpty() && !drawer) {
         this.scrollbar(canvas, theme, x + width + this.look.ui(9.0F), top, bottom - top, content);
      }

      if (dim > 0.01F && module != null) {
         this.drawer(canvas, theme, module, dim, mouseX, mouseY, now);
      }
   }

   String chip(HudGroup which) {
      String picked = this.chips.get(which);
      return picked == null ? "all" : picked;
   }

   void chip(HudGroup which, String value) {
      if (!value.equals(this.chip(which))) {
         this.chips.put(which, value);
         this.scroll = 0;
         this.listAt = this.frameNow;
         UiSounds.tab();
      }
   }

   List<HudModule> shown(HudGroup which) {
      List<HudModule> all = this.filtered(which, "");
      String picked = this.chip(which);
      if ("all".equals(picked)) {
         return all;
      } else {
         List<HudModule> out = new ArrayList<>();

         for (HudModule each : all) {
            if (MenuSections.mode(picked) ? MenuSections.in(picked, each) : picked.equals(MenuSections.of(each))) {
               out.add(each);
            }
         }

         return out;
      }
   }

   List<Object> layout(HudGroup which, List<HudModule> modules) {
      List<Object> out = new ArrayList<>();
      boolean speed = which == HudGroup.OPTIMIZATION;
      String picked = this.chip(which);
      if (!"all".equals(picked)) {
         out.addAll(modules);
         if (speed && !MenuSections.mode(picked)) {
            out.addAll(SpeedOptions.in(this.hud, picked));
         }

         return out;
      } else {
         for (String section : MenuSections.order(which)) {
            boolean first = true;

            for (HudModule each : modules) {
               if (section.equals(MenuSections.of(each))) {
                  if (first) {
                     out.add(section);
                     first = false;
                  }

                  out.add(each);
               }
            }

            if (speed) {
               for (SpeedOptions.Item item : SpeedOptions.in(this.hud, section)) {
                  if (first) {
                     out.add(section);
                     first = false;
                  }

                  out.add(item);
               }
            }
         }

         boolean rest = true;

         for (HudModule eachx : modules) {
            if (!MenuSections.order(which).contains(MenuSections.of(eachx))) {
               if (rest) {
                  out.add(MenuSections.of(eachx));
                  rest = false;
               }

               out.add(eachx);
            }
         }

         return out;
      }
   }

   private int moduleHeader(HudCanvas canvas, Theme theme, HudGroup which, int x, int top, int width, int mouseX, int mouseY, long now) {
      float y = top + this.look.u(4.0F);
      if (which == HudGroup.OPTIMIZATION) {
         y = this.speedHeader(canvas, x, y, width, mouseX, mouseY, now);
      }

      List<String> keys = new ArrayList<>();
      keys.add("all");
      List<HudModule> all = this.filtered(which, "");

      for (String section : MenuSections.order(which)) {
         for (HudModule each : all) {
            if (section.equals(MenuSections.of(each))) {
               keys.add(section);
               break;
            }
         }

         if (which == HudGroup.OPTIMIZATION && !keys.contains(section) && !SpeedOptions.in(this.hud, section).isEmpty()) {
            keys.add(section);
         }
      }

      int sections = keys.size();
      if (which != HudGroup.OPTIMIZATION) {
         for (String mode : MenuSections.MODES) {
            for (HudModule eachx : all) {
               if (MenuSections.in(mode, eachx)) {
                  keys.add(mode);
                  break;
               }
            }
         }
      }

      float h = this.look.u(32.0F);
      float size = this.look.u(12.0F);
      float icon = this.look.u(18.0F);
      float gap = this.look.u(6.0F);
      float[] xs = new float[keys.size()];
      float[] ws = new float[keys.size()];
      float cx = x;
      String picked = this.chip(which);
      int pickedAt = 0;
      float full = 0.0F;

      for (int i = 0; i < keys.size(); i++) {
         String key = keys.get(i);
         String label = "all".equals(key) ? Lang.tr("menu.section.all") : MenuSections.title(key);
         full += this.look.u(10.0F)
            + icon
            + this.look.u(6.0F)
            + Type.width(canvas, label, Type.Face.BOLD, size)
            + this.look.u(8.0F)
            + Type.width(canvas, String.valueOf(this.countFor(which, key, all)), Type.Face.REGULAR, this.look.u(10.5F))
            + this.look.u(12.0F)
            + gap;
      }

      boolean counts = full + this.look.u(10.0F) <= width;

      for (int i = 0; i < keys.size(); i++) {
         String key = keys.get(i);
         if (i == sections && sections < keys.size()) {
            cx += this.look.u(10.0F);
         }

         String label = "all".equals(key) ? Lang.tr("menu.section.all") : MenuSections.title(key);
         int count = this.countFor(which, key, all);
         float w = this.look.u(10.0F)
            + icon
            + this.look.u(6.0F)
            + Type.width(canvas, label, Type.Face.BOLD, size)
            + this.look.u(4.0F)
            + (
               counts
                  ? this.look.u(4.0F) + Type.width(canvas, String.valueOf(count), Type.Face.REGULAR, this.look.u(10.5F)) + this.look.u(12.0F)
                  : this.look.u(8.0F)
            );
         xs[i] = cx;
         ws[i] = w;
         if (key.equals(picked)) {
            pickedAt = i;
         }

         cx += w + gap;
      }

      if (sections < keys.size()) {
         float divider = xs[sections] - this.look.u(8.0F);
         Gfx.rect(
            canvas,
            divider,
            y + this.look.u(6.0F),
            Math.max(this.look.u(1.0F), 1.0F / Math.max(1, canvas.guiScale())),
            h - this.look.u(12.0F),
            this.look.modern ? 620756991 : -12960704
         );
      }

      int colour = this.tab().colour;
      float hx = this.motion.to("chipx:" + which.name(), xs[pickedAt], now);
      float hw = this.motion.to("chipw:" + which.name(), ws[pickedAt], now);

      for (int i = 0; i < keys.size(); i++) {
         boolean over = Hits.over(mouseX, mouseY, Math.round(xs[i]), Math.round(y), Math.round(ws[i]), Math.round(h));
         float lit = this.hover("chip:" + which.name() + ":" + keys.get(i), over, now);
         if (this.look.modern) {
            Gfx.roundRect(canvas, xs[i], y, ws[i], h, h / 2.0F, MenuLook.mix(-14474201, -13947856, lit));
         } else {
            Px.bevel(
               canvas,
               xs[i],
               y,
               ws[i],
               h,
               this.look.u(3.0F),
               MenuLook.mix(-14013392, -13355461, lit),
               536870911,
               this.look.u(2.0F),
               1711276032,
               this.look.u(3.0F)
            );
         }
      }

      if (this.look.modern) {
         Gfx.roundRect(canvas, hx, y, hw, h, h / 2.0F, MenuLook.ACCENT);
      } else {
         Px.bevel(canvas, hx, y, hw, h, this.look.u(3.0F), colour, 1090519039, this.look.u(2.0F), 1493172224, this.look.u(3.0F));
      }

      for (int ix = 0; ix < keys.size(); ix++) {
         final String keyx = keys.get(ix);
         float on = clamp01(1.0F - Math.abs(hx - xs[ix]) / Math.max(1.0F, ws[ix]));
         int ink = MenuLook.mix(-1183762, this.look.modern ? MenuLook.ON_ACCENT : -1, on);
         String label = "all".equals(keyx) ? Lang.tr("menu.section.all") : MenuSections.title(keyx);
         float lift = this.look.modern ? 0.0F : this.look.u(1.0F);
         PxArt.styled(canvas, MenuSections.icon(keyx), xs[ix] + this.look.u(10.0F), y + (h - icon) / 2.0F - lift, icon);
         float tx = xs[ix] + this.look.u(10.0F) + icon + this.look.u(6.0F);
         float ty = y + h / 2.0F - Type.figureMiddle(canvas, Type.Face.BOLD, size) - lift;
         Type.draw(canvas, label, tx, ty, Type.Face.BOLD, size, ink);
         String count = counts ? String.valueOf(this.countFor(which, keyx, all)) : "";
         Type.draw(
            canvas,
            count,
            tx + Type.width(canvas, label, Type.Face.BOLD, size) + this.look.u(8.0F),
            y + h / 2.0F - Type.figureMiddle(canvas, Type.Face.REGULAR, this.look.u(10.5F)) - lift,
            Type.Face.REGULAR,
            this.look.u(10.5F),
            MenuLook.mix(-2131890194, this.look.modern ? -1727651826 : -855638017, on)
         );
         this.hits.add(Math.round(xs[ix]), Math.round(y), Math.round(ws[ix]), Math.round(h), new Runnable() {
            @Override
            public void run() {
               HudMenu.this.chip(which, keyx);
            }
         });
      }

      y += h + this.look.u(4.0F);
      if (MenuSections.mode(picked)) {
         y = this.modeBanner(canvas, which, picked, x, y, width, mouseX, mouseY, now);
      }

      return Math.round(y - top);
   }

   void holdSlider(HudMenu.Slider slider) {
      this.dragging = slider;
   }

   int lastMouseX() {
      return this.lastMouseX;
   }

   boolean holding(HudMenu.Slider slider) {
      return this.dragging == slider || slider.key != null && this.dragging != null && slider.key.equals(this.dragging.key);
   }

   void captureKey(String moduleId, String option) {
      this.capturing = moduleId;
      this.capturingOption = option;
   }

   boolean capturingKey(String moduleId, String option) {
      return moduleId.equals(this.capturing) && (option == null ? this.capturingOption == null : option.equals(this.capturingOption));
   }

   float pills(
      HudCanvas canvas, String key, float x, float y, String[] labels, String[] icons, int current, int mouseX, int mouseY, long now, HudMenu.Pick pick
   ) {
      float h = this.look.u(36.0F);
      float size = this.look.u(13.0F);
      float icon = this.look.u(20.0F);
      float gap = this.look.u(16.0F);
      float[] xs = new float[labels.length];
      float[] ws = new float[labels.length];
      float cx = x;

      for (int i = 0; i < labels.length; i++) {
         boolean pictured = icons != null && icons[i] != null;
         float w = this.look.u(14.0F) + (pictured ? icon + this.look.u(8.0F) : 0.0F) + Type.width(canvas, labels[i], Type.Face.BOLD, size) + this.look.u(16.0F);
         xs[i] = cx;
         ws[i] = w;
         cx += w + gap;
      }

      int at = Math.max(0, Math.min(labels.length - 1, current));
      float hx = this.motion.to("pills:x:" + key, xs[at], now);
      float hw = this.motion.to("pills:w:" + key, ws[at], now);

      for (int i = 0; i < labels.length; i++) {
         boolean over = Hits.over(mouseX, mouseY, Math.round(xs[i]), Math.round(y), Math.round(ws[i]), Math.round(h));
         float lit = this.hover("pills:" + key + ":" + i, over, now);
         if (this.look.modern) {
            Gfx.roundRect(canvas, xs[i], y, ws[i], h, h / 2.0F, MenuLook.mix(-14474201, -13947856, lit));
         } else {
            Px.bevel(
               canvas,
               xs[i],
               y,
               ws[i],
               h,
               this.look.u(3.0F),
               MenuLook.mix(-14013392, -13355461, lit),
               536870911,
               this.look.u(2.0F),
               1711276032,
               this.look.u(3.0F)
            );
         }
      }

      if (this.look.modern) {
         Gfx.roundRect(canvas, hx, y, hw, h, h / 2.0F, MenuLook.ACCENT);
      } else {
         Px.bevel(canvas, hx, y, hw, h, this.look.u(3.0F), MenuLook.ACCENT, MenuLook.ACCENT_HI, this.look.u(2.0F), MenuLook.ACCENT_LO, this.look.u(3.0F));
      }

      for (int ix = 0; ix < labels.length; ix++) {
         float on = clamp01(1.0F - Math.abs(hx - xs[ix]) / Math.max(1.0F, ws[ix]));
         int ink = MenuLook.mix(-1183762, MenuLook.ON_ACCENT, on);
         float lift = this.look.modern ? 0.0F : this.look.u(1.0F);
         float tx = xs[ix] + this.look.u(14.0F);
         if (icons != null && icons[ix] != null) {
            PxArt.icon(canvas, icons[ix], tx - this.look.u(2.0F), y + (h - icon) / 2.0F - lift, icon, false, -1);
            tx += icon + this.look.u(6.0F);
         }

         Type.draw(canvas, labels[ix], tx, y + h / 2.0F - Type.figureMiddle(canvas, Type.Face.BOLD, size) - lift, Type.Face.BOLD, size, ink);
     final int capix1 = ix;
         this.hits.add(Math.round(xs[ix]), Math.round(y), Math.round(ws[ix]), Math.round(h), new Runnable() {
            @Override
            public void run() {
               pick.pick(capix1);
            }
         });
      }

      return cx - x;
   }

   private int countFor(HudGroup which, String key, List<HudModule> all) {
      int options = which == HudGroup.OPTIMIZATION && !MenuSections.mode(key) ? SpeedOptions.in(this.hud, "all".equals(key) ? null : key).size() : 0;
      if ("all".equals(key)) {
         return all.size() + options;
      } else {
         int count = options;

         for (HudModule each : all) {
            if (MenuSections.mode(key) ? MenuSections.in(key, each) : key.equals(MenuSections.of(each))) {
               count++;
            }
         }

         return count;
      }
   }

   static int modeColour(String mode) {
      return "mode:anarchy".equals(mode) ? -38050 : ("mode:bedwars".equals(mode) ? -11563521 : -11170);
   }

   private float modeBanner(HudCanvas canvas, HudGroup which, String mode, int x, float y, int width, int mouseX, int mouseY, long now) {
      float h = this.look.u(56.0F);
      float w = width - this.look.u(16.0F);
      int colour = modeColour(mode);
      if (this.look.modern) {
         Gfx.roundRect(canvas, x, y, w, h, this.look.u(12.0F), MenuLook.mix(-15263718, colour, 0.12F));
         Gfx.outline(
            canvas, x, y, w, h, this.look.u(12.0F), Math.max(this.look.u(1.0F), 1.0F / Math.max(1, canvas.guiScale())), MenuLook.mix(352321535, colour, 0.5F)
         );
      } else {
         Px.bevel(
            canvas,
            x,
            y,
            w,
            h,
            this.look.u(4.0F),
            Px.blend(-14803168, colour & 16777215 | 637534208),
            452984831,
            this.look.u(2.0F),
            1711276032,
            this.look.u(4.0F)
         );
      }

      float icon = this.look.u(26.0F);
      PxArt.styled(canvas, MenuSections.icon(mode), x + this.look.u(16.0F), y + (h - icon) / 2.0F, icon);
      float tx = x + this.look.u(16.0F) + icon + this.look.u(14.0F);
      Type.draw(canvas, Lang.tr("menu.section.set_title", MenuSections.title(mode)), tx, y + this.look.u(10.0F), Type.Face.BOLD, this.look.u(14.0F), -1183762);
      Type.draw(
         canvas,
         fitBold(canvas, Lang.tr("menu.section.set_hint"), w - (tx - x) - this.look.u(220.0F), this.look.u(11.5F)),
         tx,
         y + this.look.u(31.0F),
         Type.Face.REGULAR,
         this.look.u(11.5F),
         -1460801554
      );
      final List<HudModule> set = new ArrayList<>();
      int on = 0;

      for (HudModule each : this.filtered(which, "")) {
         if (MenuSections.in(mode, each) && this.hud.available(each) && !this.hud.locked(each) && !this.hud.blockedByServer(each)) {
            set.add(each);
            if (this.hud.state(each.id()).enabled()) {
               on++;
            }
         }
      }

      boolean full = on >= set.size();
      String label = full ? Lang.tr("menu.section.set_done") : Lang.tr("menu.section.set_go", set.size() - on);
      float bw = Type.width(canvas, label, Type.Face.BOLD, this.look.u(12.5F)) + this.look.u(36.0F);
      float bh = this.look.u(34.0F);
      float bx = x + w - bw - this.look.u(12.0F);
      float by = y + (h - bh) / 2.0F;
      boolean over = !full && Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
      this.look
         .button(
            canvas, bx, by, bw, bh, label, full ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, this.hover("mode:go:" + mode, over, now), false, this.look.u(12.5F)
         );
      if (!full) {
         this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable() {
            @Override
            public void run() {
               for (HudModule eachx : set) {
                  HudMenu.this.hud.state(eachx.id()).enabled(true);
               }

               HudMenu.this.hud.save();
               UiSounds.toggle(true);
               HudMenu.this.say(Lang.tr("menu.section.set_on", MenuSections.title(mode)), System.currentTimeMillis());
            }
         });
      }

      return y + h + this.look.u(12.0F);
   }

   private float speedHeader(HudCanvas canvas, int x, float y, int width, int mouseX, int mouseY, long now) {
      float h = this.look.u(88.0F);
      float gap = this.look.u(10.0F);
      float fpsW = this.look.u(150.0F);
      int fps = this.hud.fps();
      String nowLabel = Lang.tr("menu.speed.now");
      if (FrameBoost.work() == FrameBoost.Work.WORKING && FrameBoost.shownPerSecond() > FrameBoost.realPerSecond()) {
         nowLabel = Lang.tr("menu.speed.now_fg", FrameBoost.realPerSecond());
         fps = FrameBoost.shownPerSecond();
      }

      int colour = fps < 0 ? -1460801554 : (fps >= 120 ? -10566067 : (fps >= 60 ? -11170 : -38050));
      this.speedCard(canvas, x, y, fpsW, h, false, 0.0F);
      Type.draw(
         canvas,
         fitFace(canvas, nowLabel, fpsW - this.look.u(24.0F), this.look.u(11.5F), Type.Face.REGULAR),
         x + this.look.u(16.0F),
         y + this.look.u(12.0F),
         Type.Face.REGULAR,
         this.look.u(11.5F),
         -1460801554
      );
      String value = fps < 0 ? "—" : String.valueOf(fps);
      float big = this.look.u(32.0F);
      Type.draw(canvas, value, x + this.look.u(16.0F), y + this.look.u(32.0F), Type.Face.BOLD, big, colour);
      Type.draw(
         canvas,
         "FPS",
         x + this.look.u(16.0F) + Type.width(canvas, value, Type.Face.BOLD, big) + this.look.u(8.0F),
         y + this.look.u(50.0F),
         Type.Face.BOLD,
         this.look.u(13.0F),
         -2131890194
      );
      String[] keys = SpeedPresets.BUILT_IN;
      String[] icons = new String[]{"pf-potato", "sec-speed", "pf-diamond", "pf-star", "m-sound-mixer"};
      float cardW = (width - this.look.u(16.0F) - fpsW - gap * keys.length) / keys.length;
      String active = SpeedPresets.active();

      for (int i = 0; i < keys.length; i++) {
         final String preset = keys[i];
         float cx = x + fpsW + gap + i * (cardW + gap);
         boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(cardW), Math.round(h));
         float lit = this.hover("speed:" + preset, over, now);
         boolean on = preset.equals(active);
         float shown = this.motion.to("speed:on:" + preset, on ? 1.0F : 0.0F, now);
         this.speedCard(canvas, cx, y, cardW, h, on, lit);
         int ink = this.look.modern ? MenuLook.mix(-1183762, MenuLook.ON_ACCENT, shown) : -1183762;
         float icon = this.look.u(24.0F) + this.look.u(3.0F) * lit;
         PxArt.icon(canvas, icons[i], cx + this.look.u(12.0F) - this.look.u(1.5F) * lit, y + this.look.u(10.0F) - this.look.u(1.5F) * lit, icon, false, -1);
         Type.draw(
            canvas,
            fitBold(canvas, Lang.tr("menu.speed." + preset), cardW - this.look.u(56.0F), this.look.u(14.0F)),
            cx + this.look.u(44.0F),
            y + this.look.u(15.0F),
            Type.Face.BOLD,
            this.look.u(14.0F),
            ink
         );
         List<String> lines = wrapFace(canvas, Lang.tr("menu.speed." + preset + "_hint"), cardW - this.look.u(24.0F), this.look.u(11.0F), Type.Face.REGULAR);

         for (int l = 0; l < Math.min(2, lines.size()); l++) {
            Type.draw(
               canvas,
               lines.get(l),
               cx + this.look.u(12.0F),
               y + this.look.u(44.0F) + l * this.look.u(16.0F),
               Type.Face.REGULAR,
               this.look.u(11.0F),
               this.look.modern ? MenuLook.mix(-1460801554, -1291444210, shown) : -1460801554
            );
         }

         this.hits.add(Math.round(cx), Math.round(y), Math.round(cardW), Math.round(h), new Runnable() {
            @Override
            public void run() {
               SpeedPresets.apply(HudMenu.this.hud, preset);
               UiSounds.toggle(!"pretty".equals(preset));
               HudMenu.this.say(Lang.tr("menu.speed.applied", Lang.tr("menu.speed." + preset)), System.currentTimeMillis());
            }
         });
      }

      y += h + this.look.u(10.0F);
      float ph = this.look.u(30.0F);
      float px = x;
      Type.draw(
         canvas,
         Lang.tr("menu.speed.own"),
         px,
         y + ph / 2.0F - Type.figureMiddle(canvas, Type.Face.BOLD, this.look.u(12.0F)),
         Type.Face.BOLD,
         this.look.u(12.0F),
         -2131890194
      );
      px += Type.width(canvas, Lang.tr("menu.speed.own"), Type.Face.BOLD, this.look.u(12.0F)) + this.look.u(12.0F);

      for (final SpeedPresets.Own own : SpeedPresets.own()) {
         float w = Type.width(canvas, own.name, Type.Face.BOLD, this.look.u(12.0F)) + this.look.u(56.0F);
         boolean over = Hits.over(mouseX, mouseY, Math.round(px), Math.round(y), Math.round(w), Math.round(ph));
         float lit = this.hover("speed:own:" + own.number, over, now);
         boolean on = own.key().equals(active);
         this.ownPill(canvas, px, y, w, ph, on, lit);
         PxArt.icon(canvas, "pf-crown", px + this.look.u(9.0F), y + (ph - this.look.u(16.0F)) / 2.0F, this.look.u(16.0F), false, -1);
         int ink = on ? (this.look.modern ? MenuLook.ON_ACCENT : -1) : -1183762;
         Type.draw(
            canvas,
            own.name,
            px + this.look.u(31.0F),
            y + ph / 2.0F - Type.figureMiddle(canvas, Type.Face.BOLD, this.look.u(12.0F)),
            Type.Face.BOLD,
            this.look.u(12.0F),
            ink
         );
         this.hits.add(Math.round(px), Math.round(y), Math.round(w - this.look.u(22.0F)), Math.round(ph), new Runnable() {
            @Override
            public void run() {
               SpeedPresets.apply(HudMenu.this.hud, own);
               UiSounds.toggle(true);
               HudMenu.this.say(Lang.tr("menu.speed.applied", own.name), System.currentTimeMillis());
            }
         });
         float xs = this.look.u(16.0F);
         float xx = px + w - this.look.u(8.0F) - xs;
         float xy = y + (ph - xs) / 2.0F;
         boolean overX = Hits.over(mouseX, mouseY, Math.round(xx), Math.round(xy), Math.round(xs), Math.round(xs));
         Gfx.pushAlpha(0.35F + 0.65F * this.hover("speed:ownx:" + own.number, overX, now));
         PxArt.icon(canvas, "x", xx + this.look.u(3.0F), xy + this.look.u(3.0F), xs - this.look.u(6.0F), true, ink);
         Gfx.popAlpha();
         this.hits.add(Math.round(xx - this.look.u(3.0F)), Math.round(y), Math.round(xs + this.look.u(9.0F)), Math.round(ph), new Runnable() {
            @Override
            public void run() {
               SpeedPresets.remove(own);
               UiSounds.toggle(false);
            }
         });
         px += w + this.look.u(8.0F);
      }

      String saveLabel = Lang.tr("menu.speed.save_own");
      float sw = Type.width(canvas, saveLabel, Type.Face.BOLD, this.look.u(12.0F)) + this.look.u(42.0F);
      boolean over = Hits.over(mouseX, mouseY, Math.round(px), Math.round(y), Math.round(sw), Math.round(ph));
      this.look.plate(canvas, px, y, sw, ph, MenuLook.Kind.DARK, this.hover("speed:save", over, now), false);
      float lift = this.look.modern ? 0.0F : this.look.u(1.0F);
      PxArt.icon(canvas, "plus", px + this.look.u(12.0F), y + (ph - this.look.u(12.0F)) / 2.0F - lift, this.look.u(12.0F), true, MenuLook.ACCENT);
      Type.draw(
         canvas,
         saveLabel,
         px + this.look.u(30.0F),
         y + ph / 2.0F - Type.figureMiddle(canvas, Type.Face.BOLD, this.look.u(12.0F)) - lift,
         Type.Face.BOLD,
         this.look.u(12.0F),
         -1183762
      );
      this.hits.add(Math.round(px), Math.round(y), Math.round(sw), Math.round(ph), new Runnable() {
         @Override
         public void run() {
            SpeedPresets.Own made = SpeedPresets.saveCurrent(HudMenu.this.hud);
            if (made == null) {
               HudMenu.this.say(Lang.tr("menu.speed.own_full"), System.currentTimeMillis());
            } else {
               UiSounds.equip();
               HudMenu.this.say(Lang.tr("menu.speed.own_saved", made.name), System.currentTimeMillis());
            }
         }
      });
      return y + ph + this.look.u(14.0F);
   }

   private void ownPill(HudCanvas canvas, float x, float y, float w, float h, boolean on, float lit) {
      if (this.look.modern) {
         Gfx.roundRect(canvas, x, y, w, h, h / 2.0F, on ? MenuLook.ACCENT : MenuLook.mix(-14474201, -13947856, lit));
      } else if (on) {
         Px.bevel(canvas, x, y, w, h, this.look.u(3.0F), MenuLook.ACCENT, MenuLook.ACCENT_HI, this.look.u(2.0F), MenuLook.ACCENT_LO, this.look.u(3.0F));
      } else {
         Px.bevel(canvas, x, y, w, h, this.look.u(3.0F), MenuLook.mix(-14013392, -13355461, lit), 536870911, this.look.u(2.0F), 1711276032, this.look.u(3.0F));
      }
   }

   private void speedCard(HudCanvas canvas, float x, float y, float w, float h, boolean on, float lit) {
      if (this.look.modern) {
         if (on) {
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(14.0F), MenuLook.ACCENT);
         } else {
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(14.0F), MenuLook.mix(-15066339, -14671580, lit));
            Gfx.outline(
               canvas,
               x,
               y,
               w,
               h,
               this.look.u(14.0F),
               Math.max(this.look.u(1.0F), 1.0F / Math.max(1, canvas.guiScale())),
               MenuLook.mix(268435455, 620756991, lit)
            );
         }
      } else {
         int fill = on ? -14721465 : MenuLook.mix(-14474201, -14013650, lit);
         Px.framed(
            canvas,
            x,
            y,
            w,
            h,
            this.look.u(5.0F),
            on ? -15091318 : MenuLook.mix(-13947599, -11907756, lit),
            this.look.u(2.0F),
            this.look.u(4.0F),
            fill,
            268435455,
            this.look.u(2.0F),
            1493172224,
            this.look.u(4.0F)
         );
      }
   }

   static List<Object> layout(List<HudModule> modules) {
      List<Object> out = new ArrayList<>();
      Map<HudCategory, List<HudModule>> byCategory = new LinkedHashMap<>();

      for (HudModule module : modules) {
         List<HudModule> list = byCategory.get(module.category());
         if (list == null) {
            list = new ArrayList<>();
            byCategory.put(module.category(), list);
         }

         list.add(module);
      }

      for (Entry<HudCategory, List<HudModule>> entry : byCategory.entrySet()) {
         out.add(entry.getKey());
         out.addAll(entry.getValue());
      }

      return out;
   }

   private int layoutHeight(List<Object> layout) {
      int row = this.look.ui(64.0F) + this.look.ui(8.0F);
      int y = this.look.ui(4.0F);
      int column = 0;

      for (Object item : layout) {
         if (!(item instanceof HudCategory) && !(item instanceof String)) {
            if (++column == this.gridColumns) {
               y += row;
               column = 0;
            }
         } else {
            if (column > 0) {
               y += row;
               column = 0;
            }

            y += (y > this.look.ui(4.0F) ? this.look.ui(14.0F) : 0) + this.look.ui(27.0F);
         }
      }

      if (column > 0) {
         y += row;
      }

      return y;
   }

   static int columns(int width) {
      return 3;
   }

   private void grid(HudCanvas canvas, Theme theme, List<Object> layout, int x, int width, int top, int bottom, int offset, int mouseX, int mouseY, long now) {
      int gap = Math.max(1, this.look.ui(8.0F));
      int columns = this.gridColumns;
      int tileW = (width - gap * (columns - 1)) / columns;
      int spare = width - gap * (columns - 1) - tileW * columns;
      int[] columnX = new int[columns];

      for (int c = 1; c < columns; c++) {
         columnX[c] = columnX[c - 1] + tileW + gap + (c <= spare ? 1 : 0);
      }

      int tileH = this.look.ui(64.0F);
      canvas.clip(x - 2, top, x + width + 2, bottom);
      int y = top + this.look.ui(4.0F) - offset;
      int column = 0;
      boolean first = true;

      for (Object item : layout) {
         if (!(item instanceof HudCategory) && !(item instanceof String)) {
            int tx = x + columnX[column];
            if (y + tileH >= top && y <= bottom) {
               this.staggerIn(canvas, theme, now);
               if (item instanceof SpeedOptions.Item) {
                  this.optionCard(canvas, (SpeedOptions.Item)item, tx, y, tileW, tileH, top, bottom, mouseX, mouseY, now);
               } else {
                  this.card(canvas, theme, (HudModule)item, tx, y, tileW, tileH, top, bottom, mouseX, mouseY, now);
               }

               this.staggerOut(canvas);
            }

            if (++column == columns) {
               y += tileH + gap;
               column = 0;
            }
         } else {
            if (column > 0) {
               y += tileH + gap;
               column = 0;
            }

            if (!first) {
               y += this.look.ui(14.0F);
            }

            first = false;
            this.look.caption(canvas, item instanceof String ? MenuSections.title((String)item) : ((HudCategory)item).title(), x, y);
            y += this.look.ui(27.0F);
         }
      }

      canvas.unclip();
   }

   void scrollbarAt(HudCanvas canvas, Theme theme, int x, int top, int height, int content, int offset) {
      if (content > height) {
         int thumb = Math.max(this.look.ui(40.0F), height * height / content);
         int at = top + (height - thumb) * Math.max(0, Math.min(offset, content - height)) / Math.max(1, content - height);
         this.drawScrollbar(canvas, x, top, height, at, thumb);
      }
   }

   void scrollbarAt(HudCanvas canvas, Theme theme, int x, int top, int height, int content, ScrollPane pane) {
      if (content > height) {
         int thumb = Math.max(this.look.ui(40.0F), height * height / content);
         int range = content - height;
         int at = pane.held() ? pane.thumbTop() : top + (height - thumb) * Math.max(0, Math.min(pane.offset(), range)) / Math.max(1, range);
         if (!this.ghosting) {
            pane.bar(x - this.look.ui(4.0F), x + this.look.ui(10.0F), top, height, at, thumb, range);
         }

         this.drawScrollbar(canvas, x, top, height, at, thumb);
      }
   }

   private void drawScrollbar(HudCanvas canvas, int x, int top, int height, int at, int thumb) {
      boolean awake = !this.ghosting && this.wheelAt != 0L && this.frameNow - this.wheelAt < 700L;
      float shown = this.ghosting ? 0.6F : this.motion.to("sb:" + x, awake ? 1.0F : 0.6F, this.frameNow, 300L);
      Gfx.pushAlpha(shown);
      this.look.scrollbar(canvas, x, top, height, at, thumb);
      Gfx.popAlpha();
   }

   void scrollbar(HudCanvas canvas, Theme theme, int x, int top, int height, int content) {
      this.scrollbarAt(canvas, theme, x, top, height, content, this.scroll);
   }

   void empty(HudCanvas canvas, Theme theme, int x, int top, int width, int bottom, String title, String hint) {
      float titleSize = this.look.u(15.0F);
      float hintSize = this.look.u(12.0F);
      boolean hinted = hint != null && !hint.isEmpty();
      float cy = (top + bottom) / 2.0F - (hinted ? this.look.u(20.0F) : this.look.u(10.0F));
      String shownTitle = fitBold(canvas, title, width - this.look.u(32.0F), titleSize);
      float tw = Type.width(canvas, shownTitle, Type.Face.BOLD, titleSize);
      Type.draw(canvas, shownTitle, x + (width - tw) / 2.0F, cy, Type.Face.BOLD, titleSize, -1183762);
      if (hinted) {
         List<String> lines = wrapFace(canvas, hint, Math.min(width - this.look.u(32.0F), this.look.u(520.0F)), hintSize, Type.Face.REGULAR);
         float ly = cy + this.look.u(26.0F);

         for (int i = 0; i < Math.min(3, lines.size()); i++) {
            float lw = Type.width(canvas, lines.get(i), Type.Face.REGULAR, hintSize);
            Type.draw(canvas, lines.get(i), x + (width - lw) / 2.0F, ly, Type.Face.REGULAR, hintSize, -2131890194);
            ly += this.look.u(17.0F);
         }
      }
   }

   List<HudModule> filtered() {
      return this.filtered(this.group, this.search);
   }

   List<HudModule> filtered(HudGroup group, String search) {
      List<HudModule> out = new ArrayList<>();
      String query = search.trim().toLowerCase(Locale.ROOT);

      for (HudModule module : this.hud.registry().modules()) {
         if (this.hud.listed(module)
            && (!query.isEmpty() || HudGroup.of(module) == group)
            && (
               query.isEmpty()
                  || module.name().toLowerCase(Locale.ROOT).contains(query)
                  || module.description().toLowerCase(Locale.ROOT).contains(query)
                  || ModuleText.name(module).toLowerCase(Locale.ROOT).contains(query)
                  || ModuleText.description(module).toLowerCase(Locale.ROOT).contains(query)
                  || module.id().contains(query)
            )) {
            out.add(module);
         }
      }

      return out;
   }

   private void touched(HudModule module) {
      if (module != null && HudGroup.of(module) == HudGroup.OPTIMIZATION) {
         this.speedTouched = true;
         this.speedTouchedAt = System.currentTimeMillis();
      }
   }

   private void keepTouched() {
      if (this.speedTouched && System.currentTimeMillis() - this.speedTouchedAt > 300L) {
         this.speedTouched = false;
         SpeedPresets.markCustom(this.hud);
      }
   }

   private void optionCard(HudCanvas canvas, SpeedOptions.Item item, int x, int y, int width, int height, int top, int bottom, int mouseX, int mouseY, long now) {
      boolean inside = mouseY >= top && mouseY < bottom;
      boolean hover = inside && Hits.over(mouseX, mouseY, x, y, width, height);
      float lit = this.ghosting ? 0.0F : this.hover("ho:" + item.key(), hover, now);
      boolean on = item.on(this.hud);
      float slide = this.motion.to("to:" + item.key(), on ? 1.0F : 0.0F, now);
      this.look.tile(canvas, x, y, width, height, slide > 0.5F, lit);
      float box = this.look.u(52.0F);
      float icon = this.look.u(34.0F) + this.look.u(3.0F) * lit;
      PxArt.styled(canvas, item.icon, x + this.look.u(10.0F) + (box - icon) / 2.0F, y + (height - icon) / 2.0F, icon);
      float toggleX = x + width - this.look.u(14.0F) - this.look.u(42.0F);
      this.look.toggle(canvas, toggleX, y + (height - this.look.u(22.0F)) / 2.0F, slide);
      float nameX = x + this.look.u(10.0F) + box + this.look.u(12.0F);
      float size = this.look.u(14.0F);
      String name = fitBold(canvas, item.label(), toggleX - this.look.u(12.0F) - nameX, size);
      Type.draw(canvas, name, nameX, y + (height - size * 1.2F) / 2.0F, Type.Face.BOLD, size, slide > 0.5F ? this.look.tileText(true) : -1183762);
      if (inside) {
         this.hits.add(x, Math.max(y, top), width, Math.min(y + height, bottom) - Math.max(y, top), new Runnable() {
            @Override
            public void run() {
               SpeedOptions.flip(HudMenu.this.hud, item);
               UiSounds.toggle(item.on(HudMenu.this.hud));
            }
         });
      }
   }

   private void card(
      HudCanvas canvas, Theme theme, HudModule module, int x, int y, int width, int height, int top, int bottom, int mouseX, int mouseY, long now
   ) {
      final ModuleState state = this.hud.state(module.id());
      boolean available = this.hud.available(module);
      boolean blocked = this.hud.blockedByServer(module);
      final boolean locked = this.hud.locked(module);
      boolean inside = mouseY >= top && mouseY < bottom;
      boolean hover = inside && Hits.over(mouseX, mouseY, x, y, width, height);
      boolean on = state.enabled() && available && !blocked && !locked;
      if (hover) {
         this.hoverModule = module;
      }

      float lit = this.ghosting ? 0.0F : this.hover("h:" + module.id(), hover, now);
      float slide = this.motion.to("t:" + module.id(), on ? 1.0F : 0.0F, now);
      this.look.tile(canvas, x, y, width, height, slide > 0.5F, lit);
      AssemblyStep moved = this.assemblyMark(canvas, module, x, y, width, height, now);
      if (!this.ghosting) {
         this.spot("mod:" + module.id(), x, y, width, height);
      }

      float box = this.look.u(52.0F);
      PxArt.module(
         canvas, module.id(), x + this.look.u(10.0F) + (box - this.look.u(40.0F)) / 2.0F, y + (height - this.look.u(40.0F)) / 2.0F, this.look.u(40.0F)
      );
      float toggleX = x + width - this.look.u(14.0F) - this.look.u(42.0F);
      float toggleY = y + (height - this.look.u(22.0F)) / 2.0F;
      this.look.toggle(canvas, toggleX, toggleY, slide);
      float right = toggleX - this.look.u(12.0F);
      int cardMark = this.hits.size();
      if (lit > 0.02F && !module.allOptions().isEmpty()) {
         float gear = this.look.u(28.0F);
         float gx = right - gear;
         float gy = y + (height - gear) / 2.0F;
         Gfx.pushAlpha(lit);
         this.look.gear(canvas, gx, gy, gear, slide > 0.5F);
         Gfx.popAlpha();
         if (inside) {
            this.hits.add(Math.round(gx), y, Math.round(gear), height, new Runnable() {
               @Override
               public void run() {
                  HudMenu.this.selected = module.id();
               }
            });
         }

         right = gx - this.look.u(8.0F);
      }

      float nameX = x + this.look.u(10.0F) + box + this.look.u(12.0F);
      float size = this.look.u(14.0F);
      int nameColor = slide > 0.5F ? this.look.tileText(true) : (available && !blocked ? -1183762 : -2131890194);
      boolean opened = this.hud.opened(module);
      boolean timed = module.premium() && PlusMark.timed(opened);
      float markW = module.premium() && !timed ? PlusMark.width(this.look.u(14.0F)) + this.look.u(8.0F) : 0.0F;
      String name = fitBold(canvas, ModuleText.name(module), right - nameX - markW, size);
      String note = moved != null
         ? this.milliPanel.cardNote(moved, this.assembly.progress(this.assembly.steps().indexOf(moved), now))
         : (on ? this.tileNote(module) : null);
      float nameY = y + (height - size * 1.2F) / 2.0F - (note == null && !timed ? 0.0F : this.look.u(8.0F));
      float drawn = Type.draw(canvas, name, nameX, nameY, Type.Face.BOLD, size, nameColor);
      float lineY = nameY + size * 1.2F + this.look.u(2.0F);
      float noteX = nameX;
      if (timed) {
         float promoH = this.look.u(10.5F);
         PlusMark.drawFor(canvas, nameX, lineY, promoH, true);
         noteX = nameX + (PlusMark.widthFor(canvas, promoH, true) + this.look.u(8.0F));
      }

      if (note != null && noteX < right) {
         float noteSize = this.look.u(10.5F);
         Type.draw(
            canvas,
            fitFace(canvas, note, right - noteX, noteSize, Type.Face.REGULAR),
            noteX,
            lineY,
            Type.Face.REGULAR,
            noteSize,
            this.look.modern ? -1275068417 : -855638017
         );
      }

      if (module.premium() && !timed) {
         PlusMark.drawFor(canvas, nameX + drawn + this.look.u(8.0F), y + (height - this.look.u(14.0F)) / 2.0F, this.look.u(14.0F), opened);
      }

      if (inside) {
         final String reason = !available ? Lang.tr("menu.module.unavailable") : (blocked ? Lang.tr("menu.module.blocked") : null);
         this.hits.addAt(cardMark, x, Math.max(y, top), width, Math.min(y + height, bottom) - Math.max(y, top), new Hits.Action() {
            @Override
            public void run(int button) {
               if (button == 1) {
                  HudMenu.this.selected = module.id();
               } else if (locked) {
                  HudMenu.this.plusOffer = module;
                  HudMenu.this.plusOfferAt = System.currentTimeMillis();
                  UiSounds.open();
               } else if (reason != null) {
                  HudMenu.this.say(reason, System.currentTimeMillis());
                  UiSounds.error();
               } else {
                  state.toggleByPlayer();
                  UiSounds.toggle(state.enabled());
                  HudMenu.this.hud.save();
                  HudMenu.this.touched(module);
                  MilliView.reactTile(state.enabled());
               }
            }
         });
      }
   }

   private AssemblyStep assemblyMark(HudCanvas canvas, HudModule module, int x, int y, int width, int height, long now) {
      if (!this.ghosting && this.assembly.showing()) {
         List<AssemblyStep> steps = this.assembly.steps();
         int last = -1;

         for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).module.equals(module.id()) && this.assembly.isWritten(i)) {
               last = i;
            }
         }

         if (last < 0) {
            return null;
         } else {
            float t = this.assembly.progress(last, now);
            int ring = MenuLook.ACCENT;
            float edge = Math.max(this.look.u(2.0F), 1.0F / Math.max(1, canvas.guiScale()));
            if (this.look.modern) {
               Gfx.outline(canvas, x - edge, y - edge, width + edge * 2.0F, height + edge * 2.0F, this.look.u(13.0F), edge, ring);
            } else {
               Gfx.notchRing(canvas, x - edge, y - edge, width + edge * 2.0F, height + edge * 2.0F, this.look.u(6.0F), edge, ring);
            }

            float flash = 1.0F - t;
            if (flash > 0.01F) {
               Gfx.roundRect(canvas, x, y, width, height, this.look.u(10.0F), Math.round(89.0F * flash) << 24 | MenuLook.ACCENT & 16777215);
            }

            AssemblyStep setting = null;

            for (int ix = 0; ix < steps.size(); ix++) {
               AssemblyStep step = steps.get(ix);
               if (step.module.equals(module.id()) && !step.isSwitch() && this.assembly.isWritten(ix)) {
                  setting = step;
               }
            }

            if (setting != null) {
               HudOption option = module.option(setting.option);
               if (option instanceof HudOption.Range && setting.to instanceof Integer) {
                  HudOption.Range range = (HudOption.Range)option;
                  Object shown = Assembly.shown(setting, this.assembly.progress(steps.indexOf(setting), now));
                  float f = range.max == range.min ? 1.0F : (float)((Integer)shown - range.min) / (range.max - range.min);
                  float box = this.look.u(52.0F);
                  float bx = x + this.look.u(10.0F) + box + this.look.u(12.0F);
                  float bw = x + width - this.look.u(14.0F) - this.look.u(42.0F) - this.look.u(12.0F) - bx;
                  float by = y + height - this.look.u(10.0F);
                  Gfx.rect(canvas, bx, by, bw, this.look.u(3.0F), -15790063);
                  Gfx.rect(canvas, bx, by, bw * Math.max(0.0F, Math.min(1.0F, f)), this.look.u(3.0F), MenuLook.ACCENT);
                  Gfx.rect(
                     canvas, bx + bw * Math.max(0.0F, Math.min(1.0F, f)) - this.look.u(2.0F), by - this.look.u(2.0F), this.look.u(4.0F), this.look.u(7.0F), -1
                  );
               }
            }

            return setting;
         }
      } else {
         return null;
      }
   }

   Assembly assembly() {
      return this.assembly;
   }

   MilliPanel milliPanel() {
      return this.milliPanel;
   }

   static void modsWindowOn(boolean value) {
      modsWindowOn = value;
   }

   boolean modsWindowActive() {
      return modsWindowOn && !Boolean.getBoolean("millida.menu.classic") && !this.guide.setup();
   }

   VisualsWindow modsWindow() {
      return this.modsWindow;
   }

   String selectedModule() {
      return this.selected;
   }

   void offerPlus(HudModule module) {
      this.plusOffer = module;
      this.plusOfferAt = System.currentTimeMillis();
      UiSounds.open();
   }

   void renderPageAt(HudMenu.Page which, HudCanvas canvas, Theme theme, int x, int top, int width, int bottom, int mouseX, int mouseY, long now) {
      this.renderPage(which, canvas, theme, x, top, width, top, bottom, mouseX, mouseY, now);
   }

   boolean milliPanelShown() {
      return this.modsWindowActive()
         ? true
         : this.page == HudMenu.Page.MODULES && this.group == HudGroup.VISUALS && this.searchQuery() == null && !this.guide.setup();
   }

   private void launchSet(long now) {
      if (!this.launchChecked) {
         this.launchChecked = true;
         VisualsLaunch.applyPending(this.hud);
         VisualsLaunch.Applied applied = VisualsLaunch.takeNotice();
         if (applied != null) {
            this.assembly.remember(applied.steps);
            this.milliPanel.fromLauncher(applied.preset, now);
         }
      }
   }

   private void drawer(HudCanvas canvas, Theme theme, HudModule module, float shown, int mouseX, int mouseY, long now) {
      if (!module.id().equals(this.drawerFor)) {
         this.drawerFor = module.id();
         this.drawerScroll = 0;
      }

      final ModuleState state = this.hud.state(module.id());
      int colour = this.tab().colour;
      float w = this.look.u(400.0F);
      float h = this.look.u(594.0F);
      float x = this.windowX + this.look.u(784.0F) + (1.0F - shown) * (w + this.look.u(40.0F));
      float y = this.windowY + this.look.u(170.0F);
      float[] rect = this.pageRect;
      int edge;
      if (rect != null) {
         x = rect[0];
         y = rect[1];
         w = rect[2];
         h = rect[3];
         edge = Math.round(x + w);
         canvas.clip(Math.round(x), Math.round(y), edge, Math.round(y + h));
      } else {
         this.spot("drawer", this.windowX + this.look.u(784.0F), y, w, h);
         edge = Math.round(this.windowX + this.windowWidth - this.look.u(3.0F));
         canvas.clip(this.windowX, this.windowY, edge, this.windowY + this.windowHeight);
         this.hits.add(this.windowX, this.windowY, this.windowWidth, this.windowHeight, new Runnable() {
            @Override
            public void run() {
               HudMenu.this.selected = null;
            }
         });
      }

      List<String> desc = wrapFace(canvas, ModuleText.description(module), w - this.look.u(142.0F), this.look.u(13.0F), Type.Face.REGULAR);
      float headH = this.look.u(Math.max(96, 52 + desc.size() * 18));
      this.look.drawer(canvas, x, y, w, h, headH, colour);
      PxArt.module(canvas, module.id(), x + this.look.u(16.0F), y + this.look.u(16.0F), this.look.u(64.0F));
      float textX = x + this.look.u(94.0F);
      Type.draw(
         canvas,
         fitBold(canvas, ModuleText.name(module), w - this.look.u(142.0F), this.look.u(17.0F)),
         textX,
         y + this.look.u(16.0F),
         Type.Face.BOLD,
         this.look.u(17.0F),
         -1
      );

      for (int i = 0; i < desc.size(); i++) {
         Type.draw(canvas, desc.get(i), textX, y + this.look.u(44.0F) + i * this.look.u(18.0F), Type.Face.REGULAR, this.look.u(13.0F), -637534209);
      }

      float closeX = x + w - this.look.u(36.0F);
      float closeY = y + this.look.u(8.0F);
      float closeLit = this.hover("drawer:x", Hits.over(mouseX, mouseY, Math.round(closeX), Math.round(closeY), this.look.ui(28.0F), this.look.ui(28.0F)), now);
      PxArt.icon(canvas, "x", closeX + this.look.u(5.0F), closeY + this.look.u(5.0F), this.look.u(18.0F), true, MenuLook.mix(-855638017, -1, closeLit));
      this.hits.add(Math.round(closeX), Math.round(closeY), this.look.ui(28.0F), this.look.ui(28.0F), new Runnable() {
         @Override
         public void run() {
            HudMenu.this.selected = null;
         }
      });
      float rowY = y + headH;
      Gfx.rect(canvas, x + this.look.u(2.0F), rowY + this.look.u(61.0F), w - this.look.u(4.0F), this.look.u(1.0F), -14013650);
      final boolean usable = this.hud.available(module) && !this.hud.blockedByServer(module) && !this.hud.locked(module);
      boolean on = state.enabled() && usable;
      float bw = Math.min(this.look.u(240.0F), (w - this.look.u(32.0F)) / 2.0F);
      float bh = this.look.u(38.0F);
      float bx = x + this.look.u(12.0F);
      float by = rowY + this.look.u(12.0F);
      this.drawerButton(
         canvas,
         bx,
         by,
         bw,
         bh,
         on ? Lang.tr("menu.drawer.turn_off") : Lang.tr("menu.drawer.turn_on"),
         on ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN,
         "drawer:on",
         mouseX,
         mouseY,
         now,
         new Runnable() {
            @Override
            public void run() {
               if (HudMenu.this.hud.locked(module)) {
                  HudMenu.this.plusOffer = module;
                  HudMenu.this.plusOfferAt = System.currentTimeMillis();
               } else if (!usable) {
                  UiSounds.error();
               } else {
                  state.toggleByPlayer();
                  UiSounds.toggle(state.enabled());
                  HudMenu.this.hud.save();
                  HudMenu.this.touched(module);
               }
            }
         }
      );
      if (!this.hud.keySpace().isEmpty() && module.bindable()) {
         boolean waiting = module.id().equals(this.capturing) && this.capturingOption == null;
         String keyName = this.hud.keyName(state.toggleKey());
         String keyLabel = waiting ? Lang.tr("menu.module.press_key") : (keyName == null ? Lang.tr("menu.module.no_key") : keyName);
         this.drawerButton(
            canvas,
            bx + bw + this.look.u(8.0F),
            by,
            bw,
            bh,
            keyLabel,
            waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK,
            "drawer:key",
            mouseX,
            mouseY,
            now,
            new Runnable() {
               @Override
               public void run() {
                  HudMenu.this.capturing = module.id();
                  HudMenu.this.capturingOption = null;
               }
            }
         );
         String conflict = waiting ? null : this.keyConflict(module, state.toggleKey());
         if (conflict != null) {
            String taken = Type.fit(canvas, Lang.tr("menu.module.key_taken", conflict), Type.Face.REGULAR, this.look.u(10.0F), bw);
            Type.draw(canvas, taken, bx + bw + this.look.u(8.0F), by + bh + this.look.u(1.0F), Type.Face.REGULAR, this.look.u(10.0F), -1750963);
         }
      }

      float listTop = rowY + this.look.u(62.0F);
      float listBottom = y + h - this.look.u(62.0F);
      this.drawerTop = listTop;
      this.drawerBottom = listBottom;
      List<HudMenu.DrawerItem> items = this.drawerItems(module, state);
      this.entriesHelpWidth = w - this.look.u(15.0F) - this.look.u(28.0F);
      float content = 0.0F;

      for (HudMenu.DrawerItem item : items) {
         content += item.height(canvas);
      }

      this.drawerScrollMax = Math.max(0, Math.round(content - (listBottom - listTop)));
      this.drawerScroll = Math.max(0, Math.min(this.drawerScroll, this.drawerScrollMax));
      boolean focusing = this.drawerFocus != null && module.id().equals(this.drawerFocusModule);
      if (focusing && !this.drawerFocusPlaced) {
         float at = 0.0F;

         for (HudMenu.DrawerItem item : items) {
            float ih = item.height(canvas);
            if (this.drawerFocus.equals(item.label)) {
               this.drawerScroll = Math.max(0, Math.min(this.drawerScrollMax, Math.round(at - (listBottom - listTop - ih) / 2.0F)));
               break;
            }

            at += ih;
         }

         this.drawerFocusPlaced = true;
      }

      float focusLit = focusing ? 1.0F - clamp01((float)(now - this.drawerFocusAt - 800L) / 400.0F) : 0.0F;
      if (focusing && focusLit <= 0.0F) {
         this.drawerFocus = null;
      }

      canvas.unclip();
      canvas.clip(Math.round(x + this.look.u(2.0F)), Math.round(listTop), Math.min(edge, Math.round(x + w - this.look.u(2.0F))), Math.round(listBottom));
      float cy = listTop - this.drawerScroll;
      float rowW = w - this.look.u(15.0F);
      int itemHits = this.hits.size();

      for (HudMenu.DrawerItem item : items) {
         float ih = item.height(canvas);
         if (cy + ih >= listTop && cy <= listBottom) {
            boolean live = mouseY >= listTop && mouseY < listBottom;
            if (focusLit > 0.0F && item.label.equals(this.drawerFocus)) {
               Gfx.rect(canvas, x + this.look.u(2.0F), cy, rowW - this.look.u(2.0F), ih, Math.round(56.0F * focusLit) << 24 | MenuLook.ACCENT & 16777215);
            }

            item.draw(canvas, x, cy, rowW, live ? mouseX : -100000, live ? mouseY : -100000, now);
            Gfx.rect(canvas, x, cy + ih - this.look.u(1.0F), rowW, this.look.u(1.0F), 352321535);
         }

         cy += ih;
      }

      this.hits.clip(itemHits, Math.round(listTop), Math.round(listBottom));
      canvas.unclip();
      canvas.clip(this.windowX, this.windowY, edge, this.windowY + this.windowHeight);
      if (this.drawerScrollMax > 0) {
         float trackH = listBottom - listTop - this.look.u(8.0F);
         float thumbH = Math.max(this.look.u(24.0F), trackH * (listBottom - listTop) / content);
         float thumbY = listTop + this.look.u(4.0F) + (trackH - thumbH) * this.drawerScroll / this.drawerScrollMax;
         Gfx.rect(canvas, x + w - this.look.u(11.0F), listTop + this.look.u(4.0F), this.look.u(6.0F), trackH, 352321535);
         Gfx.rect(canvas, x + w - this.look.u(11.0F), thumbY, this.look.u(6.0F), thumbH, 1509949439);
      }

      this.drawerButton(
         canvas,
         x + this.look.u(12.0F),
         y + h - this.look.u(50.0F),
         w - this.look.u(24.0F),
         bh,
         Lang.tr("menu.module.reset"),
         MenuLook.Kind.DARK,
         "drawer:reset",
         mouseX,
         mouseY,
         now,
         new Runnable() {
            @Override
            public void run() {
               boolean wasOn = state.enabled();
               state.reset();
               state.enabled(wasOn);
               HudMenu.this.hud.save();
            }
         }
      );
      canvas.unclip();
   }

   void modulePage(HudCanvas canvas, Theme theme, HudModule module, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
      this.pageRect = new float[]{x, y, w, h};

      try {
         this.drawer(canvas, theme, module, 1.0F, mouseX, mouseY, now);
      } finally {
         this.pageRect = null;
      }
   }

   boolean drawerOpen() {
      return (this.page == HudMenu.Page.MODULES || this.modsWindowActive()) && this.selected != null;
   }

   boolean scrollDrawer(double amount) {
      if (this.drawerOpen() && this.drawerScrollMax > 0) {
         this.drawerScroll = Math.max(0, Math.min(this.drawerScrollMax, this.drawerScroll - (int)Math.round(amount * this.drawerNotch())));
         return true;
      } else {
         return false;
      }
   }

   private float drawerNotch() {
      return this.look.u(48.0F);
   }

   private void drawerButton(
      HudCanvas canvas,
      float x,
      float y,
      float width,
      float height,
      String label,
      MenuLook.Kind kind,
      String key,
      int mouseX,
      int mouseY,
      long now,
      Runnable action
   ) {
      boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
      float lit = this.hover(key, over, now);
      this.look.button(canvas, x, y, width, height, label, kind, lit, over && this.mouseDown, this.look.u(13.0F));
      this.hits.add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), action);
   }

   static List<String> wrapFace(HudCanvas canvas, String text, float width, float size, Type.Face face) {
      List<String> lines = new ArrayList<>();
      if (text != null && !text.isEmpty()) {
         StringBuilder line = new StringBuilder();

         for (String word : text.split(" ")) {
            String next = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && Type.width(canvas, next, face, size) > width) {
               lines.add(line.toString());
               line = new StringBuilder(word);
            } else {
               line = new StringBuilder(next);
            }
         }

         if (line.length() > 0) {
            lines.add(line.toString());
         }

         return lines;
      } else {
         return lines;
      }
   }

   List<HudMenu.DrawerItem> drawerItems(HudModule module, ModuleState state) {
      List<HudMenu.DrawerItem> items = new ArrayList<>();
      final MenuFigure figure = this.host.figure();
      final boolean effectFigure = figure != null && EffectCards.onFigure(module);
      if (figure != null && (FIGURE_MODULES.contains(module.id()) || effectFigure)) {
         items.add(
            new HudMenu.DrawerItem(Lang.tr("menu.drawer.preview")) {
               @Override
               float height(HudCanvas canvas) {
                  return HudMenu.this.look.u(230.0F);
               }

               @Override
               void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
                  float left = x + HudMenu.this.look.u(12.0F);
                  float top = y + HudMenu.this.look.u(8.0F);
                  float w = width - HudMenu.this.look.u(24.0F);
                  float h = HudMenu.this.look.u(230.0F) - HudMenu.this.look.u(16.0F);
                  Gfx.roundRect(canvas, left, top, w, h, HudMenu.this.look.u(8.0F), 352321535);
                  Type.draw(
                     canvas,
                     this.label,
                     left + HudMenu.this.look.u(10.0F),
                     top + HudMenu.this.look.u(8.0F),
                     Type.Face.REGULAR,
                     HudMenu.this.look.u(12.0F),
                     -1460801554
                  );
                  float turned = (float)(now % 9000L) * 360.0F / 9000.0F;
                  if (effectFigure) {
                     EffectCards.around(
                        HudMenu.this, canvas, module, state, false, left, top + HudMenu.this.look.u(12.0F), w, h - HudMenu.this.look.u(16.0F), turned, now
                     );
                  }

                  figure.render(
                     canvas,
                     Math.round(left),
                     Math.round(top + HudMenu.this.look.u(12.0F)),
                     Math.round(w),
                     Math.round(h - HudMenu.this.look.u(16.0F)),
                     mouseX,
                     mouseY,
                     now
                  );
                  if (effectFigure) {
                     EffectCards.around(
                        HudMenu.this, canvas, module, state, true, left, top + HudMenu.this.look.u(12.0F), w, h - HudMenu.this.look.u(16.0F), turned, now
                     );
                  }
               }
            }
         );
      }

      if (!this.hud.keySpace().isEmpty() && module.bindable()) {
         List<String> modes = Arrays.asList(Lang.tr("menu.module.toggle"), Lang.tr("menu.module.hold"));
         items.add(new HudMenu.ChoiceItem(Lang.tr("menu.drawer.key_mode"), modes) {
            @Override
            int current() {
               return state.holdKey() ? 1 : 0;
            }

            @Override
            void pick(int index) {
               state.holdKey(index == 1);
               HudMenu.this.hud.save();
            }
         });
      }

      for (HudOption option : module.allOptions()) {
         if (option.visible()) {
            if (option instanceof HudOption.Entries) {
               items.addAll(this.entryItems(module, state, (HudOption.Entries)option));
            } else {
               HudMenu.DrawerItem item = this.drawerItem(module, state, option);
               if (item != null) {
                  items.add(item);
               }
            }
         }
      }

      if (module.positioned()) {
         float min = 0.5F;
         float max = 3.0F;
         items.add(new HudMenu.RangeItem(Lang.tr("menu.module.scale"), "sl:" + module.id() + ":scale") {
            @Override
            float fraction() {
               return (state.scale() - 0.5F) / 2.5F;
            }

            @Override
            String text() {
               return Math.round(state.scale() * 100.0F) + "%";
            }

            @Override
            void set(float f) {
               state.scale(0.5F + 2.5F * f);
            }
         });
         items.add(new HudMenu.ActionItem(Lang.tr("menu.module.position"), Lang.tr("menu.module.restore")) {
            @Override
            void run() {
               state.resetPlacement();
               HudMenu.this.hud.save();
            }
         });
      }

      File folder = module.folder();
      if (folder != null) {
         items.add(new HudMenu.FolderItem(folder));
      }

      return items;
   }

   EffectCards.Deck deck() {
      return this.effectDeck;
   }

   float drawerTop() {
      return this.drawerTop;
   }

   float drawerBottom() {
      return this.drawerBottom;
   }

   void choose(HudModule module, ModuleState state, HudOption.Choice choice, int index) {
      if (this.plusLocked(module, choice, index)) {
         this.say(Lang.tr("menu.module.mode_plus"), System.currentTimeMillis());
      } else {
         state.set(choice.id, choice.values.get(index));
         this.hud.save();
         this.touched(state.module());
      }
   }

   HudMenu.DrawerItem drawerItem(HudModule module, ModuleState state, HudOption option) {
      String label = ModuleText.option(module, option);
      if (option instanceof HudOption.Toggle) {
         return new HudMenu.DrawerItem(label) {
            @Override
            float height(HudCanvas canvas) {
               return HudMenu.this.look.u(48.0F);
            }

            @Override
            void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
               this.label(canvas, x, y + HudMenu.this.look.u(15.0F));
               float tx = x + width - HudMenu.this.look.u(14.0F) - HudMenu.this.look.u(42.0F);
               boolean on = state.bool(option.id);
               HudMenu.this.look
                  .toggle(canvas, tx, y + HudMenu.this.look.u(12.0F), HudMenu.this.motion.to("o:" + module.id() + ":" + option.id, on ? 1.0F : 0.0F, now));
               HudMenu.this.hits.add(Math.round(x), Math.round(y), Math.round(width), HudMenu.this.look.ui(48.0F), new Runnable() {
                  @Override
                  public void run() {
                     state.set(option.id, !state.bool(option.id));
                     UiSounds.toggle(state.bool(option.id));
                     HudMenu.this.hud.save();
                     HudMenu.this.touched(state.module());
                  }
               });
            }
         };
      } else if (option instanceof HudOption.Range) {
         final HudOption.Range range = (HudOption.Range)option;
         return new HudMenu.RangeItem(label, "sl:" + module.id() + ":" + option.id) {
            @Override
            float fraction() {
               int current = state.integer(option.id);
               return range.max == range.min ? 0.0F : (float)(current - range.min) / (range.max - range.min);
            }

            @Override
            String text() {
               int current = state.integer(option.id);
               return current + (range.unit.isEmpty() ? "" : " " + ModuleText.unit(module, range).trim());
            }

            @Override
            void set(float f) {
               int raw = range.min + Math.round((range.max - range.min) * f);
               int snapped = range.min + Math.round((float)(raw - range.min) / range.step) * range.step;
               state.set(option.id, Math.max(range.min, Math.min(range.max, snapped)));
               HudMenu.this.touched(state.module());
            }
         };
      } else if (option instanceof HudOption.Choice) {
         final HudOption.Choice choice = (HudOption.Choice)option;
         return (HudMenu.DrawerItem)(FxStage.fits(choice, module.id())
            ? new EffectCards(this, label, module, state, choice, choiceLabels(module, choice))
            : new HudMenu.ChoiceItem(label, choiceLabels(module, choice)) {
               @Override
               int current() {
                  return choice.values.indexOf(choice.validate(state.get(option.id)));
               }

               @Override
               boolean locked(int index) {
                  return HudMenu.this.plusLocked(module, choice, index);
               }

               @Override
               void pick(int index) {
                  HudMenu.this.choose(module, state, choice, index);
               }
            });
      } else if (option instanceof HudOption.Key) {
         return new HudMenu.DrawerItem(label) {
            @Override
            float height(HudCanvas canvas) {
               return HudMenu.this.look.u(52.0F);
            }

            @Override
            void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
               this.label(canvas, x, y + HudMenu.this.look.u(17.0F));
               String name = HudMenu.this.hud.keyName(state.text(option.id));
               boolean waiting = module.id().equals(HudMenu.this.capturing) && option.id.equals(HudMenu.this.capturingOption);
               String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
               float kw = Type.width(canvas, key, Type.Face.BOLD, HudMenu.this.look.u(13.0F)) + HudMenu.this.look.u(28.0F);
               HudMenu.this.drawerButton(
                  canvas,
                  x + width - HudMenu.this.look.u(14.0F) - kw,
                  y + HudMenu.this.look.u(9.0F),
                  kw,
                  HudMenu.this.look.u(34.0F),
                  key,
                  waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK,
                  "kc:" + option.id,
                  mouseX,
                  mouseY,
                  now,
                  new Runnable() {
                     @Override
                     public void run() {
                        HudMenu.this.capturing = module.id();
                        HudMenu.this.capturingOption = option.id;
                     }
                  }
               );
            }
         };
      } else if ("crosshair".equals(module.id()) && "pixels".equals(option.id)) {
         return new HudMenu.CrosshairGrid(label, state);
      } else if (option instanceof HudOption.Text) {
         final HudOption.Text text = (HudOption.Text)option;
         return new HudMenu.DrawerItem(label) {
            @Override
            float height(HudCanvas canvas) {
               return HudMenu.this.look.u(84.0F);
            }

            @Override
            void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
               this.label(canvas, x, y + HudMenu.this.look.u(12.0F));
               float fx = x + HudMenu.this.look.u(14.0F);
               float fy = y + HudMenu.this.look.u(38.0F);
               float fw = width - HudMenu.this.look.u(28.0F);
               float fh = HudMenu.this.look.u(34.0F);
               boolean focused = HudMenu.this.optionText.on(module.id(), option.id);
               float room = fw - HudMenu.this.look.u(32.0F);
               String stored = state.text(option.id);
               String shown = focused ? OptionText.tail(stored, room, new OptionText.Measure() {
                  @Override
                  public float width(String part) {
                     return Type.width(canvas, part, Type.Face.REGULAR, HudMenu.this.look.u(14.0F));
                  }
               }) : Type.fit(canvas, stored, Type.Face.REGULAR, HudMenu.this.look.u(14.0F), room);
               HudMenu.this.look.field(canvas, fx, fy, fw, fh, shown, Lang.tr("menu.module.text_empty"), focused, now);
               if (focused && HudMenu.this.optionText.allSelected() && !shown.isEmpty()) {
                  HudMenu.this.selection(
                     canvas,
                     fx + HudMenu.this.look.u(14.0F),
                     fy + (fh - HudMenu.this.look.u(14.0F) * 1.2F) / 2.0F,
                     Type.width(canvas, shown, Type.Face.REGULAR, HudMenu.this.look.u(14.0F)),
                     HudMenu.this.look.u(14.0F) * 1.2F
                  );
               }

               HudMenu.this.hits.add(Math.round(fx), Math.round(fy), Math.round(fw), Math.round(fh), new Runnable() {
                  @Override
                  public void run() {
                     HudMenu.this.optionText.begin(state, text);
                  }
               });
            }
         };
      } else if (option instanceof HudOption.Color) {
         final HudOption.Color color = (HudOption.Color)option;
         return new HudMenu.DrawerItem(label) {
            @Override
            float height(HudCanvas canvas) {
               return HudMenu.this.look.u(83.0F);
            }

            @Override
            void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
               this.label(canvas, x, y + HudMenu.this.look.u(12.0F));
               int current = state.integer(option.id);
               this.value(canvas, String.format(Locale.ROOT, "#%06X", current & 16777215), x, y + HudMenu.this.look.u(12.0F), width);
               float size = HudMenu.this.look.u(30.0F);
               float step = size + HudMenu.this.look.u(6.0F);
               float sx = x + HudMenu.this.look.u(14.0F);
               final float sy = y + HudMenu.this.look.u(39.0F);
               int room = Math.max(1, (int)((width - HudMenu.this.look.u(28.0F)) / step) - 1);
               List<Integer> presets = color.presets;

               for (int i = 0; i < Math.min(room, presets.size()); i++) {
                  final int value = presets.get(i);
                  HudMenu.this.swatch(canvas, sx, sy, size, value, value == current);
                  HudMenu.this.hits.add(Math.round(sx), Math.round(sy), Math.round(size), Math.round(size), new Runnable() {
                     @Override
                     public void run() {
                        state.set(option.id, value);
                        HudMenu.this.hud.save();
                        HudMenu.this.touched(state.module());
                     }
                  });
                  sx += step;
               }

               boolean custom = !presets.contains(current);
               if (custom) {
                  HudMenu.this.swatch(canvas, sx, sy, size, current, true);
               } else {
                  HudMenu.this.addSwatch(canvas, sx, sy, size);
               }

               final float capSx = sx;
               HudMenu.this.hits
                  .add(
                     Math.round(sx),
                     Math.round(sy),
                     Math.round(size),
                     Math.round(size),
                     new Runnable() {
                        @Override
                        public void run() {
                           HudMenu.this.popup(
                              HudMenu.this.new ColorPicker(
                                 state, option.id, Math.round(capSx + HudMenu.this.look.u(30.0F)), Math.round(sy + HudMenu.this.look.u(30.0F))
                              )
                           );
                        }
                     }
                  );
            }
         };
      } else {
         return null;
      }
   }

   private void addSwatch(HudCanvas canvas, float x, float y, float size) {
      this.swatch(canvas, x, y, size, -14013650, false);
      float pixel = 1.0F / Math.max(1, canvas.guiScale());
      float thick = Math.max(2.0F * pixel, Math.round(this.look.u(3.0F) / pixel) * pixel);
      float arm = Math.round(this.look.u(14.0F) / pixel) * pixel;
      if (Math.round((arm - thick) / pixel) % 2 != 0) {
         arm += pixel;
      }

      float cx = Math.round((x + (size - arm) / 2.0F) / pixel) * pixel;
      float cy = Math.round((y + (size - arm) / 2.0F) / pixel) * pixel;
      float mid = (arm - thick) / 2.0F;
      Gfx.rect(canvas, cx, cy + mid, arm, thick, -1460801554);
      Gfx.rect(canvas, cx + mid, cy, thick, mid, -1460801554);
      Gfx.rect(canvas, cx + mid, cy + mid + thick, thick, mid, -1460801554);
   }

   private void swatch(HudCanvas canvas, float x, float y, float size, int argb, boolean selected) {
      if (this.look.modern) {
         if (selected) {
            Gfx.roundRect(canvas, x - this.look.u(3.0F), y - this.look.u(3.0F), size + this.look.u(6.0F), size + this.look.u(6.0F), this.look.u(10.0F), -1);
            Gfx.roundRect(
               canvas, x - this.look.u(1.0F), y - this.look.u(1.0F), size + this.look.u(2.0F), size + this.look.u(2.0F), this.look.u(8.0F), -15263718
            );
         }

         Gfx.roundRect(canvas, x, y, size, size, this.look.u(8.0F), 0xFF000000 | argb);
         Gfx.outline(canvas, x, y, size, size, this.look.u(8.0F), 1.0F / Math.max(1, canvas.guiScale()), 654311423);
      } else {
         if (selected) {
            Gfx.notch(canvas, x - this.look.u(3.0F), y - this.look.u(3.0F), size + this.look.u(6.0F), size + this.look.u(6.0F), this.look.u(4.0F), -1);
            Gfx.notch(canvas, x - this.look.u(1.0F), y - this.look.u(1.0F), size + this.look.u(2.0F), size + this.look.u(2.0F), this.look.u(3.0F), -14013391);
         }

         Gfx.notch(canvas, x, y, size, size, this.look.u(3.0F), 0xFF000000 | argb);
         Gfx.notchRing(canvas, x, y, size, size, this.look.u(3.0F), 1.0F / Math.max(1, canvas.guiScale()), 654311423);
      }
   }

   List<HudMenu.DrawerItem> entryItems(HudModule module, ModuleState state, HudOption.Entries option) {
      List<HudMenu.DrawerItem> items = new ArrayList<>();
      items.add(new HudMenu.EntriesHead(module, state, option));
      int rows = state.entries(option.id).size();

      for (int row = 0; row < rows; row++) {
         items.add(new HudMenu.EntryItem(module, state, option, row));
      }

      if (!helpLines(option).isEmpty()) {
         items.add(new HudMenu.EntriesHelp(option));
      }

      return items;
   }

   private static String fieldLabel(HudModule module, HudOption.Entries option, HudOption.Field field) {
      return Lang.or(ModuleText.optionKey(module.id(), option.id) + "." + field.id, field.label);
   }

   private static List<String> helpLines(HudOption.Entries option) {
      List<String> lines = new ArrayList<>();
      if (option.help == null) {
         return lines;
      } else {
         for (int i = 1; i <= 40; i++) {
            String key = option.help + "." + i;
            String line = Lang.tr(key);
            if (line.equals(key)) {
               break;
            }

            lines.add(line);
         }

         return lines;
      }
   }

   private boolean capturingEntry(String moduleId, String optionId, int row, int field) {
      return moduleId.equals(this.capturing) && optionId.equals(this.capturingOption) && this.capturingEntry == row && this.capturingField == field;
   }

   private void selection(HudCanvas canvas, float x, float y, float width, float height) {
      Gfx.rect(canvas, x, y, width, height, 1493172224 | MenuLook.ACCENT & 16777215);
   }

   private float entryLineHeight() {
      return this.look.u(14.0F) * 1.35F;
   }

   private int entryLines(String text) {
      int lines = 1;

      for (int i = 0; i < text.length(); i++) {
         if (text.charAt(i) == '\n') {
            lines++;
         }
      }

      return lines;
   }

   private float multilineHeight(String text) {
      int shown = Math.max(3, Math.min(24, this.entryLines(text)));
      return this.look.u(16.0F) + shown * this.entryLineHeight();
   }

   private void multilineField(HudCanvas canvas, float x, float y, float width, float height, String text, String placeholder, boolean focused, long now) {
      this.look.fieldBox(canvas, x, y, width, height, focused);
      float size = this.look.u(14.0F);
      float lineHeight = this.entryLineHeight();
      float tx = x + this.look.u(14.0F);
      float room = width - this.look.u(28.0F);
      if (text.isEmpty()) {
         Type.draw(canvas, placeholder, tx, y + this.look.u(8.0F), Type.Face.REGULAR, size, -2131890194);
         if (focused && now / 500L % 2L == 0L) {
            Gfx.rect(canvas, tx + this.look.u(1.0F), y + this.look.u(8.0F), this.look.u(2.0F), size * 1.2F, -1183762);
         }
      } else {
         String[] lines = text.split("\n", -1);
         int visible = Math.max(1, Math.round((height - this.look.u(16.0F)) / lineHeight));
         int caret = focused ? Math.max(0, Math.min(text.length(), this.optionText.caret())) : 0;
         int caretLine = 0;
         int caretColumn = caret;
         int i = 0;

         for (int start = 0; i < lines.length; i++) {
            if (caret <= start + lines[i].length()) {
               caretLine = i;
               caretColumn = caret - start;
               break;
            }

            start += lines[i].length() + 1;
         }

         i = focused ? Math.max(0, caretLine - visible + 1) : 0;
         boolean selected = focused && this.optionText.allSelected();
         OptionText.Measure measure = new OptionText.Measure() {
            @Override
            public float width(String part) {
               return Type.width(canvas, part, Type.Face.REGULAR, HudMenu.this.look.u(14.0F));
            }
         };
         float caretX = tx;
         float caretY = y + this.look.u(8.0F);

         for (int ix = i; ix < lines.length && ix < i + visible; ix++) {
            boolean atCaret = focused && ix == caretLine;
            float beforeCaret = 0.0F;
            String shown;
            if (atCaret) {
               String before = OptionText.tail(lines[ix].substring(0, caretColumn), room, measure);
               beforeCaret = measure.width(before);
               String after = lines[ix].substring(caretColumn);
               shown = after.isEmpty() ? before : before + Type.fit(canvas, after, Type.Face.REGULAR, size, Math.max(0.0F, room - beforeCaret));
            } else {
               shown = Type.fit(canvas, lines[ix], Type.Face.REGULAR, size, room);
            }

            float ly = y + this.look.u(8.0F) + (ix - i) * lineHeight;
            if (selected && !shown.isEmpty()) {
               this.selection(canvas, tx, ly, measure.width(shown), size * 1.2F);
            }

            if (!shown.isEmpty()) {
               Type.draw(canvas, shown, tx, ly, Type.Face.REGULAR, size, -1183762);
            }

            if (atCaret) {
               caretX = tx + beforeCaret;
               caretY = ly;
            }
         }

         if (focused && now / 500L % 2L == 0L) {
            Gfx.rect(canvas, caretX + this.look.u(1.0F), caretY, this.look.u(2.0F), size * 1.2F, -1183762);
         }
      }
   }

   void track(HudCanvas canvas, float tx, float ty, float tw, float fraction, HudMenu.Slider slider, boolean live, long now) {
      boolean held = this.dragging != null && slider.key != null && slider.key.equals(this.dragging.key);
      float f = Math.max(0.0F, Math.min(1.0F, fraction));
      float shownF;
      if (slider.key != null && !held) {
         shownF = this.motion.to(slider.key, f, now, 120L);
      } else {
         shownF = held ? this.dragging.shown(f) : f;
         if (slider.key != null) {
            this.motion.snap(slider.key, shownF, now);
         }
      }

      float knob = this.look.u(20.0F);
      float kx = tx + tw * shownF - knob / 2.0F;
      float ky = ty + this.look.u(3.0F) - knob / 2.0F;
      if (this.look.modern) {
         Gfx.roundRect(canvas, tx, ty, tw, this.look.u(6.0F), this.look.u(3.0F), 620756991);
         Gfx.roundRect(canvas, tx, ty, tw * shownF, this.look.u(6.0F), this.look.u(3.0F), MenuLook.ACCENT);
         Gfx.circle(canvas, kx + knob / 2.0F, ky + knob / 2.0F, knob / 2.0F, MenuLook.ACCENT);
         Gfx.circle(canvas, kx + knob / 2.0F, ky + knob / 2.0F, knob / 2.0F - this.look.u(3.0F), -1);
      } else {
         Gfx.rect(canvas, tx, ty, tw, this.look.u(6.0F), -12960961);
         Gfx.rect(canvas, tx, ty, tw * shownF, this.look.u(6.0F), MenuLook.ACCENT);
         Gfx.rect(canvas, kx, ky, knob, knob, MenuLook.ACCENT);
         Gfx.rect(canvas, kx + this.look.u(3.0F), ky + this.look.u(3.0F), knob - this.look.u(6.0F), knob - this.look.u(6.0F), -1);
      }

      slider.x = Math.round(tx);
      slider.width = Math.round(tw);
      this.hit(live, Math.round(tx - knob / 2.0F), Math.round(ty - this.look.u(12.0F)), Math.round(tw + knob), this.look.ui(30.0F), new Hits.Action() {
         @Override
         public void run(int button) {
            HudMenu.this.dragging = slider;
            slider.at(HudMenu.this.lastMouseX);
         }
      });
   }

   private void plusModal(HudCanvas canvas, long now, int mouseX, int mouseY) {
      HudModule module = this.plusOffer;
      if (module != null) {
         float shown = Curves.easeOut(clamp01((float)(now - this.plusOfferAt) / 180.0F));
         Gfx.pushAlpha(shown);
         Gfx.rect(canvas, this.windowX, this.windowY, this.windowWidth, this.windowHeight, -1207959552);
         this.hits.add(this.windowX, this.windowY, this.windowWidth, this.windowHeight, new Runnable() {
            @Override
            public void run() {
               HudMenu.this.plusOffer = null;
            }
         });
         String title = Lang.tr("menu.plus.title", ModuleText.name(module));
         float titleSize = this.look.u(24.0F);
         float titleW = Type.width(canvas, title, Type.Face.BOLD, titleSize);
         float icon = this.look.u(30.0F);
         float titleX = this.windowX + (this.windowWidth - titleW - icon - this.look.u(10.0F)) / 2.0F;
         float titleY = this.windowY + this.look.u(136.0F);
         PxArt.module(canvas, module.id(), titleX, titleY - this.look.u(2.0F), icon);
         Type.draw(canvas, title, titleX + icon + this.look.u(10.0F), titleY, Type.Face.BOLD, titleSize, -1);
         float closeX = this.windowX + this.look.u(1031.0F);
         float closeY = this.windowY + this.look.u(126.0F);
         float closeLit = this.hover("plus:x", Hits.over(mouseX, mouseY, Math.round(closeX), Math.round(closeY), this.look.ui(28.0F), this.look.ui(28.0F)), now);
         Px.bevel(
            canvas,
            closeX,
            closeY,
            this.look.u(28.0F),
            this.look.u(28.0F),
            this.look.u(4.0F),
            MenuLook.mix(-14013650, -13355718, closeLit),
            452984831,
            this.look.u(2.0F),
            1711276032,
            this.look.u(3.0F)
         );
         PxArt.icon(canvas, "x", closeX + this.look.u(7.0F), closeY + this.look.u(7.0F), this.look.u(14.0F), true, -1);
         this.hits.add(Math.round(closeX), Math.round(closeY), this.look.ui(28.0F), this.look.ui(28.0F), new Runnable() {
            @Override
            public void run() {
               HudMenu.this.plusOffer = null;
            }
         });
         float cardY = this.windowY + this.look.u(192.0F);
         float cardW = this.look.u(438.0F);
         float cardH = this.look.u(433.0F);
         this.plusCard(canvas, this.windowX + this.look.u(152.0F), cardY, cardW, cardH, false, mouseX, mouseY, now);
         this.plusCard(canvas, this.windowX + this.look.u(610.0F), cardY, cardW, cardH, true, mouseX, mouseY, now);
         String foot = Lang.tr("menu.plus.footer");
         float footW = Type.width(canvas, foot, Type.Face.REGULAR, this.look.u(12.0F));
         Type.draw(
            canvas,
            foot,
            this.windowX + (this.windowWidth - footW) / 2.0F,
            cardY + cardH + this.look.u(12.0F),
            Type.Face.REGULAR,
            this.look.u(12.0F),
            -2131890194
         );
         Gfx.popAlpha();
      }
   }

   private void plusCard(HudCanvas canvas, float x, float y, float w, float h, boolean diamond, int mouseX, int mouseY, long now) {
      int edge = diamond ? -13664808 : -2055640;
      int fill = diamond ? -16051152 : -14805493;
      Px.framed(
         canvas, x, y, w, h, this.look.u(10.0F), edge, this.look.u(3.0F), this.look.u(8.0F), fill, 234881023, this.look.u(3.0F), 1073741824, this.look.u(5.0F)
      );
      this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable() {
         @Override
         public void run() {
         }
      });
      if (diamond) {
         float img = this.look.u(190.0F);
         PxArt.picture(canvas, "diamond_case.png", x + w - img - this.look.u(28.0F), y + this.look.u(170.0F), img, img / PxArt.aspect("diamond_case.png"));
      } else {
         float imgH = this.look.u(355.0F);
         float imgW = imgH * PxArt.aspect("plus_hero.png");
         PxArt.picture(canvas, "plus_hero.png", x + w - imgW - this.look.u(3.0F), y + h - imgH - this.look.u(3.0F), imgW, imgH);
      }

      float left = x + this.look.u(20.0F);
      PlusMark.drawPlain(canvas, left, y + this.look.u(25.0F), this.look.u(28.0F), diamond);
      String price = diamond ? "539 ₽" : "299 ₽";
      float priceW = Type.draw(canvas, price, left, y + this.look.u(72.0F), Type.Face.BOLD, this.look.u(36.0F), -1);
      Type.draw(
         canvas, Lang.tr("menu.plus.period"), left + priceW + this.look.u(8.0F), y + this.look.u(92.0F), Type.Face.REGULAR, this.look.u(15.0F), -1460801554
      );
      int accent = diamond ? -11552513 : -672468;
      Type.draw(
         canvas,
         Lang.tr(diamond ? "menu.plus.diamond_tagline" : "menu.plus.tagline"),
         left,
         y + this.look.u(116.0F),
         Type.Face.BOLD,
         this.look.u(15.0F),
         accent
      );
      String[][] perks = diamond
         ? new String[][]{{"badge", "menu.plus.perk_all"}, {"sparkle", "menu.plus.perk_instant"}}
         : new String[][]{
            {"ruby", "menu.plus.perk_rubies"},
            {"sparkle", "menu.plus.perk_pass"},
            {"chest", "menu.plus.perk_chests"},
            {"shard", "menu.plus.perk_shards"},
            {"sparkle", "menu.plus.perk_visuals"},
            {"badge", "menu.plus.perk_badge"}
         };
      float py = y + this.look.u(152.0F);

      for (String[] perk : perks) {
         float iconSize = this.look.u(18.0F);
         if ("ruby".equals(perk[0]) || "shard".equals(perk[0])) {
            PxArt.picture(canvas, perk[0] + "-24.png", left, py, iconSize, iconSize);
         } else if ("badge".equals(perk[0])) {
            Gfx.notchRing(canvas, left, py, iconSize, iconSize, this.look.u(2.0F), this.look.u(2.0F), -672468);
            Gfx.rect(canvas, left + this.look.u(7.0F), py + this.look.u(7.0F), this.look.u(4.0F), this.look.u(4.0F), -672468);
         } else {
            PxArt.icon(canvas, "chest".equals(perk[0]) ? "chest" : "sparkle", left, py, iconSize, false, -1);
         }

         List<String> lines = wrapFace(canvas, Lang.tr(perk[1]), this.look.u(diamond ? 200.0F : 210.0F), this.look.u(13.0F), Type.Face.BOLD);

         for (int i = 0; i < lines.size(); i++) {
            Type.draw(
               canvas,
               lines.get(i),
               left + iconSize + this.look.u(14.0F),
               py + this.look.u(1.0F) + i * this.look.u(16.0F),
               Type.Face.BOLD,
               this.look.u(13.0F),
               -1
            );
         }

         py += this.look.u(17.0F) + lines.size() * this.look.u(16.0F);
      }

      float by = y + h - this.look.u(67.0F);
      float bw = w - this.look.u(40.0F);
      float bh = this.look.u(42.0F);
      boolean over = Hits.over(mouseX, mouseY, Math.round(left), Math.round(by), Math.round(bw), Math.round(bh));
      float lit = this.hover("plus:buy:" + diamond, over, now);
      int base = diamond ? -11552513 : -672468;
      Px.bevel(
         canvas,
         left,
         by,
         bw,
         bh,
         this.look.u(4.0F),
         MenuLook.mix(base, Px.shade(base, 0.15F), lit),
         Px.shade(base, 0.35F),
         this.look.u(3.0F),
         Px.shade(base, -0.3F),
         this.look.u(4.0F)
      );
      String label = Lang.tr(diamond ? "menu.plus.buy_diamond" : "menu.plus.buy");
      float lw = Type.width(canvas, label, Type.Face.BOLD, this.look.u(14.0F));
      Type.draw(
         canvas,
         label,
         left + (bw - lw) / 2.0F,
         by + (bh - this.look.u(14.0F) * 1.2F) / 2.0F - this.look.u(1.0F),
         Type.Face.BOLD,
         this.look.u(14.0F),
         diamond ? -16378837 : -14017534
      );
      this.hits.add(Math.round(left), Math.round(by), Math.round(bw), Math.round(bh), new Runnable() {
         @Override
         public void run() {
            if (HudMenu.this.host.canOpenLinks()) {
               HudMenu.this.host.open(diamond ? "millida://plus?tier=diamond" : "millida://plus?tier=plus");
            }

            HudMenu.this.plusOffer = null;
         }
      });
   }

   void offerPlus(String moduleId) {
      this.plusOffer = this.hud.registry().get(moduleId);
      this.plusOfferAt = this.frameNow;
   }

   boolean plusOpen() {
      return this.plusOffer != null;
   }

   void closePlus() {
      this.plusOffer = null;
   }

   static String fitBold(HudCanvas canvas, String text, float width, float size) {
      return fitFace(canvas, text, width, size, Type.Face.BOLD);
   }

   static String fitFace(HudCanvas canvas, String text, float width, float size, Type.Face face) {
      if (text == null) {
         return "";
      } else if (Type.width(canvas, text, face, size) <= width) {
         return text;
      } else {
         String cut = text;

         while (!cut.isEmpty() && Type.width(canvas, cut + "…", face, size) > width) {
            cut = cut.substring(0, cut.length() - 1);
         }

         return cut + "…";
      }
   }

   private String tileNote(HudModule module) {
      if ("frame_generation".equals(module.id())) {
         switch (FrameBoost.work()) {
            case WORKING:
               int real = FrameBoost.realPerSecond();
               int shown = FrameBoost.shownPerSecond();
               return real > 0 && shown > real ? Lang.tr("menu.fg.working", real, shown) : Lang.tr("menu.fg.starting");
            case RESTING:
               int hz = FrameBoost.refreshHz();
               return hz > 0 ? Lang.tr("menu.fg.resting", hz) : Lang.tr("menu.fg.resting_plain");
            case FAILED:
               return Lang.tr("menu.fg.failed");
            default:
               return Lang.tr("menu.fg.in_game");
         }
      } else if ("upscaling".equals(module.id())) {
         return FrameBoost.upscaleLive()
            ? Lang.tr("menu.upscale.note", Math.round(FrameBoost.renderScale() * 100.0F))
            : Lang.tr(FrameBoost.upscaleAuto() ? "menu.upscale.waiting" : "menu.fg.in_game");
      } else {
         return null;
      }
   }

   static String fit(HudCanvas canvas, Theme theme, String text, float width, float size) {
      if (text == null) {
         return "";
      } else if (theme.labelWidth(canvas, text, size, false) <= width) {
         return text;
      } else {
         String cut = text;

         while (!cut.isEmpty() && theme.labelWidth(canvas, cut + "…", size, false) > width) {
            cut = cut.substring(0, cut.length() - 1);
         }

         return cut + "…";
      }
   }

   private void moduleSettings(
      HudCanvas canvas, Theme theme, HudModule module, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now
   ) {
      final ModuleState state = this.hud.state(module.id());
      boolean backHover = Hits.over(mouseX, mouseY, x - 2, headerY, 20, 20);
      theme.icon(canvas, 57458, x - 2, headerY + 3, 14.0F, mix(theme.mutedColor(), theme.textColor(), this.hover("back", backHover, now)));
      this.hits.add(x - 2, headerY, 20, 20, new Runnable() {
         @Override
         public void run() {
            HudMenu.this.selected = null;
            HudMenu.this.scroll = 0;
         }
      });
      boolean usable = this.hud.available(module) && !this.hud.blockedByServer(module) && !this.hud.locked(module);
      int right = x + width;
      if (usable) {
         int toggleX = right - theme.toggleWidth();
         int toggleY = headerY + (20 - theme.toggleHeight()) / 2;
         float slide = this.motion.to("t:" + module.id(), state.enabled() ? 1.0F : 0.0F, now);
         boolean hover = Hits.over(mouseX, mouseY, toggleX, toggleY, theme.toggleWidth(), theme.toggleHeight());
         this.pressIn(canvas, theme, toggleX, toggleY, theme.toggleWidth(), theme.toggleHeight(), now);
         theme.toggleAt(canvas, toggleX, toggleY, slide, hover);
         canvas.pop();
         this.hits.add(toggleX - 2, headerY, theme.toggleWidth() + 4, 20, new Runnable() {
            @Override
            public void run() {
               state.toggleByPlayer();
               UiSounds.toggle(state.enabled());
               HudMenu.this.hud.save();
            }
         });
         right = toggleX - 8;
      }

      theme.label(canvas, fit(canvas, theme, ModuleText.name(module), right - x - 18, 11.0F), x + 16, headerY + 3.3999996F, 11.0F, true, theme.textColor());
      theme.divider(canvas, x, headerY + 20 + 6, width);
      String note = this.hud.locked(module)
         ? Lang.tr("menu.module.plus")
         : (
            !this.hud.available(module)
               ? Lang.tr("menu.module.unavailable")
               : (
                  this.hud.policy().withheld(module.id())
                     ? Lang.tr("menu.module.anarchy")
                     : (this.hud.blockedByServer(module) ? Lang.tr("menu.module.blocked") : ModuleText.description(module))
               )
         );
      List<HudMenu.Row> rows = this.rows(module, state);
      List<String> noteLines = wrap(canvas, theme, note, width, 7.5F);
      int content = noteLines.size() * 12 + 6 + rows.size() * 24;
      this.scrollMax = Math.max(0, content - (bottom - top));
      this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
      canvas.clip(x - 2, top - 1, x + width + 2, bottom);
      int y = top - this.scroll;

      for (String line : noteLines) {
         theme.label(canvas, line, x, y, 7.5F, false, theme.mutedColor());
         y += 12;
      }

      y += 6;

      for (HudMenu.Row row : rows) {
         if (y + 24 >= top && y <= bottom) {
            row.draw(canvas, theme, x, y, width, mouseX, mouseY, now, mouseY >= top && mouseY < bottom);
         }

         y += 24;
      }

      canvas.unclip();
      this.scrollbar(canvas, theme, x + width + 6, top, bottom - top, content);
   }

   void hit(boolean live, int x, int y, int width, int height, Hits.Action action) {
      if (live) {
         this.hits.add(x, y, width, height, action);
      }
   }

   void hit(boolean live, int x, int y, int width, int height, Runnable action) {
      if (live) {
         this.hits.add(x, y, width, height, action);
      }
   }

   List<HudMenu.Row> rows(HudModule module, ModuleState state) {
      List<HudMenu.Row> rows = new ArrayList<>();
      if (!this.hud.keySpace().isEmpty() && module.bindable()) {
         rows.add(
            new HudMenu.Row(Lang.tr("menu.module.key")) {
               @Override
               void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                  String name = HudMenu.this.hud.keyName(state.toggleKey());
                  boolean waiting = module.id().equals(HudMenu.this.capturing) && HudMenu.this.capturingOption == null;
                  String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
                  String mode = state.holdKey() ? Lang.tr("menu.module.hold") : Lang.tr("menu.module.toggle");
                  int modeX = HudMenu.this.dropdownControl(
                     canvas,
                     theme,
                     right,
                     y,
                     Math.max(70, room / 2),
                     mode,
                     mouseX,
                     mouseY,
                     live,
                     Arrays.asList(Lang.tr("menu.module.toggle"), Lang.tr("menu.module.hold")),
                     state.holdKey() ? 1 : 0,
                     new HudMenu.Pick() {
                        @Override
                        public void pick(int index) {
                           state.holdKey(index == 1);
                        }
                     }
                  );
                  int keyWidth = Math.round(theme.labelWidth(canvas, key, 7.5F, true)) + 16;
                  int keyX = modeX - 8 - keyWidth;
                  HudMenu.this.keyChip(canvas, theme, keyX, y + 4, keyWidth, key, waiting, now);
                  HudMenu.this.hit(live, keyX, y, keyWidth, 24, new Runnable() {
                     @Override
                     public void run() {
                        HudMenu.this.capturing = module.id();
                     }
                  });
               }
            }
         );
      }

      for (HudOption option : module.allOptions()) {
         if (option.visible()) {
            HudMenu.Row row = this.optionRow(module, state, option);
            if (row != null) {
               rows.add(row);
            }
         }
      }

      if (module.positioned()) {
         rows.add(
            new HudMenu.Row(Lang.tr("menu.module.scale")) {
               @Override
               void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                  float min = 0.5F;
                  float max = 3.0F;
                  HudMenu.this.slider(
                     canvas,
                     theme,
                     right,
                     y,
                     room,
                     (state.scale() - 0.5F) / 2.5F,
                     Math.round(state.scale() * 100.0F) + "%",
                     mouseX,
                     mouseY,
                     live,
                     new HudMenu.Slider("sl:" + module.id() + ":scale") {
                        @Override
                        void set(float fraction) {
                           state.scale(0.5F + 2.5F * fraction);
                        }
                     }
                  );
               }
            }
         );
         rows.add(new HudMenu.Row(Lang.tr("menu.module.position")) {
            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
               HudMenu.this.button(canvas, theme, right, y, Lang.tr("menu.module.restore"), mouseX, mouseY, live, new Runnable() {
                  @Override
                  public void run() {
                     state.resetPlacement();
                     HudMenu.this.hud.save();
                  }
               });
            }
         });
      }

      rows.add(new HudMenu.Row(Lang.tr("menu.module.all_settings")) {
         @Override
         void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
            HudMenu.this.button(canvas, theme, right, y, Lang.tr("menu.module.reset"), mouseX, mouseY, live, new Runnable() {
               @Override
               public void run() {
                  boolean on = state.enabled();
                  state.reset();
                  state.enabled(on);
                  HudMenu.this.hud.save();
               }
            });
         }
      });
      return rows;
   }

   void slider(
      HudCanvas canvas, Theme theme, int right, int y, int room, float fraction, String value, int mouseX, int mouseY, boolean live, HudMenu.Slider slider
   ) {
      int valueWidth = Math.round(theme.labelWidth(canvas, value, 7.5F, false)) + 8;
      int trackWidth = Math.max(48, Math.min(136, room - valueWidth - 8));
      int trackX = right - valueWidth - 8 - trackWidth;
      boolean held = this.dragging != null && (this.dragging == slider || slider.key != null && slider.key.equals(this.dragging.key));
      boolean hover = Hits.over(mouseX, mouseY, trackX - 4, y, trackWidth + 8, 24);
      float shownFraction = fraction;
      if (held) {
         shownFraction = this.dragging.shown(fraction);
      }

      if (slider.key != null) {
         if (held) {
            this.motion.snap(slider.key, shownFraction, this.frameNow);
         } else {
            shownFraction = this.motion.to(slider.key, fraction, this.frameNow, 120L);
         }
      }

      theme.slider(canvas, trackX, y + 7, trackWidth, shownFraction, hover || held);
      theme.label(canvas, value, right - valueWidth + 8, y + 7.5F, 7.5F, false, theme.mutedColor());
      slider.x = trackX;
      slider.width = trackWidth;
      this.hit(live, trackX - 4, y, trackWidth + 8, 24, new Hits.Action() {
         @Override
         public void run(int button) {
            HudMenu.this.dragging = slider;
            slider.at(HudMenu.this.lastMouseX);
         }
      });
   }

   void button(HudCanvas canvas, Theme theme, int right, int y, String label, int mouseX, int mouseY, boolean live, Runnable action) {
      int width = Math.round(theme.labelWidth(canvas, label, 9.0F, false)) + 20;
      int x = right - width;
      int by = y + 3;
      float lit = this.hover("b:" + label + ":" + y, Hits.over(mouseX, mouseY, x, by, width, 18), this.frameNow);
      this.pressIn(canvas, theme, x, by, width, 18, this.frameNow);
      theme.button(canvas, x, by, width, 18, label, false, false);
      if (lit > 0.01F) {
         Gfx.pushAlpha(lit);
         theme.button(canvas, x, by, width, 18, label, true, false);
         Gfx.popAlpha();
      }

      canvas.pop();
      this.hit(live, x, y, width, 24, action);
   }

   private void keyChip(HudCanvas canvas, Theme theme, int x, int y, int width, String key, boolean waiting, long now) {
      float wait = this.motion.to("kc:" + x + ":" + y, waiting ? 1.0F : 0.0F, now, 120L);
      this.pressIn(canvas, theme, x, y, width, 15, now);
      String shown = fitBold(canvas, key, width - this.look.u(12.0F), this.look.u(12.0F));
      this.look.button(canvas, x, y, width, 15.0F, shown, MenuLook.Kind.DARK, 0.0F, false, this.look.u(12.0F));
      if (wait > 0.01F) {
         Gfx.pushAlpha(wait);
         this.look.button(canvas, x, y, width, 15.0F, shown, MenuLook.Kind.GREEN, 0.0F, false, this.look.u(12.0F));
         Gfx.popAlpha();
      }

      canvas.pop();
   }

   boolean plusLocked(HudModule module, HudOption.Choice choice, int index) {
      return index >= 0 && index < choice.values.size() && choice.plus(choice.values.get(index)) && !this.hud.plus(module);
   }

   boolean[] plusLocks(HudModule module, HudOption.Choice choice) {
      if (!choice.hasPlus()) {
         return null;
      } else {
         boolean[] out = new boolean[choice.values.size()];

         for (int i = 0; i < out.length; i++) {
            out[i] = this.plusLocked(module, choice, i);
         }

         return out;
      }
   }

   private static List<String> choiceLabels(HudModule module, HudOption.Choice choice) {
      List<String> out = new ArrayList<>();

      for (int i = 0; i < choice.values.size(); i++) {
         out.add(ModuleText.choice(module, choice, i));
      }

      return out;
   }

   HudMenu.Row optionRow(HudModule module, ModuleState state, HudOption option) {
      if (option instanceof HudOption.Toggle) {
         return new HudMenu.Row(ModuleText.option(module, option)) {
            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
               int x = right - theme.toggleWidth();
               int ty = y + (24 - theme.toggleHeight()) / 2;
               boolean on = state.bool(option.id);
               boolean hover = Hits.over(mouseX, mouseY, x, ty, theme.toggleWidth(), theme.toggleHeight());
               HudMenu.this.pressIn(canvas, theme, x, ty, theme.toggleWidth(), theme.toggleHeight(), now);
               theme.toggleAt(canvas, x, ty, HudMenu.this.motion.to("o:" + state.module().id() + ":" + option.id, on ? 1.0F : 0.0F, now), hover);
               canvas.pop();
               HudMenu.this.hit(live, x - 4, y, theme.toggleWidth() + 8, 24, new Runnable() {
                  @Override
                  public void run() {
                     state.set(option.id, !state.bool(option.id));
                     UiSounds.toggle(state.bool(option.id));
                     HudMenu.this.hud.save();
                  }
               });
            }
         };
      } else if (option instanceof HudOption.Range) {
         final HudOption.Range range = (HudOption.Range)option;
         return new HudMenu.Row(ModuleText.option(module, option)) {
            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
               int current = state.integer(option.id);
               float fraction = range.max == range.min ? 0.0F : (float)(current - range.min) / (range.max - range.min);
               HudMenu.this.slider(
                  canvas,
                  theme,
                  right,
                  y,
                  room,
                  fraction,
                  current + (range.unit.isEmpty() ? "" : " " + ModuleText.unit(module, range)),
                  mouseX,
                  mouseY,
                  live,
                  new HudMenu.Slider("sl:" + module.id() + ":" + option.id) {
                     @Override
                     void set(float f) {
                        int raw = range.min + Math.round((range.max - range.min) * f);
                        int snapped = range.min + Math.round((float)(raw - range.min) / range.step) * range.step;
                        state.set(option.id, Math.max(range.min, Math.min(range.max, snapped)));
                     }
                  }
               );
            }
         };
      } else if (option instanceof HudOption.Choice) {
         final HudOption.Choice choice = (HudOption.Choice)option;
         return new HudMenu.Row(ModuleText.option(module, option)) {
            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
               String label = ModuleText.choice(module, choice, state.get(option.id));
               int current = choice.values.indexOf(choice.validate(state.get(option.id)));
               HudMenu.this.dropdownControl(
                  canvas,
                  theme,
                  right,
                  y,
                  room,
                  label,
                  mouseX,
                  mouseY,
                  live,
                  HudMenu.choiceLabels(module, choice),
                  current,
                  HudMenu.this.plusLocks(module, choice),
                  new HudMenu.Pick() {
                     @Override
                     public void pick(int index) {
                        state.set(option.id, choice.values.get(index));
                     }
                  }
               );
            }
         };
      } else if (option instanceof HudOption.Key) {
         return new HudMenu.Row(ModuleText.option(module, option)) {
            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
               String name = HudMenu.this.hud.keyName(state.text(option.id));
               boolean waiting = module.id().equals(HudMenu.this.capturing) && option.id.equals(HudMenu.this.capturingOption);
               String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
               int keyWidth = Math.round(theme.labelWidth(canvas, key, 7.5F, true)) + 16;
               int keyX = right - keyWidth;
               HudMenu.this.keyChip(canvas, theme, keyX, y + 4, keyWidth, key, waiting, now);
               HudMenu.this.hit(live, keyX, y, keyWidth, 24, new Runnable() {
                  @Override
                  public void run() {
                     HudMenu.this.capturing = module.id();
                     HudMenu.this.capturingOption = option.id;
                  }
               });
            }
         };
      } else if (option instanceof HudOption.Text) {
         final HudOption.Text text = (HudOption.Text)option;
         return new HudMenu.Row(ModuleText.option(module, option)) {
            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
               int fy = y + 3;
               boolean focused = HudMenu.this.optionText.on(module.id(), option.id);
               theme.input(
                  canvas,
                  right - room,
                  fy,
                  room,
                  18,
                  HudMenu.fit(canvas, theme, state.text(option.id), room - 12, 7.5F),
                  Lang.tr("menu.module.text_empty"),
                  focused
               );
               HudMenu.this.hit(live, right - room, y, room, 24, new Runnable() {
                  @Override
                  public void run() {
                     HudMenu.this.optionText.begin(state, text);
                  }
               });
            }
         };
      } else if (!(option instanceof HudOption.Color)) {
         return null;
      } else {
         final HudOption.Color color = (HudOption.Color)option;
         return new HudMenu.Row(ModuleText.option(module, option)) {
            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
               List<Integer> presets = color.presets;
               final int size = 11;
               int step = size + 6;
               int current = state.integer(option.id);
               final int customX = right - size;
               final int customY = y + (24 - size) / 2;
               boolean custom = !presets.contains(current);
               if (custom) {
                  theme.swatch(canvas, customX, customY, size, current, true);
               } else {
                  boolean hover = Hits.over(mouseX, mouseY, customX - 1, customY - 1, size + 2, size + 2);
                  Gfx.outline(canvas, customX, customY, size, size, 2.5F, 0.75F, hover ? theme.textColor() : theme.mutedColor());
                  theme.icon(canvas, 57665, customX + 1.5F, customY + 1.5F, size - 3.0F, hover ? theme.textColor() : theme.mutedColor());
               }

               HudMenu.this.hit(live, customX - 3, y, size + 6, 24, new Runnable() {
                  @Override
                  public void run() {
                     HudMenu.this.popup(HudMenu.this.new ColorPicker(state, option.id, customX + size, customY + size));
                  }
               });
               int fit = Math.max(1, Math.min(presets.size(), (room - step) / step));
               int x = customX - fit * step;

               for (int i = 0; i < fit; i++) {
                  final int value = presets.get(i);
                  float chosen = HudMenu.this.motion.to("sw:" + module.id() + ":" + option.id + ":" + i, value == current ? 1.0F : 0.0F, now, 120L);
                  int sy = y + (24 - size) / 2;
                  HudMenu.this.pressIn(canvas, theme, x, sy, size, size, now);
                  theme.swatch(canvas, x, sy, size, value, false);
                  if (chosen > 0.01F) {
                     Gfx.pushAlpha(chosen);
                     theme.swatch(canvas, x, sy, size, value, true);
                     Gfx.popAlpha();
                  }

                  canvas.pop();
                  HudMenu.this.hit(live, x - 2, y, step, 24, new Runnable() {
                     @Override
                     public void run() {
                        state.set(option.id, value);
                        HudMenu.this.hud.save();
                     }
                  });
                  x += step;
               }
            }
         };
      }
   }

   int switchRow(
      HudCanvas canvas,
      Theme theme,
      int x,
      int y,
      int width,
      String title,
      String hint,
      boolean on,
      int mouseX,
      int mouseY,
      long now,
      String key,
      Runnable action
   ) {
      int height = 32;
      this.staggerIn(canvas, theme, now);
      theme.label(canvas, title, x, y + 3, 9.0F, false, theme.textColor());
      theme.label(canvas, hint, x, y + 17, 7.5F, false, theme.mutedColor() & -1325400065);
      int tx = x + width - theme.toggleWidth();
      int ty = y + (height - theme.toggleHeight()) / 2;
      boolean hover = Hits.over(mouseX, mouseY, tx, ty, theme.toggleWidth(), theme.toggleHeight());
      this.pressIn(canvas, theme, tx, ty, theme.toggleWidth(), theme.toggleHeight(), now);
      theme.toggleAt(canvas, tx, ty, this.motion.to(key, on ? 1.0F : 0.0F, now), hover);
      canvas.pop();
      this.hits.add(x, y, width, height, action);
      theme.divider(canvas, x, y + height, width);
      this.staggerOut(canvas);
      return y + height + 2;
   }

   // FriendsFeed.feed() y CloudConfigs.clouds() eliminados del fork (social).

   void closed() {
      if (this.assembly.showing()) {
         this.assembly.cancel();
      }

      for (MenuPage each : this.pageObjects.values()) {
         each.closed();
      }

      this.capturing = null;
      this.capturingOption = null;
      this.dragging = null;
      this.optionText.end();
   }

   void toggle(HudCanvas canvas, Theme theme, int x, int y, boolean on, boolean hover, String key, long now) {
      this.pressIn(canvas, theme, x, y, theme.toggleWidth(), theme.toggleHeight(), now);
      theme.toggleAt(canvas, x, y, this.motion.to(key, on ? 1.0F : 0.0F, now), hover);
      canvas.pop();
   }

   static List<String> wrap(HudCanvas canvas, Theme theme, String text, float width, float size) {
      List<String> out = new ArrayList<>();
      StringBuilder line = new StringBuilder();

      for (String word : text.split(" ")) {
         String candidate = line.length() == 0 ? word : line + " " + word;
         if (line.length() != 0 && !(theme.labelWidth(canvas, candidate, size, false) <= width)) {
            out.add(fit(canvas, theme, line.toString(), width, size));
            line.setLength(0);
            line.append(word);
         } else {
            line.setLength(0);
            line.append(candidate);
         }

         if (out.size() >= 6) {
            break;
         }
      }

      if (line.length() > 0 && out.size() < 6) {
         out.add(fit(canvas, theme, line.toString(), width, size));
      }

      return out;
   }

   void popup(HudMenu.Popup next) {
      if (this.popup != null && this.popup != next) {
         this.leavingPopup = this.popup;
         this.leavingAt = this.frameNow;
      }

      this.popup = next;
   }

   void menuList(int x, int y, List<String> labels, HudMenu.Pick pick) {
      int width = this.look.ui(200.0F);
      this.popup(new HudMenu.Dropdown(x - width, y, y + 4, width, labels, -1, pick));
   }

   void pickList(int x, int top, int bottom, int width, List<String> labels, int selected, HudMenu.Pick pick) {
      this.popup(new HudMenu.Dropdown(x, top, bottom, width, labels, selected, pick));
   }

   void showDropdown(List<String> labels, int selected, int x, int top, int width) {
      this.popup(new HudMenu.Dropdown(x, top, top + 18, width, labels, selected, new HudMenu.Pick() {
         @Override
         public void pick(int index) {
         }
      }));
   }

   void showPicker(String moduleId, String optionId, int x, int y) {
      ModuleState state = this.hud.state(moduleId);
      if (state != null && state.module().option(optionId) instanceof HudOption.Color) {
         this.popup(new HudMenu.ColorPicker(state, optionId, x, y));
      }
   }

   private void renderPopup(HudCanvas canvas, Theme theme, int mouseX, int mouseY, long now) {
      if (this.leavingPopup != null) {
         float t = clamp01((float)(now - this.leavingAt) / 120.0F);
         if (!(t >= 1.0F) && this.leavingPopup != this.popup) {
            int mark = this.hits.size();
            this.popupFrame(canvas, theme, this.leavingPopup, 1.0F - theme.curve(t), -100000, -100000, now);
            this.hits.truncate(mark);
         } else {
            this.leavingPopup = null;
         }
      }

      if (this.popup != null) {
         this.hits.add(0, 0, this.screenWidth, this.screenHeight, new Runnable() {
            @Override
            public void run() {
               HudMenu.this.popup(null);
            }
         });
         if (this.popup.openedAt == 0L) {
            this.popup.openedAt = now;
         }

         float shown = theme.curve(clamp01((float)(now - this.popup.openedAt) / 180.0F));
         this.popupFrame(canvas, theme, this.popup, shown, mouseX, mouseY, now);
      }
   }

   private void popupFrame(HudCanvas canvas, Theme theme, HudMenu.Popup which, float shown, int mouseX, int mouseY, long now) {
      boolean lite = this.lite();
      float grow = lite ? 0.0F : theme.introScale() * 0.6666667F;
      float ox = which.originX();
      float oy = which.originY();
      Gfx.pushAlpha(shown);
      canvas.push();
      canvas.translate(0.0F, lite ? 0.0F : theme.offset((1.0F - shown) * -4.0F));
      if (grow > 0.0F) {
         canvas.translate(ox, oy);
         canvas.scale(1.0F - grow + grow * shown);
         canvas.translate(-ox, -oy);
      }

      which.render(canvas, theme, mouseX, mouseY, now);
      canvas.pop();
      Gfx.popAlpha();
   }

   int dropdownControl(
      HudCanvas canvas,
      Theme theme,
      int right,
      int y,
      int room,
      String label,
      int mouseX,
      int mouseY,
      boolean live,
      List<String> labels,
      int selected,
      HudMenu.Pick pick
   ) {
      return this.dropdownControl(canvas, theme, right, y, room, label, mouseX, mouseY, live, labels, selected, null, pick);
   }

   int dropdownControl(
      HudCanvas canvas,
      Theme theme,
      int right,
      int y,
      int room,
      String label,
      int mouseX,
      int mouseY,
      boolean live,
      List<String> labels,
      int selected,
      boolean[] locked,
      HudMenu.Pick pick
   ) {
      final int width = Math.min(room, Math.max(84, Math.round(Type.width(canvas, label, Type.Face.BOLD, this.look.u(13.0F))) + this.look.ui(48.0F)));
      final int x = right - width;
      final int by = y + 3;
      boolean over = Hits.over(mouseX, mouseY, x, by, width, 18);
      float lit = this.hover("dc:" + x + ":" + y, over, this.frameNow);
      this.pressIn(canvas, theme, x, by, width, 18, this.frameNow);
      this.look.plate(canvas, x, by, width, 18.0F, MenuLook.Kind.DARK, lit, false);
      float size = this.look.u(13.0F);
      float chev = this.look.u(14.0F);
      Type.draw(
         canvas,
         fitBold(canvas, label, width - this.look.u(28.0F) - chev, size),
         x + this.look.u(10.0F),
         by + (18.0F - size * 1.2F) / 2.0F - (this.look.modern ? 0.0F : this.look.u(1.0F)),
         Type.Face.BOLD,
         size,
         -1183762
      );
      PxArt.icon(canvas, "chev-d", x + width - this.look.u(10.0F) - chev, by + (18.0F - chev) / 2.0F, chev, true, -1460801554);
      canvas.pop();
      final int dropWidth = Math.max(width, 110);
      this.hit(live, x, y, width, 24, new Runnable() {
         @Override
         public void run() {
            HudMenu.this.popup(HudMenu.this.new Dropdown(x + width - dropWidth, by, by + 18, dropWidth, labels, selected, locked, pick));
         }
      });
      return x;
   }

   private void pickerButton(HudCanvas canvas, Theme theme, int x, int y, int size, int icon, int mouseX, int mouseY, long now) {
      float lit = this.hover("pk:" + icon, Hits.over(mouseX, mouseY, x, y, size, size), now);
      this.pressIn(canvas, theme, x, y, size, size, now);
      this.look.iconPlate(canvas, x, y, size, size, lit, false);
      theme.icon(canvas, icon, x + size / 4.0F, y + size / 4.0F, size / 2.0F, MenuLook.mix(-1460801554, -1183762, lit));
      canvas.pop();
   }

   static float clamp01(float value) {
      return Math.max(0.0F, Math.min(1.0F, value));
   }

   static int[] whiteFade() {
      int[] out = new int[256];

      for (int x = 0; x < 256; x++) {
         int alpha = Math.round(255.0F * (1.0F - x / 255.0F));
         out[x] = alpha << 24 | 16777215;
      }

      return out;
   }

   static int[] blackFade() {
      int[] out = new int[256];

      for (int y = 0; y < 256; y++) {
         out[y] = Math.round(255.0F * (y / 255.0F)) << 24;
      }

      return out;
   }

   static synchronized int[] hueBar() {
      if (hueBarPixels == null) {
         int[] out = new int[360];

         for (int x = 0; x < 360; x++) {
            out[x] = 0xFF000000 | Color.HSBtoRGB(x / 359.0F, 1.0F, 1.0F);
         }

         hueBarPixels = out;
      }

      return hueBarPixels;
   }

   boolean mouseDown() {
      return this.mouseDown;
   }

   boolean click(int x, int y, int button) {
      this.mouseDown = true;
      this.lastMouseX = x;
      this.lastMouseY = y;
      this.pressX = x;
      this.pressY = y;
      this.pressAt = Math.max(1L, this.frameNow);
      this.endOptionText();
      if (this.searchBar.isOpen() && !this.searchBar.covers(x, y)) {
         this.searchBar.close();
         return true;
      } else {
         return this.grabBar(x, y, button) ? true : this.dragScroll.press(x, y, button, new DragScroll.Press() {
            @Override
            public boolean run(int px, int py, int pressed) {
               if (HudMenu.this.hits.click(px, py, pressed)) {
                  return true;
               } else {
                  MenuPage current = HudMenu.this.popup == null ? HudMenu.this.pageOf(HudMenu.this.page) : null;
                  return current != null && current.click(px, py, pressed);
               }
            }
         });
      }
   }

   private boolean grabBar(int x, int y, int button) {
      if (button == 0 && !this.guide.setup() && this.popup == null && !this.searchBar.isOpen()) {
         MenuPage current = this.pageOf(this.page);
         ScrollPane bar = current == null ? null : current.barAt(x, y);
         if (bar != null && bar.press(x, y)) {
            this.heldBar = bar;
            this.wheelAt = Math.max(1L, this.frameNow);
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   boolean drag(int x, int y) {
      this.lastMouseX = x;
      this.lastMouseY = y;
      if (this.heldBar != null) {
         this.heldBar.drag(y);
         this.wheelAt = Math.max(1L, this.frameNow);
         return true;
      } else if (this.dragScroll.drag(x, y)) {
         return true;
      } else if (this.dragger != null) {
         this.dragger.at(x, y);
         return true;
      } else if (this.dragging != null) {
         this.dragging.at(x);
         return true;
      } else {
         MenuPage current = this.pageOf(this.page);
         return current != null && current.drag(x, y);
      }
   }

   void release() {
      this.mouseDown = false;
      if (this.heldBar != null) {
         this.heldBar.release();
         this.heldBar = null;
      }

      this.dragScroll.release();
      if (this.dragger != null) {
         this.dragger = null;
         this.hud.save();
      }

      if (this.dragging != null) {
         this.dragging.held = -1.0F;
         this.dragging = null;
         this.hud.save();
      }

      MenuPage current = this.pageOf(this.page);
      if (current != null) {
         current.release();
      }
   }

   void openPage(HudMenu.Page which) {
      MenuPage leaving = this.pageOf(this.page);
      if (leaving != null && this.page != which) {
         leaving.left();
      }

      this.page = which;
      this.popup(null);
      this.selected = null;
      MenuPage entered = this.pageOf(which);
      if (entered != null) {
         entered.entered();
      }
   }

   MenuGuide guide() {
      return this.guide;
   }

   float[] milliEdge() {
      MenuPage open = this.pageOf(this.page);
      if (!this.modsWindowActive()
         && !this.guide.setup()
         && !this.guide.active()
         && this.plusOffer == null
         && this.windowWidth > 0
         && (open == null || !open.immersive())) {
         return this.windowY >= this.look.u(105.0F)
            ? new float[]{this.windowX, this.windowY, this.windowWidth}
            : new float[]{this.windowX + this.look.u(260.0F), this.windowY + this.look.u(84.0F), this.look.u(700.0F), this.look.u(84.0F)};
      } else {
         return null;
      }
   }

   MilliView.Host milliHost() {
      return new MilliView.Host() {
         @Override
         public float[] tab() {
            return HudMenu.this.spotOf("milli:tab");
         }

         @Override
         public void showModule(String moduleId) {
            HudModule module = HudMenu.this.hud.registry().get(moduleId);
            if (module != null && HudMenu.this.hud.listed(module) && HudMenu.this.page == HudMenu.Page.MODULES) {
               for (HudMenu.Tab each : HudMenu.Tab.values()) {
                  if (each.page == HudMenu.Page.MODULES && each.group == module.group()) {
                     if (each != HudMenu.this.tab()) {
                        HudMenu.this.openTab(each);
                     }

                     return;
                  }
               }
            }
         }
      };
   }

   void select(String moduleId) {
      HudModule module = moduleId == null ? null : this.hud.registry().get(moduleId);
      this.selected = module != null && this.hud.listed(module) ? module.id() : null;
   }

   void spot(String key, float x, float y, float width, float height) {
      this.spots.put(key, new float[]{x, y, width, height});
   }

   float[] spotOf(String key) {
      return this.spots.get(key);
   }

   void replayIntro(long now) {
      this.openedAt = Math.max(1L, now);
   }

   MenuPage pageOf(HudMenu.Page which) {
      return this.pageObjects.get(which);
   }

   Hud hud() {
      return this.hud;
   }

   HudInterface host() {
      return this.host;
   }

   MenuSearchBar searchBar() {
      return this.searchBar;
   }

   Hits hits() {
      return this.hits;
   }

   Motion motion() {
      return this.motion;
   }

   boolean typing() {
      MenuPage current = this.pageOf(this.page);
      return this.modsWindowActive() && this.modsWindow.typing()
         ? true
         : this.milliPanel.typing() || this.searchBar.isOpen() || this.optionText.active() || current != null && current.typing();
   }

   String searchQuery() {
      return this.searchBar.isOpen() ? this.searchBar.query() : null;
   }

   boolean searchAllowed() {
      MenuPage current = this.pageOf(this.page);
      return this.searchBar.available()
         && !this.guide.active()
         && this.popup == null
         && this.plusOffer == null
         && this.capturing == null
         && !this.optionText.active()
         && this.closingAt == 0L
         && (current == null || !current.typing() && !current.immersive());
   }

   void openFound(MenuSearch.Item item) {
      if (this.modsWindowActive()) {
         this.modsWindow.found(item);
      } else if (item.moduleId != null) {
         HudModule module = this.hud.registry().get(item.moduleId);
         if (module != null && this.hud.listed(module)) {
            this.openTab(item.tab);
            this.selected = module.id();
            if (item.option != null) {
               this.drawerFocus = ModuleText.option(module, item.option);
               this.drawerFocusModule = module.id();
               this.drawerFocusAt = Math.max(1L, this.frameNow);
               this.drawerFocusPlaced = false;
            }
         }
      } else {
         this.openTab(item.tab);
         MenuPage opened = this.pageOf(item.tab.page);
         if (item.settings >= 0 && opened != null) {
            opened.recall(String.valueOf(item.settings));
            opened.scroll = 0;
         }
      }
   }

   private void endOptionText() {
      if (this.optionText.active()) {
         this.optionText.end();
         this.hud.save();
      }
   }

   boolean capturingKey() {
      return this.capturing != null;
   }

   boolean key(int gameCode) {
      int code = "glfw".equals(this.hud.keySpace()) ? SdlKeys.fromGame(gameCode) : gameCode;
      char shortcut = this.typing() ? this.clipboardLetter(code) : 0;
      if (shortcut != 0) {
         this.clipboard(shortcut);
         this.keyTaken = true;
         return true;
      } else if (this.modsWindowActive() && this.modsWindow.typing()) {
         if (this.enter(code)) {
            this.modsWindow.enter(System.currentTimeMillis());
         }

         this.keyTaken = true;
         return true;
      } else if (this.milliPanel.typing() && this.page == HudMenu.Page.MODULES) {
         if (this.enter(code)) {
            this.milliPanel.enter(System.currentTimeMillis());
         }

         this.keyTaken = true;
         return true;
      } else {
         if (this.modsWindowActive() && !this.searchBar.isOpen()) {
            int dx = this.horizontal(code);
            int dy = this.vertical(code);
            boolean press = this.enter(code) || this.spaceKey(code);
            if ((dx != 0 || dy != 0) && this.modsWindow.navigate(dx, dy, false) || press && this.modsWindow.navigate(0, 0, true)) {
               this.keyTaken = true;
               return true;
            }
         }

         boolean taken = this.searchBar.isOpen() ? this.searchBar.key(this.enter(code), this.vertical(code)) : this.searchKey(code) || this.menuKey(code);
         this.keyTaken = taken;
         return taken;
      }
   }

   private int horizontal(int code) {
      if ("glfw".equals(this.hud.keySpace())) {
         return code == 262 ? 1 : (code == 263 ? -1 : 0);
      } else {
         return code == 205 ? 1 : (code == 203 ? -1 : 0);
      }
   }

   private boolean spaceKey(int code) {
      return "glfw".equals(this.hud.keySpace()) ? code == 32 : code == 57;
   }

   private char clipboardLetter(int code) {
      boolean glfw = "glfw".equals(this.hud.keySpace());
      int[] modifiers = glfw ? new int[]{341, 345, 343, 347} : new int[]{29, 157, 219, 220};
      boolean held = false;

      for (int modifier : modifiers) {
         held |= this.hud.keyHeld(modifier);
      }

      if (!held) {
         return '\u0000';
      } else if (code == (glfw ? 86 : 47)) {
         return 'V';
      } else if (code == (glfw ? 67 : 46)) {
         return 'C';
      } else {
         return (char)(code == (glfw ? 'A' : 30) ? 'A' : '\u0000');
      }
   }

   private void clipboard(char action) {
      MenuPage current = !this.searchBar.isOpen() && !this.optionText.active() ? this.pageOf(this.page) : null;
      if (action == 'A') {
         if (this.optionText.active()) {
            this.optionText.selectAll();
         } else if (current != null) {
            current.selectAll();
         }
      } else if (action == 'C') {
         String text = this.searchBar.isOpen()
            ? this.searchBar.query()
            : (this.optionText.active() ? this.optionText.copied() : (current == null ? null : current.copied()));
         Clipboard.set(text);
      } else {
         String pasted = Clipboard.get().replace("\r\n", "\n").replace('\r', '\n');
         if (this.optionText.active()) {
            this.optionText.paste(this.hud.state(this.optionText.moduleId()), pasted);
         } else {
            for (int i = 0; i < pasted.length(); i++) {
               char character = pasted.charAt(i);
               if (character == '\n' || character == '\t') {
                  character = ' ';
               }

               if (this.searchBar.isOpen()) {
                  this.searchBar.type(character);
               } else if (current != null) {
                  current.type(character);
               }
            }
         }
      }
   }

   private boolean searchKey(int code) {
      if (this.ctrl(code)) {
         this.ctrlAt = System.currentTimeMillis();
         return false;
      } else if (this.modsWindowActive() && (this.letterF(code) || this.letterK(code)) && System.currentTimeMillis() - this.ctrlAt < 600L && !this.typing()) {
         this.modsWindow.openSearch();
         return true;
      } else if (this.letterF(code) && System.currentTimeMillis() - this.ctrlAt < 600L && this.searchAllowed()) {
         this.searchBar.open(null);
         return true;
      } else {
         return false;
      }
   }

   private boolean ctrl(int code) {
      return "glfw".equals(this.hud.keySpace())
         ? code == 341 || code == 345 || code == 343 || code == 347
         : code == 29 || code == 157 || code == 219 || code == 220;
   }

   private boolean letterK(int code) {
      return "glfw".equals(this.hud.keySpace()) ? code == 75 : code == 37;
   }

   private boolean letterF(int code) {
      return "glfw".equals(this.hud.keySpace()) ? code == 70 : code == 33;
   }

   private int vertical(int code) {
      if ("glfw".equals(this.hud.keySpace())) {
         return code == 264 ? 1 : (code == 265 ? -1 : 0);
      } else {
         return code == 208 ? 1 : (code == 200 ? -1 : 0);
      }
   }

   private OptionText.Move caretMove(int code) {
      boolean glfw = "glfw".equals(this.hud.keySpace());
      if (code == (glfw ? 263 : 203)) {
         return OptionText.Move.LEFT;
      } else if (code == (glfw ? 262 : 205)) {
         return OptionText.Move.RIGHT;
      } else if (code == (glfw ? 265 : 200)) {
         return OptionText.Move.UP;
      } else if (code == (glfw ? 264 : 208)) {
         return OptionText.Move.DOWN;
      } else if (code == (glfw ? 268 : 199)) {
         return OptionText.Move.HOME;
      } else {
         return code == (glfw ? 269 : 207) ? OptionText.Move.END : null;
      }
   }

   private boolean deleteKey(int code) {
      return code == ("glfw".equals(this.hud.keySpace()) ? 261 : 211);
   }

   private boolean menuKey(int code) {
      return this.menuKey(code, true);
   }

   private boolean menuKey(int code, boolean tabs) {
      if (this.guide.active()) {
         return this.guide.key(code, this.enter(code), this.arrow(code));
      } else if (this.optionText.active()) {
         OptionText.Move move = this.caretMove(code);
         if (move != null) {
            this.optionText.move(move);
            return true;
         } else if (this.deleteKey(code)) {
            this.optionText.delete(this.hud.state(this.optionText.moduleId()));
            return true;
         } else {
            if (this.enter(code) && this.optionText.multiline()) {
               this.optionText.type(this.hud.state(this.optionText.moduleId()), '\n');
            } else if (this.enter(code)) {
               this.endOptionText();
            }

            return true;
         }
      } else if (this.capturing == null) {
         MenuPage current = this.pageOf(this.page);
         if (current != null && current.key(code, this.enter(code))) {
            return true;
         } else {
            int digit = tabs ? this.digit(code) : -1;
            List<HudMenu.Tab> shown = this.tabs();
            if (digit < 1 || digit > shown.size() || this.typing() || this.popup != null || current != null && current.immersive()) {
               return false;
            } else {
               this.openTab(shown.get(digit - 1));
               return true;
            }
         }
      } else {
         ModuleState state = this.hud.state(this.capturing);
         if (state != null && this.capturingOption != null) {
            this.setCaptured(state, KeyBinding.of(this.hud.keySpace(), code));
            this.hud.save();
         } else if (state != null) {
            state.toggleKey(KeyBinding.of(this.hud.keySpace(), code));
            this.hud.save();
         }

         this.capturing = null;
         this.capturingOption = null;
         return true;
      }
   }

   private void setCaptured(ModuleState state, String binding) {
      HudOption option = state.module().option(this.capturingOption);
      if (option instanceof HudOption.Entries) {
         state.set(this.capturingOption, state.entries(this.capturingOption).with(this.capturingEntry, this.capturingField, binding));
      } else {
         state.set(this.capturingOption, binding);
      }
   }

   String keyConflict(HudModule module, String binding) {
      return this.keyConflict(module, null, binding);
   }

   String keyConflict(HudModule module, String optionId, String binding) {
      String local = KeyBinding.in(binding, this.hud.keySpace());
      if (KeyBinding.valid(local) && this.hud.keySpace().equals(KeyBinding.space(local))) {
         int code = KeyBinding.code(local);
         if (this.host.isMenuKey(code)) {
            return Lang.tr("menu.module.key_menu");
         } else {
            int slot = this.digit(code);
            if (slot > 0) {
               return Lang.tr("menu.module.key_hotbar", slot);
            } else {
               for (HudModule other : this.hud.registry().modules()) {
                  if (this.hud.listed(other) && (other != module || optionId != null) && other.bindable()) {
                     ModuleState otherState = this.hud.state(other.id());
                     if (otherState != null && local.equals(KeyBinding.in(otherState.toggleKey(), this.hud.keySpace()))) {
                        return ModuleText.name(other);
                     }
                  }
               }

               for (HudModule otherx : this.hud.registry().modules()) {
                  if (this.hud.listed(otherx)) {
                     ModuleState otherState = this.hud.state(otherx.id());
                     if (otherState != null) {
                        for (HudOption option : otherx.allOptions()) {
                           if (option instanceof HudOption.Key
                              && (otherx != module || !option.id.equals(optionId))
                              && option.visible()
                              && local.equals(KeyBinding.in(otherState.text(option.id), this.hud.keySpace()))) {
                              return ModuleText.name(otherx) + " · " + ModuleText.option(otherx, option);
                           }
                        }
                     }
                  }
               }

               return "glfw".equals(this.hud.keySpace()) ? GameKeys.taken(code, System.currentTimeMillis()) : null;
            }
         }
      } else {
         return null;
      }
   }

   private int digit(int code) {
      if ("glfw".equals(this.hud.keySpace())) {
         return code >= 49 && code <= 57 ? code - 48 : 0;
      } else {
         return code >= 2 && code <= 10 ? code - 1 : 0;
      }
   }

   private int arrow(int code) {
      if ("glfw".equals(this.hud.keySpace())) {
         return code == 262 ? 1 : (code == 263 ? -1 : 0);
      } else {
         return code == 205 ? 1 : (code == 203 ? -1 : 0);
      }
   }

   private boolean enter(int code) {
      String space = this.hud.keySpace();
      return "glfw".equals(space) ? code == 257 || code == 335 : code == 28 || code == 156;
   }

   boolean cancelCapture() {
      if (this.capturing == null) {
         return false;
      } else {
         ModuleState state = this.hud.state(this.capturing);
         if (state != null && this.capturingOption != null) {
            this.setCaptured(state, "");
            this.hud.save();
         } else if (state != null) {
            state.toggleKey("");
            this.hud.save();
         }

         this.capturing = null;
         this.capturingOption = null;
         return true;
      }
   }

   int wheelStep(int x, int y) {
      if (!this.guide.setup() && this.popup == null) {
         int search = this.searchBar.wheelStep(x, y);
         if (search != -1) {
            return search;
         } else if (this.drawerOpen() && this.drawerScrollMax > 0) {
            return Math.round(this.drawerNotch());
         } else {
            MenuPage current = this.pageOf(this.page);
            if (current != null) {
               int own = current.wheelStep(x, y);
               if (own != -1) {
                  return own;
               } else {
                  return current.scrollMax > 0 ? 24 : 0;
               }
            } else {
               return this.scrollMax > 0 ? 24 : 0;
            }
         }
      } else {
         return 0;
      }
   }

   boolean scroll(int x, int y, double amount) {
      if (this.guide.setup()) {
         return true;
      } else {
         this.popup(null);
         if (this.searchBar.scroll(x, y, amount)) {
            return true;
         } else if (this.scrollDrawer(amount)) {
            return true;
         } else if (this.modsWindowActive() && this.modsWindow.wheel(x, y, amount)) {
            return true;
         } else {
            int step = amount > 0.0 ? -24 : 24;
            this.wheelAt = Math.max(1L, this.frameNow);
            MenuPage current = this.pageOf(this.page);
            if (current != null && current.scroll(x, y, amount)) {
               return true;
            } else if (current != null) {
               this.scroller(current).wheel(step, current.scrollMax);
               return true;
            } else {
               this.modulesScroller.wheel(step, this.scrollMax);
               return true;
            }
         }
      }
   }

   boolean type(char character) {
      if ((character == 1 || character == 3 || character == 22) && this.typing()) {
         if (!this.keyTaken) {
            this.clipboard((char)(character == 1 ? 'A' : (character == 3 ? 'C' : 'V')));
         }

         return true;
      } else if (this.modsWindowActive() && this.modsWindow.typing()) {
         return this.modsWindow.type(character);
      } else if (this.milliPanel.typing() && this.page == HudMenu.Page.MODULES) {
         return this.milliPanel.type(character);
      } else if (this.searchBar.isOpen()) {
         return this.searchBar.type(character);
      } else if (this.optionText.active()) {
         return this.optionText.type(this.hud.state(this.optionText.moduleId()), character);
      } else {
         MenuPage typing = this.pageOf(this.page);
         if (typing != null && typing.type(character)) {
            return true;
         } else if (this.keyTaken || !this.searchAllowed()) {
            return false;
         } else if (character == '/' || character == 6) {
            this.searchBar.open(null);
            return true;
         } else if (Character.isLetter(character)) {
            this.searchBar.open(String.valueOf(character));
            return true;
         } else {
            return false;
         }
      }
   }

   void embed(HudMenu.Page which) {
      this.openPage(which);
   }

   void renderEmbedded(
      HudCanvas canvas, MenuLook embedded, int width, int height, int x, int y, int pageWidth, int pageHeight, int mouseX, int mouseY, long now
   ) {
      this.hits.clear();
      this.spots.clear();
      this.frameNow = now;
      this.screenWidth = width;
      this.screenHeight = height;
      Theme theme = this.hud.theme();
      MenuLook.paint(theme);
      this.motion.frame(theme, this.lite(), now);
      this.look = embedded;
      this.renderPage(this.page, canvas, theme, x, y, pageWidth, y, y + pageHeight, mouseX, mouseY, now);
      this.renderPopup(canvas, theme, mouseX, mouseY, now);
   }

   boolean keyEmbedded(int code) {
      char shortcut = this.typing() ? this.clipboardLetter(code) : 0;
      if (shortcut != 0) {
         this.clipboard(shortcut);
         this.keyTaken = true;
         return true;
      } else {
         boolean taken = this.menuKey(code, false);
         this.keyTaken = taken;
         return taken;
      }
   }

   boolean typeEmbedded(char character) {
      if ((character == 1 || character == 3 || character == 22) && this.typing()) {
         if (!this.keyTaken) {
            this.clipboard((char)(character == 1 ? 'A' : (character == 3 ? 'C' : 'V')));
         }

         return true;
      } else if (this.optionText.active()) {
         return this.optionText.type(this.hud.state(this.optionText.moduleId()), character);
      } else {
         MenuPage typing = this.pageOf(this.page);
         return typing != null && typing.type(character);
      }
   }

   boolean backspace() {
      if (this.modsWindowActive() && this.modsWindow.typing()) {
         return this.modsWindow.backspace();
      } else if (this.milliPanel.typing() && this.page == HudMenu.Page.MODULES) {
         return this.milliPanel.backspace();
      } else if (this.searchBar.isOpen()) {
         return this.searchBar.backspace();
      } else if (this.optionText.active()) {
         return this.optionText.backspace(this.hud.state(this.optionText.moduleId()));
      } else {
         MenuPage typing = this.pageOf(this.page);
         return typing != null && typing.backspace();
      }
   }

   String search() {
      return this.search;
   }

   abstract class ActionItem extends HudMenu.DrawerItem {
      final String action;

      ActionItem(String label, String action) {
         super(label);
         this.action = action;
      }

      abstract void run();

      @Override
      float height(HudCanvas canvas) {
         return HudMenu.this.look.u(52.0F);
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         this.label(canvas, x, y + HudMenu.this.look.u(17.0F));
         float bw = Type.width(canvas, this.action, Type.Face.BOLD, HudMenu.this.look.u(13.0F)) + HudMenu.this.look.u(32.0F);
         HudMenu.this.drawerButton(
            canvas,
            x + width - HudMenu.this.look.u(14.0F) - bw,
            y + HudMenu.this.look.u(9.0F),
            bw,
            HudMenu.this.look.u(34.0F),
            this.action,
            MenuLook.Kind.DARK,
            "act:" + this.label,
            mouseX,
            mouseY,
            now,
            new Runnable() {
               @Override
               public void run() {
                  ActionItem.this.run();
               }
            }
         );
      }
   }

   abstract class ChoiceItem extends HudMenu.DrawerItem {
      final List<String> labels;

      ChoiceItem(String label, List<String> labels) {
         super(label);
         this.labels = labels;
      }

      abstract int current();

      abstract void pick(int var1);

      boolean locked(int index) {
         return false;
      }

      private float markHeight() {
         return HudMenu.this.look.u(12.0F);
      }

      private float markRoom(int index) {
         return this.locked(index) ? 2.0F * (PlusMark.width(this.markHeight()) + HudMenu.this.look.u(6.0F)) : 0.0F;
      }

      private List<float[]> place(HudCanvas canvas, float width) {
         List<float[]> out = new ArrayList<>();
         float cx = 0.0F;
         float cy = 0.0F;
         float room = width - HudMenu.this.look.u(28.0F);

         for (int index = 0; index < this.labels.size(); index++) {
            String each = this.labels.get(index);
            float cw = Math.max(
               HudMenu.this.look.u(84.0F),
               Type.width(canvas, each, Type.Face.BOLD, HudMenu.this.look.u(13.0F)) + HudMenu.this.look.u(32.0F) + this.markRoom(index)
            );
            if (cx > 0.0F && cx + cw > room) {
               cx = 0.0F;
               cy += HudMenu.this.look.u(40.0F);
            }

            out.add(new float[]{cx, cy, cw});
            cx += cw + HudMenu.this.look.u(6.0F);
         }

         return out;
      }

      @Override
      float height(HudCanvas canvas) {
         List<float[]> spots = this.place(canvas, HudMenu.this.look.u(385.0F));
         float rows = spots.isEmpty() ? 0.0F : spots.get(spots.size() - 1)[1];
         return HudMenu.this.look.u(87.0F) + rows;
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         this.label(canvas, x, y + HudMenu.this.look.u(12.0F));
         List<float[]> spots = this.place(canvas, width);
         int current = this.current();

         for (int i = 0; i < this.labels.size(); i++) {
            float[] spot = spots.get(i);
            float cx = x + HudMenu.this.look.u(14.0F) + spot[0];
            float cy = y + HudMenu.this.look.u(39.0F) + spot[1];
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(spot[2]), HudMenu.this.look.ui(34.0F));
            float lit = HudMenu.this.hover("ch:" + this.label + ":" + i, over, now);
            if (i == current) {
               HudMenu.this.look
                  .button(canvas, cx, cy, spot[2], HudMenu.this.look.u(34.0F), this.labels.get(i), MenuLook.Kind.GREEN, lit, false, HudMenu.this.look.u(13.0F));
            } else if (HudMenu.this.look.modern) {
               HudMenu.this.look
                  .button(canvas, cx, cy, spot[2], HudMenu.this.look.u(34.0F), this.labels.get(i), MenuLook.Kind.DARK, lit, false, HudMenu.this.look.u(13.0F));
            } else {
               int fill = MenuLook.mix(-12960702, -12302771, lit);
               Px.bevel(
                  canvas,
                  cx,
                  cy,
                  spot[2],
                  HudMenu.this.look.u(34.0F),
                  HudMenu.this.look.u(4.0F),
                  fill,
                  536870911,
                  HudMenu.this.look.u(2.0F),
                  1711276032,
                  HudMenu.this.look.u(4.0F)
               );
               float tw = Type.width(canvas, this.labels.get(i), Type.Face.BOLD, HudMenu.this.look.u(13.0F));
               Type.draw(
                  canvas,
                  this.labels.get(i),
                  cx + (spot[2] - tw) / 2.0F,
                  cy + (HudMenu.this.look.u(34.0F) - HudMenu.this.look.u(13.0F) * 1.2F) / 2.0F - HudMenu.this.look.u(1.0F),
                  Type.Face.BOLD,
                  HudMenu.this.look.u(13.0F),
                  -1183762
               );
            }

            if (this.locked(i)) {
               PlusMark.draw(
                  canvas,
                  cx + spot[2] - HudMenu.this.look.u(8.0F) - PlusMark.width(this.markHeight()),
                  cy + (HudMenu.this.look.u(34.0F) - this.markHeight()) / 2.0F,
                  this.markHeight(),
                  false
               );
            }

        final int capix2 = i;
            HudMenu.this.hits.add(Math.round(cx), Math.round(cy), Math.round(spot[2]), HudMenu.this.look.ui(34.0F), new Runnable() {
               @Override
               public void run() {
                  ChoiceItem.this.pick(capix2);
               }
            });
         }
      }
   }

   private final class ColorPicker extends HudMenu.Popup {
      final ModuleState state;
      final String optionId;
      final int anchorX;
      final int anchorY;
      float hue;
      float saturation;
      float brightness;
      final int alpha;
      int[] pendingCopy;

      ColorPicker(ModuleState state, String optionId, int anchorX, int anchorY) {
         this.state = state;
         this.optionId = optionId;
         this.anchorX = anchorX;
         this.anchorY = anchorY;
         int current = state.integer(optionId);
         float[] hsb = Color.RGBtoHSB(current >> 16 & 0xFF, current >> 8 & 0xFF, current & 0xFF, null);
         this.hue = hsb[0];
         this.saturation = hsb[1];
         this.brightness = hsb[2];
         this.alpha = current >>> 24 == 0 ? 255 : current >>> 24;
      }

      int color() {
         return this.alpha << 24 | Color.HSBtoRGB(this.hue, this.saturation, this.brightness) & 16777215;
      }

      @Override
      float originX() {
         return this.anchorX;
      }

      @Override
      float originY() {
         return this.anchorY;
      }

      void apply() {
         this.state.set(this.optionId, this.color());
      }

      @Override
      void render(HudCanvas canvas, Theme theme, int mouseX, int mouseY, long now) {
         int pad = 8;
         int icon = 16;
         int width = 150;
         int height = pad + 90 + 6 + 8 + 8 + 14 + pad;
         int x = Math.max(4, Math.min(this.anchorX - width, HudMenu.this.screenWidth - width - 4));
         int y = this.anchorY + 4;
         if (y + height > HudMenu.this.screenHeight - 4) {
            y = Math.max(4, this.anchorY - height - 4);
         }

         HudMenu.this.look.popup(canvas, x, y, width, height);
         final int svX = x + pad;
         final int svY = y + pad;
         final int svWidth = width - pad * 2;
         canvas.fill(svX, svY, svX + svWidth, svY + 90, 0xFF000000 | Color.HSBtoRGB(this.hue, 1.0F, 1.0F));
         Gfx.image(canvas, "sv.white", HudMenu.WHITE_FADE, 256, 1, svX, svY, svWidth, 90.0F);
         Gfx.image(canvas, "sv.black", HudMenu.BLACK_FADE, 1, 256, svX, svY, svWidth, 90.0F);
         int copyX = x + width - pad - icon;
         int pasteX = copyX - icon - 3;
         int iconY = svY + 90 + 6 + 8 + 8;
         HudMenu.this.pickerButton(canvas, theme, copyX, iconY - 1, icon, 57506, mouseX, mouseY, now);
         HudMenu.this.pickerButton(canvas, theme, pasteX, iconY - 1, icon, 58348, mouseX, mouseY, now);
         this.pendingCopy = new int[]{copyX, pasteX, iconY - 1};
         float markX = svX + this.saturation * svWidth;
         float markY = svY + (1.0F - this.brightness) * 90.0F;
         Gfx.outline(canvas, markX - 3.0F, markY - 3.0F, 6.0F, 6.0F, 3.0F, 1.0F, -1);
         int hueY = svY + 90 + 6;
         if (!Gfx.image(canvas, "hue", HudMenu.hueBar(), 360, 1, svX, hueY, svWidth, 8.0F)) {
            for (int i = 0; i < svWidth; i++) {
               canvas.fill(svX + i, hueY, svX + i + 1, hueY + 8, 0xFF000000 | Color.HSBtoRGB((float)i / svWidth, 1.0F, 1.0F));
            }
         }

         float hueMark = svX + this.hue * svWidth;
         Gfx.roundRect(canvas, hueMark - 1.5F, hueY - 1.5F, 3.0F, 11.0F, 1.5F, -1);
         int rowY = hueY + 8 + 8;
         theme.swatch(canvas, svX, rowY + 1, 12, this.color(), true);
         float hexSize = HudMenu.this.look.u(13.0F);
         Type.draw(
            canvas,
            String.format(Locale.ROOT, "#%06X", this.color() & 16777215),
            svX + 18,
            rowY + (14.0F - hexSize * 1.2F) / 2.0F,
            Type.Face.BOLD,
            hexSize,
            -1183762
         );
         HudMenu.this.hits.add(x, y, width, height, new Runnable() {
            @Override
            public void run() {
            }
         });
         if (this.pendingCopy != null) {
            HudMenu.this.hits.add(this.pendingCopy[0], this.pendingCopy[2], icon, icon, new Runnable() {
               @Override
               public void run() {
                  HudMenu.copiedColor = ColorPicker.this.color();
                  HudMenu.this.say(Lang.tr("menu.color.copied"), System.currentTimeMillis());
               }
            });
            HudMenu.this.hits.add(this.pendingCopy[1], this.pendingCopy[2], icon, icon, new Runnable() {
               @Override
               public void run() {
                  if (HudMenu.copiedColor == null) {
                     HudMenu.this.say(Lang.tr("menu.color.copy_first"), System.currentTimeMillis());
                  } else {
                     int value = HudMenu.copiedColor;
                     float[] hsb = Color.RGBtoHSB(value >> 16 & 0xFF, value >> 8 & 0xFF, value & 0xFF, null);
                     ColorPicker.this.hue = hsb[0];
                     ColorPicker.this.saturation = hsb[1];
                     ColorPicker.this.brightness = hsb[2];
                     ColorPicker.this.apply();
                     HudMenu.this.hud.save();
                  }
               }
            });
         }

         HudMenu.this.hits.add(svX - 2, svY - 2, svWidth + 4, 94, new Runnable() {
            @Override
            public void run() {
               HudMenu.this.dragger = new HudMenu.Dragger() {
                  @Override
                  public void at(int px, int py) {
                     ColorPicker.this.saturation = HudMenu.clamp01((float)(px - svX) / svWidth);
                     ColorPicker.this.brightness = 1.0F - HudMenu.clamp01((py - svY) / 90.0F);
                     ColorPicker.this.apply();
                  }
               };
               HudMenu.this.dragger.at(HudMenu.this.lastMouseX, HudMenu.this.lastMouseY);
            }
         });
         HudMenu.this.hits.add(svX - 2, hueY - 3, svWidth + 4, 14, new Runnable() {
            @Override
            public void run() {
               HudMenu.this.dragger = new HudMenu.Dragger() {
                  @Override
                  public void at(int px, int py) {
                     ColorPicker.this.hue = Math.min(0.999F, HudMenu.clamp01((float)(px - svX) / svWidth));
                     ColorPicker.this.apply();
                  }
               };
               HudMenu.this.dragger.at(HudMenu.this.lastMouseX, HudMenu.this.lastMouseY);
            }
         });
      }
   }

   final class CrosshairGrid extends HudMenu.DrawerItem {
      private final ModuleState state;

      CrosshairGrid(String label, ModuleState state) {
         super(label);
         this.state = state;
      }

      private float cellSize(float width) {
         return Math.min(HudMenu.this.look.u(18.0F), (width - HudMenu.this.look.u(28.0F)) / 15.0F);
      }

      @Override
      float height(HudCanvas canvas) {
         return HudMenu.this.look.u(40.0F) + this.cellSize(HudMenu.this.look.u(385.0F)) * 15.0F + HudMenu.this.look.u(224.0F);
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         int size = 15;
         this.label(canvas, x, y + HudMenu.this.look.u(12.0F));
         boolean[] cells = CrosshairPixels.decode(this.state.text("pixels"));
         float cs = this.cellSize(width);
         float gw = cs * 15.0F;
         float gx = x + (width - gw) / 2.0F;
         float gy = y + HudMenu.this.look.u(40.0F);
         int colour = this.state.integer("color");
         Gfx.rect(
            canvas, gx - HudMenu.this.look.u(4.0F), gy - HudMenu.this.look.u(4.0F), gw + HudMenu.this.look.u(8.0F), gw + HudMenu.this.look.u(8.0F), -15855855
         );

         for (int row = 0; row < 15; row++) {
            for (int col = 0; col < 15; col++) {
               float cx = gx + col * cs;
               float cy = gy + row * cs;
               boolean centre = col == 7 && row == 7;
               int base = (col + row) % 2 == 0 ? -14802908 : -14473685;
               Gfx.rect(canvas, cx, cy, cs, cs, centre ? -13682128 : base);
               if (cells[CrosshairPixels.index(col, row)]) {
                  Gfx.rect(canvas, cx + 1.0F, cy + 1.0F, cs - 2.0F, cs - 2.0F, colour | 0xFF000000);
               }
            }
         }

         Gfx.rect(canvas, gx + gw / 2.0F - 0.5F, gy - HudMenu.this.look.u(4.0F), 1.0F, HudMenu.this.look.u(3.0F), 1728053247);
         Gfx.rect(canvas, gx - HudMenu.this.look.u(4.0F), gy + gw / 2.0F - 0.5F, HudMenu.this.look.u(3.0F), 1.0F, 1728053247);
         boolean over = Hits.over(mouseX, mouseY, Math.round(gx), Math.round(gy), Math.round(gw), Math.round(gw));
         if (over) {
            int colx = Math.min(14, Math.max(0, (int)((mouseX - gx) / cs)));
            int row = Math.min(14, Math.max(0, (int)((mouseY - gy) / cs)));
            Gfx.rect(canvas, gx + colx * cs, gy + row * cs, cs, cs, 872415231);
            if (HudMenu.this.mouseDown) {
               int at = CrosshairPixels.index(colx, row);
               if (!HudMenu.this.crosshairPainting) {
                  HudMenu.this.crosshairPainting = true;
                  HudMenu.this.crosshairPaint = !HudMenu.this.crosshairErase;
               }

               if (this.paint(cells, colx, row, HudMenu.this.crosshairPaint)) {
                  this.store(cells);
               }
            }
         }

         if (!HudMenu.this.mouseDown && HudMenu.this.crosshairPainting) {
            HudMenu.this.crosshairPainting = false;
            HudMenu.this.hud.save();
         }

         HudMenu.this.hits.add(Math.round(gx), Math.round(gy), Math.round(gw), Math.round(gw), new Runnable() {
            @Override
            public void run() {
            }
         });
         float by = gy + gw + HudMenu.this.look.u(14.0F);
         float bh = HudMenu.this.look.u(32.0F);
         String[] names = CrosshairPixels.TEMPLATES;
         float bw = (width - HudMenu.this.look.u(28.0F) - HudMenu.this.look.u(6.0F) * (names.length - 1)) / names.length;

         for (int i = 0; i < names.length; i++) {
            final String name = names[i];
            HudMenu.this.drawerButton(
               canvas,
               x + HudMenu.this.look.u(14.0F) + i * (bw + HudMenu.this.look.u(6.0F)),
               by,
               bw,
               bh,
               Lang.tr("menu.crosshair." + name),
               MenuLook.Kind.DARK,
               "xh:t:" + name,
               mouseX,
               mouseY,
               now,
               new Runnable() {
                  @Override
                  public void run() {
                     CrosshairGrid.this.store(CrosshairPixels.template(name));
                     HudMenu.this.hud.save();
                  }
               }
            );
         }

         float ry = by + bh + HudMenu.this.look.u(8.0F);
         float half = (width - HudMenu.this.look.u(28.0F) - HudMenu.this.look.u(6.0F)) / 2.0F;
         HudMenu.this.drawerButton(
            canvas,
            x + HudMenu.this.look.u(14.0F),
            ry,
            half,
            bh,
            Lang.tr("menu.crosshair.clear"),
            MenuLook.Kind.DARK,
            "xh:clear",
            mouseX,
            mouseY,
            now,
            new Runnable() {
               @Override
               public void run() {
                  CrosshairGrid.this.store(new boolean[225]);
                  HudMenu.this.hud.save();
               }
            }
         );
         HudMenu.this.drawerButton(
            canvas,
            x + HudMenu.this.look.u(14.0F) + half + HudMenu.this.look.u(6.0F),
            ry,
            half,
            bh,
            Lang.tr(HudMenu.this.crosshairMirror ? "menu.crosshair.mirror_on" : "menu.crosshair.mirror_off"),
            HudMenu.this.crosshairMirror ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK,
            "xh:mirror",
            mouseX,
            mouseY,
            now,
            new Runnable() {
               @Override
               public void run() {
                  HudMenu.this.crosshairMirror = !HudMenu.this.crosshairMirror;
               }
            }
         );
         float ty = ry + bh + HudMenu.this.look.u(8.0F);
         this.crosshairTool(canvas, x + HudMenu.this.look.u(14.0F), ty, half, bh, false, mouseX, mouseY, now);
         this.crosshairTool(canvas, x + HudMenu.this.look.u(14.0F) + half + HudMenu.this.look.u(6.0F), ty, half, bh, true, mouseX, mouseY, now);
         this.crosshairSets(
            canvas,
            x + HudMenu.this.look.u(14.0F),
            ty + bh + HudMenu.this.look.u(12.0F),
            width - HudMenu.this.look.u(28.0F),
            cells,
            colour,
            mouseX,
            mouseY,
            now
         );
      }

      private void crosshairTool(HudCanvas canvas, float x, float y, float w, float h, boolean erase, int mouseX, int mouseY, long now) {
         HudMenu.this.drawerButton(
            canvas,
            x,
            y,
            w,
            h,
            Lang.tr(erase ? "menu.crosshair.eraser" : "menu.crosshair.pencil"),
            HudMenu.this.crosshairErase == erase ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK,
            "xh:tool:" + erase,
            mouseX,
            mouseY,
            now,
            new Runnable() {
               @Override
               public void run() {
                  HudMenu.this.crosshairErase = erase;
               }
            }
         );
      }

      private void crosshairSets(HudCanvas canvas, float x, float y, float width, boolean[] cells, int colour, int mouseX, int mouseY, long now) {
         final String[] sets = CrosshairPixels.sets(this.state.text("pixelSets"));
         int size = 15;
         float gap = HudMenu.this.look.u(8.0F);
         float w = (width - gap * (sets.length - 1)) / sets.length;
         float h = HudMenu.this.look.u(64.0F);
         float dot = Math.max(1.0F, (float)Math.floor(Math.min(w, h - HudMenu.this.look.u(8.0F)) / size));

         for (int i = 0; i < sets.length; i++) {
            float cx = x + i * (w + gap);
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(w), Math.round(h));
            boolean kept = !sets[i].isEmpty();
            boolean on = kept && sets[i].equals(CrosshairPixels.encode(cells));
            HudMenu.this.look.tile(canvas, cx, y, w, h, on, HudMenu.this.hover("xh:set:" + i, over, now));
            if (!kept) {
               float plus = HudMenu.this.look.u(18.0F);
               PxArt.icon(canvas, "plus", cx + (w - plus) / 2.0F, y + (h - plus) / 2.0F, plus, true, -1460801554);
            } else {
               boolean[] picture = CrosshairPixels.decode(sets[i]);
               float left = cx + (w - dot * size) / 2.0F;
               float top = y + (h - dot * size) / 2.0F;

               for (int row = 0; row < size; row++) {
                  for (int col = 0; col < size; col++) {
                     if (picture[CrosshairPixels.index(col, row)]) {
                        Gfx.rect(canvas, left + col * dot, top + row * dot, dot, dot, colour | 0xFF000000);
                     }
                  }
               }
            }

        final int capix3 = i;
            HudMenu.this.hits.add(Math.round(cx), Math.round(y), Math.round(w), Math.round(h), new Runnable() {
               @Override
               public void run() {
                  if (sets[capix3].isEmpty()) {
                     CrosshairGrid.this.keepSet(sets, capix3, CrosshairPixels.encode(cells));
                  } else {
                     CrosshairGrid.this.state.set("pixels", sets[capix3]);
                     HudMenu.this.hud.save();
                  }
               }
            });
            if (kept && over) {
               float cross = HudMenu.this.look.u(18.0F);
               float bx = cx + w - cross - HudMenu.this.look.u(3.0F);
               float by = y + HudMenu.this.look.u(3.0F);
               Gfx.rect(canvas, bx, by, cross, cross, -872415232);
               PxArt.icon(canvas, "x", bx + HudMenu.this.look.u(3.0F), by + HudMenu.this.look.u(3.0F), cross - HudMenu.this.look.u(6.0F), true, -1183762);
           final int capix4 = i;
               HudMenu.this.hits.add(Math.round(bx), Math.round(by), Math.round(cross), Math.round(cross), new Runnable() {
                  @Override
                  public void run() {
                     CrosshairGrid.this.keepSet(sets, capix4, "");
                  }
               });
            }
         }
      }

      private void keepSet(String[] sets, int slot, String picture) {
         sets[slot] = picture;
         this.state.set("pixelSets", CrosshairPixels.join(sets));
         HudMenu.this.hud.save();
      }

      private boolean paint(boolean[] cells, int col, int row, boolean value) {
         int last = 14;
         int[][] spots = HudMenu.this.crosshairMirror
            ? new int[][]{{col, row}, {last - col, row}, {col, last - row}, {last - col, last - row}}
            : new int[][]{{col, row}};
         boolean changed = false;

         for (int[] spot : spots) {
            int at = CrosshairPixels.index(spot[0], spot[1]);
            if (cells[at] != value) {
               cells[at] = value;
               changed = true;
            }
         }

         return changed;
      }

      private void store(boolean[] cells) {
         this.state.set("pixels", CrosshairPixels.encode(cells));
      }
   }

   interface Dragger {
      void at(int var1, int var2);
   }

   abstract class DrawerItem {
      final String label;

      DrawerItem(String label) {
         this.label = label;
      }

      abstract float height(HudCanvas var1);

      abstract void draw(HudCanvas var1, float var2, float var3, float var4, int var5, int var6, long var7);

      void label(HudCanvas canvas, float x, float y) {
         Type.draw(canvas, this.label, x + HudMenu.this.look.u(14.0F), y, Type.Face.REGULAR, HudMenu.this.look.u(14.0F), -1183762);
      }

      void value(HudCanvas canvas, String text, float x, float y, float width) {
         float vw = Type.width(canvas, text, Type.Face.REGULAR, HudMenu.this.look.u(13.0F));
         Type.draw(
            canvas,
            text,
            x + width - HudMenu.this.look.u(14.0F) - vw,
            y + HudMenu.this.look.u(1.0F),
            Type.Face.REGULAR,
            HudMenu.this.look.u(13.0F),
            -1460801554
         );
      }
   }

   private final class Dropdown extends HudMenu.Popup {
      final int anchorX;
      final int anchorTop;
      final int anchorBottom;
      final int width;
      final List<String> labels;
      final int selected;
      final HudMenu.Pick pick;
      final boolean[] locked;

      Dropdown(int anchorX, int anchorTop, int anchorBottom, int width, List<String> labels, int selected, HudMenu.Pick pick) {
         this(anchorX, anchorTop, anchorBottom, width, labels, selected, null, pick);
      }

      Dropdown(int anchorX, int anchorTop, int anchorBottom, int width, List<String> labels, int selected, boolean[] locked, HudMenu.Pick pick) {
         this.locked = locked;
         this.anchorX = anchorX;
         this.anchorTop = anchorTop;
         this.anchorBottom = anchorBottom;
         this.width = width;
         this.labels = labels;
         this.selected = selected;
         this.pick = pick;
      }

      @Override
      float originX() {
         return this.anchorX + this.width / 2.0F;
      }

      @Override
      float originY() {
         return this.anchorBottom;
      }

      @Override
      void render(HudCanvas canvas, Theme theme, int mouseX, int mouseY, long now) {
         int row = Math.max(18, HudMenu.this.look.ui(34.0F));
         int pad = HudMenu.this.look.ui(6.0F);
         int height = this.labels.size() * row + pad * 2;
         int x = Math.max(4, Math.min(this.anchorX, HudMenu.this.screenWidth - this.width - 4));
         int y = this.anchorBottom + HudMenu.this.look.ui(6.0F);
         if (y + height > HudMenu.this.screenHeight - 4) {
            y = Math.max(4, this.anchorTop - HudMenu.this.look.ui(6.0F) - height);
         }

         HudMenu.this.look.popup(canvas, x, y, this.width, height);
         int rowX = x + pad;
         int rowW = this.width - pad * 2;
         int rowY = y + pad;
         float size = HudMenu.this.look.u(13.0F);

         for (int i = 0; i < this.labels.size(); i++) {
            boolean chosen = i == this.selected;
            boolean over = Hits.over(mouseX, mouseY, rowX, rowY, rowW, row);
            float lit = HudMenu.this.hover("dd:" + i, over, now);
            HudMenu.this.look.popupRow(canvas, rowX, rowY, rowW, row, chosen, lit);
            float check = chosen ? HudMenu.this.look.u(26.0F) : 0.0F;
            final boolean paid = this.locked != null && i < this.locked.length && this.locked[i];
            float markH = HudMenu.this.look.u(12.0F);
            float mark = paid ? PlusMark.width(markH) + HudMenu.this.look.u(8.0F) : 0.0F;
            int ink = chosen ? MenuLook.ON_ACCENT : HudMenu.mix(-1460801554, -1183762, lit);
            Type.draw(
               canvas,
               HudMenu.fitBold(canvas, this.labels.get(i), rowW - HudMenu.this.look.u(24.0F) - check - mark, size),
               rowX + HudMenu.this.look.u(12.0F),
               rowY + (row - size * 1.2F) / 2.0F,
               Type.Face.BOLD,
               size,
               ink
            );
            if (paid) {
               PlusMark.draw(canvas, rowX + rowW - HudMenu.this.look.u(12.0F) - check - PlusMark.width(markH), rowY + (row - markH) / 2.0F, markH, false);
            }

            if (chosen) {
               PxArt.icon(
                  canvas,
                  "check",
                  rowX + rowW - HudMenu.this.look.u(28.0F),
                  rowY + (row - HudMenu.this.look.u(16.0F)) / 2.0F,
                  HudMenu.this.look.u(16.0F),
                  true,
                  MenuLook.ON_ACCENT
               );
            }

        final int capix5 = i;
            HudMenu.this.hits.add(rowX, rowY, rowW, row, new Runnable() {
               @Override
               public void run() {
                  HudMenu.this.popup(null);
                  if (paid) {
                     HudMenu.this.say(Lang.tr("menu.module.mode_plus"), System.currentTimeMillis());
                  } else {
                     Dropdown.this.pick.pick(capix5);
                     HudMenu.this.hud.save();
                  }
               }
            });
            rowY += row;
         }
      }
   }

   final class EntriesHead extends HudMenu.DrawerItem {
      private final HudModule module;
      private final ModuleState state;
      private final HudOption.Entries option;

      EntriesHead(HudModule module, ModuleState state, HudOption.Entries option) {
         super(ModuleText.option(module, option));
         this.module = module;
         this.state = state;
         this.option = option;
      }

      @Override
      float height(HudCanvas canvas) {
         return HudMenu.this.look.u(52.0F);
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         this.label(canvas, x, y + HudMenu.this.look.u(10.0F));
         Type.draw(
            canvas,
            Lang.tr("menu.entries.count", this.state.entries(this.option.id).size(), this.option.max),
            x + HudMenu.this.look.u(14.0F),
            y + HudMenu.this.look.u(29.0F),
            Type.Face.REGULAR,
            HudMenu.this.look.u(11.0F),
            -2131890194
         );
         String add = Lang.tr("menu.entries.add");
         float bw = Type.width(canvas, add, Type.Face.BOLD, HudMenu.this.look.u(13.0F)) + HudMenu.this.look.u(32.0F);
         HudMenu.this.drawerButton(
            canvas,
            x + width - HudMenu.this.look.u(14.0F) - bw,
            y + HudMenu.this.look.u(9.0F),
            bw,
            HudMenu.this.look.u(34.0F),
            add,
            MenuLook.Kind.GREEN,
            "ea:" + this.module.id() + ":" + this.option.id,
            mouseX,
            mouseY,
            now,
            new Runnable() {
               @Override
               public void run() {
                  EntryList list = EntriesHead.this.state.entries(EntriesHead.this.option.id);
                  if (list.size() >= EntriesHead.this.option.max) {
                     HudMenu.this.say(Lang.tr("menu.entries.full", EntriesHead.this.option.max), System.currentTimeMillis());
                  } else {
                     EntriesHead.this.state.set(EntriesHead.this.option.id, list.added());
                     HudMenu.this.hud.save();
                  }
               }
            }
         );
      }
   }

   final class EntriesHelp extends HudMenu.DrawerItem {
      private final HudOption.Entries option;

      EntriesHelp(HudOption.Entries option) {
         super(Lang.tr("menu.entries.help"));
         this.option = option;
      }

      private List<String> wrapped(HudCanvas canvas, float width) {
         List<String> out = new ArrayList<>();

         for (String line : HudMenu.helpLines(this.option)) {
            out.addAll(HudMenu.wrapFace(canvas, line, width, HudMenu.this.look.u(12.0F), Type.Face.REGULAR));
         }

         return out;
      }

      @Override
      float height(HudCanvas canvas) {
         return HudMenu.this.entriesHelp && !(HudMenu.this.entriesHelpWidth <= 0.0F)
            ? HudMenu.this.look.u(48.0F) + this.wrapped(canvas, HudMenu.this.entriesHelpWidth).size() * HudMenu.this.look.u(17.0F) + HudMenu.this.look.u(10.0F)
            : HudMenu.this.look.u(48.0F);
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         this.label(canvas, x, y + HudMenu.this.look.u(15.0F));
         String toggle = HudMenu.this.entriesHelp ? Lang.tr("menu.entries.help_hide") : Lang.tr("menu.entries.help_show");
         float bw = Type.width(canvas, toggle, Type.Face.BOLD, HudMenu.this.look.u(13.0F)) + HudMenu.this.look.u(28.0F);
         Runnable flip = new Runnable() {
            @Override
            public void run() {
               HudMenu.this.entriesHelp = !HudMenu.this.entriesHelp;
               if (HudMenu.this.entriesHelp) {
                  HudMenu.this.drawerScroll = Integer.MAX_VALUE;
               }
            }
         };
         HudMenu.this.drawerButton(
            canvas,
            x + width - HudMenu.this.look.u(14.0F) - bw,
            y + HudMenu.this.look.u(7.0F),
            bw,
            HudMenu.this.look.u(34.0F),
            toggle,
            MenuLook.Kind.DARK,
            "eh:" + this.option.id,
            mouseX,
            mouseY,
            now,
            flip
         );
         if (HudMenu.this.entriesHelp) {
            float ly = y + HudMenu.this.look.u(48.0F);

            for (String line : this.wrapped(canvas, HudMenu.this.entriesHelpWidth)) {
               Type.draw(canvas, line, x + HudMenu.this.look.u(14.0F), ly, Type.Face.REGULAR, HudMenu.this.look.u(12.0F), -1460801554);
               ly += HudMenu.this.look.u(17.0F);
            }
         }
      }
   }

   final class EntryItem extends HudMenu.DrawerItem {
      private final HudModule module;
      private final ModuleState state;
      private final HudOption.Entries option;
      private final int row;

      EntryItem(HudModule module, ModuleState state, HudOption.Entries option, int row) {
         super(Lang.or(ModuleText.optionKey(module.id(), option.id) + ".item", option.item) + " " + (row + 1));
         this.module = module;
         this.state = state;
         this.option = option;
         this.row = row;
      }

      private String problem() {
         return this.module.entryProblem(this.option.id, this.state.entries(this.option.id), this.row);
      }

      @Override
      float height(HudCanvas canvas) {
         EntryList list = this.state.entries(this.option.id);
         float total = HudMenu.this.look.u(44.0F) + HudMenu.this.look.u(8.0F);

         for (int i = 0; i < this.option.fields.size(); i++) {
            HudOption.Field field = this.option.fields.get(i);
            if (field.kind == HudOption.Field.Kind.KEY) {
               total += HudMenu.this.look.u(48.0F);
            } else if (field.kind == HudOption.Field.Kind.LINE) {
               total += HudMenu.this.look.u(76.0F);
            } else {
               total += HudMenu.this.look.u(42.0F) + HudMenu.this.multilineHeight(list.get(this.row, i));
            }
         }

         return this.problem() == null ? total : total + HudMenu.this.look.u(20.0F);
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         EntryList list = this.state.entries(this.option.id);
         String remove = Lang.tr("menu.entries.remove");
         float rw = Type.width(canvas, remove, Type.Face.BOLD, HudMenu.this.look.u(13.0F)) + HudMenu.this.look.u(28.0F);
         String title = this.label;

         for (int i = 0; i < this.option.fields.size(); i++) {
            if (this.option.fields.get(i).kind == HudOption.Field.Kind.LINE && !list.get(this.row, i).trim().isEmpty()) {
               title = this.label + " · " + list.get(this.row, i).trim();
               break;
            }
         }

         Type.draw(
            canvas,
            Type.fit(canvas, title, Type.Face.BOLD, HudMenu.this.look.u(14.0F), width - rw - HudMenu.this.look.u(40.0F)),
            x + HudMenu.this.look.u(14.0F),
            y + HudMenu.this.look.u(14.0F),
            Type.Face.BOLD,
            HudMenu.this.look.u(14.0F),
            -1183762
         );
         HudMenu.this.drawerButton(
            canvas,
            x + width - HudMenu.this.look.u(14.0F) - rw,
            y + HudMenu.this.look.u(6.0F),
            rw,
            HudMenu.this.look.u(30.0F),
            remove,
            MenuLook.Kind.DARK,
            "er:" + this.module.id() + ":" + this.option.id + ":" + this.row,
            mouseX,
            mouseY,
            now,
            new Runnable() {
               @Override
               public void run() {
                  HudMenu.this.endOptionText();
                  if (EntryItem.this.module.id().equals(HudMenu.this.capturing) && EntryItem.this.option.id.equals(HudMenu.this.capturingOption)) {
                     HudMenu.this.capturing = null;
                     HudMenu.this.capturingOption = null;
                  }

                  EntryItem.this.state.set(EntryItem.this.option.id, EntryItem.this.state.entries(EntryItem.this.option.id).removed(EntryItem.this.row));
                  HudMenu.this.hud.save();
               }
            }
         );
         float cy = y + HudMenu.this.look.u(44.0F);

         for (int ix = 0; ix < this.option.fields.size(); ix++) {
            final int capturedIx = ix;
            HudOption.Field field = this.option.fields.get(ix);
            String fieldName = HudMenu.fieldLabel(this.module, this.option, field);
            String value = list.get(this.row, ix);
            if (field.kind == HudOption.Field.Kind.KEY) {
               Type.draw(
                  canvas,
                  fieldName,
                  x + HudMenu.this.look.u(14.0F),
                  cy + HudMenu.this.look.u(15.0F),
                  Type.Face.REGULAR,
                  HudMenu.this.look.u(13.0F),
                  -1460801554
               );
               String name = HudMenu.this.hud.keyName(value);
               boolean waiting = HudMenu.this.capturingEntry(this.module.id(), this.option.id, this.row, ix);
               String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
               float kw = Type.width(canvas, key, Type.Face.BOLD, HudMenu.this.look.u(13.0F)) + HudMenu.this.look.u(28.0F);
               HudMenu.this.drawerButton(
                  canvas,
                  x + width - HudMenu.this.look.u(14.0F) - kw,
                  cy + HudMenu.this.look.u(7.0F),
                  kw,
                  HudMenu.this.look.u(34.0F),
                  key,
                  waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK,
                  "ek:" + this.option.id + ":" + this.row + ":" + ix,
                  mouseX,
                  mouseY,
                  now,
                  new Runnable() {
                     @Override
                     public void run() {
                        HudMenu.this.capturing = EntryItem.this.module.id();
                        HudMenu.this.capturingOption = EntryItem.this.option.id;
                        HudMenu.this.capturingEntry = EntryItem.this.row;
                        HudMenu.this.capturingField = capturedIx;
                     }
                  }
               );
               cy += HudMenu.this.look.u(48.0F);
            } else {
               Type.draw(
                  canvas, fieldName, x + HudMenu.this.look.u(14.0F), cy + HudMenu.this.look.u(4.0F), Type.Face.REGULAR, HudMenu.this.look.u(13.0F), -1460801554
               );
               float fx = x + HudMenu.this.look.u(14.0F);
               float fy = cy + HudMenu.this.look.u(26.0F);
               float fw = width - HudMenu.this.look.u(28.0F);
               boolean focused = HudMenu.this.optionText.on(this.module.id(), this.option.id, this.row, ix);
               float fh;
               if (field.kind == HudOption.Field.Kind.LINES) {
                  fh = HudMenu.this.multilineHeight(value);
                  HudMenu.this.multilineField(canvas, fx, fy, fw, fh, value, Lang.tr("menu.entries.lines_empty"), focused, now);
                  cy += HudMenu.this.look.u(42.0F) + fh;
               } else {
                  fh = HudMenu.this.look.u(34.0F);
                  float room = fw - HudMenu.this.look.u(32.0F);
                  String shown = focused ? OptionText.tail(value, room, new OptionText.Measure() {
                     @Override
                     public float width(String part) {
                        return Type.width(canvas, part, Type.Face.REGULAR, HudMenu.this.look.u(14.0F));
                     }
                  }) : Type.fit(canvas, value, Type.Face.REGULAR, HudMenu.this.look.u(14.0F), room);
                  HudMenu.this.look.field(canvas, fx, fy, fw, fh, shown, Lang.tr("menu.module.text_empty"), focused, now);
                  if (focused && HudMenu.this.optionText.allSelected() && !shown.isEmpty()) {
                     HudMenu.this.selection(
                        canvas,
                        fx + HudMenu.this.look.u(14.0F),
                        fy + (fh - HudMenu.this.look.u(14.0F) * 1.2F) / 2.0F,
                        Type.width(canvas, shown, Type.Face.REGULAR, HudMenu.this.look.u(14.0F)),
                        HudMenu.this.look.u(14.0F) * 1.2F
                     );
                  }

                  cy += HudMenu.this.look.u(76.0F);
               }

               HudMenu.this.hits.add(Math.round(fx), Math.round(fy), Math.round(fw), Math.round(fh), new Runnable() {
                  @Override
                  public void run() {
                     HudMenu.this.optionText.begin(EntryItem.this.state, EntryItem.this.option, EntryItem.this.row, capturedIx);
                  }
               });
            }
         }

         String problem = this.problem();
         if (problem != null) {
            Type.draw(
               canvas,
               Type.fit(canvas, problem, Type.Face.REGULAR, HudMenu.this.look.u(11.0F), width - HudMenu.this.look.u(28.0F)),
               x + HudMenu.this.look.u(14.0F),
               cy - HudMenu.this.look.u(8.0F),
               Type.Face.REGULAR,
               HudMenu.this.look.u(11.0F),
               -1750963
            );
         }
      }
   }

   final class FolderItem extends HudMenu.ActionItem {
      final File folder;

      FolderItem(File folder) {
         super(Lang.tr("menu.module.folder"), Lang.tr("menu.module.folder_open"));
         this.folder = folder;
      }

      @Override
      void run() {
         if (!Folders.open(this.folder, HudHooks.logger())) {
            HudMenu.this.say(Lang.tr("menu.module.folder_failed"), HudMenu.this.frameNow);
         }
      }

      @Override
      float height(HudCanvas canvas) {
         return HudMenu.this.look.u(72.0F);
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         super.draw(canvas, x, y, width, mouseX, mouseY, now);
         float size = HudMenu.this.look.u(11.0F);
         Type.draw(
            canvas,
            HudMenu.fitFace(canvas, this.folder.getAbsolutePath(), width - HudMenu.this.look.u(28.0F), size, Type.Face.REGULAR),
            x + HudMenu.this.look.u(14.0F),
            y + HudMenu.this.look.u(50.0F),
            Type.Face.REGULAR,
            size,
            -1460801554
         );
      }
   }

   static enum Page {
      MODULES(57590),
      COSMETICS(57802),
      VOICE(57628),
      WAYPOINTS(57621),
      REWIND(57664),
      FRIENDS(57764),
      SETTINGS(57688);

      final int icon;

      private Page(int icon) {
         this.icon = icon;
      }

      String title() {
         return Lang.tr("menu.page." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   interface Pick {
      void pick(int var1);
   }

   private abstract static class Popup {
      long openedAt;

      private Popup() {
      }

      abstract void render(HudCanvas var1, Theme var2, int var3, int var4, long var5);

      abstract float originX();

      abstract float originY();
   }

   abstract class RangeItem extends HudMenu.DrawerItem {
      final HudMenu.Slider slider;

      RangeItem(String label, String key) {
         super(label);
         this.slider = new HudMenu.Slider(key) {
            @Override
            void set(float fraction) {
               RangeItem.this.set(fraction);
            }
         };
      }

      abstract float fraction();

      abstract String text();

      abstract void set(float var1);

      @Override
      float height(HudCanvas canvas) {
         return HudMenu.this.look.u(59.0F);
      }

      @Override
      void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
         this.label(canvas, x, y + HudMenu.this.look.u(12.0F));
         this.value(canvas, this.text(), x, y + HudMenu.this.look.u(12.0F), width);
         HudMenu.this.track(
            canvas, x + HudMenu.this.look.u(14.0F), y + HudMenu.this.look.u(39.0F), width - HudMenu.this.look.u(28.0F), this.fraction(), this.slider, true, now
         );
      }
   }

   abstract class Row {
      final String label;

      Row(String label) {
         this.label = label;
      }

      void draw(HudCanvas canvas, Theme theme, int x, int y, int width, int mouseX, int mouseY, long now, boolean live) {
         HudMenu.this.staggerIn(canvas, theme, now);
         theme.label(canvas, HudMenu.fit(canvas, theme, this.label, width * 0.45F, 9.0F), x, y + 6.6F, 9.0F, false, theme.textColor());
         this.control(canvas, theme, x + width, y, Math.round(width * 0.5F), mouseX, mouseY, now, live);
         theme.divider(canvas, x, y + 24 - 1, width);
         HudMenu.this.staggerOut(canvas);
      }

      abstract void control(HudCanvas var1, Theme var2, int var3, int var4, int var5, int var6, int var7, long var8, boolean var10);
   }

   interface SectionPick {
      void pick(int var1);
   }

   abstract static class Slider {
      final String key;
      int x;
      int width;
      float held = -1.0F;

      Slider() {
         this(null);
      }

      Slider(String key) {
         this.key = key;
      }

      abstract void set(float var1);

      void at(int mouseX) {
         this.held = Math.max(0.0F, Math.min(1.0F, (float)(mouseX - this.x) / Math.max(1, this.width)));
         this.set(this.held);
      }

      float shown(float stored) {
         return this.held >= 0.0F ? this.held : stored;
      }
   }

   private static enum Switch {
      PAGE,
      SECTION;
   }

   static enum Tab {
      COSMETICS(HudMenu.Page.COSMETICS, null, -2537857, "tab-cosmetics"),
      VISUALS(HudMenu.Page.MODULES, HudGroup.VISUALS, -7709450, "tab-visuals"),
      HUD(HudMenu.Page.MODULES, HudGroup.HUD, -13650520, "tab-hud"),
      UTILITIES(HudMenu.Page.MODULES, HudGroup.UTILITIES, -2055640, "tab-utilities"),
      OPTIMIZATION(HudMenu.Page.MODULES, HudGroup.OPTIMIZATION, -15091318, "tab-speed"),
      REWIND(HudMenu.Page.REWIND, null, -1750963, "tab-rewind"),
      WAYPOINTS(HudMenu.Page.WAYPOINTS, null, -30148, "tab-waypoints"),
      VOICE(HudMenu.Page.VOICE, null, -11563521, "tab-voice"),
      SETTINGS(HudMenu.Page.SETTINGS, null, -7498852, "tab-settings");

      final HudMenu.Page page;
      final HudGroup group;
      final int colour;
      final String icon;

      private Tab(HudMenu.Page page, HudGroup group, int colour, String icon) {
         this.page = page;
         this.group = group;
         this.colour = colour;
         this.icon = icon;
      }

      String title() {
         return Lang.tr("menu.tab." + this.name().toLowerCase(Locale.ROOT));
      }
   }

   private static final class View {
      final HudMenu.Page page;
      final HudGroup group;
      final String selected;
      final String search;
      int scroll;

      View(HudMenu.Page page, HudGroup group, String selected, String search, int scroll) {
         this.page = page;
         this.group = group;
         this.selected = selected;
         this.search = search;
         this.scroll = scroll;
      }
   }
}
