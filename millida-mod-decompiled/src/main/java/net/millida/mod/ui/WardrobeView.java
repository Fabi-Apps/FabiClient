/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.class_1074
 *  net.minecraft.class_2960
 */
package net.millida.mod.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.millida.core.MillidaCore;
import net.millida.core.MillidaSettings;
import net.millida.core.cosmetics.CosmeticItem;
import net.millida.core.cosmetics.CosmeticSlot;
import net.millida.core.cosmetics.CosmeticVariant;
import net.millida.core.cosmetics.CosmeticVisibility;
import net.millida.core.cosmetics.EquippedCosmetic;
import net.millida.core.cosmetics.Wardrobe;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.view.WardrobeLook;
import net.millida.core.menu.SignIn;
import net.millida.core.skin.SkinTexture;
import net.millida.core.sound.UiSounds;
import net.millida.core.wardrobe.AccountWardrobe;
import net.millida.core.wardrobe.AccountWardrobeService;
import net.millida.core.wardrobe.DragTurn;
import net.millida.core.wardrobe.Outfits;
import net.millida.core.wardrobe.PixelArt;
import net.millida.core.wardrobe.Rarity;
import net.millida.core.wardrobe.StageBackdrop;
import net.millida.core.wardrobe.WardrobeSections;
import net.millida.mod.Millida;
import net.millida.mod.ui.EmoteWheel;
import net.millida.mod.ui.Paint;
import net.millida.mod.ui.SlotIcons;
import net.millida.mod.ui.Ui;
import net.minecraft.class_1074;
import net.minecraft.class_2960;

public final class WardrobeView {
    public static final int ACCENT = Ui.ACCENT;
    private static final float PAD = 16.0f;
    private static final float GAP = 16.0f;
    private static final float TOP_BAR = 44.0f;
    private static final float TAB_HEIGHT = 82.0f;
    private static final float TAB_MIN = 64.0f;
    private static final float TAB_GAP = 6.0f;
    private static final float BAR = 36.0f;
    private static final float TILE_MIN = 156.0f;
    private static final float TILE_GAP = 10.0f;
    private static final float ART = 128.0f;
    private static final float ROW = 40.0f;
    private static final float SCROLL_STEP = 60.0f;
    private static final float CELL = 10.0f;
    private static final long TOAST_MS = 3500L;
    private static final float ZOOM_LEAST = 0.6f;
    private static final float ZOOM_MOST = 3.0f;
    private static final float ZOOM_STEP = 1.15f;
    private static final String SKINS_URL = "https://fabiapps.us.ci/skins";
    private static float previewZoom = 1.0f;
    private final Wardrobe wardrobe;
    private final List<Hit> hits = new ArrayList<Hit>();
    private final Map<String, String> chipBy = new HashMap<String, String>();
    private final Map<String, Object> artCache = new HashMap<String, Object>();
    private final Map<String, Long> artAsked = new HashMap<String, Long>();
    private String section = "head";
    private boolean mineOnly;
    private Runnable onBack;
    private boolean embedded;
    private String search = "";
    private boolean searchFocused;
    private float scroll;
    private float maxScroll;
    private float fittingScroll;
    private float fittingOverflow;
    private float[] fittingBox;
    private float[] scrollBar;
    private boolean draggingBar;
    private float previewYaw;
    private float previewPitch;
    private float turnLimit = 180.0f;
    private boolean turning;
    private float lastTurnX;
    private float lastTurnY;
    private int[] stage;
    private int[] firstTile;
    private boolean confirming;
    private boolean settingsOpen;
    private CosmeticItem placing;
    private AccountWardrobe.Cape capeInfo;
    private String renaming;
    private String draft = "";
    private boolean buying;
    private volatile String pendingLink;
    private volatile String pendingToast;
    private volatile boolean pendingToastError;
    private volatile boolean pendingEquip;
    private String toast = "";
    private boolean toastError;
    private long toastUntil;
    private Ui last;
    private List<CosmeticItem> frameCatalog = new ArrayList<CosmeticItem>();
    private String backdropKey;
    private int[] backdropColors;
    private Object backdropTexture;
    private boolean backdropUploaded;
    private static final String[] RARITY_KEYS = new String[]{"common", "uncommon", "rare", "epic", "legendary", "mythic", "relic"};
    private static final String[] RARITY_NAMES = new String[]{"\u041e\u0431\u044b\u0447\u043d\u0430\u044f", "\u041d\u0435\u043e\u0431\u044b\u0447\u043d\u0430\u044f", "\u0420\u0435\u0434\u043a\u0430\u044f", "\u042d\u043f\u0438\u0447\u0435\u0441\u043a\u0430\u044f", "\u041b\u0435\u0433\u0435\u043d\u0434\u0430\u0440\u043d\u0430\u044f", "\u041c\u0438\u0444\u0438\u0447\u0435\u0441\u043a\u0430\u044f", "\u0420\u0435\u043b\u0438\u043a\u0432\u0438\u044f"};
    private static final long ART_WAIT_MS = 8000L;

    public WardrobeView(Wardrobe wardrobe) {
        this.wardrobe = wardrobe;
        CosmeticVisibility.get().dressing(true);
        wardrobe.onTrouble(new Wardrobe.Trouble(){

            @Override
            public void saveFailed() {
                WardrobeView.this.toastLater(WardrobeView.t("millida.wardrobe.save_failed", "\u041d\u0430\u0440\u044f\u0434 \u043d\u0435 \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u043b\u0441\u044f \u2014 \u043f\u0440\u043e\u0432\u0435\u0440\u044c \u0432\u0445\u043e\u0434 \u0447\u0435\u0440\u0435\u0437 \u043b\u0430\u0443\u043d\u0447\u0435\u0440 FabiClient", new Object[0]), true);
            }
        });
        if (EmoteWheel.pending() >= 0) {
            this.section = "emote";
            this.chipBy.put("emote", "EMOTE");
        }
        if (Millida.settings().hasToken()) {
            Millida.core().account().refresh();
        }
    }

    public Wardrobe wardrobe() {
        return this.wardrobe;
    }

    public void close() {
        CosmeticVisibility.get().dressing(false);
        this.wardrobe.clearFitting();
        EmoteWheel.pendingDone();
    }

    public float yaw() {
        return this.previewYaw;
    }

    public float pitch() {
        return this.previewPitch;
    }

    public float zoom() {
        return previewZoom;
    }

    public void limitTurn(float degrees) {
        this.turnLimit = degrees;
        this.previewYaw = DragTurn.limit(this.previewYaw, this.turnLimit);
    }

    public void pickSlot(CosmeticSlot candidate) {
        WardrobeSections.Section target;
        List<WardrobeSections.Section> tabs = WardrobeSections.tabs(Millida.core().catalog().all());
        WardrobeSections.Section section = target = candidate == null ? WardrobeView.firstCosmetic(tabs) : WardrobeSections.sectionOf(tabs, candidate);
        if (target == null) {
            return;
        }
        this.section = target.key();
        WardrobeSections.Chip chip = WardrobeSections.chipOf(target, candidate);
        if (chip != null) {
            this.chipBy.put(this.section, chip.key());
        }
        this.search = "";
        this.scroll = 0.0f;
    }

    private static WardrobeSections.Section firstCosmetic(List<WardrobeSections.Section> tabs) {
        for (WardrobeSections.Section candidate : tabs) {
            if (candidate.kind() != WardrobeSections.Kind.COSMETICS) continue;
            return candidate;
        }
        return null;
    }

    public int[] scrollBar() {
        Ui ui = this.last;
        if (this.scrollBar == null || ui == null) {
            return null;
        }
        return new int[]{ui.px(this.scrollBar[0]), ui.px(this.scrollBar[1]), ui.px(this.scrollBar[2]), ui.px(this.scrollBar[3]), ui.px(this.scrollBar[4])};
    }

    public float scrolled() {
        return this.scroll;
    }

    public int[] firstTile() {
        return this.firstTile;
    }

    public int[] stage() {
        return this.confirming || this.capeInfo != null || this.placing != null || this.settingsOpen ? null : this.stage;
    }

    public void render(Paint paint, int realWidth, int realHeight, int realMouseX, int realMouseY) {
        this.render(paint, realWidth, realHeight, realMouseX, realMouseY, Ui.baseUnit(realHeight));
    }

    void render(Paint paint, int realWidth, int realHeight, int realMouseX, int realMouseY, float unit) {
        Ui ui;
        this.last = ui = new Ui(paint, realWidth, realHeight, realMouseX, realMouseY, unit);
        this.hits.clear();
        this.firstTile = null;
        this.wardrobe.tickFitting();
        this.takePending(paint);
        this.frameCatalog = Millida.core().catalog().all();
        if (this.embedded) {
            this.renderEmbedded(ui);
            this.renderOverlays(ui);
            return;
        }
        ui.rect(0.0f, 0.0f, ui.width, ui.height, Ui.BG);
        float leftWidth = Math.max(300.0f, Math.min(520.0f, (ui.width - 32.0f - 16.0f) * 0.36f));
        float right = 16.0f + leftWidth + 16.0f;
        float rightWidth = ui.width - right - 16.0f;
        float top = 72.0f;
        float bottom = ui.height - 16.0f;
        List<WardrobeSections.Section> tabs = WardrobeSections.tabs(this.frameCatalog);
        WardrobeSections.Section current = WardrobeSections.byKey(tabs, this.section);
        if (current == null) {
            current = WardrobeView.firstCosmetic(tabs) != null ? WardrobeView.firstCosmetic(tabs) : WardrobeSections.LOOKS;
            this.section = current.key();
        }
        float barY = top + 82.0f + 10.0f;
        float gridTop = barY + 36.0f + 12.0f;
        this.renderGrid(ui, current, right, gridTop, rightWidth, bottom - gridTop);
        ui.rect(right - 1.0f, 0.0f, rightWidth + 2.0f, gridTop, Ui.BG);
        ui.rect(right - 1.0f, bottom, rightWidth + 2.0f, 16.0f, Ui.BG);
        this.renderTopBar(ui, right, rightWidth);
        this.renderTabs(ui, tabs, current, right, top, rightWidth);
        this.renderBar(ui, current, right, barY, rightWidth);
        this.renderLeft(ui, 16.0f, top, leftWidth, bottom - top);
        this.renderOverlays(ui);
    }

    private void renderOverlays(Ui ui) {
        this.renderToast(ui);
        if (this.placing != null) {
            this.renderPlacing(ui);
        }
        if (this.capeInfo != null) {
            this.renderCapeInfo(ui);
        }
        if (this.confirming) {
            this.renderConfirm(ui);
        }
        if (this.settingsOpen) {
            this.renderSettings(ui);
        }
    }

    private WardrobeLook look(Ui ui) {
        return WardrobeLook.of(ui.k / (float)Math.max(1, ui.paint.guiScale()), ui.theme.id());
    }

    private void renderEmbedded(Ui ui) {
        WardrobeLook look = this.look(ui);
        int mask = look.background();
        ArrayList<WardrobeSections.Section> tabs = new ArrayList<WardrobeSections.Section>();
        for (WardrobeSections.Section candidate : WardrobeSections.tabs(this.frameCatalog)) {
            if (candidate.kind() != WardrobeSections.Kind.CAPES && candidate.kind() != WardrobeSections.Kind.COSMETICS) continue;
            tabs.add(candidate);
        }
        WardrobeSections.Section current = WardrobeSections.byKey(tabs, this.section);
        if (current == null) {
            current = WardrobeView.firstCosmetic(tabs) != null ? WardrobeView.firstCosmetic(tabs) : WardrobeSections.CAPES;
            this.section = current.key();
        }
        float right = 354.0f;
        float rightWidth = ui.width - right;
        float gridTop = 154.0f;
        float bottom = ui.height;
        this.renderEmbeddedGrid(ui, look, current, right, gridTop, rightWidth - 12.0f, bottom - gridTop);
        ui.rect(right - 1.0f, 0.0f, rightWidth + 2.0f, gridTop, mask);
        ui.enterGui();
        float w = (rightWidth - 8.0f * (float)(tabs.size() - 1)) / (float)tabs.size();
        float cursor = right;
        for (WardrobeSections.Section candidate : tabs) {
            String name = WardrobeView.t("millida.wardrobe.section." + candidate.key(), candidate.name(), new Object[0]);
            boolean on = candidate.key().equals(current.key());
            look.sectionTab(ui.paint, ui.gui(cursor), ui.gui(0.0f), ui.gui(cursor + w) - ui.gui(cursor), ui.gui(92.0f), name, candidate.icon(), on, this.overlayFree() && ui.over(cursor, 0.0f, w, 92.0f));
            this.hits.add(new Hit(cursor, 0.0f, w, 92.0f, () -> this.pickSection(candidate.key())));
            cursor += w + 8.0f;
        }
        this.renderEmbeddedChips(ui, look, current, right, 104.0f, rightWidth);
        ui.leaveGui();
        this.renderLeft(ui, 0.0f, 0.0f, 340.0f, ui.height);
    }

