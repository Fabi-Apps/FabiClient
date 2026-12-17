/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.menu;

import java.util.ArrayList;
import java.util.List;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.gfx.Gfx;
import net.millida.core.hud.visual.scene.SceneBackdrop;
import net.millida.core.hud.visual.scene.SceneShot;
import net.millida.core.menu.AccountsView;
import net.millida.core.menu.Ds;
import net.millida.core.menu.Hits;
import net.millida.core.menu.HostView;
import net.millida.core.menu.InviteView;
import net.millida.core.menu.Kit;
import net.millida.core.menu.LoginView;
import net.millida.core.menu.MainView;
import net.millida.core.menu.MenuBackground;
import net.millida.core.menu.MenuFeeds;
import net.millida.core.menu.MenuHost;
import net.millida.core.menu.MenuLang;
import net.millida.core.menu.MenuLogin;
import net.millida.core.menu.MenuPrefs;
import net.millida.core.menu.MusicView;
import net.millida.core.menu.NetView;
import net.millida.core.menu.ProfileView;
import net.millida.core.menu.RoomCheck;
import net.millida.core.menu.RoomInvites;
import net.millida.core.menu.RoomManage;
import net.millida.core.menu.RoomWizard;
import net.millida.core.menu.RoomsNet;
import net.millida.core.menu.SettingsView;
import net.millida.core.menu.WardrobeSource;
import net.millida.core.menu.WdView;

public final class MenuApp {
    static final int KEY_ESCAPE = 256;
    static final int KEY_ENTER = 257;
    static final int KEY_BACKSPACE = 259;
    static final int KEY_V = 86;
    private static final float REFERENCE_HEIGHT = 768.0f;
    private static final long TOAST_NANOS = 3200000000L;
    static final long FADE_NANOS = 120000000L;
    private long openedAt;
    final MenuHost host;
    final MenuFeeds feeds;
    final MenuPrefs prefs;
    final Hits hits = new Hits();
    final MainView main;
    final NetView net;
    final SettingsView settings;
    final MenuLogin login;
    private final LoginView loginView = new LoginView(this);
    final MusicView music;
    final HostView hostView = new HostView(this);
    final RoomCheck roomCheck = new RoomCheck(this);
    final RoomManage roomManage = new RoomManage(this);
    final RoomWizard roomWizard = new RoomWizard(this);
    private RoomsNet roomsNet;
    private WdView wardrobe;
    private ProfileView profile;
    final AccountsView accounts = new AccountsView(this);
    final InviteView invite = new InviteView(this);
    private WardrobeSource source;
    private Page page = Page.MAIN;
    private float u = 1.0f;
    private float mouseX;
    private float mouseY;
    private String toast;
    private Runnable leaveAccounts;
    private long toastAt;
    static final float GUI_BUTTON = 20.0f;
    static final float DESIGN_BUTTON = 44.0f;

    public MenuApp(MenuHost host, MenuFeeds feeds, MenuPrefs prefs) {
        this.host = host;
        this.feeds = feeds;
        this.prefs = prefs;
        this.main = new MainView(this);
        this.net = new NetView(this);
        this.settings = new SettingsView(this);
        this.login = new MenuLogin(feeds == null ? null : feeds.api(), host, feeds);
        this.music = new MusicView(this);
    }

    WardrobeSource pictures() {
        return this.source;
    }

    public void wardrobeSource(WardrobeSource value) {
        this.source = value;
        this.wardrobe = new WdView(this, value);
        this.profile = new ProfileView(this, value);
    }

    public void showWardrobeTab(String key) {
        this.open(Page.WARDROBE);
        this.wardrobe.state.pick(key);
    }

    public boolean hasWardrobe() {
        return this.source != null;
    }

    public Page page() {
        return this.page;
    }

