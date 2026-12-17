/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.gfx.Brand;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.gfx.PxArt;
import net.millida.core.hud.gfx.Type;
import net.millida.core.hud.theme.Theme;
import net.millida.core.hud.view.Hits;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuLook;
import net.millida.core.hud.view.ModCatalogPane;
import net.millida.core.hud.view.ModDraw;
import net.millida.core.hud.view.ModIcons;
import net.millida.core.hud.view.Motion;
import net.millida.core.hud.view.RewindPage;
import net.millida.core.i18n.Lang;
import net.millida.core.mods.ModCatalog;
import net.millida.core.mods.ModConfigs;
import net.millida.core.mods.ModConflicts;
import net.millida.core.mods.ModDrop;
import net.millida.core.mods.ModInstaller;
import net.millida.core.mods.ModLibrary;
import net.millida.core.mods.ModList;
import net.millida.core.mods.ModManager;
import net.millida.core.mods.ModUpdates;
import net.millida.core.mods.hot.Hotload;
import net.millida.core.packs.PackCatalog;
import net.millida.core.sound.UiSounds;

public final class ModScreenView {
    static final String AGENT = "MillidaMod";
    static final float ROW = 70.0f;
    static final float ICON = 52.0f;
    static final float CHILD = 26.0f;
    static final float FOOTER = 44.0f;
    static final long DOUBLE_CLICK = 250L;
    private static volatile Services services;
    private static ModList.Sorting sorting;
    private static ModList.Libraries libraries;
    private static final ExecutorService WORKER;
    private final Hud hud;
    private final Host host;
    private final boolean embedded;
    private final Hits hits = new Hits();
    private final Motion motion = new Motion();
    private final ModIcons icons = new ModIcons();
    private final ModCatalogPane catalog = new ModCatalogPane(this);
    private MenuLook look = new MenuLook(0.66f);
    private Place place = Place.INSTALLED;
    private long frame;
    private long openedAt;
    private long lastNow;
    private String notice;
    private long noticeAt;
    private int windowX;
    private int windowY;
    private int windowW;
    private int windowH;
    private ModManager manager;
    private File managerDir;
    private boolean fresh;
    private boolean scanned;
    private ModList list = ModList.empty();
    private List<ModConflicts.Finding> conflicts = Collections.emptyList();
    private volatile List<ModUpdates.Update> updates;
    private List<ModUpdates.Update> appliedUpdates;
    private boolean updatesAsked;
    private final Set<String> updateJobs = new LinkedHashSet<String>();
    private final Map<String, Boolean> configs = new HashMap<String, Boolean>();
    private final Set<String> configErrors = new HashSet<String>();
    private final ModList.Configs configLookup = new ModList.Configs(){

        @Override
        public boolean has(String modId) {
            return ModScreenView.this.hasConfig(modId);
        }
    };
    private ModList.Terms terms;
    private final StringBuilder query = new StringBuilder();
    private boolean filtersShown;
    private final Set<String> expanded = new HashSet<String>();
    private List<ModList.Row> rows = Collections.emptyList();
    private boolean rowsDirty = true;
    private String selectedKey;
    private int listScroll;
    private int listScrollMax;
    private int descScroll;
    private int descScrollMax;
    private int listTop;
    private int listBottom;
    private float listX;
    private float listW;
    private int descTop;
    private int descBottom;
    private float descX;
    private float descW;
    private String lastClickKey;
    private long lastClickAt;
    private String tooltip;
    private int tooltipX;
    private int tooltipY;
    private List<File> pendingDrop;
    private volatile ModDrop.Result dropResult;

    static void services(Services value) {
        services = value;
    }

    static synchronized Services services() {
        if (services == null) {
            services = ModScreenView.online();
        }
        return services;
    }

    private static Services online() {
        final ModCatalog catalog = ModCatalog.online(AGENT);
        final PackCatalog pictures = PackCatalog.online(AGENT);
        final ModInstaller installer = new ModInstaller(AGENT);
        final ModUpdates updates = new ModUpdates(AGENT);
        return new Services(){

            @Override
            public ModCatalog catalog() {
                return catalog;
            }

            @Override
            public PackCatalog pictures() {
                return pictures;
            }

            @Override
            public ModInstaller installer() {
                return installer;
            }

            @Override
            public void updates(List<ModLibrary.Mod> mods, String gameVersion, String loader, ModUpdates.Done done) {
                updates.check(mods, gameVersion, loader, done);
            }
        };
    }

    ModScreenView(Hud hud, Host host, boolean embedded) {
        this.hud = hud;
        this.host = host;
        this.embedded = embedded;
    }

    public static ModScreenView of(Hud hud, Host host) {
        return new ModScreenView(hud, host, false);
    }

    MenuLook look() {
        return this.look;
    }

    Hits hits() {
        return this.hits;
    }

    Motion motion() {
        return this.motion;
    }

    long frame() {
        return this.frame;
    }

    void say(String text) {
        this.notice = text;
        this.noticeAt = this.lastNow;
    }

    float hover(String key, boolean over, long now) {
        return this.motion.to(key, over ? 1.0f : 0.0f, now, 120L);
    }

    private ModManager manager() {
        File dir;
        HudHooks.Sources sources = HudHooks.sources();
        File file = dir = sources == null ? null : sources.gameDir();
        if (dir == null) {
            return null;
        }
        if (this.manager == null || !dir.equals(this.managerDir)) {
            String loader = sources.loaderName();
            this.managerDir = dir;
            this.manager = ModManager.forGame(dir, loader == null ? null : loader.toLowerCase(Locale.ROOT), sources.gameVersion());
            this.scanned = false;
            this.updates = null;
            this.appliedUpdates = null;
            this.updatesAsked = false;
            this.rescan();
        }
        return this.manager;
    }