    private float embeddedChip(Ui ui, WardrobeLook look, float x, float y, String label, String count, boolean on, Runnable action) {
        float w = ui.units(Math.round(look.chipWidth(ui.paint, label, count) * (float)ui.paint.guiScale()));
        boolean hover = this.overlayFree() && ui.over(x, y, w, 34.0f);
        look.chip(ui.paint, ui.gui(x), ui.gui(y), label, count, on, hover ? 1.0f : 0.0f);
        this.hits.add(new Hit(x, y, w, 34.0f, action));
        return w;
    }

    private void renderEmbeddedChips(Ui ui, WardrobeLook look, WardrobeSections.Section current, float x, float y, float width) {
        String count;
        WardrobeSections.Chip chip;
        String name;
        float w;
        float searchW;
        float h = 34.0f;
        float end = x + width - h;
        look.iconButton(ui.paint, ui.gui(end), ui.gui(y), ui.gui(end + h) - ui.gui(end), "settings", this.overlayFree() && ui.over(end, y, h, h) ? 1.0f : 0.0f);
        this.hits.add(new Hit(end, y, h, h, () -> {
            this.settingsOpen = true;
        }));
        String all = WardrobeView.t("millida.wardrobe.all", "\u0412\u0441\u0435", new Object[0]);
        String mine = WardrobeView.t("millida.wardrobe.mine", "\u041c\u043e\u0438", new Object[0]);
        float mineW = ui.units(Math.round(look.chipWidth(ui.paint, mine, null) * (float)ui.paint.guiScale()));
        float allW = ui.units(Math.round(look.chipWidth(ui.paint, all, null) * (float)ui.paint.guiScale()));
        this.embeddedChip(ui, look, end -= 8.0f + mineW, y, mine, null, this.mineOnly, () -> {
            this.mineOnly = true;
            this.scroll = 0.0f;
        });
        this.embeddedChip(ui, look, end -= 6.0f + allW, y, all, null, !this.mineOnly, () -> {
            this.mineOnly = false;
            this.scroll = 0.0f;
        });
        if (this.canTakeOff(current)) {
            String off = WardrobeView.t("millida.wardrobe.take_off", "\u0421\u043d\u044f\u0442\u044c", new Object[0]);
            float offW = ui.units(Math.round(look.chipWidth(ui.paint, off, null) * (float)ui.paint.guiScale()));
            this.embeddedChip(ui, look, end -= 8.0f + offW, y, off, null, false, () -> this.takeOff(current));
        }
        float f = searchW = this.embedded ? 0.0f : Math.min(220.0f, (end - x) * 0.4f);
        if (searchW >= 140.0f) {
            float fieldY = y + (h - 40.0f) / 2.0f;
            ui.leaveGui();
            ui.input(end -= 8.0f + searchW, fieldY, searchW, this.search, WardrobeView.t("millida.wardrobe.search", "\u041f\u043e\u0438\u0441\u043a \u043f\u043e \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u044e\u2026", new Object[0]), this.searchFocused);
            ui.enterGui();
            this.hits.add(new Hit(end, fieldY, searchW, 40.0f, () -> {
                this.searchFocused = true;
            }));
        }
        float room = end - 12.0f - x;
        if (!this.search.trim().isEmpty()) {
            ui.leaveGui();
            ui.textMiddle(ui.trim(WardrobeView.t("millida.wardrobe.found", "\u041d\u0430\u0439\u0434\u0435\u043d\u043e \u043f\u043e \u0437\u0430\u043f\u0440\u043e\u0441\u0443 \u00ab%s\u00bb", this.search.trim()), room, true), x, y + h / 2.0f, Ui.FG, true);
            ui.enterGui();
            return;
        }
        List<WardrobeSections.Chip> chips = current.chips();
        if (chips.size() < 2) {
            return;
        }
        WardrobeSections.Chip active = current.chip(this.chipBy.get(current.key()));
        float cursor = x;
        Iterator<WardrobeSections.Chip> iterator = chips.iterator();
        while (iterator.hasNext() && !(cursor + (w = ui.units(Math.round(look.chipWidth(ui.paint, name = WardrobeView.t("millida.wardrobe.chip." + (chip = iterator.next()).key(), chip.name(), new Object[0]), count = String.valueOf(WardrobeSections.count(this.frameCatalog, chip, this.mineOnly, this::owned))) * (float)ui.paint.guiScale()))) > x + room)) {
            WardrobeSections.Chip chosen = chip;
            cursor += this.embeddedChip(ui, look, cursor, y, name, count, chip == active, () -> {
                this.chipBy.put(current.key(), chosen.key());
                this.scroll = 0.0f;
            }) + 6.0f;
        }
    }

    private void renderEmbeddedGrid(Ui ui, WardrobeLook look, WardrobeSections.Section current, float left, float top, float width, float height) {
        List<Card> cards = this.cards(current);
        Grid grid = new Grid(left, top, width, height, 158.0f, 5, 10.0f);
        if (cards.isEmpty()) {
            this.maxScroll = 0.0f;
            this.scrollBar = null;
            this.renderNothing(ui, current, left, top, width);
            return;
        }
        float content = grid.content(cards.size());
        this.maxScroll = Math.max(0.0f, content - height);
        this.scroll = Math.max(0.0f, Math.min(this.scroll, this.maxScroll));
        for (int i = 0; i < cards.size(); ++i) {
            float ty = grid.y(i, this.scroll);
            if (!(ty + grid.tileHeight >= top) || !(ty < top + height)) continue;
            Card card = cards.get(i);
            if (card.item != null && card.click == null) {
                this.describe(card, card.item);
            }
            this.renderEmbeddedCard(ui, look, card, grid.x(i), ty, grid.tile, grid.tileHeight, top, top + height);
        }
        if (this.maxScroll > 0.0f) {
            float thumb = Math.max(30.0f, height * height / content);
            float at = top + (height - thumb) * (this.scroll / this.maxScroll);
            ui.enterGui();
            look.scrollbar(ui.paint, ui.gui(left + width + 4.0f), ui.gui(top), ui.gui(top + height) - ui.gui(top), ui.gui(at), ui.gui(at + thumb) - ui.gui(at));
            ui.leaveGui();
            this.scrollBar = new float[]{left + width + 2.0f, top, 10.0f, height, thumb};
        } else {
            this.scrollBar = null;
        }
    }

    private static String rarityName(Rarity rarity) {
        int at = rarity.ordinal();
        return WardrobeView.t("millida.wardrobe.rarity." + RARITY_KEYS[at], RARITY_NAMES[at], new Object[0]);
    }

    private void renderEmbeddedCard(Ui ui, WardrobeLook look, Card card, float x, float y, float w, float h, float clipTop, float clipBottom) {
        boolean hover = this.overlayFree() && ui.over(x, y, w, h) && ui.mouseY >= clipTop && ui.mouseY < clipBottom;
        int rarityColor = card.rarity != null ? card.rarity.color() : Rarity.COMMON.color();
        boolean worn = card.on;
        ui.enterGui();
        look.cardPlate(ui.paint, ui.gui(x), ui.gui(y), ui.gui(x + w) - ui.gui(x), ui.gui(y + h) - ui.gui(y), rarityColor, worn, hover);
        ui.leaveGui();
        if (card.trying) {
            ui.ring(x + 2.0f, y + 2.0f, w - 4.0f, h - 4.0f, 4.0f, Math.max(1, ui.px(2.0f)), Rarity.RARE.color());
        }
        float artTop = y + 10.0f;
        float artH = 100.0f;
        float side = Math.min(w - 20.0f, artH);
        if (card.collage != null && !card.collage.isEmpty()) {
            float cell = side / 2.0f - 2.0f;
            for (int i = 0; i < card.collage.size(); ++i) {
                ui.imageEdged(card.collage.get(i), x + (w - side) / 2.0f + (float)(i % 2) * (cell + 4.0f), artTop + (float)(i / 2) * (cell + 4.0f), cell);
            }
        } else if (card.art != null && card.aspect != 1.0f) {
            float drawW = Math.min(w - 20.0f, (artH - 8.0f) * card.aspect);
            float drawH = drawW / card.aspect;
            ui.image(card.art, x + (w - drawW) / 2.0f, artTop + (artH - drawH) / 2.0f, drawW, drawH);
        } else if (card.art != null) {
            ui.imageEdged(card.art, x + (w - side) / 2.0f, artTop + (artH - side) / 2.0f, side);
        } else if (card.artPending || card.loading) {
            ui.spinner(x + w / 2.0f, artTop + artH / 2.0f, 9.0f);
        } else if (PixelArt.has(card.fallbackIcon)) {
            ui.pixel(card.fallbackIcon, x + (w - 40.0f) / 2.0f, artTop + (artH - 40.0f) / 2.0f, 40.0f, Ui.FG_FAINT);
        }
        String price = card.price > 0 ? String.valueOf(card.price) : null;
        String status = worn ? null : card.status;
        ui.enterGui();
        look.cardInfo(ui.paint, ui.gui(x), ui.gui(y), ui.gui(x + w) - ui.gui(x), ui.gui(y + h) - ui.gui(y), ui.gui(artTop + artH), card.rarity == null ? null : WardrobeView.rarityName(card.rarity), rarityColor, card.name, price, status, card.statusColor, card.locked, worn ? WardrobeView.t("millida.wardrobe.worn_status", "\u041d\u0430\u0434\u0435\u0442\u043e", new Object[0]) : null);
        ui.leaveGui();
        if (card.badge != null) {
            float size = 22.0f;
            float bx = x + w - size - 6.0f;
            float by = y + h - size - 8.0f;
            boolean placed = !"+".equals(card.badge);
            ui.round(bx, by, size, size, 3.0f, placed ? Ui.ACCENT : Ui.INSET);
            if (placed) {
                ui.textMiddle(card.badge, bx + (size - ui.textWidth(card.badge, true)) / 2.0f, by + size / 2.0f, Ui.ON_ACCENT, true);
            } else {
                ui.pixel("plus", bx + 3.0f, by + 3.0f, 16.0f, Ui.FG_SUBTLE);
            }
            if (by >= clipTop && by + size <= clipBottom) {
                this.hits.add(new Hit(bx, by, size, size, card.badgeClick));
            }
        }
        if (this.firstTile == null && y >= clipTop) {
            this.firstTile = new int[]{ui.px(x + w / 2.0f), ui.px(y + h / 2.0f)};
        }
        float hitTop = Math.max(y, clipTop);
        float hitBottom = Math.min(y + h, clipBottom);
        if (hitBottom > hitTop && card.click != null) {
            this.hits.add(new Hit(x, hitTop, w, hitBottom - hitTop, card.click));
        }
    }

    private void renderTopBar(Ui ui, float right, float rightWidth) {
        float titleX = 16.0f;
        if (!this.embedded) {
            String label = WardrobeView.t("millida.wardrobe.back", "\u041d\u0430\u0437\u0430\u0434", new Object[0]);
            float w = ui.primaryIconWidth(label);
            ui.primaryIcon(16.0f, 16.0f, w, 44.0f, label, "arrow-l");
            this.hits.add(new Hit(16.0f, 16.0f, w, 44.0f, this::back));
            titleX = 16.0f + w + 16.0f;
            titleX += ui.brand(titleX, 38.0f);
        }
        String title = WardrobeView.t("millida.wardrobe.title", "\u0413\u0430\u0440\u0434\u0435\u0440\u043e\u0431", new Object[0]);
        ui.textMiddle(title, titleX, 38.0f, Ui.FG, true);
        String settings = WardrobeView.t("millida.wardrobe.settings", "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438", new Object[0]);
        float settingsW = ui.buttonWidth(settings);
        float settingsX = titleX + ui.textWidth(title, true) + 16.0f;
        ui.secondary(settingsX, 18.0f, settingsW, 40.0f, settings, true);
        this.hits.add(new Hit(settingsX, 18.0f, settingsW, 40.0f, () -> {
            this.settingsOpen = true;
        }));
        float searchW = Math.min(300.0f, rightWidth * 0.45f);
        float searchX = right + rightWidth - searchW;
        ui.input(searchX, 18.0f, searchW, this.search, WardrobeView.t("millida.wardrobe.search", "\u041f\u043e\u0438\u0441\u043a \u043f\u043e \u043d\u0430\u0437\u0432\u0430\u043d\u0438\u044e\u2026", new Object[0]), this.searchFocused);
        this.hits.add(new Hit(searchX, 18.0f, searchW, 40.0f, () -> {
            this.searchFocused = true;
        }));
        int rubies = this.wardrobe.rubies();
        if (rubies >= 0) {
            String amount = String.valueOf(rubies);
            float chipW = 34.0f + ui.textWidth(amount, true) + 12.0f;
            float chipX = searchX - 10.0f - chipW;
            ui.roundBordered(chipX, 20.0f, chipW, 36.0f, 5.0f, Ui.SURFACE_2, Ui.BORDER_ON_RAISED, 1);
            ui.ruby(chipX + 12.0f, 30.0f, 16.0f);
            ui.textMiddle(amount, chipX + 12.0f + 16.0f + 6.0f, 38.0f, Ui.FG, true);
        }
    }