    public List<int[]> targets() {
        ArrayList<int[]> out = new ArrayList<int[]>();
        for (float[] r : this.hits.rects()) {
            out.add(new int[]{Math.round(r[0] * this.u), Math.round(r[1] * this.u), Math.round(r[2] * this.u), Math.round(r[3] * this.u)});
        }
        return out;
    }

    public List<float[]> netBoxes() {
        return this.net.boxes;
    }

    public float[] mainCentres() {
        float[] logo = this.main.logoBox;
        float[] column = this.main.columnBox;
        return new float[]{(logo[0] + logo[2] / 2.0f) * this.u, (column[0] + column[2] / 2.0f) * this.u, this.u};
    }

    public List<float[]> mainBoxes() {
        return this.main.boxes();
    }

    public int[] backTarget() {
        int[] nArray;
        float[] r = Kit.back;
        if (r == null) {
            nArray = null;
        } else {
            int[] nArray2 = new int[4];
            nArray2[0] = Math.round(r[0] * this.u);
            nArray2[1] = Math.round(r[1] * this.u);
            nArray2[2] = Math.round(r[2] * this.u);
            nArray = nArray2;
            nArray2[3] = Math.round(r[3] * this.u);
        }
        return nArray;
    }

    public void closed() {
        SceneBackdrop.menuShot(null);
        if (this.wardrobe != null) {
            this.wardrobe.closed();
        }
    }

    static SceneShot shot(Page page) {
        switch (page.ordinal()) {
            case 1: 
            case 7: 
            case 8: 
            case 9: 
            case 10: {
                return SceneShot.SERVERS;
            }
            case 2: 
            case 4: {
                return SceneShot.OPTIONS;
            }
        }
        return SceneShot.TITLE;
    }

    public void open(Page next) {
        this.leaveAccounts = null;
        if (this.page == Page.WARDROBE && next != Page.WARDROBE && this.wardrobe != null) {
            this.wardrobe.closed();
        }
        if (this.page == Page.HOSTING && next != Page.HOSTING) {
            this.hostView.closed();
        }
        if (next == Page.HOSTING && this.page != Page.HOSTING) {
            this.hostView.opened();
        }
        if (next == Page.MAIN && this.page != Page.MAIN) {
            this.main.entered();
        }
        if (next != this.page) {
            long l = this.openedAt = next == Page.MAIN ? 0L : System.nanoTime();
        }
        if (next == Page.SETTINGS && this.page != Page.SETTINGS) {
            this.settings.opened();
        }
        this.page = next;
        SceneBackdrop.menuShot(MenuApp.shot(next));
        if (next == Page.NET) {
            this.net.opened();
        } else if (next == Page.MUSIC) {
            this.music.opened();
        }
        if (next == Page.WARDROBE && this.wardrobe != null) {
            this.wardrobe.opened();
        }
        if (next == Page.PROFILE && this.profile != null) {
            this.profile.opened();
        }
        if (next == Page.ACCOUNTS) {
            this.accounts.opened();
        }
    }

    public void resumed() {
        if (this.page == Page.MAIN) {
            this.main.entered();
        }
        SceneBackdrop.menuShot(MenuApp.shot(this.page));
        this.feeds.refreshWallet();
        if (this.page == Page.NET) {
            this.net.reload();
        }
    }

    RoomsNet roomsNet() {
        if (this.roomsNet == null) {
            this.roomsNet = new RoomsNet(this.feeds);
        }
        return this.roomsNet;
    }

    public void showTab(String name) {
        this.open(Page.NET);
        this.net.show(name);
    }

    public void previewRooms(String what) {
        if ("drop".equals(what)) {
            this.net.rooms.drop = 1;
        } else if ("main".equals(what)) {
            this.open(Page.MAIN);
        } else if ("plan".equals(what)) {
            this.roomWizard.show();
            this.roomWizard.go(5);
            this.open(Page.ROOM_WIZARD);
        } else if (what.startsWith("wiz")) {
            int step = what.charAt(3) - 48;
            this.roomWizard.show();
            this.roomWizard.preview(step);
            this.open(Page.ROOM_WIZARD);
        } else {
            this.net.rooms.drop = 0;
            this.showTab("rooms");
        }
    }

