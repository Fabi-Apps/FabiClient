/*
 * Decompiled with CFR 0.152.
 */
package net.millida.core.hud.view;

import java.io.File;
import java.util.List;
import java.util.function.Consumer;
import net.millida.core.hud.Hud;
import net.millida.core.hud.HudCanvas;
import net.millida.core.hud.HudHooks;
import net.millida.core.hud.HudSettings;
import net.millida.core.hud.view.Hub;
import net.millida.core.hud.view.HudEditor;
import net.millida.core.hud.view.HudMenu;
import net.millida.core.hud.view.MenuFigure;
import net.millida.core.hud.view.MenuPage;
import net.millida.core.hud.view.MenuPanel;
import net.millida.core.hud.view.MilliView;
import net.millida.core.hud.view.ModScreenView;
import net.millida.core.hud.view.SettingsPage;
import net.millida.core.hud.visual.scan.SonarEffects;

public final class HudInterface {
    public static final int MOUSE_LEFT = 0;
    public static final int MOUSE_RIGHT = 1;
    private final Hud hud;
    private final HudMenu menu;
    private final HudEditor editor;
    private boolean editing;
    private boolean finished;
    private Runnable closer;
    private Consumer<String> links;
    private Runnable wardrobe;
    private MenuPanel embeddedWardrobe;
    private MenuFigure figure;
    private ModScreenView mods;
    private Consumer<File> folders;
    private boolean drops;
    private static boolean guideTaken;
    private boolean milliHere;
    private int menuKeyCode = -1;
    static final int RIGHT_SHIFT_GLFW = 344;
    static final int RIGHT_SHIFT_LWJGL = 54;

    public HudInterface(Hud hud, boolean startInEditor) {
        this.hud = hud;
        this.menu = new HudMenu(hud, this);
        this.editor = new HudEditor(hud, this);
        this.editing = startInEditor;
        if (!startInEditor) {
            SonarEffects.menuOpened();
        }
    }

    public void onClose(Runnable value) {
        this.closer = value;
    }

    public void links(Consumer<String> value) {
        this.links = value;
    }

    public void folders(Consumer<File> value) {
        this.folders = value;
    }

    public void drops(boolean value) {
        this.drops = value;
    }

    public boolean dropped(List<File> files) {
        ModScreenView shown = this.mods;
        return shown != null && !this.finished && shown.dropped(files);
    }

    private void openFolder(File folder) {
        if (this.folders != null) {
            this.folders.accept(folder);
        } else if (this.links != null) {
            this.links.accept(folder.toURI().toString());
        } else {
            Hub.openFile(folder);
        }
    }

    public void wardrobe(Runnable value) {
        this.wardrobe = value;
    }

    public void embeddedWardrobe(MenuPanel value) {
        this.embeddedWardrobe = value;
    }

    MenuPanel embeddedWardrobe() {
        return this.embeddedWardrobe;
    }

    public void openModule(String moduleId) {
        this.menu.open(moduleId);
    }

    public void figure(MenuFigure value) {
        this.figure = value;
    }

    MenuFigure figure() {
        return this.figure;
    }

    public void openCosmetics() {
        this.editing = false;
        this.menu.openPage(HudMenu.Page.COSMETICS);
    }

    public void openSettings() {
        this.editing = false;
        this.menu.openPage(HudMenu.Page.SETTINGS);
        MenuPage settings = this.menu.pageOf(HudMenu.Page.SETTINGS);
        if (settings instanceof SettingsPage) {
            ((SettingsPage)settings).general();
        }
    }

    public void openTab(String name) {
        this.editing = false;
        for (HudMenu.Tab tab : HudMenu.Tab.values()) {
            if (!tab.name().equals(name)) continue;
            this.menu.openTab(tab);
        }
    }

    public void openSearch(String words) {
        this.editing = false;
        this.menu.openSearch(words);
    }

    public void openFriends() {
        this.editing = false;
        this.menu.openPage(HudMenu.Page.FRIENDS);
    }

    public void openVoice() {
        this.editing = false;
        this.menu.openPage(HudMenu.Page.VOICE);
    }

    public void openMods() {
        this.editing = false;
        this.mods = ModScreenView.of(this.hud, new ModScreenView.Host(){

            @Override
            public void close() {
                HudInterface.this.finish();
            }

            @Override
            public void open(String url) {
                HudInterface.this.open(url);
            }

            @Override
            public void openFolder(File folder) {
                HudInterface.this.openFolder(folder);
            }

            @Override
            public boolean drops() {
                return HudInterface.this.drops;
            }
        });
    }

    public boolean modsScreen() {
        return this.mods != null;
    }

    public void openRewind() {
        this.editing = false;
        this.menu.openPage(HudMenu.Page.REWIND);
    }

    public void openGuide() {
        this.editing = false;
        this.menu.guide().startSetup(System.currentTimeMillis());
    }

    public static synchronized boolean takeGuide() {
        HudSettings settings;
        Hud current = HudHooks.hud();
        HudSettings hudSettings = settings = current == null ? null : current.settings();
        if (guideTaken || settings == null || settings.guided()) {
            return false;
        }
        guideTaken = true;
        settings.guided(true);
        current.save();
        return true;
    }

    boolean openWardrobe() {
        if (this.wardrobe == null) {
            return false;
        }
        this.hud.save();
        this.wardrobe.run();
        return true;
    }

    boolean canOpenLinks() {
        return this.links != null;
    }

    void open(String url) {
        if (this.links != null && url != null) {
            this.links.accept(url);
        }
    }

    void showEditor() {
        this.editing = true;
    }

    void showMenu(String moduleId) {
        this.editing = false;
        this.menu.open(moduleId);
    }