    public void back() {
        Runnable action = this.onBack;
        if (action != null) {
            action.run();
        }
    }

    public void onBack(Runnable action) {
        this.onBack = action;
    }

    public String query() {
        return this.search;
    }

    public void focusSearch() {
        this.searchFocused = true;
    }

    public boolean typing() {
        return this.searchFocused || this.renaming != null;
    }

    public void embedded(boolean value) {
        this.embedded = value;
    }

    private void renderTabs(Ui ui, List<WardrobeSections.Section> tabs, WardrobeSections.Section current, float x, float y, float width) {
        float w = Math.max(48.0f, (width - 6.0f * (float)(tabs.size() - 1)) / (float)tabs.size());
        float cursor = x;
        for (WardrobeSections.Section candidate : tabs) {
            String name = WardrobeView.t("millida.wardrobe.section." + candidate.key(), candidate.name(), new Object[0]);
            ui.tab(cursor, y, w, 82.0f, name, candidate.icon(), candidate.key().equals(current.key()));
            this.hits.add(new Hit(cursor, y, w, 82.0f, () -> this.pickSection(candidate.key())));
            cursor += w + 6.0f;
        }
    }

    private void pickSection(String key) {
        this.section = key;
        this.search = "";
        this.scroll = 0.0f;
        this.capeInfo = null;
        this.renaming = null;
    }

    private void renderBar(Ui ui, WardrobeSections.Section current, float x, float y, float width) {
        String count;
        WardrobeSections.Chip chip;
        String name;
        float w;
        float toolsWidth = 0.0f;
        boolean cosmetic = current.kind() == WardrobeSections.Kind.COSMETICS || current.kind() == WardrobeSections.Kind.CAPES;
        String all = WardrobeView.t("millida.wardrobe.all", "\u0412\u0441\u0435", new Object[0]);
        String mine = WardrobeView.t("millida.wardrobe.mine", "\u041c\u043e\u0438", new Object[0]);
        if (cosmetic) {
            float allW = ui.segWidth(all, null, null);
            float mineW = ui.segWidth(mine, null, null);
            float ownX = x + width - allW - 4.0f - mineW;
            ui.seg(ownX, y, all, null, null, !this.mineOnly);
            this.hits.add(new Hit(ownX, y, allW, 36.0f, () -> {
                this.mineOnly = false;
                this.scroll = 0.0f;
            }));
            ui.seg(ownX + allW + 4.0f, y, mine, null, null, this.mineOnly);
            this.hits.add(new Hit(ownX + allW + 4.0f, y, mineW, 36.0f, () -> {
                this.mineOnly = true;
                this.scroll = 0.0f;
            }));
            toolsWidth += allW + 4.0f + mineW;
        }
        if (this.canTakeOff(current)) {
            String off = WardrobeView.t("millida.wardrobe.take_off", "\u0421\u043d\u044f\u0442\u044c", new Object[0]);
            float offW = 34.0f + ui.textWidth(off, true) + 14.0f;
            float offX = x + width - toolsWidth - (float)(toolsWidth > 0.0f ? 10 : 0) - offW;
            ui.secondary(offX, y, offW, 36.0f, "", true);
            ui.pixel("x", offX + 14.0f, y + 12.0f, 12.0f, Ui.FG);
            ui.textMiddle(off, offX + 14.0f + 12.0f + 8.0f, y + 18.0f - ui.units(1), Ui.FG, true);
            this.hits.add(new Hit(offX, y, offW, 36.0f, () -> this.takeOff(current)));
            toolsWidth += (float)(toolsWidth > 0.0f ? 10 : 0) + offW;
        }
        float room = width - toolsWidth - (float)(toolsWidth > 0.0f ? 12 : 0);
        if (!this.search.trim().isEmpty()) {
            ui.textMiddle(ui.trim(WardrobeView.t("millida.wardrobe.found", "\u041d\u0430\u0439\u0434\u0435\u043d\u043e \u043f\u043e \u0437\u0430\u043f\u0440\u043e\u0441\u0443 \u00ab%s\u00bb", this.search.trim()), room, true), x, y + 18.0f, Ui.FG, true);
            return;
        }
        List<WardrobeSections.Chip> chips = current.chips();
        if (current.kind() != WardrobeSections.Kind.COSMETICS || chips.size() < 2) {
            String name2 = WardrobeView.t("millida.wardrobe.section." + current.key(), current.name(), new Object[0]);
            ui.textMiddle(ui.trim(name2, room, true), x, y + 18.0f, Ui.FG, true);
            return;
        }
        WardrobeSections.Chip active = current.chip(this.chipBy.get(current.key()));
        String[] chipCounts = new String[chips.size()];
        for (int i = 0; i < chipCounts.length; ++i) {
            chipCounts[i] = String.valueOf(WardrobeSections.count(this.frameCatalog, chips.get(i), this.mineOnly, this::owned));
        }
        boolean counts = this.chipsWidth(ui, chips, chipCounts) <= room;
        float cursor = x;
        for (int i = 0; i < chips.size() && !(cursor + (w = ui.segWidth(name = WardrobeView.t("millida.wardrobe.chip." + (chip = chips.get(i)).key(), chip.name(), new Object[0]), null, count = counts ? chipCounts[i] : null)) > x + room); ++i) {
            ui.seg(cursor, y, name, null, count, chip == active);
            WardrobeSections.Chip chosen = chip;
            this.hits.add(new Hit(cursor, y, w, 36.0f, () -> {
                this.chipBy.put(current.key(), chosen.key());
                this.scroll = 0.0f;
            }));
            cursor += w + 6.0f;
        }
    }

    private float chipsWidth(Ui ui, List<WardrobeSections.Chip> chips, String[] counts) {
        float w = 0.0f;
        for (int i = 0; i < chips.size(); ++i) {
            WardrobeSections.Chip chip = chips.get(i);
            w += ui.segWidth(WardrobeView.t("millida.wardrobe.chip." + chip.key(), chip.name(), new Object[0]), null, counts[i]) + 6.0f;
        }
        return w;
    }

    private boolean canTakeOff(WardrobeSections.Section current) {
        if (current.kind() == WardrobeSections.Kind.CAPES) {
            return Millida.core().account().activeCape() != null || this.wardrobe.wearsAny(current.slots());
        }
        return current.kind() == WardrobeSections.Kind.COSMETICS && this.wardrobe.wearsAny(current.slots());
    }

    private void takeOff(WardrobeSections.Section current) {
        if (current.kind() == WardrobeSections.Kind.CAPES && Millida.core().account().activeCape() != null) {
            this.takeOffAccountCape();
        }
        if (this.wardrobe.takeOff(current.slots())) {
            this.toast(WardrobeView.t("millida.wardrobe.taken_off", "\u0421\u043d\u044f\u0442\u043e", new Object[0]), false);
        }
    }

    private void renderGrid(Ui ui, WardrobeSections.Section current, float left, float top, float width, float height) {
        List<Card> cards = this.cards(current);
        float tileHeight = 144.0f + ui.lineHeight() * 2.0f + 2.0f + 4.0f + ui.lineHeight() + 12.0f;
        Grid grid = new Grid(left, top, width, height, tileHeight);
        if (cards.isEmpty()) {
            this.maxScroll = 0.0f;
            this.scrollBar = null;
            this.renderNothing(ui, current, left, top, width);
            return;
        }
        float content = grid.content(cards.size());
        this.maxScroll = Math.max(0.0f, content - height);
        this.scroll = Math.max(0.0f, Math.min(this.scroll, this.maxScroll));
        for (int i = 0; i < cards.size(); ++i) {
            float ty = grid.y(i, this.scroll);
            if (!(ty + tileHeight >= top) || !(ty < top + height)) continue;
            Card card = cards.get(i);
            if (card.item != null && card.click == null) {
                this.describe(card, card.item);
            }
            this.renderCard(ui, card, grid.x(i), ty, grid.tile, tileHeight, top, top + height);
        }
        if (this.maxScroll > 0.0f) {
            float thumb = Math.max(30.0f, height * height / content);
            float at = top + (height - thumb) * (this.scroll / this.maxScroll);
            boolean holding = this.draggingBar || ui.over(left + width + 2.0f, top, 8.0f, height);
            ui.rect(left + width + 4.0f, at, 4.0f, thumb, holding ? Ui.FG_FAINT : Ui.BORDER_STRONG);
            this.scrollBar = new float[]{left + width + 2.0f, top, 8.0f, height, thumb};
        } else {
            this.scrollBar = null;
        }
    }

    private void renderNothing(Ui ui, WardrobeSections.Section current, float left, float top, float width) {
        String text;
        boolean account;
        if (current.kind() == WardrobeSections.Kind.COSMETICS && Millida.core().catalog().isEmpty()) {
            float h = 64.0f;
            ui.round(left, top, width, h, 10.0f, Ui.SURFACE);
            ui.textMiddle(WardrobeView.t("millida.wardrobe.loading", "\u041a\u0430\u0442\u0430\u043b\u043e\u0433 \u043f\u043e\u043a\u0430 \u043d\u0435 \u0434\u043e\u0435\u0445\u0430\u043b", new Object[0]), left + 16.0f, top + h / 2.0f, Ui.FG_MUTED, false);
            String again = WardrobeView.t("millida.wardrobe.retry", "\u041f\u043e\u0432\u0442\u043e\u0440\u0438\u0442\u044c", new Object[0]);
            float bw = ui.buttonWidth(again);
            ui.secondary(left + width - 12.0f - bw, top + (h - 40.0f) / 2.0f, bw, 40.0f, again, true);
            this.hits.add(new Hit(left + width - 12.0f - bw, top + (h - 40.0f) / 2.0f, bw, 40.0f, () -> Millida.core().refreshCatalog()));
            return;
        }
        boolean bl = account = current.kind() == WardrobeSections.Kind.SKINS || current.kind() == WardrobeSections.Kind.CAPES;
        if ((account || this.mineOnly) && Millida.core().keyRejected()) {
            text = WardrobeView.t("millida.wardrobe.key_expired", "\u0412\u0445\u043e\u0434 \u0443\u0441\u0442\u0430\u0440\u0435\u043b: \u043f\u0435\u0440\u0435\u0437\u0430\u043f\u0443\u0441\u0442\u0438 \u0438\u0433\u0440\u0443 \u0447\u0435\u0440\u0435\u0437 \u043b\u0430\u0443\u043d\u0447\u0435\u0440 FabiClient", new Object[0]);
        } else {
            if (account && !Millida.settings().hasToken()) {
                String label = WardrobeView.t("millida.signin", "\u0412\u043e\u0439\u0442\u0438", new Object[0]);
                float bw = ui.buttonWidth(label);
                float bx = left + (width - bw) / 2.0f;
                ui.primary(bx, top + 20.0f, bw, 40.0f, label, true);
                this.hits.add(new Hit(bx, top + 20.0f, bw, 40.0f, WardrobeView::signIn));
                return;
            }
            text = Millida.core().account().loading() && current.kind() != WardrobeSections.Kind.COSMETICS ? WardrobeView.t("millida.wardrobe.loading_account", "\u0417\u0430\u0433\u0440\u0443\u0436\u0430\u0435\u043c\u2026", new Object[0]) : WardrobeView.t("millida.wardrobe.nothing", "\u041d\u0438\u0447\u0435\u0433\u043e \u043d\u0435 \u043d\u0430\u0448\u043b\u043e\u0441\u044c", new Object[0]);
        }
        ui.textMiddle(ui.trim(text, width), left + (width - Math.min(width, ui.textWidth(text))) / 2.0f, top + 40.0f, Ui.FG_FAINT, false);
    }

    private static void signIn() {
        if (!SignIn.open(() -> {})) {
            UiSounds.error();
        }
    }

    private List<Card> cards(WardrobeSections.Section current) {
        if (!this.search.trim().isEmpty()) {
            return this.cosmeticCards(WardrobeSections.shelf(this.frameCatalog, null, this.search, this.mineOnly, this::owned));
        }
        switch (current.kind()) {
            case LOOKS: {
                return this.outfitCards();
            }
            case SKINS: {
                return this.skinCards();
            }
            case CAPES: {
                List<Card> out = this.capeCards();
                out.addAll(this.cosmeticCards(WardrobeSections.shelf(this.frameCatalog, current.chips().get(0), "", this.mineOnly, this::owned)));
                return out;
            }
        }
        return this.cosmeticCards(WardrobeSections.shelf(this.frameCatalog, current.chip(this.chipBy.get(current.key())), "", this.mineOnly, this::owned));
    }

    private boolean owned(CosmeticItem item) {
        return !this.wardrobe.locked(item);
    }

    private List<Card> cosmeticCards(List<CosmeticItem> items) {
        ArrayList<Card> out = new ArrayList<Card>(items.size());
        for (CosmeticItem item : items) {
            Card card = new Card();
            card.item = item;
            out.add(card);
        }
        return out;
    }