    void rescan() {
        final ModManager target = this.manager;
        if (target == null) {
            return;
        }
        WORKER.execute(new Runnable(){

            /*
             * WARNING - Removed try catching itself - possible behaviour change.
             */
            @Override
            public void run() {
                target.rescan();
                ModScreenView modScreenView = ModScreenView.this;
                synchronized (modScreenView) {
                    if (ModScreenView.this.manager == target) {
                        ModScreenView.this.fresh = true;
                    }
                }
            }
        });
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void settle(ModManager m, long now) {
        ModDrop.Result dropped;
        List<ModUpdates.Update> found;
        boolean rescanned;
        ModScreenView modScreenView = this;
        synchronized (modScreenView) {
            rescanned = this.fresh;
            this.fresh = false;
        }
        if (rescanned) {
            this.scanned = true;
            this.list = ModList.build(m.library().mods(), Collections.emptySet());
            this.appliedUpdates = null;
            this.rowsDirty = true;
            this.conflicts = ModConflicts.find(m.library().mods(), m.loader(), m.gameVersion(), m.changes());
            if (!this.updatesAsked) {
                this.updatesAsked = true;
                this.askUpdates(m);
            }
        }
        if ((found = this.updates) != null && found != this.appliedUpdates) {
            this.appliedUpdates = found;
            HashSet<String> files = new HashSet<String>();
            for (ModUpdates.Update each : found) {
                files.add(each.file);
            }
            this.list.updates(files);
            this.rowsDirty = true;
        }
        if ((dropped = this.dropResult) != null) {
            this.dropResult = null;
            this.copiedToast(m, dropped);
        }
        this.catalog.settle(m, now);
        ModInstaller installer = ModScreenView.services().installer();
        Iterator<String> it = this.updateJobs.iterator();
        while (it.hasNext()) {
            ModInstaller.Job job = installer.job(it.next());
            if (job == null || job.state == ModInstaller.State.READY) {
                it.remove();
                this.rescan();
                continue;
            }
            if (job.state != ModInstaller.State.FAILED && job.state != ModInstaller.State.NOT_AVAILABLE) continue;
            this.say(Lang.tr("mods.screen.install_failed"));
            it.remove();
        }
    }

    private void askUpdates(ModManager m) {
        this.updates = null;
        ModScreenView.services().updates(m.library().mods(), m.gameVersion(), m.loader(), new ModUpdates.Done(){

            @Override
            public void done(List<ModUpdates.Update> result) {
                ModScreenView.this.updates = result == null ? Collections.emptyList() : result;
            }
        });
    }

    private ModUpdates.Update updateFor(String file) {
        List<ModUpdates.Update> found = this.updates;
        if (found == null) {
            return null;
        }
        for (ModUpdates.Update each : found) {
            if (!each.file.equals(file)) continue;
            return each;
        }
        return null;
    }

    private void startUpdate(ModManager m, ModUpdates.Update update) {
        if (ModScreenView.services().installer().job("update:" + update.file) != null) {
            return;
        }
        ModUpdates.apply(ModScreenView.services().installer(), update, m.modsDir(), m.gameDir(), m.changes());
        this.updateJobs.add("update:" + update.file);
        UiSounds.equip();
    }

    boolean hasConfig(String modId) {
        boolean has;
        if (modId == null || modId.isEmpty() || this.configErrors.contains(modId)) {
            return false;
        }
        Boolean known = this.configs.get(modId);
        if (known != null) {
            return known;
        }
        ModConfigs bridge = ModConfigs.current();
        try {
            has = bridge != null && bridge.has(modId);
        }
        catch (LinkageError | RuntimeException broken) {
            this.configErrors.add(modId);
            has = false;
        }
        this.configs.put(modId, has);
        return has;
    }

    private void openConfig(ModList.Entry entry) {
        boolean opened;
        ModConfigs bridge = ModConfigs.current();
        try {
            opened = bridge != null && bridge.open(entry.id);
        }
        catch (LinkageError | RuntimeException broken) {
            opened = false;
        }
        if (!opened) {
            this.configErrors.add(entry.id);
            this.configs.remove(entry.id);
            this.rowsDirty = true;
            this.say(Lang.tr("mods.screen.configure_error", entry.name));
        }
    }

    private ModList.Terms terms() {
        if (this.terms == null) {
            this.terms = new ModList.Terms(Lang.tr("mods.screen.terms.library"), Lang.tr("mods.screen.terms.client"), Lang.tr("mods.screen.terms.deprecated"), Lang.tr("mods.screen.terms.modpack"), Lang.tr("mods.screen.terms.configurable"), Lang.tr("mods.screen.terms.update"));
        }
        return this.terms;
    }

    private List<ModList.Row> rows() {
        if (this.rowsDirty) {
            this.rowsDirty = false;
            this.rows = this.list.rows(this.query.toString(), sorting, libraries, this.expanded, this.configLookup, this.terms());
        }
        return this.rows;
    }

    private ModList.Entry selected(List<ModList.Row> shown) {
        ModList.Entry entry = this.list.byKey(this.selectedKey);
        if (entry == null && !shown.isEmpty()) {
            entry = shown.get((int)0).entry;
            this.selectedKey = entry.key;
        }
        return entry;
    }

    private void select(ModList.Entry entry) {
        if (entry != null && !entry.key.equals(this.selectedKey)) {
            this.selectedKey = entry.key;
            this.descScroll = 0;
        }
    }

    public synchronized void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        this.begin(now);
        Theme theme = this.hud.theme();
        this.motion.frame(theme, false, now);
        if (this.openedAt == 0L) {
            this.openedAt = now;
        }
        float intro = theme.curve(Math.min(1.0f, (float)(now - this.openedAt) / 220.0f));
        Gfx.pushAlpha(intro);
        theme.backdrop(canvas, width, height);
        HudSettings settings = this.hud.settings();
        this.look = MenuLook.fit(width, height, settings != null && MenuLook.modern(settings.theme()), (float)(settings == null ? 100 : settings.menuScale()) / 100.0f);
        int ww = this.look.ui(1200.0f);
        int wh = this.look.ui(780.0f);
        this.windowX = (width - ww) / 2;
        this.windowY = (height - wh) / 2;
        this.windowW = ww;
        this.windowH = wh;
        canvas.push();
        canvas.translate(0.0f, (1.0f - intro) * this.look.u(16.0f));
        this.look.window(canvas, this.windowX, this.windowY, ww, wh);
        float x = (float)this.windowX + this.look.u(24.0f);
        float w = this.look.u(1152.0f);
        this.titleBar(canvas, x, (float)this.windowY + this.look.u(22.0f), w, mouseX, mouseY, now);
        this.content(canvas, x, (float)this.windowY + this.look.u(88.0f), w, (float)(this.windowY + wh) - this.look.u(22.0f), mouseX, mouseY, now);
        canvas.pop();
        this.overlays(canvas, width, height, (float)(this.windowY + wh) - this.look.u(30.0f) - this.look.u(44.0f), mouseX, mouseY, now);
        Gfx.popAlpha();
    }

    synchronized void renderIn(HudCanvas canvas, MenuLook given, int screenWidth, int screenHeight, int x, int y, int width, int height, int mouseX, int mouseY, long now) {
        this.begin(now);
        this.motion.frame(this.hud.theme(), false, now);
        this.look = given;
        this.windowX = x;
        this.windowY = y;
        this.windowW = width;
        this.windowH = height;
        this.switcher(canvas, x, y, width, mouseX, mouseY, now);
        this.content(canvas, x, (float)y + this.look.u(64.0f), width, y + height, mouseX, mouseY, now);
        this.overlays(canvas, screenWidth, screenHeight, (float)(y + height) - this.look.u(44.0f) - this.look.u(8.0f), mouseX, mouseY, now);
    }

    private void begin(long now) {
        this.hits.clear();
        ++this.frame;
        this.lastNow = now;
        this.tooltip = null;
    }

    private void overlays(HudCanvas canvas, int width, int height, float toastBottom, int mouseX, int mouseY, long now) {
        if (this.pendingDrop != null) {
            this.dropPopup(canvas, width, height, mouseX, mouseY, now);
        }
        this.toast(canvas, width, toastBottom, now);
        if (this.tooltip != null && this.pendingDrop == null) {
            this.drawTooltip(canvas, width);
        }
    }

    private void titleBar(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float logo = this.look.u(32.0f);
        Brand.draw(canvas, Brand.status(), x + this.look.u(2.0f), y + this.look.u(8.0f), logo);
        float nameX = x + this.look.u(2.0f) + logo + this.look.u(12.0f);
        float nameSize = this.look.u(20.0f);
        float nameW = Type.draw(canvas, "MILLIDA", nameX, y + (this.look.u(48.0f) - nameSize * 1.2f) / 2.0f, Type.Face.BRAND, nameSize, -1183762);
        Type.draw(canvas, "\u00ae", nameX + nameW + this.look.u(3.0f), y + this.look.u(14.0f), Type.Face.BRAND, this.look.u(10.0f), -1460801554);
        Type.draw(canvas, Lang.tr("mods.screen.title"), nameX + nameW + this.look.u(25.0f), y + this.look.u(16.0f), Type.Face.BOLD, this.look.u(14.0f), -1460801554);
        this.switcher(canvas, x, y + this.look.u(4.0f), width, mouseX, mouseY, now);
    }

