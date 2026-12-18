/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.awt.Color;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.millida.core.friends.FriendsFeed;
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
import net.millida.core.hud.cloud.CloudConfigs;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PlusMark;
import net.millida.core.hud.gfx.Px;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Curves;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.CosmeticsPage;
import net.millida.core.hud.view.DragScroll;
import net.millida.core.hud.view.EffectCards;
import net.millida.core.hud.view.FriendsPage;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.HudInterface;
import net.millida.core.hud.view.MenuFigure;
import net.millida.core.hud.view.MenuGuide;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.MenuPanel;
import net.millida.core.hud.view.MenuSearch;
import net.millida.core.hud.view.MenuSearchBar;
import net.millida.core.hud.view.MenuSections;
import net.millida.core.hud.view.MilliView;
import net.millida.core.hud.view.Motion;
import net.millida.core.hud.view.OptionText;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.hud.view.ScrollPane;
import net.millida.core.hud.view.Scroller;
import net.millida.core.hud.view.SettingsPage;
import net.millida.core.hud.view.SpeedOptions;
import net.millida.core.hud.view.SpeedPresets;
import net.millida.core.hud.view.VoicePage;
import net.millida.core.hud.view.WaypointsPage;
import net.millida.core.hud.visual.CrosshairPixels;
import net.millida.core.hud.visual.FrameBoost;
import net.millida.core.hud.visual.VisualEffects;
import net.millida.core.hud.visual.fx.FxStage;
import net.millida.core.i18n.Lang;
import net.millida.core.platform.Folders;
import net.millida.core.sound.UiSounds;
import net.minecraft.class_1299;
import net.minecraft.class_1792;
import net.minecraft.class_2248;
import net.minecraft.class_339;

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
    static final float TEXT = 9.0f;
    static final float SMALL = 7.5f;
    static final float TITLE = 11.0f;
    private final Hud hud;
    private final HudInterface host;
    private final Hits hits = new Hits();
    private final Motion motion = new Motion();
    private Page page = Page.MODULES;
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
    private Slider dragging;
    private final EnumMap<Page, MenuPage> pageObjects = new EnumMap(Page.class);
    private final MenuGuide guide = new MenuGuide(this);
    private final Map<String, float[]> spots = new HashMap<String, float[]>();
    private final MenuSearchBar searchBar = new MenuSearchBar(this);
    private boolean keyTaken;
    private long ctrlAt;
    private String drawerFocus;
    private String drawerFocusModule;
    private long drawerFocusAt;
    private boolean drawerFocusPlaced;
    private MenuLook look = new MenuLook(0.66f);
    private int windowX;
    private int windowY;
    private int windowWidth;
    private int windowHeight;
    static final char THIN_SPACE = '\u2009';
    private long walletAskedAt;
    static final long FOCUS_HOLD_MILLIS = 800L;
    static final long FOCUS_FADE_MILLIS = 400L;
    static final long CTRL_WINDOW_MILLIS = 600L;
    static final long OPEN_MILLIS = 220L;
    static final long CLOSE_MILLIS = 160L;
    static final long TOOLTIP_DELAY_MILLIS = 700L;
    static final float INTRO_LIFT = 10.0f;
    static final float SWITCH_SHIFT = 8.0f;
    static final float STAGGER_LIFT = 4.0f;
    static final long STAGGER_STEP = 12L;
    static final int STAGGER_CAP = 8;
    static final long STAGGER_ITEM = 160L;
    static final long SCROLLBAR_AWAKE_MILLIS = 700L;
    static final int OFF = -100000;
    private final Map<MenuPage, Scroller> scrollers = new HashMap<MenuPage, Scroller>();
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
    private Switch switching;
    private View shown;
    private View ghost;
    private HudModule hoverModule;
    static final float PREVIEW_MAX_WIDTH = 240.0f;
    static final float PREVIEW_MAX_HEIGHT = 72.0f;
    private HudModule tooltipModule;
    private HudModule tipModule;
    private float tipX;
    private float tipY;
    private long tooltipSince;
    private static Integer copiedColor;
    private final EnumMap<HudGroup, String> chips = new EnumMap(HudGroup.class);
    private final EnumMap<HudGroup, Integer> listScrolls = new EnumMap(HudGroup.class);
    static final float CHIP_H = 32.0f;
    static final int MOD_COLUMNS = 3;
    static final float MOD_TILE_HEIGHT = 64.0f;
    static final float MOD_TILE_GAP = 8.0f;
    static final float MOD_CAPTION = 27.0f;
    static final float MOD_GROUP_GAP = 14.0f;
    private boolean speedTouched;
    private long speedTouchedAt;
    private int drawerScroll;
    private int drawerScrollMax;
    private String drawerFor;
    static final float FIGURE_HEIGHT = 230.0f;
    static final long FIGURE_TURN_MILLIS = 9000L;
    static final Set<String> FIGURE_MODULES;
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
    private Popup popup;
    private Popup leavingPopup;
    private long leavingAt;
    private Dragger dragger;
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
    private static final int[] WHITE_FADE;
    private static final int[] BLACK_FADE;
    private static int[] hueBarPixels;
    private int lastMouseY;
    private boolean mouseDown;
    private final DragScroll dragScroll = new DragScroll(new DragScroll.Area(){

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
    static final float MILLI_BAR_LEFT = 260.0f;
    static final float MILLI_BAR_TOP = 84.0f;
    static final float MILLI_BAR_WIDTH = 700.0f;
    static final float MILLI_BAR_DROP = 84.0f;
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
        this.pageObjects.put(Page.COSMETICS, new CosmeticsPage(this));
        this.pageObjects.put(Page.VOICE, new VoicePage(this));
        this.pageObjects.put(Page.WAYPOINTS, new WaypointsPage(this));
        this.pageObjects.put(Page.REWIND, new RewindPage(this));
        this.pageObjects.put(Page.FRIENDS, new FriendsPage(this));
        this.pageObjects.put(Page.SETTINGS, new SettingsPage(this));
        this.recall();
    }

    private void recall() {
        HudSettings settings = this.hud.settings();
        if (settings == null) {
            return;
        }
        Map<String, String> memory = settings.menuMemory();
        if (memory.isEmpty()) {
            return;
        }
        for (Map.Entry<Page, MenuPage> entry : this.pageObjects.entrySet()) {
            String value = memory.get("page:" + entry.getKey().name());
            if (value == null) continue;
            entry.getValue().recall(value);
        }
        HudGroup savedGroup = HudMenu.enumOf(HudGroup.class, memory.get("group"));
        if (savedGroup != null) {
            this.group = savedGroup;
        }
        for (HudGroup each : HudGroup.values()) {
            String list;
            String chip = memory.get("chip:" + each.name());
            if (chip != null && HudMenu.knownChip(each, chip)) {
                this.chips.put(each, chip);
            }
            if ((list = memory.get("list:" + each.name())) == null) continue;
            this.listScrolls.put(each, HudMenu.number(list));
        }
        Page page = HudMenu.enumOf(Page.class, memory.get("page"));
        if (page == null || !this.pages().contains((Object)page)) {
            return;
        }
        this.page = page;
        int offset = HudMenu.number(memory.get("scroll"));
        MenuPage current = this.pageOf(this.page);
        if (current != null) {
            current.scroll = offset;
            return;
        }
        HudModule module = memory.get("module") == null ? null : this.hud.registry().get(memory.get("module"));
        this.selected = module != null && this.hud.listed(module) ? module.id() : null;
        this.scroll = offset;
        if (this.selected != null) {
            this.drawerFor = this.selected;
            this.drawerScroll = HudMenu.number(memory.get("drawer"));
        }
    }

    private static boolean knownChip(HudGroup which, String chip) {
        return "all".equals(chip) || MenuSections.MODES.contains(chip) || MenuSections.order(which).contains(chip);
    }

    void remember() {
        MenuPage current;
        HudSettings settings = this.hud.settings();
        if (settings == null) {
            return;
        }
        LinkedHashMap<String, String> memory = new LinkedHashMap<String, String>();
        memory.put("page", this.page.name());
        memory.put("group", this.group.name());
        if (this.selected != null) {
            memory.put("module", this.selected);
        }
        memory.put("scroll", String.valueOf(Math.max(0, (current = this.pageOf(this.page)) != null ? current.scroll : this.scroll)));
        if (this.selected != null && this.selected.equals(this.drawerFor)) {
            memory.put("drawer", String.valueOf(Math.max(0, this.drawerScroll)));
        }
        for (HudGroup each : HudGroup.values()) {
            String chip;
            Integer list;
            Integer n = list = this.page == Page.MODULES && each == this.group ? Integer.valueOf(this.scroll) : this.listScrolls.get((Object)each);
            if (list != null && list > 0) {
                memory.put("list:" + each.name(), String.valueOf(list));
            }
            if ((chip = this.chips.get((Object)each)) == null || "all".equals(chip)) continue;
            memory.put("chip:" + each.name(), chip);
        }
        for (Map.Entry entry : this.pageObjects.entrySet()) {
            String value = ((MenuPage)entry.getValue()).memory();
            if (value == null) continue;
            memory.put("page:" + ((Page)((Object)entry.getKey())).name(), value);
        }
        settings.menuMemory(memory);
    }

    private static <E extends Enum<E>> E enumOf(Class<E> type, String name) {
        if (name == null) {
            return null;
        }
        for (Enum each : (Enum[])type.getEnumConstants()) {
            if (!each.name().equals(name)) continue;
            return (E)each;
        }
        return null;
    }

    static int number(String text) {
        if (text == null) {
            return 0;
        }
        try {
            return Math.max(0, Math.min(1000000, Integer.parseInt(text.trim())));
        }
        catch (NumberFormatException broken) {
            return 0;
        }
    }

    void open(String moduleId) {
        HudModule module;
        HudModule hudModule = module = moduleId == null ? null : this.hud.registry().get(moduleId);
        if (module != null && this.hud.listed(module)) {
            this.page = Page.MODULES;
            this.group = HudGroup.of(module);
            this.selected = module.id();
            this.scroll = 0;
        } else {
            this.selected = null;
        }
    }

    boolean back() {
        this.dragger = null;
        if (this.searchBar.close()) {
            return true;
        }
        if (this.plusOffer != null) {
            this.plusOffer = null;
            return true;
        }
        if (this.popup != null) {
            this.popup(null);
            return true;
        }
        if (this.guide.active()) {
            return this.guide.escape();
        }
        if (this.optionText.active()) {
            this.endOptionText();
            return true;
        }
        this.capturing = null;
        this.capturingOption = null;
        this.dragging = null;
        MenuPage current = this.pageOf(this.page);
        if (current != null && current.back()) {
            return true;
        }
        if (this.selected != null) {
            this.selected = null;
            this.scroll = 0;
            return true;
        }
        return false;
    }

    void say(String text, long now) {
        this.notice = text;
        this.noticeAt = now;
        this.noticeUntil = now + 2500L;
    }

    void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        String wardrobeQuery;
        MenuLook look;
        this.hits.clear();
        this.spots.clear();
        this.frameNow = now;
        this.searchBar.frame();
        this.screenWidth = width;
        this.screenHeight = height;
        FriendsFeed feed = HudMenu.feed();
        if (feed != null) {
            feed.visible(this.page == Page.FRIENDS);
        }
        Theme theme = this.hud.theme();
        MenuLook.paint(theme);
        boolean lite = this.lite();
        this.motion.frame(theme, lite, now);
        if (this.openedAt == 0L) {
            this.openedAt = now;
            UiSounds.open();
        }
        if (!this.pages().contains((Object)this.page)) {
            this.page = Page.MODULES;
        }
        this.track(now);
        this.hoverModule = null;
        this.staggerIndex = 0;
        float intro = this.intro(theme, now);
        Gfx.pushAlpha(intro);
        theme.backdrop(canvas, width, height);
        VisualEffects.menuBackdrop();
        canvas.push();
        this.moveForIntro(canvas, theme, lite, intro, width, height);
        HudSettings looks = this.hud.settings();
        this.look = look = MenuLook.fit(width, height, looks != null && MenuLook.modern(looks.theme()), (float)(looks == null ? 100 : looks.menuScale()) / 100.0f);
        int ww = look.ui(1200.0f);
        int wh = look.ui(780.0f);
        int wx = (width - ww) / 2;
        int wy = (height - wh) / 2;
        this.windowX = wx;
        this.windowY = wy;
        this.windowWidth = ww;
        this.windowHeight = wh;
        if (this.guide.setup()) {
            canvas.pop();
            this.guide.render(canvas, width, height, mouseX, mouseY, now);
            this.renderPopup(canvas, theme, mouseX, mouseY, now);
            this.toast(canvas, theme, width, wy + wh - look.ui(28.0f), now);
            Gfx.popAlpha();
            return;
        }
        MenuPage open = this.pageOf(this.page);
        if (open != null && open.immersive()) {
            Gfx.rect(canvas, 0.0f, 0.0f, width, height, look.modern ? -99807727 : -99676142);
            int margin = look.ui(14.0f);
            open.render(canvas, theme, margin, margin, width - margin * 2, margin, height - margin, mouseX, mouseY, now);
            canvas.pop();
            this.renderPopup(canvas, theme, mouseX, mouseY, now);
            this.toast(canvas, theme, width, height - look.ui(36.0f), now);
            Gfx.popAlpha();
            return;
        }
        look.window(canvas, wx, wy, ww, wh);
        boolean underSearch = this.searchBar.covers(mouseX, mouseY);
        int pageX = underSearch ? -100000 : mouseX;
        int pageY = underSearch ? -100000 : mouseY;
        this.titleBar(canvas, look, (float)wx + look.u(24.0f), (float)wy + look.u(10.0f), look.u(1152.0f), mouseX, mouseY, now);
        MenuPanel wardrobe = this.page == Page.COSMETICS ? this.host.embeddedWardrobe() : null;
        String string = wardrobeQuery = wardrobe == null ? null : wardrobe.query();
        if (wardrobeQuery != null) {
            this.wardrobeSearch(canvas, look, wardrobe, wardrobeQuery, (float)wx + look.u(24.0f), (float)wy + look.u(64.0f), look.u(1152.0f), look.u(36.0f), mouseX, mouseY, now);
        } else {
            this.searchBar.header(canvas, look, (float)wx + look.u(24.0f), (float)wy + look.u(64.0f), look.u(1152.0f), look.u(36.0f), mouseX, mouseY, now);
        }
        this.tabs(canvas, look, (float)wx + look.u(24.0f), (float)wy + look.u(108.0f), look.u(1152.0f), look.u(58.0f), pageX, pageY, now);
        int cx = wx + look.ui(24.0f);
        int cw = look.ui(1152.0f);
        int bodyTop = wy + look.ui(184.0f);
        int bodyBottom = wy + look.ui(756.0f);
        this.spot("body", cx, bodyTop, cw, bodyBottom - bodyTop);
        this.body(canvas, theme, cx, bodyTop, cw, bodyTop, bodyBottom, pageX, pageY, now);
        this.searchBar.dropdown(canvas, look, mouseX, mouseY, now);
        canvas.pop();
        this.plusModal(canvas, now, mouseX, mouseY);
        this.renderPopup(canvas, theme, mouseX, mouseY, now);
        this.toast(canvas, theme, width, wy + wh - look.ui(28.0f), now);
        this.guide.render(canvas, width, height, mouseX, mouseY, now);
        Gfx.popAlpha();
        if (this.shown != null) {
            this.shown.scroll = this.scroll;
        }
    }

    MenuLook look() {
        return this.look;
    }

    Tab tab() {
        for (Tab each : Tab.values()) {
            if (each.page != this.page || each.group != null && each.group != this.group) continue;
            return each;
        }
        return Tab.VISUALS;
    }

    void openTab(Tab which) {
        MilliView.reactTab();
        if (which != this.tab()) {
            UiSounds.tab();
        }
        if (this.page == Page.MODULES) {
            this.listScrolls.put(this.group, this.scroll);
        }
        if (which.page == Page.SETTINGS && this.page != Page.SETTINGS) {
            ((SettingsPage)this.pageOf(Page.SETTINGS)).general();
        }
        this.page = which.page;
        if (which.group != null) {
            this.group = which.group;
        }
        this.selected = null;
        this.popup = null;
        Integer kept = this.page == Page.MODULES ? this.listScrolls.get((Object)this.group) : null;
        this.scroll = kept == null ? 0 : kept;
    }

    private void titleBar(HudCanvas canvas, MenuLook look, float x, float y, float width, int mouseX, int mouseY, long now) {
        float logo = look.u(32.0f);
        Brand.draw(canvas, Brand.status(), x + look.u(2.0f), y + look.u(8.0f), logo);
        float nameX = x + look.u(2.0f) + logo + look.u(12.0f);
        float nameSize = look.u(20.0f);
        float nameW = Type.draw(canvas, "MILLIDA", nameX, y + (look.u(48.0f) - nameSize * 1.2f) / 2.0f, Type.Face.BRAND, nameSize, -1183762);
        Type.draw(canvas, "\u00ae", nameX + nameW + look.u(3.0f), y + look.u(14.0f), Type.Face.BRAND, look.u(10.0f), -1460801554);
        Type.draw(canvas, Lang.tr("menu.window.title"), nameX + nameW + look.u(25.0f), y + look.u(16.0f), Type.Face.BOLD, look.u(14.0f), -1460801554);
        HudHooks.Sources sources = HudHooks.sources();
        int rubies = sources == null ? -1 : sources.rubies();
        int shards = sources == null ? -1 : sources.shards();
        float textSize = look.u(14.0f);
        String shardText = shards < 0 ? "0 000" : HudMenu.grouped(shards);
        String rubyText = rubies < 0 ? "0 000" : HudMenu.grouped(rubies);
        float icon = look.u(24.0f);
        float gap = look.u(6.0f);
        float side = look.u(8.0f);
        float padLeft = look.u(look.modern ? 10.0f : 12.0f);
        float padRight = look.u(look.modern ? 4.0f : 5.0f);
        float add = look.u(look.modern ? 28.0f : 30.0f);
        float wh = look.u(look.modern ? 36.0f : 40.0f);
        float shardW = icon + gap + HudMenu.amountWidth(canvas, shardText, textSize) + side;
        float rubyW = side + icon + gap + HudMenu.amountWidth(canvas, rubyText, textSize) + side;
        float walletW = padLeft + shardW + gap + rubyW + gap + add + padRight;
        float wx = x + width - look.u(2.0f) - walletW;
        float wy = y + (look.u(48.0f) - wh) / 2.0f;
        look.well(canvas, wx, wy, walletW, wh);
        this.spot("wallet", wx, wy, walletW, wh);
        float iconY = wy + (wh - icon) / 2.0f;
        float textY = wy + (wh - textSize * 1.2f) / 2.0f;
        float cx = wx + padLeft;
        PxArt.picture(canvas, "shard-48.png", cx, iconY, icon, icon);
        HudMenu.walletAmount(canvas, shards, shardText, cx + icon + gap, iconY, icon, textY, textSize, now);
        if (this.host.canOpenLinks()) {
            this.hits.add(Math.round(cx), Math.round(wy), Math.round(shardW), Math.round(wh), new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.host.open("millida://shop/shards");
                }
            });
        }
        Gfx.rect(canvas, cx += shardW + gap, iconY, look.u(1.0f), icon, look.modern ? 0xFFFFFFF : -14013650);
        PxArt.picture(canvas, "ruby-48.png", cx += side, iconY, icon, icon);
        HudMenu.walletAmount(canvas, rubies, rubyText, cx + icon + gap, iconY, icon, textY, textSize, now);
        if (rubies < 0 && sources != null) {
            final HudHooks.Sources ask = sources;
            if (now - this.walletAskedAt > 15000L) {
                this.walletAskedAt = now;
                ask.refreshWallet();
            }
            this.hits.add(Math.round(wx), Math.round(wy), Math.round(walletW - add - padRight), Math.round(wh), new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.walletAskedAt = System.currentTimeMillis();
                    ask.refreshWallet();
                }
            });
        }
        float ax = wx + walletW - padRight - add;
        float ay = wy + (wh - add) / 2.0f;
        boolean over = Hits.over(mouseX, mouseY, Math.round(ax), Math.round(ay), Math.round(add), Math.round(add));
        float lit = this.hover("wallet:add", over, now);
        look.accentSquare(canvas, ax, ay, add, lit);
        this.walletPlus(canvas, look, ax, ay, add);
        if (this.host.canOpenLinks()) {
            this.hits.add(Math.round(ax), Math.round(ay), Math.round(add), Math.round(add), new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.host.open("millida://shop");
                }
            });
        }
    }

    private void walletPlus(HudCanvas canvas, MenuLook look, float x, float y, float size) {
        float pixel = 1.0f / (float)Math.max(1, canvas.guiScale());
        float thick = Math.max(pixel, (float)Math.round(look.u(1.75f) / pixel) * pixel);
        float arm = (float)Math.round(look.u(10.5f) / pixel) * pixel;
        if (Math.round((arm - thick) / pixel) % 2 != 0) {
            arm += pixel;
        }
        float px = (float)Math.round((x + (size - arm) / 2.0f) / pixel) * pixel;
        float py = (float)Math.round((y + (size - arm) / 2.0f) / pixel) * pixel;
        float mid = (arm - thick) / 2.0f;
        Gfx.rect(canvas, px, py + mid, arm, thick, MenuLook.ON_ACCENT);
        Gfx.rect(canvas, px + mid, py, thick, mid, MenuLook.ON_ACCENT);
        Gfx.rect(canvas, px + mid, py + mid + thick, thick, mid, MenuLook.ON_ACCENT);
    }

    static String grouped(int value) {
        String digits = Integer.toString(value);
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < digits.length(); ++i) {
            if (i > 0 && (digits.length() - i) % 3 == 0) {
                out.append('\u2009');
            }
            out.append(digits.charAt(i));
        }
        return out.toString();
    }

    private static float thinGap(float size) {
        return size * 0.2f;
    }

    private static float amountWidth(HudCanvas canvas, String text, float size) {
        String[] parts = text.split(String.valueOf('\u2009'), -1);
        float total = HudMenu.thinGap(size) * (float)(parts.length - 1);
        for (String part : parts) {
            total += Type.width(canvas, part, Type.Face.BOLD, size);
        }
        return total;
    }

    private void wardrobeSearch(HudCanvas canvas, MenuLook look, final MenuPanel wardrobe, String query, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
        look.well(canvas, x, y, width, height);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
        float lit = this.hover("search:wardrobe", over, now);
        float icon = look.u(16.0f);
        float pad = (height - icon) / 2.0f;
        boolean active = wardrobe.typing();
        PxArt.icon(canvas, "search", x + pad, y + pad, icon, true, active ? -1183762 : MenuLook.mix(-1460801554, -1183762, lit));
        float size = look.u(14.0f);
        float ty = y + (height - size * 1.2f) / 2.0f;
        float left = x + pad + icon + look.u(8.0f);
        if (query.isEmpty()) {
            Type.draw(canvas, Lang.tr("menu.cosmetics.search"), left, ty, Type.Face.REGULAR, size, -2131890194);
        } else {
            float w = Type.draw(canvas, query, left, ty, Type.Face.BOLD, size, -1183762);
            if (active && now / 500L % 2L == 0L) {
                Gfx.rect(canvas, left + w + look.u(2.0f), ty, look.u(1.5f), size * 1.2f, -1183762);
            }
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), new Runnable(){

            @Override
            public void run() {
                wardrobe.focusSearch();
            }
        });
    }

    private static void walletAmount(HudCanvas canvas, int value, String text, float x, float iconY, float icon, float textY, float size, long now) {
        if (value >= 0) {
            HudMenu.amount(canvas, text, x, textY, size);
            return;
        }
        float phase = (float)(now % 1200L) / 1200.0f;
        int alpha = 34 + Math.round(34.0f * (float)Math.sin((double)phase * Math.PI));
        Gfx.rect(canvas, x, iconY + icon * 0.3f, size * 2.2f, icon * 0.4f, alpha << 24 | 0xFFFFFF);
    }

    private static void amount(HudCanvas canvas, String text, float x, float y, float size) {
        for (String part : text.split(String.valueOf('\u2009'), -1)) {
            x += Type.draw(canvas, part, x, y, Type.Face.BOLD, size, -1183762) + HudMenu.thinGap(size);
        }
    }

    private void tabs(HudCanvas canvas, MenuLook look, float x, float y, float width, float height, int mouseX, int mouseY, long now) {
        List<Tab> all = this.tabs();
        float gap = look.u(10.0f);
        float room = width - gap * (float)(all.size() - 1);
        float size = look.modern ? look.u(13.0f) : look.u(15.0f);
        float[] widths = new float[all.size()];
        float natural = 0.0f;
        for (int i = 0; i < all.size(); ++i) {
            widths[i] = Type.width(canvas, all.get(i).title(), Type.Face.BOLD, size) + look.u(look.modern ? 26.0f : 22.0f);
            natural += widths[i];
        }
        float extra = (room - natural) / (float)all.size();
        for (int i = 0; i < all.size(); ++i) {
            widths[i] = extra >= 0.0f ? widths[i] + extra : room / (float)all.size();
        }
        Tab current = this.tab();
        this.spot("tabs", x, y, width, height);
        float tx = x;
        for (int i = 0; i < all.size(); ++i) {
            final Tab tab = all.get(i);
            float each = widths[i];
            boolean over = Hits.over(mouseX, mouseY, Math.round(tx), Math.round(y), Math.round(each), Math.round(height));
            float lit = this.hover("tab:" + tab.name(), over, now);
            look.tab(canvas, tx, y, each, height, tab.colour, tab.title(), 0, tab.icon, tab == current, lit);
            if (tab == current) {
                this.spot(MILLI_TAB, tx, y, each, height);
            }
            this.hits.add(Math.round(tx), Math.round(y), Math.round(each), Math.round(height), new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.openTab(tab);
                }
            });
            tx += each + gap;
        }
    }

    List<Tab> tabs() {
        List<Page> shown = this.pages();
        ArrayList<Tab> out = new ArrayList<Tab>();
        for (Tab each : Tab.values()) {
            if (!shown.contains((Object)each.page)) continue;
            out.add(each);
        }
        return out;
    }

    private boolean lite() {
        HudSettings settings = this.hud.settings();
        return settings != null && settings.lowQuality();
    }

    private void moveForIntro(HudCanvas canvas, Theme theme, boolean lite, float intro, int width, int height) {
        float grow = lite ? 0.0f : theme.introScale();
        canvas.translate((float)width / 2.0f, (float)height / 2.0f + (lite ? 0.0f : theme.offset((1.0f - intro) * 10.0f)));
        if (grow > 0.0f) {
            canvas.scale(1.0f - grow + grow * intro);
        }
        canvas.translate((float)(-width) / 2.0f, (float)(-height) / 2.0f);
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
        boolean lite = this.lite();
        float open = theme.curve(HudMenu.clamp01((float)(now - this.openedAt) / (float)(lite ? 120L : 220L)));
        if (this.closingAt == 0L) {
            return open;
        }
        float closing = HudMenu.clamp01((float)(now - this.closingAt) / (float)(lite ? 120L : 160L));
        return Math.min(open, 1.0f - theme.curve(closing));
    }

    boolean startClosing() {
        if (this.closingAt != 0L) {
            return false;
        }
        this.closingAt = Math.max(1L, this.frameNow);
        UiSounds.close();
        this.popup(null);
        return true;
    }

    boolean closing() {
        return this.closingAt != 0L;
    }

    boolean closingDone(long now) {
        return this.closingAt != 0L && now - this.closingAt >= (this.lite() ? 120L : 160L);
    }

    private View view() {
        return new View(this.page, this.group, this.selected, this.search, this.scroll);
    }

    private static boolean same(String a, String b) {
        return a == null ? b == null : a.equals(b);
    }

    private void track(long now) {
        if (this.shown == null) {
            this.shown = this.view();
            this.listAt = now;
            return;
        }
        if (this.shown.page == this.page && this.page == Page.MODULES && !HudMenu.same(this.shown.selected, this.selected)) {
            this.shown = this.view();
        } else if (this.shown.page != this.page || !HudMenu.same(this.shown.selected, this.selected)) {
            this.direction = this.shown.page != this.page ? (this.page.ordinal() > this.shown.page.ordinal() ? 1 : -1) : (this.selected != null ? 1 : -1);
            this.begin(Switch.PAGE, now);
        } else if (this.page == Page.MODULES && this.selected == null && this.shown.group != this.group) {
            this.direction = this.group.ordinal() > this.shown.group.ordinal() ? 1 : -1;
            this.begin(Switch.SECTION, now);
        } else if (!HudMenu.same(this.shown.search, this.search)) {
            this.shown = this.view();
            this.searchedAt = now;
        }
    }

    private void begin(Switch kind, long now) {
        this.ghost = this.shown;
        this.switching = kind;
        this.switchedAt = now;
        this.listAt = now;
        this.shown = this.view();
    }

    private float switchProgress(long now) {
        return HudMenu.clamp01((float)(now - this.switchedAt) / (float)(this.lite() ? 120L : 180L));
    }

    private void body(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        float t = this.switchProgress(now);
        if (this.ghost == null || this.switching != Switch.PAGE || t >= 1.0f) {
            if (this.switching == Switch.PAGE) {
                this.ghost = null;
                this.switching = null;
            }
            this.renderPage(this.page, canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
            return;
        }
        float shift = this.lite() ? 0.0f : 8.0f;
        float out = theme.curve(Math.min(1.0f, t * 1.6f));
        float in = theme.curve(t);
        if (out < 1.0f) {
            Gfx.pushAlpha(1.0f - out);
            canvas.push();
            canvas.translate(theme.offset((float)(-this.direction) * shift * out), 0.0f);
            this.ghostPage(canvas, theme, x, headerY, width, top, bottom, now);
            canvas.pop();
            Gfx.popAlpha();
        }
        Gfx.pushAlpha(in);
        canvas.push();
        canvas.translate(theme.offset((float)this.direction * shift * (1.0f - in)), 0.0f);
        this.renderPage(this.page, canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
        canvas.pop();
        Gfx.popAlpha();
    }

    private void renderPage(Page which, HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        Scroller scroller;
        if (which == Page.MODULES) {
            if (!this.ghosting) {
                this.scroll = this.modulesScroller.frame(this.scroll, now, false);
            }
            this.modulesPage(canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
            if (!this.ghosting) {
                this.modulesScroller.drew(this.scroll, this.scrollMax);
            }
            return;
        }
        MenuPage current = this.pageOf(which);
        if (current == null) {
            return;
        }
        Scroller scroller2 = scroller = this.ghosting ? null : this.scroller(current);
        if (scroller != null) {
            current.scroll = scroller.frame(current.scroll, now, false);
            current.framePanes(now);
        }
        current.render(canvas, theme, x, headerY, width, top, bottom, mouseX, mouseY, now);
        if (scroller != null) {
            scroller.drew(current.scroll, current.scrollMax);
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void ghostPage(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, long now) {
        if (this.ghost.page == Page.COSMETICS && this.host.embeddedWardrobe() != null) {
            return;
        }
        Page livePage = this.page;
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
        }
        finally {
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

    void staggerIn(HudCanvas canvas, Theme theme, long now) {
        float shown = 1.0f;
        if (!this.ghosting && !this.lite()) {
            int index = Math.min(this.staggerIndex, 8);
            float t = (float)(now - this.listAt - (long)index * 12L) / 160.0f;
            shown = theme.curve(HudMenu.clamp01(t));
        }
        ++this.staggerIndex;
        Gfx.pushAlpha(shown);
        canvas.push();
        canvas.translate(0.0f, theme.offset((1.0f - shown) * 4.0f));
    }

    void staggerOut(HudCanvas canvas) {
        canvas.pop();
        Gfx.popAlpha();
    }

    float press(Theme theme, int x, int y, int width, int height, long now) {
        if (this.pressAt == 0L || this.ghosting || this.lite()) {
            return 0.0f;
        }
        long t = now - this.pressAt;
        if (t < 0L || t >= 200L || !Hits.over(this.pressX, this.pressY, x, y, width, height)) {
            return 0.0f;
        }
        return t < 100L ? 1.0f : 1.0f - theme.curve((float)(t - 100L) / 100.0f);
    }

    void pressIn(HudCanvas canvas, Theme theme, int x, int y, int width, int height, long now) {
        canvas.push();
        float amount = this.press(theme, x, y, width, height, now);
        if (amount > 0.0f) {
            theme.pressed(canvas, x, y, width, height, amount);
        }
    }

    float hover(String key, boolean hover, long now) {
        return this.motion.to(key, hover ? 1.0f : 0.0f, now, 120L);
    }

    static int mix(int from, int to, float t) {
        float k = HudMenu.clamp01(t);
        int a = Math.round((float)(from >>> 24 & 0xFF) * (1.0f - k) + (float)(to >>> 24 & 0xFF) * k);
        int r = Math.round((float)(from >> 16 & 0xFF) * (1.0f - k) + (float)(to >> 16 & 0xFF) * k);
        int g = Math.round((float)(from >> 8 & 0xFF) * (1.0f - k) + (float)(to >> 8 & 0xFF) * k);
        int b = Math.round((float)(from & 0xFF) * (1.0f - k) + (float)(to & 0xFF) * k);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private void toast(HudCanvas canvas, Theme theme, int width, int y, long now) {
        if (this.notice == null || now >= this.noticeUntil) {
            return;
        }
        float in = theme.curve(HudMenu.clamp01((float)(now - this.noticeAt) / 200.0f));
        float out = theme.curve(HudMenu.clamp01((float)(this.noticeUntil - now) / 200.0f));
        float shown = this.lite() ? 1.0f : Math.min(in, out);
        float size = this.look.u(15.0f);
        float w = Type.width(canvas, this.notice, Type.Face.BOLD, size) + this.look.u(36.0f);
        float h = this.look.u(44.0f);
        float nx = ((float)width - w) / 2.0f;
        float ny = (float)y - h;
        Gfx.pushAlpha(shown);
        canvas.push();
        canvas.translate(0.0f, theme.offset((1.0f - shown) * this.look.u(20.0f)));
        this.look.toast(canvas, nx, ny, w, h);
        Type.draw(canvas, this.notice, nx + this.look.u(18.0f), ny + (h - size * 1.2f) / 2.0f - this.look.u(1.0f), Type.Face.BOLD, size, -1183762);
        canvas.pop();
        Gfx.popAlpha();
    }

    private void dock(HudCanvas canvas, Theme theme, int centreX, int y, int mouseX, int mouseY, long now) {
        List<Page> pages = this.pages();
        int width = pages.size() * 28 + (pages.size() - 1) * 8 + 12;
        int x = centreX - width / 2;
        theme.dock(canvas, x, y, width, 40);
        float glide = this.motion.to("dock", Math.max(0, pages.indexOf((Object)this.page)), now, 180L);
        float indicatorX = theme.offset((float)(x + 6) + glide * 36.0f);
        this.pressIn(canvas, theme, Math.round(indicatorX), y + 6, 28, 28, now);
        theme.dockIndicator(canvas, indicatorX, y + 6, 28);
        canvas.pop();
        int bx = x + 6;
        for (final Page each : pages) {
            boolean over = Hits.over(mouseX, mouseY, bx, y + 6, 28, 28);
            float lit = this.hover("dock:" + each.name(), over, now);
            this.pressIn(canvas, theme, bx, y + 6, 28, 28, now);
            theme.dockSlot(canvas, bx, y + 6, 28, each.icon, each == this.page, false);
            if (lit > 0.01f) {
                Gfx.pushAlpha(lit);
                theme.dockSlot(canvas, bx, y + 6, 28, each.icon, each == this.page, true);
                Gfx.popAlpha();
            }
            canvas.pop();
            this.hits.add(bx, y + 6, 28, 28, new Runnable(){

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
            if (lit > 0.01f) {
                float w = theme.labelWidth(canvas, each.title(), 7.5f, false) + 12.0f;
                int tx = Math.round((float)bx + 14.0f - w / 2.0f);
                Gfx.pushAlpha(lit);
                canvas.push();
                canvas.translate(0.0f, theme.offset((1.0f - lit) * 3.0f));
                theme.chip(canvas, tx, y - 15 - 5, Math.round(w), 15, each.title(), false);
                canvas.pop();
                Gfx.popAlpha();
            }
            bx += 36;
        }
    }

    List<Page> pages() {
        ArrayList<Page> out = new ArrayList<Page>();
        HudModule waypoints = this.hud.registry().get("waypoints");
        for (Page each : Page.values()) {
            if (each == Page.FRIENDS) continue;
            if (each == Page.WAYPOINTS && waypoints != null && this.hud.hidden(waypoints)) continue;
            out.add(each);
        }
        return out;
    }

    int sections(HudCanvas canvas, Theme theme, int x, int y, String[] labels, int current, int mouseX, int mouseY, final SectionPick pick) {
        if (labels.length == 1) {
            theme.label(canvas, labels[0], x, (float)y + 3.3999996f, 11.0f, true, theme.textColor());
            return x + Math.round(theme.labelWidth(canvas, labels[0], 11.0f, true));
        }
        float[] widths = new float[labels.length];
        float total = 4.0f;
        for (int i = 0; i < labels.length; ++i) {
            widths[i] = theme.labelWidth(canvas, labels[i], 9.0f, false) + 24.0f;
            total += widths[i];
        }
        int height = 20;
        theme.segmentTrack(canvas, x, y, Math.round(total), height);
        float targetX = 2.0f;
        for (int i = 0; i < current && i < labels.length; ++i) {
            targetX += widths[i];
        }
        String key = "seg:" + this.page.name() + ":" + (this.selected == null ? "" : "s") + labels.length;
        long now = this.frameNow;
        float thumbX = this.motion.to(key + ":x", targetX, now, 180L);
        float thumbW = this.motion.to(key + ":w", widths[Math.max(0, Math.min(current, labels.length - 1))], now, 180L);
        theme.segmentThumb(canvas, (float)x + theme.offset(thumbX), y + 2, theme.offset(thumbW), height - 4);
        float cursor = (float)x + 2.0f;
        for (int i = 0; i < labels.length; ++i) {
            boolean over = Hits.over(mouseX, mouseY, Math.round(cursor), y, Math.round(widths[i]), height);
            float w = theme.labelWidth(canvas, labels[i], 9.0f, false);
            float under = HudMenu.clamp01(1.0f - Math.abs(thumbX - (cursor - (float)x)) / Math.max(1.0f, widths[i]));
            float lit = this.hover(key + ":h" + i, over, now);
            int rest = HudMenu.mix(theme.mutedColor(), theme.textColor(), lit);
            int color = HudMenu.mix(rest, theme.onAccentColor(), under);
            theme.label(canvas, labels[i], cursor + (widths[i] - w) / 2.0f, (float)y + ((float)height - 10.8f) / 2.0f, 9.0f, false, color);
            final int index = i;
            this.hits.add(Math.round(cursor), y, Math.round(widths[i]), height, new Runnable(){

                @Override
                public void run() {
                    pick.pick(index);
                }
            });
            cursor += widths[i];
        }
        return Math.round((float)x + total);
    }

    void tooltip(HudCanvas canvas, Theme theme, int mouseX, int mouseY, long now) {
        boolean wanted;
        if (this.hoverModule != this.tooltipModule) {
            this.tooltipModule = this.hoverModule;
            this.tooltipSince = now;
        }
        boolean bl = wanted = this.tooltipModule != null && this.popup == null && this.closingAt == 0L && now - this.tooltipSince >= 700L;
        if (wanted) {
            this.tipModule = this.tooltipModule;
            this.tipX = mouseX;
            this.tipY = mouseY;
        }
        float fade = this.motion.to("tip", wanted ? 1.0f : 0.0f, now, 120L);
        if (this.tipModule == null || fade <= 0.01f) {
            if (!wanted) {
                this.tipModule = null;
            }
            return;
        }
        HudModule module = this.tipModule;
        String description = ModuleText.description(module);
        boolean settings = !module.allOptions().isEmpty();
        String hint = settings ? Lang.tr("menu.tip.settings") : Lang.tr("menu.tip.enable");
        float width = Math.max(theme.labelWidth(canvas, ModuleText.name(module), 9.0f, true), Math.max(theme.labelWidth(canvas, description, 7.5f, false), theme.labelWidth(canvas, hint, 7.5f, false) + 14.0f)) + 16.0f;
        int[] previewSize = this.hud.previewSize(canvas, module, now);
        if (previewSize != null) {
            width = Math.max(width, Math.min(240.0f, (float)previewSize[0] * 1.0f) + 16.0f);
        }
        width = Math.min(width, 256.0f);
        ArrayList<String> lines = description.isEmpty() ? new ArrayList<String>() : new ArrayList<String>(HudMenu.wrap(canvas, theme, description, width - 16.0f, 7.5f));
        float previewScale = previewSize == null ? 0.0f : Math.min(1.0f, Math.min((width - 16.0f) / (float)previewSize[0], 72.0f / (float)previewSize[1]));
        float previewHeight = previewSize == null ? 0.0f : (float)previewSize[1] * previewScale + 8.0f;
        float height = 24.8f + (float)lines.size() * 10.5f + 16.0f + previewHeight;
        float x = Math.min(this.tipX + 10.0f, (float)this.screenWidth - width - 4.0f);
        float y = Math.min(this.tipY + 12.0f, (float)this.screenHeight - height - 4.0f);
        Gfx.pushAlpha(fade);
        canvas.push();
        canvas.translate(0.0f, theme.offset((1.0f - fade) * 4.0f));
        theme.dock(canvas, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
        float ty = y + 7.0f;
        theme.label(canvas, ModuleText.name(module), x + 8.0f, ty, 9.0f, true, theme.textColor());
        ty += 15.8f;
        for (Object lineIter : lines) {
            String line = (String)lineIter;
            theme.label(canvas, line, x + 8.0f, ty, 7.5f, false, theme.mutedColor());
            ty += 10.5f;
        }
        if (previewSize != null) {
            float shownWidth = (float)previewSize[0] * previewScale;
            this.hud.drawPreview(canvas, module, previewSize, Math.round(x + (width - shownWidth) / 2.0f), Math.round(ty + 3.0f), previewScale, now);
            ty += previewHeight;
        }
        theme.icon(canvas, settings ? 57998 : 57636, x + 8.0f, ty + 1.0f, 9.0f, theme.accentColor());
        theme.label(canvas, hint, x + 21.0f, ty + 1.0f, 7.5f, false, theme.textColor());
        canvas.pop();
        Gfx.popAlpha();
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void modulesPage(HudCanvas canvas, Theme theme, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        int mark;
        float out;
        float shift;
        boolean sliding;
        boolean drawer;
        this.keepTouched();
        HudModule module = this.selected == null ? null : this.hud.registry().get(this.selected);
        boolean bl = drawer = module != null && this.hud.listed(module);
        if (!drawer && this.selected != null) {
            this.selected = null;
        }
        int headTop = top;
        int n = drawer ? -100000 : mouseY;
        List<HudModule> modules = this.shown(this.group);
        List<Object> layout = this.layout(this.group, modules);
        int content = this.layoutHeight(layout);
        this.scrollMax = Math.max(0, content - (bottom - (top += this.moduleHeader(canvas, theme, this.group, x, headTop, width, drawer ? -100000 : mouseX, n, now))));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        float t = this.switchProgress(now);
        boolean bl2 = sliding = this.switching == Switch.SECTION && this.ghost != null && t < 1.0f && !this.ghosting;
        if (this.switching == Switch.SECTION && t >= 1.0f) {
            this.switching = null;
            this.ghost = null;
        }
        float f = shift = this.lite() ? 0.0f : 8.0f;
        if (sliding && (out = theme.curve(Math.min(1.0f, t * 1.6f))) < 1.0f) {
            List<Object> before = this.layout(this.ghost.group, this.shown(this.ghost.group));
            mark = this.hits.size();
            int items = this.staggerIndex;
            this.ghosting = true;
            Gfx.pushAlpha(1.0f - out);
            canvas.push();
            canvas.translate(theme.offset((float)(-this.direction) * shift * out), 0.0f);
            try {
                this.grid(canvas, theme, before, x, width, top, bottom, this.ghost.scroll, -100000, -100000, now);
            }
            finally {
                canvas.pop();
                Gfx.popAlpha();
                this.ghosting = false;
                this.staggerIndex = items;
                this.hits.truncate(mark);
                this.hoverModule = null;
            }
        }
        float in = sliding ? theme.curve(t) : 1.0f;
        float dim = this.motion.to("drawer", drawer ? 1.0f : 0.0f, now, 200L);
        Gfx.pushAlpha(in * (1.0f - 0.6f * dim));
        canvas.push();
        canvas.translate(theme.offset((float)this.direction * shift * (1.0f - in)), 0.0f);
        mark = this.hits.size();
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
            this.scrollbar(canvas, theme, x + width + this.look.ui(9.0f), top, bottom - top, content);
        }
        if (dim > 0.01f && module != null) {
            this.drawer(canvas, theme, module, dim, mouseX, mouseY, now);
        }
    }

    String chip(HudGroup which) {
        String picked = this.chips.get((Object)which);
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
        }
        ArrayList<HudModule> out = new ArrayList<HudModule>();
        for (HudModule each : all) {
            if (!(MenuSections.mode(picked) ? MenuSections.in(picked, each) : picked.equals(MenuSections.of(each)))) continue;
            out.add(each);
        }
        return out;
    }

    List<Object> layout(HudGroup which, List<HudModule> modules) {
        ArrayList<Object> out = new ArrayList<Object>();
        boolean speed = which == HudGroup.OPTIMIZATION;
        String picked = this.chip(which);
        if (!"all".equals(picked)) {
            out.addAll(modules);
            if (speed && !MenuSections.mode(picked)) {
                out.addAll(SpeedOptions.in(this.hud, picked));
            }
            return out;
        }
        for (String section : MenuSections.order(which)) {
            boolean first = true;
            for (HudModule each : modules) {
                if (!section.equals(MenuSections.of(each))) continue;
                if (first) {
                    out.add(section);
                    first = false;
                }
                out.add(each);
            }
            if (!speed) continue;
            for (SpeedOptions.Item item : SpeedOptions.in(this.hud, section)) {
                if (first) {
                    out.add(section);
                    first = false;
                }
                out.add(item);
            }
        }
        boolean rest = true;
        for (HudModule each : modules) {
            if (MenuSections.order(which).contains(MenuSections.of(each))) continue;
            if (rest) {
                out.add(MenuSections.of(each));
                rest = false;
            }
            out.add(each);
        }
        return out;
    }

    private int moduleHeader(HudCanvas canvas, Theme theme, final HudGroup which, int x, int top, int width, int mouseX, int mouseY, long now) {
        int i;
        float y = (float)top + this.look.u(4.0f);
        if (which == HudGroup.OPTIMIZATION) {
            y = this.speedHeader(canvas, x, y, width, mouseX, mouseY, now);
        }
        ArrayList<String> keys = new ArrayList<String>();
        keys.add("all");
        List<HudModule> all = this.filtered(which, "");
        for (String string : MenuSections.order(which)) {
            for (HudModule hudModule : all) {
                if (!string.equals(MenuSections.of(hudModule))) continue;
                keys.add(string);
                break;
            }
            if (which != HudGroup.OPTIMIZATION || keys.contains(string) || SpeedOptions.in(this.hud, string).isEmpty()) continue;
            keys.add(string);
        }
        int sections = keys.size();
        if (which != HudGroup.OPTIMIZATION) {
            block2: for (String mode : MenuSections.MODES) {
                for (HudModule each : all) {
                    if (!MenuSections.in(mode, each)) continue;
                    keys.add(mode);
                    continue block2;
                }
            }
        }
        float f = this.look.u(32.0f);
        float size = this.look.u(12.0f);
        float f2 = this.look.u(18.0f);
        float gap = this.look.u(6.0f);
        float[] xs = new float[keys.size()];
        float[] ws = new float[keys.size()];
        float cx = x;
        String picked = this.chip(which);
        int pickedAt = 0;
        for (int i2 = 0; i2 < keys.size(); ++i2) {
            String key = (String)keys.get(i2);
            if (i2 == sections && sections < keys.size()) {
                cx += this.look.u(10.0f);
            }
            String label = "all".equals(key) ? Lang.tr("menu.section.all") : MenuSections.title(key);
            int count = this.countFor(which, key, all);
            float w = this.look.u(10.0f) + f2 + this.look.u(6.0f) + Type.width(canvas, label, Type.Face.BOLD, size) + this.look.u(8.0f) + Type.width(canvas, String.valueOf(count), Type.Face.REGULAR, this.look.u(10.5f)) + this.look.u(12.0f);
            xs[i2] = cx;
            ws[i2] = w;
            if (key.equals(picked)) {
                pickedAt = i2;
            }
            cx += w + gap;
        }
        if (sections < keys.size()) {
            float divider = xs[sections] - this.look.u(8.0f);
            Gfx.rect(canvas, divider, y + this.look.u(6.0f), Math.max(this.look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), f - this.look.u(12.0f), this.look.modern ? 0x24FFFFFF : -12960704);
        }
        int colour = this.tab().colour;
        float hx = this.motion.to("chipx:" + which.name(), xs[pickedAt], now);
        float hw = this.motion.to("chipw:" + which.name(), ws[pickedAt], now);
        for (i = 0; i < keys.size(); ++i) {
            boolean over = Hits.over(mouseX, mouseY, Math.round(xs[i]), Math.round(y), Math.round(ws[i]), Math.round(f));
            float lit = this.hover("chip:" + which.name() + ":" + (String)keys.get(i), over, now);
            if (this.look.modern) {
                Gfx.roundRect(canvas, xs[i], y, ws[i], f, f / 2.0f, MenuLook.mix(-14474201, -13947856, lit));
                continue;
            }
            Px.bevel(canvas, xs[i], y, ws[i], f, this.look.u(3.0f), MenuLook.mix(-14013392, -13355461, lit), 0x1FFFFFFF, this.look.u(2.0f), 0x66000000, this.look.u(3.0f));
        }
        if (this.look.modern) {
            Gfx.roundRect(canvas, hx, y, hw, f, f / 2.0f, MenuLook.ACCENT);
        } else {
            Px.bevel(canvas, hx, y, hw, f, this.look.u(3.0f), colour, 0x40FFFFFF, this.look.u(2.0f), 0x59000000, this.look.u(3.0f));
        }
        for (i = 0; i < keys.size(); ++i) {
            final String key = (String)keys.get(i);
            float on = HudMenu.clamp01(1.0f - Math.abs(hx - xs[i]) / Math.max(1.0f, ws[i]));
            int ink = MenuLook.mix(-1183762, this.look.modern ? MenuLook.ON_ACCENT : -1, on);
            String label = "all".equals(key) ? Lang.tr("menu.section.all") : MenuSections.title(key);
            float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
            PxArt.styled(canvas, MenuSections.icon(key), xs[i] + this.look.u(10.0f), y + (f - f2) / 2.0f - lift, f2);
            float tx = xs[i] + this.look.u(10.0f) + f2 + this.look.u(6.0f);
            float ty = y + f / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) - lift;
            Type.draw(canvas, label, tx, ty, Type.Face.BOLD, size, ink);
            String count = String.valueOf(this.countFor(which, key, all));
            Type.draw(canvas, count, tx + Type.width(canvas, label, Type.Face.BOLD, size) + this.look.u(8.0f), y + f / 2.0f - Type.figureMiddle(canvas, Type.Face.REGULAR, this.look.u(10.5f)) - lift, Type.Face.REGULAR, this.look.u(10.5f), MenuLook.mix(-2131890194, this.look.modern ? -1727651826 : -855638017, on));
            this.hits.add(Math.round(xs[i]), Math.round(y), Math.round(ws[i]), Math.round(f), new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.chip(which, key);
                }
            });
        }
        y += f + this.look.u(4.0f);
        if (MenuSections.mode(picked)) {
            y = this.modeBanner(canvas, which, picked, x, y, width, mouseX, mouseY, now);
        }
        return Math.round(y - (float)top);
    }

    void captureKey(String moduleId, String option) {
        this.capturing = moduleId;
        this.capturingOption = option;
    }

    boolean capturingKey(String moduleId, String option) {
        return moduleId.equals(this.capturing) && (option == null ? this.capturingOption == null : option.equals(this.capturingOption));
    }

    float pills(HudCanvas canvas, String key, float x, float y, String[] labels, String[] icons, int current, int mouseX, int mouseY, long now, final Pick pick) {
        int i;
        float h = this.look.u(36.0f);
        float size = this.look.u(13.0f);
        float icon = this.look.u(20.0f);
        float gap = this.look.u(16.0f);
        float[] xs = new float[labels.length];
        float[] ws = new float[labels.length];
        float cx = x;
        for (int i2 = 0; i2 < labels.length; ++i2) {
            boolean pictured = icons != null && icons[i2] != null;
            float w = this.look.u(14.0f) + (pictured ? icon + this.look.u(8.0f) : 0.0f) + Type.width(canvas, labels[i2], Type.Face.BOLD, size) + this.look.u(16.0f);
            xs[i2] = cx;
            ws[i2] = w;
            cx += w + gap;
        }
        int at = Math.max(0, Math.min(labels.length - 1, current));
        float hx = this.motion.to("pills:x:" + key, xs[at], now);
        float hw = this.motion.to("pills:w:" + key, ws[at], now);
        for (i = 0; i < labels.length; ++i) {
            boolean over = Hits.over(mouseX, mouseY, Math.round(xs[i]), Math.round(y), Math.round(ws[i]), Math.round(h));
            float lit = this.hover("pills:" + key + ":" + i, over, now);
            if (this.look.modern) {
                Gfx.roundRect(canvas, xs[i], y, ws[i], h, h / 2.0f, MenuLook.mix(-14474201, -13947856, lit));
                continue;
            }
            Px.bevel(canvas, xs[i], y, ws[i], h, this.look.u(3.0f), MenuLook.mix(-14013392, -13355461, lit), 0x1FFFFFFF, this.look.u(2.0f), 0x66000000, this.look.u(3.0f));
        }
        if (this.look.modern) {
            Gfx.roundRect(canvas, hx, y, hw, h, h / 2.0f, MenuLook.ACCENT);
        } else {
            Px.bevel(canvas, hx, y, hw, h, this.look.u(3.0f), MenuLook.ACCENT, MenuLook.ACCENT_HI, this.look.u(2.0f), MenuLook.ACCENT_LO, this.look.u(3.0f));
        }
        for (i = 0; i < labels.length; ++i) {
            final int index = i;
            float on = HudMenu.clamp01(1.0f - Math.abs(hx - xs[i]) / Math.max(1.0f, ws[i]));
            int ink = MenuLook.mix(-1183762, MenuLook.ON_ACCENT, on);
            float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
            float tx = xs[i] + this.look.u(14.0f);
            if (icons != null && icons[i] != null) {
                PxArt.icon(canvas, icons[i], tx - this.look.u(2.0f), y + (h - icon) / 2.0f - lift, icon, false, -1);
                tx += icon + this.look.u(6.0f);
            }
            Type.draw(canvas, labels[i], tx, y + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size) - lift, Type.Face.BOLD, size, ink);
            this.hits.add(Math.round(xs[i]), Math.round(y), Math.round(ws[i]), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    pick.pick(index);
                }
            });
        }
        return cx - x;
    }

    private int countFor(HudGroup which, String key, List<HudModule> all) {
        int options;
        int n = which != HudGroup.OPTIMIZATION || MenuSections.mode(key) ? 0 : (options = SpeedOptions.in(this.hud, "all".equals(key) ? null : key).size());
        if ("all".equals(key)) {
            return all.size() + options;
        }
        int count = options;
        for (HudModule each : all) {
            if (!(MenuSections.mode(key) ? MenuSections.in(key, each) : key.equals(MenuSections.of(each)))) continue;
            ++count;
        }
        return count;
    }

    static int modeColour(String mode) {
        return "mode:anarchy".equals(mode) ? -38050 : ("mode:bedwars".equals(mode) ? -11563521 : -11170);
    }

    private float modeBanner(HudCanvas canvas, HudGroup which, final String mode, int x, float y, int width, int mouseX, int mouseY, long now) {
        float h = this.look.u(56.0f);
        float w = (float)width - this.look.u(16.0f);
        int colour = HudMenu.modeColour(mode);
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, this.look.u(12.0f), MenuLook.mix(-15263718, colour, 0.12f));
            Gfx.outline(canvas, x, y, w, h, this.look.u(12.0f), Math.max(this.look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), MenuLook.mix(0x14FFFFFF, colour, 0.5f));
        } else {
            Px.bevel(canvas, x, y, w, h, this.look.u(4.0f), Px.blend(-14803168, colour & 0xFFFFFF | 0x26000000), 0x1AFFFFFF, this.look.u(2.0f), 0x66000000, this.look.u(4.0f));
        }
        float icon = this.look.u(26.0f);
        PxArt.styled(canvas, MenuSections.icon(mode), (float)x + this.look.u(16.0f), y + (h - icon) / 2.0f, icon);
        float tx = (float)x + this.look.u(16.0f) + icon + this.look.u(14.0f);
        Type.draw(canvas, Lang.tr("menu.section.set_title", MenuSections.title(mode)), tx, y + this.look.u(10.0f), Type.Face.BOLD, this.look.u(14.0f), -1183762);
        Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("menu.section.set_hint"), w - (tx - (float)x) - this.look.u(220.0f), this.look.u(11.5f)), tx, y + this.look.u(31.0f), Type.Face.REGULAR, this.look.u(11.5f), -1460801554);
        final ArrayList<HudModule> set = new ArrayList<HudModule>();
        int on = 0;
        for (HudModule each : this.filtered(which, "")) {
            if (!MenuSections.in(mode, each) || !this.hud.available(each) || this.hud.locked(each) || this.hud.blockedByServer(each)) continue;
            set.add(each);
            if (!this.hud.state(each.id()).enabled()) continue;
            ++on;
        }
        boolean full = on >= set.size();
        String label = full ? Lang.tr("menu.section.set_done") : Lang.tr("menu.section.set_go", set.size() - on);
        float bw = Type.width(canvas, label, Type.Face.BOLD, this.look.u(12.5f)) + this.look.u(36.0f);
        float bh = this.look.u(34.0f);
        float bx = (float)x + w - bw - this.look.u(12.0f);
        float by = y + (h - bh) / 2.0f;
        boolean over = !full && Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
        this.look.button(canvas, bx, by, bw, bh, label, full ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, this.hover("mode:go:" + mode, over, now), false, this.look.u(12.5f));
        if (!full) {
            this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

                @Override
                public void run() {
                    for (HudModule each : set) {
                        HudMenu.this.hud.state(each.id()).enabled(true);
                    }
                    HudMenu.this.hud.save();
                    UiSounds.toggle(true);
                    HudMenu.this.say(Lang.tr("menu.section.set_on", MenuSections.title(mode)), System.currentTimeMillis());
                }
            });
        }
        return y + h + this.look.u(12.0f);
    }

    private float speedHeader(HudCanvas canvas, int x, float y, int width, int mouseX, int mouseY, long now) {
        float h = this.look.u(88.0f);
        float gap = this.look.u(10.0f);
        float fpsW = this.look.u(150.0f);
        int fps = this.hud.fps();
        String nowLabel = Lang.tr("menu.speed.now");
        if (FrameBoost.work() == FrameBoost.Work.WORKING && FrameBoost.shownPerSecond() > FrameBoost.realPerSecond()) {
            nowLabel = Lang.tr("menu.speed.now_fg", FrameBoost.realPerSecond());
            fps = FrameBoost.shownPerSecond();
        }
        int colour = fps < 0 ? -1460801554 : (fps >= 120 ? -10566067 : (fps >= 60 ? -11170 : -38050));
        this.speedCard(canvas, x, y, fpsW, h, false, 0.0f);
        Type.draw(canvas, HudMenu.fitFace(canvas, nowLabel, fpsW - this.look.u(24.0f), this.look.u(11.5f), Type.Face.REGULAR), (float)x + this.look.u(16.0f), y + this.look.u(12.0f), Type.Face.REGULAR, this.look.u(11.5f), -1460801554);
        String value = fps < 0 ? "\u2014" : String.valueOf(fps);
        float big = this.look.u(32.0f);
        Type.draw(canvas, value, (float)x + this.look.u(16.0f), y + this.look.u(32.0f), Type.Face.BOLD, big, colour);
        Type.draw(canvas, "FPS", (float)x + this.look.u(16.0f) + Type.width(canvas, value, Type.Face.BOLD, big) + this.look.u(8.0f), y + this.look.u(50.0f), Type.Face.BOLD, this.look.u(13.0f), -2131890194);
        String[] keys = SpeedPresets.BUILT_IN;
        String[] icons = new String[]{"pf-potato", "sec-speed", "pf-diamond", "pf-star", "m-sound-mixer"};
        float cardW = ((float)width - this.look.u(16.0f) - fpsW - gap * (float)keys.length) / (float)keys.length;
        String active = SpeedPresets.active();
        for (int i = 0; i < keys.length; ++i) {
            final String preset = keys[i];
            float cx = (float)x + fpsW + gap + (float)i * (cardW + gap);
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(cardW), Math.round(h));
            float lit = this.hover("speed:" + preset, over, now);
            boolean on = preset.equals(active);
            float shown = this.motion.to("speed:on:" + preset, on ? 1.0f : 0.0f, now);
            this.speedCard(canvas, cx, y, cardW, h, on, lit);
            int ink = this.look.modern ? MenuLook.mix(-1183762, MenuLook.ON_ACCENT, shown) : -1183762;
            float icon = this.look.u(24.0f) + this.look.u(3.0f) * lit;
            PxArt.icon(canvas, icons[i], cx + this.look.u(12.0f) - this.look.u(1.5f) * lit, y + this.look.u(10.0f) - this.look.u(1.5f) * lit, icon, false, -1);
            Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("menu.speed." + preset), cardW - this.look.u(56.0f), this.look.u(14.0f)), cx + this.look.u(44.0f), y + this.look.u(15.0f), Type.Face.BOLD, this.look.u(14.0f), ink);
            List<String> lines = HudMenu.wrapFace(canvas, Lang.tr("menu.speed." + preset + "_hint"), cardW - this.look.u(24.0f), this.look.u(11.0f), Type.Face.REGULAR);
            for (int l = 0; l < Math.min(2, lines.size()); ++l) {
                Type.draw(canvas, lines.get(l), cx + this.look.u(12.0f), y + this.look.u(44.0f) + (float)l * this.look.u(16.0f), Type.Face.REGULAR, this.look.u(11.0f), this.look.modern ? MenuLook.mix(-1460801554, -1291444210, shown) : -1460801554);
            }
            this.hits.add(Math.round(cx), Math.round(y), Math.round(cardW), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    SpeedPresets.apply(HudMenu.this.hud, preset);
                    UiSounds.toggle(!"pretty".equals(preset));
                    HudMenu.this.say(Lang.tr("menu.speed.applied", Lang.tr("menu.speed." + preset)), System.currentTimeMillis());
                }
            });
        }
        float ph = this.look.u(30.0f);
        float px = x;
        Type.draw(canvas, Lang.tr("menu.speed.own"), px, (y += h + this.look.u(10.0f)) + ph / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, this.look.u(12.0f)), Type.Face.BOLD, this.look.u(12.0f), -2131890194);
        px += Type.width(canvas, Lang.tr("menu.speed.own"), Type.Face.BOLD, this.look.u(12.0f)) + this.look.u(12.0f);
        for (final SpeedPresets.Own own : SpeedPresets.own()) {
            float w = Type.width(canvas, own.name, Type.Face.BOLD, this.look.u(12.0f)) + this.look.u(56.0f);
            boolean over = Hits.over(mouseX, mouseY, Math.round(px), Math.round(y), Math.round(w), Math.round(ph));
            float lit = this.hover("speed:own:" + own.number, over, now);
            boolean on = own.key().equals(active);
            this.ownPill(canvas, px, y, w, ph, on, lit);
            PxArt.icon(canvas, "pf-crown", px + this.look.u(9.0f), y + (ph - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), false, -1);
            int ink = on ? (this.look.modern ? MenuLook.ON_ACCENT : -1) : -1183762;
            Type.draw(canvas, own.name, px + this.look.u(31.0f), y + ph / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, this.look.u(12.0f)), Type.Face.BOLD, this.look.u(12.0f), ink);
            this.hits.add(Math.round(px), Math.round(y), Math.round(w - this.look.u(22.0f)), Math.round(ph), new Runnable(){

                @Override
                public void run() {
                    SpeedPresets.apply(HudMenu.this.hud, own);
                    UiSounds.toggle(true);
                    HudMenu.this.say(Lang.tr("menu.speed.applied", own.name), System.currentTimeMillis());
                }
            });
            float xs = this.look.u(16.0f);
            float xx = px + w - this.look.u(8.0f) - xs;
            float xy = y + (ph - xs) / 2.0f;
            boolean overX = Hits.over(mouseX, mouseY, Math.round(xx), Math.round(xy), Math.round(xs), Math.round(xs));
            Gfx.pushAlpha(0.35f + 0.65f * this.hover("speed:ownx:" + own.number, overX, now));
            PxArt.icon(canvas, "x", xx + this.look.u(3.0f), xy + this.look.u(3.0f), xs - this.look.u(6.0f), true, ink);
            Gfx.popAlpha();
            this.hits.add(Math.round(xx - this.look.u(3.0f)), Math.round(y), Math.round(xs + this.look.u(9.0f)), Math.round(ph), new Runnable(){

                @Override
                public void run() {
                    SpeedPresets.remove(own);
                    UiSounds.toggle(false);
                }
            });
            px += w + this.look.u(8.0f);
        }
        String saveLabel = Lang.tr("menu.speed.save_own");
        float sw = Type.width(canvas, saveLabel, Type.Face.BOLD, this.look.u(12.0f)) + this.look.u(42.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(px), Math.round(y), Math.round(sw), Math.round(ph));
        this.look.plate(canvas, px, y, sw, ph, MenuLook.Kind.DARK, this.hover("speed:save", over, now), false);
        float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
        PxArt.icon(canvas, "plus", px + this.look.u(12.0f), y + (ph - this.look.u(12.0f)) / 2.0f - lift, this.look.u(12.0f), true, MenuLook.ACCENT);
        Type.draw(canvas, saveLabel, px + this.look.u(30.0f), y + ph / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, this.look.u(12.0f)) - lift, Type.Face.BOLD, this.look.u(12.0f), -1183762);
        this.hits.add(Math.round(px), Math.round(y), Math.round(sw), Math.round(ph), new Runnable(){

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
        return y + ph + this.look.u(14.0f);
    }

    private void ownPill(HudCanvas canvas, float x, float y, float w, float h, boolean on, float lit) {
        if (this.look.modern) {
            Gfx.roundRect(canvas, x, y, w, h, h / 2.0f, on ? MenuLook.ACCENT : MenuLook.mix(-14474201, -13947856, lit));
        } else if (on) {
            Px.bevel(canvas, x, y, w, h, this.look.u(3.0f), MenuLook.ACCENT, MenuLook.ACCENT_HI, this.look.u(2.0f), MenuLook.ACCENT_LO, this.look.u(3.0f));
        } else {
            Px.bevel(canvas, x, y, w, h, this.look.u(3.0f), MenuLook.mix(-14013392, -13355461, lit), 0x1FFFFFFF, this.look.u(2.0f), 0x66000000, this.look.u(3.0f));
        }
    }

    private void speedCard(HudCanvas canvas, float x, float y, float w, float h, boolean on, float lit) {
        if (this.look.modern) {
            if (on) {
                Gfx.roundRect(canvas, x, y, w, h, this.look.u(14.0f), MenuLook.ACCENT);
            } else {
                Gfx.roundRect(canvas, x, y, w, h, this.look.u(14.0f), MenuLook.mix(-15066339, -14671580, lit));
                Gfx.outline(canvas, x, y, w, h, this.look.u(14.0f), Math.max(this.look.u(1.0f), 1.0f / (float)Math.max(1, canvas.guiScale())), MenuLook.mix(0xFFFFFFF, 0x24FFFFFF, lit));
            }
            return;
        }
        int fill = on ? -14721465 : MenuLook.mix(-14474201, -14013650, lit);
        Px.framed(canvas, x, y, w, h, this.look.u(5.0f), on ? -15091318 : MenuLook.mix(-13947599, -11907756, lit), this.look.u(2.0f), this.look.u(4.0f), fill, 0xFFFFFFF, this.look.u(2.0f), 0x59000000, this.look.u(4.0f));
    }

    static List<Object> layout(List<HudModule> modules) {
        ArrayList<Object> out = new ArrayList<Object>();
        LinkedHashMap<HudCategory, ArrayList<HudModule>> byCategory = new LinkedHashMap<HudCategory, ArrayList<HudModule>>();
        for (HudModule hudModule : modules) {
            ArrayList<HudModule> list = (ArrayList<HudModule>)byCategory.get((Object)hudModule.category());
            if (list == null) {
                list = new ArrayList<HudModule>();
                byCategory.put(hudModule.category(), list);
            }
            list.add(hudModule);
        }
        for (Map.Entry entry : byCategory.entrySet()) {
            out.add(entry.getKey());
            out.addAll((Collection)entry.getValue());
        }
        return out;
    }

    private int layoutHeight(List<Object> layout) {
        int row = this.look.ui(64.0f) + this.look.ui(8.0f);
        int y = this.look.ui(4.0f);
        int column = 0;
        for (Object item : layout) {
            if (item instanceof HudCategory || item instanceof String) {
                if (column > 0) {
                    y += row;
                    column = 0;
                }
                y += (y > this.look.ui(4.0f) ? this.look.ui(14.0f) : 0) + this.look.ui(27.0f);
                continue;
            }
            if (++column != 3) continue;
            y += row;
            column = 0;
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
        int gap = Math.max(1, this.look.ui(8.0f));
        int tileW = (width - gap * 2) / 3;
        int spare = width - gap * 2 - tileW * 3;
        int[] columnX = new int[3];
        for (int c = 1; c < 3; ++c) {
            columnX[c] = columnX[c - 1] + tileW + gap + (c <= spare ? 1 : 0);
        }
        int tileH = this.look.ui(64.0f);
        canvas.clip(x - 2, top, x + width + 2, bottom);
        int y = top + this.look.ui(4.0f) - offset;
        int column = 0;
        boolean first = true;
        for (Object item : layout) {
            if (item instanceof HudCategory || item instanceof String) {
                if (column > 0) {
                    y += tileH + gap;
                    column = 0;
                }
                if (!first) {
                    y += this.look.ui(14.0f);
                }
                first = false;
                this.look.caption(canvas, item instanceof String ? MenuSections.title((String)item) : ((HudCategory)((Object)item)).title(), x, y);
                y += this.look.ui(27.0f);
                continue;
            }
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
            if (++column != 3) continue;
            y += tileH + gap;
            column = 0;
        }
        canvas.unclip();
    }

    void scrollbarAt(HudCanvas canvas, Theme theme, int x, int top, int height, int content, int offset) {
        if (content <= height) {
            return;
        }
        int thumb = Math.max(this.look.ui(40.0f), height * height / content);
        int at = top + (height - thumb) * Math.max(0, Math.min(offset, content - height)) / Math.max(1, content - height);
        this.drawScrollbar(canvas, x, top, height, at, thumb);
    }

    void scrollbarAt(HudCanvas canvas, Theme theme, int x, int top, int height, int content, ScrollPane pane) {
        int at;
        if (content <= height) {
            return;
        }
        int thumb = Math.max(this.look.ui(40.0f), height * height / content);
        int range = content - height;
        int n = at = pane.held() ? pane.thumbTop() : top + (height - thumb) * Math.max(0, Math.min(pane.offset(), range)) / Math.max(1, range);
        if (!this.ghosting) {
            pane.bar(x - this.look.ui(4.0f), x + this.look.ui(10.0f), top, height, at, thumb, range);
        }
        this.drawScrollbar(canvas, x, top, height, at, thumb);
    }

    private void drawScrollbar(HudCanvas canvas, int x, int top, int height, int at, int thumb) {
        boolean awake;
        boolean bl = awake = !this.ghosting && this.wheelAt != 0L && this.frameNow - this.wheelAt < 700L;
        float shown = this.ghosting ? 0.6f : this.motion.to("sb:" + x, awake ? 1.0f : 0.6f, this.frameNow, 300L);
        Gfx.pushAlpha(shown);
        this.look.scrollbar(canvas, x, top, height, at, thumb);
        Gfx.popAlpha();
    }

    void scrollbar(HudCanvas canvas, Theme theme, int x, int top, int height, int content) {
        this.scrollbarAt(canvas, theme, x, top, height, content, this.scroll);
    }

    void empty(HudCanvas canvas, Theme theme, int x, int top, int width, int bottom, String title, String hint) {
        float titleSize = this.look.u(15.0f);
        float hintSize = this.look.u(12.0f);
        boolean hinted = hint != null && !hint.isEmpty();
        float cy = (float)(top + bottom) / 2.0f - (hinted ? this.look.u(20.0f) : this.look.u(10.0f));
        String shownTitle = HudMenu.fitBold(canvas, title, (float)width - this.look.u(32.0f), titleSize);
        float tw = Type.width(canvas, shownTitle, Type.Face.BOLD, titleSize);
        Type.draw(canvas, shownTitle, (float)x + ((float)width - tw) / 2.0f, cy, Type.Face.BOLD, titleSize, -1183762);
        if (hinted) {
            List<String> lines = HudMenu.wrapFace(canvas, hint, Math.min((float)width - this.look.u(32.0f), this.look.u(520.0f)), hintSize, Type.Face.REGULAR);
            float ly = cy + this.look.u(26.0f);
            for (int i = 0; i < Math.min(3, lines.size()); ++i) {
                float lw = Type.width(canvas, lines.get(i), Type.Face.REGULAR, hintSize);
                Type.draw(canvas, lines.get(i), (float)x + ((float)width - lw) / 2.0f, ly, Type.Face.REGULAR, hintSize, -2131890194);
                ly += this.look.u(17.0f);
            }
        }
    }

    List<HudModule> filtered() {
        return this.filtered(this.group, this.search);
    }

    List<HudModule> filtered(HudGroup group, String search) {
        ArrayList<HudModule> out = new ArrayList<HudModule>();
        String query = search.trim().toLowerCase(Locale.ROOT);
        for (HudModule module : this.hud.registry().modules()) {
            if (!this.hud.listed(module) || query.isEmpty() && HudGroup.of(module) != group || !query.isEmpty() && !module.name().toLowerCase(Locale.ROOT).contains(query) && !module.description().toLowerCase(Locale.ROOT).contains(query) && !ModuleText.name(module).toLowerCase(Locale.ROOT).contains(query) && !ModuleText.description(module).toLowerCase(Locale.ROOT).contains(query) && !module.id().contains(query)) continue;
            out.add(module);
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

    private void optionCard(HudCanvas canvas, final SpeedOptions.Item item, int x, int y, int width, int height, int top, int bottom, int mouseX, int mouseY, long now) {
        boolean inside = mouseY >= top && mouseY < bottom;
        boolean hover = inside && Hits.over(mouseX, mouseY, x, y, width, height);
        float lit = this.ghosting ? 0.0f : this.hover("ho:" + item.key(), hover, now);
        boolean on = item.on(this.hud);
        float slide = this.motion.to("to:" + item.key(), on ? 1.0f : 0.0f, now);
        this.look.tile(canvas, x, y, width, height, slide > 0.5f, lit);
        float box = this.look.u(52.0f);
        float icon = this.look.u(34.0f) + this.look.u(3.0f) * lit;
        PxArt.styled(canvas, item.icon, (float)x + this.look.u(10.0f) + (box - icon) / 2.0f, (float)y + ((float)height - icon) / 2.0f, icon);
        float toggleX = (float)(x + width) - this.look.u(14.0f) - this.look.u(42.0f);
        this.look.toggle(canvas, toggleX, (float)y + ((float)height - this.look.u(22.0f)) / 2.0f, slide);
        float nameX = (float)x + this.look.u(10.0f) + box + this.look.u(12.0f);
        float size = this.look.u(14.0f);
        String name = HudMenu.fitBold(canvas, item.label(), toggleX - this.look.u(12.0f) - nameX, size);
        Type.draw(canvas, name, nameX, (float)y + ((float)height - size * 1.2f) / 2.0f, Type.Face.BOLD, size, slide > 0.5f ? this.look.tileText(true) : -1183762);
        if (!inside) {
            return;
        }
        this.hits.add(x, Math.max(y, top), width, Math.min(y + height, bottom) - Math.max(y, top), new Runnable(){

            @Override
            public void run() {
                SpeedOptions.flip(HudMenu.this.hud, item);
                UiSounds.toggle(item.on(HudMenu.this.hud));
            }
        });
    }

    private void card(HudCanvas canvas, Theme theme, final HudModule module, int x, int y, int width, int height, int top, int bottom, int mouseX, int mouseY, long now) {
        boolean on;
        final ModuleState state = this.hud.state(module.id());
        boolean available = this.hud.available(module);
        boolean blocked = this.hud.blockedByServer(module);
        final boolean locked = this.hud.locked(module);
        boolean inside = mouseY >= top && mouseY < bottom;
        boolean hover = inside && Hits.over(mouseX, mouseY, x, y, width, height);
        boolean bl = on = state.enabled() && available && !blocked && !locked;
        if (hover) {
            this.hoverModule = module;
        }
        float lit = this.ghosting ? 0.0f : this.hover("h:" + module.id(), hover, now);
        float slide = this.motion.to("t:" + module.id(), on ? 1.0f : 0.0f, now);
        this.look.tile(canvas, x, y, width, height, slide > 0.5f, lit);
        if (!this.ghosting) {
            this.spot("mod:" + module.id(), x, y, width, height);
        }
        float box = this.look.u(52.0f);
        PxArt.module(canvas, module.id(), (float)x + this.look.u(10.0f) + (box - this.look.u(40.0f)) / 2.0f, (float)y + ((float)height - this.look.u(40.0f)) / 2.0f, this.look.u(40.0f));
        float toggleX = (float)(x + width) - this.look.u(14.0f) - this.look.u(42.0f);
        float toggleY = (float)y + ((float)height - this.look.u(22.0f)) / 2.0f;
        this.look.toggle(canvas, toggleX, toggleY, slide);
        float right = toggleX - this.look.u(12.0f);
        int cardMark = this.hits.size();
        if (lit > 0.02f && !module.allOptions().isEmpty()) {
            float gear = this.look.u(28.0f);
            float gx = right - gear;
            float gy = (float)y + ((float)height - gear) / 2.0f;
            Gfx.pushAlpha(lit);
            this.look.gear(canvas, gx, gy, gear, slide > 0.5f);
            Gfx.popAlpha();
            if (inside) {
                this.hits.add(Math.round(gx), y, Math.round(gear), height, new Runnable(){

                    @Override
                    public void run() {
                        HudMenu.this.selected = module.id();
                    }
                });
            }
            right = gx - this.look.u(8.0f);
        }
        float nameX = (float)x + this.look.u(10.0f) + box + this.look.u(12.0f);
        float size = this.look.u(14.0f);
        int nameColor = slide > 0.5f ? this.look.tileText(true) : (available && !blocked ? -1183762 : -2131890194);
        boolean opened = this.hud.opened(module);
        boolean timed = module.premium() && PlusMark.timed(opened);
        float markW = module.premium() && !timed ? PlusMark.width(this.look.u(14.0f)) + this.look.u(8.0f) : 0.0f;
        String name = HudMenu.fitBold(canvas, ModuleText.name(module), right - nameX - markW, size);
        String note = on ? this.tileNote(module) : null;
        float nameY = (float)y + ((float)height - size * 1.2f) / 2.0f - (note == null && !timed ? 0.0f : this.look.u(8.0f));
        float drawn = Type.draw(canvas, name, nameX, nameY, Type.Face.BOLD, size, nameColor);
        float lineY = nameY + size * 1.2f + this.look.u(2.0f);
        float noteX = nameX;
        if (timed) {
            float promoH = this.look.u(10.5f);
            PlusMark.drawFor(canvas, nameX, lineY, promoH, true);
            noteX += PlusMark.widthFor(canvas, promoH, true) + this.look.u(8.0f);
        }
        if (note != null && noteX < right) {
            float noteSize = this.look.u(10.5f);
            Type.draw(canvas, HudMenu.fitFace(canvas, note, right - noteX, noteSize, Type.Face.REGULAR), noteX, lineY, Type.Face.REGULAR, noteSize, this.look.modern ? -1275068417 : -855638017);
        }
        if (module.premium() && !timed) {
            PlusMark.drawFor(canvas, nameX + drawn + this.look.u(8.0f), (float)y + ((float)height - this.look.u(14.0f)) / 2.0f, this.look.u(14.0f), opened);
        }
        if (!inside) {
            return;
        }
        final String reason = !available ? Lang.tr("menu.module.unavailable") : (blocked ? Lang.tr("menu.module.blocked") : null);
        this.hits.addAt(cardMark, x, Math.max(y, top), width, Math.min(y + height, bottom) - Math.max(y, top), new Hits.Action(){

            @Override
            public void run(int button) {
                if (button == 1) {
                    HudMenu.this.selected = module.id();
                    return;
                }
                if (locked) {
                    HudMenu.this.plusOffer = module;
                    HudMenu.this.plusOfferAt = System.currentTimeMillis();
                    UiSounds.open();
                    return;
                }
                if (reason != null) {
                    HudMenu.this.say(reason, System.currentTimeMillis());
                    UiSounds.error();
                    return;
                }
                state.enabled(!state.enabled());
                UiSounds.toggle(state.enabled());
                HudMenu.this.hud.save();
                HudMenu.this.touched(module);
                MilliView.reactTile(state.enabled());
            }
        });
    }

    private void drawer(HudCanvas canvas, Theme theme, final HudModule module, float shown, int mouseX, int mouseY, long now) {
        float focusLit;
        boolean focusing;
        if (!module.id().equals(this.drawerFor)) {
            this.drawerFor = module.id();
            this.drawerScroll = 0;
        }
        final ModuleState state = this.hud.state(module.id());
        int colour = this.tab().colour;
        float w = this.look.u(400.0f);
        float h = this.look.u(594.0f);
        float x = (float)this.windowX + this.look.u(784.0f) + (1.0f - shown) * (w + this.look.u(40.0f));
        float y = (float)this.windowY + this.look.u(170.0f);
        this.spot("drawer", (float)this.windowX + this.look.u(784.0f), y, w, h);
        int edge = Math.round((float)(this.windowX + this.windowWidth) - this.look.u(3.0f));
        canvas.clip(this.windowX, this.windowY, edge, this.windowY + this.windowHeight);
        this.hits.add(this.windowX, this.windowY, this.windowWidth, this.windowHeight, new Runnable(){

            @Override
            public void run() {
                HudMenu.this.selected = null;
            }
        });
        List<String> desc = HudMenu.wrapFace(canvas, ModuleText.description(module), this.look.u(258.0f), this.look.u(13.0f), Type.Face.REGULAR);
        float headH = this.look.u(Math.max(96, 52 + desc.size() * 18));
        this.look.drawer(canvas, x, y, w, h, headH, colour);
        PxArt.module(canvas, module.id(), x + this.look.u(16.0f), y + this.look.u(16.0f), this.look.u(64.0f));
        float textX = x + this.look.u(94.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, ModuleText.name(module), this.look.u(258.0f), this.look.u(17.0f)), textX, y + this.look.u(16.0f), Type.Face.BOLD, this.look.u(17.0f), -1);
        for (int i = 0; i < desc.size(); ++i) {
            Type.draw(canvas, desc.get(i), textX, y + this.look.u(44.0f) + (float)i * this.look.u(18.0f), Type.Face.REGULAR, this.look.u(13.0f), -637534209);
        }
        float closeX = x + this.look.u(364.0f);
        float closeY = y + this.look.u(8.0f);
        float closeLit = this.hover("drawer:x", Hits.over(mouseX, mouseY, Math.round(closeX), Math.round(closeY), this.look.ui(28.0f), this.look.ui(28.0f)), now);
        PxArt.icon(canvas, "x", closeX + this.look.u(5.0f), closeY + this.look.u(5.0f), this.look.u(18.0f), true, MenuLook.mix(-855638017, -1, closeLit));
        this.hits.add(Math.round(closeX), Math.round(closeY), this.look.ui(28.0f), this.look.ui(28.0f), new Runnable(){

            @Override
            public void run() {
                HudMenu.this.selected = null;
            }
        });
        float rowY = y + headH;
        Gfx.rect(canvas, x + this.look.u(2.0f), rowY + this.look.u(61.0f), w - this.look.u(4.0f), this.look.u(1.0f), -14013650);
        final boolean usable = this.hud.available(module) && !this.hud.blockedByServer(module) && !this.hud.locked(module);
        boolean on = state.enabled() && usable;
        float bw = this.look.u(184.0f);
        float bh = this.look.u(38.0f);
        float bx = x + this.look.u(12.0f);
        float by = rowY + this.look.u(12.0f);
        this.drawerButton(canvas, bx, by, bw, bh, on ? Lang.tr("menu.drawer.turn_off") : Lang.tr("menu.drawer.turn_on"), on ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, "drawer:on", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                if (HudMenu.this.hud.locked(module)) {
                    HudMenu.this.plusOffer = module;
                    HudMenu.this.plusOfferAt = System.currentTimeMillis();
                    return;
                }
                if (!usable) {
                    UiSounds.error();
                    return;
                }
                state.enabled(!state.enabled());
                UiSounds.toggle(state.enabled());
                HudMenu.this.hud.save();
                HudMenu.this.touched(module);
            }
        });
        if (!this.hud.keySpace().isEmpty() && module.bindable()) {
            String conflict;
            boolean waiting = module.id().equals(this.capturing) && this.capturingOption == null;
            String keyName = this.hud.keyName(state.toggleKey());
            String keyLabel = waiting ? Lang.tr("menu.module.press_key") : (keyName == null ? Lang.tr("menu.module.no_key") : keyName);
            this.drawerButton(canvas, bx + bw + this.look.u(8.0f), by, bw, bh, keyLabel, waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "drawer:key", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.capturing = module.id();
                    HudMenu.this.capturingOption = null;
                }
            });
            String string = conflict = waiting ? null : this.keyConflict(module, state.toggleKey());
            if (conflict != null) {
                String taken = Type.fit(canvas, Lang.tr("menu.module.key_taken", conflict), Type.Face.REGULAR, this.look.u(10.0f), bw);
                Type.draw(canvas, taken, bx + bw + this.look.u(8.0f), by + bh + this.look.u(1.0f), Type.Face.REGULAR, this.look.u(10.0f), -1750963);
            }
        }
        float listTop = rowY + this.look.u(62.0f);
        float listBottom = y + h - this.look.u(62.0f);
        this.drawerTop = listTop;
        this.drawerBottom = listBottom;
        List<DrawerItem> items = this.drawerItems(module, state);
        this.entriesHelpWidth = w - this.look.u(15.0f) - this.look.u(28.0f);
        float content = 0.0f;
        for (DrawerItem item : items) {
            content += item.height(canvas);
        }
        this.drawerScrollMax = Math.max(0, Math.round(content - (listBottom - listTop)));
        this.drawerScroll = Math.max(0, Math.min(this.drawerScroll, this.drawerScrollMax));
        boolean bl = focusing = this.drawerFocus != null && module.id().equals(this.drawerFocusModule);
        if (focusing && !this.drawerFocusPlaced) {
            float at = 0.0f;
            for (DrawerItem item : items) {
                float ih = item.height(canvas);
                if (this.drawerFocus.equals(item.label)) {
                    this.drawerScroll = Math.max(0, Math.min(this.drawerScrollMax, Math.round(at - (listBottom - listTop - ih) / 2.0f)));
                    break;
                }
                at += ih;
            }
            this.drawerFocusPlaced = true;
        }
        float f = focusLit = focusing ? 1.0f - HudMenu.clamp01((float)(now - this.drawerFocusAt - 800L) / 400.0f) : 0.0f;
        if (focusing && focusLit <= 0.0f) {
            this.drawerFocus = null;
        }
        canvas.unclip();
        canvas.clip(Math.round(x + this.look.u(2.0f)), Math.round(listTop), Math.min(edge, Math.round(x + w - this.look.u(2.0f))), Math.round(listBottom));
        float cy = listTop - (float)this.drawerScroll;
        float rowW = w - this.look.u(15.0f);
        int itemHits = this.hits.size();
        for (DrawerItem item : items) {
            float ih = item.height(canvas);
            if (cy + ih >= listTop && cy <= listBottom) {
                boolean live;
                boolean bl2 = live = (float)mouseY >= listTop && (float)mouseY < listBottom;
                if (focusLit > 0.0f && item.label.equals(this.drawerFocus)) {
                    Gfx.rect(canvas, x + this.look.u(2.0f), cy, rowW - this.look.u(2.0f), ih, Math.round(56.0f * focusLit) << 24 | MenuLook.ACCENT & 0xFFFFFF);
                }
                item.draw(canvas, x, cy, rowW, live ? mouseX : -100000, live ? mouseY : -100000, now);
                Gfx.rect(canvas, x, cy + ih - this.look.u(1.0f), rowW, this.look.u(1.0f), 0x14FFFFFF);
            }
            cy += ih;
        }
        this.hits.clip(itemHits, Math.round(listTop), Math.round(listBottom));
        canvas.unclip();
        canvas.clip(this.windowX, this.windowY, edge, this.windowY + this.windowHeight);
        if (this.drawerScrollMax > 0) {
            float trackH = listBottom - listTop - this.look.u(8.0f);
            float thumbH = Math.max(this.look.u(24.0f), trackH * (listBottom - listTop) / content);
            float thumbY = listTop + this.look.u(4.0f) + (trackH - thumbH) * (float)this.drawerScroll / (float)this.drawerScrollMax;
            Gfx.rect(canvas, x + w - this.look.u(11.0f), listTop + this.look.u(4.0f), this.look.u(6.0f), trackH, 0x14FFFFFF);
            Gfx.rect(canvas, x + w - this.look.u(11.0f), thumbY, this.look.u(6.0f), thumbH, 0x59FFFFFF);
        }
        this.drawerButton(canvas, x + this.look.u(12.0f), y + h - this.look.u(50.0f), w - this.look.u(24.0f), bh, Lang.tr("menu.module.reset"), MenuLook.Kind.DARK, "drawer:reset", mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                boolean wasOn = state.enabled();
                state.reset();
                state.enabled(wasOn);
                HudMenu.this.hud.save();
            }
        });
        canvas.unclip();
    }

    boolean drawerOpen() {
        return this.page == Page.MODULES && this.selected != null;
    }

    boolean scrollDrawer(double amount) {
        if (!this.drawerOpen() || this.drawerScrollMax <= 0) {
            return false;
        }
        this.drawerScroll = Math.max(0, Math.min(this.drawerScrollMax, this.drawerScroll - (int)Math.round(amount * (double)this.drawerNotch())));
        return true;
    }

    private float drawerNotch() {
        return this.look.u(48.0f);
    }

    private void drawerButton(HudCanvas canvas, float x, float y, float width, float height, String label, MenuLook.Kind kind, String key, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(width), Math.round(height));
        float lit = this.hover(key, over, now);
        this.look.button(canvas, x, y, width, height, label, kind, lit, over && this.mouseDown, this.look.u(13.0f));
        this.hits.add(Math.round(x), Math.round(y), Math.round(width), Math.round(height), action);
    }

    static List<String> wrapFace(HudCanvas canvas, String text, float width, float size, Type.Face face) {
        ArrayList<String> lines = new ArrayList<String>();
        if (text == null || text.isEmpty()) {
            return lines;
        }
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String next;
            String string = next = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && Type.width(canvas, next, face, size) > width) {
                lines.add(line.toString());
                line = new StringBuilder(word);
                continue;
            }
            line = new StringBuilder(next);
        }
        if (line.length() > 0) {
            lines.add(line.toString());
        }
        return lines;
    }

    List<DrawerItem> drawerItems(final HudModule module, final ModuleState state) {
        File folder;
        boolean effectFigure;
        ArrayList<DrawerItem> items = new ArrayList<DrawerItem>();
        final MenuFigure figure = this.host.figure();
        boolean bl = effectFigure = figure != null && EffectCards.onFigure(module);
        if (figure != null && (FIGURE_MODULES.contains(module.id()) || effectFigure)) {
            items.add(new DrawerItem(Lang.tr("menu.drawer.preview")){

                @Override
                float height(HudCanvas canvas) {
                    return HudMenu.this.look.u(230.0f);
                }

                @Override
                void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
                    float left = x + HudMenu.this.look.u(12.0f);
                    float top = y + HudMenu.this.look.u(8.0f);
                    float w = width - HudMenu.this.look.u(24.0f);
                    float h = HudMenu.this.look.u(230.0f) - HudMenu.this.look.u(16.0f);
                    Gfx.roundRect(canvas, left, top, w, h, HudMenu.this.look.u(8.0f), 0x14FFFFFF);
                    Type.draw(canvas, this.label, left + HudMenu.this.look.u(10.0f), top + HudMenu.this.look.u(8.0f), Type.Face.REGULAR, HudMenu.this.look.u(12.0f), -1460801554);
                    float turned = (float)(now % 9000L) * 360.0f / 9000.0f;
                    if (effectFigure) {
                        EffectCards.around(HudMenu.this, canvas, module, state, false, left, top + HudMenu.this.look.u(12.0f), w, h - HudMenu.this.look.u(16.0f), turned, now);
                    }
                    figure.render(canvas, Math.round(left), Math.round(top + HudMenu.this.look.u(12.0f)), Math.round(w), Math.round(h - HudMenu.this.look.u(16.0f)), mouseX, mouseY, now);
                    if (effectFigure) {
                        EffectCards.around(HudMenu.this, canvas, module, state, true, left, top + HudMenu.this.look.u(12.0f), w, h - HudMenu.this.look.u(16.0f), turned, now);
                    }
                }
            });
        }
        if (!this.hud.keySpace().isEmpty() && module.bindable()) {
            List<String> modes = Arrays.asList(Lang.tr("menu.module.toggle"), Lang.tr("menu.module.hold"));
            items.add(new ChoiceItem(Lang.tr("menu.drawer.key_mode"), modes){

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
            if (!option.visible()) continue;
            if (option instanceof HudOption.Entries) {
                items.addAll(this.entryItems(module, state, (HudOption.Entries)option));
                continue;
            }
            DrawerItem item = this.drawerItem(module, state, option);
            if (item == null) continue;
            items.add(item);
        }
        if (module.positioned()) {
            float min = 0.5f;
            float max = 3.0f;
            items.add(new RangeItem(Lang.tr("menu.module.scale"), "sl:" + module.id() + ":scale"){

                @Override
                float fraction() {
                    return (state.scale() - 0.5f) / 2.5f;
                }

                @Override
                String text() {
                    return Math.round(state.scale() * 100.0f) + "%";
                }

                @Override
                void set(float f) {
                    state.scale(0.5f + 2.5f * f);
                }
            });
            items.add(new ActionItem(Lang.tr("menu.module.position"), Lang.tr("menu.module.restore")){

                @Override
                void run() {
                    state.resetPlacement();
                    HudMenu.this.hud.save();
                }
            });
        }
        if ((folder = module.folder()) != null) {
            items.add(new FolderItem(folder));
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
            return;
        }
        state.set(choice.id, choice.values.get(index));
        this.hud.save();
        this.touched(state.module());
    }

    DrawerItem drawerItem(final HudModule module, final ModuleState state, final HudOption option) {
        String label = ModuleText.option(module, option);
        if (option instanceof HudOption.Toggle) {
            return new DrawerItem(label){

                @Override
                float height(HudCanvas canvas) {
                    return HudMenu.this.look.u(48.0f);
                }

                @Override
                void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
                    this.label(canvas, x, y + HudMenu.this.look.u(15.0f));
                    float tx = x + width - HudMenu.this.look.u(14.0f) - HudMenu.this.look.u(42.0f);
                    boolean on = state.bool(option.id);
                    HudMenu.this.look.toggle(canvas, tx, y + HudMenu.this.look.u(12.0f), HudMenu.this.motion.to("o:" + module.id() + ":" + option.id, on ? 1.0f : 0.0f, now));
                    HudMenu.this.hits.add(Math.round(x), Math.round(y), Math.round(width), HudMenu.this.look.ui(48.0f), new Runnable(){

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
        }
        if (option instanceof HudOption.Range) {
            final HudOption.Range range = (HudOption.Range)option;
            return new RangeItem(label, "sl:" + module.id() + ":" + option.id){

                @Override
                float fraction() {
                    int current = state.integer(option.id);
                    return range.max == range.min ? 0.0f : (float)(current - range.min) / (float)(range.max - range.min);
                }

                @Override
                String text() {
                    int current = state.integer(option.id);
                    return current + (range.unit.isEmpty() ? "" : " " + ModuleText.unit(module, range).trim());
                }

                @Override
                void set(float f) {
                    int raw = range.min + Math.round((float)(range.max - range.min) * f);
                    int snapped = range.min + Math.round((float)(raw - range.min) / (float)range.step) * range.step;
                    state.set(option.id, Math.max(range.min, Math.min(range.max, snapped)));
                    HudMenu.this.touched(state.module());
                }
            };
        }
        if (option instanceof HudOption.Choice) {
            final HudOption.Choice choice = (HudOption.Choice)option;
            if (FxStage.fits(choice, module.id())) {
                return new EffectCards(this, label, module, state, choice, HudMenu.choiceLabels(module, choice));
            }
            return new ChoiceItem(label, HudMenu.choiceLabels(module, choice)){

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
            };
        }
        if (option instanceof HudOption.Key) {
            return new DrawerItem(label){

                @Override
                float height(HudCanvas canvas) {
                    return HudMenu.this.look.u(52.0f);
                }

                @Override
                void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
                    boolean waiting;
                    this.label(canvas, x, y + HudMenu.this.look.u(17.0f));
                    String name = HudMenu.this.hud.keyName(state.text(option.id));
                    boolean bl = waiting = module.id().equals(HudMenu.this.capturing) && option.id.equals(HudMenu.this.capturingOption);
                    String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
                    float kw = Type.width(canvas, key, Type.Face.BOLD, HudMenu.this.look.u(13.0f)) + HudMenu.this.look.u(28.0f);
                    HudMenu.this.drawerButton(canvas, x + width - HudMenu.this.look.u(14.0f) - kw, y + HudMenu.this.look.u(9.0f), kw, HudMenu.this.look.u(34.0f), key, waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "kc:" + option.id, mouseX, mouseY, now, new Runnable(){

                        @Override
                        public void run() {
                            HudMenu.this.capturing = module.id();
                            HudMenu.this.capturingOption = option.id;
                        }
                    });
                }
            };
        }
        if ("crosshair".equals(module.id()) && "pixels".equals(option.id)) {
            return new CrosshairGrid(label, state);
        }
        if (option instanceof HudOption.Text) {
            final HudOption.Text text = (HudOption.Text)option;
            return new DrawerItem(label){

                @Override
                float height(HudCanvas canvas) {
                    return HudMenu.this.look.u(84.0f);
                }

                @Override
                void draw(final HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
                    this.label(canvas, x, y + HudMenu.this.look.u(12.0f));
                    float fx = x + HudMenu.this.look.u(14.0f);
                    float fy = y + HudMenu.this.look.u(38.0f);
                    float fw = width - HudMenu.this.look.u(28.0f);
                    float fh = HudMenu.this.look.u(34.0f);
                    boolean focused = HudMenu.this.optionText.on(module.id(), option.id);
                    float room = fw - HudMenu.this.look.u(32.0f);
                    String stored = state.text(option.id);
                    String shown = focused ? OptionText.tail(stored, room, new OptionText.Measure(){

                        @Override
                        public float width(String part) {
                            return Type.width(canvas, part, Type.Face.REGULAR, HudMenu.this.look.u(14.0f));
                        }
                    }) : Type.fit(canvas, stored, Type.Face.REGULAR, HudMenu.this.look.u(14.0f), room);
                    HudMenu.this.look.field(canvas, fx, fy, fw, fh, shown, Lang.tr("menu.module.text_empty"), focused, now);
                    if (focused && HudMenu.this.optionText.allSelected() && !shown.isEmpty()) {
                        HudMenu.this.selection(canvas, fx + HudMenu.this.look.u(14.0f), fy + (fh - HudMenu.this.look.u(14.0f) * 1.2f) / 2.0f, Type.width(canvas, shown, Type.Face.REGULAR, HudMenu.this.look.u(14.0f)), HudMenu.this.look.u(14.0f) * 1.2f);
                    }
                    HudMenu.this.hits.add(Math.round(fx), Math.round(fy), Math.round(fw), Math.round(fh), new Runnable(){

                        @Override
                        public void run() {
                            HudMenu.this.optionText.begin(state, text);
                        }
                    });
                }
            };
        }
        if (option instanceof HudOption.Color) {
            final HudOption.Color color = (HudOption.Color)option;
            return new DrawerItem(label){

                @Override
                float height(HudCanvas canvas) {
                    return HudMenu.this.look.u(83.0f);
                }

                @Override
                void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
                    boolean custom;
                    this.label(canvas, x, y + HudMenu.this.look.u(12.0f));
                    int current = state.integer(option.id);
                    this.value(canvas, String.format(Locale.ROOT, "#%06X", current & 0xFFFFFF), x, y + HudMenu.this.look.u(12.0f), width);
                    float size = HudMenu.this.look.u(30.0f);
                    float step = size + HudMenu.this.look.u(6.0f);
                    float sx = x + HudMenu.this.look.u(14.0f);
                    float sy = y + HudMenu.this.look.u(39.0f);
                    int room = Math.max(1, (int)((width - HudMenu.this.look.u(28.0f)) / step) - 1);
                    List<Integer> presets = color.presets;
                    for (int i = 0; i < Math.min(room, presets.size()); ++i) {
                        int value;
                        HudMenu.this.swatch(canvas, sx, sy, size, value, (value = presets.get(i).intValue()) == current);
                        HudMenu.this.hits.add(Math.round(sx), Math.round(sy), Math.round(size), Math.round(size), new Runnable(){

                            @Override
                            public void run() {
                                state.set(option.id, value);
                                HudMenu.this.hud.save();
                                HudMenu.this.touched(state.module());
                            }
                        });
                        sx += step;
                    }
                    boolean bl = custom = !presets.contains(current);
                    if (custom) {
                        HudMenu.this.swatch(canvas, sx, sy, size, current, true);
                    } else {
                        HudMenu.this.addSwatch(canvas, sx, sy, size);
                    }
                    final float px = sx;
                    final float py = sy;
                    HudMenu.this.hits.add(Math.round(sx), Math.round(sy), Math.round(size), Math.round(size), new Runnable(){

                        @Override
                        public void run() {
                            HudMenu.this.popup(new ColorPicker(state, option.id, Math.round(px + HudMenu.this.look.u(30.0f)), Math.round(py + HudMenu.this.look.u(30.0f))));
                        }
                    });
                }
            };
        }
        return null;
    }

    private void addSwatch(HudCanvas canvas, float x, float y, float size) {
        this.swatch(canvas, x, y, size, -14013650, false);
        float pixel = 1.0f / (float)Math.max(1, canvas.guiScale());
        float thick = Math.max(2.0f * pixel, (float)Math.round(this.look.u(3.0f) / pixel) * pixel);
        float arm = (float)Math.round(this.look.u(14.0f) / pixel) * pixel;
        if (Math.round((arm - thick) / pixel) % 2 != 0) {
            arm += pixel;
        }
        float cx = (float)Math.round((x + (size - arm) / 2.0f) / pixel) * pixel;
        float cy = (float)Math.round((y + (size - arm) / 2.0f) / pixel) * pixel;
        float mid = (arm - thick) / 2.0f;
        Gfx.rect(canvas, cx, cy + mid, arm, thick, -1460801554);
        Gfx.rect(canvas, cx + mid, cy, thick, mid, -1460801554);
        Gfx.rect(canvas, cx + mid, cy + mid + thick, thick, mid, -1460801554);
    }

    private void swatch(HudCanvas canvas, float x, float y, float size, int argb, boolean selected) {
        if (this.look.modern) {
            if (selected) {
                Gfx.roundRect(canvas, x - this.look.u(3.0f), y - this.look.u(3.0f), size + this.look.u(6.0f), size + this.look.u(6.0f), this.look.u(10.0f), -1);
                Gfx.roundRect(canvas, x - this.look.u(1.0f), y - this.look.u(1.0f), size + this.look.u(2.0f), size + this.look.u(2.0f), this.look.u(8.0f), -15263718);
            }
            Gfx.roundRect(canvas, x, y, size, size, this.look.u(8.0f), 0xFF000000 | argb);
            Gfx.outline(canvas, x, y, size, size, this.look.u(8.0f), 1.0f / (float)Math.max(1, canvas.guiScale()), 0x26FFFFFF);
            return;
        }
        if (selected) {
            Gfx.notch(canvas, x - this.look.u(3.0f), y - this.look.u(3.0f), size + this.look.u(6.0f), size + this.look.u(6.0f), this.look.u(4.0f), -1);
            Gfx.notch(canvas, x - this.look.u(1.0f), y - this.look.u(1.0f), size + this.look.u(2.0f), size + this.look.u(2.0f), this.look.u(3.0f), -14013391);
        }
        Gfx.notch(canvas, x, y, size, size, this.look.u(3.0f), 0xFF000000 | argb);
        Gfx.notchRing(canvas, x, y, size, size, this.look.u(3.0f), 1.0f / (float)Math.max(1, canvas.guiScale()), 0x26FFFFFF);
    }

    List<DrawerItem> entryItems(HudModule module, ModuleState state, HudOption.Entries option) {
        ArrayList<DrawerItem> items = new ArrayList<DrawerItem>();
        items.add(new EntriesHead(module, state, option));
        int rows = state.entries(option.id).size();
        for (int row = 0; row < rows; ++row) {
            items.add(new EntryItem(module, state, option, row));
        }
        if (!HudMenu.helpLines(option).isEmpty()) {
            items.add(new EntriesHelp(option));
        }
        return items;
    }

    private static String fieldLabel(HudModule module, HudOption.Entries option, HudOption.Field field) {
        return Lang.or(ModuleText.optionKey(module.id(), option.id) + "." + field.id, field.label);
    }

    private static List<String> helpLines(HudOption.Entries option) {
        String key;
        String line;
        ArrayList<String> lines = new ArrayList<String>();
        if (option.help == null) {
            return lines;
        }
        for (int i = 1; i <= 40 && !(line = Lang.tr(key = option.help + "." + i)).equals(key); ++i) {
            lines.add(line);
        }
        return lines;
    }

    private boolean capturingEntry(String moduleId, String optionId, int row, int field) {
        return moduleId.equals(this.capturing) && optionId.equals(this.capturingOption) && this.capturingEntry == row && this.capturingField == field;
    }

    private void selection(HudCanvas canvas, float x, float y, float width, float height) {
        Gfx.rect(canvas, x, y, width, height, 0x59000000 | MenuLook.ACCENT & 0xFFFFFF);
    }

    private float entryLineHeight() {
        return this.look.u(14.0f) * 1.35f;
    }

    private int entryLines(String text) {
        int lines = 1;
        for (int i = 0; i < text.length(); ++i) {
            if (text.charAt(i) != '\n') continue;
            ++lines;
        }
        return lines;
    }

    private float multilineHeight(String text) {
        int shown = Math.max(3, Math.min(24, this.entryLines(text)));
        return this.look.u(16.0f) + (float)shown * this.entryLineHeight();
    }

    private void multilineField(final HudCanvas canvas, float x, float y, float width, float height, String text, String placeholder, boolean focused, long now) {
        this.look.fieldBox(canvas, x, y, width, height, focused);
        float size = this.look.u(14.0f);
        float lineHeight = this.entryLineHeight();
        float tx = x + this.look.u(14.0f);
        float room = width - this.look.u(28.0f);
        if (text.isEmpty()) {
            Type.draw(canvas, placeholder, tx, y + this.look.u(8.0f), Type.Face.REGULAR, size, -2131890194);
            if (focused && now / 500L % 2L == 0L) {
                Gfx.rect(canvas, tx + this.look.u(1.0f), y + this.look.u(8.0f), this.look.u(2.0f), size * 1.2f, -1183762);
            }
            return;
        }
        String[] lines = text.split("\n", -1);
        int visible = Math.max(1, Math.round((height - this.look.u(16.0f)) / lineHeight));
        int caret = focused ? Math.max(0, Math.min(text.length(), this.optionText.caret())) : 0;
        int caretLine = 0;
        int caretColumn = caret;
        int start = 0;
        for (int i = 0; i < lines.length; ++i) {
            if (caret <= start + lines[i].length()) {
                caretLine = i;
                caretColumn = caret - start;
                break;
            }
            start += lines[i].length() + 1;
        }
        int first = focused ? Math.max(0, caretLine - visible + 1) : 0;
        boolean selected = focused && this.optionText.allSelected();
        OptionText.Measure measure = new OptionText.Measure(){

            @Override
            public float width(String part) {
                return Type.width(canvas, part, Type.Face.REGULAR, HudMenu.this.look.u(14.0f));
            }
        };
        float caretX = tx;
        float caretY = y + this.look.u(8.0f);
        for (int i = first; i < lines.length && i < first + visible; ++i) {
            String shown;
            boolean atCaret = focused && i == caretLine;
            float beforeCaret = 0.0f;
            if (atCaret) {
                String before = OptionText.tail(lines[i].substring(0, caretColumn), room, measure);
                beforeCaret = measure.width(before);
                String after = lines[i].substring(caretColumn);
                shown = after.isEmpty() ? before : before + Type.fit(canvas, after, Type.Face.REGULAR, size, Math.max(0.0f, room - beforeCaret));
            } else {
                shown = Type.fit(canvas, lines[i], Type.Face.REGULAR, size, room);
            }
            float ly = y + this.look.u(8.0f) + (float)(i - first) * lineHeight;
            if (selected && !shown.isEmpty()) {
                this.selection(canvas, tx, ly, measure.width(shown), size * 1.2f);
            }
            if (!shown.isEmpty()) {
                Type.draw(canvas, shown, tx, ly, Type.Face.REGULAR, size, -1183762);
            }
            if (!atCaret) continue;
            caretX = tx + beforeCaret;
            caretY = ly;
        }
        if (focused && now / 500L % 2L == 0L) {
            Gfx.rect(canvas, caretX + this.look.u(1.0f), caretY, this.look.u(2.0f), size * 1.2f, -1183762);
        }
    }

    void track(HudCanvas canvas, float tx, float ty, float tw, float fraction, final Slider slider, boolean live, long now) {
        float shownF;
        boolean held = this.dragging != null && slider.key != null && slider.key.equals(this.dragging.key);
        float f = Math.max(0.0f, Math.min(1.0f, fraction));
        if (slider.key == null || held) {
            float f2 = shownF = held ? this.dragging.shown(f) : f;
            if (slider.key != null) {
                this.motion.snap(slider.key, shownF, now);
            }
        } else {
            shownF = this.motion.to(slider.key, f, now, 120L);
        }
        float knob = this.look.u(20.0f);
        float kx = tx + tw * shownF - knob / 2.0f;
        float ky = ty + this.look.u(3.0f) - knob / 2.0f;
        if (this.look.modern) {
            Gfx.roundRect(canvas, tx, ty, tw, this.look.u(6.0f), this.look.u(3.0f), 0x24FFFFFF);
            Gfx.roundRect(canvas, tx, ty, tw * shownF, this.look.u(6.0f), this.look.u(3.0f), MenuLook.ACCENT);
            Gfx.circle(canvas, kx + knob / 2.0f, ky + knob / 2.0f, knob / 2.0f, MenuLook.ACCENT);
            Gfx.circle(canvas, kx + knob / 2.0f, ky + knob / 2.0f, knob / 2.0f - this.look.u(3.0f), -1);
        } else {
            Gfx.rect(canvas, tx, ty, tw, this.look.u(6.0f), -12960961);
            Gfx.rect(canvas, tx, ty, tw * shownF, this.look.u(6.0f), MenuLook.ACCENT);
            Gfx.rect(canvas, kx, ky, knob, knob, MenuLook.ACCENT);
            Gfx.rect(canvas, kx + this.look.u(3.0f), ky + this.look.u(3.0f), knob - this.look.u(6.0f), knob - this.look.u(6.0f), -1);
        }
        slider.x = Math.round(tx);
        slider.width = Math.round(tw);
        this.hit(live, Math.round(tx - knob / 2.0f), Math.round(ty - this.look.u(12.0f)), Math.round(tw + knob), this.look.ui(30.0f), new Hits.Action(){

            @Override
            public void run(int button) {
                HudMenu.this.dragging = slider;
                slider.at(HudMenu.this.lastMouseX);
            }
        });
    }

    private void plusModal(HudCanvas canvas, long now, int mouseX, int mouseY) {
        HudModule module = this.plusOffer;
        if (module == null) {
            return;
        }
        float shown = Curves.easeOut(HudMenu.clamp01((float)(now - this.plusOfferAt) / 180.0f));
        Gfx.pushAlpha(shown);
        Gfx.rect(canvas, this.windowX, this.windowY, this.windowWidth, this.windowHeight, -1207959552);
        this.hits.add(this.windowX, this.windowY, this.windowWidth, this.windowHeight, new Runnable(){

            @Override
            public void run() {
                HudMenu.this.plusOffer = null;
            }
        });
        String title = Lang.tr("menu.plus.title", ModuleText.name(module));
        float titleSize = this.look.u(24.0f);
        float titleW = Type.width(canvas, title, Type.Face.BOLD, titleSize);
        float icon = this.look.u(30.0f);
        float titleX = (float)this.windowX + ((float)this.windowWidth - titleW - icon - this.look.u(10.0f)) / 2.0f;
        float titleY = (float)this.windowY + this.look.u(136.0f);
        PxArt.module(canvas, module.id(), titleX, titleY - this.look.u(2.0f), icon);
        Type.draw(canvas, title, titleX + icon + this.look.u(10.0f), titleY, Type.Face.BOLD, titleSize, -1);
        float closeX = (float)this.windowX + this.look.u(1031.0f);
        float closeY = (float)this.windowY + this.look.u(126.0f);
        float closeLit = this.hover("plus:x", Hits.over(mouseX, mouseY, Math.round(closeX), Math.round(closeY), this.look.ui(28.0f), this.look.ui(28.0f)), now);
        Px.bevel(canvas, closeX, closeY, this.look.u(28.0f), this.look.u(28.0f), this.look.u(4.0f), MenuLook.mix(-14013650, -13355718, closeLit), 0x1AFFFFFF, this.look.u(2.0f), 0x66000000, this.look.u(3.0f));
        PxArt.icon(canvas, "x", closeX + this.look.u(7.0f), closeY + this.look.u(7.0f), this.look.u(14.0f), true, -1);
        this.hits.add(Math.round(closeX), Math.round(closeY), this.look.ui(28.0f), this.look.ui(28.0f), new Runnable(){

            @Override
            public void run() {
                HudMenu.this.plusOffer = null;
            }
        });
        float cardY = (float)this.windowY + this.look.u(192.0f);
        float cardW = this.look.u(438.0f);
        float cardH = this.look.u(433.0f);
        this.plusCard(canvas, (float)this.windowX + this.look.u(152.0f), cardY, cardW, cardH, false, mouseX, mouseY, now);
        this.plusCard(canvas, (float)this.windowX + this.look.u(610.0f), cardY, cardW, cardH, true, mouseX, mouseY, now);
        String foot = Lang.tr("menu.plus.footer");
        float footW = Type.width(canvas, foot, Type.Face.REGULAR, this.look.u(12.0f));
        Type.draw(canvas, foot, (float)this.windowX + ((float)this.windowWidth - footW) / 2.0f, cardY + cardH + this.look.u(12.0f), Type.Face.REGULAR, this.look.u(12.0f), -2131890194);
        Gfx.popAlpha();
    }

    private void plusCard(HudCanvas canvas, float x, float y, float w, float h, final boolean diamond, int mouseX, int mouseY, long now) {
        String[][] stringArrayArray;
        int edge = diamond ? -13664808 : -2055640;
        int fill = diamond ? -16051152 : -14805493;
        Px.framed(canvas, x, y, w, h, this.look.u(10.0f), edge, this.look.u(3.0f), this.look.u(8.0f), fill, 0xDFFFFFF, this.look.u(3.0f), 0x40000000, this.look.u(5.0f));
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
            }
        });
        if (diamond) {
            float img = this.look.u(190.0f);
            PxArt.picture(canvas, "diamond_case.png", x + w - img - this.look.u(28.0f), y + this.look.u(170.0f), img, img / PxArt.aspect("diamond_case.png"));
        } else {
            float imgH = this.look.u(355.0f);
            float imgW = imgH * PxArt.aspect("plus_hero.png");
            PxArt.picture(canvas, "plus_hero.png", x + w - imgW - this.look.u(3.0f), y + h - imgH - this.look.u(3.0f), imgW, imgH);
        }
        float left = x + this.look.u(20.0f);
        PlusMark.drawPlain(canvas, left, y + this.look.u(25.0f), this.look.u(28.0f), diamond);
        String price = diamond ? "539 \u20bd" : "299 \u20bd";
        float priceW = Type.draw(canvas, price, left, y + this.look.u(72.0f), Type.Face.BOLD, this.look.u(36.0f), -1);
        Type.draw(canvas, Lang.tr("menu.plus.period"), left + priceW + this.look.u(8.0f), y + this.look.u(92.0f), Type.Face.REGULAR, this.look.u(15.0f), -1460801554);
        int accent = diamond ? -11552513 : -672468;
        Type.draw(canvas, Lang.tr(diamond ? "menu.plus.diamond_tagline" : "menu.plus.tagline"), left, y + this.look.u(116.0f), Type.Face.BOLD, this.look.u(15.0f), accent);
        if (diamond) {
            String[][] stringArrayArray2 = new String[2][];
            stringArrayArray2[0] = new String[]{"badge", "menu.plus.perk_all"};
            stringArrayArray = stringArrayArray2;
            stringArrayArray2[1] = new String[]{"sparkle", "menu.plus.perk_instant"};
        } else {
            String[][] stringArrayArray3 = new String[6][];
            stringArrayArray3[0] = new String[]{"ruby", "menu.plus.perk_rubies"};
            stringArrayArray3[1] = new String[]{"sparkle", "menu.plus.perk_pass"};
            stringArrayArray3[2] = new String[]{"chest", "menu.plus.perk_chests"};
            stringArrayArray3[3] = new String[]{"shard", "menu.plus.perk_shards"};
            stringArrayArray3[4] = new String[]{"sparkle", "menu.plus.perk_visuals"};
            stringArrayArray = stringArrayArray3;
            stringArrayArray3[5] = new String[]{"badge", "menu.plus.perk_badge"};
        }
        String[][] perks = stringArrayArray;
        float py = y + this.look.u(152.0f);
        for (String[] perk : perks) {
            float iconSize = this.look.u(18.0f);
            if ("ruby".equals(perk[0]) || "shard".equals(perk[0])) {
                PxArt.picture(canvas, perk[0] + "-24.png", left, py, iconSize, iconSize);
            } else if ("badge".equals(perk[0])) {
                Gfx.notchRing(canvas, left, py, iconSize, iconSize, this.look.u(2.0f), this.look.u(2.0f), -672468);
                Gfx.rect(canvas, left + this.look.u(7.0f), py + this.look.u(7.0f), this.look.u(4.0f), this.look.u(4.0f), -672468);
            } else {
                PxArt.icon(canvas, "chest".equals(perk[0]) ? "chest" : "sparkle", left, py, iconSize, false, -1);
            }
            List<String> lines = HudMenu.wrapFace(canvas, Lang.tr(perk[1]), this.look.u(diamond ? 200.0f : 210.0f), this.look.u(13.0f), Type.Face.BOLD);
            for (int i = 0; i < lines.size(); ++i) {
                Type.draw(canvas, lines.get(i), left + iconSize + this.look.u(14.0f), py + this.look.u(1.0f) + (float)i * this.look.u(16.0f), Type.Face.BOLD, this.look.u(13.0f), -1);
            }
            py += this.look.u(17.0f) + (float)lines.size() * this.look.u(16.0f);
        }
        float bx = left;
        float by = y + h - this.look.u(67.0f);
        float bw = w - this.look.u(40.0f);
        float bh = this.look.u(42.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh));
        float lit = this.hover("plus:buy:" + diamond, over, now);
        int base = diamond ? -11552513 : -672468;
        Px.bevel(canvas, bx, by, bw, bh, this.look.u(4.0f), MenuLook.mix(base, Px.shade(base, 0.15f), lit), Px.shade(base, 0.35f), this.look.u(3.0f), Px.shade(base, -0.3f), this.look.u(4.0f));
        String label = Lang.tr(diamond ? "menu.plus.buy_diamond" : "menu.plus.buy");
        float lw = Type.width(canvas, label, Type.Face.BOLD, this.look.u(14.0f));
        Type.draw(canvas, label, bx + (bw - lw) / 2.0f, by + (bh - this.look.u(14.0f) * 1.2f) / 2.0f - this.look.u(1.0f), Type.Face.BOLD, this.look.u(14.0f), diamond ? -16378837 : -14017534);
        this.hits.add(Math.round(bx), Math.round(by), Math.round(bw), Math.round(bh), new Runnable(){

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
        return HudMenu.fitFace(canvas, text, width, size, Type.Face.BOLD);
    }

    static String fitFace(HudCanvas canvas, String text, float width, float size, Type.Face face) {
        if (text == null) {
            return "";
        }
        if (Type.width(canvas, text, face, size) <= width) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty()) {
            StringBuilder stringBuilder = new StringBuilder();
            if (!(Type.width(canvas, stringBuilder.append(cut).append("\u2026").toString(), face, size) > width)) break;
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }

    private String tileNote(HudModule module) {
        if ("frame_generation".equals(module.id())) {
            switch (FrameBoost.work()) {
                case WORKING: {
                    int real = FrameBoost.realPerSecond();
                    int shown = FrameBoost.shownPerSecond();
                    return real > 0 && shown > real ? Lang.tr("menu.fg.working", real, shown) : Lang.tr("menu.fg.starting");
                }
                case RESTING: {
                    int hz = FrameBoost.refreshHz();
                    return hz > 0 ? Lang.tr("menu.fg.resting", hz) : Lang.tr("menu.fg.resting_plain");
                }
                case FAILED: {
                    return Lang.tr("menu.fg.failed");
                }
            }
            return Lang.tr("menu.fg.in_game");
        }
        if ("upscaling".equals(module.id())) {
            if (FrameBoost.upscaleLive()) {
                return Lang.tr("menu.upscale.note", Math.round(FrameBoost.renderScale() * 100.0f));
            }
            return Lang.tr(FrameBoost.upscaleAuto() ? "menu.upscale.waiting" : "menu.fg.in_game");
        }
        return null;
    }

    static String fit(HudCanvas canvas, Theme theme, String text, float width, float size) {
        if (text == null) {
            return "";
        }
        if (theme.labelWidth(canvas, text, size, false) <= width) {
            return text;
        }
        String cut = text;
        while (!cut.isEmpty()) {
            StringBuilder stringBuilder = new StringBuilder();
            if (!(theme.labelWidth(canvas, stringBuilder.append(cut).append("\u2026").toString(), size, false) > width)) break;
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "\u2026";
    }

    private void moduleSettings(HudCanvas canvas, Theme theme, HudModule module, int x, int headerY, int width, int top, int bottom, int mouseX, int mouseY, long now) {
        final ModuleState state = this.hud.state(module.id());
        boolean backHover = Hits.over(mouseX, mouseY, x - 2, headerY, 20, 20);
        theme.icon(canvas, 57458, x - 2, headerY + 3, 14.0f, HudMenu.mix(theme.mutedColor(), theme.textColor(), this.hover("back", backHover, now)));
        this.hits.add(x - 2, headerY, 20, 20, new Runnable(){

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
            float slide = this.motion.to("t:" + module.id(), state.enabled() ? 1.0f : 0.0f, now);
            boolean hover = Hits.over(mouseX, mouseY, toggleX, toggleY, theme.toggleWidth(), theme.toggleHeight());
            this.pressIn(canvas, theme, toggleX, toggleY, theme.toggleWidth(), theme.toggleHeight(), now);
            theme.toggleAt(canvas, toggleX, toggleY, slide, hover);
            canvas.pop();
            this.hits.add(toggleX - 2, headerY, theme.toggleWidth() + 4, 20, new Runnable(){

                @Override
                public void run() {
                    state.enabled(!state.enabled());
                    UiSounds.toggle(state.enabled());
                    HudMenu.this.hud.save();
                }
            });
            right = toggleX - 8;
        }
        theme.label(canvas, HudMenu.fit(canvas, theme, ModuleText.name(module), right - x - 18, 11.0f), x + 16, (float)headerY + 3.3999996f, 11.0f, true, theme.textColor());
        theme.divider(canvas, x, headerY + 20 + 6, width);
        String note = this.hud.locked(module) ? Lang.tr("menu.module.plus") : (!this.hud.available(module) ? Lang.tr("menu.module.unavailable") : (this.hud.blockedByServer(module) ? Lang.tr("menu.module.blocked") : ModuleText.description(module)));
        List<Row> rows = this.rows(module, state);
        List<String> noteLines = HudMenu.wrap(canvas, theme, note, width, 7.5f);
        int content = noteLines.size() * 12 + 6 + rows.size() * 24;
        this.scrollMax = Math.max(0, content - (bottom - top));
        this.scroll = Math.max(0, Math.min(this.scroll, this.scrollMax));
        canvas.clip(x - 2, top - 1, x + width + 2, bottom);
        int y = top - this.scroll;
        for (String line : noteLines) {
            theme.label(canvas, line, x, y, 7.5f, false, theme.mutedColor());
            y += 12;
        }
        y += 6;
        for (Row row : rows) {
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

    List<Row> rows(final HudModule module, final ModuleState state) {
        ArrayList<Row> rows = new ArrayList<Row>();
        if (!this.hud.keySpace().isEmpty() && module.bindable()) {
            rows.add(new Row(Lang.tr("menu.module.key")){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    boolean waiting;
                    String name = HudMenu.this.hud.keyName(state.toggleKey());
                    boolean bl = waiting = module.id().equals(HudMenu.this.capturing) && HudMenu.this.capturingOption == null;
                    String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
                    String mode = state.holdKey() ? Lang.tr("menu.module.hold") : Lang.tr("menu.module.toggle");
                    int modeX = HudMenu.this.dropdownControl(canvas, theme, right, y, Math.max(70, room / 2), mode, mouseX, mouseY, live, Arrays.asList(Lang.tr("menu.module.toggle"), Lang.tr("menu.module.hold")), state.holdKey() ? 1 : 0, new Pick(){

                        @Override
                        public void pick(int index) {
                            state.holdKey(index == 1);
                        }
                    });
                    int keyWidth = Math.round(theme.labelWidth(canvas, key, 7.5f, true)) + 16;
                    int keyX = modeX - 8 - keyWidth;
                    HudMenu.this.keyChip(canvas, theme, keyX, y + 4, keyWidth, key, waiting, now);
                    HudMenu.this.hit(live, keyX, y, keyWidth, 24, new Runnable(){

                        @Override
                        public void run() {
                            HudMenu.this.capturing = module.id();
                        }
                    });
                }
            });
        }
        for (HudOption option : module.allOptions()) {
            Row row;
            if (!option.visible() || (row = this.optionRow(module, state, option)) == null) continue;
            rows.add(row);
        }
        if (module.positioned()) {
            rows.add(new Row(Lang.tr("menu.module.scale")){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    float min = 0.5f;
                    float max = 3.0f;
                    HudMenu.this.slider(canvas, theme, right, y, room, (state.scale() - 0.5f) / 2.5f, Math.round(state.scale() * 100.0f) + "%", mouseX, mouseY, live, new Slider("sl:" + module.id() + ":scale"){

                        @Override
                        void set(float fraction) {
                            state.scale(0.5f + 2.5f * fraction);
                        }
                    });
                }
            });
            rows.add(new Row(Lang.tr("menu.module.position")){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    HudMenu.this.button(canvas, theme, right, y, Lang.tr("menu.module.restore"), mouseX, mouseY, live, new Runnable(){

                        @Override
                        public void run() {
                            state.resetPlacement();
                            HudMenu.this.hud.save();
                        }
                    });
                }
            });
        }
        rows.add(new Row(Lang.tr("menu.module.all_settings")){

            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                HudMenu.this.button(canvas, theme, right, y, Lang.tr("menu.module.reset"), mouseX, mouseY, live, new Runnable(){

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

    void slider(HudCanvas canvas, Theme theme, int right, int y, int room, float fraction, String value, int mouseX, int mouseY, boolean live, final Slider slider) {
        int valueWidth = Math.round(theme.labelWidth(canvas, value, 7.5f, false)) + 8;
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
        theme.label(canvas, value, right - valueWidth + 8, (float)y + 7.5f, 7.5f, false, theme.mutedColor());
        slider.x = trackX;
        slider.width = trackWidth;
        this.hit(live, trackX - 4, y, trackWidth + 8, 24, new Hits.Action(){

            @Override
            public void run(int button) {
                HudMenu.this.dragging = slider;
                slider.at(HudMenu.this.lastMouseX);
            }
        });
    }

    void button(HudCanvas canvas, Theme theme, int right, int y, String label, int mouseX, int mouseY, boolean live, Runnable action) {
        int width = Math.round(theme.labelWidth(canvas, label, 9.0f, false)) + 20;
        int x = right - width;
        int by = y + 3;
        float lit = this.hover("b:" + label + ":" + y, Hits.over(mouseX, mouseY, x, by, width, 18), this.frameNow);
        this.pressIn(canvas, theme, x, by, width, 18, this.frameNow);
        theme.button(canvas, x, by, width, 18, label, false, false);
        if (lit > 0.01f) {
            Gfx.pushAlpha(lit);
            theme.button(canvas, x, by, width, 18, label, true, false);
            Gfx.popAlpha();
        }
        canvas.pop();
        this.hit(live, x, y, width, 24, action);
    }

    private void keyChip(HudCanvas canvas, Theme theme, int x, int y, int width, String key, boolean waiting, long now) {
        float wait = this.motion.to("kc:" + x + ":" + y, waiting ? 1.0f : 0.0f, now, 120L);
        this.pressIn(canvas, theme, x, y, width, 15, now);
        String shown = HudMenu.fitBold(canvas, key, (float)width - this.look.u(12.0f), this.look.u(12.0f));
        this.look.button(canvas, x, y, width, 15.0f, shown, MenuLook.Kind.DARK, 0.0f, false, this.look.u(12.0f));
        if (wait > 0.01f) {
            Gfx.pushAlpha(wait);
            this.look.button(canvas, x, y, width, 15.0f, shown, MenuLook.Kind.GREEN, 0.0f, false, this.look.u(12.0f));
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
        }
        boolean[] out = new boolean[choice.values.size()];
        for (int i = 0; i < out.length; ++i) {
            out[i] = this.plusLocked(module, choice, i);
        }
        return out;
    }

    private static List<String> choiceLabels(HudModule module, HudOption.Choice choice) {
        ArrayList<String> out = new ArrayList<String>();
        for (int i = 0; i < choice.values.size(); ++i) {
            out.add(ModuleText.choice(module, choice, i));
        }
        return out;
    }

    Row optionRow(final HudModule module, final ModuleState state, final HudOption option) {
        if (option instanceof HudOption.Toggle) {
            return new Row(ModuleText.option(module, option)){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    int x = right - theme.toggleWidth();
                    int ty = y + (24 - theme.toggleHeight()) / 2;
                    boolean on = state.bool(option.id);
                    boolean hover = Hits.over(mouseX, mouseY, x, ty, theme.toggleWidth(), theme.toggleHeight());
                    HudMenu.this.pressIn(canvas, theme, x, ty, theme.toggleWidth(), theme.toggleHeight(), now);
                    theme.toggleAt(canvas, x, ty, HudMenu.this.motion.to("o:" + state.module().id() + ":" + option.id, on ? 1.0f : 0.0f, now), hover);
                    canvas.pop();
                    HudMenu.this.hit(live, x - 4, y, theme.toggleWidth() + 8, 24, new Runnable(){

                        @Override
                        public void run() {
                            state.set(option.id, !state.bool(option.id));
                            UiSounds.toggle(state.bool(option.id));
                            HudMenu.this.hud.save();
                        }
                    });
                }
            };
        }
        if (option instanceof HudOption.Range) {
            final HudOption.Range range = (HudOption.Range)option;
            return new Row(ModuleText.option(module, option)){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    int current = state.integer(option.id);
                    float fraction = range.max == range.min ? 0.0f : (float)(current - range.min) / (float)(range.max - range.min);
                    HudMenu.this.slider(canvas, theme, right, y, room, fraction, current + (range.unit.isEmpty() ? "" : " " + ModuleText.unit(module, range)), mouseX, mouseY, live, new Slider("sl:" + module.id() + ":" + option.id){

                        @Override
                        void set(float f) {
                            int raw = range.min + Math.round((float)(range.max - range.min) * f);
                            int snapped = range.min + Math.round((float)(raw - range.min) / (float)range.step) * range.step;
                            state.set(option.id, Math.max(range.min, Math.min(range.max, snapped)));
                        }
                    });
                }
            };
        }
        if (option instanceof HudOption.Choice) {
            final HudOption.Choice choice = (HudOption.Choice)option;
            return new Row(ModuleText.option(module, option)){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    String label = ModuleText.choice(module, choice, state.get(option.id));
                    int current = choice.values.indexOf(choice.validate(state.get(option.id)));
                    HudMenu.this.dropdownControl(canvas, theme, right, y, room, label, mouseX, mouseY, live, HudMenu.choiceLabels(module, choice), current, HudMenu.this.plusLocks(module, choice), new Pick(){

                        @Override
                        public void pick(int index) {
                            state.set(option.id, choice.values.get(index));
                        }
                    });
                }
            };
        }
        if (option instanceof HudOption.Key) {
            return new Row(ModuleText.option(module, option)){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    boolean waiting;
                    String name = HudMenu.this.hud.keyName(state.text(option.id));
                    boolean bl = waiting = module.id().equals(HudMenu.this.capturing) && option.id.equals(HudMenu.this.capturingOption);
                    String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
                    int keyWidth = Math.round(theme.labelWidth(canvas, key, 7.5f, true)) + 16;
                    int keyX = right - keyWidth;
                    HudMenu.this.keyChip(canvas, theme, keyX, y + 4, keyWidth, key, waiting, now);
                    HudMenu.this.hit(live, keyX, y, keyWidth, 24, new Runnable(){

                        @Override
                        public void run() {
                            HudMenu.this.capturing = module.id();
                            HudMenu.this.capturingOption = option.id;
                        }
                    });
                }
            };
        }
        if (option instanceof HudOption.Text) {
            final HudOption.Text text = (HudOption.Text)option;
            return new Row(ModuleText.option(module, option)){

                @Override
                void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                    int fy = y + 3;
                    boolean focused = HudMenu.this.optionText.on(module.id(), option.id);
                    theme.input(canvas, right - room, fy, room, 18, HudMenu.fit(canvas, theme, state.text(option.id), room - 12, 7.5f), Lang.tr("menu.module.text_empty"), focused);
                    HudMenu.this.hit(live, right - room, y, room, 24, new Runnable(){

                        @Override
                        public void run() {
                            HudMenu.this.optionText.begin(state, text);
                        }
                    });
                }
            };
        }
        if (!(option instanceof HudOption.Color)) {
            return null;
        }
        final HudOption.Color color = (HudOption.Color)option;
        return new Row(ModuleText.option(module, option)){

            @Override
            void control(HudCanvas canvas, Theme theme, int right, int y, int room, int mouseX, int mouseY, long now, boolean live) {
                boolean custom;
                List<Integer> presets = color.presets;
                final int size = 11;
                int step = size + 6;
                int current = state.integer(option.id);
                final int customX = right - size;
                final int customY = y + (24 - size) / 2;
                boolean bl = custom = !presets.contains(current);
                if (custom) {
                    theme.swatch(canvas, customX, customY, size, current, true);
                } else {
                    boolean hover = Hits.over(mouseX, mouseY, customX - 1, customY - 1, size + 2, size + 2);
                    Gfx.outline(canvas, customX, customY, size, size, 2.5f, 0.75f, hover ? theme.textColor() : theme.mutedColor());
                    theme.icon(canvas, 57665, (float)customX + 1.5f, (float)customY + 1.5f, (float)size - 3.0f, hover ? theme.textColor() : theme.mutedColor());
                }
                HudMenu.this.hit(live, customX - 3, y, size + 6, 24, new Runnable(){

                    @Override
                    public void run() {
                        HudMenu.this.popup(new ColorPicker(state, option.id, customX + size, customY + size));
                    }
                });
                int fit = Math.max(1, Math.min(presets.size(), (room - step) / step));
                int x = customX - fit * step;
                for (int i = 0; i < fit; ++i) {
                    final int value = presets.get(i);
                    float chosen = HudMenu.this.motion.to("sw:" + module.id() + ":" + option.id + ":" + i, value == current ? 1.0f : 0.0f, now, 120L);
                    int sy = y + (24 - size) / 2;
                    HudMenu.this.pressIn(canvas, theme, x, sy, size, size, now);
                    theme.swatch(canvas, x, sy, size, value, false);
                    if (chosen > 0.01f) {
                        Gfx.pushAlpha(chosen);
                        theme.swatch(canvas, x, sy, size, value, true);
                        Gfx.popAlpha();
                    }
                    canvas.pop();
                    HudMenu.this.hit(live, x - 2, y, step, 24, new Runnable(){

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

    int switchRow(HudCanvas canvas, Theme theme, int x, int y, int width, String title, String hint, boolean on, int mouseX, int mouseY, long now, String key, Runnable action) {
        int height = 32;
        this.staggerIn(canvas, theme, now);
        theme.label(canvas, title, x, y + 3, 9.0f, false, theme.textColor());
        theme.label(canvas, hint, x, y + 17, 7.5f, false, theme.mutedColor() & 0xB0FFFFFF);
        int tx = x + width - theme.toggleWidth();
        int ty = y + (height - theme.toggleHeight()) / 2;
        boolean hover = Hits.over(mouseX, mouseY, tx, ty, theme.toggleWidth(), theme.toggleHeight());
        this.pressIn(canvas, theme, tx, ty, theme.toggleWidth(), theme.toggleHeight(), now);
        theme.toggleAt(canvas, tx, ty, this.motion.to(key, on ? 1.0f : 0.0f, now), hover);
        canvas.pop();
        this.hits.add(x, y, width, height, action);
        theme.divider(canvas, x, y + height, width);
        this.staggerOut(canvas);
        return y + height + 2;
    }

    static FriendsFeed feed() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.friends();
    }

    static CloudConfigs clouds() {
        HudHooks.Sources sources = HudHooks.sources();
        return sources == null ? null : sources.clouds();
    }

    void closed() {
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
        theme.toggleAt(canvas, x, y, this.motion.to(key, on ? 1.0f : 0.0f, now), hover);
        canvas.pop();
    }

    static List<String> wrap(HudCanvas canvas, Theme theme, String text, float width, float size) {
        ArrayList<String> out = new ArrayList<String>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String candidate;
            String string = candidate = line.length() == 0 ? word : line + " " + word;
            if (line.length() == 0 || theme.labelWidth(canvas, candidate, size, false) <= width) {
                line.setLength(0);
                line.append(candidate);
            } else {
                out.add(HudMenu.fit(canvas, theme, line.toString(), width, size));
                line.setLength(0);
                line.append(word);
            }
            if (out.size() >= 6) break;
        }
        if (line.length() > 0 && out.size() < 6) {
            out.add(HudMenu.fit(canvas, theme, line.toString(), width, size));
        }
        return out;
    }

    void popup(Popup next) {
        if (this.popup != null && this.popup != next) {
            this.leavingPopup = this.popup;
            this.leavingAt = this.frameNow;
        }
        this.popup = next;
    }

    void menuList(int x, int y, List<String> labels, Pick pick) {
        int width = this.look.ui(200.0f);
        this.popup(new Dropdown(x - width, y, y + 4, width, labels, -1, pick));
    }

    void pickList(int x, int top, int bottom, int width, List<String> labels, int selected, Pick pick) {
        this.popup(new Dropdown(x, top, bottom, width, labels, selected, pick));
    }

    void showDropdown(List<String> labels, int selected, int x, int top, int width) {
        this.popup(new Dropdown(x, top, top + 18, width, labels, selected, new Pick(){

            @Override
            public void pick(int index) {
            }
        }));
    }

    void showPicker(String moduleId, String optionId, int x, int y) {
        ModuleState state = this.hud.state(moduleId);
        if (state != null && state.module().option(optionId) instanceof HudOption.Color) {
            this.popup(new ColorPicker(state, optionId, x, y));
        }
    }

    private void renderPopup(HudCanvas canvas, Theme theme, int mouseX, int mouseY, long now) {
        if (this.leavingPopup != null) {
            float t = HudMenu.clamp01((float)(now - this.leavingAt) / 120.0f);
            if (t >= 1.0f || this.leavingPopup == this.popup) {
                this.leavingPopup = null;
            } else {
                int mark = this.hits.size();
                this.popupFrame(canvas, theme, this.leavingPopup, 1.0f - theme.curve(t), -100000, -100000, now);
                this.hits.truncate(mark);
            }
        }
        if (this.popup == null) {
            return;
        }
        this.hits.add(0, 0, this.screenWidth, this.screenHeight, new Runnable(){

            @Override
            public void run() {
                HudMenu.this.popup(null);
            }
        });
        if (this.popup.openedAt == 0L) {
            this.popup.openedAt = now;
        }
        float shown = theme.curve(HudMenu.clamp01((float)(now - this.popup.openedAt) / 180.0f));
        this.popupFrame(canvas, theme, this.popup, shown, mouseX, mouseY, now);
    }

    private void popupFrame(HudCanvas canvas, Theme theme, Popup which, float shown, int mouseX, int mouseY, long now) {
        boolean lite = this.lite();
        float grow = lite ? 0.0f : theme.introScale() * 0.6666667f;
        float ox = which.originX();
        float oy = which.originY();
        Gfx.pushAlpha(shown);
        canvas.push();
        canvas.translate(0.0f, lite ? 0.0f : theme.offset((1.0f - shown) * -4.0f));
        if (grow > 0.0f) {
            canvas.translate(ox, oy);
            canvas.scale(1.0f - grow + grow * shown);
            canvas.translate(-ox, -oy);
        }
        which.render(canvas, theme, mouseX, mouseY, now);
        canvas.pop();
        Gfx.popAlpha();
    }

    int dropdownControl(HudCanvas canvas, Theme theme, int right, int y, int room, String label, int mouseX, int mouseY, boolean live, List<String> labels, int selected, Pick pick) {
        return this.dropdownControl(canvas, theme, right, y, room, label, mouseX, mouseY, live, labels, selected, null, pick);
    }

    int dropdownControl(HudCanvas canvas, Theme theme, int right, int y, int room, String label, int mouseX, int mouseY, boolean live, final List<String> labels, final int selected, final boolean[] locked, final Pick pick) {
        final int width = Math.min(room, Math.max(84, Math.round(Type.width(canvas, label, Type.Face.BOLD, this.look.u(13.0f))) + this.look.ui(48.0f)));
        final int x = right - width;
        final int by = y + 3;
        boolean over = Hits.over(mouseX, mouseY, x, by, width, 18);
        float lit = this.hover("dc:" + x + ":" + y, over, this.frameNow);
        this.pressIn(canvas, theme, x, by, width, 18, this.frameNow);
        this.look.plate(canvas, x, by, width, 18.0f, MenuLook.Kind.DARK, lit, false);
        float size = this.look.u(13.0f);
        float chev = this.look.u(14.0f);
        Type.draw(canvas, HudMenu.fitBold(canvas, label, (float)width - this.look.u(28.0f) - chev, size), (float)x + this.look.u(10.0f), (float)by + (18.0f - size * 1.2f) / 2.0f - (this.look.modern ? 0.0f : this.look.u(1.0f)), Type.Face.BOLD, size, -1183762);
        PxArt.icon(canvas, "chev-d", (float)(x + width) - this.look.u(10.0f) - chev, (float)by + (18.0f - chev) / 2.0f, chev, true, -1460801554);
        canvas.pop();
        final int dropWidth = Math.max(width, 110);
        this.hit(live, x, y, width, 24, new Runnable(){

            @Override
            public void run() {
                HudMenu.this.popup(new Dropdown(x + width - dropWidth, by, by + 18, dropWidth, labels, selected, locked, pick));
            }
        });
        return x;
    }

    private void pickerButton(HudCanvas canvas, Theme theme, int x, int y, int size, int icon, int mouseX, int mouseY, long now) {
        float lit = this.hover("pk:" + icon, Hits.over(mouseX, mouseY, x, y, size, size), now);
        this.pressIn(canvas, theme, x, y, size, size, now);
        this.look.iconPlate(canvas, x, y, size, size, lit, false);
        theme.icon(canvas, icon, (float)x + (float)size / 4.0f, (float)y + (float)size / 4.0f, (float)size / 2.0f, MenuLook.mix(-1460801554, -1183762, lit));
        canvas.pop();
    }

    static float clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    static int[] whiteFade() {
        int[] out = new int[256];
        for (int x = 0; x < 256; ++x) {
            int alpha = Math.round(255.0f * (1.0f - (float)x / 255.0f));
            out[x] = alpha << 24 | 0xFFFFFF;
        }
        return out;
    }

    static int[] blackFade() {
        int[] out = new int[256];
        for (int y = 0; y < 256; ++y) {
            out[y] = Math.round(255.0f * ((float)y / 255.0f)) << 24;
        }
        return out;
    }

    static synchronized int[] hueBar() {
        if (hueBarPixels == null) {
            int[] out = new int[360];
            for (int x = 0; x < 360; ++x) {
                out[x] = 0xFF000000 | Color.HSBtoRGB((float)x / 359.0f, 1.0f, 1.0f);
            }
            hueBarPixels = out;
        }
        return hueBarPixels;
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
        }
        if (this.grabBar(x, y, button)) {
            return true;
        }
        return this.dragScroll.press(x, y, button, new DragScroll.Press(){

            @Override
            public boolean run(int px, int py, int pressed) {
                if (HudMenu.this.hits.click(px, py, pressed)) {
                    return true;
                }
                MenuPage current = HudMenu.this.popup == null ? HudMenu.this.pageOf(HudMenu.this.page) : null;
                return current != null && current.click(px, py, pressed);
            }
        });
    }

    private boolean grabBar(int x, int y, int button) {
        ScrollPane bar;
        if (button != 0 || this.guide.setup() || this.popup != null || this.searchBar.isOpen()) {
            return false;
        }
        MenuPage current = this.pageOf(this.page);
        ScrollPane scrollPane = bar = current == null ? null : current.barAt(x, y);
        if (bar == null || !bar.press(x, y)) {
            return false;
        }
        this.heldBar = bar;
        this.wheelAt = Math.max(1L, this.frameNow);
        return true;
    }

    boolean drag(int x, int y) {
        this.lastMouseX = x;
        this.lastMouseY = y;
        if (this.heldBar != null) {
            this.heldBar.drag(y);
            this.wheelAt = Math.max(1L, this.frameNow);
            return true;
        }
        if (this.dragScroll.drag(x, y)) {
            return true;
        }
        if (this.dragger != null) {
            this.dragger.at(x, y);
            return true;
        }
        if (this.dragging == null) {
            MenuPage current = this.pageOf(this.page);
            return current != null && current.drag(x, y);
        }
        this.dragging.at(x);
        return true;
    }

    void release() {
        MenuPage current;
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
            this.dragging.held = -1.0f;
            this.dragging = null;
            this.hud.save();
        }
        if ((current = this.pageOf(this.page)) != null) {
            current.release();
        }
    }

    void openPage(Page which) {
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
        if (this.guide.setup() || this.guide.active() || this.plusOffer != null || this.windowWidth <= 0 || open != null && open.immersive()) {
            return null;
        }
        if ((float)this.windowY >= this.look.u(105.0f)) {
            return new float[]{this.windowX, this.windowY, this.windowWidth};
        }
        return new float[]{(float)this.windowX + this.look.u(260.0f), (float)this.windowY + this.look.u(84.0f), this.look.u(700.0f), this.look.u(84.0f)};
    }

    MilliView.Host milliHost() {
        return new MilliView.Host(){

            @Override
            public float[] tab() {
                return HudMenu.this.spotOf(HudMenu.MILLI_TAB);
            }

            @Override
            public void showModule(String moduleId) {
                HudModule module = HudMenu.this.hud.registry().get(moduleId);
                if (module == null || !HudMenu.this.hud.listed(module) || HudMenu.this.page != Page.MODULES) {
                    return;
                }
                for (Tab each : Tab.values()) {
                    if (each.page != Page.MODULES || each.group != module.group()) continue;
                    if (each != HudMenu.this.tab()) {
                        HudMenu.this.openTab(each);
                    }
                    return;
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

    MenuPage pageOf(Page which) {
        return this.pageObjects.get((Object)which);
    }

    Hud hud() {
        return this.hud;
    }

    HudInterface host() {
        return this.host;
    }

    Hits hits() {
        return this.hits;
    }

    Motion motion() {
        return this.motion;
    }

    boolean typing() {
        MenuPage current = this.pageOf(this.page);
        return this.searchBar.isOpen() || this.optionText.active() || current != null && current.typing();
    }

    String searchQuery() {
        return this.searchBar.isOpen() ? this.searchBar.query() : null;
    }

    boolean searchAllowed() {
        MenuPage current = this.pageOf(this.page);
        return this.searchBar.available() && !this.guide.active() && this.popup == null && this.plusOffer == null && this.capturing == null && !this.optionText.active() && this.closingAt == 0L && (current == null || !current.typing() && !current.immersive());
    }

    void openFound(MenuSearch.Item item) {
        if (item.moduleId != null) {
            HudModule module = this.hud.registry().get(item.moduleId);
            if (module == null || !this.hud.listed(module)) {
                return;
            }
            this.openTab(item.tab);
            this.selected = module.id();
            if (item.option != null) {
                this.drawerFocus = ModuleText.option(module, item.option);
                this.drawerFocusModule = module.id();
                this.drawerFocusAt = Math.max(1L, this.frameNow);
                this.drawerFocusPlaced = false;
            }
            return;
        }
        this.openTab(item.tab);
        MenuPage opened = this.pageOf(item.tab.page);
        if (item.settings >= 0 && opened != null) {
            opened.recall(String.valueOf(item.settings));
            opened.scroll = 0;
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
        boolean taken;
        char shortcut;
        int code = "glfw".equals(this.hud.keySpace()) ? SdlKeys.fromGame(gameCode) : gameCode;
        char c = shortcut = this.typing() ? this.clipboardLetter(code) : (char)'\u0000';
        if (shortcut != '\u0000') {
            this.clipboard(shortcut);
            this.keyTaken = true;
            return true;
        }
        this.keyTaken = taken = this.searchBar.isOpen() ? this.searchBar.key(this.enter(code), this.vertical(code)) : this.searchKey(code) || this.menuKey(code);
        return taken;
    }

    private char clipboardLetter(int code) {
        int[] nArray;
        boolean glfw = "glfw".equals(this.hud.keySpace());
        if (glfw) {
            int[] nArray2 = new int[4];
            nArray2[0] = 341;
            nArray2[1] = 345;
            nArray2[2] = 343;
            nArray = nArray2;
            nArray2[3] = 347;
        } else {
            int[] nArray3 = new int[4];
            nArray3[0] = 29;
            nArray3[1] = 157;
            nArray3[2] = 219;
            nArray = nArray3;
            nArray3[3] = 220;
        }
        int[] modifiers = nArray;
        boolean held = false;
        for (int modifier : modifiers) {
            held |= this.hud.keyHeld(modifier);
        }
        if (!held) {
            return '\u0000';
        }
        if (code == (glfw ? 86 : 47)) {
            return 'V';
        }
        if (code == (glfw ? 67 : 46)) {
            return 'C';
        }
        return code == (glfw ? 65 : 30) ? (char)'A' : '\u0000';
    }

    private void clipboard(char action) {
        MenuPage current;
        MenuPage menuPage = current = this.searchBar.isOpen() || this.optionText.active() ? null : this.pageOf(this.page);
        if (action == 'A') {
            if (this.optionText.active()) {
                this.optionText.selectAll();
            } else if (current != null) {
                current.selectAll();
            }
            return;
        }
        if (action == 'C') {
            String text = this.searchBar.isOpen() ? this.searchBar.query() : (this.optionText.active() ? this.optionText.copied() : (current == null ? null : current.copied()));
            Clipboard.set(text);
            return;
        }
        String pasted = Clipboard.get().replace("\r\n", "\n").replace('\r', '\n');
        if (this.optionText.active()) {
            this.optionText.paste(this.hud.state(this.optionText.moduleId()), pasted);
            return;
        }
        for (int i = 0; i < pasted.length(); ++i) {
            char character = pasted.charAt(i);
            if (character == '\n' || character == '\t') {
                character = ' ';
            }
            if (this.searchBar.isOpen()) {
                this.searchBar.type(character);
                continue;
            }
            if (current == null) continue;
            current.type(character);
        }
    }

    private boolean searchKey(int code) {
        if (this.ctrl(code)) {
            this.ctrlAt = System.currentTimeMillis();
            return false;
        }
        if (this.letterF(code) && System.currentTimeMillis() - this.ctrlAt < 600L && this.searchAllowed()) {
            this.searchBar.open(null);
            return true;
        }
        return false;
    }

    private boolean ctrl(int code) {
        if ("glfw".equals(this.hud.keySpace())) {
            return code == 341 || code == 345 || code == 343 || code == 347;
        }
        return code == 29 || code == 157 || code == 219 || code == 220;
    }

    private boolean letterF(int code) {
        return "glfw".equals(this.hud.keySpace()) ? code == 70 : code == 33;
    }

    private int vertical(int code) {
        if ("glfw".equals(this.hud.keySpace())) {
            return code == 264 ? 1 : (code == 265 ? -1 : 0);
        }
        return code == 208 ? 1 : (code == 200 ? -1 : 0);
    }

    private OptionText.Move caretMove(int code) {
        boolean glfw = "glfw".equals(this.hud.keySpace());
        if (code == (glfw ? 263 : 203)) {
            return OptionText.Move.LEFT;
        }
        if (code == (glfw ? 262 : 205)) {
            return OptionText.Move.RIGHT;
        }
        if (code == (glfw ? 265 : 200)) {
            return OptionText.Move.UP;
        }
        if (code == (glfw ? 264 : 208)) {
            return OptionText.Move.DOWN;
        }
        if (code == (glfw ? 268 : 199)) {
            return OptionText.Move.HOME;
        }
        return code == (glfw ? 269 : 207) ? OptionText.Move.END : null;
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
        }
        if (this.optionText.active()) {
            OptionText.Move move = this.caretMove(code);
            if (move != null) {
                this.optionText.move(move);
                return true;
            }
            if (this.deleteKey(code)) {
                this.optionText.delete(this.hud.state(this.optionText.moduleId()));
                return true;
            }
            if (this.enter(code) && this.optionText.multiline()) {
                this.optionText.type(this.hud.state(this.optionText.moduleId()), '\n');
            } else if (this.enter(code)) {
                this.endOptionText();
            }
            return true;
        }
        if (this.capturing == null) {
            MenuPage current = this.pageOf(this.page);
            if (current != null && current.key(code, this.enter(code))) {
                return true;
            }
            int digit = tabs ? this.digit(code) : -1;
            List<Tab> shown = this.tabs();
            if (!(digit < 1 || digit > shown.size() || this.typing() || this.popup != null || current != null && current.immersive())) {
                this.openTab(shown.get(digit - 1));
                return true;
            }
            return false;
        }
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

    private void setCaptured(ModuleState state, String binding) {
        HudOption option = state.module().option(this.capturingOption);
        if (option instanceof HudOption.Entries) {
            state.set(this.capturingOption, state.entries(this.capturingOption).with(this.capturingEntry, this.capturingField, binding));
        } else {
            state.set(this.capturingOption, binding);
        }
    }

    String keyConflict(HudModule module, String binding) {
        String local = KeyBinding.in(binding, this.hud.keySpace());
        if (!KeyBinding.valid(local) || !this.hud.keySpace().equals(KeyBinding.space(local))) {
            return null;
        }
        int code = KeyBinding.code(local);
        if (this.host.isMenuKey(code)) {
            return Lang.tr("menu.module.key_menu");
        }
        int slot = this.digit(code);
        if (slot > 0) {
            return Lang.tr("menu.module.key_hotbar", slot);
        }
        for (HudModule other : this.hud.registry().modules()) {
            ModuleState otherState;
            if (other == module || !other.bindable() || !this.hud.listed(other) || (otherState = this.hud.state(other.id())) == null || !local.equals(KeyBinding.in(otherState.toggleKey(), this.hud.keySpace()))) continue;
            return ModuleText.name(other);
        }
        return "glfw".equals(this.hud.keySpace()) ? GameKeys.taken(code, System.currentTimeMillis()) : null;
    }

    private int digit(int code) {
        if ("glfw".equals(this.hud.keySpace())) {
            return code >= 49 && code <= 57 ? code - 48 : 0;
        }
        return code >= 2 && code <= 10 ? code - 1 : 0;
    }

    private int arrow(int code) {
        if ("glfw".equals(this.hud.keySpace())) {
            return code == 262 ? 1 : (code == 263 ? -1 : 0);
        }
        return code == 205 ? 1 : (code == 203 ? -1 : 0);
    }

    private boolean enter(int code) {
        String space = this.hud.keySpace();
        if ("glfw".equals(space)) {
            return code == 257 || code == 335;
        }
        return code == 28 || code == 156;
    }

    boolean cancelCapture() {
        if (this.capturing == null) {
            return false;
        }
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

    int wheelStep(int x, int y) {
        if (this.guide.setup() || this.popup != null) {
            return 0;
        }
        int search = this.searchBar.wheelStep(x, y);
        if (search != -1) {
            return search;
        }
        if (this.drawerOpen() && this.drawerScrollMax > 0) {
            return Math.round(this.drawerNotch());
        }
        MenuPage current = this.pageOf(this.page);
        if (current != null) {
            int own = current.wheelStep(x, y);
            if (own != -1) {
                return own;
            }
            return current.scrollMax > 0 ? 24 : 0;
        }
        return this.scrollMax > 0 ? 24 : 0;
    }

    boolean scroll(int x, int y, double amount) {
        if (this.guide.setup()) {
            return true;
        }
        this.popup(null);
        if (this.searchBar.scroll(x, y, amount)) {
            return true;
        }
        if (this.scrollDrawer(amount)) {
            return true;
        }
        int step = amount > 0.0 ? -24 : 24;
        this.wheelAt = Math.max(1L, this.frameNow);
        MenuPage current = this.pageOf(this.page);
        if (current != null && current.scroll(x, y, amount)) {
            return true;
        }
        if (current != null) {
            this.scroller(current).wheel(step, current.scrollMax);
            return true;
        }
        this.modulesScroller.wheel(step, this.scrollMax);
        return true;
    }

    boolean type(char character) {
        if ((character == '\u0001' || character == '\u0003' || character == '\u0016') && this.typing()) {
            if (!this.keyTaken) {
                this.clipboard((char)(character == '\u0001' ? 65 : (character == '\u0003' ? 67 : 86)));
            }
            return true;
        }
        if (this.searchBar.isOpen()) {
            return this.searchBar.type(character);
        }
        if (this.optionText.active()) {
            return this.optionText.type(this.hud.state(this.optionText.moduleId()), character);
        }
        MenuPage typing = this.pageOf(this.page);
        if (typing != null && typing.type(character)) {
            return true;
        }
        if (this.keyTaken || !this.searchAllowed()) {
            return false;
        }
        if (character == '/' || character == '\u0006') {
            this.searchBar.open(null);
            return true;
        }
        if (Character.isLetter(character)) {
            this.searchBar.open(String.valueOf(character));
            return true;
        }
        return false;
    }

    void embed(Page which) {
        this.openPage(which);
    }

    void renderEmbedded(HudCanvas canvas, MenuLook embedded, int width, int height, int x, int y, int pageWidth, int pageHeight, int mouseX, int mouseY, long now) {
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
        boolean taken;
        char shortcut;
        char c = shortcut = this.typing() ? this.clipboardLetter(code) : (char)'\u0000';
        if (shortcut != '\u0000') {
            this.clipboard(shortcut);
            this.keyTaken = true;
            return true;
        }
        this.keyTaken = taken = this.menuKey(code, false);
        return taken;
    }

    boolean typeEmbedded(char character) {
        if ((character == '\u0001' || character == '\u0003' || character == '\u0016') && this.typing()) {
            if (!this.keyTaken) {
                this.clipboard((char)(character == '\u0001' ? 65 : (character == '\u0003' ? 67 : 86)));
            }
            return true;
        }
        if (this.optionText.active()) {
            return this.optionText.type(this.hud.state(this.optionText.moduleId()), character);
        }
        MenuPage typing = this.pageOf(this.page);
        return typing != null && typing.type(character);
    }

    boolean backspace() {
        if (this.searchBar.isOpen()) {
            return this.searchBar.backspace();
        }
        if (this.optionText.active()) {
            return this.optionText.backspace(this.hud.state(this.optionText.moduleId()));
        }
        MenuPage typing = this.pageOf(this.page);
        return typing != null && typing.backspace();
    }

    String search() {
        return this.search;
    }

    static {
        FIGURE_MODULES = new HashSet<String>(Arrays.asList("armor_color", "weapon_models", "hide_armor"));
        WHITE_FADE = HudMenu.whiteFade();
        BLACK_FADE = HudMenu.blackFade();
    }

    private static abstract class Popup {
        long openedAt;

        private Popup() {
        }

        abstract void render(HudCanvas var1, Theme var2, int var3, int var4, long var5);

        abstract float originX();

        abstract float originY();
    }

    static interface Dragger {
        public void at(int var1, int var2);
    }

    static abstract class Slider {
        final String key;
        int x;
        int width;
        float held = -1.0f;

        Slider() {
            this(null);
        }

        Slider(String key) {
            this.key = key;
        }

        abstract void set(float var1);

        void at(int mouseX) {
            this.held = Math.max(0.0f, Math.min(1.0f, (float)(mouseX - this.x) / (float)Math.max(1, this.width)));
            this.set(this.held);
        }

        float shown(float stored) {
            return this.held >= 0.0f ? this.held : stored;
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

    private static final class View {
        final Page page;
        final HudGroup group;
        final String selected;
        final String search;
        int scroll;

        View(Page page, HudGroup group, String selected, String search, int scroll) {
            this.page = page;
            this.group = group;
            this.selected = selected;
            this.search = search;
            this.scroll = scroll;
        }
    }

    static enum Tab {
        COSMETICS(Page.COSMETICS, null, -2537857, "tab-cosmetics"),
        VISUALS(Page.MODULES, HudGroup.VISUALS, -7709450, "tab-visuals"),
        HUD(Page.MODULES, HudGroup.HUD, -13650520, "tab-hud"),
        UTILITIES(Page.MODULES, HudGroup.UTILITIES, -2055640, "tab-utilities"),
        OPTIMIZATION(Page.MODULES, HudGroup.OPTIMIZATION, -15091318, "tab-speed"),
        REWIND(Page.REWIND, null, -1750963, "tab-rewind"),
        WAYPOINTS(Page.WAYPOINTS, null, -30148, "tab-waypoints"),
        FRIENDS(Page.FRIENDS, null, -10566067, "tab-friends"),
        VOICE(Page.VOICE, null, -11563521, "tab-voice"),
        SETTINGS(Page.SETTINGS, null, -7498852, "tab-settings");

        final Page page;
        final HudGroup group;
        final int colour;
        final String icon;

        private Tab(Page page, HudGroup group, int colour, String icon) {
            this.page = page;
            this.group = group;
            this.colour = colour;
            this.icon = icon;
        }

        String title() {
            return Lang.tr("menu.tab." + this.name().toLowerCase(Locale.ROOT));
        }
    }

    private static enum Switch {
        PAGE,
        SECTION;

    }

    static interface SectionPick {
        public void pick(int var1);
    }

    static interface Pick {
        public void pick(int var1);
    }

    abstract class DrawerItem {
        final String label;

        DrawerItem(String label) {
            this.label = label;
        }

        abstract float height(HudCanvas var1);

        abstract void draw(HudCanvas var1, float var2, float var3, float var4, int var5, int var6, long var7);

        void label(HudCanvas canvas, float x, float y) {
            Type.draw(canvas, this.label, x + HudMenu.this.look.u(14.0f), y, Type.Face.REGULAR, HudMenu.this.look.u(14.0f), -1183762);
        }

        void value(HudCanvas canvas, String text, float x, float y, float width) {
            float vw = Type.width(canvas, text, Type.Face.REGULAR, HudMenu.this.look.u(13.0f));
            Type.draw(canvas, text, x + width - HudMenu.this.look.u(14.0f) - vw, y + HudMenu.this.look.u(1.0f), Type.Face.REGULAR, HudMenu.this.look.u(13.0f), -1460801554);
        }
    }

    final class FolderItem
    extends ActionItem {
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
            return HudMenu.this.look.u(72.0f);
        }

        @Override
        void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            super.draw(canvas, x, y, width, mouseX, mouseY, now);
            float size = HudMenu.this.look.u(11.0f);
            Type.draw(canvas, HudMenu.fitFace(canvas, this.folder.getAbsolutePath(), width - HudMenu.this.look.u(28.0f), size, Type.Face.REGULAR), x + HudMenu.this.look.u(14.0f), y + HudMenu.this.look.u(50.0f), Type.Face.REGULAR, size, -1460801554);
        }
    }

    final class CrosshairGrid
    extends DrawerItem {
        private final ModuleState state;

        CrosshairGrid(String label, ModuleState state) {
            super(label);
            this.state = state;
        }

        private float cellSize(float width) {
            return Math.min(HudMenu.this.look.u(18.0f), (width - HudMenu.this.look.u(28.0f)) / 15.0f);
        }

        @Override
        float height(HudCanvas canvas) {
            return HudMenu.this.look.u(40.0f) + this.cellSize(HudMenu.this.look.u(385.0f)) * 15.0f + HudMenu.this.look.u(224.0f);
        }

        @Override
        void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            int col;
            int size = 15;
            this.label(canvas, x, y + HudMenu.this.look.u(12.0f));
            boolean[] cells = CrosshairPixels.decode(this.state.text("pixels"));
            float cs = this.cellSize(width);
            float gw = cs * 15.0f;
            float gx = x + (width - gw) / 2.0f;
            float gy = y + HudMenu.this.look.u(40.0f);
            int colour = this.state.integer("color");
            Gfx.rect(canvas, gx - HudMenu.this.look.u(4.0f), gy - HudMenu.this.look.u(4.0f), gw + HudMenu.this.look.u(8.0f), gw + HudMenu.this.look.u(8.0f), -15855855);
            for (int row = 0; row < 15; ++row) {
                for (col = 0; col < 15; ++col) {
                    float cx = gx + (float)col * cs;
                    float cy = gy + (float)row * cs;
                    boolean centre = col == 7 && row == 7;
                    int base = (col + row) % 2 == 0 ? -14802908 : -14473685;
                    Gfx.rect(canvas, cx, cy, cs, cs, centre ? -13682128 : base);
                    if (!cells[CrosshairPixels.index(col, row)]) continue;
                    Gfx.rect(canvas, cx + 1.0f, cy + 1.0f, cs - 2.0f, cs - 2.0f, colour | 0xFF000000);
                }
            }
            Gfx.rect(canvas, gx + gw / 2.0f - 0.5f, gy - HudMenu.this.look.u(4.0f), 1.0f, HudMenu.this.look.u(3.0f), 0x66FFFFFF);
            Gfx.rect(canvas, gx - HudMenu.this.look.u(4.0f), gy + gw / 2.0f - 0.5f, HudMenu.this.look.u(3.0f), 1.0f, 0x66FFFFFF);
            boolean over = Hits.over(mouseX, mouseY, Math.round(gx), Math.round(gy), Math.round(gw), Math.round(gw));
            if (over) {
                col = Math.min(14, Math.max(0, (int)(((float)mouseX - gx) / cs)));
                int row = Math.min(14, Math.max(0, (int)(((float)mouseY - gy) / cs)));
                Gfx.rect(canvas, gx + (float)col * cs, gy + (float)row * cs, cs, cs, 0x33FFFFFF);
                if (HudMenu.this.mouseDown) {
                    int at = CrosshairPixels.index(col, row);
                    if (!HudMenu.this.crosshairPainting) {
                        HudMenu.this.crosshairPainting = true;
                        HudMenu.this.crosshairPaint = !HudMenu.this.crosshairErase;
                    }
                    if (this.paint(cells, col, row, HudMenu.this.crosshairPaint)) {
                        this.store(cells);
                    }
                }
            }
            if (!HudMenu.this.mouseDown && HudMenu.this.crosshairPainting) {
                HudMenu.this.crosshairPainting = false;
                HudMenu.this.hud.save();
            }
            HudMenu.this.hits.add(Math.round(gx), Math.round(gy), Math.round(gw), Math.round(gw), new Runnable(){

                @Override
                public void run() {
                }
            });
            float by = gy + gw + HudMenu.this.look.u(14.0f);
            float bh = HudMenu.this.look.u(32.0f);
            String[] names = CrosshairPixels.TEMPLATES;
            float bw = (width - HudMenu.this.look.u(28.0f) - HudMenu.this.look.u(6.0f) * (float)(names.length - 1)) / (float)names.length;
            for (int i = 0; i < names.length; ++i) {
                final String name = names[i];
                HudMenu.this.drawerButton(canvas, x + HudMenu.this.look.u(14.0f) + (float)i * (bw + HudMenu.this.look.u(6.0f)), by, bw, bh, Lang.tr("menu.crosshair." + name), MenuLook.Kind.DARK, "xh:t:" + name, mouseX, mouseY, now, new Runnable(){

                    @Override
                    public void run() {
                        CrosshairGrid.this.store(CrosshairPixels.template(name));
                        HudMenu.this.hud.save();
                    }
                });
            }
            float ry = by + bh + HudMenu.this.look.u(8.0f);
            float half = (width - HudMenu.this.look.u(28.0f) - HudMenu.this.look.u(6.0f)) / 2.0f;
            HudMenu.this.drawerButton(canvas, x + HudMenu.this.look.u(14.0f), ry, half, bh, Lang.tr("menu.crosshair.clear"), MenuLook.Kind.DARK, "xh:clear", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    CrosshairGrid.this.store(new boolean[225]);
                    HudMenu.this.hud.save();
                }
            });
            HudMenu.this.drawerButton(canvas, x + HudMenu.this.look.u(14.0f) + half + HudMenu.this.look.u(6.0f), ry, half, bh, Lang.tr(HudMenu.this.crosshairMirror ? "menu.crosshair.mirror_on" : "menu.crosshair.mirror_off"), HudMenu.this.crosshairMirror ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "xh:mirror", mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.crosshairMirror = !HudMenu.this.crosshairMirror;
                }
            });
            float ty = ry + bh + HudMenu.this.look.u(8.0f);
            this.crosshairTool(canvas, x + HudMenu.this.look.u(14.0f), ty, half, bh, false, mouseX, mouseY, now);
            this.crosshairTool(canvas, x + HudMenu.this.look.u(14.0f) + half + HudMenu.this.look.u(6.0f), ty, half, bh, true, mouseX, mouseY, now);
            this.crosshairSets(canvas, x + HudMenu.this.look.u(14.0f), ty + bh + HudMenu.this.look.u(12.0f), width - HudMenu.this.look.u(28.0f), cells, colour, mouseX, mouseY, now);
        }

        private void crosshairTool(HudCanvas canvas, float x, float y, float w, float h, final boolean erase, int mouseX, int mouseY, long now) {
            HudMenu.this.drawerButton(canvas, x, y, w, h, Lang.tr(erase ? "menu.crosshair.eraser" : "menu.crosshair.pencil"), HudMenu.this.crosshairErase == erase ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "xh:tool:" + erase, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.crosshairErase = erase;
                }
            });
        }

        private void crosshairSets(HudCanvas canvas, float x, float y, float width, final boolean[] cells, int colour, int mouseX, int mouseY, long now) {
            final String[] sets = CrosshairPixels.sets(this.state.text("pixelSets"));
            int size = 15;
            float gap = HudMenu.this.look.u(8.0f);
            float w = (width - gap * (float)(sets.length - 1)) / (float)sets.length;
            float h = HudMenu.this.look.u(64.0f);
            float dot = Math.max(1.0f, (float)Math.floor(Math.min(w, h - HudMenu.this.look.u(8.0f)) / (float)size));
            for (int i = 0; i < sets.length; ++i) {
                final int slot = i;
                float cx = x + (float)i * (w + gap);
                boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(y), Math.round(w), Math.round(h));
                boolean kept = !sets[i].isEmpty();
                boolean on = kept && sets[i].equals(CrosshairPixels.encode(cells));
                HudMenu.this.look.tile(canvas, cx, y, w, h, on, HudMenu.this.hover("xh:set:" + i, over, now));
                if (!kept) {
                    float plus = HudMenu.this.look.u(18.0f);
                    PxArt.icon(canvas, "plus", cx + (w - plus) / 2.0f, y + (h - plus) / 2.0f, plus, true, -1460801554);
                } else {
                    boolean[] picture = CrosshairPixels.decode(sets[i]);
                    float left = cx + (w - dot * (float)size) / 2.0f;
                    float top = y + (h - dot * (float)size) / 2.0f;
                    for (int row = 0; row < size; ++row) {
                        for (int col = 0; col < size; ++col) {
                            if (!picture[CrosshairPixels.index(col, row)]) continue;
                            Gfx.rect(canvas, left + (float)col * dot, top + (float)row * dot, dot, dot, colour | 0xFF000000);
                        }
                    }
                }
                HudMenu.this.hits.add(Math.round(cx), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

                    @Override
                    public void run() {
                        if (sets[slot].isEmpty()) {
                            CrosshairGrid.this.keepSet(sets, slot, CrosshairPixels.encode(cells));
                        } else {
                            CrosshairGrid.this.state.set("pixels", sets[slot]);
                            HudMenu.this.hud.save();
                        }
                    }
                });
                if (!kept || !over) continue;
                float cross = HudMenu.this.look.u(18.0f);
                float bx = cx + w - cross - HudMenu.this.look.u(3.0f);
                float by = y + HudMenu.this.look.u(3.0f);
                Gfx.rect(canvas, bx, by, cross, cross, -872415232);
                PxArt.icon(canvas, "x", bx + HudMenu.this.look.u(3.0f), by + HudMenu.this.look.u(3.0f), cross - HudMenu.this.look.u(6.0f), true, -1183762);
                HudMenu.this.hits.add(Math.round(bx), Math.round(by), Math.round(cross), Math.round(cross), new Runnable(){

                    @Override
                    public void run() {
                        CrosshairGrid.this.keepSet(sets, slot, "");
                    }
                });
            }
        }

        private void keepSet(String[] sets, int slot, String picture) {
            sets[slot] = picture;
            this.state.set("pixelSets", CrosshairPixels.join(sets));
            HudMenu.this.hud.save();
        }

        private boolean paint(boolean[] cells, int col, int row, boolean value) {
            int[][] nArrayArray;
            int last = 14;
            if (HudMenu.this.crosshairMirror) {
                int[][] nArrayArray2 = new int[4][];
                nArrayArray2[0] = new int[]{col, row};
                nArrayArray2[1] = new int[]{last - col, row};
                nArrayArray2[2] = new int[]{col, last - row};
                nArrayArray = nArrayArray2;
                nArrayArray2[3] = new int[]{last - col, last - row};
            } else {
                int[][] nArrayArray3 = new int[1][];
                nArrayArray = nArrayArray3;
                nArrayArray3[0] = new int[]{col, row};
            }
            int[][] spots = nArrayArray;
            boolean changed = false;
            for (int[] spot : spots) {
                int at = CrosshairPixels.index(spot[0], spot[1]);
                if (cells[at] == value) continue;
                cells[at] = value;
                changed = true;
            }
            return changed;
        }

        private void store(boolean[] cells) {
            this.state.set("pixels", CrosshairPixels.encode(cells));
        }
    }

    final class EntriesHead
    extends DrawerItem {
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
            return HudMenu.this.look.u(52.0f);
        }

        @Override
        void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            this.label(canvas, x, y + HudMenu.this.look.u(10.0f));
            Type.draw(canvas, Lang.tr("menu.entries.count", this.state.entries(this.option.id).size(), this.option.max), x + HudMenu.this.look.u(14.0f), y + HudMenu.this.look.u(29.0f), Type.Face.REGULAR, HudMenu.this.look.u(11.0f), -2131890194);
            String add = Lang.tr("menu.entries.add");
            float bw = Type.width(canvas, add, Type.Face.BOLD, HudMenu.this.look.u(13.0f)) + HudMenu.this.look.u(32.0f);
            HudMenu.this.drawerButton(canvas, x + width - HudMenu.this.look.u(14.0f) - bw, y + HudMenu.this.look.u(9.0f), bw, HudMenu.this.look.u(34.0f), add, MenuLook.Kind.GREEN, "ea:" + this.module.id() + ":" + this.option.id, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    EntryList list = EntriesHead.this.state.entries(((EntriesHead)EntriesHead.this).option.id);
                    if (list.size() >= ((EntriesHead)EntriesHead.this).option.max) {
                        HudMenu.this.say(Lang.tr("menu.entries.full", ((EntriesHead)EntriesHead.this).option.max), System.currentTimeMillis());
                        return;
                    }
                    EntriesHead.this.state.set(((EntriesHead)EntriesHead.this).option.id, list.added());
                    HudMenu.this.hud.save();
                }
            });
        }
    }

    final class EntryItem
    extends DrawerItem {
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
            float total = HudMenu.this.look.u(44.0f) + HudMenu.this.look.u(8.0f);
            for (int i = 0; i < this.option.fields.size(); ++i) {
                HudOption.Field field = this.option.fields.get(i);
                if (field.kind == HudOption.Field.Kind.KEY) {
                    total += HudMenu.this.look.u(48.0f);
                    continue;
                }
                if (field.kind == HudOption.Field.Kind.LINE) {
                    total += HudMenu.this.look.u(76.0f);
                    continue;
                }
                total += HudMenu.this.look.u(42.0f) + HudMenu.this.multilineHeight(list.get(this.row, i));
            }
            return this.problem() == null ? total : total + HudMenu.this.look.u(20.0f);
        }

        @Override
        void draw(final HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            EntryList list = this.state.entries(this.option.id);
            String remove = Lang.tr("menu.entries.remove");
            float rw = Type.width(canvas, remove, Type.Face.BOLD, HudMenu.this.look.u(13.0f)) + HudMenu.this.look.u(28.0f);
            String title = this.label;
            for (int i = 0; i < this.option.fields.size(); ++i) {
                if (this.option.fields.get((int)i).kind != HudOption.Field.Kind.LINE || list.get(this.row, i).trim().isEmpty()) continue;
                title = this.label + " \u00b7 " + list.get(this.row, i).trim();
                break;
            }
            Type.draw(canvas, Type.fit(canvas, title, Type.Face.BOLD, HudMenu.this.look.u(14.0f), width - rw - HudMenu.this.look.u(40.0f)), x + HudMenu.this.look.u(14.0f), y + HudMenu.this.look.u(14.0f), Type.Face.BOLD, HudMenu.this.look.u(14.0f), -1183762);
            HudMenu.this.drawerButton(canvas, x + width - HudMenu.this.look.u(14.0f) - rw, y + HudMenu.this.look.u(6.0f), rw, HudMenu.this.look.u(30.0f), remove, MenuLook.Kind.DARK, "er:" + this.module.id() + ":" + this.option.id + ":" + this.row, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.endOptionText();
                    if (EntryItem.this.module.id().equals(HudMenu.this.capturing) && ((EntryItem)EntryItem.this).option.id.equals(HudMenu.this.capturingOption)) {
                        HudMenu.this.capturing = null;
                        HudMenu.this.capturingOption = null;
                    }
                    EntryItem.this.state.set(((EntryItem)EntryItem.this).option.id, EntryItem.this.state.entries(((EntryItem)EntryItem.this).option.id).removed(EntryItem.this.row));
                    HudMenu.this.hud.save();
                }
            });
            float cy = y + HudMenu.this.look.u(44.0f);
            for (int i = 0; i < this.option.fields.size(); ++i) {
                float fh;
                final int index = i;
                HudOption.Field field = this.option.fields.get(i);
                String fieldName = HudMenu.fieldLabel(this.module, this.option, field);
                String value = list.get(this.row, i);
                if (field.kind == HudOption.Field.Kind.KEY) {
                    Type.draw(canvas, fieldName, x + HudMenu.this.look.u(14.0f), cy + HudMenu.this.look.u(15.0f), Type.Face.REGULAR, HudMenu.this.look.u(13.0f), -1460801554);
                    String name = HudMenu.this.hud.keyName(value);
                    boolean waiting = HudMenu.this.capturingEntry(this.module.id(), this.option.id, this.row, i);
                    String key = waiting ? Lang.tr("menu.module.press_key") : (name == null ? Lang.tr("menu.module.no_key") : name);
                    float kw = Type.width(canvas, key, Type.Face.BOLD, HudMenu.this.look.u(13.0f)) + HudMenu.this.look.u(28.0f);
                    HudMenu.this.drawerButton(canvas, x + width - HudMenu.this.look.u(14.0f) - kw, cy + HudMenu.this.look.u(7.0f), kw, HudMenu.this.look.u(34.0f), key, waiting ? MenuLook.Kind.GREEN : MenuLook.Kind.DARK, "ek:" + this.option.id + ":" + this.row + ":" + i, mouseX, mouseY, now, new Runnable(){

                        @Override
                        public void run() {
                            HudMenu.this.capturing = EntryItem.this.module.id();
                            HudMenu.this.capturingOption = ((EntryItem)EntryItem.this).option.id;
                            HudMenu.this.capturingEntry = EntryItem.this.row;
                            HudMenu.this.capturingField = index;
                        }
                    });
                    cy += HudMenu.this.look.u(48.0f);
                    continue;
                }
                Type.draw(canvas, fieldName, x + HudMenu.this.look.u(14.0f), cy + HudMenu.this.look.u(4.0f), Type.Face.REGULAR, HudMenu.this.look.u(13.0f), -1460801554);
                float fx = x + HudMenu.this.look.u(14.0f);
                float fy = cy + HudMenu.this.look.u(26.0f);
                float fw = width - HudMenu.this.look.u(28.0f);
                boolean focused = HudMenu.this.optionText.on(this.module.id(), this.option.id, this.row, i);
                if (field.kind == HudOption.Field.Kind.LINES) {
                    fh = HudMenu.this.multilineHeight(value);
                    HudMenu.this.multilineField(canvas, fx, fy, fw, fh, value, Lang.tr("menu.entries.lines_empty"), focused, now);
                    cy += HudMenu.this.look.u(42.0f) + fh;
                } else {
                    fh = HudMenu.this.look.u(34.0f);
                    float room = fw - HudMenu.this.look.u(32.0f);
                    String shown = focused ? OptionText.tail(value, room, new OptionText.Measure(){

                        @Override
                        public float width(String part) {
                            return Type.width(canvas, part, Type.Face.REGULAR, HudMenu.this.look.u(14.0f));
                        }
                    }) : Type.fit(canvas, value, Type.Face.REGULAR, HudMenu.this.look.u(14.0f), room);
                    HudMenu.this.look.field(canvas, fx, fy, fw, fh, shown, Lang.tr("menu.module.text_empty"), focused, now);
                    if (focused && HudMenu.this.optionText.allSelected() && !shown.isEmpty()) {
                        HudMenu.this.selection(canvas, fx + HudMenu.this.look.u(14.0f), fy + (fh - HudMenu.this.look.u(14.0f) * 1.2f) / 2.0f, Type.width(canvas, shown, Type.Face.REGULAR, HudMenu.this.look.u(14.0f)), HudMenu.this.look.u(14.0f) * 1.2f);
                    }
                    cy += HudMenu.this.look.u(76.0f);
                }
                HudMenu.this.hits.add(Math.round(fx), Math.round(fy), Math.round(fw), Math.round(fh), new Runnable(){

                    @Override
                    public void run() {
                        HudMenu.this.optionText.begin(EntryItem.this.state, EntryItem.this.option, EntryItem.this.row, index);
                    }
                });
            }
            String problem = this.problem();
            if (problem != null) {
                Type.draw(canvas, Type.fit(canvas, problem, Type.Face.REGULAR, HudMenu.this.look.u(11.0f), width - HudMenu.this.look.u(28.0f)), x + HudMenu.this.look.u(14.0f), cy - HudMenu.this.look.u(8.0f), Type.Face.REGULAR, HudMenu.this.look.u(11.0f), -1750963);
            }
        }
    }

    final class EntriesHelp
    extends DrawerItem {
        private final HudOption.Entries option;

        EntriesHelp(HudOption.Entries option) {
            super(Lang.tr("menu.entries.help"));
            this.option = option;
        }

        private List<String> wrapped(HudCanvas canvas, float width) {
            ArrayList<String> out = new ArrayList<String>();
            for (String line : HudMenu.helpLines(this.option)) {
                out.addAll(HudMenu.wrapFace(canvas, line, width, HudMenu.this.look.u(12.0f), Type.Face.REGULAR));
            }
            return out;
        }

        @Override
        float height(HudCanvas canvas) {
            if (!HudMenu.this.entriesHelp || HudMenu.this.entriesHelpWidth <= 0.0f) {
                return HudMenu.this.look.u(48.0f);
            }
            return HudMenu.this.look.u(48.0f) + (float)this.wrapped(canvas, HudMenu.this.entriesHelpWidth).size() * HudMenu.this.look.u(17.0f) + HudMenu.this.look.u(10.0f);
        }

        @Override
        void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            this.label(canvas, x, y + HudMenu.this.look.u(15.0f));
            String toggle = HudMenu.this.entriesHelp ? Lang.tr("menu.entries.help_hide") : Lang.tr("menu.entries.help_show");
            float bw = Type.width(canvas, toggle, Type.Face.BOLD, HudMenu.this.look.u(13.0f)) + HudMenu.this.look.u(28.0f);
            Runnable flip = new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.entriesHelp = !HudMenu.this.entriesHelp;
                    if (HudMenu.this.entriesHelp) {
                        HudMenu.this.drawerScroll = Integer.MAX_VALUE;
                    }
                }
            };
            HudMenu.this.drawerButton(canvas, x + width - HudMenu.this.look.u(14.0f) - bw, y + HudMenu.this.look.u(7.0f), bw, HudMenu.this.look.u(34.0f), toggle, MenuLook.Kind.DARK, "eh:" + this.option.id, mouseX, mouseY, now, flip);
            if (!HudMenu.this.entriesHelp) {
                return;
            }
            float ly = y + HudMenu.this.look.u(48.0f);
            for (String line : this.wrapped(canvas, HudMenu.this.entriesHelpWidth)) {
                Type.draw(canvas, line, x + HudMenu.this.look.u(14.0f), ly, Type.Face.REGULAR, HudMenu.this.look.u(12.0f), -1460801554);
                ly += HudMenu.this.look.u(17.0f);
            }
        }
    }

    abstract class Row {
        final String label;

        Row(String label) {
            this.label = label;
        }

        void draw(HudCanvas canvas, Theme theme, int x, int y, int width, int mouseX, int mouseY, long now, boolean live) {
            HudMenu.this.staggerIn(canvas, theme, now);
            theme.label(canvas, HudMenu.fit(canvas, theme, this.label, (float)width * 0.45f, 9.0f), x, (float)y + 6.6f, 9.0f, false, theme.textColor());
            this.control(canvas, theme, x + width, y, Math.round((float)width * 0.5f), mouseX, mouseY, now, live);
            theme.divider(canvas, x, y + 24 - 1, width);
            HudMenu.this.staggerOut(canvas);
        }

        abstract void control(HudCanvas var1, Theme var2, int var3, int var4, int var5, int var6, int var7, long var8, boolean var10);
    }

    private final class Dropdown
    extends Popup {
        final int anchorX;
        final int anchorTop;
        final int anchorBottom;
        final int width;
        final List<String> labels;
        final int selected;
        final Pick pick;
        final boolean[] locked;

        Dropdown(int anchorX, int anchorTop, int anchorBottom, int width, List<String> labels, int selected, Pick pick) {
            this(anchorX, anchorTop, anchorBottom, width, labels, selected, null, pick);
        }

        Dropdown(int anchorX, int anchorTop, int anchorBottom, int width, List<String> labels, int selected, boolean[] locked, Pick pick) {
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
            return (float)this.anchorX + (float)this.width / 2.0f;
        }

        @Override
        float originY() {
            return this.anchorBottom;
        }

        @Override
        void render(HudCanvas canvas, Theme theme, int mouseX, int mouseY, long now) {
            int row = Math.max(18, HudMenu.this.look.ui(34.0f));
            int pad = HudMenu.this.look.ui(6.0f);
            int height = this.labels.size() * row + pad * 2;
            int x = Math.max(4, Math.min(this.anchorX, HudMenu.this.screenWidth - this.width - 4));
            int y = this.anchorBottom + HudMenu.this.look.ui(6.0f);
            if (y + height > HudMenu.this.screenHeight - 4) {
                y = Math.max(4, this.anchorTop - HudMenu.this.look.ui(6.0f) - height);
            }
            HudMenu.this.look.popup(canvas, x, y, this.width, height);
            int rowX = x + pad;
            int rowW = this.width - pad * 2;
            int rowY = y + pad;
            float size = HudMenu.this.look.u(13.0f);
            int i = 0;
            while (i < this.labels.size()) {
                boolean chosen = i == this.selected;
                boolean over = Hits.over(mouseX, mouseY, rowX, rowY, rowW, row);
                float lit = HudMenu.this.hover("dd:" + i, over, now);
                HudMenu.this.look.popupRow(canvas, rowX, rowY, rowW, row, chosen, lit);
                float check = chosen ? HudMenu.this.look.u(26.0f) : 0.0f;
                final boolean paid = this.locked != null && i < this.locked.length && this.locked[i];
                float markH = HudMenu.this.look.u(12.0f);
                float mark = paid ? PlusMark.width(markH) + HudMenu.this.look.u(8.0f) : 0.0f;
                int ink = chosen ? MenuLook.ON_ACCENT : HudMenu.mix(-1460801554, -1183762, lit);
                Type.draw(canvas, HudMenu.fitBold(canvas, this.labels.get(i), (float)rowW - HudMenu.this.look.u(24.0f) - check - mark, size), (float)rowX + HudMenu.this.look.u(12.0f), (float)rowY + ((float)row - size * 1.2f) / 2.0f, Type.Face.BOLD, size, ink);
                if (paid) {
                    PlusMark.draw(canvas, (float)(rowX + rowW) - HudMenu.this.look.u(12.0f) - check - PlusMark.width(markH), (float)rowY + ((float)row - markH) / 2.0f, markH, false);
                }
                if (chosen) {
                    PxArt.icon(canvas, "check", (float)(rowX + rowW) - HudMenu.this.look.u(28.0f), (float)rowY + ((float)row - HudMenu.this.look.u(16.0f)) / 2.0f, HudMenu.this.look.u(16.0f), true, MenuLook.ON_ACCENT);
                }
                final int index = i++;
                HudMenu.this.hits.add(rowX, rowY, rowW, row, new Runnable(){

                    @Override
                    public void run() {
                        HudMenu.this.popup(null);
                        if (paid) {
                            HudMenu.this.say(Lang.tr("menu.module.mode_plus"), System.currentTimeMillis());
                            return;
                        }
                        Dropdown.this.pick.pick(index);
                        HudMenu.this.hud.save();
                    }
                });
                rowY += row;
            }
        }
    }

    private final class ColorPicker
    extends Popup {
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
            return this.alpha << 24 | Color.HSBtoRGB(this.hue, this.saturation, this.brightness) & 0xFFFFFF;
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
            canvas.fill(svX, svY, svX + svWidth, svY + 90, 0xFF000000 | Color.HSBtoRGB(this.hue, 1.0f, 1.0f));
            Gfx.image(canvas, "sv.white", WHITE_FADE, 256, 1, svX, svY, svWidth, 90.0f);
            Gfx.image(canvas, "sv.black", BLACK_FADE, 1, 256, svX, svY, svWidth, 90.0f);
            int copyX = x + width - pad - icon;
            int pasteX = copyX - icon - 3;
            int iconY = svY + 90 + 6 + 8 + 8;
            HudMenu.this.pickerButton(canvas, theme, copyX, iconY - 1, icon, 57506, mouseX, mouseY, now);
            HudMenu.this.pickerButton(canvas, theme, pasteX, iconY - 1, icon, 58348, mouseX, mouseY, now);
            this.pendingCopy = new int[]{copyX, pasteX, iconY - 1};
            float markX = (float)svX + this.saturation * (float)svWidth;
            float markY = (float)svY + (1.0f - this.brightness) * 90.0f;
            Gfx.outline(canvas, markX - 3.0f, markY - 3.0f, 6.0f, 6.0f, 3.0f, 1.0f, -1);
            int hueY = svY + 90 + 6;
            if (!Gfx.image(canvas, "hue", HudMenu.hueBar(), 360, 1, svX, hueY, svWidth, 8.0f)) {
                for (int i = 0; i < svWidth; ++i) {
                    canvas.fill(svX + i, hueY, svX + i + 1, hueY + 8, 0xFF000000 | Color.HSBtoRGB((float)i / (float)svWidth, 1.0f, 1.0f));
                }
            }
            float hueMark = (float)svX + this.hue * (float)svWidth;
            Gfx.roundRect(canvas, hueMark - 1.5f, (float)hueY - 1.5f, 3.0f, 11.0f, 1.5f, -1);
            int rowY = hueY + 8 + 8;
            theme.swatch(canvas, svX, rowY + 1, 12, this.color(), true);
            float hexSize = HudMenu.this.look.u(13.0f);
            Type.draw(canvas, String.format(Locale.ROOT, "#%06X", this.color() & 0xFFFFFF), svX + 18, (float)rowY + (14.0f - hexSize * 1.2f) / 2.0f, Type.Face.BOLD, hexSize, -1183762);
            HudMenu.this.hits.add(x, y, width, height, new Runnable(){

                @Override
                public void run() {
                }
            });
            if (this.pendingCopy != null) {
                HudMenu.this.hits.add(this.pendingCopy[0], this.pendingCopy[2], icon, icon, new Runnable(){

                    @Override
                    public void run() {
                        copiedColor = ColorPicker.this.color();
                        HudMenu.this.say(Lang.tr("menu.color.copied"), System.currentTimeMillis());
                    }
                });
                HudMenu.this.hits.add(this.pendingCopy[1], this.pendingCopy[2], icon, icon, new Runnable(){

                    @Override
                    public void run() {
                        if (copiedColor == null) {
                            HudMenu.this.say(Lang.tr("menu.color.copy_first"), System.currentTimeMillis());
                            return;
                        }
                        int value = copiedColor;
                        float[] hsb = Color.RGBtoHSB(value >> 16 & 0xFF, value >> 8 & 0xFF, value & 0xFF, null);
                        ColorPicker.this.hue = hsb[0];
                        ColorPicker.this.saturation = hsb[1];
                        ColorPicker.this.brightness = hsb[2];
                        ColorPicker.this.apply();
                        HudMenu.this.hud.save();
                    }
                });
            }
            HudMenu.this.hits.add(svX - 2, svY - 2, svWidth + 4, 94, new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.dragger = new Dragger(){

                        @Override
                        public void at(int px, int py) {
                            ColorPicker.this.saturation = HudMenu.clamp01((float)(px - svX) / (float)svWidth);
                            ColorPicker.this.brightness = 1.0f - HudMenu.clamp01((float)(py - svY) / 90.0f);
                            ColorPicker.this.apply();
                        }
                    };
                    HudMenu.this.dragger.at(HudMenu.this.lastMouseX, HudMenu.this.lastMouseY);
                }
            });
            HudMenu.this.hits.add(svX - 2, hueY - 3, svWidth + 4, 14, new Runnable(){

                @Override
                public void run() {
                    HudMenu.this.dragger = new Dragger(){

                        @Override
                        public void at(int px, int py) {
                            ColorPicker.this.hue = Math.min(0.999f, HudMenu.clamp01((float)(px - svX) / (float)svWidth));
                            ColorPicker.this.apply();
                        }
                    };
                    HudMenu.this.dragger.at(HudMenu.this.lastMouseX, HudMenu.this.lastMouseY);
                }
            });
        }
    }

    abstract class ActionItem
    extends DrawerItem {
        final String action;

        ActionItem(String label, String action) {
            super(label);
            this.action = action;
        }

        abstract void run();

        @Override
        float height(HudCanvas canvas) {
            return HudMenu.this.look.u(52.0f);
        }

        @Override
        void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            this.label(canvas, x, y + HudMenu.this.look.u(17.0f));
            float bw = Type.width(canvas, this.action, Type.Face.BOLD, HudMenu.this.look.u(13.0f)) + HudMenu.this.look.u(32.0f);
            HudMenu.this.drawerButton(canvas, x + width - HudMenu.this.look.u(14.0f) - bw, y + HudMenu.this.look.u(9.0f), bw, HudMenu.this.look.u(34.0f), this.action, MenuLook.Kind.DARK, "act:" + this.label, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    ActionItem.this.run();
                }
            });
        }
    }

    abstract class RangeItem
    extends DrawerItem {
        final Slider slider;

        RangeItem(String label, String key) {
            super(label);
            this.slider = new Slider(key){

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
            return HudMenu.this.look.u(59.0f);
        }

        @Override
        void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            this.label(canvas, x, y + HudMenu.this.look.u(12.0f));
            this.value(canvas, this.text(), x, y + HudMenu.this.look.u(12.0f), width);
            HudMenu.this.track(canvas, x + HudMenu.this.look.u(14.0f), y + HudMenu.this.look.u(39.0f), width - HudMenu.this.look.u(28.0f), this.fraction(), this.slider, true, now);
        }
    }

    abstract class ChoiceItem
    extends DrawerItem {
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
            return HudMenu.this.look.u(12.0f);
        }

        private float markRoom(int index) {
            return this.locked(index) ? 2.0f * (PlusMark.width(this.markHeight()) + HudMenu.this.look.u(6.0f)) : 0.0f;
        }

        private List<float[]> place(HudCanvas canvas, float width) {
            ArrayList<float[]> out = new ArrayList<float[]>();
            float cx = 0.0f;
            float cy = 0.0f;
            float room = width - HudMenu.this.look.u(28.0f);
            for (int index = 0; index < this.labels.size(); ++index) {
                String each = this.labels.get(index);
                float cw = Math.max(HudMenu.this.look.u(84.0f), Type.width(canvas, each, Type.Face.BOLD, HudMenu.this.look.u(13.0f)) + HudMenu.this.look.u(32.0f) + this.markRoom(index));
                if (cx > 0.0f && cx + cw > room) {
                    cx = 0.0f;
                    cy += HudMenu.this.look.u(40.0f);
                }
                out.add(new float[]{cx, cy, cw});
                cx += cw + HudMenu.this.look.u(6.0f);
            }
            return out;
        }

        @Override
        float height(HudCanvas canvas) {
            List<float[]> spots = this.place(canvas, HudMenu.this.look.u(385.0f));
            float rows = spots.isEmpty() ? 0.0f : spots.get(spots.size() - 1)[1];
            return HudMenu.this.look.u(87.0f) + rows;
        }

        @Override
        void draw(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
            this.label(canvas, x, y + HudMenu.this.look.u(12.0f));
            List<float[]> spots = this.place(canvas, width);
            int current = this.current();
            int i = 0;
            while (i < this.labels.size()) {
                float[] spot = spots.get(i);
                float cx = x + HudMenu.this.look.u(14.0f) + spot[0];
                float cy = y + HudMenu.this.look.u(39.0f) + spot[1];
                boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(cy), Math.round(spot[2]), HudMenu.this.look.ui(34.0f));
                float lit = HudMenu.this.hover("ch:" + this.label + ":" + i, over, now);
                if (i == current) {
                    HudMenu.this.look.button(canvas, cx, cy, spot[2], HudMenu.this.look.u(34.0f), this.labels.get(i), MenuLook.Kind.GREEN, lit, false, HudMenu.this.look.u(13.0f));
                } else if (((HudMenu)HudMenu.this).look.modern) {
                    HudMenu.this.look.button(canvas, cx, cy, spot[2], HudMenu.this.look.u(34.0f), this.labels.get(i), MenuLook.Kind.DARK, lit, false, HudMenu.this.look.u(13.0f));
                } else {
                    int fill = MenuLook.mix(-12960702, -12302771, lit);
                    Px.bevel(canvas, cx, cy, spot[2], HudMenu.this.look.u(34.0f), HudMenu.this.look.u(4.0f), fill, 0x1FFFFFFF, HudMenu.this.look.u(2.0f), 0x66000000, HudMenu.this.look.u(4.0f));
                    float tw = Type.width(canvas, this.labels.get(i), Type.Face.BOLD, HudMenu.this.look.u(13.0f));
                    Type.draw(canvas, this.labels.get(i), cx + (spot[2] - tw) / 2.0f, cy + (HudMenu.this.look.u(34.0f) - HudMenu.this.look.u(13.0f) * 1.2f) / 2.0f - HudMenu.this.look.u(1.0f), Type.Face.BOLD, HudMenu.this.look.u(13.0f), -1183762);
                }
                if (this.locked(i)) {
                    PlusMark.draw(canvas, cx + spot[2] - HudMenu.this.look.u(8.0f) - PlusMark.width(this.markHeight()), cy + (HudMenu.this.look.u(34.0f) - this.markHeight()) / 2.0f, this.markHeight(), false);
                }
                final int index = i++;
                HudMenu.this.hits.add(Math.round(cx), Math.round(cy), Math.round(spot[2]), HudMenu.this.look.ui(34.0f), new Runnable(){

                    @Override
                    public void run() {
                        ChoiceItem.this.pick(index);
                    }
                });
            }
        }
    }
}