    private void describe(Card card, CosmeticItem item) {
        boolean locked = this.wardrobe.locked(item);
        int price = this.wardrobe.price(item);
        String variant = this.wardrobe.variantOf(item);
        card.name = WardrobeView.label(item, variant);
        card.art = this.art(item, variant);
        card.artPending = card.art == null && !this.signInstead(item);
        card.fallbackIcon = SlotIcons.of(item.slot());
        card.rarity = Rarity.of(Millida.core().catalog().rarity(item), price);
        card.on = this.wardrobe.isWorn(item);
        card.trying = this.wardrobe.isFitting(item);
        card.locked = locked;
        if (card.on) {
            card.status = WardrobeView.t("millida.wardrobe.worn_status", "\u041d\u0430\u0434\u0435\u0442\u043e", new Object[0]);
            card.statusColor = Ui.ACCENT;
        } else if (card.trying) {
            card.status = WardrobeView.t("millida.wardrobe.trying", "\u041f\u0440\u0438\u043c\u0435\u0440\u043a\u0430", new Object[0]);
            card.statusColor = Rarity.RARE.color();
        } else if (locked && price > 0) {
            card.price = price;
        } else if (locked) {
            String earned = WardrobeView.channelLabel(this.wardrobe.channel(item));
            card.status = earned != null ? earned : WardrobeView.t("millida.wardrobe.not_sold", "\u043d\u0435 \u043f\u0440\u043e\u0434\u0430\u0451\u0442\u0441\u044f", new Object[0]);
        }
        card.click = () -> this.cardAction(item);
        if (item.slot() == CosmeticSlot.EMOTE && !locked) {
            int place = EmoteWheel.placeOf(item.id());
            card.badge = place > 0 ? Integer.toString(place) : "+";
            card.badgeClick = () -> {
                this.placing = item;
            };
        }
    }

    private List<Card> capeCards() {
        ArrayList<Card> out = new ArrayList<Card>();
        if (!Millida.settings().hasToken()) {
            return out;
        }
        AccountWardrobeService account = Millida.core().account();
        AccountWardrobe.Cape active = account.activeCape();
        for (AccountWardrobe.Cape cape : account.capes()) {
            if (this.mineOnly && cape.locked) continue;
            Card card = new Card();
            card.name = cape.name;
            card.art = cape.url == null ? this.localCape() : this.picture(cape.url + "#millida-cape");
            card.artPending = card.art == null && cape.url != null;
            card.fallbackIcon = "cape";
            card.aspect = 0.625f;
            card.rarity = Rarity.parse(cape.rarity);
            card.on = active != null && active.key.equals(cape.key);
            card.locked = cape.locked;
            card.loading = cape.key.equals(account.busy());
            if (card.on) {
                card.status = WardrobeView.t("millida.wardrobe.worn_status", "\u041d\u0430\u0434\u0435\u0442\u043e", new Object[0]);
                card.statusColor = Ui.ACCENT;
            } else if (card.loading) {
                card.status = WardrobeView.t("millida.wardrobe.putting_on", "\u041d\u0430\u0434\u0435\u0432\u0430\u0435\u043c\u2026", new Object[0]);
            } else if (cape.locked) {
                card.status = cape.requirement != null ? cape.requirement : WardrobeView.t("millida.wardrobe.closed", "\u041f\u043e\u043a\u0430 \u0437\u0430\u043a\u0440\u044b\u0442", new Object[0]);
                card.progress = cape.progress;
            } else {
                card.status = WardrobeView.capeSource(cape.source);
            }
            boolean on = card.on;
            card.click = () -> {
                if (cape.locked) {
                    this.capeInfo = cape;
                } else if (on) {
                    this.takeOffAccountCape();
                } else {
                    this.wearAccountCape(cape);
                }
            };
            out.add(card);
        }
        return out;
    }

    private Object localCape() {
        return this.last == null ? null : this.last.paint.texture("textures/gui/wardrobe/cape_millida.png");
    }

    private static String capeSource(AccountWardrobe.CapeSource source) {
        switch (source) {
            case WARDROBE: {
                return WardrobeView.t("millida.wardrobe.cape_wardrobe", "\u0412 \u043a\u0430\u0442\u0430\u043b\u043e\u0433\u0435 FabiClient", new Object[0]);
            }
            case DESIGN: {
                return WardrobeView.t("millida.wardrobe.cape_design", "\u041f\u043b\u0430\u0449 \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0430", new Object[0]);
            }
            case MOJANG: {
                return WardrobeView.t("millida.wardrobe.cape_mojang", "\u0414\u0438\u0437\u0430\u0439\u043d Mojang", new Object[0]);
            }
        }
        return WardrobeView.t("millida.wardrobe.cape_catalog", "\u041a\u0430\u0442\u0430\u043b\u043e\u0433 FabiClient", new Object[0]);
    }

    private void wearAccountCape(AccountWardrobe.Cape cape) {
        Millida.core().account().wearCape(cape, ok -> {
            if (ok) {
                this.refreshOwnSkin();
                this.equippedLater(WardrobeView.t("millida.wardrobe.cape_on", "\u041f\u043b\u0430\u0449 \u00ab%s\u00bb \u043d\u0430\u0434\u0435\u0442", cape.name));
            } else {
                this.toastLater(WardrobeView.t("millida.wardrobe.cape_failed", "\u041f\u043b\u0430\u0449 \u043d\u0435 \u043d\u0430\u0434\u0435\u0442 \u2014 \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439 \u0435\u0449\u0451 \u0440\u0430\u0437", new Object[0]), true);
            }
        });
    }

    private void takeOffAccountCape() {
        Millida.core().account().takeOffCape(ok -> {
            if (ok) {
                this.refreshOwnSkin();
                this.toastLater(WardrobeView.t("millida.wardrobe.cape_off", "\u041f\u043b\u0430\u0449 \u0441\u043d\u044f\u0442", new Object[0]), false);
            } else {
                this.toastLater(WardrobeView.t("millida.wardrobe.cape_off_failed", "\u041f\u043b\u0430\u0449 \u043d\u0435 \u0441\u043d\u044f\u043b\u0441\u044f \u2014 \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439 \u0435\u0449\u0451 \u0440\u0430\u0437", new Object[0]), true);
            }
        });
    }

    private void refreshOwnSkin() {
        UUID owner = this.wardrobe.owner();
        if (owner == null) {
            return;
        }
        Millida.core().skins().refresh(owner);
        Millida.skins().forget(owner);
    }

    private List<Card> skinCards() {
        ArrayList<Card> out = new ArrayList<Card>();
        if (Millida.settings().hasToken()) {
            AccountWardrobeService account = Millida.core().account();
            String active = account.activeSkinUrl();
            for (AccountWardrobe.Skin skin : account.skins()) {
                Card card = new Card();
                card.name = skin.name;
                card.art = this.picture(skin.url + "#millida-front");
                card.artPending = card.art == null;
                card.fallbackIcon = "body";
                card.aspect = 0.5f;
                card.on = skin.url.equals(active);
                card.loading = ("skin:" + skin.id).equals(account.busy());
                card.status = card.on ? WardrobeView.t("millida.wardrobe.worn_status", "\u041d\u0430\u0434\u0435\u0442\u043e", new Object[0]) : (skin.slim ? WardrobeView.t("millida.wardrobe.slim", "\u0422\u043e\u043d\u043a\u0438\u0435 \u0440\u0443\u043a\u0438", new Object[0]) : WardrobeView.t("millida.wardrobe.classic", "\u041a\u043b\u0430\u0441\u0441\u0438\u0447\u0435\u0441\u043a\u0438\u0435 \u0440\u0443\u043a\u0438", new Object[0]));
                card.statusColor = card.on ? Ui.ACCENT : Ui.FG_FAINT;
                card.click = () -> {
                    if (skin.url.equals(account.activeSkinUrl())) {
                        return;
                    }
                    account.wearSkin(skin, ok -> {
                        if (ok) {
                            this.refreshOwnSkin();
                            this.equippedLater(WardrobeView.t("millida.wardrobe.skin_on", "\u0421\u043a\u0438\u043d \u00ab%s\u00bb \u043d\u0430\u0434\u0435\u0442", skin.name));
                        } else {
                            this.toastLater(WardrobeView.t("millida.wardrobe.skin_failed", "\u0421\u043a\u0438\u043d \u043d\u0435 \u043d\u0430\u0434\u0435\u0442 \u2014 \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439 \u0435\u0449\u0451 \u0440\u0430\u0437", new Object[0]), true);
                        }
                    });
                };
                out.add(card);
            }
        }
        Card order = new Card();
        order.action = true;
        order.fallbackIcon = "ws-skin";
        order.name = WardrobeView.t("millida.wardrobe.order_skin", "\u0417\u0430\u043a\u0430\u0437\u0430\u0442\u044c \u0441\u0432\u043e\u0439 \u0441\u043a\u0438\u043d", new Object[0]);
        order.status = "fabiapps.us.ci";
        order.click = () -> {
            this.pendingLink = SKINS_URL;
        };
        out.add(order);
        return out;
    }

    private List<Card> outfitCards() {
        ArrayList<Card> out = new ArrayList<Card>();
        UUID owner = this.wardrobe.owner();
        List<Outfits.Outfit> looks = Millida.core().outfits().of(owner);
        String cape = this.currentCapeKey();
        List<Outfits.Piece> worn = this.wornPieces();
        if (looks.size() < 12) {
            Card save = new Card();
            save.action = true;
            save.fallbackIcon = "plus";
            save.name = looks.isEmpty() ? WardrobeView.t("millida.wardrobe.save_look", "\u0421\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c \u043e\u0431\u0440\u0430\u0437", new Object[0]) : WardrobeView.t("millida.wardrobe.new_look", "\u041d\u043e\u0432\u044b\u0439 \u043e\u0431\u0440\u0430\u0437", new Object[0]);
            save.status = looks.size() + " " + WardrobeView.t("millida.wardrobe.of", "\u0438\u0437", new Object[0]) + " 12";
            save.click = () -> this.saveLook(owner, looks, cape, worn);
            out.add(save);
        }
        for (Outfits.Outfit look : looks) {
            Card card = new Card();
            boolean on = Outfits.same(look, cape, worn);
            card.name = look.id.equals(this.renaming) ? this.draft + (System.currentTimeMillis() / 530L % 2L == 0L ? "_" : "") : look.name;
            card.collage = this.collage(look);
            card.fallbackIcon = "ws-looks";
            card.on = on;
            card.status = on ? WardrobeView.t("millida.wardrobe.look_on", "\u041d\u0430\u0434\u0435\u0442", new Object[0]) : WardrobeView.things(look.pieces.size() + ("none".equals(look.cape) ? 0 : 1));
            card.statusColor = on ? Ui.ACCENT : Ui.FG_FAINT;
            card.click = () -> this.wearLook(look);
            card.rename = () -> {
                this.renaming = look.id;
                this.draft = look.name;
            };
            card.remove = () -> {
                Millida.core().outfits().put(owner, Outfits.remove(looks, look.id));
                this.toast(WardrobeView.t("millida.wardrobe.look_removed", "\u041e\u0431\u0440\u0430\u0437 \u00ab%s\u00bb \u0443\u0434\u0430\u043b\u0451\u043d", look.name), false);
            };
            out.add(card);
        }
        return out;
    }

    private List<Object> collage(Outfits.Outfit look) {
        ArrayList<Object> pictures = new ArrayList<Object>();
        for (Outfits.Piece piece : look.pieces) {
            Object art;
            CosmeticItem item = Millida.core().catalog().byId(piece.id);
            Object object = art = item == null ? null : this.art(item);
            if (art != null) {
                pictures.add(art);
            }
            if (pictures.size() != 4) continue;
            break;
        }
        return pictures;
    }

    private String currentCapeKey() {
        AccountWardrobe.Cape active = Millida.core().account().activeCape();
        return active == null ? "none" : active.key;
    }

    private List<Outfits.Piece> wornPieces() {
        ArrayList<Outfits.Piece> out = new ArrayList<Outfits.Piece>();
        for (EquippedCosmetic item : this.wardrobe.wornItems()) {
            out.add(new Outfits.Piece(item.itemId(), item.slot(), item.variant()));
        }
        return out;
    }