    public void showSettingsTab(boolean minecraft) {
        this.open(Page.SETTINGS);
        this.settings.minecraftTab(minecraft);
    }

    public void settingsSection(String id) {
        this.open(Page.SETTINGS);
        this.settings.openSection(id);
    }

    public int settingsSearch(String words) {
        this.open(Page.SETTINGS);
        this.settings.query(words);
        return this.settings.search(words).size();
    }

    public void settingsJump() {
        this.settings.jumpFirst();
    }

    void hosting() {
        if (!this.feeds.signedIn()) {
            this.host.openHosting();
            return;
        }
        this.openHostingPage();
    }

    private void openHostingPage() {
        if (this.host.hostingPanel() != null) {
            this.open(Page.HOSTING);
        } else {
            this.host.openHosting();
        }
    }

    void friends() {
        if (!this.feeds.signedIn() && this.signIn(new Runnable(){

            @Override
            public void run() {
                MenuApp.this.host.openFriends();
            }
        }, "menu23.login.why.friends")) {
            return;
        }
        this.host.openFriends();
    }

    public boolean signIn(Runnable after) {
        return this.signIn(after, "menu23.login.why");
    }

    public boolean signIn(Runnable after, String whyKey) {
        if (this.login == null) {
            return false;
        }
        this.login.reset();
        this.loginView.opened(after, whyKey);
        this.open(Page.LOGIN);
        return true;
    }

    void toast(String text) {
        this.toast = text;
        this.toastAt = System.nanoTime();
    }