    void close() {
        if (this.mods != null) {
            this.finish();
            return;
        }
        if (!this.editing && this.menu.startClosing()) {
            return;
        }
        this.finish();
    }

    private void finish() {
        if (this.finished) {
            return;
        }
        this.finished = true;
        if (this.mods == null) {
            this.menu.remember();
        }
        this.hud.save();
        if (this.closer != null) {
            this.closer.run();
        }
    }

    private boolean closing() {
        return this.mods == null && !this.editing && this.menu.closing();
    }

    public boolean editing() {
        return this.editing;
    }

    public void render(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        if (this.finished) {
            return;
        }
        if (this.closing() && this.menu.closingDone(now)) {
            this.finish();
            return;
        }
        if (this.mods != null) {
            this.mods.render(canvas, width, height, mouseX, mouseY, now);
            return;
        }
        if (this.editing) {
            this.editor.render(canvas, width, height, mouseX, mouseY, now);
        } else {
            this.menu.render(canvas, width, height, mouseX, mouseY, now);
            this.milli(canvas, width, height, mouseX, mouseY, now);
        }
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    private void milli(HudCanvas canvas, int width, int height, int mouseX, int mouseY, long now) {
        float[] edge = MilliView.wanted(MilliView.Scene.MENU) ? this.menu.milliEdge() : null;
        boolean bl = this.milliHere = edge != null;
        if (this.milliHere) {
            MilliView.shared().header(edge.length > 3 ? edge[3] : 0.0f);
            this.menu.beginMilliIntro(canvas, width, height, now);
            try {
                MilliView.shared().frame(MilliView.Scene.MENU, canvas, this.menu.look(), this.menu.milliHost(), edge[0], edge[1], edge[2], width, height, mouseX, mouseY, now);
            }
            finally {
                this.menu.endMilliIntro(canvas);
            }
        }
    }

    private MilliView milliView() {
        return this.milliHere && this.mods == null && !this.editing && !this.closing() && !this.finished ? MilliView.shared() : null;
    }

    public boolean click(int x, int y, int button) {
        if (this.closing() || this.finished) {
            return true;
        }
        if (this.mods != null) {
            return this.mods.click(x, y, button);
        }
        MilliView milli = this.milliView();
        if (milli != null && milli.press(x, y, button)) {
            return true;
        }
        return this.editing ? this.editor.click(x, y, button) : this.menu.click(x, y, button);
    }

    public boolean drag(int x, int y, int button) {
        if (this.closing() || this.finished) {
            return true;
        }
        if (this.mods != null) {
            return this.mods.drag(x, y);
        }
        MilliView milli = this.milliView();
        if (milli != null && milli.drag(x, y)) {
            return true;
        }
        return this.editing ? this.editor.drag(x, y, button) : this.menu.drag(x, y);
    }

    public void release(int x, int y, int button) {
        if (this.closing() || this.finished) {
            return;
        }
        if (this.mods != null) {
            this.mods.release(x, y);
            return;
        }
        MilliView milli = this.milliView();
        if (milli != null && milli.release(x, y)) {
            return;
        }
        if (this.editing) {
            this.editor.release();
        } else {
            this.menu.release();
        }
    }

    public boolean scroll(int x, int y, double amount) {
        if (this.closing() || this.finished) {
            return true;
        }
        if (this.mods != null) {
            return this.mods.scroll(x, y, amount);
        }
        return this.editing ? this.editor.scroll(x, y, amount) : this.menu.scroll(x, y, amount);
    }

    public boolean type(char character) {
        if (this.closing() || this.finished) {
            return true;
        }
        if (this.mods != null) {
            return this.mods.type(character);
        }
        MilliView milli = this.milliView();
        if (milli != null && milli.typing()) {
            return milli.type(character);
        }
        return !this.editing && this.menu.type(character);
    }

    public boolean key(int code) {
        if (this.closing()) {
            if (this.isMenuKey(code)) {
                this.finish();
            }
            return true;
        }
        if (this.mods != null) {
            if (this.isMenuKey(code) && !this.mods.typing()) {
                this.close();
                return true;
            }
            return this.mods.key(code);
        }
        MilliView milli = this.milliView();
        if (milli != null && milli.typing()) {
            return milli.key(code, "glfw".equals(this.hud.keySpace()));
        }
        if (this.isMenuKey(code) && !this.menu.capturingKey() && !this.menu.typing()) {
            this.close();
            return true;
        }
        return !this.editing && this.menu.key(code);
    }

    public void menuKey(int code) {
        this.menuKeyCode = code;
    }

    boolean isMenuKey(int code) {
        if (this.menuKeyCode > 0) {
            return code == this.menuKeyCode;
        }
        int bound = HudHooks.menuKey();
        if (bound != Integer.MIN_VALUE) {
            return code == bound;
        }
        return code == 344 || code == 54;
    }

    public boolean backspace() {
        if (this.closing() || this.finished) {
            return true;
        }
        if (this.mods != null) {
            return this.mods.backspace();
        }
        MilliView milli = this.milliView();
        if (milli != null && milli.typing()) {
            return milli.backspace();
        }
        return !this.editing && this.menu.backspace();
    }

    public boolean escape() {
        if (this.closing()) {
            this.finish();
            return true;
        }
        if (this.editing) {
            this.close();
            return true;
        }
        if (this.mods != null) {
            if (!this.mods.back()) {
                this.close();
            }
            return true;
        }
        MilliView milli = this.milliView();
        if (milli != null && milli.escape()) {
            return true;
        }
        if (this.menu.cancelCapture() || this.menu.back()) {
            return true;
        }
        this.close();
        return true;
    }

    public void closed() {
        this.editor.release();
        if (!this.finished && this.mods == null) {
            this.menu.remember();
        }
        this.menu.closed();
        this.hud.save();
    }
}