    private void saveLook(UUID owner, List<Outfits.Outfit> looks, String cape, List<Outfits.Piece> worn) {
        for (Outfits.Outfit look : looks) {
            if (!Outfits.same(look, cape, worn)) continue;
            this.toast(WardrobeView.t("millida.wardrobe.look_same", "\u042d\u0442\u043e \u00ab%s\u00bb. \u041d\u0430\u0434\u0435\u043d\u044c \u0434\u0440\u0443\u0433\u043e\u0435 \u2014 \u0438 \u0441\u043e\u0445\u0440\u0430\u043d\u0438", look.name), false);
            return;
        }
        List<Outfits.Outfit> next = Outfits.add(looks, cape, worn, Long.toString(System.currentTimeMillis(), 36));
        if (next == looks) {
            this.toast(WardrobeView.t("millida.wardrobe.look_limit", "\u0411\u043e\u043b\u044c\u0448\u0435 %s \u043e\u0431\u0440\u0430\u0437\u043e\u0432 \u043d\u0435 \u0441\u043e\u0445\u0440\u0430\u043d\u0438\u0442\u044c", String.valueOf(12)), true);
            return;
        }
        if (Millida.core().outfits().put(owner, next)) {
            this.toast(WardrobeView.t("millida.wardrobe.look_saved", "\u041e\u0431\u0440\u0430\u0437 \u0441\u043e\u0445\u0440\u0430\u043d\u0451\u043d: \u00ab%s\u00bb", next.get((int)(next.size() - 1)).name), false);
        } else {
            this.toast(WardrobeView.t("millida.wardrobe.look_not_saved", "\u041e\u0431\u0440\u0430\u0437 \u043d\u0435 \u0437\u0430\u043f\u0438\u0441\u0430\u043b\u0441\u044f \u043d\u0430 \u0434\u0438\u0441\u043a \u2014 \u043f\u0440\u043e\u0432\u0435\u0440\u044c \u043c\u0435\u0441\u0442\u043e \u0432 \u043f\u0430\u043f\u043a\u0435 \u0438\u0433\u0440\u044b", new Object[0]), true);
        }
    }

    private void wearLook(Outfits.Outfit look) {
        int missing;
        if (!Millida.settings().hasToken()) {
            WardrobeView.signIn();
            return;
        }
        int skipped = 0;
        String nowCape = this.currentCapeKey();
        if (!look.cape.equals(nowCape)) {
            if ("none".equals(look.cape)) {
                this.takeOffAccountCape();
            } else {
                AccountWardrobe.Cape target = null;
                for (AccountWardrobe.Cape cape : Millida.core().account().capes()) {
                    if (!cape.key.equals(look.cape)) continue;
                    target = cape;
                }
                if (target == null || target.locked) {
                    ++skipped;
                } else {
                    this.wearAccountCape(target);
                }
            }
        }
        if ((missing = this.wardrobe.wearOnly(look.pieces)) < 0) {
            this.toast(WardrobeView.t("millida.wardrobe.not_ready", "\u0413\u0430\u0440\u0434\u0435\u0440\u043e\u0431 \u0435\u0449\u0451 \u0447\u0438\u0442\u0430\u0435\u0442 \u043d\u0430\u0440\u044f\u0434 \u2014 \u043f\u043e\u043f\u0440\u043e\u0431\u0443\u0439 \u0447\u0435\u0440\u0435\u0437 \u0441\u0435\u043a\u0443\u043d\u0434\u0443", new Object[0]), true);
            return;
        }
        this.toast((skipped += missing) > 0 ? WardrobeView.t("millida.wardrobe.look_partly", "\u00ab%s\u00bb \u043d\u0430\u0434\u0435\u0442, \u0437\u0430\u043a\u0440\u044b\u0442\u044b\u0445 \u0432\u0435\u0449\u0435\u0439 \u043f\u0440\u043e\u043f\u0443\u0449\u0435\u043d\u043e: %s", look.name, String.valueOf(skipped)) : WardrobeView.t("millida.wardrobe.look_worn", "\u00ab%s\u00bb \u043d\u0430\u0434\u0435\u0442", look.name), false);
    }

    private static String things(int count) {
        int ones = count % 10;
        int tens = count % 100;
        if (ones == 1 && tens != 11) {
            return count + " " + WardrobeView.t("millida.wardrobe.thing_one", "\u0432\u0435\u0449\u044c", new Object[0]);
        }
        if (ones >= 2 && ones <= 4 && (tens < 12 || tens > 14)) {
            return count + " " + WardrobeView.t("millida.wardrobe.thing_few", "\u0432\u0435\u0449\u0438", new Object[0]);
        }
        return count + " " + WardrobeView.t("millida.wardrobe.thing_many", "\u0432\u0435\u0449\u0435\u0439", new Object[0]);
    }

    private void renderCard(Ui ui, Card card, float x, float y, float w, float h, float clipTop, float clipBottom) {
        float bx;
        boolean hover = this.overlayFree() && ui.over(x, y, w, h) && ui.mouseY >= clipTop && ui.mouseY < clipBottom;
        ui.card(x, y, w, h, hover, false);
        if (card.on || card.trying) {
            ui.ring(x, y, w, h, 10.0f, Math.max(1, ui.px(2.0f)), card.on ? Ui.ACCENT : Rarity.RARE.color());
        }
        if (card.rarity != null) {
            ui.rect(x + 10.0f, y + h - 3.0f, w - 20.0f, 3.0f, card.rarity.color());
            ui.rect(x + 3.0f, y + h - 6.0f, 7.0f, 3.0f, card.rarity.color());
            ui.rect(x + w - 10.0f, y + h - 6.0f, 7.0f, 3.0f, card.rarity.color());
        }
        float artX = x + 10.0f;
        float artY = y + 10.0f;
        float artW = w - 20.0f;
        float side = Math.min(artW, 128.0f);
        if (card.collage != null && !card.collage.isEmpty()) {
            float cell = side / 2.0f - 2.0f;
            for (int i = 0; i < card.collage.size(); ++i) {
                float cx = artX + (artW - side) / 2.0f + (float)(i % 2) * (cell + 4.0f);
                float cy = artY + (float)(i / 2) * (cell + 4.0f);
                ui.imageEdged(card.collage.get(i), cx, cy, cell);
            }
        } else if (card.art != null && card.aspect != 1.0f) {
            float artH = 120.0f;
            float drawW = Math.min(artW, artH * card.aspect);
            float drawH = drawW / card.aspect;
            ui.image(card.art, artX + (artW - drawW) / 2.0f, artY + (128.0f - drawH) / 2.0f, drawW, drawH);
        } else if (card.art != null) {
            ui.imageEdged(card.art, artX + (artW - side) / 2.0f, artY + (128.0f - side) / 2.0f, side);
        } else if (card.artPending) {
            ui.spinner(x + w / 2.0f, artY + 64.0f, 9.0f);
        } else if (card.action) {
            float box = 56.0f;
            ui.round(x + (w - box) / 2.0f, artY + (128.0f - box) / 2.0f, box, box, 5.0f, Ui.ACCENT_SOFT);
            String icon = PixelArt.has(card.fallbackIcon) ? card.fallbackIcon : "plus";
            ui.pixel(icon, x + (w - 32.0f) / 2.0f, artY + 48.0f, 32.0f, Ui.ACCENT);
        } else if (PixelArt.has(card.fallbackIcon)) {
            ui.pixel(card.fallbackIcon, x + (w - 40.0f) / 2.0f, artY + 44.0f, 40.0f, Ui.FG_FAINT);
        } else {
            ui.icon(card.fallbackIcon + "_subtle", x + (w - 22.0f) / 2.0f, artY + 64.0f - 11.0f, 22.0f);
        }
        if (card.loading) {
            ui.rect(artX, artY, artW, 128.0f, 0x66000000);
            ui.spinner(x + w / 2.0f, artY + 64.0f, 9.0f);
        }
        if (card.locked) {
            ui.round(x + 6.0f, y + 6.0f, 24.0f, 24.0f, 4.0f, Ui.INSET);
            ui.pixel("lock", x + 6.0f + 4.0f, y + 6.0f + 4.0f, 16.0f, Ui.FG_MUTED);
        }
        float nameTop = artY + 128.0f + 6.0f;
        List<String> lines = ui.wrap(card.name == null ? "" : card.name, w - 16.0f, 2);
        for (int i = 0; i < lines.size(); ++i) {
            String line = lines.get(i);
            ui.textTop(line, x + (w - ui.textWidth(line, true)) / 2.0f, nameTop + (float)i * (ui.lineHeight() + 1.0f), card.locked ? Ui.FG_SUBTLE : Ui.FG, true);
        }
        float statusY = nameTop + ui.lineHeight() * 2.0f + 2.0f + 4.0f;
        if (card.price > 0) {
            String price = String.valueOf(card.price);
            float pw = 18.0f + ui.textWidth(price, true);
            float px = x + (w - pw) / 2.0f;
            ui.ruby(px, statusY, 14.0f);
            ui.textTop(price, px + 18.0f, statusY + 1.0f, Ui.FG, true);
        } else if (card.status != null) {
            String status = ui.trim(card.status, w - 16.0f);
            ui.textTop(status, x + (w - ui.textWidth(status)) / 2.0f, statusY, card.statusColor, false);
        }
        if (card.progress >= 0 && card.progress < 100) {
            float barY = statusY + ui.lineHeight() + 2.0f;
            ui.rect(x + 12.0f, barY, w - 24.0f, 3.0f, Ui.INSET);
            ui.rect(x + 12.0f, barY, (w - 24.0f) * (float)card.progress / 100.0f, 3.0f, Ui.ACCENT);
        }
        if (card.badge != null) {
            float size = 24.0f;
            bx = x + w - size - 6.0f;
            float by = y + 6.0f;
            boolean placed = !"+".equals(card.badge);
            ui.round(bx, by, size, size, 4.0f, placed ? Ui.ACCENT : Ui.INSET);
            if (placed) {
                ui.textMiddle(card.badge, bx + (size - ui.textWidth(card.badge, true)) / 2.0f, by + size / 2.0f, Ui.ON_ACCENT, true);
            } else {
                ui.pixel("plus", bx + 4.0f, by + 4.0f, 16.0f, Ui.FG_SUBTLE);
            }
            if (by >= clipTop && by + size <= clipBottom) {
                this.hits.add(new Hit(bx, by, size, size, card.badgeClick));
            }
        }
        if (hover && (card.rename != null || card.remove != null)) {
            float size = 26.0f;
            bx = x + w - 6.0f - size;
            if (card.remove != null) {
                ui.round(bx, y + 6.0f, size, size, 4.0f, Ui.RAISED);
                ui.pixel("trash", bx + 3.0f, y + 9.0f, 20.0f, Ui.FG);
                this.hits.add(new Hit(bx, y + 6.0f, size, size, card.remove));
                bx -= size + 4.0f;
            }
            if (card.rename != null) {
                ui.round(bx, y + 6.0f, size, size, 4.0f, Ui.RAISED);
                ui.pixel("edit", bx + 3.0f, y + 9.0f, 20.0f, Ui.FG);
                this.hits.add(new Hit(bx, y + 6.0f, size, size, card.rename));
            }
        }
        if (this.firstTile == null && y >= clipTop && !card.action) {
            this.firstTile = new int[]{ui.px(x + w / 2.0f), ui.px(y + h / 2.0f)};
        }
        float hitTop = Math.max(y, clipTop);
        float hitBottom = Math.min(y + h, clipBottom);
        if (hitBottom > hitTop && card.click != null) {
            this.hits.add(new Hit(x, hitTop, w, hitBottom - hitTop, card.click));
        }
    }

    private boolean overlayFree() {
        return !this.confirming && this.placing == null && this.capeInfo == null && !this.settingsOpen;
    }

    private boolean signInstead(CosmeticItem item) {
        if (item.previewUrl() == null) {
            return true;
        }
        Long asked = this.artAsked.get(item.id());
        long now = System.currentTimeMillis();
        if (asked == null) {
            this.artAsked.put(item.id(), now);
            return false;
        }
        return now - asked > 8000L;
    }

    private Object art(CosmeticItem item) {
        return this.art(item, null);
    }

    private Object art(CosmeticItem item, String variant) {
        String preview = item.previewUrl(variant);
        return preview == null ? null : this.picture(preview);
    }

    private Object picture(String url) {
        Object known = this.artCache.get(url);
        if (known != null) {
            return known;
        }
        class_2960 ready = Millida.textures().lookup(SkinTexture.remote(url));
        if (ready != null) {
            this.artCache.put(url, ready);
        }
        return ready;
    }

    private void cardAction(CosmeticItem item) {
        if (!Millida.settings().hasToken()) {
            UiSounds.error();
            WardrobeView.signIn();
            return;
        }
        boolean locked = this.wardrobe.locked(item);
        if (item.slot() == CosmeticSlot.EMOTE && !locked) {
            int place = EmoteWheel.pending();
            if (place >= 0) {
                EmoteWheel.put(place, item.id());
                EmoteWheel.pendingDone();
                UiSounds.equip();
                this.toast(WardrobeView.t("millida.wardrobe.wheel_placed", "\u042d\u043c\u043e\u0446\u0438\u044f \u0432\u0441\u0442\u0430\u043b\u0430 \u0432 \u043a\u043e\u043b\u0435\u0441\u043e", new Object[0]), false);
                this.back();
                return;
            }
            this.wardrobe.toggle(item);
            EmoteWheel.remember(item.id());
            WardrobeView.equipped(this.wardrobe.isWorn(item));
            this.toast(WardrobeView.t("millida.wardrobe.wheel_added", "\u042d\u043c\u043e\u0446\u0438\u044f \u0432 \u043a\u043e\u043b\u0435\u0441\u0435 \u2014 \u043e\u0442\u043a\u0440\u044b\u0432\u0430\u0435\u0442\u0441\u044f \u043a\u043b\u0430\u0432\u0438\u0448\u0435\u0439 G", new Object[0]), false);
            return;
        }
        if (this.wardrobe.isWorn(item)) {
            this.wardrobe.toggle(item);
            this.toast(WardrobeView.t("millida.wardrobe.taken_off", "\u0421\u043d\u044f\u0442\u043e", new Object[0]), false);
            return;
        }
        if (locked || this.wardrobe.isFitting(item)) {
            boolean before = this.wardrobe.isFitting(item);
            this.wardrobe.tryOn(item);
            if (!before && this.wardrobe.isFitting(item)) {
                UiSounds.equip();
            }
            return;
        }
        this.wardrobe.toggle(item);
        WardrobeView.equipped(this.wardrobe.isWorn(item));
        this.toast(WardrobeView.t("millida.wardrobe.worn", "\u041d\u0430\u0434\u0435\u0442\u043e \u2014 \u0432\u0438\u0434\u043d\u043e \u0432 \u0438\u0433\u0440\u0435", new Object[0]), false);
    }