    private void switcher(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float sx;
        String[] labels = new String[]{Lang.tr("mods.screen.tab.installed"), Lang.tr("mods.screen.tab.catalog")};
        String[] glyphs = new String[]{"folder", "bag"};
        Place[] targets = new Place[]{Place.INSTALLED, Place.CATALOG};
        float h = this.look.u(36.0f);
        float size = this.look.u(13.5f);
        float icon = this.look.u(18.0f);
        float pad = this.look.u(6.0f);
        float gap = this.look.u(8.0f);
        float[] widths = new float[labels.length];
        float total = -gap;
        for (int i = 0; i < labels.length; ++i) {
            String count = i == 0 && this.scanned ? String.valueOf(this.list.roots().size()) : null;
            widths[i] = this.look.u(38.0f) + icon + Type.width(canvas, labels[i], Type.Face.BOLD, size) + (count == null ? 0.0f : Type.width(canvas, count, Type.Face.REGULAR, size) + this.look.u(8.0f));
            total += widths[i] + gap;
        }
        float cx = sx = x + (width - total) / 2.0f;
        for (int i = 0; i < labels.length; ++i) {
            final Place target = targets[i];
            float w = widths[i];
            float sy = y + this.look.u(6.0f);
            boolean on = this.place == target;
            boolean over = Hits.over(mouseX, mouseY, Math.round(cx), Math.round(sy), Math.round(w), Math.round(h));
            float lit = this.hover("tab:" + (Object)((Object)target), over, now);
            this.look.switchTab(canvas, cx, sy, w, h, on, lit);
            int ink = on ? MenuLook.ACCENT : MenuLook.mix(-2131890194, -1183762, lit);
            float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
            float ix = cx + this.look.u(16.0f);
            PxArt.icon(canvas, glyphs[i], ix, sy + (h - icon) / 2.0f - lift, icon, false, ink);
            float tx = ix + icon + this.look.u(10.0f);
            float tw = Type.draw(canvas, labels[i], tx, sy + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
            if (i == 0 && this.scanned) {
                Type.draw(canvas, String.valueOf(this.list.roots().size()), tx + tw + this.look.u(8.0f), sy + (h - size * 1.2f) / 2.0f - lift, Type.Face.REGULAR, size, -2131890194);
            }
            this.hits.add(Math.round(cx), Math.round(sy), Math.round(w), Math.round(h), new Runnable(){

                @Override
                public void run() {
                    if (ModScreenView.this.place != target) {
                        UiSounds.tab();
                    }
                    ModScreenView.this.place = target;
                }
            });
            cx += w + gap;
        }
    }

    private void content(HudCanvas canvas, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        int my;
        ModManager m = this.manager();
        if (m == null) {
            ModDraw.empty(this.look, canvas, x, top, width, bottom, Lang.tr("mods.screen.unavailable"), Lang.tr("mods.screen.unavailable_hint"));
            this.footer(canvas, null, x, bottom - this.look.u(44.0f), width, mouseX, mouseY, now);
            return;
        }
        this.settle(m, now);
        float footerY = bottom - this.look.u(44.0f);
        float bodyBottom = footerY - this.look.u(14.0f);
        boolean popup = this.pendingDrop != null;
        int mx = popup ? -100000 : mouseX;
        int n = my = popup ? -100000 : mouseY;
        if (this.place == Place.CATALOG) {
            this.catalog.body(canvas, m, x, top, width, bodyBottom, mx, my, now);
        } else {
            this.installed(canvas, m, x, top, width, bodyBottom, mx, my, now);
        }
        this.footer(canvas, m, x, footerY, width, mx, my, now);
    }

    private void installed(HudCanvas canvas, ModManager m, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        float gap = this.look.u(16.0f);
        float leftW = (width - gap) / 2.0f;
        List<ModList.Row> shown = this.rows();
        ModList.Entry chosen = this.selected(shown);
        this.searchRow(canvas, x, top, leftW, mouseX, mouseY, now);
        float filterY = top + this.look.u(52.0f);
        this.filterRow(canvas, shown, x, filterY, leftW, mouseX, mouseY, now);
        float panelTop = filterY + this.look.u(46.0f);
        this.listPane(canvas, m, shown, chosen, x, panelTop, leftW, bottom, mouseX, mouseY, now);
        float rx = x + leftW + gap;
        float rw = width - leftW - gap;
        if (this.host.drops()) {
            this.dropInfo(canvas, rx, top, rw);
        }
        this.detailPane(canvas, m, chosen, rx, top + this.look.u(52.0f), rw, bottom, mouseX, mouseY, now);
    }

    private void searchRow(HudCanvas canvas, float x, float y, float width, int mouseX, int mouseY, long now) {
        float h = this.look.u(40.0f);
        float fw = width - h - this.look.u(8.0f);
        this.look.field(canvas, x, y, fw, h, this.query.toString(), Lang.tr("mods.screen.search"), this.place == Place.INSTALLED, now);
        PxArt.icon(canvas, "search", x + fw - this.look.u(30.0f), y + (h - this.look.u(16.0f)) / 2.0f, this.look.u(16.0f), true, -2131890194);
        float bx = x + fw + this.look.u(8.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(bx), Math.round(y), Math.round(h), Math.round(h));
        this.look.iconButton(canvas, bx, y, h, h, "filter", this.hover("mods:filters", over, now), this.filtersShown);
        if (over) {
            this.tooltip(Lang.tr("mods.screen.toggle_filters"), mouseX, mouseY);
        }
        this.hits.add(Math.round(bx), Math.round(y), Math.round(h), Math.round(h), new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.filtersShown = !ModScreenView.this.filtersShown;
            }
        });
    }

    private void filterRow(HudCanvas canvas, List<ModList.Row> shown, float x, float y, float width, int mouseX, int mouseY, long now) {
        String text;
        float h = this.look.u(34.0f);
        float right = x + width;
        if (this.filtersShown) {
            String libs = Lang.tr("mods.screen.libraries", Lang.tr("mods.screen.libraries." + libraries.name().toLowerCase(Locale.ROOT)));
            String sort = Lang.tr("mods.screen.sorting", Lang.tr("mods.screen.sorting." + sorting.name().toLowerCase(Locale.ROOT)));
            float lw = ModDraw.buttonWidth(this.look, canvas, libs, null);
            float sw = ModDraw.buttonWidth(this.look, canvas, sort, null);
            float lx = right - lw;
            boolean overLibs = Hits.over(mouseX, mouseY, Math.round(lx), Math.round(y), Math.round(lw), Math.round(h));
            ModDraw.button(this.look, canvas, this.hits, lx, y, h, libs, null, MenuLook.Kind.DARK, true, this.hover("mods:libs", overLibs, now), null);
            this.hits.add(Math.round(lx), Math.round(y), Math.round(lw), Math.round(h), new Hits.Action(){

                @Override
                public void run(int button) {
                    libraries = libraries.cycle(button == 1 || ModScreenView.this.shift());
                    ModScreenView.this.rowsDirty = true;
                }
            });
            float sx = lx - this.look.u(6.0f) - sw;
            boolean overSort = Hits.over(mouseX, mouseY, Math.round(sx), Math.round(y), Math.round(sw), Math.round(h));
            ModDraw.button(this.look, canvas, this.hits, sx, y, h, sort, null, MenuLook.Kind.DARK, true, this.hover("mods:sort", overSort, now), null);
            this.hits.add(Math.round(sx), Math.round(y), Math.round(sw), Math.round(h), new Hits.Action(){

                @Override
                public void run(int button) {
                    sorting = sorting.cycle(button == 1 || ModScreenView.this.shift());
                    ModScreenView.this.rowsDirty = true;
                }
            });
            right = sx - this.look.u(12.0f);
        }
        ModList.Counts counts = this.list.counts(shown, libraries, this.configLookup);
        String full = ModScreenView.countText(counts, true);
        String brief = ModScreenView.countText(counts, false);
        float size = this.look.u(12.5f);
        String string = Type.width(canvas, full, Type.Face.REGULAR, size) <= right - x ? full : (text = Type.width(canvas, brief, Type.Face.REGULAR, size) <= right - x ? brief : null);
        if (text != null && this.scanned) {
            Type.draw(canvas, text, x + this.look.u(2.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, -1460801554);
        }
    }

    static String countText(ModList.Counts counts, boolean withLibraries) {
        String mods = ModScreenView.number(counts.mods, counts.modsTotal);
        String text = Lang.tr("mods.screen.count.mods." + ModScreenView.plural(counts.modsTotal), mods);
        if (withLibraries && counts.libraries > 0) {
            text = Lang.tr("mods.screen.count.and_libraries." + ModScreenView.plural(counts.librariesTotal), text, ModScreenView.number(counts.libraries, counts.librariesTotal));
        }
        return text;
    }

    private static String number(int shown, int total) {
        return shown == total ? String.valueOf(total) : shown + "/" + total;
    }

    static String plural(int n) {
        int tens = n % 100;
        int units = n % 10;
        if (units == 1 && tens != 11) {
            return "one";
        }
        if (units >= 2 && units <= 4 && (tens < 12 || tens > 14)) {
            return "few";
        }
        return "many";
    }

    private boolean shift() {
        boolean glfw = "glfw".equals(this.hud.keySpace());
        for (int code : glfw ? Hub.SHIFT_GLFW : Hub.SHIFT_LWJGL) {
            if (!this.hud.keyHeld(code)) continue;
            return true;
        }
        return false;
    }

    private void listPane(HudCanvas canvas, ModManager m, List<ModList.Row> shown, ModList.Entry chosen, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        this.look.panel(canvas, x, top, width, bottom - top);
        float pad = this.look.u(8.0f);
        this.listX = x;
        this.listW = width;
        this.listTop = Math.round(top + pad);
        this.listBottom = Math.round(bottom - pad);
        if (!this.scanned && shown.isEmpty()) {
            this.listScrollMax = 0;
            ModDraw.spinner(this.look, canvas, x + width / 2.0f, (top + bottom) / 2.0f, this.look.u(12.0f), now);
            return;
        }
        if (shown.isEmpty()) {
            this.listScrollMax = 0;
            boolean none = this.list.all().isEmpty();
            ModDraw.empty(this.look, canvas, x, top, width, bottom, Lang.tr(none ? "mods.screen.empty" : "mods.screen.not_found"), Lang.tr(none ? "mods.screen.empty_hint" : "mods.screen.not_found_hint"));
            return;
        }
        float rowH = this.look.u(70.0f);
        int content = Math.round((float)shown.size() * rowH);
        this.listScrollMax = Math.max(0, content - (this.listBottom - this.listTop));
        this.listScroll = Math.max(0, Math.min(this.listScroll, this.listScrollMax));
        int live = mouseY >= this.listTop && mouseY < this.listBottom ? mouseY : -100000;
        canvas.clip(Math.round(x), this.listTop, Math.round(x + width), this.listBottom);
        int first = this.hits.size();
        float rowX = x + pad;
        float rowW = width - pad * 2.0f - this.look.u(10.0f);
        for (int i = 0; i < shown.size(); ++i) {
            float ry = (float)(this.listTop - this.listScroll) + (float)i * rowH;
            if (ry + rowH < (float)this.listTop || ry > (float)this.listBottom) continue;
            this.row(canvas, m, shown.get(i), chosen, rowX, ry, rowW, rowH, mouseX, live, now);
        }
        this.hits.clip(first, this.listTop, this.listBottom);
        canvas.unclip();
        ModDraw.scrollbar(this.look, canvas, x + width - pad - this.look.u(6.0f), this.listTop, this.listBottom - this.listTop, content, this.listScroll);
    }

    private void row(HudCanvas canvas, ModManager m, final ModList.Row row, ModList.Entry chosen, float x, float y, float w, float h, int mouseX, int mouseY, long now) {
        String up;
        ModLibrary.Mod file;
        ModList.Entry entry = row.entry;
        float indent = row.child ? this.look.u(26.0f) : 0.0f;
        float ex = x + indent;
        float ew = w - indent;
        boolean over = Hits.over(mouseX, mouseY, Math.round(ex), Math.round(y), Math.round(ew), Math.round(h));
        boolean picked = chosen != null && chosen.key.equals(entry.key);
        float lit = this.hover("mods:row:" + entry.key, over, now);
        if (picked || lit > 0.01f) {
            ModDraw.plate(this.look, canvas, ex, y + this.look.u(2.0f), ew, h - this.look.u(4.0f), lit);
        }
        if (picked) {
            ModDraw.ring(this.look, canvas, ex, y + this.look.u(2.0f), ew, h - this.look.u(4.0f), MenuLook.ACCENT);
        }
        if (row.child) {
            float lx = x + this.look.u(10.0f);
            float mid = y + h / 2.0f;
            Gfx.rect(canvas, lx, y, this.look.u(2.0f), row.last ? h / 2.0f : h, -2131890194);
            Gfx.rect(canvas, lx, mid, indent - this.look.u(12.0f), this.look.u(2.0f), -2131890194);
        }
        float icon = this.look.u(52.0f);
        float ix = ex + this.look.u(9.0f);
        float iy = y + (h - icon) / 2.0f;
        this.entryIcon(canvas, entry, ix, iy, icon);
        boolean overIcon = Hits.over(mouseX, mouseY, Math.round(ix), Math.round(iy), Math.round(icon), Math.round(icon));
        if (row.parent) {
            this.childBadge(canvas, row, ix, iy, icon);
            if (over) {
                Gfx.rect(canvas, ix, iy, icon, icon, ModDraw.tint(-16777216, overIcon ? 153 : 102));
                String glyph = this.expanded.contains(entry.key) ? "chev-d" : "chev-r";
                PxArt.icon(canvas, glyph, ix + icon * 0.25f, iy + icon * 0.25f, icon * 0.5f, true, -1183762);
            }
        } else if (over && this.hasConfig(entry.id)) {
            Gfx.rect(canvas, ix, iy, icon, icon, ModDraw.tint(-16777216, overIcon ? 153 : 102));
            PxArt.icon(canvas, "settings", ix + icon * 0.25f, iy + icon * 0.25f, icon * 0.5f, true, overIcon ? -1183762 : -1460801554);
        }
        ModManager.Badge state = (file = entry.file) == null ? ModManager.Badge.ON : m.badge(file);
        boolean running = state == ModManager.Badge.ON || state == ModManager.Badge.ON_AFTER_RESTART;
        float tx = ix + icon + this.look.u(12.0f);
        float right = ex + ew - this.look.u(10.0f);
        if (state != ModManager.Badge.ON && !entry.nested()) {
            String label = ModScreenView.stateLabel(state);
            float sw = ModDraw.tagWidth(this.look, canvas, label);
            ModDraw.tag(this.look, canvas, right -= sw, y + this.look.u(10.0f), label, this.stateFill(state), ModScreenView.stateInk(state));
            right -= this.look.u(6.0f);
        }
        if (file != null && !entry.nested() && this.conflictsOf(file).size() > 0) {
            float a = this.look.u(16.0f);
            PxArt.icon(canvas, "alert", right -= a, y + this.look.u(13.0f), a, true, -1750963);
            right -= this.look.u(6.0f);
        }
        float nameSize = this.look.u(14.0f);
        String name = HudMenu.fitBold(canvas, entry.name, right - tx, nameSize);
        float nw = Type.draw(canvas, name, tx, y + this.look.u(12.0f), Type.Face.BOLD, nameSize, running ? -1183762 : -1460801554);
        float bx = tx + nw + this.look.u(8.0f);
        if ((entry.hasUpdate() || entry.childHasUpdate()) && bx + ModDraw.tagWidth(this.look, canvas, up = Lang.tr("mods.screen.badge.update")) < right) {
            bx += ModDraw.tag(this.look, canvas, bx, y + this.look.u(10.0f), up, MenuLook.ACCENT, MenuLook.ON_ACCENT) + this.look.u(5.0f);
        }
        this.badges(canvas, entry, bx, y + this.look.u(10.0f), right);
        float ly = y + this.look.u(34.0f);
        String summary = entry.description.isEmpty() ? (entry.real ? entry.file.file : "") : entry.description;
        for (String line : RewindPage.wrap(canvas, summary, ex + ew - this.look.u(10.0f) - tx - this.look.u(4.0f), this.look.u(11.5f), 2)) {
            Type.draw(canvas, line, tx + this.look.u(4.0f), ly, Type.Face.REGULAR, this.look.u(11.5f), -2131890194);
            ly += this.look.u(15.0f);
        }
        final boolean onIcon = overIcon;
        this.hits.add(Math.round(ex), Math.round(y), Math.round(ew), Math.round(h), new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.clickRow(row, onIcon);
            }
        });
    }

    private void clickRow(ModList.Row row, boolean onIcon) {
        ModList.Entry entry = row.entry;
        boolean twice = entry.key.equals(this.lastClickKey) && this.lastNow - this.lastClickAt < 250L;
        this.lastClickKey = entry.key;
        this.lastClickAt = this.lastNow;
        this.select(entry);
        if (row.parent) {
            if (onIcon) {
                this.toggle(entry);
            } else if (twice && this.hasConfig(entry.id)) {
                this.openConfig(entry);
            } else if (twice) {
                this.toggle(entry);
            }
            return;
        }
        if (this.hasConfig(entry.id) && (onIcon || twice)) {
            this.openConfig(entry);
        }
    }

    private void toggle(ModList.Entry parent) {
        if (!this.expanded.remove(parent.key)) {
            this.expanded.add(parent.key);
        }
        this.rowsDirty = true;
    }

    private void childBadge(HudCanvas canvas, ModList.Row row, float x, float y, float icon) {
        String text = row.shownChildren == row.children ? String.valueOf(row.children) : row.shownChildren + "/" + row.children;
        float size = this.look.u(10.0f);
        float w = Math.max(this.look.u(16.0f), Type.width(canvas, text, Type.Face.BOLD, size) + this.look.u(8.0f));
        float h = this.look.u(16.0f);
        float bx = x + icon - w;
        float by = y + icon - h;
        ModDraw.block(this.look, canvas, bx, by, w, h, MenuLook.ACCENT_EDGE);
        float tw = Type.width(canvas, text, Type.Face.BOLD, size);
        Type.draw(canvas, text, bx + (w - tw) / 2.0f, by + h / 2.0f - Type.figureMiddle(canvas, Type.Face.BOLD, size), Type.Face.BOLD, size, -1183762);
    }

    private void entryIcon(HudCanvas canvas, final ModList.Entry entry, float x, float y, float size) {
        if (entry.real) {
            ModDraw.jarIcon(this.look, canvas, this.icons, entry.mod, x, y, size);
            return;
        }
        PackCatalog.Picture picture = null;
        String key = "parent." + entry.id + ":" + ModIcons.key(entry.mod);
        if (entry.dummyIcon != null) {
            picture = this.icons.get(key, new ModIcons.Source(){

                @Override
                public byte[] read() {
                    return entry.mod.picture(entry.dummyIcon);
                }
            });
        }
        ModDraw.picture(this.look, canvas, picture, "mod." + key, entry.name, x, y, size);
    }

    private float badges(HudCanvas canvas, ModList.Entry entry, float x, float y, float max) {
        float bx = x;
        for (ModList.Badge badge : entry.badges) {
            String label = Lang.tr("mods.screen.badge." + badge.name().toLowerCase(Locale.ROOT));
            float w = ModDraw.tagWidth(this.look, canvas, label);
            if (bx + w >= max) break;
            ModDraw.tag(this.look, canvas, bx, y, label, ModScreenView.badgeFill(badge), ModScreenView.badgeInk(badge));
            bx += w + this.look.u(5.0f);
        }
        return bx;
    }

    private static int badgeFill(ModList.Badge badge) {
        switch (badge) {
            case LIBRARY: {
                return ModDraw.tint(MenuLook.ACCENT, 51);
            }
            case DEPRECATED: {
                return ModDraw.tint(-1750963, 51);
            }
            case MODPACK: {
                return ModDraw.tint(-10179, 46);
            }
        }
        return ModDraw.tint(-1183762, 26);
    }

    private static int badgeInk(ModList.Badge badge) {
        switch (badge) {
            case LIBRARY: {
                return MenuLook.ACCENT;
            }
            case DEPRECATED: {
                return -1750963;
            }
            case MODPACK: {
                return -10179;
            }
        }
        return -1460801554;
    }

    static String stateLabel(ModManager.Badge badge) {
        switch (badge) {
            case ON: {
                return Lang.tr("mods.screen.state.on");
            }
            case OFF: {
                return Lang.tr("mods.screen.state.off");
            }
            case ON_AFTER_RESTART: {
                return Lang.tr("mods.screen.state.on_after");
            }
            case OFF_AFTER_RESTART: {
                return Lang.tr("mods.screen.state.off_after");
            }
        }
        return Lang.tr("mods.screen.state.removed_after");
    }

    private int stateFill(ModManager.Badge badge) {
        switch (badge) {
            case ON: {
                return ModDraw.tint(MenuLook.ACCENT, 51);
            }
            case OFF: {
                return ModDraw.neutral(this.look);
            }
            case REMOVED_AFTER_RESTART: {
                return ModDraw.tint(-1750963, 51);
            }
        }
        return ModDraw.tint(-10179, 46);
    }

    private static int stateInk(ModManager.Badge badge) {
        switch (badge) {
            case ON: {
                return MenuLook.ACCENT;
            }
            case OFF: {
                return -2131890194;
            }
            case REMOVED_AFTER_RESTART: {
                return -1750963;
            }
        }
        return -10179;
    }

    private List<ModConflicts.Finding> conflictsOf(ModLibrary.Mod file) {
        ArrayList<ModConflicts.Finding> out = new ArrayList<ModConflicts.Finding>();
        for (ModConflicts.Finding finding : this.conflicts) {
            if (!file.file.equals(finding.file)) continue;
            out.add(finding);
        }
        return out;
    }

    private void dropInfo(HudCanvas canvas, float x, float y, float width) {
        float size = this.look.u(12.0f);
        String one = Lang.tr("mods.screen.drop_info.line1");
        String two = Lang.tr("mods.screen.drop_info.line2");
        float w1 = Type.width(canvas, one, Type.Face.REGULAR, size);
        float w2 = Type.width(canvas, two, Type.Face.REGULAR, size);
        Type.draw(canvas, one, x + (width - w1) / 2.0f, y + this.look.u(4.0f), Type.Face.REGULAR, size, -2131890194);
        Type.draw(canvas, two, x + (width - w2) / 2.0f, y + this.look.u(21.0f), Type.Face.REGULAR, size, -2131890194);
    }

    private void detailPane(HudCanvas canvas, ModManager m, final ModList.Entry entry, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        this.look.panel(canvas, x, top, width, bottom - top);
        if (entry == null) {
            this.descScrollMax = 0;
            if (this.scanned) {
                ModDraw.empty(this.look, canvas, x, top, width, bottom, Lang.tr("mods.screen.nothing_selected"), null);
            }
            return;
        }
        float pad = this.look.u(18.0f);
        float ix = x + pad;
        float iy = top + pad;
        float icon = this.look.u(72.0f);
        this.entryIcon(canvas, entry, ix, iy, icon);
        float gear = this.look.u(40.0f);
        float gx = x + width - pad - gear;
        boolean configurable = this.hasConfig(entry.id);
        boolean broken = this.configErrors.contains(entry.id);
        if (configurable || broken) {
            boolean overGear = Hits.over(mouseX, mouseY, Math.round(gx), Math.round(iy), Math.round(gear), Math.round(gear));
            if (!configurable) {
                Gfx.pushAlpha(0.4f);
            }
            this.look.iconButton(canvas, gx, iy, gear, gear, "settings", configurable ? this.hover("mods:gear", overGear, now) : 0.0f, false);
            if (!configurable) {
                Gfx.popAlpha();
            }
            if (overGear) {
                this.tooltip(configurable ? Lang.tr("mods.screen.configure") : Lang.tr("mods.screen.configure_error", entry.name), mouseX, mouseY);
            }
            if (configurable) {
                this.hits.add(Math.round(gx), Math.round(iy), Math.round(gear), Math.round(gear), new Runnable(){

                    @Override
                    public void run() {
                        ModScreenView.this.openConfig(entry);
                    }
                });
            }
        }
        float tx = ix + icon + this.look.u(14.0f);
        float textRight = gx - this.look.u(10.0f);
        float nameSize = this.look.u(19.0f);
        String name = HudMenu.fitBold(canvas, entry.name, textRight - tx, nameSize);
        float nw = Type.draw(canvas, name, tx, iy + this.look.u(2.0f), Type.Face.BOLD, nameSize, -1183762);
        if (Hits.over(mouseX, mouseY, Math.round(tx), Math.round(iy), Math.round(nw), Math.round(nameSize * 1.3f))) {
            this.tooltip(Lang.tr("mods.screen.mod_id", entry.id), mouseX, mouseY);
        }
        this.badges(canvas, entry, tx + nw + this.look.u(8.0f), iy + this.look.u(2.0f), textRight);
        float vy = iy + this.look.u(30.0f);
        if (entry.real) {
            float vw = Type.draw(canvas, entry.prefixedVersion(), tx, vy, Type.Face.REGULAR, this.look.u(12.5f), -2131890194);
            if (entry.file != null && !entry.nested()) {
                ModManager.Badge state = m.badge(entry.file);
                ModDraw.tag(this.look, canvas, tx + vw + (vw > 0.0f ? this.look.u(10.0f) : 0.0f), vy - this.look.u(3.0f), ModScreenView.stateLabel(state), this.stateFill(state), ModScreenView.stateInk(state));
            }
        }
        if (!entry.authors.isEmpty()) {
            String authors = Lang.tr("mods.screen.author_prefix", ModScreenView.join(entry.authors));
            Type.draw(canvas, HudMenu.fitBold(canvas, authors, textRight - tx, this.look.u(12.5f)), tx, iy + this.look.u(52.0f), Type.Face.REGULAR, this.look.u(12.5f), -2131890194);
        }
        float by = iy + icon + this.look.u(14.0f);
        float bh = this.look.u(36.0f);
        float half = (width - pad * 2.0f - this.look.u(8.0f)) / 2.0f;
        this.linkButton(canvas, ix, by, half, bh, Lang.tr("mods.screen.website"), "link", entry.website(), mouseX, mouseY, now);
        this.linkButton(canvas, ix + half + this.look.u(8.0f), by, half, bh, Lang.tr("mods.screen.issues"), "alert", entry.issues(), mouseX, mouseY, now);
        float ay = by + bh + this.look.u(10.0f);
        ay = this.actions(canvas, m, entry, ix, ay, width - pad * 2.0f, bh, mouseX, mouseY, now);
        this.description(canvas, m, entry, ix, ay + this.look.u(12.0f), width - pad * 2.0f, bottom - pad, mouseX, mouseY, now);
    }

    private void linkButton(HudCanvas canvas, float x, float y, float w, float h, String label, String glyph, final String url, int mouseX, int mouseY, long now) {
        boolean over;
        boolean enabled = url != null;
        boolean bl = over = enabled && Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        if (!enabled) {
            Gfx.pushAlpha(0.4f);
        }
        this.look.plate(canvas, x, y, w, h, MenuLook.Kind.DARK, this.hover("mods:link:" + label, over, now), false);
        float size = this.look.u(13.0f);
        float iconSize = this.look.u(16.0f);
        float lw = Type.width(canvas, label, Type.Face.BOLD, size);
        float total = iconSize + this.look.u(8.0f) + lw;
        float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
        PxArt.icon(canvas, glyph, x + (w - total) / 2.0f, y + (h - iconSize) / 2.0f - lift, iconSize, true, -1183762);
        Type.draw(canvas, label, x + (w - total) / 2.0f + iconSize + this.look.u(8.0f), y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, -1183762);
        if (!enabled) {
            Gfx.popAlpha();
            return;
        }
        if (over) {
            this.tooltip(url, mouseX, mouseY);
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.host.open(url);
            }
        });
    }

    private float actions(HudCanvas canvas, final ModManager m, ModList.Entry entry, float x, float y, float width, float h, int mouseX, int mouseY, long now) {
        if (!entry.real) {
            return y - this.look.u(10.0f);
        }
        final ModLibrary.Mod file = entry.file;
        if (entry.nested()) {
            final ModList.Entry holder = this.list.byKey(file.file);
            String text = Lang.tr("mods.screen.inside", holder == null ? file.file : holder.name);
            Type.draw(canvas, HudMenu.fitBold(canvas, text, width - this.look.u(140.0f), this.look.u(12.5f)), x, y + (h - this.look.u(12.5f) * 1.2f) / 2.0f, Type.Face.REGULAR, this.look.u(12.5f), -1460801554);
            if (holder != null) {
                String go = Lang.tr("mods.screen.open_holder");
                float gw = ModDraw.buttonWidth(this.look, canvas, go, null);
                float gx = x + width - gw;
                boolean over = Hits.over(mouseX, mouseY, Math.round(gx), Math.round(y), Math.round(gw), Math.round(h));
                ModDraw.button(this.look, canvas, this.hits, gx, y, h, go, null, MenuLook.Kind.DARK, true, this.hover("mods:holder", over, now), new Runnable(){

                    @Override
                    public void run() {
                        ModScreenView.this.select(holder);
                    }
                });
            }
            return y + h;
        }
        if (ModManager.locked(file)) {
            Type.draw(canvas, Lang.tr("mods.screen.locked"), x, y + (h - this.look.u(12.5f) * 1.2f) / 2.0f, Type.Face.REGULAR, this.look.u(12.5f), -2131890194);
            return y + h;
        }
        float bx = x;
        ModManager.Badge state = m.badge(file);
        if (state == ModManager.Badge.REMOVED_AFTER_RESTART) {
            bx += this.actionButton(canvas, bx, y, h, Lang.tr("mods.screen.action.restore"), "restart", MenuLook.Kind.GREEN, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    ModScreenView.this.report(m.keep(file), null);
                }
            });
            return y + h;
        }
        final boolean on = m.enabledAfter(file);
        bx += this.actionButton(canvas, bx, y, h, Lang.tr(on ? "mods.screen.action.disable" : "mods.screen.action.enable"), "power", on ? MenuLook.Kind.DARK : MenuLook.Kind.GREEN, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.report(m.setEnabled(file, !on, Hotload.current()), on ? "mods.screen.disabled_now" : null);
            }
        });
        final ModUpdates.Update update = this.updateFor(file.file);
        if (update != null && file.updateChecks) {
            ModInstaller.Job job = ModScreenView.services().installer().job("update:" + file.file);
            String label = job == null ? Lang.tr("mods.screen.action.update", update.version) : (job.state == ModInstaller.State.READY ? Lang.tr("mods.screen.update_queued") : (job.progress > 0.0f ? Lang.tr("packs.installing", Math.round(job.progress * 100.0f)) : Lang.tr("packs.install_wait")));
            bx += this.actionButton(canvas, bx, y, h, label, "download", MenuLook.Kind.GREEN, mouseX, mouseY, now, job != null ? null : new Runnable(){

                @Override
                public void run() {
                    ModScreenView.this.startUpdate(m, update);
                }
            });
        }
        this.actionButton(canvas, bx, y, h, Lang.tr("mods.screen.action.remove"), "trash", MenuLook.Kind.DANGER, mouseX, mouseY, now, new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.report(m.remove(file), "mods.screen.removed_now");
            }
        });
        return y + h;
    }

    private float actionButton(HudCanvas canvas, float x, float y, float h, String label, String glyph, MenuLook.Kind kind, int mouseX, int mouseY, long now, Runnable action) {
        float w = ModDraw.buttonWidth(this.look, canvas, label, glyph);
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        ModDraw.button(this.look, canvas, this.hits, x, y, h, label, glyph, kind, true, this.hover("mods:act:" + glyph, over, now), action);
        return w + this.look.u(8.0f);
    }

    private void report(ModManager.Outcome outcome, String doneKey) {
        switch (outcome) {
            case HOT: {
                this.say(Lang.tr("mods.screen.hot_loaded"));
                break;
            }
            case NOW: {
                if (doneKey == null) break;
                this.say(Lang.tr(doneKey));
                break;
            }
            case RESTART: {
                ModManager current = this.manager;
                this.say(ModScreenView.withRefusal(Lang.tr("mods.screen.after_restart"), current == null ? null : current.hotRefusal()));
                break;
            }
            case FAILED: {
                this.say(Lang.tr("mods.screen.action_failed"));
                break;
            }
        }
        this.rescan();
    }

    private void description(HudCanvas canvas, ModManager m, ModList.Entry entry, float x, float top, float width, float bottom, int mouseX, int mouseY, long now) {
        List<ModConflicts.Finding> found;
        ModUpdates.Update update;
        this.descX = x;
        this.descW = width;
        this.descTop = Math.round(top);
        this.descBottom = Math.round(bottom);
        float size = this.look.u(12.5f);
        float step = this.look.u(17.0f);
        float wrap = width - this.look.u(12.0f);
        ArrayList<Line> lines = new ArrayList<Line>();
        String text = entry.description.isEmpty() ? Lang.tr("mods.screen.no_description") : entry.description;
        for (String line : RewindPage.wrap(canvas, text, wrap, size, 200)) {
            lines.add(new Line(line, 0.0f, -1460801554, false, null));
        }
        ModUpdates.Update update2 = update = entry.real && !entry.nested() ? this.updateFor(entry.file.file) : null;
        if (update != null && entry.hasUpdate()) {
            lines.add(null);
            lines.add(new Line(Lang.tr("mods.screen.has_update"), 0.0f, MenuLook.ACCENT, true, null));
            lines.add(new Line(Lang.tr("mods.screen.update_text", ModList.prefixed(update.version)), this.look.u(12.0f), -1460801554, false, null));
        }
        if (entry.childHasUpdate()) {
            lines.add(null);
            lines.add(new Line(Lang.tr("mods.screen.child_has_update"), 0.0f, MenuLook.ACCENT, true, null));
        }
        if (entry.real && !entry.nested() && !(found = this.conflictsOf(entry.file)).isEmpty()) {
            lines.add(null);
            lines.add(new Line(Lang.tr("mods.screen.conflicts"), 0.0f, -1750963, true, null));
            for (ModConflicts.Finding finding : found) {
                for (String line : RewindPage.wrap(canvas, Lang.tr(finding.key, finding.mod, finding.other, finding.detail), wrap - this.look.u(12.0f), size, 4)) {
                    lines.add(new Line(line, this.look.u(12.0f), -1460801554, false, null));
                }
            }
        }
        if (entry.source() != null || !entry.links().isEmpty()) {
            lines.add(null);
            lines.add(new Line(Lang.tr("mods.screen.links"), 0.0f, -1183762, true, null));
            if (entry.source() != null) {
                lines.add(new Line(Lang.tr("mods.screen.source"), this.look.u(12.0f), MenuLook.ACCENT, false, entry.source()));
            }
            for (Map.Entry<String, String> link : entry.links().entrySet()) {
                lines.add(new Line(ModScreenView.linkLabel(link.getKey()), this.look.u(12.0f), MenuLook.ACCENT, false, link.getValue()));
            }
        }
        if (!entry.license().isEmpty()) {
            lines.add(null);
            lines.add(new Line(Lang.tr("mods.screen.license"), 0.0f, -1183762, true, null));
            for (String license : entry.license()) {
                lines.add(new Line(license, this.look.u(12.0f), -1460801554, false, null));
            }
        }
        if (entry.real) {
            lines.add(null);
            lines.add(new Line(Lang.tr("mods.screen.file", entry.file.file), 0.0f, -2131890194, false, null));
        }
        int content = Math.round((float)lines.size() * step);
        this.descScrollMax = Math.max(0, content - (this.descBottom - this.descTop));
        this.descScroll = Math.max(0, Math.min(this.descScroll, this.descScrollMax));
        int live = mouseY >= this.descTop && mouseY < this.descBottom ? mouseY : -100000;
        canvas.clip(Math.round(x), this.descTop, Math.round(x + width), this.descBottom);
        int first = this.hits.size();
        float y = this.descTop - this.descScroll;
        for (final Line line : lines) {
            if (line != null && y + step >= (float)this.descTop && y <= (float)this.descBottom) {
                String shown = HudMenu.fitBold(canvas, line.text, wrap - line.indent, size);
                float lw = Type.draw(canvas, shown, x + line.indent, y, line.bold ? Type.Face.BOLD : Type.Face.REGULAR, size, line.ink);
                if (line.url != null) {
                    boolean over = Hits.over(mouseX, live, Math.round(x + line.indent), Math.round(y), Math.round(lw), Math.round(step));
                    Gfx.rect(canvas, x + line.indent, y + size * 1.2f, lw, this.look.u(1.0f), over ? MenuLook.ACCENT : ModDraw.tint(MenuLook.ACCENT, 128));
                    if (over) {
                        this.tooltip(line.url, mouseX, mouseY);
                    }
                    this.hits.add(Math.round(x + line.indent), Math.round(y), Math.round(lw), Math.round(step), new Runnable(){

                        @Override
                        public void run() {
                            ModScreenView.this.host.open(line.url);
                        }
                    });
                }
            }
            y += step;
        }
        this.hits.clip(first, this.descTop, this.descBottom);
        canvas.unclip();
        ModDraw.scrollbar(this.look, canvas, x + width - this.look.u(4.0f), this.descTop, this.descBottom - this.descTop, content, this.descScroll);
    }

    static String linkLabel(String key) {
        String clean = key.startsWith("modmenu.") ? key.substring("modmenu.".length()) : key;
        String known = Lang.tr("mods.screen.link." + clean);
        if (!known.equals("mods.screen.link." + clean)) {
            return known;
        }
        return key;
    }

    private void footer(HudCanvas canvas, final ModManager m, float x, float y, float width, int mouseX, int mouseY, long now) {
        float h = this.look.u(44.0f);
        String folder = Lang.tr("mods.screen.mods_folder");
        String done = Lang.tr("mods.screen.done");
        float fw = Math.max(this.look.u(200.0f), ModDraw.buttonWidth(this.look, canvas, folder, "folder"));
        float dw = this.embedded ? 0.0f : Math.max(this.look.u(200.0f), ModDraw.buttonWidth(this.look, canvas, done, null));
        boolean pending = m != null && m.restartPending();
        final List<ModUpdates.Update> found = this.updates;
        boolean updatable = m != null && found != null && !found.isEmpty() && this.place == Place.INSTALLED;
        float total = fw + (this.embedded ? 0.0f : this.look.u(8.0f) + dw);
        float bx = pending || updatable ? x + width - total : x + (width - total) / 2.0f;
        this.bottomButton(canvas, bx, y, fw, h, folder, "folder", MenuLook.Kind.DARK, mouseX, mouseY, now, m == null ? null : new Runnable(){

            @Override
            public void run() {
                File dir = m.modsDir();
                if (!dir.isDirectory() && !dir.mkdirs()) {
                    ModScreenView.this.say(Lang.tr("mods.screen.action_failed"));
                    return;
                }
                ModScreenView.this.host.openFolder(dir);
            }
        });
        if (!this.embedded) {
            this.bottomButton(canvas, bx + fw + this.look.u(8.0f), y, dw, h, done, null, MenuLook.Kind.GREEN, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    ModScreenView.this.host.close();
                }
            });
        }
        if (pending) {
            this.restartBar(canvas, m, x, y, bx - this.look.u(16.0f) - x, h, mouseX, mouseY, now);
        } else if (updatable) {
            String all = Lang.tr("mods.screen.update_all", found.size());
            float uw = ModDraw.buttonWidth(this.look, canvas, all, "download");
            this.bottomButton(canvas, x, y, uw, h, all, "download", MenuLook.Kind.DARK, mouseX, mouseY, now, new Runnable(){

                @Override
                public void run() {
                    for (ModUpdates.Update each : found) {
                        ModLibrary.Mod mod = m.library().byFile(each.file);
                        if (mod == null || !mod.updateChecks || ModManager.locked(mod)) continue;
                        ModScreenView.this.startUpdate(m, each);
                    }
                }
            });
        }
    }

    private void bottomButton(HudCanvas canvas, float x, float y, float w, float h, String label, String glyph, MenuLook.Kind kind, int mouseX, int mouseY, long now, Runnable action) {
        boolean over = Hits.over(mouseX, mouseY, Math.round(x), Math.round(y), Math.round(w), Math.round(h));
        float lit = this.hover("mods:foot:" + label, over, now);
        if (action == null) {
            Gfx.pushAlpha(0.4f);
        }
        this.look.plate(canvas, x, y, w, h, kind, action == null ? 0.0f : lit, false);
        float size = this.look.u(13.0f);
        float iconSize = glyph == null ? 0.0f : this.look.u(16.0f);
        float gap = glyph == null ? 0.0f : this.look.u(8.0f);
        float lw = Type.width(canvas, label, Type.Face.BOLD, size);
        float cx = x + (w - iconSize - gap - lw) / 2.0f;
        float lift = this.look.modern ? 0.0f : this.look.u(1.0f);
        int ink = MenuLook.ink(kind);
        if (glyph != null) {
            PxArt.icon(canvas, glyph, cx, y + (h - iconSize) / 2.0f - lift, iconSize, !"folder".equals(glyph), ink);
        }
        Type.draw(canvas, label, cx + iconSize + gap, y + (h - size * 1.2f) / 2.0f - lift, Type.Face.BOLD, size, ink);
        if (action == null) {
            Gfx.popAlpha();
            return;
        }
        this.hits.add(Math.round(x), Math.round(y), Math.round(w), Math.round(h), action);
    }

    private void restartBar(HudCanvas canvas, final ModManager m, float x, float y, float width, float h, int mouseX, int mouseY, long now) {
        String apply = Lang.tr("mods.screen.apply");
        float aw = ModDraw.buttonWidth(this.look, canvas, apply, null);
        float icon = this.look.u(18.0f);
        float size = this.look.u(13.0f);
        float textRoom = width - aw - icon - this.look.u(24.0f);
        PxArt.icon(canvas, "restart", x + this.look.u(2.0f), y + (h - icon) / 2.0f, icon, true, -10179);
        String text = HudMenu.fitBold(canvas, Lang.tr("mods.screen.restart"), textRoom, size);
        float tw = Type.draw(canvas, text, x + icon + this.look.u(12.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        float ax = x + icon + this.look.u(12.0f) + tw + this.look.u(12.0f);
        boolean over = Hits.over(mouseX, mouseY, Math.round(ax), Math.round(y), Math.round(aw), Math.round(h));
        ModDraw.button(this.look, canvas, this.hits, ax, y, h, apply, null, MenuLook.Kind.GREEN, true, this.hover("mods:apply", over, now), new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.applyNow(m);
            }
        });
    }

    private void applyNow(ModManager m) {
        HudHooks.Sources sources = HudHooks.sources();
        String server = sources == null ? null : sources.serverAddress();
        String world = server == null && sources != null ? sources.worldFolder() : null;
        ModManager.Apply apply = m.applyNow(System.currentTimeMillis(), server, world, ModManager.launcher());
        if (apply == ModManager.Apply.BY_HAND) {
            this.say(Lang.tr("mods.screen.restart_by_hand"));
        } else if (apply == ModManager.Apply.FAILED) {
            this.say(Lang.tr("mods.screen.apply_failed"));
        } else if (sources == null || !sources.quitGame()) {
            m.relaunchCancelled();
            this.say(Lang.tr("mods.screen.restart_by_hand"));
        }
    }

    public synchronized boolean dropped(List<File> files) {
        List<File> mods = ModDrop.mods(files);
        if (mods.isEmpty()) {
            this.say(Lang.tr("mods.screen.drop_none"));
            return false;
        }
        this.pendingDrop = mods;
        this.place = Place.INSTALLED;
        return true;
    }

    private void dropPopup(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        final List<File> files = this.pendingDrop;
        Gfx.rect(canvas, 0.0f, 0.0f, width, height, ModDraw.tint(-16777216, 128));
        float w = Math.min(this.look.u(560.0f), (float)width - this.look.u(40.0f));
        float pad = this.look.u(22.0f);
        float size = this.look.u(12.5f);
        ArrayList<String> names = new ArrayList<String>();
        for (File file : files) {
            names.add(file.getName());
        }
        String[] listed = RewindPage.wrap(canvas, ModScreenView.join(names), w - pad * 2.0f, size, 5);
        float h = pad * 2.0f + this.look.u(26.0f) + (float)listed.length * this.look.u(17.0f) + this.look.u(18.0f) + this.look.u(40.0f);
        float x = ((float)width - w) / 2.0f;
        float y = ((float)height - h) / 2.0f;
        this.look.popup(canvas, x, y, w, h);
        Type.draw(canvas, HudMenu.fitBold(canvas, Lang.tr("mods.screen.drop_confirm"), w - pad * 2.0f, this.look.u(14.0f)), x + pad, y + pad, Type.Face.BOLD, this.look.u(14.0f), -1183762);
        float ly = y + pad + this.look.u(26.0f);
        for (String line : listed) {
            Type.draw(canvas, line, x + pad, ly, Type.Face.REGULAR, size, -1460801554);
            ly += this.look.u(17.0f);
        }
        float bh = this.look.u(40.0f);
        float by = y + h - pad - bh;
        String yes = Lang.tr("mods.screen.drop_copy");
        String no = Lang.tr("mods.screen.drop_cancel");
        float nw = ModDraw.buttonWidth(this.look, canvas, no, null);
        float yw = ModDraw.buttonWidth(this.look, canvas, yes, null);
        float nx = x + w - pad - nw;
        float yx = nx - this.look.u(8.0f) - yw;
        boolean overNo = Hits.over(mouseX, mouseY, Math.round(nx), Math.round(by), Math.round(nw), Math.round(bh));
        boolean overYes = Hits.over(mouseX, mouseY, Math.round(yx), Math.round(by), Math.round(yw), Math.round(bh));
        this.hits.add(0, 0, width, height, new Runnable(){

            @Override
            public void run() {
            }
        });
        ModDraw.button(this.look, canvas, this.hits, nx, by, bh, no, null, MenuLook.Kind.DARK, true, this.hover("mods:drop:no", overNo, now), new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.pendingDrop = null;
            }
        });
        ModDraw.button(this.look, canvas, this.hits, yx, by, bh, yes, null, MenuLook.Kind.GREEN, true, this.hover("mods:drop:yes", overYes, now), new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.copyDropped(files);
            }
        });
    }

    private void copyDropped(final List<File> files) {
        this.pendingDrop = null;
        final ModManager target = this.manager;
        if (target == null) {
            return;
        }
        WORKER.execute(new Runnable(){

            @Override
            public void run() {
                ModScreenView.this.dropResult = ModDrop.copy(files, target.modsDir());
            }
        });
    }

    private void copiedToast(ModManager m, ModDrop.Result result) {
        if (!result.failed.isEmpty()) {
            this.say(Lang.tr("mods.screen.drop_failed", ModScreenView.join(result.failed)));
        }
        if (result.copied.isEmpty()) {
            return;
        }
        ModManager.Outcome outcome = m.installed(result.copied, Hotload.current());
        if (result.failed.isEmpty()) {
            this.say(outcome == ModManager.Outcome.HOT ? Lang.tr("mods.screen.drop_hot") : ModScreenView.withRefusal(Lang.tr("mods.screen.drop_successful"), m.hotRefusal()));
        }
        UiSounds.toggle(true);
        this.rescan();
    }

    private void tooltip(String text, int x, int y) {
        this.tooltip = text;
        this.tooltipX = x;
        this.tooltipY = y;
    }

    private void drawTooltip(HudCanvas canvas, int width) {
        float size = this.look.u(12.0f);
        String text = HudMenu.fitBold(canvas, this.tooltip, this.look.u(520.0f), size);
        float w = Type.width(canvas, text, Type.Face.REGULAR, size) + this.look.u(20.0f);
        float h = this.look.u(28.0f);
        float x = Math.min((float)this.tooltipX + this.look.u(12.0f), (float)width - w - this.look.u(4.0f));
        float y = Math.max(this.look.u(4.0f), (float)this.tooltipY - h - this.look.u(6.0f));
        this.look.popup(canvas, x, y, w, h);
        Type.draw(canvas, text, x + this.look.u(10.0f), y + (h - size * 1.2f) / 2.0f, Type.Face.REGULAR, size, -1183762);
    }

    private void toast(HudCanvas canvas, int width, float y, long now) {
        if (this.notice == null || now - this.noticeAt > 2600L) {
            return;
        }
        float fade = Math.min(1.0f, Math.min((float)(now - this.noticeAt) / 160.0f, (float)(2600L - (now - this.noticeAt)) / 300.0f));
        Gfx.pushAlpha(Math.max(0.0f, fade));
        float size = this.look.u(13.0f);
        String text = HudMenu.fitBold(canvas, this.notice, (float)width - this.look.u(80.0f), size);
        float w = Type.width(canvas, text, Type.Face.BOLD, size) + this.look.u(40.0f);
        float h = this.look.u(40.0f);
        this.look.toast(canvas, ((float)width - w) / 2.0f, y - h, w, h);
        Type.draw(canvas, text, ((float)width - w) / 2.0f + this.look.u(20.0f), y - h + (h - size * 1.2f) / 2.0f, Type.Face.BOLD, size, -1183762);
        Gfx.popAlpha();
    }

    static String withRefusal(String text, String reasonKey) {
        if (reasonKey == null) {
            return text;
        }
        String reason = Lang.tr(reasonKey);
        return reason == null || reason.isEmpty() || reason.equals(reasonKey) ? text : text + " \u00b7 " + reason;
    }

    static String join(List<String> names) {
        StringBuilder out = new StringBuilder();
        for (String name : names) {
            if (out.length() > 0) {
                out.append(", ");
            }
            out.append(name);
        }
        return out.toString();
    }

    public synchronized boolean click(int x, int y, int button) {
        if (!this.embedded && this.pendingDrop == null && !Hits.over(x, y, this.windowX, this.windowY, this.windowW, this.windowH)) {
            this.host.close();
            return true;
        }
        this.catalog.clicked();
        this.hits.click(x, y, button);
        return true;
    }

    public synchronized boolean drag(int x, int y) {
        return false;
    }

    public synchronized void release(int x, int y) {
    }

    public synchronized boolean scroll(int x, int y, double amount) {
        if (this.pendingDrop != null) {
            return true;
        }
        if (this.place == Place.CATALOG) {
            return this.catalog.scroll(x, y, amount);
        }
        if ((float)x >= this.listX && (float)x < this.listX + this.listW && y >= this.listTop && y < this.listBottom) {
            this.listScroll = Math.max(0, Math.min(this.listScrollMax, this.listScroll - (int)Math.round(amount * (double)this.look.u(70.0f))));
            return true;
        }
        if ((float)x >= this.descX && (float)x < this.descX + this.descW && y >= this.descTop && y < this.descBottom) {
            this.descScroll = Math.max(0, Math.min(this.descScrollMax, this.descScroll - (int)Math.round(amount * (double)this.look.u(17.0f) * 3.0)));
            return true;
        }
        return false;
    }

    public synchronized boolean typing() {
        return this.place == Place.INSTALLED || this.catalog.typing();
    }

    public synchronized boolean type(char character) {
        if (this.pendingDrop != null) {
            return true;
        }
        if (this.place == Place.CATALOG) {
            return this.catalog.type(character);
        }
        if (character < ' ') {
            return false;
        }
        if (this.query.length() < 48) {
            this.query.append(character);
            this.searched();
        }
        return true;
    }

    public synchronized boolean backspace() {
        if (this.pendingDrop != null) {
            return true;
        }
        if (this.place == Place.CATALOG) {
            return this.catalog.backspace();
        }
        if (this.query.length() > 0) {
            this.query.setLength(this.query.length() - 1);
            this.searched();
        }
        return true;
    }

    private void searched() {
        this.rowsDirty = true;
        this.listScroll = 0;
    }

    public synchronized boolean key(int code) {
        int horizontal;
        int vertical;
        boolean enter;
        boolean glfw = "glfw".equals(this.hud.keySpace());
        boolean bl = glfw ? code == 257 || code == 335 : (enter = code == 28 || code == 156);
        int n = glfw ? (code == 265 ? -1 : (code == 264 ? 1 : 0)) : (code == 200 ? -1 : (vertical = code == 208 ? 1 : 0));
        int n2 = glfw ? (code == 262 ? 1 : (code == 263 ? -1 : 0)) : (code == 205 ? 1 : (horizontal = code == 203 ? -1 : 0));
        if (this.pendingDrop != null) {
            if (enter) {
                this.copyDropped(this.pendingDrop);
            }
            return true;
        }
        if (this.place == Place.CATALOG) {
            return enter && this.catalog.enter(this.manager);
        }
        List<ModList.Row> shown = this.rows();
        int at = -1;
        for (int i = 0; i < shown.size(); ++i) {
            if (!shown.get((int)i).entry.key.equals(this.selectedKey)) continue;
            at = i;
        }
        if (vertical != 0 && !shown.isEmpty()) {
            int next = Math.max(0, Math.min(shown.size() - 1, at < 0 ? 0 : at + vertical));
            this.select(shown.get((int)next).entry);
            this.ensureVisible(next);
            return true;
        }
        if (at < 0) {
            return false;
        }
        ModList.Row row = shown.get(at);
        if (row.parent && (enter || horizontal != 0)) {
            boolean open = this.expanded.contains(row.entry.key);
            if (enter || horizontal > 0 != open) {
                this.toggle(row.entry);
            } else if (horizontal > 0 && at + 1 < shown.size()) {
                this.select(shown.get((int)(at + 1)).entry);
                this.ensureVisible(at + 1);
            }
            return true;
        }
        if (row.child && horizontal < 0) {
            ModList.Entry parent = this.list.parentOf(row.entry);
            if (parent != null) {
                this.select(parent);
            }
            return true;
        }
        if (enter && this.hasConfig(row.entry.id)) {
            this.openConfig(row.entry);
            return true;
        }
        return false;
    }

    private void ensureVisible(int index) {
        int rowH = this.look.ui(70.0f);
        int top = index * rowH;
        int room = this.listBottom - this.listTop;
        if (top < this.listScroll) {
            this.listScroll = top;
        } else if (top + rowH > this.listScroll + room) {
            this.listScroll = top + rowH - room;
        }
    }

    public synchronized boolean back() {
        if (this.pendingDrop != null) {
            this.pendingDrop = null;
            return true;
        }
        return this.place == Place.CATALOG && this.catalog.back();
    }

    synchronized void show(Place which, String key) {
        this.place = which;
        if (key != null) {
            this.selectedKey = key;
        }
    }

    synchronized void expand(String key) {
        this.expanded.add(key);
        this.rowsDirty = true;
    }

    synchronized boolean ready() {
        return this.scanned && this.updates != null;
    }

    boolean catalogReady() {
        return this.catalog.ready();
    }

    synchronized ModManager current() {
        return this.manager;
    }

    static {
        sorting = ModList.Sorting.ASCENDING;
        libraries = ModList.Libraries.WITH_CONFIG;
        WORKER = Executors.newSingleThreadExecutor(new ThreadFactory(){

            @Override
            public Thread newThread(Runnable task) {
                Thread thread = new Thread(task, "millida-mods-scan");
                thread.setDaemon(true);
                return thread;
            }
        });
    }

    public static interface Host {
        public void close();

        public void open(String var1);

        public void openFolder(File var1);

        public boolean drops();
    }

    static enum Place {
        INSTALLED,
        CATALOG;

    }

    static interface Services {
        public ModCatalog catalog();

        public PackCatalog pictures();

        public ModInstaller installer();

        public void updates(List<ModLibrary.Mod> var1, String var2, String var3, ModUpdates.Done var4);
    }

    private static final class Line {
        final String text;
        final float indent;
        final int ink;
        final boolean bold;
        final String url;

        Line(String text, float indent, int ink, boolean bold, String url) {
            this.text = text;
            this.indent = indent;
            this.ink = ink;
            this.bold = bold;
            this.url = url;
        }
    }
}

