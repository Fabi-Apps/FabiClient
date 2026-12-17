/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.dimaskama.mcef.api.MCEFBrowser
 *  net.minecraft.class_310
 *  org.cef.browser.CefBrowser
 *  org.cef.browser.CefFrame
 *  org.cef.callback.CefDragData
 */
package net.millida.mod.hub;

import java.util.concurrent.atomic.AtomicInteger;
import net.dimaskama.mcef.api.MCEFBrowser;
import net.millida.core.hud.SdlKeys;
import net.millida.core.web.WebKeys;
import net.millida.mod.hub.McefScancodes;
import net.millida.mod.hub.McefTab;
import net.millida.mod.hub.McefTexture;
import net.millida.mod.hud.HudVersion;
import net.minecraft.class_310;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.browser.MillidaCefInput;
import org.cef.callback.CefDragData;

final class ModernTab
implements McefTab {
    private static final AtomicInteger NEXT = new AtomicInteger();
    private static final int BUTTON_RIGHT = 1;
    private static final int BUTTON_MIDDLE = 2;
    private static final int[] SHIFT = new int[]{340, 344};
    private static final int[] CONTROL = new int[]{341, 345};
    private static final int[] ALT = new int[]{342, 346};
    private static final int[] SUPER = new int[]{343, 347};
    private final MCEFBrowser browser;
    private final CefBrowser cef;
    private final McefTexture texture = new McefTexture("web/page_" + NEXT.incrementAndGet());
    private boolean inside;

    ModernTab(MCEFBrowser browser) {
        this.browser = browser;
        this.cef = browser.getCefBrowser();
    }

    @Override
    public CefBrowser cef() {
        return this.cef;
    }

    @Override
    public void resize(int width, int height) {
        this.browser.resize(width, height);
    }

    @Override
    public void focus(boolean focused) {
        this.browser.setFocus(focused);
    }

    @Override
    public void frameRate(int framesPerSecond) {
        this.cef.setWindowlessFrameRate(framesPerSecond);
    }

    @Override
    public Object frame() {
        return this.texture.show(this.browser.getTexture(), this.browser.getTextureView()) ? this.texture.id() : null;
    }

    @Override
    public void move(int x, int y, int heldButton, boolean leaving) {
        if (heldButton >= 0) {
            this.mouse(506, x, y, ModernTab.modifiers() | ModernTab.held(heldButton), 0, ModernTab.awtButton(heldButton));
            return;
        }
        if (this.inside == leaving) {
            this.inside = !leaving;
            this.mouse(leaving ? 505 : 504, x, y, ModernTab.modifiers(), 0, 0);
        }
        if (!leaving) {
            this.mouse(503, x, y, ModernTab.modifiers(), 0, 0);
        }
    }

    @Override
    public void button(int x, int y, int button, boolean down, int clicks) {
        this.inside = true;
        this.mouse(down ? 501 : 502, x, y, down ? ModernTab.modifiers() | ModernTab.held(button) : ModernTab.modifiers(), clicks, ModernTab.awtButton(button));
    }

    private void mouse(int id, int x, int y, int modifiers, int clicks, int button) {
        MillidaCefInput.mouse(this.cef, id, x, y, modifiers, clicks, button);
    }

    @Override
    public void wheel(int x, int y, double amount) {
        this.browser.onMouseScrolled(x, y, amount);
    }

    @Override
    public void key(int key, boolean character, boolean down) {
        int modifiers = ModernTab.modifiers();
        int scancode = !WebKeys.known(key) || character && WebKeys.padDigit(key) ? 0 : McefScancodes.of(key);
        MillidaCefInput.key(this.cef, down ? 401 : 402, modifiers, WebKeys.awtCode(key, character), WebKeys.character(key), scancode);
        if (down && WebKeys.enter(key)) {
            MillidaCefInput.key(this.cef, 400, modifiers, 0, '\r', scancode);
        }
    }

    @Override
    public void character(char character) {
        MillidaCefInput.key(this.cef, 400, ModernTab.modifiers(), 0, character, 0);
    }

    @Override
    public void selectAll(CefFrame frame) {
        frame.selectAll();
    }

    @Override
    public void dragEnter(CefDragData data, int x, int y, int allowed) {
        MillidaCefInput.dragEnter(this.cef, data, x, y, ModernTab.modifiers() | 0x400, allowed);
    }

    @Override
    public void dragOver(int x, int y, int allowed) {
        MillidaCefInput.dragOver(this.cef, x, y, ModernTab.modifiers() | 0x400, allowed);
    }

    @Override
    public void dragFinish(int x, int y, int operation, boolean drop) {
        MillidaCefInput.dragFinish(this.cef, x, y, ModernTab.modifiers(), operation, drop);
    }

    @Override
    public void close() {
        this.texture.release();
        this.browser.close();
    }

    private static int awtButton(int button) {
        return button == 1 ? 3 : (button == 2 ? 2 : 1);
    }

    private static int held(int button) {
        return button == 1 ? 4096 : (button == 2 ? 2048 : 1024);
    }

    private static int modifiers() {
        int modifiers = ModernTab.down(SHIFT) ? 64 : 0;
        modifiers |= ModernTab.down(CONTROL) ? 128 : 0;
        return (modifiers |= ModernTab.down(ALT) ? 512 : 0) | (ModernTab.down(SUPER) ? 256 : 0);
    }

    private static boolean down(int[] keys) {
        for (int key : keys) {
            if (!HudVersion.keyDown(class_310.method_1551(), SdlKeys.toGame(key))) continue;
            return true;
        }
        return false;
    }
}