    private static void equipped(boolean applied) {
        if (applied) {
            UiSounds.equip();
        } else {
            UiSounds.error();
        }
    }

    private void renderLeft(Ui ui, float x, float y, float w, float h) {
        List<CosmeticItem> fitting = this.wardrobe.fitting();
        float wanted = fitting.isEmpty() ? 0.0f : this.fittingHeight(ui, fitting, w - 24.0f) + 12.0f;
        float panel = Math.min(wanted, h * 0.5f - 10.0f);
        this.fittingOverflow = Math.max(0.0f, wanted - panel);
        this.fittingScroll = Math.max(0.0f, Math.min(this.fittingScroll, this.fittingOverflow));
        float stageHeight = h - panel - (float)(panel > 0.0f ? 10 : 0);
        if (this.embedded) {
            WardrobeLook look = this.look(ui);
            ui.enterGui();
            look.stage(ui.paint, ui.gui(x), ui.gui(y), ui.gui(x + w) - ui.gui(x), ui.gui(y + stageHeight) - ui.gui(y));
            ui.leaveGui();
        } else {
            this.renderStage(ui, x, y, w, stageHeight);
        }
        this.stage = new int[]{ui.px(x), ui.px(y), ui.px(x + w), ui.px(y + stageHeight)};
        this.fittingBox = null;
        if (panel > 0.0f) {
            float panelTop = y + stageHeight + 10.0f;
            ui.card(x, panelTop, w, panel, false, false);
            this.fittingBox = new float[]{x, panelTop, w, panel};
            this.renderFitting(ui, fitting, x + 12.0f, panelTop + 6.0f - this.fittingScroll, w - 24.0f);
            ui.rect(x, panelTop - 10.0f, w, 10.0f, Ui.BG);
            ui.rect(x, panelTop + panel, w, h - stageHeight - panel, Ui.BG);
            if (this.fittingOverflow > 0.0f) {
                float thumb = Math.max(24.0f, panel * panel / (panel + this.fittingOverflow));
                float at = panelTop + (panel - thumb) * (this.fittingScroll / this.fittingOverflow);
                ui.rect(x + w - 5.0f, at, 3.0f, thumb, Ui.BORDER_STRONG);
            }
        }
    }

    private void renderStage(Ui ui, float x, float y, float w, float h) {
        int rows;
        int columns = Math.max(1, (int)Math.ceil(w / 10.0f));
        String key = columns + "x" + (rows = Math.max(1, (int)Math.ceil(h / 10.0f))) + "." + Float.floatToIntBits(w) + "." + Float.floatToIntBits(h);
        if (!key.equals(this.backdropKey)) {
            this.backdropKey = key;
            this.backdropColors = WardrobeView.backdrop(columns, rows, w, h);
            this.backdropTexture = null;
            this.backdropUploaded = false;
        }
        int[] colors = this.backdropColors;
        int fullColumns = Math.min(columns, (int)(w / 10.0f));
        int fullRows = Math.min(rows, (int)(h / 10.0f));
        boolean pictured = this.backdropImage(ui, x, y, columns, fullColumns, fullRows);
        for (int row = 0; row < rows; ++row) {
            int start;
            int n = start = pictured && row < fullRows ? fullColumns : 0;
            if (start >= columns) continue;
            int color = colors[row * columns + start];
            for (int column = start + 1; column <= columns; ++column) {
                int next;
                int n2 = next = column < columns ? colors[row * columns + column] : 0;
                if (column != columns && next == color) continue;
                float left = x + (float)start * 10.0f;
                float right = Math.min(x + w, x + (float)column * 10.0f);
                float top = y + (float)row * 10.0f;
                ui.paint.fill(ui.px(left), ui.px(top), ui.px(right), ui.px(Math.min(y + h, top + 10.0f)), color);
                start = column;
                color = next;
            }
        }
        for (StageBackdrop.Spark spark : StageBackdrop.sparks(System.currentTimeMillis(), w, h)) {
            if ((spark.color >>> 24 & 0xFF) == 0) continue;
            ui.rect(x + spark.x, y + spark.y, spark.size, spark.size, spark.color);
        }
        float corner = 10.0f;
        ui.rect(x, y, corner, corner, Ui.BG);
        ui.rect(x + w - corner, y, corner, corner, Ui.BG);
        ui.rect(x, y + h - corner, corner, corner, Ui.BG);
        ui.rect(x + w - corner, y + h - corner, corner, corner, Ui.BG);
    }

    private static int[] backdrop(int columns, int rows, float w, float h) {
        int[] colors = new int[columns * rows];
        for (int row = 0; row < rows; ++row) {
            for (int column = 0; column < columns; ++column) {
                colors[row * columns + column] = StageBackdrop.colorAt((float)column * 10.0f + 5.0f, (float)row * 10.0f + 5.0f, w, h);
            }
        }
        return colors;
    }

    private boolean backdropImage(Ui ui, float x, float y, int columns, int fullColumns, int fullRows) {
        if (fullColumns <= 0 || fullRows <= 0 || !(ui.paint instanceof HudCanvas)) {
            return false;
        }
        Paint canvas = ui.paint;
        if (!this.backdropUploaded) {
            this.backdropUploaded = true;
            int[] pixels = new int[fullColumns * fullRows];
            for (int row = 0; row < fullRows; ++row) {
                System.arraycopy(this.backdropColors, row * columns, pixels, row * fullColumns, fullColumns);
            }
            try {
                this.backdropTexture = canvas.texture("wardrobe.stage." + this.backdropKey, fullColumns, fullRows, pixels);
            }
            catch (RuntimeException unsupported) {
                this.backdropTexture = null;
            }
        }
        if (this.backdropTexture == null) {
            return false;
        }
        int left = ui.px(x);
        int top = ui.px(y);
        return canvas.image(this.backdropTexture, left, top, ui.px(x + (float)fullColumns * 10.0f) - left, ui.px(y + (float)fullRows * 10.0f) - top, -1);
    }

    private float fittingHeight(Ui ui, List<CosmeticItem> fitting, float width) {
        float h = 46.0f;
        if (WardrobeView.hasCape(fitting)) {
            h += 8.0f + ui.lineHeight();
        }
        h += 8.0f;
        for (CosmeticItem item : fitting) {
            h += 24.0f;
            if (item.variants().size() <= 1) continue;
            h += 28.0f;
        }
        if (!this.wardrobe.fittingBill().isEmpty()) {
            h += 8.0f + ui.lineHeight() * 2.0f + 8.0f + 40.0f;
        }
        if (this.wardrobe.fittingHasOwned()) {
            h += 48.0f;
        }
        return h + 6.0f;
    }

    private static boolean hasCape(List<CosmeticItem> fitting) {
        for (CosmeticItem item : fitting) {
            if (item.slot() != CosmeticSlot.CAPE) continue;
            return true;
        }
        return false;
    }

    private void renderFitting(Ui ui, List<CosmeticItem> fitting, float x, float y, float w) {
        float cursor = y;
        ui.textMiddle(WardrobeView.t("millida.wardrobe.fitting", "\u041f\u0440\u0438\u043c\u0435\u0440\u043a\u0430", new Object[0]), x, cursor + 20.0f, Ui.FG, true);
        String clear = WardrobeView.t("millida.wardrobe.clear", "\u0421\u043d\u044f\u0442\u044c \u0432\u0441\u0451", new Object[0]);
        float cw = ui.buttonWidth(clear);
        ui.ghost(x + w - cw, cursor, cw, 40.0f, clear);
        this.hits.add(new Hit(x + w - cw, cursor, cw, 40.0f, this.wardrobe::clearFitting));
        cursor += 40.0f;
        if (WardrobeView.hasCape(fitting)) {
            ui.textTop(ui.trim(WardrobeView.t("millida.wardrobe.cape_hidden", "\u041f\u043b\u0430\u0449 \u0430\u043a\u043a\u0430\u0443\u043d\u0442\u0430 \u0441\u043a\u0440\u044b\u0442, \u043f\u043e\u043a\u0430 \u043f\u0440\u0438\u043c\u0435\u0440\u0435\u043d \u044d\u0442\u043e\u0442", new Object[0]), w), x, cursor += 8.0f, Ui.FG_SUBTLE, false);
            cursor += ui.lineHeight();
        }
        cursor += 8.0f;
        for (CosmeticItem item : fitting) {
            String earned = WardrobeView.channelLabel(this.wardrobe.channel(item));
            String status = this.wardrobe.lockedVariant(item, this.wardrobe.fittingVariantOf(item)) ? (this.wardrobe.fittingPrice(item) > 0 ? String.valueOf(this.wardrobe.fittingPrice(item)) : (earned != null ? earned : WardrobeView.t("millida.wardrobe.not_sold", "\u043d\u0435 \u043f\u0440\u043e\u0434\u0430\u0451\u0442\u0441\u044f", new Object[0]))) : WardrobeView.t("millida.wardrobe.yours", "\u0442\u0432\u043e\u044f", new Object[0]);
            float statusW = ui.textWidth(status);
            float offX = x + w - 20.0f;
            ui.textMiddle(ui.trim(WardrobeView.label(item), w - statusW - 20.0f - 16.0f), x, cursor + 10.0f, Ui.FG, false);
            ui.textMiddle(status, offX - 8.0f - statusW, cursor + 10.0f, Ui.FG_FAINT, false);
            boolean overOff = ui.over(offX, cursor, 20.0f, 20.0f);
            if (overOff) {
                ui.round(offX, cursor, 20.0f, 20.0f, 4.0f, Ui.INSET);
            }
            ui.pixel("x", offX + 4.0f, cursor + 4.0f, 12.0f, overOff ? Ui.FG : Ui.FG_FAINT);
            this.hits.add(new Hit(offX, cursor, 20.0f, 20.0f, () -> this.wardrobe.takeOffFitting(item)));
            cursor += 24.0f;
            if (item.variants().size() <= 1) continue;
            cursor += 2.0f;
            float tx = x + 2.0f;
            String chosen = this.wardrobe.fittingVariantOf(item);
            for (CosmeticVariant variant : item.variants()) {
                if (tx + 18.0f > x + w) break;
                int colour = variant.color() >= 0 ? 0xFF000000 | variant.color() : -7829368;
                ui.round(tx, cursor, 18.0f, 18.0f, 4.0f, colour);
                boolean on = variant.name().equalsIgnoreCase(chosen);
                ui.ring(tx, cursor, 18.0f, 18.0f, 4.0f, Math.max(1, ui.px(2.0f)), on ? Ui.ACCENT : Ui.BORDER);
                this.hits.add(new Hit(tx, cursor, 18.0f, 18.0f, () -> this.wardrobe.fittingVariant(item, variant.name())));
                tx += 24.0f;
            }
            cursor += 26.0f;
        }
        List<CosmeticItem> bill = this.wardrobe.fittingBill();
        if (!bill.isEmpty()) {
            int total = this.wardrobe.fittingTotal();
            int rubies = this.wardrobe.rubies();
            ui.textTop(WardrobeView.t("millida.wardrobe.buy_count", "\u041a\u0443\u043f\u0438\u0442\u044c %s \u0448\u0442.", String.valueOf(bill.size())), x, cursor += 8.0f, Ui.FG, false);
            if (rubies >= 0) {
                ui.textTop(WardrobeView.t("millida.wardrobe.you_have", "\u0443 \u0442\u0435\u0431\u044f %s", String.valueOf(rubies)), x, cursor + ui.lineHeight(), Ui.FG_FAINT, false);
            }
            String sum = String.valueOf(total);
            float sumW = ui.textWidth(sum, true);
            float mid = cursor + ui.lineHeight();
            ui.textMiddle(sum, x + w - sumW, mid, Ui.FG, true);
            ui.ruby(x + w - sumW - 6.0f - 16.0f, mid - 8.0f, 16.0f);
            String buy = this.buying ? WardrobeView.t("millida.wardrobe.buying", "\u041f\u043e\u043a\u0443\u043f\u0430\u0435\u043c\u2026", new Object[0]) : WardrobeView.t("millida.wardrobe.buy", "\u041a\u0443\u043f\u0438\u0442\u044c", new Object[0]);
            ui.primary(x, cursor += ui.lineHeight() * 2.0f + 8.0f, w, 40.0f, buy, !this.buying);
            this.hits.add(new Hit(x, cursor, w, 40.0f, () -> {
                if (this.buying) {
                    return;
                }
                if (rubies >= 0 && rubies < total) {
                    this.toast(WardrobeView.t("millida.wardrobe.no_rubies", "\u041d\u0435 \u0445\u0432\u0430\u0442\u0430\u0435\u0442 \u0440\u0443\u0431\u0438\u043d\u043e\u0432 \u2014 \u043f\u043e\u043f\u043e\u043b\u043d\u0438 \u0432 \u043b\u0430\u0443\u043d\u0447\u0435\u0440\u0435 FabiClient", new Object[0]), true);
                    return;
                }
                this.confirming = true;
            }));
            cursor += 40.0f;
        }
        if (this.wardrobe.fittingHasOwned()) {
            ui.secondary(x, cursor += 8.0f, w, 40.0f, WardrobeView.t("millida.wardrobe.wear", "\u041d\u0430\u0434\u0435\u0442\u044c \u043d\u0430 \u0441\u0435\u0431\u044f", new Object[0]), !this.buying);
            this.hits.add(new Hit(x, cursor, w, 40.0f, () -> {
                this.wardrobe.wearFitting();
                this.toast(WardrobeView.t("millida.wardrobe.worn", "\u041d\u0430\u0434\u0435\u0442\u043e \u2014 \u0432\u0438\u0434\u043d\u043e \u0432 \u0438\u0433\u0440\u0435", new Object[0]), false);
            }));
        }
    }