    static float unit(int guiWidth, int screenWidth, int screenHeight) {
        if (screenWidth <= 0) {
            return Math.max(0.4f, (float)guiWidth / 1440.0f);
        }
        float guiHeight = (float)screenHeight * ((float)guiWidth / (float)screenWidth);
        return Math.min(0.45454547f, guiHeight / 768.0f);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void render(HudCanvas canvas, int guiWidth, int guiHeight, int screenWidth, int screenHeight, int mouseGuiX, int mouseGuiY) {
        boolean busy;
        MenuLang.follow();
        this.u = MenuApp.unit(guiWidth, screenWidth, screenHeight);
        Ds d = new Ds(canvas, guiWidth, guiHeight, this.u);
        this.mouseX = (float)mouseGuiX / this.u;
        this.mouseY = (float)mouseGuiY / this.u;
        this.hits.begin(this.mouseX, this.mouseY);
        Kit.back = null;
        this.feeds.loadWallet();
        long age = this.openedAt == 0L ? 120000000L : System.nanoTime() - this.openedAt;
        Gfx.pushAlpha(MenuApp.fadeIn(age));
        try {
            this.renderPage(d);
        }
        finally {
            Gfx.popAlpha();
        }
        this.drawToast(d);
        RoomInvites.tick(true);
        boolean bl = busy = this.page == Page.ROOM_WIZARD || this.page == Page.WARDROBE || this.page == Page.PROFILE || this.page == Page.MAIN && this.main.invitePlaced;
        if (!busy) {
            RoomInvites.render(d, this.hits);
        }
    }

    public void settle() {
        this.openedAt = 0L;
    }

    static float fadeIn(long age) {
        return age >= 120000000L ? 1.0f : Math.max(0.15f, (float)age / 1.2E8f);
    }

    private void renderPage(Ds d) {
        MenuBackground.paint(d, MenuBackground.effective(this.prefs), this.page == Page.MAIN, System.currentTimeMillis(), this.prefs.motion());
        switch (this.page.ordinal()) {
            case 1: {
                this.net.render(d);
                break;
            }
            case 2: {
                this.settings.render(d);
                break;
            }
            case 3: {
                this.loginView.render(d);
                break;
            }
            case 4: {
                this.music.render(d);
                break;
            }
            case 7: {
                this.hostView.render(d);
                break;
            }
            case 8: {
                this.roomCheck.render(d);
                break;
            }
            case 9: {
                this.roomManage.render(d);
                break;
            }
            case 10: {
                this.roomWizard.render(d);
                break;
            }
            case 5: {
                if (this.wardrobe == null) {
                    this.main.render(d);
                    break;
                }
                this.wardrobe.render(d);
                break;
            }
            case 11: {
                this.accounts.render(d);
                break;
            }
            case 12: {
                this.invite.render(d);
                break;
            }
            case 6: {
                if (this.profile == null) {
                    this.main.render(d);
                    break;
                }
                this.profile.render(d);
                break;
            }
            default: {
                this.main.render(d);
            }
        }
    }

    private void drawToast(Ds d) {
        if (this.toast == null) {
            return;
        }
        long age = System.nanoTime() - this.toastAt;
        if (age > 3200000000L) {
            this.toast = null;
            return;
        }
        float w = d.measure(this.toast, Ds.BOLD, 15.0f) + 40.0f;
        float x = (d.width - w) / 2.0f;
        float y = d.height - 120.0f;
        Gfx.pushAlpha(Math.min(1.0f, (float)(3200000000L - age) / 4.0E8f));
        d.plate(x, y, w, 44.0f, 5.0f, -267120883, 1207952584, 2.0f, 0, 0.0f, 0x40000000, 3.0f);
        d.textMidCentered(this.toast, d.width / 2.0f, y + 22.0f, Ds.BOLD, 15.0f, -527894);
        Gfx.popAlpha();
    }

    public boolean click(int guiX, int guiY, int button) {
        if (button != 0) {
            return false;
        }
        float x = (float)guiX / this.u;
        float y = (float)guiY / this.u;
        if (this.page == Page.MAIN && this.main.press(x, y)) {
            return true;
        }
        if (this.page == Page.MUSIC && this.music.press(x, y) || this.page == Page.WARDROBE && this.wardrobe.press(x, y) || this.page == Page.PROFILE && this.profile.press(x, y)) {
            return true;
        }
        if (this.page == Page.NET && this.net.press(x, y)) {
            return true;
        }
        boolean hit = this.hits.click(x, y);
        if (hit) {
            this.host.click();
        }
        return hit;
    }

    public boolean drag(int guiX, int guiY) {
        if (this.page == Page.SETTINGS) {
            return this.settings.drag((float)guiX / this.u);
        }
        if (this.page == Page.MUSIC) {
            return this.music.drag((float)guiX / this.u);
        }
        if (this.page == Page.WARDROBE) {
            return this.wardrobe.drag((float)guiX / this.u, (float)guiY / this.u);
        }
        if (this.page == Page.PROFILE) {
            return this.profile.drag((float)guiX / this.u);
        }
        if (this.page == Page.NET) {
            return this.net.drag((float)guiY / this.u);
        }
        return this.page == Page.MAIN && this.main.drag((float)guiX / this.u, (float)guiY / this.u);
    }

    public void release(int guiX, int guiY) {
        this.settings.release();
        this.music.release();
        this.net.release();
        if (this.wardrobe != null) {
            this.wardrobe.release();
            this.profile.release();
        }
        if (this.page == Page.MAIN) {
            this.main.release((float)guiX / this.u, (float)guiY / this.u);
        }
    }

    public boolean scrollSideways(int guiX, int guiY, double amountX) {
        return this.page == Page.MAIN && this.main.turn((float)guiX / this.u, (float)guiY / this.u, amountX);
    }

    public boolean scroll(int guiX, int guiY, double amount) {
        if (this.page == Page.NET) {
            return this.net.scroll((float)amount);
        }
        if (this.page == Page.MUSIC) {
            return this.music.scroll((float)amount);
        }
        if (this.page == Page.WARDROBE) {
            return this.wardrobe.scroll((float)amount);
        }
        if (this.page == Page.ROOM_WIZARD) {
            return this.roomWizard.scroll((float)amount);
        }
        if (this.page == Page.ROOM_MANAGE) {
            return this.roomManage.scroll((float)amount);
        }
        if (this.page == Page.ACCOUNTS) {
            return this.accounts.scroll((float)amount);
        }
        if (this.page == Page.HOSTING) {
            return this.hostView.scroll((float)amount);
        }
        return this.page == Page.SETTINGS && this.settings.scroll((float)amount);
    }

    public boolean type(char character) {
        if (this.page == Page.SETTINGS) {
            return this.settings.type(character);
        }
        if (this.page == Page.WARDROBE) {
            return this.wardrobe.type(character);
        }
        if (this.page == Page.HOSTING) {
            return this.hostView.type(character);
        }
        if (this.page == Page.ROOM_WIZARD) {
            return this.roomWizard.type(character);
        }
        return this.page == Page.NET && this.net.type(character);
    }

    public boolean key(int code, boolean control) {
        if (code == 256) {
            return this.escape();
        }
        if (this.page == Page.SETTINGS && this.settings.key(code, control)) {
            return true;
        }
        if (this.page == Page.HOSTING && this.hostView.key(code)) {
            return true;
        }
        if (this.page == Page.ROOM_WIZARD && this.roomWizard.key(code)) {
            return true;
        }
        if (this.page == Page.WARDROBE && code == 259) {
            return this.wardrobe.backspace();
        }
        return this.page == Page.NET && this.net.key(code, control);
    }

    public boolean escape() {
        if (this.page == Page.MAIN) {
            return false;
        }
        this.host.click();
        if (this.page == Page.NET && this.net.escape()) {
            return true;
        }
        if (this.page == Page.HOSTING && this.hostView.escape()) {
            return true;
        }
        if (this.page == Page.ROOM_WIZARD) {
            return this.roomWizard.escape();
        }
        if (this.page == Page.ROOM || this.page == Page.ROOM_MANAGE) {
            this.open(Page.NET);
            return true;
        }
        if (this.page == Page.SETTINGS && this.settings.escape()) {
            return true;
        }
        if (this.page == Page.WARDROBE && this.wardrobe.escape()) {
            return true;
        }
        if (this.page == Page.ACCOUNTS) {
            this.back();
            return true;
        }
        if (this.page == Page.PROFILE) {
            this.open(Page.WARDROBE);
            return true;
        }
        this.open(Page.MAIN);
        return true;
    }

    public void back() {
        Runnable leave = this.page == Page.ACCOUNTS ? this.leaveAccounts : null;
        this.open(Page.MAIN);
        if (leave != null) {
            leave.run();
        }
    }

    public void openAccounts(Runnable leave) {
        this.open(Page.ACCOUNTS);
        this.leaveAccounts = leave;
    }

    public int[] figureRect() {
        if (this.page == Page.WARDROBE) {
            return this.wardrobe.figureRect(this.u);
        }
        if (this.page == Page.PROFILE) {
            return this.profile.figureRect(this.u);
        }
        return this.page == Page.MAIN ? this.main.figureRect(this.u) : null;
    }

    public String background() {
        return MenuBackground.effective(this.prefs);
    }

    public boolean figureLive() {
        return this.page == Page.MAIN;
    }

    public boolean figureMotion() {
        return this.prefs.motion();
    }

    public float figureYaw() {
        if (this.page == Page.WARDROBE) {
            return this.wardrobe.yaw();
        }
        if (this.page == Page.PROFILE) {
            return this.profile.yaw();
        }
        return this.main.yaw();
    }

    public static enum Page {
        MAIN,
        NET,
        SETTINGS,
        LOGIN,
        MUSIC,
        WARDROBE,
        PROFILE,
        HOSTING,
        ROOM,
        ROOM_MANAGE,
        ROOM_WIZARD,
        ACCOUNTS,
        INVITE;

    }
}