    private void renderPlacing(Ui ui) {
        this.hits.clear();
        ui.backdrop();
        CosmeticItem item = this.placing;
        String question = WardrobeView.t("millida.wardrobe.wheel_where", "\u041a\u0443\u0434\u0430 \u0432 \u043a\u043e\u043b\u0435\u0441\u043e?", new Object[0]);
        float w = 360.0f;
        float rows = 4.0f;
        float h = 24.0f + ui.lineHeight() + 14.0f + rows * 48.0f + 8.0f + 40.0f + 24.0f;
        float x = (ui.width - w) / 2.0f;
        float y = (ui.height - h) / 2.0f;
        ui.window(x, y, w, h);
        float cursor = y + 24.0f;
        ui.textTop(question, x + 24.0f, cursor, Ui.FG, true);
        cursor += ui.lineHeight() + 14.0f;
        CosmeticItem[] places = EmoteWheel.places();
        float cell = (w - 48.0f - 8.0f) / 2.0f;
        int here = EmoteWheel.placeOf(item.id());
        for (int at = 0; at < 8; ++at) {
            int place = at;
            float cx = x + 24.0f + (float)(at % 2) * (cell + 8.0f);
            float cy = cursor + (float)(at / 2) * 48.0f;
            String taken = places[at] == null ? WardrobeView.t("millida.wardrobe.wheel_free", "\u0441\u0432\u043e\u0431\u043e\u0434\u043d\u043e", new Object[0]) : WardrobeView.label(places[at]);
            String text = ui.trim(at + 1 + ". " + taken, cell - 16.0f);
            if (here == at + 1) {
                ui.primary(cx, cy, cell, 40.0f, text, true);
            } else {
                ui.secondary(cx, cy, cell, 40.0f, text, true);
            }
            this.hits.add(new Hit(cx, cy, cell, 40.0f, () -> {
                EmoteWheel.put(place, item.id());
                this.placing = null;
                this.toast(WardrobeView.t("millida.wardrobe.wheel_placed_at", "\u042d\u043c\u043e\u0446\u0438\u044f \u0432\u0441\u0442\u0430\u043b\u0430 \u043d\u0430 \u043c\u0435\u0441\u0442\u043e %s", String.valueOf(place + 1)), false);
            }));
        }
        cursor += rows * 48.0f + 8.0f;
        String off = WardrobeView.t("millida.wardrobe.wheel_remove", "\u0423\u0431\u0440\u0430\u0442\u044c \u0438\u0437 \u043a\u043e\u043b\u0435\u0441\u0430", new Object[0]);
        String no = WardrobeView.t("millida.wardrobe.not_now", "\u041d\u0435 \u0441\u0435\u0439\u0447\u0430\u0441", new Object[0]);
        float offW = ui.buttonWidth(off);
        float noW = ui.buttonWidth(no);
        float noX = x + w - 24.0f - noW;
        float offX = noX - 8.0f - offW;
        if (here > 0) {
            ui.ghost(offX, cursor, offW, 40.0f, off);
            int drop = here - 1;
            this.hits.add(new Hit(offX, cursor, offW, 40.0f, () -> {
                EmoteWheel.clearPlace(drop);
                this.placing = null;
            }));
        }
        ui.secondary(noX, cursor, noW, 40.0f, no, true);
        this.hits.add(new Hit(noX, cursor, noW, 40.0f, () -> {
            this.placing = null;
        }));
    }

    private void renderCapeInfo(Ui ui) {
        Object picture;
        this.hits.clear();
        ui.backdrop();
        AccountWardrobe.Cape cape = this.capeInfo;
        float w = 380.0f;
        float inner = w - 48.0f;
        String requirement = cape.requirement != null ? cape.requirement : WardrobeView.t("millida.wardrobe.cape_catalog", "\u041a\u0430\u0442\u0430\u043b\u043e\u0433 FabiClient", new Object[0]);
        List<String> lines = ui.wrap(requirement, inner, 4);
        float art = 120.0f;
        float h = 24.0f + ui.lineHeight() + 14.0f + art + 14.0f + (float)lines.size() * (ui.lineHeight() + 3.0f) + 14.0f + 6.0f + 20.0f + 40.0f + 24.0f;
        float x = (ui.width - w) / 2.0f;
        float y = (ui.height - h) / 2.0f;
        ui.window(x, y, w, h);
        float cursor = y + 24.0f;
        ui.textTop(ui.trim(cape.name, inner, true), x + 24.0f, cursor, Ui.FG, true);
        cursor += ui.lineHeight() + 14.0f;
        Object object = picture = cape.url == null ? this.localCape() : this.picture(cape.url + "#millida-cape");
        if (picture != null) {
            ui.image(picture, x + (w - art * 10.0f / 16.0f) / 2.0f, cursor, art * 10.0f / 16.0f, art);
        }
        cursor += art + 14.0f;
        for (String line : lines) {
            ui.textTop(line, x + 24.0f, cursor, Ui.FG_SUBTLE, false);
            cursor += ui.lineHeight() + 3.0f;
        }
        ui.rect(x + 24.0f, cursor += 14.0f, inner, 6.0f, Ui.INSET);
        ui.rect(x + 24.0f, cursor, inner * (float)cape.progress / 100.0f, 6.0f, Ui.ACCENT);
        String close = WardrobeView.t("millida.wardrobe.close", "\u0417\u0430\u043a\u0440\u044b\u0442\u044c", new Object[0]);
        float cw = ui.buttonWidth(close);
        ui.secondary(x + w - 24.0f - cw, cursor += 26.0f, cw, 40.0f, close, true);
        this.hits.add(new Hit(x + w - 24.0f - cw, cursor, cw, 40.0f, () -> {
            this.capeInfo = null;
        }));
    }

    private void renderSettings(Ui ui) {
        this.hits.clear();
        ui.backdrop();
        MillidaSettings settings = Millida.settings();
        CosmeticVisibility visibility = CosmeticVisibility.get();
        float w = 460.0f;
        float inner = w - 48.0f;
        String on = WardrobeView.t("millida.settings.on", "\u0412\u043a\u043b", new Object[0]);
        String off = WardrobeView.t("millida.settings.off", "\u0412\u044b\u043a\u043b", new Object[0]);
        float switchW = Math.max(ui.buttonWidth(on), ui.buttonWidth(off));
        float labelRoom = inner - switchW - 16.0f;
        float h = 24.0f + ui.lineHeight() + 20.0f + 200.0f + 10.0f + 40.0f + 24.0f;
        float x = (ui.width - w) / 2.0f;
        float y = (ui.height - h) / 2.0f;
        ui.window(x, y, w, h);
        float cursor = y + 24.0f;
        ui.textTop(WardrobeView.t("millida.settings.title", "\u041d\u0430\u0441\u0442\u0440\u043e\u0439\u043a\u0438 \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0438", new Object[0]), x + 24.0f, cursor, Ui.FG, true);
        cursor += ui.lineHeight() + 20.0f;
        cursor = this.settingRow(ui, x + 24.0f, cursor, labelRoom, switchW, on, off, WardrobeView.t("millida.settings.hide_in_combat", "\u0421\u043a\u0440\u044b\u0432\u0430\u0442\u044c \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0443 \u0432 \u0431\u043e\u044e", new Object[0]), settings.hideCosmeticsInCombat(), () -> {
            settings.hideCosmeticsInCombat(!settings.hideCosmeticsInCombat());
            Millida.saveSettings();
        });
        cursor = this.settingRow(ui, x + 24.0f, cursor, labelRoom, switchW, on, off, WardrobeView.t("millida.settings.armor_in_combat", "\u0411\u0440\u043e\u043d\u044f \u0441\u043e\u043f\u0435\u0440\u043d\u0438\u043a\u0430 \u043d\u0430\u0434 \u043d\u0438\u043a\u043e\u043c \u0432 \u0431\u043e\u044e", new Object[0]), settings.combatArmorInfo(), () -> {
            settings.combatArmorInfo(!settings.combatArmorInfo());
            Millida.saveSettings();
        });
        cursor = this.settingRow(ui, x + 24.0f, cursor, labelRoom, switchW, on, off, WardrobeView.t("millida.settings.armor_always", "\u0411\u0440\u043e\u043d\u044f \u043d\u0430\u0434 \u043d\u0438\u043a\u043e\u043c \u0443 \u0432\u0441\u0435\u0445 \u0438 \u0432\u0441\u0435\u0433\u0434\u0430", new Object[0]), settings.armorInfoAlways(), () -> {
            settings.armorInfoAlways(!settings.armorInfoAlways());
            Millida.saveSettings();
        });
        cursor = this.settingRow(ui, x + 24.0f, cursor, labelRoom, switchW, on, off, WardrobeView.t("millida.settings.hide_all", "\u0421\u043a\u0440\u044b\u0442\u044c \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0443 \u0432\u0441\u0435\u0445 \u0438\u0433\u0440\u043e\u043a\u043e\u0432", new Object[0]), visibility.hiddenByKey(), visibility::toggleHidden);
        String close = WardrobeView.t("millida.wardrobe.close", "\u0417\u0430\u043a\u0440\u044b\u0442\u044c", new Object[0]);
        float cw = ui.buttonWidth(close);
        ui.secondary(x + w - 24.0f - cw, cursor += 10.0f, cw, 40.0f, close, true);
        this.hits.add(new Hit(x + w - 24.0f - cw, cursor, cw, 40.0f, () -> {
            this.settingsOpen = false;
        }));
    }

    private float settingRow(Ui ui, float x, float y, float labelRoom, float switchW, String on, String off, String label, boolean enabled, Runnable flip) {
        ui.textMiddle(ui.trim(label, labelRoom), x, y + 20.0f, Ui.FG, false);
        float switchX = x + labelRoom + 16.0f;
        if (enabled) {
            ui.primary(switchX, y, switchW, 40.0f, on, true);
        } else {
            ui.secondary(switchX, y, switchW, 40.0f, off, true);
        }
        this.hits.add(new Hit(switchX, y, switchW, 40.0f, flip));
        return y + 40.0f + 10.0f;
    }

    private void renderConfirm(Ui ui) {
        this.hits.clear();
        ui.backdrop();
        List<CosmeticItem> bill = this.wardrobe.fittingBill();
        int total = this.wardrobe.fittingTotal();
        String question = WardrobeView.t("millida.wardrobe.confirm", "\u0421\u043f\u0438\u0448\u0435\u0442\u0441\u044f %s \u0437\u0430 %s \u0448\u0442. \u041a\u0443\u043f\u0438\u0442\u044c?", total + " " + WardrobeView.rubyWord(total), String.valueOf(bill.size()));
        float w = 380.0f;
        float inner = w - 48.0f;
        List<String> lines = ui.wrap(question, inner, 4);
        float h = 24.0f + (float)lines.size() * (ui.lineHeight() + 3.0f) + 20.0f + 40.0f + 24.0f;
        float x = (ui.width - w) / 2.0f;
        float y = (ui.height - h) / 2.0f;
        ui.window(x, y, w, h);
        float cursor = y + 24.0f;
        for (String line : lines) {
            ui.textTop(line, x + 24.0f, cursor, Ui.FG, false);
            cursor += ui.lineHeight() + 3.0f;
        }
        cursor += 20.0f;
        String yes = WardrobeView.t("millida.wardrobe.buy", "\u041a\u0443\u043f\u0438\u0442\u044c", new Object[0]);
        String no = WardrobeView.t("millida.wardrobe.not_now", "\u041d\u0435 \u0441\u0435\u0439\u0447\u0430\u0441", new Object[0]);
        float yesW = ui.buttonWidth(yes);
        float noW = ui.buttonWidth(no);
        float yesX = x + w - 24.0f - yesW;
        float noX = yesX - 8.0f - noW;
        ui.secondary(noX, cursor, noW, 40.0f, no, true);
        ui.primary(yesX, cursor, yesW, 40.0f, yes, true);
        this.hits.add(new Hit(noX, cursor, noW, 40.0f, () -> {
            this.confirming = false;
        }));
        this.hits.add(new Hit(yesX, cursor, yesW, 40.0f, () -> {
            this.confirming = false;
            this.buy();
        }));
    }

    private void buy() {
        this.buying = true;
        final int place = EmoteWheel.pending();
        final List<CosmeticItem> paying = this.wardrobe.fitting();
        this.wardrobe.buyFitting(new MillidaCore.Bought(){

            @Override
            public void done(List<CosmeticItem> failed) {
                WardrobeView.this.buying = false;
                if (failed.isEmpty()) {
                    if (place >= 0) {
                        for (CosmeticItem bought : paying) {
                            if (bought.slot() != CosmeticSlot.EMOTE) continue;
                            EmoteWheel.put(place, bought.id());
                            EmoteWheel.pendingDone();
                            break;
                        }
                    }
                    WardrobeView.this.toastLater(WardrobeView.t("millida.wardrobe.bought", "\u041a\u0443\u043f\u043b\u0435\u043d\u043e \u2014 \u043c\u043e\u0436\u043d\u043e \u043d\u0430\u0434\u0435\u0432\u0430\u0442\u044c", new Object[0]), false);
                    return;
                }
                StringBuilder names = new StringBuilder();
                for (CosmeticItem item : failed) {
                    if (names.length() > 0) {
                        names.append(", ");
                    }
                    names.append(WardrobeView.label(item));
                }
                WardrobeView.this.toastLater(WardrobeView.t("millida.wardrobe.buy_failed", "\u041d\u0435 \u0443\u0434\u0430\u043b\u043e\u0441\u044c \u043a\u0443\u043f\u0438\u0442\u044c: %s", names.toString()), true);
            }
        });
    }

    private void takePending(Paint paint) {
        String said;
        String link = this.pendingLink;
        if (link != null) {
            this.pendingLink = null;
            paint.openLink(link);
        }
        if ((said = this.pendingToast) != null) {
            this.pendingToast = null;
            this.toast(said, this.pendingToastError);
            if (this.pendingToastError) {
                UiSounds.error();
            } else if (this.pendingEquip) {
                UiSounds.equip();
            }
            this.pendingEquip = false;
        }
    }

    private void toast(String text, boolean error) {
        this.toast = text;
        this.toastError = error;
        this.toastUntil = System.currentTimeMillis() + 3500L;
    }

    private void toastLater(String text, boolean error) {
        this.pendingToastError = error;
        this.pendingToast = text;
    }

    private void equippedLater(String text) {
        this.pendingEquip = true;
        this.toastLater(text, false);
    }

    private void renderToast(Ui ui) {
        if (System.currentTimeMillis() >= this.toastUntil || this.toast.isEmpty()) {
            return;
        }
        float w = Math.min(ui.width - 40.0f, ui.textWidth(this.toast) + 32.0f);
        float h = 40.0f;
        float x = (ui.width - w) / 2.0f;
        float y = ui.height - 16.0f - h - 10.0f;
        ui.window(x, y, w, h);
        ui.textMiddle(ui.trim(this.toast, w - 32.0f), x + 16.0f, y + h / 2.0f, this.toastError ? -38050 : Ui.FG, false);
    }

    public boolean click(int realX, int realY) {
        Ui ui = this.last;
        if (ui == null) {
            return false;
        }
        float mx = ui.units(realX);
        float my = ui.units(realY);
        if (this.renaming != null) {
            this.commitRename();
        }
        for (int i = this.hits.size() - 1; i >= 0; --i) {
            Hit hit = this.hits.get(i);
            if (!Ui.inside(mx, my, hit.x, hit.y, hit.w, hit.h)) continue;
            this.searchFocused = false;
            hit.action.run();
            return true;
        }
        this.searchFocused = false;
        if (this.placing != null || this.capeInfo != null || this.confirming || this.settingsOpen) {
            this.placing = null;
            this.capeInfo = null;
            this.confirming = false;
            this.settingsOpen = false;
            return true;
        }
        if (this.scrollBar != null && Ui.inside(mx, my, this.scrollBar[0], this.scrollBar[1], this.scrollBar[2], this.scrollBar[3])) {
            this.draggingBar = true;
            this.dragTo(my);
            return true;
        }
        if (this.stage != null && realX >= this.stage[0] && realX < this.stage[2] && realY >= this.stage[1] && realY < this.stage[3]) {
            this.turning = true;
            this.lastTurnX = mx;
            this.lastTurnY = my;
            return true;
        }
        return false;
    }

    public boolean drag(int realX, int realY) {
        Ui ui = this.last;
        if (ui == null) {
            return false;
        }
        if (this.draggingBar) {
            this.dragTo(ui.units(realY));
            return true;
        }
        if (!this.turning) {
            return false;
        }
        float mx = ui.units(realX);
        float my = ui.units(realY);
        this.previewYaw = DragTurn.limit(DragTurn.yaw(this.previewYaw, mx - this.lastTurnX), this.turnLimit);
        this.previewPitch = DragTurn.pitch(this.previewPitch, my - this.lastTurnY);
        this.lastTurnX = mx;
        this.lastTurnY = my;
        return true;
    }

    public void release() {
        this.turning = false;
        this.draggingBar = false;
    }

    private void dragTo(float mouseY) {
        if (this.scrollBar == null || this.maxScroll <= 0.0f) {
            return;
        }
        float thumb = this.scrollBar[4];
        float room = Math.max(1.0f, this.scrollBar[3] - thumb);
        float at = mouseY - this.scrollBar[1] - thumb / 2.0f;
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll, this.maxScroll * (at / room)));
    }

    public boolean scroll(int realX, int realY, double amount) {
        if (!this.overlayFree() || amount == 0.0) {
            return !this.overlayFree();
        }
        if (this.stage != null && realX >= this.stage[0] && realX < this.stage[2] && realY >= this.stage[1] && realY < this.stage[3]) {
            previewZoom *= amount > 0.0 ? 1.15f : 0.86956525f;
            previewZoom = Math.max(0.6f, Math.min(3.0f, previewZoom));
            return true;
        }
        Ui ui = this.last;
        if (ui != null && this.fittingBox != null && this.fittingOverflow > 0.0f && Ui.inside(ui.units(realX), ui.units(realY), this.fittingBox[0], this.fittingBox[1], this.fittingBox[2], this.fittingBox[3])) {
            this.fittingScroll = Math.max(0.0f, Math.min(this.fittingOverflow, this.fittingScroll - (float)amount * 60.0f));
            return true;
        }
        this.scroll = Math.max(0.0f, Math.min(this.maxScroll, this.scroll - (float)amount * 60.0f));
        return true;
    }

    public boolean type(char character) {
        if (!this.overlayFree() || character < ' ' || character == '\u007f') {
            return false;
        }
        if (this.renaming != null) {
            if (this.draft.length() < 24) {
                this.draft = this.draft + character;
            }
            return true;
        }
        this.searchFocused = true;
        if (this.search.length() < 48) {
            this.search = this.search + character;
            this.scroll = 0.0f;
        }
        return true;
    }

    public boolean backspace() {
        if (this.renaming != null) {
            if (!this.draft.isEmpty()) {
                this.draft = this.draft.substring(0, this.draft.length() - 1);
            }
            return true;
        }
        if (!this.searchFocused || this.search.isEmpty()) {
            return false;
        }
        this.search = this.search.substring(0, this.search.length() - 1);
        this.scroll = 0.0f;
        return true;
    }

    public boolean enter() {
        if (this.renaming == null) {
            return false;
        }
        this.commitRename();
        return true;
    }

    private void commitRename() {
        String id = this.renaming;
        this.renaming = null;
        UUID owner = this.wardrobe.owner();
        Millida.core().outfits().put(owner, Outfits.rename(Millida.core().outfits().of(owner), id, this.draft));
    }

    public boolean escape() {
        if (this.renaming != null) {
            this.renaming = null;
            return true;
        }
        if (!this.overlayFree()) {
            this.confirming = false;
            this.capeInfo = null;
            this.placing = null;
            this.settingsOpen = false;
            return true;
        }
        if (!this.search.isEmpty()) {
            this.search = "";
            this.scroll = 0.0f;
            return true;
        }
        return false;
    }

    private static String channelLabel(String channel) {
        if (channel == null) {
            return null;
        }
        switch (channel) {
            case "ACHIEVEMENT": {
                return WardrobeView.t("millida.wardrobe.channel_achievement", "\u0414\u043e\u0441\u0442\u0438\u0436\u0435\u043d\u0438\u0435", new Object[0]);
            }
            case "HOURS": {
                return WardrobeView.t("millida.wardrobe.channel_hours", "\u0427\u0430\u0441\u044b \u0432 \u0438\u0433\u0440\u0435", new Object[0]);
            }
            case "QUEST": {
                return WardrobeView.t("millida.wardrobe.channel_quest", "\u0417\u0430\u0434\u0430\u043d\u0438\u0435", new Object[0]);
            }
            case "SEASON": {
                return WardrobeView.t("millida.wardrobe.channel_season", "\u0421\u0435\u0437\u043e\u043d", new Object[0]);
            }
            case "PLUS_MONTH": {
                return WardrobeView.t("millida.wardrobe.channel_plus", "PLUS", new Object[0]);
            }
            case "WELCOME": {
                return WardrobeView.t("millida.wardrobe.channel_welcome", "\u041f\u043e\u0434\u0430\u0440\u043e\u043a", new Object[0]);
            }
        }
        return null;
    }

    static String label(CosmeticItem item) {
        return WardrobeView.label(item, null);
    }

    static String label(CosmeticItem item, String variant) {
        String own = item.name(variant);
        if (own != null && !own.equals(item.name())) {
            return own;
        }
        String key = "millida.cosmetic." + item.id();
        String said = class_1074.method_4662((String)key, (Object[])new Object[0]);
        return said.equals(key) ? item.name() : said;
    }

    static String t(String key, String fallback, Object ... args) {
        String said = class_1074.method_4662((String)key, (Object[])args);
        if (!said.equals(key)) {
            return said;
        }
        return args.length == 0 ? fallback : String.format(fallback, args);
    }

    static String rubyWord(int count) {
        int tens = Math.abs(count) % 100;
        int ones = tens % 10;
        if (tens > 10 && tens < 20) {
            return "\u0440\u0443\u0431\u0438\u043d\u043e\u0432";
        }
        if (ones == 1) {
            return "\u0440\u0443\u0431\u0438\u043d";
        }
        if (ones >= 2 && ones <= 4) {
            return "\u0440\u0443\u0431\u0438\u043d\u0430";
        }
        return "\u0440\u0443\u0431\u0438\u043d\u043e\u0432";
    }

    private static final class Hit {
        final float x;
        final float y;
        final float w;
        final float h;
        final Runnable action;

        Hit(float x, float y, float w, float h, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.action = action;
        }
    }

    private static final class Grid {
        final float left;
        final float top;
        final float width;
        final float height;
        final int columns;
        final float tile;
        final float tileHeight;
        int index;
        final float gap;

        Grid(float left, float top, float width, float height, float tileHeight) {
            this(left, top, width, height, tileHeight, Math.max(1, (int)((width + 10.0f) / 166.0f)), 10.0f);
        }

        Grid(float left, float top, float width, float height, float tileHeight, int columns, float gap) {
            this.left = left;
            this.top = top;
            this.width = width;
            this.height = height;
            this.columns = columns;
            this.gap = gap;
            this.tile = (width - (float)(columns - 1) * gap) / (float)columns;
            this.tileHeight = tileHeight;
        }

        float x(int at) {
            return this.left + (float)(at % this.columns) * (this.tile + this.gap);
        }

        float y(int at, float scroll) {
            return this.top - scroll + (float)(at / this.columns) * (this.tileHeight + this.gap);
        }

        float content(int count) {
            int rows = (count + this.columns - 1) / this.columns;
            return (float)rows * this.tileHeight + (float)Math.max(0, rows - 1) * this.gap;
        }
    }

    private static final class Card {
        String name;
        Object art;
        boolean artPending;
        String fallbackIcon;
        Rarity rarity;
        boolean on;
        boolean trying;
        boolean locked;
        boolean loading;
        boolean action;
        int price = -1;
        String status;
        int statusColor = Ui.FG_FAINT;
        Runnable click;
        Runnable rename;
        Runnable remove;
        String badge;
        Runnable badgeClick;
        List<Object> collage;
        int progress = -1;
        float aspect = 1.0f;
        CosmeticItem item;

        private Card() {
        }
    }
}

